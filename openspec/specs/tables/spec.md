# Tables & Tabular Reference Fields

## Overview

Transforms ESM table definitions and tabular reference fields into UI tables with columns, filters, sorting, and CRUD actions.

## Data Columns

**ETL:** `modules/ui/dataColumn.etl`
**EOL:** `operations/esm/ui/dataColumn.eol`

- Maps `ESM!DataColumn` to `UI!TableColumn`
- Supports attribute type column mapping
- Recently extended with relation feature support for aggregated collections (JNG-6266)
- Null-safety checks for attribute types

## Tabular Reference Fields

### Table Display (`tabularReferenceFieldTable.etl`)

- `TabularReferenceFieldTableIcon` -- extracts icon
- `TabularReferenceFieldRelationDefinedTable` (@greedy) -- creates table for relation

### Button Display (`tabularReferenceFieldButton.etl`)

- Renders tabular reference as a button (compact mode)

### Link Display (`tabularReferenceFieldLink.etl`)

- Renders tabular reference as a clickable link

### Selectors

| ETL File | Purpose |
|----------|---------|
| `tabularReferenceFieldTableAddSelector.etl` | ADD selector for collections |
| `tabularReferenceFieldLinkSetSelector.etl` | SET selector for single relations |

### Tabular Core (`tabular.etl`)

- Creates tabular displays for relations
- Handles table configuration properties

## Table Configuration Properties

From `Esm2UiTableTest`:

| Property | Description |
|----------|-------------|
| `isSmallTable` | Compact table rendering |
| `rowsPerPage` | Pagination rows |
| `selectorRowsPerPage` | Selector dialog rows |
| `sortPrecedence` / `sortDirection` | Default sort (ASC/DESC) |
| `tableRepresentation` | TAG or CARD display |
| `checkboxSelection` | Multi-select checkboxes |
| `crudOperationsDisplayed` | Show CRUD buttons |
| `transferOperationsDisplayed` | Show transfer operations |
| `additionalMaskAttributes` | Extra mask attributes |
| `actionColumnWidth` | Action column pixel width |
| `formatValue` | Custom value formatting |
| `customImplementation` | Custom component flag |
| `isExportable` | Export support |
| `dialogSize` | Selector dialog size |
| `generateVisualPropertiesHook` | Hook propagation |

## Table Actions

- `AutocompleteActionDefinition` -- autocomplete search
- `InlineCreateRowActionDefinition` -- inline row creation
- `ExportActionDefinition` -- data export
- Row-level and bulk operation actions

## Table Filters

**Tested in:** `Esm2UiTableFilterTest`

Filter types (`FilterOperationType`):
- EQUALS, NOT_EQUALS
- CONTAINS, NOT_CONTAINS
- STARTS_WITH, ENDS_WITH
- IN_RANGE, NOT_IN_RANGE
- GREATER_THAN, LESS_THAN
- GREATER_OR_EQUAL, LESS_OR_EQUAL

Filters are generated from:
- TabularReferenceField filter specifications
- Data type-specific default filters

### Filter Operations (`operations/esm/ui/filterOperationType.eol`)

Maps ESM filter operation types to UI filter types.

## Key Files

| File | Purpose |
|------|---------|
| `modules/ui/dataColumn.etl` | Column definitions |
| `modules/ui/tabular.etl` | Core tabular display |
| `modules/ui/tabularReferenceFieldTable.etl` | Table rendering |
| `modules/ui/tabularReferenceFieldButton.etl` | Button rendering |
| `modules/ui/tabularReferenceFieldLink.etl` | Link rendering |
| `modules/ui/tabularReferenceFieldTableAddSelector.etl` | ADD selector |
| `modules/ui/tabularReferenceFieldLinkSetSelector.etl` | SET selector |
| `operations/esm/ui/tabular.eol` | Tabular helpers |
| `operations/esm/ui/tabularReferenceField.eol` | TabRef helpers |
| `operations/esm/ui/dataColumn.eol` | Column helpers |
| `operations/esm/ui/filterOperationType.eol` | Filter type mapping |

## Tests

- `Esm2UiTableTest.testSmallTables()` -- comprehensive table configuration
- `Esm2UiTableFilterTest.testTableFilters()` -- filter generation
- `Esm2UiOperationsTest` -- table row/bulk operations
