# UI Widget Generation

## Overview

Transforms ESM UI element definitions (DataField, Container, Group, etc.) into concrete UI widgets. The widget transformation is data-type-aware, producing specific input widgets based on the attribute's type.

## Data Field Widgets

**ETL:** `modules/ui/dataField.etl`

Maps `ESM!DataField` to specific UI input widgets based on the field's data type:

| ESM Type | UI Widget | ETL Rule |
|----------|-----------|----------|
| BinaryType | `BinaryTypeInput` | `BinaryTypeInput` |
| BooleanType (ternary) | `TrinaryLogicCombo` | `BooleanTypeTrinaryLogicCombo` |
| BooleanType (switch) | `Switch` | `BooleanTypeSwitch` |
| BooleanType (binary) | `Checkbox` | `BooleanTypeCheckbox` |
| DateType | `DateInput` | `DateTypeInput` |
| EnumerationType (radio) | `EnumerationRadio` | `EnumerationTypeRadio` |
| EnumerationType (combo) | `EnumerationCombo` | `EnumerationTypeCombo` |
| EnumerationType (toggle) | `EnumerationToggleButtonbar` | `EnumerationTypeToggleButtonbar` |
| MeasuredType | `NumericInput` | `MeasuredTypeInput` |
| NumericType | `NumericInput` | `NumericTypeVisualInput` |
| PasswordType | `PasswordInput` | `PasswordTypeInput` |
| StringType (single-line) | `TextInput` | `StringTypeTextInput` |
| StringType (multi-line) | `TextArea` | `StringTypeTextArea` |
| StringType (formatted) | `Formatted` | `StringTypeFormatted` |
| TimestampType | `DateTimeInput` | `TimestampTypeDateTimeInput` |
| TimeType | `TimeInput` | `TimeTypeTimeInput` |

All rules are `@greedy` -- they fire automatically when the guard matches. `BooleanTypeCheckbox` guard excludes both `COMBO` and `SWITCH` variants; `BooleanTypeSwitch` only fires when `booleanWidget == BooleanWidget#SWITCH`.

## Layout Widgets

### Container (`container.etl`)
- Transforms ESM containers to UI Flex containers
- Handles orientation (horizontal/vertical)
- Manages position tracking

### Group (`group.etl`)
- Groups related fields with label/border
- Collapsible groups

### Column (`column.etl`)
- Column layout within containers
- Width configuration (col span)
- Recently extended with relation feature support (JNG-6266)

### Tab Bar (`tabBar.etl`)
- Tab navigation within containers
- Tab ordering and labeling

### Divider (`divider.etl`)
- Visual separator between fields

### Placeholder (`placeholder.etl`)
- Empty space placeholder

### Text Field (`textField.etl`)
- Static text display

## Action Buttons

**ETL:** `modules/ui/actionButton.etl`

- Transforms `ESM!OperationForm` action buttons
- Maps to `UI!Button` with icons and labels

### Button Groups (`buttonGroup.etl`)

- Groups related buttons (e.g., form actions)
- Behaviour action groups on PageContainers

## Icons

**ETL:** `modules/ui/icon.etl`

- Maps ESM icon specifications to UI icons
- Post-processing in `addMissingIcons()` ensures consistency

## Helper Operations

### ESM UI Helpers (`operations/esm/ui/*.eol`)

| File | Key Operations |
|------|---------------|
| `container.eol` | `isQueryComponent()`, `getAllOperationForms()`, `getAllTabularReferenceFields()`, `isInCard()` |
| `dataField.eol` | Data field query/filter helpers |
| `dialogSize.eol` | Dialog size mapping |
| `placement.eol` | Widget placement/positioning |
| `visualElement.eol` | Visual element queries |

### UI Helpers (`operations/ui/*.eol`)

| File | Key Operations |
|------|---------------|
| `visualElement.eol` | UI visual element helpers |
| `labeledElement.eol` | Label/text helpers |
| `pageContainer.eol` | `getBehaviourActionGroup()`, layout helpers |

## Tests

- `Esm2UiVisualElementTest` -- button creation from ActionButton
- `Esm2UiLabelTest` -- label and icon combinations
- `Esm2UiTableTest` -- table configuration (small tables, representation, etc.)
