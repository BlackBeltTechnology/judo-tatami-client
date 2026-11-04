# Zeta Transformation Specification

## ADDED Requirements

### Requirement: Zeta-Based ESM to UI Transformation

The system SHALL provide a Java-based ESM to UI transformation implementation using the Judo Zeta framework that produces functionally equivalent output to the existing ETL implementation.

The Zeta transformation MUST:
- Convert all 64 ETL transformation rules to Java `@TransformRule` classes
- Convert all 38 EOL extension operations to Java `@ExtensionMethod` classes
- Produce structurally identical UI models compared to ETL transformation
- Support caching via `@Cached` annotation for extension methods

#### Scenario: Execute Zeta transformation on Northwind model

**Given** the Northwind ESM model is loaded
**And** transformation mode is set to ZETA
**When** the ESM to UI transformation is executed
**Then** a valid UI model is produced
**And** the UI model contains all expected Application, NavigationController, and PageDefinition elements
**And** all transfer object types are correctly mapped to ClassType elements

#### Scenario: Zeta produces equivalent output to ETL

**Given** the Northwind ESM model is loaded
**When** both ETL and Zeta transformations are executed on the same model
**Then** the resulting UI models are structurally equivalent
**And** all element names match between ETL and Zeta outputs
**And** all attribute values match between ETL and Zeta outputs
**And** all containment references match between ETL and Zeta outputs

---

### Requirement: Transformation Mode Configuration

The system SHALL allow configuration of transformation mode via workflow parameters, supporting ZETA, ETL, and BOTH modes.

The transformation mode:
- MUST default to ZETA when not explicitly specified
- MUST support override to ETL for backwards compatibility
- MUST support BOTH mode for comparison testing

#### Scenario: Default transformation mode is Zeta

**Given** no transformation mode is explicitly configured
**When** the Esm2UiWork is created with default parameters
**Then** the transformation mode is ZETA

#### Scenario: Override transformation mode to ETL

**Given** a workflow configuration
**When** transformation mode is set to ETL
**Then** the ETL transformation engine is used
**And** no Zeta transformation code is executed

#### Scenario: Run both transformations for comparison

**Given** a workflow configuration
**When** transformation mode is set to BOTH
**Then** both ETL and Zeta transformations are executed
**And** the results are compared for equivalence
**And** any differences are logged as warnings

---

### Requirement: Extension Method Conversion

The system SHALL convert all EOL extension operations to Zeta `@ExtensionMethod` classes with equivalent functionality.

Extension methods MUST:
- Preserve the `@Cached` behavior from EOL `@cached` operations
- Maintain the same method signatures and return types
- Support all existing EOL operations used in transformations

#### Scenario: Cached extension method caches results

**Given** an extension method marked with `@Cached`
**When** the method is called multiple times with the same element
**Then** the method body executes only once
**And** subsequent calls return the cached result

#### Scenario: Extension methods available in transformations

**Given** extension methods are registered in the ExtensionMethodRegistry
**When** a transformation rule invokes an extension method
**Then** the extension method is correctly resolved
**And** the method executes with the source element as `self` parameter

---

### Requirement: Constraint Name Constants

The system SHALL define all transformation rule names as constants in a dedicated class to enable type-safe references and refactoring.

#### Scenario: Transformation rule uses constant name

**Given** a transformation rule class
**When** the `@TransformRule` annotation is applied
**Then** the name attribute references a constant from `Esm2UiConstraintNames`
**And** the constant value matches the expected rule name

---

### Requirement: Utils Module for Comparison Utilities

The system SHALL provide a `judo-tatami-client-utils` module containing utility classes for transformation comparison.

**Note**: `TransformationMode` is already available in `judo-tatami-core` and will be reused.

The utils module MUST include:
- `ModelComparator` for comparing transformation outputs
- `ComparisonResult` for representing comparison outcomes

#### Scenario: Utils module is available as dependency

**Given** the `judo-tatami-client-utils` module
**When** it is added as a Maven dependency
**Then** `ModelComparator` class is accessible
**And** `ComparisonResult` class is accessible

#### Scenario: TransformationMode from tatami-core is used

