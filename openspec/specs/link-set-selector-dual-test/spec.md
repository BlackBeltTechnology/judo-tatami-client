# link-set-selector-dual-test Specification

## Purpose
TBD - created by archiving change fix-link-set-selector-rules. Update Purpose after archive.
## Requirements
### Requirement: Synthetic model for LinkSetSelector path

A `TestModelBuilders.buildLinkSetSelectorCreateSupportedModel()` method SHALL create a minimal ESM model that triggers the LinkSetSelector transformation path with create support.

#### Scenario: Model structure triggers link set selector with create

- **GIVEN** an ESM model with OwnerEntity → LinkedEntity via a single-valued (`upper=1`) ASSOCIATION relation with `createable=true` and `setSupported=true`
- **AND** LinkedEntity has view, form, and table defined
- **AND** OwnerEntity has a `TabularReferenceField` referencing the relation (link type)
- **WHEN** the model is transformed via ETL
- **THEN** a `LinkSetSelectorPage` SHALL be created with Set, Back, Filter, Range, and Create::Open actions

### Requirement: Dual ETL/ZETA equivalence test for LinkSetSelector

A dual test SHALL run both ETL and ZETA on the synthetic LinkSetSelector model and assert STRICT equivalence.

#### Scenario: ETL and ZETA produce equivalent LinkSetSelector output

- **WHEN** `buildLinkSetSelectorCreateSupportedModel()` is transformed via both ETL and ZETA
- **THEN** the resulting UI models SHALL be STRICT equivalent (no structural or XMI ID differences)

#### Scenario: Test fails before fix (RED phase)

- **GIVEN** the ZETA `TabularReferenceFieldLinkSetSelectorTransformations` has not been fixed
- **WHEN** the dual test runs
- **THEN** it SHALL fail, documenting differences in Create::Open action presence and XMI IDs

