## Tasks for judo-tatami-client

Part of feature: **karaf45-jakarta-runtime**

# judo-tatami-client (rank 8)

Change `karaf45-jakarta-runtime`. Build and test on JDK 21.

- [x] Run `python openspec/changes/karaf45-jakarta-runtime/convert-jakarta.py <module>` from the superproject, in a commit of its own (design D2, D3) — changed one file, `judo-tatami-client-workflow-maven-plugin-test/pom.xml`; the orchestrator makes the commits
- [x] Fix what is not mechanical: `Import-Package` ranges, SCR descriptors, library versions, changed APIs — not needed: no source uses the converted packages; `javax.annotation` in `osgi-default-import` stays (design D3)
- [x] Set `<revision>` in `pom.xml` from 1.1.0 to 2.0.0, keep a `-SNAPSHOT` suffix if there is one (design D5)
- [x] The module build passes, with the command from the agent prompt

