## Context

In `TransferObjectTableTransformations` and `TabularReferenceFieldTableTransformations`, non-bulk `TableOperation` button groups call `ctx.equivalentDiscriminated(operationForm, Icon.class, "OperationFormTableNonBulkCallOperationButtonIcon", buttonGroupId)` to assign `button.icon`. The `OperationFormTableNonBulkCallOperationButtonIcon` Zeta rule has a `@Guard(method = "hasIcon")` that should prevent icon creation when the `OperationForm` has no `iconName`.

However, `equivalentDiscriminated()` in the Zeta framework has a fallback path (line ~2374 in `TransformationContext.java`):

```java
if (original == null) {
    original = equivalent(source, targetType);  // picks ANY Icon rule!
}
```

When the specific rule's guard fails (no `iconName`), `original = null`, and the fallback invokes `equivalent(source, Icon.class)` which matches other `OperationForm → Icon` rules (e.g., `OperationFormVisualElementIcon`), creating an unwanted icon element.

ETL semantics: `button.icon = operationForm.equivalent("OperationFormTableNonBulkCallOperationButtonIcon", id)` — when the rule's guard fails, ETL `equivalent()` returns `null`, so `button.icon = null`. No fallback.

## Goals / Non-Goals

**Goals:**
- Fix Zeta to produce `null` icon on non-bulk operation buttons when `OperationForm` has no `iconName`, matching ETL output
- Pass `testProb04_orphanNonBulkCallActionDefinition` dual test

**Non-Goals:**
- Fix the `equivalentDiscriminated` fallback in the framework itself (separate concern)
- Change bulk operation icon handling (bulk path is not affected)
- Change row operation icon handling (uses `hasIcon` guard already)

## Decisions

### Decision: Add explicit `hasIcon` guard at the call site

Add `if (operationForm.getIconName() != null && !operationForm.getIconName().isEmpty())` before each `equivalentDiscriminated` call for the non-bulk icon in:
1. `TransferObjectTableTransformations` (~line 1794)
2. `TabularReferenceFieldTableTransformations` (~line 920)

**Rationale**: This is the minimal change, mirrors the existing pattern in `TransferObjectTableTransformations` for row operation icons (line ~1648), and is consistent with how `tabularReferenceFieldTable.etl` guards its row icon calls. It prevents the framework fallback from being triggered.

**Alternative considered**: Fix the `equivalentDiscriminated` fallback in the framework to NOT fall through when a named rule guard fails. This is the correct fix at the framework level but is a larger change with potential for regressions across all Zeta transformations. Out of scope here.

## Risks / Trade-offs

- [Risk] Other callers of `equivalentDiscriminated` for non-bulk icon might exist → Mitigation: grep confirms only 2 call sites (TransferObjectTable and TabularReferenceField)
- [Trade-off] Call-site guard duplicates the rule-level guard logic → Acceptable: it's a one-liner and consistent with existing patterns in the codebase

## Migration Plan

No migration needed — this is a pure Zeta logic fix. The dual test verifies ETL/Zeta parity before/after.
