## 1. Fix stretch default value — REDONE (previous eIsSet approach was wrong)

- [x] 1.1 Remove incorrect `eIsSet` check from `UiVisualElementExtensions.setVisualProperties()` — ETL's unset stretch defaults to NONE (first enum literal), not BOTH
- [x] 1.2 Remove `eIsSet` checks from all 9 inline stretch call sites — DataFieldTransformations, ActionButtonTransformations, GroupTransformations, OperationFormTransformations, DividerTransformations, PlaceholderTransformations, TextFieldTransformations, IconTransformations, TabularReferenceFieldButtonTransformations
- [x] 1.3 Verified: ALL stretch diffs resolved across 9 external models (rackinspect, ActionGroupTest, etc.)

## 2. Fix Table icon creation (DONE — previously committed)

- [x] 2.1 Add icon creation to `TransferObjectTableTransformations.java` matching ETL's TabularTable pattern
- [x] 2.2 Verified: all icon diffs fixed

## 3. Remove @Greedy from lazy action rules (DONE — previously committed)

- [x] 3.1 Remove `@Greedy` from 7 TabularReferenceFieldLink Action rules in `TabularReferenceFieldLinkTransformations.java`

## 4. ETL mapParameterTypes — CANCELLED (design assumption invalid)

- [x] 4.1 CANCELLED: `mapParameterTypes` is NOT idempotent — calling it early creates 50+ value mismatches per model
- [x] 4.2 CANCELLED: Investigation showed ETL's `OperationType` rule already calls `mapParameterTypes(null, null)` at line 23 — input/output ARE set for non-inherited operations
- [x] 4.3 Root cause was stretch, not dataElement — all dataElement diffs were actually stretch value mismatches truncated at 50

## 5. Zeta XMI ID discriminators — NOT NEEDED

- [x] 5.1 All 9 models report EQUIVALENT after stretch fix — no XMI ID diffs remaining in correctness tests

## 6. Final validation — DONE

- [x] 6.1 All 9 external models report EQUIVALENT (rackinspect, ActionGroupTest, ApplicationSelectionTest, CRUDActionsTest, CardsAndLabelsTest, DebateTest, OperationParametersTest, RelationTest, SimpleOrderManagement)
- [x] 6.2 143 total tests pass with 0 failures, 0 errors
- [x] 6.3 All 25 dual tests pass (Esm2UiExternalDiffTest + Esm2UiBodyLogicDiffTest)
