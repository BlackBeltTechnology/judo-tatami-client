# AGENTS.md — `zeta/transformations/visualelement`

Zeta rules for ESM visual-element containers (table/form/view) → UI model.

| File | Purpose |
|---|---|
| `TransferObjectFormTransformations.java` | TransferObjectForm → PageContainer, lazy Flex, page ButtonGroup (Back, Create, one call button per OperationForm whose input uses form), Back / Create / GetTemplate ActionDefinitions, icons. `formGuard`: form has components and owner is generated for actor. Buttons copy annotations via `addSourceAnnotations`. |
| `TransferObjectTableTransformations.java` | TransferObjectTable → Table; columns via `EsmColumnExtensions.toUiColumn` (data + relation columns). See change: jng-6266-zeta-port. |
| `TransferObjectViewTransformations.java` | TransferObjectView → PageContainer (`onInit` = Refresh definition, title from label or attribute, mask attributes), lazy Flex, ButtonGroup in order Back, Refresh, Delete, Cancel, Update, with ActionDefinitions and icons. `viewGuard`: view has components and owner is generated for actor. |
