# Spec: Zeta Visual Property and Inheritance Parity

## Capability: Zeta Transformation — Visual Properties and Inherited Operation Handling

The Zeta transformation MUST produce output identical to ETL for:
1. Visual property mapping on UI components (stretch, label fallback)
2. Inherited operation handling (faults, cloned OperationType, dataElement references)

These requirements close the remaining 50-diff gap in the Northwind `FullPipelineComparisonTest`.

---

## ESM Metamodel References

The test models below use the following ecore elements from `model/esm.ecore`:

| Ecore Class | Package | Key Features |
|-------------|---------|-------------|
| `MenuItemAccess` | `ui` | `access : Access`, inherits `label : EString` and `name : EString` from `VisualElement` / `NamedElement` |
| `ActionButton` | `ui` | `action : Action`, inherits `stretch : Stretch` (default `NONE`) from `Component` |
| `Operation` | `operation` | `faults : Parameter[0..*]` (containment), `input : Parameter`, `output : Parameter` |
| `Generalization` | `structure` | `target : Class` — used by `Class.generalizations[0..*]` for entity inheritance |
| `OperationForm` | `ui` | `operation : EString` — name reference to `Operation` |
| `EntityType` | `structure` | extends `TransferObjectType`, contains `operations`, `view`, `form`, `table` |
| `ActorType` | `accesspoint` | `accesses : Access[0..*]`, `menuItems : MenuItem[0..*]`, `principal : TransferObjectType` |
| `Stretch` | `ui` (enum) | `NONE=0`, `HORIZONTAL=1`, `VERTICAL=2`, `BOTH=3` |

---

## ADDED Requirements

### Requirement: ActionButton Stretch Mapping

When transforming `ActionButton` (ESM) to `Button` (UI), the Zeta transformation MUST map the `Component.stretch` property using the same enum conversion as ETL's `setVisualProperties(s)`.

ETL source: `actionButton.etl` line 48 → `visualElement.eol` lines 28-36.

#### Scenario: ActionButton Stretch=HORIZONTAL Mapped Correctly

**Test Model (DIFF-2):**
```
Model "TestModel"
├── types/String (maxLength=256)
├── EntityType "StretchEntity"
│   ├── attributes: DataMember "name" (STORED, String, binding=self)
│   ├── mapping → self
│   ├── view: TransferObjectView "StretchEntityView"
│   │   ├── DataField "name" (col=10, dataFeature=name)
│   │   └── ActionButton "doAction" (action=VIRTUAL, col=2, stretch=HORIZONTAL)
│   ├── form: TransferObjectForm "StretchEntityForm"
│   │   └── DataField "name" (col=6, dataFeature=name)
│   └── table: TransferObjectTable "StretchEntity"
│       └── DataColumn "name" (visible=true, dataFeature=name)
├── TransferObjectType "TestApplication"
│   └── relation "entities" → StretchEntity (DERIVED, AGGREGATION, upper=-1)
└── ActorType "actor" (principal=TestApplication, realm="sandbox")
    └── Access "entities" → StretchEntity (lower=0, upper=-1, createable=true)
```

- **WHEN** Zeta transforms the `ActionButton "doAction"` with `stretch=HORIZONTAL`
- **THEN** the generated `Button.stretch` SHALL be `HORIZONTAL`
- **AND** it SHALL NOT default to `NONE` or `BOTH`

#### Scenario: ActionButton Stretch Enum Conversion

- **WHEN** `Component.stretch` is `NONE` → `Button.stretch` SHALL be `NONE`
- **WHEN** `Component.stretch` is `HORIZONTAL` → `Button.stretch` SHALL be `HORIZONTAL`
- **WHEN** `Component.stretch` is `VERTICAL` → `Button.stretch` SHALL be `VERTICAL`
- **WHEN** `Component.stretch` is `BOTH` (or null) → `Button.stretch` SHALL be `BOTH`

---

### Requirement: NavigationItem Label Fallback via Shared Extension

When a `MenuItemAccess` has no `label` set, the Zeta transformation MUST use the shared `EsmVisualElementExtensions.getUiLabel(VisualElement)` method — which falls back to `self.getName()` with camelCase-to-spaces regex — instead of a local helper that falls back to `access.getAccess().getName()`.

ETL source: `navigation.eol` line 1-17 defines `getUiLabel()` on `VisualElement`.

