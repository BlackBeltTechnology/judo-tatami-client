## 1. Add orphan detection method to Esm2UiCorrectnessTest

- [x] 1.1 Add a helper method `countOrphanActionDefinitions(UiModel)` that scans `Resource.getContents()` for elements whose `eClass().getName()` ends with `ActionDefinition` and that have `eContainer() == null` (root-level orphans). Return the count and log each orphan's class name and XMI ID.

## 2. Add orphan assertion to the rackinspect test case

- [x] 2.1 Add a constant `MAX_KNOWN_ORPHAN_ACTION_DEFINITIONS = 14` to the test class
- [x] 2.2 After the ETL/ZETA equivalence check in `testExternalModel`, call `countOrphanActionDefinitions()` on the ZETA model and assert `<= MAX_KNOWN_ORPHAN_ACTION_DEFINITIONS` for the rackinspect model

## 3. Verify

- [x] 3.1 Run `Esm2UiCorrectnessTest` — all tests must pass, orphan count for rackinspect should be exactly 14
