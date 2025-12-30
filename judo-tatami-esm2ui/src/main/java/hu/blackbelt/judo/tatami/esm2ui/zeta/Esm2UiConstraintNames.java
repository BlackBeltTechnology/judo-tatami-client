package hu.blackbelt.judo.tatami.esm2ui.zeta;

/*-
 * #%L
 * Judo :: Tatami :: Esm2Ui
 * %%
 * Copyright (C) 2018 - 2025 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

/**
 * Constants for transformation constraint/rule names.
 * Using constants ensures consistency and enables refactoring.
 */
public final class Esm2UiConstraintNames {

    private Esm2UiConstraintNames() {
        // Prevent instantiation
    }

    // ===== Namespace transformations =====
    public static final String ANNOTATION = "Annotation";
    public static final String MIME_TYPE = "MimeType";

    // ===== Type transformations =====
    public static final String ABSTRACT_DATA_TYPE = "AbstractDataType";
    public static final String DATA_TYPE = "DataType";
    public static final String STRING_TYPE = "StringType";
    public static final String NUMERIC_TYPE = "NumericType";
    public static final String BOOLEAN_TYPE = "BooleanType";
    public static final String DATE_TYPE = "DateType";
    public static final String TIME_TYPE = "TimeType";
    public static final String TIMESTAMP_TYPE = "TimestampType";
    public static final String BINARY_TYPE = "BinaryType";
    public static final String MEASURED_TYPE = "MeasuredType";
    public static final String ENUMERATION_TYPE = "EnumerationType";
    public static final String ENUMERATION_TYPE_MEMBER = "EnumerationTypeMember";
    public static final String ENUMERATION_MEMBER_OPTION = "EnumerationMemberOption";
    public static final String PASSWORD_TYPE = "PasswordType";