#### Scenario: MenuItemAccess Label Falls Back to Own Name with CamelCase Split

**Test Model (DIFF-1):**
```
Model "TestModel"
├── types/String (maxLength=256)
├── EntityType "Order"
│   ├── attributes: DataMember "name" (STORED, String, binding=self)
│   ├── mapping → self
│   ├── view/form/table (standard)
├── TransferObjectType "TestApplication"
│   └── relation "orders" → Order (DERIVED, AGGREGATION, upper=-1)
├── ActorType "actor" (principal=TestApplication, realm="sandbox")
│   ├── Access "orders" → Order (lower=0, upper=-1, createable=true)
│   └── MenuItemAccess "ordersByCustomer"    ← name="ordersByCustomer", NO label
│       └── access → Access "orders"         ← access.getName() = "orders"
```

- **WHEN** Zeta transforms `MenuItemAccess "ordersByCustomer"` which has `label=null` and `name="ordersByCustomer"`
- **THEN** the generated `NavigationItem.label` SHALL be `"Orders By Customer"`
- **AND** it SHALL NOT be `"orders"` (the Access relation name)

**Label resolution algorithm (from `VisualElement.getUiLabel()`):**
1. If `self.label` is defined → return `self.label`
2. If `self.name` is defined → return `firstToUpperCase(name).replaceAll(camelCaseSplitRegex, " ")`
3. Otherwise → return `""`

CamelCase split regex: `(?<=[A-Z])(?=[A-Z][a-z])|(?<=[^A-Z])(?=[A-Z])|(_)|(?<=[A-Za-z \u0080-\u9fff])(?=[^A-Za-z \u0080-\u9fff])`

---

### Requirement: Inherited Operation Fault Mapping on Cloned OperationType

When an `EntityType` inherits an `Operation` with `faults` from a superclass via `Generalization`, the Zeta transformation MUST map fault `OperationParameterType` instances on the **cloned** `OperationType` for the inheriting class using `equivalentDiscriminated`.

ETL source: `operation.eol` lines 26-44 — `mapParameterTypes()` has two branches:
- Same class: `f.equivalent("OperationFaultParameterType")`
- Inherited: `f.equivalentDiscriminated("OperationFaultParameterType", targetClassType.getId())`

#### Scenario: Faults on Inherited Operation Attached to Child ClassType

**Test Model (DIFF-3):**
```
Model "TestModel"
├── types/String (maxLength=256)
├── TransferObjectType "ShipmentFault"
│   ├── attributes: DataMember "message" (TRANSIENT, String)
│   └── view/form/table (standard)
├── TransferObjectType "ShipmentInput"
│   ├── attributes: DataMember "address" (TRANSIENT, String)
│   └── view/form/table (standard)
├── EntityType "OrderInfo"                          ← PARENT (declares operation)
│   ├── attributes: DataMember "name" (STORED, String, binding=self)
│   ├── mapping → self
│   ├── operations:
│   │   └── Operation "changeShipment" (INSTANCE, binding="")
│   │       ├── input: Parameter "input" → ShipmentInput (lower=1, upper=1)
│   │       ├── faults: Parameter "shipmentFault" → ShipmentFault (lower=1, upper=1)
│   │       └── inherited: InheritedOperationReference
│   ├── view: TransferObjectView "OrderInfoView"
│   │   ├── DataField "name" (col=6)
│   │   └── OperationForm "changeShipment" (col=6, stretch=BOTH, operation="changeShipment")
│   └── form/table (standard)
├── EntityType "InternationalOrderInfo"             ← CHILD (inherits operation)
│   ├── generalizations: [Generalization → OrderInfo]
│   ├── attributes: DataMember "country" (STORED, String, binding=self)
│   ├── mapping → self
│   ├── view: TransferObjectView "InternationalOrderInfoView"
│   │   ├── DataField "country" (col=6)
│   │   └── OperationForm "changeShipment" (col=6, stretch=BOTH, operation="changeShipment")
│   └── form/table (standard)
├── TransferObjectType "TestApplication"
│   ├── relation "orders" → OrderInfo (DERIVED, AGGREGATION, upper=-1)
│   └── relation "intlOrders" → InternationalOrderInfo (DERIVED, AGGREGATION, upper=-1)
└── ActorType "actor" (principal=TestApplication, realm="sandbox")
    ├── Access "orders" → OrderInfo (createable=true)
    └── Access "intlOrders" → InternationalOrderInfo (createable=true)
```

