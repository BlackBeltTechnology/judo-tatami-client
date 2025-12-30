# Tasks: Fix Zeta ETL Equivalence

## Overview

Tasks to align Zeta transformation output with ETL by using `equivalent()` and `equivalentDiscriminated()` instead of inline creation.

## Phase 1: Investigation and Constants

### Task 1.1: Add Missing Rule Name Constants
- [ ] Add missing constants to `Esm2UiConstraintNames.java`:
  - `EXPORT_ACTION_DEFINITION`
  - `INLINE_CREATE_ROW_ACTION_DEFINITION`
  - `GET_TEMPLATE_ACTION_DEFINITION`
  - Other missing constants identified during implementation

### Task 1.2: Document ETL Rule Mapping
- [ ] Create mapping table of all ETL lazy rules to Zeta rule names
- [ ] Verify all rule name constants match ETL rule names

## Phase 2: TransferObject Transformations

### Task 2.1: Fix TransferObjectViewTransformations.java
- [ ] Ensure all ActionDefinition rules are `@Lazy` annotated
- [ ] Verify `ctx.equivalent()` is used for shared ActionDefinitions
- [ ] Add missing `ExportActionDefinition` rule
- [ ] Verify XMI IDs match ETL pattern

### Task 2.2: Fix TransferObjectFormTransformations.java
- [ ] Ensure all ActionDefinition rules are `@Lazy` annotated
- [ ] Verify `ctx.equivalent()` is used for shared ActionDefinitions
- [ ] Add missing `GetTemplateActionDefinition` complete coverage

### Task 2.3: Fix TransferObjectTableTransformations.java
- [ ] Ensure all ActionDefinition rules are `@Lazy` annotated
- [ ] Add missing `ExportActionDefinition` rule
- [ ] Add missing `FilterActionDefinition` rule
- [ ] Add missing `InlineCreateRowActionDefinition` rule

## Phase 3: RelationFeature Transformations

### Task 3.1: Fix RelationFeatureViewTransformations.java
- [ ] Replace inline ActionDefinition creation with `ctx.equivalent()` calls
- [ ] Use `ctx.equivalentDiscriminated()` for discriminated Action elements
- [ ] Remove inline `createBackAction()`, `createRefreshAction()` etc. methods
- [ ] Use shared ActionDefinitions from TransferObjectView rules

### Task 3.2: Fix RelationFeatureFormTransformations.java
- [ ] Replace inline ActionDefinition creation with `ctx.equivalent()` calls
- [ ] Use shared ActionDefinitions from TransferObjectForm rules

### Task 3.3: Fix RelationFeatureTableTransformations.java
- [ ] Replace inline ActionDefinition creation with `ctx.equivalent()` calls
- [ ] Add `ExportActionDefinition` support
- [ ] Use shared ActionDefinitions from TransferObjectTable rules

### Task 3.4: Fix RelationFeatureTableAddSelectorTransformations.java
- [ ] Verify `ctx.equivalent()` usage for shared elements

### Task 3.5: Fix RelationFeatureTableSetSelectorTransformations.java
- [ ] Verify `ctx.equivalent()` usage for shared elements

## Phase 4: Access Transformations

### Task 4.1: Fix AccessViewTransformations.java
- [ ] Use shared ActionDefinitions via `ctx.equivalent()`
- [ ] Verify no duplicate ActionDefinition creation

### Task 4.2: Fix AccessFormTransformations.java
- [ ] Use shared ActionDefinitions via `ctx.equivalent()`
- [ ] Verify no duplicate ActionDefinition creation

### Task 4.3: Fix AccessTableTransformations.java
- [ ] Use shared ActionDefinitions via `ctx.equivalent()`
- [ ] Add `ExportActionDefinition` support

## Phase 5: UI Element Transformations

