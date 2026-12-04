## Why

This change is part of the multi-module feature: **adopt-yaml-pipeline**

### Master Feature Context
> Master change for feature `adopt-yaml-pipeline` (JNG-6460, branch `feature/JNG-6460_AdoptYamlPipeline`).
> Module change: `template/judo-esm-fullstack-project-template/openspec/changes/adopt-yaml-pipeline/`
> (template-local capability deltas).

## Why

Generated projects still build their models with the per-module `judo-tatami-workflow` /
`judo-tatami-client-workflow` plugins and run each code generator as a separate `generate` execution in
its module pom. RackInspect (develop `c7e8f227`, "Zeta update", #259) moved all of this into a single
`judo-pipeline-maven-plugin:execute` run driven by `application/model/pipeline.yaml`. Its full build
dropped from about 2:20 to about 1:47. To get there it hand-edited 10 template-generated poms and listed
them in `.generator-ignore`. Every other project would have to repeat that by hand, and RackInspect's
copies will drift from the template.

The upstream blockers are fixed on judo-ng develop:
- JNG-6445: models saved, PSM false positive fixed.
- JNG-6450 / JNG-6451: the UI model is saved and the model version placeholder replaced.
- JNG-6452: generators run inside the pipeline.
- JNG-6454: build performance.
- JNG-6446: the Karaf startup schema check runs without Epsilon.

`versions` develop pins `judo-tatami-pipeline-version` `890915fa` and `judo-zeta-version` `19e56314`. The
template can now emit the pipeline layout itself.

## What Changes

- New generation flag `usePipeline`, **default `true`**; it applies only when the model module is generated.
  `false` emits the current workflow-plugin layout byte for byte, as an escape hatch.
- New template `model/pipeline.yaml.hbs`:
  - all transformation stages on engine `ZETA`, with `asm2rdbms` dialects rendered from the `sqlDialects`
    generation parameter and the `rdbms*` properties;
  - validation bound to `validateModels`;
  - one generator entry per former `generate` execution: `psm-sdk`, `psm-internal`, `psm-rest`, `psm-app`,
    and per actor `ui-react`, `ui-typescript-rest`, `ui-e2e`;
  - each generator keeps its old target directory, so the existing `.generator-ignore` and
    `.generated-files-*` stay valid.
- `model/pom.xml.hbs`, when `usePipeline`:
  - `judo-pipeline-maven-plugin:execute` with `config` = `pipeline.yaml` replaces
    `judo-tatami-workflow-maven-plugin:default-workflow`;
  - `pipeline.validateModels` / `pipeline.validateChecksum` alias properties, so `-DvalidateModels=false` and
    `-DvalidateChecksum=false` still reach the plugin;
  - the node and pnpm properties the UI generators need;
  - the backend model bundle excludes `*-ui.*`.
- `frontend-react/model/pom.xml.hbs` and `e2e/model/pom.xml.hbs`, when `usePipeline`:
  - `judo-tatami-client-workflow` is removed;
  - `maven-resources-plugin:copy-resources` copies `<model>-ui.model` / `<model>-ui.json` from the model
    module's output;
  - a `provided` dependency on `<artifactId>-application-model` orders the reactor.
- `sdk`, `internal`, `rest`, `app`, `frontend-react/actor` and `e2e/actor` pom templates, when `usePipeline`:
  - the `generate` executions and their generator-only plugin dependencies are not emitted;
  - `checksum`, `resetChecksum` and `synchronizeGitignore` stay.
- Root `pom.xml.hbs`: the m2e lifecycle mapping for `judo-pipeline-maven-plugin:execute` replaces the two
  workflow-plugin mappings when `usePipeline`.
- `judo.sh.hbs`: the frontend-only build installs `application/model` first, because the UI model now comes
  from there.
- Version wiring:
  - new `judoTatamiPipelineVersion` template parameter;
  - a `<judo-tatami-pipeline-version>` line in `pom.xml.judo-properties-definition.fragment.hbs`;
  - a pin in the template's own pom and the template-test generator configuration.
- Files the pipeline requires: in pipeline mode the template emits `frontend-react/generator-overrides/ui-react/`
  and `ui-typescript/` (with a `gitkeep` placeholder) and a per-actor `generator-parameter.properties`. The
  pipeline fails on a missing template URI or parameter file; the old plugin only warned.
- Build switches: generator `enabled:` aliases map the existing `-DskipGenerateFrontendReact`,
  `-DskipGenerateServices` and `-DskipGenerateE2E` switches and the `judo.sh` frontend-only, `-a` and `-M`
  modes onto the single pipeline run.
- Customisation: every `pipeline.yaml` generator entry is its own overridable fragment (plus an extra-generators
  fragment), and the pipeline-mode model pom gets properties/plugins/profiles fragments, so customisations no
  longer need `.generator-ignore`.
- **BREAKING** for existing generated projects that hand-edited any of the poms above or protected them in
  `.generator-ignore`. Their regenerate output changes shape. Migration: drop **all** affected entries from
  `.generator-ignore` together (partial protection leaves a build that generates nothing) and regenerate;
  re-apply genuine customisations through template fragments. `usePipeline=false` keeps the old layout.

Out of scope, stays project-specific: RackInspect's scheduler `osgi-liquibase` swap, its test-pom query-model
settings, the removal of its ai_service frontend module, its Karaf `epsilon-runtime` fragment, and its guice
generation on psm-internal (its own #38; it moves into an overridden generator fragment on migration).

### Scope expansion (re-plan 2026-12-04, after SHIP_IT_BLOCKED at stop-gate M1.0)

Making the template-test invoker really build generated Northwind (task 1.0) exposed a pre-existing **esm2ui**
defect in judo-tatami-client, present in both the ETL and the Zeta engine. The JNG-6004 "recursive outputs" rule
makes an operation's input-form call action on an (inherited) output page target **that output page itself**.
The rule was meant only for parameterless re-runs. judo-ui-react then emits a call to an opener that does not
exist (TS2552) for Northwind actors `internal_user` and `auth_internal_user`.

Diagnosis spike: `.orchestra/features/adopt-yaml-pipeline/spike-root-cause.md`. User decisions 2026-12-04:
expand the scope; after the spike, the corrected scope below (it replaces the first proposal to change
judo-ui-react-template). The feature therefore also:
- fixes the rule in **judo-tatami-client** (rank 8) in ETL and Zeta together: self-target only operations without
  input. This is one guard per engine, with an ETL+Zeta dual regression test on Northwind. Blast radius: 2
  Northwind actions; 0 changes in the judo-tatami-tests models and RackInspect.
- rebuilds **judo-tatami-pipeline** (rank 10) against the fixed judo-tatami-client, because pipeline-mode projects
  run esm2ui inside `judo-pipeline-maven-plugin`;
- routes the feature versions into the template-test and judo-tatami-tests generation (master D10).

judo-ui-react-template is **not** changed.

## Capabilities

### New Capabilities
- `model-build-pipeline`: How a generated project builds its models and runs its code generators. One YAML
  pipeline run in the model module, its generator targets, the UI model hand-off to frontend-react and e2e,
  and the `usePipeline=false` fallback.

- `esm2ui-operation-call-targets`: an input-form (or input-selector) call action never targets its containing
  output page. The JNG-6004 self-target stays only for operations without input. Added by the 2026-12-04 scope expansion.

### Modified Capabilities
None at the superproject level. The template module's own specs change in the module change
(`template/judo-esm-fullstack-project-template/openspec/changes/adopt-yaml-pipeline/`):
- `template-helpers`: a new `usePipeline` generation flag whose default is `true`, unlike the other optional
  flags.
- `template-resources`: the registry declares `model/pipeline.yaml`, conditional on `usePipeline`; the root
  pom carries the pipeline m2e mapping and `judo-tatami-pipeline-version`.
- `template-test`: the Northwind generated-project build runs through the YAML pipeline by default, and the
  `usePipeline=false` layout still generates.

## Impact

- **Templates** (`judo-esm-fullstack-project-template-application`):
  - `model/pom.xml.hbs`, new `model/pipeline.yaml.hbs`;
  - `frontend-react/model/pom.xml.hbs`, `e2e/model/pom.xml.hbs`;
  - `sdk`, `internal`, `rest`, `app` `pom.xml.hbs`;
  - `frontend-react/actor/pom.xml.hbs`, `e2e/actor/pom.xml.hbs`;
  - `pom.xml.judo-properties-definition.fragment.hbs`;
  - `fullstack-project.yaml` registration.
- **Templates** (`-root`): `pom.xml.hbs` (m2e mapping, version property), `judo.sh.hbs`.
- **judo-tatami-client** (esm2ui, ETL + Zeta): one guard per engine on the JNG-6004 self-target rule + ETL/Zeta
  dual regression test.
- **judo-tatami-pipeline**: `judo-tatami-client-version` bump; plugin test asserts the fixed targets.
- **Helpers** (`-common`): `StoredVariableHelper.USE_PIPELINE` and `shouldUsePipeline()`.
- **Build**: the template pom and `judo-esm-fullstack-project-template-test/pom.xml` get a
  `judo-tatami-pipeline-version` pin and a `judoTatamiPipelineVersion` parameter. The generated project gains
  a dependency on `hu.blackbelt.judo.tatami:judo-pipeline-maven-plugin`.
- **Downstream**:
  - RackInspect can delete its hand-maintained `pipeline.yaml` and 10 `.generator-ignore` pom entries once it
    regenerates on the released template.
  - Other projects pick up the pipeline on their next template bump.
- **Rollback**: set `usePipeline=false` in `generator-parameter.properties` (per project) or revert the
  template version. No runtime or database impact: the model files produced are equal to the workflow
  plugins' output, as RackInspect's old-vs-new comparison showed (DB files equal up to table and foreign-key
  order, UI model equal except the version field).


### Module-Specific Context (judo-tatami-client)
# judo-tatami-client — module agent doctrine

## Module purpose

`judo-tatami-client` is the half of Tatami that decides **what the generated
application's screens are**. Where the server-side Tatami chain turns a JUDO
model into persistence and service artifacts, this reactor takes a validated
ESM (Enterprise Structural Model) and derives, per `ActorType`, a complete UI
model instance — pages, page containers, visual elements, action definitions,
the data elements each widget is bound to, and the relation/filter/ordering
metadata that tells the client which service call backs each interaction. That
UI model is the *contract handed to frontend code generation*: the downstream
React/TypeScript generators never read ESM, they read the `-ui.model` XMI and
the `-ui.json` EMFCloud-Jackson rendering this reactor emits. A wrong or
missing element here does not surface as a compile error — it surfaces as a
screen the generated application never renders.

The transformation exists in two implementations that must stay
behaviour-equivalent: the Java "zeta" rewrite under `.../esm2ui/zeta/` (core
`judo-tatami-esm2ui`, Epsilon-free, the default) and the Epsilon ETL/EOL script
tree under `judo-tatami-esm2ui-etl/src/main/epsilon/` (optional add-on). Core
`Esm2UiWork` picks the engine via core `hu.blackbelt.judo.tatami.core.TransformationMode`
(default `fromSystemProperty()` → ZETA; ETL needs the add-on, else
`EtlEngineMissingException`; DUAL rejected). `docs/ETL_ZETA_DIFFERENCES.md`
records where they diverge — a change to one side without the other is a
defect, not a partial improvement. See change: split-etl-artifacts.

**Repository:** BlackBeltTechnology/judo-tatami-client ·
**Artifact:** `hu.blackbelt.judo.tatami:judo-tatami-client-parent`
(packaging `pom`, version `${revision}` = `1.1.0-SNAPSHOT`) ·
**License:** EPL-2.0 · **Java:** 21 · **Build:** Maven 3.9.4 / `./mvnw`.

## Reactor map

The root `pom.xml` declares its `<modules>` inside the `modules` profile, active
unless `-DskipModules=true` is passed. Declared order is build order — the
transformation bundle is produced before anything that orchestrates it.

<modules>
  <module>judo-tatami-esm2ui</module>
  <module>judo-tatami-esm2ui-etl</module>
  <module>judo-tatami-ui-validation</module>
  <module>judo-tatami-client-workflow</module>
  <module>judo-tatami-client-workflow-maven-plugin</module>
  <module>judo-tatami-client-workflow-maven-plugin-docs</module>
  <module>judo-tatami-client-workflow-maven-plugin-test</module>
</modules>

| Module | Packaging | What it contributes |
|---|---|---|
| `judo-tatami-esm2ui` | `bundle` (OSGi) | Epsilon-free ESM → UI core: the Java zeta rewrite (`.../esm2ui/zeta/transformations/...` plus `extensions/`), `Esm2UiWork` (workflow work unit; Zeta default) and the `Esm2UiEtlEngine` SPI for the ETL add-on. Everything else in the reactor consumes this. |
| `judo-tatami-esm2ui-etl` | `bundle` (OSGi) | Optional ETL add-on: Epsilon ETL/EOL scripts (`src/main/epsilon/transformations/ui/modules/...`, one module per ESM concern — accesspoint, structure, type, ui, visualelement), `etl.Esm2Ui` (dual facade; drives one `ActorType` at a time), `etl.Esm2UiPreview`, `Esm2UiEtlEngineImpl` + DS `Esm2UiEtlEngineComponent`. Holds the ETL/dual/perf tests. Pipeline users get it via `judo-tatami-workflow-pipeline-etl`. See change: split-etl-artifacts. |
| `judo-tatami-ui-validation` | `bundle` (OSGi) | The gate that refuses a structurally invalid UI model before it reaches a generator. `UiValidationWork` delegates to `judo-meta-ui`'s validator and reports through `StringBuilderLogger`/`LogLevel`, so a validation run yields one collected diagnostic block rather than scattered log lines. |
| `judo-tatami-client-workflow` | `bundle` (OSGi) | Sequences transformation and validation into one executable pipeline over Tatami Core's `WorkFlowEngine`. `AbstractTatamiClientPipelineWorkflow` is the base orchestrator; `DefaultWorkflowClient` and `EsmDefaultWorkflowClient` are the concrete entry points; `WorkflowHelper` builds work units and loads models into the shared `TransformationContext`; `DefaultClientWorkflowSave` writes `<model>-esm.model`, `<model>-ui.model` and `<model>-ui.json` (validation deliberately disabled on save — `VALIDATE_MODELS_ON_SAVE = false`); `DefaultClientWorkflowSave.saveUiModel(boolean catchError, TransformationContext, File dest)` is the public UI-only save (writes `-ui.model` then `-ui.json` inside ONE `executeWrapper(catchError, …)` as in develop; regular files are deleted first, a directory at a target path is left and the write fails; with `catchError=true` a failing `.model` write skips the `.json`; with `catchError=false` errors propagate; a written `.model` stays on disk if the JSON export fails; no UiModel → nothing written) and `saveModels` delegates its UI block to it — See change: yaml-pipeline-output-parity; `DefaultWorkflowMetricsCollector`/`WorkflowMetrics` capture per-work timing thread-safely. |
| `judo-tatami-client-workflow-maven-plugin` | `maven-plugin` | Makes the pipeline runnable from any consumer build. `DefaultWorkflowMojo` binds to `compile` as goal `default-workflow`, resolves ESM inputs through Aether (`mvn:groupId:artifactId:version!path` as well as `file:` URLs, including extraction from archives), configures and runs the workflow, and saves the output models to the configured destination. |
| `judo-tatami-client-workflow-maven-plugin-docs` | `jar` | AsciiDoc reference for the plugin's goals and parameters. No transformation logic; it exists so plugin configuration is documented where it is released. |
| `judo-tatami-client-workflow-maven-plugin-test` | `jar` | Executes the published plugin against real Northwind ESM input via Maven Verifier — file-based and artifact-based model loading, parallel vs. sequential execution, and model override resolution. Failure here means the plugin is broken as *consumers* invoke it, which unit tests inside the workflow bundle cannot detect. |

`judo-tatami-client-utils/`, `judo-tatami-northwind-esm-client/`, `hu/` and
`model/` sit in the working tree but are **not** referenced by any `<modules>`
block — they are outside the reactor and are not built.

## Build commands

Use the bundled Maven wrapper (`./mvnw`), never a repo-root `mvn`.

```bash
# Full build
./mvnw clean install

# Build without tests
./mvnw clean install -DskipTests

# Run all tests
./mvnw test

# Run a specific module's tests
./mvnw test -pl judo-tatami-esm2ui

# Run a single test class
./mvnw test -pl judo-tatami-esm2ui-etl -Dtest=Esm2UiApplicationTest

# Run a single test method
./mvnw test -pl judo-tatami-esm2ui-etl -Dtest=Esm2UiApplicationTest#testEsm2UiApplication

# Build a single module
./mvnw clean install -pl judo-tatami-client-workflow

# Skip all modules (parent only)
./mvnw clean install -DskipModules=true
```

Repo-root helper scripts exist alongside the wrapper: `local-build.sh` and
`reckless-build.sh` for local build variants, `execute-performance-tests.sh` for
the transformation performance runs, and `install_tatami.karaf` for installing
the bundles into a Karaf container.

### Maven profiles

| Profile | Purpose |
|---------|---------|
| `modules` | Includes all submodules (active by default unless `-DskipModules=true`) |
| `generate-checksum` | Generates artifact checksums (CSV + XML) |
| `sign-artifacts` | GPG signs artifacts for release |
| `release-dummy` | Deploys to local `/tmp/` directory for testing |
| `release-judong` | Deploys to JudoNG Nexus repository |
| `release-central` | Deploys to Maven Central via OSSRH |
| `generate-github-asciidoc-diagrams` | Converts AsciiDoc diagrams to PNG via AsciidoctorJ |
| `update-source-code-license` | Updates EPL-2.0 license headers on source files |

## Technology stack

- **Eclipse EMF** — metamodel framework for the ESM and UI models
- **Epsilon Runtime** 2.8.0 — ETL/EOL script execution (only in `judo-tatami-esm2ui-etl`)
- **Tatami Core** 1.1.4 — workflow engine (`WorkFlowEngine`, `SequentialFlow`, `ParallelFlow`)
- **Judo Zeta** (`annotations`, `common`, `transformation-core`) — Java transformation framework backing the zeta rewrite
- **EMFCloud Jackson** 2.2.0 — JSON serialisation of the UI model
- **OSGi** 6.0.0 — bundle packaging via `maven-bundle-plugin` 6.0.0
- **Lombok** 1.18.34 · **SLF4J** 2.0.16 / **Logback** 1.5.12
- **judo-meta-esm** 1.2.0 (input metamodel) · **judo-meta-ui** 1.1.0 (output metamodel + validator)
- **JUnit 5** 5.5.1 · **Hamcrest** 2.1 · **Mockito** 3.0.0 · **Maven Surefire** 3.5.1 · **JaCoCo** 0.8.12 · **SonarQube** 3.9.1 · **Flatten Maven Plugin** 1.1.0

## Architecture pointers

- The root `pom.xml` is the parent POM: `${revision}` versioning, dependency and
  plugin management, and every profile listed above.
- Test logging is driven by the repo-root `logback-test.xml`, handed to Surefire
  as a system property.
- CI lives under `.github/workflows/` — `build.yml` (build/test/deploy/release),
  `release.yml` (manual release trigger), `merge-pr-tagged.yml` (PR merge
  routing), `create-release-on-master.yml` (GitHub release on master push).
  `.mvn/wrapper/maven-wrapper.properties` pins the wrapper's Maven version.
- [README.md](README.md) — overview with pipeline sequence diagrams.
- [CONTRIBUTING.md](CONTRIBUTING.md) — contribution process.
- [.github/CIFLOW.md](.github/CIFLOW.md) — CI/CD pipeline and branch handling.
- [Maven Plugin README](judo-tatami-client-workflow-maven-plugin/README.md) — plugin configuration reference.
- [docs/ETL_ZETA_DIFFERENCES.md](docs/ETL_ZETA_DIFFERENCES.md) — recorded divergence between the ETL and zeta implementations.

## Development environment

**Required:** Java 21 JDK · Maven 3.9.4+ (or `./mvnw`).

Surefire runs tests with Java 21 module opens:

```
--add-opens java.base/java.lang=ALL-UNNAMED
--add-opens java.base/java.util=ALL-UNNAMED
--add-opens java.base/java.time=ALL-UNNAMED
```

## Git workflow

- **Main branch:** `develop` · **Release branch:** `master`
- **Versioning:** `${revision}` = `1.1.0-SNAPSHOT`, resolved by the flatten plugin
- **Branch naming:** `feature/JNG-*`, `bugfix/JNG-*`, `support/JNG-*`, `hotfix/JNG-*`, `release/*`
- **Rule:** every commit must reference a Jira ticket (`JNG-xxx`)

## Scope guard — invariants an edit must not break

1. **CI-friendly versioning** — the module version is `${revision}`; real
   resolution happens in `flatten-maven-plugin` at build time. Never hardcode.
2. **ETL and zeta must move together** — the Epsilon scripts under
   `judo-tatami-esm2ui-etl/src/main/epsilon/transformations/` and the Java
   transformations under `judo-tatami-esm2ui/.../esm2ui/zeta/transformations/`
   are two implementations of one contract, selected by core
   `TransformationMode` (default ZETA). Core must never import `.etl`. Record any
   intended divergence in `docs/ETL_ZETA_DIFFERENCES.md`.
3. **The transformation is per-`ActorType`** — `esmToUi.etl` executes once for
   each `ActorType` in the ESM model. Logic assuming a single global pass is wrong.
4. **`TransformationContext` is the only shared state** — every work unit in the
   pipeline reads and writes through it; side channels break parallel execution.
5. **Models save unvalidated** — `DefaultClientWorkflowSave` sets
   `VALIDATE_MODELS_ON_SAVE = false`. Validation is `judo-tatami-ui-validation`'s
   job, in the pipeline, not a side effect of writing files.
6. **OSGi exports are POM-declared** — each bundle module's exported packages
   live in its `maven-bundle-plugin` `<instructions>`; a new public package that
   is not exported is invisible to Karaf consumers.
7. **The plugin's model URL syntax is a consumer contract** —
   `mvn:groupId:artifactId:version!path` and `file:` are relied on by downstream
   builds; changing resolution semantics breaks them silently.

## Code instructions

1. First think through the problem, read the codebase for relevant files.
2. Before you make any major changes, check in with me and I will verify the plan.
3. Please every step of the way just give me a high level explanation of what changes you made.
4. Make every task and code change you do as simple as possible. We want to avoid making any massive or complex changes. Every change should impact as little code as possible. Everything is about simplicity.
5. Maintain a documentation file that describes how the architecture of the app works inside and out.
6. Never speculate about code you have not opened. If the user references a specific file, you MUST read the file before answering. Make sure to investigate and read relevant files BEFORE answering questions about the codebase. Never make any claims about code before investigating unless you are certain of the correct answer - give grounded and hallucination-free answers.
7. For implementation use TDD (Test-Driven Development): write or update tests first to define the expected behaviour, verify they fail, then write the minimal implementation to make them pass.
8. Use DRY (Don't Repeat Yourself): extract reusable logic into separate classes, utilities, or components. If the same pattern appears in multiple places, refactor it into a shared helper.

<!-- dox-doctrine -->
## Documentation Update Protocol (WRITE discipline)

Per-directory `AGENTS.md` files form a tree. Each directory `AGENTS.md` is the
per-file record for the files in that directory. This module-root `AGENTS.md`
holds doctrine + architecture pointers only — never a per-file index.

**Keep the root lean.** This file loads into every agent turn — every byte costs
tokens on every turn. A verbose root file buries the rules the model must follow
(signal dilution) and measurably degrades adherence; a lean file keeps doctrine
salient. Default assumption: your update does NOT belong in the root — route it
by the table below.

**Route every doc update by kind:**

| Kind of update | Goes in |
|---|---|
| New file in a directory, or its per-file detail / change history | Nearest directory `AGENTS.md`. Add a `` | `<basename>` | <purpose> | `` row, path-alphabetical. |
| Data flow, protocol, architecture rationale | `docs/architecture.md` or a `docs/<topic>.md` |
| End-user / developer setup | `README.md` |
| Cross-cutting rule every agent needs every turn (rare) | this module-root `AGENTS.md` |

**Read before editing (chain walk).** Before editing a file, read the nearest
`AGENTS.md` chain root→leaf so you know the file's recorded purpose, contracts,
and change history. Do not edit blind.

**Update after editing (closeout pass).** After changing a file, update its row
in the nearest directory `AGENTS.md`: find the file's row, update its purpose in
place; if absent, add it in path-alphabetical order. New directory → scaffold
its `AGENTS.md`. One row per file. The purpose carries a one-line summary, key
exported symbols, contracts/invariants, and `See change: <id>` history.

**Row style (caveman).** Short declarative fragments. Drop articles. Subject →
verb → object, present tense. One fact per row. Prefer concrete tokens (paths,
symbols, env vars) over prose. Keep identifiers verbatim.

**Size rule — split an over-large directory `AGENTS.md` file-based.** pi
auto-injects a directory `AGENTS.md` on every turn when cwd sits at/below it, so
an over-large directory `AGENTS.md` is not supported. Split it file-based: a row
exceeding the length threshold promotes to a per-file `<File>.AGENTS.md`
sidecar carrying that file's full detail (including every `See change:`). The
sidecar is pull-only — its name is not `AGENTS.md`, so pi never auto-injects it
— yet it stays search-indexed (`agents` doc_type). The directory `AGENTS.md`
keeps a one-line summary plus a `→ see `<File>.AGENTS.md`` pointer. Rows within
the threshold stay verbatim (lossless).

## Finding docs (READ discipline)

`kb_*` tools are faster and cheaper than raw search — they return a one-line
purpose + key exports per file, not raw bytes. **This fires on the ACTION, not
the intent** — before you `grep`/`rg` for a symbol, `cat`/read a file to learn
what it does, or chase an import, the kb call goes first. It fires **even
mid-task when you already know the file**; knowing the file does not exempt you.
When your reflex is the left column, run the right column instead:

| You're about to… | Do this FIRST instead |
|---|---|
| `grep -rn "SymbolName" src/` — find where a fn / type / const lives | `kb_search --doc-type agents "SymbolName"` — tree indexes key exports per file |
| `grep -rn "feature\|topic" src/` — how does X work / where's X handled | `kb_search "feature topic"` |
| `cat` / read a file just to learn its purpose before editing | `kb agents <path>` — one-line purpose + exports + change history |
| chase imports / callers across files | `kb_neighbors <path\|heading>` |
| read one doc section in full | `kb_get <path> <section>` |

**Fall-through (explicit):** if the kb call returns nothing relevant, `rg` /
source read is allowed — then add the missing directory `AGENTS.md` row per the
WRITE discipline. kb does NOT replace grep; it goes first.


## What Changes

Changes specific to `judo-tatami-client` as part of the adopt-yaml-pipeline feature.
See design.md and tasks.md for implementation details.
