# Design: Zeta ETL Equivalence Fix

## Overview

This document describes the architectural approach to fix discrepancies between Zeta and ETL transformations by aligning Zeta's element creation patterns with ETL's `equivalent()` and `equivalentDiscriminated()` usage.

## Key ETL Patterns to Replicate

### Pattern 1: Lazy Rule with equivalent()

ETL creates shared elements via lazy rules that are invoked with `equivalent("RuleName")`:

```
@lazy
rule TransferObjectViewBackActionDefinition
    transform s: ESM!esm::ui::TransferObjectView
    to t: UI!ui::BackActionDefinition {
        t.setId(actorType.name + "/(esm/" + s.getId() + ")/TransferObjectViewBackActionDefinition");
        t.name = s.fqName() + "::Back";
    }
```

When invoked from multiple places:
```
// Both calls return THE SAME instance
t.actionDefinition = s.target.view.equivalent("TransferObjectViewBackActionDefinition");
```

**Zeta Equivalent**:
```java
@TransformRule(name = TRANSFER_OBJECT_VIEW_BACK_ACTION_DEFINITION)
@Lazy
public TransformFunction<TransferObjectView, BackActionDefinition> transferObjectViewBackActionDefinition() {
    return (source, ctx) -> {
        // Only executed once per source element
        BackActionDefinition target = ctx.createTarget(BackActionDefinition.class);
        IdExtensions.setId(target, ...);
        target.setName(...);
        return target;
    };
}

// Invocation - same semantics as ETL equivalent()
BackActionDefinition def = ctx.equivalent(view, BackActionDefinition.class);
```

### Pattern 2: equivalentDiscriminated()

ETL creates discriminated instances when the same source needs multiple different targets:

```
// Creates SEPARATE Action for each pageDefinitionId discriminator
var operationCallAction = operationForm.equivalentDiscriminated("OperationFormCallAction", pageDefinitionId);
```

**Zeta Equivalent**:
```java
// Invocation with discriminator - creates unique instance per discriminator
Action action = ctx.equivalentDiscriminated(
    operationForm,
    Action.class,
    OPERATION_FORM_CALL_ACTION,  // Rule name constant
    pageDefinitionId             // Discriminator string
);
```

### Pattern 3: Abstract Rules with Extends

ETL uses abstract rules for shared logic:

```
@abstract
rule AbstractVisualElementActionDefinition
    transform s: ESM!esm::ui::VisualElement
    to t: UI!ui::ActionDefinition {
        t.name = s.fqName() + "::" + t.resolveActionNameAnchor(null);
        t.sourceId = s.getID();
    }

@lazy
rule TransferObjectViewBackActionDefinition
    transform s: ESM!esm::ui::TransferObjectView
    to t: UI!ui::BackActionDefinition
    extends AbstractVisualElementActionDefinition {
        // Inherits name and sourceId setting from abstract rule
    }
```

**Zeta Equivalent**:
The `@Extends` annotation works correctly (as of ZETA version `1.0.0.20251229_094824_87e068de`):

```java
// Abstract rule defines common initialization
@TransformRule(name = ABSTRACT_VISUAL_ELEMENT_ACTION_DEFINITION)
@Abstract
public TransformFunction<VisualElement, ActionDefinition> abstractVisualElementActionDefinition() {
    return (source, ctx) -> {
        ActionDefinition target = ctx.createTarget(ActionDefinition.class);
        target.setName(EsmVisualElementExtensions.fqName(source) + "::...");
        target.setSourceId(IdExtensions.getId(source));
        return target;
    };
}

// Concrete rule extends abstract - parent logic is automatically applied
@TransformRule(name = TRANSFER_OBJECT_VIEW_BACK_ACTION_DEFINITION)
@Lazy
@Extends(ABSTRACT_VISUAL_ELEMENT_ACTION_DEFINITION)
public TransformFunction<TransferObjectView, BackActionDefinition> transferObjectViewBackActionDefinition() {
    return (source, ctx) -> {
        BackActionDefinition target = ctx.createTarget(BackActionDefinition.class);
        // name and sourceId are automatically set by parent rule via @Extends
        // ... specific initialization
        return target;
    };
}
```

## Transformation Rule Mapping

### ActionDefinition Rules (Shared - Use equivalent())

