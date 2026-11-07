## Context

The full pipeline comparison test (northwind model) shows UI differences between ETL and Zeta esm2ui transformation output. All issues are in `judo-tatami-esm2ui`. The ETL transformation is the source of truth for comparison, but both sides can be modified to converge.

Two categories of remaining differences after initial fixes (stretch, icon):
1. **dataElement on PageDefinition** (15 diffs): Zeta eagerly populates `input`/`output` on OperationTypes, ETL leaves them null until `mapParameterTypes` is explicitly called
2. **XMI ID collisions** (5 collisions): AccessForm and AccessView create Actions with the same source-based ID when the same TabularReferenceField appears in both contexts

## Goals / Non-Goals

**Goals:**
- Eliminate remaining 15 UI differences for northwind model
- Eliminate 5 XMI ID collision errors
- Changes to ETL must be logic-preserving (same final model, just different evaluation timing)
- Changes to Zeta must produce IDs matching ETL format

**Non-Goals:**
- Changing transformation semantics in either ETL or Zeta
- Restructuring the Zeta lazy/eager evaluation model

## Decisions

### D1: Normalize dataElement by making ETL eagerly call mapParameterTypes (ETL change)

**Decision**: Add `op.mapParameterTypes(targetClass, s)` after `op.mapOperationType(targetClass, s)` in `operationFormInput.etl` and `operationFormOutput.etl`.

**Rationale**: ETL's `mapParameterTypes` is idempotent — guards like `t.input.isUndefined()` prevent duplicate work. Calling it earlier just moves when `input`/`output` get populated, producing the same final model. This makes ETL match Zeta's eager behavior without changing logic.

**Why not fix Zeta instead**: Zeta's `@Greedy` `operationType()` rule calls `mapOperationParameterTypes` eagerly. Removing that call would affect 83+ call sites that rely on populated params. Making ETL slightly more eager is far safer.

### D2: Normalize XMI IDs by using discriminated format in Zeta (Zeta change)

**Decision**: In `AccessFormTransformations` and `AccessViewTransformations`, construct Action IDs matching ETL's `equivalentDiscriminated` format: `{actorType}/(esm/{sourceId})/{ruleName}/(discriminator/{containerId})`.

**Rationale**: ETL's `id.eol` `equivalentDiscriminated` operation assigns IDs in this specific format. The Zeta helpers currently use `buildSourceBasedId(source, ruleName)` which produces `{actorType}/(esm/{sourceId})/{ruleName}` — missing the discriminator suffix. Adding it makes each Form/View context produce a unique ID.

**Format**: `ctx.buildSourceBasedId(source, ruleName) + "/(discriminator/" + discriminator + ")"`

## Risks / Trade-offs

- **[Risk] ETL change touches shared etl files** → Mitigation: `mapParameterTypes` is idempotent, verified by guards. Run ETL-only tests to confirm no output change for models without Zeta comparison.
- **[Risk] Discriminator format might not exactly match ETL** → Mitigation: Read ETL's `id.eol` to verify the exact format string, compare XMI IDs side-by-side after fix.
- **[Risk] Other ETL rules might depend on lazy parameter timing** → Mitigation: `mapParameterTypes` guards ensure calling it earlier is a no-op if already populated. The equivalent/equivalentDiscriminated cache means the same objects are returned regardless of call timing.
