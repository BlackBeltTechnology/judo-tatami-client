## Why

The ESM-to-UI ETL transformation rules contain ~150+ implicit preconditions (null dereference risks, type assumptions, required relationships) that are not validated before transformation. When an ESM model violates these assumptions, the transformation fails with cryptic Epsilon runtime errors (NPEs, undefined property access) deep inside ETL/EOL execution — making it extremely difficult for modelers to diagnose what's wrong with their ESM model. Adding ESM validation rules that mirror these ETL guard conditions would catch problematic model combinations early, with clear error messages, before they reach the transformation engine.

## What Changes

- Audit all ~40 ETL rule files and ~30 EOL operation files to catalog every guard condition, implicit null assumption, type assumption, and required relationship
- Produce a comprehensive report mapping each ETL/EOL precondition to a corresponding ESM validation rule
- Categorize findings by severity (CRITICAL/HIGH/MEDIUM/LOW) and by domain area
- Identify the top validation rules that would prevent the most common transformation failures
- Recommend where these validations should be implemented (ESM EVL files in `judo-meta-esm`, guard improvements in ETL, or both)

## Capabilities

### New Capabilities
- `esm-precondition-validation`: ESM model validation rules derived from ETL transformation guard analysis — covers null-safety checks on targets, bindings, type hierarchies, container integrity, collection completeness, and enum validity

### Modified Capabilities
- `validation`: Extend existing validation spec to cover ESM-side pre-transformation validation (currently only documents UI post-transformation validation)

## Impact

- **judo-meta-esm**: New EVL constraint files needed for ESM model validation
- **judo-tatami-esm2ui**: ESM validation should be re-enabled in `Esm2UiWork.java` (currently commented out) and integrated into the workflow pipeline
- **judo-tatami-client-workflow**: Workflow pipeline needs ESM validation step added alongside existing UI validation
- **ETL/EOL files**: Some guards may be improved defensively, but primary fix is upstream ESM validation
- **No breaking changes** — adding validation rules only catches models that would already fail during transformation
