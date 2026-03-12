## ADDED Requirements

### Requirement: All equivalent() calls SHALL use named rule constants
Every `ctx.equivalent(source, X)` call in Zeta transformation code SHALL use a rule name constant (e.g., `ANNOTATION`, `DATA_TYPE`, `APPLICATION`) instead of a target class (e.g., `Annotation.class`, `DataType.class`). This matches ETL semantics where `s.equivalent("RuleName")` always specifies the rule.

#### Scenario: Annotation equivalent uses ANNOTATION constant
- **WHEN** any Zeta rule calls `ctx.equivalent(annotation, ...)` for an ESM Annotation
- **THEN** the call SHALL be `ctx.equivalent(annotation, ANNOTATION)` not `ctx.equivalent(annotation, Annotation.class)`
- **AND** this applies to all ~14 occurrences across ActorTypeTransformations, AccessTransformations, TabularTransformations, DataFieldTransformations, RelationFeatureTransformations, DataFeatureTransformations, AccessViewTransformations, AccessFormTransformations

#### Scenario: DataType equivalent uses DATA_TYPE constant
- **WHEN** `DataFeatureTransformations` calls `ctx.equivalent(source, ...)` for a DataType
- **THEN** the call SHALL be `ctx.equivalent(source, DATA_TYPE)` not `ctx.equivalent(source, DataType.class)`

#### Scenario: Application equivalent uses APPLICATION constant
- **WHEN** `AccessTransformations` calls `ctx.equivalent(actorType, ...)` for Application
- **THEN** the call SHALL be `ctx.equivalent(actorType, APPLICATION)` not `ctx.equivalent(actorType, Application.class)`

### Requirement: Reproducer test validates class-based equivalent produces same output
A minimal ESM model SHALL trigger the Annotation equivalent path and verify DUAL ETL == Zeta.

#### Scenario: DUAL test with annotation-bearing model
- **WHEN** an ESM model with ActorType, EntityType, and Annotations is built
- **AND** both ETL and Zeta transformations run
- **THEN** the STRICT comparison SHALL show identical output
