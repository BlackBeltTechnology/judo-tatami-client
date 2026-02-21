# Maven Plugin

## Overview

Maven Mojo that exposes the ESM-to-UI transformation workflow as a build step. Handles artifact resolution, classloader configuration, model loading, and result persistence.

## Mojo Configuration

**Class:** `DefaultWorkflowMojo`
**Goal:** `default-workflow`
**Default Phase:** `COMPILE`
**Dependency Resolution:** `COMPILE` scope

## Maven Parameters

| Parameter | Type | Default | Description |
|-----------|------|---------|-------------|
| `esm` | String | -- | ESM model artifact (mvn: URL or file path) |
| `ui` | String | -- | UI model artifact (mvn: URL or file path) |
| `destination` | File | `target/classes/model` | Output directory |
| `modelName` | String | -- | Model identifier |
| `runInParallel` | Boolean | true | Parallelization flag |
| `enableMetrics` | Boolean | true | Metrics collection |
| `ignoreEsm2Ui` | Boolean | false | Skip transformation |
| `validateModels` | Boolean | false | Run validation |
| `overrides` | List\<String\> | -- | Override URIs |
| `additionalFiles` | List\<AdditionalFile\> | -- | Extra files to include |
| `saveModels` | Boolean | false | Persist output models |

## Artifact Resolution

### Supported URL Formats

- `mvn:groupId/artifactId/version` -- Maven artifact
- `file:///path/to/file` -- Local file
- Relative file paths

### Archive Support

Extracts models from:
- JAR files
- ZIP files
- TAR.GZ archives
- TAR.BZ2 archives

### Aether Integration

Uses Maven Aether for artifact resolution:
- `RepositorySystem` and `RepositorySystemSession`
- Remote repository resolution
- Local repository cache

## Classloader Configuration

The Mojo configures a custom URLClassLoader combining:
1. Project compile classpath
2. Plugin classpath
3. Additional dependency JARs

This ensures Epsilon, EMF, and metamodel classes are available during transformation.

## Execution Flow

1. Set context classloader with project + plugin dependencies
2. Resolve ESM artifact and load model name
3. Create `DefaultWorkflowClient`
4. Load ESM/UI models via `WorkflowHelper`
5. Execute `startDefaultWorkflow()`
6. Save models if `saveModels=true` or error occurred

## Configuration Classes

### ClientParam

- `uri` (String) -- model URI
- `load` (Boolean, default true)
- `save` (Boolean, default true)

### AdditionalFile

- `dest` (String) -- destination path
- `source` (String) -- source path

## Plugin Test Module

**Module:** `judo-tatami-client-workflow-maven-plugin-test`

Tests 3 execution modes:
1. ESM from file to UI
2. ESM from Maven artifact to UI
3. ESM from file with overrides to UI

Uses `maven-verifier-plugin` to verify output files exist.

## Build Configuration

### OSGi Manifest

The esm2ui module bundles transformation scripts:
```
Esm2Ui-Transformation-ScriptRoot: tatami/esm2ui/transformations/ui
```

### Resource Bundling

Epsilon scripts from `src/main/epsilon/` are copied to `target/classes/tatami/esm2ui/` and included in the bundle JAR.

## Key Files

| File | Purpose |
|------|---------|
| `judo-tatami-client-workflow-maven-plugin/.../DefaultWorkflowMojo.java` | Maven Mojo |
| `judo-tatami-client-workflow-maven-plugin/.../ClientParam.java` | Model config |
| `judo-tatami-client-workflow-maven-plugin/.../AdditionalFile.java` | Extra file config |
| `judo-tatami-client-workflow-maven-plugin-test/pom.xml` | Integration test config |

## Dependencies

- `maven-plugin-api` (3.1.0)
- `maven-artifact` (2.2.1)
- `maven-project` (2.0.6)
- `maven-core` (3.2.3)
- `commons-compress` (1.20) -- archive extraction
- `swagger-core` (1.5.21) -- API metadata