| ETL Rule | Zeta Rule Name Constant | Source Type | Target Type |
|----------|-------------------------|-------------|-------------|
| TransferObjectViewBackActionDefinition | TRANSFER_OBJECT_VIEW_BACK_ACTION_DEFINITION | TransferObjectView | BackActionDefinition |
| TransferObjectViewRefreshActionDefinition | TRANSFER_OBJECT_VIEW_REFRESH_ACTION_DEFINITION | TransferObjectView | RefreshActionDefinition |
| TransferObjectViewUpdateActionDefinition | TRANSFER_OBJECT_VIEW_UPDATE_ACTION_DEFINITION | TransferObjectView | UpdateActionDefinition |
| TransferObjectViewDeleteActionDefinition | TRANSFER_OBJECT_VIEW_DELETE_ACTION_DEFINITION | TransferObjectView | DeleteActionDefinition |
| TransferObjectViewCancelActionDefinition | TRANSFER_OBJECT_VIEW_CANCEL_ACTION_DEFINITION | TransferObjectView | CancelActionDefinition |
| TransferObjectFormBackActionDefinition | TRANSFER_OBJECT_FORM_BACK_ACTION_DEFINITION | TransferObjectForm | BackActionDefinition |
| TransferObjectFormRefreshActionDefinition | TRANSFER_OBJECT_FORM_REFRESH_ACTION_DEFINITION | TransferObjectForm | RefreshActionDefinition |
| TransferObjectFormSubmitActionDefinition | TRANSFER_OBJECT_FORM_SUBMIT_ACTION_DEFINITION | TransferObjectForm | CreateActionDefinition |
| TransferObjectTableOpenPageActionDefinition | TRANSFER_OBJECT_TABLE_OPEN_PAGE_ACTION_DEFINITION | TransferObjectTable | OpenPageActionDefinition |
| TransferObjectTableFilterActionDefinition | TRANSFER_OBJECT_TABLE_FILTER_ACTION_DEFINITION | TransferObjectTable | FilterActionDefinition |
| TransferObjectTableRefreshActionDefinition | TRANSFER_OBJECT_TABLE_REFRESH_ACTION_DEFINITION | TransferObjectTable | RefreshActionDefinition |
| TransferObjectTableExportActionDefinition | TRANSFER_OBJECT_TABLE_EXPORT_ACTION_DEFINITION | TransferObjectTable | ExportActionDefinition |

### Action Rules (Discriminated - Use equivalentDiscriminated())

| ETL Rule | Discriminator | Purpose |
|----------|---------------|---------|
| OperationFormCallAction | pageDefinitionId | Different action per page |
| TabularReferenceFieldTableRowViewAction | tabularReferenceFieldId | Different action per field |
| RelationFeatureViewOpenAction | relationFeatureId | Different action per relation |

### Missing Rules to Implement

| Rule Name | Type | Description |
|-----------|------|-------------|
| ExportActionDefinition | ActionDefinition | Export functionality for tables |
| InlineCreateRowActionDefinition | ActionDefinition | Inline row creation in tables |
| GetTemplateActionDefinition | ActionDefinition | Template retrieval for forms |

## Implementation Approach

### Phase 1: Add Missing Rule Name Constants

Add to `Esm2UiConstraintNames.java`:
```java
public static final String EXPORT_ACTION_DEFINITION = "ExportActionDefinition";
public static final String INLINE_CREATE_ROW_ACTION_DEFINITION = "InlineCreateRowActionDefinition";
public static final String GET_TEMPLATE_ACTION_DEFINITION = "GetTemplateActionDefinition";
```

### Phase 2: Refactor Existing Transformations

For each transformation file:

1. **Identify inline creation** - Find `ctx.createTarget()` calls for ActionDefinitions
2. **Convert to equivalent()** - Replace with `ctx.equivalent(source, TargetType.class)`
3. **Add lazy rules** - Create `@Lazy` annotated rules for shared elements
4. **Use discriminators** - Replace discriminated creation with `ctx.equivalentDiscriminated()`

### Phase 3: Add Missing Transformations

Implement missing transformation rules following ETL patterns.

### Phase 4: Fix Guard Conditions

Align guard conditions with ETL logic for:
- ClassType generation
- RelationType generation
- PageDefinition creation

## ZETA Framework Capabilities (All Available)

All required ZETA framework capabilities are available (as of version `1.0.0.20251229_094824_87e068de`):

1. **Lazy rule caching**: `ctx.equivalent()` caches and returns same instance for same source ✓
2. **Discriminated caching**: `ctx.equivalentDiscriminated()` caches by (source, ruleName, discriminator) tuple ✓
3. **Rule name lookup**: Framework supports invoking rules by name string ✓
4. **Multi-target rules**: Same source type can have multiple target types via different rules ✓
5. **@Extends mechanism**: Parent rule logic is applied to child rules ✓

No framework limitations block this implementation.

## XMI ID Consistency

ETL generates XMI IDs with rule names embedded:
```
actorType.name + "/(esm/" + s.getId() + ")/TransferObjectViewBackActionDefinition"
```

Zeta must generate identical ID patterns using the rule name from the `@TransformRule` annotation.

## Testing Strategy

1. **Element Count Validation**: Compare total element counts by type
2. **XMI ID Validation**: Verify ID patterns match between ETL and Zeta
3. **Structure Validation**: Use `ModelComparator` to compare element structure
4. **Reference Validation**: Verify cross-references point to correct elements
