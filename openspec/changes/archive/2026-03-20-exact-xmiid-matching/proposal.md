## Why

The Zeta transformation engine auto-generates XMI IDs based on rule name and source element, while ETL explicitly sets IDs via `t.setId()`. The current dual-test comparison uses flexible/fuzzy matching (`findMatchingXmiId` with substring rule-name comparison) to tolerate these differences. This masks real ID mismatches and prevents switching to exact XMI ID matching — a prerequisite for replacing ETL with Zeta in production, where downstream consumers depend on stable, identical IDs.

## What Changes

- **Pass explicit XMI IDs to `ctx.createTarget()`** in all ~52 Zeta transformation files (~300+ call sites), using the `createTarget(Class, EObject, String)` overload that already exists in `TransformationContext`. The suffix string must match the ETL rule's `setId()` pattern exactly.
- **Switch dual-test comparison to exact match** by removing the fuzzy `findMatchingXmiId` fallback in `ModelComparator.compareXmiIds` (or adding an `exactMatch` parameter) and updating `AbstractDualTest` to require exact ID equality.
- **Handle multi-target rules** where helper methods create additional elements (Actions, ActionDefinitions, Icons, etc.) using `buildSourceBasedId()` + `createTarget(Class, String)` to assign ETL-matching IDs to inline elements.

## Capabilities

### New Capabilities
- `exact-xmiid-createtarget`: Pass explicit XMI ID suffixes to all Zeta `createTarget()` calls so generated IDs match ETL output exactly.
- `exact-xmiid-comparison`: Switch dual-test XMI ID comparison from fuzzy substring matching to exact string equality.

### Modified Capabilities
- `zeta-etl-parity`: The parity requirement tightens from "structurally equivalent with fuzzy ID matching" to "exact XMI ID match".

## Impact

- **52 Zeta transformation files** under `judo-tatami-esm2ui/src/main/java/.../zeta/transformations/` — every `createTarget()` call gets a suffix parameter.
- **`ModelComparator`** in `judo-tatami-test-utils` — add or expose exact-match mode for `compareXmiIds`.
- **`AbstractDualTest`** — switch to exact match assertion.
- **`Esm2UiConstraintNames`** — verify all constant values match ETL rule names (they are already used as `@TransformRule` names, now they double as ID suffixes).
- **No API or dependency changes** — `createTarget(Class, EObject, String)` and `buildSourceBasedId` already exist in `TransformationContext`.
