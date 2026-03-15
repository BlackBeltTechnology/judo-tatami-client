## Why

The ETL code contains `s.equivalent("RelationFeature")` calls in `relationFeatureView.etl` (5 occurrences) and `relationFeatureTable.etl` (1 occurrence) — but no ETL rule named `"RelationFeature"` exists. This is a **bug, not dead code**: every other similar action in these files uses `s.equivalent("RelationType")` which works correctly, and the `AccessView`/`AccessTable` equivalents use `s.equivalent("Access")` which also works. The broken calls result in `ownerDataElement = null` on 6 actions in both ETL and ZETA.

Additionally, `CONTAINER` ("Container") is used once in ZETA with no matching rule — true dead code.

## What Changes

- **Fix ETL bug:** Change `s.equivalent("RelationFeature")` → `s.equivalent("RelationType")` in 6 places across `relationFeatureView.etl` and `relationFeatureTable.etl` — matching the pattern used by all other actions in the same files
- **Fix ZETA to match:** Change `ctx.equivalent(source, RELATION_FEATURE)` → `ctx.equivalent(source, RELATION_TYPE)` in `RelationFeatureViewTransformations.java` (5 places) and `RelationFeatureTableTransformations.java` (1 place)
- **Remove CONTAINER dead code:** Remove the `ctx.equivalent(esmContainer, CONTAINER)` fallback block from `IconTransformations.java`
- **Clean up constants:** Remove `RELATION_FEATURE` and `CONTAINER` constants from `Esm2UiConstraintNames.java`

## Capabilities

### New Capabilities

- `fix-relation-feature-owner-data-element`: Fix the `ownerDataElement` bug on RelationFeature View/Table actions by using the correct `"RelationType"` rule name instead of the non-existent `"RelationFeature"`
- `remove-container-dead-code`: Remove the unused `CONTAINER` equivalent call in `IconTransformations`

### Modified Capabilities

None.

## Impact

- **ETL files:** `relationFeatureView.etl` (5 fixes), `relationFeatureTable.etl` (1 fix)
- **ZETA files:** `RelationFeatureViewTransformations.java` (5 fixes), `RelationFeatureTableTransformations.java` (1 fix), `IconTransformations.java` (1 removal), `Esm2UiConstraintNames.java` (2 constant removals)
- **Behavioral change:** `ownerDataElement` on 6 RelationFeature actions will change from `null` to the correct `RelationType`. Both ETL and ZETA change together, so dual tests will still match. Correctness tests verify end-to-end equivalence.
- **Risk:** Low-medium. The fix is consistent with the pattern used by all other actions in the same files. Both ETL and ZETA change simultaneously.
