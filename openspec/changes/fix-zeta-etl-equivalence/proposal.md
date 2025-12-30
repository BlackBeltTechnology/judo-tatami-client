# Proposal: Fix Zeta ETL Equivalence - Prefer equivalent/equivalentDiscriminated Over Inline Creation

**Change ID**: `fix-zeta-etl-equivalence`
**Status**: Draft
**Created**: 2025-12-29
**Type**: Bug Fix / Refactoring

## Summary

Fix discrepancies between Zeta and ETL transformations by ensuring Zeta uses `equivalent()` and `equivalentDiscriminated()` methods instead of inline element creation (`ctx.createTarget()`). The ETL transformation uses lazy rules with the `equivalent("RuleName")` pattern consistently, which ensures elements are created once and reused. The current Zeta implementation creates duplicate elements inline, causing model inconsistencies.

## Problem Statement

The RackInspect benchmark test reveals significant differences between ETL and Zeta transformation outputs:

| Category | ETL | Zeta | Difference | Issue |
|----------|-----|------|------------|-------|
| Total elements | 23,500 | 26,384 | +2,884 extra | Duplicate creation |
| OpenPageActionDefinition | 307 | 938 | +631 extra | Missing shared rule |
| BackActionDefinition | 301 | 548 | +247 extra | Missing shared rule |
| RefreshActionDefinition | 304 | 580 | +276 extra | Missing shared rule |
| FilterActionDefinition | 213 | 612 | +399 extra | Missing shared rule |
| Action | 5,043 | 4,389 | -654 missing | Skipped transformations |
| Button | 3,271 | 2,724 | -547 missing | Skipped transformations |
| Icon | 4,557 | 4,312 | -245 missing | Missing button icons |
| PageDefinition | 566 | 535 | -31 missing | Guard condition issues |
| ClassType | 133 | 115 | -18 missing | Guard condition issues |
| ExportActionDefinition | 90 | 0 | -90 missing | Rule not implemented |
| InlineCreateRowActionDefinition | 76 | 0 | -76 missing | Rule not implemented |
| GetTemplateActionDefinition | 94 | 59 | -35 missing | Missing implementations |

## Root Cause Analysis

### 1. Inline Creation vs Shared Rules

**ETL Pattern (Correct)**:
```java
// ETL uses lazy rules that are invoked via equivalent()
@lazy
rule TransferObjectViewBackActionDefinition
    transform s: ESM!esm::ui::TransferObjectView
    to t: UI!ui::BackActionDefinition {
        t.name = s.fqName() + "::Back";
        // Created once, reused everywhere
    }

// Usage - shares the same element
t.actionDefinition = s.target.view.equivalent("TransferObjectViewBackActionDefinition");
```

**Zeta Pattern (Problematic)**:
```java
// Zeta creates inline - duplicates for each call
private Action createBackAction(...) {
    Action action = ctx.createTarget(Action.class);  // Creates new each time!
    BackActionDefinition actionDef = ctx.createTarget(BackActionDefinition.class);  // Duplicates!
    action.setActionDefinition(actionDef);
    return action;
}
```

### 2. Missing equivalentDiscriminated Usage

ETL uses `equivalentDiscriminated("RuleName", id)` to create discriminated instances that share the same source but have different discriminators. Zeta implementations often skip this pattern:

**ETL Pattern**:
```java
// Creates unique element per discriminator
t.options.add(m.equivalentDiscriminated("EnumerationMemberOption", id));
var operationCallAction = operationForm.equivalentDiscriminated("OperationFormCallAction", id);
```

**Zeta Missing**: Many Zeta transformations use inline creation instead of `equivalentDiscriminated`, causing:
- Extra elements when discriminators should create new instances
- Missing elements when shared instances should be reused

### 3. Missing Transformation Rules

The following rules are missing or not correctly implemented in Zeta:

1. **ExportActionDefinition** - Rule not implemented (90 missing)
2. **InlineCreateRowActionDefinition** - Rule not implemented (76 missing)
3. **GetTemplateActionDefinition** - Partial implementation (35 missing)
4. **InputSelectorCallOperationActionDefinition** - Missing cases (3 missing)
5. **Confirmation** - Missing for some operations (1 missing)

### 4. Guard Condition Mismatches

Some Zeta guard conditions are more restrictive than ETL:
- ClassType guard skips some generated classes
- PageDefinition guard skips some valid relation features
- Filter guard inconsistencies

## Solution Overview

### 1. Convert Inline Creation to equivalent() Calls

For shared ActionDefinitions, use lazy rules with `@TransformRule` and invoke via `ctx.equivalent()`:

