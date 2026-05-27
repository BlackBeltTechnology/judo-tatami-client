## Why

`Esm2UiWork` emits `OperationFormCallAction` instances with a null
`targetPageDefinition` when the action is transcluded into a *self-referential*
page context (an entity's self-relation `RelationFeatureView`, or an operation's
own output-view self-loop) **and** the action's input/output transfer-object type
differs from the page's data type.

The resulting UI model passes `ui.evl` validation, but downstream React TSX
generation in `judo-ui-react` crashes with a `NullPointerException` in
`ParameterlessCallOperationAction.fragment.hbs:77` and
`OpenOperationInputFormAction.fragment.hbs:3` because those Handlebars templates
unconditionally dereference `action.targetPageDefinition.name`.

Same-type actions (output type == page's data type, e.g. `Offer.generateNewVersion`
returning `Offer`) are wired correctly today because their target page lives
inside the same self-referential cycle — the bug only surfaces when the I/O type
diverges. Workarounds (forcing `postCallAccessNavigation`, hiding actions, or
patching templates) all degrade UX or hide the real cause.

## What Changes

- **Make `OperationFormCallAction` wiring TPD-explicit at every transclusion site.**
  Today, only the canonical `OperationFormCallAction` rule (in `operationForm.etl`,
  Site A) sets `targetPageDefinition`; every other site
  (`relationFeatureView.etl`, `accessView.etl`, `operationFormOutput.etl`'s
  cross-type branch, and the bulk/table-row equivalents) relies on
  `equivalentDiscriminated` deep-copy inheritance. The change is to
  **explicitly assign `targetPageDefinition`** on every discriminator copy at the
  transclusion site, using the same canonical-target lookup as Site A
  (`s.equivalent("OperationOutputPageDefinition")` /
  `s.equivalent("OperationUnmappedInputPageDefinition")` /
  `s.equivalent("OperationFormMappedInputSelectorCallOperationPageDefinition*")`).

- **Symmetric fix** for the three OperationFormCallAction variants the report
  identifies:
  - `ParameterlessCallOperationAction` (output-only, no postCallAccessNavigation)
  - `OpenOperationInputFormAction` (unmapped input form)
  - `InputFormCallOperationAction` and bulk/selector variants
    (`OperationFormTableRowCallAction`, `OperationFormTableBulkCallAction`)

- **Regression test:** new `Esm2UiSelfReferentialOperationActionTest` with the
  minimal repro model from the bug report (entity self-relation +
  cross-I/O-type OperationForm with no `postCallAccessNavigation`).
  Asserts non-null `targetPageDefinition` on the action copy living on the
  self-referential `RelationFeatureView` page.

- **No metamodel changes** — purely a transformation fix.

## Capabilities

### New Capabilities

_None._ This is a fix to existing behavior.

### Modified Capabilities

- `pages-actions`: Adds a requirement that `OperationFormCallAction.targetPageDefinition`
  MUST be non-null whenever the action's source `OperationForm` has an input or
  output parameter, regardless of the transclusion context (top-level
  `AccessViewPage`, `RelationFeatureView`, `OperationOutputPageDefinition`,
  including self-referential and recursive contexts) and regardless of whether
  the action's I/O transfer-object type matches the page's data type.

## Impact

- **ETL files modified:**
  - `judo-tatami-esm2ui/src/main/epsilon/transformations/ui/modules/structure/relationFeatureView.etl`
    (sets TPD on the per-page `OperationFormCallAction` discriminator copy)
  - `judo-tatami-esm2ui/src/main/epsilon/transformations/ui/modules/accesspoint/accessView.etl`
    (defence-in-depth: explicit TPD on the AccessView transclusion site)
  - `judo-tatami-esm2ui/src/main/epsilon/transformations/ui/modules/ui/operationFormOutput.etl`
    (current `if (op.input.target == operationForm.input.target)` override
    becomes an unconditional TPD assignment based on the action's own I/O kind)

- **EOL files (likely modified):**
  - `judo-tatami-esm2ui/src/main/epsilon/operations/esm/ui/operationForm.eol`
    — extract a shared `getTargetPageDefinition() : UI!ui::PageDefinition` helper
    that mirrors Site A's branching (`hasInputParameter` / `hasSelectorInput` /
    `hasOutputParameter`) so every transclusion site uses the same logic. DRY.

- **Test files added/modified:**
  - New: `Esm2UiSelfReferentialOperationActionTest.java`
  - Possibly augmented: `Esm2UiOperationsTest` /
    `Esm2UiPageDefinitionTest` (regression assertions for the
    `previous`-style self-relation view).

- **No new dependencies, no API/binary changes.**

- **No breaking changes** — actions that previously had a correct
  `targetPageDefinition` keep it; actions that previously had `null` TPD now
  point at the correct generated page. Templates in `judo-ui-react` are
  unaffected (their existing unconditional `pageName` dereference becomes safe).

- **Downstream impact:** Resolves the `rackinspect` build failure
  (`Offer.generateJobSheet`-style operations on self-referential views) without
  requiring `postCallAccessNavigation` workarounds or template overrides.
