# AGENTS.md — `judo-tatami-client-workflow-maven-plugin/src/main/java/hu/blackbelt/judo/tatami/client/workflow/maven/plugin`

Maven plugin package. It holds the `default-workflow` mojo and two POJOs. Neither POJO is read by the mojo's execution path.

| File | Purpose |
| --- | --- |
| `AdditionalFile.java` | POJO with `dest` and `source` (Lombok getters, setters, both constructors). It is the element type of the mojo's `additionalFiles` parameter, which `execute` never reads. |
| `ClientParam.java` | POJO with `uri` and flags `load` and `save` (both default `true`). Not referenced anywhere in this module's Java sources. |
| `DefaultWorkflowMojo.java` | Mojo `default-workflow` running `DefaultWorkflowClient` on the `esm` and `ui` artifacts. Resolves `mvn:` URLs via Aether; extracts `!` entries from `.zip`, `.jar`, `.tgz`, `.tar.gz`, `.bz2`, `.tar.bzip2`. The catch in `getArtifact` dereferences null `fileFromArchive`, giving NPE. |
