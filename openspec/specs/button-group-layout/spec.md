# Button Group Layout

## Overview

Maps ESM `ActionGroup` layout properties (`isFloatingActionButton`, `alignment`) to `UI!ButtonGroup` properties.

## Requirements

### Requirement: ButtonGroup FAB transformation

`ESM!ActionGroup.isFloatingActionButton` SHALL be mapped to `UI!ButtonGroup.isFab`, always.

#### Scenario: FAB flag is propagated
- **WHEN** an ESM `ActionGroup` has `isFloatingActionButton = true`
- **THEN** the produced `UI!ButtonGroup.isFab` SHALL be `true`

### Requirement: ButtonGroup alignment transformation

`ESM!ActionGroup.alignment` (ActionGroupAlignment) SHALL be mapped to `UI!ButtonGroup.alignment` (Alignment).

Enum mapping: `TOP_LEFT→TOP_LEFT`, `TOP_RIGHT→TOP_RIGHT`, `BOTTOM_LEFT→BOTTOM_LEFT`, `BOTTOM_RIGHT→BOTTOM_RIGHT`.

#### Scenario: Alignment is propagated
- **WHEN** an ESM `ActionGroup` has `alignment = TOP_LEFT`
- **THEN** the produced `UI!ButtonGroup.alignment` SHALL be `Alignment.TOP_LEFT`

### Requirement: Test coverage

Test `testActionGroupFabAndAlignment()` in `Esm2UiVisualElementTest` SHALL verify `isFab=true` and `alignment=Alignment.TOP_LEFT` for an ActionGroup with those ESM values.
