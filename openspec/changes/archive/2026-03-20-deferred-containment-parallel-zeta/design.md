## Context

ZETA transformations execute EMF model-to-model rules via `TransformationExecutor` in the judo-zeta framework. The `RULE_BY_RULE` execution strategy processes rules sequentially with a barrier between each, but can parallelize the source-element loop within a single rule.

Parallel execution is blocked because EMF containment operations are not thread-safe. Two threads calling `parent.getChildren().add(child)` on the same parent corrupt the internal `EcoreEList` state. There are ~698 containment mutation sites across 61 transformation files.

Prior attempts:
- **DeferredEObject proxy** (existing in framework): defers ALL setter operations. Breaks because cross-thread reads within the same rule see null values (e.g., `OperationType.getName()` returns null when set by another thread's deferred write).
- **Global resourceLock** (just added): protects `Resource.getContents().add()` but not per-element containment lists.
- **No deferred writes + staging only**: 8/9 models pass but rackinspect fails with null entries in containment lists from concurrent `parent.getChildren().add()`.

## Goals / Non-Goals

**Goals:**
- Enable safe parallel execution of ZETA transformation rules without modifying any transformation rule code
- Achieve ~2-4x speedup on large models (rackinspect: ~13s → ~3-4s for ZETA phase)
- Maintain exact ETL/ZETA equivalence for all 9 test models
- Keep deferred containment opt-in — sequential mode unchanged

**Non-Goals:**
- Thread-safe EMF model in general (only protect during transformation)
- Parallelizing post-processing methods (they run after the parallel phase)
- Parallelizing across actor types (already sequential by design)

## Decisions

### Decision 1: ContainmentDeferringProxy intercepts containment mutations transparently

**Choice**: Create a new proxy type that ONLY defers containment operations (list adds, single-valued containment setters), while letting attributes and non-containment references pass through immediately to the delegate.

**Alternatives considered**:
- *Modify existing DeferredEObject*: rejected — DeferredEObject defers ALL setters, causing cross-thread read failures. Splitting its behavior is invasive.
- *Explicit `ctx.addToParent()` API*: rejected for Phase 1 — requires changing 698 call sites in transformation rules. Good for Phase 2 migration.
- *Synchronized EList wrapper*: rejected — EMF containment is bidirectional (`parent.children.add(child)` internally calls `child.eBasicSetContainer(parent)`), causing deadlock risk with per-list locks.

**How it works**:
1. `createTargetInPackage()` wraps the new EMF instance with `ContainmentDeferringProxy`
2. The proxy intercepts `setXxx()` calls: if the feature is a **containment reference**, queue a `ContainmentOp`; otherwise delegate immediately
3. The proxy intercepts `getXxxList()` calls: if the feature is a **containment reference**, return a `DeferredContainmentEList` wrapper that queues `add()`/`addAll()` operations; otherwise return the real list
4. Getters for single-valued containment return the pending value (read-after-write consistency)
5. All other methods (attributes, non-containment refs, `eContainer()`, `eResource()`) pass through directly

### Decision 2: ConcurrentLinkedQueue for containment ops with sequence ordering

**Choice**: Use a single `ConcurrentLinkedQueue<ContainmentOp>` with `AtomicLong` sequence numbers. Drain and sort at each rule barrier.

**Rationale**: Lock-free queue — no contention between threads during the parallel phase. Sorting by sequence at commit ensures deterministic ordering regardless of thread scheduling.

### Decision 3: Commit at rule barrier only (not between threads)

**Choice**: Containment ops are committed once per rule, after all chunks complete — at the same barrier point where `commitDeferredOperationsIncremental()` previously ran.

**Rationale**: Rules are designed with the assumption that containment from **previous** rules is visible. Within a single rule, different source elements produce independent subtrees. A rule-level commit is sufficient.

**Risk**: If a rule reads containment state set by the **same** rule for a **different** source element (within the parallel phase), it won't see it. Mitigated by the fact that RULE_BY_RULE processes one rule at a time and rules consume results from prior rules, not their own concurrent outputs.

### Decision 4: Distinguish containment vs non-containment at the EStructuralFeature level

**Choice**: Use `feature.isContainment()` (for EReferences) to decide whether to defer. `EAttribute` setters always pass through.

```
feature instanceof EReference && ((EReference) feature).isContainment()
  → DEFER (queue ContainmentOp)
else
  → IMMEDIATE (delegate to real EMF object)
```

## Risks / Trade-offs

- **[Risk] Same-rule containment read**: A rule that reads `parent.getChildren()` for a child added by the same rule in another thread won't see it → **Mitigation**: This pattern is rare — rules typically read from source model or equivalence cache, not target containment. Add debug assertion to detect this pattern during testing.

- **[Risk] eContainer() returns null during parallel phase**: Since containment is deferred, `child.eContainer()` returns null until commit → **Mitigation**: Transformation rules only check `eContainer()` on source ESM elements, not target UI elements. Document as known limitation.

- **[Risk] EcoreUtil.copy() during CLONE_CURRENT_STATE**: Clone reads the delegate directly, missing deferred containment → **Mitigation**: Cloning happens for discriminated equivalents which clone the element's own state (attributes + non-containment refs). Containment children are wired by the rules that create them, not by the clone source.

- **[Trade-off] Proxy overhead**: Every `createTarget()` wraps with proxy. JDK dynamic proxy adds ~50ns per method call → **Acceptable**: Transformation creates ~23k elements with ~10 calls each = ~12ms total proxy overhead vs ~9s transformation time.
