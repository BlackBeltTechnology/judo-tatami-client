# ZETA Parallel Execution Issues Report

**Status:** ❌ BLOCKED - Requires Zeta framework changes

## Executive Summary

Parallel execution in ZETA provides a **4.13x speedup** (2,239ms vs 9,236ms) but has critical race conditions that cause model corruption and runtime errors.

**Root Cause:** EMF containment operations are NOT thread-safe. This is a Zeta framework limitation that cannot be fixed in judo-tatami-client.

**Resolution:** Blocked pending Zeta framework implementation of:
- Phase 1.2: Synchronize EMF containment operations
- Phase 2: Thread-Isolated Architecture

**Workaround:** Parallel mode disabled (`parallel=false`) until fix is available.

## Performance Results

| Mode | Time | Elements | Status |
|------|------|----------|--------|
| Sequential | 9,236 ms | 23,335 | ✅ Valid |
| Parallel | 2,239 ms | ~20,500-21,200 | ❌ Invalid (missing ~2,500 elements) |

**Speedup Potential: 4.13x faster** (when fixed)

## Issues Found

### Issue 1: NullPointerException in EMF Model Iteration

**Error:**
```
java.lang.NullPointerException: Cannot invoke "org.eclipse.emf.ecore.InternalEObject.eDirectResource()" because "this.preparedResult" is null
    at hu.blackbelt.judo.zeta.transformation.core.TransformationExecutor.transform(TransformationExecutor.java:500)
```

**Root Cause:** EMF's internal model traversal is not thread-safe. When multiple threads access the same model elements concurrently, internal state becomes corrupted.

**Location:** `judo-zeta/transformation-core/src/main/java/hu/blackbelt/judo/zeta/transformation/core/TransformationExecutor.java:500`
- Calls `transformWithStaging()` at line 540
- Which calls `transformParallel()` at line 575

**Current Parallel Implementation (TransformationExecutor.java:575-593):**
```java
private void transformParallel(Collection<? extends EObject> sourceElements) {
    List<EObject> elementList = new ArrayList<>(sourceElements);
    int numProcessors = Runtime.getRuntime().availableProcessors();
    int effectiveChunkSize = Math.max(chunkSize, (elementList.size() + numProcessors - 1) / numProcessors);
    List<List<EObject>> chunks = partitionList(elementList, effectiveChunkSize);

    ExecutorService exec = getOrCreateExecutor();
    List<CompletableFuture<Void>> futures = chunks.stream()
            .map(chunk -> CompletableFuture.runAsync(() -> transformChunk(chunk), exec))
            .collect(Collectors.toList());

    CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
}
```

**Fix Required:**
- The parallel processing of chunks causes concurrent access to shared model state
- Each chunk's processing accesses the same resolution cache and creates elements that reference each other
- Need to ensure thread-safe access to all shared state

### Issue 2: Element Count Mismatch (PRIMARY CAUSE IDENTIFIED)

**Observation:** Parallel mode produces 12 extra elements (23,347 vs 23,335).

**Root Cause:** **`equivalentDiscriminated()` method in TransformationContext.java has NO LOCKING!**

The `equivalent()` method properly uses double-checked locking (lines 1174-1225):
```java
// equivalent() - CORRECT LOCKING
ReentrantLock lock = ruleLocks.computeIfAbsent(key, k -> new ReentrantLock());
lock.lock();
try {
    // Double-check after acquiring lock
    EObject existingAfterLock = executingLazyRules.get(key);
    if (existingAfterLock != null) {
        return (T) existingAfterLock;
    }
    // ... execute rule ...
} finally {
    lock.unlock();
}
```

However, `equivalentDiscriminated()` (lines 1255-1400+) has **NO locking** around its rule execution:
```java
// equivalentDiscriminated() - MISSING LOCKING
T cached = resolutionCache.getEquivalentDiscriminated(source, targetType, ruleName, discriminator);
if (cached != null) {
    return cached;  // Cache hit - ok
}
// NO LOCK HERE!
EObject result = rule.execute(source, this);  // RACE CONDITION!
resolutionCache.addMapping(source, ruleName, result, rule.isPrimary());  // DUPLICATE!
```

