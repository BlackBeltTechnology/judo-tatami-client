## MODIFIED Requirements

### Requirement: Guard Condition Alignment

Zeta transformation guards MUST produce the same set of elements as ETL guards. This includes:
- Operation form page guards distinguishing mapped vs unmapped operations
- Fault placement resolving to the correct ClassType for inherited operations

#### Scenario: ClassType Generation Matches ETL

- **WHEN** Zeta applies the ClassType guard
- **THEN** the same set of ClassTypes are generated as ETL
- **AND** no ClassTypes are skipped that ETL would create
- **AND** no extra ClassTypes are created that ETL would skip

#### Scenario: PageDefinition Generation Matches ETL

- **WHEN** Zeta applies the RelationFeatureView guard
- **THEN** the same set of PageDefinitions are generated as ETL

#### Scenario: Mapped Operation Input Page Has Null dataElement (MOVED)

- **MOVED** to change `fix-inherited-operation-parameter-mapping` task 3.1
- **WHEN** an operation on a parent class has an unmapped input type
- **AND** a child class inherits the operation via `Generalization`
- **THEN** the parent's Input page's `dataElement` SHALL be `null` matching ETL

#### Scenario: Operation Faults Attached to Correct ClassType

- **WHEN** `InternationalOrderInfo` inherits `changeShipment` from `OrderInfo`
- **AND** the operation has `faults: Parameter "shipmentFault"`
- **THEN** faults SHALL be attached to the inheriting class's cloned OperationType via `equivalentDiscriminated`

## ADDED Requirements

### Requirement: Visual Property Completeness on Action Buttons

When transforming `ActionButton` (ESM `ui.Component.stretch`) to `Button` (UI), the Zeta transformation MUST map the stretch property. ETL does this via `t.setVisualProperties(s)` in `actionButton.etl`.

#### Scenario: Action Button Stretch Matches ETL

- **WHEN** an `ActionButton` has `Component.stretch = HORIZONTAL`
- **THEN** the generated `Button.stretch` SHALL be `HORIZONTAL`
- **AND** all `Stretch` enum values (`NONE`, `HORIZONTAL`, `VERTICAL`, `BOTH`) SHALL map correctly

### Requirement: Extension Method Reuse for Label Computation

When a `MenuItemAccess` has no `label` (null), the Zeta transformation SHALL use `EsmVisualElementExtensions.getUiLabel(VisualElement)` — which falls back to `self.getName()` with camelCase-to-spaces regex — matching ETL's `navigation.eol` `getUiLabel()` operation.

#### Scenario: NavigationItem Label Uses Shared getUiLabel

- **WHEN** `MenuItemAccess "ordersByCustomer"` has `label=null`, `name="ordersByCustomer"`
- **AND** `access` points to `Access "orders"`
- **THEN** `NavigationItem.label` SHALL be `"Orders By Customer"` (from `self.getName()` + camelCase split)
- **AND** it SHALL NOT be `"orders"` (from `access.getAccess().getName()`)

### Requirement: Inherited Operation Fault Mapping

When `mapOperationType()` in `Esm2UiZetaTransformation` creates a cloned OperationType for an inherited operation, it MUST also map fault parameters.

#### Scenario: Cloned OperationType Has Discriminated Faults

- **WHEN** `mapOperationType()` creates a clone for an inherited operation with `faults`
- **THEN** it SHALL iterate `operation.getFaults()` and call `ctx.equivalentDiscriminated(fault, OperationParameterType.class, OPERATION_FAULT_PARAMETER_TYPE, discriminator)` for each fault
- **AND** add the resulting `OperationParameterType` to `cloned.getFaults()`

### Requirement: mapOperationType Returns Clone for Inherited Operations

`mapOperationType()` in `OperationFormInputTransformations` and `OperationFormOutputTransformations` MUST return the cloned OperationType when the declaring class differs from the owning ClassType.

#### Scenario: OperationFormInputTransformations Returns Clone

- **WHEN** `mapOperationType(op, ownerClass, source, ctx)` is called
- **AND** `op.eContainer()` (declaring class, resolved via `ctx.equivalent(container, CLASS_TYPE)`) differs from `ownerClass`
- **THEN** it SHALL search `ownerClass.getOperations()` for a candidate with matching name
- **AND** return the clone instead of the original from `ctx.equivalent(op, OPERATION_TYPE)`
