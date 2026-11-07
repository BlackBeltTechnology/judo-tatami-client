## Why

The Esm2Ui Zeta transformation produces 43 model differences compared to ETL and 5 XMI ID collisions in the full pipeline comparison test (northwind model). These discrepancies prevent declaring UI stage equivalence and must be resolved to complete the ETL-to-Zeta migration for the client pipeline.

## What Changes

- Fix `asUiStretch()` default value in Zeta transformation files that return `NONE` when source stretch is `null` — ETL defaults to `BOTH`
- Fix `dataElement` assignment on `PageDefinition` for operation input/output forms — Zeta incorrectly sets non-null values where ETL produces `null`
- Fix missing `icon` creation on `Table` elements in `TransferObjectTableTransformations` — Zeta doesn't inherit the icon logic from abstract `TabularTable` rule
- Fix XMI ID collisions for `TabularReferenceFieldLink*Action` elements — two code paths (lazy rules + inline helpers) generate identical IDs for the same source element

## Capabilities

### New Capabilities

_(none)_

### Modified Capabilities

- `zeta-etl-parity`: Fix 3 categories of UI model differences (stretch default, dataElement guard, table icon) and 5 XMI ID collisions in esm2ui Zeta transformation

## Impact

- **Code**: `judo-tatami-esm2ui` Zeta transformation classes — `IconTransformations`, `OperationFormInputTransformations`, `OperationFormOutputTransformations`, `TransferObjectTableTransformations`, `TabularReferenceFieldLinkTransformations`, `AccessFormTransformations`, `AccessViewTransformations`
- **Tests**: Full pipeline comparison test should show UI stage as EQUIVALENT after fixes
- **Dependencies**: No dependency changes required
