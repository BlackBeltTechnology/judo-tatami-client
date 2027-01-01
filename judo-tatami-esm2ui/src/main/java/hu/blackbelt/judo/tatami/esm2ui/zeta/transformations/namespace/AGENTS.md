# AGENTS.md — `judo-tatami-esm2ui/src/main/java/hu/blackbelt/judo/tatami/esm2ui/zeta/transformations/namespace`

Zeta transformation rules for ESM namespace types (`Annotation`, `MimeType`) that map to UI data types and attach them to the application.

| File | Purpose |
| --- | --- |
| `AnnotationTransformations.java` | `annotation()` rule: ESM `Annotation` to UI data `Annotation`. Copies `name` and adds the target to the application's available annotations. The `// Set ID` block is empty, so no id is set, although the javadoc ETL equivalent calls `setId`. `IdExtensions` is imported and not used. |
| `MimeTypeTransformations.java` | `mimeType()` rule: ESM `MimeType` to UI data `MimeType`. Copies `type` and `subType` and adds the target to the application's `getMimeTypes`. The `// Set ID` block is empty, as in the annotation rule. `IdExtensions` is imported and not used. |
