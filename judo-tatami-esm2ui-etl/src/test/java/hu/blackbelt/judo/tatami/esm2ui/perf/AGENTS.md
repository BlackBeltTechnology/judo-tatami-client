# AGENTS.md — `judo-tatami-esm2ui-etl/src/test/java/hu/blackbelt/judo/tatami/esm2ui/perf`

Performance test for esm2ui: times ETL and ZETA on external ESM models and compares their output. Not a correctness gate.

| File | Purpose |
| --- | --- |
| `Esm2UiExternalModelTest.java` | Parameterized `testExternalModel` over `externalModels()` from `external-model-tests.properties`. Runs ETL and ZETA `iterations` times, prints timings, compares with `ModelComparator.getConfiguredMode()`. Differences are logged only (`fail` commented out, TODO); a missing Application root still fails. `loadEsmModel` passes a `FileInputStream` that is never closed. |
