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
    public static final String ACCESS_TABLE_PAGE_DEFINITION = "AccessTablePageDefinition";
    public static final String ACCESS_TABLE_BACK_ACTION = "AccessTableBackAction";
    public static final String ACCESS_TABLE_CREATE_ACTION = "AccessTableCreateAction";
    public static final String ACCESS_TABLE_INLINE_CREATE_ROW_ACTION = "AccessTableInlineCreateRowAction";
    public static final String ACCESS_TABLE_TABLE_FILTER_ACTION = "AccessTableTableFilterAction";
    public static final String ACCESS_TABLE_TABLE_REFRESH_ACTION = "AccessTableTableRefreshAction";
    public static final String ACCESS_TABLE_ROW_VIEW_ACTION = "AccessTableRowViewAction";
    public static final String ACCESS_TABLE_ROW_DELETE_ACTION = "AccessTableRowDeleteAction";
    public static final String ACCESS_TABLE_BULK_DELETE_ACTION = "AccessTableBulkDeleteAction";
    public static final String ACCESS_TABLE_EXPORT_ACTION = "AccessTableExportAction";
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
    public static final String ACTION_BUTTON = "ActionButtonVisualElement";
    public static final String BUTTON_GROUP = "ButtonGroup";
    public static final String COLUMN = "TableColumn";
    public static final String TABLE_RELATION_COLUMN = "TableRelationColumn";
    public static final String CONTAINER_VISUAL_ELEMENT_ICON = "ContainerVisualElementIcon";
    public static final String CONTAINER_FRAME = "ContainerFrame";
    public static final String ABSTRACT_CONTAINER_VISUAL_ELEMENT = "AbstractContainerVisualElement";
    public static final String DATA_COLUMN = "DataColumn";
    public static final String DATA_FIELD = "DataField";
    public static final String ABSTRACT_DATA_FIELD_VISUAL_ELEMENT = "AbstractDataFieldVisualElement";
    public static final String BINARY_TYPE_INPUT = "BinaryTypeInput";
    public static final String BOOLEAN_TYPE_TRINARY_LOGIC_COMBO = "BooleanTypeTrinaryLogicCombo";
    public static final String BOOLEAN_TYPE_CHECKBOX = "BooleanTypeCheckbox";
    public static final String BOOLEAN_TYPE_SWITCH = "BooleanTypeSwitch";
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
    public static final String TIME_TYPE_TIME_INPUT = "TimeTypeTypeTimeInput";
    public static final String PASSWORD_TYPE_INPUT = "PasswordTypeInput";
    public static final String DIVIDER = "Divider";
    public static final String GROUP = "GroupVisualElement";
    public static final String ICON = "IconVisualElement";
    public static final String ICON_ICON = "IconIcon";
    public static final String OPERATION_FORM_VISUAL_ELEMENT = "OperationFormVisualElement";
    public static final String OPERATION_FORM_CALL_OPERATION_SELECTOR = "OperationFormCallOperationSelector";
    public static final String OPERATION_FORM_CONFIRMATION = "OperationFormConfirmation";
    public static final String OPERATION_FORM_INPUT = "OperationFormInput";
    public static final String OPERATION_FORM_OUTPUT = "OperationFormOutput";
    public static final String OPERATION_FORM_TABLE_BULK_OPERATION_CALL = "OperationFormTableBulkOperationCall";
    public static final String OPERATION_FORM_TABLE_ROW = "OperationFormTableRow";
    public static final String OPERATION_FORM_TABLE_TABLE_OPERATION_CALL = "OperationFormTableTableOperationCall";

    // OperationFormTableBulkOperationCall rules (lazy)
    public static final String OPERATION_FORM_TABLE_BULK_CALL_OPERATION_BUTTON_ICON = "OperationFormTableBulkCallOperationButtonIcon";
    public static final String OPERATION_FORM_TABLE_BULK_CALL_OPERATION_BUTTON = "OperationFormTableBulkCallOperationButton";
    public static final String OPERATION_FORM_TABLE_BULK_CALL_ACTION_DEFINITION = "OperationFormTableBulkCallActionDefinition";
    public static final String OPERATION_FORM_TABLE_BULK_CALL_BUTTON_ICON = "OperationFormTableBulkCallButtonIcon";
    public static final String OPERATION_FORM_TABLE_BULK_CALL_BUTTON = "OperationFormTableBulkCallButton";
    public static final String OPERATION_FORM_TABLE_BULK_CALL_ACTION = "OperationFormTableBulkCallAction";

    // OperationFormTableTableOperationCall rules (lazy)
    public static final String OPERATION_FORM_TABLE_TABLE_CALL_ACTION = "OperationFormTableTableCallAction";
    public static final String OPERATION_FORM_TABLE_NON_BULK_MAPPED_INPUT_CALL_SELECTOR_OPEN_PAGE_ACTION_DEFINITION = "OperationFormTableNonBulkMappedInputCallSelectorOpenPageActionDefinition";
    public static final String OPERATION_FORM_TABLE_NON_BULK_OPEN_PAGE_UNMAPPED_INPUT_ACTION_DEFINITION = "OperationFormTableNonBulkOpenPageUnmappedInputActionDefinition";
    public static final String OPERATION_FORM_TABLE_NON_BULK_CALL_ACTION_DEFINITION = "OperationFormTableNonBulkCallActionDefinition";
    public static final String OPERATION_FORM_VIEW_CALL_ACTION_DEFINITION = "OperationFormViewCallActionDefinition";
    public static final String OPERATION_FORM_TABLE_NON_BULK_CALL_OPERATION_BUTTON_ICON = "OperationFormTableNonBulkCallOperationButtonIcon";
    public static final String OPERATION_FORM_TABLE_NON_BULK_CALL_OPERATION_BUTTON = "OperationFormTableNonBulkCallOperationButton";

    // OperationFormTableRow rules (lazy)
    public static final String OPERATION_FORM_TABLE_ROW_CALL_OPERATION_BUTTON_ICON = "OperationFormTableRowCallOperationButtonIcon";
    public static final String OPERATION_FORM_TABLE_ROW_CALL_OPERATION_BUTTON = "OperationFormTableRowCallOperationButton";
    public static final String OPERATION_FORM_TABLE_ROW_MAPPED_INPUT_CALL_SELECTOR_OPEN_PAGE_ACTION_DEFINITION = "OperationFormTableRowMappedInputCallSelectorOpenPageActionDefinition";
    public static final String OPERATION_FORM_TABLE_ROW_OPEN_PAGE_UNMAPPED_INPUT_ACTION_DEFINITION = "OperationFormTableRowOpenPageUnmappedInputActionDefinition";
    public static final String OPERATION_FORM_TABLE_ROW_CALL_ACTION_DEFINITION = "OperationFormTableRowCallActionDefinition";
    public static final String OPERATION_FORM_TABLE_ROW_CALL_BUTTON_ICON = "OperationFormTableRowCallButtonIcon";
    public static final String OPERATION_FORM_TABLE_ROW_CALL_BUTTON = "OperationFormTableRowCallButton";
    public static final String OPERATION_FORM_TABLE_ROW_CALL_ACTION = "OperationFormTableRowCallAction";

    // OperationFormMappedInput rules (lazy)
    public static final String OPERATION_FORM_MAPPED_INPUT_CALL_OPERATION_SELECTOR_CALL_OPERATION_ACTION_DEFINITION = "OperationFormMappedInputCallOperationSelectorCallOperationActionDefinition";
    public static final String OPERATION_FORM_MAPPED_INPUT_SELECTOR_CALL_OPERATION_PAGE_DEFINITION = "OperationFormMappedInputSelectorCallOperationPageDefinition";
    public static final String OPERATION_FORM_MAPPED_INPUT_SELECTOR_CALL_OPERATION_PAGE_DEFINITION_FOR_MENU_OPERATIONS = "OperationFormMappedInputSelectorCallOperationPageDefinitionForMenuOperations";

    // OperationFormInput rules (lazy)
    public static final String OPERATION_UNMAPPED_INPUT_PAGE_DEFINITION = "OperationUnmappedInputPageDefinition";
    public static final String OPERATION_UNMAPPED_INPUT_BACK_ACTION = "OperationUnmappedInputBackAction";
    public static final String OPERATION_UNMAPPED_GET_TEMPLATE_ACTION = "OperationUnmappedGetTemplateAction";
    public static final String OPERATION_UNMAPPED_CALL_OPERATION_ACTION = "OperationUnmappedCallOperationAction";
    public static final String OPERATION_FORM_CALL_ACTION_DEFINITION = "OperationFormCallActionDefinition";
    public static final String OPERATION_OUTPUT_PAGE_DEFINITION = "OperationOutputPageDefinition";

    // OperationFormOutput action rules (lazy)
    public static final String OPERATION_FORM_OUTPUT_BACK_ACTION = "OperationFormOutputBackAction";
    public static final String OPERATION_FORM_OUTPUT_VIEW_BACK_ACTION = "OperationFormOutputViewBackAction";
    public static final String OPERATION_FORM_OUTPUT_REFRESH_ACTION = "OperationFormOutputRefreshAction";
    public static final String OPERATION_FORM_OUTPUT_UPDATE_ACTION = "OperationFormOutputUpdateAction";
    public static final String OPERATION_FORM_OUTPUT_CANCEL_ACTION = "OperationFormOutputCancelAction";
    public static final String OPERATION_FORM_OUTPUT_DELETE_ACTION = "OperationFormOutputDeleteAction";

    public static final String PLACEHOLDER = "Placeholder";
    public static final String TAB_BAR = "TabBar";
    public static final String TABULAR = "Tabular";
    public static final String TABULAR_REFERENCE_FIELD_BUTTON = "TabularReferenceFieldButton";

    // TabularReferenceFieldButton ActionDefinition rules (lazy)
    public static final String TABULAR_REFERENCE_FIELD_BUTTON_OPEN_PAGE_ACTION_DEFINITION = "TabularReferenceFieldButtonOpenPageActionDefinition";
    public static final String TABULAR_REFERENCE_FIELD_BUTTON_PRE_FETCH_ACTION_DEFINITION = "TabularReferenceFieldButtonPreFetchActionDefinition";

    // TabularReferenceFieldButton Action rules (lazy)
    public static final String TABULAR_REFERENCE_FIELD_BUTTON_OPEN_PAGE_ACTION = "TabularReferenceFieldButtonOpenPageAction";
    public static final String TABULAR_REFERENCE_FIELD_BUTTON_PRE_FETCH_ACTION = "TabularReferenceFieldButtonPreFetchAction";

    public static final String TABULAR_REFERENCE_FIELD_LINK = "TabularReferenceFieldLink";
    public static final String TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR = "TabularReferenceFieldLinkSetSelector";
    public static final String TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_PAGE_DEFINITION = "TabularReferenceFieldLinkSetSelectorPageDefinition";
    public static final String TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_SET_ACTION = "TabularReferenceFieldLinkSetSelectorSetAction";
    public static final String TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_BACK_ACTION = "TabularReferenceFieldLinkSetSelectorBackAction";
    public static final String TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_TABLE_FILTER_ACTION = "TabularReferenceFieldLinkSetSelectorTableFilterAction";
    public static final String TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_TABLE_RANGE_ACTION = "TabularReferenceFieldLinkSetSelectorTableRangeAction";
    public static final String TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_TABLE_CREATE_OPEN_ACTION = "TabularReferenceFieldLinkSetSelectorTableCreateOpenAction";
    public static final String TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_TABLE_INLINE_CREATE_ROW_ACTION = "TabularReferenceFieldLinkSetSelectorTableInlineCreateRowAction";

    // TabularReferenceFieldLink Icon rules (lazy)
    public static final String TABULAR_REFERENCE_FIELD_LINK_ICON = "TabularReferenceFieldLinkIcon";
    public static final String TABULAR_REFERENCE_FIELD_LINK_VIEW_BUTTON_ICON = "TabularReferenceFieldLinkViewButtonIcon";
    public static final String TABULAR_REFERENCE_FIELD_LINK_CREATE_BUTTON_ICON = "TabularReferenceFieldLinkCreateButtonIcon";
    public static final String TABULAR_REFERENCE_FIELD_LINK_DELETE_BUTTON_ICON = "TabularReferenceFieldLinkDeleteButtonIcon";
    public static final String TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_BUTTON_ICON = "TabularReferenceFieldLinkSetSelectorButtonIcon";
    public static final String TABULAR_REFERENCE_FIELD_LINK_UNSET_BUTTON_ICON = "TabularReferenceFieldLinkUnsetButtonIcon";

    // TabularReferenceFieldLink ButtonGroup rules (lazy)
    public static final String TABULAR_REFERENCE_FIELD_LINK_BUTTON_GROUP = "TabularReferenceFieldLinkButtonGroup";

    // TabularReferenceFieldLink Button rules (lazy)
    public static final String TABULAR_REFERENCE_FIELD_LINK_VIEW_BUTTON = "TabularReferenceFieldLinkViewButton";
    public static final String TABULAR_REFERENCE_FIELD_LINK_CREATE_BUTTON = "TabularReferenceFieldLinkCreateButton";
    public static final String TABULAR_REFERENCE_FIELD_LINK_DELETE_BUTTON = "TabularReferenceFieldLinkDeleteButton";
    public static final String TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_BUTTON = "TabularReferenceFieldLinkSetSelectorButton";
    public static final String TABULAR_REFERENCE_FIELD_LINK_UNSET_BUTTON = "TabularReferenceFieldLinkUnsetButton";

    // TabularReferenceFieldLink ActionDefinition rules (lazy)
    public static final String TABULAR_REFERENCE_FIELD_LINK_VIEW_ACTION_DEFINITION = "TabularReferenceFieldLinkViewActionDefinition";
    public static final String TABULAR_REFERENCE_FIELD_LINK_CREATE_OPEN_ACTION_DEFINITION = "TabularReferenceFieldLinkCreateOpenActionDefinition";
    public static final String TABULAR_REFERENCE_FIELD_LINK_DELETE_ACTION_DEFINITION = "TabularReferenceFieldLinkDeleteActionDefinition";
    public static final String TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_OPEN_PAGE_ACTION_DEFINITION = "TabularReferenceFieldLinkSetSelectorOpenPageActionDefinition";
    public static final String TABULAR_REFERENCE_FIELD_LINK_UNSET_ACTION_DEFINITION = "TabularReferenceFieldLinkUnsetActionDefinition";
    public static final String TABULAR_REFERENCE_FIELD_LINK_AUTOCOMPLETE_RANGE_ACTION_DEFINITION = "TabularReferenceFieldLinkAutocompleteRangeActionDefinition";
    public static final String TABULAR_REFERENCE_FIELD_LINK_AUTOCOMPLETE_SET_ACTION_DEFINITION = "TabularReferenceFieldLinkAutocompleteSetActionDefinition";
    public static final String TABULAR_REFERENCE_FIELD_LINK_REFRESH_ACTION_DEFINITION = "TabularReferenceFieldLinkRefreshActionDefinition";

    // TabularReferenceFieldLink Action rules (lazy)
    public static final String TABULAR_REFERENCE_FIELD_LINK_VIEW_ACTION = "TabularReferenceFieldLinkViewAction";
    public static final String TABULAR_REFERENCE_FIELD_LINK_CREATE_ACTION = "TabularReferenceFieldLinkCreateAction";
    public static final String TABULAR_REFERENCE_FIELD_LINK_DELETE_ACTION = "TabularReferenceFieldLinkDeleteAction";
    public static final String TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_OPEN_PAGE_ACTION = "TabularReferenceFieldLinkSetSelectorOpenPageAction";
    public static final String TABULAR_REFERENCE_FIELD_LINK_UNSET_ACTION = "TabularReferenceFieldLinkUnsetAction";
    public static final String TABULAR_REFERENCE_FIELD_LINK_AUTOCOMPLETE_RANGE_ACTION = "TabularReferenceFieldLinkAutocompleteRangeAction";
    public static final String TABULAR_REFERENCE_FIELD_LINK_AUTOCOMPLETE_SET_ACTION = "TabularReferenceFieldLinkAutocompleteSetAction";
    public static final String TABULAR_REFERENCE_FIELD_LINK_REFRESH_ACTION = "TabularReferenceFieldLinkRefreshAction";

    public static final String TABULAR_REFERENCE_FIELD_TABLE = "TabularReferenceFieldRelationDefinedTable";
    public static final String TABULAR_REFERENCE_FIELD_TABLE_ADD_SELECTOR = "TabularReferenceFieldTableAddSelector";
    public static final String TABULAR_REFERENCE_FIELD_TABLE_ADD_SELECTOR_PAGE_DEFINITION = "TabularReferenceFieldTableAddSelectorPageDefinition";
    public static final String TABULAR_REFERENCE_FIELD_TABLE_ADD_SELECTOR_TABLE_CREATE_OPEN_ACTION = "TabularReferenceFieldTableAddSelectorTableCreateOpenAction";
    public static final String TABULAR_REFERENCE_FIELD_TABLE_ADD_SELECTOR_TABLE_INLINE_CREATE_ROW_ACTION = "TabularReferenceFieldTableAddSelectorTableInlineCreateRowAction";

    // TabularReferenceFieldTable ActionDefinition rules (lazy)
    public static final String TABULAR_REFERENCE_TABLE_FILTER_ACTION_DEFINITION = "TabularReferenceTableFilterActionDefinition";
    public static final String TABULAR_REFERENCE_TABLE_REFRESH_ACTION_DEFINITION = "TabularReferenceTableRefreshActionDefinition";
    public static final String TABULAR_REFERENCE_TABLE_EXPORT_ACTION_DEFINITION = "TabularReferenceTableExportActionDefinition";
    public static final String TABULAR_REFERENCE_TABLE_OPEN_CREATE_FORM_ACTION_DEFINITION = "TabularReferenceTableCreateOpenActionDefinition";
    public static final String TABULAR_REFERENCE_TABLE_INLINE_CREATE_ROW_ACTION_DEFINITION = "TabularReferenceTableInlineCreateRowActionDefinition";
    public static final String TABULAR_REFERENCE_TABLE_OPEN_ADD_SELECTOR_ACTION_DEFINITION = "TabularReferenceTableOpenAddSelectorActionDefinition";
    public static final String TABULAR_REFERENCE_TABLE_CLEAR_ACTION_DEFINITION = "TabularReferenceTableClearActionDefinition";
    public static final String TABULAR_REFERENCE_TABLE_BULK_REMOVE_ACTION_DEFINITION = "TabularReferenceTableBulkRemoveActionDefinition";
    public static final String TABULAR_REFERENCE_TABLE_BULK_DELETE_ACTION_DEFINITION = "TabularReferenceTableBulkDeleteActionDefinition";
    public static final String TABULAR_REFERENCE_TABLE_ROW_VIEW_ACTION_DEFINITION = "TabularReferenceTableRowViewActionDefinition";
    public static final String TABULAR_REFERENCE_TABLE_ROW_REMOVE_ACTION_DEFINITION = "TabularReferenceTableRowRemoveActionDefinition";
    public static final String TABULAR_REFERENCE_TABLE_ROW_DELETE_ACTION_DEFINITION = "TabularReferenceTableRowDeleteActionDefinition";
    public static final String TABULAR_REFERENCE_TABLE_AUTOCOMPLETE_ADD_ACTION_DEFINITION = "TabularReferenceTableAutocompleteAddActionDefinition";
    public static final String TABULAR_REFERENCE_TABLE_AUTOCOMPLETE_RANGE_ACTION_DEFINITION = "TabularReferenceTableAutocompleteRangeActionDefinition";

    // TabularReferenceFieldTable ButtonGroup rules (lazy)
    public static final String TABULAR_REFERENCE_TABLE_BUTTON_GROUP = "TabularReferenceTableButtonGroup";
    public static final String TABULAR_REFERENCE_TABLE_ROW_BUTTON_GROUP = "TabularReferenceTableRowButtonGroup";

    // TabularReferenceFieldTable Button rules (lazy)
    public static final String TABULAR_REFERENCE_TABLE_FILTER_BUTTON = "TabularReferenceTableFilterButton";
    public static final String TABULAR_REFERENCE_TABLE_REFRESH_BUTTON = "TabularReferenceTableRefreshButton";
    public static final String TABULAR_REFERENCE_TABLE_EXPORT_BUTTON = "TabularReferenceTableExportButton";
    public static final String TABULAR_REFERENCE_TABLE_CREATE_BUTTON = "TabularReferenceTableCreateButton";
    public static final String TABULAR_REFERENCE_TABLE_INLINE_CREATE_BUTTON = "TabularReferenceTableInlineCreateButton";
    public static final String TABULAR_REFERENCE_TABLE_ADD_SELECTOR_BUTTON = "TabularReferenceTableAddSelectorButton";
    public static final String TABULAR_REFERENCE_TABLE_CLEAR_BUTTON = "TabularReferenceTableClearButton";
    public static final String TABULAR_REFERENCE_TABLE_BULK_REMOVE_BUTTON = "TabularReferenceTableBulkRemoveButton";
    public static final String TABULAR_REFERENCE_TABLE_BULK_DELETE_BUTTON = "TabularReferenceTableBulkDeleteButton";
    public static final String TABULAR_REFERENCE_TABLE_ROW_VIEW_BUTTON = "TabularReferenceTableRowViewButton";
    public static final String TABULAR_REFERENCE_TABLE_ROW_REMOVE_BUTTON = "TabularReferenceTableRowRemoveButton";
    public static final String TABULAR_REFERENCE_TABLE_ROW_DELETE_BUTTON = "TabularReferenceTableRowDeleteButton";

    // TabularReferenceFieldTable ButtonIcon rules (lazy)
    public static final String TABULAR_REFERENCE_FIELD_TABLE_ICON = "TabularReferenceFieldTableIcon";
    public static final String TABULAR_REFERENCE_TABLE_FILTER_BUTTON_ICON = "TabularReferenceTableFilterButtonIcon";
    public static final String TABULAR_REFERENCE_TABLE_REFRESH_BUTTON_ICON = "TabularReferenceTableRefreshButtonIcon";
    public static final String TABULAR_REFERENCE_TABLE_EXPORT_BUTTON_ICON = "TabularReferenceTableExportButtonIcon";
    public static final String TABULAR_REFERENCE_TABLE_CREATE_BUTTON_ICON = "TabularReferenceTableCreateButtonIcon";
    public static final String TABULAR_REFERENCE_TABLE_INLINE_CREATE_BUTTON_ICON = "TabularReferenceTableInlineCreateButtonIcon";
    public static final String TABULAR_REFERENCE_TABLE_ADD_SELECTOR_BUTTON_ICON = "TabularReferenceTableAddSelectorButtonIcon";
    public static final String TABULAR_REFERENCE_TABLE_CLEAR_BUTTON_ICON = "TabularReferenceTableClearButtonIcon";
    public static final String TABULAR_REFERENCE_TABLE_BULK_REMOVE_BUTTON_ICON = "TabularReferenceTableBulkRemoveButtonIcon";
    public static final String TABULAR_REFERENCE_TABLE_BULK_DELETE_BUTTON_ICON = "TabularReferenceTableBulkDeleteButtonIcon";
    public static final String TABULAR_REFERENCE_TABLE_ROW_VIEW_BUTTON_ICON = "TabularReferenceTableRowViewButtonIcon";
    public static final String TABULAR_REFERENCE_TABLE_ROW_REMOVE_BUTTON_ICON = "TabularReferenceTableRowRemoveButtonIcon";
    public static final String TABULAR_REFERENCE_TABLE_ROW_DELETE_BUTTON_ICON = "TabularReferenceTableRowDeleteButtonIcon";

    // TabularReferenceFieldTable Action rules (lazy)
    public static final String TABULAR_REFERENCE_TABLE_FILTER_ACTION = "TabularReferenceTableFilterAction";
    public static final String TABULAR_REFERENCE_TABLE_REFRESH_ACTION = "TabularReferenceTableRefreshAction";
    public static final String TABULAR_REFERENCE_TABLE_EXPORT_ACTION = "TabularReferenceTableExportAction";
    public static final String TABULAR_REFERENCE_TABLE_CREATE_ACTION = "TabularReferenceTableCreateAction";
    public static final String TABULAR_REFERENCE_TABLE_INLINE_CREATE_ROW_ACTION = "TabularReferenceTableInlineCreateRowAction";
    public static final String TABULAR_REFERENCE_TABLE_ADD_SELECTOR_OPEN_PAGE_ACTION = "TabularReferenceTableAddSelectorOpenPageAction";
    public static final String TABULAR_REFERENCE_TABLE_CLEAR_ACTION = "TabularReferenceTableClearAction";
    public static final String TABULAR_REFERENCE_TABLE_BULK_REMOVE_ACTION = "TabularReferenceTableBulkRemoveAction";
    public static final String TABULAR_REFERENCE_TABLE_BULK_DELETE_ACTION = "TabularReferenceTableBulkDeleteAction";
    public static final String TABULAR_REFERENCE_TABLE_ROW_VIEW_ACTION = "TabularReferenceTableRowViewAction";
    public static final String TABULAR_REFERENCE_TABLE_ROW_REMOVE_ACTION = "TabularReferenceTableRowRemoveAction";
    public static final String TABULAR_REFERENCE_TABLE_ROW_DELETE_ACTION = "TabularReferenceTableRowDeleteAction";
    public static final String TABULAR_REFERENCE_TABLE_AUTOCOMPLETE_RANGE_ACTION = "TabularReferenceTableAutocompleteRangeAction";
    public static final String TABULAR_REFERENCE_TABLE_AUTOCOMPLETE_ADD_ACTION = "TabularReferenceTableAutocompleteAddAction";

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
    public static final String TRANSFER_OBJECT_FORM_BACK_BUTTON = "TransferObjectFormBackButton";
    public static final String TRANSFER_OBJECT_FORM_BACK_BUTTON_ICON = "TransferObjectFormBackButtonIcon";
    public static final String TRANSFER_OBJECT_FORM_CREATE_BUTTON = "TransferObjectFormCreateButton";
    public static final String TRANSFER_OBJECT_FORM_CREATE_BUTTON_ICON = "TransferObjectFormCreateButtonIcon";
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
    public static final String TRANSFER_OBJECT_TABLE_SET_SELECTOR_OPEN_PAGE_ACTION_DEFINITION = "TransferObjectTableSetSelectorOpenPageActionDefinition";
    public static final String TRANSFER_OBJECT_TABLE_ADD_ACTION_DEFINITION = "TransferObjectTableAddActionDefinition";

    // TransferObjectTable rules (lazy) - Table, Frame, VisualElement, ButtonGroups
    public static final String TRANSFER_OBJECT_TABLE_TABLE = "TransferObjectTableTable";
    public static final String TRANSFER_OBJECT_TABLE_FRAME = "TransferObjectTableFrame";
    public static final String TRANSFER_OBJECT_TABLE_VISUAL_ELEMENT = "TransferObjectTableVisualElement";
    public static final String TRANSFER_OBJECT_TABLE_BUTTON_GROUP = "TransferObjectTableButtonGroup";
    public static final String TRANSFER_OBJECT_TABLE_TABLE_BUTTON_GROUP = "TransferObjectTableTableButtonGroup";
    public static final String TRANSFER_OBJECT_TABLE_ROW_BUTTON_GROUP = "TransferObjectTableRowButtonGroup";

    // TransferObjectTable Button rules (lazy)
    public static final String TRANSFER_OBJECT_TABLE_BACK_BUTTON = "TransferObjectTableBackButton";
    public static final String TRANSFER_OBJECT_TABLE_BACK_BUTTON_ICON = "TransferObjectTableBackButtonIcon";
    public static final String TRANSFER_OBJECT_TABLE_TABLE_FILTER_BUTTON = "TransferObjectTableTableFilterButton";
    public static final String TRANSFER_OBJECT_TABLE_TABLE_FILTER_BUTTON_ICON = "TransferObjectTableTableFilterButtonIcon";
    public static final String TRANSFER_OBJECT_TABLE_TABLE_REFRESH_BUTTON = "TransferObjectTableTableRefreshButton";
    public static final String TRANSFER_OBJECT_TABLE_TABLE_REFRESH_BUTTON_ICON = "TransferObjectTableTableRefreshButtonIcon";
    public static final String TRANSFER_OBJECT_TABLE_CREATE_BUTTON = "TransferObjectTableCreateButton";
    public static final String TRANSFER_OBJECT_TABLE_CREATE_BUTTON_ICON = "TransferObjectTableCreateButtonIcon";
    public static final String TRANSFER_OBJECT_TABLE_INLINE_CREATE_BUTTON = "TransferObjectTableInlineCreateButton";
    public static final String TRANSFER_OBJECT_TABLE_INLINE_CREATE_BUTTON_ICON = "TransferObjectTableInlineCreateButtonIcon";
    public static final String TRANSFER_OBJECT_TABLE_ADD_SELECTOR_BUTTON = "TransferObjectTableAddSelectorButton";
    public static final String TRANSFER_OBJECT_TABLE_ADD_SELECTOR_BUTTON_ICON = "TransferObjectTableAddSelectorButtonIcon";
    public static final String TRANSFER_OBJECT_TABLE_SET_SELECTOR_BUTTON = "TransferObjectTableSetSelectorButton";
    public static final String TRANSFER_OBJECT_TABLE_SET_SELECTOR_BUTTON_ICON = "TransferObjectTableSetSelectorButtonIcon";
    public static final String TRANSFER_OBJECT_TABLE_SET_SELECTOR_SET_BUTTON = "TransferObjectTableSetSelectorSetButton";
    public static final String TRANSFER_OBJECT_TABLE_SET_SELECTOR_SET_BUTTON_ICON = "TransferObjectTableSetSelectorSetButtonIcon";
    public static final String TRANSFER_OBJECT_TABLE_ADD_SELECTOR_ADD_BUTTON = "TransferObjectTableAddSelectorAddButton";
    public static final String TRANSFER_OBJECT_TABLE_ADD_SELECTOR_ADD_BUTTON_ICON = "TransferObjectTableAddSelectorAddButtonIcon";
    public static final String TRANSFER_OBJECT_TABLE_CLEAR_BUTTON = "TransferObjectTableClearButton";
    public static final String TRANSFER_OBJECT_TABLE_CLEAR_BUTTON_ICON = "TransferObjectTableClearButtonIcon";
    public static final String TRANSFER_OBJECT_TABLE_BULK_REMOVE_BUTTON = "TransferObjectTableBulkRemoveButton";
    public static final String TRANSFER_OBJECT_TABLE_BULK_REMOVE_BUTTON_ICON = "TransferObjectTableBulkRemoveButtonIcon";
    public static final String TRANSFER_OBJECT_TABLE_BULK_DELETE_BUTTON = "TransferObjectTableBulkDeleteButton";
    public static final String TRANSFER_OBJECT_TABLE_BULK_DELETE_BUTTON_ICON = "TransferObjectTableBulkDeleteButtonIcon";
    public static final String TRANSFER_OBJECT_TABLE_EXPORT_BUTTON = "TransferObjectTableExportButton";
    public static final String TRANSFER_OBJECT_TABLE_EXPORT_BUTTON_ICON = "TransferObjectTableExportButtonIcon";
    public static final String TRANSFER_OBJECT_TABLE_ADD_BUTTON = "TransferObjectTableAddButton";
    public static final String TRANSFER_OBJECT_TABLE_ADD_BUTTON_ICON = "TransferObjectTableAddButtonIcon";
    public static final String TRANSFER_OBJECT_TABLE_ROW_VIEW_BUTTON = "TransferObjectTableRowViewButton";
    public static final String TRANSFER_OBJECT_TABLE_ROW_VIEW_BUTTON_ICON = "TransferObjectTableRowViewButtonIcon";
    public static final String TRANSFER_OBJECT_TABLE_ROW_DELETE_BUTTON = "TransferObjectTableRowDeleteButton";
    public static final String TRANSFER_OBJECT_TABLE_ROW_DELETE_BUTTON_ICON = "TransferObjectTableRowDeleteButtonIcon";
    public static final String TRANSFER_OBJECT_TABLE_ROW_REMOVE_BUTTON = "TransferObjectTableRowRemoveButton";
    public static final String TRANSFER_OBJECT_TABLE_ROW_REMOVE_BUTTON_ICON = "TransferObjectTableRowRemoveButtonIcon";

    public static final String TRANSFER_OBJECT_VIEW = "TransferObjectView";
    public static final String TRANSFER_OBJECT_VIEW_PAGE_CONTAINER = "TransferObjectViewPageContainer";
    public static final String TRANSFER_OBJECT_VIEW_VISUAL_ELEMENT = "TransferObjectViewVisualElement";
    public static final String TRANSFER_OBJECT_VIEW_BACK_ACTION_DEFINITION = "TransferObjectViewBackActionDefinition";
    public static final String TRANSFER_OBJECT_VIEW_REFRESH_ACTION_DEFINITION = "TransferObjectViewRefreshActionDefinition";
    public static final String TRANSFER_OBJECT_VIEW_UPDATE_ACTION_DEFINITION = "TransferObjectViewUpdateActionDefinition";
    public static final String TRANSFER_OBJECT_VIEW_CANCEL_ACTION_DEFINITION = "TransferObjectViewCancelActionDefinition";
    public static final String TRANSFER_OBJECT_VIEW_DELETE_ACTION_DEFINITION = "TransferObjectViewDeleteActionDefinition";
    public static final String TRANSFER_OBJECT_VIEW_BUTTON_GROUP = "TransferObjectViewButtonGroup";
    public static final String TRANSFER_OBJECT_VIEW_BACK_BUTTON = "TransferObjectViewBackButton";
    public static final String TRANSFER_OBJECT_VIEW_BACK_BUTTON_ICON = "TransferObjectViewBackButtonIcon";
    public static final String TRANSFER_OBJECT_VIEW_REFRESH_BUTTON = "TransferObjectViewRefreshButton";
    public static final String TRANSFER_OBJECT_VIEW_REFRESH_BUTTON_ICON = "TransferObjectViewRefreshButtonIcon";
    public static final String TRANSFER_OBJECT_VIEW_DELETE_BUTTON = "TransferObjectViewDeleteButton";
    public static final String TRANSFER_OBJECT_VIEW_DELETE_BUTTON_ICON = "TransferObjectViewDeleteButtonIcon";
    public static final String TRANSFER_OBJECT_VIEW_CANCEL_BUTTON = "TransferObjectViewCancelButton";
    public static final String TRANSFER_OBJECT_VIEW_CANCEL_BUTTON_ICON = "TransferObjectViewCancelButtonIcon";
    public static final String TRANSFER_OBJECT_VIEW_UPDATE_BUTTON = "TransferObjectViewUpdateButton";
    public static final String TRANSFER_OBJECT_VIEW_UPDATE_BUTTON_ICON = "TransferObjectViewUpdateButtonIcon";
}
