## Why

ZETA transformations run sequentially (`parallel(false)`) because EMF containment operations (`parent.getChildren().add(child)`, `button.setIcon(icon)`) are not thread-safe. Prior benchmarks showed parallel mode yields **4.13x speedup** (2,239ms vs 9,236ms on rackinspect) but produces corrupted output due to concurrent containment mutations across ~698 call sites in 61 transformation files. A `resourceLock` has been added to protect `Resource.getContents()` mutations, but per-element containment lists remain unprotected.

## What Changes

- Add a **deferred containment** mechanism to `TransformationContext` in the judo-zeta framework: containment operations (list adds, single-valued containment setters) are queued during parallel execution and replayed single-threaded at the rule barrier
- Introduce `ContainmentDeferringProxy` that intercepts containment mutations on target objects created via `createTarget()`, transparently queueing them — **no transformation rule changes required**
- Modify `TransformationExecutor.transformRuleByRuleParallel()` to enable deferred containment and commit ops at each rule barrier
- Enable `parallel(true)` in `Esm2UiZetaTransformation.java` once deferred containment is in place

## Capabilities

### New Capabilities
- `deferred-containment`: Thread-safe parallel transformation execution via deferred containment operations — containment mutations are queued per-thread during parallel phases and replayed single-threaded at rule barriers, while attributes and non-containment references are applied immediately

### Modified Capabilities

## Impact

- **judo-zeta** (`transformation-core`): `TransformationContext.java`, `TransformationExecutor.java`, new `ContainmentDeferringProxy.java` and `ContainmentOp.java` in the `deferred` package
- **judo-tatami-client** (`judo-tatami-esm2ui`): `Esm2UiZetaTransformation.java` (flip `parallel(false)` to `parallel(true)`), `Esm2UiCorrectnessTest.java` (enable parallel in test)
- **No transformation rule changes**: the proxy intercepts EMF containment mutations transparently
- **Backward compatible**: deferred containment is opt-in via `enableDeferredContainment()`; sequential mode unaffected
