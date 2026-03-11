# Proposal: Comprehensive Zeta Java Transformation Integration for ESM to UI

**Change ID**: `add-zeta-transformation`
**Status**: Draft
**Created**: 2025-12-08
**Updated**: 2025-12-22
**Type**: Enhancement

## Summary

Add Java-based transformation implementation using the Judo Zeta framework alongside the existing ETL (Epsilon Transformation Language) implementation. This enables dual transformation execution for validation, performance comparison, and gradual migration path from ETL to native Java transformations. This proposal includes comprehensive testing infrastructure, performance benchmarking with realistic models, documentation migration from AsciiDoc to Markdown, and OSGi/Karaf integration.

## Motivation

The current ESM to UI transformation is implemented in ETL (Epsilon Transformation Language), which has several limitations:

1. **Limited IDE Support**: ETL files lack proper IDE tooling (autocomplete, refactoring, debugging)
2. **Runtime Interpretation**: ETL is interpreted at runtime, adding overhead
3. **Testing Complexity**: ETL transformations are harder to unit test in isolation
4. **Type Safety**: ETL is dynamically typed, errors are caught at runtime
5. **Maintenance Burden**: DSL expertise required for maintenance

The Judo Zeta framework (available at `/Users/robson/Project/judo-ng/runtime/judo-zeta`) provides annotation-based Java transformation that addresses these issues:

- **Compile-time type safety** - Errors caught early
- **Full IDE support** - Autocomplete, refactoring, debugging
- **Native Java testing** - Standard JUnit tests
- **Performance** - No interpretation overhead, automatic parallelization
- **Maintainability** - Familiar Java code

## Goals

1. **Dual Transformation Support**: Keep both ETL and Zeta transformations running in parallel
2. **Parametrized Testing**: Run all existing tests with both ETL and Zeta transformations
3. **Result Comparison**: Compare model structure and data between ETL and Zeta outputs
4. **Performance Benchmarking**: Add performance tests to compare ETL vs Zeta (10,000 elements)
5. **Transformation Mode Selection**: Allow workflow/parameters to switch between ETL/Zeta (default: Zeta)
6. **Common Module**: Create shared code module for future extraction
7. **Documentation**: Document all transformation rules in `docs/transformation/`
8. **EOL Extension Handling**: Convert EOL extension methods to Zeta `@ExtensionMethod`

## Non-Goals

- Removing ETL support (both will coexist)
- Changing transformation semantics (Zeta must produce identical results)
- Migrating validation rules (focus is on transformations)
- Breaking existing API contracts

## Scope

### In Scope

1. **Zeta Transformation Implementation**
   - Converting 64 ETL files to Zeta Java transformation rules
   - Converting 38 EOL files to Zeta extension methods
   - Integrating Zeta transformations into `judo-tatami-esm2ui` module (not creating separate module)
   - Using `judo-tatami-client-utils` as common module for shared code (already exists)

2. **Dual Transformation Testing Infrastructure**
   - Parametrized tests running both ETL and Zeta transformations
   - Model comparison infrastructure using `ModelComparator`
   - Abstract base class `AbstractDualTransformationTest` for all transformation tests
   - All 26 existing test files converted to parametrized dual-mode tests

3. **Performance Testing**
   - Performance benchmarks with realistic model characteristics extracted from rackinspect model
   - Test model generator creating models programmatically (not using rackinspect directly)
   - Comparison of ETL vs Zeta performance with 10,000+ element models
   - Performance metrics capturing: execution time, memory usage, throughput

4. **Transformation Mode Configuration**
   - Configurable transformation mode via workflow parameters (default: Zeta)
   - Support for ETL, ZETA, and BOTH modes
   - Runtime mode switching capability

5. **Documentation Migration**
   - Convert all AsciiDoc files (except under `pages/` directory) to Markdown
   - Convert PlantUML diagrams to Mermaid format
   - Document all transformation rules in `docs/transformation/` directory
   - Update README.md and all documentation with Zeta information

6. **Build and Dependency Management**
   - Update Maven POM dependencies to include Zeta framework
   - Configure OSGi bundle exports for Zeta transformation packages
   - Ensure proper dependency version management

7. **Constraint Name Constants**
   - Define all constraint names as constants for referencing in transformations
   - Ensure consistent naming between ETL and Zeta implementations

8. **EOL Extension Handling**
   - Convert all EOL extension methods to Zeta `@ExtensionMethod` annotated classes
   - Maintain functional equivalence with original EOL operations

### Out of Scope

