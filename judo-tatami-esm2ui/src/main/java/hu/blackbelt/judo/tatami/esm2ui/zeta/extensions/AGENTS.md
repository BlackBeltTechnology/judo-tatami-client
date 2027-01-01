# AGENTS.md — `judo-tatami-esm2ui/src/main/java/hu/blackbelt/judo/tatami/esm2ui/zeta/extensions`

| File | Purpose |
|---|---|
| `IdExtensions.java` | XMI id helpers (port of `id.eol`). `getId` = resource id (stable for ESM sources). `getTargetId(ctx, element)` = pending deterministic id first, else resource id: use for ids/discriminators built from UI TARGET elements (a staged ClassType holds only a temporary EMF UUID). Callers: mapAttributeType/mapRelationType/mapOperationType clone discriminators. See change: jng-6266-zeta-port. |
| `TabularReferenceFieldActionUtils.java` | Port of `tabularReferenceField.eol` action logic. `calculateActions` builds field actions by kind: button, link (upper 1), table (upper -1); `calculateReferencedRelationTableAndRowActions` adds row / table / bulk operation calls. Also `mapOperationType`, `getActionDefinitionForTableRow`. Sets owner / target data elements on shared actions; may add create action to selector page. |
| `TargetFactory.java` | `create(ctx, type)` makes UI target element: `meta.ui.data` types via `DataFactory`, all others via `ctx.createTarget`. Data type missing from its switch (ClassType, AttributeType, RelationType, OperationType, EnumerationType, EnumerationMember, Annotation, MimeType) throws `IllegalArgumentException`. |
| `TransformationUtilsExtensions.java` | Port of `transformationUtils.eol`. `anchor(base, a1[, a2])` joins `base::a1/a2`; null `a1` returns `base` and ignores `a2`. |
| `ui/UiApplicationExtensions.java` | `getExposedTransferObjects` collects into a `LinkedHashSet` (insertion order). See change: zeta-esm2ui-canonical-order. |
