# Spec: Deferred Containment

## Capability: Defer EMF containment mutations during parallel transformation execution and replay them single-threaded at rule barriers

### Requirement: Containment operations are deferred during parallel execution
When `deferredContainment` is enabled on TransformationContext, all EMF containment mutations (list adds and single-valued containment setters) on target elements created via `createTarget()` SHALL be queued in a `ConcurrentLinkedQueue<ContainmentOp>` instead of executing immediately. Attribute sets and non-containment reference sets SHALL execute immediately on the delegate.

#### Scenario: List containment add is deferred
- **WHEN** a transformation rule calls `parent.getChildren().add(child)` on a target element during a parallel phase with deferred containment enabled
- **THEN** the add operation is queued as a `ContainmentOp.AddToList` with a sequence number, and the delegate's `children` list is NOT modified

#### Scenario: Single-valued containment set is deferred
- **WHEN** a transformation rule calls `button.setIcon(icon)` (containment reference) during a parallel phase with deferred containment enabled
- **THEN** the set operation is queued as a `ContainmentOp.SetReference`, and the delegate's `icon` field is NOT modified until commit

#### Scenario: Attribute set is immediate
- **WHEN** a transformation rule calls `target.setName("foo")` (attribute, not containment) during a parallel phase with deferred containment enabled
- **THEN** the attribute is set immediately on the delegate EMF object

#### Scenario: Non-containment reference set is immediate
- **WHEN** a transformation rule calls `target.setTargetType(classType)` (non-containment reference) during a parallel phase with deferred containment enabled
- **THEN** the reference is set immediately on the delegate EMF object

### Requirement: Deferred containment ops are committed single-threaded at rule barrier
The `commitContainmentOps()` method SHALL drain all queued containment operations, sort them by sequence number, and replay them on the real EMF model in a single thread.

#### Scenario: Commit at rule barrier preserves ordering
- **WHEN** Thread A queues `container.children.add(buttonA)` (seq=10) and Thread B queues `container.children.add(buttonB)` (seq=5) during parallel execution
- **THEN** after `commitContainmentOps()`, `buttonB` appears before `buttonA` in `container.children` (lower sequence first)

#### Scenario: Committed containment is visible to next rule
- **WHEN** Rule 1 defers `page.actions.add(action)` and the barrier commits it
- **THEN** Rule 2 executing after the barrier can read `action` from `page.getActions()`

### Requirement: Read-after-write consistency for single-valued containment
When a transformation rule sets a single-valued containment reference via the proxy (e.g., `button.setIcon(icon)`), subsequent reads through the same proxy (e.g., `button.getIcon()`) SHALL return the pending value before commit.

#### Scenario: Read pending containment value
- **WHEN** a rule calls `button.setIcon(icon)` followed by `button.getIcon()` in the same thread
- **THEN** `getIcon()` returns `icon` (the pending value), even though the delegate's icon is still null

### Requirement: Deferred containment is opt-in and backward compatible
The deferred containment mechanism SHALL be opt-in via `TransformationContext.enableDeferredContainment()`. When disabled (default), all containment operations execute immediately as before.

#### Scenario: Sequential mode is unaffected
- **WHEN** `enableDeferredContainment()` is NOT called
- **THEN** `createTarget()` returns unwrapped EMF objects and all containment mutations execute immediately

### Requirement: Parallel ZETA produces equivalent output to sequential
When parallel execution is enabled with deferred containment, the ZETA transformation output SHALL be element-by-element equivalent to the sequential ZETA output and the ETL output.

#### Scenario: All correctness test models pass with parallel ZETA
- **WHEN** `Esm2UiCorrectnessTest` runs with `parallel(true)` for ZETA mode
- **THEN** all 9 models (ActionGroupTest, ApplicationSelectionTest, CRUDActionsTest, CardsAndLabelsTest, DebateTest, OperationParametersTest, RelationTest, SimpleOrderManagement, rackinspect) report EQUIVALENT
