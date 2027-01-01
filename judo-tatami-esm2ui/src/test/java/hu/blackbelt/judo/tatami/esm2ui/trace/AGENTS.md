# AGENTS.md — `judo-tatami-esm2ui/src/test/java/hu/blackbelt/judo/tatami/esm2ui/trace`

Test-scope diagnostics for null results of `equivalent()` calls during the Zeta transformation.

| File | Purpose |
| --- | --- |
| `NullReturnTracer.java` | Collects `NullReturnEntry` records through `recordNullEquivalent` and `recordNullEquivalentDiscriminated`. `isEnabled` reads system property `zeta.trace.nullReturns`. No other Java file in this repository uses `NullReturnTracer`. The class doc names `DualTraceComparator` for detection, but no such Java file exists here. |