    // ===== Structure transformations =====
    public static final String CLASS_TYPE = "ClassType";
    public static final String ABSTRACT_ATTRIBUTE_TYPE = "AbstractAttributeType";
    public static final String ATTRIBUTE_TYPE = "AttributeType";
    public static final String CLONE_ATTRIBUTE_TYPE = "CloneAttributeType";
    public static final String DATA_FEATURE = "DataFeature";
    public static final String ABSTRACT_RELATION_TYPE = "AbstractRelationType";
    public static final String RELATION_TYPE = "RelationType";
    public static final String CLONE_RELATION_TYPE = "CloneRelationType";
    public static final String RELATION_FEATURE = "RelationFeature";
    public static final String RELATION_FEATURE_FORM = "RelationFeatureForm";
    public static final String RELATION_FEATURE_FORM_CREATE_ACTION = "RelationFeatureFormCreateAction";
    public static final String RELATION_FEATURE_FORM_GET_TEMPLATE_ACTION = "RelationFeatureFormGetTemplateAction";
    public static final String RELATION_FEATURE_FORM_BACK_ACTION = "RelationFeatureFormBackAction";
    public static final String RELATION_FEATURE_TABLE = "RelationFeatureTable";
    public static final String RELATION_FEATURE_TABLE_PAGE_DEFINITION = "RelationFeatureTablePageDefinition";
    public static final String RELATION_FEATURE_TABLE_BACK_ACTION = "RelationFeatureTableBackAction";
    public static final String RELATION_FEATURE_TABLE_FILTER_ACTION = "RelationFeatureTableTableFilterAction";
    public static final String RELATION_FEATURE_TABLE_REFRESH_ACTION = "RelationFeatureTableTableRefreshAction";
    public static final String RELATION_FEATURE_TABLE_CREATE_ACTION = "RelationFeatureTableCreateAction";
    public static final String RELATION_FEATURE_TABLE_INLINE_CREATE_ROW_ACTION = "RelationFeatureTableInlineCreateRowAction";
    public static final String RELATION_FEATURE_TABLE_CLEAR_ACTION = "RelationFeatureTableClearAction";
    public static final String RELATION_FEATURE_TABLE_ROW_VIEW_ACTION = "RelationFeatureTableRowViewAction";
    public static final String RELATION_FEATURE_TABLE_ROW_REMOVE_ACTION = "RelationFeatureTableRowRemoveAction";
    public static final String RELATION_FEATURE_TABLE_BULK_REMOVE_ACTION = "RelationFeatureTableBulkRemoveAction";
    public static final String RELATION_FEATURE_TABLE_ROW_DELETE_ACTION = "RelationFeatureTableRowDeleteAction";
    public static final String RELATION_FEATURE_TABLE_BULK_DELETE_ACTION = "RelationFeatureTableBulkDeleteAction";
    public static final String RELATION_FEATURE_TABLE_EXPORT_ACTION = "RelationFeatureTableExportAction";
    public static final String RELATION_FEATURE_TABLE_ADD_SELECTOR_OPEN_PAGE_ACTION = "RelationFeatureTableAddSelectorOpenPageAction";
    public static final String RELATION_FEATURE_TABLE_SET_SELECTOR_OPEN_PAGE_ACTION = "RelationFeatureTableSetSelectorOpenPageAction";
    public static final String RELATION_FEATURE_VIEW = "RelationFeatureView";
    public static final String RELATION_FEATURE_VIEW_BACK_ACTION = "RelationFeatureViewBackAction";
    public static final String RELATION_FEATURE_VIEW_REFRESH_ACTION = "RelationFeatureViewRefreshAction";
    public static final String RELATION_FEATURE_VIEW_UPDATE_ACTION = "RelationFeatureViewUpdateAction";
    public static final String RELATION_FEATURE_VIEW_CANCEL_ACTION = "RelationFeatureViewCancelAction";
    public static final String RELATION_FEATURE_VIEW_DELETE_ACTION = "RelationFeatureViewDeleteAction";
    public static final String RELATION_FEATURE_TABLE_ADD_SELECTOR = "RelationFeatureTableAddSelector";
    public static final String RELATION_FEATURE_TABLE_ADD_SELECTOR_PAGE_DEFINITION = "RelationFeatureTableAddSelectorPageDefinition";
    public static final String RELATION_FEATURE_TABLE_ADD_SELECTOR_ADD_ACTION = "RelationFeatureTableAddSelectorAddAction";
    public static final String RELATION_FEATURE_TABLE_ADD_SELECTOR_CREATE_OPEN_ACTION = "RelationFeatureTableAddSelectorCreateOpenAction";
    public static final String RELATION_FEATURE_TABLE_ADD_SELECTOR_BACK_ACTION = "RelationFeatureTableAddSelectorBackAction";
    public static final String RELATION_FEATURE_TABLE_ADD_SELECTOR_RANGE_ACTION = "RelationFeatureTableAddSelectorTableRangeAction";
    public static final String RELATION_FEATURE_TABLE_ADD_SELECTOR_FILTER_ACTION = "RelationFeatureTableAddSelectorTableFilterAction";
    public static final String RELATION_FEATURE_TABLE_SET_SELECTOR = "RelationFeatureTableSetSelector";
    public static final String RELATION_FEATURE_TABLE_SET_SELECTOR_PAGE_DEFINITION = "RelationFeatureTableSetSelectorPageDefinition";
    public static final String RELATION_FEATURE_TABLE_SET_SELECTOR_SET_ACTION = "RelationFeatureTableSetSelectorSetAction";
    public static final String RELATION_FEATURE_TABLE_SET_SELECTOR_CREATE_OPEN_ACTION = "RelationFeatureTableSetSelectorCreateOpenAction";
    public static final String RELATION_FEATURE_TABLE_SET_SELECTOR_BACK_ACTION = "RelationFeatureTableSetSelectorBackAction";
    public static final String RELATION_FEATURE_TABLE_SET_SELECTOR_RANGE_ACTION = "RelationFeatureTableSetSelectorTableRangeAction";
    public static final String RELATION_FEATURE_TABLE_SET_SELECTOR_FILTER_ACTION = "RelationFeatureTableSetSelectorTableFilterAction";
    public static final String REFERENCE_TYPED_ELEMENT = "ReferenceTypedElement";

