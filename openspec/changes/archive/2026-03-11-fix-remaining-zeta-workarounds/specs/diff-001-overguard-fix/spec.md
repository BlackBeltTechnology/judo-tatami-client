## ADDED Requirements

### Requirement: RelationFeatureView SHALL NOT return null when PageContainer is null
The `RelationFeatureView` Zeta rule SHALL create a PageDefinition even when `TransferObjectViewPageContainer` equivalent returns null. The guard condition is the only filter — once the guard passes, the rule body MUST always produce a target. This matches ETL semantics where `t.container = s.target.view.equivalent("TransferObjectViewPageContainer")` sets container to null without aborting the rule.

#### Scenario: TabularReferenceFieldLinkViewAction gets non-null targetPageDefinition
- **WHEN** a TabularReferenceField's relationFeature member has a target with a View defined
- **AND** the RelationFeatureView guard passes (not query, view defined, container is generated)
- **THEN** the Zeta RelationFeatureView rule SHALL produce a PageDefinition (never return null from the rule body)
- **AND** `TabularReferenceFieldLinkViewAction.targetPageDefinition` SHALL equal the produced PageDefinition

#### Scenario: Reproducer test model triggers DIFF-001
- **WHEN** a minimal ESM model is built with a TabularReferenceField linking to a RelationFeature whose target has a View
- **AND** both ETL and Zeta transformations are run on this model
- **THEN** the DUAL test SHALL show ETL and Zeta output are STRICT identical
- **AND** specifically `targetPageDefinition` SHALL be non-null in both outputs

### Requirement: No early null-return inside Zeta rule body after guard passes
When a Zeta `@Greedy` rule's guard method returns true, the rule body SHALL NOT return null based on downstream `equivalent()` calls returning null. The guard is the sole gatekeeper. ETL rules always create the target once the guard passes.

#### Scenario: Over-guard pattern removed from RelationFeatureViewTransformations
- **WHEN** the `RelationFeatureView` rule body executes
- **THEN** lines checking `if (container == null) return null` SHALL be removed
- **AND** the rule SHALL set `target.setContainer(container)` regardless of whether container is null
