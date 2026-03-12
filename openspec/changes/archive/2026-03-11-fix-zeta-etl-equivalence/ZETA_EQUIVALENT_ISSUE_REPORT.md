# ZETA Framework Issue Report: ctx.equivalent() Returns Null for Greedy Pass Targets

**Date**: 2026-01-05
**Issue ID**: ZETA-EQ-001
**Severity**: Critical (Blocks full ETL equivalence)
**Component**: judo-zeta transformation framework
**Affected Module**: judo-tatami-esm2ui
**ZETA Version**: 1.0.0-SNAPSHOT (tested, issue persists)

---

## Executive Summary

The `ctx.equivalent(source, RULE_NAME)` method returns `null` when trying to retrieve targets created during the greedy pass, even though the greedy rule's guard passes and the target is successfully created. This causes cascade failures across multiple transformation rules.

### Impact Summary

| Element Type | ETL Count | ZETA Count | Gap | Root Cause |
|-------------|-----------|------------|-----|------------|
| RelationType.target | 245 | 0 | 245 | ctx.equivalent() returns null |
| AttributeType (in ClassType) | 646 | 18 | 628 | ctx.equivalent() returns null |
| Total UI Elements | 23,632 | 15,496 | 8,136 | Multiple issues |

**ZETA Performance**: 2.7x faster than ETL (5,694ms vs 15,352ms)

---

## Problem Description

### Symptoms
1. `ctx.equivalent(source.getTarget(), CLASS_TYPE)` returns `null` for valid TransferObjectTypes
2. `RelationType.target` is null for all 245 relations
3. 1,086 AttributeTypes created but 0 successfully added to ClassTypes
4. Only 18 AttributeTypes visible in comparison (orphans from different code path)
5. 136 dataElements found vs 208 expected (72 ClassType naming differences)

### Reproduction Steps
1. Run `Esm2UiExternalModelTest` in judo-tatami-esm2ui
2. Observe the test output shows `dataElements: size=136 vs size=208`
3. Check comparison differences showing `RelationType:*.target: ClassType:... vs null`
4. Check logs showing "Failed to find ClassType for container: *" (1086 occurrences)

---

## Transformation Flow Analysis

### Expected Flow (ETL Behavior)

```
1. Load ESM Model
   └─ TransferObjectTypes: [Rack, Warehouse, Brand, ...]

2. Greedy Pass - ClassType Rule
   └─ For each TransferObjectType matching guard:
      └─ Create ClassType target
      └─ Cache target in context
      └─ Add to Application.dataElements

3. Greedy Pass - RelationType Rule
   └─ For each exposed RelationFeature:
      └─ Create RelationType target
      └─ Call ctx.equivalent(source.getTarget(), CLASS_TYPE)
      └─ ← SHOULD FIND ClassType created in step 2
      └─ Set RelationType.target = found ClassType
```

### Actual Flow (ZETA Behavior)

```
1. Load ESM Model
   └─ TransferObjectTypes: [Rack, Warehouse, Brand, ...]

2. Greedy Pass - ClassType Rule
   └─ ClassType guard: PASSED for RackElement
   └─ ClassType guard: PASSED for User
   └─ ClassType guard: PASSED for PriceModifierData
   └─ ... (all TransferObjectTypes pass guard)
   └─ Create ClassType targets
   └─ Add to Application.dataElements (208 total)

3. Greedy Pass - RelationType Rule
   └─ RelationType guard: PASSED for rack (TransferObjectType.rack)
   └─ Call ctx.equivalent(source.getTarget(), CLASS_TYPE)
   └─ ← RETURNS NULL! (should find ClassType for Rack)
   └─ Set RelationType.target = null ← BUG
```

---

## Call Stack Analysis

### Stack Trace 1: ClassType Greedy Pass (Working)

```
Thread: main
Entry: Esm2UiZetaTransformation.execute()

ClassTransformations.classType()
  ├─ classTypeGuard(): boolean - RETURNS true (TransferObjectType check)
  ├─ ctx.createTarget(ClassType.class) - Creates target
  ├─ target.setName(fqName(source)) - "services::rack_service::Rack"
  └─ application.getDataElements().add(target) - Added successfully

Context state after:
  └─ Cached targets: {Rack → ClassType, Warehouse → ClassType, ...}
```

