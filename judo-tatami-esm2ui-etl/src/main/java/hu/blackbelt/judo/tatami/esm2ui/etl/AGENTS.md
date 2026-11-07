# judo-tatami-esm2ui-etl/src/main/java/hu/blackbelt/judo/tatami/esm2ui/etl
ETL entry points of the ESM→UI stage plus engine adapter. Sub-package `.etl` keeps core and add-on split-package free.
| File | Purpose |
|---|---|
| `Esm2Ui.java` | Dual facade (moved from core). Exports `Esm2UiParameter` (builder `esm2UiParameter`), `executeEsm2UiTransformation(Esm2UiParameter)`, `calculateEsm2UiTransformationScriptURI()`, `SCRIPT_ROOT_TATAMI_ESM_2_UI`. Default ETL; ZETA delegates to core `Esm2UiZetaTransformation`. Uses core `TransformationMode`. See change: split-etl-artifacts. |
| `Esm2UiEtlEngineImpl.java` | Implements core `Esm2UiEtlEngine`. Ctor `()` uses `Esm2Ui.calculateEsm2UiTransformationScriptURI()`; ctor `(URI)` for OSGi. `execute(...)` runs `Esm2Ui.executeEsm2UiTransformation` in ETL mode with work-parameter values. Loaded by `ServiceLoader` or `Esm2UiEtlEngineComponent`. See change: split-etl-artifacts. |
| `Esm2UiPreview.java` | ETL-only preview of one `VisualElement` (`esmToUiPreview.etl`). Exports `executeEsm2UiTransformation(...)` overloads (return JSON), `calculateEsm2UiPreviewTransformationScriptURI()`, `exportPageDefinitionToJson`, `getXMIID`, `SCRIPT_ROOT_TATAMI_ESM_2_UI_PREVIEW`. Moved from core. See change: split-etl-artifacts. |
