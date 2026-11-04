## ADDED Requirements

### Requirement: Zeta module has no Epsilon dependencies

The `judo-tatami-esm2ui-zeta` module SHALL NOT declare any dependency on `epsilon-runtime-execution`, `epsilon-runtime-osgi`, or any `org.eclipse.epsilon` artifact.

#### Scenario: Zeta module dependency tree
- **WHEN** running `mvn dependency:tree -pl judo-tatami-esm2ui-zeta`
- **THEN** no artifact with groupId `hu.blackbelt.epsilon` or `org.eclipse.epsilon` appears in the output

---

### Requirement: ETL module has no Zeta dependencies

The `judo-tatami-esm2ui-etl` module SHALL NOT declare any dependency on `hu.blackbelt.judo.zeta` artifacts.

#### Scenario: ETL module dependency tree
- **WHEN** running `mvn dependency:tree -pl judo-tatami-esm2ui-etl`
- **THEN** no artifact with groupId `hu.blackbelt.judo.zeta` appears in the output

---

### Requirement: Shared API module contains no transformation implementation

The `judo-tatami-esm2ui` shared module SHALL contain only the public API (`Esm2UiWork`, `TransformationMode`, `Esm2UiTransformationEngine` interface) and SHALL NOT contain ETL scripts or Zeta transformation classes.

#### Scenario: No epsilon resources in shared module
- **WHEN** inspecting `judo-tatami-esm2ui/src/main/epsilon`
- **THEN** the directory does not exist

#### Scenario: No zeta package in shared module
- **WHEN** inspecting `judo-tatami-esm2ui/src/main/java/**/zeta/`
- **THEN** the directory does not exist

---

### Requirement: Workflow module depends only on shared API

The `judo-tatami-client-workflow` module SHALL depend on `judo-tatami-esm2ui` (shared API) and SHALL NOT directly depend on `judo-tatami-esm2ui-etl` or `judo-tatami-esm2ui-zeta`.

#### Scenario: Workflow POM dependencies
- **WHEN** inspecting `judo-tatami-client-workflow/pom.xml`
- **THEN** it declares dependency on `judo-tatami-esm2ui` but not on `judo-tatami-esm2ui-etl` or `judo-tatami-esm2ui-zeta`

---

### Requirement: All existing tests pass after separation

The full test suite SHALL pass after the module split with no test changes beyond import adjustments.

#### Scenario: Full build succeeds
- **WHEN** running `./mvnw clean install`
- **THEN** build succeeds with 0 test failures
