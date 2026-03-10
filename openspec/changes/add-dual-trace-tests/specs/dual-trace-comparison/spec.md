## ADDED Requirements

### Requirement: Zeta Null-Return Tracing

The test infrastructure SHALL log every `equivalent()` and `equivalentDiscriminated()` call in Zeta that returns null, including the source element XMI ID, rule name, discriminator (if any), and calling rule context.

#### Scenario: Null equivalent() logged with source and rule

- **WHEN** a Zeta transformation rule calls `ctx.equivalent(source, "RuleName")` and the result is null
- **THEN** a trace entry is recorded with: source XMI ID, rule name "RuleName", result=null, and the calling rule's name

#### Scenario: Null equivalentDiscriminated() logged with discriminator

- **WHEN** a Zeta transformation rule calls `ctx.equivalentDiscriminated(source, "RuleName", "disc123")` and the result is null
- **THEN** a trace entry is recorded with: source XMI ID, rule name "RuleName", discriminator "disc123", result=null

#### Scenario: Null tracing is opt-in

- **WHEN** the system property `zeta.trace.nullReturns` is not set or is `false`
- **THEN** no null-return trace entries are recorded and no performance overhead is incurred

---

### Requirement: ETL Trace Extraction in Tests

The test infrastructure SHALL extract ETL transformation traces after execution, producing a `Map<EObject, List<EObject>>` of source-to-target mappings.

#### Scenario: ETL trace extracted after transformation

- **WHEN** an ETL transformation completes in a test
- **THEN** `TransformationTraceExtractor.getTraceEObjectMapFromEtlExecutionContext()` is called
- **AND** the resulting map contains entries for all greedy rules that fired

#### Scenario: ETL trace available alongside Zeta trace

- **WHEN** both ETL and Zeta transformations complete on the same model
- **THEN** both traces are available for comparison in the same test method

---

### Requirement: Dual Trace Comparison

The `DualTraceComparator` utility SHALL align ETL and Zeta traces by source element and produce a list of discrepancies.

#### Scenario: Matching traces produce no discrepancies

- **WHEN** ETL and Zeta produce identical target elements for all source elements
- **THEN** `DualTraceComparator.compare()` returns an empty discrepancy list

#### Scenario: Missing Zeta target detected

- **WHEN** ETL produces a target for source S but Zeta does not
- **THEN** a `MISSING_IN_ZETA` discrepancy is reported with the source XMI ID and ETL target type

#### Scenario: Missing ETL target detected

- **WHEN** Zeta produces a target for source S but ETL does not
- **THEN** a `MISSING_IN_ETL` discrepancy is reported with the source XMI ID and Zeta target type

#### Scenario: Target type mismatch detected

- **WHEN** ETL and Zeta both produce a target for source S but with different EClass types
- **THEN** a `TARGET_MISMATCH` discrepancy is reported with both target types

#### Scenario: Discrepancy report includes rule names

- **WHEN** a discrepancy is found
- **THEN** the discrepancy record includes the Zeta rule name (from `TransformationTrace`) and the ETL target XMI ID (as rule name proxy)

---

### Requirement: STRICT Model Comparison for DUAL Tests

DUAL tests SHALL use `ComparisonMode.STRICT` when comparing ETL and Zeta outputs, AND enable XMI ID comparison via `judo.test.comparison.xmiIds=true`. STRICT mode verifies all non-derived, non-transient attributes and all references (both containment and cross-references). XMI ID comparison (a separate `ModelComparator` step) verifies all element IDs match — leaving no property unchecked.

#### Scenario: All attributes compared

- **WHEN** ETL produces element E with attribute `titleFrom=LABEL` and Zeta produces the same element with `titleFrom` unset
- **THEN** STRICT comparison reports an `ATTRIBUTE_MISMATCH` difference for `titleFrom`

#### Scenario: All cross-references compared

- **WHEN** ETL produces Action A with `targetPageDefinition` pointing to PageDefinition P, and Zeta produces Action A with `targetPageDefinition=null`
- **THEN** STRICT comparison reports a `REFERENCE_MISMATCH` difference for `targetPageDefinition`

#### Scenario: XMI IDs compared

- **WHEN** ETL produces element E with XMI ID `Actor/(esm/_abc)/RuleName` and Zeta produces element E with a different XMI ID
- **THEN** STRICT comparison reports an `ID_MISMATCH` difference

#### Scenario: Orphan elements detected

- **WHEN** Zeta has elements at resource root that are not present at resource root in ETL output
- **THEN** STRICT comparison reports `EXTRA` differences for each orphan element

---

### Requirement: Sequential vs Parallel Zeta Comparison

The test infrastructure SHALL support running Zeta in both sequential and parallel modes on the same model and comparing outputs.

#### Scenario: Sequential and parallel produce identical output

- **WHEN** Zeta runs sequentially (parallel=false) and in parallel (parallel=true) on the same ESM model
- **THEN** the structural comparison of both UI outputs shows zero differences

#### Scenario: Concurrency difference detected

- **WHEN** sequential and parallel Zeta produce different outputs
- **THEN** the test fails with a report listing which elements differ
- **AND** the report distinguishes ordering-only differences from structural differences
