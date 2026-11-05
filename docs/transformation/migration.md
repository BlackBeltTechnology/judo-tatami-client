# ETL to Zeta Migration Guide

This guide describes how to migrate transformation rules from Epsilon ETL to Judo Zeta framework.

## Overview

The Zeta framework provides a Java-based alternative to ETL for model transformations. Key differences:

| Feature | ETL | Zeta |
|---------|-----|------|
| Language | Epsilon Object Language | Java |
| Execution | Interpreted | Compiled |
| Debugging | Limited | Full IDE support |
| Type safety | Runtime | Compile-time |
| Performance | Slower | Faster |

## Basic Rule Conversion

### ETL Rule

```etl
@lazy
rule DataColumn
    transform s : ESM!DataColumn
    to t : UI!Column {

    guard : not s.isQueryComponent()

    t.name = s.name;
    t.label = s.getUiLabel();
    t.col = 2.0;
    t.row = 1.0;
}
```

### Zeta Rule

```java
@TransformRule(
    name = "DATA_COLUMN",
    description = "Transform ESM DataColumn to UI Column"
)
@Lazy
@Guard(method = "dataColumnGuard")
public TransformFunction<DataColumn, Column> dataColumn() {
    return (source, ctx) -> {
        Column target = ctx.createTarget(Column.class);

        target.setName(source.getName());
        target.setLabel(EsmDataColumnExtensions.getUiLabel(source));
        target.setCol(2.0);
        target.setRow(1.0);

        return target;
    };
}

public boolean dataColumnGuard(EObject eObject, TransformationContext ctx) {
    if (!(eObject instanceof DataColumn)) return false;
    return !EsmDataColumnExtensions.isQueryComponent((DataColumn) eObject);
}
```

## Key Conversions

### Rule Annotations

| ETL | Zeta |
|-----|------|
| `@lazy` | `@Lazy` |
| `@greedy` | `@Greedy` |
| `@abstract` | Not supported (use helper methods) |
| `extends RuleName` | `@Extends("RULE_NAME")` |
| `guard : condition` | `@Guard(method = "guardMethod")` |

### Context Variables

| ETL | Zeta |
|-----|------|
| `var actorType = ...` | `ActorType actorType = ctx.getAttribute("actorType");` |
| `s.equivalent()` | `ctx.equivalent(source, TargetClass.class)` |
| `s.equivalent("RuleName")` | Not directly supported - use inline creation |
| `t ::= TargetType` | `Target t = ctx.createTarget(TargetType.class)` |

### Extension Methods

| ETL | Zeta |
|-----|------|
| `s.fqName()` | `EsmNamespaceExtensions.getFQName(source)` |
| `s.isQueryComponent()` | `EsmDataColumnExtensions.isQueryComponent(source)` |
| `s.getUiLabel()` | `EsmDataColumnExtensions.getUiLabel(source)` |

## Handling Dependencies

### ETL Approach

In ETL, `equivalent()` is lazy - it triggers rule execution if needed:

```etl
rule AccessView
    transform s : ESM!Access
    to t : UI!PageDefinition {

    // This triggers TransferObjectView rule if not executed yet
    t.container = s.target.view.equivalent();
}
```

### Zeta Approach

In Zeta, `ctx.equivalent()` returns null if the rule hasn't executed. Two solutions:

**Option 1: Inline Creation**

```java
public TransformFunction<Access, PageDefinition> accessView() {
    return (source, ctx) -> {
        PageDefinition target = ctx.createTarget(PageDefinition.class);

        // Create container inline instead of using equivalent()
        PageContainer container = createViewContainer(source, ctx);
        target.setContainer(container);

        return target;
    };
}

private PageContainer createViewContainer(Access source, TransformationContext ctx) {
    PageContainer container = ctx.createTarget(PageContainer.class);
    // Set properties...
    return container;
}
```

**Option 2: Rule Ordering**

Ensure dependent rules execute first by ordering registrations:

```java
private void registerTransformations() {
    // Register base rules first
    registry.register(ClassTransformations.class);
    registry.register(DataFeatureTransformations.class);

    // Register dependent rules after
    registry.register(AccessTransformations.class);
}
```

## Common Patterns

### Setting IDs

```java
IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/RuleName");
```

### Adding to Parent Container

```java
private void addToContainer(VisualElement source, VisualElement target, TransformationContext ctx) {
    EObject parent = source.eContainer();

    if (parent instanceof TransferObjectView) {
        PageContainer container = ctx.equivalent(parent, PageContainer.class);
        if (container != null && !container.getChildren().isEmpty()) {
            Flex flex = (Flex) container.getChildren().get(0);
            flex.getChildren().add(target);
        }
    }
}
```

### Mapping Enums

```java
// In extension class
public static DialogSize getDialogSize(hu.blackbelt.judo.meta.esm.ui.DialogSize esmSize) {
    if (esmSize == null) return DialogSize.MD;
    switch (esmSize) {
        case XS: return DialogSize.XS;
        case SM: return DialogSize.SM;
        case MD: return DialogSize.MD;
        case LG: return DialogSize.LG;
        case XL: return DialogSize.XL;
        default: return DialogSize.MD;
    }
}
```

## Testing Migration

Use parametrized tests to verify both implementations produce equivalent results:

```java
@ParameterizedTest(name = "{0}")
@MethodSource("transformationModes")
void testTransformation(TransformationMode mode, TestInfo testInfo) throws Exception {
    setUpWithMode(mode, testInfo);

    // Build ESM model...

    transform();

    // Verify results...
    // Both ETL and Zeta should produce same assertions
}
```

## Troubleshooting

### `ctx.equivalent()` Returns Wrong Type

The Zeta framework may return a cached result from a different rule. Solution: Create inline instead of using `ctx.equivalent()`.

### ClassCastException

When `ctx.equivalent()` returns unexpected type:

```java
// Instead of:
PageContainer container = ctx.equivalent(source, PageContainer.class); // May fail

// Use try-catch or check type:
try {
    PageContainer container = ctx.equivalent(source, PageContainer.class);
} catch (ClassCastException e) {
    container = createContainerInline(source, ctx);
}
```

### Null Values

`ctx.equivalent()` returns null if rule hasn't executed or doesn't match:

```java
ClassType classType = ctx.equivalent(transferObject, ClassType.class);
if (classType == null) {
    classType = createClassType(transferObject, ctx);
}
```

## Best Practices

1. **Use inline creation** for dependencies that may not be resolved
2. **Add null checks** when using `ctx.equivalent()`
3. **Keep transformation methods small** - extract helpers
4. **Use constants** for rule names (`Esm2UiConstraintNames`)
5. **Log transformations** for debugging
6. **Write parametrized tests** to verify both modes