- Preview transformation (`esmToUiPreview.etl` and `pageDefinitionForPreview.etl`)
- Maven plugin API breaking changes (only configuration additions)
- Validation rules migration (focus is on transformations only - converting .etl files)
- Using rackinspect model directly in tests (will create synthetic models with similar characteristics)
- OSGi/Karaf integration tests (no osgi-itest module in this project)

## Dependencies

### Version Updates Required

Update the following versions in `pom.xml`:

| Dependency | Current | New Version |
|------------|---------|-------------|
| judo-zeta | (none) | 1.0.0.20251207_081454_0779b890_develop |
| judo-tatami-base | (current) | 1.1.6.20251208_092504_0652136e_feature_JNG_6349_AddZetaValidatiob |
| judo-tatami-core | (current) | 1.1.4.20251207_225415_d638a064_feature_JNG_6349_AddZetaValidatiob |

### External Dependencies

- Judo Zeta Framework (`/Users/robson/Project/judo-ng/runtime/judo-zeta`)
  - `zeta-annotations` - Transformation annotations
  - `transformation-core` - Transformation execution engine
  - `zeta-common` - Shared utilities
- All metamodels from `/Users/robson/Project/judo-ng/models`
  - ESM metamodel (`judo-meta-esm`)
  - UI metamodel (`judo-meta-ui`)

## Technical Approach

### Transformation Architecture

The Zeta transformation will mirror the ETL structure:

```
ETL Structure:                          Zeta Structure:
esmToUi.etl                            Esm2UiTransformation.java
  modules/                               transformations/
    namespace/                             namespace/
      annotation.etl          ->           AnnotationTransformation.java
      mimeType.etl            ->           MimeTypeTransformation.java
    structure/                             structure/
      class.etl               ->           ClassTransformation.java
      ...                                  ...
  operations/                            extensions/
    esm/                                   esm/
      structure/                             structure/
        class.eol             ->             EsmClassExtensions.java
```

### Transformation Mode Configuration

Use existing `TransformationMode` enum from `judo-tatami-core`:

```java
// Already defined in hu.blackbelt.judo.tatami.core.TransformationMode
public enum TransformationMode {
    ETL,     // Use Epsilon ETL transformation
    ZETA     // Use Zeta Java transformation (DEFAULT for this project)
}
```

Workflow configuration:
```java
Esm2UiWork.Esm2UiWorkParameter.esm2UiWorkParameter()
    .transformationMode(TransformationMode.ZETA)  // Default to ZETA
    .build();
```

**Important**: While `TransformationMode.DEFAULT` is currently ETL in tatami-core, we will default to ZETA in the client workflow configuration.

### Constraint Name Constants

All constraint names used in transformations will be defined as constants:

```java
public final class Esm2UiConstraintNames {
    public static final String CLASS_TYPE_MUST_HAVE_NAME = "ClassTypeMustHaveName";
    public static final String RELATION_TARGET_MUST_BE_TRANSFER_OBJECT = "RelationTargetMustBeTransferObject";
    // ... more constants
}
```

### EOL to Extension Method Conversion

EOL operations will be converted to Zeta extension methods:

```
// EOL (class.eol)
@cached
operation ESM!esm::structure::Class fqName() : String {
    return self.namespaceElementFqName();
}

// Zeta Java
@ExtensionMethod(Class.class)
public class EsmClassExtensions {
    
    @Cached
    public String fqName(Class self) {
        return EsmNamespaceElementExtensions.namespaceElementFqName(self);
    }
}
```

## OSGi Bundle Configuration

The `judo-tatami-esm2ui` module will export Zeta transformation packages in its Maven bundle plugin configuration:

```xml
<Export-Package>
    hu.blackbelt.judo.tatami.esm2ui.*;version=${project.version},
    hu.blackbelt.judo.tatami.esm2ui.zeta.*;version=${project.version}
</Export-Package>

<Import-Package>
    hu.blackbelt.judo.zeta.annotations;version="[1.0,2)",
    hu.blackbelt.judo.zeta.common;version="[1.0,2)",
    hu.blackbelt.judo.zeta.transformation.core;version="[1.0,2)",
    ${osgi-default-import},
    *
</Import-Package>
```

**Note**: No separate Karaf/OSGi integration tests are included as there is no `osgi-itest` module in this project.

## Performance Testing Strategy

### Rackinspect Model Characteristics

The performance tests will use a synthetic model generator that creates models with characteristics similar to the rackinspect application model located at `/Users/robson/Project/rackinspect/application/model/target/generated-resources/model/`.

