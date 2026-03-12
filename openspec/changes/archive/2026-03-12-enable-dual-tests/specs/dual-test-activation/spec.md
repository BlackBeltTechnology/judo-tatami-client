## ADDED Requirements

### Requirement: Runtime diff dual tests are enabled
The runtime diff dual tests (DIFF-001, DIFF-002) in `Esm2UiRuntimeDiffTest` SHALL run without `@Disabled` and MUST pass, confirming ETL/ZETA equivalence on minimal models targeting targetPageDefinition and orphan ActionDefinition patterns.

#### Scenario: DIFF-001 targetPageDefinition equivalence
- **WHEN** `Esm2UiRuntimeDiffTest.testDiff001_targetPageDefinitionNull` runs with the tabular reference field link model
- **THEN** ETL and ZETA outputs are EQUIVALENT in STRICT comparison mode

#### Scenario: DIFF-002 orphan ActionDefinitions equivalence
- **WHEN** `Esm2UiRuntimeDiffTest.testDiff002_orphanActionDefinitions` runs with the operation form table model
- **THEN** ETL and ZETA outputs are EQUIVALENT in STRICT comparison mode

### Requirement: Annotation diff dual tests are enabled
The annotation diff dual tests (CAT-1 through CAT-6) in `Esm2UiAnnotationDiffTest` SHALL run without `@Disabled` and MUST pass, confirming ETL/ZETA equivalence on minimal models targeting greedy, extends, discriminated, detached, missing rules, and annotation mismatch patterns.

#### Scenario: CAT-1 extra greedy equivalence
- **WHEN** `Esm2UiAnnotationDiffTest.testCat01_extraGreedy` runs with the data type attribute model
- **THEN** ETL and ZETA outputs are EQUIVALENT in STRICT comparison mode

#### Scenario: CAT-2 missing extends equivalence
- **WHEN** `Esm2UiAnnotationDiffTest.testCat02_missingExtends` runs with the form with properties model
- **THEN** ETL and ZETA outputs are EQUIVALENT in STRICT comparison mode

#### Scenario: CAT-3 discriminated calls equivalence
- **WHEN** `Esm2UiAnnotationDiffTest.testCat03_discriminatedCalls` runs with the multi-operation model
- **THEN** ETL and ZETA outputs are EQUIVALENT in STRICT comparison mode

#### Scenario: CAT-4 missing detached equivalence
- **WHEN** `Esm2UiAnnotationDiffTest.testCat04_missingDetached` runs with the operation form table model
- **THEN** ETL and ZETA outputs are EQUIVALENT in STRICT comparison mode

#### Scenario: CAT-5 missing rules equivalence
- **WHEN** `Esm2UiAnnotationDiffTest.testCat05_missingRules` runs with the actor type navigation model
- **THEN** ETL and ZETA outputs are EQUIVALENT in STRICT comparison mode

#### Scenario: CAT-6 annotation mismatch equivalence
- **WHEN** `Esm2UiAnnotationDiffTest.testCat06_annotationMismatch` runs with the data type attribute model
- **THEN** ETL and ZETA outputs are EQUIVALENT in STRICT comparison mode