### Stack Trace 2: RelationType Greedy Pass (Failing)

```
Thread: main
Entry: Esm2UiZetaTransformation.execute()

RelationFeatureTransformations.relationType()
  ├─ relationTypeGuard(): boolean - RETURNS true
  ├─ ctx.createTarget(RelationType.class) - Creates target
  └─ setAbstractRelationTypeProperties(target, source, ctx)
     └─ source.getTarget(): TransferObjectType (e.g., "Rack")
     ├─ ctx.equivalent(source.getTarget(), CLASS_TYPE)
     │   └─ ← RETURNS NULL! (BUG)
     └─ target.setTarget(null) - Sets null
```

---

## Code Locations

### File 1: ClassTransformations.java

**Location**: `judo-tatami-esm2ui/src/main/java/hu/blackbelt/judo/tatami/esm2ui/zeta/transformations/structure/ClassTransformations.java`

```java
@TransformRule(
    name = CLASS_TYPE,  // "ClassType"
    description = "Transform ESM Class to UI ClassType"
)
@Greedy
@Primary
@Lazy
@Guard(method = "classTypeGuard")
public TransformFunction<Class, ClassType> classType() {
    return (source, ctx) -> {
        ActorType actorType = ctx.getAttribute("actorType");
        ClassType target = ctx.createTarget(ClassType.class);

        // Set properties
        target.setName(fqName(source));  // "services::rack_service::Rack"
        target.setTransferObjectTypeName(transferObjectTypeName(source));
        // ... more setup

        // Add to Application
        Application application = ctx.equivalent(actorType, APPLICATION);
        if (application != null && !application.getDataElements().contains(target)) {
            application.getDataElements().add(target);
        }

        return target;
    };
}

public boolean classTypeGuard(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
    return eObject instanceof TransferObjectType;
}
```

**Issue**: Rule has `@Greedy` but no `@ActivityBased`. Target created and added to Application, but may not be properly cached for `ctx.equivalent()` lookup.

### File 2: RelationFeatureTransformations.java

**Location**: `judo-tatami-esm2ui/src/main/java/hu/blackbelt/judo/tatami/esm2ui/zeta/transformations/structure/RelationFeatureTransformations.java`

```java
@TransformRule(
    name = RELATION_TYPE,  // "RelationType"
    description = "Transform ESM RelationFeature to UI RelationType"
)
@Greedy
@Guard(method = "relationTypeGuard")
public TransformFunction<RelationFeature, RelationType> relationType() {
    return (source, ctx) -> {
        ActorType actorType = ctx.getAttribute("actorType");
        RelationType target = ctx.createTarget(RelationType.class);

        // Set abstract properties
        setAbstractRelationTypeProperties(target, source, ctx);

        // Add to container class type
        if (source.eContainer() instanceof Class) {
            ClassType classType = ctx.equivalent((Class) source.eContainer(), CLASS_TYPE);
            if (classType != null) {
                classType.getRelations().add(target);
            }
        }

        return target;
    };
}

private void setAbstractRelationTypeProperties(RelationType target, RelationFeature source,
        hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
    // ... other properties

    // Set target class type
    ClassType targetType = ctx.equivalent(source.getTarget(), CLASS_TYPE);  // ← RETURNS NULL
    target.setTarget(targetType);

    // ... other setup
}
```

**Issue**: `ctx.equivalent(source.getTarget(), CLASS_TYPE)` returns null even though ClassType was created.

### File 3: Esm2UiZetaTransformation.java

**Location**: `judo-tatami-esm2ui/src/main/java/hu/blackbelt/judo/tatami/esm2ui/zeta/Esm2UiZetaTransformation.java`

```java
// Line 278: ETL compatibility mode enabled
ctx.setEtlCompatibilityMode(true);

// Line 296: Also on executor
TransformationExecutor executor = TransformationExecutor.builder()
        .registry(registry)
        .context(ctx)
        .parallel(parallel)
        .etlCompatibilityMode(true)  // Enable activity-based processing
        .build();

// Line 310: Execute transformation
executor.transform(sourceElements);
```

---

## ZETA Framework Internal Analysis

