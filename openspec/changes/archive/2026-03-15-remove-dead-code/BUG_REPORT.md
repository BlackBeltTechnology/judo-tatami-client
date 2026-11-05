# Bug Report: ownerDataElement null on RelationFeature View/Table actions

## Summary

Six action rules across `relationFeatureView.etl` and `relationFeatureTable.etl` use `s.equivalent("RelationFeature")` to set `ownerDataElement`, but **no ETL rule named "RelationFeature" exists**. This results in `ownerDataElement = null` on these actions. The correct rule name is `"RelationType"`, which is used by every other action in the same files.

## Affected Actions

| ETL File | Rule | Current (broken) | Expected (fix) |
|---|---|---|---|
| `relationFeatureView.etl:59` | RelationFeatureViewBackAction | `s.equivalent("RelationFeature")` | `s.equivalent("RelationType")` |
| `relationFeatureView.etl:71` | RelationFeatureViewRefreshAction | `s.equivalent("RelationFeature")` | `s.equivalent("RelationType")` |
| `relationFeatureView.etl:83` | RelationFeatureViewUpdateAction | `s.equivalent("RelationFeature")` | `s.equivalent("RelationType")` |
| `relationFeatureView.etl:95` | RelationFeatureViewCancelAction | `s.equivalent("RelationFeature")` | `s.equivalent("RelationType")` |
| `relationFeatureView.etl:107` | RelationFeatureViewDeleteAction | `s.equivalent("RelationFeature")` | `s.equivalent("RelationType")` |
| `relationFeatureTable.etl:99` | RelationFeatureTableBackAction | `s.equivalent("RelationFeature")` | `s.equivalent("RelationType")` |

## Evidence: Inconsistency with sibling actions

### relationFeatureTable.etl

14 of 15 action rules use `s.equivalent("RelationType")` correctly. Only `RelationFeatureTableBackAction` (line 99) uses the broken `s.equivalent("RelationFeature")`:

```
line  99: t.ownerDataElement = s.equivalent("RelationFeature");  ← BUG (BackAction)
line 111: t.ownerDataElement = s.equivalent("RelationType");     ← OK  (FilterAction)
line 123: t.ownerDataElement = s.equivalent("RelationType");     ← OK  (RefreshAction)
line 135: t.ownerDataElement = s.equivalent("RelationType");     ← OK  (CreateAction)
line 152: t.ownerDataElement = s.equivalent("RelationType");     ← OK  (InlineCreateRowAction)
line 169: t.ownerDataElement = s.equivalent("RelationType");     ← OK  (ClearAction)
line 182: t.ownerDataElement = s.equivalent("RelationType");     ← OK  (RowViewAction)
...and 7 more, all using "RelationType"
```

### relationFeatureView.etl

All 5 lazy action rules use `s.equivalent("RelationFeature")` (broken). However, the `operationCallAction` in the same file's main rule body uses the correct pattern:

```
line  35: operationCallAction.ownerDataElement = s.mapRelationType(s.eContainer.equivalent("ClassType"));  ← OK
line  59: t.ownerDataElement = s.equivalent("RelationFeature");  ← BUG (BackAction)
line  71: t.ownerDataElement = s.equivalent("RelationFeature");  ← BUG (RefreshAction)
line  83: t.ownerDataElement = s.equivalent("RelationFeature");  ← BUG (UpdateAction)
line  95: t.ownerDataElement = s.equivalent("RelationFeature");  ← BUG (CancelAction)
line 107: t.ownerDataElement = s.equivalent("RelationFeature");  ← BUG (DeleteAction)
```

### Cross-file comparison

| Context | ownerDataElement pattern | Works? |
|---|---|---|
| `accessView.etl` / `accessTable.etl` | `s.equivalent("Access")` | YES — `Access` rule exists |
| `relationFeatureTable.etl` (14 actions) | `s.equivalent("RelationType")` | YES — `RelationType` rule exists |
| `relationFeatureForm.etl` | `s.mapRelationType(...)` | YES — helper method |
| `relationFeatureView.etl` (5 actions) | `s.equivalent("RelationFeature")` | NO — no such rule |
| `relationFeatureTable.etl` (BackAction) | `s.equivalent("RelationFeature")` | NO — no such rule |

## Available ETL rules for RelationFeature source type

From `relationFeature.etl`:
- `AbstractRelationType` — `@abstract`, transforms `RelationFeature` → `RelationType`
- **`RelationType`** — `@greedy`, extends `AbstractRelationType` (guard: `not s.isQuery and actorType.getExposedRelations().includes(s)`)
- `CloneRelationType` — `@lazy @greedy`, extends `AbstractRelationType`

There is no rule named `"RelationFeature"`. The correct rule to get the `RelationType` for a `RelationFeature` source is `"RelationType"`.

## Impact

The `ownerDataElement` property on these 6 actions is always `null` in the generated UI model. Whether this causes issues at runtime depends on how the client code generator and frontend framework use `ownerDataElement`. If it's required for data binding or API call context, this could silently cause broken behavior in RelationFeature view/table pages.

## Proposed Fix

Change `"RelationFeature"` → `"RelationType"` in all 6 locations (ETL + corresponding ZETA code). This is a one-line change per location and matches the established pattern.

## ZETA Correspondence

The ZETA Java code mirrors the same bug with `ctx.equivalent(source, RELATION_FEATURE)` in:
- `RelationFeatureViewTransformations.java` (5 occurrences)
- `RelationFeatureTableTransformations.java` (1 occurrence)

These must be changed to `ctx.equivalent(source, RELATION_TYPE)` simultaneously.
