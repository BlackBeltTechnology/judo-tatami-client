# Proposal: Add Zeta-Based Java Transformation for ESM to UI

**Change ID**: `add-zeta-transformation`
**Status**: Draft
**Created**: 2025-12-08
**Type**: Enhancement

## Summary

Add Java-based transformation implementation using the Judo Zeta framework alongside the existing ETL (Epsilon Transformation Language) implementation. This enables dual transformation execution for validation, performance comparison, and gradual migration path from ETL to native Java transformations.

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

- Converting 64 ETL files to Zeta Java transformation rules
- Converting 38 EOL files to Zeta extension methods
- Creating `judo-tatami-esm2ui-zeta` module with Zeta transformations
- Creating `judo-tatami-client-common` module for shared code
- Parametrized tests running both ETL and Zeta transformations
- Performance comparison tests with 10,000 element models
- Transformation mode configuration in workflow
- Converting adoc files (except under `pages/`) to markdown with mermaid diagrams
- Updating documentation in README.md and docs/

### Out of Scope

- Preview transformation (`esmToUiPreview.etl`)
- OSGi integration tests changes
- Maven plugin API changes (only configuration additions)
- Validation rules (EVL)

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

Add transformation mode to workflow parameters:

```java
public enum TransformationMode {
    ZETA,    // Default - use Zeta Java transformation
    ETL,     // Use Epsilon ETL transformation
    BOTH     // Run both and compare results (for testing)
}
```

Workflow configuration:
```java
Esm2UiWork.Esm2UiWorkParameter.esm2UiWorkParameter()
    .transformationMode(TransformationMode.ZETA)  // Default
    .build();
```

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

## Risks and Mitigations

| Risk | Impact | Mitigation |
|------|--------|------------|
| Transformation output differs between ETL and Zeta | High | Comprehensive comparison tests; element-by-element verification |
| Performance regression with Zeta | Medium | Performance benchmarks with 10K elements; optimize if needed |
| EOL extension methods difficult to convert | Medium | Create extension method registry; systematic conversion |
| Circular dependencies in transformation rules | Medium | Use lazy evaluation and proper rule ordering |
| Breaking existing workflow integrations | High | Add mode parameter with ETL as fallback |

## Clarifications (Resolved)

1. **Test Coverage**: All 16 existing test files will be parametrized to run with both ETL and Zeta modes.

2. **Performance Baseline**: No specific performance requirement - just measure and report the difference between ETL and Zeta.

3. **Common Module Scope**: 
   - `TransformationMode` is already available in `judo-tatami-core` - will reuse it
   - Create `judo-tatami-client-utils` module containing:
     - `ModelComparator` - for comparing transformation outputs
     - `ComparisonResult` - for representing comparison outcomes

4. **Documentation Format**: Per-domain documentation in `docs/transformation/rules/` (e.g., `namespace.md`, `structure.md`, `type.md`, etc.)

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

### New Modules

```
judo-tatami-client/
  judo-tatami-client-utils/            # NEW - utility classes
    src/main/java/
      hu/blackbelt/judo/tatami/client/utils/
        ModelComparator.java
        ComparisonResult.java
        
  judo-tatami-esm2ui/                  # MODIFIED
    src/main/java/
      hu/blackbelt/judo/tatami/esm2ui/
        zeta/                           # NEW - Zeta transformations
          Esm2UiZetaTransformation.java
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
