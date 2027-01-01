# AGENTS.md — `judo-tatami-esm2ui/src/test/java/hu/blackbelt/judo/tatami/esm2ui/trace`

Test-scope diagnostics for null results of `equivalent()` calls during the Zeta transformation.

| File | Purpose |
| --- | --- |
| `NullReturnTracer.java` | Collects `NullReturnEntry` records through `recordNullEquivalent` and `recordNullEquivalentDiscriminated`. `isEnabled` reads system property `zeta.trace.nullReturns`. Nothing in this file calls the record methods. The class doc says detection happens in `DualTraceComparator`, which this file does not contain. |