    // ===== Operation transformations =====
    public static final String ABSTRACT_OPERATION_TYPE = "AbstractOperationType";
    public static final String OPERATION_TYPE = "OperationType";
    public static final String CLONE_OPERATION_TYPE = "CloneOperationType";
    public static final String OPERATION = "Operation";
    public static final String PARAMETER_TYPE = "ParameterType";
    public static final String INPUT_PARAMETER = "InputParameter";
    public static final String OUTPUT_PARAMETER = "OutputParameter";
    public static final String PARAMETER = "Parameter";
    public static final String OPERATION_OUTPUT_PARAMETER_TYPE = "OperationOutputParameterType";
    public static final String OPERATION_INPUT_PARAMETER_TYPE = "OperationInputParameterType";
    public static final String OPERATION_FAULT_PARAMETER_TYPE = "OperationFaultParameterType";

    // ===== AccessPoint transformations =====
    public static final String ACTOR_TYPE = "ActorType";
    public static final String APPLICATION = "Application";
    public static final String THEME = "Theme";
    public static final String ACTOR = "Actor";
    public static final String AUTHENTICATION = "Authentication";
    public static final String EMPTY_DASHBOARD_PAGE_DEFINITION = "EmptyDashboardPageDefinition";
    public static final String EMPTY_DASHBOARD_PAGE_CONTAINER = "EmptyDashboardPageContainer";
    public static final String ACCESS = "Access";
    public static final String ACCESS_FORM = "AccessForm";
    public static final String ACCESS_FORM_PAGE_DEFINITION = "AccessFormPageDefinition";
    public static final String ACCESS_FORM_BACK_ACTION = "AccessFormBackAction";
    public static final String ACCESS_FORM_CREATE_ACTION = "AccessFormCreateAction";
    public static final String ACCESS_FORM_GET_TEMPLATE_ACTION = "AccessFormGetTemplateAction";
    public static final String ACCESS_TABLE = "AccessTable";
    public static final String ACCESS_VIEW = "AccessView";
    public static final String ACCESS_VIEW_PAGE_DEFINITION = "AccessViewPageDefinition";
    public static final String ACCESS_VIEW_BACK_ACTION = "AccessViewBackAction";
    public static final String ACCESS_VIEW_REFRESH_ACTION = "AccessViewRefreshAction";
    public static final String ACCESS_VIEW_UPDATE_ACTION = "AccessViewUpdateAction";
    public static final String ACCESS_VIEW_CANCEL_ACTION = "AccessViewCancelAction";
    public static final String ACCESS_VIEW_DELETE_ACTION = "AccessViewDeleteAction";
    public static final String CLAIM = "Claim";
    public static final String DATA_TYPE_OPERATION = "DataTypeOperation";
    public static final String BOOLEAN_OPERATION = "BooleanOperation";
    public static final String BOOLEAN_OPERATION_EQUALS = "BooleanOperationEquals";
    public static final String NUMERIC_OPERATION = "NumericOperation";
    public static final String NUMERIC_OPERATION_LESS_THAN = "NumericOperationLessThan";
    public static final String NUMERIC_OPERATION_GREATER_THAN = "NumericOperationGreaterThan";
    public static final String NUMERIC_OPERATION_LESS_OR_EQUAL = "NumericOperationLessOrEqual";
    public static final String NUMERIC_OPERATION_GREATER_OR_EQUAL = "NumericOperationGreaterOrEqual";
    public static final String NUMERIC_OPERATION_EQUAL = "NumericOperationEqual";
    public static final String NUMERIC_OPERATION_NOT_EQUAL = "NumericOperationNotEqual";
    public static final String ENUMERATION_OPERATION = "EnumerationOperation";
    public static final String ENUMERATION_OPERATION_EQUALS = "EnumerationOperationEquals";
    public static final String ENUMERATION_OPERATION_NOT_EQUALS = "EnumerationOperationNotEquals";
    public static final String STRING_OPERATION = "StringOperation";
    public static final String STRING_OPERATION_LESS_THAN = "StringOperationLessThan";
    public static final String STRING_OPERATION_GREATER_THAN = "StringOperationGreaterThan";
    public static final String STRING_OPERATION_LESS_OR_EQUAL = "StringOperationLessOrEqual";
    public static final String STRING_OPERATION_GREATER_OR_EQUAL = "StringOperationGreaterOrEqual";
    public static final String STRING_OPERATION_EQUAL = "StringOperationEqual";
    public static final String STRING_OPERATION_NOT_EQUAL = "StringOperationNotEqual";
    public static final String STRING_OPERATION_MATCHES = "StringOperationMatches";
    public static final String STRING_OPERATION_LIKE = "StringOperationLike";
    public static final String NAVIGATION = "Navigation";
    public static final String NAVIGATION_CONTROLLER = "NavigationController";
    public static final String ACCESS_MENU_NAVIGATION_ITEM_TABLE = "AccessMenuNavigationItemTable";
    public static final String ACCESS_MENU_NAVIGATION_ITEM_VIEW = "AccessMenuNavigationItemView";
    public static final String MENU_ITEM_GROUP = "MenuItemGroup";
    public static final String MENU_ITEM_GROUP_ICON = "MenuItemGroupIcon";
    public static final String MENU_ITEM_OPERATION = "MenuItemOperation";

