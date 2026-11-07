## Why

The judo-tatami-jsl project has a convenient `execute-performance-tests.sh` script for running ETL-vs-ZETA performance comparison tests with configurable iterations, warmup, and comparison modes. judo-tatami-client has the test infrastructure (`RackInspectBenchmarkTest`, `Esm2UiBenchmarkTest`, `Esm2UiExternalModelTest`) but no shell script to run them easily, and no Maven `performance` profile to include `@Tag("performance")` tests.

## What Changes

- Add a `performance` Maven profile to include `@Tag("performance")` tagged tests (excluded by default)
- Create `execute-performance-tests.sh` shell script modeled after judo-tatami-jsl's version, adapted for the single-module (`esm2ui`) structure of this project
- Support CLI options: `--test` (benchmark/external/rackinspect/all), `--iterations`, `--no-warmup`, `--comparison-mode`, `--models-dir`

## Capabilities

### New Capabilities
- `performance-test-execution`: Shell script and Maven profile for running ESM2UI performance comparison tests with configurable parameters

### Modified Capabilities

## Impact

- New file: `execute-performance-tests.sh` in project root
- Modified: `pom.xml` (parent) or `judo-tatami-esm2ui/pom.xml` — add `performance` profile
- No code changes to existing test classes
- No dependency changes
