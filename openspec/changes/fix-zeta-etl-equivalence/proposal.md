# Proposal: Fix Zeta ETL Equivalence - Complete Rewrite to Match ETL Semantics

**Change ID**: `fix-zeta-etl-equivalence`
**Status**: Draft
**Created**: 2025-12-29
**Updated**: 2026-01-02
**Type**: Refactoring / Semantic Alignment

## Summary

Rewrite Zeta transformations to exactly match ETL semantics. Do **not** use workarounds - when a feature is not supported by Zeta or does not work correctly, stop and document the problem so it can be fixed in the judo-zeta library.

**ZETA Library Location**: `/Users/robson/Project/judo-ng/runtime/judo-zeta/`

## ESM2UI Transformation Architecture

The esm2ui transformation is **special** compared to other transformations in the system:

### Actor-Based Execution

The transformation is executed **per-actor** (actor-by-actor basis). Each `ActorType` in the ESM model triggers a separate transformation pass. This is why `actorType` is injected into the transformation context:

```java
ctx.setAttribute("actorType", actorType);
```

### Shared UI Model Output

The **same UI model** is used as output across all actor transformations, but each actor produces a **different Application** element within that model. This means:

1. Multiple `Application` elements exist in the target UI model (one per actor)
2. Each `Application` contains actor-specific pages, actions, and UI elements
3. Shared types (ClassType, RelationType, etc.) are reused across actors
4. PageContainers, Tables, and other UI elements are scoped to their respective Application

### Implications for Transformation Rules

- **Guard conditions** must check `actorType` context to filter elements correctly
- **`ctx.equivalent()`** calls may return different results depending on the current actor context
- **Element containment** must ensure elements are added to the correct Application's collections
- **PageContainer rules must be `@Greedy`** to ensure they're created before child elements (Tables, Actions) try to reference them

## Core Principles

### 1. Match ETL Semantics Exactly

- When ETL uses `equivalent("RuleName")` → Zeta must use `ctx.equivalent(source, "RuleName")`
- When ETL uses `equivalentDiscriminated("RuleName", discriminator)` → Zeta must use `ctx.equivalentDiscriminated(source, Type.class, "RuleName", discriminator)`
- When equivalent returns `null`, it means guards are not fulfilled - fix the guard logic, don't work around it
- Do **not** implement custom cache mechanisms - Zeta handles caching automatically

### 2. Use Zeta for ID Generation

- Use `ctx.createTarget()` for element creation - this handles XMI ID assignment
- Do **not** use `UiFactory.eINSTANCE.create*()` directly - this creates elements outside the resource
- Do **not** call `IdExtensions.setId()` manually for regular elements - let Zeta handle structured IDs
- **Set resource alias to "esm"** - currently uses "source" which differs from ETL's `(esm/...)` pattern

### 3. Minimize Code, Use Shared Utils

- Extract common transformation logic into shared utility methods
- Do **not** repeat guard conditions or transformation logic
- When helper utils are needed, create them as shared code
- Rebuild transformations from ground up - remove all legacy workarounds

### 4. No Workarounds

- If some Zeta feature doesn't work correctly, **stop and document the problem**
- Report the issue to be fixed in the judo-zeta library
- Do **not** implement workarounds that diverge from ETL behavior

---

## Critical Transformation Patterns

### Pattern 1: ETL Rule → ZETA @TransformRule

**EVERY ETL rule MUST have a corresponding ZETA @TransformRule.** No exceptions.

#### ETL Rule Types and ZETA Equivalents:

| ETL Rule Type | ZETA Annotation | Execution |
|---------------|-----------------|-----------|
| `rule Name transform Source to Target` | `@TransformRule` + `@Greedy` | Automatic, for all matching sources |
| `@lazy rule Name transform Source to Target` | `@TransformRule` + `@Lazy` | On-demand via `ctx.equivalent()` |
| `@abstract rule Name transform Source to Target` | `@TransformRule` + `@Abstract` | Extended by other rules |

#### Example - ETL @lazy rule:

**ETL:**
```etl
@lazy
rule TransferObjectViewBackButton
    transform s : ESM!TransferObjectView
    to t : UI!Button {
    t.name = s.fqName() + "::Back";
    t.label = "Back";
    t.icon = s.equivalent("TransferObjectViewBackButtonIcon");
    t.actionDefinition = s.equivalent("TransferObjectViewBackActionDefinition");
}
```

