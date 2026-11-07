## ADDED Requirements

### Requirement: Layout property values must match ETL output exactly

All ZETA layout property assignments SHALL produce values identical to ETL for the same ESM input.

#### Scenario: dialogSize default
- **WHEN** an ESM element has dialogSize=XS
- **THEN** ZETA SHALL produce UI dialogSize=XS (not MD)

#### Scenario: Container stretch
- **WHEN** ZETA creates a non-Component Container
- **THEN** `stretch` SHALL be `BOTH` (matching ETL's `container.etl`)

#### Scenario: Container mainAxisAlignment
- **WHEN** ZETA converts Justify to MainAxisAlignment
- **THEN** the conversion SHALL match ETL's `getEffectiveJustify()` → MainAxisAlignment mapping exactly

#### Scenario: Container crossAxisAlignment with grow override
- **WHEN** a HORIZONTAL container has all children with `isVerticalGrow() == true`
- **THEN** `crossAxisAlignment` SHALL be `STRETCH` (matching ETL's special case)

#### Scenario: isInCard hierarchy walk
- **WHEN** ZETA computes `isInCard` for a VisualElement
- **THEN** the containment hierarchy walk SHALL match ETL's logic (checking `frame` on ancestor containers)

#### Scenario: onBlur default
- **WHEN** an ESM component has `onBlur` undefined/false
- **THEN** ZETA SHALL NOT set `onBlur` (leaving it null, not false)

### Files
- `ContainerTransformations.java` — conversion helpers
- `GroupTransformations.java` — conversion helpers
- `UiVisualElementExtensions.java` — isInCard logic
- Various visual element transformations — property assignments
