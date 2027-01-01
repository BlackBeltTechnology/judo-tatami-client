# AGENTS.md — `judo-tatami-esm2ui/src/main/java/hu/blackbelt/judo/tatami/esm2ui/zeta/transformations/operation`

Zeta transformation rules for ESM operations and their parameters, producing UI `OperationType` and `OperationParameterType` objects.

| File | Purpose |
| --- | --- |
| `OperationTransformations.java` | `operationType` (greedy) and `cloneOperationType` (lazy, greedy) map `Operation` to UI `OperationType`. Lazy rules map output, input and fault `Parameter`. `operationInputParameterType` has no `@Guard`, although its comment names `isInputParameter`, and that method is not referenced in the file. Parameter mapping swallows exceptions at debug level only. `IdExtensions` is imported and not used. |
