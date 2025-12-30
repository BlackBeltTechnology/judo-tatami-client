# ZETA Framework Fix Suggestion: @Extends Mechanism

**Date:** 2025-12-29
**Reporter:** ESM2UI Transformation Team
**Priority:** High
**Type:** Feature Fix / Enhancement
**Status:** ✅ IMPLEMENTED in version `1.0.0.20251229_094824_87e068de_feature_JNG_6349_AddZetaValidatiob`

---

> **UPDATE 2025-12-29**: This fix has been implemented in ZETA. The `@Extends` annotation now works correctly. This document is preserved for reference.

---

## Executive Summary

The `@Extends` annotation in ZETA does not execute parent rule logic, making it impossible to share common transformation code across related rules. This forces developers to duplicate code in every concrete rule, violating DRY principles and making maintenance difficult.

---

## Current Behavior (Broken)

When a rule uses `@Extends`, the parent rule's transformation function is **never executed**:

```java
@TransformRule(name = "AbstractActionDefinition")
@Abstract
public TransformFunction<VisualElement, ActionDefinition> abstractActionDefinition() {
    return (source, ctx) -> {
        ActionDefinition target = ctx.createTarget(ActionDefinition.class);
        target.setName(fqName(source) + "::Action");
        target.setSourceId(getId(source));
        return target;
    };
}

@TransformRule(name = "BackActionDefinition")
@Extends("AbstractActionDefinition")
public TransformFunction<View, BackActionDefinition> backActionDefinition() {
    return (source, ctx) -> {
        BackActionDefinition target = ctx.createTarget(BackActionDefinition.class);
        // BUG: target.name is NULL - parent rule was not executed
        // BUG: target.sourceId is NULL - parent rule was not executed
        target.setIsBackAction(true);
        return target;
    };
}
```

**Result:** `target.name` and `target.sourceId` are `null` because the abstract rule's logic never runs.

---

## Expected Behavior (ETL Reference)

In Epsilon ETL, the `extends` keyword works correctly:

```etl
@abstract
rule AbstractActionDefinition
    transform s: ESM!VisualElement
    to t: UI!ActionDefinition {
        t.name = s.fqName() + "::Action";
        t.sourceId = s.getId();
    }

rule BackActionDefinition
    transform s: ESM!View
    to t: UI!BackActionDefinition
    extends AbstractActionDefinition {
        // t.name and t.sourceId are ALREADY SET by parent rule
        t.isBackAction = true;
    }
```

**Result:** `t.name` and `t.sourceId` are set by the parent rule before the child rule executes.

---

## Impact Analysis

### Affected Use Cases

1. **ActionDefinition Hierarchy** - 50+ rules share common `name`, `sourceId`, `label` initialization
2. **ClassType Hierarchy** - 20+ rules share common `fqName`, `package` setup
3. **PageDefinition Hierarchy** - 30+ rules share container and navigation setup
4. **Attribute/Reference Types** - 15+ rules share type binding logic

### Code Duplication Without @Extends

Without working `@Extends`, we must duplicate code across all 115+ transformation rules:

```java
// Must copy this to EVERY ActionDefinition rule (50+ times)
private void initActionDefinition(ActionDefinition target, VisualElement source) {
    target.setName(EsmVisualElementExtensions.fqName(source) + "::" + getActionSuffix(target));
    target.setSourceId(IdExtensions.getId(source));
    target.setLabel(source.getLabel());
    target.setIcon(source.getIcon());
    // ... 10+ more common properties
}
```

### Maintenance Burden

- **50+ ActionDefinition rules** each call `initActionDefinition()`
- **Any change to common logic** requires verifying all callers
- **Easy to forget** calling the helper in new rules
- **No compile-time enforcement** of inheritance contract

---

## Suggested Fix Approach

### Option A: Execute Parent Rule Before Child (Recommended)

When `@Extends` is present, execute the parent rule's transform function first, then pass the result to the child rule:

```java
// Pseudocode for TransformRuleDescriptor.execute()
public Object execute(Object source, TransformationContext ctx) {
    Object target;

    if (hasExtendsAnnotation()) {
        // 1. Execute parent rule first
        TransformRuleDescriptor parentRule = ctx.getRule(extendsRuleName);
        target = parentRule.execute(source, ctx);

        // 2. Execute child rule with parent's target
        target = childTransformFunction.apply(source, ctx, target);
    } else {
        // No inheritance - execute normally
        target = transformFunction.apply(source, ctx);
    }

    return target;
}
```

**Child rule signature change:**
```java
// Current (broken)
@FunctionalInterface
public interface TransformFunction<S, T> {
    T apply(S source, TransformationContext ctx);
}

// Proposed (with parent target)
@FunctionalInterface
public interface ExtendingTransformFunction<S, T> {
    T apply(S source, TransformationContext ctx, T parentTarget);
}
```

**Usage:**
```java
@TransformRule(name = "BackActionDefinition")
@Extends("AbstractActionDefinition")
public ExtendingTransformFunction<View, BackActionDefinition> backActionDefinition() {
    return (source, ctx, target) -> {
        // target already has name, sourceId set by parent
        target.setIsBackAction(true);
        return target;
    };
}
```

### Option B: Mixin-Style Composition

Allow multiple `@Extends` and compose behaviors:

