# maven-plugin Specification

## Purpose

Provides a Maven plugin that integrates the JUDO Tatami Client transformation pipeline into Maven builds. The plugin's `default-workflow` goal resolves ESM model artifacts, executes the transformation workflow, and saves the resulting models to the build output directory.

## Architecture

- **DefaultWorkflowMojo** — Maven Mojo (`@Mojo(name="default-workflow", defaultPhase=COMPILE)`) that serves as the entry point. It resolves model artifacts (via Aether or file system), configures and creates a `DefaultWorkflowClient`, executes the pipeline, and saves output using `DefaultClientWorkflowSave`. Supports `mvn:` and `file:` URL protocols and can extract models from archives (JAR, ZIP, TAR, GZIP, BZIP2).
- **ClientParam** — Parameter POJO for model configuration with `uri`, `load`, and `save` fields.
- **AdditionalFile** — Parameter POJO for extra files with `source` and `dest` fields.

Key Maven parameters: `esm`, `ui`, `destination`, `modelName`, `runInParallel`, `enableMetrics`, `ignoreEsm2Ui`, `validateModels`, `overrides`, `additionalFiles`, `saveModels`.

## Requirements

### Requirement: Maven goal execution

The plugin SHALL provide a `default-workflow` goal that executes during the `compile` phase by default.

#### Scenario: Standard execution with ESM artifact
- **GIVEN** a Maven project with the plugin configured and `esm` parameter set to a Maven artifact URL (`mvn:groupId:artifactId:version!path`)
- **WHEN** the `compile` phase is executed
- **THEN** the plugin SHALL resolve the artifact, load the ESM model, run the transformation, and save results to the `destination` directory

#### Scenario: Execution with file-based ESM model
- **GIVEN** `esm` parameter set to a `file:` URL
- **WHEN** `execute()` is called
- **THEN** the model SHALL be loaded directly from the file system without artifact resolution

### Requirement: Artifact resolution

The plugin SHALL resolve Maven artifacts using the Aether repository system.

#### Scenario: Resolve artifact from remote repository
- **GIVEN** an `esm` parameter in `mvn:groupId:artifactId:version` format
- **WHEN** `getArtifact(url)` is called
- **THEN** the artifact SHALL be resolved from configured Maven repositories and the local file path returned

#### Scenario: Resolve artifact with embedded path
- **GIVEN** an artifact URL with embedded path (`mvn:groupId:artifactId:version!internal/path.model`)
- **WHEN** `getArtifact(url)` is called
- **THEN** the artifact SHALL be resolved and the file at the internal path SHALL be extracted from the archive

### Requirement: Archive extraction

The plugin SHALL extract model files from compressed archives.

#### Scenario: Extract from JAR/ZIP archive
- **GIVEN** a resolved artifact that is a JAR or ZIP file and a path within the archive
- **WHEN** `getFileFromArchive(archive, path)` is called
- **THEN** the file at the specified path SHALL be extracted to a temporary location and its path returned

### Requirement: Auto-detect model name

The plugin SHALL auto-detect the model name from the ESM model content when `modelName` is not explicitly configured.

#### Scenario: Model name not set
- **GIVEN** `modelName` parameter is null
- **WHEN** `execute()` is called
- **THEN** the model name SHALL be derived from the first `Application` element found in the ESM model's resource set

### Requirement: Classloader configuration

The plugin SHALL configure a URLClassLoader containing all project and plugin dependencies.

#### Scenario: Set context classloader
- **WHEN** `execute()` starts
- **THEN** `setContextClassLoader()` SHALL create a URLClassLoader with compile classpath entries and plugin artifacts, and set it as the thread's context classloader

### Requirement: Model overrides

The plugin SHALL support applying model overrides from additional artifacts.

#### Scenario: Override models provided
- **GIVEN** an `overrides` list containing one or more artifact URLs
- **WHEN** `execute()` is called
- **THEN** each override artifact SHALL be resolved and its model content SHALL be applied on top of the base ESM model

### Requirement: Save models to destination

The plugin SHALL save transformed models to the configured destination directory.

#### Scenario: Default destination
- **GIVEN** no custom `destination` configured
- **WHEN** the workflow completes successfully
- **THEN** models SHALL be saved to `${project.basedir}/target/classes/model`

#### Scenario: Save intermediate models
- **GIVEN** `saveModels=true`
- **WHEN** the workflow completes
- **THEN** intermediate transformation models SHALL also be persisted alongside final output
