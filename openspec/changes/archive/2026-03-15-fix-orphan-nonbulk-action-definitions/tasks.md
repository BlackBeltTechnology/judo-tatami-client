## 1. Add guard to ETL rules

- [x] 1.1 Add `guard: s.eContainer().isKindOf(ESM!esm::ui::TableOperation) and s.eContainer().eContainingFeature().name == "tableOperations" and not s.eContainer().isBulk` to `OperationFormTableNonBulkCallActionDefinition` rule in `operationFormTableTableOperationCall.etl`
- [x] 1.2 Add the same guard to `OperationFormTableNonBulkOpenPageUnmappedInputActionDefinition` rule
- [x] 1.3 Add the same guard to `OperationFormTableNonBulkMappedInputCallSelectorOpenPageActionDefinition` rule

## 2. Add guard to ZETA rules

- [x] 2.1 Add `@Guard(method = "isNonBulkTableOperation")` to `tableNonBulkCallActionDefinition()` in `OperationFormTableTableOperationCallTransformations.java`
- [x] 2.2 Add `@Guard(method = "isNonBulkTableOperation")` to `tableNonBulkOpenPageUnmappedInputActionDefinition()`
- [x] 2.3 Add `@Guard(method = "isNonBulkTableOperation")` to `tableNonBulkMappedInputCallSelectorOpenPageActionDefinition()`

## 3. Verify

- [x] 3.1 Run `Esm2UiExternalDiffTest#testBugF_orphanNonBulkCallActionDefinition` — must pass (ETL/ZETA parity)
- [x] 3.2 Run full `Esm2UiExternalDiffTest` — all tests must pass
