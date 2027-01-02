# AGENTS.md — `judo-tatami-esm2ui-etl/src/main/epsilon/transformations/ui/modules/accesspoint`

Epsilon (ETL) rules that map ESM access points (actor, accesses, claims, navigation, built-in operation types) to UI objects. Rules use globals `actorType`, `esmUtils` and `__pos`, which these files do not declare.

| File | Purpose |
| --- | --- |
| `access.etl` | Rule `Access` (`@greedy @primary`) maps `ESM!esm::accesspoint::Access` to a `RelationType` with `memberType` ACCESS and `relationKind` STATIC. Adds behaviours by feature flags and adds itself to `relations` of `equivalent("Actor")`. Adds the `Annotation` equivalents that `s.getAnnotations()` returns. |
| `accessForm.etl` | Rule `AccessFormPageDefinition` (`@greedy`) builds the create form page of an access. `AccessFormCreateAction` targets `AccessViewPageDefinition`. `AccessFormGetTemplateAction` sets no `ownerDataElement`. |
| `accessTable.etl` | Rule `AccessTablePageDefinition` (`@greedy`) builds the table page for accesses with `upper == -1`. `AccessTableCreateAction` always targets `AccessFormPageDefinition`, with no static create access branch. `AccessTableBulkDeleteAction` is added when `isDeleteAllowed()`. |
| `accessView.etl` | Rule `AccessViewPageDefinition` (`@greedy`) builds the view page. Sets `profilePage` of the application when `hasProfile()`. Sets `dashboard` from annotation `dashboard` and `upper <> -1`. Five `@lazy` action rules owned by `Access`. |
| `actorType.etl` | Rules `Application`, `Theme`, `Actor`, `Authentication`, `EmptyDashboardPageDefinition` and `EmptyDashboardPageContainer`, all from `ESM!esm::accesspoint::ActorType` and guarded `s == actorType`. The dashboard container label is hard-coded `Dashboard`. `Application` reads the model version through `esmUtils.getModel(s)`. |
| `claim.etl` | Rule `Claim` (guard `s.eContainer == actorType and actorType.principal.isDefined()`) maps `ESM!esm::accesspoint::Claim` to `UI!ui::Claim`. `type` is EMAIL, USERNAME or UNDEFINED. Its debug log prints `s.type`, not `claimType`. |
| `dataTypeOperation.etl` | 21 `@greedy` rules, all guarded `s == actorType`: enumeration types `BooleanOperation`, `NumericOperation`, `EnumerationOperation`, `StringOperation` and their `EnumerationMember` rules. Member ordinals restart at 0 for each type. |
| `navigation.etl` | Navigation rules: `NavigationController`, abstract `AccessMenuNavigationItem` with `AccessMenuNavigationItemTable` and `AccessMenuNavigationItemView`, `MenuItemGroupIcon`, `MenuItemGroup`, `MenuItemOperation`, `OperationFormMappedInputSelectorCallOperationPageDefinitionForMenuOperations`. Sets menu order in `__pos`. The last rule declares `var table` twice, from two different sources. |
