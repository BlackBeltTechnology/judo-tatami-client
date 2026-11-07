## ADDED Requirements

### Requirement: ButtonGroup FAB transformation
The transformation SHALL map `ESM!ActionGroup.isFloatingActionButton` to `UI!ButtonGroup.isFab`. The mapping SHALL always be applied regardless of the value.

#### Scenario: ActionGroup with isFloatingActionButton=true
- **WHEN** an ESM ActionGroup has `isFloatingActionButton` set to `true`
- **THEN** the generated UI ButtonGroup SHALL have `isFab` set to `true`

#### Scenario: ActionGroup with isFloatingActionButton=false (default)
- **WHEN** an ESM ActionGroup has `isFloatingActionButton` set to `false` (or default)
- **THEN** the generated UI ButtonGroup SHALL have `isFab` set to `false`

### Requirement: ButtonGroup alignment transformation
The transformation SHALL map `ESM!ActionGroup.alignment` (ActionGroupAlignment enum) to `UI!ButtonGroup.alignment` (Alignment enum). The mapping SHALL always be applied.

The enum mapping SHALL be:
| ESM ActionGroupAlignment | UI Alignment |
|--------------------------|-------------|
| TOP_LEFT | TOP_LEFT |
| TOP_RIGHT | TOP_RIGHT |
| BOTTOM_LEFT | BOTTOM_LEFT |
| BOTTOM_RIGHT | BOTTOM_RIGHT |

#### Scenario: ActionGroup with alignment=TOP_LEFT
- **WHEN** an ESM ActionGroup has `alignment` set to `TOP_LEFT`
- **THEN** the generated UI ButtonGroup SHALL have `alignment` set to `UI!Alignment#TOP_LEFT`

#### Scenario: ActionGroup with default alignment (BOTTOM_RIGHT)
- **WHEN** an ESM ActionGroup has default `alignment` (BOTTOM_RIGHT)
- **THEN** the generated UI ButtonGroup SHALL have `alignment` set to `UI!Alignment#BOTTOM_RIGHT`

### Requirement: ButtonGroup FAB and alignment test coverage
Unit tests SHALL verify that `isFab` and `alignment` are correctly transformed from ESM ActionGroup to UI ButtonGroup.

#### Scenario: Test ActionGroup FAB and alignment transformation
- **WHEN** a test builds an ESM ActionGroup with `isFloatingActionButton=true` and `alignment=TOP_LEFT` on a TransferObjectView and runs `transform()`
- **THEN** the generated UI ButtonGroup SHALL have `isFab=true` and `alignment=Alignment.TOP_LEFT`
- **AND** this test SHALL be implemented as `testActionGroupFabAndAlignment()` in `Esm2UiVisualElementTest`
