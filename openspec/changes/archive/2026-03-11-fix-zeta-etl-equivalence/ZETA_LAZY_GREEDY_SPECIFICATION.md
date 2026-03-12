# ZETA Framework Specification: @Lazy @Greedy Guard Propagation

## Problem Statement

When a `@Greedy` rule with a guard blocks a source element, subsequent `equivalent()` calls on that element should NOT invoke `@Lazy` rules for the same source→target type mapping. Currently, ZETA invokes `@Lazy` rules regardless of whether a sibling `@Greedy` rule's guard rejected the element.

### Current Behavior (Incorrect)

```
Source: RelationFeature
Target: RelationType

Rules:
1. RelationType (@Greedy, guard: isExposedRelation)
2. CloneRelationType (@Lazy @Greedy, no guard)

Execution:
1. @Greedy pass: RelationType guard returns false for non-exposed relations → skipped
2. Later: equivalent(nonExposedRelation, RelationType.class) called
3. ZETA invokes CloneRelationType (no guard) → creates RelationType
4. Result: Extra RelationTypes created for non-exposed relations
```

### Expected Behavior (Epsilon Compatible)

```
Execution:
1. @Greedy pass: RelationType guard returns false → element marked as "rejected"
2. Later: equivalent(nonExposedRelation, RelationType.class) called
3. ZETA checks: element was rejected by @Greedy rule for this target type
4. Result: Returns null, CloneRelationType NOT invoked
```

## Impact

- **RelationType count**: ETL produces 245, ZETA produces 517 (+272 extra)
- **Root cause**: 272 extra RelationTypes created via `CloneRelationType` when `equivalent()` is called on non-exposed relations from 65+ call sites

## Proposed Solution

### 1. Track Guard Rejections

Add a rejection tracking mechanism to `TransformationContext`:

```java
public class TransformationContext {
    // Existing fields...

    // Track elements rejected by @Greedy guards
    // Key: (sourceElement, targetType), Value: rejecting rule name
    private final Map<Pair<EObject, Class<?>>, String> guardRejections = new HashMap<>();

    /**
     * Record that a @Greedy rule's guard rejected this source element.
     * Called by the framework when a @Greedy guard returns false.
     */
    public void recordGuardRejection(EObject source, Class<?> targetType, String ruleName) {
        guardRejections.put(Pair.of(source, targetType), ruleName);
    }

    /**
     * Check if a source element was rejected by a @Greedy guard for this target type.
     */
    public boolean wasRejectedByGreedyGuard(EObject source, Class<?> targetType) {
        return guardRejections.containsKey(Pair.of(source, targetType));
    }

    /**
     * Get the rule name that rejected this element (for debugging).
     */
    public String getRejectingRuleName(EObject source, Class<?> targetType) {
        return guardRejections.get(Pair.of(source, targetType));
    }
}
```

### 2. Modify @Greedy Guard Evaluation

When a `@Greedy` rule's guard returns `false`, record the rejection:

```java
// In TransformationExecutor.executeGreedyRules()
for (EObject source : sourceElements) {
    if (rule.hasGuard()) {
        boolean guardResult = rule.evaluateGuard(source, ctx);
        if (!guardResult) {
            // NEW: Record the rejection
            ctx.recordGuardRejection(source, rule.getTargetType(), rule.getName());
            continue; // Skip this element
        }
    }
    // Execute rule...
}
```

### 3. Modify equivalent() to Check Rejections

Before invoking `@Lazy` rules, check if the element was rejected:

```java
// In TransformationContext.equivalent()
public <T> T equivalent(EObject source, Class<T> targetType) {
    // 1. Check if already transformed
    T existing = getExistingTarget(source, targetType);
    if (existing != null) {
        return existing;
    }

    // 2. NEW: Check if rejected by a @Greedy guard
    if (wasRejectedByGreedyGuard(source, targetType)) {
        LOG.debug("equivalent() returning null: {} was rejected by @Greedy guard '{}'",
            source, getRejectingRuleName(source, targetType));
        return null;
    }

    // 3. Find and invoke @Lazy rule
    TransformRule lazyRule = findLazyRule(source.getClass(), targetType);
    if (lazyRule != null) {
        return invokeLazyRule(lazyRule, source);
    }

    return null;
}
```