**ZETA:**
```java
@TransformRule(
    name = "TransferObjectViewBackButton",
    description = "Transform TransferObjectView to Back Button",
    targetTypes = Button.class
)
@Lazy
public TransformFunction<TransferObjectView, Button> transferObjectViewBackButton() {
    return (source, ctx) -> {
        Button target = ctx.createTarget(Button.class);
        target.setName(fqName(source) + "::Back");
        target.setLabel("Back");

        // Use rule-named equivalent - ETL: s.equivalent("TransferObjectViewBackButtonIcon")
        Icon icon = ctx.equivalent(source, "TransferObjectViewBackButtonIcon");
        target.setIcon(icon);

        // Use rule-named equivalent - ETL: s.equivalent("TransferObjectViewBackActionDefinition")
        BackActionDefinition actionDef = ctx.equivalent(source, "TransferObjectViewBackActionDefinition");
        target.setActionDefinition(actionDef);

        return target;
    };
}
```

### Pattern 2: Helper Method → @Lazy Rule

**DO NOT use helper methods to create elements that are ETL rules.** Convert them to @Lazy rules.

#### WRONG - Helper Method:

```java
// WRONG! This should be a @Lazy rule
private Button createBackButton(TransferObjectView source, ActorType actorType,
        TransformationContext ctx) {
    Button button = ctx.createTarget(Button.class);
    button.setName(fqName(source) + "::Back");
    // ... set properties
    return button;
}

// Called from another rule:
Button backButton = createBackButton(source, actorType, ctx);
```

#### CORRECT - @Lazy Rule:

```java
@TransformRule(name = "TransferObjectViewBackButton", ...)
@Lazy
public TransformFunction<TransferObjectView, Button> transferObjectViewBackButton() {
    return (source, ctx) -> {
        Button target = ctx.createTarget(Button.class);
        target.setName(fqName(source) + "::Back");
        // ... set properties
        return target;
    };
}

// Called from another rule using equivalent():
Button backButton = ctx.equivalent(source, "TransferObjectViewBackButton");
```

#### Why This Matters:

1. **Caching**: `ctx.equivalent()` caches results - helper methods don't
2. **XMI IDs**: @Lazy rules generate consistent XMI IDs based on (source, ruleName)
3. **ETL Semantics**: ETL uses `s.equivalent("RuleName")` - ZETA must match this pattern
4. **Traceability**: Rules are registered in transformation context, helpers are not

### Pattern 3: equivalentDiscriminated with null → equivalent

**When discriminator is null, use `ctx.equivalent(source, ruleName)` instead of `ctx.equivalentDiscriminated()`.**

#### WRONG:

```java
// WRONG! When discriminator is null, this falls back to type-based lookup
BackActionDefinition actionDef = ctx.equivalentDiscriminated(source,
    BackActionDefinition.class, "TransferObjectViewBackActionDefinition", null);
```

#### CORRECT:

```java
// CORRECT! Use rule-named equivalent when discriminator is null
BackActionDefinition actionDef = ctx.equivalent(source, "TransferObjectViewBackActionDefinition");
```

#### Why This Matters:

When `discriminator` is `null`, `equivalentDiscriminated()` falls back to **type-based lookup** instead of **rule-named lookup**. This causes mismatches with ETL which always uses rule-named lookups.

### Pattern 4: @Lazy Rules Have NO Guards

**ETL @lazy rules do NOT have guards - they are invoked on-demand.** ZETA @Lazy rules must follow the same pattern.

#### WRONG:

```java
@TransformRule(name = "TransferObjectViewBackActionDefinition", ...)
@Lazy
@Guard(method = "viewGuard")  // WRONG! @Lazy rules should not have guards
public TransformFunction<TransferObjectView, BackActionDefinition> transferObjectViewBackActionDefinition() {
    // ...
}
```

#### CORRECT:

```java
@TransformRule(name = "TransferObjectViewBackActionDefinition", ...)
@Lazy  // No @Guard - invoked on-demand via ctx.equivalent()
public TransformFunction<TransferObjectView, BackActionDefinition> transferObjectViewBackActionDefinition() {
    // ...
}
```

