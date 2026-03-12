## ADDED Requirements

### Requirement: Table PageContainers must have Flex:Table children

When ZETA creates a PageContainer for a table, the container's children list SHALL contain the appropriate Flex:Table child element.

#### Scenario: Table container has child
- **WHEN** ZETA creates a PageContainer for a TransferObjectTable or similar table element
- **THEN** `target.children` SHALL contain a Flex element (not be empty)

### Files
- `TabularTransformations.java`
- `TransferObjectTableTransformations.java`
