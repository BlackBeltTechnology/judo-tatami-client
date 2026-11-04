## Context

judo-tatami-jsl has `execute-performance-tests.sh` that wraps Maven execution of performance comparison tests with CLI options. judo-tatami-client has three performance test classes in `judo-tatami-esm2ui` but no convenient script or Maven profile to run them. The test classes use `@Tag("performance")` but no profile includes that tag.

## Goals / Non-Goals

**Goals:**
- One-command performance test execution matching judo-tatami-jsl's UX
- Maven `performance` profile that includes `@Tag("performance")` tests
- CLI options for iterations, warmup, comparison mode, and test selection

**Non-Goals:**
- Changing existing test class implementations
- Adding new test classes
- CI/CD integration (future work)

## Decisions

### 1. Maven profile location: parent pom.xml

Place the `performance` profile in the parent `pom.xml` so it can be reused if other modules add performance tests later. The profile overrides surefire's `excludedGroups` to include `performance`-tagged tests.

**Alternative considered**: Module-level pom.xml — rejected because it limits future extensibility.

### 2. Test selection via `--test` flag

Since there's only one module (`esm2ui`) but three test classes, the script uses `--test` to select which class:
- `benchmark` → `Esm2UiBenchmarkTest` (synthetic model, quick)
- `external` → `Esm2UiExternalModelTest` (parametrized, real models)
- `rackinspect` → `RackInspectBenchmarkTest` (real-world model, thorough)
- `all` → runs all three sequentially

**Alternative considered**: Mirroring judo-tatami-jsl's `--module` flag — rejected because this project has one module, not two.

### 3. Default test: `external`

The `external` test most closely matches judo-tatami-jsl's `DiscoveryComparisonTest` pattern — parametrized, configurable, with comparison results output.

## Risks / Trade-offs

- [RackInspect model must be built locally] → Script checks for model existence and warns if missing
- [Single-module simplification may need revisiting] → If new transformation modules are added, script structure can be extended
