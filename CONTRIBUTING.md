# Contributing to JUDO Tatami Client

## Development Environment

Make sure your environment meets these requirements:

- **Java 21** JDK (Zulu distribution recommended)
- **Maven 3.9.4+** (or use the included `./mvnw` wrapper)

For full environment setup instructions, see the parent project's [CONTRIBUTING guide](https://github.com/BlackBeltTechnology/judo-community/blob/develop/CONTRIBUTING.adoc).

## Project Structure

This is a multi-module Maven project. Each module has a distinct role in the ESM-to-UI transformation pipeline:

| Module | Role |
|--------|------|
| `judo-tatami-esm2ui` | Core transformation — converts ESM models to UI models via Epsilon ETL scripts |
| `judo-tatami-ui-validation` | Validates generated UI models |
| `judo-tatami-client-workflow` | Orchestrates the pipeline (parallel/sequential flows, metrics, caching) |
| `judo-tatami-client-workflow-maven-plugin` | Maven plugin that exposes the pipeline as a build goal |
| `judo-tatami-client-workflow-maven-plugin-test` | Integration tests for the plugin |
| `judo-tatami-client-workflow-maven-plugin-docs` | Plugin documentation (AsciiDoc) |

```mermaid
graph TD
    subgraph "Transformation Layer"
        ESM2UI[esm2ui]
        VAL[ui-validation]
    end
    subgraph "Orchestration Layer"
        WF[client-workflow]
    end
    subgraph "Build Integration"
        PLUGIN[maven-plugin]
        TEST[plugin-test]
        DOCS[plugin-docs]
    end

    WF --> ESM2UI
    WF --> VAL
    PLUGIN --> WF
    TEST -.-> PLUGIN
    DOCS -.-> PLUGIN
```

## Submitting an Issue

Before opening a new issue, search the [issue tracker](https://github.com/BlackBeltTechnology/judo-tatami-client/issues) — your problem may already have a resolution or ongoing discussion.

When filing a bug, include:

- Output of `java -version` and `mvn -version`
- Your `pom.xml` or `.flattened-pom.xml` (if relevant)
- A minimal reproduction case that demonstrates the failure

A focused, minimal reproduction helps maintainers isolate and fix the problem quickly.

[Open a new issue](https://github.com/BlackBeltTechnology/judo-tatami-client/issues/new/choose)

## Submitting a Pull Request

This project uses [GitHub's standard forking model](https://guides.github.com/activities/forking/). Fork the repository and submit PRs from your fork.

## Commands

### Run tests

```bash
./mvnw clean test
```

### Run full build

```bash
./mvnw clean install
```

### Run a single module's tests

```bash
./mvnw test -pl judo-tatami-esm2ui
```
