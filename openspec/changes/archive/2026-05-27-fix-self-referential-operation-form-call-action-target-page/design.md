## Context

The ESM→UI transformation emits one `OperationFormCallAction` (or its
`OperationFormTableRowCallAction` / `OperationFormTableBulkCallAction` /
`OperationFormTableTableCallAction` variant) per **(OperationForm, page context)**
pair. Each pair is materialised as a *discriminator copy* of a canonical action
object.

### How a discriminator copy is built today

```
   ┌────────────────────────────────────────────────────────────────┐
   │  equivalentDiscriminated(transformation, baseId, discriminator)│
   │  defined in operations/id.eol                                  │
   └────────────────────────────────────────────────────────────────┘
                            │
       ┌────────────────────┴────────────────────┐
       ▼                                         ▼
   1. Check __cacheMap[targetId]            5. f.setId(targetId)
      hit → return                             __cacheMap.put(targetId, f)
                                               return f
   2. Walk resource, find by id, cache
   3. miss → f = self.equivalent(rule)         ▲
      (FIRES canonical rule body)              │
   4. ecoreUtil.copy(f); add to resource ──────┘
      (deep clone; non-containment xrefs
       use EMF default = preserve original)
```

Step 3 — the canonical rule — is the **only** place that sets
`targetPageDefinition`. For `OperationFormCallAction` this is the rule in
`judo-tatami-esm2ui/src/main/epsilon/transformations/ui/modules/ui/operationForm.etl`
(the body that branches on `hasInputParameter` / `hasSelectorInput` /
`hasOutputParameter`).

Step 4 — `EcoreUtil.copy` — by default uses `useOriginalReferences = true`, so
a non-containment cross-reference (`targetPageDefinition`) on the canonical
points at the same `PageDefinition` from every discriminator copy.

### The transclusion sites

Three sites then *retrieve* the discriminator copy via `equivalentDiscriminated`
and append it to the appropriate page's `actions`:

```
   Site C — relationFeatureView.etl:33
   ────────────────────────────────────
   var operationCallAction =
       operationForm.equivalentDiscriminated("OperationFormCallAction", id);
   operationCallAction.actionDefinition = ...
   operationCallAction.ownerDataElement = ...
   operationCallAction.targetDataElement = ...
   //                  ↑ NO targetPageDefinition assignment
   t.actions.add(operationCallAction);

   Site D — accessView.etl:31         ── same pattern
   Site B — operationFormOutput.etl:46 ── same pattern PLUS a conditional
                                          override (only if I/O types match):
       if (op?.input?.target == operationForm?.input?.target) {
           operationCallAction.targetPageDefinition = t;
       }
   Site E — tabularReferenceField.eol:287, 303, 312
       (TableRow / TableBulk / TableTable variants) — same pattern, no TPD
```

### Where TPD goes null

Empirical evidence from the rackinspect bug report (5 of 7 discriminator copies
have TPD set; the two on self-referential contexts have TPD = null) is most
consistent with **Possibility 1** from the explore phase: `EcoreUtil.copy`'s
cross-reference handling is interacting fragilely with the
"canonical → resource.contents → copy → moved into page.actions" lifecycle in
self-referential traversals. The exact EMF mechanism is not necessary to pin
down to fix the bug — the **structural** fix (do not rely on copy inheritance)
is robust regardless.

### Stakeholders

- `judo-tatami-client` maintainers (this repo)
- `judo-ui-react` template authors (consumers of TPD)
- Any project hitting the rackinspect bug pattern (entity self-relation +
  cross-type operation I/O)

## Goals / Non-Goals

**Goals:**

- Every emitted `OperationFormCallAction` (and table-row / table-bulk / table-table
  variants) has a non-null `targetPageDefinition` whenever the source
  `OperationForm` has any input or output parameter.
- Property holds independent of transclusion context (top-level AccessView,
  RelationFeatureView, OperationOutputPageDefinition) and independent of
  whether the action's I/O transfer-object type matches the page's data type.
- The wiring logic is **single-sourced**: one EOL helper, used by every
  transclusion site, so divergence can never re-introduce the bug.
- No regressions on existing same-I/O-type cases (e.g.
  `generateNewVersion`-style operations).
- Verifiable by a unit test that builds the minimal repro model and asserts
  non-null TPD on the self-referential view's action copy.

**Non-Goals:**

- Pinning down the precise EMF mechanism that produces null TPD on the
  self-referential copies. The structural fix removes the dependency on that
  fragile path entirely.
- Changing the React (`judo-ui-react`) Handlebars templates. The templates'
  unconditional `pageName <ref>` dereference becomes safe once TPD is always
  populated. (Adding defensive null-guards in templates is a separate
  `judo-ui-react` concern, out of scope here.)
