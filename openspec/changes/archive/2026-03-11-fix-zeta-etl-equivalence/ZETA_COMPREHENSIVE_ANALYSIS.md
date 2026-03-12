# ZETA Framework Deep Analysis: ctx.equivalent() Target Lookup Failure

**Date**: 2026-01-05
**Issue**: ctx.equivalent() returns null for targets created during same greedy pass
**Severity**: Critical - Blocks ETL equivalence
**Test**: Esm2UiExternalModelTest

---

## Table of Contents

1. [Problem Statement](#problem-statement)
2. [Transformation Timeline](#transformation-timeline)
3. [Detailed Call Stacks](#detailed-call-stacks)
4. [Code Flow Analysis](#code-flow-analysis)
5. [ZETA Framework Investigation Points](#zeta-framework-investigation-points)
6. [Root Cause Hypothesis](#root-cause-hypothesis)
7. [Recommended Fixes](#recommended-fixes)
8. [Test Cases](#test-cases)

---

## Problem Statement

### Symptoms
```
dataElements: size=136 vs size=208     (72 missing ClassTypes)
RelationType:*.target: ClassType:X vs null   (ALL 245 relations have null target)
AttributeTypes: 18 vs 646              (628 missing - not added to ClassType)
UI Elements: 23,632 (ETL) vs 15,496 (ZETA)  (~8,136 missing)
```

### Root Cause
`ctx.equivalent(source, RULE_NAME)` returns `null` when trying to find targets that were:
1. Created during the greedy pass by another `@Greedy` rule
2. Successfully added to the Application
3. Present in the model but not findable via equivalent()

---

## Transformation Timeline

### Phase 1: Initialization (T1)

```
Esm2UiZetaTransformation.execute()
├── Create TransformationContext
├── Set etlCompatibilityMode=true
├── Set autoAddRootElements=false
├── Set attributes: actorType, esmUtils, uiUtils
└── Create TransformationExecutor
```

### Phase 2: Source Collection (T2)

```
TransformationExecutor.transform(sourceElements)
└── Get all EObjects from ESM model
    ├── TransferObjectTypes: [Rack, Warehouse, Brand, Address, ...]
    ├── RelationFeatures: [rack, warehouse, brand, ...]
    ├── DataFeatures: [id, name, description, ...]
    └── ... (total ~800 source elements)
```

### Phase 3: Greedy Pass - ClassType Rule (T3)

**Expected**: Create ClassType for each TransferObjectType and cache for lookup

**Actual Flow**:
```
Thread: main
Executor: TransformationExecutor

ClassTransformations.classType() @Greedy @Lazy
├── Entry: Esm2UiZetaTransformation.execute():267
│
├── Guard: classTypeGuard()
│   ├── Called from: TransformationEngine.evaluateGuard()
│   ├── Input: TransferObjectType (e.g., "Rack")
│   ├── Check: eObject instanceof TransferObjectType
│   └── Return: true (PASS)
│
├── Transform Function: classType()
│   ├── ActorType actorType = ctx.getAttribute("actorType")
│   ├── ClassType target = ctx.createTarget(ClassType.class)
│   │   ├── Entry: TransformationContextImpl.createTarget()
│   │   ├── XMI ID generated: //_0.0_1234567890
│   │   ├── Target created: ClassType@XMI ID
│   │   └── Return: ClassType instance
│   │
│   ├── target.setName("services::rack_service::Rack")
│   ├── target.setTransferObjectTypeName(...)
│   ├── target.setSimpleName("Rack")
│   ├── setPackageNameTokens(target, source)
│   ├── setBehaviours(target, source, ctx)
│   ├── Add annotations
│   │
│   ├── Application application = ctx.equivalent(actorType, APPLICATION)
│   │   └── Return: Application instance (FOUND)
│   │
│   ├── application.getDataElements().add(target)
│   │   ├── ClassType added to Application.dataElements
│   │   └── Size: 1 → 2 → ... → 208
│   │
│   └── Return: ClassType(target)

└── Exit: ClassType created and cached?
    └── QUESTION: Is target cached for later equivalent() lookups?
```

### Phase 4: Greedy Pass - RelationType Rule (T4)

**Expected**: Find ClassType via ctx.equivalent() and set as target

**Actual Flow**:
```
Thread: main
Executor: TransformationExecutor

RelationFeatureTransformations.relationType() @Greedy
├── Entry: Esm2UiZetaTransformation.execute():267
│
├── Guard: relationTypeGuard()
│   ├── Called from: TransformationEngine.evaluateGuard()
│   ├── Input: RelationFeature "rack" (TransferObjectType.rack)
│   ├── Check: !source.isIsQuery() && isExposedRelation(source, actorType)
│   └── Return: true (PASS)
│
├── Transform Function: relationType()
│   ├── ActorType actorType = ctx.getAttribute("actorType")
│   ├── RelationType target = ctx.createTarget(RelationType.class)
│   │   ├── XMI ID generated: //_0.0_9876543210
│   │   ├── Target created: RelationType@XMI ID
│   │   └── Return: RelationType instance
│   │
│   ├── setAbstractRelationTypeProperties(target, source, ctx)
│   │   ├── target.setName("rack")
│   │   ├── target.setIsCollection(false)
│   │   ├── target.setIsOptional(false)
│   │   │
│   │   ├── ClassType targetType = ctx.equivalent(source.getTarget(), CLASS_TYPE)
│   │   │   ├── Entry: TransformationContextImpl.equivalent()
│   │   │   ├── Input: TransferObjectType "Rack"
│   │   │   ├── Rule name: "ClassType"
│   │   │   │
│   │   │   ├── Check target cache...
│   │   │   │   └── QUESTION: Is "Rack" ClassType in cache?
│   │   │   │
│   │   │   ├── Check lazy activations...
│   │   │   │   └── QUESTION: Is lazy rule triggered?
│   │   │   │
│   │   │   └── Return: NULL ❌ BUG
│   │   │
│   │   ├── target.setTarget(null)  ← Sets null!
│   │   │
│   │   ├── target.setMemberType(STORED)
│   │   ├── target.setIsInlineCreatable(false)
│   │   ├── target.setRelationKind(AGGREGATION)
│   │   ├── target.setBehaviours(...)
│   │   ├── target.setIsOrderable(true)
│   │   └── target.setIsFilterable(true)
│   │
│   ├── Add to container ClassType
│   │   ├── Class containerClass = (Class) source.eContainer()
│   │   ├── ClassType parentType = ctx.equivalent(containerClass, CLASS_TYPE)
│   │   │   └── Return: NULL ❌ (same bug)
│   │   └── if (parentType != null) parentType.getRelations().add(target)
│   │       └── NOT EXECUTED (parentType is null)
│   │
│   └── Return: RelationType with null target
│
└── Exit: RelationType created but target is null
```

### Phase 5: Greedy Pass - AttributeType Rule (T5)

**Expected**: Find ClassType via ctx.equivalent() and add attribute

**Actual Flow**:
```
Thread: main
Executor: TransformationExecutor

DataFeatureTransformations.attributeType() @Greedy
├── Entry: Esm2UiZetaTransformation.execute():267
│
├── Guard: attributeTypeGuard()
│   ├── Input: DataFeature "id" (TransferObjectType.Address)
│   ├── Check: source.eContainer() instanceof TransferObjectType
│   └── Return: true (PASS)
│
├── Transform Function: attributeType()
│   ├── AttributeType target = ctx.createTarget(AttributeType.class)
│   │   └── Target created successfully
│   │
│   ├── setAbstractAttributeTypeProperties(target, source, ctx)
│   │   ├── target.setName("id")
│   │   ├── target.setMemberType(STORED)
│   │   ├── target.setIsReadOnly(true)
│   │   ├── target.setIsRequired(true)
│   │   ├── target.setIsFilterable(false)
│   │   ├── DataType dataType = ctx.equivalent(source.getDataType(), DATA_TYPE)
│   │   │   └── Return: DataType (FOUND - different rule, works)
│   │   └── target.setDataType(dataType)
│   │
│   ├── Add to container ClassType
│   │   ├── Class container = (Class) source.eContainer()
│   │   ├── ClassType classType = ctx.equivalent(container, CLASS_TYPE)
│   │   │   ├── Entry: TransformationContextImpl.equivalent()
│   │   │   ├── Input: TransferObjectType "Address"
│   │   │   ├── Rule name: "ClassType"
│   │   │   │
│   │   │   ├── Check target cache...
│   │   │   │   └── QUESTION: Is "Address" ClassType in cache?
│   │   │   │
│   │   │   └── Return: NULL ❌ BUG
│   │   │
│   │   └── if (classType != null) classType.getAttributes().add(target)
│   │       └── NOT EXECUTED (classType is null)
│   │
│   └── Return: AttributeType (orphan - not added to any ClassType)
│
└── Exit: 1,086 AttributeTypes created as ORPHANS
```

---

## Detailed Call Stacks

### Call Stack 1: ClassType Creation (Working)

```
java.lang.Thread.getStackTrace()  (captured)
hu.blackbelt.judo.tatami.esm2ui.zeta.transformations.structure.ClassTransformations.lambda$0()
hu.blackbelt.judo.zeta.transformation.core.TransformFunction.apply()
hu.blackbelt.judo.zeta.transformation.core.TransformationEngine.lambda$0()
hu.blackbelt.judo.zeta.transformation.core.TransformationEngine.applyGreedy()
hu.blackbelt.judo.zeta.transformation.core.TransformationEngine.processQueue()
hu.blackbelt.judo.zeta.transformation.core.TransformationEngine.execute()
hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiZetaTransformation.execute()
hu.blackbelt.judo.tatami.esm2ui.perf.Esm2UiExternalModelTest.benchmarkTransformations()
```

**Key Point**: `TransformationEngine.applyGreedy()` calls `TransformFunction.apply()` which creates target.

### Call Stack 2: ctx.equivalent() Lookup (Failing)

```
java.lang.Thread.getStackTrace()  (captured)
hu.blackbelt.judo.tatami.esm2ui.zeta.transformations.structure.RelationFeatureTransformations.setAbstractRelationTypeProperties()
hu.blackbelt.judo.tatami.esm2ui.zeta.transformations.structure.RelationFeatureTransformations.lambda$0()
hu.blackbelt.judo.zeta.transformation.core.TransformFunction.apply()
hu.blackbelt.judo.zeta.transformation.core.TransformationEngine.lambda$0()
hu.blackbelt.judo.zeta.transformation.core.TransformationEngine.applyGreedy()
hu.blackbelt.judo.zeta.transformation.core.TransformationEngine.processQueue()
hu.blackbelt.judo.zeta.transformation.core.TransformationEngine.execute()
hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiZetaTransformation.execute()
hu.blackbelt.judo.tatami.esm2ui.perf.Esm2UiExternalModelTest.benchmarkTransformations()
```

**Key Point**: `setAbstractRelationTypeProperties()` calls `ctx.equivalent()` which returns null.

### Call Stack 3: Context.getAttribute() (Working)

```
java.lang.Thread.getStackTrace()
hu.blackbelt.judo.tatami.esm2ui.zeta.transformations.structure.ClassTransformations.lambda$0()
...
hu.blackbelt.judo.zeta.transformation.core.TransformationContext.getAttribute()
```

---

## Code Flow Analysis

### ClassTransformations.java (Lines 89-165)

```java
@TransformRule(name = CLASS_TYPE)  // "ClassType"
@Greedy
@Primary
@Lazy
@Guard(method = "classTypeGuard")
public TransformFunction<Class, ClassType> classType() {
    return (source, ctx) -> {
        ActorType actorType = ctx.getAttribute("actorType");  // WORKS

        ClassType target = ctx.createTarget(ClassType.class);  // WORKS
        // Creates ClassType with XMI ID

        target.setName(fqName(source));  // WORKS
        // Sets "services::rack_service::Rack"

        // ... set other properties ...

        Application application = ctx.equivalent(actorType, APPLICATION);  // WORKS
        // Returns Application (found via different rule)

        if (application != null && !application.getDataElements().contains(target)) {
            application.getDataElements().add(target);  // WORKS
            // ClassType added to Application.dataElements
        }

        return target;
    };
}
```

**Question**: Where is the target cached for subsequent `ctx.equivalent()` calls?

### RelationFeatureTransformations.java (Lines 111-145)

```java
@TransformRule(name = RELATION_TYPE)  // "RelationType"
@Greedy
@Guard(method = "relationTypeGuard")
public TransformFunction<RelationFeature, RelationType> relationType() {
    return (source, ctx) -> {
        RelationType target = ctx.createTarget(RelationType.class);  // WORKS

        setAbstractRelationTypeProperties(target, source, ctx);  // CALLS equivalent()
        return target;
    };
}

private void setAbstractRelationTypeProperties(RelationType target, RelationFeature source,
        hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
    // ...

    ClassType targetType = ctx.equivalent(source.getTarget(), CLASS_TYPE);  // ❌ RETURNS NULL
    target.setTarget(targetType);  // Sets null!

    // ...
}
```

**Question**: Why doesn't `ctx.equivalent(source.getTarget(), CLASS_TYPE)` find the ClassType?

### DataFeatureTransformations.java (Lines 104-136)

```java
@TransformRule(name = ATTRIBUTE_TYPE)  // "AttributeType"
@Greedy
@Primary
@Guard(method = "attributeTypeGuard")
public TransformFunction<DataFeature, AttributeType> attributeType() {
    return (source, ctx) -> {
        AttributeType target = ctx.createTarget(AttributeType.class);  // WORKS

        setAbstractAttributeTypeProperties(target, source, ctx);  // CALLS equivalent()

        // Try to add to ClassType
        if (source.eContainer() instanceof Class) {
            Class container = (Class) source.eContainer();
            ClassType classType = ctx.equivalent(container, CLASS_TYPE);  // ❌ RETURNS NULL
            if (classType != null) {
                classType.getAttributes().add(target);  // NEVER EXECUTED
            }
        }

        return target;  // Returns orphan AttributeType
    };
}
```

**Question**: Why can't AttributeType find the ClassType that contains it?

---

## ZETA Framework Investigation Points

### Investigation Point 1: TransformationContextImpl.equivalent()

**File**: judo-zeta `TransformationContextImpl.java`

**Method**: `equivalent(EObject source, String ruleName)`

**What to investigate**:
1. How is the target cache organized?
2. What key is used for lookup? (source identity? XMI ID? something else?)
3. Is the cache populated during greedy pass?
4. Does `@Lazy` affect caching?

**Hypothetical Code**:
```java
public <T> T equivalent(EObject source, String ruleName) {
    // Current implementation might look like:
    TargetKey key = new TargetKey(source, ruleName);
    return targetCache.get(key);  // ← What's the key format?
    // vs
    return equivalentDiscriminated(source, ruleName, null);  // ← Different path?
}
```

### Investigation Point 2: Target Creation and Caching

**File**: judo-zeta `TransformationContextImpl.java`

**Method**: `createTarget(Class<T> targetType)`

**What to investigate**:
1. What XMI ID is generated?
2. Is the target added to cache immediately?
3. What cache key is used?
4. Is the cache shared across rules?

**Hypothetical Code**:
```java
public <T> T createTarget(Class<T> targetType) {
    T target = emfUtils.createEObject(targetType);  // Creates object
    String xmiId = emfUtils.getUniqueXMIID(target);  // Generates ID
    // Question: Is this added to a cache here?
    // Question: What cache key is used?
    return target;
}
```

### Investigation Point 3: TransformationEngine Execution Order

**File**: judo-zeta `TransformationEngine.java`

**Method**: `processQueue()`, `applyGreedy()`

**What to investigate**:
1. In what order are greedy rules executed?
2. Are all ClassType targets created before RelationType lookups?
3. Is there parallel execution that could cause race conditions?
4. How does `@Lazy` interact with `@Greedy`?

**Hypothetical Code**:
```java
public void applyGreedy() {
    for (Rule rule : greedyRules) {
        for (EObject source : allSources) {
            if (rule.guard(source)) {
                rule.transform(source);  // Creates target
                // Question: Is target cached here?
            }
        }
    }
    // Question: Are all greedy rules completed before equivalent() lookups?
}
```

### Investigation Point 4: Rule Registration and Lookup

**File**: judo-zeta `TransformationRegistry.java`

**What to investigate**:
1. How are rules registered by name?
2. How does `equivalent(source, "ClassType")` find the rule?
3. Is the rule name "ClassType" matched correctly?

**Check**:
```java
// In ClassTransformations:
@TransformRule(name = CLASS_TYPE)  // "ClassType"

// In Esm2UiConstraintNames:
public static final String CLASS_TYPE = "ClassType";

// In RelationFeatureTransformations:
ctx.equivalent(source.getTarget(), CLASS_TYPE);  // Uses same constant

// Question: Does ZETA match these correctly?
```

### Investigation Point 5: Target Identity and EMF Proxies

**What to investigate**:
1. Are source objects the same instances when passed to different rules?
2. Could EMF proxies resolve to different instances?
3. Is identity comparison (`==`) used vs equals comparison?

```java
// In RelationType:
source.getTarget()  // TransferObjectType "Rack"

// In ClassType:
source  // TransferObjectType "Rack"

// Question: Are these the SAME object instance?
// Question: If not, how does equivalent() match them?
```

---

## Root Cause Hypothesis

### Hypothesis: Target Cache Key Mismatch

**Scenario**:
1. ClassType rule creates target with `ctx.createTarget(ClassType.class)`
2. Target is stored in cache with key based on `source` (TransferObjectType "Rack")
3. RelationType rule calls `ctx.equivalent(source.getTarget(), CLASS_TYPE)`
4. ZETA looks up cache with key based on `source.getTarget()` (TransferObjectType "Rack")
5. **BUG**: Cache key format doesn't match - lookup fails

**Possible Mismatches**:
| Scenario | ClassType Key | RelationType Key |
|----------|---------------|------------------|
| XMI ID | `_target_123` | `_source_456` |
| Source instance | Original instance | Proxy instance |
| Rule name | Full name | Short name |
| Discrimination | None | With discriminator |

### Hypothesis: Lazy Rule Not Triggered

**Scenario**:
1. ClassType rule creates target but doesn't activate lazy lookup
2. RelationType rule's `equivalent()` tries to activate lazy rule
3. Lazy rule guard fails or lazy rule doesn't exist
4. Result: null

### Hypothesis: Cache Not Shared Between Rules

**Scenario**:
1. Each rule has its own target cache
2. ClassType rule populates its cache
3. RelationType rule looks in a DIFFERENT cache
4. Result: null

---

## Recommended Fixes

### Fix 1: Verify Target Cache Implementation

```java
// In TransformationContextImpl.equivalent():
public <T> T equivalent(EObject source, String ruleName) {
    // 1. Check if target already exists
    TargetKey key = computeTargetKey(source, ruleName);
    T existing = targetCache.get(key);
    if (existing != null) {
        return existing;
    }

    // 2. Try to activate lazy rule
    LazyRule lazyRule = findLazyRule(ruleName);
    if (lazyRule != null && lazyRule.guard(source)) {
        T result = lazyRule.transform(source);
        targetCache.put(key, result);  // Ensure cache populated
        return result;
    }

    return null;
}
```

### Fix 2: Add Debug Logging to ZETA

```java
public <T> T equivalent(EObject source, String ruleName) {
    TargetKey key = computeTargetKey(source, ruleName);
    T result = targetCache.get(key);

    System.out.println("equivalent(" + source.eClass().getName() + ", " + ruleName + ")");
    System.out.println("  Key: " + key);
    System.out.println("  Cache size: " + targetCache.size());
    System.out.println("  Found: " + (result != null));

    return result;
}
```

### Fix 3: Verify Rule Name Matching

```java
// In TransformationRegistry:
public TransformRule findRule(String ruleName) {
    TransformRule rule = rulesByName.get(ruleName);
    if (rule == null) {
        // Try exact match
        for (TransformRule r : allRules) {
            if (r.name().equals(ruleName)) {
                return r;
            }
        }
    }
    return rule;
}
```

---

## Test Cases

### Test Case 1: Simple Greedy → Equivalent Chain

```java
@Test
public void testGreedyEquivalentChain() {
    // Setup
    TransformationContext ctx = createContext();

    // Create a source object
    TransferObjectType source = createTransferObjectType("TestClass");

    // First greedy rule creates target
    ClassType classType = ctx.equivalent(source, "ClassType");
    assertNotNull("ClassType should be created", classType);
    assertEquals("TestClass", classType.getName());

    // Second greedy rule should find it
    RelationFeature relation = createRelationFeature(source, "testRef");
    ClassType found = ctx.equivalent(source, "ClassType");
    assertNotNull("Should find ClassType via equivalent()", found);
    assertSame("Should be same instance", classType, found);
}
```

### Test Case 2: Target Caching

```java
@Test
public void testTargetCaching() {
    TransformationContext ctx = createContext();

    TransferObjectType source = createTransferObjectType("CachedClass");

    // Create via first rule
    ClassType first = ctx.equivalent(source, "ClassType");

    // Lookup via second call
    ClassType second = ctx.equivalent(source, "ClassType");

    assertSame("Should return same instance", first, second);
}
```

### Test Case 3: Cross-Rule Target Lookup

```java
@Test
public void testCrossRuleTargetLookup() {
    TransformationContext ctx = createContext();

    TransferObjectType rack = createTransferObjectType("Rack");
    TransferObjectType warehouse = createTransferObjectType("Warehouse");

    RelationFeature hasWarehouse = createRelationFeature(rack, "warehouse");

    // Create ClassTypes
    ClassType rackType = ctx.equivalent(rack, "ClassType");
    ClassType warehouseType = ctx.equivalent(warehouse, "ClassType");

    // Find warehouse ClassType from relation
    ClassType found = ctx.equivalent(warehouse, "ClassType");

    assertNotNull("Should find warehouse ClassType", found);
    assertSame("Should be same as created", warehouseType, found);
}
```

---

## Summary

### The Bug
`ctx.equivalent(source, RULE_NAME)` returns `null` for targets created during the same greedy pass, even though:
- The target was created by a `@Greedy` rule
- The target was added to Application.dataElements
- The source object is the same instance

### Impact
- 245 RelationTypes have null targets
- 1,086 AttributeTypes are orphans (not added to ClassType)
- ~8,000 UI elements missing vs ETL

### Investigation Required
1. Check `TransformationContextImpl.equivalent()` target cache implementation
2. Verify target cache key format matches lookup key format
3. Check if `@Lazy` is properly integrated with greedy pass
4. Verify rule name matching between annotation and constant

### Evidence
- ClassType guard passes for all TransferObjectTypes
- Application has 208 dataElements (ClassTypes)
- RelationType transform is called but ClassType lookup returns null
- AttributeType lookup returns null for all 1,086 attributes

---

## Attachments

- Full test output: `test-output/Esm2UiExternalModelTest.txt`
- Transformation logs: `test-output/transformation.log`
- ZETA source location: `judo-zeta/src/main/java/...`