```java
@TransformRule(name = "BackActionDefinition")
@Extends({"AbstractActionDefinition", "AbstractNavigableAction"})
public TransformFunction<View, BackActionDefinition> backActionDefinition() {
    return (source, ctx) -> {
        // Framework calls all parent rules in order, passing target through chain
        BackActionDefinition target = ctx.createTarget(BackActionDefinition.class);
        target.setIsBackAction(true);
        return target;
    };
}
```

### Option C: Template Method Pattern

Abstract rule defines template, child provides specific parts:

```java
@TransformRule(name = "AbstractActionDefinition")
@Abstract
public abstract class AbstractActionDefinitionRule<S extends VisualElement, T extends ActionDefinition> {

    // Template method - called by framework
    public final T transform(S source, TransformationContext ctx) {
        T target = createTarget(source, ctx);
        initCommon(target, source);      // Abstract rule logic
        initSpecific(target, source, ctx); // Child rule logic
        return target;
    }

    protected void initCommon(T target, S source) {
        target.setName(fqName(source) + "::Action");
        target.setSourceId(getId(source));
    }

    protected abstract T createTarget(S source, TransformationContext ctx);
    protected abstract void initSpecific(T target, S source, TransformationContext ctx);
}

// Child implementation
@TransformRule(name = "BackActionDefinition")
@Extends("AbstractActionDefinition")
public class BackActionDefinitionRule extends AbstractActionDefinitionRule<View, BackActionDefinition> {

    @Override
    protected BackActionDefinition createTarget(View source, TransformationContext ctx) {
        return ctx.createTarget(BackActionDefinition.class);
    }

    @Override
    protected void initSpecific(BackActionDefinition target, View source, TransformationContext ctx) {
        target.setIsBackAction(true);
    }
}
```

---

## Recommended Implementation: Option A

Option A is recommended because:

1. **Minimal API change** - Only adds optional parameter to transform function
2. **Backward compatible** - Existing rules without `@Extends` work unchanged
3. **Matches ETL semantics** - Behaves exactly like ETL `extends`
4. **Simple mental model** - "Parent runs first, child customizes"

### Implementation Steps

1. **Add `ExtendingTransformFunction` interface** with parent target parameter
2. **Modify `TransformRuleDescriptor`** to detect `@Extends` and chain execution
3. **Update rule resolution** to find parent rule by name
4. **Handle type covariance** - Child target type must be assignable from parent
5. **Add cycle detection** - Prevent `A extends B extends A`
6. **Update documentation** with examples

### Test Cases

```java
@Test
void extendsExecutesParentFirst() {
    // Given abstract rule sets name
    // When child rule executes
    // Then target.name is set by parent before child runs
}

@Test
void extendsChainWorksMultipleLevels() {
    // Given A extends B extends C
    // When A executes
    // Then C runs, then B, then A
}

@Test
void extendsWithDifferentTargetTypes() {
    // Given parent returns ActionDefinition
    // And child returns BackActionDefinition (subtype)
    // When child executes
    // Then child receives BackActionDefinition with parent properties
}

@Test
void extendsDetectsCycles() {
    // Given A extends B and B extends A
    // When transformation initializes
    // Then error is thrown
}

@Test
void extendsWorksWithGuards() {
    // Given parent has guard that passes
    // And child has guard that passes
    // When rule executes
    // Then both guards are evaluated
}

@Test
void extendsSkipsWhenParentGuardFails() {
    // Given parent has guard that fails
    // When child rule would execute
    // Then entire chain is skipped
}
```

---

## Workaround Until Fixed

Until `@Extends` is fixed, use helper methods:

```java
public class ActionDefinitionHelper {

    public static void initActionDefinition(ActionDefinition target, VisualElement source) {
        target.setName(EsmVisualElementExtensions.fqName(source) + "::" + resolveActionSuffix(target));
        target.setSourceId(IdExtensions.getId(source));
        if (source.getLabel() != null) {
            target.setLabel(source.getLabel());
        }
        if (source.getIcon() != null) {
            target.setIcon(createIcon(source.getIcon()));
        }
    }

    private static String resolveActionSuffix(ActionDefinition target) {
        if (target instanceof BackActionDefinition) return "Back";
        if (target instanceof RefreshActionDefinition) return "Refresh";
        if (target instanceof DeleteActionDefinition) return "Delete";
        // ... etc
        return "Action";
    }
}

// Every rule must call helper explicitly
@TransformRule(name = "BackActionDefinition")
public TransformFunction<View, BackActionDefinition> backActionDefinition() {
    return (source, ctx) -> {
        BackActionDefinition target = ctx.createTarget(BackActionDefinition.class);
        ActionDefinitionHelper.initActionDefinition(target, source);  // Manual call required
        target.setIsBackAction(true);
        return target;
    };
}
```

**Drawbacks of workaround:**
- Must remember to call helper in every rule
- No compile-time enforcement
- Helper method signature may not match all rule needs
- Difficult to extend helper for specific cases

---

## References

- ETL Language Specification: https://eclipse.dev/epsilon/doc/etl/
- Current Bug Report: `judo-tatami-esm2ui/openspec/ZETA_BUG_REPORT.md`
- Affected Transformation: `judo-tatami-esm2ui` (115+ rules)

---

## Contact

For questions or discussion, contact the ESM2UI Transformation Team.
