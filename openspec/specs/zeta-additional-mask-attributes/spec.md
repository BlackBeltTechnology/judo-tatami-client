# zeta-additional-mask-attributes Specification

## Purpose
TBD - created by archiving change fix-remaining-zeta-parity. Update Purpose after archive.
## Requirements
### Requirement: Zeta maps additionalMaskFeatures to additionalMaskAttributes on Table
The Zeta transformation for ESM `Table` and `TabularReferenceField` elements SHALL map `additionalMaskFeatures` entries to `additionalMaskAttributes` on the resulting UI `Table`, matching ETL behaviour.

#### Scenario: Table with additionalMaskFeatures produces Table with additionalMaskAttributes
- **WHEN** an ESM entity has a table with `additionalMaskFeatures` containing one attribute reference
- **THEN** the Zeta-produced UI `Table` has exactly 1 entry in `additionalMaskAttributes`
- **AND** the attribute name matches the original ESM attribute name

#### Scenario: TabularReferenceField with additionalMaskFeatures produces Table with additionalMaskAttributes
- **WHEN** an ESM `TabularReferenceField` has `additionalMaskFeatures` set
- **THEN** the corresponding UI `Table` has the matching `additionalMaskAttributes`

#### Scenario: Dual test additionalMaskAttributes model passes assertDualEquivalent
- **WHEN** `testBugB_additionalMaskAttributesMissing()` runs in `Esm2UiExternalDiffTest`
- **THEN** ETL and Zeta outputs are EQUIVALENT in STRICT comparison mode

