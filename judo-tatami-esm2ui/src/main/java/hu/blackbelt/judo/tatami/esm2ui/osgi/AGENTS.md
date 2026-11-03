# AGENTS.md — `judo-tatami-esm2ui/src/main/java/hu/blackbelt/judo/tatami/esm2ui/osgi`

OSGi DS components that build and register UI models from tracked ESM models. Epsilon-free; ZETA by default.

| File | Purpose |
| --- | --- |
| `Esm2UiTransformationEsmModelTracker.java` | DS component extending `AbstractModelTracker<EsmModel>`; tracks ESM models, publishes resulting `UiModel` services. Unchanged. |
| `Esm2UiTransformationService.java` | DS service `install(esm, type, cols)`: builds `UiModel` + `TransformationContext` (esm, ui, `Logger.class`→log, `Esm2UiWorkParameter` with type/cols), runs `new Esm2UiWork(context).execute()`. No Epsilon; ETL needs `judo-tatami-esm2ui-etl` bundle. See change: split-etl-artifacts. |