    // ===== UI transformations =====
    public static final String ACTION_BUTTON = "ActionButton";
    public static final String BUTTON_GROUP = "ButtonGroup";
    public static final String COLUMN = "Column";
    public static final String CONTAINER = "Container";
    public static final String CONTAINER_VISUAL_ELEMENT_ICON = "ContainerVisualElementIcon";
    public static final String CONTAINER_FRAME = "ContainerFrame";
    public static final String ABSTRACT_CONTAINER_VISUAL_ELEMENT = "AbstractContainerVisualElement";
    public static final String DATA_COLUMN = "DataColumn";
    public static final String DATA_FIELD = "DataField";
    public static final String ABSTRACT_DATA_FIELD_VISUAL_ELEMENT = "AbstractDataFieldVisualElement";
    public static final String BINARY_TYPE_INPUT = "BinaryTypeInput";
    public static final String BOOLEAN_TYPE_TRINARY_LOGIC_COMBO = "BooleanTypeTrinaryLogicCombo";
    public static final String BOOLEAN_TYPE_CHECKBOX = "BooleanTypeCheckbox";
    public static final String DATE_TYPE_INPUT = "DateTypeInput";
    public static final String ENUMERATION_TYPE_RADIO = "EnumerationTypeRadio";
    public static final String ENUMERATION_TYPE_COMBO = "EnumerationTypeCombo";
    public static final String ENUMERATION_TYPE_TOGGLE_BUTTONBAR = "EnumerationTypeToggleButtonbar";
    public static final String NUMERIC_TYPE_VISUAL_INPUT = "NumericTypeVisualInput";
    public static final String MEASURED_TYPE_INPUT = "MeasuredTypeInput";
    public static final String STRING_TYPE_TEXT_INPUT = "StringTypeTextInput";
    public static final String STRING_TYPE_TEXT_AREA = "StringTypeTextArea";
    public static final String STRING_TYPE_FORMATTED = "StringTypeFormatted";
    public static final String TIMESTAMP_TYPE_DATE_TIME_INPUT = "TimestampTypeDateTimeInput";
    public static final String TIME_TYPE_TIME_INPUT = "TimeTypeTimeInput";
    public static final String PASSWORD_TYPE_INPUT = "PasswordTypeInput";
    public static final String DIVIDER = "Divider";
    public static final String GROUP = "Group";
    public static final String ICON = "Icon";
    public static final String OPERATION_FORM = "OperationForm";
    public static final String OPERATION_FORM_CALL_OPERATION_SELECTOR = "OperationFormCallOperationSelector";
    public static final String OPERATION_FORM_CONFIRMATION = "OperationFormConfirmation";
    public static final String OPERATION_FORM_INPUT = "OperationFormInput";
    public static final String OPERATION_FORM_OUTPUT = "OperationFormOutput";
    public static final String OPERATION_FORM_TABLE_BULK_OPERATION_CALL = "OperationFormTableBulkOperationCall";
    public static final String OPERATION_FORM_TABLE_ROW = "OperationFormTableRow";
    public static final String OPERATION_FORM_TABLE_TABLE_OPERATION_CALL = "OperationFormTableTableOperationCall";
    public static final String PLACEHOLDER = "Placeholder";
    public static final String TAB_BAR = "TabBar";
    public static final String TABULAR = "Tabular";
    public static final String TABULAR_REFERENCE_FIELD_BUTTON = "TabularReferenceFieldButton";
    public static final String TABULAR_REFERENCE_FIELD_LINK = "TabularReferenceFieldLink";
    public static final String TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR = "TabularReferenceFieldLinkSetSelector";
    public static final String TABULAR_REFERENCE_FIELD_TABLE = "TabularReferenceFieldTable";
    public static final String TABULAR_REFERENCE_FIELD_TABLE_ADD_SELECTOR = "TabularReferenceFieldTableAddSelector";

