# ESM to UI Transformation

This document describes the transformation from ESM (Entity Service Model) to UI (User Interface) metamodel.

## Overview

The ESM to UI transformation converts ESM models into UI models that can be used to generate frontend code. The transformation supports two modes:

- **ETL Mode**: Uses Epsilon Transformation Language (original implementation)
- **Zeta Mode**: Uses the Judo Zeta Java-based transformation framework

## Architecture

```
ESM Model                    UI Model
┌──────────────────┐         ┌──────────────────┐
│ ActorType        │ ──────► │ Application      │
│ TransferObject   │         │ ClassType        │
│ DataMember       │         │ AttributeType    │
│ RelationMember   │         │ RelationType     │
│ Access           │         │ PageDefinition   │
│ View/Form/Table  │         │ PageContainer    │
│ VisualElements   │         │ VisualElements   │
└──────────────────┘         └──────────────────┘
```

## Transformation Packages

### Namespace Transformations
- **AnnotationTransformations**: ESM Annotation → UI Annotation
- **MimeTypeTransformations**: ESM MimeType → UI MimeType

### Type Transformations
- **TypeTransformations**: ESM Types → UI DataTypes (String, Numeric, Boolean, Date, etc.)

### Structure Transformations
- **ClassTransformations**: ESM TransferObjectType → UI ClassType
- **DataFeatureTransformations**: ESM DataMember → UI AttributeType
- **RelationFeatureTransformations**: ESM RelationMember → UI RelationType

### Operation Transformations
- **OperationTransformations**: ESM Operation → UI OperationType

### AccessPoint Transformations
- **ActorTypeTransformations**: ESM ActorType → UI Application
- **AccessTransformations**: ESM Access → UI RelationType
- **AccessTableTransformations**: ESM Access (table) → UI PageDefinition
- **AccessViewTransformations**: ESM Access (view) → UI PageDefinition
- **ClaimTransformations**: ESM Claim → UI Claim
- **NavigationTransformations**: ESM Navigation → UI NavigationController

### UI Transformations
- **ContainerTransformations**: ESM Container → UI PageContainer
- **GroupTransformations**: ESM Group → UI Flex
- **DataFieldTransformations**: ESM DataField → UI various input types
- **TabularReferenceFieldTableTransformations**: ESM TabularReferenceField → UI Table
- And many more...

### VisualElement Transformations
- **TransferObjectFormTransformations**: ESM TransferObjectForm → UI PageContainer
- **TransferObjectTableTransformations**: ESM TransferObjectTable → UI PageContainer
- **TransferObjectViewTransformations**: ESM TransferObjectView → UI PageContainer

## Extension Methods

Extension methods provide utility functions used by transformation rules.

### ESM Extensions
Located in `extensions/esm/`:
- `EsmActorTypeExtensions`: Actor type utilities
- `EsmClassExtensions`: Class/TransferObject utilities
- `EsmDataColumnExtensions`: Data column utilities
- `EsmOperationExtensions`: Operation utilities
- etc.

### UI Extensions
Located in `extensions/ui/`:
- `UiApplicationExtensions`: Application utilities
- `UiPageDefinitionExtensions`: Page utilities
- `UiVisualElementExtensions`: Visual element utilities
- etc.

## Usage

### Using ETL Mode (Default)

```java
Esm2Ui.executeEsm2UiTransformation(
    Esm2UiParameter.esm2UiParameter()
        .esmModel(esmModel)
        .uiModel(uiModel)
        .transformationMode(TransformationMode.ETL)
        .build()
);
```

### Using Zeta Mode

```java
Esm2Ui.executeEsm2UiTransformation(
    Esm2UiParameter.esm2UiParameter()
        .esmModel(esmModel)
        .uiModel(uiModel)
        .transformationMode(TransformationMode.ZETA)
        .build()
);
```

## Zeta Transformation Framework

The Zeta framework provides a Java-based alternative to ETL for model transformations.

### Key Annotations

- `@TransformRule`: Defines a transformation rule
- `@Greedy`: Executes rule eagerly (not lazy)
- `@Lazy`: Executes rule only when called via `ctx.equivalent()`
- `@Guard`: Specifies guard condition method
- `@Extends`: Specifies parent rule to extend

### Example Transformation Rule

```java
@TransformRule(
    name = "ACCESS_TABLE",
    description = "Transform ESM Access (table) to UI PageDefinition"
)
@Greedy
@Guard(method = "accessTableGuard")
public TransformFunction<Access, PageDefinition> accessTablePageDefinition() {
    return (source, ctx) -> {
        ActorType actorType = ctx.getAttribute("actorType");
        PageDefinition target = ctx.createTarget(PageDefinition.class);

        // Set properties...
        target.setName(source.getName() + "::AccessTablePage");

        return target;
    };
}
```

## Testing

Tests are parametrized to run with both ETL and Zeta modes:

```java
@ParameterizedTest(name = "{0}")
@MethodSource("transformationModes")
void testTransformation(TransformationMode mode, TestInfo testInfo) throws Exception {
    setUpWithMode(mode, testInfo);
    // Build model...
    transform();
    // Verify results...
}
```

## Current Status

- **52 tests passing** (ETL and Zeta modes)
- **8 tests in dual mode** (run with both ETL and Zeta)
- **40+ transformation files** implemented

See [tasks.md](../../openspec/changes/add-zeta-transformation/tasks.md) for detailed progress.
