# AGENTS.md — `judo-tatami-esm2ui/src/test/java/hu/blackbelt/judo/tatami/esm2ui/zeta`

| File | Purpose |
|---|---|
| `Esm2UiCanonicalOrderTest.java` | `Esm2UiCanonicalOrder` on hand-built ESM / UI / trace: two ESM containers interleave by own index, pos-0 first, ambiguous source -> smallest + WARN, other ctx's lists untouched, navigation items by menu index, empty / single child (TP-5). See change: zeta-esm2ui-canonical-order. |
| `Esm2UiZetaConditionalPropertiesTest.java` | hiddenBy / enabledBy / requiredBy on Text, Divider, Spacer, IconImage, TabController (no requiredBy: not a Widget); query conditions not mapped; two caller-less table call button rules via hand-built context. See change: JNG-6473. |
| `Esm2UiZetaDeterministicIdTest.java` | XMI ids deterministic: no `(discriminator/_<22-char UUID>)`, two runs give the same id set. Northwind always (CloneRelationType hit it), rackinspect when the sibling checkout exists. Guards `IdExtensions.getTargetId`. See change: jng-6266-zeta-port. |
| `Esm2UiZetaDeterministicOrderTest.java` | UI model XMI byte-identical across two child JVMs (`main`, `ProcessBuilder`, mechanism of `Esm2PsmZetaDeterminismTest`): Northwind always, 5 Tatami models when `../../judo-tatami-tests/models` exists (TP-9); form ButtonGroup referrer operation buttons in the same order (ActionGroupTest, OperationParametersTest; TP-10). See change: zeta-esm2ui-canonical-order. |
| `Esm2UiZetaParallelRequestTest.java` | Parallel request = sequential result (element list in document order with raw XMI ids; order compared since zeta-esm2ui-canonical-order). Northwind always; rackinspect via `../../../../rackinspect/model/rackinspect.model`, skipped when absent — the case that reproduces the race. See change: split-etl-artifacts. |
