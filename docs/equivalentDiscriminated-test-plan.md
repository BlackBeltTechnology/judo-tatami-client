# ZETA Test Plan: `CLONE_CURRENT_STATE` Strategy for `equivalentDiscriminated`

## Scope

Unit tests for `TransformationContext.equivalentDiscriminated()` in judo-zeta to verify the new `EquivalentDiscriminatedStrategy.CLONE_CURRENT_STATE` correctly implements ETL's `id.eol` cloning semantics.

All tests use generic EMF EClass/EObject types from a simple test metamodel (e.g., `EClass` with `name` attribute and `eStructuralFeatures` list). No domain-specific types needed.

---

## Test Setup (shared)

```java
// Simple test metamodel: use EcorePackage (EClass has name, eStructuralFeatures, etc.)
// Source: EClass instances as source objects
// Target: EClass instances as target objects (cloned via EcoreUtil.copy)

@Lazy
@TransformRule(name = "TestRule")
public TransformFunction<EClass, EClass> testRule() {
    return (source, ctx) -> {
        EClass target = ctx.createTarget(EClass.class);
        target.setName("base");
        return target;
    };
}

@Lazy
@Detached
@TransformRule(name = "TestDetachedRule")
public TransformFunction<EClass, EClass> testDetachedRule() {
    return (source, ctx) -> {
        EClass target = ctx.createTarget(EClass.class);
        target.setName("detached-base");
        return target;
    };
}
```

---

## Test 1: First caller receives the original object (no clone)

**Setup**: Strategy = `CLONE_CURRENT_STATE`. Sequential mode.

**Steps**:
1. `resultA = ctx.equivalentDiscriminated(source, EClass.class, "TestRule", "discA")`
2. `original = ctx.equivalent(source, "TestRule")` — get the lazy rule's cached output

**Assert**:
- `assertSame(resultA, original)` — first caller gets the original object, not a clone

---

## Test 2: Second caller receives a clone (different identity)

**Steps**:
1. `resultA = ctx.equivalentDiscriminated(source, EClass.class, "TestRule", "discA")`
2. `resultB = ctx.equivalentDiscriminated(source, EClass.class, "TestRule", "discB")`

**Assert**:
- `assertNotSame(resultA, resultB)` — different objects
- `assertEquals("base", resultB.getName())` — clone of unmutated original

---

## Test 3: Mutations by first caller propagate to subsequent clones

**This is the KEY test — validates the core ETL semantic difference.**

**Steps**:
1. `resultA = ctx.equivalentDiscriminated(source, EClass.class, "TestRule", "discA")`
2. `resultA.setName(resultA.getName() + "::suffix1")` — mutate original
3. `resultB = ctx.equivalentDiscriminated(source, EClass.class, "TestRule", "discB")`

**Assert**:
- `assertEquals("base::suffix1", resultA.getName())`
- `assertEquals("base::suffix1", resultB.getName())` — clone inherited mutation

---

## Test 4: Clones copy from original, not from each other

**Steps**:
1. `resultA = ctx.equivalentDiscriminated(source, EClass.class, "TestRule", "discA")`
2. `resultA.setName(resultA.getName() + "::s1")` → `"base::s1"`
3. `resultB = ctx.equivalentDiscriminated(source, EClass.class, "TestRule", "discB")`
4. `resultB.setName(resultB.getName() + "::s2")` → `"base::s1::s2"`
5. `resultC = ctx.equivalentDiscriminated(source, EClass.class, "TestRule", "discC")`

**Assert**:
- `assertEquals("base::s1", resultA.getName())` — original mutated once
- `assertEquals("base::s1::s2", resultB.getName())` — clone mutated independently
- `assertEquals("base::s1", resultC.getName())` — cloned from original, NOT from resultB

**Why**: ETL's `ecoreUtil.copy(f)` always clones from `f` (the original), not from the latest clone. Only mutations on the original itself propagate.

---

## Test 5: Same discriminator returns cached result

**Steps**:
1. `resultA = ctx.equivalentDiscriminated(source, EClass.class, "TestRule", "discA")`
2. `resultA.setName("mutated")`
3. `resultA2 = ctx.equivalentDiscriminated(source, EClass.class, "TestRule", "discA")`

**Assert**:
- `assertSame(resultA, resultA2)` — same identity, cache hit
- `assertEquals("mutated", resultA2.getName())` — returns the same mutated object

---

## Test 6: First caller's XMI ID is set to discriminated ID

**Steps**:
1. `resultA = ctx.equivalentDiscriminated(source, EClass.class, "TestRule", "discA")`
2. Read XMI ID of `resultA` from the target resource

**Assert**:
- XMI ID contains `"/(discriminator/discA)"`

---

## Test 7: Clone's XMI ID is unique per discriminator

**Steps**:
1. `resultA = ctx.equivalentDiscriminated(source, EClass.class, "TestRule", "discA")`
2. `resultB = ctx.equivalentDiscriminated(source, EClass.class, "TestRule", "discB")`

**Assert**:
- XMI ID of `resultA` contains `"/(discriminator/discA)"`
- XMI ID of `resultB` contains `"/(discriminator/discB)"`
- XMI IDs are different

---

## Test 8: Fail-fast when deferred writes enabled

