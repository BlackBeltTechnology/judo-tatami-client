# AGENTS.md — `zeta/transformations/accesspoint`

Zeta rules for ESM access points (accesses, menu items, navigation) → UI model.

| File | Purpose |
|---|---|
| `MenuItemAccessTransformations.java` | MenuItemAccess → table/view menu items. `isTableDefined` delegates to `EsmClassExtensions.isTableDefined` (ETL: ≥1 non-query column). See change: jng-6266-zeta-port. |
