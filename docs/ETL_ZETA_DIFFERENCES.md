# ETL vs Zeta Transformation Differences

**Module:** judo-tatami-esm2ui (ESM to UI transformation)
**Date:** 2026-03-10
**Status:** Active investigation (JNG-6349)

## Test Results Summary

- **9 models tested**, 8 pass perfectly
- **1 model (rackinspect)** has 1 structural difference + 14 orphan warnings
- Correctness test: `Esm2UiCorrectnessTest`

---

## Known Runtime Differences

### DIFF-001: `targetPageDefinition` is null on `TabularReferenceFieldLinkViewAction`

**Severity:** High — affects navigation
**Status:** Under investigation

**Location (diff report):**
```
pages[PageDefinition:...DimensionTemplateGroup::rackElementDimensionTemplateGroups::RelationViewPage]
  .actions[Action:...rackDimensionTemplateGroup::TabularReferenceFieldLinkViewAction]
  .targetPageDefinition: null vs PageDefinition:...rackDimensionTemplateGroup::RelationViewPage
```

**Zeta code:** `TabularReferenceFieldActionUtils.java:666-671`
```java
if (relation instanceof RelationFeature) {
    PageDefinition viewPage = ctx.equivalent((RelationFeature) relation, RELATION_FEATURE_VIEW);
    // viewPage is null for this specific RelationFeature
}
```

**ETL code:** `tabularReferenceFieldLink.etl:220`
```etl
t.targetPageDefinition = s.relationFeature.getMember().equivalent("RelationFeatureView");
```

**Analysis:** `RelationFeatureView` is `@Greedy` (not `@Lazy`). The target PageDefinition for `rackDimensionTemplateGroup` exists in the output, so the rule fires. The null is likely a **timing/ordering issue** — `ctx.equivalent()` is called before the target has been created during the greedy pass.

**Possible fix:** Add `@Lazy` to `RelationFeatureView` so it can be triggered on-demand, or investigate greedy rule ordering in the Zeta framework.

---

### DIFF-002: 14 Orphan `OperationFormTableNonBulkCallActionDefinition` Elements

**Severity:** Medium — causes warnings, elements misplaced but functionally present
**Status:** Root cause identified

**What:** 14 `ParameterlessCallOperationActionDefinition` objects appear at resource root instead of being contained in `Action.actionDefinition`.

**Root cause:** `OperationFormTableNonBulkCallActionDefinition` rule (`OperationFormTableTableOperationCallTransformations.java:173-208`) is `@Lazy @Greedy` but **missing `@Detached`**.

**Fix:** Add `@Detached` annotation to the rule. Also check sibling rules:
- `OperationFormTableNonBulkOpenPageUnmappedInputActionDefinition`
- `OperationFormTableNonBulkMappedInputCallSelectorOpenPageActionDefinition`

---

## Systematic Annotation Differences

### CAT-1: Extra `@Greedy` in Zeta (147 rules)

**Impact:** High — changes type matching semantics
**Pattern:** Zeta adds `@Greedy` to nearly all `@Lazy` rules, even when ETL only has `@lazy`.

In ETL, `@lazy` without `@greedy` means exact type matching only. Adding `@Greedy` enables kind-of (subtype) matching, which could cause:
- Duplicate element creation when subtypes also match
- Different rule selection when multiple rules match

**Examples:**

| ETL | Zeta | File |
|-----|------|------|
| `@lazy rule AccessViewBackAction` | `@Lazy @Greedy` | `AccessViewTransformations.java` |
| `@lazy rule TransferObjectFormBackActionDefinition` | `@Lazy @Greedy` | `TransferObjectFormTransformations.java` |
| `@lazy rule TabularReferenceFieldLinkViewActionDefinition` | `@Lazy @Greedy` | `TabularReferenceFieldLinkTransformations.java` |
| `@lazy rule BinaryType extends DataType` | `@Lazy @Greedy` | `DataTypeTransformations.java` |

**Affected rule groups:**
- AccessView/AccessForm/AccessTable action rules
- TransferObjectForm/View/Table action & ActionDefinition rules
- TabularReferenceFieldLink/Table sub-rules (icons, buttons, action definitions)
- Type rules (BinaryType, BooleanType, DateType, etc.)
- OperationFormOutput action rules

