# AGENTS.md — `judo-tatami-esm2ui-etl/src/main/epsilon/operations/ui`

UI-side EOL operations: naming anchors, page and application helpers, icon creation, visual property copying, and navigation.

| File | Purpose |
| --- | --- |
| `_importUi.eol` | Imports `namedElement.eol`, `application.eol`, `pageDefinition.eol`, `actionDefinition.eol`, `visualElement.eol`, `pageContainer.eol`, `labeledElement.eol` and `navigationController.eol`. |
| `actionDefinition.eol` | `resolveActionNameAnchor(type)` builds the anchor name from the concrete `ActionDefinition` subtype. `Action` is the default. An undefined `type` becomes the empty string. |
| `application.eol` | `Application.getExposedTransferObjects` collects the actor and principal `ClassType`s and their exposed transfer objects. `asMenuLayout` returns `VERTICAL` for every value except HORIZONTAL. |
| `labeledElement.eol` | `createIconForLabeledElement(iconName, id)` creates an `Icon` when `iconName` is not blank, and names it with the `Icon` anchor only if the element has a name. `hasIcon` calls `self.iconName()` with parentheses, while `esm/ui/visualElement.eol` reads `self.iconName` as a property. |
| `namedElement.eol` | Cached `NamedElement` helpers: `getRootApplication`, `getAnnotations`, `getRootRelation` (undefined when no container is a relation), `containerIsRelation`. |
| `navigationController.eol` | `addMissingIcons` on `NavigationController` and on `NavigationItem` gives items without an icon a `texture` icon only when some sibling passes `hasIcon()`. It changes the item id to `(<id>)/Icon` instead of the icon's id. The two bodies are identical. |
| `pageContainer.eol` | `setTransferPackageNameTokens` fills `transferPackageNameTokens` from enclosing packages. `getBehaviourActionGroup` returns the first `actionButtonGroups` entry. |
| `pageDefinition.eol` | Cached `PageDefinition` helpers `hasInstanceActions` and `isTablePage`. `isTablePage` has an unreachable `return false` after its final return. |
| `visualElement.eol` | `setVisualProperties(component)` copies layout, binding and flag properties from an ESM component. `stretch` falls back to `BOTH`. `getPageContainer` returns null when no container is found. |
