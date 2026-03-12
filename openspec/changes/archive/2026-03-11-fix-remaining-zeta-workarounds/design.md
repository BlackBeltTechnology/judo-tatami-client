## Context

The Zeta ESM2UI transformation was built iteratively over 14 phases. Early phases used class-based `equivalent()` lookups and inline fallback creation because named rule constants weren't yet established. Phases 4-14 progressively replaced class-based lookups with named constants, but several legacy workarounds remain. The exploration phase identified 5 problem groups (A-E) with ~27 workaround instances across ~15 files.

Current state: 8/9 external models produce STRICT identical ETL/Zeta output. Only rackinspect has 1 difference (DIFF-001).

## Goals / Non-Goals

**Goals:**
- Achieve 9/9 STRICT identical external model test results (fix DIFF-001)
- Remove all inline fallback creation patterns (Group C)
- Replace all class-based `equivalent()` calls with named rule constants (Group B)
- Replace all `UiFactory.eINSTANCE` calls with `ctx.createTarget()` (Group D)
- Each fix must be TDD: reproducer test model → failing test → fix → passing test

**Non-Goals:**
- Performance optimization via `ctx.call()` for @Cached methods (Group E) — separate change
- Fixing ETL code — ETL is the reference implementation
- Adding new transformation rules or features
- Changing the Zeta framework itself

## Decisions

### D1: Fix order follows dependency and risk

Fix Group A (DIFF-001) first because it's the only live external model failure. Then B → C → D in order of severity. Each group is independently testable via `Esm2UiCorrectnessTest`.

**Why**: Group A gives immediate measurable progress (9/9 pass). Groups B and C are preventive — they don't cause failures today but will break silently when new rules are added.

### D2: TDD with minimal ESM models per problem group

Each fix group gets its own minimal ESM model in `TestModelBuilders` that triggers the specific workaround pattern. The test must fail with the same symptom as the external model (e.g., null `targetPageDefinition` for DIFF-001) before the fix is applied.

**Why**: Reproducer tests pinpoint the exact cause and prevent regressions. Minimal models are fast to run and isolate the problem from unrelated transformation logic.

### D3: Reuse existing DUAL test infrastructure from `add-dual-trace-tests`

Use `AbstractDualTest.runDual()` + `ComparisonMode.STRICT` for all reproducer tests. New tests go in `Esm2UiRuntimeDiffTest` (for DIFF-001) or new test classes per group.

**Why**: Infrastructure already exists and is proven. No need to reinvent.

### D4: For class-based equivalent() — use the ANNOTATION rule name constant

Most class-based calls are `ctx.equivalent(annotation, Annotation.class)`. The correct rule name is `ANNOTATION` (the `@Greedy` rule in `AnnotationTransformations`).

**Why**: There's only one Annotation rule, so `.class` works today, but using the named constant matches ETL semantics (`s.equivalent("Annotation")`) and is future-proof.

### D5: For inline fallback removal — delete helper methods, trust the framework

Remove `createActor()`, `createTheme()`, `createNavigationController()`, `createAnnotation()`, `getOrCreateAnnotation()` entirely. If `equivalent()` returns null, the rule that creates the target simply hasn't run yet — in rule-by-rule mode, order is deterministic and the framework handles lazy activation.

**Why**: These helpers were workarounds for when class-based lookups failed. Now that lookups use named constants, the framework correctly activates lazy rules. Inline creation creates duplicates and bypasses trace/caching.

## Risks / Trade-offs

- **[Risk] Removing fallbacks may expose new nulls** → Mitigation: Each removal has a reproducer test. Run full `Esm2UiCorrectnessTest` after each group to catch regressions across all 9 models.
- **[Risk] Group B/C fixes may interact** → Mitigation: Fix B first (named constants), verify, then C (remove fallbacks). B makes C safe by ensuring `equivalent()` finds the right rule.
- **[Risk] UiFactory.eINSTANCE calls are in extension methods, not rules** → Mitigation: Extension methods don't have `TransformationContext` access. For Group D, pass `ctx` as parameter or use a different pattern. Investigate per-case.
