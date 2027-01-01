> **Status: superseded** by judo-ng change `split-etl-artifacts` (task 5.8, 2026-11-03): `judo-tatami-esm2ui` was split
> into a Zeta-only core (Zeta kept in core, core `TransformationMode`, default `fromSystemProperty()`) plus
> `judo-tatami-esm2ui-etl`. No separate `-zeta` module. Do not implement this change.

## 1. TransformationMode Migration

- [ ] 1.1 Delete local `hu.blackbelt.judo.tatami.esm2ui.TransformationMode` enum
- [ ] 1.2 Update all imports to use `hu.blackbelt.judo.tatami.core.TransformationMode` — files: `Esm2UiWork`, `Esm2Ui`, `AbstractDualTest`, `AbstractModelTest`, and any others referencing the local enum
- [ ] 1.3 Add `judo-tatami-core` dependency to `judo-tatami-esm2ui/pom.xml` if not already present
- [ ] 1.4 Verify compilation after import switch

## 2. Shared API Module (judo-tatami-esm2ui)

- [ ] 2.1 Create `Esm2UiTransformationEngine` interface with `TransformationMode getMode()` and `void execute(Esm2UiParameter parameter) throws Exception`
- [ ] 2.2 Refactor `Esm2UiWork` to discover engines via `ServiceLoader<Esm2UiTransformationEngine>` and dispatch based on `TransformationMode`
- [ ] 2.3 Remove Epsilon imports and Zeta imports from `Esm2Ui.java` — keep only the parameter class and static `calculateEsm2UiTransformationScriptURI()` if needed by ETL module
- [ ] 2.4 Remove Epsilon runtime and Zeta framework dependencies from `judo-tatami-esm2ui/pom.xml` — keep only ESM/UI model deps, tatami-core, SLF4J, Lombok
- [ ] 2.5 Update OSGi bundle instructions to export only `hu.blackbelt.judo.tatami.esm2ui`

## 3. ETL Module (judo-tatami-esm2ui-etl)

- [ ] 3.1 Create `judo-tatami-esm2ui-etl/pom.xml` with dependency on `judo-tatami-esm2ui` (shared API), Epsilon runtime, tatami-core
- [ ] 3.2 Move `Esm2Ui.executeEtlTransformation()` logic to `EtlTransformationEngine implements Esm2UiTransformationEngine` in `hu.blackbelt.judo.tatami.esm2ui.etl` package
- [x] 3.3 Move `Esm2UiPreview` to the ETL module (not needed: removed by JNG-6560)
- [ ] 3.4 Move `src/main/epsilon/` to `judo-tatami-esm2ui-etl/src/main/epsilon/` with same resource target path
- [ ] 3.5 Move Epsilon-related resource unpacking config (maven-dependency-plugin for ETL scripts) to ETL module POM
- [ ] 3.6 Register `EtlTransformationEngine` via `META-INF/services/hu.blackbelt.judo.tatami.esm2ui.Esm2UiTransformationEngine`
- [ ] 3.7 Configure OSGi bundle to export `hu.blackbelt.judo.tatami.esm2ui.etl`

## 4. Zeta Module (judo-tatami-esm2ui-zeta)

- [ ] 4.1 Create `judo-tatami-esm2ui-zeta/pom.xml` with dependency on `judo-tatami-esm2ui` (shared API), Zeta framework, tatami-core
- [ ] 4.2 Move `zeta/` package (`Esm2UiZetaTransformation`, `Esm2UiConstraintNames`, `extensions/`, `transformations/`) to `judo-tatami-esm2ui-zeta/src/main/java/`
- [ ] 4.3 Create `ZetaTransformationEngine implements Esm2UiTransformationEngine` wrapping `Esm2UiZetaTransformation`
- [ ] 4.4 Register `ZetaTransformationEngine` via `META-INF/services/hu.blackbelt.judo.tatami.esm2ui.Esm2UiTransformationEngine`
- [ ] 4.5 Configure OSGi bundle to export `hu.blackbelt.judo.tatami.esm2ui.zeta`

## 5. Parent POM and Workflow

- [ ] 5.1 Add `judo-tatami-esm2ui-etl` and `judo-tatami-esm2ui-zeta` as modules in parent `pom.xml`
- [ ] 5.2 Add dependency management entries for both new modules
- [ ] 5.3 Verify `judo-tatami-client-workflow/pom.xml` only depends on `judo-tatami-esm2ui` (shared API) — no changes needed if already the case

## 6. Tests

- [ ] 6.1 Add test-scoped dependencies on `judo-tatami-esm2ui-etl` and `judo-tatami-esm2ui-zeta` in `judo-tatami-esm2ui/pom.xml` for dual tests
- [ ] 6.2 Update imports in `AbstractDualTest` and `AbstractModelTest` for any moved classes (engine classes, `TransformationMode`)
- [ ] 6.3 Run full test suite — verify all tests pass with 0 failures

## 7. Cleanup

- [ ] 7.1 Remove `src/main/epsilon/` from `judo-tatami-esm2ui` (now in ETL module)
- [ ] 7.2 Remove `zeta/` package from `judo-tatami-esm2ui` (now in Zeta module)
- [x] 7.3 Remove `Esm2UiPreview.java` from shared module (not needed: removed by JNG-6560)
- [ ] 7.4 Verify `mvn dependency:tree` for each module confirms clean separation