**Note:** Adding `@Greedy` to `@Lazy` rules may be intentional if the Zeta framework requires it for `ctx.equivalent()` lookups to work with kind-of semantics. ETL's `equivalent()` uses kind-of by default. This needs verification — if Zeta's `equivalent()` already uses kind-of for lazy rules, the extra `@Greedy` is redundant but harmless. If not, it could change behavior.

---

### CAT-2: Missing `@Extends` (97 rules)

**Impact:** High — parent rule logic not applied
**Pattern:** ETL rules that `extends AbstractSomething` don't have `@Extends` in Zeta. The parent logic is inlined instead.

**Missing abstract parent rules in Zeta (7):**
- `AbstractAttributeType`
- `AbstractOperationType`
- `AbstractRelationType`
- `AbstractContainerVisualElement`
- `AbstractDataFieldVisualElement`
- `DataType`
- `AccessMenuNavigationItem`

**Affected child rule groups:**

| Parent Rule (ETL) | Child Rules Missing @Extends | Count |
|---|---|---|
| `AbstractVisualElementActionDefinition` | All ActionDefinition rules | 43 |
| `AbstractVisualElement` | All Button rules | 42 |
| `AbstractContainerVisualElement` | `TransferObjectFormVisualElement`, `TransferObjectViewVisualElement` | 2 |
| `DataType` | `BinaryType`, `BooleanType`, `DateType`, etc. | 10 |

**Risk:** If the parent rule sets properties like `sourceId` (from `AbstractVisualElementActionDefinition`), those properties will be missing unless the Zeta rule manually inlines the same logic. Verify that all inlined logic matches the parent.

---

### CAT-3: `equivalentDiscriminated()` with `.class` Instead of Rule Name (84 calls)

**Impact:** High — per AGENTS.md, this picks any matching rule and can create duplicates
**Pattern:** `ctx.equivalentDiscriminated(source, TargetType.class, ...)` instead of `ctx.equivalentDiscriminated(source, RULE_NAME, ...)`

**Key locations:**

| File | Line(s) | Call |
|------|---------|------|
| `TabularReferenceFieldActionUtils.java` | 436, 485, 503, 520 | `Action.class`, `BulkCallOperationActionDefinition.class` |
| `AccessTableTransformations.java` | 198, 220, 558, 578, 683, 703 | `Action.class`, various ActionDef classes |
| `AccessViewTransformations.java` | 611, 618, 641, 691, 696, 702 | `Action.class`, various ActionDef classes |
| `AccessFormTransformations.java` | 476, 483, 491 | `Action.class` |
| `RelationFeatureTableTransformations.java` | 275, 298, 310, 863, 881 | `Action.class` |
| `RelationFeatureViewTransformations.java` | 467, 474, 497 | `Action.class` |
| `OperationFormTransformations.java` | 182, 213, 374, 482, 576, 766, 780, 805 | Various |
| `OperationFormCallOperationSelectorTransformations.java` | 105, 171, 181, 191, 247, 565, 1055, 1106 | Various |
| `OperationFormOutputTransformations.java` | 127, 334, 737, 740, 745 | Various |
| `TransferObjectTableTransformations.java` | 1609, 1637, 1646, 1750, 1754, 1787, 1791 | Various |
| `DataFieldTransformations.java` | 314, 363, 717 | `Option.class` |
| `NavigationTransformations.java` | 80, 186, 189, 193 | Various |
| `MenuItemOperationTransformations.java` | 187, 196, 211 | Various |

**Fix pattern:** Replace `.class` with rule name constant from `Esm2UiConstraintNames.java`.

---

### CAT-4: Missing `@Detached` on Lazy Rules

**Impact:** Medium — causes orphan elements at resource root
**Known affected:**
- `OperationFormTableNonBulkCallActionDefinition` (confirmed by DIFF-002)
- Potentially `OperationFormTableNonBulkOpenPageUnmappedInputActionDefinition`
- Potentially `OperationFormTableNonBulkMappedInputCallSelectorOpenPageActionDefinition`

**Assessment needed:** All 200+ `@Lazy` rules should be audited for whether their output is only referenced via containment (→ needs `@Detached`) or added as resource root (→ no `@Detached`).

---

### CAT-5: Missing ETL Rules (53 rules)

**Impact:** Variable

**a) Intentionally consolidated (low risk):**
- Visual element "host" rules (`ActionButtonVisualElement`, `GroupVisualElement`, etc.) — merged into composite rules
- Renamed rules (`TabularReferenceFieldRelationDefinedLink` → `TabularReferenceFieldLink`)

