# client-workflow Specification

## Purpose

Orchestrates the ESM-to-UI transformation pipeline by composing work units into sequential and parallel workflows using the tatami-core `WorkFlowEngine`. Manages model loading, execution coordination, metrics collection, and model persistence.

## Architecture

- **AbstractTatamiClientPipelineWorkflow** — Abstract base class that owns `TransformationContext`, `DefaultClientWorkflowSetupParameters`, and `WorkflowMetrics`. The `startDefaultWorkflow()` method constructs the workflow graph (parallel or sequential based on configuration) and executes it. Subclasses implement `loadModels()`.
- **DefaultWorkflowClient** — Concrete workflow that loads an ESM model via `WorkflowHelper.loadEsmModel()` and runs the default pipeline.
- **EsmDefaultWorkflowClient** — Alternative concrete workflow, functionally equivalent to `DefaultWorkflowClient`.
- **WorkflowHelper** — Factory and utility class that creates work units (`createEsm2UiWork()`, `createUiValidateWork()`), loads models into `TransformationContext`, and provides predicates for conditional execution.
- **DefaultClientWorkflowSetupParameters** — Builder-based configuration: `modelName`, `esmModel`/`esmModelSourceURI`, `runInParallel`, `useCache`, `enableMetrics`, `ignoreEsm2Ui`, `validateModels`.
- **DefaultClientWorkflowSave** — Static utility that saves ESM (XMI) and UI (XMI + JSON) models from `TransformationContext` to the file system.
- **WorkflowMetrics** — Interface extending `MetricsCollector` for tracking invocation/completion/failure counts and execution times.
- **DefaultWorkflowMetricsCollector** — Thread-safe implementation using `ConcurrentHashMap` with `AtomicInteger`/`AtomicLong`.
- **CheckWork** — Simple `Work` implementation that evaluates a `Supplier<Boolean>` predicate and returns COMPLETED or FAILED.

## Requirements

### Requirement: Pipeline orchestration

The workflow SHALL compose transformation and validation work units into a pipeline and execute them via the tatami-core `WorkFlowEngine`.

#### Scenario: Parallel execution
- **GIVEN** `DefaultClientWorkflowSetupParameters` with `runInParallel=true`
- **WHEN** `startDefaultWorkflow()` is called
- **THEN** independent work units SHALL execute in parallel using `aNewParallelFlow`

#### Scenario: Sequential execution
- **GIVEN** `DefaultClientWorkflowSetupParameters` with `runInParallel=false`
- **WHEN** `startDefaultWorkflow()` is called
- **THEN** work units SHALL execute sequentially using `aNewSequentialFlow`

#### Scenario: Skip ESM2UI transformation
- **GIVEN** `DefaultClientWorkflowSetupParameters` with `ignoreEsm2Ui=true`
- **WHEN** `startDefaultWorkflow()` is called
- **THEN** the `Esm2UiWork` step SHALL be omitted from the pipeline

#### Scenario: Include validation
- **GIVEN** `DefaultClientWorkflowSetupParameters` with `validateModels=true`
- **WHEN** `startDefaultWorkflow()` is called
- **THEN** a `UiValidationWork` step SHALL be included after the transformation

### Requirement: Model loading

`WorkflowHelper` SHALL load ESM and UI models into the `TransformationContext` from either pre-built model objects or URIs.

#### Scenario: Load ESM from URI
- **GIVEN** a valid `esmModelSourceURI` pointing to an ESM model file
- **WHEN** `WorkflowHelper.loadEsmModel(modelName, null, uri)` is called
- **THEN** the ESM model SHALL be loaded and stored in `TransformationContext`

#### Scenario: Load ESM from pre-built model
- **GIVEN** a pre-built `EsmModel` instance
- **WHEN** `WorkflowHelper.loadEsmModel(modelName, esmModel, null)` is called
- **THEN** the provided model SHALL be stored directly in `TransformationContext`

#### Scenario: Load UI model
- **GIVEN** a valid `uiModelSourceURI`
- **WHEN** `WorkflowHelper.loadUiModel(modelName, null, uri)` is called
- **THEN** the UI model SHALL be loaded and stored in `TransformationContext`

### Requirement: Conditional work execution

`WorkflowHelper` SHALL create conditional work units that check predicates before executing transformations.

#### Scenario: ESM2UI work with output check
- **WHEN** `WorkflowHelper.createEsm2UiWork()` is called
- **THEN** the returned `Work` SHALL first check `esm2UiOutputPredicate()` and skip execution if the UI model already exists

### Requirement: Model persistence

`DefaultClientWorkflowSave` SHALL save transformed models to the file system in appropriate formats.

#### Scenario: Save all models
- **GIVEN** a `TransformationContext` containing both ESM and UI models
- **WHEN** `DefaultClientWorkflowSave.saveModels(context, destination)` is called
- **THEN** the ESM model SHALL be saved as XMI, and the UI model SHALL be saved as both XMI and JSON

#### Scenario: Save with error handling
- **GIVEN** `catchError=true`
- **WHEN** saving fails for one model
- **THEN** the error SHALL be caught and logged, and saving SHALL continue for remaining models

### Requirement: Metrics collection

The workflow SHALL optionally collect execution metrics for each transformation step.

#### Scenario: Metrics enabled
- **GIVEN** `DefaultClientWorkflowSetupParameters` with `enableMetrics=true`
- **WHEN** the workflow completes
- **THEN** `WorkflowMetrics.getExecutionTimes()` SHALL contain timing data for each executed work unit

#### Scenario: Record invocation and completion
- **GIVEN** a `DefaultWorkflowMetricsCollector`
- **WHEN** `invokedTransformation("Esm2Ui")` followed by `stoppedTransformation("Esm2Ui", 1500, false)` is called
- **THEN** `getInvocationCounts()` SHALL return 1 for "Esm2Ui", `getCompletedCounts()` SHALL return 1, and `getExecutionTimes()` SHALL return 1500

### Requirement: CheckWork predicate evaluation

`CheckWork` SHALL evaluate a boolean supplier and report COMPLETED or FAILED.

#### Scenario: Predicate returns true
- **GIVEN** a `CheckWork` with a supplier returning `true`
- **WHEN** `call()` is invoked
- **THEN** the `WorkReport` SHALL have status `COMPLETED`

#### Scenario: Predicate returns false
- **GIVEN** a `CheckWork` with a supplier returning `false`
- **WHEN** `call()` is invoked
- **THEN** the `WorkReport` SHALL have status `FAILED`
