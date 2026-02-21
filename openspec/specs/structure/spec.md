# Structure Transformation

## Overview

Transforms ESM structural elements (classes, attributes, relations) into UI data model elements (ClassType, AttributeType, RelationType). This is the backbone of the UI data layer.

## Class Transformation

**ETL:** `modules/structure/class.etl`

### Rule: `ClassType` (@greedy @primary @lazy)

- **From:** `ESM!Class` (TransferObjectType, EntityType)
- **To:** `UI!ClassType`
- **Guard:** `s.eContainer.isGenerated()` and not query
- **Behaviors set:** REFRESH, UPDATE, VALIDATE_UPDATE, DELETE
- **Annotations:** propagated from ESM

### Helper Operations (`operations/esm/structure/class.eol`)

- `fqName()` -- fully qualified name
- `isRefreshSupported()`, `isUpdateSupported()`, `isDeleteSupported()`
- `isValidateUpdateSupported()`, `isGetTemplateSupported()`
- `getExposedTransferObjects()`, `getExposedRelations()`
- `collectExposed()` -- recursive relation/type collection
- `getAllPossibleRelationBehaviours()` -- computes behavior set
- `isTableDefined()`, `isFormDefined()`, `isViewDefined()`
- `isGenerated()` -- checks if class is in generated model
- `addMissedInheritedElements()` -- post-processing for inheritance

## DataFeature (Attribute) Transformation

**ETL:** `modules/structure/dataFeature.etl`

### Rules

| Rule | Type | Purpose |
|------|------|---------|
| `AbstractAttributeType` | @abstract | Base rule mapping attribute properties |
| `AttributeType` | @greedy @primary | Main rule for direct attributes |
| `CloneAttributeType` | @lazy @greedy | Creates cloned attributes for cross-class mapping |

### Properties Mapped

- `memberType` -- STORED, DERIVED, MAPPED, TRANSIENT
- `isFilterable` -- whether attribute supports filtering
- `isReadOnly` -- from ESM read-only flag
- Annotations propagated

### Helper Operations (`operations/esm/structure/dataFeature.eol`)

- `mapAttributeType(targetClassType)` -- maps attribute with cloning support

## RelationFeature Transformation

**ETL:** `modules/structure/relationFeature.etl`

### Rules

| Rule | Type | Purpose |
|------|------|---------|
| `AbstractRelationType` | @abstract | Base rule with kind and behavior mapping |
| `RelationType` | @greedy | Main rule for exposed relations |
| `CloneRelationType` | @lazy @greedy | Cloned for cross-class mapping |

### Properties Mapped

- `relationKind` -- ASSOCIATION, COMPOSITION, AGGREGATION
- `memberType` -- STORED, DERIVED, MAPPED, TRANSIENT
- `isCollection` -- cardinality
- **Behaviors:** LIST, CREATE, SET, UNSET, ADD, REMOVE, UPDATE, DELETE, GET_TEMPLATE, VALIDATE_CREATE, VALIDATE_UPDATE, REFRESH, EXPORT, INLINE_CREATE

### Relation Page Rules

| ETL File | Output | Purpose |
|----------|--------|---------|
| `relationFeatureView.etl` | PageContainer (VIEW) | View pages for 1:1 relations |
| `relationFeatureForm.etl` | PageContainer (FORM) | Form pages for 1:1 relations |
| `relationFeatureTable.etl` | Table | Table pages for collection relations |
| `relationFeatureTableAddSelector.etl` | PageDefinition | Selector for ADD on collections |
| `relationFeatureTableSetSelector.etl` | PageDefinition | Selector for SET on 1:1 relations |

### Helper Operations (`operations/esm/structure/relationFeature.eol`)

- `isComposition()`, `isDerived()`, `fqName()`
- `isInlineCreateSupported()`, `isAddSupported()`, `isSetSupported()`
- `isUnsetSupported()`, `isRemoveSupported()`
- `isGetRangeSupported()`, `isTemplateSupported()`
- `isUpdateSupported()`, `isDeleteSupported()`
- `mapRelationType(targetClassType)` -- maps with cloning

### ReferenceTypedElement Operations (`operations/esm/structure/referenceTypedElement.eol`)

Shared by Access and RelationFeature:
- `isRefreshSupported()`, `isCreateSupported()`, `isExportSupported()`
- `isValidateCreateSupported()`, `isValidateUpdateSupported()`
- `isListSupported()`, `isOrderSupported()`, `isFilterSupported()`
- `isEager(root)` -- determines eager loading
- `isInlineTransientRelation()`

## Inheritance Handling

- Attributes and relations are **cloned** to child types via `CloneAttributeType` and `CloneRelationType`
- Post-processing in `esmToUi.etl` calls `addMissedInheritedElements()` on all TransferObjectTypes
- Inherited operations are mapped via `InheritedOperationReference`

## Query Type Filtering

Elements with query markers are **excluded** from the UI model:
- Query attributes (isQuery=true)
- Query relations
- Query operation parameters
- Query access relations

## Tests

- `Esm2UiDataTest.testCreateClassTypeFromClassWithAttributes()` -- attribute mapping with inheritance
- `Esm2UiDataTest.testCreateRelationTypeForClass()` -- relation behaviors and annotations
- `Esm2UiDataTest.testCreateClassTypeFromActorType()` -- actor ClassType generation
- `Esm2UiDataTest.testQueryTypeFeatureFiltering()` -- query element exclusion
- `Esm2UiOperationsTest.testClonePages()` -- inheritance-based page cloning
