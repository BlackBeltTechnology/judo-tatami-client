## ADDED Requirements

### Requirement: VIRTUAL ActionButton produces CustomActionDefinition in Zeta
When an `ActionButton` has `action = Action.VIRTUAL` and its containing `TransferObjectType` is generated, Zeta SHALL produce a `CustomActionDefinition` with `actionName = "VIRTUAL"` and set `buttonStyle = "contained"` on the resulting `Button`, matching ETL output exactly.

#### Scenario: VIRTUAL button has actionDefinition set
- **WHEN** an `ActionButton` with `action=VIRTUAL` is transformed by Zeta
- **THEN** the output `Button.actionDefinition` SHALL be a `CustomActionDefinition`
- **THEN** `CustomActionDefinition.actionName` SHALL equal `"VIRTUAL"`

#### Scenario: VIRTUAL button has buttonStyle contained
- **WHEN** an `ActionButton` with `action=VIRTUAL` is transformed by Zeta
- **THEN** the output `Button.buttonStyle` SHALL equal `"contained"`

#### Scenario: VIRTUAL button XMI ID matches ETL
- **WHEN** an `ActionButton` with `action=VIRTUAL` is transformed by both ETL and Zeta
- **THEN** the XMI ID of the produced `CustomActionDefinition` SHALL match between ETL and Zeta outputs

#### Scenario: Dual test passes after fix
- **WHEN** `testProb03_virtualActionButton` dual test is run without `@Disabled`
- **THEN** `assertDualEquivalent` SHALL pass with zero structural and XMI ID differences
