# AGENTS.md — `judo-tatami-esm2ui-etl/src/main/epsilon/operations/esm/structure`

ESM structure helpers: classes and transfer objects, data and relation features, and reference-typed support predicates.

| File | Purpose |
| --- | --- |
| `_importStructure.eol` | Imports `relationFeature.eol`, `referenceTypedElement.eol`, `dataFeature.eol` and `class.eol`. |
| `class.eol` | Cached `Class` and `TransferObjectType` helpers: `transferObjectTypeName`, `isTableDefined`, `isFormDefined`, `isViewDefined`, `isGenerated`; `collectExposed` is not cached. `addMissedInheritedElements` returns no value. `transferObjectTypeName` prefixes `EntityType` names with hardcoded `_default_transferobjecttypes::` (TODO). A stray second `@cached` sits before `isTableDefined`. |
| `dataFeature.eol` | `mapAttributeType(targetClassType)` maps a `DataFeature` to an attribute of the target `ClassType`. It throws for query features and when no attribute is found. For a different target class without a same-named attribute it clones with `equivalentDiscriminated`. |
| `referenceTypedElement.eol` | Cached `ReferenceTypedElement` support predicates: `isRefreshSupported`, `isCreateSupported`, `isOrderSupported`, `isFilterSupported`, `isEager`. `isOrderSupported` and `isFilterSupported` share one attribute predicate, differing only in the type list. The filter type list repeats `BooleanType` and `EnumerationType`. |
| `relationFeature.eol` | Cached `RelationFeature` predicates such as `isAddSupported`, `isSetSupported`, `isRemoveSupported`, `isInlineCreateSupported`. `mapRelationType` returns the relation on the target class, cloning with `equivalentDiscriminated` when another class has none of that name. Its final `else` is unreachable. |