```java
@TransformRule(name = "TransferObjectViewBackActionDefinition")
@Lazy
public TransformFunction<TransferObjectView, BackActionDefinition> transferObjectViewBackActionDefinition() {
    return (source, ctx) -> {
        BackActionDefinition target = ctx.createTarget(BackActionDefinition.class);
        IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectViewBackActionDefinition");
        target.setName(fqName(source) + "::Back");
        return target;
    };
}

// Usage - reuses existing element
BackActionDefinition actionDef = ctx.equivalent(targetTot.getView(), BackActionDefinition.class);
```

### 2. Implement equivalentDiscriminated Pattern

For discriminated elements, use the Zeta discriminated equivalent API:

```java
// For elements that need discriminated creation
Action operationCallAction = ctx.equivalentDiscriminated(
    operationForm,
    Action.class,
    "OperationFormCallAction",  // Rule name
    pageDefinitionId            // Discriminator
);
```

### 3. Add Missing Transformation Rules

Implement the following missing rules:
1. `ExportActionDefinition` rules in table/view transformations
2. `InlineCreateRowActionDefinition` rules
3. Complete `GetTemplateActionDefinition` coverage
4. `InputSelectorCallOperationActionDefinition` edge cases
5. `Confirmation` for operations with confirmation messages

### 4. Fix Guard Conditions

Align guard conditions with ETL:
- `isGenerated()` check should match ETL's `s.eContainer.isGenerated()`
- RelationType generation should follow same conditions
- PageDefinition guards should be consistent

## Files to Modify

### Transformation Files Requiring equivalent() Pattern Changes

1. `RelationFeatureViewTransformations.java` - Use shared ActionDefinitions
2. `RelationFeatureFormTransformations.java` - Use shared ActionDefinitions
3. `RelationFeatureTableTransformations.java` - Use shared ActionDefinitions
4. `AccessViewTransformations.java` - Use shared ActionDefinitions
5. `AccessFormTransformations.java` - Use shared ActionDefinitions
6. `AccessTableTransformations.java` - Use shared ActionDefinitions
7. `TransferObjectViewTransformations.java` - Expose ActionDefinition rules
8. `TransferObjectFormTransformations.java` - Expose ActionDefinition rules
9. `TransferObjectTableTransformations.java` - Expose ActionDefinition rules
10. `TabularReferenceFieldTableTransformations.java` - Use shared definitions
11. `TabularReferenceFieldLinkTransformations.java` - Use shared definitions
12. `OperationFormTransformations.java` - Use shared definitions

### New Rules to Add

1. `ExportActionDefinition` rules (in AccessTable, RelationFeatureTable, TabularReference)
2. `InlineCreateRowActionDefinition` rules
3. `GetTemplateActionDefinition` complete coverage
4. Missing `InputSelectorCallOperationActionDefinition` cases

### Helper Files

1. `TabularReferenceFieldActionUtils.java` - Refactor to use equivalent()
2. `Esm2UiConstraintNames.java` - Add missing rule name constants

## Verification

1. Run `RackInspectBenchmarkTest` and verify element counts match:
   - ETL elements: 23,500
   - Zeta elements: Should match 23,500 (currently 26,384)
2. Verify XMI IDs match between ETL and Zeta outputs
3. Run full test suite to ensure no regressions

## Risks and Mitigations

| Risk | Mitigation |
|------|------------|
| Zeta framework limitations for equivalentDiscriminated | Use rule name constants and discriminator API correctly |
| Performance impact of additional equivalent() lookups | Zeta caches results, minimal impact expected |
| Breaking existing behavior | Comprehensive test suite validates equivalence |

## Success Criteria

1. RackInspect benchmark shows identical element counts between ETL and Zeta
2. XMI IDs in Zeta output match ETL output patterns (rule names in IDs)
3. All existing tests pass with both ETL and Zeta modes
4. No use of `ctx.createTarget()` for shared elements - only `ctx.equivalent()`

## ZETA Framework Status

All required ZETA framework capabilities are now available (as of version `1.0.0.20251229_094824_87e068de`):

1. **`equivalentDiscriminated()`** - Working correctly
2. **`@Lazy` rules** - Working correctly with caching
3. **`@Extends` mechanism** - Fixed and working correctly
4. **Multiple target types from same source** - Supported

No framework workarounds are required. All remaining discrepancies are transformation logic issues to be fixed in this proposal.

## References

- ETL Rule Files: `judo-tatami-esm2ui/target/classes/tatami/esm2ui/transformations/ui/`
- Zeta Transformation Files: `judo-tatami-esm2ui/src/main/java/hu/blackbelt/judo/tatami/esm2ui/zeta/transformations/`
- ZETA Bug Report: `judo-tatami-esm2ui/openspec/ZETA_BUG_REPORT.md`
- RackInspect Test: `RackInspectBenchmarkTest.java`
