## 1. Test infrastructure (DONE — model builders + RED tests)

- [x] 1.1 `buildOperationFormPageDataElementModel()` in TestModelBuilders — DIFF-4
- [x] 1.2 `buildOperationFormCallActionTargetDataElementModel()` in TestModelBuilders — DIFF-5
- [x] 1.3 `buildInheritedOperationFullParityModel()` in TestModelBuilders — DIFF-6
- [x] 1.4-1.7 All DIFF tests pass in RED phase (assertDualDiffers), 17 Esm2UiExternalDiffTest tests pass

## 2. Fix CloneOperationType discriminated parameter mapping — DONE

- [x] 2.1 Pass `targetSource` into `mapOperationType()` for correct discriminator computation
- [x] 2.2 `originalOperationType` reference set on cloned operations
- [x] 2.3 Parent's OperationType retains its own parameters
- [x] 2.4 **Framework finding**: `CLONE_CURRENT_STATE` + `OriginalTracker` uses `(sourceIdentity, ruleName)` as key, NOT discriminator. Cannot change discriminator format without causing side effects. Must keep raw `IdExtensions.getId(targetClassType)`.

## 3. Fix OperationFormCallAction.targetDataElement — DONE

- [x] 3.1 Added `fixInheritedOperationTargetDataElements()` post-processing method
- [x] 3.2 Scans pages for actions with null targetDataElement and OperationFormCallAction name pattern
- [x] 3.3 Finds cloned OperationType in target ClassType and sets targetDataElement

## 4. Fix PageDefinition.dataElement for inherited operation forms — DEFERRED

- [ ] 4.1 ETL produces null on declaring class Input/Output pages when operation is inherited
- [ ] 4.2 Heuristic approach failed (too broad — affects non-inherited operations in larger models)
- [ ] 4.3 Post-processing approach failed (param container is still the original, not displaced)
- [ ] 4.4 Root cause: ETL returns a CLONE from mapOperationType whose input/output are null (not yet populated). Zeta returns the original (eagerly populated). Requires matching ETL's lazy evaluation semantics which are tied to CLONE_CURRENT_STATE first-call ordering.

## 5. Remaining structural diffs per test

| Test | Structural Diffs | Description |
|------|-----------------|-------------|
| DIFF-3 | 1 | dataElement on declaring class Input page |
| DIFF-4 | 1 | dataElement on declaring class Input page |
| DIFF-5 | 5 | dataElement + input type mismatch + originalOperationType (CLONE_CURRENT_STATE) |
| DIFF-6 | — | Not yet measured |

## 6. Verification — DONE

- [x] 6.1 146 tests pass, 0 failures, 0 errors
- [x] 6.2 All 9 external models EQUIVALENT in Esm2UiCorrectnessTest
- [x] 6.3 targetDataElement fix resolves DIFF-4/5 structural diff
