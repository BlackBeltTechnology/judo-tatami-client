# ZETA Framework Bug Report

**Date:** 2025-12-28 (Updated: 2025-12-29)
**Reporter:** ESM2UI Transformation Team
**ZETA Version:** `1.0.0.20251229_094824_87e068de_feature_JNG_6349_AddZetaValidatiob`

---

## Status Update

### Fixed Issues:
1. **StackOverflow in `equivalentDiscriminated()`** - FIXED
2. **Elements not added to target Resource** - FIXED with `ctx.setAutoAddRootElements(true)`
3. **@Extends Mechanism Not Working** - FIXED in version `1.0.0.20251229_094824_87e068de`

### Current State:
- Transformation produces valid models
- **ZETA is ~5x FASTER than ETL** on RackInspect model
- Element counts show discrepancies (ZETA: 25798, ETL: 23500)
- **All framework issues resolved** - remaining discrepancies are transformation logic issues

---

## Previously Fixed: @Extends Mechanism (RESOLVED)

### Description
The `@Extends` annotation for transformation rule inheritance does not properly apply abstract rule logic to concrete rules. Properties set in abstract rules are not being applied to the concrete rule's target object.

### Example
Abstract rule sets `name`:
```java
@TransformRule(name = ABSTRACT_VISUAL_ELEMENT_ACTION_DEFINITION)
@Abstract
public TransformFunction<VisualElement, ActionDefinition> abstractVisualElementActionDefinition() {
    return (source, ctx) -> {
        ActionDefinition target = ctx.createTarget(ActionDefinition.class);
        target.setName(EsmVisualElementExtensions.fqName(source) + "::...");  // Sets name
        return target;
    };
}
```

Concrete rule extends it but name is not set:
```java
@TransformRule(name = "ActionButtonSubmitActionDefinition")
@Extends(ABSTRACT_VISUAL_ELEMENT_ACTION_DEFINITION)  // Should inherit name setting
public TransformFunction<ActionButton, CustomActionDefinition> actionButtonSubmitActionDefinition() {
    return (source, ctx) -> {
        CustomActionDefinition target = ctx.createTarget(CustomActionDefinition.class);
        // name NOT set - expected @Extends to apply it
        target.setActionName("SUBMIT");
        return target;
    };
}
```

### Resolution
Fixed in ZETA version `1.0.0.20251229_094824_87e068de_feature_JNG_6349_AddZetaValidatiob`. The `@Extends` annotation now correctly executes parent rule logic before child rule.

---

## Element Count Discrepancies

ZETA creates more elements than ETL in some categories:

| Element Type | ETL | ZETA | Difference |
|--------------|-----|------|------------|
| BackActionDefinition | base | +600 | Extra |
| OpenPageActionDefinition | base | +563 | Extra |
| RefreshActionDefinition | base | +529 | Extra |
| Action | base | -1122 | Missing |
| Button | base | -679 | Missing |
| Icon | base | -369 | Missing |

This suggests some transformation rules are creating duplicate ActionDefinitions while not creating their corresponding Actions/Buttons.

---

## Issue 1: Elements Not Added to Target Resource (CRITICAL)

### Description
Elements created using `ctx.createTarget(Class)` are instantiated correctly and added to their parent containers, but **root elements are not added to the target EMF Resource**. This results in the transformation producing almost no output.

### Expected Behavior
- When `ctx.registerTargetPackage(EPackage, true)` is called with `true`, root elements should be automatically added to the target Resource
- Output model should contain all transformed elements (~23,500 for RackInspect model)

### Actual Behavior
- Elements are created (confirmed via logging)
- Elements are added to parent containers (e.g., `classType.getAttributes().add(attributeType)`)
- **Root elements are NOT added to the target Resource**
- Output model contains only **2 elements** instead of **23,500**

### Evidence

**Test Output:**
```
ESM elements: 8010
Transformation completed in 3295ms, processed 8009 elements
ETL output elements:  23500
ZETA output elements: 2
```

