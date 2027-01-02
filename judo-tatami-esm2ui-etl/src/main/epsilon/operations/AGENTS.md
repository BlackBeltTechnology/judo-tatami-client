# AGENTS.md — `judo-tatami-esm2ui-etl/src/main/epsilon/operations`

Shared EOL operations for the ESM-to-UI transformation. The root file imports the ESM and UI operation groups and the two helper files.

| File | Purpose |
| --- | --- |
| `_importAll.eol` | Import aggregator: imports `esm/_importEsm.eol`, `ui/_importUi.eol`, `transformationUtils.eol` and `id.eol`. |
| `id.eol` | Defines `setId`, `getId`, `equivalentDiscriminated` (2 and 3 args) and `cloneWithDiscriminator` on `Any`. `cloneWithDiscriminator` has no return, uses undefined `prefix`, and copies `f` before it is declared. Its `targetId` is unused. |
| `transformationUtils.eol` | Defines `anchor(anchor1, anchor2)` and `anchor(anchor1)` on `String`, plus `createHorizontalFlex` and `createVerticalFlex`, which differ only in the `Axis` value. `anchor` returns `self` when `anchor1` is undefined, ignoring `anchor2`. |