**Race Condition Scenario:**
1. Thread A calls `equivalentDiscriminated()`, cache miss
2. Thread B calls `equivalentDiscriminated()`, cache miss
3. Thread A executes rule, creates element, adds to cache
4. Thread B executes rule, creates DUPLICATE element, adds to cache
5. Result: 2 elements instead of 1

**Location:** `TransformationContext.java:1255-1400` - `equivalentDiscriminated()` method

**Affected Rules (Most Commonly Duplicated):**

| Rule Name | Target Type | Affected Files |
|-----------|-------------|----------------|
| `OperationFormTableRowCallAction` | Action | TabularReferenceFieldActionUtils, RelationFeatureTableTransformations, AccessTableTransformations |
| `OperationFormTableBulkCallAction` | Action | TabularReferenceFieldActionUtils, RelationFeatureTableTransformations, AccessTableTransformations |
| `OperationFormTableTableCallAction` | Action | TabularReferenceFieldActionUtils, RelationFeatureTableTransformations, AccessTableTransformations |
| `OperationFormCallAction` | Action | RelationFeatureViewTransformations, NavigationTransformations |
| `OperationFormConfirmation` | Confirmation | OperationFormTransformations, OperationFormCallOperationSelectorTransformations |
| `TableColumn` | Column | TabularReferenceFieldTableTransformations, TabularReferenceFieldLinkTransformations |
| `TableColumnFilter` | Filter | TabularReferenceFieldTableTransformations |
| `TabularFilter` | Filter | TabularReferenceFieldTableTransformations |
| `EnumerationMemberOption` | Option | DataFieldTransformations |
| `CloneAttributeType` | AttributeType | Esm2UiZetaTransformation, ClassTransformations |
| `CloneRelationType` | RelationType | Esm2UiZetaTransformation |
| `OperationFormMappedInputCallSelectorOpenPageActionDefinition` | ActionDefinition | Multiple transformation files |
| `OperationFormOpenPageUnmappedInputActionDefinition` | ActionDefinition | Multiple transformation files |
| `OperationFormTableNonBulkCallActionDefinition` | ActionDefinition | Multiple transformation files |

**Files with Most equivalentDiscriminated() Calls (High Risk):**
1. `TabularReferenceFieldActionUtils.java` - 18 calls
2. `OperationFormCallOperationSelectorTransformations.java` - 12 calls
3. `AccessTableTransformations.java` - 12 calls
4. `OperationFormTransformations.java` - 11 calls
5. `AccessViewTransformations.java` - 11 calls
6. `RelationFeatureViewTransformations.java` - 10 calls
7. `RelationFeatureTableTransformations.java` - 9 calls

**Fix Required:**
Add the same locking pattern used in `equivalent()` to `equivalentDiscriminated()`:
```java
public <T extends EObject> T equivalentDiscriminated(...) {
    // Check cache first
    T cached = resolutionCache.getEquivalentDiscriminated(source, targetType, ruleName, discriminator);
    if (cached != null) {
        return cached;
    }

    // Create cache key for discriminated lookup
    DiscriminatedCacheKey key = new DiscriminatedCacheKey(source, ruleName, discriminator);

    // Acquire lock for atomic check-and-execute
    ReentrantLock lock = discriminatedLocks.computeIfAbsent(key, k -> new ReentrantLock());
    lock.lock();
    try {
        // Double-check after acquiring lock
        cached = resolutionCache.getEquivalentDiscriminated(source, targetType, ruleName, discriminator);
        if (cached != null) {
            return cached;
        }

        // Execute rule under lock
        EObject result = rule.execute(source, this);
        // ... rest of method
    } finally {
        lock.unlock();
    }
}
```

### Issue 3: Null Container References

