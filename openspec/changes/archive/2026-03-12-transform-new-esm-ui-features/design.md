## Context

The ESM and UI metamodels have been updated upstream with new features. The transformation layer in `judo-tatami-esm2ui` must be updated to map these new ESM concepts to corresponding UI model elements. All changes affect ETL rules in the `transformations/ui/modules/ui/` directory. No new files are needed — existing ETL modules cover the relevant domains.

Current state of affected files:
- `buttonGroup.etl`: Single `@greedy` rule `ButtonGroupVisualElement` — maps `ActionGroup` → `ButtonGroup` but does not handle `isFloatingActionButton` or `alignment`
- `actionButton.etl`: `@greedy` rule `ActionButtonVisualElement` + `@lazy` rules for SUBMIT/CANCEL — no VIRTUAL support, no ActionGroup-aware placement
- `dataField.etl`: Boolean rules for COMBO → TrinaryLogicCombo, everything else → Checkbox — no SWITCH handling
- `column.etl`: `TableColumnFilter` rule unconditionally accesses `s.dataFeature.getMember()` — will NPE on relation-only columns

## Goals / Non-Goals

**Goals:**
- Map all new ESM metamodel features to their UI counterparts
- Maintain backward compatibility (existing models produce identical output)
- Follow existing ETL patterns and conventions

**Non-Goals:**
- Multi-level ActionGroup nesting (reality is 2-level: ActionGroup → ActionButton/OperationForm)
- New test infrastructure — existing test patterns and base classes sufficient
- New test fixture classes — extend existing `SimpleOrderModel` and `Esm2UiVisualElementTest`

## Decisions

### 1. ButtonGroup: `isFab` and `alignment` mapping

**Pattern**: `@greedy` rule modification (existing `ButtonGroupVisualElement`)

**Approach**: Add two property mappings to the existing rule body:
```
t.isFab = s.isFloatingActionButton;
t.alignment = s.getUiActionGroupAlignment();
```

The alignment enum mapping requires a helper since ESM `ActionGroupAlignment` (4 values) maps to UI `Alignment` (9 values). A new `@cached` EOL operation `getUiActionGroupAlignment()` on `ESM!esm::ui::ActionGroup` will handle the mapping by name match:
- `TOP_LEFT` → `UI!ui::Alignment#TOP_LEFT`
- `TOP_RIGHT` → `UI!ui::Alignment#TOP_RIGHT`
- `BOTTOM_LEFT` → `UI!ui::Alignment#BOTTOM_LEFT`
- `BOTTOM_RIGHT` → `UI!ui::Alignment#BOTTOM_RIGHT`

**Why helper operation**: The enum values differ in ordinal position between ESM and UI. Name-based switch is the standard pattern used elsewhere (e.g., `getCheckboxSelection()` in `visualElement.eol`).

**Affected EOL file**: New operation added to `visualElement.eol` (where similar enum mapping operations live, e.g., `getCheckboxSelection`, `getTableRepresentation`).

### 2. ActionButton: VIRTUAL action type

**Pattern**: New `@lazy` rule + `@greedy` rule modification

**New rule**: `ActionButtonVirtualActionDefinition`
- Source: `ESM!esm::ui::ActionButton`
- Target: `UI!ui::CustomActionDefinition`
- Guard: `s.action == ESM!esm::ui::Action#VIRTUAL and s.getTransferObjectType().isGenerated()`
- XMI ID: `actorType.name + "/(esm/" + s.getId() + ")/ActionButtonVirtualActionDefinition"`
- Sets `actionName = "VIRTUAL"` — signals to frontend code generators that this is a custom-implemented button

**Modified rule**: `ActionButtonVisualElement`
- Add VIRTUAL branch: set `t.actionDefinition = s.equivalent("ActionButtonVirtualActionDefinition")` and `t.buttonStyle = "contained"`
- Add ActionGroup-aware placement: when `s.eContainer.isTypeOf(ESM!esm::ui::ActionGroup)`, use `s.eContainer.uiContainer().buttons.add(t)` instead of `s.eContainer.uiContainer().children.add(t)`. This matches the existing pattern in `operationForm.etl` line 40-41.

