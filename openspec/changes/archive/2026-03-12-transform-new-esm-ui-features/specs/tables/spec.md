## MODIFIED Requirements

### Requirement: TableColumnFilter null-safety for relation-only columns
The `TableColumnFilter` rule SHALL only execute when `s.dataFeature` is defined. DataColumns that only have `relationFeature` (without `dataFeature`) SHALL NOT produce filters, preventing null pointer errors during transformation.

#### Scenario: Relation-only column does not produce filter
- **WHEN** an ESM DataColumn has `relationFeature` defined but `dataFeature` is undefined
- **THEN** the `TableColumnFilter` rule SHALL NOT fire for this element

#### Scenario: Normal data column still produces filter
- **WHEN** an ESM DataColumn has `dataFeature` defined
- **THEN** the `TableColumnFilter` rule SHALL fire and produce a Filter element (existing behavior unchanged)
