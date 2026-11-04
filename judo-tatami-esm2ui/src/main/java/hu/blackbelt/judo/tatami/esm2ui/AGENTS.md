# AGENTS.md — `judo-tatami-esm2ui/src/main/java/hu/blackbelt/judo/tatami/esm2ui`

Epsilon-free orchestration and ETL engine SPI for ESM→UI. Zeta runs here (default); ETL lives in `judo-tatami-esm2ui-etl`.
`zeta/**` (Zeta transformation `Esm2UiZetaTransformation`, `zeta/transformations/**`, `zeta/extensions/**`) unchanged by the split; no per-file rows here — see the `zeta/` subtree.

| File | Purpose |
| --- | --- |
| `Esm2UiEtlEngine.java` | SPI for optional ETL add-on `judo-tatami-esm2ui-etl`. Exports `ARTIFACT_COORDINATES` (`hu.blackbelt.judo.tatami:judo-tatami-esm2ui-etl`), `void execute(EsmModel, UiModel, Logger, Esm2UiWork.Esm2UiWorkParameter)`. Resolved by `Esm2UiWork` via `EtlEngineRegistry`. See change: split-etl-artifacts. |
| `Esm2UiWork.java` | Work step for ESM→UI. Only ctor `(TransformationContext)`. Nested `Esm2UiWorkParameter` (builder `esm2UiWorkParameter`; applicationType `"default"`, applicationColumns 12, log, createTrace, parallel, useCache, `transformationMode` core `TransformationMode`, default `fromSystemProperty()` → ZETA). ZETA → `Esm2UiZetaTransformation`; ETL → `Esm2UiEtlEngine` from `EtlEngineRegistry` (missing → `EtlEngineMissingException`); DUAL → `IllegalArgumentException` (both engines would write one UiModel). Local `TransformationMode` enum deleted. Default flipped ETL → ZETA. See change: split-etl-artifacts. |
