## ADDED Requirements

### Requirement: isFilterable must match ETL memberType-based logic

`DataFeatureTransformations.isFilterable()` SHALL check memberType and binding conditions, not just data type class.

#### Scenario: TRANSIENT member not filterable
- **WHEN** a DataFeature has `memberType == TRANSIENT`
- **THEN** `isFilterable` SHALL return `false`

#### Scenario: MAPPED member with TRANSIENT binding not filterable
- **WHEN** a DataFeature has `memberType == MAPPED` and `binding.memberType == TRANSIENT`
- **THEN** `isFilterable` SHALL return `false`

#### Scenario: Container without mapping not filterable
- **WHEN** a DataFeature's container TransferObjectType has `mapping == null`
- **THEN** `isFilterable` SHALL return `false`

#### Scenario: Non-transient mapped member is filterable
- **WHEN** a DataFeature has `memberType == MAPPED`, `binding.memberType != TRANSIENT`, and container has `mapping != null`
- **THEN** `isFilterable` SHALL return `true`

### Requirement: isOrderable must use same logic as isFilterable
The `isOrderable` property SHALL use the same memberType-based guard logic as `isFilterable`.

### Files
- `DataFeatureTransformations.java` — rewrite `isFilterable()` method
