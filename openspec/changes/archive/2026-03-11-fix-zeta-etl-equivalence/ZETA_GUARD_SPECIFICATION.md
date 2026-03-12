# Zeta Framework: @Greedy Element Visibility Specification

## Issue Summary

**Original Hypothesis (INCORRECT)**: ZETA guards block `equivalent()` calls while Epsilon allows bypass via `@lazy`.

**Actual Finding**: Both ETL and ZETA skip most source elements even without guards. The difference is in which elements are "visible" to `@greedy` iteration.

## Key Discovery

### Source Model Analysis

```
Source model TransferObjectTypes: 206
ETL ClassTypes created: 133 (skipped 73 types) - NO GUARD
ZETA ClassTypes created: 135 (skipped 71 types) - instanceof TransferObjectType guard
```

**Critical observation**: ETL skips 73 types WITHOUT any guard! This means:
1. Guards are NOT the issue
2. Something else controls which elements are processed by `@greedy`

### What This Means

ETL's `@greedy` annotation does NOT iterate over ALL instances of the source type in the model. There is implicit filtering happening at the Epsilon engine level.

---

## Root Cause Analysis - CONFIRMED

### The 2 Extra Types are Orphan Input Types

Investigation confirmed that both extra TransferObjectTypes are **orphan input types**:

```
entities::PartnerForOperationInput:
  Resource: rackinspect-esm.model (same as all types)
  Container: PackageImpl (entities)
  Mapping: YES
  ActorType: NULL
  Referencing operations: NONE (orphan input type)

services::fault_registry_services::ErrorQualificationInstanceInput:
  Resource: rackinspect-esm.model (same as all types)
  Container: PackageImpl (fault_registry_services)
  Mapping: NO
  ActorType: NULL
  Referencing operations: NONE (orphan input type)
```

### Why ETL Doesn't Process Them

ETL's `@greedy` combined with `@lazy` has implicit "activity-based" processing:
- Elements that are never referenced via `equivalent()` are never processed
- Since no operation references these types as input/output, they're never "activated"
- This is an implicit behavior of Epsilon's model traversal

### Why ZETA Creates Them

ZETA's `@Greedy` eagerly processes ALL matching source elements:
- Uses EMF's `getAllContents()` to iterate over all instances
- No implicit activity-based filtering
- Both orphan types pass the `instanceof TransferObjectType` guard

---

## Investigation Tasks - COMPLETED

### Task 1: Analyze ETL's Element Iteration ✅

ETL's @greedy combined with @lazy has implicit "activity-based" processing - elements never referenced via `equivalent()` are never processed.

### Task 2: Compare EMF Resource Structure ✅

All 206 TransferObjectTypes are in the **same EMF resource** (rackinspect-esm.model). Resource scope is NOT the differentiator.

### Task 3: Check Containment ✅

All types are properly contained (no orphan containers). The 2 extra types are "orphans" in the sense that no operation references them as input/output.

### Task 4: Check Operation References ✅

Confirmed that both extra types have **no referencing operations** - they're orphan input types never used by any operation.

---

## Resolution

### Accept Discrepancy (Chosen)

The current behavior is acceptable:
- ZETA creates 2 extra ClassTypes (1.5% difference)
- All 133 ETL ClassTypes are present in ZETA output
- Extra types are harmless orphan input types
- No functional issues

### Potential Future Enhancement

If exact matching is required, ZETA could implement "activity-based" processing:
- Track which elements are referenced via `equivalent()`
- Only process elements that are "activated" during transformation
- This would match Epsilon's implicit filtering behavior

---

## Updated Understanding

### What We Know Now

| Aspect | Finding |
|--------|---------|
| Guard bypass | **NOT the issue** - guards ARE evaluated in Epsilon |
| Element count | ETL: 133, ZETA: 135 (2 extra) |
| Source elements | 206 TransferObjectTypes in model |
| ETL skipping | 73 types skipped WITHOUT any guard |
| ZETA skipping | 71 types skipped WITH instanceof guard |
| Real difference | 2 types visible to ZETA but not ETL |

### What We Don't Know Yet

1. How does ETL's @greedy iterate over source elements?
2. Why are 73 types invisible to ETL's iteration?
3. What's special about the 2 extra types in ZETA?

---

## Next Steps

1. **Investigate Epsilon source code** - Understand @greedy element iteration
2. **Check EMF resources** - Are the 2 extra types in different resources?
3. **Check containment** - Are all types properly contained?
4. **Compare with ZETA** - How does ZETA's @Greedy iterate?

---

## Previous Specification (Deprecated)

The `GuardScope` proposal in the original specification is **NOT needed**. The issue is not about guard bypassing but about element visibility during @greedy iteration.

---

## References

- Epsilon ETL Source: https://github.com/eclipse/epsilon/blob/main/plugins/org.eclipse.epsilon.etl.engine/src/org/eclipse/epsilon/etl/dom/TransformationRule.java
- Epsilon FastTransformationStrategy: https://github.com/eclipse/epsilon/blob/main/plugins/org.eclipse.epsilon.etl.engine/src/org/eclipse/epsilon/etl/strategy/FastTransformationStrategy.java
- JUDO Tatami ESM2UI: ClassTransformations.java
- Benchmark test: RackInspectBenchmarkTest.java
