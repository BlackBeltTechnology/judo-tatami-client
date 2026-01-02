# Proposal: Fix Zeta ETL Equivalence - Complete Rewrite to Match ETL Semantics

**Change ID**: `fix-zeta-etl-equivalence`
**Status**: Draft
**Created**: 2025-12-29
**Updated**: 2026-01-01
**Type**: Refactoring / Semantic Alignment

## Summary

Rewrite Zeta transformations to exactly match ETL semantics. Do **not** use workarounds - when a feature is not supported by Zeta or does not work correctly, stop and document the problem so it can be fixed in the judo-zeta library.

**ZETA Library Location**: `/Users/robson/Project/judo-ng/runtime/judo-zeta/`

## Core Principles

### 1. Match ETL Semantics Exactly

- When ETL uses `equivalent("RuleName")` → Zeta must use `ctx.equivalent("RuleName")`
- When ETL uses `equivalentDiscriminated("RuleName", discriminator)` → Zeta must use `ctx.equivalentDiscriminated("RuleName", discriminator)`
- When equivalent returns `null`, it means guards are not fulfilled - fix the guard logic, don't work around it
- Do **not** implement custom cache mechanisms - Zeta handles caching automatically

### 2. Use Zeta for ID Generation

- Use `ctx.createTarget()` for element creation - this handles XMI ID assignment
- Do **not** use `UiFactory.eINSTANCE.create*()` directly - this creates elements outside the resource
- Do **not** call `IdExtensions.setId()` manually for regular elements - let Zeta handle structured IDs
- **Set resource alias to "esm"** - currently uses "source" which differs from ETL's `(esm/...)` pattern

### 3. Minimize Code, Use Shared Utils

- Extract common transformation logic into shared utility methods
- Do **not** repeat guard conditions or transformation logic
- When helper utils are needed, create them as shared code
- Rebuild transformations from ground up - remove all legacy workarounds

### 4. No Workarounds

- If some Zeta feature doesn't work correctly, **stop and document the problem**
- Report the issue to be fixed in the judo-zeta library
- Do **not** implement workarounds that diverge from ETL behavior

## Implementation Strategy: Phased Levels

The implementation follows a dependency-based level approach. Each level MUST be completed before moving to the next - elements at level N depend on elements from levels 0 to N-1.

A level is **complete** when:
1. All ETL and Zeta elements for that level are equivalent
2. `ctx.equivalent()` and `ctx.equivalentDiscriminated()` calls no longer return `null`
3. Element counts match between ETL and Zeta for that level's types

### Phase 1: Level 0 - Foundation Types ✅ COMPLETE

Foundation types that other elements depend on.

**Goal**: Ensure ClassType and RelationType counts match ETL exactly.

| Type | ETL Count | ZETA Count | Status |
|------|-----------|------------|--------|
| ClassType | 133 | 133 | ✅ MATCHED |
| RelationType | 245 | 245 | ✅ MATCHED |

**Completed Tasks**:
- ✅ Fixed ClassType guard conditions (enabled `@ActivityBased`, fixed `isGenerated()`)
- ✅ Fixed RelationType by using named `equivalent()` calls with rule names
- ✅ Removed inline `createRelationType()` fallback methods
- ✅ Run benchmark, verified type counts match

### Phase 2: Level 1 - Leaf ActionDefinitions

ActionDefinitions that don't depend on other ActionDefinitions - these are the "leaves" of the dependency tree.

**Goal**: Implement all `@Lazy` ActionDefinition rules that are invoked via `ctx.equivalent()`.

**Transformation Classes**:
1. `TransferObjectViewTransformations.java` - BackActionDefinition, RefreshActionDefinition, UpdateActionDefinition, etc.
2. `TransferObjectFormTransformations.java` - BackActionDefinition, RefreshActionDefinition, CreateActionDefinition, etc.
3. `TransferObjectTableTransformations.java` - OpenPageActionDefinition, FilterActionDefinition, RefreshActionDefinition, etc.
4. `TabularReferenceFieldTableTransformations.java` - Simple ActionDefinitions
5. `OperationFormTransformations.java` - Simple ActionDefinitions

