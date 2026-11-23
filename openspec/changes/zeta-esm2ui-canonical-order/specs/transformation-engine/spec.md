## ADDED Requirements

### Requirement: Container children follow ESM component order
Zeta esm2ui SHALL order `Container.children` of every UI container by the position of each child's ESM source in
its own ESM `Container.components` list (1-based), with position 0 for children without such a source and a stable
sort, so the order equals the ETL order. When a child has several qualifying sources with different positions, the
smallest position SHALL be used and an `Ambiguous canonical position` warning SHALL be logged.

#### Scenario: Mixed widget kinds keep modelled order
- **WHEN** an ESM view holds, in order, a data field, a divider, an action button and a tabular reference field
- **THEN** the UI container's `children` hold their UI counterparts in the same order, equal to the ETL output

#### Scenario: Children from two ESM containers interleave by index
- **WHEN** one UI container receives children created from components of two different ESM containers
- **THEN** the children interleave by their index in their own ESM container, ties in creation order

#### Scenario: Synthesized children come first in creation order
- **WHEN** a UI container receives children that have no ESM component source
- **THEN** they sort before modelled children and keep their creation order

#### Scenario: Ambiguous source positions
- **WHEN** a child is traced from components with different positions
- **THEN** the smallest position is used and `Ambiguous canonical position <id>` is logged at WARN

### Requirement: Canonical order scoped to the transformed actor
Zeta esm2ui SHALL apply the canonical order only to the application of the actor being transformed, once per actor.

#### Scenario: Other actors' applications untouched
- **WHEN** a model has two actors and the second actor is transformed after the first
- **THEN** the order of the first actor's application lists is unchanged by the second transformation
