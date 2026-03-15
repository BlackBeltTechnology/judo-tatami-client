## 1. Fix ownerDataElement bug in ETL

- [x] 1.1 Change `s.equivalent("RelationFeature")` → `s.equivalent("RelationType")` in 5 rules in `relationFeatureView.etl` (lines 59, 71, 83, 95, 107)
- [x] 1.2 Change `s.equivalent("RelationFeature")` → `s.equivalent("RelationType")` in `RelationFeatureTableBackAction` in `relationFeatureTable.etl` (line 99)

## 2. Fix ownerDataElement bug in ZETA

- [x] 2.1 Change `ctx.equivalent(source, RELATION_FEATURE)` → `ctx.equivalent(source, RELATION_TYPE)` in 5 rules in `RelationFeatureViewTransformations.java`
- [x] 2.2 Change `ctx.equivalent(source, RELATION_FEATURE)` → `ctx.equivalent(source, RELATION_TYPE)` in 1 rule in `RelationFeatureTableTransformations.java`

## 3. Remove CONTAINER dead code

- [x] 3.1 Remove the `ctx.equivalent(esmContainer, CONTAINER)` fallback block from `IconTransformations.java`

## 4. Clean up unused constants

- [x] 4.1 Remove `RELATION_FEATURE` constant from `Esm2UiConstraintNames.java`
- [x] 4.2 Remove `CONTAINER` constant from `Esm2UiConstraintNames.java`

## 5. Verify equivalence

- [x] 5.1 Run dual ETL/ZETA tests — all must pass
- [x] 5.2 Run correctness tests — all must pass
