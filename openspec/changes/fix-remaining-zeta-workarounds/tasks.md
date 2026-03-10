## 1. Group A — Fix DIFF-001 (Over-guarding in RelationFeatureView)

- [ ] 1.1 Add `buildRelationFeatureViewLinkModel()` to `TestModelBuilders` — minimal ESM model with TabularReferenceField (link type) whose RelationFeature target has a View, triggering RelationFeatureView + TabularReferenceFieldLinkViewAction
- [ ] 1.2 Add RED test `testDiff001_targetPageDefinitionNull` in `Esm2UiRuntimeDiffTest` — run DUAL, assert ETL == Zeta STRICT, verify it fails with `targetPageDefinition: null vs PageDefinition`
- [ ] 1.3 Fix `RelationFeatureViewTransformations.java` — remove early null returns at lines 135-137 and 142-144 (the over-guarding), let the rule create PageDefinition even if container is null
- [ ] 1.4 Verify RED test now passes (GREEN) — remove `@Disabled` annotation
- [ ] 1.5 Run `Esm2UiCorrectnessTest` — verify 9/9 external models pass (rackinspect difference resolved)

## 2. Group B — Fix Class-Based equivalent() Calls

- [ ] 2.1 Add `buildAnnotationModel()` to `TestModelBuilders` — minimal ESM model with ActorType + EntityType + Annotations on attributes, triggering the Annotation equivalent path
- [ ] 2.2 Add RED test `testGroupB_classBasedEquivalent` in a new `Esm2UiWorkaroundFixTest` — DUAL test asserting ETL == Zeta
- [ ] 2.3 Replace `ctx.equivalent(annotation, Annotation.class)` with `ctx.equivalent(annotation, ANNOTATION)` in `ActorTypeTransformations.java` (3 occurrences)
- [ ] 2.4 Replace in `AccessTransformations.java` — `Annotation.class` → `ANNOTATION` (1 occurrence), `Application.class` → `APPLICATION` (1 occurrence)
- [ ] 2.5 Replace in `TabularTransformations.java` — `Annotation.class` → `ANNOTATION` (3 occurrences)
- [ ] 2.6 Replace in `DataFieldTransformations.java` — `Annotation.class` → `ANNOTATION` (2 occurrences)
- [ ] 2.7 Replace in `RelationFeatureTransformations.java` — `Annotation.class` → `ANNOTATION` (1 occurrence)
- [ ] 2.8 Replace in `DataFeatureTransformations.java` — `DataType.class` → `DATA_TYPE` (1 occurrence)
- [ ] 2.9 Replace in `AccessViewTransformations.java` — `Annotation.class` → `ANNOTATION` (1 occurrence)
- [ ] 2.10 Replace in `AccessFormTransformations.java` — `Annotation.class` → `ANNOTATION` (1 occurrence)
- [ ] 2.11 Verify RED test passes (GREEN) — remove `@Disabled` if it was disabled
- [ ] 2.12 Run `Esm2UiCorrectnessTest` — verify 9/9 still pass

## 3. Group C — Remove Inline Fallback Creation

- [ ] 3.1 Add `buildActorTypeWithAnnotationsModel()` to `TestModelBuilders` — ESM model with ActorType + principal + Access + Annotations, triggering the createActor/createTheme/createAnnotation fallback paths
- [ ] 3.2 Add RED test `testGroupC_inlineFallbackCreation` in `Esm2UiWorkaroundFixTest`
- [ ] 3.3 Remove `createActor()` helper and all `if (actor == null) { actor = createActor(...) }` patterns in `ActorTypeTransformations.java`
- [ ] 3.4 Remove `createTheme()` helper in `ActorTypeTransformations.java`
- [ ] 3.5 Remove `createNavigationController()` helper in `ActorTypeTransformations.java`
- [ ] 3.6 Remove `createAnnotation()` helper in `ActorTypeTransformations.java`
- [ ] 3.7 Remove `getOrCreateAnnotation()` in `AccessViewTransformations.java` — replace with direct `ctx.equivalent(annotation, ANNOTATION)`
- [ ] 3.8 Remove `getOrCreateAnnotation()` in `AccessFormTransformations.java` — replace with direct `ctx.equivalent(annotation, ANNOTATION)`
- [ ] 3.9 Remove EnumerationMember inline fallback in `TypeTransformations.java`
- [ ] 3.10 Verify RED test passes (GREEN)
- [ ] 3.11 Run `Esm2UiCorrectnessTest` — verify 9/9 still pass

## 4. Group D — Fix UiFactory.eINSTANCE Calls

- [ ] 4.1 Add `buildNavigationIconModel()` to `TestModelBuilders` — ESM model triggering Icon/Flex creation in extension classes
- [ ] 4.2 Add RED test `testGroupD_factoryCallFix` in `Esm2UiWorkaroundFixTest`
- [ ] 4.3 Fix `TransformationUtilsExtensions.java` — replace 2 `UiFactory.eINSTANCE.createFlex()` with ctx-based creation (add ctx parameter)
- [ ] 4.4 Fix `UiLabeledElementExtensions.java` — replace 1 `UiFactory.eINSTANCE.createIcon()` with ctx-based creation
- [ ] 4.5 Fix `UiNavigationControllerExtensions.java` — replace 2 `UiFactory.eINSTANCE.createIcon()` with ctx-based creation
- [ ] 4.6 Verify RED test passes (GREEN)
- [ ] 4.7 Run `Esm2UiCorrectnessTest` — verify 9/9 still pass

## 5. Final Verification

- [ ] 5.1 Run full `Esm2UiCorrectnessTest` with STRICT mode and XMI ID comparison — all 9 external models pass
- [ ] 5.2 Run all DUAL tests (tags: runtime-diff, body-logic, annotation-diff, concurrency) — verify no regressions
- [ ] 5.3 Run `Esm2UiBenchmarkTest` — verify performance is not degraded
