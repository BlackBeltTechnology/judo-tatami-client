## Context

The ETL file `operationFormTableTableOperationCall.etl` defines 6 rules for `OperationForm → UI` transformations. Three of them create ActionDefinition objects (`ParameterlessCallOperationActionDefinition`, `OpenOperationInputFormActionDefinition`, `OpenOperationInputSelectorActionDefinition`). These 3 rules are `@lazy @greedy` without guards.

The Button rule (`OperationFormTableNonBulkCallOperationButton`) that consumes these ActionDefinitions has a guard (`isNonBulkTableOperation`). When `@greedy` fires the ActionDefinition rules for ALL OperationForms, only those in non-bulk TableOperations get consumed. The rest become orphans at `Resource.contents`.

The ZETA implementation mirrors this exactly — same missing guards, same orphan behavior. The existing dual test `testBugF_orphanNonBulkCallActionDefinition` passes (both engines agree).

## Goals / Non-Goals

**Goals:**
- Add guard to 3 ETL rules to prevent orphan ActionDefinition creation
- Add matching `@Guard` to 3 ZETA rules for parity
- Both engines produce identical output after fix
- Existing dual test continues to pass

**Non-Goals:**
- Fixing other potential orphan patterns in other rule files
- Changing discriminated consumer behavior (these create independent objects)
- Adding `@Detached` annotation (guard is the correct fix since we prevent creation entirely)

## Decisions

### Decision: Reuse existing `isNonBulkTableOperation` guard
The ZETA `OperationFormTableTableOperationCallTransformations.java` already has `isNonBulkTableOperation()` guard method used by the Button rule. Reuse this same guard for the 3 ActionDefinition rules. In ETL, add an equivalent inline guard expression.

**Alternative considered:** Adding `@Detached` to ZETA rules — rejected because (a) it would only fix ZETA, not ETL, and (b) the root cause is that the rules shouldn't fire at all for non-matching OperationForms.

### Decision: ETL guard uses eContainer check
ETL guard condition: `guard: s.eContainer().isKindOf(ESM!esm::ui::TableOperation) and s.eContainer().eContainingFeature().name == "tableOperations" and not s.eContainer().isBulk`

This matches the existing ZETA `isNonBulkTableOperation()` logic exactly.

## Risks / Trade-offs

- [Risk: Guard might be too restrictive] → Mitigated by verifying that the only non-discriminated consumer is the Button rule which already has the same guard. Discriminated consumers are independent.
- [Risk: ETL guard syntax error] → Mitigated by running the dual test which exercises both engines.
