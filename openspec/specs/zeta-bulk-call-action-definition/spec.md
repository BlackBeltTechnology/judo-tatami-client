# zeta-bulk-call-action-definition Specification

## Purpose
TBD - created by archiving change fix-remaining-zeta-parity. Update Purpose after archive.
## Requirements
### Requirement: Zeta sets actionDefinition on BulkCallAction in AccessTablePage
The Zeta transformation for AccessTable page generation SHALL set `actionDefinition` on every `OperationFormTableBulkCallAction` produced for bulk table operations, matching ETL's `accessTable.etl` behaviour where `operationCallAction.actionDefinition = operationForm.equivalentDiscriminated("OperationFormTableBulkCallActionDefinition", discriminatorId)`.

#### Scenario: BulkCallAction has non-null actionDefinition
- **WHEN** an entity table has a `tableOperation` with `isBulk=true` and an associated `OperationForm`
- **THEN** the UI `Action` produced for that bulk operation has a non-null `actionDefinition` reference
- **AND** the `actionDefinition.targetType` is set to the correct `ClassType`

#### Scenario: UI model validation passes for bulk table operations
- **WHEN** an actor exposes an entity with a bulk table operation
- **THEN** Zeta transformation completes without UI validation errors
- **AND** the required field `actionDefinition` on the bulk `Action` is set

#### Scenario: Dual test BulkCallAction model passes assertDualEquivalent
- **WHEN** `testBugE_bulkCallActionDefinitionNull()` runs in `Esm2UiExternalDiffTest`
- **THEN** ETL and Zeta outputs are EQUIVALENT in STRICT comparison mode

