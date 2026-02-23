## ADDED Requirements

### Requirement: RelationColumn transformation to UI Column
The transformation SHALL transform `ESM!RelationColumn` elements into `UI!Column` elements via a `TableRelationColumn` ETL rule (`@lazy @greedy`). The resulting `UI!Column` SHALL have `representsRelation` populated from the column's `relationFeature` and `representationOfRelation` populated from the column's `dataFeatureOfRelationFeature`. The `attributeType` SHALL remain unset for relation-only columns.

#### Scenario: RelationColumn produces UI Column with relation mapping
- **WHEN** an ESM `RelationColumn` exists in a table's `columns` collection with `relationFeature` pointing to a relation member and `dataFeatureOfRelationFeature` pointing to a data member
- **THEN** the transformation SHALL produce a `UI!Column` with `representsRelation` set to the corresponding `UI!RelationType` and `representationOfRelation` set to the corresponding `UI!AttributeType`

#### Scenario: RelationColumn does not produce attributeType
- **WHEN** an ESM `RelationColumn` exists in a table's `columns` collection
- **THEN** the resulting `UI!Column` SHALL have `attributeType` unset (null)

#### Scenario: RelationColumn does not produce filter
- **WHEN** an ESM `RelationColumn` exists in a table's `columns` collection
- **THEN** no `UI!Filter` SHALL be created for this column

#### Scenario: RelationColumn basic properties are mapped
- **WHEN** an ESM `RelationColumn` has `name`, `label`, `sort`, `sortPrecedence`, `width`, `formatValue`, or `customImplementation` set
- **THEN** the corresponding properties SHALL be mapped to the `UI!Column` using the same logic as `DataColumn`

### Requirement: Mixed DataColumn and RelationColumn in same table
Tables SHALL support a mix of `DataColumn` and `RelationColumn` elements in their `columns` collection. The transformation SHALL produce the correct `UI!Column` for each, dispatched via a reusable `toUiColumn(id)` EOL operation on the `Column` supertype.

#### Scenario: Table with both DataColumn and RelationColumn
- **WHEN** an ESM table's `columns` collection contains both `DataColumn` and `RelationColumn` instances
- **THEN** the transformation SHALL produce a `UI!Column` for each: `DataColumn` columns with `attributeType` populated, `RelationColumn` columns with `representsRelation` and `representationOfRelation` populated

#### Scenario: TabularReferenceField with mixed columns
- **WHEN** an ESM `TabularReferenceField`'s `columns` collection contains both column types
- **THEN** the transformation SHALL produce correct `UI!Column` elements for each type within the `UI!Table`

### Requirement: RelationColumn is not a query component
`RelationColumn` elements SHALL NOT be considered query components. The `isQueryComponent()` operation on `RelationColumn` SHALL return `false`.

#### Scenario: RelationColumn included in table columns
- **WHEN** a table's `columns` are filtered by `not c.isQueryComponent()`
- **THEN** `RelationColumn` instances SHALL pass the filter (included in the result)

#### Scenario: Table with only RelationColumn is considered defined
- **WHEN** a `TransferObjectType` has a table containing only `RelationColumn` elements (no `DataColumn`)
- **THEN** `isTableDefined()` SHALL return `true` for that transfer object

## MODIFIED Requirements

### Requirement: TableColumnFilter null-safety for relation-only columns
The `TableColumnFilter` rule SHALL only execute when `s.dataFeature` is defined. Columns that only have `relationFeature` (i.e., `RelationColumn` instances) SHALL NOT produce filters, preventing null pointer errors during transformation. The `TableColumnFilter` rule SHALL remain typed on `DataColumn` — it is not applicable to `RelationColumn`.

#### Scenario: Relation-only column does not produce filter
- **WHEN** an ESM `DataColumn` has `dataFeature` undefined
- **THEN** the `TableColumnFilter` rule SHALL NOT fire for this element

#### Scenario: Normal data column still produces filter
- **WHEN** an ESM `DataColumn` has `dataFeature` defined
- **THEN** the `TableColumnFilter` rule SHALL fire and produce a Filter element (existing behavior unchanged)

#### Scenario: RelationColumn does not match TableColumnFilter
- **WHEN** an ESM `RelationColumn` exists in a table's `columns` collection
- **THEN** the `TableColumnFilter` rule SHALL NOT fire because it only matches `DataColumn`
