## ADDED Requirements

### Requirement: Convention-based model discovery
`AbstractExternalModelTest` SHALL provide a `discoverModels()` method that scans a base directory for model files matching the convention `{name}/{conventionSubPath}/{name}-{modelType}.model`, where `{name}` is the top-level directory name.

#### Scenario: Discover models from judo-tatami-tests/models
- **WHEN** `discoverModels()` is called with base directory pointing to `judo-tatami-tests/models/`, modelType `"esm"`, and conventionSubPath `"application/model/target/generated-resources/model"`
- **THEN** it SHALL return an `ExternalModelConfig` for each subdirectory that contains a matching `{name}-esm.model` file

#### Scenario: Skip directories without matching model file
- **WHEN** a subdirectory exists but does not contain a matching model file (e.g. `Sandbox/` has no ESM model)
- **THEN** that directory SHALL be excluded from the returned stream

#### Scenario: Skip non-directory entries
- **WHEN** the base directory contains files (e.g. `pom.xml`, `LICENSE.txt`)
- **THEN** those entries SHALL be ignored

#### Scenario: Base directory does not exist
- **WHEN** `discoverModels()` is called with a base directory that does not exist
- **THEN** it SHALL return an empty stream and log a warning

### Requirement: Discovered model config correctness
Each discovered `ExternalModelConfig` SHALL have `modelName` set to the directory name, `modelDirectory` set to the resolved `{name}/{conventionSubPath}` path, and `exists` set to `true`.

#### Scenario: Model config fields
- **WHEN** a model is discovered at `ActionGroupTest/application/model/target/generated-resources/model/ActionGroupTest-esm.model`
- **THEN** `modelName` SHALL be `"ActionGroupTest"`, `modelDirectory` SHALL resolve to the `generated-resources/model` directory, and `exists` SHALL be `true`