### Pattern 5: Split Button and Icon into Separate Rules

**When ETL has separate rules for Button and Icon, ZETA must have separate @Lazy rules too.**

#### ETL:

```etl
@lazy
rule TransferObjectViewBackButtonIcon
    transform s : ESM!TransferObjectView
    to t : UI!Icon {
    t.iconName = "arrow-left";
    t.name = s.name + "::BackIcon";
}

@lazy
rule TransferObjectViewBackButton
    transform s : ESM!TransferObjectView
    to t : UI!Button {
    t.name = s.fqName() + "::Back";
    t.icon = s.equivalent("TransferObjectViewBackButtonIcon");
    // ...
}
```

#### ZETA:

```java
@TransformRule(name = "TransferObjectViewBackButtonIcon", targetTypes = Icon.class)
@Lazy
public TransformFunction<TransferObjectView, Icon> transferObjectViewBackButtonIcon() {
    return (source, ctx) -> {
        Icon target = ctx.createTarget(Icon.class);
        target.setIconName("arrow-left");
        target.setName(source.getName() + "::BackIcon");
        return target;
    };
}

@TransformRule(name = "TransferObjectViewBackButton", targetTypes = Button.class)
@Lazy
public TransformFunction<TransferObjectView, Button> transferObjectViewBackButton() {
    return (source, ctx) -> {
        Button target = ctx.createTarget(Button.class);
        target.setName(fqName(source) + "::Back");

        // Get icon via equivalent - NOT inline creation
        Icon icon = ctx.equivalent(source, "TransferObjectViewBackButtonIcon");
        target.setIcon(icon);

        return target;
    };
}
```

### Pattern 6: No Fallback Creation

**If `ctx.equivalent()` returns null, DO NOT create the element inline.** This indicates a missing rule or guard issue.

#### WRONG:

```java
Icon icon = ctx.equivalent(source, "VisualElementIcon");
if (icon == null) {
    // WRONG! Don't create fallback
    icon = ctx.createTarget(Icon.class);
    icon.setIconName(source.getIconName());
}
target.setIcon(icon);
```

#### CORRECT:

```java
// If equivalent returns null, don't set the icon - investigate why it's null
Icon icon = ctx.equivalent(source, "VisualElementIcon");
target.setIcon(icon);  // May be null, that's OK
```

### Pattern 7: ButtonGroup Uses equivalent() for Buttons

**ButtonGroup rules should get buttons via `ctx.equivalent()`, not by creating them inline.**

#### WRONG:

```java
@TransformRule(name = "TransferObjectViewButtonGroup", ...)
@Lazy
public TransformFunction<TransferObjectView, ButtonGroup> transferObjectViewButtonGroup() {
    return (source, ctx) -> {
        ButtonGroup target = ctx.createTarget(ButtonGroup.class);

        // WRONG! Don't create buttons inline
        Button backButton = ctx.createTarget(Button.class);
        backButton.setName(fqName(source) + "::Back");
        // ...
        target.getButtons().add(backButton);

        return target;
    };
}
```

#### CORRECT:

```java
@TransformRule(name = "TransferObjectViewButtonGroup", ...)
@Lazy
public TransformFunction<TransferObjectView, ButtonGroup> transferObjectViewButtonGroup() {
    return (source, ctx) -> {
        ButtonGroup target = ctx.createTarget(ButtonGroup.class);
        target.setName(fqName(source) + "::PageActions");

        // Get buttons via equivalent - triggers @Lazy rules
        Button backButton = ctx.equivalent(source, "TransferObjectViewBackButton");
        if (backButton != null) target.getButtons().add(backButton);

        Button refreshButton = ctx.equivalent(source, "TransferObjectViewRefreshButton");
        if (refreshButton != null) target.getButtons().add(refreshButton);

        // ... other buttons

        return target;
    };
}
```

### Pattern 8: Use Constants for Rule Names

**When calling `ctx.equivalent()` with a rule name, ALWAYS use a constant defined in `Esm2UiConstraintNames.java`.** The same constant MUST be used in both the `@TransformRule(name = ...)` annotation and the `ctx.equivalent()` call.

#### WRONG - String literals:

```java
// In Esm2UiConstraintNames.java - constant not defined

// In TransformationClass.java
@TransformRule(name = "TransferObjectViewBackButton", ...)  // String literal
@Lazy
public TransformFunction<TransferObjectView, Button> transferObjectViewBackButton() { ... }

// In another file - different string, prone to typos
Button backButton = ctx.equivalent(source, "TransferObjectViewBackButon");  // Typo!
```

#### CORRECT - Use constants:

```java
// In Esm2UiConstraintNames.java
public static final String TRANSFER_OBJECT_VIEW_BACK_BUTTON = "TransferObjectViewBackButton";

// In TransformationClass.java
@TransformRule(name = TRANSFER_OBJECT_VIEW_BACK_BUTTON, ...)  // Uses constant
@Lazy
public TransformFunction<TransferObjectView, Button> transferObjectViewBackButton() { ... }

// In another file - same constant, compile-time checked
Button backButton = ctx.equivalent(source, TRANSFER_OBJECT_VIEW_BACK_BUTTON);  // Uses constant
```

#### Why This Matters:

1. **Compile-time safety**: Typos in constant names cause compile errors, not runtime bugs
2. **Refactoring**: Renaming a rule updates all usages automatically via IDE refactoring
3. **Discoverability**: Constants are searchable and auto-completable in IDEs
4. **Consistency**: Ensures rule name in `@TransformRule` matches `ctx.equivalent()` calls
5. **Documentation**: Constants in one file serve as a catalog of all rule names

#### Checklist for New Rules:

1. ☐ Add constant to `Esm2UiConstraintNames.java`: `public static final String RULE_NAME = "RuleName";`
2. ☐ Use constant in `@TransformRule(name = RULE_NAME, ...)`
3. ☐ Use constant in all `ctx.equivalent(source, RULE_NAME)` calls
4. ☐ Use constant in all `ctx.equivalentDiscriminated(source, Type.class, RULE_NAME, discriminator)` calls

---

## Files Requiring Changes

### TransferObject*.java Files (visualelement package)

These files need the most extensive changes - convert helper methods to @Lazy rules:

| File | Helper Methods to Convert | Status |
|------|---------------------------|--------|
| `TransferObjectViewTransformations.java` | createBackButton, createRefreshButton, createDeleteButton, createCancelButton, createUpdateButton + Icons | Done |
| `TransferObjectFormTransformations.java` | createBackButton, createCreateButton + Icons | Done |
| `TransferObjectTableTransformations.java` | createPageBackButton, createRowViewButton, createRowRemoveButton, createRowDeleteButton, createTableFilterButton, createTableRefreshButton, createTableExportButton, createTableCreateButton, createTableInlineCreateButton, createTableAddSelectorButton, createTableSetSelectorButton, createClearButton, createBulkRemoveButton, createBulkDeleteButton + Icons | Done (all ~60 @Lazy rules migrated from helper methods) |

### equivalentDiscriminated with null → equivalent

All files with `ctx.equivalentDiscriminated(source, Type.class, ruleName, null)` must be changed to `ctx.equivalent(source, ruleName)`:

| File | Status |
|------|--------|
| `TransferObjectTableTransformations.java` | Done |
| `MenuItemAccessTransformations.java` | Done |
| `MenuItemGroupTransformations.java` | Done |
| `GroupTransformations.java` | Done |
| `ContainerTransformations.java` | Done |
| `AccessTransformations.java` | Done |
| `TabularReferenceFieldActionUtils.java` | Done |
| `AccessViewTransformations.java` | Done |

### ActionButton Rules

| File | Changes Needed | Status |
|------|----------------|--------|
| `ActionButtonTransformations.java` | Remove @Guard from @Lazy rules, add missing ActionButtonCustomActionDefinition rule | Done |

### Other Transformation Files to Audit

Each transformation file must be audited to ensure:
1. All ETL rules have corresponding ZETA @TransformRule
2. No helper methods that should be @Lazy rules
3. No equivalentDiscriminated with null discriminator
4. No fallback creation when equivalent returns null

