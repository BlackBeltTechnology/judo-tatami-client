## ADDED Requirements

### Requirement: BooleanWidget SWITCH transformation
The transformation SHALL map ESM DataField with `booleanWidget == BooleanWidget#SWITCH` and a BooleanType data type to a `UI!Switch` widget.

#### Scenario: Boolean field with SWITCH widget
- **WHEN** an ESM DataField has a BooleanType data feature and `booleanWidget` set to `SWITCH`
- **THEN** the transformation SHALL create a `UI!Switch` visual element
- **AND** the Switch SHALL be added to its parent container's `children`
- **AND** the Switch SHALL have its visual properties, icon, and attributeType set
- **AND** the XMI ID SHALL follow the pattern `actorType.name + "/(esm/" + s.getId() + ")/BooleanTypeSwitch"`

#### Scenario: Boolean field without widget specified still produces Checkbox
- **WHEN** an ESM DataField has a BooleanType data feature and `booleanWidget` is undefined
- **THEN** the transformation SHALL still create a `UI!Checkbox` (existing behavior unchanged)

### Requirement: BooleanWidget SWITCH test coverage
Unit tests SHALL verify that `BooleanWidget.SWITCH` produces a `UI!Switch` widget.

#### Scenario: Test SWITCH boolean field produces Switch widget
- **WHEN** a test builds an ESM DataField with `BooleanWidget.SWITCH` on a BooleanType attribute in a TransferObjectForm and runs `transform()`
- **THEN** the generated UI model SHALL contain a `Switch` instance for that field (not a Checkbox or TrinaryLogicCombo)
- **AND** this test SHALL be implemented as `testBooleanSwitchWidget()` in `Esm2UiVisualElementTest`
