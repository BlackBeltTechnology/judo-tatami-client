# AGENTS.md — `judo-tatami-esm2ui-etl/src/main/epsilon/operations/esm/ui`

ESM UI helpers: container, column, tabular and table-reference-field actions, operation forms, and the enum mappers to UI types.

| File | Purpose |
| --- | --- |
| `_importUi.eol` | Imports every `esm/ui` helper file in this directory. |
| `column.eol` | `Column.toUiColumn(id)` maps a `DataColumn` to `TableColumn`, any other column to `TableRelationColumn`. `getUiSort` returns `Sort#NONE` for unset values. `RelationColumn.isQueryComponent` returns false. |
| `container.eol` | Cached `Container` helpers: `getAllOperationForms`, `getAllTabularReferenceFields`, `getAllReferrerOperationFormForForm`, `getAllReferrerOperationFormForTable`, `isInCard`. `PerformableAction.getId` reads `eResource`. |
| `dataColumn.eol` | `DataColumn.isQueryComponent` is true when the data feature is defined and is a query. |
| `dataField.eol` | `DataField.isQueryComponent` returns `dataFeature.isQuery` with no defined check, unlike `dataColumn.eol`. |
| `dialogSize.eol` | `asUiDialogSize` maps `DialogSize` XS to XL to UI values. It has no default, so an unknown value returns undefined. |
| `filterOperationType.eol` | `asUiFilterOperationType` maps `FilterOperationType` values. Unknown values fall back to `EQUAL`. |
| `operationForm.eol` | Cached `OperationForm` discriminators and validity predicates, and `getActionDefinitionForTableRow`, `getActionDefinitionForTableNonBulk`, `getActionDefinitionForView`. In the unmapped-input branch, each sets `ret.formFor` before the `isUndefined` check. |
| `placement.eol` | `asUiPlacement` maps `Placement` values. It has no default, so an unknown value returns undefined. |
| `tabular.eol` | `Tabular.userDefinedFilters` is true when `filters` is non-empty. |
| `tabularReferenceField.eol` | `TabularReferenceField` helpers: `isQueryComponent`, `isAvailable`, discriminators, `calculateActions` and `calculateReferencedRelationTableAndRowActions`. The create-target block (`staticCreateAccess` or `RelationFeatureForm`) is repeated inline many times. |
| `visualElement.eol` | Cached `VisualElement` helpers: `getUiLabel` (`label`, else `name` split at camel case), `getTransferObjectType`, `fqName`, `hasLabel`, `hasIcon`, `getContainerType`, `isInCard`. `uiContainer` throws on an unknown element. `getCheckboxSelection` has no default return. |
