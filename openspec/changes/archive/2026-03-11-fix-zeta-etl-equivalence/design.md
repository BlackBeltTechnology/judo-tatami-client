# Design: Zeta ETL Equivalence - Complete Rewrite

## Overview

This document describes the architectural approach to rewrite Zeta transformations to exactly match ETL semantics. The key insight is that when `ctx.equivalent()` returns `null`, it indicates faulty guard logic that must be fixed, not worked around.

## Dependency Levels

Transformations are organized into dependency levels. Each level N depends on elements from levels 0 through N-1 being correctly created.

```
Level 4: Consumer Rules (PageDefinition, VisualElement)
    ↑ depends on
Level 3: Action Rules (AccessView, RelationFeature actions)
    ↑ depends on
Level 2: ClassType-Dependent ActionDefinitions (InlineCreateRowActionDefinition)
    ↑ depends on
Level 1: Leaf ActionDefinitions (TransferObject*ActionDefinition)
    ↑ depends on
Level 0: Foundation Types (ClassType, RelationType)
```

## Level 0: Foundation Types

### ClassType Guard Conditions

**ETL Pattern** (transferObjectType.etl):
```
rule TransferObjectClassType
    transform s: ESM!esm::structure::TransferObjectType
    to t: UI!ui::ClassType {
        guard: s.eContainer.isGenerated()  // Key guard condition

        t.setId(actorType.name + "/(esm/" + s.getId() + ")/TransferObjectClassType");
        t.name = s.fqName();
    }
```

**Zeta Implementation**:
```java
@TransformRule(name = "TransferObjectClassType")
@Transform(type = TransferObjectType.class)
@Greedy
@Guard(method = "isContainerGenerated")
public TransformFunction<TransferObjectType, ClassType> transferObjectClassType() {
    return (source, ctx) -> {
        ClassType target = ctx.createTarget(ClassType.class);
        target.setName(EsmVisualElementExtensions.fqName(source));
        return target;
    };
}

// Guard must EXACTLY match ETL's isGenerated() check
public boolean isContainerGenerated(EObject eObject, TransformationContext ctx) {
    if (!(eObject instanceof TransferObjectType)) return false;
    EObject container = eObject.eContainer();
    return isGenerated(container);  // Use shared helper
}
```

**Key Point**: The guard condition `isContainerGenerated()` must match ETL's `s.eContainer.isGenerated()` exactly. If it doesn't, ClassType count will be wrong (115 vs 133).

## Level 1: Leaf ActionDefinitions

ActionDefinitions are "leaf" nodes - they don't depend on other ActionDefinitions. They are created via `@Lazy` rules and invoked via `ctx.equivalent("RuleName")`.

### ETL Pattern

```
@lazy
rule TransferObjectViewBackActionDefinition
    transform s: ESM!esm::ui::TransferObjectView
    to t: UI!ui::BackActionDefinition {
        t.setId(actorType.name + "/(esm/" + s.getId() + ")/TransferObjectViewBackActionDefinition");
        t.name = s.fqName() + "::Back";
    }
```

### Zeta Implementation

```java
@TransformRule(name = "TransferObjectViewBackActionDefinition")
@Transform(type = TransferObjectView.class)
@Lazy
public TransformFunction<TransferObjectView, BackActionDefinition> transferObjectViewBackActionDefinition() {
    return (source, ctx) -> {
        BackActionDefinition target = ctx.createTarget(BackActionDefinition.class);
        target.setName(EsmVisualElementExtensions.fqName(source) + "::Back");
        return target;
    };
}
```

### Complete ActionDefinition List (Level 1)

#### TransferObjectView ActionDefinitions

| Rule Name | Target Type |
|-----------|-------------|
| TransferObjectViewBackActionDefinition | BackActionDefinition |
| TransferObjectViewRefreshActionDefinition | RefreshActionDefinition |
| TransferObjectViewUpdateActionDefinition | UpdateActionDefinition |
| TransferObjectViewDeleteActionDefinition | DeleteActionDefinition |
| TransferObjectViewCancelActionDefinition | CancelActionDefinition |

#### TransferObjectForm ActionDefinitions

| Rule Name | Target Type |
|-----------|-------------|
| TransferObjectFormBackActionDefinition | BackActionDefinition |
| TransferObjectFormRefreshActionDefinition | RefreshActionDefinition |
| TransferObjectFormCreateActionDefinition | CreateActionDefinition |
| TransferObjectFormCancelActionDefinition | CancelActionDefinition |

