# AGENTS.md — `judo-tatami-esm2ui/src/main/java/hu/blackbelt/judo/tatami/esm2ui/zeta`

Zeta (Java) ESM→UI transformation. Rules live in `transformations/`.

| File | Purpose |
|---|---|
| `Esm2UiZetaTransformation.java` | Entry point. `execute(esm, ui, applicationType, columns[, parallel])` runs `executeForActorType` per actor, new `TransformationContext` each. `effectiveParallel` forces sequential rules: parallel path races (random EMF list exceptions, stray roots, XMI id collisions on rackinspect); a parallel request logs one WARN. See change: split-etl-artifacts. |