### Task 5.1: Fix TabularReferenceFieldTableTransformations.java
- [ ] Use `ctx.equivalentDiscriminated()` for row/table actions
- [ ] Add `InlineCreateRowActionDefinition` support

### Task 5.2: Fix TabularReferenceFieldLinkTransformations.java
- [ ] Use `ctx.equivalentDiscriminated()` for discriminated actions

### Task 5.3: Fix TabularReferenceFieldActionUtils.java
- [ ] Refactor `calculateTabularReferenceFieldActions()` to use `ctx.equivalent()`
- [ ] Refactor `calculateReferencedRelationTableAndRowActions()` to use `ctx.equivalentDiscriminated()`
- [ ] Remove inline Action/ActionDefinition creation

### Task 5.4: Fix OperationFormTransformations.java
- [ ] Use `ctx.equivalentDiscriminated()` for `OperationFormCallAction`
- [ ] Add missing `InputSelectorCallOperationActionDefinition` cases
- [ ] Add `Confirmation` element for operations with confirmation messages

### Task 5.5: Fix ActionButtonTransformations.java
- [ ] Verify ActionDefinition creation uses shared rules

### Task 5.6: Fix ContainerTransformations.java
- [ ] Verify no duplicate element creation

### Task 5.7: Fix GroupTransformations.java
- [ ] Verify no duplicate element creation

### Task 5.8: Fix DataFieldTransformations.java
- [ ] Verify `ctx.equivalentDiscriminated()` usage for EnumerationMemberOption

## Phase 6: Structure/Type Transformations

### Task 6.1: Fix ClassTransformations.java
- [ ] Verify guard conditions match ETL `isGenerated()` check
- [ ] Ensure 133 ClassTypes are created (currently 115)

### Task 6.2: Fix DataFeatureTransformations.java
- [ ] Verify guard conditions match ETL patterns
- [ ] Verify `CloneAttributeType` rule uses `equivalentDiscriminated()`

### Task 6.3: Fix RelationFeatureTransformations.java
- [ ] Verify guard conditions match ETL patterns
- [ ] Verify `CloneRelationType` rule uses `equivalentDiscriminated()`

### Task 6.4: Fix TypeTransformations.java
- [ ] Verify type transformations match ETL output count

## Phase 7: Navigation Transformations

### Task 7.1: Fix NavigationTransformations.java
- [ ] Verify no duplicate element creation

## Phase 8: Operation Transformations

### Task 8.1: Fix OperationTransformations.java
- [ ] Verify `CloneOperationType` rule uses `equivalentDiscriminated()`
- [ ] Ensure OperationParameterType creation is consistent

## Phase 9: Testing and Validation

### Task 9.1: Run RackInspect Benchmark
- [ ] Run `RackInspectBenchmarkTest`
- [ ] Verify element counts match:
  - ETL: 23,500
  - Zeta: Target 23,500 (currently 26,384)

### Task 9.2: Validate Element Count by Type
- [ ] Compare type-by-type counts
- [ ] Document remaining discrepancies

### Task 9.3: Validate XMI IDs
- [ ] Verify XMI ID patterns match between ETL and Zeta
- [ ] Sample check ActionDefinition IDs contain rule names

### Task 9.4: Run Full Test Suite
- [ ] Run all tests with TransformationMode.ETL
- [ ] Run all tests with TransformationMode.ZETA
- [ ] Compare results

## Phase 10: ZETA Framework Status

All ZETA framework issues have been resolved in version `1.0.0.20251229_094824_87e068de`:

- [x] `equivalentDiscriminated()` - Working correctly
- [x] `@Lazy` rules caching - Working correctly
- [x] `@Extends` mechanism - Fixed and working correctly

No framework bug reports needed.

## Phase 11: Investigation Findings (2025-12-29)

### CORRECTED: ZETA Rule Resolution IS Global

After in-depth analysis of the ZETA framework source code, the initial hypothesis was **WRONG**. Rules ARE registered globally and CAN be accessed across transformation contexts.

