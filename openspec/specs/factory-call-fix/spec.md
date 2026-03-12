## ADDED Requirements

### Requirement: Extension classes SHALL NOT use UiFactory.eINSTANCE.create*()
All element creation in extension classes SHALL use `ctx.createTarget()` or receive pre-created elements from callers. Direct `UiFactory.eINSTANCE.create*()` calls create elements outside the transformation resource, so they don't get proper XMI IDs.

#### Scenario: TransformationUtilsExtensions Flex creation uses ctx
- **WHEN** `TransformationUtilsExtensions` creates Flex elements
- **THEN** it SHALL receive a `TransformationContext` parameter and use `ctx.createTarget(Flex.class)`
- **AND** the 2 `UiFactory.eINSTANCE.createFlex()` calls SHALL be replaced

#### Scenario: UiLabeledElementExtensions Icon creation uses ctx
- **WHEN** `UiLabeledElementExtensions` creates Icon elements
- **THEN** it SHALL receive a `TransformationContext` parameter and use `ctx.createTarget(Icon.class)`
- **AND** the 1 `UiFactory.eINSTANCE.createIcon()` call SHALL be replaced

#### Scenario: UiNavigationControllerExtensions Icon creation uses ctx
- **WHEN** `UiNavigationControllerExtensions` creates Icon elements
- **THEN** it SHALL receive a `TransformationContext` parameter and use `ctx.createTarget(Icon.class)`
- **AND** the 2 `UiFactory.eINSTANCE.createIcon()` calls SHALL be replaced

### Requirement: Reproducer test validates proper XMI ID assignment
A model that triggers Icon/Flex creation in extension classes SHALL produce identical output in ETL and Zeta.

#### Scenario: DUAL test for navigation icon creation
- **WHEN** an ESM model with ActorType and navigation elements is built
- **AND** both ETL and Zeta transformations run
- **THEN** all Icon and Flex elements SHALL have proper XMI IDs in the Zeta output
- **AND** the STRICT comparison SHALL show identical output