Key characteristics to replicate:
- **Model Size**: Large model with 10,000+ elements
- **Entity Distribution**: Realistic mix of entity types, transfer objects, relations
- **Relationship Complexity**: Various cardinalities (1-1, 1-N, N-N)
- **Attribute Diversity**: Mix of primitive types, enumerations, measured types
- **Operation Complexity**: CRUD operations, custom operations, data type operations
- **Access Points**: Multiple actor types with various access rights
- **UI Elements**: Rich UI structure with forms, tables, views, actions

### Performance Test Implementation

```java
public class Esm2UiPerformanceTest {

    @Test
    void testLargeModelPerformance() {
        // Generate synthetic model with rackinspect characteristics
        EsmModel largeModel = TestModelGenerator.generateLargeModel(
            entities: 500,
            transferObjects: 1000,
            relations: 2000,
            operations: 1500,
            uiElements: 5000  // Total ~10,000 elements
        );

        // Measure ETL transformation
        PerformanceMetrics etlMetrics = measureTransformation(
            largeModel, TransformationType.ETL
        );

        // Measure Zeta transformation
        PerformanceMetrics zetaMetrics = measureTransformation(
            largeModel, TransformationType.ZETA
        );

        // Compare and report
        comparePerformance(etlMetrics, zetaMetrics);
    }
}
```

### Performance Metrics

The following metrics will be captured:
- **Execution Time**: Total transformation duration
- **Memory Usage**: Peak memory consumption
- **Throughput**: Elements processed per second
- **Initialization Time**: Framework startup overhead
- **Rule Execution Time**: Individual rule performance (Zeta only)

### Expected Outcomes

Based on judo-tatami-base experience:
- Zeta transformations expected to be 2-5x faster than ETL for large models
- Lower memory footprint due to streaming processing in Zeta
- Consistent performance across multiple runs (no JIT warm-up needed)

## Risks and Mitigations

| Risk | Impact | Mitigation |
|------|--------|------------|
| Transformation output differs between ETL and Zeta | High | Comprehensive comparison tests; element-by-element verification using ModelComparator |
| Performance regression with Zeta | Medium | Performance benchmarks with 10K elements; optimize if needed; learn from tatami-base optimizations |
| EOL extension methods difficult to convert | Medium | Create extension method registry; systematic conversion; reference tatami-base patterns |
| Circular dependencies in transformation rules | Medium | Use lazy evaluation and proper rule ordering; leverage Zeta's dependency resolution |
| Breaking existing workflow integrations | High | Add mode parameter with ETL as fallback; maintain API compatibility |
| Rackinspect model characteristics not representative | Low | Validate with real-world models; adjust synthetic generator as needed |
| Documentation conversion loses information | Low | Careful review of converted docs; preserve all technical details |
| TransformationMode enum confusion | Low | Clear documentation that TransformationMode from tatami-core is reused for both workflow and tests |

## Implementation Considerations

### Reference Implementation

This proposal leverages lessons learned from judo-tatami-base project where Zeta transformations have been successfully implemented for:
- PSM to ASM transformation
- ASM to RDBMS transformation
- RDBMS to Liquibase transformation
- ASM to Keycloak transformation
- PSM to Measure transformation

Key patterns to follow from judo-tatami-base:
1. **TransformationRegistry Pattern**: Register all transformation rules in a central registry
2. **TransformationExecutor**: Use Zeta's built-in executor for rule execution
3. **AbstractDualTransformationTest**: Base class for parametrized tests
4. **ModelComparator**: Deep comparison of model structures
5. **Extension Method Registry**: Centralized registry for EOL operation equivalents

### AGENTS.md Adaptation

The `AGENTS.md` file copied from judo-tatami-base will be adapted for judo-tatami-client context:
- Update project structure to reflect client modules (esm2ui, ui-validation, workflow)
- Document ESM to UI transformation specifics
- Update metamodel references (ESM, UI instead of PSM, ASM, RDBMS)
- Adjust build commands and Maven profiles
- Update test patterns for client-specific scenarios

### Constraint Name Constants

All constraint names will be centralized in `Esm2UiConstraintNames.java`:
```java
public final class Esm2UiConstraintNames {
    // Namespace constraints
    public static final String ANNOTATION_MUST_HAVE_NAME = "AnnotationMustHaveName";

    // Structure constraints
    public static final String CLASS_MUST_HAVE_NAME = "ClassMustHaveName";
    public static final String RELATION_TARGET_MUST_BE_VALID = "RelationTargetMustBeValid";

    // Operation constraints
    public static final String OPERATION_MUST_HAVE_RETURN_TYPE = "OperationMustHaveReturnType";

    // ... more constants
}
```

