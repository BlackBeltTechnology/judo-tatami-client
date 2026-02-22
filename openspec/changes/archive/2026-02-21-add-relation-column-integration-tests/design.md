## Context

The ESM metamodel (JNG-6266) split the abstract `Column` type into two concrete subtypes:
- `DataColumn` — has `dataFeature` (maps to a data attribute)
- `RelationColumn` — has `relationFeature` + `dataFeatureOfRelationFeature` (maps to a related entity and its display attribute)

Both live in the `Tabular.columns` collection, typed as `Column` (the abstract supertype). The transformation currently only handles `DataColumn` via the `TableColumn` rule in `column.etl`. Lines 31-34 of that rule reference `s.relationFeature`/`s.dataFeatureOfRelationFeature` — but those properties don't exist on `DataColumn`; they're on `RelationColumn`. This is dead code from before the metamodel split.

Three consuming loops in `tabularReferenceFieldTable.etl`, `transferObjectTable.etl`, and `tabularReferenceFieldLink.etl` iterate `s.columns` and call `column.equivalentDiscriminated("TableColumn", id)` — this hardcodes the DataColumn rule name and will fail for RelationColumn instances.

Additionally, `isQueryComponent()` is defined on `DataColumn` and `Component`, but `Column` does NOT extend `Component` (they diverge at `VisualElement`). A `RelationColumn` has no matching `isQueryComponent()` operation, causing a runtime crash.

## Goals / Non-Goals

**Goals:**
- Transform `ESM!RelationColumn` → `UI!Column` with correct `representsRelation` and `representationOfRelation` mapping
- Provide a reusable EOL utility `toUiColumn(id)` on `Column` that dispatches to the correct ETL rule
- Add `RelationColumn.isQueryComponent()` to prevent runtime crashes
- Move `getUiSort()` from `DataColumn` to `Column` (sort is a Column-level property)
- Integration test proving the full pipeline: ESM model with mixed DataColumn + RelationColumn → correct UI columns

**Non-Goals:**
- Changing the UI metamodel (Column already has `representsRelation` and `representationOfRelation`)
- Adding filter support for RelationColumn (filters only apply to data attributes)
- Modifying the preview transformation

## Decisions

### 1. New dedicated rule vs. generalized supertype rule

**Decision**: Add a new `TableRelationColumn` rule (`@lazy @greedy`) matching `ESM!esm::ui::RelationColumn`, rather than changing the existing `TableColumn` to match the `Column` supertype.

**Rationale**: Additive change — doesn't touch the working DataColumn path. ETL type matching is exact, so a `Column`-typed rule would need guard conditions to distinguish subtypes. Separate rules are the established pattern in this codebase.

**XMI ID format**: `actorType.name + "/(esm/" + s.getId() + ")/TableRelationColumn"`

**Position tracking**: Not required — columns don't participate in `__pos` tracking (they're added to `t.columns` list directly, order comes from ESM iteration order).

### 2. Utility method `toUiColumn(id)` on `Column`

**Decision**: Create `column.eol` with `operation ESM!esm::ui::Column toUiColumn(id : String) : Any` that checks `isTypeOf(ESM!esm::ui::DataColumn)` to dispatch to `"TableColumn"` or `"TableRelationColumn"`.

**Rationale**: Three consuming loops share the same pattern. Without this utility, each needs a type-check branch — error-prone and violates DRY. The operation on the abstract `Column` type means any future column subtypes also get a single extension point.

**Alternative considered**: Using the same rule name `TableColumn` for both types and relying on ETL type dispatch — rejected because ETL requires unique rule names within a module.

### 3. Move `getUiSort()` from `DataColumn` to `Column`

**Decision**: Define `getUiSort()` on `ESM!esm::ui::Column` in `column.eol`, remove the `DataColumn`-specific version from `dataColumn.eol`.

**Rationale**: The `sort` property is defined on the `Column` supertype in the metamodel, not on `DataColumn`. Both `DataColumn` and `RelationColumn` can have sort settings. One definition on the supertype eliminates duplication.

### 4. `RelationColumn.isQueryComponent()` returns false

**Decision**: Define `isQueryComponent()` on `ESM!esm::ui::RelationColumn` returning `false` in `column.eol`.

**Rationale**: Relation columns reference relations, not query-backed data features. They should always be included in table columns (never filtered out as query components). Without this, Epsilon cannot resolve `isQueryComponent()` on `RelationColumn` — it walks `Column` → `VisualElement` → `NamedElement` → `Element` and never reaches `Component` (different branch).

### 5. Affected EOL helper operations

| Operation | File | Change |
|-----------|------|--------|
| `Column.toUiColumn(id)` | `column.eol` (NEW) | New utility dispatching equivalentDiscriminated |
| `Column.getUiSort()` | `column.eol` (NEW) | Moved from `dataColumn.eol` |
| `RelationColumn.isQueryComponent()` | `column.eol` (NEW) | Returns false |
| `DataColumn.getUiSort()` | `dataColumn.eol` | REMOVED (moved to Column) |

## Risks / Trade-offs

- **[Risk] `RelationColumnBuilder.withRelationFeature()` type mismatch in tests** → The builder takes `RelationFeatureReference`, but test patterns pass `RelationMember` directly (builder auto-wraps). Verify during implementation that the ESM builder auto-wraps correctly for RelationColumn as it does for TabularReferenceField.

- **[Risk] `dataColumn.etl` orphan file contains stale `isQueryComponent()` without null check** → Deleting it is safe since it's not imported anywhere. But verify no dynamic Epsilon loading picks it up.

- **[Trade-off] `toUiColumn` uses `isTypeOf` check** → Hard-codes knowledge of two column subtypes. If a third Column subtype is added in the future, this operation needs updating. Acceptable because the metamodel rarely changes and the failure would be immediate and obvious.
