# Tasks: Add Zeta-Based Java Transformation

**Change ID**: `add-zeta-transformation`

## Overview

Implementation tasks for adding Zeta-based Java transformation alongside existing ETL implementation. Tasks are ordered for incremental delivery with parallel work opportunities.

## Phase 1: Infrastructure Setup

### 1.1 Update Maven Dependencies

**Description**: Update pom.xml with Zeta dependencies and version updates.

**Deliverables**:
- Add `judo-zeta-version` property: `1.0.0.20251207_081454_0779b890_develop`
- Update `judo-tatami-base-version`: `1.1.6.20251208_092504_0652136e_feature_JNG_6349_AddZetaValidatiob`
- Update `judo-tatami-core-version`: `1.1.4.20251207_225415_d638a064_feature_JNG_6349_AddZetaValidatiob`
- Add Zeta dependencies to dependency management

**Validation**: `mvn clean compile` succeeds

---

### 1.2 Create Utils Module

**Description**: Create `judo-tatami-client-utils` module for utility classes.

**Note**: `TransformationMode` is already available in `judo-tatami-core` - will reuse it.

**Deliverables**:
- `judo-tatami-client-utils/pom.xml`
- `ModelComparator.java` for comparing transformation outputs
- `ComparisonResult.java` for representing comparison outcomes
- Add module to parent pom.xml

**Dependencies**: Task 1.1

**Validation**: Module builds successfully

---

### 1.3 Create Zeta Transformation Package Structure

**Description**: Create package structure for Zeta transformations in `judo-tatami-esm2ui`.

**Deliverables**:
```
src/main/java/hu/blackbelt/judo/tatami/esm2ui/zeta/
  Esm2UiZetaTransformation.java           # Main transformation class
  Esm2UiConstraintNames.java              # Constants for constraint names
  transformations/
    namespace/
    structure/
    operation/
    type/
    accesspoint/
    ui/
    visualelement/
  extensions/
    esm/
    ui/
```

**Dependencies**: Task 1.1

**Validation**: Package structure compiles

---

## Phase 2: Extension Method Conversion (EOL -> Java)

### 2.1 Convert Core Extensions

**Description**: Convert core EOL extension operations to Zeta `@ExtensionMethod` classes.

**Files to Convert**:
- `operations/_importAll.eol`
- `operations/transformationUtils.eol`
- `operations/id.eol`

**Deliverables**:
- `extensions/TransformationUtilsExtensions.java`
- `extensions/IdExtensions.java`

**Dependencies**: Task 1.3

**Validation**: Extension methods compile and can be called

---

### 2.2 Convert ESM Extensions

**Description**: Convert ESM-specific EOL operations to Zeta extensions.

**Files to Convert** (14 files):
- `operations/esm/_importEsm.eol`
- `operations/esm/namespace/_importNamespace.eol`, `namespaceElement.eol`
- `operations/esm/structure/_importStructure.eol`, `class.eol`, `dataFeature.eol`, `relationFeature.eol`, `referenceTypedElement.eol`
- `operations/esm/type/_importType.eol`, `primitive.eol`
- `operations/esm/operation/_importOperation.eol`, `operation.eol`
- `operations/esm/accesspoint/_importAccessPoint.eol`, `access.eol`, `actorType.eol`
- `operations/esm/ui/_importUi.eol`, `container.eol`, `dataField.eol`, `tabular.eol`, `operationForm.eol`, `visualElement.eol`, `tabularReferenceField.eol`, `dataColumn.eol`, `dialogSize.eol`, `filterOperationType.eol`, `placement.eol`

**Deliverables**:
- `extensions/esm/EsmNamespaceExtensions.java`
- `extensions/esm/EsmClassExtensions.java`
- `extensions/esm/EsmDataFeatureExtensions.java`
- `extensions/esm/EsmRelationFeatureExtensions.java`
- `extensions/esm/EsmReferenceTypedElementExtensions.java`
- `extensions/esm/EsmPrimitiveExtensions.java`
- `extensions/esm/EsmOperationExtensions.java`
- `extensions/esm/EsmAccessExtensions.java`
- `extensions/esm/EsmActorTypeExtensions.java`
- `extensions/esm/EsmContainerExtensions.java`
- `extensions/esm/EsmDataFieldExtensions.java`
- `extensions/esm/EsmTabularExtensions.java`
- `extensions/esm/EsmOperationFormExtensions.java`
- `extensions/esm/EsmVisualElementExtensions.java`
- `extensions/esm/EsmTabularReferenceFieldExtensions.java`
- `extensions/esm/EsmDataColumnExtensions.java`

**Dependencies**: Task 2.1

**Validation**: All ESM extensions compile; unit tests pass

---

### 2.3 Convert UI Extensions