#### TransferObjectTable ActionDefinitions

| Rule Name | Target Type |
|-----------|-------------|
| TransferObjectTableOpenPageActionDefinition | OpenPageActionDefinition |
| TransferObjectTableFilterActionDefinition | FilterActionDefinition |
| TransferObjectTableRefreshActionDefinition | RefreshActionDefinition |
| TransferObjectTableExportActionDefinition | ExportActionDefinition |

## Level 2: ClassType-Dependent ActionDefinitions

These ActionDefinitions require `ctx.equivalent(classSource, ClassType.class)` which must return non-null.

### InlineCreateRowActionDefinition

**ETL Pattern** (requires ClassType equivalent):
```
@lazy
rule TabularReferenceFieldInlineCreateRowActionDefinition
    transform s: ESM!esm::ui::TabularReferenceField
    to t: UI!ui::InlineCreateRowActionDefinition {
        guard: s.create.isInline  // Guard condition

        t.name = s.fqName() + "::InlineCreate";
        t.targetType = s.target.equivalent("ClassType");  // Level 0 dependency!
    }
```

**Zeta Implementation**:
```java
@TransformRule(name = "TabularReferenceFieldInlineCreateRowActionDefinition")
@Transform(type = TabularReferenceField.class)
@Lazy
@Guard(method = "isInlineCreate")
public TransformFunction<TabularReferenceField, InlineCreateRowActionDefinition> inlineCreateRowActionDefinition() {
    return (source, ctx) -> {
        // Level 0 dependency - MUST return non-null
        ClassType targetType = ctx.equivalent(source.getTarget(), ClassType.class);
        if (targetType == null) {
            // This indicates Level 0 is incomplete - DO NOT WORKAROUND
            throw new IllegalStateException("ClassType not found for: " + source.getTarget());
        }

        InlineCreateRowActionDefinition target = ctx.createTarget(InlineCreateRowActionDefinition.class);
        target.setName(EsmVisualElementExtensions.fqName(source) + "::InlineCreate");
        target.setTargetType(targetType);
        return target;
    };
}

public boolean isInlineCreate(EObject eObject, TransformationContext ctx) {
    if (!(eObject instanceof TabularReferenceField)) return false;
    TabularReferenceField field = (TabularReferenceField) eObject;
    return field.getCreate() != null && field.getCreate().isInline();
}
```

## Level 3: Action Rules

Actions reference ActionDefinitions via `ctx.equivalent()` and `ctx.equivalentDiscriminated()`.

### Pattern: Using equivalent() for Shared ActionDefinitions

**ETL Pattern**:
```
rule AccessViewBackAction
    transform s: ESM!esm::accesspoint::AccessView
    to t: UI!ui::Action {
        t.name = s.target.view.fqName() + "::Back";
        t.actionDefinition = s.target.view.equivalent("TransferObjectViewBackActionDefinition");
    }
```

**Zeta Implementation**:
```java
@TransformRule(name = "AccessViewBackAction")
@Transform(type = AccessView.class)
@Lazy
public TransformFunction<AccessView, Action> accessViewBackAction() {
    return (source, ctx) -> {
        TransferObjectView view = source.getTarget().getView();

        // Level 1 dependency - MUST return non-null
        // Use rule name to match ETL's equivalent("TransferObjectViewBackActionDefinition")
        BackActionDefinition actionDef = ctx.equivalent(view, "TransferObjectViewBackActionDefinition");
        if (actionDef == null) {
            throw new IllegalStateException("BackActionDefinition not found for: " + view);
        }

        Action target = ctx.createTarget(Action.class);
        target.setName(EsmVisualElementExtensions.fqName(view) + "::Back");
        target.setActionDefinition(actionDef);
        return target;
    };
}
```

### Pattern: Using equivalentDiscriminated()

When the same source element needs multiple different Actions with different discriminators:

**ETL Pattern**:
```
var operationCallAction = operationForm.equivalentDiscriminated("OperationFormCallAction", pageDefinitionId);
operationCallAction.name += "::" + relation.name;
```

**Zeta Implementation**:
```java
// Get discriminated action - same instance returned for same (source, rule, discriminator)
Action action = ctx.equivalentDiscriminated(
    operationForm,
    Action.class,
    "OperationFormCallAction",
    pageDefinitionId
);

// Append relation name (modifies cached instance)
action.setName(action.getName() + "::" + relation.getName());
```