**Position tracking**: `__pos.put(t, __pos.get(s) ?: 0)` — already present, no change needed.

### 3. BooleanWidget: SWITCH → Switch

**Pattern**: New `@greedy` rule + guard modification

**New rule**: `BooleanTypeSwitch`
- Source: `ESM!esm::ui::DataField`
- Target: `UI!ui::Switch`
- Extends: `AbstractDataFieldVisualElement`
- Guard: `s.getTransferObjectType().isGenerated() and not s.dataFeature.getMember().isQuery and s.dataFeature.getMember().getDataType().isTypeOf(ESM!esm::type::BooleanType) and s.booleanWidget == ESM!esm::ui::BooleanWidget#SWITCH`
- XMI ID: `actorType.name + "/(esm/" + s.getId() + ")/BooleanTypeSwitch"`
- Adds to container children, sets tooltip if present

**Modified rule**: `BooleanTypeCheckbox` guard updated:
- From: `s.booleanWidget.isUndefined() or s.booleanWidget <> ESM!esm::ui::BooleanWidget#COMBO`
- To: `s.booleanWidget.isUndefined() or (s.booleanWidget <> ESM!esm::ui::BooleanWidget#COMBO and s.booleanWidget <> ESM!esm::ui::BooleanWidget#SWITCH)`

### 4. TableColumnFilter: null-safety guard

**Pattern**: Guard condition addition

**Modified rule**: `TableColumnFilter` — add `s.dataFeature.isDefined()` to the guard or as an early-return condition.

Simplest approach: wrap the body in `if (s.dataFeature.isDefined())` since the rule is `@lazy @greedy` and the filter won't be added to tables anyway (callers already check `col.attributeType.isDefined()`). But adding a proper guard is cleaner:

```
guard: not s.eContainer.userDefinedFilters() and s.dataFeature.isDefined()
```

### 5. Test Strategy

**Approach**: Extend existing test files, no new test classes.

**`Esm2UiVisualElementTest.java`** — add new test methods:

1. **`testActionGroupFabAndAlignment()`**: Build an ActionGroup with `isFloatingActionButton=true` and `alignment=ActionGroupAlignment.TOP_LEFT` on a TransferObjectView. Transform and assert the generated ButtonGroup has `isFab=true` and `alignment=Alignment.TOP_LEFT`.

2. **`testVirtualActionButton()`**: Add `ActionButton` with `Action.VIRTUAL` alongside the existing SUBMIT/CANCEL tests. Assert it produces a `CustomActionDefinition` with `actionName="VIRTUAL"` and `buttonStyle="contained"`.

3. **`testActionButtonInActionGroup()`**: Build an ActionGroup containing both an `ActionButton(VIRTUAL)` and an `OperationForm`. Transform and assert both appear as `buttons` in the generated ButtonGroup (not in `children`).

4. **`testBooleanSwitchWidget()`**: Add a DataField with `BooleanWidget.SWITCH` on a BooleanType attribute. Transform and assert it produces a `UI!Switch` instance (not Checkbox).

**`SimpleOrderModel.java`** — extend fixture:
- Add an ActionGroup on one of the existing views/forms with `isFloatingActionButton=true`, `alignment=ActionGroupAlignment.TOP_RIGHT`, containing a VIRTUAL ActionButton and an OperationForm
- Add a boolean attribute with `BooleanWidget.SWITCH` to exercise the Switch transformation in integration tests

**Test pattern**: All tests follow the existing convention:
```java
// Build ESM model programmatically
// Call transform()
// Query with allUi(Type.class).filter(...)
// Assert properties with assertEquals/assertTrue
```

## Risks / Trade-offs

- **Enum mapping brittleness** → If UI `Alignment` enum changes, the helper operation needs updating. Mitigated by using explicit name-based mapping (not ordinal).
- **VIRTUAL button style** → Using `"contained"` as default buttonStyle for VIRTUAL. If frontend needs different styling, this can be adjusted later without breaking changes.
- **ActionButton in ActionGroup** → The placement logic branch (`isTypeOf ActionGroup` check) adds a conditional. If ActionButton appears in unexpected containers in the future, the else branch (children.add) still works as fallback.
