## Why

The ESM2UI transformation has both ETL and ZETA implementations that must produce identical output. Currently, only a single external model (rackinspect) is configured for comparison testing via a hardcoded properties file. There are 34 ESM test models in `judo-tatami-tests/models/` that could validate correctness but require manual properties entries. We need automatic discovery of these models so every model is tested for ETL/ZETA equivalence without manual configuration.

## What Changes

- Add a `discoverModels()` method to `AbstractExternalModelTest` in `judo-tatami-test-utils` that scans a directory for ESM models following the convention `{name}/application/model/target/generated-resources/model/{name}-esm.model`
- Create a new `Esm2UiCorrectnessTest` in `judo-tatami-esm2ui` tagged `@Tag("external")` that auto-discovers all 34 models from `judo-tatami-tests/models/`, runs ETL + ZETA, and fails on differences (each model is an independent parameterized test case)
- Keep existing `Esm2UiExternalModelTest` unchanged as the performance benchmark (properties-driven, `@Tag("performance")`)

## Capabilities

### New Capabilities
- `model-autodiscovery`: Convention-based scanning of directories to discover ESM test models automatically
- `correctness-test`: Parameterized correctness test that compares ETL vs ZETA output for all discovered models, failing independently per model

### Modified Capabilities

## Impact

- `judo-tatami-base/judo-tatami-test-utils`: New `discoverModels()` method on `AbstractExternalModelTest`
- `judo-tatami-client/judo-tatami-esm2ui`: New test class `Esm2UiCorrectnessTest`
- CI: Tests tagged `@Tag("external")` can be included/excluded via `-Dgroups=external` or `-DexcludedGroups=external`
