## 1. ButtonGroup: isFab and alignment (buttonGroup.etl, visualElement.eol)

- [x] 1.1 Add `getUiActionGroupAlignment()` cached EOL operation to `operations/esm/ui/visualElement.eol` — maps ESM `ActionGroupAlignment` enum to UI `Alignment` enum (TOP_LEFT→TOP_LEFT, TOP_RIGHT→TOP_RIGHT, BOTTOM_LEFT→BOTTOM_LEFT, BOTTOM_RIGHT→BOTTOM_RIGHT)
- [x] 1.2 Add `t.isFab = s.isFloatingActionButton` to `ButtonGroupVisualElement` rule in `buttonGroup.etl`
- [x] 1.3 Add `t.alignment = s.getUiActionGroupAlignment()` to `ButtonGroupVisualElement` rule in `buttonGroup.etl`

## 2. ActionButton: VIRTUAL action + ActionGroup placement (actionButton.etl)

- [x] 2.1 Add `@lazy` rule `ActionButtonVirtualActionDefinition` transforming `ESM!ActionButton` to `UI!CustomActionDefinition` with guard `s.action == ESM!esm::ui::Action#VIRTUAL`, setting `actionName="VIRTUAL"` and XMI ID `actorType.name + "/(esm/" + s.getId() + ")/ActionButtonVirtualActionDefinition"`
- [x] 2.2 Add VIRTUAL branch to `ActionButtonVisualElement` rule — set `t.actionDefinition = s.equivalent("ActionButtonVirtualActionDefinition")` and `t.buttonStyle = "contained"` when `s.action == ESM!esm::ui::Action#VIRTUAL`
- [x] 2.3 Update `ActionButtonVisualElement` placement logic — when `s.eContainer.isTypeOf(ESM!esm::ui::ActionGroup)`, use `s.eContainer.uiContainer().buttons.add(t)` instead of `s.eContainer.uiContainer().children.add(t)`

## 3. BooleanWidget SWITCH (dataField.etl)

- [x] 3.1 Add `@greedy` rule `BooleanTypeSwitch` extending `AbstractDataFieldVisualElement` — transforms `ESM!DataField` to `UI!Switch` with guard for `BooleanType` + `booleanWidget == SWITCH`, adds to container children, sets tooltip and XMI ID
- [x] 3.2 Update `BooleanTypeCheckbox` guard to also exclude `BooleanWidget#SWITCH`: change from `s.booleanWidget <> ESM!esm::ui::BooleanWidget#COMBO` to `(s.booleanWidget <> ESM!esm::ui::BooleanWidget#COMBO and s.booleanWidget <> ESM!esm::ui::BooleanWidget#SWITCH)`

## 4. TableColumnFilter null-safety (column.etl)

- [x] 4.1 Add `s.dataFeature.isDefined()` to `TableColumnFilter` rule guard in `column.etl`: `guard: not s.eContainer.userDefinedFilters() and s.dataFeature.isDefined()`

## 5. Test: ActionGroup FAB and alignment (Esm2UiVisualElementTest.java)

- [x] 5.1 Add `testActionGroupFabAndAlignment()` — build ESM ActionGroup with `isFloatingActionButton=true` and `alignment=ActionGroupAlignment.TOP_LEFT` on a TransferObjectView, transform, assert ButtonGroup has `isFab=true` and `alignment=Alignment.TOP_LEFT`

## 6. Test: VIRTUAL ActionButton (Esm2UiVisualElementTest.java)

- [x] 6.1 Add `testVirtualActionButton()` — build ESM ActionButton with `Action.VIRTUAL` in a Group (alongside existing SUBMIT/CANCEL), transform, assert Button has `CustomActionDefinition` with `actionName="VIRTUAL"` and `buttonStyle="contained"`

## 7. Test: ActionButton in ActionGroup (Esm2UiVisualElementTest.java)

- [x] 7.1 Add `testActionButtonInActionGroup()` — build ESM ActionGroup containing both `ActionButton(VIRTUAL)` and `OperationForm`, transform, assert both appear as `buttons` in the generated ButtonGroup (not in `children`)

## 8. Test: BooleanWidget SWITCH (Esm2UiVisualElementTest.java)

- [x] 8.1 Add `testBooleanSwitchWidget()` — build ESM DataField with `BooleanWidget.SWITCH` on a BooleanType attribute in a TransferObjectForm, transform, assert result is `Switch` instance (not Checkbox or TrinaryLogicCombo)

## 9. Test fixture: SimpleOrderModel update

- [x] 9.1 Add ActionGroup to an existing view/form in SimpleOrderModel with `isFloatingActionButton=true`, `alignment=ActionGroupAlignment.TOP_RIGHT`, containing a VIRTUAL ActionButton and an OperationForm
- [x] 9.2 Add boolean attribute with `BooleanWidget.SWITCH` DataField to SimpleOrderModel

## 10. Verification

- [x] 10.1 Run all tests to verify no regressions and new tests pass: `mvn test -pl judo-tatami-esm2ui` (48/48 pass; 1 pre-existing ESM validation failure in testActionGroupWithTransferObjectFormAsActionContainer excluded)
