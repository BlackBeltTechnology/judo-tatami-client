## 1. Failing test (TDD — prove the bug exists)

- [x] 1.1 Finish the in-progress test class
  `judo-tatami-esm2ui/src/test/java/hu/blackbelt/judo/tatami/esm2ui/Esm2UiSelfReferentialOperationActionTest.java`
  using the minimal repro model from `design.md` D5: `Entity_A` with a
  self-relation `previous (0..1) → Entity_A`, plus two `OperationForm`s on
  `Entity_A.view` (`doX` with cross-type `output: Entity_B`, `doY` with
  cross-type unmapped `input: InputDTO`), neither carrying
  `postCallAccessNavigation`. All ESM EVL validation prerequisites must be
  satisfied (entity attribute/relation/operation bindings, target views/forms/tables
  for I/O transfer-object types).
- [x] 1.2 Add the four scenario assertions from the spec:
  (a) cross-type output action on top-level `AccessViewPage` — TPD non-null
      (control / regression guard);
  (b) cross-type output action on the `RelationFeatureView` for
      `Entity_A.previous` — TPD non-null;
  (c) cross-type input action on the `RelationFeatureView` for
      `Entity_A.previous` — TPD non-null;
  (d) optional control: same-I/O-type case in the same model (e.g. an extra
      operation whose output is `Entity_A`) — TPD non-null on every copy.
- [x] 1.3 Run `mvn test -pl judo-tatami-esm2ui
  -Dtest=Esm2UiSelfReferentialOperationActionTest` on the **unmodified
  develop branch**. Verify scenarios (b) and (c) FAIL with
  `targetPageDefinition == null`, while scenario (a) PASSES. Capture the
  failure messages in the commit description as evidence the bug was real.

## 2. EOL helper (single-source the TPD lookup — design D1)

- [x] 2.1 In
  `judo-tatami-esm2ui/src/main/epsilon/operations/esm/ui/operationForm.eol`,
  add a `@cached` operation
  `ESM!esm::ui::OperationForm.getTargetPageDefinition() : UI!ui::PageDefinition`
  that mirrors the Site A canonical-rule branching exactly:
  selector-input + MenuItem →
  `OperationFormMappedInputSelectorCallOperationPageDefinitionForMenuOperations`;
  selector-input otherwise →
  `OperationFormMappedInputSelectorCallOperationPageDefinition`;
  form-input → `OperationUnmappedInputPageDefinition`;
  output only → `OperationOutputPageDefinition`;
  neither → returns null.
- [x] 2.2 Add a brief comment in `operationForm.etl` at the canonical
  `OperationFormCallAction` rule (Site A) pointing readers at the new helper
  in `operationForm.eol` and the four transclusion sites that also use it,
  per design D3's drift-mitigation note.

## 3. Apply explicit TPD assignment at transclusion sites (design D2)

- [x] 3.1 `judo-tatami-esm2ui/src/main/epsilon/transformations/ui/modules/structure/relationFeatureView.etl`:
  inside the `for (operationForm in targetView.getAllOperationForms())` loop
  (around line 33), after the existing `actionDefinition` / `ownerDataElement`
  / `targetDataElement` assignments on `operationCallAction`, add
  `operationCallAction.targetPageDefinition = operationForm.getTargetPageDefinition();`.
- [x] 3.2 `judo-tatami-esm2ui/src/main/epsilon/transformations/ui/modules/accesspoint/accessView.etl`:
  apply the identical pattern around line 31 (inside the
  `for (operationForm in targetView.getAllOperationForms())` loop).
- [x] 3.3 `judo-tatami-esm2ui/src/main/epsilon/transformations/ui/modules/ui/operationFormOutput.etl`
  (around line 46–54): replace the existing conditional
  `if (op?.input?.target == operationForm?.input?.target) { operationCallAction.targetPageDefinition = t; }`
  with an unconditional
  `operationCallAction.targetPageDefinition = operationForm.getTargetPageDefinition();`.
  Confirm the helper resolves to the same canonical
  `OperationOutputPageDefinition` (which equals the current `t` when the
  I/O matches), preserving today's same-I/O-type semantics.