**Description**: Convert UI metamodel EOL operations to Zeta extensions.

**Files to Convert** (9 files):
- `operations/ui/_importUi.eol`
- `operations/ui/application.eol`
- `operations/ui/namedElement.eol`
- `operations/ui/labeledElement.eol`
- `operations/ui/visualElement.eol`
- `operations/ui/pageContainer.eol`
- `operations/ui/pageDefinition.eol`
- `operations/ui/navigationController.eol`
- `operations/ui/actionDefinition.eol`

**Deliverables**:
- `extensions/ui/UiApplicationExtensions.java`
- `extensions/ui/UiNamedElementExtensions.java`
- `extensions/ui/UiLabeledElementExtensions.java`
- `extensions/ui/UiVisualElementExtensions.java`
- `extensions/ui/UiPageContainerExtensions.java`
- `extensions/ui/UiPageDefinitionExtensions.java`
- `extensions/ui/UiNavigationControllerExtensions.java`
- `extensions/ui/UiActionDefinitionExtensions.java`

**Dependencies**: Task 2.1

**Validation**: All UI extensions compile; unit tests pass

---

## Phase 3: Transformation Rule Conversion (ETL -> Java)

### 3.1 Convert Namespace Transformations

**Description**: Convert namespace-related ETL rules to Zeta `@TransformRule`.

**Files to Convert**:
- `modules/namespace/annotation.etl`
- `modules/namespace/mimeType.etl`

**Deliverables**:
- `transformations/namespace/AnnotationTransformation.java`
- `transformations/namespace/MimeTypeTransformation.java`

**Dependencies**: Task 2.2

**Validation**: Namespace transformations produce equivalent output

---

### 3.2 Convert Structure Transformations

**Description**: Convert structure-related ETL rules to Zeta transformations.

**Files to Convert** (8 files):
- `modules/structure/class.etl`
- `modules/structure/dataFeature.etl`
- `modules/structure/relationFeature.etl`
- `modules/structure/relationFeatureView.etl`
- `modules/structure/relationFeatureForm.etl`
- `modules/structure/relationFeatureTable.etl`
- `modules/structure/relationFeatureTableAddSelector.etl`
- `modules/structure/relationFeatureTableSetSelector.etl`

**Deliverables**:
- `transformations/structure/ClassTransformation.java`
- `transformations/structure/DataFeatureTransformation.java`
- `transformations/structure/RelationFeatureTransformation.java`
- `transformations/structure/RelationFeatureViewTransformation.java`
- `transformations/structure/RelationFeatureFormTransformation.java`
- `transformations/structure/RelationFeatureTableTransformation.java`
- `transformations/structure/RelationFeatureTableAddSelectorTransformation.java`
- `transformations/structure/RelationFeatureTableSetSelectorTransformation.java`

**Dependencies**: Task 2.2

**Validation**: Structure transformations produce equivalent output

---

### 3.3 Convert Type Transformations

**Description**: Convert type-related ETL rules to Zeta transformations.

**Files to Convert** (11 files):
- `modules/type/dataType.etl`
- `modules/type/measuredType.etl`
- `modules/type/binaryType.etl`
- `modules/type/booleanType.etl`
- `modules/type/dateType.etl`
- `modules/type/enumerationType.etl`
- `modules/type/numericType.etl`
- `modules/type/passwordType.etl`
- `modules/type/stringType.etl`
- `modules/type/timestampType.etl`
- `modules/type/timeType.etl`

**Deliverables**:
- `transformations/type/DataTypeTransformation.java`
- `transformations/type/MeasuredTypeTransformation.java`
- `transformations/type/BinaryTypeTransformation.java`
- `transformations/type/BooleanTypeTransformation.java`
- `transformations/type/DateTypeTransformation.java`
- `transformations/type/EnumerationTypeTransformation.java`
- `transformations/type/NumericTypeTransformation.java`
- `transformations/type/PasswordTypeTransformation.java`
- `transformations/type/StringTypeTransformation.java`
- `transformations/type/TimestampTypeTransformation.java`
- `transformations/type/TimeTypeTransformation.java`

**Dependencies**: Task 2.2

**Validation**: Type transformations produce equivalent output

---

### 3.4 Convert Operation Transformations

**Description**: Convert operation-related ETL rules to Zeta transformations.

**Files to Convert**:
- `modules/operation/operation.etl`
- `modules/operation/parameter.etl`

**Deliverables**:
- `transformations/operation/OperationTransformation.java`
- `transformations/operation/ParameterTransformation.java`

**Dependencies**: Task 2.2

**Validation**: Operation transformations produce equivalent output

---

### 3.5 Convert AccessPoint Transformations

**Description**: Convert accesspoint-related ETL rules to Zeta transformations.