**Error during validation:**
```
Program execute: Called feature 'container' on undefined object
    at validations/action.evl (9, 25)
```

**Root Cause:** Elements created in parallel execution have null `container` references. This indicates that the containment relationship is being established in a non-thread-safe manner.

**Likely Causes:**
1. Race condition when adding elements to containment lists (e.g., `page.getActions().add(action)`)
2. EMF's list operations are not thread-safe by default
3. The staged element commit may be reordering elements incorrectly

**Fix Required:**
- Synchronize all containment list modifications
- Consider using `ECollections.synchronizedEList()` or similar
- Ensure staged elements are committed in the correct order

### Issue 4: Non-Thread-Safe Context Attribute Maps (FIXED - NOT ROOT CAUSE)

**Status:** Fixed with ConcurrentHashMap and double-checked locking, but **did not resolve the issue**.

The context attribute maps were fixed with:
1. ConcurrentHashMap instead of HashMap
2. Double-checked locking for initialization

```java
// Fixed pattern:
java.util.concurrent.ConcurrentMap<Object, PageContainer> formContainerMap =
    (java.util.concurrent.ConcurrentMap<Object, PageContainer>) ctx.getAttribute("formContainerMap");
if (formContainerMap == null) {
    synchronized (ctx) {
        formContainerMap = (java.util.concurrent.ConcurrentMap<Object, PageContainer>) ctx.getAttribute("formContainerMap");
        if (formContainerMap == null) {
            formContainerMap = new java.util.concurrent.ConcurrentHashMap<>();
            ctx.setAttribute("formContainerMap", formContainerMap);
        }
    }
}
formContainerMap.put(source, target);
```

**Files Fixed:**
- TransferObjectFormTransformations.java - lines 119-132, 384-397
- TransferObjectViewTransformations.java - lines 111-124
- AccessFormTransformations.java - lines 108-121

**Result:** Issue persists with same symptoms (874 extra Icons, ~381 missing elements).

### Issue 5: EMF Containment Race Condition (TRUE ROOT CAUSE)

**After applying all fixes, remaining issues:**
- 874 extra Icon elements with null containers
- ~381 missing elements (Actions, PageDefinitions, etc.)

**TRUE Root Cause: EMF containment operations are NOT thread-safe**

The Zeta transformation enables `autoAddRootElements=true` in `Esm2UiZetaTransformation.java:272`:
```java
ctx.setAutoAddRootElements(true);
```

This causes EVERY element created via `createTarget()` to be staged as a root element with `isRootElement=true`:
```java
// TransformationContext.java:951-953
if (stagingEnabled.get()) {
    long sequence = creationSequence.getAndIncrement();
    elementOrder.put(unwrapped, sequence);
    stagedElements.offer(new StagedElement(unwrapped, true, sequence));  // isRootElement=true
}
```

During commit, only orphan elements (no container) are added to the resource:
```java
// TransformationContext.java:2003-2005
if (element.isRootElement && obj.eContainer() == null) {
    targetResource.getContents().add(obj);
}
```

**The Race Condition Flow:**

1. **Thread A**: Creates Icon via `ctx.createTarget(Icon.class)` → staged as `isRootElement=true`
2. **Thread A**: Sets containment: `parent.setIcon(icon)` → should establish `icon.eContainer() = parent`
3. **Thread B**: Concurrently modifies `parent` or related containment structures
4. **EMF internal state corruption**: The containment assignment is lost
5. **During commit**: `icon.eContainer() == null` → Icon added to resource as orphan

**This is documented in Zeta's parallel-execution.md:**
> | Direct Resource modification | ❌ No | Avoid in parallel rules |

**And in the Zeta proposal fix-parallel-execution-race-conditions:**
```
Race: Concurrent add/remove ops on containment lists (EObject.eContents)
```

**Technical Details:**

EMF containment operations involve bidirectional references:
- `parent.setIcon(icon)` internally sets:
  1. `parent.icon = icon`
  2. `icon.eContainer = parent`
  3. Updates parent's `eContents` list
  4. Potentially removes icon from previous container

