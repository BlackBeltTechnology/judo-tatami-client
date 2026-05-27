# Pages & Actions

## Purpose

Generates UI pages (PageDefinition) and actions (ActionDefinition) from ESM access points, relations, and operations. The action system is the largest part of the transformation with 50+ concrete action types.

## Requirements

### Requirement: OperationFormCallAction targetPageDefinition is context-independent

The ESM→UI transformation MUST emit a non-null `targetPageDefinition` on every `OperationFormCallAction` (and on its table-row, table-bulk, and table-table variants — `OperationFormTableRowCallAction`, `OperationFormTableBulkCallAction`, `OperationFormTableTableCallAction`) whenever the source `OperationForm` has at least one of an `input` or `output` parameter.

The non-null guarantee MUST hold regardless of:

1. The transclusion context of the action: top-level `AccessViewPage`,
   `RelationFeatureView` (including self-referential / recursive relations
   such as `Entity.previous → Entity`), `OperationOutputPageDefinition`
   (including the operation's own output-view self-loop), or
   `TransferObjectView`-derived contexts produced by table-row /
   table-bulk / table-table operations.
2. Whether the action's input or output transfer-object type matches the
   page's data type (the "cross-type" case where `Operation.output.target`
   differs from the owning entity / view class MUST behave identically to the
   "same-type" case).
3. Whether the source `OperationForm` declares `postCallAccessNavigation`.

The resolved `targetPageDefinition` MUST point at the same
`PageDefinition` instance that the canonical `OperationFormCallAction`
rule in `operationForm.etl` would produce for that `OperationForm`:

| Source shape | Target page rule |
|---|---|
| has selector input AND in MenuItemOperation | `OperationFormMappedInputSelectorCallOperationPageDefinitionForMenuOperations` |
| has selector input (otherwise) | `OperationFormMappedInputSelectorCallOperationPageDefinition` |
| has form input (no selector) | `OperationUnmappedInputPageDefinition` |
| has only output | `OperationOutputPageDefinition` |
| no input and no output | `targetPageDefinition` MAY be null (template paths do not dereference it for this shape) |

#### Scenario: Action on top-level AccessView with cross-type output

- **GIVEN** an actor with an `Access` to `Entity_A`
- **AND** `Entity_A` exposes an `OperationForm` for operation `doX` whose
  `output.target` is `Entity_B` (different transfer-object type)
- **AND** the `OperationForm` does not declare `postCallAccessNavigation`
- **WHEN** the ESM→UI transformation runs
- **THEN** the `OperationFormCallAction` discriminator copy added to the
  `AccessViewPage` for `Entity_A` has a non-null `targetPageDefinition`
- **AND** the `targetPageDefinition` equals the
  `OperationOutputPageDefinition` page generated for `doX`

#### Scenario: Action on self-referential RelationFeatureView with cross-type output

- **GIVEN** the same actor / `Entity_A` / `Entity_B` / `doX` shape as above
- **AND** `Entity_A` has a self-relation `previous` (`0..1`, target =
  `Entity_A`) whose target view exposes the `doX` `OperationForm`
- **WHEN** the ESM→UI transformation runs
- **THEN** the `OperationFormCallAction` discriminator copy added to the
  `RelationFeatureView` page for `Entity_A.previous` has a non-null
  `targetPageDefinition`
- **AND** the `targetPageDefinition` equals the
  `OperationOutputPageDefinition` page generated for `doX`

#### Scenario: Action on self-referential RelationFeatureView with cross-type unmapped input

- **GIVEN** an actor with an `Access` to `Entity_A`
- **AND** `Entity_A` exposes an `OperationForm` for operation `doY` whose
  `input.target` is `InputDTO` (an unmapped transfer-object type, different
  from `Entity_A`) and has no `output`
- **AND** `Entity_A` has the same self-relation `previous` as above
- **WHEN** the ESM→UI transformation runs
- **THEN** the `OperationFormCallAction` discriminator copy added to the
  `RelationFeatureView` page for `Entity_A.previous` has a non-null
  `targetPageDefinition`
- **AND** the `targetPageDefinition` equals the
  `OperationUnmappedInputPageDefinition` page generated for `doY`

#### Scenario: Same-I/O-type case is not regressed

- **GIVEN** an actor with an `Access` to `Entity_A`
- **AND** `Entity_A` exposes an `OperationForm` for operation `generateNewVersion`
  whose `output.target` is `Entity_A` (same type as the owner)
- **AND** `Entity_A` has a self-relation `previous`
- **WHEN** the ESM→UI transformation runs
- **THEN** every `OperationFormCallAction` discriminator copy for
  `generateNewVersion` — on the `AccessViewPage`, on the
  `RelationFeatureView` for `previous`, and on `generateNewVersion`'s own
  `OperationOutputPageDefinition` — has a non-null `targetPageDefinition`

#### Scenario: Action with neither input nor output

- **GIVEN** an `OperationForm` for an operation that has neither an `input`
  nor an `output` parameter
- **WHEN** the ESM→UI transformation runs
- **THEN** the resulting `OperationFormCallAction` MAY have a null
  `targetPageDefinition` (this is acceptable because downstream
  templates do not dereference TPD for this shape)

### Requirement: targetPageDefinition wiring is single-sourced

The transformation MUST resolve `OperationForm → target PageDefinition` through exactly one shared computation, so that every transclusion site (canonical rule, view transclusion, output-page transclusion, table transclusion) produces an identical value.

The shared resolver MAY take the form of an EOL operation on
`ESM!esm::ui::OperationForm` (e.g. `getTargetPageDefinition() :
UI!ui::PageDefinition`) invoked at every transclusion site, or any other
single-source mechanism that guarantees identical computation.

#### Scenario: Adding a new transclusion site does not require duplicating branching logic

- **WHEN** a future ETL rule needs to transclude an
  `OperationFormCallAction` discriminator copy into a new page context
- **THEN** that rule SHALL obtain the action's target page via the shared
  resolver (one call), not by reimplementing the
  `hasInputParameter` / `hasSelectorInput` / `hasOutputParameter` branching
- **AND** the resolver SHALL produce the same `PageDefinition` value the
  canonical `OperationFormCallAction` rule would assign for the same
  `OperationForm`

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
