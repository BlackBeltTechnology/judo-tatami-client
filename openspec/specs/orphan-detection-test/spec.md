# orphan-detection-test Specification

## Purpose
TBD - created by archiving change fix-orphan-action-definitions. Update Purpose after archive.
## Requirements
### Requirement: Orphan detection test for ZETA model output

The `Esm2UiCorrectnessTest` SHALL include an orphan detection check that scans the ZETA UI model's `Resource.getContents()` for `ActionDefinition` subtype elements that are at root level (i.e., have no `eContainer()`).

#### Scenario: Orphan count does not exceed known baseline

- **GIVEN** the rackinspect ESM model is transformed via ZETA
- **WHEN** the resulting UI model's resource contents are scanned
- **THEN** the number of root-level `ActionDefinition` elements SHALL be at most 14 (the known baseline for `ParameterlessCallOperationActionDefinition` orphans)

#### Scenario: Orphan count decrease is captured

- **GIVEN** a future fix reduces the number of orphan ActionDefinitions
- **WHEN** the test runs
- **THEN** the test SHALL still pass (since it asserts `<=` not `==`)
- **AND** the developer SHOULD update the baseline constant to the new lower value

#### Scenario: New orphans cause test failure

- **GIVEN** a code change introduces additional orphan ActionDefinitions
- **WHEN** the test runs with the rackinspect model
- **THEN** the test SHALL fail, reporting the actual orphan count vs the expected maximum

### Requirement: Orphan details logged for debugging

When orphans are detected, the test SHALL log each orphan's XMI ID and class name to aid debugging.

#### Scenario: Orphan details in test output

- **WHEN** the orphan detection test finds orphan elements
- **THEN** each orphan's class name and XMI ID (if available) SHALL be logged at INFO level