| File | Audit Status |
|------|-------------|
| `AccessFormTransformations.java` | Done |
| `AccessTableTransformations.java` | Done |
| `AccessViewTransformations.java` | Done |
| `RelationFeatureFormTransformations.java` | Done |
| `RelationFeatureTableTransformations.java` | Done |
| `RelationFeatureViewTransformations.java` | Done |
| `TabularReferenceFieldTableTransformations.java` | Done |
| `TabularReferenceFieldLinkTransformations.java` | Done |
| `OperationFormInputTransformations.java` | Done |
| `OperationFormOutputTransformations.java` | Done |
| `OperationFormConfirmationTransformations.java` | Done |
| `OperationFormTableRowTransformations.java` | Done |
| `OperationFormTableBulkOperationCallTransformations.java` | Done |
| `OperationFormTableTableOperationCallTransformations.java` | Done |
| `DataFieldTransformations.java` | Done |
| `VisualElementTransformations.java` | Done |

---

## Implementation Strategy: Phased Levels

The implementation follows a dependency-based level approach. Each level MUST be completed before moving to the next - elements at level N depend on elements from levels 0 to N-1.

A level is **complete** when:
1. All ETL and Zeta elements for that level are equivalent
2. `ctx.equivalent()` and `ctx.equivalentDiscriminated()` calls no longer return `null`
3. Element counts match between ETL and Zeta for that level's types

### Phase 1: Level 0 - Foundation Types COMPLETE

Foundation types that other elements depend on.

**Goal**: Ensure ClassType and RelationType counts match ETL exactly.

| Type | ETL Count | ZETA Count | Status |
|------|-----------|------------|--------|
| ClassType | 133 | 133 | MATCHED |
| RelationType | 245 | 245 | MATCHED |

**Completed Tasks**:
- Fixed ClassType guard conditions (enabled `@ActivityBased`, fixed `isGenerated()`)
- Fixed RelationType by using named `equivalent()` calls with rule names
- Removed inline `createRelationType()` fallback methods
- Run benchmark, verified type counts match

### Phase 2: Level 1 - Leaf ActionDefinitions IN PROGRESS

ActionDefinitions that don't depend on other ActionDefinitions - these are the "leaves" of the dependency tree.

**Goal**: Implement all `@Lazy` ActionDefinition rules that are invoked via `ctx.equivalent()`.

**Transformation Classes**:
1. `TransferObjectViewTransformations.java` - BackActionDefinition, RefreshActionDefinition, UpdateActionDefinition, etc.
2. `TransferObjectFormTransformations.java` - BackActionDefinition, RefreshActionDefinition, CreateActionDefinition, etc.
3. `TransferObjectTableTransformations.java` - OpenPageActionDefinition, FilterActionDefinition, RefreshActionDefinition, etc.
4. `TabularReferenceFieldTableTransformations.java` - Simple ActionDefinitions
5. `OperationFormTransformations.java` - Simple ActionDefinitions

**Tasks**:
- Implement TransferObjectView ActionDefinitions with `@Lazy`
- Implement TransferObjectForm ActionDefinitions with `@Lazy`
- Implement TransferObjectTable ActionDefinitions with `@Lazy`
- Implement TabularReferenceField simple ActionDefinitions
- Implement OperationForm simple ActionDefinitions
- Run benchmark, verify ActionDefinition counts decrease

### Phase 3: Level 2 - ClassType-Dependent ActionDefinitions

ActionDefinitions that depend on ClassTypes created in Level 0.

**Goal**: Implement ActionDefinitions that require ClassType equivalents.

| Type | ETL Count | Missing |
|------|-----------|---------|
| InlineCreateRowActionDefinition | 76 | 76 |

**Transformation Classes**:
1. `TabularReferenceFieldTableTransformations.java` - ClassType-dependent rules
2. `OperationFormTableRowTransformations.java`
3. `OperationFormTableBulkOperationCallTransformations.java`
4. `OperationFormTableTableOperationCallTransformations.java`

**Tasks**:
- Implement InlineCreateRowActionDefinition (76 missing)
- Implement ClassType-dependent TabularReferenceField rules
- Implement OperationForm ParameterlessCallOperationActionDefinition rules
- Run benchmark, verify InlineCreateRowActionDefinition count

### Phase 4: Level 3 - Action Rules

Actions that reference ActionDefinitions from Levels 1-2 via `ctx.equivalent()` and `ctx.equivalentDiscriminated()`.

**Goal**: Convert inline Action creation to use shared ActionDefinitions.