- Refactoring `equivalentDiscriminated` or `EcoreUtil.copy` behavior.
- Touching `postCallAccessNavigation` semantics.
- Metamodel changes (ESM or UI).

## Decisions

### D1 — Single-source the TPD lookup via a new EOL helper

Add a `getTargetPageDefinition() : UI!ui::PageDefinition` operation on
`ESM!esm::ui::OperationForm` in
`judo-tatami-esm2ui/src/main/epsilon/operations/esm/ui/operationForm.eol`.
It mirrors Site A (the canonical rule body) exactly:

```eol
@cached
operation ESM!esm::ui::OperationForm getTargetPageDefinition() : UI!ui::PageDefinition {
    if (self.hasInputParameter()) {
        if (self.hasSelectorInput()) {
            if (self.eContainer.isKindOf(ESM!esm::ui::MenuItemOperation)) {
                return self.equivalent("OperationFormMappedInputSelectorCallOperationPageDefinitionForMenuOperations");
            } else {
                return self.equivalent("OperationFormMappedInputSelectorCallOperationPageDefinition");
            }
        } else {
            return self.equivalent("OperationUnmappedInputPageDefinition");
        }
    } else if (self.hasOutputParameter()) {
        return self.equivalent("OperationOutputPageDefinition");
    }
    return null;
}
```

Why an EOL helper (and not duplicating the branching at every site)?
**DRY** is non-negotiable per the project's AGENTS.md. Today the canonical
rule is the single source of truth but only via *inheritance*. Replacing that
implicit single-source with an explicit one keeps the principle intact and
makes the contract visible at every callsite.

**Alternative considered: inline the assignment at each site without a
helper.** Rejected because the branching logic is non-trivial (4 outcomes)
and would inevitably drift between sites over time.

**Alternative considered: change `equivalentDiscriminated` to recopy
cross-references when copying.** Rejected: too invasive, affects all
discriminated transformations across all judo-tatami pipelines, high
regression risk.

### D2 — Apply the helper at every OperationFormCallAction transclusion site

Update the four call sites:

