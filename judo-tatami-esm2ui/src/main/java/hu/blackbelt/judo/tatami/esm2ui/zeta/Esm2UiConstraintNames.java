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
    public static final String RELATION_FEATURE_TABLE = "RelationFeatureTable";
    public static final String RELATION_FEATURE_VIEW = "RelationFeatureView";
    public static final String RELATION_FEATURE_TABLE_ADD_SELECTOR = "RelationFeatureTableAddSelector";
    public static final String RELATION_FEATURE_TABLE_SET_SELECTOR = "RelationFeatureTableSetSelector";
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
    public static final String ACCESS_TABLE = "AccessTable";
    public static final String ACCESS_VIEW = "AccessView";
    public static final String CLAIM = "Claim";
    public static final String DATA_TYPE_OPERATION = "DataTypeOperation";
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
    public static final String NUMERIC_TYPE_VISUAL_INPUT = "NumericTypeVisualInput";
    public static final String MEASURED_TYPE_INPUT = "MeasuredTypeInput";
    public static final String STRING_TYPE_TEXT_INPUT = "StringTypeTextInput";
    public static final String STRING_TYPE_TEXT_AREA = "StringTypeTextArea";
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
    public static final String TRANSFER_OBJECT_FORM_BACK_ACTION_DEFINITION = "TransferObjectFormBackActionDefinition";
    public static final String TRANSFER_OBJECT_FORM_CREATE_ACTION_DEFINITION = "TransferObjectFormCreateActionDefinition";
    public static final String TRANSFER_OBJECT_FORM_GET_TEMPLATE_ACTION_DEFINITION = "TransferObjectFormGetTemplateActionDefinition";
    public static final String TRANSFER_OBJECT_TABLE = "TransferObjectTable";
    public static final String TRANSFER_OBJECT_TABLE_PAGE_CONTAINER = "TransferObjectTablePageContainer";
    public static final String TRANSFER_OBJECT_TABLE_BACK_ACTION_DEFINITION = "TransferObjectTableBackActionDefinition";
    public static final String TRANSFER_OBJECT_TABLE_TABLE_FILTER_ACTION_DEFINITION = "TransferObjectTableTableFilterActionDefinition";
    public static final String TRANSFER_OBJECT_TABLE_TABLE_REFRESH_ACTION_DEFINITION = "TransferObjectTableTableRefreshActionDefinition";
    public static final String TRANSFER_OBJECT_TABLE_CREATE_OPEN_ACTION_DEFINITION = "TransferObjectTableCreateOpenActionDefinition";
    public static final String TRANSFER_OBJECT_TABLE_ROW_VIEW_ACTION_DEFINITION = "TransferObjectTableRowViewActionDefinition";
    public static final String TRANSFER_OBJECT_TABLE_ROW_DELETE_ACTION_DEFINITION = "TransferObjectTableRowDeleteActionDefinition";
    public static final String TRANSFER_OBJECT_TABLE_BULK_DELETE_ACTION_DEFINITION = "TransferObjectTableBulkDeleteActionDefinition";
    public static final String TRANSFER_OBJECT_TABLE_EXPORT_ACTION_DEFINITION = "TransferObjectTableExportActionDefinition";
    public static final String TRANSFER_OBJECT_VIEW = "TransferObjectView";
    public static final String TRANSFER_OBJECT_VIEW_PAGE_CONTAINER = "TransferObjectViewPageContainer";
    public static final String TRANSFER_OBJECT_VIEW_BACK_ACTION_DEFINITION = "TransferObjectViewBackActionDefinition";
    public static final String TRANSFER_OBJECT_VIEW_REFRESH_ACTION_DEFINITION = "TransferObjectViewRefreshActionDefinition";
    public static final String TRANSFER_OBJECT_VIEW_UPDATE_ACTION_DEFINITION = "TransferObjectViewUpdateActionDefinition";
    public static final String TRANSFER_OBJECT_VIEW_CANCEL_ACTION_DEFINITION = "TransferObjectViewCancelActionDefinition";
    public static final String TRANSFER_OBJECT_VIEW_DELETE_ACTION_DEFINITION = "TransferObjectViewDeleteActionDefinition";
}