**Transformation Classes**:
1. `AccessViewTransformations.java` - Use `ctx.equivalent()` for Actions
2. `AccessFormTransformations.java` - Use `ctx.equivalent()` for Actions
3. `AccessTableTransformations.java` - Use `ctx.equivalent()` for Actions
4. `RelationFeatureViewTransformations.java` - Use shared ActionDefinitions
5. `RelationFeatureTableTransformations.java` - Use shared ActionDefinitions
6. `TabularReferenceFieldActionUtils.java` - Refactor to use `ctx.equivalentDiscriminated()`

**Tasks**:
- Convert AccessView actions to use `ctx.equivalent()`
- Convert RelationFeature actions to use shared ActionDefinitions
- Convert OperationForm actions to use `ctx.equivalentDiscriminated()`
- Run benchmark, verify Action count and no validation errors

### Phase 5: Level 4 - Consumer Rules

Rules that consume Actions and ActionDefinitions to populate final structures.

**Goal**: Verify all PageDefinitions and VisualElements have correct actions.

**Transformation Classes**:
- All PageDefinition-creating transformations
- All VisualElement-creating transformations

**Tasks**:
- Verify PageDefinition actions are properly populated
- Verify VisualElement buttons have correct ActionDefinitions
- Run full benchmark validation

## Configuration Requirements COMPLETE

### Resource Alias Configuration

The Zeta transformation sets the source resource alias to **"esm"** to match ETL's XMI ID pattern.

**Implementation** (`Esm2UiZetaTransformation.java`, lines 256-259):
```java
// Register "esm" alias for the source ResourceSet to match ETL semantics
ctx.registerResource("esm", esmModel.getResourceSet());
ctx.setPreferredSourceAlias("esm");
```

**Status**: Verified working. Both ETL and ZETA use `(esm/...)` pattern in XMI IDs:
- ETL: `GenericUser/(esm/_ycQsINHoEfCVxvEzCDfUJw)/TransferObjectTableSetSelectorSetActionDefinition`
- Zeta: `PriceModifierData_Table/(esm/_-rlq8sRiEfCly8guYWWzVg)/TransferObjectTableSetSelectorSetActionDefinition`

## Accepted Discrepancies

The following discrepancies are **accepted** and should **not** be fixed in this change:

### 1. Minor XMI ID Format Differences

Some minor formatting differences in XMI IDs may remain after fixing the resource alias. These will be addressed separately if needed.

**Status**: To be evaluated after resource alias is fixed.

### 2. Foundation Type Counts - FIXED

Both ClassType and RelationType counts now match between ETL and ZETA:

| Type | ETL Count | ZETA Count | Status |
|------|-----------|------------|--------|
| ClassType | 133 | 133 | MATCHED |
| RelationType | 245 | 245 | MATCHED |

**ClassType Fix**: Fixed `DataFieldTransformations.isGenerated()` and enabled `@ActivityBased` annotation.

**RelationType Fix**:
- Replaced `ctx.equivalent(source, RelationType.class)` with named `ctx.equivalent(source, RULE_NAME)`
- Removed inline `createRelationType()` fallback methods that were creating duplicate RelationTypes
- Rule names: `RELATION_TYPE` for RelationFeature sources, `ACCESS` for Access sources

## Verification

After each phase:
1. Run `RackInspectBenchmarkTest`
2. Compare element counts by type between ETL and Zeta
3. Verify no `null` returns from `ctx.equivalent()` calls
4. Verify no validation errors

## Success Criteria

1. All phase levels complete with matching element counts
2. `ctx.equivalent()` and `ctx.equivalentDiscriminated()` never return `null` unexpectedly
3. No workarounds or divergent logic from ETL
4. Shared utility methods for common transformation patterns
5. Clean, minimal code with no legacy workarounds

## Known Zeta Framework Issues to Report

When Zeta features don't work as expected, document here:

| Issue | Description | Status |
|-------|-------------|--------|
| (none currently) | | |

## References

- ETL Rule Files: `judo-tatami-esm2ui/target/classes/tatami/esm2ui/transformations/ui/`
- Zeta Transformation Files: `judo-tatami-esm2ui/src/main/java/hu/blackbelt/judo/tatami/esm2ui/zeta/transformations/`
- Zeta Library: `/Users/robson/Project/judo-ng/runtime/judo-zeta/`
- RackInspect Test: `RackInspectBenchmarkTest.java`
