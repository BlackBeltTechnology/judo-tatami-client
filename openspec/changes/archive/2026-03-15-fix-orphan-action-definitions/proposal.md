## Why

The ZETA transformation produces 14 orphan `ParameterlessCallOperationActionDefinition` objects (rule `OperationFormTableNonBulkCallActionDefinition`) that end up at root level in the UI model instead of being contained by a parent element. These orphans are logged during correctness tests but are not currently caught by any dedicated test assertion. Since the correctness test confirms ETL and ZETA produce identical output, these orphans exist in both transformation engines — the root cause is likely in the ETL rules or the way lazy rules are activated vs consumed.

We need a test that explicitly detects and asserts on orphan elements so we can track whether the count changes over time and eventually fix the root cause.

## What Changes

- Add a dedicated test (or extend existing correctness tests) that scans the ZETA UI model output for orphan elements — objects at root level whose expected path suggests they should be contained
- Assert on the current orphan count so any new orphans introduced by future changes are caught as test failures
- Investigate the root cause: which consumer rules should be referencing these `OperationFormTableNonBulkCallActionDefinition` objects but aren't

## Capabilities

### New Capabilities

- `orphan-detection-test`: A test that scans transformation output for orphan elements (objects at root level that should be contained) and asserts on the expected count

### Modified Capabilities

None.

## Impact

- **Test files:** New or extended test in `judo-tatami-esm2ui` test suite
- **No production code changes** — this is a test/investigation change
- **Risk:** None — only adds test coverage, no behavioral changes
