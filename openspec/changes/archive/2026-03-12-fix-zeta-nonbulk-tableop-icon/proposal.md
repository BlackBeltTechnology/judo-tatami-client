## Why

Zeta incorrectly produces an `Icon` element for non-bulk `TableOperation` buttons in `TransferObjectTable` and `TabularReferenceField` even when the `OperationForm` has no `iconName` defined, while ETL produces `null`. The root cause is that `equivalentDiscriminated()` has a fallback to `equivalent(source, targetType)` which picks up other icon rules when the specific rule's guard fails.

## What Changes

- Add `hasIcon` guard before calling `equivalentDiscriminated` for `OperationFormTableNonBulkCallOperationButtonIcon` in `TransferObjectTableTransformations`
- Add `hasIcon` guard before calling `equivalentDiscriminated` for `OperationFormTableNonBulkCallOperationButtonIcon` in `TabularReferenceFieldTableTransformations`
- Enable `testProb04_orphanNonBulkCallActionDefinition` dual test by removing `@Disabled`

## Capabilities

### New Capabilities
- `nonbulk-tableop-button-icon-parity`: ETL/Zeta parity for non-bulk TableOperation button icon — icon is null when OperationForm has no iconName

### Modified Capabilities
<!-- none — no existing spec-level behavior changes -->

## Impact

- `TransferObjectTableTransformations.java` — non-bulk table operation button group construction
- `TabularReferenceFieldTableTransformations.java` — non-bulk table operation button group construction
- `Esm2UiExternalDiffTest.java` — PROB-4 test becomes GREEN, remove `@Disabled`
