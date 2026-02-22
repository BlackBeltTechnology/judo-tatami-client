# Pages & Actions

## Overview

Generates UI pages (PageDefinition) and actions (ActionDefinition) from ESM access points, relations, and operations. The action system is the largest part of the transformation with 50+ concrete action types.

## Page Types

### PageDefinition

Each page has:
- `container` -- PageContainer (the visual content)
- `actions` -- list of Action instances
- `isDialog` -- whether shown as dialog
- `dialogSize` -- EXTRA_SMALL, SMALL, MEDIUM, LARGE, EXTRA_LARGE
- `title` / `titleFrom` -- page title configuration

### PageContainer Types

| Type | Usage | Source |
|------|-------|--------|
| TABLE | Collection display | Access collections, TabularReferenceField |
| VIEW | Single-instance display | Access singletons, relation targets |
| FORM | Create/edit forms | Creatable access, inline create |

## Visual Element Transformation

**ETL:** `modules/visualelement/transferObject*.etl`

### TransferObjectForm (`transferObjectForm.etl`)

13+ rules generating:
- `TransferObjectFormPageContainer` -- main form container
- `TransferObjectFormVisualElement` -- form layout
- `TransferObjectFormButtonGroup` -- action buttons
- Create, GetTemplate, Back actions and buttons

### TransferObjectTable (`transferObjectTable.etl`)

Generates table pages with:
- Table container
- Column definitions
- Filter, sort, pagination actions

### TransferObjectView (`transferObjectView.etl`)

Generates view pages with:
- View container
- Edit, delete, refresh actions
- Relation navigation

## Action Types (50+ subtypes of ActionDefinition)

### CRUD Actions
- `RefreshActionDefinition` -- reload data
- `UpdateActionDefinition` -- save changes
- `DeleteActionDefinition` -- delete entity
- `CreateActionDefinition` -- create new entity
- `GetTemplateActionDefinition` -- get creation template
- `BackActionDefinition` -- navigate back
- `CancelActionDefinition` -- cancel editing

### Navigation Actions
- `OpenPageActionDefinition` -- navigate to page
- `OpenFormActionDefinition` -- open form for editing
- `OpenAddSelectorActionDefinition` -- open add dialog
- `OpenSetSelectorActionDefinition` -- open set dialog

### Relation Actions
- `AddActionDefinition` -- add to collection
- `RemoveActionDefinition` -- remove from collection
- `SetActionDefinition` -- set single relation
- `UnsetActionDefinition` -- clear single relation
- `InlineCreateRowActionDefinition` -- inline creation in table

### Operation Actions
- `CallOperationActionDefinition` -- invoke operation
- `ParameterlessCallOperationActionDefinition` -- invoke without params
- `BulkCallOperationActionDefinition` -- bulk operation on selection

### Table Actions
- `FilterActionDefinition` -- apply filters
- `SortActionDefinition` -- apply sorting
- `ExportActionDefinition` -- export data
- `RowDeleteActionDefinition` -- delete single row
- `BulkDeleteActionDefinition` -- delete selected rows

### Selector Actions
- `SelectorRangeActionDefinition` -- load selector options
- `AutocompleteRangeActionDefinition` -- autocomplete search

## Action Structure

```
PageDefinition
  └─ actions: List<Action>
       └─ Action
            ├─ actionDefinition: ActionDefinition (abstract, 50+ subtypes)
            ├─ targetPageDefinition: PageDefinition (optional)
            └─ targetDataElement: DataElement (optional)
```

## Page Action Calculation

The number of actions per page depends on:
1. **View page** (~25 actions): Back, Delete, Refresh, Update, Cancel, + per-relation open/navigate
2. **Form page** (~14 actions): Back, Create, GetTemplate, Filter, + per-relation
3. **Table page** (~8 actions): OpenForm, Refresh, Export, RowDelete, BulkDelete, Filter

## Tests

- `Esm2UiOperationsTest.testCalculatePageActions()` -- comprehensive action counting
- `Esm2UiPageDefinitionTest` -- page structure
- `Esm2UiPageTitleTest` -- page title configuration
