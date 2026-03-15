## Context

After the `parallel(false)` fix exposed 7 pre-existing test failures, analysis identified 5 distinct Zeta/ETL divergence bugs. Each has a known root cause traceable to a specific transformation class. The TDD approach is: synthetic model → dual test (RED) → minimal fix (GREEN).

## Goals / Non-Goals

**Goals:**
- Add reproducible dual tests (`Esm2UiExternalDiffTest`) with synthetic ESM models for each bug
- Fix the Zeta divergence for each bug so the dual test goes GREEN
- All 7 previously-failing tests in `Esm2UiDataTest`, `Esm2UiPageTitleTest`, `Esm2UiTableTest`, `Esm2UiOperationsTest`, `Esm2UiVisualElementTest` must pass

**Non-Goals:**
- Refactoring beyond the minimal fix per bug
- Changing ETL behaviour

## Decisions

### BUG-A: Icon rule creates `IconImageImpl` instead of `Icon`

**Root cause:** `IconTransformations.java` has `@TransformationContext(target = IconImage.class)` and rule name `ICON`. Somewhere a caller does `ctx.equivalent(source, ICON)` and casts the result to `Icon` (the UI type), but gets `IconImage` (which is a different interface). The ETL `icon.etl` rule `IconVisualElement` creates `UI!ui::IconImage` and also calls `s.equivalent("IconIcon")` to create a separate `UI!ui::Icon` and assigns it to `t.icon`. Zeta has no separate `IconIcon` rule.

**Fix:** Add `@TransformRule(name = ICON_ICON)` in `IconTransformations.java` that creates a `UI!ui::Icon` (not `IconImage`) with the `iconName`. The `IconVisualElement` rule should then call `ctx.equivalent(source, ICON_ICON)` and set it to `target.setIcon(...)`. A new constant `ICON_ICON = "IconIcon"` must be added to `Esm2UiConstraintNames`.

**Synthetic model:** Entity with View containing one `Icon` visual element with a non-empty `iconName`.

---

### BUG-B: `additionalMaskAttributes` not populated

**Root cause:** Zeta's `TabularTransformations.java` lines 110–128 and `TabularReferenceFieldTableTransformations.java` lines 299–305 do implement the mapping, but the logic calls `UiVisualElementExtensions.mapAttributeType()`. The ETL code does: `dataFeature.getMember().mapAttributeType(...)`. The Zeta code calls `getRoot(source)` to find the `TransferObjectType`, then resolves `ClassType`. If `getRoot()` returns null (e.g., when `source` is inside a `TabularReferenceField` that is a child of a form/view rather than the root), `tot` is null and the attribute is silently skipped. Need to trace the actual failure path more carefully in the test.

**Fix:** Ensure `getRoot(source)` correctly resolves from a `Table` inside a `TabularReferenceField` or directly from the `TransferObjectType` attached to the table element. Verify the `mapAttributeType` helper is called with the right `classType`.

**Synthetic model:** Entity with table having `additionalMaskFeatures` set to one attribute. Minimal actor exposing the entity.

---

### BUG-C: T2 `ClassType` emitted when it should be filtered

**Root cause:** `ClassTransformations.java:144–149` unconditionally adds every `TransferObjectType` to `application.getDataElements()` (matching ETL's unconditional rule). The comment on line 82–84 even acknowledges: _"which may create 2 extra ClassTypes for orphan types not in ETL"_. But the test expects T2 (an unmapped type with no actor exposure path) to NOT appear.

The ETL creates ClassTypes for all TransferObjectTypes too, BUT ETL's equivalent lookup is actor-scoped — the `actorType.equivalent("Application")` is actor-scoped, so orphan T2 that isn't reachable from the actor doesn't get emitted into that actor's Application. Zeta likely creates it and adds it unconditionally regardless of reachability.

**Fix:** Add a reachability guard to `ClassTransformations`: only add to `application.dataElements` if the class is reachable from the actor (i.e., `EsmClassExtensions.isGenerated(source, actorType)` returns true). This matches ETL's implicit scoping via actor-bound equivalents.

**Synthetic model:** Actor exposing T1→E1, T3 extends T2→E2, T3 extends T1. Only T1 and T3 are exposed (accessible); T2 is an intermediate type not directly reachable.

---

### BUG-D: Annotations not propagated to `PageContainer`

**Root cause:** ETL's `transferObjectTable.etl` explicitly calls `t.annotations.addAll(s.getAnnotations())` for both the `TransferObjectTablePageContainer` rule (line 14) and the table child (line 45). Zeta's `TransferObjectTableTransformations.java` has no annotation propagation at all (confirmed by grep returning zero hits on `annotation` in that file). The same is likely true for `TransferObjectFormTransformations` and `TransferObjectViewTransformations`.

**Fix:** In `TransferObjectTableTransformations`, `TransferObjectFormTransformations`, and `TransferObjectViewTransformations`, add the same annotation loop: iterate `source.getAppliedAnnotations()`, resolve via `ctx.equivalent(annotation, ANNOTATION)`, and add to `target.getAnnotations()`.

**Synthetic model:** Entity with table annotated with `@hello`, form annotated with `@hello`, view annotated with `@hello`. Assert all containers carry the `hello` annotation.

---

### BUG-E: `BulkCallAction.actionDefinition` null → UI validation failure

**Root cause:** In `AccessTableTransformations.java:217–227` (the Zeta implementation of `accessTable.etl`), when `tableOperation.isIsBulk()` is true, Zeta calls `ctx.equivalentDiscriminated(operationForm, Action.class, "OperationFormTableBulkCallAction", id)` and adds it to actions, but does NOT set `actionDefinition`. The ETL at `accessTable.etl` does:
```
operationCallAction.actionDefinition = operationForm.equivalentDiscriminated("OperationFormTableBulkCallActionDefinition", discriminatorId);
operationCallAction.actionDefinition.targetType = s.target.equivalent("ClassType");
```
Zeta omits both of these lines.

**Fix:** In `AccessTableTransformations.java`, after getting the `operationCallAction` for bulk operations, add:
1. `actionDef = getActionDefinitionForBulk(operationForm, discriminatorId, ctx)` (similar to the existing `getActionDefinitionForTableNonBulk`)
2. `operationCallAction.setActionDefinition(actionDef)`
3. If actionDef is a `BulkCallOperationActionDefinition`, set `actionDef.setTargetType(targetClassType)`

**Synthetic model:** Actor exposing an entity with a table view that has a `tableOperation` with `isBulk=true` and an `OperationForm`.

---

## Risks / Trade-offs

- **BUG-B (`additionalMaskAttributes`)**: The root cause needs verification during implementation — the code path exists but silently swallows exceptions. Must add debug logging before assuming the path is the issue.
- **BUG-C (T2 filtering)**: Adding a reachability guard to ClassType may inadvertently filter ClassTypes that should be created for abstract/intermediate types used as dataElement types. Must verify against existing passing tests.
- **BUG-E (BulkCallAction)**: The `OperationFormTableBulkCallActionDefinition` is discriminated — the discriminator ID must match exactly between the `equivalentDiscriminated` call in `OperationFormTableBulkOperationCallTransformations` and the lookup in `AccessTableTransformations`. The discriminator scheme must be verified.