These constants will be used in transformation rules for error messages, validation references, and traceability.

## Clarifications and Decisions

1. **Test Coverage**: All 26 existing Java JUnit test files will be converted to extend `AbstractDualTransformationTest` and run with both ETL and Zeta modes. These tests verify the transformation of .etl files.

2. **Performance Baseline**: No specific performance SLA - measure and report the difference between ETL and Zeta. Document findings in `docs/transformation/performance.md`.

3. **TransformationMode Enum**:
   - Reuse existing `TransformationMode` enum from `judo-tatami-core` for both workflow configuration AND test parametrization
   - No need to create separate `TransformationType` enum
   - Default to ZETA mode in client workflow (override tatami-core's ETL default)

4. **Common Module Scope**:
   - Enhance existing `judo-tatami-client-utils` module (not creating new module)
   - Add utilities:
     - `ModelComparator` - for deep comparison of transformation outputs
     - `ComparisonResult` - for representing comparison outcomes
     - `TestModelGenerator` - for generating synthetic test models
     - `AbstractDualTransformationTest` - base class for parametrized tests

5. **Documentation Format**:
   - Per-domain documentation in `docs/transformation/rules/`
   - Each domain gets its own markdown file (namespace.md, structure.md, type.md, operation.md, accesspoint.md, ui.md, visualelement.md)
   - Include ETL-to-Zeta mapping tables in each file

6. **Rackinspect Model Usage**:
   - Do NOT use rackinspect model directly in tests
   - Extract characteristics from `/Users/robson/Project/rackinspect/application/model/target/generated-resources/model/`
   - Create synthetic model generator that produces models with similar complexity
   - Ensure test models are self-contained and reproducible

7. **AsciiDoc Conversion**:
   - Convert all `.adoc` files EXCEPT those under `pages/` directories
   - Convert PlantUML diagrams to Mermaid format
   - Preserve all technical content during conversion
   - Update all cross-references after conversion

## Success Criteria

1. All existing tests pass with both ETL and Zeta transformation modes
2. Model comparison between ETL and Zeta outputs shows 100% structural equivalence
3. Performance tests complete successfully with 10,000 element models
4. Transformation mode is configurable via workflow parameters (default: Zeta)
5. All adoc files (except pages/) converted to markdown with mermaid diagrams
6. Transformation rules documented in `docs/transformation/`
7. Build passes: `mvn clean install`

## Alternatives Considered

### 1. Full Migration to Zeta (Remove ETL)

**Pros**: Simpler codebase, single transformation implementation
**Cons**: High risk, no fallback, big-bang migration
**Decision**: Rejected - too risky without validation period

### 2. Keep ETL Only

**Pros**: No migration effort, proven stability
**Cons**: Misses benefits of Java-based transformation, ongoing DSL maintenance
**Decision**: Rejected - long-term maintenance concerns

### 3. Gradual Migration (One Module at a Time)

**Pros**: Lower risk per change, easier validation
**Cons**: Longer timeline, parallel maintenance burden
**Decision**: This proposal implements gradual approach with dual support

## Module Structure

### Enhanced Modules

```
judo-tatami-client/
  judo-tatami-client-utils/            # ENHANCED - add ModelComparator utilities
    src/main/java/
      hu/blackbelt/judo/tatami/client/utils/
        ModelComparator.java           # NEW - Compare transformation outputs
        ComparisonResult.java          # NEW - Comparison result representation
        TestModelGenerator.java        # NEW - Generate synthetic test models

  judo-tatami-esm2ui/                  # ENHANCED
    src/main/java/
      hu/blackbelt/judo/tatami/esm2ui/
        zeta/                           # NEW - Zeta transformations
          Esm2UiZetaTransformation.java # Main Zeta transformation entry point
          Esm2UiConstraintNames.java   # Constraint name constants
          transformations/              # Transformation rule classes
            namespace/
              AnnotationTransformation.java
              MimeTypeTransformation.java
            structure/
              ClassTransformation.java
              DataFeatureTransformation.java
              RelationFeatureTransformation.java
              RelationFeatureTableTransformation.java
            operation/
              OperationTransformation.java
              ParameterTransformation.java
            type/
              BinaryTypeTransformation.java
              BooleanTypeTransformation.java
              DataTypeTransformation.java
              DateTypeTransformation.java
              EnumerationTypeTransformation.java
              MeasuredTypeTransformation.java
              NumericTypeTransformation.java
              PasswordTypeTransformation.java
              StringTypeTransformation.java
              TimeTypeTransformation.java
              TimestampTypeTransformation.java
            accesspoint/
              AccessTransformation.java
              AccessFormTransformation.java
              AccessTableTransformation.java
              AccessViewTransformation.java
              ActorTypeTransformation.java
              ClaimTransformation.java
              DataTypeOperationTransformation.java
            ui/
              ActionButtonTransformation.java
              ButtonGroupTransformation.java
              ColumnTransformation.java
              ContainerTransformation.java
              DataColumnTransformation.java
              DataFieldTransformation.java
              DividerTransformation.java
              GroupTransformation.java
              IconTransformation.java
              OperationFormTransformation.java
              OperationFormConfirmationTransformation.java
              OperationFormInputTransformation.java
              OperationFormOutputTransformation.java
              OperationFormTableTransformation.java
              PlaceholderTransformation.java
              TabBarTransformation.java
              TabularTransformation.java
              TabularReferenceFieldTransformation.java
              TextFieldTransformation.java
              VisualElementTransformation.java
            visualelement/
              TransferObjectFormTransformation.java
              TransferObjectTableTransformation.java
              TransferObjectViewTransformation.java
          extensions/                   # Extension method classes
            esm/
              EsmAccessExtensions.java
              EsmActorTypeExtensions.java
              EsmClassExtensions.java
              EsmDataFeatureExtensions.java
              EsmNamespaceElementExtensions.java
              EsmOperationExtensions.java
              EsmPrimitiveExtensions.java
              EsmReferenceTypedElementExtensions.java
              EsmRelationFeatureExtensions.java
              EsmUiContainerExtensions.java
              EsmUiDataColumnExtensions.java
              EsmUiDataFieldExtensions.java
              EsmUiDialogSizeExtensions.java
              EsmUiFilterOperationTypeExtensions.java
              EsmUiOperationFormExtensions.java
              EsmUiPlacementExtensions.java
              EsmUiTabularExtensions.java
              EsmUiTabularReferenceFieldExtensions.java
              EsmUiVisualElementExtensions.java
            ui/
              UiActionDefinitionExtensions.java
              UiApplicationExtensions.java
              UiLabeledElementExtensions.java
              UiNamedElementExtensions.java
              UiNavigationControllerExtensions.java
              UiPageContainerExtensions.java
              UiPageDefinitionExtensions.java
              UiVisualElementExtensions.java
            TransformationUtilsExtensions.java
            IdExtensions.java
    src/test/java/
      hu/blackbelt/judo/tatami/esm2ui/
        AbstractDualTransformationTest.java  # NEW - Base class for dual tests
        Esm2UiPerformanceTest.java           # NEW - Performance benchmarks
        # All existing tests converted to extend AbstractDualTransformationTest

  docs/                                # NEW - Documentation directory
    transformation/
      README.md                        # Transformation overview
      rules/
        namespace.md                   # Namespace transformation rules
        structure.md                   # Structure transformation rules
        operation.md                   # Operation transformation rules
        type.md                        # Type transformation rules
        accesspoint.md                 # Access point transformation rules
        ui.md                          # UI element transformation rules
        visualelement.md               # Visual element transformation rules
      migration.md                     # ETL to Zeta migration guide
      performance.md                   # Performance benchmarking results

  osgi-itest/                          # ENHANCED
    src/test/resources/
      test-features.xml                # MODIFIED - Add Zeta bundles
```

## Documentation Updates

### Files to Convert (adoc to markdown)

- `README.adoc` -> `README.md` (update existing)
- `CONTRIBUTING.adoc` -> `CONTRIBUTING.md`
- `.github/CIFLOW.adoc` -> `.github/CIFLOW.md` (plantuml -> mermaid)
- `judo-tatami-client-workflow-maven-plugin/README.adoc` -> `README.md`

### New Documentation

- `docs/transformation/README.md` - Transformation overview
- `docs/transformation/rules/` - Individual rule documentation
- `docs/transformation/migration.md` - ETL to Zeta migration guide

## References

- Judo Zeta Framework: `/Users/robson/Project/judo-ng/runtime/judo-zeta`
- Zeta Documentation: `/Users/robson/Project/judo-ng/runtime/judo-zeta/docs/`
- Existing ETL: `/Users/robson/Project/judo-ng/runtime/judo-tatami-client/judo-tatami-esm2ui/src/main/epsilon/`
