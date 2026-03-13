## 1. Add synthetic test model

- [x] 1.1 Add `buildLinkSetSelectorCreateSupportedModel()` to `TestModelBuilders.java`: OwnerEntity with single-valued (`upper=1`) ASSOCIATION relation to LinkedEntity, `createable=true`, LinkedEntity has view/form/table, OwnerEntity view has TabularReferenceField referencing the relation

## 2. Add dual test

- [x] 2.1 Add `testProb05_linkSetSelectorCreateOpenActionMissing()` to `Esm2UiExternalDiffTest.java` calling `buildLinkSetSelectorCreateSupportedModel()` and asserting `assertDualEquivalent(result)`

## 3. Verify test fails (RED)

- [x] 3.1 Run `Esm2UiExternalDiffTest` and confirm the new test fails with differences in LinkSetSelector actions and/or XMI IDs

## 4. Add constraint name constants

- [x] 4.1 Add 6 constants to `Esm2UiConstraintNames.java`: `TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_SET_ACTION`, `TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_BACK_ACTION`, `TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_TABLE_FILTER_ACTION`, `TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_TABLE_RANGE_ACTION`, `TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_TABLE_CREATE_OPEN_ACTION`, `TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_TABLE_INLINE_CREATE_ROW_ACTION`

## 5. Promote private helpers to @TransformRule

- [x] 5.1 Convert `createSetAction()` to `@Lazy @Greedy @TransformRule` named `TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_SET_ACTION`
- [x] 5.2 Convert `createBackAction()` to `@Lazy @Greedy @TransformRule` named `TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_BACK_ACTION`
- [x] 5.3 Convert `createFilterAction()` to `@Lazy @Greedy @TransformRule` named `TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_TABLE_FILTER_ACTION`
- [x] 5.4 Convert `createRangeAction()` to `@Lazy @Greedy @TransformRule` named `TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_TABLE_RANGE_ACTION`
- [x] 5.5 Convert `createTableCreateOpenAction()` to `@Lazy @Greedy @TransformRule` named `TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_TABLE_CREATE_OPEN_ACTION`
- [x] 5.6 Add new `@Lazy @Greedy @TransformRule` for `TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_TABLE_INLINE_CREATE_ROW_ACTION` (missing entirely)

## 6. Update PageDefinition rule to use equivalent()

- [x] 6.1 Replace inline `createSetAction()`, `createBackAction()`, `createFilterAction()`, `createRangeAction()` calls in `linkSetSelectorPageDefinition()` with `ctx.equivalent(source, RULE_NAME)` calls
- [x] 6.2 Remove the old private helper methods

## 7. Verify test passes (GREEN)

- [x] 7.1 Run `Esm2UiExternalDiffTest` — new test must pass
- [x] 7.2 Run full `Esm2UiExternalDiffTest` — all other tests must still pass
