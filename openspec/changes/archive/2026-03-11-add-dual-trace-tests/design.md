## Context

The ESM2UI transformation has dual ETL/Zeta implementations. `Esm2UiCorrectnessTest` compares structural output but provides no trace-level insight into *why* differences occur. Root cause analysis requires manually adding debug logging, re-running, and correlating by hand. The `docs/ETL_ZETA_DIFFERENCES.md` documents 11 body-logic categories + 6 annotation categories + 2 runtime diffs, but there's no automated way to reproduce each in isolation or compare rule-level traces.

**Current infrastructure:**
- `ModelComparator` (in judo-tatami-test-utils) does structural comparison with `ComparisonResult` / `Difference` types
- `Esm2UiCorrectnessTest` runs both modes and compares via `ModelComparator`
- `AbstractModelTest` provides `transformAndCompare()` base
- Zeta has `TransformationTrace` (JSON export) and `TransformationMetrics` but neither is used in tests
- ETL has `TransformationTraceExtractor` but trace export is not enabled in `Esm2Ui.java`

## Goals / Non-Goals

**Goals:**
- Enable trace-level comparison between ETL and Zeta (which rules fired, for which sources, producing which targets)
- Log `equivalent()` / `equivalentDiscriminated()` calls that return null in Zeta for diagnosis
- Create isolated reproduction tests per problem category from ETL_ZETA_DIFFERENCES.md
- Detect concurrency-induced differences by comparing sequential vs parallel Zeta execution

