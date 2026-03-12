## Why

The ZETA ESM2UI transformation work is complete — all 3 equivalence changes (fix-remaining-zeta-workarounds, fix-zeta-esm2ui-differences, fix-zeta-etl-equivalence) are done and archived. The dual test suite (`Esm2UiRuntimeDiffTest`, `Esm2UiAnnotationDiffTest`) was written in TDD RED phase with `@Disabled` annotations documenting known ETL/ZETA differences. Now that equivalence is achieved, these tests should pass and serve as regression guards.

## What Changes

- Remove `@Disabled` annotations from 8 dual test methods across 2 test files
- Verify all dual tests pass (ETL output == ZETA output) on custom-built minimal ESM models
- These tests become part of the standard test suite, catching any future regressions

## Capabilities

### New Capabilities

- `dual-test-activation`: Enable previously-disabled dual ETL/ZETA comparison tests as regression guards

### Modified Capabilities

## Impact

- `Esm2UiRuntimeDiffTest.java`: 2 test methods enabled (DIFF-001, DIFF-002)
- `Esm2UiAnnotationDiffTest.java`: 6 test methods enabled (CAT-1 through CAT-6)
- No production code changes — test-only
