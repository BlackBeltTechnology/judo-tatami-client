# Operation Transformation

## Overview

Transforms ESM operations and their parameters into UI operation types, call actions, and parameter pages.

## Operation Transformation

**ETL:** `modules/operation/operation.etl`

### Rules

| Rule | Type | Purpose |
|------|------|---------|
| `AbstractOperationType` | @abstract | Base rule mapping operation type (MAPPED/STATIC) |
| `OperationType` | rule | Main rule, added to ClassType.operations |
| `CloneOperationType` | @lazy @greedy | Cloned for cross-class operation mapping |

### Properties Mapped

- `operationType` -- MAPPED or STATIC
- Input/Output parameter references
- Operation name and metadata

## Parameter Transformation

**ETL:** `modules/operation/parameter.etl`

### Rule: Parameter mapping

- **From:** `ESM!OperationParameter`
- **To:** `UI!OperationParameterType`
- Tracks `isCollection`, `isOptional` flags
- Maps parameter types (input, output, fault)

## Operation Form Transformation

**ETL:** Multiple files in `modules/ui/operationForm*.etl`

### Operation Form Rules (15+ rules)

| ETL File | Purpose |
|----------|---------|
| `operationForm.etl` | Main operation form: buttons, call actions, navigation |
| `operationFormInput.etl` | Input parameter form pages |
| `operationFormOutput.etl` | Output display pages |
| `operationFormTableRow.etl` | Row-level operations in tables |
| `operationFormTableTableOperationCall.etl` | Table-level bulk operations |
| `operationFormTableBulkOperationCall.etl` | Bulk operation action definitions |
| `operationFormCallOperationSelector.etl` | Selector pages for operation inputs |
| `operationFormConfirmation.etl` | Confirmation dialogs |

### Key Generated Elements

- `CallOperationActionDefinition` -- action to invoke the operation
- `OperationFormVisualElement` -- button in forms/tables
- `OperationFormCallButton` -- button widget
- `PostCallAccessNavigation` -- navigation after operation completes
- Input/Output `PageDefinition` -- pages for parameter forms
- `Confirmation` -- confirmation message mapping

### Helper Operations (`operations/esm/operation/operation.eol`)

- `hasInputParameter()`, `hasOutputParameter()`, `hasQueryParameters()`
- `mapParameterTypes()` -- maps parameters to target ClassType
- `mapOperationType()` -- maps operation to UI data type

## Page Generation for Parameters

Parameter pages are generated based on cardinality and type:
- **Collection input** -- TABLE page with selector
- **Single input** -- VIEW/FORM page
- **Collection output** -- TABLE page
- **Single output** -- VIEW page

## Operation Inheritance

- Abstract operations in parent classes are inherited by concrete classes
- `InheritedOperationReference` links to parent operation definition
- `CloneOperationType` creates copies when mapping across class hierarchies

## Tests

- `Esm2UiOperationsTest.testCallOperationActions()` -- operation invocation and parameters
- `Esm2UiDataTest.testCreateOperationType()` -- operation type with parameters
- `Esm2UiDataTest.testCreateOperationTypeFromAbstract()` -- abstract operation inheritance
- `Esm2UiPageDefinitionTest.testCreateParameterPages()` -- parameter page generation
