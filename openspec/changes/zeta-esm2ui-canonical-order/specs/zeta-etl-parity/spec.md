## ADDED Requirements

### Requirement: Tabular reference field filter attribute type
Zeta esm2ui SHALL resolve `TabularFilter.attributeType` as ETL `mapAttributeType` does, with the ClassType of the
filter's tabular's container as target. For a tabular reference field the target is undefined, so `attributeType`
SHALL be the attribute of the filtered member's own declaring ClassType and SHALL NOT be resolved against the
ClassType of the enclosing view or form.

#### Scenario: Filter on a reference field inside a view
- **WHEN** a view contains a tabular reference field with a filter on an attribute of the relation target
- **THEN** the filter's `attributeType` is the attribute of the target's ClassType, equal to the ETL output

#### Scenario: Filter on an inherited member of a reference field target
- **WHEN** the filter is on an attribute the relation target inherits
- **THEN** the `attributeType` is the declaring ClassType's attribute and no clone is created

### Requirement: Transfer object table filter clones inherited attributes
For a `TabularFilter` of a transfer object table directly in a transfer object type, Zeta esm2ui SHALL use the
type's ClassType attribute of that name and SHALL create a clone attribute (with `originalAttributeType` set) in that
ClassType when the filtered member is not declared there, as ETL does.

#### Scenario: Own member
- **WHEN** a transfer object table filters a member declared on its transfer object type
- **THEN** the filter's `attributeType` is that ClassType's attribute

#### Scenario: Inherited member
- **WHEN** a transfer object table filters a member declared on a supertype
- **THEN** the filter's `attributeType` is a clone in the table's ClassType whose `originalAttributeType` is the
  supertype attribute, equal to the ETL output

### Requirement: Button style copied only when non-empty
Zeta esm2ui SHALL copy `buttonStyle` of a tabular reference field button only when the ESM value is non-null and
non-empty, as ETL `isDefined()` does.

#### Scenario: Null and empty button style
- **WHEN** the ESM `buttonStyle` is null or the empty string
- **THEN** the UI button has no `buttonStyle` value

#### Scenario: Non-empty button style
- **WHEN** the ESM `buttonStyle` is `text`
- **THEN** the UI button has `buttonStyle` `text`

### Requirement: Discriminated ids for tabular reference field link actions
Zeta esm2ui SHALL create the tabular reference field link actions of access views with discriminated ids
(`.../<Rule>/(discriminator/<disc>)`), equal to ETL, and SHALL NOT log `XMI ID COLLISION DETECTED` for them. This
supersedes the "NOT NEEDED" requirement of `fix-esm2ui-zeta-ui-differences`.

#### Scenario: Same reference field reached from two accesses
- **WHEN** two access relations expose views that contain the same tabular reference field
- **THEN** each access gets its own link actions with distinct discriminated ids equal to the ETL ids
- **AND** no `XMI ID COLLISION DETECTED` error is logged
