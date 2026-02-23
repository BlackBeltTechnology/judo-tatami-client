# UI Model Validation

## Overview

Validates the generated UI model against metamodel constraints using Epsilon EVL (Epsilon Validation Language). Validation runs as a post-transformation step in the workflow pipeline.

## Architecture

```
Transformation Pipeline
  └─ Esm2UiWork (generates UI model)
      └─ UiValidationWork (validates UI model)
          └─ UiValidator.validateUi()
              └─ EVL constraint files (in judo-meta-ui)
```

## Java Infrastructure

### UiValidationWork

**Class:** `hu.blackbelt.judo.tatami.ui.validation.UiValidationWork`
**Extends:** `AbstractTransformationWork`

- Retrieves `UiModel` from `TransformationContext`
- Creates `StringBuilderLogger` for message capture
- Delegates to `UiValidator.validateUi()` from judo-meta-ui

### StringBuilderLogger

**Class:** `hu.blackbelt.judo.tatami.ui.validation.StringBuilderLogger`
**Implements:** SLF4J `Logger`, `AutoCloseable`

- Buffers validation messages in a StringBuilder
- Level-based filtering (ERROR, WARN, INFO, DEBUG, TRACE)
- Flushes to underlying logger on close
- Exception stack trace capture

### LogLevel

**Enum:** `hu.blackbelt.judo.tatami.ui.validation.LogLevel`

- Values: ERROR, WARN, INFO, DEBUG, TRACE
- `getMatchingLogLevels()` -- returns hierarchical level set
- `determinateLogLevel()` -- detects level from SLF4J logger

## EVL Constraint Files

**Location:** `judo-meta-ui` metamodel module (external dependency)
**Path:** `judo-meta-ui/model/src/main/epsilon/validations/`

### Files (15)

| EVL File | Validates |
|----------|-----------|
| `ui.evl` | Main UI validation rules |
| `ui-plugin-validation.evl` | Plugin-specific rules |
| `actionDefinition.evl` | Action definition constraints |
| `action.evl` | General action validation |
| `actionGroup.evl` | Action group validation |
| `button.evl` | Button widget constraints |
| `link.evl` | Link widget constraints |
| `table.evl` | Table widget constraints |
| `column.evl` | Column constraints |
| `navigationItem.evl` | Menu item constraints |
| `tab.evl` | Tab container constraints |
| `label.evl` | Label element constraints |
| `iconImage.evl` | Icon/image constraints |
| `pageDefinition.evl` | Page structure constraints |
| `namedElement.evl` | Named element base constraints |

## Invariants Enforced

### Structural
- Page definitions have valid container references
- Action definitions reference valid target pages/data elements
- Navigation items form valid hierarchy
- Button groups contain valid button actions

### Widgets
- Table columns properly typed and mapped
- Links reference existing navigation targets
- Tabs properly indexed
- Labels have valid bindings
- Icons/images have valid resource references

### Naming
- Named elements have unique identifiers within scope
- Navigation item labels distinct at same level
- Page titles properly set

## Workflow Integration

### Conditional Execution

```java
WorkflowHelper.createUiValidateWork():
  ConditionalFlow
    → CheckWork: verify UiModel exists in context
    → If COMPLETED: run UiValidationWork
    → Otherwise: NoOpWork
```

### Configuration

- `validateModels` (Boolean, default false) -- enable/disable validation
- Validation only runs if UiModel is present in context
- Tracks execution time when metrics are enabled

### Test Integration

In `AbstractModelTest.transform()`:
```java
UiValidator.validateUi(bufferedLog, uiModel, null, null, false);
if (failOnError && !uiModel.isValid()) {
    throw new UiValidationException(uiModel);
}
```

## Key Files

| File | Purpose |
|------|---------|
| `judo-tatami-ui-validation/.../UiValidationWork.java` | Validation workflow step |
| `judo-tatami-ui-validation/.../StringBuilderLogger.java` | Message buffering |
| `judo-tatami-ui-validation/.../LogLevel.java` | Log level filtering |
| `judo-meta-ui/.../validations/*.evl` | Constraint definitions (external) |
