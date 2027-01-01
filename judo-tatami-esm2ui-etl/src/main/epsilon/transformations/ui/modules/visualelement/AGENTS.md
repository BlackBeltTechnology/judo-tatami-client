# AGENTS.md — `judo-tatami-esm2ui-etl/src/main/epsilon/transformations/ui/modules/visualelement`

Epsilon ETL rules that map ESM `TransferObjectForm`, `TransferObjectTable` and `TransferObjectView` to UI page containers, button groups and actions.

| File | Purpose |
| --- | --- |
| `transferObjectForm.etl` | Rules `TransferObjectFormPageContainer`, `TransferObjectFormVisualElement`, `TransferObjectFormButtonGroup`, the create and back action definitions and buttons, and `TransferObjectFormGetTemplateActionDefinition`. `TransferObjectFormButtonGroup` adds an `OperationFormCallButton` for each referring operation form. |
| `transferObjectTable.etl` | Over 600 lines. Rules `TransferObjectTablePageContainer` and `TransferObjectTableTable`, their button groups, and a set of action definitions and buttons: filter, refresh, add, set, create, inline create, clear, bulk remove, bulk delete, export, row view, row delete and row remove. |
| `transferObjectView.etl` | Rules `TransferObjectViewPageContainer`, `TransferObjectViewVisualElement`, `TransferObjectViewButtonGroup` and the view action definitions and buttons. `TransferObjectViewBackButton` is declared twice: first as an empty `Icon` rule, then as a `Button`. `TransferObjectViewButtonGroup` logs as `TransferObjectFormButtonGroup`. |
