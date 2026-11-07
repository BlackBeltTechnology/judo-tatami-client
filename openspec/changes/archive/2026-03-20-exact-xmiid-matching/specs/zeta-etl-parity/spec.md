## MODIFIED Requirements

### Requirement: XMI ID Consistency

Zeta transformation MUST generate XMI IDs that are **exactly identical** to ETL output — not just structurally similar. The dual-test comparison SHALL use exact string equality for XMI ID matching.

#### Scenario: ActionDefinition IDs Match ETL Pattern
- **WHEN** any ActionDefinition is created by Zeta
- **THEN** its XMI ID is an exact string match to the ETL-generated ID for the same source element

#### Scenario: Discriminated Element IDs Include Discriminator
- **WHEN** an element is created via equivalentDiscriminated
- **THEN** its XMI ID includes both the rule name and the discriminator context and is an exact string match to ETL

#### Scenario: All rule-level element IDs match ETL exactly
- **WHEN** any element is created by a Zeta transformation rule
- **THEN** its XMI ID is character-for-character identical to the ETL-generated ID for the same source element and rule
