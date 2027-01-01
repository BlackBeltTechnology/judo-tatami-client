# AGENTS.md — `judo-tatami-esm2ui-etl/src/main/epsilon/operations/esm/accesspoint`

Cached EOL helpers for ESM access points: `Access` and `ActorType`.

| File | Purpose |
| --- | --- |
| `_importAccessPoint.eol` | Imports `actorType.eol` and `access.eol`. |
| `access.eol` | Cached `Access` helpers: `fqName`, `isCreateSupported`, `isListSupported`, `isUpdateSupported`, `isDeleteSupported`, `hasProfile`. `isDeleteSupported` requires a mapped target and `lower < upper` or `upper == -1`. `hasProfile` checks an annotation named "profile". |
| `actorType.eol` | Cached `ActorType` helpers: `getExposedRelations`, `getExposedTransferObjects`, `getTransferObjects`, `getOperations`, `hasDashboard`. `collectExposed` walks `principal` and non-query accesses. `setPackageNameTokens` fills `packageNameTokens` from enclosing packages. |
