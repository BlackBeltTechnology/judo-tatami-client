# ui-validation Specification

## Purpose

Validates generated UI models for structural and semantic correctness using the `UiValidator` from `judo-meta-ui`. Integrates into the workflow pipeline as a work unit.

## Architecture

- **UiValidationWork** — Work unit (`extends AbstractTransformationWork`) that retrieves the UI model from `TransformationContext` and runs it through `UiValidator`. Validation results are captured via `StringBuilderLogger`.
- **StringBuilderLogger** — A `Logger` implementation that accumulates log output into an in-memory `StringBuilder`. Supports optional delegation to a real SLF4J logger. Configurable log level via `LogLevel` enum.
- **LogLevel** — Enum (`ERROR, WARN, INFO, DEBUG, TRACE`) with utility methods for level matching and determination from a Logger instance.

## Requirements

### Requirement: UI model validation

The module SHALL validate UI models loaded in the `TransformationContext` and report any issues.

#### Scenario: Valid UI model
- **GIVEN** a `TransformationContext` containing a valid UI model
- **WHEN** `UiValidationWork.execute()` is called
- **THEN** validation SHALL complete without errors and the work report SHALL indicate `COMPLETED`

#### Scenario: Invalid UI model
- **GIVEN** a `TransformationContext` containing a UI model with structural errors
- **WHEN** `UiValidationWork.execute()` is called
- **THEN** validation errors SHALL be logged via `StringBuilderLogger` and the work report SHALL indicate `FAILED`

### Requirement: String-based log capture

The `StringBuilderLogger` SHALL implement the SLF4J `Logger` interface and capture all log output in a `StringBuilder` for programmatic access.

#### Scenario: Capture validation log output
- **GIVEN** a `StringBuilderLogger` instance
- **WHEN** multiple `info()`, `warn()`, and `error()` calls are made
- **THEN** `getBuffer()` SHALL return the concatenated log messages

#### Scenario: Delegate to underlying logger
- **GIVEN** a `StringBuilderLogger` constructed with a real `Logger` instance
- **WHEN** log methods are called
- **THEN** messages SHALL be both appended to the buffer AND forwarded to the delegate logger

#### Scenario: Flush buffer
- **GIVEN** a `StringBuilderLogger` with accumulated content and a delegate logger
- **WHEN** `flush()` is called
- **THEN** the buffer content SHALL be written to the delegate logger and the buffer SHALL be cleared

### Requirement: Log level matching

The `LogLevel` enum SHALL support determining which log levels match a given threshold.

#### Scenario: ERROR level matching
- **WHEN** `LogLevel.getMatchingLogLevels(LogLevel.ERROR)` is called
- **THEN** the returned set SHALL contain only `ERROR`

#### Scenario: DEBUG level matching
- **WHEN** `LogLevel.getMatchingLogLevels(LogLevel.DEBUG)` is called
- **THEN** the returned set SHALL contain `ERROR`, `WARN`, `INFO`, and `DEBUG`
