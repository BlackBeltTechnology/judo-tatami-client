## 1. New EOL operations (column.eol)

- [x] 1.1 Create `operations/esm/ui/column.eol` with `operation ESM!esm::ui::Column toUiColumn(id : String) : Any` — dispatches to `"TableColumn"` for DataColumn or `"TableRelationColumn"` for RelationColumn using `isTypeOf` check
- [x] 1.2 Add `operation ESM!esm::ui::Column getUiSort() : Any` in `column.eol` — same logic as current DataColumn version (maps `ColumnSort#ASC/DESC` to `UI!Sort#ASC/DESC`, default `NONE`)
- [x] 1.3 Add `operation ESM!esm::ui::RelationColumn isQueryComponent() : Boolean` in `column.eol` — returns `false`
- [x] 1.4 Add `import "column.eol"` to `operations/esm/ui/_importUi.eol`

## 2. Modify existing EOL (dataColumn.eol)

- [x] 2.1 Remove `getUiSort()` operation from `operations/esm/ui/dataColumn.eol` (moved to `column.eol` on Column supertype)

## 3. New ETL rule (column.etl)

- [x] 3.1 Add `@lazy @greedy rule TableRelationColumn` in `column.etl` transforming `ESM!esm::ui::RelationColumn` to `UI!ui::Column` — map name, label, sort (via `getUiSort()`), sortPrecedence, width, formatValue, customImplementation, `representsRelation`, and `representationOfRelation`
- [x] 3.2 Remove dead code lines 31-34 from `TableColumn` rule (the `if (s.relationFeature.isDefined())` block — those properties don't exist on DataColumn)

## 4. Update consuming ETL loops

- [x] 4.1 In `tabularReferenceFieldTable.etl` line 38: change `column.equivalentDiscriminated("TableColumn", id)` to `column.toUiColumn(id)`
- [x] 4.2 In `transferObjectTable.etl` line 48: change `column.equivalentDiscriminated("TableColumn", id)` to `column.toUiColumn(id)`
- [x] 4.3 In `tabularReferenceFieldLink.etl` line 36: change `column.equivalentDiscriminated("TableColumn", id)` to `column.toUiColumn(id)`

## 5. Cleanup

- [x] 5.1 Delete orphan file `transformations/ui/modules/ui/dataColumn.etl` (contains stale `isQueryComponent()` without null check, not imported anywhere)

## 6. Integration test (Esm2UiTableTest.java)

- [x] 6.1 Add `testRelationColumns()` method in `Esm2UiTableTest`: build ESM model with a `TabularReferenceField` containing both a `DataColumn` and a `RelationColumn` (using `newRelationColumnBuilder()`) — the RelationColumn points to a relation member and a data member for display
- [x] 6.2 Assert that transformation produces correct number of `UI!Column` elements for the table (both DataColumn and RelationColumn mapped)
- [x] 6.3 Assert the DataColumn-based `UI!Column` has `attributeType` set and `representsRelation` null
- [x] 6.4 Assert the RelationColumn-based `UI!Column` has `representsRelation` and `representationOfRelation` set and `attributeType` null
- [x] 6.5 Assert no `UI!Filter` is created for the RelationColumn

## 7. Verify existing tests pass

- [x] 7.1 Run `mvn test -pl judo-tatami-esm2ui` — all existing tests (Esm2UiTableTest, Esm2UiTableFilterTest, Esm2UiVisualElementTest, Esm2UiOperationsTest, etc.) must pass unchanged
