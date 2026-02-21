# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

**judo-tatami-client** transforms ESM (Entity-Service Model) into UI model using Eclipse Epsilon ETL (Epsilon Transformation Language). The ESM model describes domain entities, transfer objects, operations, and access points. The UI model describes the generated frontend: pages, containers, actions, navigation, and widgets.

The transformation runs **per ActorType** — each `ActorType` in ESM produces one `Application` in the UI model.

## Build Commands

```bash
# Full build with tests
mvn clean install

# Quick build (no tests, no frontend)
mvn clean install -DskipTests -DskipFrontendGeneration -DskipFrontendCompile

# Run a single test class
mvn test -pl judo-tatami-esm2ui -Dtest=Esm2UiOperationsTest

# Run a single test method
mvn test -pl judo-tatami-esm2ui -Dtest=Esm2UiOperationsTest#testCalculatePageActions

# Build a single module
mvn install -pl judo-tatami-esm2ui -DskipTests
```

Java 21 required. Uses `${revision}` (CI-friendly versioning) resolved by flatten-maven-plugin.

## Module Structure

| Module | Purpose |
|--------|---------|
| `judo-tatami-esm2ui` | Core ESM→UI transformation (ETL rules + Java) |
| `judo-tatami-ui-validation` | Validates generated UI model |
| `judo-tatami-client-workflow` | Orchestrates transformation pipeline (ESM→UI→validate) |
| `judo-tatami-client-workflow-maven-plugin` | Maven Mojo exposing the workflow as a build step |
| `judo-tatami-client-workflow-maven-plugin-test` | Integration test for the Maven plugin |
| `judo-tatami-client-workflow-maven-plugin-docs` | Plugin documentation |

## Architecture

### Transformation Flow

```
ESM Model (EsmModel)
  └─ per ActorType ──► esmToUi.etl ──► UI Model (UiModel)
                            │
                     imports ~40 ETL modules
                     + EOL operation libraries
```

`Esm2Ui.executeEsm2UiTransformation()` iterates all `ActorType` instances, creates an Epsilon `ExecutionContext` with both models + injected Java objects (`actorType`, `esmUtils`, `uiUtils`), and runs `esmToUi.etl`. Post-processing sorts elements alphabetically.

### ETL File Organization (`judo-tatami-esm2ui/src/main/epsilon/`)

```
operations/           # EOL helper operations (id.eol, transformationUtils.eol)
  esm/                # ESM-side helpers (accesspoint, structure, type, ui)
  ui/                 # UI-side helpers (actionDefinition, pageContainer, etc.)
transformations/
  ui/
    esmToUi.etl       # Main entry point — imports all modules
    modules/
      accesspoint/    # ActorType → Application, Access → pages
      namespace/      # Annotations, MimeTypes
      operation/      # Operations, Parameters
      structure/      # Class, DataFeature, RelationFeature → tables/views/forms
      type/           # Primitives → DataType mappings
      ui/             # Widgets: containers, fields, columns, tabular refs, operation forms
      visualelement/  # TransferObject → PageContainer (Form/Table/View)
  preview/            # Lightweight single-element preview transformation
```

### ETL Rule Patterns

- **`@greedy` rules**: fire automatically for every matching ESM element
- **`@lazy` rules**: invoked explicitly via `s.equivalent("RuleName")` or `s.equivalentDiscriminated("RuleName", id)`
- **XMI IDs**: deterministic — `"actorTypeName/(esm/" + element.getId() + ")/RuleSuffix"`
- **Position tracking**: `__pos` ConcurrentMap populated in `pre {}` block, enforced in `post {}` — missing positions cause hard errors
- **Post-processing**: `post {}` block resolves navigation icons, sorts NavigationItems and Container children by position

### ESM Metamodel (source) — key types

Package: `hu.blackbelt.judo.meta.esm`

- `ActorType` — application actor (HUMAN/SYSTEM), holds accesses, claims, menu items
- `TransferObjectType` — DTO with mapped/unmapped attributes, operations, view/form/table UI specs
- `EntityType` extends `TransferObjectType` — persisted entity with constraints
- `Access` — entry point exposed by actor, typed by TransferObjectType
- `RelationFeature` — ASSOCIATION/COMPOSITION/AGGREGATION with cardinality
- `DataFeature` — attribute (STORED/DERIVED/MAPPED/TRANSIENT)
- `Operation` — instance/static/mapped operation with input/output parameters
- `TransferObjectForm/View/Table` — UI layout specs embedded in ESM (containers, fields, columns)
- `OperationForm`, `TabularReferenceField`, `DataField`, `DataColumn` — widget specs

### UI Metamodel (target) — key types

Package: `hu.blackbelt.judo.meta.ui`

- `Application` — root; holds pages, pageContainers, dataElements, navigationController
- `PageDefinition` — a page with container, actions, dialog settings
- `PageContainer` extends `Flex` — named layout container (TABLE/FORM/VIEW type)
- `ActionDefinition` (abstract) — 50+ concrete subtypes: CRUD, navigation, operation calls, selectors
- `Action` — links ActionDefinition to target page/data element
- `ClassType` / `RelationType` / `AttributeType` — data element descriptors in `ui.data` package
- `Table`, `Link`, `Input` subtypes, `Button`, `ButtonGroup` — concrete widgets
- `NavigationController` / `NavigationItem` — menu hierarchy

### Workflow Pipeline

`EsmDefaultWorkflowClient` chains: load ESM → `Esm2UiWork` → `UiValidationWork` → save UI. The `AbstractTatamiClientPipelineWorkflow` supports parallel step execution with metric collection.

## Test Structure

Tests live in `judo-tatami-esm2ui/src/test/java/hu/blackbelt/judo/tatami/esm2ui/`.

- **`AbstractModelTest`** — base class: creates empty ESM+UI models in `@BeforeEach`, saves to `target/` in `@AfterEach`. `transform()` validates ESM, runs ETL, validates UI.
- **`Esm2UiOperationsTest`** — primary unit test: builds ESM in-memory, asserts action counts/types on generated pages
- **`SimpleOrderModel`** — shared fixture builder: creates a complete order domain model with operations and UI elements
- **`Esm2UiWorkTest`** — workflow integration test using NorthwindEsmModel
- **Domain-specific tests**: `Esm2UiDataTest`, `Esm2UiTableTest`, `Esm2UiVisualElementTest`, `Esm2UiPageDefinitionTest`, `Esm2UiAuthenticationTest`, `Esm2UiLabelTest`, `Esm2UiTableFilterTest`, `Esm2UiPageTitleTest`, `Esm2UiPreviewTest`
- **Full-model tests**: `Northwind2UiApplicationTest`, `SimpleOrder2UiApplicationTest`

Test pattern: build ESM in-memory → call `transform()` → query UI model with `allUi(Type.class)` → assert structure.

## Key Dependencies

- **Eclipse Epsilon** (`epsilon-runtime-execution`): ETL/EOL/EVL execution engine
- **EMF** (Eclipse Modeling Framework): metamodel infrastructure, model loading/saving
- **judo-tatami-core**: workflow abstractions (`TransformationWork`, `TransformationContext`)
- **judo-meta-esm / judo-meta-ui**: the source and target metamodel JARs
- **Lombok**: `@Builder`, `@Slf4j`, etc. throughout
