# Test Cases: Inherited Operation Parameter Mapping

All tests extend `AbstractDualTest` and belong in `Esm2UiExternalDiffTest.java` (or a new dedicated test class). Each test builds a minimal ESM model, runs both ETL and Zeta, and asserts equivalence.

## Test Case DIFF-3 (existing — flip to GREEN)

**File**: `Esm2UiExternalDiffTest.java`
**Method**: `testDiff03_inheritedOperationFaultPlacement`
**Status**: Currently RED (`assertDualDiffers`) → should become GREEN (`assertDualEquivalent`)

**Model**: `TestModelBuilders.buildInheritedOperationFaultModel()` (already exists)

**What it covers**:
- Parent `OrderInfo` defines `changeShipment` with input + fault parameters
- Child `InternationalOrderInfo` inherits via `Generalization`
- Both accessible via actor accesses

**Expected behavior after fix**:
- Parent's `ClassType.operations[changeShipment]` has `input`, `output`, `faults` populated
- Child's cloned `OperationType` has discriminated copies of parameters
- `originalOperationType` set correctly on cloned operation

---

## Test Case DIFF-4: Operation form page dataElement for inherited operations

**File**: `Esm2UiExternalDiffTest.java`
**Method**: `testDiff04_operationFormPageDataElement`
**Model builder**: `TestModelBuilders.buildOperationFormPageDataElementModel()`

### Model Structure

```
StringType string

TransferObjectType ShipmentInput
  - address: String (transient)
  - View, Form, Table

EntityType OrderInfo (mapped to self)
  - name: String (stored, bound)
  - operation changeShipment(input: ShipmentInput) → instance operation
  - View with OperationForm "changeShipment"
  - Form, Table

EntityType InternationalOrderInfo extends OrderInfo (mapped to self)
  - country: String (stored, bound)
  - View with OperationForm "changeShipment" (inherited)
  - Form, Table

ActorType with 2 accesses: orders → OrderInfo, intlOrders → InternationalOrderInfo
```

### Assertions

After dual transformation, assert ETL ≡ Zeta:

1. On `Application.pages` where `PageDefinition` name matches `*::changeShipment::Input::Form`:
   - For the **owner** entity's page: `dataElement` = `OperationParameterType:input`
   - For the **inheriting** entity's page: `dataElement` = `null` (the page belongs to the cloned operation which has no parameters of its own)

2. On `Application.pages` where `PageDefinition` name matches `*::changeShipment::Output::View`:
   - Same pattern: owner has `dataElement`, inheritor has `null`

### Key difference from DIFF-3

DIFF-3 focuses on `OperationType.faults`. This test focuses on `PageDefinition.dataElement` which is set by `OperationFormInputTransformations` and `OperationFormOutputTransformations`.

---

## Test Case DIFF-5: OperationFormCallAction targetDataElement for inherited operations

**File**: `Esm2UiExternalDiffTest.java`
**Method**: `testDiff05_operationFormCallActionTargetDataElement`
**Model builder**: `TestModelBuilders.buildOperationFormCallActionTargetDataElementModel()`

### Model Structure

```
StringType string

TransferObjectType ShipmentInput
  - address: String (transient)
  - View, Form, Table

TransferObjectType ShipResult
  - status: String (transient)
  - View, Form, Table

EntityType OrderInfo (mapped to self)
  - name: String (stored, bound)
  - operation changeShipment(input: ShipmentInput) → instance
  - operation ship() → instance (no input/output, to test a second operation)
  - View with OperationForms for both operations
  - Form, Table

EntityType InternationalOrderInfo extends OrderInfo (mapped to self)
  - country: String (stored, bound)
  - View with OperationForms for both inherited operations
  - Form, Table

ActorType with access to InternationalOrderInfo only (via RelationViewPage)
```

### Assertions

After dual transformation, assert ETL ≡ Zeta:

1. On `RelationViewPage.actions` for `InternationalOrderInfo`:
   - `changeShipment::OperationFormCallAction.targetDataElement` = `OperationType:changeShipment` (not null)
   - `ship::OperationFormCallAction.targetDataElement` = `OperationType:ship` (not null)

### Key insight

