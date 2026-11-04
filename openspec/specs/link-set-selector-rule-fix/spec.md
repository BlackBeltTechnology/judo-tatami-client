# link-set-selector-rule-fix Specification

## Purpose
TBD - created by archiving change fix-link-set-selector-rules. Update Purpose after archive.
## Requirements
### Requirement: LinkSetSelector action rules as proper TransformRules

The ZETA `TabularReferenceFieldLinkSetSelectorTransformations` SHALL define each action as a separate `@Lazy @Greedy @TransformRule` matching the corresponding ETL rule.

#### Scenario: Set action rule exists

- **WHEN** `ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_SET_ACTION)` is called
- **THEN** it SHALL return an `Action` with name `fqName + "::Set"` and correct ownerDataElement/targetDataElement/actionDefinition

#### Scenario: Back action rule exists

- **WHEN** `ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_BACK_ACTION)` is called
- **THEN** it SHALL return an `Action` with name `fqName + "::Back"` and correct actionDefinition

#### Scenario: Filter action rule exists

- **WHEN** `ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_TABLE_FILTER_ACTION)` is called
- **THEN** it SHALL return an `Action` with name `fqName + "::Table::Filter"` and correct actionDefinition

#### Scenario: Range action rule exists

- **WHEN** `ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_TABLE_RANGE_ACTION)` is called
- **THEN** it SHALL return an `Action` with name `fqName + "::Table::Range"` and correct actionDefinition

#### Scenario: Create::Open action rule exists

- **WHEN** `ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_TABLE_CREATE_OPEN_ACTION)` is called
- **THEN** it SHALL return an `Action` with name `fqName + "::Table::Create::Open"`, targetPageDefinition from RelationFeatureForm, and actionDefinition from TransferObjectTableCreateOpenActionDefinition

#### Scenario: InlineCreateRow action rule exists

- **WHEN** `ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_TABLE_INLINE_CREATE_ROW_ACTION)` is called
- **THEN** it SHALL return an `Action` with name `fqName + "::Inline::Create::Row"`, targetPageDefinition from RelationFeatureForm, and actionDefinition from TransferObjectTableInlineCreateRowActionDefinition

### Requirement: Constraint name constants for LinkSetSelector actions

`Esm2UiConstraintNames` SHALL define constants for all 6 LinkSetSelector action rule names plus the 2 missing action rules (CreateOpen, InlineCreateRow).

#### Scenario: Constants defined

- **GIVEN** `Esm2UiConstraintNames.java`
- **THEN** it SHALL contain constants for `TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_SET_ACTION`, `TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_BACK_ACTION`, `TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_TABLE_FILTER_ACTION`, `TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_TABLE_RANGE_ACTION`, `TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_TABLE_CREATE_OPEN_ACTION`, and `TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_TABLE_INLINE_CREATE_ROW_ACTION`

