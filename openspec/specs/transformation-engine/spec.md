# Transformation Engine

## Overview

The core ESM-to-UI transformation engine converts Entity-Service Model (ESM) into a UI model using Eclipse Epsilon ETL (Epsilon Transformation Language). The transformation runs **per ActorType** -- each `ActorType` in ESM produces one `Application` in the UI model.

## Architecture

```
ESM Model (EsmModel)
  └─ per ActorType ──► esmToUi.etl ──► UI Model (UiModel)
                            │
                     imports ~40 ETL modules
                     + EOL operation libraries
```

### Entry Point

`Esm2Ui.executeEsm2UiTransformation(Esm2UiParameter)` iterates all `ActorType` instances, creates an Epsilon `ExecutionContext` with both models + injected Java objects (`actorType`, `esmUtils`, `uiUtils`), and runs `esmToUi.etl`.

### Parameters

- `esmModel` -- Source ESM model
- `uiModel` -- Target UI model
- `applicationType` -- "default" or custom
- `applicationColumns` -- Grid columns (default 12)
- `parallel` -- Enable parallelization
- `createTrace` -- Generate transformation trace
- `useCache` -- Epsilon cache usage

### ETL File Organization

```
judo-tatami-esm2ui/src/main/epsilon/
├── operations/           # EOL helper operations
│   ├── _importAll.eol    # Main import hub
│   ├── id.eol            # XMI ID generation
│   ├── transformationUtils.eol
│   ├── esm/              # ESM-side helpers (accesspoint, structure, type, ui)
│   └── ui/               # UI-side helpers (actionDefinition, pageContainer, etc.)
└── transformations/
    ├── ui/
    │   ├── esmToUi.etl   # Main entry point
    │   └── modules/      # ~40 ETL modules organized by domain
    └── preview/          # Lightweight single-element preview
```

### ETL Rule Patterns

- **`@greedy` rules**: Fire automatically for every matching ESM element
- **`@lazy` rules**: Invoked explicitly via `s.equivalent("RuleName")` or `s.equivalentDiscriminated("RuleName", id)`
- **`@abstract` rules**: Base templates extended by concrete rules
- **`@primary` rules**: Designate main transformation (not duplicated by lazy clones)

### XMI ID Convention

Deterministic IDs: `"actorTypeName/(esm/" + element.getId() + ")/RuleSuffix"`

### Position Tracking

`__pos` ConcurrentMap populated in `pre {}` block, enforced in `post {}` -- missing positions cause hard errors.

### Post-Processing

In `post {}` block:
1. Adds inherited elements to transfer objects via `addMissedInheritedElements()`
2. Sorts NavigationItems and Container children by position
3. Validates all container children have positions (hard error if missing)
4. Resolves icon names via `addMissingIcons()`

### Alphabetical Sorting (Java post-processing)

`Esm2Ui` sorts output alphabetically: Applications, Pages, PageContainers, DataElements, Relations, Attributes, Operations, Actions.

## Key Files

| File | Purpose |
|------|---------|
| `judo-tatami-esm2ui/.../Esm2Ui.java` | Main transformation entry point |
| `judo-tatami-esm2ui/.../Esm2UiWork.java` | Workflow integration |
| `epsilon/transformations/ui/esmToUi.etl` | Main ETL orchestrator |
| `epsilon/operations/_importAll.eol` | Operation library hub |
| `epsilon/operations/id.eol` | XMI ID generation |
| `epsilon/operations/transformationUtils.eol` | Shared utilities |

## ESM Metamodel (Source)

Package: `hu.blackbelt.judo.meta.esm`

- `ActorType` -- application actor (HUMAN/SYSTEM), holds accesses, claims, menu items
- `TransferObjectType` -- DTO with mapped/unmapped attributes, operations, view/form/table UI specs
- `EntityType extends TransferObjectType` -- persisted entity with constraints
- `Access` -- entry point exposed by actor, typed by TransferObjectType
- `RelationFeature` -- ASSOCIATION/COMPOSITION/AGGREGATION with cardinality
- `DataFeature` -- attribute (STORED/DERIVED/MAPPED/TRANSIENT)
- `Operation` -- instance/static/mapped operation with input/output parameters
- `TransferObjectForm/View/Table` -- UI layout specs embedded in ESM
- `OperationForm`, `TabularReferenceField`, `DataField`, `DataColumn` -- widget specs

## UI Metamodel (Target)

Package: `hu.blackbelt.judo.meta.ui`

- `Application` -- root; holds pages, pageContainers, dataElements, navigationController
- `PageDefinition` -- a page with container, actions, dialog settings
- `PageContainer extends Flex` -- named layout container (TABLE/FORM/VIEW type)
- `ActionDefinition` (abstract) -- 50+ concrete subtypes for CRUD, navigation, operation calls
- `Action` -- links ActionDefinition to target page/data element
- `ClassType` / `RelationType` / `AttributeType` -- data element descriptors
- `Table`, `Link`, `Input` subtypes, `Button`, `ButtonGroup` -- concrete widgets
- `NavigationController` / `NavigationItem` -- menu hierarchy
