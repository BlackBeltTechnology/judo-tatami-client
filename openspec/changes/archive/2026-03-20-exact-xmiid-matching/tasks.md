## 1. Comparison API

- [x] 1.1 Add `compareXmiIds(Resource, Resource, XmiIdExtractor, boolean exactMatch)` overload to `ModelComparator` — when `exactMatch=true`, skip `findMatchingXmiId` fuzzy fallback
- [x] 1.2 Update `AbstractDualTest.runDual()` to call `compareXmiIds` with `exactMatch=true`
- [x] 1.3 Verify existing dual tests compile and run (they will fail on ID mismatches — expected)

## 2. AccessPoint Transformations (explicit IDs)

- [x] 2.1 `ActorTypeTransformations` — add suffix to all `createTarget` calls
- [x] 2.2 `AccessTransformations` — add suffix to `createTarget` call (Access)
- [x] 2.3 `AccessTableTransformations` — add suffix to rule-level and helper `createTarget` calls
- [x] 2.4 `AccessViewTransformations` — add suffix to rule-level and helper `createTarget` calls
- [x] 2.5 `AccessFormTransformations` — add suffix to rule-level and helper `createTarget` calls
- [x] 2.6 `NavigationTransformations` — add suffix (NavigationController)
- [x] 2.7 `MenuItemAccessTransformations` — add suffix to helper `createTarget` calls
- [x] 2.8 `MenuItemGroupTransformations` — add suffix (NavigationItem, Icon)
- [x] 2.9 `MenuItemOperationTransformations` — add suffix to helper `createTarget` calls
- [x] 2.10 `ClaimTransformations` — add suffix (Claim)
- [x] 2.11 `DataTypeOperationTransformations` — rule-level calls updated

## 3. Structure Transformations (explicit IDs)

- [x] 3.1 `ClassTransformations` — add suffix to `createTarget` call (ClassType)
- [x] 3.2 `DataFeatureTransformations` — add suffix (AttributeType, CloneAttributeType)
- [x] 3.3 `RelationFeatureTransformations` — add suffix (RelationType, CloneRelationType)
- [x] 3.4 `RelationFeatureViewTransformations` — add suffix to all calls
- [x] 3.5 `RelationFeatureFormTransformations` — add suffix to all calls
- [x] 3.6 `RelationFeatureTableTransformations` — add suffix to all calls
- [x] 3.7 `RelationFeatureTableAddSelectorTransformations` — add suffix to all calls
- [x] 3.8 `RelationFeatureTableSetSelectorTransformations` — add suffix to all calls

## 4. Type and Operation Transformations (explicit IDs)

- [x] 4.1 `TypeTransformations` — add suffix to all `createTarget` calls
- [x] 4.2 `OperationTransformations` — add suffix (OperationType, OperationParameterType)
- [x] 4.3 `AnnotationTransformations` — add suffix (Annotation)
- [x] 4.4 `MimeTypeTransformations` — add suffix (MimeType)

## 5. UI Transformations (explicit IDs)

- [x] 5.1 `VisualElementTransformations` — add suffix to all calls
- [x] 5.2 `GroupTransformations` — add suffix (Frame, Flex, ButtonGroup, Tab)
- [x] 5.3 `ContainerTransformations` — add suffix
- [x] 5.4 `TabBarTransformations` — add suffix (TabController)
- [x] 5.5 `TabularTransformations` — add suffix (Table, Link, Filter + inline Icon)
- [x] 5.6 `ColumnTransformations` — add suffix (Column + Filter)
- [x] 5.7 `DataColumnTransformations` — add suffix (DataColumn)
- [x] 5.8 `DataFieldTransformations` — add suffix
- [x] 5.9 `TextFieldTransformations` — add suffix (TextField)
- [x] 5.10 `DividerTransformations` — add suffix (Divider)
- [x] 5.11 `PlaceholderTransformations` — add suffix (Spacer)
- [x] 5.12 `IconTransformations` — add suffix (Icon)
- [x] 5.13 `ButtonGroupTransformations` — add suffix (ButtonGroup)
- [x] 5.14 `ActionButtonTransformations` — add suffix to all calls

## 6. UI TabularReferenceField Transformations (explicit IDs)

- [x] 6.1 `TabularReferenceFieldTableTransformations` — all done
- [x] 6.2 `TabularReferenceFieldTableAddSelectorTransformations` — all done
- [x] 6.3 `TabularReferenceFieldLinkTransformations` — all done
- [x] 6.4 `TabularReferenceFieldLinkSetSelectorTransformations` — all done
- [x] 6.5 `TabularReferenceFieldButtonTransformations` — all done

## 7. UI OperationForm Transformations (explicit IDs)

- [x] 7.1 `OperationFormTransformations` — all done
- [x] 7.2 `OperationFormInputTransformations` — all done
- [x] 7.3 `OperationFormOutputTransformations` — all done
- [x] 7.4 `OperationFormConfirmationTransformations` — all done
- [x] 7.5 `OperationFormCallOperationSelectorTransformations` — all done
- [x] 7.6 `OperationFormTableBulkOperationCallTransformations` — all done
- [x] 7.7 `OperationFormTableRowTransformations` — all done
- [x] 7.8 `OperationFormTableTableOperationCallTransformations` — all done

## 8. VisualElement Transformations (explicit IDs)

- [x] 8.1 `TransferObjectFormTransformations` — all done
- [x] 8.2 `TransferObjectViewTransformations` — all done
- [x] 8.3 `TransferObjectTableTransformations` — all done

## 9. Constraint Name Audit

- [x] 9.1 Verify every `Esm2UiConstraintNames` constant matches the corresponding ETL `setId()` rule name — fixed `TimeTypeTimeInput` → `TimeTypeTypeTimeInput` to match ETL

## 10. Verification

- [x] 10.1 Run full dual test suite with exact XMI ID matching and verify all tests pass (139 tests, 0 failures)
