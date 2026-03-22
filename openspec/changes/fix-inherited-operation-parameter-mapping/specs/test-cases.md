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

| Test | Category | Diffs Covered | Model Builder | Status |
|------|----------|---------------|---------------|--------|
| DIFF-3 | Faults on cloned OperationType | 8 | `buildInheritedOperationFaultModel` (existing) | Flip RED→GREEN |
| DIFF-4 | PageDefinition.dataElement | 4 | `buildOperationFormPageDataElementModel` (new) | New RED test |
| DIFF-5 | Action.targetDataElement | 2 | `buildOperationFormCallActionTargetDataElementModel` (new) | New RED test |
| DIFF-6 | All categories combined | 15 | `buildInheritedOperationFullParityModel` (new) | New RED test |
