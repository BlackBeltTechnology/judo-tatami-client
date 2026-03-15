## Context

During ZETA transformation, the framework logs `[ORPHAN]` warnings for 14 `ParameterlessCallOperationActionDefinition` objects created by the `OperationFormTableNonBulkCallActionDefinition` rule. These objects are created via `@Lazy @Greedy` rules triggered by `equivalentDiscriminated()` calls, but end up at the resource root level instead of being contained by any parent element.

The orphan detection happens in `TransformationContext.java` (judo-zeta framework) during XMI ID assignment — it checks whether lazy-created elements were placed into the containment hierarchy. Elements that remain at root level are logged as `[ORPHAN]`.

Since the `Esm2UiCorrectnessTest` confirms ETL and ZETA produce equivalent output, these orphans exist in **both** transformation engines. ETL simply doesn't have orphan detection logging.

The `OperationFormTableNonBulkCallActionDefinition` rule transforms `OperationForm` → `ParameterlessCallOperationActionDefinition`. These objects are consumed via `equivalentDiscriminated()` in multiple places (AccessView, AccessForm, AccessTable, RelationFeatureView, OperationFormOutput, TabularReferenceFieldActionUtils, MenuItemOperation). However, 14 specific OperationForm instances produce ActionDefinitions that no consumer ever retrieves.

## Goals / Non-Goals

**Goals:**
- Write a test that explicitly asserts on orphan elements in the ZETA model output
- Document the current orphan count as a baseline (14 `ParameterlessCallOperationActionDefinition` orphans for the rackinspect model)
- Make orphan count regression-detectable: any increase fails the test

**Non-Goals:**
- Fixing the root cause of the orphans (requires understanding which consumer rules should reference them — separate investigation)
- Changing ETL or ZETA transformation logic
- Removing the orphan objects from the model

## Decisions

1. **Add orphan detection to `Esm2UiCorrectnessTest`** — Extend the existing correctness test rather than creating a new test class. The correctness test already loads both ETL and ZETA models, so we can scan the ZETA resource for root-level elements that shouldn't be there. This avoids duplicating model loading infrastructure.

2. **Assert on exact orphan count, not zero** — Since 14 orphans exist in both ETL and ZETA (by design or by bug), asserting zero would immediately fail. Instead, assert `<= KNOWN_ORPHAN_COUNT` so that new orphans fail the test but existing ones are tolerated. When the root cause is fixed, reduce the constant.

3. **Detect orphans by scanning Resource.contents** — In EMF, `Resource.getContents()` contains root-level elements. The UI model should have exactly one `Application` root plus any elements that are intentionally at root level. Any `ActionDefinition` at root level is an orphan (they should always be contained by a `PageDefinition` or similar parent).

## Risks / Trade-offs

- [Risk: Orphan count varies by model] → Use per-model expected counts in the test. Start with rackinspect since that's the only model where orphans have been observed.
- [Risk: False positives from legitimate root elements] → Only flag `ActionDefinition` subtypes as orphans, since those are the known problematic type. Other root elements (Application, etc.) are expected.
