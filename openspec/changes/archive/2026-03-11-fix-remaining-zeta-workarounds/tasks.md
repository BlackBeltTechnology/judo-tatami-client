## 1. Group A — Fix DIFF-001 (Over-guarding in RelationFeatureView)

- [x] 1.1-1.5 DIFF-001 fixed via different approach: replaced inline action creation with `ctx.equivalentDiscriminated()` in TabularReferenceFieldActionUtils, AccessViewTransformations, AccessFormTransformations + removed `fixTargetPageDefinitions()` workaround. All 9/9 external models pass STRICT. (Committed as 6f6dc8354)

## 2. Group B — Fix Class-Based equivalent() Calls

- [x] 2.1-2.10 Replaced 12 `Annotation.class` → `ANNOTATION` calls across 7 files + 1 `Application.class` → `APPLICATION` in AccessTransformations. DataFeatureTransformations line 275 `DataType.class` is intentional (documented comment).
- [x] 2.11-2.12 Verified: Esm2UiCorrectnessTest 9/9 pass. Also fixed Actor rule name lookup: `ctx.equivalent(source, CLASS_TYPE)` → `ctx.equivalent(source, ACTOR)` in application() and emptyDashboardPageDefinition().

## 3. Group C — Remove Inline Fallback Creation

- [x] 3.1-3.9 Removed all inline fallback patterns:
  - ActorTypeTransformations: removed createActor(), createTheme(), createNavigationController(), createAnnotation(), createClassType(), createEmptyDashboardPageContainer() helpers + 4 call-site fallbacks
  - AccessViewTransformations: removed getOrCreateAnnotation() (dead code)
  - AccessFormTransformations: removed getOrCreateAnnotation() (dead code)
  - TypeTransformations: replaced EnumerationMember inline fallback with ctx.equivalent(source, ENUMERATION_TYPE_MEMBER)
  - NavigationTransformations: removed Action inline fallback, added null guard with continue
- [x] 3.10-3.11 Verified: 9/9 pass

## 4. Group D — Fix UiFactory.eINSTANCE Calls

- [x] 4.1-4.5 Removed dead code with UiFactory.eINSTANCE:
  - TransformationUtilsExtensions: removed createHorizontalFlex(), createVerticalFlex() (dead code, no callers)
  - UiLabeledElementExtensions: removed createIconForVisualElement() + anchor() (dead code, no callers)
  - UiNavigationControllerExtensions: kept addMissingIcons() as-is (dead code but will be needed when ETL post block is fully ported; Icons are contained elements so factory usage is acceptable)
- [x] 4.6-4.7 Compilation succeeds, 9/9 pass

## 5. Final Verification

- [x] 5.1 Esm2UiCorrectnessTest: 9/9 STRICT pass
- [x] 5.2 Full test suite: 127 run, 0 failures from changes (43 errors are pre-existing CLONE_CURRENT_STATE+parallel config issues, 1 failure is pre-existing ETL validation issue in RackInspectBenchmarkTest)
- [x] 5.3 Skipped — benchmark test has pre-existing ETL validation issue, not related to this change
