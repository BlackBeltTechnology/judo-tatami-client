# AGENTS.md — `judo-tatami-esm2ui-etl/src/test/java/hu/blackbelt/judo/tatami/esm2ui`

ETL ESM→UI tests (moved from core; import `etl.Esm2Ui` / core `TransformationMode`). `dual/` = ETL vs Zeta parity, `perf/` = external-model benchmark. Fixture properties: `src/test/resources/external-model-tests.properties`. See change: split-etl-artifacts.

| File | Purpose |
| --- | --- |
| `AbstractModelTest.java` | Base fixture: loads ESM, runs transformation, validates UI model. |
| `Esm2UiApplicationTest.java` | Application-level UI generation. |
| `Esm2UiAuthenticationTest.java` | `Application.authentication` mapping, ETL + ZETA. Actor without principal: null. Actor with principal: realm, one EMAIL `Claim` bound to `myEmail`, and principal `ClassType` attribute flagged `isProfilePicture` from `profilePicture` annotation. |
| `Esm2UiBenchmarkTest.java` | `benchmarkTransformations` times `transform()` in ETL and ZETA: one warmup, 5 iterations each, on a generated 20-entity model with views, forms, tables, relations. Prints average / min / max; asserts only that an `Application` exists, no time limit. |
| `Esm2UiCorrectnessTest.java` | ETL vs Zeta correctness on external models (`@Tag("external")`, run with `-Dgroups=external`); `rackinspect` (sibling checkout) EQUIVALENT since the isTableDefined/isViewDefined fixes. See change: jng-6266-zeta-port. |
| `Esm2UiDataTest.java` | Data field/column mapping. |
| `Esm2UiLabelTest.java` | `ActionButton` label and icon mapping, ETL + ZETA. `testOnlyLabel`: accented label kept, icon null. `testOnlyIcon`: label null, `iconName` becomes `Button.icon`. |
| `Esm2UiOperationsTest.java` | Operation forms and call-operation actions. |
| `Esm2UiPageDefinitionTest.java` | Page definitions. |
| `Esm2UiPageTitleTest.java` | Page titles. |
| `Esm2UiPreviewTest.java` | `Esm2UiPreview` ETL preview. |
| `Esm2UiTableFilterTest.java` | Table filters. |
| `Esm2UiTableTest.java` | Tables. `testRelationColumns` (relation column, `customImplementation`) `testAccessTablePageRequiresNonQueryColumn` (no page, no orphan roots for an empty table) and `testLinkViewButtonRequiresNonEmptyTargetView` run ETL + ZETA. See change: jng-6266-zeta-port. |
| `Esm2UiVisualElementTest.java` | Visual elements. JNG-6266 FAB/alignment, VIRTUAL, ActionGroup buttons, SWITCH tests run ETL + ZETA. See change: jng-6266-zeta-port. |
| `EsmAccesspoint2UiApplicationTest.java` | Access-point application mapping. |
| `Northwind2UiApplicationTest.java` | `testNorthwindApplication` transforms `NorthwindEsmModel.fullDemo()` in ETL and ZETA; asserts an `Application` exists and its `navigationController` is the `NavigationController` found in the UI model. |
| `SimpleOrder2UiApplicationTest.java` | SimpleOrder end-to-end UI. |
| `SimpleOrderModel.java` | SimpleOrder ESM fixture builder. |
| `dual/AbstractDualTest.java` | Base for dual ETL+Zeta comparison tests. `runDual(Model, TestInfo)`; `runDualOn(EsmModel, name)` for a prebuilt ESM model (Northwind, Tatami models); `runEngineOn(EsmModel, name, TransformationMode)` runs one engine into fresh `urn:<name>-<mode>-ui`. See change: zeta-esm2ui-canonical-order, adopt-yaml-pipeline. |
| `dual/Esm2UiAnnotationDiffTest.java` | Dual: annotation / discriminated-call diffs. |
| `dual/Esm2UiBodyLogicDiffTest.java` | Dual: body-logic diffs. |
| `dual/Esm2UiCanonicalOrderDualTest.java` | Dual order tests: ordered `children` / `items` lists equal ETL (TP-1..TP-4 widget kinds, nesting, empty / single child, synthesized siblings; TP-6 navigation; TP-7 two actors, second pass leaves the first application alone; TP-8 Northwind with log capture and a ratchet of the known remaining id differences). See change: zeta-esm2ui-canonical-order. |
| `dual/Esm2UiConcurrencyTest.java` | Dual: concurrent transformation runs. |
| `dual/Esm2UiConditionalPropertiesDualTest.java` | Dual audit: stamps conditions on every ESM Component of the fixtures; Zeta conditions equal ETL per XMI id; `EXPECTED_RULES` guards coverage of every reachable `setVisualProperties` rule (data fields: one). Second test does same for subTheme, customImplementation, onBlur, stretch, fit, isInCard, col, row. Known rule-name id differences normalised. See change: JNG-6473, JNG-6479. |
| `dual/Esm2UiOperationStatefulDualTest.java` | `OperationType.isStateful` equals flag of executed operation in ETL and Zeta: MAPPED takes bound entity operation, abstract binding is stateful. See change: JNG-6476 |
| `dual/Esm2UiEtlParityDualTest.java` | Dual parity tests: TRF / TOT table filter `attributeType` (TP-11..TP-13), `buttonStyle` null / empty / text (TP-14), discriminated Link action ids of access views, no id collision (TP-15). See change: zeta-esm2ui-canonical-order. |
| `dual/Esm2UiExternalDiffTest.java` | Minimal `TestModelBuilders` models for ETL/Zeta differences found on external model rackinspect. PROB-*, BUG-*, CROSS-1, DIFF-1, DIFF-2 use `assertDualEquivalent`; DIFF-3..DIFF-6 (inherited operations) use `assertDualDiffers`, so fixing Zeta there turns them red. |
| `dual/Esm2UiOperationCallTargetDualTest.java` | D9 output-page call targets (JNG-6460). TP-30: Northwind inherited `changeShipment` call on InternationalOrderInfo output page targets `OperationUnmappedInputPageDefinition` (InternalUser, AuthInternalUser); no input-form / input-selector action targets its container; ETL = Zeta. TP-31: fixture `src/test/resources/esm2ui-call-targets/ActionGroupTest-esm.model` (copy of judo-tatami-tests @6967d7a2), parameterless `hateGod` keeps self-target. TP-32: 9 judo-tatami-tests models (Zeta) equal golden `esm2ui-call-targets/golden/<Model>.txt`, captured pre-fix via `-Desm2ui.captureCallTargetGolden=true`; skipped when models absent. See change: adopt-yaml-pipeline. |
| `dual/Esm2UiRuntimeDiffTest.java` | Dual: runtime diffs. |
| `dual/Esm2UiTatamiModelsOrderTest.java` | Dual: five Tatami models (RelationTest, CRUDActionsTest, OperationParametersTest, ActionGroupTest, DebateTest): ordered lists equal ETL, `ModelComparator` clean, no id collision / ambiguous position; skipped when `judo-tatami-tests/models` is absent (TP-16). See change: zeta-esm2ui-canonical-order. |
| `dual/OrderModelBuilders.java` | ESM fixtures for the order / parity dual tests (mixed widgets, nested containers, boundary groups, framed group, navigation, two actors, filters, button styles, two accesses). See change: zeta-esm2ui-canonical-order. |
| `dual/OrderedUiLists.java` | Order-sensitive comparison helpers (list signatures by containment path, `LogCapture` for `XMI ID COLLISION DETECTED` / `Ambiguous canonical position`). See change: zeta-esm2ui-canonical-order. |
| `dual/TestModelBuilders.java` | Hand-built ESM model builders for dual tests. |
| `perf/Esm2UiExternalModelTest.java` | Perf run on external models from `external-model-tests.properties`. |
