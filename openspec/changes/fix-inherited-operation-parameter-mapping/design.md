## Context

The Northwind full pipeline comparison shows 15 UI differences, all from inherited operations (e.g., `InternationalOrderInfo` inheriting `changeShipment` from `OrderInfo`). ETL's `operation.eol` `mapParameterTypes()` uses two branches — `equivalent()` for same-class operations and `equivalentDiscriminated()` for inherited operations — to create separate parameter instances per ClassType. Zeta's current implementation doesn't distinguish these cases.

Three prior changes deferred this work:
- `fix-esm2ui-zeta-differences` tasks 4.1–4.3
- `fix-esm2ui-zeta-ui-differences` task 4 (cancelled — was masked by stretch diffs)

The dual tests DIFF-3, DIFF-4, DIFF-5, DIFF-6 reproduce all three categories of differences.

## Goals / Non-Goals

**Goals:**
- Achieve UI stage EQUIVALENT (0 diffs) in Northwind `FullPipelineComparisonTest`
- Fix all 15 differences across 3 categories: parameter placement, dataElement, targetDataElement
- Flip DIFF-3/4/5/6 dual tests from RED to GREEN

**Non-Goals:**
- Fixing XMI ID collisions for `TabularReferenceFieldLink*Action` (separate issue, 5 collisions)
- Changing the Zeta framework's `equivalentDiscriminated` API
- Changing ETL transformation logic

## Decisions

### D1: Use ClassType XMI ID as discriminator for cloned operation parameters

**Decision:** In `Esm2UiZetaTransformation.mapOperationType()`, compute the discriminator as the expected ClassType XMI ID: `actorType.getName() + "/(esm/" + IdExtensions.getId(targetSource) + ")/ClassType"`. Pass the ESM source `TransferObjectType` into `mapOperationType()` alongside the UI `ClassType`.

**Rationale:** The discriminator must match what ETL uses (`effectiveTarget.getId()` = the ClassType's XMI ID). At post-processing time, the ClassType's XMI ID may not be assigned yet (pending), so we compute the expected value from the ESM source element. Prior attempt to use `IdExtensions.getId(targetClassType)` produced wrong discriminators.

**Risk:** If the ClassType XMI ID format changes, the discriminator will be wrong. Mitigated by the dual tests.

### D2: Fix dataElement by detecting inherited operations in form transformations

**Decision:** In `OperationFormInputTransformations.mapOperationType()` and `OperationFormOutputTransformations.mapOperationType()`, when the operation's declaring class differs from the target ClassType, return the cloned OperationType from `ownerClass.getOperations()` instead of the original from `ctx.equivalent()`.

**Rationale:** ETL's `mapOperationType()` returns the clone for inherited operations (line 72–82 of `operation.eol`). The clone's `input`/`output` may be null (not yet populated by `mapParameterTypes`), which is why ETL produces `dataElement=null` for inherited operation form pages. Zeta was returning the original (eagerly populated) OperationType, producing non-null dataElement.

**Prior attempt (CANCELLED):** Adding `mapParameterTypes` to ETL form rules was tried and failed — `mapParameterTypes` is NOT idempotent (creates 50+ value mismatches).

### D3: Fix targetDataElement by searching cloned operations in RelationFeatureView

**Decision:** In `RelationFeatureViewTransformations.createOperationFormCallAction()`, the `mapOperationType()` helper already searches `classType.getOperations()` by name. The fix is ensuring the cloned operation is added to the ClassType **before** the RelationFeatureView rule executes.

**Rationale:** Currently, clones are created in `addMissedInheritedElements()` which runs in post-processing. The RelationFeatureView rule fires during main transformation. The clone doesn't exist yet when `createOperationFormCallAction` runs.

**Approach:** Move cloned operation creation into the main transformation or add a post-processing pass that fixes `targetDataElement` references after `addMissedInheritedElements`.

### D4: Avoid framework-level changes to equivalentDiscriminated

**Decision:** Use `ctx.createTarget()` for cloned operations (not `ctx.equivalentDiscriminated()`). Manually set the XMI ID to match ETL's format. This avoids the `CLONE_CURRENT_STATE` side effects that caused dangling `OperationParameterType` references in prior attempts.

**Rationale:** Prior attempt to use `ctx.equivalentDiscriminated()` for `CloneOperationType` caused dangling references — the framework's clone-from-base semantics created extra OperationParameterType instances in non-inherited scenarios. Manual `createTarget + setId` is safer.

## Risks / Trade-offs

- **[Risk] Post-processing ordering:** `addMissedInheritedElements` creates clones after main rules fire. If `targetDataElement` is set during main transformation, the clone won't exist yet. Mitigation: add a post-processing pass to fix null `targetDataElement` references.
- **[Risk] XMI ID format coupling:** Discriminator computation relies on knowing the ClassType ID pattern. If the pattern changes, tests catch it.
- **[Trade-off] Manual ID vs framework equivalent:** Using `createTarget + setId` instead of `equivalentDiscriminated` is more verbose but avoids CLONE_CURRENT_STATE side effects. Acceptable since cloned operations are only created in one place.
