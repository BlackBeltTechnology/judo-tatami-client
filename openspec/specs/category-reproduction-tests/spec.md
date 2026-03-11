## ADDED Requirements

### Requirement: Purpose-Built Minimal ESM Test Models

Each problem group SHALL have a dedicated minimal ESM test model built programmatically using the builder API. The model MUST contain only the elements needed to trigger the specific ETL/Zeta difference pattern.

#### Scenario: Minimal model triggers the target rule chain

- **WHEN** a test model is built for a specific problem group (e.g., DIFF-001)
- **THEN** the model contains only the ESM elements required to trigger the relevant transformation rules (e.g., ActorType + EntityType + RelationFeature + TabularReferenceField + View for DIFF-001)
- **AND** both ETL and Zeta transformations complete without unrelated errors

#### Scenario: Overlapping problem groups share model builders

- **WHEN** two problem groups require the same ESM structure (e.g., DIFF-002 and CAT-4 both need OperationForm with Table)
- **THEN** they share a `TestModelBuilders` method rather than duplicating model setup
- **AND** each test makes its own specific assertions on the shared model output

#### Scenario: Model builder is self-contained

- **WHEN** a `TestModelBuilders.buildXxxModel()` method is called
- **THEN** it returns a complete ESM model that can be transformed without external dependencies
- **AND** the model includes all required types, entities, transfer objects, views/forms/tables, and actor type

---

### Requirement: Isolated Category Reproduction Tests

The test suite SHALL contain DUAL tests that reproduce each documented ETL/Zeta difference category from `docs/ETL_ZETA_DIFFERENCES.md`. Each test builds a purpose-built minimal ESM model, runs both ETL and Zeta, and verifies the expected difference is present.

#### Scenario: Runtime diff DIFF-001 reproduced

- **WHEN** the DIFF-001 reproduction test builds a tabular reference field link model and runs dual transformation
- **THEN** it detects that `TabularReferenceFieldLinkViewAction.targetPageDefinition` is null in Zeta but set in ETL
- **AND** the test documents the specific RelationFeature source element involved

#### Scenario: Runtime diff DIFF-002 reproduced

- **WHEN** the DIFF-002 reproduction test builds an operation form table model and runs dual transformation
- **THEN** it detects orphan `ParameterlessCallOperationActionDefinition` elements at resource root in Zeta but not in ETL

#### Scenario: Body logic category reproduced

- **WHEN** a BODY-N reproduction test runs (for N in 1..11)
- **THEN** it builds a minimal model targeting that category's trigger pattern
- **AND** it runs both ETL and Zeta on the model
- **AND** it verifies the expected difference pattern is present (e.g., BODY-1 finds inline-created duplicates, BODY-2 finds missing properties)

#### Scenario: Annotation category reproduced

- **WHEN** a CAT-N reproduction test runs (for N in 1..6)
- **THEN** it builds a minimal model targeting that category's trigger pattern
- **AND** it verifies the annotation difference manifests as a structural or behavioral difference in the output model
- **AND** categories that cannot be reproduced with a minimal model are marked as `@Disabled("Requires complex model - tested via Esm2UiCorrectnessTest")`

---

### Requirement: TDD Workflow with DUAL Tests

DUAL tests SHALL follow strict TDD (Test-Driven Development): write a failing test first, then fix the transformation code to make it pass. The DUAL test asserting ETL == Zeta IS the acceptance criterion.

#### Scenario: RED phase — test fails before fix

- **WHEN** a new DUAL test is created for a problem group
- **THEN** it asserts that ETL and Zeta outputs are strictly identical using `ModelComparator` with `ComparisonMode.STRICT` (all non-derived attributes, all references) AND `judo.test.comparison.xmiIds=true` (XMI ID comparison enabled)
- **AND** the test FAILS because the known difference exists
- **AND** the failure message describes the specific difference at attribute/reference level (e.g., "targetPageDefinition: null in Zeta, set in ETL")

#### Scenario: GREEN phase — test passes after fix

- **WHEN** the Zeta transformation code is fixed for that problem group (preferred — apply Zeta fixes if they don't break compatibility; only fix ETL when its behavior is clearly a bug)
- **THEN** the DUAL test passes (ETL and Zeta outputs match)
- **AND** the `@Disabled` annotation is removed
- **AND** Zeta matches ETL's rule-by-rule execution ordering

#### Scenario: REFACTOR phase — no regressions

- **WHEN** a fix is applied and the target DUAL test passes
- **THEN** all other DUAL tests still pass (or remain `@Disabled` if unfixed)
- **AND** `Esm2UiCorrectnessTest` on all models still passes

#### Scenario: Unfixed tests are @Disabled with description

- **WHEN** a DUAL test has been written but the fix is not yet applied
- **THEN** the test is annotated with `@Disabled("Known difference: <ID> — awaiting fix")`
- **AND** CI stays green while the problem is documented as a pending test

---

### Requirement: Test Categorization via JUnit Tags

All category reproduction tests SHALL be tagged with JUnit 5 `@Tag` annotations for selective execution.

#### Scenario: Run only runtime diff tests

- **WHEN** tests are executed with `--include-tag runtime-diff`
- **THEN** only DIFF-001 and DIFF-002 tests execute

#### Scenario: Run only body logic tests

- **WHEN** tests are executed with `--include-tag body-logic`
- **THEN** only BODY-1 through BODY-11 tests execute

#### Scenario: Run only annotation tests

- **WHEN** tests are executed with `--include-tag annotation-diff`
- **THEN** only CAT-1 through CAT-6 tests execute

#### Scenario: Run concurrency test

- **WHEN** tests are executed with `--include-tag concurrency`
- **THEN** only the sequential vs parallel comparison test executes
