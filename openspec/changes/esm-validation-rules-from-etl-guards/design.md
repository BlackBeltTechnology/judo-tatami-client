## Context

The ESM-to-UI transformation (`Esm2Ui`) processes ~40 ETL rule files and ~30 EOL operation files. These rules contain implicit preconditions — guard conditions, null assumptions, type expectations, and required relationships — that the input ESM model must satisfy. When violated, the transformation fails with cryptic Epsilon runtime errors (NPEs, undefined property access, failed `equivalent()` calls) that don't indicate which ESM model element is malformed.

**Current state:**
- ESM validation infrastructure exists in `judo-meta-esm` (`EsmEpsilonValidator`, EVL files)
- ESM validation is **commented out** in `Esm2UiWork.java` (lines 82-87) and only runs in test code (`AbstractModelTest.transform()`)
- UI validation runs post-transformation via `UiValidationWork` (15 EVL files in `judo-meta-ui`)
- The workflow pipeline (`WorkflowHelper`) has no ESM validation step

**Analysis findings:**
- 150+ distinct null-dereference risks across ETL/EOL files
- Most dangerous concentrations in: `tabularReferenceField.eol` (`calculateActions()` — 90+ lines, 20+ chained calls), `operationForm.eol`, `relationFeature.etl`, `navigation.etl`
- 8 CRITICAL-severity gaps, 12 HIGH-severity, 10+ MEDIUM-severity

## Goals / Non-Goals

**Goals:**
- Produce a comprehensive report mapping every ETL guard/precondition to a recommended ESM validation rule
- Categorize by severity and domain area so teams can prioritize implementation
- Identify the minimal set of validation rules that would prevent the most transformation failures
- Recommend the implementation approach for these validations

**Non-Goals:**
- Actually implementing the EVL validation rules in `judo-meta-esm` (that's a separate change in a different repository)
- Modifying ETL guard conditions (defensive improvements are secondary to upstream validation)
- Re-enabling ESM validation in the workflow pipeline (separate change)
- Performance optimization of validation execution

## Decisions

### 1. Report-only change — no code modifications

**Decision:** This change produces a comprehensive analysis report and spec, not code changes.

**Rationale:** The ESM validation rules belong in `judo-meta-esm` (external dependency). This repository (`judo-tatami-client`) is the consumer of ESM models, not the owner of ESM metamodel validation. The report will be the input for a follow-up change in `judo-meta-esm`.

**Alternative considered:** Adding defensive null checks to ETL guards directly. Rejected because: (a) it masks model problems rather than catching them, (b) guard-only fixes produce silent transformation omissions rather than clear errors, (c) the number of rules makes this fragile.

### 2. Categorize by ESM metamodel domain, not by ETL file

**Decision:** Organize validation rules by ESM metamodel concept (Access, RelationFeature, TransferObjectType, Operation, UI specs) rather than by ETL file.

**Rationale:** Modelers think in ESM domain terms, not ETL implementation details. ESM EVL files are organized by metamodel type. Grouping by domain makes the report actionable for the team implementing the validation rules.

### 3. Severity classification based on failure impact

**Decision:** Use 4-level severity: CRITICAL (crash/silent data loss), HIGH (NPE during transformation), MEDIUM (incorrect output), LOW (cosmetic/edge case).

**Rationale:** Helps prioritize which validation rules to implement first. CRITICAL and HIGH rules should be implemented in the first iteration.

### 4. Dual-layer validation strategy

**Decision:** Recommend both (a) ESM EVL validation rules (primary) and (b) selective ETL guard improvements (secondary defense-in-depth).

**Rationale:** Belt-and-suspenders approach. EVL rules give clear error messages; improved guards prevent crashes if validation is disabled or incomplete.

## Risks / Trade-offs

- **[Risk] Report may become stale as ETL rules evolve** → Mitigation: Include the methodology (which files to audit, what patterns to look for) so the report can be refreshed
- **[Risk] Some "null risks" may be false positives** → Mitigation: Mark confidence level; Epsilon's EMF integration may handle some null navigations gracefully via `isDefined()` semantics
- **[Risk] Over-validation could reject valid ESM models** → Mitigation: Focus on rules that would definitely cause transformation failure, not on theoretical edge cases
- **[Risk] Validation in judo-meta-esm requires coordination with that team** → Mitigation: Report format designed to be self-contained and actionable
