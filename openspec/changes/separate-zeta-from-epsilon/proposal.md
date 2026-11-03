> **Status: superseded** by judo-ng change `split-etl-artifacts` (task 5.8, 2026-11-03): `judo-tatami-esm2ui` was split
> into a Zeta-only core (Zeta kept in core, core `TransformationMode`, default `fromSystemProperty()`) plus
> `judo-tatami-esm2ui-etl`. No separate `-zeta` module. Do not implement this change.

## Why

The `judo-tatami-esm2ui` module bundles both Epsilon ETL scripts (`.etl`/`.eol`) and Zeta Java transformations in a single Maven module. This means deploying Zeta always pulls in the Epsilon runtime dependency (`epsilon-runtime-execution`, `epsilon-runtime-osgi`), and the JAR ships both transformation engines. As Zeta reaches parity and becomes the production engine, the Epsilon code should be removable without affecting Zeta consumers.

## Existing Pattern (tatami-base)

The `judo-tatami-base` project uses the **same monolithic pattern** for `psm2asm`:
- `Psm2Asm.java` — static facade with ETL/Zeta switch dispatch
- `zeta/` subpackage — Zeta rules (`Psm2AsmZetaTransformation`, `Psm2AsmRuleNames`, `rules/`)
- `src/main/epsilon/transformations/` — ETL scripts
- `Psm2AsmWork.java` — workflow wrapper with `TransformationMode` parameter

No separation has been done in tatami-base either. The same split pattern would apply to `psm2asm`, `asm2rdbms`, etc. if this approach works.

`judo-tatami-core` already provides a shared `TransformationMode` enum (ETL, ZETA, DUAL) with `isZeta()`, `isEtl()`, `isDual()` helpers and system property override (`-Djudo.transformation.mode=...`). The `esm2ui` module has its own local `TransformationMode` that should be replaced with the core version.

## What Changes

- **Split `judo-tatami-esm2ui` into 3 modules:**
  - `judo-tatami-esm2ui` — shared API: `Esm2UiWork`, `Esm2UiParameter`, common ESM/UI model dependencies. Uses `TransformationMode` from `judo-tatami-core`.
  - `judo-tatami-esm2ui-etl` — `Esm2Ui.executeEtlTransformation()`, `Esm2UiPreview`, `src/main/epsilon/**`, Epsilon runtime dependencies
  - `judo-tatami-esm2ui-zeta` — `zeta/` package (transformations, extensions, `Esm2UiZetaTransformation`, `Esm2UiConstraintNames`), Zeta framework dependencies
- **Remove local `TransformationMode`** — use `hu.blackbelt.judo.tatami.core.TransformationMode` from tatami-core instead (already has ETL/ZETA/DUAL + system property support)
- **Introduce `Esm2UiTransformationEngine` interface** in the shared module so `Esm2UiWork` can dispatch to either engine without importing either implementation
- **Update `judo-tatami-client-workflow`** dependency from `judo-tatami-esm2ui` to the shared API module (it only uses `Esm2UiWork`)
- **Move dual tests** to a separate test module or keep in `judo-tatami-esm2ui` with test-scoped deps on both ETL and Zeta modules

## Capabilities

### New Capabilities
- `esm2ui-module-separation`: Zeta and ETL transformation implementations live in separate Maven modules with independent dependency trees

### Modified Capabilities
- `esm2ui`: The shared module retains the public API (`Esm2UiWork`) but no longer contains transformation implementations
- `workflow`: Workflow module depends on the shared API, not on a specific engine

## Impact

- **Parent POM** — add 2 new `<module>` entries
- **`judo-tatami-esm2ui/pom.xml`** — remove Epsilon and Zeta dependencies, keep only shared model deps
- **New `judo-tatami-esm2ui-etl/pom.xml`** — Epsilon runtime deps, resource config for `.etl`/`.eol`
- **New `judo-tatami-esm2ui-zeta/pom.xml`** — Zeta framework deps
- **`judo-tatami-client-workflow/pom.xml`** — update dependency to shared API
- **`Esm2Ui.java`** — split into shared interface + two implementations
- **`TransformationMode.java`** — delete local copy, use `judo-tatami-core` version
- **OSGi bundle instructions** — update for each new module
- **Tests** — dual tests need test-scoped deps on both modules
- **Establishes pattern** for splitting `psm2asm` and other tatami-base transformation modules later
