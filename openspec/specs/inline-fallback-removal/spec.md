## ADDED Requirements

### Requirement: No inline fallback creation when equivalent() returns null
Zeta transformation rules SHALL NOT create target elements inline as a fallback when `equivalent()` returns null. The framework handles lazy rule activation — if a rule hasn't run yet, `equivalent()` triggers it. Inline fallback creation creates duplicate elements and bypasses the transformation trace.

#### Scenario: ActorTypeTransformations createActor() fallback removed
- **WHEN** `ActorTypeTransformations` needs a ClassType for the actor
- **THEN** it SHALL call `ctx.equivalent(source, CLASS_TYPE)` and use the result directly
- **AND** the `createActor()` helper method and all `if (actor == null) { actor = createActor(...) }` patterns SHALL be removed

#### Scenario: ActorTypeTransformations createTheme() fallback removed
- **WHEN** `ActorTypeTransformations` needs a Theme
- **THEN** it SHALL call `ctx.equivalent(source, THEME)` and use the result directly
- **AND** the `createTheme()` helper method SHALL be removed

#### Scenario: ActorTypeTransformations createAnnotation() fallback removed
- **WHEN** any transformation needs a UI Annotation from an ESM Annotation
- **THEN** it SHALL call `ctx.equivalent(annotation, ANNOTATION)` and use the result directly
- **AND** the `createAnnotation()` helper method SHALL be removed

#### Scenario: AccessView/AccessForm getOrCreateAnnotation() fallback removed
- **WHEN** `AccessViewTransformations` or `AccessFormTransformations` needs a UI Annotation
- **THEN** it SHALL call `ctx.equivalent(annotation, ANNOTATION)` and use the result directly
- **AND** the `getOrCreateAnnotation()` helper methods SHALL be removed

#### Scenario: TypeTransformations EnumerationMember fallback removed
- **WHEN** `TypeTransformations` needs an EnumerationMember
- **THEN** it SHALL use the result from the transformation rule directly
- **AND** the inline `ctx.createTarget(EnumerationMember.class)` fallback SHALL be removed

### Requirement: Reproducer test validates no duplicate elements
A minimal ESM model SHALL trigger the ActorType + Annotation path and verify no duplicate ClassType or Annotation elements appear in the output.

#### Scenario: DUAL test with ActorType model shows identical output
- **WHEN** an ESM model with ActorType, principal, Access elements, and Annotations is built
- **AND** both ETL and Zeta transformations run
- **THEN** the STRICT comparison SHALL show identical output
- **AND** the element count SHALL match (no duplicates from inline creation)