### Hypothesis 1: Target Caching Issue

The ZETA framework may not be properly caching targets created by `@Greedy` rules for subsequent `@Greedy` rule lookups via `ctx.equivalent()`.

**Possible locations in ZETA framework**:
1. `TransformationContextImpl.equivalent()` - target lookup logic
2. `TransformationEngine` - greedy pass execution order
3. `TargetCache` - target storage/retrieval mechanism

### Hypothesis 2: ID Generation Mismatch

The target ID generated by `ctx.createTarget()` may not match the lookup key used by `ctx.equivalent()`.

**Investigation needed**:
- Compare XMI IDs of created ClassType targets
- Check if lookup uses same ID format

### Hypothesis 3: Rule Name Mismatch

The rule name constant may not match the actual rule registration name.

**Verification**:
```java
// In Esm2UiConstraintNames.java (line 54)
public static final String CLASS_TYPE = "ClassType";

// Does this match @TransformRule(name = CLASS_TYPE)?
```

### Hypothesis 4: Source Object Identity

The `source.getTarget()` object passed to `ctx.equivalent()` may not be the same object instance that was passed to the ClassType rule.

**Possible causes**:
- EMF proxies resolving to different instances
- Object cloning during transformation
- Resource set differences

---

## Diagnostic Evidence

### Evidence 1: Guard Execution Log

```
ClassType guard: PASSED for RackElement (type: TransferObjectTypeImpl)
ClassType guard: PASSED for User (type: TransferObjectTypeImpl)
ClassType guard: PASSED for PriceModifierData (type: TransferObjectTypeImpl)
...
```

**Conclusion**: ClassType rule's guard is called for all TransferObjectTypes during greedy pass.

### Evidence 2: Application DataElements Count

```
postExecution: Application services::GenericUser has 208 dataElements
```

**Conclusion**: 208 ClassTypes were successfully created and added to Application.

### Evidence 3: RelationType Target Lookup

```
RelationType TRANSFORM entering for: rack
Looking up ClassType for: Rack (container: PackageImpl)
ClassType lookup result for Rack: NULL  ← BUG
```

**Conclusion**: RelationType transform is called, but ClassType lookup returns null.

### Evidence 4: RelationType Cascade Failure

All 245 RelationTypes have null targets:
```
RelationType:brands.target: ClassType:services::item_service::Brand vs null
RelationType:partners.target: ClassType:services::partner_service::Partner vs null
... (all 245 relations show same pattern)
```

### Evidence 5: AttributeType Cascade Failure (2026-01-05 Update)

```
AttributeTypes created: 1,086
Successfully added to ClassType: 0
"Failed to find ClassType for container: Address" - 1086 occurrences
```

**Investigation**:
- AttributeType rule has `@Greedy` annotation
- At line 124: `ClassType classType = ctx.equivalent(container, CLASS_TYPE);`
- This returns null, so AttributeType is NOT added to ClassType.attributes
- The 18 AttributeTypes visible in comparison are orphans from a different code path

### Evidence 6: Final Element Count

```
UI Elements : 23632 (ETL) vs 15496 (ZETA)
dataElements: 136 (ZETA) vs 208 (ETL)
```

**Conclusion**: 72 ClassTypes not matching in comparison (naming or structural differences), and all RelationType.target and most AttributeType are null due to ctx.equivalent() failure.

---

## Test Case for Reproduction

```java
@Test
public void testClassTypeEquivalentLookup() {
    // Setup
    Esm2UiZetaTransformation transformation = new Esm2UiZetaTransformation();
    TransformationContext ctx = transformation.createContext(...);

    // Get a TransferObjectType from the model
    TransferObjectType rackType = findTransferObjectType("Rack");

    // Execute ClassType rule
    ClassType classType = ctx.equivalent(rackType, CLASS_TYPE);

    // Should find the ClassType created during greedy pass
    assertNotNull("ClassType should not be null", classType);
    assertEquals("services::rack_service::Rack", classType.getName());
}
```

---

## Root Cause Probability Matrix

