## Why

The ZETA ESM2UI transformation produces ~1100+ differences compared to ETL across 16 external test models. These differences range from missing property assignments (DataType.operator, icon names) to structural gaps (missing templateAction, wrong isFilterable logic). Until these are fixed, ZETA cannot replace ETL as the production transformation engine.

## What Changes

- Fix missing `operator` reference on all DataType rules (NumericType, StringType, BooleanType, etc.)
- Fix icon name convention to use `::Icon` instead of action-specific names (`::BackIcon`, `::RefreshIcon`)
- Wire up `templateAction` and `onInit` on form PageContainers
- Fix `isFilterable`/`isOrderable` logic in DataFeatureTransformations to match ETL's memberType-based guards
- Fix `ownerDataElement` to point to OperationType instead of OperationParameterType
- Fix layout default values (dialogSize, row, stretch, mainAxisAlignment, etc.)
- Fix missing Flex:Table children in table PageContainers
- Fix action scoping — remove extra actions and add missing ones

## Capabilities

### New Capabilities
- `datatype-operator-fix`: Fix missing operator references on DataType elements
- `icon-name-fix`: Fix icon name convention to match ETL's anchor("Icon") pattern
- `template-action-fix`: Wire up templateAction/onInit on form PageContainers
- `data-feature-filter-fix`: Fix isFilterable/isOrderable guard logic
- `owner-data-element-fix`: Fix ownerDataElement references on page definitions
- `layout-defaults-fix`: Fix layout property defaults (dialogSize, stretch, row, col, etc.)
- `table-children-fix`: Fix missing Flex:Table children in table containers
- `action-scoping-fix`: Fix extra/missing actions on pages

### Modified Capabilities
(none — no existing specs)

## Impact

- **Code**: ZETA transformation files in `judo-tatami-esm2ui/src/main/java/.../zeta/transformations/`
  - `type/TypeTransformations.java` — DataType.operator
  - `visualelement/TransferObjectViewTransformations.java` — icon names
  - `visualelement/TransferObjectFormTransformations.java` — icon names, templateAction
  - `structure/DataFeatureTransformations.java` — isFilterable/isOrderable
  - `ui/ContainerTransformations.java` — layout defaults
  - `ui/TabularTransformations.java` — Flex:Table children
  - Various action transformation files — action scoping
- **Tests**: `Esm2UiCorrectnessTest` — currently 16/16 failures, target 0/16
- **Dependencies**: None — internal ZETA logic changes only
