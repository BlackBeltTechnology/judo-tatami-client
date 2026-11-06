## Why

Three `@lazy @greedy` ETL rules in `operationFormTableTableOperationCall.etl` have no guard conditions. When triggered, `@greedy` creates ActionDefinition objects for ALL OperationForm instances — including those inside bulk TableOperations. Only non-bulk OperationForms have their ActionDefinitions consumed by `Button.actionDefinition` (containment reference). The rest remain orphaned at `Resource.contents` root level in both ETL and ZETA. These orphans are unreferenced (verified: discriminated consumers create independent objects).

## What Changes

- Add guard conditions to 3 ETL rules (`OperationFormTableNonBulkCallActionDefinition`, `OperationFormTableNonBulkOpenPageUnmappedInputActionDefinition`, `OperationFormTableNonBulkMappedInputCallSelectorOpenPageActionDefinition`) so they only fire for non-bulk TableOperation OperationForms
- Add matching `@Guard` annotations to the corresponding 3 ZETA rules in `OperationFormTableTableOperationCallTransformations.java`
- Existing dual test `testBugF_orphanNonBulkCallActionDefinition` validates parity

## Capabilities

### New Capabilities
- `nonbulk-guard-fix`: Add guard conditions to 3 ActionDefinition rules in both ETL and ZETA to prevent orphan element creation

### Modified Capabilities

## Impact

- `judo-tatami-esm2ui/src/main/epsilon/transformations/ui/modules/ui/operationFormTableTableOperationCall.etl` — add guard to 3 rules
- `judo-tatami-esm2ui/src/main/java/.../OperationFormTableTableOperationCallTransformations.java` — add `@Guard` to 3 rules
- No breaking changes — orphan elements were unreferenced; removing them changes no behavior
