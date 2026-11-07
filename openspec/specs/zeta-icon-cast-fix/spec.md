# zeta-icon-cast-fix Specification

## Purpose
TBD - created by archiving change fix-remaining-zeta-parity. Update Purpose after archive.
## Requirements
### Requirement: Zeta Icon rule produces a separate UI Icon object with iconName
The Zeta transformation for ESM `Icon` visual elements SHALL produce both a `UI::IconImage` (the visual element container) and a separate `UI::Icon` object (with `iconName`) assigned to `IconImage.icon`, matching the ETL rules `IconVisualElement` and `IconIcon`.

#### Scenario: Icon with non-empty iconName produces IconImage with nested Icon
- **WHEN** an ESM `Icon` visual element has a non-empty `iconName` property
- **THEN** Zeta transformation produces a `UI::IconImage` element
- **AND** the `IconImage.icon` field is set to a `UI::Icon` object with the matching `iconName`
- **AND** the transformation does NOT throw a `ClassCastException`

#### Scenario: Dual test Icon model passes assertDualEquivalent
- **WHEN** `testBugA_iconClassCastException()` runs in `Esm2UiExternalDiffTest` with the icon synthetic model
- **THEN** ETL and Zeta outputs are EQUIVALENT in STRICT comparison mode

