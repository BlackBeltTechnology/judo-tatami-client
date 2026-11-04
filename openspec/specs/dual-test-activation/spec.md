# Dual Test Activation

## Overview

ETL/Zeta dual tests in `Esm2UiRuntimeDiffTest` and `Esm2UiAnnotationDiffTest` SHALL run without `@Disabled` and MUST pass, confirming ETL/Zeta equivalence.

## Requirements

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

#### Scenario: CAT-1 Greedy annotation equivalence
- **WHEN** `testCat01` runs
- **THEN** ETL and ZETA outputs are EQUIVALENT in STRICT comparison mode

#### Scenario: CAT-2 Extends annotation equivalence
- **WHEN** `testCat02` runs
- **THEN** ETL and ZETA outputs are EQUIVALENT in STRICT comparison mode

#### Scenario: CAT-3 Discriminated equivalence
- **WHEN** `testCat03` runs
- **THEN** ETL and ZETA outputs are EQUIVALENT in STRICT comparison mode

#### Scenario: CAT-4 Detached annotation equivalence
- **WHEN** `testCat04` runs
- **THEN** ETL and ZETA outputs are EQUIVALENT in STRICT comparison mode

#### Scenario: CAT-5 Missing rules equivalence
- **WHEN** `testCat05` runs
- **THEN** ETL and ZETA outputs are EQUIVALENT in STRICT comparison mode

#### Scenario: CAT-6 Annotation mismatch equivalence
- **WHEN** `testCat06` runs
- **THEN** ETL and ZETA outputs are EQUIVALENT in STRICT comparison mode
