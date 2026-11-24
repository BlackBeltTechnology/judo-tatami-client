# AGENTS.md — `judo-tatami-esm2ui/src/main/java/hu/blackbelt/judo/tatami/esm2ui/zeta/extensions`

| File | Purpose |
|---|---|
| `IdExtensions.java` | XMI id helpers (port of `id.eol`). `getId` = resource id (stable for ESM sources). `getTargetId(ctx, element)` = pending deterministic id first, else resource id: use for ids/discriminators built from UI TARGET elements (a staged ClassType holds only a temporary EMF UUID). Callers: mapAttributeType/mapRelationType/mapOperationType clone discriminators. See change: jng-6266-zeta-port. |
| `ui/UiApplicationExtensions.java` | `getExposedTransferObjects` collects into a `LinkedHashSet` (insertion order). See change: zeta-esm2ui-canonical-order. |
