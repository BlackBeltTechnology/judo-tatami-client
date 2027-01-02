# AGENTS.md — `judo-tatami-ui-validation/src/main/java/hu/blackbelt/judo/tatami/ui/validation`

UI model validation as a transformation work step, with the log-level mapping and buffering logger it uses.

| File | Purpose |
| --- | --- |
| `LogLevel.java` | Enum `LogLevel`. `getMatchingLogLevels` returns cumulative level sets. `determinateLogLevel(Logger)` returns INFO when no level is enabled. The license header names `epsilon-runtime-execution` and Apache 2.0, not this project. |
| `StringBuilderLogger.java` | SLF4J `Logger` that buffers text in `buffer` and writes it to a wrapped logger on `flush`. The `format` overloads use `String.format`, not `{}` placeholders. `getBuffer` appends a newline on each call, and `flush` calls it twice. Without a wrapped logger, `flush` drops the buffered text. |
| `UiValidationWork.java` | `AbstractTransformationWork` whose `execute` takes `UiModel` from the context. It throws IllegalArgumentException when the model is missing. It runs `UiValidator.validateUi` through a `StringBuilderLogger`. |
