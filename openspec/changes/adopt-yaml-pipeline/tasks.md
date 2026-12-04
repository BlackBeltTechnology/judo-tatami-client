## Tasks for judo-tatami-client

Part of feature: **adopt-yaml-pipeline**

# Module tasks — judo-tatami-client (feature adopt-yaml-pipeline, branch feature/JNG-6460_AdoptYamlPipeline)

Source: openspec/changes/adopt-yaml-pipeline/ (master design D9, spec esm2ui-operation-call-targets) + test-plan.md + diagnosis spike `.orchestra/features/adopt-yaml-pipeline/spike-root-cause.md` (2026-12-04).

## 1. judo-tatami-client (rank 8)

- [ ] 1.1 Test first: copy the ActionGroupTest ESM model from judo-tatami-tests into test resources (TP-31 fixture), write TP-30, TP-31 and TP-32 (section F) and capture TP-32's golden target ids from the current code. Confirm TP-30 fails with exactly the 2 self-targets in both engines, and TP-31/TP-32 pass.
- [ ] 1.2 ETL fix: `judo-tatami-esm2ui-etl/src/main/epsilon/transformations/ui/modules/ui/operationFormOutput.etl:51`. Add `not operationForm.hasInputParameter() and` to the JNG-6004 self-target condition.
- [ ] 1.3 Zeta fix: `judo-tatami-esm2ui/.../zeta/transformations/ui/OperationFormOutputTransformations.java:359`. Add `!EsmOperationFormExtensions.hasInputParameter(operationForm) &&`. Update the rule's rationale comment in `OperationFormOutputTransformations.java` (~348-361).
- [ ] 1.4 Record the shared change in `docs/ETL_ZETA_DIFFERENCES.md` (or as an intended shared ETL+Zeta change) and update the directory `AGENTS.md` rows of the changed files.

## F. Folded test tasks (test-plan.md, automated rows)

- [ ] Add unit test: REG inherited input-form call target ETL+Zeta — in judo-tatami-esm2ui-etl/src/test/java/hu/blackbelt/judo/tatami/esm2ui/dual; copy harness glue from
      runtime/judo-tatami-client/judo-tatami-esm2ui-etl/src/test/java/hu/blackbelt/judo/tatami/esm2ui/dual/AbstractDualTest.java (`runDualOn`); Triple: Northwind ESM (`NorthwindEsmModel.fullDemo()`) / ETL and Zeta esm2ui / both UI models: the changeShipment call copy on the InternationalOrderInfo output page targets the changeShipment `OperationUnmappedInputPageDefinition` for InternalUser and AuthInternalUser; no input-form/selector call action targets its container; engines equal (fails first)
      (test-plan #TP-30)
- [ ] Add unit test: REG parameterless self-target kept — in judo-tatami-esm2ui-etl/src/test/java/hu/blackbelt/judo/tatami/esm2ui/dual; copy harness glue from
      runtime/judo-tatami-client/judo-tatami-esm2ui-etl/src/test/java/hu/blackbelt/judo/tatami/esm2ui/dual/AbstractDualTest.java and a checked-in ActionGroupTest ESM fixture in src/test/resources (runs standalone); Triple: ActionGroupTest ESM / ETL and Zeta esm2ui / the `hateGod` call action on the `chooseTheMessiah` output view still targets that output page
      (test-plan #TP-31)
- [ ] Add unit test: REG blast radius — in judo-tatami-esm2ui-etl/src/test/java/hu/blackbelt/judo/tatami/esm2ui/dual; copy harness glue from
      the Esm2UiTatamiModelsOrderTest model loader (skip when judo-tatami-tests is absent) and AbstractDualTest; Triple: the 9 judo-tatami-tests ESM models / Zeta esm2ui with the fix / every output-page call action keeps its golden target captured before the fix (no count asserted; integrated build only)
      (test-plan #TP-32)