These operations are NOT atomic and NOT thread-safe. When multiple threads concurrently:
- Create elements
- Assign containment relationships
- Modify the same parent elements

The internal EMF state can become inconsistent, causing containment assignments to be lost.

**Zeta Framework Fix Required (NOT in judo-tatami-client):**

The Zeta framework needs to implement one of:

1. **Phase 1.2** (from proposal): Synchronize all EMF Resource and containment operations
   - Wrap all `Resource.getContents().add()` with synchronized blocks
   - Wrap all containment setter calls

2. **Phase 2** (from proposal): Thread-Isolated Architecture
   - Each worker thread has isolated local state
   - No containment operations during parallel phase
   - All containment established during single-threaded merge phase

**Current Status in Zeta (from tasks.md):**
```
- [ ] **1.2 Synchronize EMF Resource operations**
- [x] **1.3.2 Add locking to equivalentDiscriminated()** ← Only this is done
- [ ] **Phase 2: Thread-Isolated Architecture** ← Deferred
```

**Workaround for judo-tatami-client:**

Until Zeta implements Phase 1.2 or Phase 2, disable parallel mode:

```java
// Esm2UiZetaTransformation.java:293
TransformationExecutor executor = TransformationExecutor.builder()
        .registry(registry)
        .context(ctx)
        .parallel(false)  // Disable parallel until Zeta fixes containment race
        .build();
```

## Detailed Analysis

### Thread Safety Issues in TransformationContext

1. **Cache Operations (`resolutionCache`):**
   - Current: Uses `ConcurrentHashMap` internally
   - Issue: The check-then-act pattern (check cache, miss, create, add to cache) is not atomic
   - Fix: Use `computeIfAbsent` pattern throughout

2. **Rule Execution:**
   - Current: Uses per-element locks (`ruleLocks`)
   - Issue: Locks are too fine-grained - different rules for the same source can execute concurrently
   - Fix: Consider rule-level or source-element-level locks that cover all rules

3. **Element Creation (`createTargetInPackage`):**
   - Current: Not synchronized
   - Issue: Multiple threads can create elements simultaneously
   - Fix: Add synchronization or use atomic creation patterns

4. **Staged Elements Queue (`stagedElements`):**
   - Current: Uses `ConcurrentLinkedQueue`
   - Issue: The ordering guarantee may not be sufficient when elements have interdependencies
   - Fix: Ensure proper ordering or use topological sort before commit

### Recommendations

#### Short-term Fixes (Enable Parallel with Limitations)

1. **Isolate Thread-Local State:**
   ```java
   // Ensure each worker thread has its own context state
   private void transformChunk(List<EObject> chunk) {
       for (EObject source : chunk) {
           try {
               context.setCurrentSource(source);  // Thread-local
               executeEagerRulesFor(source);
           } finally {
               context.clearCurrentSource();
           }
       }
   }
   ```

2. **Atomic Cache Operations:**
   ```java
   // Instead of:
   T cached = cache.get(source);
   if (cached == null) {
       cached = createNew(source);
       cache.put(source, cached);
   }

   // Use:
   T cached = cache.computeIfAbsent(source, s -> createNew(s));
   ```

3. **Synchronize Containment Operations:**
   ```java
   // Wrap containment list modifications
   synchronized (parent) {
       parent.getChildren().add(child);
   }
   ```

#### Long-term Fixes (Full Parallel Safety)

1. **Use Fork/Join with Element Partitioning:**
   - Partition source elements by type or container
   - Process partitions in parallel with no shared state
   - Merge results at the end

2. **Implement Transactional EMF:**
   - Use EMF Transaction framework for thread-safe model modifications
   - Or implement a custom transactional layer

3. **Redesign Resolution Cache:**
   - Use a lock-striped concurrent map
   - Implement a two-phase commit for cache updates

## Test Commands

