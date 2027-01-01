# AGENTS.md — `judo-tatami-esm2ui/src/main/java/hu/blackbelt/judo/tatami/esm2ui/zeta/extensions/ui`

Zeta extension classes for UI metamodel elements (`@ExtensionMethod`). Each class mirrors one `.eol` file of the former ETL transformation. Helpers for action names, labels, icons, page containers, and visual element mapping.

| File | Purpose |
| --- | --- |
| `UiActionDefinitionExtensions.java` | `resolveActionNameAnchor(ActionDefinition, String)` maps the action subtype to a name suffix such as `Create`, `OpenPage` or `Delete`, prefixed by `type` or empty. The `instanceof` chain is ordered, so the first match wins. Unmatched subtypes give `Action`. |
| `UiApplicationExtensions.java` | `getExposedTransferObjects` collects the actor and principal `ClassType` and everything reachable through relation targets. Cycle-safe through the set check. `asMenuLayout` maps `HORIZONTAL` to `HORIZONTAL` and any other orientation to `VERTICAL`. |
| `UiLabeledElementExtensions.java` | `isLabeled` and `hasIcon` for `LabeledElement`: non-blank label, and non-blank `getIcon().getIconName()`. Both are `@Cached`. |
| `UiNamedElementExtensions.java` | `getRootApplication` walks `eContainer` up through `NamedElement` parents to the `Application`. Returns null when the chain ends elsewhere. Recursive and `@Cached`. |
| `UiNavigationControllerExtensions.java` | `addMissingIcons` and `addMissingIconsToItem` give a `texture` icon named `icon` to items without one, only when some sibling has one. The two methods have identical bodies. |
| `UiPageContainerExtensions.java` | `setTransferPackageNameTokens` inserts package names at index 0 on every call, without clearing the list first. `getBehaviourActionGroup` returns the first `ButtonGroup` or null. |
| `UiPageDefinitionExtensions.java` | `hasInstanceActions` returns true for any non-access relation, even when no flag is set. `isTablePage` is true for `TABLE` containers and for `VIEW` containers with a collection `RelationType`. |
| `UiVisualElementExtensions.java` | Maps ESM `Component` properties onto UI `VisualElement` through `setVisualProperties`, `setAppearanceProperties` and `setConditionalProperties`. Resolves `AttributeType` through `mapAttributeType`; `getUiContainer` maps an ESM container to its UI element. Five comment-only `catch (Exception)` blocks in the `mapAttributeType` overloads hide failures. Unknown `Stretch` maps to `BOTH`. |
