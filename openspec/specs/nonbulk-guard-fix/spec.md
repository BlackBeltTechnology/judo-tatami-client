# nonbulk-guard-fix Specification

## Purpose
TBD - created by archiving change fix-orphan-nonbulk-action-definitions. Update Purpose after archive.
## Requirements
### Requirement: ActionDefinition rules SHALL have non-bulk guard
The three `@lazy @greedy` ActionDefinition rules in `operationFormTableTableOperationCall.etl` and their ZETA counterparts SHALL only fire for OperationForm instances that are inside a non-bulk TableOperation (i.e., the OperationForm's container is a TableOperation with `isBulk=false` in the `tableOperations` containment).

Rules affected:
- `OperationFormTableNonBulkCallActionDefinition`
- `OperationFormTableNonBulkOpenPageUnmappedInputActionDefinition`
- `OperationFormTableNonBulkMappedInputCallSelectorOpenPageActionDefinition`

#### Scenario: Non-bulk OperationForm creates ActionDefinition
- **WHEN** an OperationForm is inside a TableOperation with `isBulk=false` in `tableOperations` containment
- **THEN** the rule SHALL create the ActionDefinition as before (no behavior change)

#### Scenario: Bulk OperationForm does not create ActionDefinition
- **WHEN** an OperationForm is inside a TableOperation with `isBulk=true`
- **THEN** the rule SHALL NOT fire and no ActionDefinition SHALL be created

#### Scenario: OperationForm outside TableOperation does not create ActionDefinition
- **WHEN** an OperationForm is not inside a TableOperation (e.g., in a view or form context)
- **THEN** the rule SHALL NOT fire (discriminated consumers create their own independent objects)

### Requirement: ETL and ZETA guards SHALL be equivalent
The guard condition in ETL and the `@Guard` method in ZETA SHALL implement the same logic: check that the OperationForm's `eContainer()` is a TableOperation, the TableOperation's `eContainingFeature()` name is `"tableOperations"`, and `isBulk` is `false`.

#### Scenario: ETL guard matches ZETA guard
- **WHEN** the dual test runs with a model containing both bulk and non-bulk TableOperations
- **THEN** ETL and ZETA SHALL produce identical output (no structural or XMI ID differences)

### Requirement: No orphan ActionDefinitions at resource root
After the fix, no `ParameterlessCallOperationActionDefinition`, `OpenOperationInputFormActionDefinition`, or `OpenOperationInputSelectorActionDefinition` elements from these rules SHALL appear at `Resource.contents` root level without being contained in a parent element.

#### Scenario: Mixed bulk/non-bulk model produces no orphans
- **WHEN** a model has entities with both bulk and non-bulk TableOperations
- **THEN** all ActionDefinition elements SHALL be contained within their respective Button (containment reference) or not created at all

