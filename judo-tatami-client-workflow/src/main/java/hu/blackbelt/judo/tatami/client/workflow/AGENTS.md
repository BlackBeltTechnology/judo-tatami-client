# AGENTS.md — `judo-tatami-client-workflow/src/main/java/hu/blackbelt/judo/tatami/client/workflow`

Client-side workflow API. It loads ESM and UI models into a `TransformationContext`, runs the transformation pipeline, saves the models, and collects metrics.

| File | Purpose |
| --- | --- |
| `AbstractTatamiClientPipelineWorkflow.java` | Abstract base of the client workflows. Constructor builds the `TransformationContext` and `metrics` (null when `enableMetrics` is false). `startDefaultWorkflow` throws `IllegalStateException` on a failed report. Local `verifier` is unused. |
| `CheckWork.java` | `Work` running a `Supplier<Boolean>`: `true` gives COMPLETED, `false` gives FAILED with `IllegalStateException`. A supplier exception gives FAILED with that exception. |
| `DefaultClientWorkflowSave.java` | Static saver: `saveModels` writes `<model>-esm.model` and calls `saveUiModel`, which writes `-ui.model` and `-ui.json`. `catchError` swallows write failures. `setXMIID` falls through from the `XMIResource` branch into a cast to `JsonUuidResource`, so XMI resources fail with a cast exception. |
| `DefaultClientWorkflowSetupParameters.java` | Lombok builder `defaultClientWorkflowSetupParameters()` with `esmModel`, `esmModelSourceURI`, `@NonNull modelName` and flags. Defaults: `runInParallel`, `useCache`, `enableMetrics` true; `ignoreEsm2Ui`, `validateModels` false. `useCache` has no reader in this module. |
| `DefaultWorkflowClient.java` | Concrete workflow; `loadModels` loads only the ESM model. Body is identical to `EsmDefaultWorkflowClient`. |
| `DefaultWorkflowMetricsCollector.java` | `WorkflowMetrics` on `ConcurrentHashMap`s. `stoppedTransformation` never increments the completed or failed counters. `getFailedCounts` returns the completed-counts map. Execution time is stored divided by 1000000. |
| `EsmDefaultWorkflowClient.java` | Concrete workflow; `loadModels` loads only the ESM model. Same as `DefaultWorkflowClient` except for the class name. |
| `ThrowingCosumerWrapper.java` | Static adapters from `ThrowingConsumer` to `Consumer`. `executeWrapper(silent, …)` picks `quietConsumerWrapper`, which swallows every exception, or `throwingConsumerWrapper`, which wraps it in `RuntimeException`. Class name misspells "Consumer". |
| `WorkflowHelper.java` | Loads ESM and UI models into the `TransformationContext` and builds the `Esm2UiWork` and `UiValidationWork` steps. `loadEsmModel` ignores its `modelName` argument. The label in `createUiValidateWork` says "Psm model" but the check is for `UiModel`. |
| `WorkflowMetrics.java` | Interface extending `MetricsCollector` with four views: `getInvocationCounts`, `getCompletedCounts`, `getFailedCounts`, `getExecutionTimes`. |
