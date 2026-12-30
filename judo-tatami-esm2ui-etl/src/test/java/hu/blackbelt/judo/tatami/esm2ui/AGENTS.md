# AGENTS.md — `judo-tatami-esm2ui-etl/src/test/java/hu/blackbelt/judo/tatami/esm2ui`

ETL ESM→UI tests (moved from core; import `etl.Esm2Ui` / core `TransformationMode`). `dual/` = ETL vs Zeta parity, `perf/` = external-model benchmark. Fixture properties: `src/test/resources/external-model-tests.properties`. See change: split-etl-artifacts.

| File | Purpose |
| --- | --- |
| `AbstractModelTest.java` | Base fixture: loads ESM, runs transformation, validates UI model. |
| `Esm2UiApplicationTest.java` | Application-level UI generation. |
| `Esm2UiAuthenticationTest.java` | Authentication-related UI elements. |
| `Esm2UiBenchmarkTest.java` | ETL timing benchmark. |
| `Esm2UiCorrectnessTest.java` | ETL vs Zeta correctness on external models (`@Tag("external")`, run with `-Dgroups=external`); `rackinspect` (sibling checkout) EQUIVALENT since the isTableDefined/isViewDefined fixes. See change: jng-6266-zeta-port. |
| `Esm2UiDataTest.java` | Data field/column mapping. |
| `Esm2UiLabelTest.java` | Label generation. |
| `Esm2UiOperationsTest.java` | Operation forms and call-operation actions. |
| `Esm2UiPageDefinitionTest.java` | Page definitions. |
| `Esm2UiPageTitleTest.java` | Page titles. |
| `Esm2UiPreviewTest.java` | `Esm2UiPreview` ETL preview. |
| `Esm2UiTableFilterTest.java` | Table filters. |
| `Esm2UiTableTest.java` | Tables. `testRelationColumns` (relation column, `customImplementation`) `testAccessTablePageRequiresNonQueryColumn` (no page, no orphan roots for an empty table) and `testLinkViewButtonRequiresNonEmptyTargetView` run ETL + ZETA. Also covers `pinned` of data (LEFT, NONE) and relation columns (RIGHT). See change: jng-6266-zeta-port, JNG-6443. |
| `Esm2UiVisualElementTest.java` | Visual elements. JNG-6266 FAB/alignment, VIRTUAL, ActionGroup buttons, SWITCH tests run ETL + ZETA. See change: jng-6266-zeta-port. |
| `EsmAccesspoint2UiApplicationTest.java` | Access-point application mapping. |
| `Northwind2UiApplicationTest.java` | Northwind end-to-end UI. |
| `SimpleOrder2UiApplicationTest.java` | SimpleOrder end-to-end UI. |
| `SimpleOrderModel.java` | SimpleOrder ESM fixture builder. |
| `dual/AbstractDualTest.java` | Base for dual ETL+Zeta comparison tests. |
| `dual/Esm2UiAnnotationDiffTest.java` | Dual: annotation / discriminated-call diffs. |
| `dual/Esm2UiBodyLogicDiffTest.java` | Dual: body-logic diffs. |
| `dual/Esm2UiConcurrencyTest.java` | Dual: concurrent transformation runs. |
| `dual/Esm2UiExternalDiffTest.java` | Dual: external model diffs. |
| `dual/Esm2UiRuntimeDiffTest.java` | Dual: runtime diffs. |
| `dual/TestModelBuilders.java` | Hand-built ESM model builders for dual tests. |
| `perf/Esm2UiExternalModelTest.java` | Perf run on external models from `external-model-tests.properties`. |
