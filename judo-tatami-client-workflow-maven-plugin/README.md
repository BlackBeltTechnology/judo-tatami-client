# JUDO Tatami Client Workflow Maven Plugin

## Overview

This Maven plugin integrates the JUDO Tatami Client transformation pipeline into your build. It generates UI models (and optionally frontend client code) from ESM (Enterprise Structural Model) inputs.

The plugin exposes a single goal — `default-workflow` — which runs during the `compile` phase by default.

## How It Works

```mermaid
sequenceDiagram
    participant Maven as Maven Build
    participant Mojo as DefaultWorkflowMojo
    participant Aether as Artifact Resolver
    participant Client as DefaultWorkflowClient
    participant Save as DefaultClientWorkflowSave

    Maven->>Mojo: execute() at compile phase
    Mojo->>Aether: resolve ESM artifact (mvn: or file: URL)
    Aether-->>Mojo: ESM model file
    Mojo->>Client: create & configure workflow
    Client->>Client: startDefaultWorkflow()
    Client-->>Mojo: WorkReport (success/failure)
    Mojo->>Save: saveModels() to destination
```

The plugin supports loading models from:
- **Maven artifacts** (`mvn:groupId:artifactId:version!path/in/jar`)
- **Local files** (`file:path/to/model`)

It can also extract models from archives (ZIP, TAR, GZIP, BZIP2).

## Key Configuration Parameters

| Parameter | Default | Description |
|-----------|---------|-------------|
| `esm` | — | ESM model artifact URL (required) |
| `ui` | — | Pre-built UI model URL (optional, skips transformation) |
| `destination` | `target/classes/model` | Output directory for generated models |
| `modelName` | auto-detected | Name for the output model |
| `runInParallel` | `true` | Run transformations in parallel |
| `enableMetrics` | `true` | Collect execution timing metrics |
| `ignoreEsm2Ui` | `false` | Skip ESM-to-UI transformation |
| `validateModels` | `false` | Run UI model validation after transformation |
| `saveModels` | `false` | Persist intermediate models |
| `overrides` | — | List of override artifact URLs |

## Documentation

For detailed usage examples and configuration reference, see the [documentation module](../judo-tatami-client-workflow-maven-plugin-docs).
