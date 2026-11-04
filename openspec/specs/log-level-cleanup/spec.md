# log-level-cleanup Specification

## Purpose
TBD - created by archiving change downgrade-technical-log-info-to-debug. Update Purpose after archive.
## Requirements
### Requirement: Transformation trace messages SHALL be at DEBUG level
All `LOG.info()` calls in ZETA transformation classes that log internal rule execution details (entry/exit, guard results, intermediate state) SHALL use `LOG.debug()`.

#### Scenario: No INFO output during normal transformation
- **WHEN** a transformation runs with INFO log level configured
- **THEN** no transformation trace messages SHALL appear in the log
- **AND** the `=== TRANSFORMATION METRICS ===` summary SHALL still appear