**Given** the `judo-tatami-core` dependency
**When** transformation mode configuration is needed
**Then** `TransformationMode` enum from `judo-tatami-core` is used
**And** no duplicate enum is created in client modules

---

### Requirement: Parametrized Test Execution

The system SHALL support running all 16 existing test files with both ETL and Zeta transformation modes using JUnit 5 parametrized tests.

Test files to parametrize:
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

#### Scenario: Test runs with both transformation modes

**Given** a test class extending `AbstractEsm2UiTest`
**And** the test is annotated with `@ParameterizedTest` and `@EnumSource(TransformationMode.class)`
**When** the test suite is executed
**Then** the test runs once with ETL mode
**And** the test runs once with ZETA mode
**And** both executions pass

#### Scenario: All 16 test files are parametrized

**Given** the 16 existing test files in `judo-tatami-esm2ui`
**When** the test refactoring is complete
**Then** all 16 test files use `@ParameterizedTest` with `TransformationMode`
**And** the total test count doubles (one run per mode)

---

### Requirement: Performance Benchmark Test

The system SHALL provide a performance test that measures and reports ETL and Zeta transformation performance with large models.

**Note**: No specific performance requirement - the goal is to measure and report the difference, not to enforce a specific threshold.

#### Scenario: Performance test with 10000 elements

**Given** a generated ESM model with 10000 elements
**When** both ETL and Zeta transformations are executed
**Then** the execution times are measured in milliseconds
**And** both transformations complete successfully
**And** the results are logged/reported for comparison
**And** memory usage is optionally measured

#### Scenario: Performance report is generated

**Given** the performance test has completed
**When** results are collected
**Then** a report shows ETL execution time
**And** the report shows Zeta execution time
**And** the report shows the ratio between them

---

### Requirement: Documentation Conversion

The system SHALL convert all AsciiDoc files (except those under `pages/` directory) to Markdown format with Mermaid diagrams replacing PlantUML.

#### Scenario: AsciiDoc file converted to Markdown

**Given** an AsciiDoc file `README.adoc`
**When** the conversion is performed
**Then** a Markdown file `README.md` is created
**And** the content is equivalent to the original
**And** any PlantUML diagrams are converted to Mermaid syntax

#### Scenario: Pages directory excluded from conversion

**Given** AsciiDoc files under `pages/` directory
**When** the documentation conversion is performed
**Then** files under `pages/` are not modified
**And** they remain in AsciiDoc format

---

### Requirement: Transformation Rule Documentation

The system SHALL provide documentation for all transformation rules in the `docs/transformation/` directory.

#### Scenario: Transformation documentation exists

**Given** the Zeta transformation implementation is complete
**When** a developer looks for transformation documentation
**Then** `docs/transformation/README.md` provides an overview
**And** `docs/transformation/rules/` contains domain-specific documentation
**And** each transformation domain has a corresponding markdown file

---

## MODIFIED Requirements

### Requirement: Esm2UiWork Workflow Integration

The existing `Esm2UiWork` class SHALL be modified to support transformation mode selection.

The modification MUST:
- Add `transformationMode` parameter to `Esm2UiWorkParameter`
- Implement mode switching logic in `execute()` method
- Maintain backward compatibility with existing callers

#### Scenario: Existing workflow without mode parameter still works

**Given** existing code that creates `Esm2UiWork` without transformation mode
**When** the workflow is executed
**Then** it uses the default ZETA mode
**And** no compilation errors occur in existing code

---

### Requirement: Maven Dependency Updates

The project pom.xml SHALL be modified to include Zeta framework dependencies and updated versions.

#### Scenario: Zeta dependencies available

**Given** the updated pom.xml
**When** Maven dependency resolution is performed
**Then** `zeta-annotations` artifact is resolved at version `1.0.0.20251207_081454_0779b890_develop`
**And** `transformation-core` artifact is resolved
**And** `zeta-common` artifact is resolved

#### Scenario: Updated base and core versions

**Given** the updated pom.xml
**When** Maven dependency resolution is performed
**Then** `judo-tatami-base` version is `1.1.6.20251208_092504_0652136e_feature_JNG_6349_AddZetaValidatiob`
**And** `judo-tatami-core` version is `1.1.4.20251207_225415_d638a064_feature_JNG_6349_AddZetaValidatiob`
