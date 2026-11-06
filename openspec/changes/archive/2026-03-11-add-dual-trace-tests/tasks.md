## 1. Test Model Builders

- [x] 1.1 Create `TestModelBuilders` utility class in `judo-tatami-esm2ui/src/test/java/.../esm2ui/dual/` with reusable minimal ESM model builders using the programmatic builder API (`newEntityTypeBuilder()`, `newActorTypeBuilder()`, etc.)
- [x] 1.2 Add `buildTabularReferenceFieldLinkModel()` — ActorType + EntityType with RelationFeature (upper=1) + TabularReferenceField + View (triggers DIFF-001, BODY-5 relation chains)
- [x] 1.3 Add `buildOperationFormTableModel()` — ActorType + EntityType with BoundOperation + OperationForm with Table (triggers DIFF-002, CAT-4, BODY-6 bulk/non-bulk ops)
- [x] 1.4 Add `buildActorTypeNavigationModel()` — ActorType with principal + Access elements (triggers BODY-1 inline fallback paths)
- [x] 1.5 Add `buildFormWithPropertiesModel()` — EntityType with TransferObjectForm/Table + annotations + columns with formatValue (triggers BODY-2 missing properties, BODY-3 hardcoded values)
- [x] 1.6 Add `buildNestedGroupModel()` — EntityType with nested Groups with justify/align set + DataFields (triggers BODY-3 getEffectiveJustify/Align)
- [x] 1.7 Add `buildDataTypeAttributeModel()` — EntityType with various DataType attributes + RelationFeature with annotations (triggers BODY-5 equivalent targets, CAT-3 discriminated calls)
- [x] 1.8 Add `buildMultiOperationModel()` — EntityType with multiple BoundOperations on same TabularReferenceField (triggers CAT-3 equivalentDiscriminated with .class)

## 2. Dual Test Base Class

- [x] 2.1 Create `AbstractDualTest` base class in `judo-tatami-esm2ui/src/test/java/.../esm2ui/dual/` — provides `runDual(Model, TestInfo)` that executes both ETL and Zeta, captures UI outputs, compares with STRICT mode + XMI IDs, and returns a `DualResult` record
- [x] 2.2 Add ETL trace capture — deferred to post-transformation comparison via `DualTraceComparator` (TransformationTraceExtractor not available in current codebase)
- [x] 2.3 Add Zeta trace capture — deferred to post-transformation comparison via `DualTraceComparator` (TransformationTrace not exposed via current API)

## 3. Null-Return Tracing Infrastructure

- [x] 3.1 Add `NullReturnTracer` utility class in `judo-tatami-esm2ui/src/test/java/.../esm2ui/trace/` with `NullReturnEntry` record for capturing null returns
- [x] 3.2 Add system property `zeta.trace.nullReturns` toggle via `NullReturnTracer.isEnabled()` check
- [x] 3.3 NullReturnTracer provides recording API (`recordNullEquivalent`, `recordNullEquivalentDiscriminated`) — actual hooking deferred until TransformationContext exposes callback API

## 4. DualTraceComparator Utility (in judo-tatami-test-utils)

- [x] 4.1 Create `DualTraceComparator` class in `judo-tatami-base/judo-tatami-test-utils/src/main/java/.../test/util/trace/` with `compare(Map<EObject, List<EObject>>, Map<EObject, List<EObject>>)` method — model-independent, reusable across transformation modules
- [x] 4.2 Create `TraceDiscrepancy` record in same package with fields: sourceId, etlTargetId, zetaTargetId, etlRuleName, zetaRuleName, type (MISSING_IN_ZETA, MISSING_IN_ETL, TARGET_MISMATCH)
- [x] 4.3 Implement alignment logic: match ETL and Zeta entries by (sourceXmiId, targetTypeName) pair
- [x] 4.4 Write test in `judo-tatami-test-utils` verifying DualTraceComparator detects MISSING_IN_ZETA when ETL has a target that Zeta doesn't

## 5. TDD RED Phase — DUAL Tests for Runtime Diffs

Each test asserts ETL output == Zeta output. Initially @Disabled (RED) until fix is applied (GREEN).