```bash
# Run parallel benchmark test
mvn test -pl judo-tatami-esm2ui \
    -Dtest=RackInspectBenchmarkTest#benchmarkParallelVsSequentialZeta \
    -DfailIfNoTests=false

# Run sequential-only benchmark (stable)
mvn test -pl judo-tatami-esm2ui \
    -Dtest=RackInspectBenchmarkTest#benchmarkZetaSequentialStrictValidation \
    -DfailIfNoTests=false
```

## Conclusion

Parallel execution offers significant performance gains (4.33x speedup) but requires fixes in **judo-zeta framework**:

### In judo-zeta:

| Fix | Status | Impact |
|-----|--------|--------|
| equivalentDiscriminated() locking | ✅ DONE | Prevents NPE and duplicate elements from cache race |
| Context attribute maps (ConcurrentHashMap) | ✅ DONE | Prevents map corruption (was NOT root cause) |
| **EMF containment synchronization** | ❌ NOT DONE | **TRUE ROOT CAUSE of 874 orphan Icons** |
| Thread-Isolated Architecture | ❌ DEFERRED | Long-term solution |

### Root Cause Summary

The 874 extra Icons with null containers and ~381 missing elements are caused by **EMF containment race conditions**, NOT by the context attribute maps.

When `autoAddRootElements=true` (set in `Esm2UiZetaTransformation.java:272`), every element is staged as a potential root element. During parallel execution, EMF's non-thread-safe containment operations (`parent.setIcon(icon)`) can lose the containment assignment due to concurrent modifications. These orphaned Icons are then added to the resource during commit.

### Workaround Options Tested

| Option | Result | Details |
|--------|--------|---------|
| **Disable parallel** | ✅ Works | Only viable option until Zeta fixes |
| `autoAddRootElements=false` | ❌ Major regression | Only 110 elements instead of 23,335 - transformation relies on auto-add |
| `enableDeferredWrites()` | ❌ Breaks transformation | Defers setters → `getName()` returns null during rule execution |

**Only viable workaround: Disable parallel mode**
```java
// In Esm2UiZetaTransformation.java
TransformationExecutor executor = TransformationExecutor.builder()
        .parallel(false)  // Sequential mode is thread-safe
        .build();
```

### Why Other Options Don't Work

**`autoAddRootElements=false`:**
- The transformation has NO explicit `addToResource()` calls
- ALL elements rely on `autoAddRootElements=true` to be staged
- Result: Only 110 elements (those contained by explicitly-added roots)

**`enableDeferredWrites()`:**
- Defers ALL EMF setter operations until commit phase
- Transformation logic reads from target model during execution (e.g., `relationType.getName()`)
- With deferred writes, these reads return null
- Error: `NullPointerException: Cannot invoke "String.equals(Object)" because the return value of "RelationType.getName()" is null`

## Files Modified (for thread-safety improvements that were NOT sufficient)

### judo-tatami-client (Applied but insufficient):
- `TransferObjectFormTransformations.java` - ConcurrentHashMap + double-checked locking
- `TransferObjectViewTransformations.java` - ConcurrentHashMap + double-checked locking
- `AccessFormTransformations.java` - ConcurrentHashMap + double-checked locking

### judo-zeta (Required - NOT yet implemented):
- `TransformationContext.java` - Need to synchronize containment operations
- OR implement Thread-Isolated Architecture per `fix-parallel-execution-race-conditions` proposal

## Test Results

| Test | Sequential | Parallel | Difference |
|------|------------|----------|------------|
| Element count | 23,335 | 23,285 | -50 net (874 extra Icons, ~400+ missing) |
| Status | ✅ Valid | ❌ Invalid | EMF containment race |

## Next Steps

1. **Immediate**: Use sequential mode (`parallel(false)`) in production
2. **Short-term**: Zeta team to implement Phase 1.2 (containment synchronization)
3. **Long-term**: Zeta team to implement Phase 2 (thread-isolated architecture)
