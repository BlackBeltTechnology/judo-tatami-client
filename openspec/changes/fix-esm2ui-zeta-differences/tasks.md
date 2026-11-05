## 0. TDD: Create Failing Dual Tests (reproduce problems before fixing)
- [x] 0.1 Add `buildNavigationItemLabelModel()` to TestModelBuilders
- [x] 0.2 Add `buildActionButtonStretchModel()` to TestModelBuilders
- [x] 0.3 Add `buildInheritedOperationFaultModel()` to TestModelBuilders
- [x] 0.4 Add DIFF-1, DIFF-2, DIFF-3 dual tests to Esm2UiExternalDiffTest

## 1. Fix NavigationItem Label Fallback — DONE
- [x] 1.1 Replace local `getUiLabel` with `EsmVisualElementExtensions.getUiLabel(source)`
- [x] 1.3 DIFF-1 test passes with `assertDualEquivalent`

## 2. Fix Button Stretch Mapping — DONE
- [x] 2.1 Add `asUiStretch()` mapping in `ActionButtonTransformations.java`
- [x] 2.2 DIFF-2 test passes with `assertDualEquivalent`

## 3. Fix Operation Fault Placement — DONE
- [x] 3.1 Add fault mapping loop in `Esm2UiZetaTransformation.mapOperationType()`
- [x] 3.2 Fix mapOperationType in OperationFormInputTransformations for inherited operations
- [x] 3.3 Fix mapOperationType in OperationFormOutputTransformations for inherited operations

## 4. Remaining DIFF-3 Diffs (2 structural + XMI ID) — MOVED to `fix-inherited-operation-parameter-mapping`
- [x] 4.1 MOVED: CloneOperationType discriminator → see `fix-inherited-operation-parameter-mapping` task 3.1
- [x] 4.2 MOVED: dataElement on parent Input::Form page → see `fix-inherited-operation-parameter-mapping` task 4.1
- [x] 4.3 MOVED: targetDataElement on child OperationFormCallAction → see `fix-inherited-operation-parameter-mapping` task 5.1

## 5. Verification — DONE
- [x] 5.1 All 143 tests pass (0 failures, 0 errors)
- [x] 5.2 Esm2UiCorrectnessTest external models pass (rackinspect, ActionGroupTest, OperationParametersTest)
- [x] 5.3 No regressions in Esm2UiOperationsTest, Esm2UiPageDefinitionTest
- [x] 5.4 All 25 dual tests pass
