## Context

Master change: `openspec/changes/zeta-esm2ui-canonical-order` (judo-ng). This module change records the module-level
decisions as implemented. ETL references: `esmToUi.etl` (pre block fills `__pos`, post block sorts), `navigation.etl`,
`dataFeature.eol`, `tabularReferenceFieldButton.etl`, `id.eol`.

## Decisions

- **Position from the trace** (D2): `ElementResolutionCache.getAllMappings()` after the rule pass. Qualifying source
  = ESM component in `Container.components` (index + 1) for a container child, ESM menu item (0-based index in the
  group's or actor's `menuItems`) for a navigation item; no qualifying source = 0. Several qualifying sources with
  different positions: smallest wins and `WARN Ambiguous canonical position <id>` is logged (order-independent,
  because `getAllMappings()` iterates hash-keyed caches).
- **Scope** (D3): only lists owned by the `eContainer()` of targets traced in the actor's `TransformationContext`;
  `ECollections.sort` is stable, so ties keep creation order (ETL `sortBy`). Called in `executeForActorType`
  right before `postExecution`; no signature change.
- **Ordered collections** (D4): `LinkedHashSet` at the producers.
- **`dataTypes`**: sorted by (name, class, rule-based id). Its order is the rule order and the registry discovers
  rule methods through `Class.getDeclaredMethods()`, whose order differs between JVM runs; found by the forked-JVM
  test. ETL does not sort it.
- **`attributeType`** (D5), **`buttonStyle`** (D6), **Link ids** (D7): as in the master design.

## Risks

- Pos-0 siblings created in a different order than ETL would show as a creation-order gap; the ordered dual tests
  (TP-4, TP-8, TP-16) found none. Fix such a gap at the creating rule, never in the comparator.
- Epsilon `isDefined("")` semantics (D6): TP-14 fails if a future Epsilon changes it.
