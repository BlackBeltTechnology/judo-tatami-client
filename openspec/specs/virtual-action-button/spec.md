# Virtual Action Button

## Overview

Transforms ESM `ActionButton` with `action == Action#VIRTUAL` to a `UI!Button` with a `CustomActionDefinition(actionName="VIRTUAL")` and `buttonStyle="contained"`. Also covers ActionButton placement in ActionGroup.

## Requirements

### Requirement: VIRTUAL ActionButton action definition

The transformation SHALL produce a `UI!CustomActionDefinition` with `actionName="VIRTUAL"` for ESM ActionButtons with `action == Action#VIRTUAL`. This supports custom frontend-implemented buttons.

#### Scenario: ActionButton with VIRTUAL action
- **WHEN** an ESM ActionButton has `action` set to `VIRTUAL`
- **THEN** the transformation SHALL create a `CustomActionDefinition` with `actionName` set to `"VIRTUAL"`
- **AND** the generated UI Button SHALL reference this action definition
- **AND** the Button SHALL have `buttonStyle` set to `"contained"`

#### Scenario: VIRTUAL button XMI ID matches ETL
- **WHEN** an `ActionButton` with `action=VIRTUAL` is transformed by both ETL and Zeta
- **THEN** the XMI ID of the produced `CustomActionDefinition` SHALL match between ETL and Zeta outputs

#### Scenario: Dual test passes
- **WHEN** `testProb03_virtualActionButton` dual test is run without `@Disabled`
- **THEN** `assertDualEquivalent` SHALL pass with zero structural and XMI ID differences

### Requirement: ActionButton placement in ActionGroup

When an ESM ActionButton is a direct child of an ActionGroup (via the `actions` containment reference), the generated UI Button SHALL be placed in the parent ButtonGroup's `buttons` collection (not in `children`). This matches the existing OperationForm placement pattern.

#### Scenario: ActionButton inside ActionGroup
- **WHEN** an ESM ActionButton's `eContainer` is an `ActionGroup`
- **THEN** the generated UI Button SHALL be added to `eContainer.uiContainer().buttons`

#### Scenario: ActionButton standalone (not in ActionGroup)
- **WHEN** an ESM ActionButton's `eContainer` is NOT an `ActionGroup`
- **THEN** the generated UI Button SHALL be added to `eContainer.uiContainer().children` (existing behavior)

### Requirement: VIRTUAL ActionButton test coverage

Unit tests SHALL verify VIRTUAL ActionButton transformation and ActionButton placement within ActionGroup.

#### Scenario: Test VIRTUAL ActionButton produces CustomActionDefinition
- **WHEN** a test builds an ESM ActionButton with `Action.VIRTUAL` and runs `transform()`
- **THEN** the generated UI Button SHALL have `actionDefinition` of type `CustomActionDefinition` with `actionName="VIRTUAL"` and `buttonStyle="contained"`
- **AND** this test SHALL be implemented as `testVirtualActionButton()` in `Esm2UiVisualElementTest`

#### Scenario: Test ActionButton and OperationForm mixed in ActionGroup
- **WHEN** a test builds an ESM ActionGroup containing both an `ActionButton(VIRTUAL)` and an `OperationForm` and runs `transform()`
- **THEN** both SHALL appear as `buttons` in the generated ButtonGroup
- **AND** this test SHALL be implemented as `testActionButtonInActionGroup()` in `Esm2UiVisualElementTest`
