# Boolean Switch Widget

## Overview

Transforms ESM `DataField` with `booleanWidget == BooleanWidget#SWITCH` and a `BooleanType` data type to a `UI!Switch` widget.

## Requirements

### Requirement: BooleanWidget SWITCH transformation

The transformation SHALL map ESM DataField with `booleanWidget == BooleanWidget#SWITCH` and a BooleanType data type to a `UI!Switch` widget.

- Switch SHALL be added to parent container's `children`
- Switch SHALL have its visual properties, icon, and attributeType set
- XMI ID pattern: `actorType.name + "/(esm/" + s.getId() + ")/BooleanTypeSwitch"`

#### Scenario: SWITCH produces Switch widget
- **WHEN** an ESM `DataField` has `booleanWidget == BooleanWidget#SWITCH` and a `BooleanType` attribute
- **THEN** the transformation SHALL produce a `UI!Switch` (not `Checkbox` or `TrinaryLogicCombo`)

### Requirement: BooleanWidget SWITCH test coverage

Test `testBooleanSwitchWidget()` in `Esm2UiVisualElementTest` SHALL verify that `BooleanWidget.SWITCH` produces a `UI!Switch`.
