## Why

Two ETL/Zeta parity failures remain in the rackinspect external model STRICT comparison: (A) a missing `@TransformRule` for `TabularReferenceFieldTableAddSelectorTableCreateOpenAction` means the `Create::Open` action is never added to `TableAddSelectorPage` in Zeta, and (B) the `RelationFeatureView` guard's `isGenerated()` check fails for relations on cross-service entities, leaving `TabularReferenceTableRowViewAction.targetPageDefinition = null` in Zeta where ETL produces a valid page reference.

## What Changes

- Add `TabularReferenceFieldTableAddSelectorTableCreateOpenAction` as a proper `@Lazy @Greedy @TransformRule` in `TabularReferenceFieldTableAddSelectorTransformations`, matching the ETL `@lazy @greedy` rule
- Investigate and fix `collectExposed` / `isGenerated()` discrepancy in Zeta so that relations on cross-service entities (e.g., `Offer::jobSheets`, `RackElement::errorCodes`) pass the `RelationFeatureView` guard
- Enable and verify no remaining differences in the rackinspect STRICT comparison

## Capabilities

### New Capabilities
- `tableaddselector-create-open-action`: TableAddSelectorPage correctly carries the `Create::Open` action in Zeta when the target type has a form and creation is supported

### Modified Capabilities
- `dual-test-activation`: Zeta `RelationFeatureView` guard now passes for relations on entities that are transitively exposed (cross-service) — extends the existing parity requirement to cover transitive reachability

## Impact

- `TabularReferenceFieldTableAddSelectorTransformations.java` — add `@TransformRule` for `TabularReferenceFieldTableAddSelectorTableCreateOpenAction`
- `EsmClassExtensions.java` (or `RelationFeatureViewTransformations.java`) — fix `isGenerated()` / `collectExposed` to match ETL transitive reachability semantics
- `Esm2UiCorrectnessTest` — rackinspect model should drop from 10 diffs to 0
