## 1. Enable Runtime Diff Tests

- [x] 1.1 Remove `@Disabled` from `testDiff001_targetPageDefinitionNull` in `Esm2UiRuntimeDiffTest.java`
- [x] 1.2 Remove `@Disabled` from `testDiff002_orphanActionDefinitions` in `Esm2UiRuntimeDiffTest.java`

## 2. Enable Annotation Diff Tests

- [x] 2.1 Remove `@Disabled` from `testCat01_extraGreedy` in `Esm2UiAnnotationDiffTest.java`
- [x] 2.2 Remove `@Disabled` from `testCat02_missingExtends` in `Esm2UiAnnotationDiffTest.java`
- [x] 2.3 Remove `@Disabled` from `testCat03_discriminatedCalls` in `Esm2UiAnnotationDiffTest.java`
- [x] 2.4 Remove `@Disabled` from `testCat04_missingDetached` in `Esm2UiAnnotationDiffTest.java`
- [x] 2.5 Remove `@Disabled` from `testCat05_missingRules` in `Esm2UiAnnotationDiffTest.java`
- [x] 2.6 Remove `@Disabled` from `testCat06_annotationMismatch` in `Esm2UiAnnotationDiffTest.java`

## 3. Verify

- [x] 3.1 Run all dual tests and confirm all 8 pass
- [x] 3.2 If any test fails, investigate and fix the ZETA transformation (not the test)
