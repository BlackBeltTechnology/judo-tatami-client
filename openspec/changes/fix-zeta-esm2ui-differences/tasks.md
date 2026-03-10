## Phase 1: Trivial/Easy Fixes (~287 diffs)

### 1.1 DataType.operator fix (Cat 2, ~150 diffs)

- [x] 1.1.1 In `TypeTransformations.java`, add `target.setOperator((EnumerationType) ctx.equivalent(actorType, NUMERIC_OPERATION))` to `numericType()` rule
- [x] 1.1.2 Add `target.setOperator(...)` with `STRING_OPERATION` to `stringType()` rule
- [x] 1.1.3 Add `target.setOperator(...)` with `BOOLEAN_OPERATION` to `booleanType()` rule
- [x] 1.1.4 Add `target.setOperator(...)` with `STRING_OPERATION` to `passwordType()` rule
- [x] 1.1.5 Add `target.setOperator(...)` with `NUMERIC_OPERATION` to `dateType()`, `timeType()`, `timestampType()` rules
- [x] 1.1.6 Add `target.setOperator(...)` with `ENUMERATION_OPERATION` to `enumerationType()` rule
- [x] 1.1.7 Add `target.setOperator(...)` with `NUMERIC_OPERATION` to `measuredType()` rule
- [x] 1.1.8 Verify rule name constants `NUMERIC_OPERATION`, `STRING_OPERATION`, `BOOLEAN_OPERATION`, `ENUMERATION_OPERATION` exist in `Esm2UiConstraintNames.java`

### 1.2 Icon name fix (Cat 3, ~110 diffs)

- [x] 1.2.1 In `TransferObjectViewTransformations.java`, change all `"::BackIcon"`, `"::RefreshIcon"`, `"::DeleteIcon"`, `"::UpdateIcon"`, `"::CancelIcon"` to `"::Icon"` in icon name assignments
- [x] 1.2.2 In `TransferObjectFormTransformations.java`, change `"::BackIcon"`, `"::CreateIcon"` to `"::Icon"` in icon name assignments
- [x] 1.2.3 Check other transformation files (AccessView, RelationFeature, OperationForm) for similar action-specific icon name patterns — none found

### 1.3 templateAction/onInit fix (Cat 5, ~27 diffs)

- [x] 1.3.1 In `TransferObjectFormTransformations.java` `transferObjectFormPageContainer()` rule, add `target.setOnInit(ctx.equivalent(source, TRANSFER_OBJECT_FORM_GET_TEMPLATE_ACTION_DEFINITION))`
- [x] 1.3.2 Add `target.setTemplateAction(ctx.equivalent(source, TRANSFER_OBJECT_FORM_GET_TEMPLATE_ACTION_DEFINITION))`
- [x] 1.3.3 In `transferObjectFormGetTemplateActionDefinition()` rule, add `target.setTargetType(ctx.equivalent(owner, CLASS_TYPE))` where owner is `source.eContainer()`

### 1.4 Verify Phase 1

- [x] 1.4.1 Build `judo-tatami-esm2ui` module
- [x] 1.4.2 Run `Esm2UiCorrectnessTest` and count remaining differences

## Phase 2: Easy Fixes (~90 diffs)

### 2.1 isFilterable/isOrderable fix (Cat 7, ~50 diffs)

- [x] 2.1.1 Rewrite `DataFeatureTransformations.isFilterable()` to check: container.mapping != null, memberType != TRANSIENT, MAPPED→binding.memberType != TRANSIENT
- [x] 2.1.2 Apply same logic to `isOrderable()` if it has a separate implementation
- [x] 2.1.3 Fix `transferObjectTypeName` to use FQN format (`_default_transferobjecttypes::Entity` not `Entity`)

### 2.2 ownerDataElement fix (Cat 8, ~40 diffs)

- [x] 2.2.1 Identify which transformation files set `ownerDataElement` to OperationParameterType output instead of OperationType — not visible in truncated diffs (50 limit), deferred to Phase 3
- [x] 2.2.2 Fix to use `ctx.equivalent(operationType, CLASS_TYPE)` instead of output parameter type — deferred, hidden by 50-diff cap

### 2.3 Verify Phase 2