**Non-Goals:**
- Fix any of the actual ETL/Zeta differences (that's a separate change)
- Modify the Zeta framework core (`judo-zeta` module) — work within existing APIs
- Add ETL-side tracing beyond what `TransformationTraceExtractor` already provides
- Create UI or reporting dashboards for trace data

## Decisions

### D1: Null-return tracing via Zeta's existing trace infrastructure

**Decision:** Add a `NullReturnTracer` that hooks into Zeta's `TransformationContext` post-equivalent callback to log null returns with source element, rule name, and call site.

**Rationale:** Zeta's `TransformationContext` already has trace hooks via `TransformationMetrics`. Adding a null-return listener keeps the change contained to the test side. The alternative — modifying `TransformationContext` in judo-zeta — would require a framework release cycle.

**Implementation:** Create a test-side wrapper that captures equivalent() results by wrapping the context or using `TransformationMetrics` events. If the existing API doesn't support post-equivalent hooks, add a simple `System.setProperty`-based toggle that enables WARN-level logging in the existing equivalent() code paths.

### D2: ETL trace extraction reusing existing `TransformationTraceExtractor`

**Decision:** Use `TransformationTraceExtractor.getTraceEObjectMapFromEtlExecutionContext()` to extract ETL traces after transformation. No changes to ETL execution.

**Rationale:** The extractor already exists and returns `Map<EObject, List<EObject>>`. We just need to call it in tests.

### D3: `DualTraceComparator` in `judo-tatami-test-utils` (shared module)

**Decision:** Create `DualTraceComparator` and `TraceDiscrepancy` in `judo-tatami-base/judo-tatami-test-utils/` alongside the existing `ModelComparator`. These are model-independent utilities — they compare generic `Map<EObject, List<EObject>>` traces and `TransformationTrace` objects without ESM2UI-specific knowledge.

**Rationale:** `judo-tatami-test-utils` already hosts `ModelComparator`, `ComparisonResult`, and `Difference`. Trace comparison is equally generic and will be reusable by other transformation modules (e.g., psm2asm) that also have dual ETL/Zeta implementations.

**Alignment strategy:** Match entries by (sourceXmiId, targetTypeName) pair since rule names differ between ETL and Zeta. For discriminated entries, also match on discriminator string.

**Output:** List of `TraceDiscrepancy` records: `{sourceId, etlTargetId, zetaTargetId, etlRuleName, zetaRuleName, type: MISSING_IN_ZETA | MISSING_IN_ETL | TARGET_MISMATCH}`.

### D4: Purpose-built minimal ESM test models per problem group

**Decision:** Each problem group gets its own minimal ESM model built programmatically using the existing builder API (`newEntityTypeBuilder()`, `newActorTypeBuilder()`, `newTabularReferenceFieldBuilder()`, etc.). Each model contains **only** the elements needed to trigger the specific ETL/Zeta difference pattern.

**Rationale:** The rackinspect model is large and triggers many rules simultaneously, making it hard to isolate root causes. Minimal models:
- Make the failing rule chain obvious (only the relevant rules fire)
- Run fast (milliseconds vs seconds)
- Produce small output models that are easy to inspect
- Serve as executable documentation of what each problem group requires

**Alternative considered:** Filtering rackinspect output per category. Rejected because the model's complexity means multiple problems interact, and filtering doesn't simplify root cause analysis.

### D5: TDD with DUAL tests (RED → GREEN → REFACTOR)

**Decision:** Follow strict TDD for each problem group. One test class per major problem group, each with:
1. A `buildModel()` method that constructs the minimal ESM model using builders
2. Run ETL transformation → capture UI output + trace (ETL is the reference implementation)
3. Run Zeta transformation → capture UI output + trace
4. Compare outputs using `ModelComparator` with `ComparisonMode.STRICT` + `judo.test.comparison.xmiIds=true` — STRICT checks ALL non-derived, non-transient attributes and ALL references (containment + cross-references); XMI ID comparison is a separate step enabled via system property (checks for missing/extra/mismatched XMI IDs)
5. **Assert outputs are strictly identical** — the test FAILS initially (RED phase), proving the difference exists at attribute/reference/XMI ID level
6. Optionally compare traces using `DualTraceComparator` for deeper diagnostic insight

**TDD workflow per problem group:**
- **RED**: Write the DUAL test asserting ETL == Zeta → test fails, confirming the problem is reproduced
- **GREEN**: Fix the Zeta (or ETL) transformation code → test passes when outputs match. ETL is the reference — equivalence is the goal. If ETL has side effects (moving elements, setting names on transformed entities), Zeta must reproduce those effects. **Prefer Zeta fixes** — apply them directly if they don't break compatibility. Only fix ETL when its behavior is clearly a bug. ETL runs in **rule-by-rule mode**, so execution order matters — Zeta must match this ordering.
- **REFACTOR**: Clean up the fix, run all other DUAL tests + `Esm2UiCorrectnessTest` to verify no regressions

Tests are tagged with `@Tag` for selective execution. Tests that are not yet fixed remain in RED state (expected to fail) and are annotated with `@Disabled("Known difference: DIFF-001 — awaiting fix")` to keep CI green while documenting the problem.

**Rationale:** TDD ensures no fix is applied without a failing test that proves the problem exists and verifies the fix. Building the model first forces understanding of the minimal trigger conditions. The DUAL test IS the acceptance criterion — when it passes, the problem is fixed.

### D6: Model consolidation for overlapping problem groups

**Decision:** Problem groups that require the same ESM structure share a model builder. For example:
- DIFF-002 and CAT-4 both need an OperationForm with Table → same model, different assertions
- BODY-2 and BODY-3 both need entities with forms/columns → extend one base model

**Rationale:** Avoids duplicating model setup code. Shared models are extracted into a `TestModelBuilders` utility class with methods like `buildOperationFormTableModel()`, `buildTabularReferenceFieldModel()`, etc.

### D7: Sequential vs parallel comparison as a dedicated test

**Decision:** Create `Esm2UiConcurrencyTest` that runs Zeta twice (sequential + parallel) on the same model and compares outputs.

**Rationale:** Isolates concurrency effects from ETL/Zeta logic differences. If sequential and parallel Zeta produce different results, the problem is concurrency, not transformation logic.

## Risks / Trade-offs

- **[Risk] ETL trace extraction may not capture lazy rule invocations** → Mitigation: Verify with a simple test; if incomplete, document the gap and rely on structural comparison for lazy rules.
- **[Risk] Null-return tracing adds overhead to transformation** → Mitigation: Only enable in test mode via system property toggle. Production code unchanged.
- **[Risk] Minimal test model may not trigger the exact same code path as the real model** → Mitigation: Start with the simplest model that triggers the rule chain. If the difference doesn't reproduce, incrementally add complexity (more relations, deeper hierarchy) until it does. Document the minimal trigger conditions.
- **[Trade-off] Tests document current broken state rather than asserting correctness** → Acceptable: This is intentional. Tests flip from "expect diff" to "expect match" as fixes land.
