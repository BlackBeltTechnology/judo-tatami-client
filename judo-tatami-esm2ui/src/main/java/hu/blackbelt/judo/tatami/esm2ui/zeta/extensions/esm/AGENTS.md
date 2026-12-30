# AGENTS.md — `zeta/extensions/esm`

Java ports of ETL `operations/esm/**` EOL helpers for ESM elements.

| File | Purpose |
|---|---|
| `EsmClassExtensions.java` | ESM class helpers. `isTableDefined`: table with ≥1 non-query column (was a stub always counting query columns). See change: jng-6266-zeta-port. |
| `EsmColumnExtensions.java` | Column-kind-agnostic helpers (ETL `column.eol`): `toUiColumn` (TableColumn / TableRelationColumn), `isQueryComponent` (RelationColumn never), `getUiSort`, `getUiPin` (`ColumnPin` → `Pin`, anything else NONE), `getUiLabel`. See change: jng-6266-zeta-port, JNG-6443. |
| `EsmTabularReferenceFieldExtensions.java` | TabularReferenceField helpers. `isAvailable` counts relation columns too. See change: jng-6266-zeta-port. |
