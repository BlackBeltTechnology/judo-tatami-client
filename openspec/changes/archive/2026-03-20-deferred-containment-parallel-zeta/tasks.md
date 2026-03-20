## 1. ContainmentOp sealed interface (judo-zeta)

- [x] 1.1 Create `ContainmentOp.java` in `transformation-core/.../deferred/` with sealed interface: `AddToList(parent, featureName, child, sequence)` and `SetReference(parent, featureName, child, sequence)` records, each with `apply()` method that performs the real EMF mutation
- [x] 1.2 Add `ConcurrentLinkedQueue<ContainmentOp> pendingContainmentOps` and `commitContainmentOps()` method to `TransformationContext` — drain, sort by sequence, replay

## 2. ContainmentDeferringProxy (judo-zeta)

- [x] 2.1 Create `ContainmentDeferringProxy.java` in `transformation-core/.../deferred/` — JDK dynamic proxy that intercepts `setXxx()` for containment EReferences (queue `SetReference`) and passes through attributes/non-containment refs immediately
- [x] 2.2 Implement `DeferredContainmentEList` wrapper returned by `getXxxList()` for containment features — queues `add()`, `addAll()` as `AddToList` ops, delegates iteration to the real list
- [x] 2.3 Implement read-after-write for single-valued containment: `pendingValues` map returns the pending child for getters before commit
- [x] 2.4 Add `enableDeferredContainment()` / `disableDeferredContainment()` to `TransformationContext` and wrap `createTarget()` output with `ContainmentDeferringProxy` when enabled

## 3. Executor integration (judo-zeta)

- [x] 3.1 Modify `transformRuleByRuleParallel()` in `TransformationExecutor`: enable deferred containment (not deferred writes), call `commitContainmentOps()` at rule barrier after parallel phase completes
- [x] 3.2 Ensure `commitContainmentOps()` runs before `commitStagedElements()` so containment is wired before resource commit

## 4. Enable parallel (judo-tatami-client)

- [x] 4.1 Change `Esm2UiZetaTransformation.java` to use `parallel(true)` (the `parallel` parameter already flows from caller)
- [x] 4.2 Update `Esm2UiCorrectnessTest.java` to pass `parallel(true)` for ZETA mode

## 5. Verification

- [x] 5.1 Run `Esm2UiCorrectnessTest` — all 9 models must report EQUIVALENT with zero orphans (9/9 PASS, 0 orphans, Tests run: 10, Failures: 0, Errors: 0)
- [x] 5.2 Compare parallel ZETA element counts to sequential ZETA baseline (must match exactly — ModelComparator confirms equivalence)
- [x] 5.3 Measure performance: rackinspect 10.28x speedup (14,830ms ETL → 1,443ms parallel ZETA); total across 9 models 10.28x (27,062ms → 2,632ms)