| Site | File | Change |
|---|---|---|
| C | `relationFeatureView.etl` | After `equivalentDiscriminated("OperationFormCallAction", id)` and the existing assignments, add `operationCallAction.targetPageDefinition = operationForm.getTargetPageDefinition();` |
| D | `accessView.etl` | Same pattern |
| B | `operationFormOutput.etl` | Replace the conditional `if (op.input.target == operationForm.input.target) { operationCallAction.targetPageDefinition = t; }` with an unconditional `operationCallAction.targetPageDefinition = operationForm.getTargetPageDefinition();` (the special case where the target is the current output page `t` is preserved if-and-only-if it matches the helper's resolution, which it does by construction). |
| E | `tabularReferenceField.eol` (rowOperations / tableOperations bulk + non-bulk loops) | Same pattern for `OperationFormTableRowCallAction`, `OperationFormTableBulkCallAction`, `OperationFormTableTableCallAction` |

Rationale: making the assignment **explicit and identical at every site**
eliminates the inheritance fragility entirely. After the change, the wiring is
also self-documenting at the callsite.

### D3 — Keep canonical rule (Site A) unchanged

Site A in `operationForm.etl` stays as-is. The canonical action object is
still where the action's identity (id, name, container linkage) is established
and where `getTargetPageDefinition()` is logically "consumed" first. Leaving
it unchanged minimises diff surface and keeps the existing fast path for
contexts that don't trigger the EMF-copy fragility.

**Alternative considered: replace Site A's body with `t.targetPageDefinition
= s.getTargetPageDefinition();`**. Equivalent semantically, but creates
unnecessary churn and risks subtle ordering issues with `@lazy`/`@greedy`
rule firing. Deferred to a possible future cleanup.

### D4 — Apply the same fix to all 4 action variants

The bug report mentions 4 React Handlebars templates that unconditionally
dereference a TPD-like reference:

- `ParameterlessCallOperationAction.fragment.hbs` ↔ `OperationFormCallAction` (no input)
- `OpenOperationInputFormAction.fragment.hbs` ↔ `OperationFormCallAction` (form input)
- `InputFormCallOperationAction.fragment.hbs` ↔ `OperationFormCallAction` (selector input variant)
- `BulkCallOperationAction.fragment.hbs` ↔ `OperationFormTableBulkCallAction` / `OperationFormTableTableCallAction`

The single helper `getTargetPageDefinition()` covers all 4 (the branching
inside the helper already disambiguates). Sites C/D/B all use the same helper
call; Site E (table variants) uses the same helper call on the table-row /
table-bulk / table-table copies.

### D5 — Test strategy: minimal repro, asserts non-null TPD

Per AGENTS.md guidance (TDD):

1. New test class `Esm2UiSelfReferentialOperationActionTest` with the minimal
   bug-triggering shape (Entity_A self-relation `previous` + cross-type
   operations `doX`/`doY`).
2. The test asserts `getTargetPageDefinition() != null` on the
   `OperationFormCallAction` discriminator copy that lives on the
   self-referential `RelationFeatureView` page.
3. A control assertion confirms the top-level `AccessViewPage` already wires
   TPD correctly today (regression guard).
4. Test FAILS on `develop` (proves the bug exists), PASSES after applying
   D1+D2.

**Alternative considered: only run-time test via `judo-ui-react` generation.**
Rejected: that test would live in a downstream project; this repo can and
should own the failing assertion at the UI-model level — the bug *is* a UI
model bug.

### D6 — Verifiability via XMI grep

Per the bug report's "Verifying in any model" snippet, every
`OperationFormCallAction` in the regenerated UI XMI should carry a
`targetPageDefinition` attribute (or be one of the rare legitimate-null cases:
operations with neither input nor output, which the React templates do not
dereference). Adding a CLI grep recipe to the test's Javadoc helps users
verify the fix in any downstream model.

## Risks / Trade-offs

- **[Risk] Site B's removed conditional was a deliberate "prefer same-page"
  optimisation.**  
  Mitigation: The helper's return value for an action whose I/O matches the
  current output page resolves to that same page by construction
  (`s.equivalent("OperationOutputPageDefinition")` returns the canonical page
  that, for the same-I/O-type case, equals the current `t`). So Site B's
  semantics are preserved. If a downstream model relies on TPD pointing at a
  *different* page that the legacy conditional happened to produce, the test
  suite will surface it.

- **[Risk] Some `OperationForm` instances have neither input nor output (e.g.
  side-effect operations with no parameters).**  
  Mitigation: The helper returns `null` in that case. Site A also leaves TPD
  null today for this shape, so no behavioural change. The React templates
  that dereference TPD only fire for output-bearing / input-bearing operations
  per their existing conditional structure (`{{# if operation.output }}` etc).

- **[Risk] Helper resolves a page that doesn't exist (guard-failure in
  `OperationOutputPageDefinition` rule).**  
  Mitigation: `equivalent` returns undefined in that case; we assign null
  rather than crashing. Same observable behaviour as today. The `ui.evl`
  validator already polices the "OperationForm with output → output page must
  exist" requirement.

- **[Trade-off] Diff surface: 4-5 ETL/EOL files touched.**  
  Acceptable — the fix is intentionally distributed across all transclusion
  sites to make the contract visible everywhere and prevent reintroduction.

- **[Trade-off] Two paths now exist to populate TPD: Site A (canonical rule
  body) and Sites B/C/D/E (explicit helper call).** Both compute the same
  value, but if Site A's branching ever diverges from the helper, drift
  becomes possible. Mitigation: a small comment in `operationForm.etl` at
  Site A noting that the helper in `operationForm.eol` mirrors this logic.
  Long-term cleanup option in D3 fully eliminates the duplication.

## Migration Plan

This is a transformation-only fix; no data migration is needed.

1. Land the test (`Esm2UiSelfReferentialOperationActionTest`). Confirm it
   fails on the current `develop` branch (proves the bug exists).
2. Add the EOL helper (D1).
3. Apply explicit TPD assignment at Sites B, C, D, E (D2).
4. Confirm the new test passes.
5. Run the full `judo-tatami-esm2ui` test suite — no existing test should
   regress.
6. Run `judo-tatami-client-workflow` integration tests for end-to-end
   coverage.
7. Snapshot release; downstream `rackinspect` build verifies the fix.

**Rollback:** Revert the ETL/EOL changes only. The new test (if landed) will
fail again, signalling the bug is back. No model or schema migration needed.

## Open Questions

- Is there a fifth call site for `OperationFormCallAction`-like
  transclusion that the explore phase missed? Quick check: `grep -rn
  "equivalentDiscriminated.*OperationFormCallAction\|equivalentDiscriminated.*OperationFormTable.*CallAction"`
  in `judo-tatami-esm2ui/src/main/epsilon/` returns exactly the sites listed
  above. Confirmed during implementation by re-running the grep.

- Should the helper also be invoked from `navigation.etl` (the
  MenuItemOperation path)? That site already sets TPD explicitly via
  `menuItem.operationForm.equivalent(...)` calls — so no, but worth a
  consistency review during implementation.
