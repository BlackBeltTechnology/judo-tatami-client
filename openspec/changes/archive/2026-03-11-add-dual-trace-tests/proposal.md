## Why

The ESM2UI transformation has both ETL and Zeta implementations that must produce identical output. The existing `Esm2UiCorrectnessTest` detects 1 structural diff and 14 orphan warnings on the rackinspect model, but provides insufficient traceability to diagnose root causes. We follow a **TDD approach**: first reproduce each problem in isolation using purpose-built minimal ESM test models with DUAL mode (ETL + Zeta), then use these failing tests to drive targeted fixes. No fix is applied without a failing test that proves the problem exists and verifies the fix works.

## What Changes

- **TDD cycle per problem group:**
  1. **RED** — Build a minimal ESM test model using the builder API, create a DUAL test that runs both ETL and Zeta, assert they produce identical output → test FAILS (proving the difference exists)
  2. **GREEN** — Fix the Zeta (or ETL) transformation code until the DUAL test passes (ETL and Zeta outputs match). ETL output is the reference — equivalence is what matters. If ETL has side effects (moving elements, setting names), the Zeta code must reproduce those side effects, not the other way around. **Zeta fixes are preferred** — apply them directly if they don't break compatibility. Only fix ETL when its behavior is clearly a bug. Note: ETL runs in **rule-by-rule mode**, which affects execution order and element creation sequence — Zeta must match this ordering.
  3. **REFACTOR** — Clean up the fix, verify no regressions on other tests
- **Build minimal ESM test models per problem group** using the existing programmatic builder API (`NamespaceBuilders`, `StructureBuilders`, `UiBuilders`, etc.) — each model contains only the elements needed to trigger a specific ETL/Zeta difference pattern
- **Create DUAL tests** that run both ETL and Zeta on each purpose-built model and use **STRICT comparison** (`ComparisonMode.STRICT`) with **XMI ID comparison enabled** (`judo.test.comparison.xmiIds=true`) — all attributes, all references (containment and cross-references), and all XMI IDs must match exactly. Tests initially FAIL, documenting every difference down to individual property values
- Add `equivalent()` / `equivalentDiscriminated()` null-return tracing to Zeta's `TransformationContext` for diagnosing why lookups fail
- Enable ETL trace export in `Esm2Ui.java` so ETL rule-to-element mappings can be compared programmatically
- Create `DualTraceComparator` utility in `judo-tatami-test-utils` (model-independent trace comparison infrastructure) that aligns ETL and Zeta traces by source element and rule name
- Enhance `ModelComparator` in `judo-tatami-test-utils` with property-level diff detail and orphan classification
- Add sequential vs parallel Zeta comparison test to detect concurrency-induced side effects

### Problem Group → Test Model Mapping

Each problem group from `docs/ETL_ZETA_DIFFERENCES.md` gets a minimal ESM model designed to trigger exactly that pattern:

| Problem Group | Minimal ESM Model Pattern |
|---|---|
| DIFF-001 (targetPageDefinition null) | ActorType + EntityType with RelationFeature (upper=1) + TabularReferenceField + View — triggers `RelationFeatureView` greedy + `TabularReferenceFieldLinkViewAction` lazy chain |
| DIFF-002 (orphan ActionDefinitions) | ActorType + EntityType with BoundOperation + OperationForm with Table — triggers `OperationFormTableNonBulkCallActionDefinition` lazy rule |
| BODY-1 (inline fallback createTarget) | ActorType with NavigationController + Dashboard — triggers fallback paths in `ActorTypeTransformations` |
| BODY-2 (missing properties) | EntityType with TransferObjectForm/Table + annotations + columns — triggers `titleFrom`, `annotations`, `formatValue` assignments |
| BODY-3 (hardcoded values) | EntityType with nested Groups (justify/align set) + DataField with formatValue — triggers `getEffectiveJustify()` / `getEffectiveAlign()` |
| BODY-5 (wrong equivalent targets) | EntityType with DataType attributes + RelationFeature with annotations — triggers class-based vs rule-name equivalent lookups |
| BODY-6 (missing bulk/non-bulk ops) | EntityType with BoundOperations (bulk + non-bulk) + Table with operation columns — triggers bulk/non-bulk `actionDefinition` paths |
| CAT-3 (equivalentDiscriminated with .class) | EntityType with multiple operations on same TabularReferenceField — triggers discriminated action creation |
| CAT-4 (missing @Detached) | Same as DIFF-002 model — verifies orphan elements at resource root |

Models that share similar trigger patterns are consolidated (e.g., DIFF-002 and CAT-4 use the same model).

## Capabilities

### New Capabilities
- `dual-trace-comparison`: Infrastructure for comparing ETL and Zeta transformation traces side-by-side, including null-return logging, trace export, and alignment utilities
- `category-reproduction-tests`: Focused dual tests that isolate each documented ETL/Zeta difference category for targeted debugging and regression prevention

### Modified Capabilities
_(none — no existing spec-level requirements change)_

## Impact

- **Code (model-independent utilities):** `judo-tatami-base/judo-tatami-test-utils/` — `DualTraceComparator`, `TraceDiscrepancy`, `ModelComparator` enhancements (reusable across all transformation modules)
- **Code (ESM2UI-specific tests):** `judo-tatami-esm2ui/src/test/java` — category reproduction tests, concurrency test, dual test base class
- **Code (trace logging):** `judo-tatami-esm2ui/src/main/java/.../zeta/` — opt-in null-return tracing in Zeta equivalent() calls
- **Dependencies:** May require minor additions to `judo-zeta` `TransformationContext` API for trace hooks (null-return callbacks)
- **No breaking changes** — all additions are test-side or opt-in logging
