## ADDED Requirements

### Requirement: Button icon names must use generic "::Icon" suffix

All button icon rules in TransferObjectView and TransferObjectForm transformations SHALL use `source.getName() + "::Icon"` for the icon name, matching ETL's `s.name.anchor("Icon")` pattern.

#### Scenario: View button icons
- **WHEN** ZETA creates BackButtonIcon, RefreshButtonIcon, DeleteButtonIcon, UpdateButtonIcon, or CancelButtonIcon for a TransferObjectView
- **THEN** `target.name` SHALL be `source.getName() + "::Icon"` (NOT `::BackIcon`, `::RefreshIcon`, etc.)

#### Scenario: Form button icons
- **WHEN** ZETA creates BackButtonIcon or CreateButtonIcon for a TransferObjectForm
- **THEN** `target.name` SHALL be `source.getName() + "::Icon"` (NOT `::BackIcon`, `::CreateIcon`, etc.)

### Files
- `TransferObjectViewTransformations.java` — ~5 icon name string replacements
- `TransferObjectFormTransformations.java` — ~2 icon name string replacements
