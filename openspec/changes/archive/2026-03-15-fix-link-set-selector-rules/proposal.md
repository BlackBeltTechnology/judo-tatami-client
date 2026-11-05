## Why

The ZETA `TabularReferenceFieldLinkSetSelectorTransformations` class embeds 6 ETL rules as private helper methods inside the `linkSetSelectorPageDefinition()` rule instead of exposing them as separate `@TransformRule`s. The ETL `calculateActions` method calls `self.equivalent("TabularReferenceFieldLinkSetSelectorTableCreateOpenAction")` and `self.equivalent("TabularReferenceFieldLinkSetSelectorTableInlineCreateRowAction")` — these return `null` in ZETA because no matching `@TransformRule` exists, causing missing Create::Open and Inline::Create::Row actions on the LinkSetSelectorPage.

Additionally, the 4 inline action helpers (Set, Back, Filter, Range) produce incorrect XMI IDs because they're created via `ctx.createTarget()` inside the PageDefinition rule body rather than in their own rules.

## What Changes

- Add a synthetic ESM dual test model that triggers the LinkSetSelector path (single-valued relation with set+create support)
- Add a dual test asserting ETL/ZETA equivalence for the LinkSetSelector scenario
- Promote 6 private helper methods to proper `@Lazy @Greedy @TransformRule`s in `TabularReferenceFieldLinkSetSelectorTransformations.java`
- Add a 7th rule for `TabularReferenceFieldLinkSetSelectorTableInlineCreateRowAction` (currently missing entirely)
- Add corresponding constraint name constants to `Esm2UiConstraintNames.java`

## Capabilities

### New Capabilities

- `link-set-selector-dual-test`: Synthetic ESM model and dual test reproducing the LinkSetSelector missing-rule problem
- `link-set-selector-rule-fix`: Promote private helpers to proper `@TransformRule`s and add the missing InlineCreateRow rule

### Modified Capabilities

None.

## Impact

- **Test files:** `TestModelBuilders.java` (new builder), `Esm2UiExternalDiffTest.java` (new test case)
- **Production code:** `TabularReferenceFieldLinkSetSelectorTransformations.java` (refactor helpers → rules), `Esm2UiConstraintNames.java` (new constants)
- **Risk:** Low — only affects link-type TabularReferenceField with set+create support
