# AGENTS.md — `zeta/transformations/accesspoint`

Zeta rules for ESM access points (accesses, menu items, navigation) → UI model.

| File | Purpose |
|---|---|
| `AccessFormTransformations.java` | Access -> AccessFormPage + back / create / template actions. Dead TRF action code (`calculateTabularReferenceFieldActions`, Link / Table helpers, `mapRelationType`) and uncalled privates removed; every private method has a caller. See change: zeta-esm2ui-canonical-order. |
| `AccessTableTransformations.java` | Access → AccessTablePage + table actions. `accessTableGuard` = ETL guard: upper -1, exposed relation, `EsmClassExtensions.isTableDefined` (≥1 non-query column; empty/query-only table → no page, else Filter/Refresh referenced uncontained action definitions — rackinspect AiService). See change: jng-6266-zeta-port. |
| `MenuItemAccessTransformations.java` | MenuItemAccess → table/view menu items. `isTableDefined` delegates to `EsmClassExtensions.isTableDefined` (ETL: ≥1 non-query column). See change: jng-6266-zeta-port. |
| `AccessViewTransformations.java` | Access -> AccessViewPage + actions. TRF Link action helpers (Create / Delete / AutocompleteSet / AutocompleteRange / SetSelectorOpenPage / Unset) use `equivalentDiscriminated(source, Action.class, RULE, discriminator)`: ids `.../<Rule>/(discriminator/<disc>)` as ETL, no `XMI ID COLLISION DETECTED`. See change: zeta-esm2ui-canonical-order. |
