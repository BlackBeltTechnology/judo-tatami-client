## ADDED Requirements

### Requirement: Access target validation
Every `Access` element in the ESM model that is exposed by an `ActorType` SHALL have a non-null `target` reference pointing to a valid `TransferObjectType`.

#### Scenario: Access with null target
- **WHEN** an `Access` element has `target == null` and is contained in an `ActorType`
- **THEN** ESM validation SHALL report a CRITICAL error: "Access '{name}' has no target TransferObjectType"

### Requirement: Claim attribute validation
Every `Claim` element SHALL have a non-null `attribute` reference.

#### Scenario: Claim with null attribute
- **WHEN** a `Claim` element has `attribute == null` and its containing `ActorType` has a defined `principal`
- **THEN** ESM validation SHALL report a CRITICAL error: "Claim '{name}' has no attribute reference"

### Requirement: RelationFeature target validation
Every `RelationFeature` element that is exposed (not a query) SHALL have a non-null `target` reference pointing to a valid `TransferObjectType`.

#### Scenario: RelationFeature with null target
- **WHEN** a `RelationFeature` has `target == null` and is not a query relation
- **THEN** ESM validation SHALL report a CRITICAL error: "RelationFeature '{name}' has no target TransferObjectType"

### Requirement: RelationFeature binding validation for mapped types
Every `RelationFeature` with `memberType == MAPPED` SHALL have a non-null `binding` reference.

#### Scenario: Mapped RelationFeature with null binding
- **WHEN** a `RelationFeature` has `memberType == MAPPED` and `binding == null`
- **THEN** ESM validation SHALL report a CRITICAL error: "Mapped RelationFeature '{name}' has no binding"

### Requirement: DataField dataFeature validation
Every `DataField` in a UI spec (form/view) SHALL have a non-null `dataFeature` reference with a resolvable `getMember()`.

#### Scenario: DataField with null dataFeature
- **WHEN** a `DataField` has `dataFeature == null` and its containing `TransferObjectType` is generated
- **THEN** ESM validation SHALL report a HIGH error: "DataField '{name}' has no dataFeature reference"

#### Scenario: DataField with unresolvable member
- **WHEN** a `DataField` has a `dataFeature` whose `getMember()` returns null
- **THEN** ESM validation SHALL report a HIGH error: "DataField '{name}' dataFeature cannot be resolved to a member"

### Requirement: DataField member data type validation
Every `DataField` whose member resolves successfully SHALL have a valid `getDataType()` on that member.

#### Scenario: DataField member with null data type
- **WHEN** a resolved `DataField` member has `getDataType() == null`
- **THEN** ESM validation SHALL report a HIGH error: "DataField '{name}' member has no data type"

### Requirement: Operation parameter target validation
Every `OperationParameter` (input, output, fault) SHALL have a non-null `target` reference when it exists on an `Operation`.

#### Scenario: Operation output with null target
- **WHEN** an `Operation` has an `output` parameter with `target == null`
- **THEN** ESM validation SHALL report a HIGH error: "Operation '{name}' output parameter has no target"

#### Scenario: Operation input with null target
- **WHEN** an `Operation` has an `input` parameter with `target == null`
- **THEN** ESM validation SHALL report a HIGH error: "Operation '{name}' input parameter has no target"

#### Scenario: Operation fault with null target
- **WHEN** an `Operation` has a `fault` parameter with `target == null`
- **THEN** ESM validation SHALL report a HIGH error: "Operation '{name}' fault parameter has no target"

### Requirement: TabularReferenceField relationFeature validation
Every `TabularReferenceField` SHALL have a non-null `relationFeature` reference with a resolvable `getMember()`.

#### Scenario: TabularReferenceField with null relationFeature
- **WHEN** a `TabularReferenceField` has `relationFeature == null`
- **THEN** ESM validation SHALL report a HIGH error: "TabularReferenceField '{name}' has no relationFeature"

#### Scenario: TabularReferenceField with unresolvable member
- **WHEN** a `TabularReferenceField` has a `relationFeature` whose `getMember()` returns null
- **THEN** ESM validation SHALL report a HIGH error: "TabularReferenceField '{name}' relationFeature cannot be resolved"

### Requirement: TransferObjectType table/form/view consistency
When a `TransferObjectType` declares `isTableDefined()`, `isFormDefined()`, or `isViewDefined()` as true, the corresponding `table`, `form`, or `view` property SHALL be non-null.

#### Scenario: Table defined but null
- **WHEN** `isTableDefined()` returns true but `table == null`
- **THEN** ESM validation SHALL report a CRITICAL error: "TransferObjectType '{name}' declares table but table is null"

#### Scenario: Form defined but null
- **WHEN** `isFormDefined()` returns true but `form == null`
- **THEN** ESM validation SHALL report a CRITICAL error: "TransferObjectType '{name}' declares form but form is null"

#### Scenario: View defined but null
- **WHEN** `isViewDefined()` returns true but `view == null`
- **THEN** ESM validation SHALL report a CRITICAL error: "TransferObjectType '{name}' declares view but view is null"

### Requirement: MenuItemOperation property validation
Every `MenuItemOperation` in an `ActorType` SHALL have non-null `operationForm`, `targetTransferObjectType`, and `targetOperation` references.

#### Scenario: MenuItemOperation with null operationForm
- **WHEN** a `MenuItemOperation` has `operationForm == null`
- **THEN** ESM validation SHALL report a HIGH error: "MenuItemOperation '{name}' has no operationForm"

#### Scenario: MenuItemOperation with null targetTransferObjectType
- **WHEN** a `MenuItemOperation` has `targetTransferObjectType == null`
- **THEN** ESM validation SHALL report a HIGH error: "MenuItemOperation '{name}' has no targetTransferObjectType"

