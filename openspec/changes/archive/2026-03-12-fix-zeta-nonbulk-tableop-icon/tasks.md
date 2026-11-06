## 1. Fix TransferObjectTableTransformations

- [x] 1.1 Add `hasIcon` guard before `equivalentDiscriminated` for `OperationFormTableNonBulkCallOperationButtonIcon` in `TransferObjectTableTransformations` (~line 1794): wrap the icon call with `if (operationForm.getIconName() != null && !operationForm.getIconName().isEmpty())`

## 2. Fix TabularReferenceFieldTableTransformations

- [x] 2.1 Add `hasIcon` guard before `equivalentDiscriminated` for `OperationFormTableNonBulkCallOperationButtonIcon` in `TabularReferenceFieldTableTransformations` (~line 920): same guard pattern as above

## 3. Enable and verify PROB-4 dual test

- [x] 3.1 Remove `@Disabled` from `testProb04_orphanNonBulkCallActionDefinition` in `Esm2UiExternalDiffTest.java`
- [x] 3.2 Run `testProb04_orphanNonBulkCallActionDefinition` — verify it passes GREEN