**Tasks**:
- Implement TransferObjectView ActionDefinitions with `@Lazy`
- Implement TransferObjectForm ActionDefinitions with `@Lazy`
- Implement TransferObjectTable ActionDefinitions with `@Lazy`
- Implement TabularReferenceField simple ActionDefinitions
- Implement OperationForm simple ActionDefinitions
- Run benchmark, verify ActionDefinition counts decrease

### Phase 3: Level 2 - ClassType-Dependent ActionDefinitions

ActionDefinitions that depend on ClassTypes created in Level 0.

**Goal**: Implement ActionDefinitions that require ClassType equivalents.

| Type | ETL Count | Missing |
|------|-----------|---------|
| InlineCreateRowActionDefinition | 76 | 76 |

**Transformation Classes**:
1. `TabularReferenceFieldTableTransformations.java` - ClassType-dependent rules
2. `OperationFormTableRowTransformations.java`
3. `OperationFormTableBulkOperationCallTransformations.java`
4. `OperationFormTableTableOperationCallTransformations.java`

**Tasks**:
- Implement InlineCreateRowActionDefinition (76 missing)
- Implement ClassType-dependent TabularReferenceField rules
- Implement OperationForm ParameterlessCallOperationActionDefinition rules
- Run benchmark, verify InlineCreateRowActionDefinition count

### Phase 4: Level 3 - Action Rules

Actions that reference ActionDefinitions from Levels 1-2 via `ctx.equivalent()` and `ctx.equivalentDiscriminated()`.

**Goal**: Convert inline Action creation to use shared ActionDefinitions.

**Transformation Classes**:
1. `AccessViewTransformations.java` - Use `ctx.equivalent()` for Actions
2. `AccessFormTransformations.java` - Use `ctx.equivalent()` for Actions
3. `AccessTableTransformations.java` - Use `ctx.equivalent()` for Actions
4. `RelationFeatureViewTransformations.java` - Use shared ActionDefinitions
5. `RelationFeatureTableTransformations.java` - Use shared ActionDefinitions
6. `TabularReferenceFieldActionUtils.java` - Refactor to use `ctx.equivalentDiscriminated()`

**Tasks**:
- Convert AccessView actions to use `ctx.equivalent()`
- Convert RelationFeature actions to use shared ActionDefinitions
- Convert OperationForm actions to use `ctx.equivalentDiscriminated()`
- Run benchmark, verify Action count and no validation errors

### Phase 5: Level 4 - Consumer Rules

Rules that consume Actions and ActionDefinitions to populate final structures.

**Goal**: Verify all PageDefinitions and VisualElements have correct actions.

**Transformation Classes**:
- All PageDefinition-creating transformations
- All VisualElement-creating transformations

**Tasks**:
- Verify PageDefinition actions are properly populated
- Verify VisualElement buttons have correct ActionDefinitions
- Run full benchmark validation

## Configuration Requirements ✅ COMPLETE

### Resource Alias Configuration ✅

The Zeta transformation sets the source resource alias to **"esm"** to match ETL's XMI ID pattern.

**Implementation** (`Esm2UiZetaTransformation.java`, lines 256-259):
```java
// Register "esm" alias for the source ResourceSet to match ETL semantics
ctx.registerResource("esm", esmModel.getResourceSet());
ctx.setPreferredSourceAlias("esm");
```

**Status**: ✅ Verified working. Both ETL and ZETA use `(esm/...)` pattern in XMI IDs:
- ETL: `GenericUser/(esm/_ycQsINHoEfCVxvEzCDfUJw)/TransferObjectTableSetSelectorSetActionDefinition`
- Zeta: `PriceModifierData_Table/(esm/_-rlq8sRiEfCly8guYWWzVg)/TransferObjectTableSetSelectorSetActionDefinition`

## Accepted Discrepancies

The following discrepancies are **accepted** and should **not** be fixed in this change:

