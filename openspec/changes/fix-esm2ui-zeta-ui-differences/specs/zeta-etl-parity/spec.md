## MODIFIED Requirements

### Requirement: Stretch Default Matches ETL

The Zeta transformation MUST map `Component.stretch` using direct enum comparison, matching ETL's `visualElement.eol` lines 28-36. In ETL, unset enum values return the **default literal** (`NONE`, value=0) which matches the `NONE` case — they do NOT fall through to the `BOTH` branch.

**Key insight:** The previous `eIsSet()` approach was incorrect. In Epsilon ETL, `component.stretch` for an unset value returns the default enum literal (`NONE`), not `undefined`. So unset stretch correctly matches the `NONE` case.

**Implementation:** Remove all `eIsSet` checks and use direct `getStretch()` comparison in:
- `UiVisualElementExtensions.setVisualProperties()` (shared path)
- 9 inline `asUiStretch()` call sites (DataField, ActionButton, Group, OperationForm, Divider, Placeholder, TextField, Icon, TabularReferenceFieldButton)

#### Scenario: Component with unset stretch maps to NONE

- **WHEN** a UI element is created from an ESM Component where `stretch` was never explicitly set in XMI
- **THEN** `getStretch()` returns `NONE` (EMF default for first enum literal)
- **AND** the UI element's stretch SHALL be `NONE`
- **AND** this SHALL NOT default to `BOTH`

#### Scenario: Component with explicitly set stretch maps correctly

- **WHEN** `stretch = NONE` → UI stretch SHALL be `NONE`
- **WHEN** `stretch = HORIZONTAL` → UI stretch SHALL be `HORIZONTAL`
- **WHEN** `stretch = VERTICAL` → UI stretch SHALL be `VERTICAL`
- **WHEN** `stretch = BOTH` → UI stretch SHALL be `BOTH`

#### Scenario: All 9 external models report EQUIVALENT after fix

- **WHEN** rackinspect, ActionGroupTest, ApplicationSelectionTest, CRUDActionsTest, CardsAndLabelsTest, DebateTest, OperationParametersTest, RelationTest, SimpleOrderManagement are transformed with Zeta
- **THEN** all SHALL report EQUIVALENT with 0 structural differences

### Requirement: Table icon creation from abstract TabularTable

The Zeta transformation MUST create Icon elements on Table elements when `iconName` is defined, matching ETL's `TabularTable` abstract rule behavior.

#### Scenario: TransferObjectTable inherits icon creation

- **WHEN** a TransferObjectTable with a non-null `iconName` is transformed
- **THEN** an Icon element SHALL be created and set on the Table's `icon` property
- **AND** the Icon's XMI ID SHALL follow pattern `{actorType}/(esm/{sourceId})/Icon`

## REMOVED Requirements

### Requirement: ETL operation form parameter eagerness (CANCELLED)

**Removed:** The design assumed `mapParameterTypes` is idempotent. Investigation proved this wrong — calling it early creates 50+ value mismatches per model. The ETL `OperationType` rule already calls `mapParameterTypes(null, null)` at line 23, so `uiOp.input`/`uiOp.output` ARE set for non-inherited operations. The apparent dataElement diffs were actually stretch mismatches truncated at 50.

### Requirement: Discriminated XMI IDs for TabularReferenceFieldLink actions (NOT NEEDED)

**Removed:** After the stretch fix, all 9 external models report EQUIVALENT. The XMI ID collisions were a secondary issue that no longer manifests in correctness tests.