| Hypothesis | Probability | Confidence | Investigation Required |
|------------|-------------|------------|------------------------|
| Target caching issue | 60% | High | Check TransformationContextImpl equivalent() |
| ID generation mismatch | 20% | Medium | Compare target ID formats |
| Rule name mismatch | 5% | Low | Verify constant vs annotation |
| Source object identity | 15% | Medium | Check EMF proxy resolution |

---

## Recommended Fixes

### Fix 1: Add @ActivityBased to ClassType Rule

**Hypothesis**: `@ActivityBased` ensures targets are indexed for `ctx.equivalent()` lookups.

```java
@TransformRule(name = CLASS_TYPE)
@Greedy
@Primary
@Lazy
@ActivityBased  // ← ADD THIS
@Guard(method = "classTypeGuard")
public TransformFunction<Class, ClassType> classType() {
```

**Risk**: May change greedy behavior - needs testing.

### Fix 2: Verify Target Cache Indexing

In ZETA framework, verify that targets created by `@Greedy` rules are properly indexed for subsequent `ctx.equivalent()` calls from other `@Greedy` rules.

**Location**: `TransformationContextImpl.java` - `equivalent()` method

### Fix 3: Use Unique Rule Names

Ensure rule names are unique and match exactly between:
- `@TransformRule(name = ...)` annotation
- `Esm2UiConstraintNames` constants
- `ctx.equivalent(source, RULE_NAME)` calls

### Fix 4: Implement Fallback with Logging

Temporary workaround to identify which lookups are failing:

```java
ClassType targetType = ctx.equivalent(source.getTarget(), CLASS_TYPE);
if (targetType == null) {
    LOG.error("ClassType lookup failed for: {}", source.getTarget().getName());
    // Fallback or throw exception to fail fast
}
```

---

## Files Modified During Investigation

| File | Change |
|------|--------|
| `ClassTransformations.java` | Added/removed @ActivityBased, added logging |
| `RelationFeatureTransformations.java` | Added detailed logging, removed logging |
| `EsmActorTypeExtensions.java` | Removed @Cached from getExposedRelations() |
| `VisualElementTransformations.java` | Removed MenuItem exclusion from guard |
| `MenuItemAccessTransformations.java` | Changed to named equivalent() |
| `MenuItemOperationTransformations.java` | Changed to named equivalent() |
| `IconTransformations.java` | Changed to named equivalent() |
| `DataFeatureTransformations.java` | Added logging to diagnose AttributeType gap |

## Key Diagnostic Findings

### Finding 1: ClassType Guard Passes
```
ClassType guard: PASSED for RackElement (type: TransferObjectTypeImpl)
ClassType guard: PASSED for User (type: TransferObjectTypeImpl)
```
**Conclusion**: ClassType rule is invoked for all TransferObjectTypes during greedy pass.

### Finding 2: Application Has 208 dataElements
```
postExecution: Application services::GenericUser has 208 dataElements
```
**Conclusion**: ClassTypes ARE being created and added to Application.

### Finding 3: RelationType Transform Called but ClassType Lookup Fails
```
RelationType TRANSFORM entering for: rack
Looking up ClassType for: Rack (container: PackageImpl)
ClassType lookup result for Rack: NULL
```
**Conclusion**: ctx.equivalent() cannot find ClassType created in step 1.

### Finding 4: AttributeType Cascade Failure
```
Failed to find ClassType for container: Address (1086 occurrences)
Added AttributeType to ClassType: 0
```
**Conclusion**: Same issue affects AttributeType rule. 1086 AttributeTypes created as orphans.

---

## Next Steps for ZETA Framework Fix

1. **Examine TransformationContextImpl.equivalent()**
   - Trace how targets are looked up
   - Check if greedy pass targets are indexed

2. **Examine TargetCache implementation**
   - Verify targets from @Greedy rules are cached
   - Check lookup key generation

3. **Examine TransformationEngine execution order**
   - Verify greedy pass creates all targets before lookups
   - Check for parallel execution issues

4. **Add integration test to ZETA framework**
   - Test @Greedy → ctx.equivalent() → @Greedy pattern
   - Verify targets are found across rule invocations

---

## Contact Information

**Reported by**: Robson <robson@blackbelt.hu>
**Module**: judo-tatami-esm2ui
**Related Issue**: JNG-6349 (Add Zeta Validation)
