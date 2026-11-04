## 1. Fix ActionButtonTransformations (PROB-3)

- [x] 1.1 Remove the orphaned `ActionButtonCustomActionDefinition` rule (no ETL counterpart, never called)
- [x] 1.2 Add `ActionButtonVirtualActionDefinition` `@Lazy` rule with guard `action == VIRTUAL`, producing `CustomActionDefinition(actionName="VIRTUAL")`, extending `AbstractVisualElementActionDefinition`
- [x] 1.3 Add `isVirtualAction` guard method mirroring `isSubmitAction`/`isCancelAction`
- [x] 1.4 Replace the `else` block in `actionButtonVisualElement()` with `else if (VIRTUAL)` branch: set `actionDefinition` via `ctx.equivalent(source, "ActionButtonVirtualActionDefinition")` and `buttonStyle = "contained"`

## 2. Fix PROB-3 regression test

- [x] 2.1 Remove `@Disabled` from `testProb03_virtualActionButton` in `Esm2UiExternalDiffTest.java`
- [x] 2.2 Run `testProb03_virtualActionButton` — verify it passes (GREEN) ✓ Also fixed `ACTION_BUTTON` constant to `"ActionButtonVisualElement"` (was `"ActionButton"`) to align XMI IDs with ETL

## 3. Resolve PROB-1 false alarm

- [x] 3.1 Remove `@Disabled` from `testProb01_createOpenActionMissing` (test already passes — false alarm confirmed)
- [x] 3.2 Update the comment on `buildRelationWithCreateSupportedModel()` to reflect it's a GREEN correctness test

## 4. Fix PROB-4 mini-model and verify Zeta behavior

- [x] 4.1 Fix `buildNonBulkTableOperationModel()`: add `.withOperation(doAction)` to `TableOperationBuilder` + change `OperationType.INSTANCE` → `OperationType.STATIC` (EVL constraint requires STATIC for non-bulk TableOperation in TransferObjectTable)
- [x] 4.2 Run `testProb04_orphanNonBulkCallActionDefinition` — STILL FAILS: real Zeta bug found. Zeta incorrectly produces an Icon (`OperationFormTableNonBulkCallOperationButtonIcon`) for the non-bulk button; ETL produces null. Kept `@Disabled` with updated failure description.
