# JUDO Tatami Client - Project Documentation

## Project Overview


**Repository:** BlackBeltTechnology/judo-tatami-client
**License:** Eclipse Public License 2.0 (EPL-2.0)
**Java Version:** 21
**Build System:** Maven 3.9.4 with Maven Wrapper (`./mvnw`)

1. Transforms ESM (Enterprise Structural Model) models into UI models using Epsilon ETL transformation scripts
2. Orchestrates the transformation pipeline through a workflow engine that supports parallel/sequential execution, caching, and metrics collection
3. Validates generated UI models for correctness
4. Provides a Maven plugin (`default-workflow` goal) that integrates the full pipeline into any Maven build
5. Serializes output UI models in both XMI and JSON formats (via EMFCloud Jackson)

## Code Instructions

1. First think through the problem, read the codebase for relevant files.
2. Before you make any major changes, check in with me and I will verify the plan.
3. Please every step of the way just give me a high level explanation of what changes you made.
4. Make every task and code change you do as simple as possible. We want to avoid making any massive or complex changes. Every change should impact as little code as possible. Everything is about simplicity.
5. Maintain a documentation file that describes how the architecture of the app works inside and out.
6. Never speculate about code you have not opened. If the user references a specific file, you MUST read the file before answering. Make sure to investigate and read relevant files BEFORE answering questions about the codebase. Never make any claims about code before investigating unless you are certain of the correct answer - give grounded and hallucination-free answers.
7. For implementation use TDD (Test-Driven Development): write or update tests first to define the expected behaviour, verify they fail, then write the minimal implementation to make them pass.
8. Use DRY (Don't Repeat Yourself): extract reusable logic into separate classes, utilities, or components. If the same pattern appears in multiple places, refactor it into a shared helper.

## Directory Structure

```
judo-tatami-client/
├── judo-tatami-esm2ui/              # Core ESM → UI transformation
│   └── src/main/
│       ├── java/                    # Esm2Ui, Esm2UiWork classes
│       └── epsilon/transformations/ # ETL scripts (.eol, .etl)
├── judo-tatami-ui-validation/       # UI model validation
│   └── src/main/java/              # UiValidationWork
├── judo-tatami-client-workflow/     # Pipeline orchestration
│   └── src/main/java/              # Workflow clients, helpers, metrics
├── judo-tatami-client-workflow-maven-plugin/      # Maven plugin
│   └── src/main/java/              # DefaultWorkflowMojo
├── judo-tatami-client-workflow-maven-plugin-test/  # Plugin integration tests
│   └── src/test/java/
├── judo-tatami-client-workflow-maven-plugin-docs/  # AsciiDoc docs
├── .github/workflows/               # CI/CD pipelines
├── pom.xml                          # Parent POM
└── logback-test.xml                 # Test logging configuration
```

## Core Modules

### Transformation Layer

| Module | Type | Purpose |
|--------|------|---------|
| `judo-tatami-esm2ui/` | OSGi Bundle | Transforms ESM models into UI models using Epsilon ETL scripts. Contains `Esm2Ui` (transformation engine), `Esm2UiWork` (workflow-compatible work unit), and `.eol`/`.etl` scripts under `src/main/epsilon/transformations/`. |
| `judo-tatami-ui-validation/` | OSGi Bundle | Validates generated UI models via `UiValidationWork`, which delegates to the `UiValidator` from `judo-meta-ui`. |

### Orchestration Layer

| Module | Type | Purpose |
|--------|------|---------|
| `judo-tatami-client-workflow/` | OSGi Bundle | Pipeline orchestration using Tatami Core's `WorkFlowEngine`. Key classes: `AbstractTatamiClientPipelineWorkflow` (base orchestrator), `DefaultWorkflowClient` and `EsmDefaultWorkflowClient` (concrete pipelines), `WorkflowHelper` (creates work units and loads models), `DefaultClientWorkflowSave` (model persistence), `DefaultWorkflowMetricsCollector` (thread-safe execution timing). |

### Build Integration Layer

| Module | Type | Purpose |
|--------|------|---------|
| `judo-tatami-client-workflow-maven-plugin/` | Maven Plugin | Exposes the pipeline as Maven goal `default-workflow` (compile phase). `DefaultWorkflowMojo` resolves ESM artifacts via Aether, configures the workflow, executes it, and saves output models. Supports `mvn:` and `file:` URL protocols and archive extraction. |
| `judo-tatami-client-workflow-maven-plugin-test/` | JAR | Integration tests using Maven Verifier. Tests file-based and artifact-based model loading, parallel/sequential execution, and model overrides. |
| `judo-tatami-client-workflow-maven-plugin-docs/` | POM | AsciiDoc documentation for the Maven plugin. |

## Technology Stack

### Core Technologies
- **Eclipse EMF** — metamodel framework for ESM and UI models
- **Epsilon Runtime** (2.8.0) — ETL transformation script execution
- **Tatami Core** (1.1.4) — workflow engine (`WorkFlowEngine`, `SequentialFlow`, `ParallelFlow`)
- **EMFCloud Jackson** (2.2.0) — JSON serialization of EMF models
- **OSGi** (6.0.0) — module system and bundle packaging
- **Lombok** (1.18.34) — boilerplate reduction
- **SLF4J** (2.0.16) / **Logback** (1.5.12) — logging

### Model Dependencies
- `judo-meta-esm` (1.2.0) — ESM metamodel
- `judo-meta-ui` (1.1.0) — UI metamodel

### Build & Quality
- **Maven Surefire** (3.5.1) — test runner with `--add-opens` JVM args for Java 21
- **JaCoCo** (0.8.12) — code coverage
- **SonarQube** (3.9.1) — code quality analysis
- **Maven Bundle Plugin** (6.0.0) — OSGi packaging
- **Flatten Maven Plugin** (1.1.0) — CI-friendly `${revision}` version handling
- **JUnit 5** (5.5.1), **Hamcrest** (2.1), **Mockito** (3.0.0) — testing

## Build Commands

```bash
# Full build (uses Maven wrapper)
./mvnw clean install

# Build without tests
./mvnw clean install -DskipTests

# Run all tests
./mvnw test

# Run a specific module's tests
./mvnw test -pl judo-tatami-esm2ui

# Run a single test class
./mvnw test -pl judo-tatami-esm2ui -Dtest=Esm2UiApplicationTest

# Run a single test method
./mvnw test -pl judo-tatami-esm2ui -Dtest=Esm2UiApplicationTest#testEsm2UiApplication

# Build a single module
./mvnw clean install -pl judo-tatami-client-workflow

# Skip all modules (parent only)
./mvnw clean install -DskipModules=true
```

### Maven Profiles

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

## Key Configuration Files

| File | Purpose |
|------|---------|
| `pom.xml` | Parent POM: dependency versions, plugin management, profiles |
| `logback-test.xml` | Logging configuration for test execution |
| `.github/workflows/build.yml` | Main CI build, test, deploy, and release workflow |
| `.github/workflows/release.yml` | Manual release trigger |
| `.github/workflows/merge-pr-tagged.yml` | Automated PR merge routing |
| `.github/workflows/create-release-on-master.yml` | GitHub release creation on master push |
| `.mvn/wrapper/maven-wrapper.properties` | Maven wrapper version configuration |

## Development Environment

**Required:**
- Java 21 JDK
- Maven 3.9.4+ (or use `./mvnw`)

**JVM test arguments** (configured in Surefire plugin):
```
--add-opens java.base/java.lang=ALL-UNNAMED
--add-opens java.base/java.util=ALL-UNNAMED
--add-opens java.base/java.time=ALL-UNNAMED
```

## Git Workflow

- **Main Branch:** `develop`
- **Release Branch:** `master`
- **Versioning:** `${revision}` = `1.1.0-SNAPSHOT` (CI-friendly, resolved by flatten plugin)
- **Branch naming:** `feature/JNG-*`, `bugfix/JNG-*`, `support/JNG-*`, `hotfix/JNG-*`, `release/*`
- **Commit rule:** Every commit must reference a JIRA ticket (`JNG-xxx`)

## Important Notes

1. The project uses CI-friendly versioning via `${revision}` property — actual version resolution happens through the `flatten-maven-plugin` at build time
2. Epsilon ETL transformation scripts are in `judo-tatami-esm2ui/src/main/epsilon/transformations/` — these are the core logic that maps ESM model elements to UI model elements
3. The transformation iterates over `ActorType` elements in the ESM model, executing `esmToUi.etl` for each one
4. `TransformationContext` (from tatami-core) is the shared state container passed between all work units in the pipeline
5. Models are packaged as OSGi bundles — module exports are configured in each module's `pom.xml` via `maven-bundle-plugin` instructions
6. The Maven plugin supports loading models from Maven repository artifacts using `mvn:groupId:artifactId:version!path` syntax
7. Test logging is controlled by `logback-test.xml` at the project root, referenced via Surefire system property

## Related Documentation

- [README.md](README.md) — Project overview and quick start
- [CONTRIBUTING.md](CONTRIBUTING.md) — How to contribute
- [.github/CIFLOW.md](.github/CIFLOW.md) — CI/CD pipeline and branch handling details
- [Maven Plugin README](judo-tatami-client-workflow-maven-plugin/README.md) — Plugin configuration reference
