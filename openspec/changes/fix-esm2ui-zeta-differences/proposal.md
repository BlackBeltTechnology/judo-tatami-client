## Why

The full pipeline comparison test (`FullPipelineComparisonTest`) shows 50 UI differences between ETL and Zeta outputs for the Northwind model. All other stages (PSM, ASM, Measure, Expression, Keycloak, Script, RDBMS, Liquibase) are EQUIVALENT. These 50 differences fall into 4 distinct root causes in the Esm2UI Zeta transformation.

## What Changes

### Fix 1: NavigationItem label fallback (~2 diffs)

**File:** `MenuItemAccessTransformations.java` (line 164, 213-215)

**Root cause:** Local `getUiLabel(MenuItemAccess)` falls back to `access.getAccess().getName()` (the Access relation name). ETL's `s.getUiLabel()` (defined on `VisualElement` in `navigation.eol`) falls back to `self.getName()` (the MenuItemAccess's own name) with camelCase-to-spaces conversion via regex.

**Fix:** Replace local `getUiLabel(source)` call with `EsmVisualElementExtensions.getUiLabel(source)` (shared method at line 72 of `EsmVisualElementExtensions.java`). Delete the local `getUiLabel` method.

### Fix 2: Button stretch mapping (~42 diffs) — BIGGEST IMPACT

**File:** `ActionButtonTransformations.java` (line 163)

**Root cause:** Zeta calls only `setConditionalProperties(target, source, ctx)` which maps enabledBy/hiddenBy/requiredBy/minValueBy/maxValueBy. ETL's `actionButton.etl` line 48 calls `t.setVisualProperties(s)` which additionally maps the `stretch` property (lines 28-36 of `visualElement.eol`). Result: all buttons default to `NONE` instead of `BOTH`.

**Fix:** Add stretch mapping after line 153 (where `fit` is already mapped), using the same enum conversion pattern from `UiVisualElementExtensions.setVisualProperties()` lines 97-105. The other properties in `setVisualProperties()` (name, label, subTheme, onBlur, col, row, fit, isInCard) are already set individually — only `stretch` is missing.

### Fix 3: Operation fault placement (~4 diffs) — LEAST UNDERSTOOD → NOW UNDERSTOOD

**File:** `Esm2UiZetaTransformation.java` method `mapOperationType()` (lines 1443-1561)

**Root cause:** When `InternationalOrderInfo` inherits `changeShipment` from `OrderInfo`, ETL's `mapParameterTypes()` in `operation.eol` (lines 26-44) has TWO code paths:
- Same class (`targetClassType == originalClassType`): uses `f.equivalent("OperationFaultParameterType")`
- Different class (inherited): uses `f.equivalentDiscriminated("OperationFaultParameterType", targetClassType.getId())`

Zeta's `mapOperationType()` correctly handles input (line 1542-1554) and output (line 1522-1539) via `equivalentDiscriminated()`, but **faults are never set** for cloned operations. The base `OperationTransformations.operationType()` (line 200-213) only handles the non-inherited case.

**Fix:** After line 1554 in `mapOperationType()`, add fault mapping loop using `ctx.equivalentDiscriminated(fault, OperationParameterType.class, OPERATION_FAULT_PARAMETER_TYPE, discriminator)`, mirroring the input/output pattern already in that method.

### Fix 4: Page dataElement reference (~2 diffs)

**File:** `OperationFormInputTransformations.java` / `OperationFormOutputTransformations.java`

**Root cause:** DIFF-3 test revealed this is the **same scenario** as Fix 3 — it occurs on operation forms of inherited operations. The test shows: `PageDefinition:OrderInfo::OrderInfoView::changeShipment::Input::Form.dataElement: null vs OperationParameterType:input`. ETL produces `dataElement=null` for the Input page, Zeta produces `dataElement=input`. This is caused by the OperationFormCallButton discriminator mismatch for inherited operations — when the operation is cloned for the child class, the button/action definitions get different discriminators, leading to different dataElement resolution.

**Status:** Likely resolves alongside Fix 3 since both stem from incorrect handling of inherited operations in `mapOperationType()`. Will verify after Fix 3 is applied.

## Impact

- Affected specs: `zeta-etl-parity`
- Affected code:
  - `judo-tatami-esm2ui/src/main/java/.../zeta/transformations/accesspoint/MenuItemAccessTransformations.java`
  - `judo-tatami-esm2ui/src/main/java/.../zeta/transformations/ui/ActionButtonTransformations.java`
  - `judo-tatami-esm2ui/src/main/java/.../zeta/Esm2UiZetaTransformation.java` (mapOperationType)
  - `judo-tatami-esm2ui/src/main/java/.../zeta/transformations/ui/OperationFormInputTransformations.java`
  - `judo-tatami-esm2ui/src/main/java/.../zeta/transformations/ui/OperationFormOutputTransformations.java`
- Verification: `FullPipelineComparisonTest` should report UI stage as EQUIVALENT with 0 differences
- Local verification: Dual tests (`Esm2UiExternalDiffTest`) should pass with `assertDualEquivalent`

## Implementation Order

1. **Fix 2** (stretch) — highest impact (~42 diffs), simplest fix, lowest risk
2. **Fix 1** (label) — simple swap to shared method
3. **Fix 3** (faults) — now well-understood, add fault loop to mapOperationType
4. **Fix 4** (dataElement) — needs investigation after other fixes reduce noise