### 4. Configuration Option (Optional)

For backwards compatibility, add a configuration flag:

```java
public class TransformationExecutor {
    private boolean propagateGreedyGuardRejections = true; // Default: enabled

    public TransformationExecutor.Builder propagateGreedyGuardRejections(boolean enabled) {
        this.propagateGreedyGuardRejections = enabled;
        return this;
    }
}
```

## Behavior Matrix

| @Greedy Guard | @Lazy Guard | equivalent() Result |
|---------------|-------------|---------------------|
| Passes | N/A | Returns @Greedy target |
| Fails | No guard | **Returns null** (NEW - was: invokes @Lazy) |
| Fails | Passes | Returns @Lazy target (guard explicitly allows) |
| Fails | Fails | Returns null |
| No guard | N/A | Returns @Greedy target |

### Key Insight

When a `@Lazy` rule has its **own guard**, that guard should be evaluated independently. The rejection propagation only applies when:
1. A `@Greedy` rule's guard rejected the element
2. The `@Lazy` rule has **no guard** (relying on implicit filtering)

If the `@Lazy` rule has an explicit guard, it should be evaluated to allow intentional override.

## Alternative: Guard Inheritance

Instead of rejection tracking, `@Lazy` rules could inherit guards from sibling `@Greedy` rules:

```java
// When invoking @Lazy rule, also evaluate sibling @Greedy guards
public <T> T equivalent(EObject source, Class<T> targetType) {
    // Find sibling @Greedy rules
    List<TransformRule> greedyRules = findGreedyRules(source.getClass(), targetType);

    // Check if any @Greedy guard would reject
    for (TransformRule greedyRule : greedyRules) {
        if (greedyRule.hasGuard() && !greedyRule.evaluateGuard(source, ctx)) {
            return null; // Rejected by sibling guard
        }
    }

    // Proceed with @Lazy rule
    return invokeLazyRule(...);
}
```

**Pros**: No state tracking needed
**Cons**: Guard evaluated twice (during @Greedy pass and on equivalent() call)

## Test Cases

### Test 1: Basic Rejection Propagation

```java
@Test
void testGreedyGuardRejectionPropagates() {
    // Given: @Greedy rule with guard that rejects element X
    // And: @Lazy rule with no guard

    // When: equivalent(X, TargetType) is called

    // Then: Returns null (not @Lazy target)
}
```

### Test 2: Lazy Guard Override

```java
@Test
void testLazyGuardCanOverrideRejection() {
    // Given: @Greedy rule with guard that rejects element X
    // And: @Lazy rule with guard that accepts element X

    // When: equivalent(X, TargetType) is called

    // Then: Returns @Lazy target (explicit guard allows)
}
```

### Test 3: RelationType Count Match

```java
@Test
void testRelationTypeCountMatchesEtl() {
    // Given: ETL produces 245 RelationTypes

    // When: ZETA transformation runs

    // Then: ZETA produces 245 RelationTypes (not 517)
}
```

## Migration Notes

### For Existing Transformations

Transformations relying on the current behavior (where `@Lazy` creates elements rejected by `@Greedy`) will need review:

1. If the `@Lazy` rule should create elements for ALL sources, add a guard that returns `true`
2. If the `@Lazy` rule should only create elements for sources passing the `@Greedy` guard, no change needed

### Backwards Compatibility

The `propagateGreedyGuardRejections` flag allows disabling the new behavior:

```java
TransformationExecutor.builder()
    .propagateGreedyGuardRejections(false) // Old behavior
    .build();
```

## Files to Modify

1. `TransformationContext.java` - Add rejection tracking
2. `TransformationExecutor.java` - Record rejections during @Greedy pass
3. `TransformRule.java` - No changes needed
4. `TransformationContextTest.java` - Add test cases

## Timeline

This is a framework-level change that affects the core ZETA behavior. Recommended approach:

1. Implement in ZETA framework
2. Test with existing transformations
3. Deploy new ZETA version
4. Update judo-tatami-client to use new version
5. Verify RelationType count matches ETL (245)

## References

- ETL `relationFeature.etl`: `RelationType` and `CloneRelationType` rules
- ZETA `RelationFeatureTransformations.java`: Current implementation
- Epsilon documentation on `@lazy` and `@greedy` semantics
