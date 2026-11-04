# judo-tatami-client

[![Build](https://github.com/BlackBeltTechnology/judo-tatami-client/actions/workflows/build.yml/badge.svg?branch=develop)](https://github.com/BlackBeltTechnology/judo-tatami-client/actions/workflows/build.yml)

## Overview

JUDO Tatami Client is the client-side transformation pipeline for the JUDO framework. It takes an ESM (Enterprise Structural Model) as input and transforms it into a UI model that drives frontend code generation. The pipeline is orchestrated by a workflow engine that supports parallel execution, caching, validation, and metrics collection.

The project ships as a set of Maven modules — from the core transformation engine through to a Maven plugin that integrates the pipeline into any build.

## Module Structure

```mermaid
graph TD
    ESM2UI[judo-tatami-esm2ui<br/>Core ESM → UI transformation]
    VAL[judo-tatami-ui-validation<br/>UI model validation]
    WF[judo-tatami-client-workflow<br/>Pipeline orchestration]
    PLUGIN[judo-tatami-client-workflow-maven-plugin<br/>Maven build integration]
    TEST[judo-tatami-client-workflow-maven-plugin-test<br/>Plugin integration tests]
    DOCS[judo-tatami-client-workflow-maven-plugin-docs<br/>AsciiDoc documentation]

    WF --> ESM2UI
    WF --> VAL
    PLUGIN --> WF
    TEST -.->|tests| PLUGIN
    DOCS -.->|documents| PLUGIN
```

## How the Transformation Works

The pipeline follows a clear sequence: load an ESM model, transform it into a UI model using Epsilon ETL scripts, optionally validate the result, and save the outputs.

```mermaid
sequenceDiagram
    participant Mojo as DefaultWorkflowMojo
    participant Client as DefaultWorkflowClient
    participant Helper as WorkflowHelper
    participant E2U as Esm2UiWork
    participant Epsilon as Zeta engine (ETL via add-on)
    participant Val as UiValidationWork

    Mojo->>Client: startDefaultWorkflow()
    Client->>Helper: loadModels()
    Helper-->>Client: TransformationContext loaded
    Client->>E2U: execute()
    E2U->>Epsilon: Esm2UiZetaTransformation.execute() (ETL mode: Esm2UiEtlEngine add-on)
    Epsilon-->>E2U: UI model populated
    Client->>Val: execute()
    Val-->>Client: validation result
    Client-->>Mojo: WorkReport
    Mojo->>Mojo: saveModels() to destination
```

## Key Dependencies

```mermaid
graph LR
    subgraph External
        EMF[Eclipse EMF<br/>Model framework]
        EPS[Epsilon Runtime<br/>ETL transformations]
        CORE[Tatami Core<br/>Workflow engine]
        JACK[EMFCloud Jackson<br/>JSON serialization]
        OSGi[OSGi Framework<br/>Bundle packaging]
    end
    subgraph Project
        ESM2UI[esm2ui] --> EMF
        ESM2UI --> EPS
        WF[workflow] --> CORE
        WF --> ESM2UI
        PLUGIN[maven-plugin] --> WF
        PLUGIN --> JACK
        ESM2UI --> OSGi
    end
```

## Quick Start

### Build everything

```bash
./mvnw clean install
```

### Build without tests (fast iteration)

```bash
./mvnw clean install -DskipTests
```

### Run tests

```bash
./mvnw test
```

### Run a single test

```bash
./mvnw test -pl judo-tatami-esm2ui -Dtest=Esm2UiApplicationTest
```

## Maven Plugin Usage

The Maven plugin goal `default-workflow` executes the full pipeline during the `compile` phase. See the [plugin documentation](judo-tatami-client-workflow-maven-plugin/README.md) for configuration details.

## Requirements

- **Java 21** JDK
- **Maven 3.9.4+** (wrapper included via `./mvnw`)

## License

[Eclipse Public License 2.0 (EPL-2.0)](https://www.eclipse.org/org/documents/epl-2.0/EPL-2.0.txt)
