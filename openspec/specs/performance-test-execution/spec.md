## ADDED Requirements

### Requirement: Performance Maven profile
The parent `pom.xml` SHALL define a `performance` profile that configures surefire to include tests tagged with `@Tag("performance")`.

#### Scenario: Profile includes performance-tagged tests
- **WHEN** `mvn test -Pperformance -pl judo-tatami-esm2ui` is executed
- **THEN** tests annotated with `@Tag("performance")` SHALL be included in the test run

#### Scenario: Default build excludes performance tests
- **WHEN** `mvn test` is executed without `-Pperformance`
- **THEN** tests annotated with `@Tag("performance")` SHALL NOT be executed

### Requirement: Shell script with test selection
The script `execute-performance-tests.sh` SHALL accept a `--test` option with values: `benchmark`, `external`, `rackinspect`, `all`. Default SHALL be `external`.

#### Scenario: Run specific test class
- **WHEN** `./execute-performance-tests.sh --test benchmark` is executed
- **THEN** the script SHALL run `Esm2UiBenchmarkTest` via Maven

#### Scenario: Run all tests
- **WHEN** `./execute-performance-tests.sh --test all` is executed
- **THEN** the script SHALL run `Esm2UiBenchmarkTest`, `Esm2UiExternalModelTest`, and `RackInspectBenchmarkTest` sequentially

#### Scenario: Default test selection
- **WHEN** `./execute-performance-tests.sh` is executed without `--test`
- **THEN** the script SHALL run `Esm2UiExternalModelTest`

### Requirement: Configurable iterations
The script SHALL accept `--iterations N` to set the number of ZETA iterations per model, passed as `-Djudo.test.zeta.iterations=N`. Default SHALL be 3.

#### Scenario: Custom iterations
- **WHEN** `./execute-performance-tests.sh --iterations 5` is executed
- **THEN** Maven SHALL receive `-Djudo.test.zeta.iterations=5`

### Requirement: Configurable warmup
The script SHALL accept `--no-warmup` to disable the warmup phase, passed as `-Djudo.test.warmup=false`. Default SHALL be enabled.

#### Scenario: Disable warmup
- **WHEN** `./execute-performance-tests.sh --no-warmup` is executed
- **THEN** Maven SHALL receive `-Djudo.test.warmup=false`

### Requirement: Configurable comparison mode
The script SHALL accept `--comparison-mode MODE` with values `STRICT`, `STRUCTURAL`, `LENIENT`, passed as `-Djudo.test.comparison.mode=MODE`. Default SHALL be `STRICT`.

#### Scenario: Set comparison mode
- **WHEN** `./execute-performance-tests.sh --comparison-mode LENIENT` is executed
- **THEN** Maven SHALL receive `-Djudo.test.comparison.mode=LENIENT`

### Requirement: External models directory
The script SHALL accept `--models-dir PATH` to set an additional model discovery directory, passed as `-Djudo.test.discovery.basedir=PATH`.

#### Scenario: Specify models directory
- **WHEN** `./execute-performance-tests.sh --models-dir /path/to/models` is executed
- **THEN** Maven SHALL receive `-Djudo.test.discovery.basedir=/path/to/models`

### Requirement: Help output
The script SHALL accept `-h` or `--help` and display usage information.

#### Scenario: Show help
- **WHEN** `./execute-performance-tests.sh --help` is executed
- **THEN** the script SHALL display usage information and exit with code 0