## Level 4: Consumer Rules

These rules consume the Actions and ActionDefinitions to populate PageDefinitions and VisualElements.

### PageDefinition Action Population

```java
@TransformRule(name = "AccessViewPageDefinition")
@Transform(type = AccessView.class)
@Greedy
public TransformFunction<AccessView, PageDefinition> accessViewPageDefinition() {
    return (source, ctx) -> {
        PageDefinition target = ctx.createTarget(PageDefinition.class);

        // Get actions from Level 3
        Action backAction = ctx.equivalent(source, "AccessViewBackAction");
        Action refreshAction = ctx.equivalent(source, "AccessViewRefreshAction");

        target.getActions().add(backAction);
        target.getActions().add(refreshAction);

        return target;
    };
}
```

## Shared Utility Pattern

Extract common logic into shared utilities:

### Shared Guard Helpers

```java
public final class GuardHelpers {

    public static boolean isGenerated(EObject container) {
        // Matches ETL's isGenerated() operation exactly
        if (container instanceof Package) {
            return ((Package) container).isGenerated();
        }
        // ... other cases
        return false;
    }

    public static boolean isContainerGenerated(EObject element) {
        return isGenerated(element.eContainer());
    }
}
```

### Shared ActionDefinition Lookups

```java
public final class ActionDefinitionLookups {

    public static BackActionDefinition getBackActionDefinition(
            TransferObjectView view,
            TransformationContext ctx) {
        // Use rule name to match ETL's equivalent("TransferObjectViewBackActionDefinition")
        BackActionDefinition def = ctx.equivalent(view, "TransferObjectViewBackActionDefinition");
        if (def == null) {
            throw new IllegalStateException("BackActionDefinition not found for: " + view);
        }
        return def;
    }
}
```

## Error Handling: When equivalent() Returns null

When `ctx.equivalent()` returns null, it means one of:

1. **Guard condition doesn't match** - Fix the guard
2. **Wrong rule lookup** - Check rule name matches ETL
3. **Level dependency not met** - Complete lower level first
4. **Zeta framework issue** - Document and report

**DO NOT** work around null returns. Fix the root cause.

```java
// WRONG - Working around null
ClassType classType = ctx.equivalent(source, ClassType.class);
if (classType == null) {
    classType = ctx.createTarget(ClassType.class);  // DON'T DO THIS
    classType.setName(source.getName());
}

// CORRECT - Fail fast, investigate
ClassType classType = ctx.equivalent(source, ClassType.class);
if (classType == null) {
    throw new IllegalStateException(
        "ClassType equivalent returned null for: " + source +
        ". Check Level 0 guard conditions.");
}
```

## Testing Strategy

### Per-Level Verification

After completing each level:

1. Run `RackInspectBenchmarkTest`
2. Compare element counts for that level's types
3. Verify no null equivalents
4. Fix any discrepancies before proceeding

### Level Completion Criteria

| Level | Verification |
|-------|--------------|
| 0 | ClassType count = 133 (ETL baseline) |
| 1 | All ActionDefinition types match ETL counts |
| 2 | InlineCreateRowActionDefinition = 76 |
| 3 | Action count matches, no validation errors |
| 4 | Full benchmark passes, all counts match |

## ID Generation

Let Zeta handle XMI ID generation. Do NOT manually set IDs:

```java
// WRONG - Manual ID setting
Action action = ctx.createTarget(Action.class);
IdExtensions.setId(action, "some-id");  // DON'T DO THIS

// CORRECT - Let Zeta handle it
Action action = ctx.createTarget(Action.class);
// Zeta automatically assigns structured ID
```

## Resource Alias Configuration

The source resource must be registered with alias **"esm"** to match ETL's XMI ID pattern:

```java
// In transformation setup (Esm2UiZetaTransformation.java)
ctx.registerResource("esm", sourceResourceSet);
```

**Current Issue**: Resource alias is not set, so Zeta uses "source" by default:
- ETL: `ActorType/(esm/_sourceId)/RuleName`
- Zeta (current): `ActorType/(source/_sourceId)/RuleName`
- Zeta (required): `ActorType/(esm/_sourceId)/RuleName`

## Accepted Discrepancy: Minor XMI ID Format Differences

Some minor formatting differences in XMI IDs may remain after fixing the resource alias. These will be evaluated after the alias is fixed.
