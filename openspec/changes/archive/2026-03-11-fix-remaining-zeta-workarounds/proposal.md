## Why

The Zeta ESM2UI transformation has 1 live difference vs ETL across 9 external models (DIFF-001: `targetPageDefinition` null), plus ~27 latent workaround patterns that diverge from ETL semantics (inline fallback creation, class-based `equivalent()` calls, `UiFactory.eINSTANCE` usage). These workarounds were introduced in early phases before named rule lookups were established, and are now unnecessary and harmful — they create duplicate elements, bypass caching, and risk silent breakage when new rules are added.

The approach is TDD: create minimal ESM test models that reproduce each problem group, verify the failing test matches the same difference seen in external model tests, then fix the Zeta code until ETL and Zeta output is STRICT identical.

## What Changes

- **Fix DIFF-001**: Remove over-guarding in `RelationFeatureViewTransformations.java` that causes `targetPageDefinition` to be null (the only live external model difference)
- **Fix Group B — class-based equivalent() calls**: Replace ~14 `ctx.equivalent(x, Type.class)` calls with named rule constants (`ctx.equivalent(x, RULE_NAME)`) across 6 files
- **Fix Group C — inline fallback creation**: Remove `createActor()`, `createTheme()`, `createNavigationController()`, `createAnnotation()`, `getOrCreateAnnotation()` helper methods that create elements outside the transformation framework across 4 files
- **Fix Group D — UiFactory.eINSTANCE**: Replace 5 direct factory calls with `ctx.createTarget()` in 3 extension files
- **Add reproducer tests**: For each group, create a minimal ESM model in `TestModelBuilders` that triggers the specific difference, add a DUAL test that asserts ETL == Zeta (RED), then fix the code (GREEN)

## Capabilities

### New Capabilities
- `diff-001-overguard-fix`: Reproducer test + fix for the over-guarding pattern in RelationFeatureView that causes null targetPageDefinition
- `class-based-equivalent-fix`: Reproducer tests + fix for all ctx.equivalent(x, Type.class) calls to use named rule constants
- `inline-fallback-removal`: Reproducer tests + removal of inline createTarget fallbacks in ActorType, Access, and Type transformations
- `factory-call-fix`: Fix UiFactory.eINSTANCE calls in extension classes to use ctx.createTarget()

### Modified Capabilities

## Impact

- **Zeta transformation files**: ~15 files modified (6 transformation classes, 3 extension classes, test files)
- **Test infrastructure**: New test models in `TestModelBuilders`, new DUAL tests in `Esm2UiRuntimeDiffTest` and new test classes
- **External model tests**: The rackinspect model difference (1 diff) should be resolved
- **No ETL changes**: All fixes are in Zeta code — ETL remains the reference implementation
- **No API changes**: Internal transformation implementation only
