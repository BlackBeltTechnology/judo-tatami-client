## Context

The ZETA ESM2UI transformation was built to replace the ETL-based transformation. Both should produce identical UI models from the same ESM input. Testing across 16 external models reveals ~1100+ differences grouped into 8 categories. The root causes have been traced to specific ZETA source files.

Current difference counts (from `Esm2UiCorrectnessTest`):
- Category 1: Layout defaults — ~600+ diffs
- Category 2: DataType.operator null — ~150 diffs
- Category 3: Icon names wrong — ~110 diffs
- Category 4: Missing Flex:Table children — ~50 diffs
- Category 5: Missing templateAction/onInit — ~27 diffs
- Category 6: Extra/missing page actions — ~100+ diffs
- Category 7: isFilterable/isOrderable wrong — ~50 diffs
- Category 8: ownerDataElement wrong — ~40 diffs

## Goals / Non-Goals

**Goals:**
- Eliminate all ETL/ZETA differences for the 16 external test models
- `Esm2UiCorrectnessTest` should pass with 0 failures

**Non-Goals:**
- Performance optimization (handled separately)
- Adding new ZETA features beyond ETL parity
- Changing ETL behavior

## Decisions

### 1. Fix in three phases by difficulty

**Phase 1 — Trivial/Easy (~287 diffs):** DataType.operator, icon names, templateAction/onInit. These are missing property assignments — one-liners or string replacements.

**Phase 2 — Easy (~90 diffs):** isFilterable/isOrderable logic, ownerDataElement. These require rewriting a guard method and fixing a reference lookup.

**Phase 3 — Medium/Hard (~700+ diffs):** Layout defaults, Flex:Table children, action scoping. These need per-property debugging to isolate which conversion helpers produce wrong results.

**Rationale:** Fix the easy wins first to reduce noise in test output, making Phase 3 debugging clearer.

### 2. DataType.operator fix approach

Add `target.setOperator(ctx.equivalent(actorType, RULE_NAME))` to each DataType rule in `TypeTransformations.java`. The operation EnumerationTypes are already created by `DataTypeOperationTransformations.java` — they just need to be linked.

Mapping:
| DataType | Operator Rule |
|----------|--------------|
| NumericType, DateType, TimeType, TimestampType, MeasuredType | NUMERIC_OPERATION |
| StringType, PasswordType | STRING_OPERATION |
| BooleanType | BOOLEAN_OPERATION |
| EnumerationType | ENUMERATION_OPERATION |

### 3. Icon name fix approach

ETL uses `s.name.anchor("Icon")` which always produces `"name::Icon"`. ZETA incorrectly uses action-specific suffixes (`::BackIcon`, `::RefreshIcon`, `::CreateIcon`, etc.). Fix by changing all icon name assignments in `TransferObjectViewTransformations.java` and `TransferObjectFormTransformations.java` to use `"::Icon"`.

### 4. templateAction/onInit fix approach

In `TransferObjectFormTransformations.java`, after creating PageContainer:
```
target.setOnInit(ctx.equivalent(source, TRANSFER_OBJECT_FORM_GET_TEMPLATE_ACTION_DEFINITION));
target.setTemplateAction(ctx.equivalent(source, TRANSFER_OBJECT_FORM_GET_TEMPLATE_ACTION_DEFINITION));
```

Also fix the GetTemplateActionDefinition rule to set `targetType`:
```
target.setTargetType(ctx.equivalent(owner, CLASS_TYPE));
```

### 5. isFilterable fix approach

Rewrite `DataFeatureTransformations.isFilterable()` to match ETL logic:
- Check `s.eContainer.mapping != null`
- Check `s.memberType != TRANSIENT`
- For MAPPED: check `s.binding?.memberType != TRANSIENT`
- For DERIVED: check `s.eContainer.mapping != null`

Same pattern for `isOrderable`.

### 6. Layout defaults — investigation approach

The ZETA code appears to set these properties, so the bug is in conversion logic or guard conditions. Approach:
1. Pick one model (e.g., `ActionGroupTest` — smallest)
2. Run with debug logging to dump actual property values at each rule
3. Compare against ETL output element by element
4. Fix the specific conversion methods that produce wrong values

Key suspects:
- `ContainerTransformations.convertJustifyToMainAxisAlignment()` — may have different default branch
- `ContainerTransformations.convertAlignToCrossAxisAlignment()` — special STRETCH override logic
- `isInCard()` hierarchy walk — may traverse differently than ETL

## Risks / Trade-offs

- [Phase 3 scope creep] Layout defaults are the largest category (~600 diffs) and the root cause is not yet pinpointed → Mitigation: Phase 1+2 reduce test noise; use smallest model for focused debugging
- [Timing dependencies] Some properties (templateAction, Flex:Table children) depend on other rules having already executed → Mitigation: Use `ctx.equivalent()` which handles lazy activation
- [Action scoping (Cat 6)] is the hardest category — may need multiple debug iterations → Mitigation: Fix other categories first, re-run tests to see if some Cat 6 diffs disappear