**b) Missing selector sub-rules (high risk):**

| ETL File | Missing Rules |
|----------|---------------|
| `tabularReferenceFieldLinkSetSelector.etl` | `BackAction`, `SetAction`, `TableCreateOpenAction`, `TableFilterAction`, `TableInlineCreateRowAction`, `TableRangeAction` |
| `tabularReferenceFieldTableAddSelector.etl` | `AddAction`, `BackAction`, `TableCreateOpenAction`, `TableFilterAction`, `TableInlineCreateRowAction`, `TableRangeAction` |

**c) Deliberately omitted (medium risk):**
- `OperationFormOutputViewBackAction` — Zeta comment: "They appear to be identical" but ETL creates two distinct Action objects with different XMI IDs

**d) DataTypeOperation sub-rules (18 rules, likely consolidated):**
- `BooleanOperationEquals`, `NumericOperationEqual`, `StringOperationEqual`, etc.
- Likely handled by generic logic in `DataTypeOperationTransformations.java`

**e) Missing navigation rules (high risk):**
- `AccessMenuNavigationItem`, `AccessMenuNavigationItemTable`, `AccessMenuNavigationItemView` — from `navigation.etl`
- `MenuItemGroup`, `MenuItemGroupIcon` — from `navigation.etl`
- `OperationFormMappedInputSelectorCallOperationPageDefinitionForMenuOperations` — entire page definition for mapped input selector menu operations

---

### CAT-6: Annotation Mismatches (individual)

**a) Missing `@Lazy` (1 rule):**
- `TransferObjectFormGetTemplateActionDefinition` — ETL is `@lazy`, Zeta runs eagerly

**b) Extra `@Lazy` (1 rule):**
- `Application` — ETL is not `@lazy`, Zeta has `@Lazy`

**c) Missing guard (1 rule):**
- `TransferObjectViewBackActionDefinition` — ETL has guard `s.components.size() > 0 and actorType.getTransferObjects().includes(s.eContainer)`, Zeta has no `@Guard`

**d) Extra guard (2 rules):**
- `CloneRelationType` — Zeta adds guard `!source.isIsQuery() && isExposedRelation(source, actorType)` not present in ETL
- `OperationFormConfirmation` — Zeta adds `@Guard(method = "hasConfirmation")` not present in ETL

---

## Rule Body Logic Differences

### BODY-1: Inline Fallback `createTarget()` Calls (AGENTS.md Violation)

**Impact:** Critical — creates duplicate elements, bypasses framework caching
**Pattern:** When `ctx.equivalent()` returns null, Zeta creates objects inline instead of trusting the framework.

| Rule / Location | Zeta Creates Inline | ETL Behaviour |
|---|---|---|
| `ActorTypeTransformations.java:99-101` | Fallback Actor creation | No fallback |
| `ActorTypeTransformations.java:159-161` | Fallback NavigationController creation | No fallback |
| `ActorTypeTransformations.java:298-300` | Fallback EmptyDashboardPageDefinition creation | No fallback |
| `NavigationTransformations.java:80` | Fallback Action creation (null discriminator) | No fallback |
| `OperationFormTransformations.java:379-386` | Fallback InputFormCallOperationActionDefinition | No fallback |
| `OperationFormTransformations.java:417-423` | Fallback InputFormCallOperationActionDefinition for CallAction | No fallback |
| `OperationFormTransformations.java:774-775` | Fallback OpenOperationInputSelectorActionDefinition | No fallback |
| `OperationFormCallOperationSelectorTransformations.java:547-554` | Fallback InputSelectorCallOperationActionDefinition | No fallback |
| `OperationFormInputTransformations.java:123-125` | Inline PageContainer creation | No fallback |
| `OperationFormOutputTransformations.java:209-231` | Inline PageContainer with titleFrom/titleAttribute | No fallback |
| `TransferObjectFormTransformations.java:616-686` | Inline Button + inline ActionDefinition | Uses `equivalentDiscriminated()` |
| `RelationFeatureTableSetSelectorTransformations.java:196-200` | Inline SetActionDefinition | Uses `equivalent()` |
| `RelationFeatureTableSetSelectorTransformations.java:213-219` | Inline OpenCreateFormActionDefinition | Uses `equivalent()` |
| `RelationFeatureTableSetSelectorTransformations.java:251-253` | Inline SelectorRangeActionDefinition | Uses `equivalent()` |

