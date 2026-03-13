## 1. BUG-A: Icon ClassCastException

- [x] 1.1 Add `buildIconWithIconNameModel()` to `TestModelBuilders.java`: Actor → EntityType E1 with a View containing one `Icon` element with `iconName="gesture"` set
- [x] 1.2 Add `testBugA_iconClassCastException()` to `Esm2UiExternalDiffTest.java` calling `buildIconWithIconNameModel()` and asserting `assertDualEquivalent(result)` — expect RED
- [x] 1.3 Add constant `ICON_ICON = "IconIcon"` to `Esm2UiConstraintNames.java`; also fixed `ICON = "IconVisualElement"` to match ETL rule name
- [x] 1.4 Add `@Lazy @Greedy @TransformRule(name = ICON_ICON)` in `IconTransformations.java` that creates `UI::Icon` (not `IconImage`) and sets `iconName` from source
- [x] 1.5 Update `iconVisualElement()` rule to call `ctx.equivalent(source, ICON_ICON)`; also add Group parent case to `addToContainer()`
- [x] 1.6 Run `testBugA_iconClassCastException()` — verify GREEN; run `testCreateTabBar` and `testCreateVisualElements` — verify GREEN

## 2. BUG-B: additionalMaskAttributes missing

- [x] 2.1 Add `buildTableWithAdditionalMaskFeaturesModel()` to `TestModelBuilders.java`: Actor → EntityType with `email` attribute, table view with `additionalMaskFeatures` set to `email`
- [x] 2.2 Add `testBugB_additionalMaskAttributesMissing()` to `Esm2UiExternalDiffTest.java` — expect RED
- [x] 2.3 Investigate and fix the `additionalMaskAttributes` mapping in `TabularTransformations.java` and/or `TabularReferenceFieldTableTransformations.java` — trace why `getRoot()` returns null or why the attribute is silently skipped
- [x] 2.4 Run `testBugB_additionalMaskAttributesMissing()` — verify GREEN; run `testEntityPageTitlesFromLabels` and `testSmallTables` — verify GREEN

## 3. BUG-C: Unreachable ClassType emitted

- [x] 3.1 Add `buildUnreachableTransferObjectTypeModel()` to `TestModelBuilders.java`: Actor → E1 (via T1), T3 extends T2 which extends T1, only T1 and T3 exposed; T2 not directly accessible
- [x] 3.2 Add `testBugC_unreachableClassTypeEmitted()` to `Esm2UiExternalDiffTest.java` — expect RED (Zeta emits T2 ClassType, ETL does not)
- [x] 3.3 Add reachability guard to `ClassTransformations.java:classType()`: only add to `application.dataElements` when `EsmClassExtensions.isGenerated(source, actorType)` is true (use `ctx.call()` for caching)
- [x] 3.4 Run `testBugC_unreachableClassTypeEmitted()` — verify GREEN; run `testCreateClassTypeFromClassWithAttributes` — verify GREEN

## 4. BUG-D: Annotations not propagated to PageContainer

- [x] 4.1 Add `buildAnnotatedTableViewModel()` to `TestModelBuilders.java`: Actor → EntityType E1, table annotated with `@hello`, view annotated with `@hello`, form annotated with `@hello`
- [x] 4.2 Add `testBugD_annotationNotPropagatedToContainer()` to `Esm2UiExternalDiffTest.java` — expect RED
- [x] 4.3 In `TransferObjectTableTransformations.java`: add annotation propagation loop — iterate `source.getAppliedAnnotations()`, call `ctx.equivalent(annotation, ANNOTATION)`, add to `target.getAnnotations()`
- [x] 4.4 In `TransferObjectFormTransformations.java` and `TransferObjectViewTransformations.java`: same annotation propagation (only if missing)
- [x] 4.5 Run `testBugD_annotationNotPropagatedToContainer()` — verify GREEN; run `testEntityPagesWithoutTitle` — verify GREEN

## 5. BUG-E: BulkCallAction.actionDefinition null

- [x] 5.1 Add `buildBulkTableOperationModel()` to `TestModelBuilders.java`: Actor → EntityType E1 with a `tableOperation` marked `isBulk=true`, with an `OperationForm` referencing an operation
- [x] 5.2 Add `testBugE_bulkCallActionDefinitionNull()` to `Esm2UiExternalDiffTest.java` — expect RED (UI validation failure or null actionDefinition)
- [x] 5.3 In `AccessTableTransformations.java` bulk branch (around line 217–227): after retrieving `operationCallAction`, add `actionDef = ctx.equivalentDiscriminated(operationForm, ..., "OperationFormTableBulkCallActionDefinition", tableDiscriminatorId)` and call `operationCallAction.setActionDefinition(actionDef)`; also set `actionDef.setTargetType(targetClassType)` if non-null
- [x] 5.4 Run `testBugE_bulkCallActionDefinitionNull()` — verify GREEN; run `testCallOperationActions` — verify GREEN

## 6. Full test suite verification

- [x] 6.1 Run full `Esm2UiExternalDiffTest` — all tests must pass
- [x] 6.2 Run `Esm2UiDataTest`, `Esm2UiPageTitleTest`, `Esm2UiTableTest`, `Esm2UiOperationsTest`, `Esm2UiVisualElementTest` — all 7 previously-failing tests must now pass
- [x] 6.3 Run full `judo-tatami-esm2ui` test module — 0 failures, 0 errors (132 tests passed)
