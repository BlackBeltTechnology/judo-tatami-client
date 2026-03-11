## ADDED Requirements

### Requirement: Parameterized correctness test for all discovered models
`Esm2UiCorrectnessTest` SHALL be a `@ParameterizedTest` that runs for each auto-discovered ESM model. Each test invocation SHALL execute both ETL and ZETA transformations and compare the output.

#### Scenario: All 34 models are tested
- **WHEN** the test suite runs with `judo-tatami-tests/models/` available
- **THEN** each discovered model SHALL be tested as an independent parameterized test case

#### Scenario: Successful equivalence
- **WHEN** ETL and ZETA produce equivalent UI models for a given ESM model
- **THEN** the test case for that model SHALL pass

#### Scenario: Difference detected
- **WHEN** ETL and ZETA produce non-equivalent UI models for a given ESM model
- **THEN** the test case for that model SHALL fail with a summary of differences

### Requirement: Independent test execution
Each parameterized test case SHALL execute independently. A failure for one model SHALL NOT prevent other models from being tested.

#### Scenario: One model fails, others continue
- **WHEN** model `ActionGroupTest` fails comparison but `CRUDActionsTest` succeeds
- **THEN** `ActionGroupTest` SHALL be reported as failed and `CRUDActionsTest` SHALL be reported as passed

### Requirement: Test tagging
`Esm2UiCorrectnessTest` SHALL be annotated with `@Tag("external")` to allow inclusion/exclusion via Maven surefire groups.

#### Scenario: Exclude external tests from build
- **WHEN** Maven is run with `-DexcludedGroups=external`
- **THEN** `Esm2UiCorrectnessTest` SHALL be skipped

### Requirement: Graceful handling of missing models directory
The test SHALL use `Assumptions.assumeTrue()` to skip gracefully when the models directory is not available.

#### Scenario: Models directory not checked out
- **WHEN** `judo-tatami-tests/models/` does not exist at the expected relative path
- **THEN** all test cases SHALL be skipped (not failed)

### Requirement: No performance measurement
The correctness test SHALL NOT include warmup runs, iteration counts, or timing measurements. It is purely a correctness comparison.

#### Scenario: Simple execution
- **WHEN** a model is tested
- **THEN** ETL and ZETA SHALL each run exactly once with no warmup