---

### BODY-2: Missing Property Assignments

**Impact:** High — properties missing from output model

| ETL Property | ETL Location | Zeta File | Notes |
|---|---|---|---|
| `t.titleFrom = TitleFrom#LABEL` | `transferObjectForm.etl:12`, `transferObjectTable.etl:12` | `TransferObjectFormTransformations.java`, `TransferObjectTableTransformations.java` | PageContainer missing `titleFrom` |
| `t.annotations.addAll(s.getAnnotations())` | `transferObjectForm.etl:20`, `transferObjectTable.etl:14` | `TransferObjectFormTransformations.java`, `TransferObjectTableTransformations.java` | PageContainer missing annotations |
| `additionalMaskFeatures` loop | `transferObjectTable.etl:18-21` | `TransferObjectTableTransformations.java` | Table PageContainer missing additional mask attributes |
| `t.customImplementation` | `column.etl:11-13` | `ColumnTransformations.java` | Column missing `customImplementation` |
| `t.formatValue` | `column.etl:23-25`, `dataField.etl:156-158` | `ColumnTransformations.java`, `DataFieldTransformations.java` | Column and MeasuredTypeInput missing `formatValue` |
| `t.actionButtonGroup` | `group.etl:20-22` | `GroupTransformations.java` | Group missing `actionButtonGroup` assignment (ButtonGroup created but never wired) |
| `t.autoCompleteRows` fallback | `tabularReferenceFieldLink.etl:50-52` | `TabularReferenceFieldLinkTransformations.java` | Link missing fallback `autoCompleteRows = selectorRowsPerPage` |
| `t.selectorFor` | `tabularReferenceFieldLink.etl:279` | `TabularReferenceFieldLinkTransformations.java:663` | SetSelectorOpenPageActionDefinition missing `selectorFor` (commented as intentional but ETL does set it) |
| `targetPageDefinition` for SetSelector | `relationFeatureTableSetSelector.etl:54-58` | `RelationFeatureTableSetSelectorTransformations.java` | SetSelector CreateOpenAction missing `targetPageDefinition` |
| `OperationFormOutputViewBackAction` | `operationFormOutput.etl:68-76` | `OperationFormOutputTransformations.java:455` | Deliberately omitted — ETL creates two distinct Back actions |
| `t.annotations` on Table | `tabular.etl:10` via `TabularTable` abstract | `TransferObjectTableTransformations.java` | Table element missing annotations (abstract parent not called) |
| `t.icon` via `createIconForLabeledElement` | `tabular.etl:7` | `TransferObjectTableTransformations.java` | Table element missing icon |

---

### BODY-3: Hardcoded / Wrong Values

**Impact:** High — produces incorrect output values

| Issue | ETL | Zeta | Location |
|---|---|---|---|
| `getEffectiveJustify()` / `getEffectiveAlign()` hardcoded | Reads actual model values from container hierarchy | Returns `Justify.START` / `Align.START` always | `ContainerTransformations.java:214-228` |
| Icon rule for Component branch | `s.equivalent("VisualElementIcon")` | `ctx.equivalent(source, CONTAINER_VISUAL_ELEMENT_ICON)` — wrong rule name | `ContainerTransformations.java:118` |
| `autoOpenAfterCreate` unconditional | Only set when `isDefined()` | Always set (including default `false`) | `TransferObjectFormTransformations.java:179` |
| `supportGuestAccess` unconditional | Only set when `isDefined()` | Always set (including default `false`) | `ActorTypeTransformations.java:138` |
| `formatValue` unconditional for NumericType | Only set when `isDefined()` | Always set boolean | `DataFieldTransformations.java:406` |
| `isPrincipal` check target | Checks `s.actorType` on Class | Casts to `TransferObjectType` first | `ClassTransformations.java:200-206` |

---

### BODY-4: Conditional / Guard Differences in Rule Bodies

**Impact:** Medium — changes when properties are set or elements created