    // TabularReferenceFieldTable ActionDefinition rules (lazy)
    public static final String TABULAR_REFERENCE_TABLE_FILTER_ACTION_DEFINITION = "TabularReferenceTableFilterActionDefinition";
    public static final String TABULAR_REFERENCE_TABLE_REFRESH_ACTION_DEFINITION = "TabularReferenceTableRefreshActionDefinition";
    public static final String TABULAR_REFERENCE_TABLE_EXPORT_ACTION_DEFINITION = "TabularReferenceTableExportActionDefinition";
    public static final String TABULAR_REFERENCE_TABLE_OPEN_CREATE_FORM_ACTION_DEFINITION = "TabularReferenceTableOpenCreateFormActionDefinition";
    public static final String TABULAR_REFERENCE_TABLE_INLINE_CREATE_ROW_ACTION_DEFINITION = "TabularReferenceTableInlineCreateRowActionDefinition";
    public static final String TABULAR_REFERENCE_TABLE_OPEN_ADD_SELECTOR_ACTION_DEFINITION = "TabularReferenceTableOpenAddSelectorActionDefinition";
    public static final String TABULAR_REFERENCE_TABLE_CLEAR_ACTION_DEFINITION = "TabularReferenceTableClearActionDefinition";
    public static final String TABULAR_REFERENCE_TABLE_BULK_REMOVE_ACTION_DEFINITION = "TabularReferenceTableBulkRemoveActionDefinition";
    public static final String TABULAR_REFERENCE_TABLE_BULK_DELETE_ACTION_DEFINITION = "TabularReferenceTableBulkDeleteActionDefinition";
    public static final String TABULAR_REFERENCE_TABLE_ROW_VIEW_ACTION_DEFINITION = "TabularReferenceTableRowViewActionDefinition";
    public static final String TABULAR_REFERENCE_TABLE_ROW_REMOVE_ACTION_DEFINITION = "TabularReferenceTableRowRemoveActionDefinition";
    public static final String TABULAR_REFERENCE_TABLE_ROW_DELETE_ACTION_DEFINITION = "TabularReferenceTableRowDeleteActionDefinition";

    public static final String TEXT_FIELD = "TextField";
    public static final String VISUAL_ELEMENT = "VisualElement";
    public static final String ABSTRACT_VISUAL_ELEMENT_ACTION_DEFINITION = "AbstractVisualElementActionDefinition";
    public static final String VISUAL_ELEMENT_WRAPPER_ICON = "VisualElementWrapperIcon";
    public static final String VISUAL_ELEMENT_ICON = "VisualElementIcon";
    public static final String VISUAL_ELEMENT_LABEL = "VisualElementLabel";
    public static final String ABSTRACT_VISUAL_ELEMENT = "AbstractVisualElement";

