## Why

The ESM and UI metamodels have been updated with new features: `ActionGroup` now supports `isFloatingActionButton` and `alignment` properties, `ActionButton` gained a new `VIRTUAL` action type for custom frontend buttons, `BooleanWidget` added a `SWITCH` variant, and `DataColumn` can now reference relations (not just data features). The transformation layer must be updated to propagate these new metamodel features from ESM to UI.

## What Changes

### Transformation Rules
- **ButtonGroup alignment & FAB**: Transform `ActionGroup.isFloatingActionButton` → `ButtonGroup.isFab` and `ActionGroup.alignment` (ActionGroupAlignment enum) → `ButtonGroup.alignment` (Alignment enum) in `buttonGroup.etl`
- **VIRTUAL ActionButton**: Add transformation rule for the new `Action#VIRTUAL` enum literal in `actionButton.etl`, producing a `CustomActionDefinition` with `actionName="VIRTUAL"` for custom frontend-implemented buttons
- **ActionButton in ActionGroup placement**: When an `ActionButton` is a child of `ActionGroup` (via `actions`), place it in `ButtonGroup.buttons` instead of parent `children` — matching existing `OperationForm` behavior
- **BooleanWidget SWITCH**: Add new `BooleanTypeSwitch` rule in `dataField.etl` mapping `BooleanWidget#SWITCH` → UI `Switch` widget, update `BooleanTypeCheckbox` guard to exclude SWITCH
- **TableColumnFilter guard**: Add `s.dataFeature.isDefined()` guard to `TableColumnFilter` rule in `column.etl` to prevent NPE on relation-only columns

### Test Cases
- **ActionGroup tests** (`Esm2UiVisualElementTest`): Add test for ActionGroup with `isFloatingActionButton=true` and `alignment` set — verify generated ButtonGroup has `isFab` and correct `alignment` value. Add test for ActionGroup containing mixed `ActionButton` (VIRTUAL) and `OperationForm` children — verify all are placed as `buttons` in the ButtonGroup.
- **VIRTUAL ActionButton test** (`Esm2UiVisualElementTest`): Add VIRTUAL ActionButton to the existing action button test — verify it produces a `CustomActionDefinition` with `actionName="VIRTUAL"` and `buttonStyle="contained"`.
- **BooleanWidget SWITCH test** (`Esm2UiVisualElementTest`): Add DataField with `BooleanWidget.SWITCH` — verify it produces a `UI!Switch` widget (not Checkbox or TrinaryLogicCombo).
- **SimpleOrderModel update**: Extend the shared fixture to include an ActionGroup with `isFloatingActionButton`, `alignment`, and mixed actions (OperationForm + ActionButton with VIRTUAL), plus a boolean field with `BooleanWidget.SWITCH`, so integration tests cover the new features.

## Capabilities

### New Capabilities

- `button-group-layout`: ButtonGroup alignment and floating action button (FAB) support in transformation
- `virtual-action-button`: VIRTUAL action type for ActionButton enabling custom frontend code buttons
- `boolean-switch-widget`: BooleanWidget SWITCH variant mapped to UI Switch widget

### Modified Capabilities

- `ui-widgets`: BooleanTypeCheckbox guard updated to exclude SWITCH
- `tables`: TableColumnFilter rule needs null-safety guard for relation-only columns

## Impact

- **ETL files modified**: `buttonGroup.etl`, `actionButton.etl`, `dataField.etl`, `column.etl`
- **EOL files modified**: `visualElement.eol` (new alignment enum mapping helper)
- **No new ETL files** — all changes fit in existing modules
- **Test files modified**: `Esm2UiVisualElementTest.java` (new test methods), `SimpleOrderModel.java` (extended fixture)
- **Source types**: `ESM!esm::ui::ActionGroup`, `ESM!esm::ui::ActionButton`, `ESM!esm::ui::DataField`, `ESM!esm::ui::DataColumn`
- **Target types**: `UI!ui::ButtonGroup`, `UI!ui::Button`, `UI!ui::CustomActionDefinition`, `UI!ui::Switch`, `UI!ui::Filter`
- **No breaking changes** — all additions are backward-compatible (new defaults match old behavior)
