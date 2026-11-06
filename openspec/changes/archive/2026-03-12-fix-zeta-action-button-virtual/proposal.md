## Why

Zeta's `ActionButtonTransformations` is missing the `VIRTUAL` action branch, causing ETL and Zeta outputs to diverge: buttons with `action=VIRTUAL` get no `actionDefinition` and no `buttonStyle` in Zeta, while ETL correctly sets `CustomActionDefinition(actionName="VIRTUAL")` and `buttonStyle="contained"`. Additionally, the PROB-1 test was a false alarm (passes already) and PROB-4's mini-model needs a builder fix before it can test the real Zeta behavior.

## What Changes

- **Add** `ActionButtonVirtualActionDefinition` `@Lazy` transform rule in `ActionButtonTransformations.java`
- **Fix** `actionButtonVisualElement()` `else` block to handle `Action.VIRTUAL` (set `actionDefinition` + `buttonStyle="contained"`)
- **Remove** the orphaned `ActionButtonCustomActionDefinition` rule (no corresponding ETL rule, unused)
- **Remove** `@Disabled` from `testProb01_createOpenActionMissing` (test actually passes — false alarm)
- **Fix** `buildNonBulkTableOperationModel()` builder: add `.withOperation(doAction)` to `TableOperationBuilder` so ETL can resolve the operation reference
- **Re-verify** PROB-4 after builder fix and either remove `@Disabled` (if passes) or keep with updated failure description

## Capabilities

### New Capabilities
- `virtual-action-button`: VIRTUAL ActionButton generates correct `CustomActionDefinition` and `buttonStyle` in Zeta output

### Modified Capabilities
<!-- none — no spec-level requirement changes, pure bug fix -->

## Impact

- `ActionButtonTransformations.java` — add rule, fix else-block, remove orphan
- `Esm2UiExternalDiffTest.java` — remove @Disabled from PROB-1
- `TestModelBuilders.java` — fix PROB-4 builder (add `.withOperation(doAction)`)
- Dual test `testProb03_virtualActionButton` becomes GREEN after the fix
