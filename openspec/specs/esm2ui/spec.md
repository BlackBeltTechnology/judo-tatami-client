# esm2ui Specification

## Purpose

Transforms ESM (Enterprise Structural Model) models into UI models using Epsilon ETL transformation scripts. This is the core transformation engine of the judo-tatami-client pipeline.

## Architecture

The module has three main components:

- **Esm2Ui** — Static transformation engine that executes Epsilon ETL scripts (`esmToUi.etl`) against ESM models to produce UI model elements. Iterates over `ActorType` elements in the ESM model. Configurable via `Esm2Ui.Esm2UiParameter` (builder pattern).
- **Esm2UiWork** — Workflow-compatible work unit (`extends AbstractTransformationWork`) that wraps `Esm2Ui` for use in the tatami-core `WorkFlowEngine`. Configured via `Esm2UiWork.Esm2UiWorkParameter`.
- **Esm2UiPreview** — Preview transformation that generates JSON for a single `VisualElement` without running the full pipeline. Used for live preview scenarios.

OSGi integration:
- **Esm2UiTransformationEsmModelTracker** — Tracks ESM model registrations and automatically produces UI models
- **Esm2UiTransformationService** — Service component for programmatic ESM→UI transformation

Transformation scripts location: `src/main/epsilon/transformations/` with root constant `SCRIPT_ROOT_TATAMI_ESM_2_UI = "tatami/esm2ui/transformations/ui/"`.

## Requirements

### Requirement: ESM to UI model transformation

The module SHALL transform an ESM model into a corresponding UI model by executing Epsilon ETL scripts against each ActorType in the ESM model.

#### Scenario: Standard transformation with default parameters
- **GIVEN** a valid `EsmModel` containing one or more `ActorType` elements
- **WHEN** `Esm2Ui.executeEsm2UiTransformation()` is called with an `Esm2UiParameter` referencing the ESM model and an empty UI model
- **THEN** the UI model SHALL be populated with `Application`, `PageDefinition`, `NavigationController`, and related UI elements corresponding to each ActorType

#### Scenario: Transformation with parallel execution
- **GIVEN** a valid ESM model and `Esm2UiParameter` with `parallel=true`
- **WHEN** the transformation is executed
- **THEN** multiple ActorType transformations SHALL execute concurrently

#### Scenario: Transformation with caching enabled
- **GIVEN** `Esm2UiParameter` with `useCache=true`
- **WHEN** the same ESM model is transformed more than once
- **THEN** cached transformation results SHALL be reused where applicable

### Requirement: Workflow integration via Esm2UiWork

The module SHALL provide a `Work` implementation compatible with the tatami-core `WorkFlowEngine`.

#### Scenario: Execute as work unit
- **GIVEN** a `TransformationContext` containing an ESM model under the key `EsmModel`
- **WHEN** `Esm2UiWork.execute()` is called
- **THEN** the transformation SHALL execute and store the resulting UI model back into the `TransformationContext`

#### Scenario: Custom transformation script root
- **GIVEN** an `Esm2UiWork` constructed with a custom `transformationScriptRoot` URI
- **WHEN** `execute()` is called
- **THEN** the transformation SHALL load ETL scripts from the provided URI instead of the default classpath location

### Requirement: Preview transformation

The module SHALL support generating a JSON preview of a single `VisualElement` without running the full pipeline.

#### Scenario: Generate preview JSON for a PageDefinition
- **GIVEN** a valid ESM model and a `VisualElement` reference
- **WHEN** `Esm2UiPreview.executeEsm2UiTransformation()` is called
- **THEN** a JSON string representing the resulting `PageDefinition` SHALL be returned

#### Scenario: Export PageDefinition to JSON
- **WHEN** `Esm2UiPreview.exportPageDefinitionToJson(page)` is called with a `PageDefinition`
- **THEN** a JSON string representation of the page SHALL be returned

### Requirement: Script URI calculation

The module SHALL provide methods to locate transformation scripts at runtime.

#### Scenario: Calculate default script URI
- **WHEN** `Esm2Ui.calculateEsm2UiTransformationScriptURI()` is called
- **THEN** a URI pointing to `tatami/esm2ui/transformations/ui/` relative to the class location SHALL be returned

#### Scenario: Calculate preview script URI
- **WHEN** `Esm2UiPreview.calculateEsm2UiPreviewTransformationScriptURI()` is called
- **THEN** a URI pointing to `tatami/esm2ui/transformations/preview/` SHALL be returned

### Requirement: OSGi service registration

The module SHALL automatically track ESM model service registrations and produce corresponding UI model services.

#### Scenario: ESM model installed
- **GIVEN** the `Esm2UiTransformationEsmModelTracker` component is active
- **WHEN** an `EsmModel` service is registered in the OSGi registry
- **THEN** the tracker SHALL transform it and register a corresponding `UiModel` service

#### Scenario: ESM model uninstalled
- **GIVEN** a previously tracked `EsmModel` service
- **WHEN** the `EsmModel` service is unregistered
- **THEN** the corresponding `UiModel` service SHALL be unregistered
