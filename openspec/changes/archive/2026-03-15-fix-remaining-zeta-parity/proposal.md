## Why

5 pre-existing Zeta transformation bugs cause test failures in `Esm2UiDataTest`, `Esm2UiPageTitleTest`, `Esm2UiTableTest`, `Esm2UiOperationsTest`, and `Esm2UiVisualElementTest`. These bugs were masked by the `CLONE_CURRENT_STATE + RULE_BY_RULE + parallel` validation error that prevented tests from running at all; now that parallel is fixed, they are exposed. Each represents a divergence between ETL and Zeta output that breaks the dual-equivalence guarantee.

## What Changes

- **BUG-A** (Icon rule): `Icon` transform rule creates `IconImageImpl` instead of `Icon`, causing `ClassCastException` during transformation
- **BUG-B** (additionalMaskAttributes): Zeta does not map `additionalMaskFeatures` from ESM `TabularReferenceField` / `Table` to `additionalMaskAttributes` in UI model
- **BUG-C** (T2 ClassType filtering): Zeta emits `ClassType` for unmapped transfer object types (e.g., T2) that ETL correctly filters out
- **BUG-D** (annotation propagation): Zeta does not propagate `appliedAnnotations` from ESM visual elements (`Table`, `View`, `Form`) to UI `PageContainer` elements
- **BUG-E** (BulkCallAction actionDefinition): Zeta produces a `BulkCallAction` with `null` `actionDefinition`, which fails UI model validation

Each bug follows TDD: synthetic ESM model in `TestModelBuilders` → dual test in `Esm2UiExternalDiffTest` (RED) → minimal fix (GREEN).

## Capabilities

### New Capabilities
- `zeta-icon-cast-fix`: Icon transformation rule must create the correct UI `Icon` type, not `IconImageImpl`
- `zeta-additional-mask-attributes`: Zeta maps `additionalMaskFeatures` to UI `additionalMaskAttributes` on tables
- `zeta-class-type-filtering`: Zeta filters out unmapped/unreachable transfer object types from ClassType output, matching ETL
- `zeta-annotation-propagation`: Zeta propagates ESM `appliedAnnotations` to UI PageContainer and Table elements
- `zeta-bulk-call-action-definition`: Zeta sets `actionDefinition` on `BulkCallAction` elements to pass UI validation

### Modified Capabilities
- `zeta-etl-parity`: Each bug fix closes a parity gap; the dual-equivalence requirement is extended to cover these patterns

## Impact

- `Esm2UiVisualElementTest` (2 tests) — BUG-A fix
- `Esm2UiTableTest`, `Esm2UiPageTitleTest` (2 tests) — BUG-B fix
- `Esm2UiDataTest` (1 test) — BUG-C fix
- `Esm2UiPageTitleTest` (1 test) — BUG-D fix
- `Esm2UiOperationsTest` (1 test) — BUG-E fix
- Affected transformation classes: `IconTransformations`, `TabularReferenceFieldTransformations` or equivalent, `ClassTypeTransformations`, `VisualElementTransformations`, `OperationTransformations`
- No API changes; pure internal Zeta transformation fix