| Issue | ETL | Zeta | Location |
|---|---|---|---|
| `esmUtils` null guard wraps all behaviours | No null guard | `if (esmUtils != null)` skips all behaviours | `ClassTransformations.java:114`, `AccessTransformations.java:81` |
| `application.getDataElements().contains()` check | Unconditional add | Skip if already present | `ClassTransformations.java:147` |
| `AccessTableRowViewAction` conditional | Unconditional add | Only if `isViewDefined(targetType)` | `AccessTableTransformations.java:124-129` |
| `isFilterable` for MAPPED with null binding | `null <> TRANSIENT` → `true` in EOL | Returns `false` when binding is null | `DataFeatureTransformations.java:242-248` |
| Extra null-bail-outs before target creation | Target created unconditionally (guard-only) | Returns null if container/view is null | `RelationFeatureViewTransformations.java:135-145`, `RelationFeatureFormTransformations.java:133-143` |
| `OperationFormInputBackAction` skip-on-null | Always creates Action | Returns null if `backDef == null` | `OperationFormInputTransformations.java:201-203` |
| `OperationFormTableNonBulkCallOperationButton` icon conditional | Always sets icon via equivalent | Only sets if `source.getIconName() != null` | `OperationFormTableTableOperationCallTransformations.java:256-259` |
| `TabularReferenceFieldLinkAutocompleteRangeActionDefinition` guard | Has guard: `isGenerated() and isAvailable() and not isButton() and upper == 1` | No guard on the lazy rule | `TabularReferenceFieldLinkTransformations.java:700-701` |

---

### BODY-5: Wrong `equivalent()` / `equivalentDiscriminated()` Targets

**Impact:** High — references wrong rule, produces different elements

| Issue | ETL Target | Zeta Target | Location |
|---|---|---|---|
| DataFeature `dataType` | `s.dataType.equivalent()` (primary) | `ctx.equivalent(source, DataType.class)` (class-based) | `DataFeatureTransformations.java:275` |
| RelationFeature annotations | `s.getAnnotations()` (helper) | `source.getAppliedAnnotations()` + `ctx.equivalent(annotation, Annotation.class)` (class-based) | `RelationFeatureTransformations.java:102-108` |
| `getActionDefinitionForView` discriminator | `operationForm.getActionDefinitionForView(operationForm.getDiscriminator())` | `ctx.equivalentDiscriminated(source, ..., "OperationForm...", null)` — **null discriminator** | `OperationFormTransformations.java:766-767` |
| Selector BackAction | `s.equivalent("TransferObjectTableBackActionDefinition")` (plain) | `ctx.equivalentDiscriminated(table, ..., "TransferObjectTableBackActionDefinition", null)` — discriminated with null | `OperationFormCallOperationSelectorTransformations.java:427-429` |
| `calculateReferencedRelationTableAndRowActions` 2nd arg | `s.eContainer.equivalent("ClassType")` — passes ClassType | Passes `relationType` (RelationType) | `RelationFeatureViewTransformations.java:237` vs `relationFeatureView.etl:42` |
| `mapOperationType` in View context | `op.mapOperationType(targetClass, s)` — passes operationForm for disambiguation | `mapOperationType` does NOT accept operationForm parameter | `RelationFeatureViewTransformations.java:566-576` |
| Selector page actions use inline creation | `s.equivalent("OperationFormMappedInputCallOperationSelectorCallOperationButton")` | `createCallOperationButton()` inline | `OperationFormCallOperationSelectorTransformations.java:138` |

---

### BODY-6: Missing Bulk/NonBulk Table Operation Logic

**Impact:** Critical — entire operation action definitions missing

| Issue | ETL | Zeta | Location |
|---|---|---|---|
| Bulk operation `actionDefinition` | `operationForm.equivalentDiscriminated("OperationFormTableBulkCallActionDefinition", discriminatorId)` + sets `targetType` | Not set at all | `RelationFeatureTableTransformations.java:298-305` vs `relationFeatureTable.etl:66-68` |
| Non-bulk operation `actionDefinition` | `operationForm.getActionDefinitionForTableNonBulk(discriminatorId)` | Not set at all | `RelationFeatureTableTransformations.java:310-317` vs `relationFeatureTable.etl:73-74` |
| Same issue in AccessTable | `operationForm.equivalentDiscriminated(...)` for bulk + sets `targetType` + `isContainedRelationAction` | Missing `actionDefinition` and `targetType` for bulk operations | `AccessTableTransformations.java:220-226` vs `accessTable.etl:48-49` |
| Extra `actionDefinition` on buttons | Not set on button (caller sets it) | Zeta sets `actionDefinition` on NonBulk and Bulk buttons | `OperationFormTableTableOperationCallTransformations.java:279`, `OperationFormTableBulkOperationCallTransformations.java:124-125` |