**Files to Convert** (9 files):
- `modules/accesspoint/actorType.etl`
- `modules/accesspoint/claim.etl`
- `modules/accesspoint/access.etl`
- `modules/accesspoint/navigation.etl`
- `modules/accesspoint/dataTypeOperation.etl`
- `modules/accesspoint/accessTable.etl`
- `modules/accesspoint/accessView.etl`
- `modules/accesspoint/accessForm.etl`

**Deliverables**:
- `transformations/accesspoint/ActorTypeTransformation.java`
- `transformations/accesspoint/ClaimTransformation.java`
- `transformations/accesspoint/AccessTransformation.java`
- `transformations/accesspoint/NavigationTransformation.java`
- `transformations/accesspoint/DataTypeOperationTransformation.java`
- `transformations/accesspoint/AccessTableTransformation.java`
- `transformations/accesspoint/AccessViewTransformation.java`
- `transformations/accesspoint/AccessFormTransformation.java`

**Dependencies**: Task 2.2, 3.2

**Validation**: AccessPoint transformations produce equivalent output

---

### 3.6 Convert UI Transformations

**Description**: Convert UI-related ETL rules to Zeta transformations.

**Files to Convert** (26 files):
- `modules/ui/actionButton.etl`
- `modules/ui/buttonGroup.etl`
- `modules/ui/divider.etl`
- `modules/ui/icon.etl`
- `modules/ui/placeholder.etl`
- `modules/ui/textField.etl`
- `modules/ui/tabBar.etl`
- `modules/ui/container.etl`
- `modules/ui/group.etl`
- `modules/ui/column.etl`
- `modules/ui/dataField.etl`
- `modules/ui/dataColumn.etl`
- `modules/ui/operationForm.etl`
- `modules/ui/operationFormInput.etl`
- `modules/ui/operationFormOutput.etl`
- `modules/ui/operationFormTableRow.etl`
- `modules/ui/operationFormTableTableOperationCall.etl`
- `modules/ui/operationFormTableBulkOperationCall.etl`
- `modules/ui/operationFormCallOperationSelector.etl`
- `modules/ui/operationFormConfirmation.etl`
- `modules/ui/visualElement.etl`
- `modules/ui/tabular.etl`
- `modules/ui/tabularReferenceFieldButton.etl`
- `modules/ui/tabularReferenceFieldTable.etl`
- `modules/ui/tabularReferenceFieldTableAddSelector.etl`
- `modules/ui/tabularReferenceFieldLink.etl`
- `modules/ui/tabularReferenceFieldLinkSetSelector.etl`

**Deliverables**: 26 Java transformation classes in `transformations/ui/`

**Dependencies**: Task 2.3, 3.2

**Validation**: UI transformations produce equivalent output

---

### 3.7 Convert VisualElement Transformations

**Description**: Convert visual element ETL rules to Zeta transformations.

**Files to Convert**:
- `modules/visualelement/transferObjectForm.etl`
- `modules/visualelement/transferObjectTable.etl`
- `modules/visualelement/transferObjectView.etl`

**Deliverables**:
- `transformations/visualelement/TransferObjectFormTransformation.java`
- `transformations/visualelement/TransferObjectTableTransformation.java`
- `transformations/visualelement/TransferObjectViewTransformation.java`

**Dependencies**: Task 3.6

**Validation**: VisualElement transformations produce equivalent output

---

### 3.8 Create Main Transformation Orchestrator

**Description**: Create main transformation class that orchestrates all rules.

**Deliverables**:
- `Esm2UiZetaTransformation.java` - Main transformation class
- Pre/post execution hooks equivalent to ETL pre/post blocks
- Rule ordering and dependency management

**Dependencies**: Tasks 3.1-3.7

**Validation**: Full transformation executes end-to-end

---

## Phase 4: Integration and Testing

### 4.1 Add Transformation Mode to Workflow

**Description**: Integrate transformation mode selection into workflow.

**Deliverables**:
- Update `Esm2UiWork.java` to support `TransformationMode`
- Update `Esm2UiWorkParameter` with `transformationMode` parameter
- Default to ZETA, allow override to ETL or BOTH

**Dependencies**: Task 1.2, 3.8

**Validation**: Workflow can switch between ETL and Zeta

---

### 4.2 Parametrize Existing Tests

**Description**: Make existing tests run with both ETL and Zeta transformations.

**Test Files to Parametrize** (16 files):
- `Esm2UiWorkTest.java`
- `Esm2UiPageTitleTest.java`
- `Esm2UiVisualElementTest.java`
- `Esm2UiAuthenticationTest.java`
- `SimpleOrder2UiApplicationTest.java`
- `Esm2UiApplicationTest.java`
- `Esm2UiTableFilterTest.java`
- `Esm2UiPreviewTest.java`
- `Esm2UiTableTest.java`
- `Esm2UiLabelTest.java`
- `Esm2UiPageDefinitionTest.java`
- `Esm2UiDataTest.java`
- `EsmAccesspoint2UiApplicationTest.java`
- `Northwind2UiApplicationTest.java`
- `AbstractModelTest.java`
- `Esm2UiOperationsTest.java`