### 1. Minor XMI ID Format Differences

Some minor formatting differences in XMI IDs may remain after fixing the resource alias. These will be addressed separately if needed.

**Status**: To be evaluated after resource alias is fixed.

### 2. Foundation Type Counts - FIXED ✅

Both ClassType and RelationType counts now match between ETL and ZETA:

| Type | ETL Count | ZETA Count | Status |
|------|-----------|------------|--------|
| ClassType | 133 | 133 | ✅ MATCHED |
| RelationType | 245 | 245 | ✅ MATCHED |

**ClassType Fix**: Fixed `DataFieldTransformations.isGenerated()` and enabled `@ActivityBased` annotation.

**RelationType Fix**:
- Replaced `ctx.equivalent(source, RelationType.class)` with named `ctx.equivalent(source, RULE_NAME)`
- Removed inline `createRelationType()` fallback methods that were creating duplicate RelationTypes
- Rule names: `RELATION_TYPE` for RelationFeature sources, `ACCESS` for Access sources

## Files to Modify (by Level)

### Level 0

| File | Purpose |
|------|---------|
| `ClassTransformations.java` | Fix ClassType guard conditions |
| `RelationFeatureTransformations.java` | Fix RelationType guard conditions |

### Level 1

| File | Purpose |
|------|---------|
| `TransferObjectViewTransformations.java` | Add @Lazy ActionDefinition rules |
| `TransferObjectFormTransformations.java` | Add @Lazy ActionDefinition rules |
| `TransferObjectTableTransformations.java` | Add @Lazy ActionDefinition rules |
| `TabularReferenceFieldTableTransformations.java` | Simple ActionDefinitions |
| `OperationFormTransformations.java` | Simple ActionDefinitions |

### Level 2

| File | Purpose |
|------|---------|
| `TabularReferenceFieldTableTransformations.java` | ClassType-dependent rules |
| `OperationFormTableRowTransformations.java` | ClassType-dependent rules |
| `OperationFormTableBulkOperationCallTransformations.java` | ClassType-dependent rules |
| `OperationFormTableTableOperationCallTransformations.java` | ClassType-dependent rules |

### Level 3

| File | Purpose |
|------|---------|
| `AccessViewTransformations.java` | Convert to ctx.equivalent() |
| `AccessFormTransformations.java` | Convert to ctx.equivalent() |
| `AccessTableTransformations.java` | Convert to ctx.equivalent() |
| `RelationFeatureViewTransformations.java` | Use shared ActionDefinitions |
| `RelationFeatureTableTransformations.java` | Use shared ActionDefinitions |
| `TabularReferenceFieldActionUtils.java` | Refactor to equivalentDiscriminated |

### Level 4

| File | Purpose |
|------|---------|
| All PageDefinition transformations | Verify action population |
| All VisualElement transformations | Verify button ActionDefinitions |

## Verification

After each phase:
1. Run `RackInspectBenchmarkTest`
2. Compare element counts by type between ETL and Zeta
3. Verify no `null` returns from `ctx.equivalent()` calls
4. Verify no validation errors

## Success Criteria

1. All phase levels complete with matching element counts
2. `ctx.equivalent()` and `ctx.equivalentDiscriminated()` never return `null` unexpectedly
3. No workarounds or divergent logic from ETL
4. Shared utility methods for common transformation patterns
5. Clean, minimal code with no legacy workarounds

## Known Zeta Framework Issues to Report

When Zeta features don't work as expected, document here:

| Issue | Description | Status |
|-------|-------------|--------|
| (none currently) | | |

## References

- ETL Rule Files: `judo-tatami-esm2ui/target/classes/tatami/esm2ui/transformations/ui/`
- Zeta Transformation Files: `judo-tatami-esm2ui/src/main/java/hu/blackbelt/judo/tatami/esm2ui/zeta/transformations/`
- Zeta Library: `/Users/robson/Project/judo-ng/runtime/judo-zeta/`
- RackInspect Test: `RackInspectBenchmarkTest.java`
