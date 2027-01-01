# AGENTS.md — `judo-tatami-esm2ui-etl/src/main/epsilon/transformations/ui/modules/operation`

Epsilon (ETL) rules that map ESM operations and their parameters to `UI!ui::data::OperationType` and `OperationParameterType`. Rules use `actorType` and `equivalent(...)`, which these files do not declare.

| File | Purpose |
| --- | --- |
| `operation.etl` | `@abstract` rule `AbstractOperationType` sets `name`, `isStateful` and `operationType` (only `MAPPED` and `STATIC` are mapped; others stay unset). Rule `OperationType` adds to `operations` of the class and calls `mapParameterTypes(null, null)`. `@lazy @greedy` rule `CloneOperationType` sets neither id nor container. |
| `parameter.etl` | Three `@lazy @greedy` rules: `OperationOutputParameterType` adds REFRESH/UPDATE/DELETE behaviours, `OperationInputParameterType` adds VALIDATE_INPUT for unmapped targets and sets `isOrderable`/`isFilterable` (their type lists differ: only `isFilterable` includes `BooleanType` and `EnumerationType`), `OperationFaultParameterType` sets no behaviours. |