- **WHEN** Zeta transforms the inherited `changeShipment` operation for `InternationalOrderInfo`
- **THEN** `ClassType:InternationalOrderInfo.operations[changeShipment].faults` SHALL contain `OperationParameterType:shipmentFault`
- **AND** the fault SHALL be created via `equivalentDiscriminated` with discriminator = ClassType ID of InternationalOrderInfo
- **AND** `ClassType:OrderInfo.operations[changeShipment].faults` SHALL also contain its own `OperationParameterType:shipmentFault` (non-discriminated)

#### Scenario: mapOperationType Returns Clone for Inherited Operations

- **WHEN** `OperationFormInputTransformations.mapOperationType()` resolves an operation on an inheriting ClassType
- **AND** the operation's `eContainer` (declaring class) differs from the target ClassType
- **THEN** it SHALL return the cloned `OperationType` from `ownerClass.getOperations()` instead of the original from `ctx.equivalent()`

---

## MODIFIED Requirements

### Requirement: Guard Condition Alignment (extends `zeta-etl-parity`)

#### Scenario: Mapped Operation Input Page Has Null dataElement (DEFERRED)

**Using DIFF-3 test model above:**

- **WHEN** `OrderInfo::OrderInfoView::changeShipment::Input::Form` PageDefinition is created
- **AND** the operation `changeShipment` has an unmapped input parameter
- **THEN** `PageDefinition.dataElement` SHALL be `null` matching ETL behavior
- **NOTE:** This scenario is currently DEFERRED. ETL produces `null` due to clone-from-base containment semantics that affect execution ordering. Fixing requires framework-level changes to `equivalentDiscriminated` ID override support.

#### Scenario: Inherited Operation OperationFormCallAction Has targetDataElement (DEFERRED)

**Using DIFF-3 test model above:**

- **WHEN** `InternationalOrderInfo::InternationalOrderInfoView::changeShipment::OperationFormCallAction` Action is created on the RelationViewPage
- **THEN** `Action.targetDataElement` SHALL reference the cloned `OperationType:changeShipment`
- **NOTE:** DEFERRED. The clone is created in post-processing (`addMissedInheritedElements`) but the `RelationFeatureView` rule fires during main transformation. Requires rearchitecting clone creation timing.

---

## Dual Test Cases

All scenarios above are verified by dual tests in `Esm2UiExternalDiffTest`:

| Test ID | Test Method | Model Builder | Assertion |
|---------|------------|---------------|-----------|
| DIFF-1 | `testDiff01_navigationItemLabelFallback` | `buildNavigationItemLabelModel()` | `assertDualEquivalent` |
| DIFF-2 | `testDiff02_actionButtonStretchMapping` | `buildActionButtonStretchModel()` | `assertDualEquivalent` |
| DIFF-3 | `testDiff03_inheritedOperationFaultPlacement` | `buildInheritedOperationFaultModel()` | `assertDualDiffers` (2 structural + 2 XMI ID diffs remain) |

---

## Related Capabilities

- `zeta-etl-parity` — Base ETL equivalence requirements (XMI IDs, shared elements, guards)
- `zeta-transformation` — Original Zeta implementation (64 ETL rules, 38 extensions)
- `dual-trace-comparison` — STRICT model comparison infrastructure
- `correctness-test` — Parameterized correctness tests (rackinspect, ActionGroupTest, etc.)

## Implementation Status

| Fix | Impact | Status | File |
|-----|--------|--------|------|
| Stretch mapping | ~42 diffs | DONE | `ActionButtonTransformations.java` — `asUiStretch()` |
| Label fallback | ~2 diffs | DONE | `MenuItemAccessTransformations.java` — `EsmVisualElementExtensions.getUiLabel()` |
| Fault mapping | ~4 diffs | DONE | `Esm2UiZetaTransformation.java` — fault loop in `mapOperationType()` |
| Inherited op resolution | correctness | DONE | `OperationFormInputTransformations.java`, `OperationFormOutputTransformations.java` |
| Clone OperationType XMI ID | ~6 XMI ID diffs | DEFERRED | Requires `equivalentDiscriminated` with explicit ID override |
| dataElement / targetDataElement | 2 structural diffs | DEFERRED | Requires clone creation during main transformation |
