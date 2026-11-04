## Context

The `dual/` test package contains 8 tests across 2 files that build minimal ESM models and run both ETL and ZETA transformations, comparing outputs via `ModelComparator.compare()` in STRICT mode. All tests are `@Disabled` because they were written before ZETA equivalence was achieved.

Files:
- `Esm2UiRuntimeDiffTest.java` — 2 tests (DIFF-001, DIFF-002)
- `Esm2UiAnnotationDiffTest.java` — 6 tests (CAT-1 through CAT-6)

Supporting infrastructure (`AbstractDualTest`, `TestModelBuilders`) is already complete and tested.

## Goals / Non-Goals

**Goals:**
- Enable all 8 dual tests as regression guards
- Verify each test passes with current ZETA implementation
- If any test fails, investigate and fix the root cause (ZETA transformation issue, not the test)

**Non-Goals:**
- Adding new test models or test cases (future work)
- Changing the `AbstractDualTest` infrastructure
- Modifying production transformation code

## Decisions

1. **Remove `@Disabled` rather than replace with another skip mechanism** — the tests should run in the standard `mvn test` cycle. They use custom ESM model builders (not external models), so they're fast and self-contained.

2. **Keep `@Tag("dual")` and `@Tag("runtime-diff")`/`@Tag("annotation-diff")`** — these tags allow selective execution without interfering with the default test run.

3. **If a test fails, fix the ZETA transformation** — the tests define correct behavior (ETL output is the baseline). A failing test means ZETA diverges from ETL on that specific model pattern.

## Risks / Trade-offs

- [Risk] Some tests may still fail on edge cases not covered by the large-model equivalence work → Investigate and fix per-test; don't re-disable.
- [Risk] Tests add ~2-5s to the build → Acceptable for regression safety; models are minimal.
