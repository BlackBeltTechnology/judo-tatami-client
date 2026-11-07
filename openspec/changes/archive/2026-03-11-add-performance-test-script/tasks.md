## 1. Maven Profile

- [x] 1.1 Add `performance` profile to parent `pom.xml` that configures surefire to include `@Tag("performance")` tests

## 2. Shell Script

- [x] 2.1 Create `execute-performance-tests.sh` with CLI option parsing (`--test`, `--iterations`, `--no-warmup`, `--comparison-mode`, `--models-dir`, `--help`)
- [x] 2.2 Implement `run_test` function that builds Maven arguments and executes `./mvnw test -Pperformance` with the selected test class
- [x] 2.3 Implement test selection mapping: `benchmark`→`Esm2UiBenchmarkTest`, `external`→`Esm2UiExternalModelTest`, `rackinspect`→`RackInspectBenchmarkTest`, `all`→runs all three
- [x] 2.4 Make script executable (`chmod +x`)

## 3. Verification

- [x] 3.1 Verify `./execute-performance-tests.sh --help` displays usage
- [x] 3.2 Verify `mvn test -Pperformance -pl judo-tatami-esm2ui` runs performance-tagged tests