**Deliverables**:
- JUnit 5 `@ParameterizedTest` with `TransformationMode` parameter
- Tests run for both ETL and ZETA modes
- Base test class with mode-aware setup

**Dependencies**: Task 4.1

**Validation**: All tests pass for both transformation modes

---

### 4.3 Create Model Comparison Tests

**Description**: Add tests that compare ETL and Zeta output models.

**Deliverables**:
- `Esm2UiComparisonTest.java` - Compares full model output
- Element-by-element comparison with detailed diff reporting
- Attribute value comparison
- Reference/containment comparison

**Dependencies**: Task 4.2

**Validation**: ETL and Zeta produce structurally identical models

---

### 4.4 Add Performance Tests

**Description**: Create performance benchmarks with 10,000 element models.

**Deliverables**:
- `Esm2UiPerformanceTest.java`
- Model generator for 10,000+ elements
- Timing comparison between ETL and Zeta
- Memory usage comparison
- Report generation

**Dependencies**: Task 4.2

**Validation**: Performance tests complete; results documented

---

## Phase 5: Documentation

### 5.1 Convert AsciiDoc to Markdown

**Description**: Convert adoc files (except pages/) to markdown with mermaid diagrams.

**Files to Convert**:
- `README.adoc` -> Update existing `README.md` (merge content)
- `CONTRIBUTING.adoc` -> `CONTRIBUTING.md`
- `.github/CIFLOW.adoc` -> `.github/CIFLOW.md` (plantuml -> mermaid)
- `judo-tatami-client-workflow-maven-plugin/README.adoc` -> `README.md`

**Deliverables**:
- Markdown versions of all adoc files
- PlantUML diagrams converted to Mermaid
- Remove original adoc files (except pages/)

**Dependencies**: None (can run in parallel)

**Validation**: Markdown renders correctly; diagrams display

---

### 5.2 Document Transformation Rules

**Description**: Create documentation for all transformation rules.

**Deliverables**:
- `docs/transformation/README.md` - Overview and architecture
- `docs/transformation/rules/` - Per-domain rule documentation:
  - `namespace.md`
  - `structure.md`
  - `type.md`
  - `operation.md`
  - `accesspoint.md`
  - `ui.md`
  - `visualelement.md`
- `docs/transformation/extensions.md` - Extension method documentation
- `docs/transformation/migration.md` - ETL to Zeta migration guide

**Dependencies**: Phase 3 completion

**Validation**: Documentation is complete and accurate

---

### 5.3 Update AGENTS.md

**Description**: Update project AGENTS.md to reflect current project structure.

**Deliverables**:
- Accurate module descriptions
- Correct directory structure
- Updated transformation pipeline description
- Zeta transformation information

**Dependencies**: Phase 3 completion

**Validation**: AGENTS.md reflects actual project state

---

## Parallel Work Opportunities

The following can be worked on in parallel:

**After Phase 1**:
- Tasks 2.1, 2.2, 2.3 (extension conversions)
- Task 5.1 (adoc conversion)

**After Phase 2**:
- Tasks 3.1, 3.2, 3.3, 3.4 (independent transformation domains)

**After Task 3.2**:
- Tasks 3.5, 3.6, 3.7 (dependent transformations)

## Estimated Effort

| Phase | Tasks | Estimated Hours |
|-------|-------|-----------------|
| Phase 1: Infrastructure | 1.1-1.3 | 8-12 |
| Phase 2: Extensions | 2.1-2.3 | 16-24 |
| Phase 3: Transformations | 3.1-3.8 | 40-60 |
| Phase 4: Integration | 4.1-4.4 | 16-24 |
| Phase 5: Documentation | 5.1-5.3 | 8-12 |
| **Total** | | **88-132 hours** |

## Success Metrics

- [ ] All 64 ETL files converted to Zeta transformations
- [ ] All 38 EOL files converted to Zeta extensions
- [ ] All existing tests pass with both ETL and Zeta modes
- [ ] Model comparison shows 100% structural equivalence
- [ ] Performance tests complete with 10,000 elements
- [ ] All adoc files converted to markdown
- [ ] Transformation documentation complete
- [ ] Build passes: `mvn clean install`

## Notes

- Constraint names should use constants from `Esm2UiConstraintNames.java`
- Extension methods should use `@Cached` annotation where EOL has `@cached`
- Guard conditions should be extracted to constants
- Follow existing code patterns from `judo-tatami-base` Zeta implementations
