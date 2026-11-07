## Why

The Northwind full pipeline comparison test shows 15 UI model differences between ETL and Zeta, all related to operation parameter mapping on inherited operations. These are the **last remaining UI stage parity failures** — all other stages (PSM, ASM, Measure, Expression, Keycloak, Script, RDBMS, Liquibase, Script2Operation) report EQUIVALENT.

This change consolidates deferred work from two prior specs:
- `fix-esm2ui-zeta-differences` tasks 4.1–4.3 (DEFERRED → moved here)
- `fix-esm2ui-zeta-ui-differences` task 4 (CANCELLED as stretch noise → actual problem now isolated)

There are also 5 XMI ID collisions in the Zeta pipeline (`TabularReferenceFieldLink*Action` IDs) — those are a separate pre-existing issue and NOT in scope here.

## What Changes

Fix the Zeta esm2ui transformation to match ETL's `mapParameterTypes()` behavior for inherited (cloned) operations.

### Root Cause Analysis

ETL's `mapParameterTypes()` in `operation.eol` has two branches:

1. **Same class** (operation defined on this entity): uses `equivalent("OperationInputParameterType")` etc.
2. **Inherited class** (operation cloned from parent): uses `equivalentDiscriminated("OperationInputParameterType", targetClassType.getId())` to create separate parameter instances per ClassType.

Zeta's implementation has several gaps:
- `mapOperationParameterTypes()` always uses non-discriminated `ctx.equivalent()` — parameters end up on the wrong ClassType
- `CloneOperationType` rule doesn't produce discriminated parameter instances
- `originalOperationType` reference not set on cloned operations
- `targetDataElement` on `OperationFormCallAction` lookup fails for inherited operations
- `dataElement` on operation form `PageDefinition` is inverted (ETL=null on non-owner, Zeta=non-null)

**Framework concern (from prior spec):** Task 4.1 of `fix-esm2ui-zeta-differences` noted this "requires framework-level equivalentDiscriminated with explicit ID". This may require changes to the Zeta framework's `TransformationContext` API, or a workaround using existing discriminator patterns.

## The 15 Differences (Northwind Model)

### Category 1: Operation parameters on wrong ClassType (8 diffs)

On `ClassType:services::OrderInfo.operations[OperationType:changeShipment]`:
- ETL: `input=OperationParameterType`, `output=OperationParameterType`, `faults=[fault]`
- Zeta: `input=null`, `output=null`, `faults=[]`

On `ClassType:services::InternationalOrderInfo.operations[OperationType:changeShipment]`:
- ETL: `input=null`, `output=null`, `faults=[]`, `originalOperationType=null`
- Zeta: `input=OperationParameterType`, `output=OperationParameterType`, `faults=[fault]`, `originalOperationType=OperationType:changeShipment`

### Category 2: OperationFormCallAction.targetDataElement null (2 diffs)

On `AuthInternalUser.pages[RelationViewPage].actions`:
- `changeShipment::OperationFormCallAction.targetDataElement`: ETL=`OperationType:changeShipment`, Zeta=`null`
- `ship::OperationFormCallAction.targetDataElement`: ETL=`OperationType:ship`, Zeta=`null`

### Category 3: PageDefinition.dataElement for operation forms (4 diffs + 1 originalOperationType)

On `InternalUser` application:
- `changeShipment::Input::Form.dataElement`: ETL=`null`, Zeta=`OperationParameterType:input`
- `changeShipment::Output::View.dataElement`: ETL=`null`, Zeta=`OperationParameterType:output`

On `AuthInternalUser` application:
- `changeShipment::Input::Form.dataElement`: ETL=`null`, Zeta=`OperationParameterType:input`
- `changeShipment::Output::View.dataElement`: ETL=`null`, Zeta=`OperationParameterType:output`

## Capabilities

### Modified Capabilities

- `zeta-etl-parity`: Fix inherited operation parameter mapping in esm2ui Zeta transformation to achieve UI stage EQUIVALENT status

## Impact

- **Code**: `Esm2UiZetaTransformation.java` (mapOperationType), `OperationTransformations.java`, `OperationFormInputTransformations.java`, `OperationFormOutputTransformations.java` in `judo-tatami-esm2ui/zeta/`
- **Tests**: DIFF-3/4/5/6 dual tests flip from RED (`assertDualDiffers`) to GREEN (`assertDualEquivalent`)
- **Dependencies**: `judo-tatami-pipeline` fix for `ZetaTransformationAdapter` parameter mismatch already applied (`"CRUD"/2` → `"default"/12`)
- **Framework**: May require `judo-zeta` changes for `equivalentDiscriminated` with explicit discriminator ID

## Prior Work

| Spec | What it fixed | What it deferred |
|------|---------------|------------------|
| `fix-esm2ui-zeta-differences` | Label fallback, stretch mapping, partial fault loop | 4.1 CloneOperationType discriminator, 4.2 dataElement, 4.3 targetDataElement |
| `fix-esm2ui-zeta-ui-differences` | Stretch default, table icon, @Greedy removal | Task 4 cancelled (thought to be stretch noise) |
| **This spec** | — | Consolidates all deferred items + new test coverage |
