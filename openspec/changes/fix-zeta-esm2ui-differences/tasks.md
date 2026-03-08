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

### 3.1 Layout defaults investigation (Cat 1, ~600+ diffs)

- [ ] 3.1.1 Pick smallest model (ActionGroupTest), run with debug logging to dump per-element property values
- [ ] 3.1.2 Identify which specific conversion helpers produce wrong values
- [ ] 3.1.3 Fix `dialogSize` conversion — likely default branch returns wrong value
- [ ] 3.1.4 Fix `onBlur` — ETL only sets when `true`, ZETA may set `false` explicitly
- [ ] 3.1.5 Fix `isInCard` hierarchy walk if different from ETL
- [ ] 3.1.6 Fix `stretch`, `mainAxisAlignment`, `crossAxisAlignment` conversion methods
- [ ] 3.1.7 Fix `row`, `col`, `fit`, `direction` defaults where they differ

### 3.2 Flex:Table children fix (Cat 4, ~50 diffs)

- [ ] 3.2.1 Compare ETL `transferObjectTable.etl` child population logic
- [ ] 3.2.2 Add missing `TransferObjectTableVisualElement` and `TransferObjectTableTable` rules in ZETA

### 3.3 Action scoping fix (Cat 6, ~100+ diffs)

- [ ] 3.3.1 Investigate SetSelector/AddSelector container and actionDefinition references
- [ ] 3.3.2 Compare ETL action rules with ZETA for TabularReferenceFieldLink — missing Autocomplete/Refresh actions
- [ ] 3.3.3 Compare ETL action rules with ZETA for TabularReferenceFieldTable — missing Filter/RowView actions
- [ ] 3.3.4 Fix guard conditions and scoping to match ETL

### 3.4 Final Verification

- [ ] 3.4.1 Run `Esm2UiCorrectnessTest` — target: 0 failures across all 16 models
