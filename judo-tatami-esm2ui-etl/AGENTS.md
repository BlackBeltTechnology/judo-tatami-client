# judo-tatami-esm2ui-etl — module agent doctrine

ETL add-on for the ESM→UI stage. Epsilon reaches a classpath only through this artifact; core `judo-tatami-esm2ui` is Epsilon-free and runs Zeta by default. Bundle (OSGi), package `hu.blackbelt.judo.tatami.esm2ui.etl`. Supersedes client change `separate-zeta-from-epsilon`.

## Contents

- `src/main/java/.../esm2ui/etl/Esm2Ui.java` — dual facade (moved from core); default ETL, ZETA delegates to core `Esm2UiZetaTransformation`.
- `src/main/java/.../esm2ui/etl/Esm2UiPreview.java` — ETL-only VisualElement preview (moved from core).
- `src/main/java/.../esm2ui/etl/Esm2UiEtlEngineImpl.java` — implements core `Esm2UiEtlEngine` by delegating to `Esm2Ui` in ETL mode.
- `src/main/java/.../esm2ui/etl/osgi/Esm2UiEtlEngineComponent.java` — DS component; registers the engine in `EtlEngineRegistry` (script root = bundle entry `/tatami/esm2ui/transformations/ui/esmToUi.etl` resolved to `.`).
- `src/main/resources/META-INF/services/hu.blackbelt.judo.tatami.esm2ui.Esm2UiEtlEngine` — `ServiceLoader` registration.
- `src/main/epsilon/**` — ETL/EOL scripts (moved from core `src/main/epsilon`): `transformations/ui/esmToUi.etl` + `modules/**`, `transformations/preview/**`, `operations/**`. Pom copies them to `target/classes/tatami/esm2ui` (`Include-Resource` `{maven-resources}, tatami=…`) and sets the `Esm2Ui-Transformation-ScriptRoot` bundle header.
- `src/test/java/**`, `src/test/resources/**` — ETL, dual (ETL vs Zeta) and perf tests + fixtures (moved from core).

## Discovery

Plain Java and Spring Boot: `ServiceLoader` via `META-INF/services`. Karaf: DS component. Core `Esm2UiWork` resolves the engine only in `ETL` mode via `EtlEngineRegistry.require(Esm2UiEtlEngine.class, ARTIFACT_COORDINATES)`; missing add-on → `EtlEngineMissingException` naming `hu.blackbelt.judo.tatami:judo-tatami-esm2ui-etl`. Default is ZETA (client-workflow and its maven plugin now run Zeta; known inherited-operation diffs, client change `fix-inherited-operation-parameter-mapping`). DUAL via `Esm2UiWork` is rejected; dual comparison is test-only through `Esm2Ui`. ETL users add this artifact (Maven plugin: as plugin dependency). Pipeline users get it via `judo-tatami-workflow-pipeline-etl`.

## Invariants

- Core never imports `.etl` classes; dependency points `-etl` → core only.
- Package stays `.etl` (sub-package of core) to avoid an OSGi split package.
- Uses core `hu.blackbelt.judo.tatami.core.TransformationMode`; local enum no longer exists.
- Tests drive `etl.Esm2Ui`; `new Esm2UiWork(ctx)` is one-arg.
- `Esm2UiCorrectnessTest` `rackinspect` case is non-deterministic (0/21/25/47 diffs across identical runs; external local model).

Doc discipline: see repo root `../AGENTS.md`. See change: split-etl-artifacts.