#### Scenario: MenuItemOperation with null targetOperation
- **WHEN** a `MenuItemOperation` has `targetOperation == null`
- **THEN** ESM validation SHALL report a HIGH error: "MenuItemOperation '{name}' has no targetOperation"

### Requirement: OperationForm operation reference chain validation
Every `OperationForm` SHALL have a valid `getOperationReference()` that returns a non-null result whose `getMember()` is also non-null.

#### Scenario: OperationForm with broken operation reference chain
- **WHEN** an `OperationForm` has `getOperationReference() == null` or `getOperationReference().getMember() == null`
- **THEN** ESM validation SHALL report a HIGH error: "OperationForm '{name}' has broken operation reference chain"

### Requirement: OperationForm parameter page consistency
When an `OperationForm` has `hasValidParameterPages() == true`, the referenced operation's input target SHALL have a defined form, and the output target SHALL have a defined view.

#### Scenario: OperationForm input target without form
- **WHEN** an `OperationForm` operation member has input with a target that has `isFormDefined() == false`
- **THEN** ESM validation SHALL report a HIGH error: "OperationForm '{name}' input target has no form defined"

#### Scenario: OperationForm output target without view
- **WHEN** an `OperationForm` operation member has output with a target that has `isViewDefined() == false`
- **THEN** ESM validation SHALL report a HIGH error: "OperationForm '{name}' output target has no view defined"

### Requirement: Container hierarchy acyclicity
The `eContainer` hierarchy of ESM elements SHALL be acyclic — no element SHALL be its own ancestor.

#### Scenario: Circular containment detected
- **WHEN** walking `eContainer` from any element revisits the same element
- **THEN** ESM validation SHALL report a CRITICAL error: "Circular containment detected at '{name}'"

### Requirement: DataColumn dataFeature member chain validation
Every `DataColumn` with a defined `dataFeature` SHALL have a resolvable `getMember()` chain.

#### Scenario: DataColumn dataFeature with null member
- **WHEN** a `DataColumn` has `dataFeature.isDefined()` but `dataFeature.getMember() == null`
- **THEN** ESM validation SHALL report a MEDIUM error: "DataColumn '{name}' dataFeature member cannot be resolved"

### Requirement: RelationColumn property validation
Every `RelationColumn` SHALL have non-null `relationFeature` and `dataFeatureOfRelationFeature` references with resolvable members.

#### Scenario: RelationColumn with null relationFeature
- **WHEN** a `RelationColumn` has `relationFeature == null` or `relationFeature.getMember() == null`
- **THEN** ESM validation SHALL report a MEDIUM error: "RelationColumn '{name}' has unresolvable relationFeature"

#### Scenario: RelationColumn with null dataFeatureOfRelationFeature
- **WHEN** a `RelationColumn` has `dataFeatureOfRelationFeature == null` or its `getMember()` returns null
- **THEN** ESM validation SHALL report a MEDIUM error: "RelationColumn '{name}' has unresolvable dataFeatureOfRelationFeature"

### Requirement: Enum property validity
All ESM enum-typed properties (sort, placement, filterOperationType, dialogSize, checkboxSelection, alignment) SHALL have valid enum values (not null or undefined).

#### Scenario: Column with undefined sort value
- **WHEN** a `DataColumn` has a `sort` property that is null or not a valid enum member
- **THEN** ESM validation SHALL report a LOW warning: "DataColumn '{name}' has undefined sort value, will default"

### Requirement: Conditional property chain validation for enabledBy/hiddenBy/requiredBy
When `enabledBy`, `hiddenBy`, `requiredBy`, `minValueBy`, or `maxValueBy` are defined on a component, their container hierarchy SHALL be navigable and the referenced element SHALL exist.

#### Scenario: Component with defined enabledBy but broken container chain
- **WHEN** a component has `enabledBy.isDefined()` but `enabledBy.eContainer` is null or `enabledBy.eContainer.equivalent()` cannot resolve
- **THEN** ESM validation SHALL report a MEDIUM error: "Component '{name}' enabledBy references element with broken container"

### Requirement: RelationFeature target table/view/form property existence
When a `RelationFeature` is used in a tabular/link/view context, the target's corresponding UI spec (table, view, form) SHALL exist.

#### Scenario: Table-context RelationFeature target without table
- **WHEN** a `RelationFeature` with `upper == -1` (collection) has a target where `isTableDefined() == false`
- **THEN** ESM validation SHALL report a MEDIUM error: "RelationFeature '{name}' used in table context but target has no table defined"

#### Scenario: View-context RelationFeature target without view
- **WHEN** a `RelationFeature` with `upper == 1` (single) has a target where `isViewDefined() == false` and a view context is expected
- **THEN** ESM validation SHALL report a MEDIUM error: "RelationFeature '{name}' used in view context but target has no view defined"

### Requirement: AccessMenuItem access reference validation
Every `AccessMenuItem` (non-hidden) SHALL have a non-null `access` reference with a non-null `target`.

#### Scenario: AccessMenuItem with null access
- **WHEN** an `AccessMenuItem` has `access == null` and `hidden == false`
- **THEN** ESM validation SHALL report a HIGH error: "AccessMenuItem '{name}' has no access reference"

#### Scenario: AccessMenuItem access with null target
- **WHEN** an `AccessMenuItem` has `access.target == null`
- **THEN** ESM validation SHALL report a HIGH error: "AccessMenuItem '{name}' access has no target"

### Requirement: Authentication realm validation
When an `ActorType` has a defined `principal`, the `realm` property SHOULD be defined.

#### Scenario: ActorType with principal but no realm
- **WHEN** an `ActorType` has `principal.isDefined()` but `realm == null`
- **THEN** ESM validation SHALL report a LOW warning: "ActorType '{name}' has principal but no realm defined"
