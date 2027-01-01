# AGENTS.md — `judo-tatami-esm2ui-etl/src/main/epsilon/operations/esm/operation`

ESM `Operation` mapping to UI operation types, including parameter and fault copies.

| File | Purpose |
| --- | --- |
| `_importOperation.eol` | Import file for the operation group. Its only statement imports `operation.eol`, which defines the `Operation` mapping helpers such as `mapOperationType`. |
| `operation.eol` | `Operation` helpers: `fqName`, `hasQueryParameters`, `mapParameterTypes`, `mapOperationType` (throws on a non-`Operation` self), `isExecutedStateful`. `mapOperationType` clones `self` into another target class when missing, then `self.mapParameterTypes` fills the clone's parameter types. `isExecutedStateful` returns true when the bound operation cannot be resolved. |
