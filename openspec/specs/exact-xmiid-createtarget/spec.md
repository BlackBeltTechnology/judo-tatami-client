# Spec: Exact XMI ID CreateTarget

## Capability: Explicit XMI ID assignment on all Zeta createTarget and inline element creation calls

---

### Requirement: Explicit XMI ID on all rule-level createTarget calls

Every Zeta transformation rule that calls `ctx.createTarget(Class)` MUST pass an explicit suffix matching the ETL rule's `setId()` pattern, using `ctx.createTarget(Class, source, suffix)`.

#### Scenario: Single-target rule produces ETL-matching ID
- **WHEN** a Zeta rule with `@TransformRule(name = "ClassType")` transforms source element with ESM ID `_abc123` for actor `GenericUser`
- **THEN** the created target has XMI ID `GenericUser/(esm/_abc123)/ClassType`

#### Scenario: Suffix matches ETL rule name exactly
- **WHEN** a Zeta rule creates a target with suffix `"AccessViewPageDefinition"`
- **THEN** the generated XMI ID ends with `/AccessViewPageDefinition` matching the ETL rule `t.setId(actorType.name + "/(esm/" + s.getId() + ")/AccessViewPageDefinition")`

---

### Requirement: Explicit XMI ID on inline element creation

Helper methods that create additional elements (Actions, ActionDefinitions, Icons, Buttons) outside rule context MUST use `ctx.buildSourceBasedId(source, suffix)` + `ctx.createTarget(Class, String)` to assign ETL-matching IDs.

#### Scenario: Inline Action in helper method gets correct ID
- **WHEN** a helper method `createBackAction(ctx, source)` creates an Action for source element `_xyz789` and actor `GenericUser`
- **THEN** the Action has XMI ID `GenericUser/(esm/_xyz789)/AccessViewBackAction` (matching ETL)

#### Scenario: Inline ActionDefinition in helper method gets correct ID
- **WHEN** a helper method creates a `BackActionDefinition` for source element `_xyz789`
- **THEN** the ActionDefinition has XMI ID matching the ETL pattern for that specific action definition rule

---

### Requirement: Multi-target rules use distinct suffixes

Rules that call `createTarget()` multiple times MUST pass a unique suffix for each call, matching the ETL ID for each element.

#### Scenario: DataTypeOperation rule creates EnumerationType and EnumerationMembers
- **WHEN** the `BooleanOperation` rule creates an `EnumerationType` and an `EnumerationMember`
- **THEN** the EnumerationType has suffix `"BooleanOperation"` and the EnumerationMember has suffix `"BooleanOperationEquals"` matching ETL exactly
