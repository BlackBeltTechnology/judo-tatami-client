## Context

Currently `judo-tatami-esm2ui` is a single Maven module containing:
- **Shared API** — local `TransformationMode` (ETL/ZETA only), `Esm2UiWork`, `Esm2Ui.Esm2UiParameter`
- **ETL engine** — `Esm2Ui.executeEtlTransformation()`, `Esm2UiPreview`, `src/main/epsilon/**`, Epsilon runtime imports
- **Zeta engine** — `zeta/` package (~60 Java files), Zeta framework imports
- **Tests** — dual tests (both engines), unit tests (single engine), performance tests

The only downstream consumer is `judo-tatami-client-workflow`, which imports `Esm2UiWork` only.

**tatami-core already provides** `hu.blackbelt.judo.tatami.core.TransformationMode` with:
- `ETL`, `ZETA`, `DUAL` modes
- `isZeta()`, `isEtl()`, `isDual()` helpers
- `fromSystemProperty()` reading `-Djudo.transformation.mode=...`
- `DEFAULT = ZETA`

The local `TransformationMode` in esm2ui is a duplicate with fewer features (no DUAL mode, no system property).

**tatami-base `psm2asm`** uses the same monolithic pattern (`Psm2Asm.java` + `zeta/` + `src/main/epsilon/`). This split establishes the template for separating those modules later.

## Goals / Non-Goals

**Goals:**
- Zeta module has zero Epsilon dependencies
- ETL module has zero Zeta dependencies
- Workflow module depends only on shared API
- Each module can be built and deployed independently
- Replace local `TransformationMode` with the core version
- All existing tests continue to pass

**Non-Goals:**
- Removing ETL entirely (that's a future step once Zeta is fully validated)
- Changing any transformation logic
- Splitting psm2asm or other tatami-base modules (follow-up work)

## Decisions

### Decision 1: Three-module split

**Choice:** `judo-tatami-esm2ui` (shared API) + `judo-tatami-esm2ui-etl` + `judo-tatami-esm2ui-zeta`

**Rationale:** Clean separation. The shared module holds the interface that `Esm2UiWork` programs against. Each engine module implements that interface. Consumers pick which engine(s) they need.

**Alternative considered:** Two modules (keep ETL in the base module, extract only Zeta). Rejected because the goal is to make Epsilon removable — keeping it in the base module defeats the purpose.

### Decision 2: Use `TransformationMode` from tatami-core

**Choice:** Delete local `hu.blackbelt.judo.tatami.esm2ui.TransformationMode` and use `hu.blackbelt.judo.tatami.core.TransformationMode` from `judo-tatami-core`.

**Rationale:** The core version already exists with richer features (DUAL mode, system property override, `isZeta()`/`isEtl()` helpers). No reason to maintain a duplicate. The core version defaults to ZETA, matching the production direction.

**Impact:** Update all imports in `Esm2UiWork`, `Esm2Ui`, `AbstractDualTest`, `AbstractModelTest`, and any other files that reference the local enum. The API is compatible — `ETL` and `ZETA` values exist in both.

### Decision 3: `Esm2UiTransformationEngine` interface

**Choice:** Introduce a simple interface in the shared module:

```java
public interface Esm2UiTransformationEngine {
    TransformationMode getMode();
    void execute(Esm2UiParameter parameter) throws Exception;
}
```

ETL and Zeta each provide an implementation. `Esm2UiWork` uses `ServiceLoader` to find engines, selecting by mode.

**Rationale:** Decouples `Esm2UiWork` from both implementations. The `switch(mode)` in `Esm2Ui.java` moves to ServiceLoader-based dispatch. `getMode()` allows selecting the right engine at runtime.

### Decision 4: Test module stays in `judo-tatami-esm2ui`

**Choice:** Keep tests in the shared module with test-scoped dependencies on both ETL and Zeta modules.

**Rationale:** Dual tests need both engines. A separate test module adds complexity with no benefit — test-scoped deps are sufficient. The dual tests validate that both engines produce identical output, which is the shared module's responsibility.

### Decision 5: OSGi bundle per module

**Choice:** Each new module gets its own `maven-bundle-plugin` configuration exporting its packages.

**Rationale:** Matches the existing OSGi bundle pattern. The shared module exports `hu.blackbelt.judo.tatami.esm2ui`, ETL exports `hu.blackbelt.judo.tatami.esm2ui.etl`, Zeta exports `hu.blackbelt.judo.tatami.esm2ui.zeta`.

## Risks / Trade-offs

**[Risk] OSGi wiring may break** — Current OSGi consumers import from `hu.blackbelt.judo.tatami.esm2ui` package. After split, they need to also import the engine-specific bundle. → Mitigation: The shared module re-exports the common API. Engine bundles are only needed at runtime.

**[Risk] Circular dependency between shared and engine modules** — The shared module's `Esm2Ui.java` currently calls both engines. → Mitigation: Move the dispatch out of the shared module into `Esm2UiWork` via `Esm2UiTransformationEngine` + ServiceLoader.

**[Risk] Epsilon resource paths change** — ETL scripts are loaded from `tatami/esm2ui/transformations/` in the classpath. Moving them to a new module changes the JAR they're in. → Mitigation: Keep the same resource path inside the new JAR; classloader resolution will find them.

**[Risk] TransformationMode import changes break downstream** — Switching from local to core enum changes the import path. → Mitigation: The values are identical (ETL, ZETA). Only import statements change, no logic changes needed.
