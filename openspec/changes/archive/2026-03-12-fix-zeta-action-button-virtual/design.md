## Context

Zeta's `ActionButtonTransformations.java` has three `@Lazy` rules for action definitions:
- `ActionButtonSubmitActionDefinition` → `CustomActionDefinition(actionName="SUBMIT")`
- `ActionButtonCancelActionDefinition` → `BackActionDefinition`
- `ActionButtonCustomActionDefinition` → `CustomActionDefinition` (no actionName, no guard, **orphaned**)

The main `actionButtonVisualElement()` rule handles SUBMIT and CANCEL correctly but its `else` block is empty (comment says "Other/custom action types — no actionDefinition"). ETL's `actionButton.etl` has a third branch:
```etl
} else if (s.action == ESM!esm::ui::Action#VIRTUAL) {
    t.actionDefinition = s.equivalent("ActionButtonVirtualActionDefinition");
    t.buttonStyle = "contained";
}
```

The ETL also has a separate `@Lazy ActionButtonVirtualActionDefinition` rule with guard `action == VIRTUAL` that produces `CustomActionDefinition(actionName="VIRTUAL")`.

## Goals / Non-Goals

**Goals:**
- `ActionButton(action=VIRTUAL)` produces identical ETL and Zeta outputs
- PROB-3 regression test becomes GREEN
- PROB-1 false alarm resolved (test un-disabled)
- PROB-4 mini-model fixed (operation reference resolved correctly)

**Non-Goals:**
- Not addressing PROB-2 (TabularReferenceTableRowViewAction targetPageDefinition) — separate change
- Not changing the ETL transformation logic

## Decisions

**Decision 1: Add a new `ActionButtonVirtualActionDefinition` rule, delete `ActionButtonCustomActionDefinition`**

The existing `ActionButtonCustomActionDefinition` has no corresponding ETL rule and is never called from anywhere in Zeta. It must be removed to avoid potential accidental activation. The new rule follows the exact pattern of `ActionButtonSubmitActionDefinition`:

```java
@TransformRule(name = "ActionButtonVirtualActionDefinition")
@Lazy
@Extends(ABSTRACT_VISUAL_ELEMENT_ACTION_DEFINITION)
TransformFunction<ActionButton, CustomActionDefinition> actionButtonVirtualActionDefinition() {
    // guard: action == VIRTUAL
    // sets actionName = "VIRTUAL"
}
```

A `@Guard` method `isVirtualAction` mirrors `isSubmitAction` and `isCancelAction`.

**Decision 2: Replace else-block with VIRTUAL branch**

```java
} else if (source.getAction() == Action.VIRTUAL) {
    CustomActionDefinition virtualAction = ctx.equivalent(source, "ActionButtonVirtualActionDefinition");
    target.setActionDefinition(virtualAction);
    target.setButtonStyle("contained");
}
```

**Decision 3: Fix `buildNonBulkTableOperationModel()` — add `.withOperation(doAction)` to `TableOperationBuilder`**

`OperationFormImpl.getOperationReference()` returns `tableOperation.getOperation()` directly (not resolved by string) when the `OperationForm` is inside a `TableOperation`. The mini-model was missing this binding, causing ETL to crash. After the fix, re-run PROB-4 to determine if Zeta actually has a real bug.

## Risks / Trade-offs

- [Removing `ActionButtonCustomActionDefinition`] → It was never referenced anywhere in the codebase so deletion is safe. Verified by grep.
- [PROB-4 real bug unknown] → After the builder fix, PROB-4 may pass (Zeta was fine all along) or reveal a real Zeta bug. The `@Disabled` is kept until confirmed.
