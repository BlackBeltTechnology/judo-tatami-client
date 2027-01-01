# AGENTS.md — `judo-tatami-client-workflow/src/test/java/hu/blackbelt/judo/tatami/client/workflow`

JUnit tests and fixtures for the client workflow: save behaviour, the ESM workflow, and a large ESM test model.

| File | Purpose |
| --- | --- |
| `DefaultClientWorkflowSaveTest.java` | JUnit tests for `DefaultClientWorkflowSave`. TP-1 compares `saveModels` output with `frozenPreRefactorSaveModels`, a copy of the production code. The copy has the same fall-through in `frozenSetXMIID`, so TP-1 cannot catch it. Other tests cover overwrite, missing UI model and failing writes. |
| `EsmDefaultWorkflowTest.java` | JUnit tests running `EsmDefaultWorkflowClient` on the generated model. `testTrasformationContextLoad` and `testTrasformationContextPartialLoad` have identical bodies and no assertions. |
| `EsmTestModel.java` | Fixture: `FILE_LOCATION` = `target/test-classes/esm/`, `ESM_NAME` = `-esm.model`. `createEsmModelAndSave(modelName)` saves an `EsmModel` built from `SimpleOrderModel.createSimpleOrderModel()`. |
| `SimpleOrderModel.java` | Fixture builder for a large ESM model with UI elements (713 lines; read by declarations). `createSimpleOrderModel` sets static `formForTest`, `tableForTest` and `viewForTest`. `setFormForTransferObjectType`, `setTableForTransferObjectType` and `setViewForTransferObjectType` attach UI elements to transfer objects. |
