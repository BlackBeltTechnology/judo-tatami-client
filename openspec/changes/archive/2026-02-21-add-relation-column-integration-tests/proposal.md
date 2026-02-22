## Why

The ESM metamodel split `Column` into `DataColumn` and `RelationColumn` (JNG-6266), but the ETL transformation only handles `DataColumn`. The `TableColumn` rule in `column.etl` has dead code referencing `relationFeature`/`dataFeatureOfRelationFeature` — properties that don't exist on `DataColumn` in the new metamodel. A `RelationColumn` in `s.columns` will crash at runtime: no `isQueryComponent()` operation defined, and no matching ETL rule for `equivalentDiscriminated("TableColumn", id)`. This change adds the missing ETL/EOL support and integration tests proving the full pipeline works.

## What Changes

- **New ETL rule** `TableRelationColumn` in `column.etl`: transforms `ESM!RelationColumn` → `UI!Column` with `representsRelation` and `representationOfRelation` mapping
- **New EOL operations** in a new `column.eol` file:
  - `Column.toUiColumn(id)` — dispatches `equivalentDiscriminated` to the correct rule name based on column type (reusable utility for consuming loops)
  - `Column.getUiSort()` — moved up from `DataColumn` (sort is a `Column`-level property)
  - `RelationColumn.isQueryComponent()` — returns `false` (prevents runtime crash in iteration loops)
- **Remove dead code** from `TableColumn` rule: lines 31-34 (relationFeature checks on DataColumn)
- **Update 3 consuming loops** to use `column.toUiColumn(id)` instead of hardcoded `equivalentDiscriminated("TableColumn", id)`:
  - `tabularReferenceFieldTable.etl`
  - `transferObjectTable.etl`
  - `tabularReferenceFieldLink.etl`
- **Delete orphan file** `dataColumn.etl` (not imported anywhere)
- **Integration test** in `Esm2UiTableTest`: builds ESM model with both `DataColumn` and `RelationColumn` in a table, runs transformation, asserts UI `Column` elements have correct `attributeType`, `representsRelation`, and `representationOfRelation`

## Capabilities

### New Capabilities

(none — this completes an existing capability)

### Modified Capabilities

- `tables`: Add `RelationColumn` transformation support — `RelationColumn` elements in table `columns` collection SHALL be transformed to `UI!Column` with `representsRelation` and `representationOfRelation` populated. Existing `DataColumn` behavior unchanged.

## Impact

- **ETL files affected**: `column.etl` (new rule + dead code removal), `tabularReferenceFieldTable.etl`, `transferObjectTable.etl`, `tabularReferenceFieldLink.etl` (consuming loop updates)
- **EOL files affected**: new `column.eol`, modified `dataColumn.eol` (remove `getUiSort`), modified `_importUi.eol` (add import)
- **Deletable**: `dataColumn.etl` (orphan)
- **Test files**: `Esm2UiTableTest.java` (new test method)
- **Source type**: `ESM!esm::ui::RelationColumn` → **Target type**: `UI!ui::Column`
