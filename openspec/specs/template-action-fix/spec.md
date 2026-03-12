## ADDED Requirements

### Requirement: Form PageContainers must have templateAction and onInit wired

The `transferObjectFormPageContainer` rule SHALL set both `templateAction` and `onInit` to the `GetTemplateActionDefinition` equivalent.

#### Scenario: PageContainer onInit
- **WHEN** ZETA creates a PageContainer for a TransferObjectForm
- **THEN** `target.onInit` SHALL reference `ctx.equivalent(source, TRANSFER_OBJECT_FORM_GET_TEMPLATE_ACTION_DEFINITION)`

#### Scenario: PageContainer templateAction
- **WHEN** ZETA creates a PageContainer for a TransferObjectForm
- **THEN** `target.templateAction` SHALL reference `ctx.equivalent(source, TRANSFER_OBJECT_FORM_GET_TEMPLATE_ACTION_DEFINITION)`

### Requirement: GetTemplateActionDefinition must set targetType

The `GetTemplateActionDefinition` rule SHALL set `targetType` to the ClassType equivalent of the owning TransferObjectType.

#### Scenario: GetTemplateActionDefinition targetType
- **WHEN** ZETA creates a GetTemplateActionDefinition
- **THEN** `target.targetType` SHALL be `ctx.equivalent(owner, CLASS_TYPE)` where owner is `source.eContainer()`

### Files
- `TransferObjectFormTransformations.java` — 3 lines to add
