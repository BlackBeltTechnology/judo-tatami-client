## Context

The ZETA `TabularReferenceFieldLinkSetSelectorTransformations.java` implements the ETL rules from `tabularReferenceFieldLinkSetSelector.etl`. The ETL file defines 7 separate `@lazy @greedy` rules, but the ZETA implementation only has 1 `@TransformRule` (the PageDefinition) and embeds the other 6 as private helper methods.

This is the **exact same pattern** as the `TabularReferenceFieldTableAddSelectorTransformations` fix (Pattern A from `fix-cross-service-relations`), but for the LINK variant instead of the TABLE variant.

The ETL `calculateActions` method in `tabularReferenceField.eol` (lines 102-125) calls `self.equivalent("TabularReferenceFieldLinkSetSelectorTableCreateOpenAction")` and `self.equivalent("TabularReferenceFieldLinkSetSelectorTableInlineCreateRowAction")` when `relation.isSetSupported() && relation.isCreateSupported() && not isForm`. These return `null` in ZETA because no `@TransformRule` with those names exists.

The 4 inline action helpers (Set, Back, Filter, Range) work functionally (they're consumed in the PageDefinition rule body), but produce incorrect XMI IDs — ETL gives each rule its own ID like `ActorType/(esm/_id)/TabularReferenceFieldLinkSetSelectorSetAction`, while ZETA derives IDs from the parent rule name.

## Goals / Non-Goals

**Goals:**
- Create a synthetic dual test that reproduces the problem (RED → GREEN TDD)
- Promote all 6 private helpers to `@Lazy @Greedy @TransformRule`s
- Add the missing `TabularReferenceFieldLinkSetSelectorTableInlineCreateRowAction` rule
- Add constraint name constants to `Esm2UiConstraintNames.java`
- Dual test passes after fix

**Non-Goals:**
- Fixing other similar patterns (those should be separate changes)
- Changing ETL rules
- Fixing the TabularReferenceFieldTableAddSelector variant (already fixed)

## Decisions

### Decision: Follow the same fix pattern as TableAddSelector

The `TabularReferenceFieldTableAddSelectorTransformations` fix established the pattern: promote private helpers to `@TransformRule` methods, remove the private helpers, and call `ctx.equivalent()` from the PageDefinition rule. Apply the same approach.

### Decision: Test model uses single-valued relation with set+create support

To trigger the link set selector path:
- `upper=1` (single-valued → link branch in calculateActions)
- `setSupported=true` (triggers SetSelector page creation)
- `createable=true` (triggers Create::Open/InlineCreateRow actions on SetSelector page)
- `RelationKind.ASSOCIATION` (allows set support)
- Target entity has form, view, table defined

### Decision: Add constants before rules

Add all 6 new constants to `Esm2UiConstraintNames.java` first, then use them in the `@TransformRule` definitions. This avoids compile errors during incremental implementation.

## Risks / Trade-offs

- [Risk: Test model doesn't trigger the right path] → Mitigate by verifying the ETL output first — the dual test should show ETL producing the expected actions.
- [Risk: XMI ID format changes break existing models] → Low risk — these are new rules that previously returned `null`, so existing models couldn't have depended on the old (wrong) IDs.
