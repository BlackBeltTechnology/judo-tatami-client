# Comprehensive Report: ETL vs ZETA `equivalentDiscriminated` Behavioral Differences

## Executive Summary

ETL's `equivalentDiscriminated` (defined as a custom EOL operation in `id.eol`) has a critical semantic difference from ZETA's implementation in `TransformationContext.java`. **ETL clones from the CURRENT (mutated) state of the original object, while ZETA clones from the PRISTINE (unmodified) original.** This causes ~80 diffs in action name suffixes across the rackinspect model.

A new `EquivalentDiscriminatedStrategy` should be added to ZETA to support both behaviors.

---

## 1. ETL Implementation (Source of Truth)

### Location
`judo-tatami-esm2ui/src/main/epsilon/operations/id.eol`, lines 16-69

### Key Behavior

```
equivalentDiscriminated(transformation, id, discriminator)
```

**Flow:**
1. Compute `targetId = id + "/(discriminator/" + discriminator + ")"`
2. Check `__cacheMap` for `targetId` → return if found
3. Search resource for element with `targetId` → return if found
4. Call `self.equivalent(transformation)` to get/create original `f`
5. **CRITICAL**: If `f.getId() != targetId` (i.e., this is NOT the first caller):
   - `f = ecoreUtil.copy(f)` → **clones from CURRENT state of `f`**
   - Adds clone to resource
   - Sets clone's ID to `targetId`
