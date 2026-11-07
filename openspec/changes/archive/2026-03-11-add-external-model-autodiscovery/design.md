## Context

The `judo-tatami-tests/models/` directory contains 34 ESM test models following a stable convention: `{name}/application/model/target/generated-resources/model/{name}-esm.model`. The existing `AbstractExternalModelTest` in `judo-tatami-test-utils` only supports properties-file-driven model configuration. The `Esm2UiExternalModelTest` is a performance benchmark that measures ETL vs ZETA timing and logs differences without failing.

Key existing classes:
- `AbstractExternalModelTest` — base class with `loadModelConfigs()`, `printResults()`, path resolution
- `ExternalModelConfig` — record with `modelName`, `modelDirectory`, `exists`, `parameters`
- `Esm2UiExternalModelTest` — parametrized perf test using properties file, `@Tag("performance")`

## Goals / Non-Goals

**Goals:**
- Auto-discover all 34 ESM models from `judo-tatami-tests/models/` without manual configuration
- Run ETL + ZETA for each discovered model and compare output
- Fail independently per model (one failure doesn't block others)
- Keep performance benchmarking separate from correctness testing

**Non-Goals:**
- Changing the existing `Esm2UiExternalModelTest` (performance benchmark stays as-is)
- Adding warmup/iterations/timing to the correctness test
- Auto-discovering models outside the known convention path

## Decisions

### 1. Add `discoverModels()` to `AbstractExternalModelTest`

New static method that scans a base directory for models matching a convention pattern.

**Signature:**
```java
protected static Stream<ExternalModelConfig> discoverModels(
    Path baseDir, String modelType, String conventionSubPath)
```

- `baseDir` — resolved from relative path using existing `resolveModuleBaseDir()`
- `modelType` — e.g. `"esm"` → looks for `{name}-esm.model`
- `conventionSubPath` — e.g. `"application/model/target/generated-resources/model"` → the subdirectory pattern under each model dir

Logic: list top-level directories in `baseDir`, for each check if `{dir}/{conventionSubPath}/{dirName}-{modelType}.model` exists, create `ExternalModelConfig` for matches.

**Why in AbstractExternalModelTest**: Reusable across future correctness tests for other transformations (PSM2ASM, etc.).

### 2. New `Esm2UiCorrectnessTest` class (not modifying existing)

**Why new class over modifying existing**: The existing test is a performance benchmark with warmup, iterations, and timing. The correctness test has fundamentally different concerns — no timing, hard fail on differences. Separate classes keep responsibilities clean.

**Tag**: `@Tag("external")` — distinct from `@Tag("performance")`.

**Relative path**: `../../judo-tatami-tests/models` from `judo-tatami-esm2ui` module root.

### 3. Model source merging strategy

The `externalModels()` method source will:
1. Call `discoverModels()` for convention-based models
2. Call `loadModelConfigs()` for properties-file models
3. Concatenate both streams (discovered first, then properties)
4. De-duplicate by model name (properties entries override discovered ones, in case someone needs to customize parameters for a specific model)

### 4. Comparison and failure

Use the existing `ModelComparator` from `judo-tatami-test-utils`. Call `fail()` when `!result.isEquivalent()` — each parametrized test case is independent, so one failure doesn't abort others.

## Risks / Trade-offs

- [Build time] 34 models × 2 transformations adds wall-clock time → Mitigated by `@Tag("external")` allowing exclusion with `-DexcludedGroups=external`
- [Model availability] `judo-tatami-tests/models/` must be checked out at the expected relative path → Mitigated by `Assumptions.assumeTrue()` skipping gracefully if directory missing
- [Convention brittleness] If a model doesn't follow the convention path, it won't be discovered → Mitigated by keeping properties file as fallback for non-standard models
