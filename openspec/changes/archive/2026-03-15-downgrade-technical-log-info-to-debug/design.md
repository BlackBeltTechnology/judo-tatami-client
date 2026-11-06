## Context

Five ZETA transformation Java files contain `LOG.info()` calls used during debugging that were never downgraded back to DEBUG. `Esm2UiZetaTransformation.java` was already fixed in the previous session.

## Goals / Non-Goals

**Goals:**
- Replace all `LOG.info(` with `LOG.debug(` in the 5 remaining files
- Keep `{}` parameterized form (no regression to string concatenation)
- Keep the `=== TRANSFORMATION METRICS ===` report at INFO in `Esm2UiZetaTransformation.java` (already done)

**Non-Goals:**
- Removing debug calls entirely
- Changing ETL `log.debug()` calls
- Adding `if (LOG.isDebugEnabled())` guards (Java `{}` form is already efficient)

## Decisions

### Decision: Mechanical sed replacement per file
Each file gets `sed -i '' 's/LOG\.info(/LOG.debug(/g'`. No manual inspection needed — all `LOG.info()` calls in these files are transformation traces, none are operational signals that belong at INFO.

### Decision: No guard wrappers needed
Java SLF4J with `{}` defers string building when DEBUG is disabled. Explicit `isDebugEnabled()` guards are not required.
