## MODIFIED Requirements

### Requirement: BooleanTypeCheckbox guard excludes SWITCH
The `BooleanTypeCheckbox` rule guard SHALL exclude DataFields with `booleanWidget == BooleanWidget#SWITCH` in addition to the existing exclusion of `BooleanWidget#COMBO`. This prevents Checkbox from being generated when SWITCH is the intended widget.

#### Scenario: Boolean field with SWITCH does not produce Checkbox
- **WHEN** an ESM DataField has a BooleanType data feature and `booleanWidget` set to `SWITCH`
- **THEN** the `BooleanTypeCheckbox` rule SHALL NOT fire for this element

#### Scenario: Boolean field with COMBO still does not produce Checkbox
- **WHEN** an ESM DataField has a BooleanType data feature and `booleanWidget` set to `COMBO`
- **THEN** the `BooleanTypeCheckbox` rule SHALL NOT fire for this element (existing behavior unchanged)

#### Scenario: Boolean field with undefined widget still produces Checkbox
- **WHEN** an ESM DataField has a BooleanType data feature and `booleanWidget` is undefined
- **THEN** the `BooleanTypeCheckbox` rule SHALL fire and produce a Checkbox (existing behavior unchanged)
