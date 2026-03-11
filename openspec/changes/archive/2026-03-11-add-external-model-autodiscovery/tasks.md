## 1. Model Auto-Discovery (judo-tatami-test-utils)

- [x] 1.1 Add `discoverModels(Path baseDir, String modelType, String conventionSubPath)` method to `AbstractExternalModelTest` — scans top-level dirs, checks for `{name}/{conventionSubPath}/{name}-{modelType}.model`, returns `Stream<ExternalModelConfig>`
- [x] 1.2 Handle edge cases: non-existent baseDir (empty stream + warning), non-directory entries (skip), dirs without matching model (skip)

## 2. Correctness Test (judo-tatami-esm2ui)

- [x] 2.1 Create `Esm2UiCorrectnessTest` in `hu.blackbelt.judo.tatami.esm2ui` package with `@Tag("external")`
- [x] 2.2 Implement `externalModels()` method source: call `discoverModels()` with relative path `../../judo-tatami-tests/models`, merge with `loadModelConfigs()`, de-duplicate by model name
- [x] 2.3 Implement `testExternalModel(ExternalModelConfig)` — load ESM, run ETL, run ZETA, compare with `ModelComparator`, `fail()` on non-equivalent
- [x] 2.4 Add `Assumptions.assumeTrue()` for missing models directory

## 3. Verification

- [x] 3.1 Run `Esm2UiCorrectnessTest` locally and verify all 34 models are discovered and tested
- [x] 3.2 Verify test independence — a single model failure does not abort the suite
