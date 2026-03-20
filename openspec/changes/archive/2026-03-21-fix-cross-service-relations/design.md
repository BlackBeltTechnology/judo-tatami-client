## Context

Two parity failures remain in the rackinspect STRICT comparison (10 diffs). The only way to reliably fix and verify them without the proprietary rackinspect model is to create minimal, self-contained ESM test models that reproduce each pattern, add dual ETL/Zeta tests, and fix the root causes.

**Pattern A** — Missing `@TransformRule`:
`TabularReferenceFieldTableAddSelectorTableCreateOpenAction` is defined as a `private` Java helper in `TabularReferenceFieldTableAddSelectorTransformations` but never registered as a `@TransformRule`. All callers that do `ctx.equivalent(source, TABULAR_REFERENCE_FIELD_TABLE_ADD_SELECTOR_TABLE_CREATE_OPEN_ACTION)` get `null`, so the `Create::Open` action is silently missing from every `TableAddSelectorPage` when `isCreateSupported() && not isForm`.

**Pattern B** — `RelationFeatureView` guard failing for cross-service reachability:
`TabularReferenceTableRowViewAction.targetPageDefinition` is `null` in Zeta for certain `TabularReferenceField` instances. The `ctx.equivalent(relation, RELATION_FEATURE_VIEW)` returns `null` because the `RelationFeatureView` guard fails. The guard checks `EsmClassExtensions.isGenerated(container, actorType)`. Based on the failing names (`Offer::jobSheets` nested inside `Offer_View_Edit::tabBar::jobSheets::jobSheets`), the `RelationFeature.getMember()` for this tabular reference field likely points to a `RelationFeature` whose `eContainer()` is a TransferObjectType that is NOT directly in `actorType.getTransferObjects()` — either because it's an intermediate mapped view-only type, or because it's a relation defined on a supertype and `getAllRelations()` returns the inherited relation but the feature's `eContainer()` is the supertype (which may not be collected).

**Root cause hypothesis for Pattern B**: ETL's `equivalent("RelationFeatureView")` resolves on the specific `RelationFeature` instance. In ETL's `collectExposed`, the generalizations' targets (supertypes) are added to `transfers` early, then explored recursively — this means supertypes of directly-reachable types are also collected. The exact Zeta divergence needs to be confirmed via a reproducible test.

## Goals / Non-Goals

**Goals:**
- Add minimal ESM test models that reproduce Pattern A and Pattern B failures without the rackinspect model
- Add `@Disabled`-free dual ETL/Zeta tests for both patterns in `Esm2UiExternalDiffTest`
- Fix Pattern A: expose `TabularReferenceFieldTableAddSelectorTableCreateOpenAction` as a proper `@Lazy @Greedy @TransformRule`
- Fix Pattern B: align Zeta's `isGenerated` / `collectExposed` / `RelationFeatureView` guard semantics with ETL
- Rackinspect STRICT comparison drops from 10 diffs to 0

**Non-Goals:**
- Fixing other callers of `isGenerated()` beyond what Pattern B requires
- Changing `collectExposed` in ways that affect other guards not related to Pattern B
- Performance optimization of `getTransferObjects()`

## Decisions

### Decision: Test-first approach

Create `TestModelBuilders` entries and `Esm2UiExternalDiffTest` tests BEFORE attempting the fix. This gives a RED test that confirms the bug, making the fix verifiable.

**Rationale**: The rackinspect model is not available in CI. The only reliable way to prevent regression is having in-tree reproducible tests.

### Decision: Pattern A fix — promote private helper to `@TransformRule`

Rename the existing private `createTableCreateOpenAction()` to a public `@TransformRule` method following the standard pattern used for other rules in this class. The rule must:
- Be `@Lazy @Greedy` (matching ETL `@lazy @greedy`)
- Source: `TabularReferenceField`, target: `Action`
- Set `targetPageDefinition = ctx.equivalent(relation.getMember(), RELATION_FEATURE_FORM)`
- Set `actionDefinition = ctx.equivalent(targetTot.getTable(), TRANSFER_OBJECT_TABLE_CREATE_OPEN_ACTION_DEFINITION)`
- Remove the private helper (replaced by the rule body)

**Rationale**: The ETL rule `TabularReferenceFieldTableAddSelectorTableCreateOpenAction` is `@lazy @greedy` — minimal structural change.

### Decision: Pattern B investigation strategy

Add the test for Pattern B first. Run it to confirm it's RED. Inspect the test output to confirm the exact `RelationFeature`/container path that fails. Then:
1. If the fix is in `collectExposed`: add the missing transitive-type collection (supertypes of relation targets of reachable types)
2. If the fix is in the `RelationFeatureView` guard: align the guard to ETL's exact condition

**Rationale**: The root cause for Pattern B is not fully confirmed without a test that can be debugged.

### Decision: Test model structure for Pattern A

Build an ESM model with:
- An `ActorType` with an access to `OwnerEntity`
- `OwnerEntity` has a collection relation to `ChildEntity` (add-supported = true)
- `ChildEntity` has a form and a table defined
- `OwnerEntity` view has a `TabularReferenceField` for the collection
This triggers the `TableAddSelectorPage` creation path with `isCreateSupported && not isForm`.

### Decision: Test model structure for Pattern B

Build an ESM model with:
- Service A: `ActorType` → `EntityA` (has view, is generated)
- `EntityA` has a relation `relToB` → `EntityB` (has view, is generated transitively)
- `EntityB` has a relation `relToC` → `EntityC` (has view)
- `EntityA`'s view has a `TabularReferenceField` for `relToB` (shows `EntityB` table)
- `EntityB`'s view has a `TabularReferenceField` for `relToC` (shows `EntityC` table)
- The `RelationViewPage` for `relToB` should contain the `TabularReferenceTableRowViewAction` for `relToC` with `targetPageDefinition = EntityB::relToC::RelationViewPage`
- This requires `EntityB` to be `isGenerated()` so the `RelationFeatureView` guard passes for `relToC`

## Risks / Trade-offs

- [Risk] Promoting `createTableCreateOpenAction` to a `@TransformRule` may create duplicate `Action` instances if the caller (`calculateActions`) still calls the old private helper → Mitigation: remove the private helper entirely, route all calls through `ctx.equivalent()`.
- [Risk] Pattern B fix in `collectExposed` could affect other guards that depend on `isGenerated()` for other TransferObjectTypes → Mitigation: run the full test suite after fix.
- [Trade-off] Pattern B root cause is not confirmed until test is RED → Acceptable: test-first approach provides the confirmation.
