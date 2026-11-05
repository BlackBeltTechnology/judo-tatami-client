# Extension Methods

This document describes the extension methods used by the ESM to UI transformation.

## Overview

Extension methods provide reusable utility functions that are called by transformation rules. They are organized into two categories:

1. **ESM Extensions**: Methods that operate on ESM model elements
2. **UI Extensions**: Methods that operate on UI model elements

## ESM Extensions

Located in `judo-tatami-esm2ui/src/main/java/hu/blackbelt/judo/tatami/esm2ui/zeta/extensions/esm/`

### EsmNamespaceExtensions

Utilities for working with namespaces and fully-qualified names.

```java
// Get fully-qualified name
String fqName = EsmNamespaceExtensions.getFQName(element);
```

### EsmActorTypeExtensions

Utilities for working with ActorType elements.

```java
// Get all exposed relations
Collection<ReferenceTypedElement> relations = EsmActorTypeExtensions.getExposedRelations(actorType);

// Get principal type
TransferObjectType principal = EsmActorTypeExtensions.getPrincipal(actorType);
```

### EsmClassExtensions

Utilities for working with class types and transfer objects.

```java
// Check if type has form
boolean hasForm = EsmClassExtensions.hasForm(transferObjectType);

// Get all attributes including inherited
Collection<DataMember> attributes = EsmClassExtensions.getAllAttributes(type);
```

### EsmDataColumnExtensions

Utilities for working with data columns.

```java
// Get UI label
String label = EsmDataColumnExtensions.getUiLabel(dataColumn);

// Get UI sort order
Sort sort = EsmDataColumnExtensions.getUiSort(dataColumn);

// Check if query component
boolean isQuery = EsmDataColumnExtensions.isQueryComponent(dataColumn);
```

### EsmReferenceTypedElementExtensions

Utilities for working with relations and references.

```java
// Check support for operations
boolean createSupported = EsmReferenceTypedElementExtensions.isCreateSupported(relation, esmUtils);
boolean exportSupported = EsmReferenceTypedElementExtensions.isExportSupported(relation, esmUtils);
boolean refreshSupported = EsmReferenceTypedElementExtensions.isRefreshSupported(relation);
```

### EsmVisualElementExtensions

Utilities for working with visual elements.

```java
// Get fully-qualified name for visual element
String fqName = EsmVisualElementExtensions.fqName(visualElement);

// Get table representation
TableRepresentation rep = EsmVisualElementExtensions.getTableRepresentation(tabular);

// Get checkbox selection type
CheckboxSelection selection = EsmVisualElementExtensions.getCheckboxSelection(tabular);
```

### EsmTabularReferenceFieldExtensions

Utilities for tabular reference fields.

```java
// Check tabular type
boolean isTable = EsmTabularReferenceFieldExtensions.isTableType(field);
boolean isLink = EsmTabularReferenceFieldExtensions.isLinkType(field);
boolean isButton = EsmTabularReferenceFieldExtensions.isButtonType(field);

// Check availability
boolean available = EsmTabularReferenceFieldExtensions.isAvailable(field);
```

### EsmDialogSizeExtensions

Map ESM dialog sizes to UI dialog sizes.

```java
DialogSize uiSize = EsmDialogSizeExtensions.getDialogSize(esmDialogSize);
```

### EsmPlacementExtensions

Map ESM placements to UI placements.

```java
Placement uiPlacement = EsmPlacementExtensions.getUiPlacement(esmPlacement);
```

## UI Extensions

Located in `judo-tatami-esm2ui/src/main/java/hu/blackbelt/judo/tatami/esm2ui/zeta/extensions/ui/`

### UiApplicationExtensions

Utilities for working with UI Application.

```java
// Add class type to application
UiApplicationExtensions.addClassType(application, classType);

// Get class type by name
ClassType type = UiApplicationExtensions.getClassType(application, name);
```

### UiPageDefinitionExtensions

Utilities for working with page definitions.

```java
// Get page name
String name = UiPageDefinitionExtensions.getPageName(pageDefinition);
```

### UiVisualElementExtensions

Utilities for working with UI visual elements.

```java
// Set common visual properties
UiVisualElementExtensions.setVisualProperties(element, col, row);
```

### UiActionDefinitionExtensions

Utilities for working with action definitions.

```java
// Create action definition with properties
ActionDefinition action = UiActionDefinitionExtensions.createAction(ctx, name, type);
```

## Usage in Transformations

Extension methods are called statically from transformation rules:

```java
@TransformRule(name = "TABULAR_TABLE")
public TransformFunction<TabularReferenceField, Table> tabularTable() {
    return (source, ctx) -> {
        Table target = ctx.createTarget(Table.class);

        // Use extension methods
        target.setRepresentationComponent(EsmVisualElementExtensions.getTableRepresentation(source));
        target.setCheckboxSelection(EsmVisualElementExtensions.getCheckboxSelection(source));

        // Skip query component columns
        for (Column col : source.getColumns()) {
            if (!EsmDataColumnExtensions.isQueryComponent(col)) {
                // Process column...
            }
        }

        return target;
    };
}
```

## Core Utilities

### IdExtensions

Utilities for managing element IDs.

```java
// Set element ID
IdExtensions.setId(element, "ActorName/(esm/sourceId)/RuleName");

// Get element ID
String id = IdExtensions.getId(element);
```

## Registration

Extension classes are registered in `Esm2UiZetaTransformation.registerExtensions()`:

```java
private void registerExtensions() {
    extensionRegistry.register(EsmNamespaceExtensions.class);
    extensionRegistry.register(EsmClassExtensions.class);
    extensionRegistry.register(EsmActorTypeExtensions.class);
    // ... more registrations
}
```
