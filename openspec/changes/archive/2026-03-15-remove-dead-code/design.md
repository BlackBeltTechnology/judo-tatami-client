## Context

Analysis of `ownerDataElement` patterns across ETL files revealed an inconsistency:

| File | ownerDataElement pattern | Works? |
|---|---|---|
| `relationFeatureTable.etl` (most actions) | `s.equivalent("RelationType")` | YES |
| `relationFeatureForm.etl` | `s.mapRelationType(s.eContainer.equivalent("ClassType"))` | YES |
| `accessView.etl` / `accessTable.etl` | `s.equivalent("Access")` | YES |
| `relationFeatureView.etl` (all 5 actions) | `s.equivalent("RelationFeature")` | NO — no rule |
| `relationFeatureTable.etl` (BackAction only) | `s.equivalent("RelationFeature")` | NO — no rule |

The `"RelationFeature"` calls are clearly a bug — the correct rule name is `"RelationType"` (which transforms `RelationFeature` → `RelationType`). This matches the pattern used by every other action in the same files.

## Goals / Non-Goals

**Goals:**
- Fix the `ownerDataElement` bug by using `"RelationType"` instead of `"RelationFeature"` in both ETL and ZETA
- Remove `CONTAINER` dead code from ZETA
- Clean up unused constants
- Ensure dual and correctness tests pass

**Non-Goals:**
- Changing the `ownerDataElement` logic beyond fixing the rule name typo
- Removing unused private helper methods (separate cleanup)

## Decisions

1. **Fix both ETL and ZETA simultaneously** — Since we always run dual comparison tests, both must produce the same output. Fix ETL first, then ZETA to match.

2. **Use `"RelationType"` not `mapRelationType()`** — The `relationFeatureTable.etl` uses `s.equivalent("RelationType")` for all its working actions. This is the simplest consistent fix. The `mapRelationType()` helper does additional work (cloning) that's only needed in form/view contexts where the ClassType is available.

3. **Remove CONTAINER constant entirely** — No ETL rule named "Container" exists. The ZETA fallback in `IconTransformations` always returns null. Simply remove the dead block.

## Risks / Trade-offs

- [Risk: ownerDataElement change affects downstream behavior] → The `RelationType` rule has a guard (`not s.isQuery and actorType.getExposedRelations().includes(s)`). For source objects that don't satisfy the guard, `equivalent("RelationType")` will still return null — same as before. For objects that DO satisfy the guard, `ownerDataElement` will now be correctly set. This matches the intent shown by all other actions in the same files.
- [Risk: Test diffs from the behavioral change] → Both ETL and ZETA change together, so dual tests still match. Correctness tests verify end-to-end equivalence against the external models.
