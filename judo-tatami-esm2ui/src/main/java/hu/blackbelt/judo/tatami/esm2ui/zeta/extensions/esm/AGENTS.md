# AGENTS.md — `zeta/extensions/esm`

Java ports of ETL `operations/esm/**` EOL helpers for ESM elements.

| File | Purpose |
|---|---|
| `EsmActorTypeExtensions.java` | Exposed relations / classes / operations / transfer objects of an actor. Producers return `LinkedHashSet` (ESM model order; no hash order reaches the UI model). See change: zeta-esm2ui-canonical-order. |
| `EsmClassExtensions.java` | ESM class helpers. `isTableDefined`: table with ≥1 non-query column (was a stub always counting query columns). Exposed relation / transfer object / operation collectors are `LinkedHashSet` (also the recursive copies). See change: jng-6266-zeta-port, zeta-esm2ui-canonical-order. |
| `EsmColumnExtensions.java` | Column-kind-agnostic helpers (ETL `column.eol`): `toUiColumn` (TableColumn / TableRelationColumn), `isQueryComponent` (RelationColumn never), `getUiSort`, `getUiLabel`. See change: jng-6266-zeta-port. |
| `EsmTabularReferenceFieldExtensions.java` | TabularReferenceField helpers. `isAvailable` counts relation columns too. See change: jng-6266-zeta-port. |
