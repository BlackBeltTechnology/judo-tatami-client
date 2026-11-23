## Why

Zeta esm2ui differs from ETL in four places that the order-independent `ModelComparator` never showed, and two Zeta
runs of the same ESM model in different JVMs do not give the same UI model:

- `Container.children`, `NavigationController.items` and `NavigationItem.items` keep rule creation order; ETL sorts
  them by the position of the ESM source element (`esmToUi.etl` post block).
- Hash-ordered sets (`HashSet` of model objects) and the rule discovery order reach the UI model, so the
  `-ui.model` XMI differs between JVM runs.
- `TabularFilter.attributeType` of a tabular reference field is resolved against the enclosing view's ClassType and
  a transfer object table filter on an inherited member never gets the clone attribute.
- `buttonStyle` is copied when empty (ETL: `isDefined()`), and the AccessView TRF Link action helpers build ids
  without the discriminator, so the ids differ from ETL and collide (`XMI ID COLLISION DETECTED`).

## What Changes

- New `Esm2UiCanonicalOrder.apply(ctx)`: stable sort of the three ETL-sorted lists by ESM position, for the actor
  being transformed only, called before `postExecution`; also puts `Application.dataTypes` into a run-independent
  order.
- `LinkedHashSet` for the exposed-class / operation / relation producers and for `actionDefs` / `orphanClassTypes`.
- `TabularFilter.attributeType` via `ColumnTransformations.mapAttributeType` (ETL `dataFeature.eol` port).
- `buttonStyle` copied only when non-empty.
- AccessView Link action helpers use `equivalentDiscriminated`; the dead `AccessFormTransformations` TRF action code
  is removed.
- Ordered dual tests (ETL vs Zeta lists compared element by element), forked-JVM byte-identity tests, log capture for
  id collisions and ambiguous positions.

## Capabilities

### New Capabilities

- `zeta-deterministic-output`: byte-identical UI model across runs.

### Modified Capabilities

- `zeta-etl-parity`: filter `attributeType`, clone attributes of table filters, `buttonStyle`, discriminated Link
  action ids (supersedes the "NOT NEEDED" requirement of `fix-esm2ui-zeta-ui-differences`).
- `navigation`: navigation items ordered by menu position.
- `transformation-engine`: container children ordered by ESM component position, per transformed actor.

## Impact

- `judo-tatami-esm2ui` (Zeta rules and extensions), tests in `judo-tatami-esm2ui` and `judo-tatami-esm2ui-etl`,
  `docs/ETL_ZETA_DIFFERENCES.md`.
- Generated frontends see widgets and menu items in modelled order; no metamodel, configuration or persisted-data
  change. Rollback: revert the commits.