The `targetDataElement` is set in ETL by `operationForm.eol` → `mapOperationType()` which returns the `OperationType`. In Zeta, the equivalent lookup for inherited operations fails to find the cloned `OperationType`, returning null.

---

## Test Case DIFF-6: Complete inherited operation parity (integration)

**File**: `Esm2UiExternalDiffTest.java`
**Method**: `testDiff06_inheritedOperationFullParity`
**Model builder**: `TestModelBuilders.buildInheritedOperationFullParityModel()`

### Model Structure

Combines all three categories into one model (mirrors the Northwind pattern exactly):

```
StringType string

TransferObjectType ShipmentInput (address: String, View/Form/Table)
TransferObjectType ShipmentFault (message: String, View/Form/Table)

EntityType OrderInfo (mapped to self)
  - name: String (stored, bound)
  - operation changeShipment(input: ShipmentInput, fault: ShipmentFault) → instance
  - View with OperationForm, Form, Table

EntityType InternationalOrderInfo extends OrderInfo (mapped to self)
  - country: String (stored, bound)
  - operation ship() → instance (own operation, no params)
  - View with OperationForms for changeShipment + ship
  - Form, Table

ActorType with TWO accesses: orders→OrderInfo, intlOrders→InternationalOrderInfo
```

### Assertions

Full dual comparison must be EQUIVALENT. This single test covers all 15 Northwind differences:
- Parent OperationType has input/output/faults (category 1)
- Child's cloned OperationType has discriminated copies (category 1)
- Child's OperationFormCallAction has non-null targetDataElement (category 2)
- Operation form pages have correct dataElement (category 3)

---

## Summary

| Test | Category | Structural Diffs | Model Builder | Status |
|------|----------|-----------------|---------------|--------|
| DIFF-3 | Faults + dataElement | 1 remaining | `buildInheritedOperationFaultModel` | RED (dataElement on declaring class) |
| DIFF-4 | PageDefinition.dataElement | 1 remaining | `buildOperationFormPageDataElementModel` | RED (dataElement on declaring class) |
| DIFF-5 | Action.targetDataElement + params | 5 remaining | `buildOperationFormCallActionTargetDataElementModel` | RED (targetDataElement FIXED, dataElement+params remain) |
| DIFF-6 | All categories combined | TBD | `buildInheritedOperationFullParityModel` | RED |

## Investigation Findings

### CLONE_CURRENT_STATE + OriginalTracker Limitation

The Zeta framework's `TransformationContext.equivalentDiscriminated()` uses `OriginalTracker` which keys on `(sourceIdentity, ruleName)` — NOT the discriminator. When `CLONE_CURRENT_STATE` is active:
- **First call** for a given `(source, ruleName)` pair returns the ORIGINAL object (not a clone)
- **Subsequent calls** return clones of the current state
- Changing the discriminator format causes the first-call to modify the ORIGINAL's XMI ID, breaking references held by non-inherited operations

**Impact**: Cannot change discriminator format from raw ClassType ID to expected XMI ID pattern without framework-level changes to `OriginalTracker`.

### dataElement on Declaring Class — Root Cause

ETL produces `dataElement=null` on the declaring class's Input/Output::Form page because:
1. ETL's `OperationUnmappedInputPageDefinition` calls `op.mapOperationType(targetClass, s)` which returns a **clone** (not the original)
2. The clone's `input`/`output` are null because `mapParameterTypes` hasn't been called in this context
3. So `t.dataElement = uiOp.input` assigns null

In Zeta:
1. The `@Greedy` `operationType()` rule eagerly calls `mapOperationParameterTypes()`
2. `mapOperationType` returns the original OperationType (not a clone)
3. The original's `input`/`output` are already populated → non-null dataElement

**Failed approaches**:
- `isDeclaringClassWithInheritedOperation` heuristic: too broad, incorrectly nulls operations on classes with unrelated subclasses
- Post-processing `fixDisplacedDataElements`: params aren't displaced because Zeta creates separate discriminated instances
- ETL `mapParameterTypes` eagerness: `mapParameterTypes` is NOT idempotent, causes 50+ value mismatches

**Requires**: Matching ETL's lazy clone-from-base semantics in the form rules, which depends on `CLONE_CURRENT_STATE` first-call ordering — a framework-level concern.
