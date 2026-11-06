## Context

The Esm2UI Zeta transformation produces 50 differences compared to ETL for the Northwind model. The 4 root causes are independent bugs that can be fixed separately.

## Goals / Non-Goals

- Goals: Achieve EQUIVALENT comparison for UI stage in `FullPipelineComparisonTest`
- Non-Goals: Addressing XMI ID collisions (separate issue), optimizing Zeta performance

## Decisions

### 1. NavigationItem Label — Use shared extension method

**Decision:** Replace local `getUiLabel(MenuItemAccess)` with `EsmVisualElementExtensions.getUiLabel(source)`.

**Rationale:** The shared method correctly implements the ETL logic:
- Falls back to `source.getName()` (not `access.getAccess().getName()`)
- Applies `firstToUpperCase()` + camelCase-to-spaces regex
- Returns `""` if both label and name are null

The local method was a simplified version using the wrong fallback property.

### 2. Button Stretch — Add setVisualProperties call

**Decision:** Call `setVisualProperties()` in `ActionButtonTransformations` instead of only `setConditionalProperties()`.

**Rationale:** ETL `actionButton.etl` calls `t.setVisualProperties(s)` which maps all visual properties including stretch. Zeta only calls `setConditionalProperties()` which omits stretch, causing default `NONE`.

**Alternative considered:** Adding only `setStretch()` inline. Rejected because `setVisualProperties()` maps other properties too and staying consistent with ETL is safer.

### 3. Operation Faults — Fix ClassType resolution for inherited operations

**Decision:** Investigate ETL resolution path for `s.eContainer.equivalent("ClassType")` when operations are inherited. The fix depends on whether ETL creates separate operation instances per subclass.

**Risk:** Least understood issue — may require tracing ETL execution for `InternationalOrderInfo` vs `OrderInfo`.

### 4. Page dataElement — Align guard conditions

**Decision:** Ensure Zeta guards for operation form pages match ETL exactly for mapped vs unmapped distinction.

**Rationale:** ETL has separate rules: `OperationFormMappedInputSelectorCallOperationPageDefinition` (sets `dataElement = uiOp`) vs `OperationUnmappedInputPageDefinition` (sets `dataElement = uiOp.input`). Zeta may be matching the wrong rule for `changeShipment`.

## Open Questions

- Does the stretch fix account for ~42 of the 50 diffs? (Need to re-run test with increased `maxDifferences` to confirm)
- Are the XMI ID collisions on `ExternalUser/TabularReferenceField*` a separate concern or related to these diffs?
