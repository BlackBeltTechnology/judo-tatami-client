## ADDED Requirements

### Requirement: TableAddSelectorPage carries Create::Open action in Zeta

When a `TabularReferenceField` targets a type that supports creation and has a form view defined, the transformation SHALL produce a `TableAddSelectorPage` that contains the `Create::Open` action in Zeta, matching ETL output.

This corresponds to the ETL rule `TabularReferenceFieldTableAddSelectorTableCreateOpenAction` (`@lazy @greedy`). Zeta MUST implement this as a `@Lazy @Greedy @TransformRule` so that `ctx.equivalent(source, TABULAR_REFERENCE_FIELD_TABLE_ADD_SELECTOR_TABLE_CREATE_OPEN_ACTION)` returns the action instead of null.

#### Scenario: Create::Open action present when isCreateSupported and not isForm

- **WHEN** a `TabularReferenceField` has `isCreateSupported() == true` and the target type is NOT a form (isForm == false)
- **THEN** the Zeta transformation SHALL produce a `TableAddSelectorPage` whose actions list contains a `Create::Open` action
- **AND** that action's `targetPageDefinition` SHALL equal `ctx.equivalent(relation.getMember(), RELATION_FEATURE_FORM)`
- **AND** that action's `actionDefinition` SHALL equal `ctx.equivalent(targetTot.getTable(), TRANSFER_OBJECT_TABLE_CREATE_OPEN_ACTION_DEFINITION)`

#### Scenario: Dual test passes for Pattern A

- **WHEN** `testPatternA_tableAddSelectorCreateOpenMissing` dual test runs
- **THEN** ETL and Zeta outputs are EQUIVALENT in STRICT comparison mode with zero structural differences

#### Scenario: No Create::Open action when isCreateSupported is false

- **WHEN** a `TabularReferenceField` has `isCreateSupported() == false`
- **THEN** the transformation SHALL NOT produce a `Create::Open` action for that `TableAddSelectorPage`