    // ===== VisualElement transformations =====
    public static final String TRANSFER_OBJECT_FORM = "TransferObjectForm";
    public static final String TRANSFER_OBJECT_FORM_PAGE_CONTAINER = "TransferObjectFormPageContainer";
    public static final String TRANSFER_OBJECT_FORM_VISUAL_ELEMENT = "TransferObjectFormVisualElement";
    public static final String TRANSFER_OBJECT_FORM_BACK_ACTION_DEFINITION = "TransferObjectFormBackActionDefinition";
    public static final String TRANSFER_OBJECT_FORM_CREATE_ACTION_DEFINITION = "TransferObjectFormCreateActionDefinition";
    public static final String TRANSFER_OBJECT_FORM_GET_TEMPLATE_ACTION_DEFINITION = "TransferObjectFormGetTemplateActionDefinition";
    public static final String TRANSFER_OBJECT_FORM_BUTTON_GROUP = "TransferObjectFormButtonGroup";
    public static final String TRANSFER_OBJECT_TABLE = "TransferObjectTable";
    public static final String TRANSFER_OBJECT_TABLE_PAGE_CONTAINER = "TransferObjectTablePageContainer";
    public static final String TRANSFER_OBJECT_TABLE_BACK_ACTION_DEFINITION = "TransferObjectTableBackActionDefinition";
    public static final String TRANSFER_OBJECT_TABLE_TABLE_FILTER_ACTION_DEFINITION = "TransferObjectTableTableFilterActionDefinition";
    public static final String TRANSFER_OBJECT_TABLE_TABLE_REFRESH_ACTION_DEFINITION = "TransferObjectTableTableRefreshActionDefinition";
    public static final String TRANSFER_OBJECT_TABLE_CREATE_OPEN_ACTION_DEFINITION = "TransferObjectTableCreateOpenActionDefinition";
    public static final String TRANSFER_OBJECT_TABLE_ROW_VIEW_ACTION_DEFINITION = "TransferObjectTableRowViewActionDefinition";
    public static final String TRANSFER_OBJECT_TABLE_ROW_DELETE_ACTION_DEFINITION = "TransferObjectTableRowDeleteActionDefinition";
    public static final String TRANSFER_OBJECT_TABLE_ROW_REMOVE_ACTION_DEFINITION = "TransferObjectTableRowRemoveActionDefinition";
    public static final String TRANSFER_OBJECT_TABLE_BULK_DELETE_ACTION_DEFINITION = "TransferObjectTableBulkDeleteActionDefinition";
    public static final String TRANSFER_OBJECT_TABLE_BULK_REMOVE_ACTION_DEFINITION = "TransferObjectTableBulkRemoveActionDefinition";
    public static final String TRANSFER_OBJECT_TABLE_EXPORT_ACTION_DEFINITION = "TransferObjectTableExportActionDefinition";
    public static final String TRANSFER_OBJECT_TABLE_SET_SELECTOR_SET_ACTION_DEFINITION = "TransferObjectTableSetSelectorSetActionDefinition";
    public static final String TRANSFER_OBJECT_TABLE_ADD_SELECTOR_ADD_ACTION_DEFINITION = "TransferObjectTableAddSelectorAddActionDefinition";
    public static final String TRANSFER_OBJECT_TABLE_CLEAR_ACTION_DEFINITION = "TransferObjectTableClearActionDefinition";
    public static final String TRANSFER_OBJECT_TABLE_INLINE_CREATE_ROW_ACTION_DEFINITION = "TransferObjectTableInlineCreateRowActionDefinition";
    public static final String TRANSFER_OBJECT_TABLE_ADD_SELECTOR_OPEN_PAGE_ACTION_DEFINITION = "TransferObjectTableAddSelectorOpenPageActionDefinition";
    public static final String TRANSFER_OBJECT_VIEW = "TransferObjectView";
    public static final String TRANSFER_OBJECT_VIEW_PAGE_CONTAINER = "TransferObjectViewPageContainer";
    public static final String TRANSFER_OBJECT_VIEW_VISUAL_ELEMENT = "TransferObjectViewVisualElement";
    public static final String TRANSFER_OBJECT_VIEW_BACK_ACTION_DEFINITION = "TransferObjectViewBackActionDefinition";
    public static final String TRANSFER_OBJECT_VIEW_REFRESH_ACTION_DEFINITION = "TransferObjectViewRefreshActionDefinition";
    public static final String TRANSFER_OBJECT_VIEW_UPDATE_ACTION_DEFINITION = "TransferObjectViewUpdateActionDefinition";
    public static final String TRANSFER_OBJECT_VIEW_CANCEL_ACTION_DEFINITION = "TransferObjectViewCancelActionDefinition";
    public static final String TRANSFER_OBJECT_VIEW_DELETE_ACTION_DEFINITION = "TransferObjectViewDeleteActionDefinition";
}