---

### BODY-7: Extra Logic Not in ETL

**Impact:** Medium — may produce extra elements or different property values

| Issue | Zeta Extra Logic | Location |
|---|---|---|
| `onBlur` property on Link | `target.setOnBlur(true)` when `source.isOnBlur()` | `TabularReferenceFieldLinkTransformations.java:127-129` |
| `customImplementation` on Link | `target.setCustomImplementation(true)` | `TabularReferenceFieldLinkTransformations.java:121-123` |
| `minValueBy` / `maxValueBy` on DateType/Timestamp/Time | Sets min/max value properties | `DataFieldTransformations.java:260-272, 547-559, 594-606` |
| `onBlur` / `subTheme` on StringTypeTextInput | Sets extra properties | `DataFieldTransformations.java:470-488` |
| Principal added to `dataElements` | `application.getDataElements().add(principalType)` | `ActorTypeTransformations.java:130-134` |
| Theme created inline in Application | Creates Theme inline instead of using separate rule | `ActorTypeTransformations.java:147-155` — different XMI ID |
| Operation form actions in AccessForm | Iterates `getAllOperationForms()` for form pages | `AccessFormTransformations.java:151-157` — ETL does NOT do this for forms |
| Separate `MenuOperations` variant rule | `OperationFormMappedInputSelectorCallOperationPageDefinitionForMenuOperations` | `OperationFormCallOperationSelectorTransformations.java:217-326` — may cause duplicate pages |
| Inherited operation detection in Output | Elaborate `isInheritedOperation` logic with `getEffectiveOutput()` chain | `OperationFormOutputTransformations.java:103-136` — ETL simply does `op.mapOperationType(targetClass, s)` |

---

### BODY-8: MAPPED MemberType Semantic Differences

**Impact:** Medium — different memberType values for edge cases

| Issue | ETL Behaviour | Zeta Behaviour | Location |
|---|---|---|---|
| MAPPED with binding not STORED/DERIVED | Leaves memberType at default (unset) | Explicitly sets `MemberType.MAPPED` | `RelationFeatureTransformations.java:217-226` vs `relationFeature.etl:18-23` |
| `isFilterable` MAPPED null binding | `null <> TRANSIENT` → `true` (EOL null comparison) | Returns `false` | `DataFeatureTransformations.java:242-248` |

---

### BODY-9: Position Tracking (`__pos`) Missing — RESOLVED (zeta-esm2ui-canonical-order)

