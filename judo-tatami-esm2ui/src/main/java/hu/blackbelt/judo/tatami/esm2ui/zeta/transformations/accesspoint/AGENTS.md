# AGENTS.md — `zeta/transformations/accesspoint`

Zeta rules for ESM access points (accesses, menu items, navigation) → UI model.

| File | Purpose |
|---|---|
| `AccessTableTransformations.java` | Access → AccessTablePage + table actions. `accessTableGuard` = ETL guard: upper -1, exposed relation, `EsmClassExtensions.isTableDefined` (≥1 non-query column; empty/query-only table → no page, else Filter/Refresh referenced uncontained action definitions — rackinspect AiService). See change: jng-6266-zeta-port. |
| `MenuItemAccessTransformations.java` | MenuItemAccess → table/view menu items. `isTableDefined` delegates to `EsmClassExtensions.isTableDefined` (ETL: ≥1 non-query column). See change: jng-6266-zeta-port. |