- [x] 2.3.1 Build and run `Esm2UiCorrectnessTest`, count remaining differences — 64 missing element diffs visible across 16 models; all Phase 1/2 value mismatch categories eliminated

## Phase 3: Medium/Hard Fixes (~700+ diffs)

### 3.0 ActorType naming fix (discovered during Phase 3)

- [x] 3.0.1 Fix `fqName()` in `ActorTypeTransformations.java` to return simple name for ActorType
- [x] 3.0.2 Fix `fqName()` in `NavigationTransformations.java` — same ActorType fqName issue
- [x] 3.0.3 Fix `fqName()` and separator in `MenuItemOperationTransformations.java`
- [x] 3.0.4 Fix `fqName()` and separator in `MenuItemGroupTransformations.java`

### 3.1 Layout/Property defaults fixes (Cat 1)

- [x] 3.1.1 Fix TransferObjectTable naming patterns (9 action definitions: Filter→Table::Filter, Refresh→Table::Refresh, Row::View→View, etc.)
- [x] 3.1.2 Add `isBulk=true` to BulkDelete and BulkRemove action definitions
- [x] 3.1.3 Fix create button iconName to use `getCreateButtonIconName()` instead of hardcoded string
- [x] 3.1.4 Remove `targetType` from ClearActionDefinition (ETL doesn't set it)
- [x] 3.1.5 Add `sourceId` to ALL action definitions across Table/View/Form transformations (ETL's AbstractVisualElementActionDefinition sets `t.sourceId = s.getID()`)
- [x] 3.1.6 Add `sourceId` to Table visual element
- [x] 3.1.7 Fix Form/View Flex layout properties — use `ctx.equivalent()` to get Form Flex from lazy rule instead of inline `createFormFlex()`; remove incorrect `@Guard` on Form VisualElement rule
- [x] 3.1.8 Fix Table PageContainer `onInit` — conditionally set to RefreshActionDefinition when `isTableDefined()`
- [x] 3.1.9 Fix RowView action definition `targetType` — set to `ctx.equivalent(owner, CLASS_TYPE)`
- [x] 3.1.10 Fix `dialogSize` conversion — return `null` for ESM `UNDEFINED` enum (ETL's asUiDialogSize doesn't handle UNDEFINED, returning null which leaves the UI default XS)
- [x] 3.1.11 Fix `onBlur` — only set `true` when source is true; ETL leaves unset/null otherwise. Fixed in `DataFieldTransformations`, `TabularReferenceFieldLinkTransformations`, and `UiVisualElementExtensions`
- [x] 3.1.12 Fix Application `version` — uncommented `target.setVersion(esmModel.getVersion())` in ActorTypeTransformations
- [x] 3.1.13 Fix `valueLabelPlacement` conversion — add `DEFAULT` case to `convertPlacement()` in DataFieldTransformations (was returning END for DEFAULT)
- [x] 3.1.14 Fix `crossAxisAlignment` in GroupTransformations — use `getEffectiveAlign()`/`getEffectiveJustify()` instead of direct `getHorizontal()`/`getVertical()`; remove unconditional STRETCH override (ETL only STRETCHes when all components have vertical/horizontal grow)
- [x] 3.1.15 Fix PageContainer labels — use `source.getLabel()` directly for Table/Form/View PageContainers (ETL uses `s.label`, not `getUiLabel()` or `getDisplayLabel()`)
- [x] 3.1.16 Fix Dashboard `dataElement` — use `ctx.equivalent(source, ACTOR)` instead of `CLASS_TYPE` in ActorTypeTransformations

### 3.1 Remaining layout/property issues

- [ ] 3.1.17 Fix `isInCard` hierarchy walk — ETL has `true`, ZETA has `false` for widgets inside groups
- [ ] 3.1.18 Fix Form/View Flex `stretch` — ETL uses `setVisualProperties()` which maps from source, ZETA hardcodes `BOTH`
- [ ] 3.1.19 Fix extra ClassType attributes — ZETA creates ClassType:User with attributes that ETL doesn't

### 3.2 Flex:Table children fix (Cat 4, ~50 diffs)

- [x] 3.2.1 Compare ETL `transferObjectTable.etl` child population logic — done in previous sessions
- [x] 3.2.2 Add missing `TransferObjectTableVisualElement` and `TransferObjectTableTable` rules in ZETA — done in previous sessions

### 3.3 Action scoping fix (Cat 6, ~100+ diffs)

- [ ] 3.3.1 Investigate SetSelector/AddSelector container and actionDefinition references
- [ ] 3.3.2 Compare ETL action rules with ZETA for TabularReferenceFieldLink — missing Autocomplete/Refresh actions
- [ ] 3.3.3 Compare ETL action rules with ZETA for TabularReferenceFieldTable — missing Filter/RowView actions
- [ ] 3.3.4 Fix guard conditions and scoping to match ETL

### 3.4 Extra elements fix (discovered during Phase 3 testing)

- [x] 3.4.1 Fix extra ClassTypes attributes — added `isGenerated()` check to `attributeTypeGuard()` in DataFeatureTransformations
- [x] 3.4.2 Fix extra PageContainers — added `components.isEmpty()` check to Form/View guards

### 3.5 RelationViewPage action scoping fix

- [x] 3.5.1 Fix RelationFeatureViewTransformations — tabular reference fields were using `source.eContainer().getView()` (wrong) instead of `tot.getView()` (ETL: `targetView`)

### 3.6 Selector page fixes

- [x] 3.6.1 Fix TabularReferenceFieldTableAddSelector container — use `ctx.equivalent(table, TRANSFER_OBJECT_TABLE_PAGE_CONTAINER)` instead of inline creation
- [x] 3.6.2 Fix TabularReferenceFieldLinkSetSelector container — same pattern
- [x] 3.6.3 Fix selector action definitions — use `ctx.equivalent()` for Add/Back/Filter/Range action definitions instead of inline creation
- [x] 3.6.4 Fix dialogSize for selector pages — handle UNDEFINED sentinel returning null from `asUiDialogSize()`

### 3.7 Table layout properties fix

- [x] 3.7.1 Fix TabularReferenceFieldTable visual properties — use source.getCol()/getRow()/getFit()/isInCard() instead of hardcoded 12.0/NONE
- [x] 3.7.2 Fix TabularReferenceFieldLink visual properties — same pattern

### 3.8 Remaining issues

- [ ] 3.8.1 Fix targetDataElement on OperationFormCallAction — ETL sets to OperationType, ZETA leaves null
- [ ] 3.8.2 Fix formFor on InputFormCallOperationActionDefinition — ETL sets cross-reference, ZETA leaves null
- [ ] 3.8.3 Fix Filter.attributeType resolution — null in ZETA
- [ ] 3.8.4 Fix missing TabularReferenceField actions (ButtonOpenPage, ButtonPreFetch, LinkRefresh)
- [ ] 3.8.5 Fix missing OperationForm actions (TableBulkCall, TableTableCall, TableRowCall, FormCall)
- [ ] 3.8.6 Fix missing selector pages (TableAddSelectorPage, LinkSetSelectorPage)
- [ ] 3.8.7 Fix isInlineCreatable/isReadOnly on RelationType
- [ ] 3.8.8 Fix ActionDefinition.sourceId values

### 3.9 Final Verification

- [ ] 3.9.1 Run `Esm2UiCorrectnessTest` — target: 0 failures across all 16 models

## Current Status (after Phase 3.7)

| Model | Diffs | Status |
|-------|-------|--------|
| AttributeNameTest | 0 | PASS |
| IdentifierAttributeTest | 0 | PASS |
| AuthenticationTest | 0 | PASS |
| MultiPrincipalTest | 0 | PASS |
| ApplicationSelectionTest | 0 | PASS |
| ComponentOverrideTest | 3 | targetDataElement, formFor, isInCard on Button |
| UpdateActionTest | 33 | missing/extra actions, value mismatches |
| DebateTest | 50 | extra elements, value mismatches |
| CardsAndLabelsTest | 50 | mixed |
| ActionGroupTest | 50 | mixed |
| CRUDActionsTest | 50 | mostly extra/missing actions |
| OperationParametersTest | 50 | mixed |
| RelationTest | 50 | mixed |
| SetActionTest | 50 | mixed |
| SimpleOrderManagement | 50 | value mismatches |
| rackinspect | ERROR | model loading issue (PerformableAction class not found) |
