# Workflow Pipeline

## Overview

Orchestrates the transformation pipeline: load ESM model, run ESM-to-UI transformation, validate UI model, save results. Supports parallel execution and metrics collection.

## Architecture

```
Maven Plugin (DefaultWorkflowMojo)
  └─ DefaultWorkflowClient
      └─ startDefaultWorkflow()
          ├─ loadModels()
          ├─ Conditional Esm2UiWork
          │   └─ Esm2Ui.executeEsm2UiTransformation()
          ├─ Conditional UiValidationWork
          │   └─ UiValidator.validateUi()
          └─ Returns WorkReport + Metrics
```

## Core Classes

### AbstractTatamiClientPipelineWorkflow

**Base class** for workflow orchestration.

- `startDefaultWorkflow()` -- main execution:
  1. Loads ESM/UI models via `loadModels()`
  2. Creates conditional Esm2Ui and UI validation works
  3. Builds sequential/parallel workflow
  4. Executes via WorkFlowEngine
  5. Returns WorkReport with metrics

- Parallelization:
  - If `runInParallel=true`: `sequential(parallel(esm2Ui), validate)`
  - Else: `sequential(esm2Ui, validate)`

### DefaultWorkflowClient / EsmDefaultWorkflowClient

Concrete implementations that override `loadModels()` to call `workflowHelper.loadEsmModel()`.

### WorkflowHelper

Factory helper for workflow construction:
- `loadEsmModel()` -- loads or accepts pre-built ESM
- `loadUiModel()` -- loads or accepts pre-built UI
- `createEsm2UiWork()` -- conditional transformation work
- `createUiValidateWork()` -- conditional validation work
- `getUiModelClientApplications()` -- streams Applications from UI model

### DefaultClientWorkflowSetupParameters

Configuration (Lombok Builder):
- `esmModel` / `esmModelSourceURI` -- model source
- `modelName` (@NonNull) -- identifier
- `runInParallel` (default true)
- `useCache` (default true)
- `enableMetrics` (default true)
- `ignoreEsm2Ui` (default false)
- `validateModels` (default false)

## Metrics Collection

### DefaultWorkflowMetricsCollector

Thread-safe metrics using ConcurrentHashMap:
- `invokedTransformation(name)` -- counts invocations
- `stoppedTransformation(name, time, failed)` -- records completion
- `getInvocationCounts()` / `getCompletedCounts()` / `getFailedCounts()`
- `getExecutionTimes()` -- milliseconds per transformation

## Model Persistence

### DefaultClientWorkflowSave

- `saveModels(context, dest)` -- saves ESM and UI models
- `saveToJson(uiModel, file)` -- serializes UI model to JSON

**File naming:**
- ESM: `{modelName}-esm.model`
- UI: `{modelName}-ui.model` and `{modelName}-ui.json`

**JSON serialization:** EMFModule with custom reference serialization for DataElement and ActionDefinition types.

## OSGi Integration

### Esm2UiTransformationService

`@Component(immediate=true)` OSGi service:
- `install(EsmModel, applicationType, applicationColumns)` -- creates UiModel and runs transformation
- `uninstall(EsmModel)` -- cleanup

### Esm2UiTransformationEsmModelTracker

Extends `AbstractModelTracker<EsmModel>`:
- Automatic UI generation when ESM model is registered
- Concurrent maps of registrations and models

## Key Files

| File | Purpose |
|------|---------|
| `judo-tatami-client-workflow/.../AbstractTatamiClientPipelineWorkflow.java` | Pipeline base |
| `judo-tatami-client-workflow/.../DefaultWorkflowClient.java` | Default implementation |
| `judo-tatami-client-workflow/.../WorkflowHelper.java` | Factory helper |
| `judo-tatami-client-workflow/.../DefaultClientWorkflowSetupParameters.java` | Configuration |
| `judo-tatami-client-workflow/.../DefaultWorkflowMetricsCollector.java` | Metrics |
| `judo-tatami-client-workflow/.../DefaultClientWorkflowSave.java` | Persistence |
| `judo-tatami-client-workflow/.../CheckWork.java` | Conditional check |
| `judo-tatami-esm2ui/.../osgi/Esm2UiTransformationService.java` | OSGi service |
| `judo-tatami-esm2ui/.../osgi/Esm2UiTransformationEsmModelTracker.java` | Model tracker |

## Tests

- `Esm2UiWorkTest` -- workflow integration (uses NorthwindEsmModel)
- `EsmDefaultWorkflowTest` -- workflow pipeline test
