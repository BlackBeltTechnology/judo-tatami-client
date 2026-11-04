# dead-equivalent-removal Specification

## Purpose
TBD - created by archiving change remove-dead-code. Update Purpose after archive.
## Requirements
### Requirement: Fix ownerDataElement on RelationFeatureView actions
The 5 lazy action rules in `relationFeatureView.etl` (BackAction, RefreshAction, UpdateAction, CancelAction, DeleteAction) SHALL set `ownerDataElement` using `s.equivalent("RelationType")` instead of the non-existent `s.equivalent("RelationFeature")`. The corresponding ZETA rules in `RelationFeatureViewTransformations.java` SHALL use `ctx.equivalent(source, RELATION_TYPE)`.

#### Scenario: RelationFeatureView actions get correct ownerDataElement in ETL
- **WHEN** `relationFeatureView.etl` is inspected
- **THEN** all 5 action rules SHALL use `s.equivalent("RelationType")` for `ownerDataElement` (matching the pattern used by `relationFeatureTable.etl` actions)

#### Scenario: RelationFeatureView actions get correct ownerDataElement in ZETA
- **WHEN** `RelationFeatureViewTransformations.java` is inspected
- **THEN** all 5 action rules SHALL use `ctx.equivalent(source, RELATION_TYPE)` for `ownerDataElement`

### Requirement: Fix ownerDataElement on RelationFeatureTableBackAction
The `RelationFeatureTableBackAction` rule in `relationFeatureTable.etl` SHALL use `s.equivalent("RelationType")` instead of `s.equivalent("RelationFeature")`, matching all other action rules in the same file. The corresponding ZETA rule SHALL use `ctx.equivalent(source, RELATION_TYPE)`.

#### Scenario: RelationFeatureTableBackAction gets correct ownerDataElement in ETL
- **WHEN** `relationFeatureTable.etl` RelationFeatureTableBackAction rule is inspected
- **THEN** it SHALL use `s.equivalent("RelationType")` for `ownerDataElement`

#### Scenario: RelationFeatureTableBackAction gets correct ownerDataElement in ZETA
- **WHEN** `RelationFeatureTableTransformations.java` BackAction rule is inspected
- **THEN** it SHALL use `ctx.equivalent(source, RELATION_TYPE)` for `ownerDataElement`

### Requirement: Remove CONTAINER dead equivalent call
The `IconTransformations.java` SHALL NOT contain `ctx.equivalent(esmContainer, CONTAINER)` since no rule named "Container" exists.

#### Scenario: IconTransformations CONTAINER fallback removed
- **WHEN** `IconTransformations.java` is inspected
- **THEN** there SHALL be no `ctx.equivalent(esmContainer, CONTAINER)` call or surrounding fallback block

### Requirement: Remove unused constants
The `RELATION_FEATURE` and `CONTAINER` constants SHALL be removed from `Esm2UiConstraintNames.java` after all references are updated or removed.

#### Scenario: Constants removed
- **WHEN** `Esm2UiConstraintNames.java` is inspected
- **THEN** there SHALL be no `RELATION_FEATURE` or `CONTAINER` constant definitions

### Requirement: ETL and ZETA equivalence maintained
All dual tests and correctness tests SHALL pass after the changes.

#### Scenario: Dual tests pass
- **WHEN** all dual ETL/ZETA comparison tests are executed
- **THEN** all tests SHALL pass with zero differences

#### Scenario: Correctness tests pass
- **WHEN** all correctness tests are executed
- **THEN** all tests SHALL pass with zero differences

