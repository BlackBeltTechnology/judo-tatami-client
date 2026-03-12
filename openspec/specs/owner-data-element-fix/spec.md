## ADDED Requirements

### Requirement: ownerDataElement must point to OperationType, not OperationParameterType

Page definitions that reference operations SHALL set `ownerDataElement` to the `OperationType` ClassType equivalent, not the `OperationParameterType` output.

#### Scenario: Operation page ownerDataElement
- **WHEN** ZETA creates a PageDefinition for an operation-based form
- **THEN** `ownerDataElement` SHALL reference `ctx.equivalent(operationType, CLASS_TYPE)` (the operation itself)
- **AND** `ownerDataElement` SHALL NOT reference the output parameter type

### Files
- Various action transformation files — fix `setOwnerDataElement` calls