**Setup**: Enable deferred writes (parallel mode). Strategy = `CLONE_CURRENT_STATE`.

**Steps**:
1. Call `ctx.equivalentDiscriminated(source, EClass.class, "TestRule", "discA")`

**Assert**:
- Throws `IllegalStateException`
- Message contains `"incompatible with deferred writes"`

---

## Test 9: CLONE_PRISTINE behavior unchanged (regression)

**Setup**: Strategy = `CLONE_PRISTINE` (default).

**Steps**:
1. `resultA = ctx.equivalentDiscriminated(source, EClass.class, "TestRule", "discA")`
2. `resultA.setName(resultA.getName() + "::suffix")`
3. `resultB = ctx.equivalentDiscriminated(source, EClass.class, "TestRule", "discB")`

**Assert**:
- `assertEquals("base::suffix", resultA.getName())`
- `assertEquals("base", resultB.getName())` — pristine, no mutation inherited

---

## Test 10: Different source objects are independent

**Setup**: Two source objects `sourceX`, `sourceY`. Strategy = `CLONE_CURRENT_STATE`.

**Steps**:
1. `resultX = ctx.equivalentDiscriminated(sourceX, EClass.class, "TestRule", "discA")`
2. `resultX.setName("mutatedX")`
3. `resultY = ctx.equivalentDiscriminated(sourceY, EClass.class, "TestRule", "discA")`

**Assert**:
- `assertEquals("mutatedX", resultX.getName())`
- `assertEquals("base", resultY.getName())` — sourceY's original is independent

---

## Test 11: @Detached clones not added to Resource

**Setup**: Strategy = `CLONE_CURRENT_STATE`.

**Steps**:
1. `resultA = ctx.equivalentDiscriminated(source, EClass.class, "TestDetachedRule", "discA")`
2. `resultB = ctx.equivalentDiscriminated(source, EClass.class, "TestDetachedRule", "discB")`

**Assert**:
- `targetResource.getContents()` does NOT contain `resultA`
- `targetResource.getContents()` does NOT contain `resultB`

---

## Test 12: Non-detached clones ARE added to Resource

**Setup**: Strategy = `CLONE_CURRENT_STATE`.

**Steps**:
1. `resultA = ctx.equivalentDiscriminated(source, EClass.class, "TestRule", "discA")`
2. `resultB = ctx.equivalentDiscriminated(source, EClass.class, "TestRule", "discB")`

**Assert**:
- `targetResource.getContents()` contains `resultA`
- `targetResource.getContents()` contains `resultB`

---

## Test 13: Multiple single-valued properties propagate

**Setup**: Lazy rule sets `name = "base"` and `isAbstract = false`. Strategy = `CLONE_CURRENT_STATE`.

**Steps**:
1. `resultA = ctx.equivalentDiscriminated(source, EClass.class, "TestRule", "discA")`
2. `resultA.setName("mutated")`
3. `resultA.setAbstract(true)`
4. `resultB = ctx.equivalentDiscriminated(source, EClass.class, "TestRule", "discB")`

**Assert**:
- `assertEquals("mutated", resultB.getName())` — name propagated
- `assertTrue(resultB.isAbstract())` — abstract flag propagated

---

## Test 14: Multi-valued (list) property mutations propagate

**Steps**:
1. `resultA = ctx.equivalentDiscriminated(source, EClass.class, "TestRule", "discA")`
2. `EAttribute attr = EcoreFactory.eINSTANCE.createEAttribute(); attr.setName("field1");`
3. `resultA.getEStructuralFeatures().add(attr)`
4. `resultB = ctx.equivalentDiscriminated(source, EClass.class, "TestRule", "discB")`

**Assert**:
- `assertEquals(1, resultB.getEStructuralFeatures().size())` — list mutation propagated
- `assertEquals("field1", resultB.getEStructuralFeatures().get(0).getName())`
- `assertNotSame(attr, resultB.getEStructuralFeatures().get(0))` — deep copy, not same reference

---

## Test Matrix

| # | Test | Validates | Priority |
|---|------|-----------|----------|
| 1 | First caller gets original | First-call semantics | **CRITICAL** |
| 2 | Second caller gets clone | Clone creation | **CRITICAL** |
| 3 | Mutation propagation (1→2) | **Core ETL semantics** | **CRITICAL** |
| 4 | Clones copy from original only | Multi-caller isolation | **CRITICAL** |
| 5 | Same discriminator = cache hit | Caching correctness | HIGH |
| 6 | First caller XMI ID | ID assignment | HIGH |
| 7 | Clone XMI ID unique | ID uniqueness | HIGH |
| 8 | Fail-fast on deferred writes | Safety guard | **CRITICAL** |
| 9 | CLONE_PRISTINE unchanged | Regression prevention | **CRITICAL** |
| 10 | Different sources independent | Source isolation | HIGH |
| 11 | @Detached not in Resource | Detached semantics | MEDIUM |
| 12 | Non-detached in Resource | Resource addition | MEDIUM |
| 13 | Multi-property propagation | Complete state copy | HIGH |
| 14 | List mutation propagation | Containment references | HIGH |

**Must-pass for release**: Tests 1, 2, 3, 4, 8, 9 (6 tests).
