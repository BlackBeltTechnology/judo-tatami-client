# AGENTS.md — `judo-tatami-esm2ui/src/test/java/hu/blackbelt/judo/tatami/esm2ui`

Core (Epsilon-free) ESM→UI tests. ETL, dual, perf tests and `AbstractModelTest` live in `judo-tatami-esm2ui-etl`.

| File | Purpose |
| --- | --- |
| `Esm2UiWorkEtlMissingTest.java` | ETL mode without add-on throws `EtlEngineMissingException` naming `hu.blackbelt.judo.tatami:judo-tatami-esm2ui-etl`; default mode runs Zeta on Northwind and yields UI content; DUAL rejected (`IllegalArgumentException`). See change: split-etl-artifacts. |
| `Esm2UiWorkTest.java` | Work-flow test; one-arg `Esm2UiWork(ctx)` ctor. Only test is commented out. See change: split-etl-artifacts. |
| `trace/NullReturnTracer.java` | Trace helper kept in core. Unchanged. |
