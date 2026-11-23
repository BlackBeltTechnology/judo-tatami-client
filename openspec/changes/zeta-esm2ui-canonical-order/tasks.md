## 1. judo-tatami-esm2ui — canonical order, determinism, ETL parity

- [x] 1.1 `Esm2UiCanonicalOrder.apply(ctx)` (trace position, stable sort of `Container.children`, `NavigationController.items`, `NavigationItem.items`, current actor only), called in `executeForActorType` before `postExecution`
- [x] 1.2 `LinkedHashSet` producers (`EsmActorTypeExtensions`, `EsmClassExtensions`, `UiApplicationExtensions`), `actionDefs`, `orphanClassTypes`; `Application.dataTypes` sorted (name, class, id)
- [x] 1.3 `TabularFilter.attributeType` via `ColumnTransformations.mapAttributeType`; private `mapAttributeType` removed
- [x] 1.4 `buttonStyle` copied only when non-empty
- [x] 1.5 AccessView TRF Link helpers use `equivalentDiscriminated`; dead `AccessFormTransformations` TRF action code and uncalled private methods removed
- [x] 1.6 `Esm2UiZetaParallelRequestTest` compares ordered element lists
- [x] 1.7 `docs/ETL_ZETA_DIFFERENCES.md` updated
- [x] 1.8 This change (`openspec validate zeta-esm2ui-canonical-order --strict`)
- [x] 1.9 `AGENTS.md` rows updated
- [x] 1.10 Creation-order remediation: none needed (no pos-0 sibling gap, no `Ambiguous canonical position` in TP-4 / TP-8 / TP-16); noted in `docs/ETL_ZETA_DIFFERENCES.md`
- [x] 1.11 Full module build via `./project.py -bs -sm judo-tatami-client -tm judo-tatami-client`

## 2. Tests (folded test plan)

- [x] TP-1 mixed widget order, TP-2 nested containers, TP-3 empty / single-child containers, TP-4 synthesized siblings (`Esm2UiCanonicalOrderDualTest`)
- [x] TP-5 two ESM containers into one UI container (`Esm2UiCanonicalOrderTest`, hand-built trace: no ESM model reaches this through the rules)
- [x] TP-6 navigation order, TP-7 multiple actors, TP-8 Northwind (`Esm2UiCanonicalOrderDualTest`)
- [x] TP-9 byte-identical UI model across two JVMs, TP-10 referrer operation form button order (`Esm2UiZetaDeterministicOrderTest`)
- [x] TP-11 .. TP-13 filter `attributeType`, TP-14 `buttonStyle`, TP-15 discriminated Link action ids (`Esm2UiEtlParityDualTest`)
- [x] TP-16 five Tatami models, ordered parity (`Esm2UiTatamiModelsOrderTest`)