6. If this IS the first caller (`__originalMap` doesn't contain `f`):
   - Registers `f` in `__originalMap`
   - Sets `f`'s ID to `targetId`
   - **Returns the original `f` directly** (no cloning)

### Critical Semantics

**First caller**: Gets the ORIGINAL object. No cloning occurs. The original's XMI ID is updated to the discriminated ID.

**Subsequent callers**: Get a CLONE of the original's **current state**. Any mutations applied to the original by the first caller (e.g., `name += "::relation"`) are **inherited** by the clone.

**Example timeline:**
```
Time 1: AccessViewPage calls equivalentDiscriminated("OperationFormTableRowCallAction", discA)
  → Returns ORIGINAL action (name = "base::OperationFormTableRowCallAction")
  → Caller mutates: action.name += "::rel1"
  → Original is now: name = "base::OperationFormTableRowCallAction::rel1"

Time 2: RelationFeatureViewPage calls equivalentDiscriminated("OperationFormTableRowCallAction", discB)
  → ecoreUtil.copy(original) → Clone has: name = "base::OperationFormTableRowCallAction::rel1" (!!!)
  → Caller mutates: clone.name += "::rel1"
  → Clone is now: name = "base::OperationFormTableRowCallAction::rel1::rel1"
```

**Result**: Page A action has 1 suffix, Page B action has 2 suffixes. This is the EXPECTED behavior.

---

## 2. ZETA Implementation (Current)

### Location
`judo-zeta/transformation-core/.../TransformationContext.java`, lines 2037-2454

### Key Behavior

ZETA's `equivalentDiscriminated()` at line 2370-2374:
```java
EObject unwrappedOriginal = DeferredEObject.unwrapWithPendingValues(original);
T clone = (T) EcoreUtil.copy(unwrappedOriginal);
```

**ZETA always clones from the PRISTINE original** — the object as it was when the lazy rule first created it, after applying any deferred writes. It does NOT capture mutations from previous callers.

**Example timeline (ZETA):**
```
Time 1: AccessViewPage calls equivalentDiscriminated("OperationFormTableRowCallAction", discA)
  → Clone of pristine: name = "base::OperationFormTableRowCallAction"
  → Caller mutates: clone.name += "::rel1"
  → Clone A is now: name = "base::OperationFormTableRowCallAction::rel1"
  → Original is UNMODIFIED (still pristine)

Time 2: RelationFeatureViewPage calls equivalentDiscriminated("OperationFormTableRowCallAction", discB)
  → Clone of pristine: name = "base::OperationFormTableRowCallAction" (pristine again!)
  → Caller mutates: clone.name += "::rel1"
  → Clone B is now: name = "base::OperationFormTableRowCallAction::rel1"
```

**Result**: Both pages have 1 suffix. This DIFFERS from ETL's expected behavior.

---

## 3. Root Cause Summary

| Aspect | ETL | ZETA |
|--------|-----|------|
| First caller | Gets ORIGINAL object (no clone) | Gets CLONE of pristine |
| Subsequent callers | Gets CLONE of CURRENT state | Gets CLONE of PRISTINE state |
| Mutation visibility | Mutations propagate to future clones | Mutations are isolated per clone |
| Name accumulation | `base::rel` → `base::rel::rel` → `base::rel::rel::rel` | `base::rel` for ALL clones |

---

## 4. Proposed Solution: `EquivalentDiscriminatedStrategy`

### 4.1 New Enum

```java
package hu.blackbelt.judo.zeta.transformation.core;

/**
 * Strategy for how equivalentDiscriminated() handles cloning behavior.
 *
 * <p>ETL's custom equivalentDiscriminated (defined in id.eol) has specific
 * cloning semantics that differ from ZETA's default behavior. This enum
 * allows selecting which semantics to use.</p>
 */
public enum EquivalentDiscriminatedStrategy {

    /**
     * ZETA default behavior: Always clone from the pristine original.
     *
     * <ul>
     *   <li>First caller: gets a CLONE of the pristine original</li>
     *   <li>Subsequent callers: get CLONEs of the same pristine original</li>
     *   <li>Mutations are ISOLATED per clone</li>
     * </ul>
     *
     * Use when: Clones should be independent copies.
     */
    CLONE_PRISTINE,

    /**
     * ETL-compatible behavior: First caller gets original, subsequent callers
     * clone from the current (possibly mutated) state of the original.
     *
     * <ul>
     *   <li>First caller: gets the ORIGINAL object directly (no clone)</li>
     *   <li>Subsequent callers: get CLONEs of the CURRENT state of the original</li>
     *   <li>Mutations by first caller PROPAGATE to subsequent clones</li>
     * </ul>
     *
     * Use when: ETL compatibility is required and mutation accumulation is expected.
     * This matches the behavior of ETL's `ecoreUtil.copy(f)` in id.eol.
     */
    CLONE_CURRENT_STATE
}
```

### 4.2 TransformationContext Changes

#### New Field and Setter

```java
// In TransformationContext.java

/** Strategy for equivalentDiscriminated cloning behavior. Default: CLONE_PRISTINE */
private EquivalentDiscriminatedStrategy equivalentDiscriminatedStrategy =
    EquivalentDiscriminatedStrategy.CLONE_PRISTINE;

/**
 * Set the cloning strategy for equivalentDiscriminated().
 * @param strategy the strategy to use
 */
public void setEquivalentDiscriminatedStrategy(EquivalentDiscriminatedStrategy strategy) {
    this.equivalentDiscriminatedStrategy = strategy;
}

public EquivalentDiscriminatedStrategy getEquivalentDiscriminatedStrategy() {
    return equivalentDiscriminatedStrategy;
}
```

#### Modified Clone Logic (lines ~2267-2374)

The critical change is in the section after the original is obtained and a discriminator is present:

```java
// CURRENT CODE (line 2267-2270):
// If no discriminator, return the original without cloning (ETL semantics)
if (effectiveDiscriminator == null) {
    return original;
}

// NEW CODE - Replace clone section (line 2369-2374):
if (equivalentDiscriminatedStrategy == EquivalentDiscriminatedStrategy.CLONE_CURRENT_STATE) {
    // --- ETL SEMANTICS ---
    // Track whether this is the FIRST call for this (source, ruleName)
    // The first caller gets the ORIGINAL (no clone), subsequent callers
    // get clones of the CURRENT state of the original.

    OriginalTracker.FirstCallResult firstCallResult =
        originalTracker.checkAndRegisterFirstCall(source, ruleName, effectiveDiscriminator);

    if (firstCallResult.isFirstCall()) {
        // FIRST CALLER: Return the original directly (no cloning)
        // Update XMI ID to discriminated ID
        String discriminatedId = generateDiscriminatedIdForOriginal(source, ruleName, effectiveDiscriminator);
        setElementId(original, discriminatedId);

        // Cache the mapping
        resolutionCache.addDiscriminatedMapping(source, original, ruleName, effectiveDiscriminator);
        if (useDiscriminatorOnlyCache) {
            discriminatorOnlyCache.put(discOnlyKey, original);
        }

        return original;
    } else {
        // SUBSEQUENT CALLER: Clone from CURRENT state of original
        // This captures any mutations applied by previous callers
        // (e.g., name += "::relation")
        T clone;
        synchronized (original) {
            // Synchronize on original to get a consistent snapshot
            EObject unwrappedOriginal = DeferredEObject.unwrapWithPendingValues(original);
            clone = (T) EcoreUtil.copy(unwrappedOriginal);
        }

        // ... rest of existing clone logic (ID assignment, resource addition, caching)
    }
} else {
    // --- ZETA DEFAULT (CLONE_PRISTINE) ---
    // Existing behavior: always clone from pristine original
    EObject unwrappedOriginal = DeferredEObject.unwrapWithPendingValues(original);
    T clone = (T) EcoreUtil.copy(unwrappedOriginal);
    // ... rest of existing clone logic
}
```

### 4.3 New Helper: `OriginalTracker`

This class tracks which discriminator was the "first call" for each (source, ruleName) pair:

```java
package hu.blackbelt.judo.zeta.transformation.core;

import org.eclipse.emf.ecore.EObject;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tracks first-call semantics for ETL-compatible equivalentDiscriminated behavior.
 *
 * <p>In ETL's id.eol, the first caller of equivalentDiscriminated() for a given
 * (source, ruleName) pair receives the ORIGINAL object. Subsequent callers
 * receive CLONES of the original's current state. This class tracks which
 * (source, ruleName) pairs have been accessed for the first time.</p>
 */
public class OriginalTracker {

    /**
     * Key: (source identity, ruleName) → first discriminator that accessed this original
     */
    private final ConcurrentHashMap<OriginalKey, String> firstCallRegistry = new ConcurrentHashMap<>();

    record OriginalKey(int sourceIdentity, String ruleName) {
        static OriginalKey of(EObject source, String ruleName) {
            return new OriginalKey(System.identityHashCode(source), ruleName);
        }
    }

    record FirstCallResult(boolean isFirstCall, String firstDiscriminator) {}

    /**
     * Check if this is the first call for the given (source, ruleName) pair
     * and register the discriminator if so.
     *
     * @param source the source element
     * @param ruleName the rule name
     * @param discriminator the discriminator being used
     * @return result indicating if this was the first call
     */
    public FirstCallResult checkAndRegisterFirstCall(EObject source, String ruleName, String discriminator) {
        OriginalKey key = OriginalKey.of(source, ruleName);
        String existing = firstCallRegistry.putIfAbsent(key, discriminator);
        if (existing == null) {
            // This was the first call
            return new FirstCallResult(true, discriminator);
        } else {
            // A previous call already registered
            return new FirstCallResult(false, existing);
        }
    }

    /**
     * Reset tracking (for executor reuse).
     */
    public void clear() {
        firstCallRegistry.clear();
    }
}
```

### 4.4 DeferredEObject Proxy Interaction (CRITICAL)

In parallel mode, `ctx.createTarget()` returns `DeferredEObject` proxies, not plain EMF objects. This has major implications for `CLONE_CURRENT_STATE`:

```
┌──────────────────────────────────────────────────────────────┐
│  DeferredEObject proxy behavior:                              │
│                                                                │
│  setName("X") → stores "X" in pendingValues map              │
│                  queues operation in OperationQueue            │
│                  delegate object NOT mutated yet               │
│                                                                │
│  getName()    → returns "X" from pendingValues                │
│                  (read-after-write consistency)                │
│                                                                │
│  EcoreUtil.copy(delegate) → copies the UNMUTATED delegate!   │
│  EcoreUtil.copy(unwrapWithPendingValues(proxy))               │
│    → applies single-value attrs to delegate first             │
│    → BUT list operations still in OperationQueue (missed!)    │
└──────────────────────────────────────────────────────────────┘
```

**Problem**: If the first caller gets a `DeferredEObject` proxy and mutates it:
1. `action.setName(name + "::rel")` → stored in `pendingValues`, delegate unchanged
2. Second caller does `EcoreUtil.copy(unwrapWithPendingValues(original))`:
   - `unwrapWithPendingValues()` applies single-valued attrs (like `name`) to delegate ✓
   - But list operations (like `getActions().add()`) are in `OperationQueue`, NOT captured ✗
3. The clone gets an **incomplete** snapshot of the original's state

**Solution**: `CLONE_CURRENT_STATE` MUST be incompatible with parallel/deferred mode. Add a fail-fast guard:

```java
// In equivalentDiscriminated(), at strategy branching point:
if (equivalentDiscriminatedStrategy == EquivalentDiscriminatedStrategy.CLONE_CURRENT_STATE
        && deferredWritesEnabled) {
    throw new IllegalStateException(
        "CLONE_CURRENT_STATE strategy is incompatible with deferred writes (parallel mode). " +
        "Set parallel(false) on TransformationExecutor. " +
        "ETL's equivalentDiscriminated depends on mutation ordering which is " +
        "non-deterministic in parallel mode and deferred writes prevent " +
        "EcoreUtil.copy() from capturing the current state correctly.");
}
```

In sequential mode, `createTarget()` returns plain EMF objects (no proxy), so:
- `setName()` mutates the object directly
- `EcoreUtil.copy(original)` captures the full current state correctly
- No `unwrapWithPendingValues()` needed for the first caller (it's a no-op on non-proxies)

### 4.5 Thread Safety and Execution Order (MUST be Sequential)

ETL is single-threaded, so:
- Mutation visibility is guaranteed
- The "first caller" is always deterministic
- Suffix accumulation order is always the same

**`CLONE_CURRENT_STATE` REQUIRES sequential execution** (`parallel(false)`) for three reasons:

1. **DeferredEObject incompatibility** (section 4.4 above)
2. **Non-deterministic execution order** — parallel mode means any page could be "first caller", producing different suffix accumulation each run
3. **Mutation visibility** — without synchronization, mutations by the first caller may not be visible to the cloning thread

**Implementation**: Enforce at both levels:
```java
// Level 1: In TransformationContext (fail-fast)
if (strategy == CLONE_CURRENT_STATE && deferredWritesEnabled) {
    throw new IllegalStateException("...");
}

// Level 2: In TransformationExecutor.builder() (documentation)
// When CLONE_CURRENT_STATE is set, automatically disable parallel execution
// or throw if parallel(true) is explicitly set
```

---

## 5. Usage in esm2ui Transformation

### 5.1 Enable ETL Strategy

In the esm2ui transformation initialization (e.g., `Esm2UiTransformationWork.java` or wherever `TransformationContext` is configured):

```java
// Enable ETL-compatible clone semantics
ctx.setEquivalentDiscriminatedStrategy(EquivalentDiscriminatedStrategy.CLONE_CURRENT_STATE);
```

### 5.2 Revert TabularReferenceFieldActionUtils.java

Once the framework supports `CLONE_CURRENT_STATE`, revert the regression in `TabularReferenceFieldActionUtils.java`:

```java
// REVERT FROM (current regression):
Action action = ctx.equivalent(operationForm, "OperationFormTableRowCallAction");

// REVERT TO (original correct code):
Action action = ctx.equivalentDiscriminated(operationForm, Action.class,
    "OperationFormTableRowCallAction", discriminator);
```

The `name += "::" + relation.getName()` mutation will then automatically propagate to subsequent clones via the `CLONE_CURRENT_STATE` strategy.

### 5.3 Rules Affected

These three methods in `TabularReferenceFieldActionUtils.java` are the primary consumers:

| Method | Rule Name | Lines |
|--------|-----------|-------|
| `createOperationFormTableRowCallAction` | `OperationFormTableRowCallAction` | ~430-478 |
| `createOperationFormTableBulkCallAction` | `OperationFormTableBulkCallAction` | ~480-512 |
| `createOperationFormTableTableCallAction` | `OperationFormTableTableCallAction` | ~514-560 |

Each is called from:
- `AccessViewTransformations` (accessView pages)
- `RelationFeatureViewTransformations` (relation pages)
- `OperationFormOutputTransformations` (operation output pages)

---

## 6. Interaction with Existing Cache Modes

The new strategy is **orthogonal** to the existing `DiscriminatorResolver.Resolution` cache modes:

| Dimension | Options | Controls |
|-----------|---------|----------|
| **Cache Mode** | `SOURCE_BASED` / `DISCRIMINATOR_ONLY` | How cached clones are looked up (by source+disc vs disc-only) |
| **Clone Strategy** | `CLONE_PRISTINE` / `CLONE_CURRENT_STATE` | What state the clone is created from |

These can be combined:

| Cache Mode | Clone Strategy | Behavior |
|------------|---------------|----------|
| SOURCE_BASED | CLONE_PRISTINE | Default ZETA (isolated clones per source) |
| SOURCE_BASED | CLONE_CURRENT_STATE | ETL-like: mutations propagate, per-source caching |
| DISCRIMINATOR_ONLY | CLONE_PRISTINE | Shared clone, pristine copy |
| DISCRIMINATOR_ONLY | CLONE_CURRENT_STATE | Full ETL semantics: first gets original, clones share state |

For the esm2ui transformation, the relevant combination is `SOURCE_BASED + CLONE_CURRENT_STATE`.

---

## 7. Alternative Approach: Per-Rule Strategy

Instead of a global context-level setting, the strategy could be specified per-rule via annotation:

```java
@TransformRule(name = "OperationFormTableRowCallAction")
@Lazy
@Greedy
@Detached
@DiscriminatedStrategy(EquivalentDiscriminatedStrategy.CLONE_CURRENT_STATE)
public TransformFunction<OperationForm, Action> operationFormTableRowCallAction() { ... }
```

This is more granular but requires:
1. A new annotation `@DiscriminatedStrategy`
2. Reading the annotation in `equivalentDiscriminated()` when cloning

**Recommendation**: Start with global context-level setting. Add per-rule annotation later if needed.

---

## 8. Testing Strategy

### Unit Tests for TransformationContext

1. **Test CLONE_PRISTINE (existing behavior)**:
   - Call equivalentDiscriminated with discA → mutate result
   - Call equivalentDiscriminated with discB → verify pristine (no mutation)

2. **Test CLONE_CURRENT_STATE (new behavior)**:
   - Call equivalentDiscriminated with discA → get original → mutate name
   - Call equivalentDiscriminated with discB → verify clone has mutated name
   - Call equivalentDiscriminated with discC → verify clone has discA+discB mutations

3. **Test first-call-gets-original**:
   - Call equivalentDiscriminated with discA → verify returns original (same identity)
   - Call equivalentDiscriminated with discB → verify returns different object (clone)

4. **Test thread safety** (if supporting parallel):
   - Concurrent calls from multiple threads → verify no corruption

### Integration Test (esm2ui)

Run the existing `Esm2UiCorrectnessTest` with rackinspect model and verify the 80 suffix diffs are resolved.

---

## 9. Impact Assessment

| Metric | Before Fix | After Fix (Expected) |
|--------|-----------|---------------------|
| Rackinspect diffs | 96 (current baseline) | ~16 (suffix diffs eliminated) |
| Affected action names | ~80 | 0 |
| Other remaining diffs | 16 (hiddenBy, customImpl, etc.) | 16 (separate fixes needed) |

---

## 10. Implementation Checklist

### In judo-zeta (framework)

- [ ] Create `EquivalentDiscriminatedStrategy` enum
- [ ] Create `OriginalTracker` class
- [ ] Add `equivalentDiscriminatedStrategy` field + setter to `TransformationContext`
- [ ] Add `OriginalTracker` instance to `TransformationContext` (initialize in constructor, clear on reset)
- [ ] Modify `equivalentDiscriminated()` clone section (~lines 2267-2374) to branch on strategy
- [ ] Add unit tests for `CLONE_CURRENT_STATE` behavior
- [ ] Add unit tests for `OriginalTracker` thread safety

### In judo-tatami-client (consumer)

- [ ] Enable `CLONE_CURRENT_STATE` in esm2ui transformation context setup
- [ ] Revert `TabularReferenceFieldActionUtils.java` from `ctx.equivalent()` back to `ctx.equivalentDiscriminated()`
- [ ] Remove any workaround code (`getExtraSuffixCount`, `callCountMap`, etc.)
- [ ] Run `Esm2UiCorrectnessTest` and verify 80 suffix diffs are resolved
- [ ] Verify all 9 models pass (rackinspect, northwind, etc.)

---

## Appendix A: ETL id.eol Full Implementation

```eol
operation Any equivalentDiscriminated(transformation : String, id : String, discriminator : String) : Any {
    if (self.isUndefined()) {
        throw "Transformation called in empty object: " + id + " / " + discriminator + " Transformation: " + transformation;
    }
    var targetId = id + "/(discriminator/" + discriminator + ")";
    var r = actorType.equivalent("Application").eResource;

    // Find the discriminated id in cache first
    var f = __cacheMap.get(targetId);

    // When it is not found in cache, search from the model and put to cache when found
    if (f.isUndefined()) {
        f = ecoreUtil.getAllContents(r, false).select(e | e.getId() == targetId).first();
        if (f.isDefined()) {
            __cacheMap.put(targetId, f);
            return f;
        }
    }

    // When the element found, but ID is different, it is misused of discriminated API, error
    if (f.isDefined()) {
        if (f.getId() != targetId) {
            throw "ID does not match defined in cache: " + f.getId() + " Cache ID: " + targetId;
        }
        return f;
    } else {
        // When no model element with discriminated ID found, call equivalent to create original
        f = self.equivalent(transformation);

        if (f.isUndefined()) {
            throw "No instance of transformation call: " + id + " / " + discriminator + " Transformation: " + transformation;
        }

        // When discriminated ID not matches, new clone have to be created
        if (__originalMap.containsKey(f) and f.getId() != targetId) {
            f = ecoreUtil.copy(f);     // <--- CLONES CURRENT STATE
            r.contents.add(f);
            __cacheMap.put(targetId, f);
        }
        f.eResource.setId(f, targetId);
        if (not __originalMap.containsKey(f)) {
            __originalMap.put(f, targetId);  // <--- MARKS FIRST CALL
        }
        __cacheMap.put(targetId, f);
        return f;
    }
}

// Convenience overload:
operation Any equivalentDiscriminated(transformation : String, discriminator : String) : Any {
    return self.equivalentDiscriminated(transformation,
        actorType.name + "/(esm/" + self.getId() + ")/" + transformation,
        discriminator
    );
}
```

## Appendix B: Detailed ETL Flow Diagram

```
equivalentDiscriminated(source, "RuleName", discriminator)
│
├── targetId = base + "/(discriminator/" + discriminator + ")"
│
├── Check __cacheMap[targetId]?
│   └── YES → return cached object
│
├── Search resource for element with targetId?
│   └── FOUND → cache + return
│
├── original = source.equivalent("RuleName")  // get/create lazy rule output
│
├── __originalMap contains original?
│   ├── YES (subsequent call) AND original.id != targetId:
│   │   ├── clone = ecoreUtil.copy(original)  ← CURRENT STATE (with mutations!)
│   │   ├── resource.contents.add(clone)
│   │   ├── clone.setId(targetId)
│   │   └── return clone
│   │
│   └── NO (first call):
│       ├── __originalMap.put(original, targetId)  ← register as "first"
│       ├── original.setId(targetId)
│       └── return original  ← SAME OBJECT (no clone!)
```
