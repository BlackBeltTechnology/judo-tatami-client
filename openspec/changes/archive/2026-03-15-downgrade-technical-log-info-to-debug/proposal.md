## Why

Several ZETA transformation classes use `LOG.info()` and `LOG.warn()` for internal transformation traces (rule entry/exit, guard evaluations, intermediate state) that were temporarily elevated for debugging. These flood production logs with thousands of lines and should be DEBUG.

## What Changes

- Downgrade `LOG.info()` → `LOG.debug()` for all transformation trace messages in 5 ZETA Java files
- Downgrade `LOG.warn()` → `LOG.debug()` in `TransferObjectViewTransformations.java` for the `additionalMaskFeatures loop` probe (fires for every view, count=0, not a real warning)
- Keep INFO only for meaningful runtime signals (true operational summaries like metrics)
- No ETL changes — ETL `log.debug()` calls are already at the correct level

Files affected:
- `Esm2UiZetaTransformation.java` — already done (31 calls downgraded in previous session; metrics report kept INFO)
- `OperationTransformations.java` — 14 trace calls
- `OperationFormCallOperationSelectorTransformations.java` — 25 trace calls
- `OperationFormInputTransformations.java` — trace calls
- `OperationFormOutputTransformations.java` — trace calls
- `TransferObjectFormTransformations.java` — trace calls

## Capabilities

### New Capabilities

### Modified Capabilities

## Impact

- `judo-tatami-esm2ui/src/main/java/.../zeta/` — 5 Java files, ~49 `LOG.info()` calls → `LOG.debug()`
- No behavior change, no API change
- Keep `{}` parameterized form throughout (no string concat)
