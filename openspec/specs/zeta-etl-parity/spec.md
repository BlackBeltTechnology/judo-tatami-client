# Spec: Zeta ETL Parity

## Capability: Zeta Transformation ETL Equivalence

Zeta transformation must produce output identical to ETL transformation in element count, structure, and XMI IDs.

---

## ADDED Requirements

### Requirement: Shared ActionDefinition Elements

The Zeta transformation MUST reuse ActionDefinition elements across multiple Action elements that reference them, using `ctx.equivalent()` to retrieve shared instances instead of inline creation.

#### Scenario: TransferObjectView ActionDefinitions Are Shared

**Given** a TransferObjectView with multiple RelationFeatures targeting it
**When** Zeta transforms the RelationFeatures to PageDefinitions
**Then** all PageDefinition Actions reference the SAME BackActionDefinition, RefreshActionDefinition, etc. from the TransferObjectView
**And** the total ActionDefinition count matches ETL output

#### Scenario: TransferObjectTable ActionDefinitions Are Shared

**Given** a TransferObjectTable referenced by multiple TabularReferenceFields
**When** Zeta transforms the TabularReferenceFields
**Then** all row actions reference shared ActionDefinitions from the table
**And** no duplicate FilterActionDefinition, OpenPageActionDefinition elements are created

---

### Requirement: Discriminated Element Creation

The Zeta transformation MUST use `ctx.equivalentDiscriminated()` for elements that require unique instances per discriminator context.

#### Scenario: OperationFormCallAction Per PageDefinition

**Given** an OperationForm appearing in multiple view contexts
**When** Zeta transforms the OperationForm for each context
**Then** a unique Action is created per PageDefinition discriminator
**And** each Action has unique XMI ID containing the discriminator

#### Scenario: EnumerationMemberOption Per DataField

**Given** an EnumerationType with members used in multiple DataFields
**When** Zeta transforms the DataFields
**Then** each DataField gets unique Option elements discriminated by the DataField ID
**And** the Option XMI IDs contain the discriminator

---

### Requirement: Missing Transformation Rules

The Zeta transformation MUST implement all transformation rules present in ETL.

#### Scenario: ExportActionDefinition Is Created

**Given** a table or access point with export support enabled
**When** Zeta transforms the element
**Then** an ExportActionDefinition is created
**And** the corresponding Button and Action are created
**And** the XMI ID follows pattern: `{actorType}/(esm/{sourceId})/ExportActionDefinition`

#### Scenario: InlineCreateRowActionDefinition Is Created

**Given** a table with inline row creation support
**When** Zeta transforms the table
**Then** an InlineCreateRowActionDefinition is created
**And** the XMI ID follows pattern: `{actorType}/(esm/{sourceId})/InlineCreateRowActionDefinition`

#### Scenario: GetTemplateActionDefinition Is Created

**Given** an operation form with template support
**When** Zeta transforms the operation form
**Then** a GetTemplateActionDefinition is created
**And** targetType references the correct ClassType

---

## MODIFIED Requirements

### Requirement: Guard Condition Alignment

Zeta transformation guards MUST produce the same set of elements as ETL guards.

#### Scenario: ClassType Generation Matches ETL

**Given** a set of TransferObjectTypes in the ESM model
**When** Zeta applies the ClassType guard
**Then** the same set of ClassTypes are generated as ETL (133 in RackInspect)
**And** no ClassTypes are skipped that ETL would create
**And** no extra ClassTypes are created that ETL would skip

#### Scenario: PageDefinition Generation Matches ETL

**Given** a set of RelationFeatures in the ESM model
**When** Zeta applies the RelationFeatureView guard
**Then** the same set of PageDefinitions are generated as ETL (566 in RackInspect)

---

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

---

## REMOVED Requirements

(None - this spec only adds and modifies requirements)

---

## Related Capabilities

- `add-zeta-transformation` - Original Zeta implementation
- `esm2ui-transformation` - ETL transformation specification

## Test Data Reference

RackInspect benchmark model provides the reference element counts:
- ETL Total: 23,500 elements
- Target Zeta Total: 23,500 elements (currently 26,384)

Key element type targets:
| Type | ETL Count | Current Zeta | Target |
|------|-----------|--------------|--------|
| Action | 5,043 | 4,389 | 5,043 |
| Button | 3,271 | 2,724 | 3,271 |
| Icon | 4,557 | 4,312 | 4,557 |
| OpenPageActionDefinition | 307 | 938 | 307 |
| BackActionDefinition | 301 | 548 | 301 |
| RefreshActionDefinition | 304 | 580 | 304 |
| FilterActionDefinition | 213 | 612 | 213 |
| PageDefinition | 566 | 535 | 566 |
| ClassType | 133 | 115 | 133 |
| ExportActionDefinition | 90 | 0 | 90 |
| InlineCreateRowActionDefinition | 76 | 0 | 76 |
