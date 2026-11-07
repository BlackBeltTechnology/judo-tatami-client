# Spec: Exact XMI ID Comparison

## Capability: Exact string equality mode for XMI ID comparison in model comparator and dual tests

---

### Requirement: Exact match mode for XMI ID comparison

`ModelComparator.compareXmiIds` MUST support an `exactMatch` parameter. When `exactMatch=true`, IDs are compared by exact string equality only — the fuzzy `findMatchingXmiId` substring fallback SHALL NOT be used.

#### Scenario: Exact match reports missing ID without fuzzy fallback
- **WHEN** expected resource has ID `Actor/(esm/_abc)/ClassType` and actual resource has ID `Actor/(esm/_abc)/ClassTypeRule` and `exactMatch=true`
- **THEN** the comparison reports `MissingXmiId` for `Actor/(esm/_abc)/ClassType` and `ExtraXmiId` for `Actor/(esm/_abc)/ClassTypeRule`

#### Scenario: Exact match passes when IDs are identical
- **WHEN** expected and actual resources have identical XMI ID sets and `exactMatch=true`
- **THEN** the comparison returns zero differences

#### Scenario: Default behavior unchanged
- **WHEN** `compareXmiIds` is called without the `exactMatch` parameter (existing 2-arg overload)
- **THEN** fuzzy substring matching is used (backward compatible)

---

### Requirement: Dual tests use exact XMI ID comparison

`AbstractDualTest` MUST compare ETL and Zeta XMI IDs using exact match mode.

#### Scenario: Dual test fails on ID mismatch
- **WHEN** ETL produces ID `Actor/(esm/_abc)/BackAction` and Zeta produces ID `Actor/(esm/_abc)/AccessViewBackAction` for the same element
- **THEN** the dual test fails with a clear error showing expected vs actual ID
