## Context

Zeta transformation rules currently call `ctx.createTarget(Class)` without explicit IDs. The framework auto-generates IDs via `generateStructuredId(source, ruleName)` which produces `{globalIdPrefix}/(esm/{sourceId})/{ruleName}`. This happens to match ETL when the `@TransformRule(name)` equals the ETL rule name. However:

1. Some Zeta rule names differ from ETL rule names
2. Multi-target rules (multiple `createTarget` calls) get auto-suffixed IDs like `/TypeName` or `/TypeName#1` that don't match ETL
3. Helper methods that create inline elements (Actions, ActionDefinitions) run outside rule context and get sequence-based IDs

The dual-test comparison currently uses fuzzy matching (`findMatchingXmiId` with substring comparison) to tolerate these differences, which masks real mismatches.

**Key existing API** in `TransformationContext`:
- `createTarget(Class<T>, EObject source, String suffix)` — builds `getSourcePath(source) + "/" + suffix`, which with `globalIdPrefix` set to `actorType.getName()` and resource alias `"esm"` produces exactly `actorType.name + "/(esm/" + sourceId + ")/" + suffix` — the ETL pattern.
- `createTarget(Class<T>, String customId)` — sets a raw custom ID.
- `buildSourceBasedId(EObject source, String suffix)` — computes the ID string without creating an element.

## Goals / Non-Goals

**Goals:**
- Every Zeta `createTarget()` call passes an explicit ID suffix matching the ETL `setId()` string
- Dual-test comparison switches to exact XMI ID matching (no fuzzy fallback)
- All existing dual tests pass with exact matching

**Non-Goals:**
- Changing the ETL transformation or its ID patterns
- Modifying the Zeta framework's `TransformationContext` API (it already has what we need)
- Fixing element count mismatches (separate parity work)

## Decisions

### Decision 1: Use `createTarget(Class, EObject, String)` for rule-level targets

**Choice:** Pass the ETL rule name as suffix to the 3-arg `createTarget` overload.

**Rationale:** This overload calls `buildSourceBasedId(source, suffix)` internally, which computes `getSourcePath(source) + "/" + suffix`. With `globalIdPrefix = actorType.getName()` and `registerResource("esm", ...)`, this produces exactly `actorType.name + "/(esm/" + sourceId + ")/suffix` — matching ETL's `setId()` pattern. No manual string concatenation needed.

**Alternative considered:** Manually build the full ID string and use `createTarget(Class, String)`. Rejected because it duplicates the prefix logic that `getSourcePath` already handles.

### Decision 2: Use `buildSourceBasedId` + `createTarget(Class, String)` for inline elements

**Choice:** For helper methods that create additional elements outside rule context (e.g., `createBackAction`, `createActionDefinition`), compute the ID via `ctx.buildSourceBasedId(source, suffix)` and pass it to `createTarget(Class, String)`.

**Rationale:** Helper methods don't have rule context (no `currentSource`/`currentExecutingRule`), so the 3-arg overload would fail to resolve the source path. Explicitly passing the source and suffix gives full control.

### Decision 3: Reuse `Esm2UiConstraintNames` constants as ID suffixes

**Choice:** The constants in `Esm2UiConstraintNames` (e.g., `CLASS_TYPE = "ClassType"`) already match ETL rule names. Use these as the suffix parameter.

**Rationale:** Single source of truth for rule names. Any mismatch between constraint name and ETL rule name will surface as a test failure, making it easy to fix.

**Caveat:** A few constraint names may differ from ETL rule names — these must be verified and corrected.

### Decision 4: Add `exactMatch` parameter to `compareXmiIds`

**Choice:** Add a new overload `compareXmiIds(Resource, Resource, boolean exactMatch)`. When `exactMatch=true`, skip the `findMatchingXmiId` fuzzy fallback — any ID not found by exact string match is reported as `MissingXmiId`.

**Rationale:** Keeps backward compatibility for other consumers. The default (no boolean) retains fuzzy matching. Only `AbstractDualTest` switches to exact mode.

## Risks / Trade-offs

**[Risk] Some Zeta rule names don't match ETL names** → Audit `Esm2UiConstraintNames` against ETL `setId()` strings. Fix any mismatches by updating the constant value (which also updates `@TransformRule(name)`). This may change auto-generated IDs for rules not yet using explicit IDs, but that's the point.

**[Risk] Multi-target helper methods may not have source context** → These methods must receive the source element as a parameter so they can call `buildSourceBasedId`. Some refactoring of helper method signatures may be needed.

**[Risk] Large number of files to change (~52 files, ~300+ call sites)** → Changes are mechanical (add suffix parameter). Can be done file-by-file with dual tests verifying each batch.
