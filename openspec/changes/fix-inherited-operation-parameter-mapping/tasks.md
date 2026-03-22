## 1. Test infrastructure (DONE — model builders + RED tests)

- [x] 1.1 `buildOperationFormPageDataElementModel()` in TestModelBuilders — DIFF-4
- [x] 1.2 `buildOperationFormCallActionTargetDataElementModel()` in TestModelBuilders — DIFF-5
- [x] 1.3 `buildInheritedOperationFullParityModel()` in TestModelBuilders — DIFF-6
- [x] 1.4 `testDiff04_operationFormPageDataElement` — RED phase (`assertDualDiffers`) ✓ detects 2 structural + 12 XMI ID diffs
- [x] 1.5 `testDiff05_operationFormCallActionTargetDataElement` — RED phase (`assertDualDiffers`) ✓ detects 7 structural + 16 XMI ID diffs
- [x] 1.6 `testDiff06_inheritedOperationFullParity` — RED phase (`assertDualDiffers`) ✓ detects 3 structural + 16 XMI ID diffs
- [x] 1.7 All 17 Esm2UiExternalDiffTest tests pass (0 failures, 0 errors)

## 2. Fix CloneOperationType discriminated parameter mapping (Category 1)

Consolidated from `fix-esm2ui-zeta-differences` task 4.1.

- [ ] 2.1 In `Esm2UiZetaTransformation.mapOperationType()`: use `ctx.equivalentDiscriminated()` with `targetClassType.getId()` as discriminator for input/output/fault parameters on cloned operations
- [ ] 2.2 Set `originalOperationType` reference on cloned operations pointing to the parent's OperationType
- [ ] 2.3 Ensure parent's OperationType retains its own (non-discriminated) parameter instances
- [ ] 2.4 **Framework check**: verify `ctx.equivalentDiscriminated(source, targetType, ruleName, discriminator)` API exists in judo-zeta; if not, add it or use workaround

## 3. Fix PageDefinition.dataElement for inherited operation forms (Category 3)

Consolidated from `fix-esm2ui-zeta-differences` task 4.2.

- [ ] 3.1 In `OperationFormInputTransformations`: when the operation is a clone (inherited), `dataElement` on the Input page must be `null` (matching ETL)
- [ ] 3.2 In `OperationFormOutputTransformations`: same fix for Output page `dataElement`
- [ ] 3.3 Root cause: ETL produces null because the clone's lazy `OperationInputParameterType` hasn't fired. Zeta eagerly resolves it via the original (non-discriminated) equivalent.

## 4. Fix OperationFormCallAction.targetDataElement for inherited operations (Category 2)

Consolidated from `fix-esm2ui-zeta-differences` task 4.3.

- [ ] 4.1 Fix `targetDataElement` lookup to find the cloned OperationType (not the original) when the operation is inherited on a different ClassType
- [ ] 4.2 Likely in `OperationFormOutputTransformations` or `AccessTransformations` where the action is created

## 5. Flip tests to GREEN

- [ ] 5.1 Change DIFF-3 from `assertDualDiffers` to `assertDualEquivalent`
- [ ] 5.2 Change DIFF-4 from `assertDualDiffers` to `assertDualEquivalent`
- [ ] 5.3 Change DIFF-5 from `assertDualDiffers` to `assertDualEquivalent`
- [ ] 5.4 Change DIFF-6 from `assertDualDiffers` to `assertDualEquivalent`
- [ ] 5.5 Run full test suite (all 17 Esm2UiExternalDiffTest + all other dual tests)

## 6. Pipeline verification

- [ ] 6.1 Rebuild `judo-tatami-client` with fixes
- [ ] 6.2 Run `FullPipelineComparisonTest` in `judo-tatami-pipeline` — UI stage should report EQUIVALENT with 0 differences
