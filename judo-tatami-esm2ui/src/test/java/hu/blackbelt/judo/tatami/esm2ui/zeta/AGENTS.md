# AGENTS.md — `judo-tatami-esm2ui/src/test/java/hu/blackbelt/judo/tatami/esm2ui/zeta`

| File | Purpose |
|---|---|
| `Esm2UiZetaDeterministicIdTest.java` | XMI ids deterministic: no `(discriminator/_<22-char UUID>)`, two runs give the same id set. Northwind always (CloneRelationType hit it), rackinspect when the sibling checkout exists. Guards `IdExtensions.getTargetId`. See change: jng-6266-zeta-port. |
| `Esm2UiZetaParallelRequestTest.java` | Parallel request = sequential result (element multiset with raw XMI ids, order ignored). Northwind always; rackinspect via `../../../../rackinspect/model/rackinspect.model`, skipped when absent — the case that reproduces the race. See change: split-etl-artifacts. |