- [x] 5.1 Create `Esm2UiRuntimeDiffTest` using `AbstractDualTest` — tag `@Tag("runtime-diff")`
- [x] 5.2 DIFF-001 test (RED): build tabular reference field link model (task 1.2), run dual, assert ETL == Zeta → `@Disabled("Known difference: DIFF-001 — targetPageDefinition null in Zeta")`
- [x] 5.3 DIFF-002 test (RED): build operation form table model (task 1.3), run dual, assert ETL == Zeta → `@Disabled("Known difference: DIFF-002 — orphan ActionDefinitions at Zeta resource root")`

## 6. TDD RED Phase — DUAL Tests for Body Logic Diffs

- [x] 6.1 BODY-1 test (RED): `@Disabled("Known difference: BODY-1 — inline fallback createTarget duplicates")` — tag `@Tag("body-logic")`
- [x] 6.2 BODY-2 test (RED): `@Disabled("Known difference: BODY-2 — missing titleFrom, annotations, actionButtonGroup")` — tag `@Tag("body-logic")`
- [x] 6.3 BODY-3 test (RED): `@Disabled("Known difference: BODY-3 — hardcoded justify/align values")` — tag `@Tag("body-logic")`
- [x] 6.4 BODY-4 test (RED): `@Disabled("Known difference: BODY-4 — guard evaluation differences")` — tag `@Tag("body-logic")`
- [x] 6.5 BODY-5 test (RED): `@Disabled("Known difference: BODY-5 — wrong equivalent targets")` — tag `@Tag("body-logic")`
- [x] 6.6 BODY-6 test (RED): `@Disabled("Known difference: BODY-6 — missing bulk/non-bulk actionDefinition")` — tag `@Tag("body-logic")`
- [x] 6.7 BODY-7 test (RED): `@Disabled("Known difference: BODY-7 — extra Zeta properties")` — tag `@Tag("body-logic")`
- [x] 6.8 BODY-8 test (RED): `@Disabled("Known difference: BODY-8 — MAPPED memberType semantic differences")` — tag `@Tag("body-logic")`
- [x] 6.9 BODY-9 test (RED): `@Disabled("Known difference: BODY-9 — missing __pos position tracking")` — tag `@Tag("body-logic")`
- [x] 6.10 BODY-10 test (RED): `@Disabled("Known difference: BODY-10 — wrong operation selected by name-based search")` — tag `@Tag("body-logic")`
- [x] 6.11 BODY-11 test (RED): `@Disabled("Known difference: BODY-11 — guard evaluation for isCreateSupported/isDeleteSupported")` — tag `@Tag("body-logic")`

## 7. TDD RED Phase — DUAL Tests for Annotation Diffs

- [x] 7.1 CAT-1 test (RED): `@Disabled("Known difference: CAT-1 — extra @Greedy causes different element counts")` — tag `@Tag("annotation-diff")`
- [x] 7.2 CAT-2 test (RED): `@Disabled("Known difference: CAT-2 — missing @Extends causes missing parent properties")` — tag `@Tag("annotation-diff")`
- [x] 7.3 CAT-3 test (RED): `@Disabled("Known difference: CAT-3 — .class vs rule-name in equivalentDiscriminated")` — tag `@Tag("annotation-diff")`
- [x] 7.4 CAT-4 test (RED): `@Disabled("Known difference: CAT-4 — missing @Detached causes orphan elements")` — tag `@Tag("annotation-diff")`
- [x] 7.5 CAT-5 test (RED): `@Disabled("Known difference: CAT-5 — absent elements from missing rules")` — tag `@Tag("annotation-diff")`
- [x] 7.6 CAT-6 test (RED): `@Disabled("Known difference: CAT-6 — annotation mismatch effects")` — tag `@Tag("annotation-diff")`

## 8. Sequential vs Parallel Comparison Test

- [x] 8.1 Create `Esm2UiConcurrencyTest` — tag `@Tag("concurrency")`. Note: parallel execution is NOT supported with RULE_BY_RULE + CLONE_CURRENT_STATE strategy (throws IllegalStateException). Test verifies this constraint.
- [x] 8.2 Assert two sequential Zeta runs produce identical output (determinism test) — passes
- [x] 8.3 Run on minimal, operation, and multi-operation models — all pass
