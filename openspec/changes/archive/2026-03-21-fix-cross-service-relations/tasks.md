## 1. Pattern A — ESM Test Model

- [ ] 1.1 Add `buildTableAddSelectorWithCreateOpenModel()` in `TestModelBuilders` (or equivalent test helper): an `ActorType` accessing `OwnerEntity`, which has a collection relation to `ChildEntity` (isCreateSupported=true), `ChildEntity` has both a form and a table view
- [ ] 1.2 Add `testPatternA_tableAddSelectorCreateOpenMissing` dual test in `Esm2UiExternalDiffTest` using the model from 1.1 — verify it is RED (Zeta missing Create::Open action)

## 2. Pattern A — Fix

- [ ] 2.1 Add `TABULAR_REFERENCE_FIELD_TABLE_ADD_SELECTOR_TABLE_CREATE_OPEN_ACTION` constant to the appropriate `*ConstraintNames.java`
- [ ] 2.2 Promote the private `createTableCreateOpenAction()` helper in `TabularReferenceFieldTableAddSelectorTransformations` to a `@Lazy @Greedy @TransformRule` using `ctx.equivalent(relation.getMember(), RELATION_FEATURE_FORM)` for `targetPageDefinition` and `ctx.equivalent(targetTot.getTable(), TRANSFER_OBJECT_TABLE_CREATE_OPEN_ACTION_DEFINITION)` for `actionDefinition`
- [ ] 2.3 Remove the now-unused private helper method (all callers go through `ctx.equivalent()`)
- [ ] 2.4 Run `testPatternA_tableAddSelectorCreateOpenMissing` — verify it is GREEN

## 3. Pattern B — ESM Test Model

- [ ] 3.1 Add `buildCrossServiceRelationViewModel()` in `TestModelBuilders`: `ActorType → EntityA` (has view), `EntityA` has relation `relToB → EntityB` (has view, transitively exposed), `EntityB` has relation `relToC → EntityC` (has view) — the `RelationViewPage` for `relToB` should contain `TabularReferenceTableRowViewAction` for `relToC` with a non-null `targetPageDefinition`
- [ ] 3.2 Add `testPatternB_crossServiceRelationViewTargetPageNull` dual test in `Esm2UiExternalDiffTest` using the model from 3.1 — verify it is RED (Zeta produces null targetPageDefinition)

## 4. Pattern B — Investigation and Fix

- [ ] 4.1 Debug the failing test to confirm which exact `RelationFeature`/container path causes `isGenerated()` to return false in Zeta but true in ETL
- [ ] 4.2 Fix `collectExposed` / `isGenerated` / `RelationFeatureView` guard in Zeta to match ETL transitive reachability semantics (use `ctx.call()` not direct static calls to respect `@Cached`)
- [ ] 4.3 Run `testPatternB_crossServiceRelationViewTargetPageNull` — verify it is GREEN

## 5. Rackinspect Verification

- [ ] 5.1 Run `Esm2UiCorrectnessTest` (rackinspect STRICT comparison) and verify it drops from 10 diffs to 0