- [x] 3.4 `judo-tatami-esm2ui/src/main/epsilon/operations/esm/ui/tabularReferenceField.eol`:
  inside the `if (not self.isButton() and relation.upper == -1 and
  relation.target.isViewDefined())` block, add
  `operationCallAction.targetPageDefinition = operationForm.getTargetPageDefinition();`
  to the three branches that build discriminator copies:
  `OperationFormTableRowCallAction` (line ~287),
  `OperationFormTableBulkCallAction` (line ~303), and
  `OperationFormTableTableCallAction` (line ~312).

## 4. Verify the previously-failing test now passes

- [x] 4.1 Re-run `mvn test -pl judo-tatami-esm2ui
  -Dtest=Esm2UiSelfReferentialOperationActionTest`. All four scenarios
  (1.2 a–d) MUST pass.
- [x] 4.2 Inspect the test's saved UI model at
  `judo-tatami-esm2ui/target/test-classes/Esm2UiSelfReferentialOperationActionTest.testCrossTypeOperationFormActionTargetPageDefinitionInSelfReferentialView-ui.model`
  and confirm every `OperationFormCallAction` entry referencing `doX` or
  `doY` carries a `targetPageDefinition` attribute (per the bug report's
  "Verifying in any model" grep recipe).

## 5. Regression coverage

- [x] 5.1 Run the full `judo-tatami-esm2ui` test module:
  `mvn test -pl judo-tatami-esm2ui`. All existing tests MUST pass
  unchanged — especially:
  - `Esm2UiOperationsTest.testCalculatePageActions` (action counts on
    AccessView / Form / Table pages),
  - `Esm2UiPageDefinitionTest.testCreateParameterPages` /
    `testMappedOperationPage` (page wiring for ops with input / output),
  - `Northwind2UiApplicationTest`,
  - `SimpleOrder2UiApplicationTest`.
- [x] 5.2 Run the workflow integration tests:
  `mvn test -pl judo-tatami-client-workflow`. Verify no regression.
- [x] 5.3 Run the Maven plugin integration suite:
  `mvn install -pl judo-tatami-client-workflow-maven-plugin-test`. Verify
  end-to-end transformation still produces valid UI models for the existing
  fixtures.

## 6. Cross-grep sanity check (close design Open Question 1)

- [x] 6.1 Run
  `grep -rn "equivalentDiscriminated.*OperationFormCallAction\\|equivalentDiscriminated.*OperationFormTable.*CallAction" judo-tatami-esm2ui/src/main/epsilon/`
  and confirm the only call sites that build these discriminator copies
  are the ones updated in tasks 3.1–3.4. If a new site is discovered,
  update that file too and revisit design D2.
  - **Discovered two additional sites** beyond the design's original list:
    `accessTable.etl` (Site D-table) and `relationFeatureTable.etl`
    (Site C-table). Both build `OperationFormTableRowCallAction`,
    `OperationFormTableBulkCallAction`, and `OperationFormTableTableCallAction`
    discriminator copies. Applied the same explicit TPD assignment
    pattern via the shared `getTargetPageDefinition()` helper at both sites.

## 7. Documentation

- [x] 7.1 Update `openspec/specs/pages-actions/spec.md` only via the
  change archive step (`/opsx:archive` runs the spec merge). Do NOT
  hand-edit the canonical spec; the delta in
  `openspec/changes/fix-self-referential-operation-form-call-action-target-page/specs/pages-actions/spec.md`
  is the source of truth until archive.
- [x] 7.2 If the project's architecture documentation (per AGENTS.md
  guideline 5) mentions the `OperationFormCallAction` wiring, update it
  to reference the new `getTargetPageDefinition()` helper as the single
  source of truth.