**Log showing elements ARE being created:**
```
AttributeType name - container=Entity0, classType=Entity0 (id=1353172779)
Added to classType.attributes (size now 1)
Created AttributeType [name] into [Entity0], isProfilePicture=false
```

**Model Comparison:**
```
DIFFERENCES FOUND: 1
  - [0]: Type mismatch: expected Application, actual ParameterlessCallOperationActionDefinition

Application: 1 missing (ETL has 1, ZETA has 0)
ClassType: 133 missing
PageDefinition: 566 missing
... (thousands more missing)
```

### Reproduction Steps

1. Use ZETA version `1.0.0.20251228_101757_6d268f5c_feature_JNG_6349_AddZetaValidatiob`
2. Run transformation with:
   ```java
   ctx.registerTargetPackage(UiPackage.eINSTANCE, true);
   ctx.registerTargetPackage(DataPackage.eINSTANCE, true);
   ```
3. Execute transformation rules that use `ctx.createTarget()`
4. Observe that target ResourceSet contains only 2 elements

### Affected Code Pattern

```java
// In Esm2UiZetaTransformation.java
ctx.registerTargetPackage(UiPackage.eINSTANCE, true);  // true = add to resource
ctx.registerTargetPackage(DataPackage.eINSTANCE, true);

// In transformation rules (e.g., ActorTypeTransformations.java)
Application target = ctx.createTarget(Application.class);  // Should be added to resource
```

### Test Cases
- `Esm2UiBenchmarkTest.benchmarkTransformations` - Fails with "Application should be created"
- `RackInspectBenchmarkTest.benchmarkRackInspectTransformation` - Shows 2 vs 23500 elements

---

## Issue 2: StackOverflow Fixed (VERIFIED)

The previous StackOverflow issue in `ctx.equivalentDiscriminated()` has been successfully fixed. The infinite recursion no longer occurs when lazy rules call `equivalentDiscriminated()` for elements that trigger the same rule chain.

**Previous stack trace (now fixed):**
```
at TransformationContext.equivalentDiscriminated(TransformationContext.java:749)
at TabularReferenceFieldActionUtils.createTabularReferenceTableRowViewAction(...)
at TabularReferenceFieldActionUtils.calculateTabularReferenceFieldActions(...)
at RelationFeatureViewTransformations.lambda$relationFeatureView$0(...)
at TransformRuleDescriptor.execute(TransformRuleDescriptor.java:418)
at TransformationContext.equivalentDiscriminated(TransformationContext.java:749)
... (infinite loop)
```

---

## Technical Analysis

### Root Cause Hypothesis

The `registerTargetPackage(EPackage, boolean addToResource)` method or the internal `createTarget()` implementation likely changed how elements are added to the target Resource.

Possible causes:
1. The `addToResource=true` flag is being ignored
2. Root element detection logic changed
3. Resource addition deferred but never executed
4. Elements tracked internally but not committed to Resource

### What Works
- Element instantiation via `ctx.createTarget()`
- Element containment (adding to parent's collections)
- Equivalence tracking (`ctx.equivalent()` lookups)
- Guard method evaluation
- Transformation rule execution

### What's Broken
- Root element addition to target Resource
- `registerTargetPackage(..., true)` automatic resource addition

---

## Suggested Investigation Areas

1. **TransformationContext.createTarget()**
   - Check if elements are being tracked for resource addition
   - Verify the `addToResource` flag from `registerTargetPackage` is respected

2. **TransformationContext.registerTargetPackage()**
   - Verify the boolean flag is stored and used correctly
   - Check if there's a "commit" step that needs to be called

3. **Resource addition timing**
   - Elements may need to be added during or after transformation
   - Check if there's a finalization step that was removed/broken

---

## Environment

- **Java Version:** 17+
- **EMF Version:** 2.x (from judo-meta-ui)
- **Test Model:** RackInspect ESM model (8010 elements)
- **Build Tool:** Maven 3.9.4

---

## Workaround

Currently none available. The transformation cannot produce valid output with this ZETA version.

---

## Priority

**CRITICAL** - Transformation produces no usable output. Blocks all ESM2UI ZETA development.