**Status:** resolved. Zeta now orders `Container.children`, `NavigationController.items` and `NavigationItem.items`
like the ETL post block (`esmToUi.etl:85-114`): `Esm2UiCanonicalOrder.apply(ctx)` derives the position from the trace
(1-based index of the ESM component in its own `Container.components`, 0-based index of the menu item in its group's
or actor's `menuItems`, 0 for everything else) and sorts stably, once per actor, before `postExecution`. See
"Resolved by zeta-esm2ui-canonical-order" below.

---

### BODY-10: `mapOperationType` Name-Based Search Risk

**Impact:** Medium — wrong operation could be selected

Zeta's `mapOperationType` helpers first search `ownerClass.getOperations()` by name before falling back to `ctx.equivalent(op, OPERATION_TYPE)`. If multiple operations have the same name in different classes (inherited operations), the name-based search may return the wrong result.

**ETL approach:** `op.mapOperationType(targetClass, s)` in `operation.eol` has its own logic that may handle disambiguation differently, including passing the `OperationForm` as context.

**Affected locations:**
- `OperationFormTransformations.java:719-725`
- `RelationFeatureViewTransformations.java:566-576`
- `TabularReferenceFieldActionUtils.java` (multiple)

---

### BODY-11: `isCreateSupported` / `isDeleteSupported` Method Differences

**Impact:** Medium — different guard evaluation

| ETL Method | Zeta Method | Concern |
|---|---|---|
| `s.isCreateSupported()` (on RelationFeature) | `EsmReferenceTypedElementExtensions.isCreateSupported(source, esmUtils)` | May have different logic; ETL also checks `isInlineTransientRelation()` and `staticCreateAccess` |
| `s.isCreateAllowed()` (on Access) | `EsmReferenceTypedElementExtensions.isCreateSupported(source, esmUtils)` | `isCreateAllowed()` is a simple boolean; `isCreateSupported()` may check additional conditions |
| `s.isDeleteAllowed()` (on Access) | `EsmAccessExtensions.isDeleteSupported(source)` | Same concern |

**Affected:** `AccessTableTransformations.java:144,162`, `RelationFeatureTableTransformations.java:205`, `RelationFeatureFormTransformations.java:103`

---

## Resolved by zeta-esm2ui-canonical-order (JNG-6444)

| Item | Before | Now | Tests |
|------|--------|-----|-------|
| Child / navigation order | Zeta kept rule creation order (BODY-9); `ModelComparator` ignores list order, so no test saw it | `Esm2UiCanonicalOrder`: stable sort of the three ETL-sorted lists by ESM position; ties (position 0, synthesized) keep creation order; only lists of the transformed actor's application; `WARN Ambiguous canonical position` when a target has several qualifying sources with different positions (none on Northwind or the Tatami models) | `Esm2UiCanonicalOrderDualTest`, `Esm2UiTatamiModelsOrderTest`, `Esm2UiCanonicalOrderTest` |
| Byte-identical output | Hash-ordered `HashSet`s in `EsmActorTypeExtensions` / `EsmClassExtensions`, `actionDefs`, `orphanClassTypes` | `LinkedHashSet` (ESM model order). `Application.dataTypes` is sorted by (name, class, rule-based id): its creation order follows the rule method order, which `Class.getDeclaredMethods()` leaves JVM-run dependent | `Esm2UiZetaDeterministicOrderTest` (two child JVMs, Northwind + Tatami models) |
| `TabularFilter.attributeType` | Private `mapAttributeType`: resolved against the enclosing view's ClassType (TRF), no clone branch (TOT table, inherited member) | `ColumnTransformations.mapAttributeType` (ETL `dataFeature.eol` port): TRF filter -> declaring ClassType attribute; TOT table filter -> own attribute or clone with `originalAttributeType` | `Esm2UiEtlParityDualTest` TP-11..TP-13 |
| `buttonStyle` | `""` copied (`!= null`) | copied only when non-empty (Epsilon `isDefined()` is false for `""`) | TP-14 |
| TRF Link action ids (AccessView) | `buildSourceBasedId` ignoring the discriminator: ids collided per Access (`XMI ID COLLISION DETECTED`, ids differ from ETL) | `equivalentDiscriminated(source, Action.class, RULE, discriminator)`; dead `AccessFormTransformations.calculateTabularReferenceFieldActions` and its helpers removed | TP-15, TP-8, TP-16 (log capture) |

Creation-order gaps (task 1.10): the ordered dual tests (TP-4 icon / action group / reference field in a framed group,
TP-8 Northwind, TP-16 five Tatami models) show no pos-0 sibling pair and no `Ambiguous canonical position`, so no rule
or add site needed a change. In the Northwind and Tatami models no `Container.children` list holds a pos-0 element
next to others (the pos-0 elements are single page-container children); the pos-0 tie rule is covered by
`Esm2UiCanonicalOrderTest` only.

### Still open (found while writing the ordered tests; not part of this change)

| Id | Difference | Evidence |
|----|------------|----------|
| ID-1 | XMI id rule names: Zeta `Divider`, `TabBar`, `ButtonGroup` vs ETL `DividerVisualElement`, `TabBarVisualElement`, `ButtonGroupVisualElement` (the `Tab` container ids follow) | `Esm2UiCanonicalOrderDualTest` TP-1 / TP-2 / TP-4 models: `assertDualEquivalent` would report them, so the order tests compare ordered lists only |
| ID-2 | `IconImage.isInCard` differs for an icon in a framed group | TP-4 model |
| ID-3 | Access table page of an entity whose view has no components: ETL adds the row `View` action, Zeta does not | empty-view model used while writing TP-3 |
| ID-4 | Northwind: 539 XMI id differences (554 before this change; mostly `RelationFeatureView` / `RelationFeatureForm` / `TableColumn` / `ContainerFrame` rule names, and Link actions of `RelationFeatureView` / `AccessFormPageDefinition` pages that Zeta does not create) and 2 structural ones (`changeShipment` operation pages `dataElement`) | ratcheted in `Esm2UiCanonicalOrderDualTest` TP-8 |
| ID-5 | `TabularReferenceFieldLinkRefreshAction` of the access view pages missing in Zeta | TP-15 model, id set of the Refresh rule |

---

## Intended shared ETL + Zeta changes (no divergence)

Changes made to both engines together. ETL and Zeta stay equal; listed so a reader comparing either engine with an
older ETL release knows the change is deliberate.

| Change | Rule | Before | Now | Tests |
|--------|------|--------|-----|-------|
| adopt-yaml-pipeline D9 (JNG-6460): input-form call actions never self-target | JNG-6004 "recursive outputs": ETL `operationFormOutput.etl` (`OperationOutputPageDefinition`, call-action loop); Zeta `OperationFormOutputTransformations` (same loop) | Output-page `OperationFormCallAction` targeted the output page itself when `op.input.target == formOp.input.target`, also for equal non-null inputs. Northwind: the inherited `changeShipment` copy on the InternationalOrderInfo output page (InternalUser, AuthInternalUser) targeted its container; ui-react then calls an undeclared `open<OutputView>` (TS2552) | Self-target only when the called operation has no input parameter (`not operationForm.hasInputParameter()` / `!EsmOperationFormExtensions.hasInputParameter(operationForm)`); an input-form / input-selector call keeps its input page target. Blast radius: the 2 Northwind actions only; judo-tatami-tests models and rackinspect unchanged (parameterless self-targets kept) | `Esm2UiOperationCallTargetDualTest` TP-30 (Northwind, ETL+Zeta), TP-31 (ActionGroupTest `hateGod` self-target kept), TP-32 (judo-tatami-tests golden) |

---

## Priority Fix Order

| Priority | Category | Impact | Effort | Description |
|----------|----------|--------|--------|-------------|
| P0 | DIFF-001 | 1 broken ref | Debug | `targetPageDefinition` null — needs debug logging to confirm root cause |
| P0 | DIFF-002 | 14 orphans | Trivial | Add `@Detached` to `OperationFormTableNonBulkCallActionDefinition` |
| P0 | BODY-1 | Duplicates | Medium | Remove all inline fallback `createTarget()` — trust the framework |
| P0 | BODY-6 | Missing ops | Medium | Add missing bulk/non-bulk `actionDefinition` and `targetType` assignments |
| P1 | BODY-3 | Wrong values | Medium | Fix hardcoded justify/align, wrong icon rule, unconditional boolean sets |
| P1 | BODY-5 | Wrong refs | Medium | Fix null discriminators, wrong equivalent targets, class-based lookups |
| P1 | BODY-2 | Missing props | Medium | Add missing `titleFrom`, annotations, `actionButtonGroup`, etc. |
| P1 | CAT-3 | 84 calls | Medium | Replace `.class` with rule name constants in `equivalentDiscriminated()` |
| P2 | CAT-2 | 97 rules | High | Audit inlined parent rule logic for completeness |
| P2 | CAT-5 | 53+ rules | High | Implement missing selector, navigation, and menu rules |
| P2 | BODY-4 | Guard diffs | Medium | Align guard conditions with ETL |
| P2 | BODY-7 | Extra logic | Low | Audit and remove logic not present in ETL |
| P3 | CAT-1 | 147 rules | Medium | Verify if extra `@Greedy` is intentional or harmful |
| P3 | CAT-4 | ~200 rules | Medium | Audit all `@Lazy` rules for missing `@Detached` |
| P3 | BODY-8/10/11 | Edge cases | Low | Fix MAPPED semantics, mapOperationType, method diffs |

---

## File Reference

| Path | Description |
|------|-------------|
| `judo-tatami-esm2ui/src/main/epsilon/transformations/ui/modules/` | ETL transformation rules |
| `judo-tatami-esm2ui/src/main/epsilon/operations/esm/` | ETL helper operations (EOL) |
| `judo-tatami-esm2ui/src/main/java/.../zeta/transformations/` | Zeta transformation rules |
| `judo-tatami-esm2ui/src/main/java/.../zeta/extensions/` | Zeta helper/utility classes |
| `judo-tatami-esm2ui/src/main/java/.../zeta/Esm2UiConstraintNames.java` | Rule name constants |
| `judo-tatami-esm2ui/src/test/java/.../Esm2UiCorrectnessTest.java` | ETL vs Zeta comparison test |
| `judo-tatami-esm2ui/target/diff-reports/` | Generated diff reports |