#### ZETA Framework Rule Resolution Mechanism

**TransformationRegistry** (`judo-zeta/transformation-core`):
- `rulesByName` - **GLOBAL** map of rule name → descriptor (all rules accessible by name)
- `rulesBySourceType` - map of source type → list of rules (for greedy matching)
- `getRuleByName(name)` - returns from the GLOBAL `rulesByName` map

**TransformationContext**:
- `equivalent(source, targetType)` - finds rules via `getRulesForSource()` + type matching
- `equivalent(source, ruleName)` - uses **GLOBAL** `getRuleByName(ruleName)`
- `equivalentDiscriminated(source, targetType, ruleName, discriminator)` - uses **GLOBAL** `getRuleByName(ruleName)`

**TransformRuleDescriptor**:
- `appliesTo(source)` - for `@Lazy` rules: `sourceType.isInstance(source)` (kind-of semantics)
- `evaluateGuard()` - evaluates guard at invocation time

**Key Finding**: The `@TransformationContext` annotation defines default source/target types, but ALL rules go into the global `rulesByName` map and can be accessed from anywhere.

#### Why Previous Attempt Failed

The issue was NOT with ZETA's rule scoping. Possible root causes:

1. **Guard Condition Failure**: The guard methods might have failed for the source element
2. **Source Type Mismatch**: For @Lazy rules, `sourceType.isInstance(source)` must return true
3. **Rule Name Mismatch**: The exact rule name must match
4. **Null Return**: The rule might have returned null (e.g., container not found)
5. **Registration Order**: The transformation class with lazy rules might not have been registered before use

#### Verification Needed

To properly implement the `equivalentDiscriminated()` approach:

1. **Verify rule registration**: Ensure the transformation class is registered in `Esm2UiZetaTransformation.registerTransformations()`
2. **Check guard conditions**: Ensure guards pass for the specific source element
3. **Debug with logging**: Add logging to see if rules are found and guards evaluated
4. **Test incrementally**: Start with a single rule/action pair before scaling up

### Attempted Approaches (Need Revisiting)

Previous attempts failed, but the root cause may not have been framework limitations:

1. **Add @Lazy ActionDefinition rules to existing transformation classes**
   - Result: ActionDefinition was NULL
   - Likely cause: Guard failure, registration order, or container lookup failure

2. **Create separate ActionDefinition transformation class**
   - Result: Rules not found
   - Likely cause: Class not registered in `Esm2UiZetaTransformation.registerTransformations()`

3. **Create shared utility class**
   - Result: Same failure
   - Likely cause: Same as above - rules not accessible because class not registered

### Current State

- All experimental changes have been reverted to the original state
- Tests pass with the current implementation
- Benchmark shows ZETA produces ~3133 more elements than ETL

### Recommended Next Steps

1. **Option A**: Re-attempt with proper debugging
   - Add debug logging to `TransformationContext.equivalentDiscriminated()`
   - Verify rules are registered: check `registry.getRuleByName()` returns non-null
   - Verify guards pass: add logging to guard methods
   - Ensure new transformation classes are registered in `Esm2UiZetaTransformation`

2. **Option B**: Use a simpler sharing pattern
   - Create ActionDefinitions in one @Greedy rule
   - Reference them from other rules using `ctx.equivalent(source, ActionDefinitionType.class)`
   - This avoids the complexity of discriminated lookups

3. **Option C**: Accept the discrepancy
   - Document that ZETA produces slightly more elements due to different creation patterns
   - Ensure functional equivalence even if element counts differ

## Completion Criteria

- [ ] RackInspect benchmark shows identical element counts between ETL and Zeta
- [ ] All XMI IDs in Zeta output follow ETL patterns
- [ ] No inline `ctx.createTarget()` for shared ActionDefinitions
- [ ] All missing transformation rules implemented
- [ ] Full test suite passes with both ETL and Zeta modes
