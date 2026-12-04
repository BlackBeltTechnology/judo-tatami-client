# AGENTS.md — `zeta/transformations/ui`

Zeta rules for ESM `ui` elements → UI model. One class per ETL module in `judo-tatami-esm2ui-etl/src/main/epsilon/transformations/ui/modules/ui`.

| File | Purpose |
|---|---|
| `ButtonGroupTransformations.java` | `ButtonGroupVisualElement`: ActionGroup → ButtonGroup. Sets `isFab` + `alignment` (`toUiAlignment`: corner literals 1:1, else BOTTOM_RIGHT). See change: jng-6266-zeta-port. |
| `ColumnTransformations.java` | `TableColumn` / `TableColumnFilter`: DataColumn → Column / Filter. Copies `customImplementation`. Static `mapAttributeType(DataFeatureReference, column, ctx)` shared with relation columns (clones into table ClassType). See change: jng-6266-zeta-port. |
| `DataFieldTransformations.java` | DataField widget rules. `BooleanTypeSwitch` (SWITCH → `ui::Switch`); checkbox guard excludes COMBO and SWITCH. See change: jng-6266-zeta-port. |
| `OperationFormOutputTransformations.java` | `OperationOutputPageDefinition` (ETL `operationFormOutput.etl`). JNG-6004 recursive-output rule: output-page `OperationFormCallAction` self-targets only when called op has no input (`!EsmOperationFormExtensions.hasInputParameter`) and input targets equal; input-form / input-selector call keeps input page target. ETL `operationFormOutput.etl` carries same guard. Tests: `Esm2UiOperationCallTargetDualTest` TP-30..TP-32. See change: adopt-yaml-pipeline. |
| `RelationColumnTransformations.java` | `TableRelationColumn`: RelationColumn → Column with `representsRelation` (`mapRelationType`, clones via `CloneRelationType` into table ClassType) and `representationOfRelation`; no attributeType, no filter. See change: jng-6266-zeta-port. |
| `TabularReferenceFieldButtonTransformations.java` | `TabularReferenceFieldButton`: `buttonStyle` copied only when non-null and non-empty (ETL `isDefined()`). See change: zeta-esm2ui-canonical-order. |
| `TabularReferenceFieldLinkTransformations.java` | Link table parts via `EsmColumnExtensions.toUiColumn` (data + relation columns). Link button group: View/Create need `isViewDefined` (view with components), Set/Unset need `isTableDefined` (ETL), not null checks. See change: jng-6266-zeta-port. |
| `TabularReferenceFieldTableTransformations.java` | Relation-defined table columns via `EsmColumnExtensions.toUiColumn`; filters only for columns with attributeType. See change: jng-6266-zeta-port. |
| `TabularTransformations.java` | `TabularFilter`: `attributeType` = `ColumnTransformations.mapAttributeType(dataFeature, filter, ctx)` (ETL `dataFeature.eol`: TRF filter -> declaring ClassType attribute, TOT table filter -> own attribute or clone with `originalAttributeType`); private `mapAttributeType` removed. See change: zeta-esm2ui-canonical-order. |
