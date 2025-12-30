package hu.blackbelt.judo.tatami.esm2ui.zeta.transformations.accesspoint;

/*-
 * #%L
 * Judo :: Tatami :: ESM2UI :: Zeta Transformations
 * %%
 * Copyright (C) 2018 - 2024 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * SPDX-License-Identifier: EPL-2.0
 * #L%
 */

import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.DataColumn;
import hu.blackbelt.judo.meta.ui.Action;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.BackActionDefinition;
import hu.blackbelt.judo.meta.ui.BulkCallOperationActionDefinition;
import hu.blackbelt.judo.meta.ui.BulkDeleteActionDefinition;
import hu.blackbelt.judo.meta.ui.Button;
import hu.blackbelt.judo.meta.ui.ButtonGroup;
import hu.blackbelt.judo.meta.ui.CallOperationActionDefinition;
import hu.blackbelt.judo.meta.ui.CreateActionDefinition;
import hu.blackbelt.judo.meta.ui.DeleteActionDefinition;
import hu.blackbelt.judo.meta.ui.CheckboxSelection;
import hu.blackbelt.judo.meta.ui.Column;
import hu.blackbelt.judo.meta.ui.ExportActionDefinition;
import hu.blackbelt.judo.meta.ui.FilterActionDefinition;
import hu.blackbelt.judo.meta.ui.Flex;
import hu.blackbelt.judo.meta.ui.OpenFormActionDefinition;
import hu.blackbelt.judo.meta.ui.OpenOperationInputSelectorActionDefinition;
import hu.blackbelt.judo.meta.ui.OpenPageActionDefinition;
import hu.blackbelt.judo.meta.ui.ParameterlessCallOperationActionDefinition;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.meta.ui.PageContainerType;
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.meta.ui.RefreshActionDefinition;
import hu.blackbelt.judo.meta.ui.RowDeleteActionDefinition;
import hu.blackbelt.judo.meta.ui.Table;
import hu.blackbelt.judo.meta.ui.UiFactory;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.OperationType;
import hu.blackbelt.judo.meta.ui.data.RelationType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmAccessExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmActorTypeExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmClassExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmDataColumnExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmReferenceTypedElementExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmVisualElementExtensions;
import hu.blackbelt.judo.zeta.annotation.Greedy;
import hu.blackbelt.judo.zeta.annotation.Guard;
import hu.blackbelt.judo.zeta.annotation.TransformRule;
import hu.blackbelt.judo.zeta.annotation.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.ACCESS_TABLE;
import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.TRANSFER_OBJECT_TABLE_BACK_ACTION_DEFINITION;
import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.TRANSFER_OBJECT_TABLE_BULK_DELETE_ACTION_DEFINITION;
import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.TRANSFER_OBJECT_TABLE_CREATE_OPEN_ACTION_DEFINITION;
import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.TRANSFER_OBJECT_TABLE_EXPORT_ACTION_DEFINITION;
import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.TRANSFER_OBJECT_TABLE_ROW_DELETE_ACTION_DEFINITION;
import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.TRANSFER_OBJECT_TABLE_ROW_VIEW_ACTION_DEFINITION;
import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.TRANSFER_OBJECT_TABLE_TABLE_FILTER_ACTION_DEFINITION;
import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.TRANSFER_OBJECT_TABLE_TABLE_REFRESH_ACTION_DEFINITION;

/**
 * Transformation rules for ESM Access (table) to UI PageDefinition.
 *
 * <p>ETL Source: transformations/ui/modules/accesspoint/accessTable.etl</p>
 */
@TransformationContext(
    source = Access.class,
    target = PageDefinition.class
)
public class AccessTableTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(AccessTableTransformations.class);

    public AccessTableTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Access Table Page Definition ====================

    @TransformRule(
        name = ACCESS_TABLE,
        description = "Transform ESM Access (table) to UI PageDefinition"
    )
    @Greedy
    @Guard(method = "accessTableGuard")
    public TransformFunction<Access, PageDefinition> accessTablePageDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            PageDefinition target = ctx.createTarget(PageDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/AccessTablePageDefinition");
            target.setName(EsmAccessExtensions.fqName(source) + "::AccessTablePage");

            // Set container from target type's table - create inline with children
            TransferObjectType targetType = (TransferObjectType) source.getTarget();
            PageContainer container = null;
            if (targetType != null && targetType.getTable() != null) {
                container = createTablePageContainer(targetType, actorType, ctx);
                target.setContainer(container);

                // Set generateActionsHook if defined on the ESM table
                if (targetType.getTable().isGenerateActionsHook()) {
                    target.setGenerateActionsHook(true);
                }
            }

            // Set dataElement - the Access RelationType
            RelationType dataElement = ctx.equivalent(source, RelationType.class);
            target.setDataElement(dataElement);

            // Add to application pages and pageContainers
            Application application = ctx.equivalent(actorType, Application.class);
            if (application != null) {
                application.getPages().add(target);
                if (container != null) {
                    application.getPageContainers().add(container);
                }
            }

            // Set dashboard flag from annotations
            boolean isDashboard = source.getAppliedAnnotations().stream()
                .anyMatch(a -> "dashboard".equals(a.getName()));
            target.setDashboard(isDashboard);

            // Add actions to the table page
            String discriminator = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/AccessTablePageDefinition";
            EsmUtils esmUtils = ctx.getAttribute("esmUtils");
            addTablePageActions(target, source, targetType, actorType, discriminator, dataElement, esmUtils, ctx);

            LOG.debug("AccessTablePageDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean accessTableGuard(org.eclipse.emf.ecore.EObject eObject,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof Access)) {
            return false;
        }
        Access source = (Access) eObject;
        ActorType actorType = ctx.getAttribute("actorType");

        // Must be in the actor type and not a query
        if (source.eContainer() != actorType || source.isIsQuery()) {
            return false;
        }

        // Must be a collection (upper == -1)
        if (source.getUpper() != -1) {
            return false;
        }

        // Target must have table defined
        if (!(source.getTarget() instanceof TransferObjectType)) {
            return false;
        }
        TransferObjectType targetType = (TransferObjectType) source.getTarget();
        if (targetType.getTable() == null) {
            return false;
        }

        // Must be in exposed relations
        return EsmActorTypeExtensions.getExposedRelations(actorType).contains(source);
    }

    // ==================== Helper Methods ====================

    private String fqName(Access access) {
        StringBuilder fqName = new StringBuilder(access.getName());
        org.eclipse.emf.ecore.EObject container = access.eContainer();
        while (container instanceof hu.blackbelt.judo.meta.esm.namespace.Package) {
            fqName.insert(0, ((hu.blackbelt.judo.meta.esm.namespace.Package) container).getName() + "::");
            container = container.eContainer();
        }
        if (container instanceof ActorType) {
            fqName.insert(0, ((ActorType) container).getName() + "::");
        }
        return fqName.toString();
    }

    private PageContainer createTablePageContainer(TransferObjectType targetType, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        hu.blackbelt.judo.meta.esm.ui.TransferObjectTable esmTable = targetType.getTable();

        PageContainer container = ctx.createTarget(PageContainer.class);
        IdExtensions.setId(container, actorType.getName() + "/(esm/" + IdExtensions.getId(esmTable) + ")/TransferObjectTablePageContainer");
        container.setName(targetType.getName() + "::Table");
        container.setLabel(esmTable.getLabel());
        container.setType(PageContainerType.TABLE);

        // Copy annotations from ESM table to UI container
        for (hu.blackbelt.judo.meta.esm.namespace.Annotation esmAnnotation : esmTable.getAppliedAnnotations()) {
            hu.blackbelt.judo.meta.ui.data.Annotation uiAnnotation = getOrCreateAnnotation(esmAnnotation, actorType, ctx);
            container.getAnnotations().add(uiAnnotation);
        }

        // Create Flex visual element
        Flex flex = ctx.createTarget(Flex.class);
        IdExtensions.setId(flex, actorType.getName() + "/(esm/" + IdExtensions.getId(esmTable) + ")/TransferObjectTableVisualElement");
        flex.setName(esmTable.getName());
        flex.setCol(12.0);
        flex.setRow(12.0);
        container.getChildren().add(flex);

        // Create Table inside Flex
        Table table = ctx.createTarget(Table.class);
        IdExtensions.setId(table, actorType.getName() + "/(esm/" + IdExtensions.getId(esmTable) + ")/TransferObjectTableTable");
        table.setName(esmTable.getName());
        table.setCol(12.0);
        table.setRow(12.0);
        table.setIsInlineEditable(esmTable.isIsInlineEditable());

        // Copy annotations from ESM table to UI table
        for (hu.blackbelt.judo.meta.esm.namespace.Annotation esmAnnotation : esmTable.getAppliedAnnotations()) {
            hu.blackbelt.judo.meta.ui.data.Annotation uiAnnotation = getOrCreateAnnotation(esmAnnotation, actorType, ctx);
            table.getAnnotations().add(uiAnnotation);
        }

        // Set representation component
        table.setRepresentationComponent(EsmVisualElementExtensions.getTableRepresentation(esmTable));

        // Set rows per page
        if (esmTable.getRowsPerPage() != null) {
            table.setRowsPerPage(esmTable.getRowsPerPage());
        }
        if (esmTable.getSelectorRowsPerPage() != null) {
            table.setSelectorRowsPerPage(esmTable.getSelectorRowsPerPage());
        }

        // Set crudOperationsDisplayed if defined
        if (esmTable.getCrudOperationsDisplayed() != null) {
            table.setCrudOperationsDisplayed(esmTable.getCrudOperationsDisplayed());
        }

        // Set transferOperationsDisplayed if defined
        if (esmTable.getTransferOperationsDisplayed() != null) {
            table.setTransferOperationsDisplayed(esmTable.getTransferOperationsDisplayed());
        }

        // Set showTotalCount (countRows)
        table.setShowTotalCount(esmTable.isCountRows());

        // Set checkboxSelection
        if (esmTable.getCheckboxSelection() != null) {
            table.setCheckboxSelection(asUiCheckboxSelection(esmTable.getCheckboxSelection()));
        }

        // Set additionalMaskAttributes
        for (hu.blackbelt.judo.meta.esm.structure.DataFeature feature : esmTable.getAdditionalMaskFeatures()) {
            hu.blackbelt.judo.meta.ui.data.AttributeType attrType = ctx.equivalent(feature, hu.blackbelt.judo.meta.ui.data.AttributeType.class);
            if (attrType != null) {
                table.getAdditionalMaskAttributes().add(attrType);
            }
        }

        // Add columns from ESM table
        for (hu.blackbelt.judo.meta.esm.ui.Column esmColumn : esmTable.getColumns()) {
            if (esmColumn instanceof DataColumn) {
                DataColumn dataColumn = (DataColumn) esmColumn;
                if (EsmDataColumnExtensions.isQueryComponent(dataColumn)) {
                    continue;
                }
                Column uiColumn = createColumn(dataColumn, actorType, ctx);
                if (uiColumn != null) {
                    table.getColumns().add(uiColumn);
                }
            }
        }

        flex.getChildren().add(table);

        // Create table button group with standard buttons and table operation buttons
        ClassType classType = ctx.equivalent(targetType, ClassType.class);
        ButtonGroup tableButtonGroup = createTableButtonGroup(esmTable, actorType, classType, ctx);
        container.getActionButtonGroups().add(tableButtonGroup);
        // Also set on table itself - ETL: t.tableActionButtonGroup = s.equivalent("TransferObjectTableTableButtonGroup")
        table.setTableActionButtonGroup(tableButtonGroup);

        // Create row button group with row operation buttons
        ButtonGroup rowButtonGroup = createRowButtonGroup(esmTable, actorType, classType, ctx);
        table.setRowActionButtonGroup(rowButtonGroup);

        LOG.debug("TransferObjectTablePageContainer: {}", container.getName());
        return container;
    }

    private ButtonGroup createTableButtonGroup(hu.blackbelt.judo.meta.esm.ui.TransferObjectTable esmTable,
            ActorType actorType, ClassType classType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        ButtonGroup buttonGroup = UiFactory.eINSTANCE.createButtonGroup();
        String discriminatorId = actorType.getName() + "/(esm/" + IdExtensions.getId(esmTable) + ")/TransferObjectTable";
        IdExtensions.setId(buttonGroup, discriminatorId + "ButtonGroup");
        buttonGroup.setName(esmTable.getName() + "::TableActions");
        buttonGroup.setLabel("Actions");

        // Add table operation buttons (bulk and non-bulk)
        for (hu.blackbelt.judo.meta.esm.ui.TableOperation tableOperation : esmTable.getTableOperations()) {
            hu.blackbelt.judo.meta.esm.ui.OperationForm operationForm = tableOperation.getOperationForm();
            if (operationForm == null) continue;

            Button opButton = createTableOperationButton(operationForm, tableOperation.isIsBulk(),
                    actorType, classType, discriminatorId, ctx);
            if (opButton != null) {
                buttonGroup.getButtons().add(opButton);
            }
        }

        return buttonGroup;
    }

    private ButtonGroup createRowButtonGroup(hu.blackbelt.judo.meta.esm.ui.TransferObjectTable esmTable,
            ActorType actorType, ClassType classType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        ButtonGroup buttonGroup = UiFactory.eINSTANCE.createButtonGroup();
        String discriminatorId = actorType.getName() + "/(esm/" + IdExtensions.getId(esmTable) + ")/TransferObjectTable";
        IdExtensions.setId(buttonGroup, discriminatorId + "RowButtonGroup");
        buttonGroup.setName(esmTable.getName() + "::RowActions");
        buttonGroup.setLabel("Actions");

        // Add row operation buttons
        for (hu.blackbelt.judo.meta.esm.ui.TableOperation rowOperation : esmTable.getRowOperations()) {
            hu.blackbelt.judo.meta.esm.ui.OperationForm operationForm = rowOperation.getOperationForm();
            if (operationForm == null) continue;

            Button opButton = createRowOperationButton(operationForm, actorType, classType, discriminatorId, ctx);
            if (opButton != null) {
                buttonGroup.getButtons().add(opButton);
            }
        }

        return buttonGroup;
    }

    private Button createTableOperationButton(hu.blackbelt.judo.meta.esm.ui.OperationForm operationForm,
            boolean isBulk, ActorType actorType, ClassType classType, String discriminatorId,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String fqName = EsmVisualElementExtensions.fqName(operationForm);
        String suffix = isBulk ? "Bulk" : "TableCall";

        Button button = UiFactory.eINSTANCE.createButton();
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(operationForm) + ")/OperationFormTable" + suffix + "CallOperationButton");
        button.setName(operationForm.getName());
        if (operationForm.getLabel() != null) {
            button.setLabel(operationForm.getLabel());
        }
        button.setButtonStyle("text");

        // Set tooltip
        if (operationForm.getTooltipText() != null && !operationForm.getTooltipText().isEmpty()) {
            button.setTooltipText(operationForm.getTooltipText());
        }

        // Set data element (operation type)
        Operation op = getOperationMember(operationForm);
        if (op != null) {
            OperationType opType = mapOperationType(op, classType, actorType, ctx);
            button.setDataElement(opType);
        }

        // Create action definition
        if (isBulk) {
            BulkCallOperationActionDefinition actionDef = UiFactory.eINSTANCE.createBulkCallOperationActionDefinition();
            IdExtensions.setId(actionDef, discriminatorId + "/OperationFormTableBulkCallActionDefinition/" + operationForm.getName());
            actionDef.setName(fqName + "::Bulk");
            actionDef.setTargetType(classType);
            actionDef.setIsBulk(true);
            if (op != null) {
                OperationType opType = mapOperationType(op, classType, actorType, ctx);
                actionDef.setOperation(opType);
            }
            button.setActionDefinition(actionDef);
        } else {
            CallOperationActionDefinition actionDef = UiFactory.eINSTANCE.createCallOperationActionDefinition();
            IdExtensions.setId(actionDef, discriminatorId + "/OperationFormTableNonBulkCallActionDefinition/" + operationForm.getName());
            actionDef.setName(fqName + "::TableCall");
            actionDef.setTargetType(classType);
            if (op != null) {
                OperationType opType = mapOperationType(op, classType, actorType, ctx);
                actionDef.setOperation(opType);
            }
            button.setActionDefinition(actionDef);
        }

        LOG.debug("createTableOperationButton: {} (isBulk={})", button.getName(), isBulk);
        return button;
    }

    private Button createRowOperationButton(hu.blackbelt.judo.meta.esm.ui.OperationForm operationForm,
            ActorType actorType, ClassType classType, String discriminatorId,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // Must have a valid operation to create a button with actionDefinition
        Operation op = getOperationMember(operationForm);
        if (op == null) {
            LOG.debug("createRowOperationButton: skipping {} - no operation member", operationForm.getName());
            return null;
        }

        String fqName = EsmVisualElementExtensions.fqName(operationForm);

        Button button = UiFactory.eINSTANCE.createButton();
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(operationForm) + ")/OperationFormTableRowCallButton");
        button.setName(operationForm.getName());
        if (operationForm.getLabel() != null) {
            button.setLabel(operationForm.getLabel());
        }
        button.setButtonStyle("text");

        // Set tooltip
        if (operationForm.getTooltipText() != null && !operationForm.getTooltipText().isEmpty()) {
            button.setTooltipText(operationForm.getTooltipText());
        }

        // Set data element (operation type)
        OperationType opType = mapOperationType(op, classType, actorType, ctx);
        button.setDataElement(opType);

        // Create action definition based on operation signature
        if (op.getInput() != null) {
            OpenOperationInputSelectorActionDefinition actionDef = UiFactory.eINSTANCE.createOpenOperationInputSelectorActionDefinition();
            IdExtensions.setId(actionDef, discriminatorId + "/OperationFormTableRowCallActionDefinition/" + operationForm.getName());
            actionDef.setName(fqName + "::OperationFormTableRowCallButton::Open::Selector");
            actionDef.setTargetType(classType);
            button.setActionDefinition(actionDef);
        } else {
            ParameterlessCallOperationActionDefinition actionDef = UiFactory.eINSTANCE.createParameterlessCallOperationActionDefinition();
            IdExtensions.setId(actionDef, discriminatorId + "/OperationFormTableRowCallActionDefinition/" + operationForm.getName());
            actionDef.setName(fqName + "::RowCall");
            actionDef.setTargetType(classType);
            actionDef.setOperation(opType);
            button.setActionDefinition(actionDef);
        }

        LOG.debug("createRowOperationButton: {}", button.getName());
        return button;
    }

    private Column createColumn(DataColumn source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Column target = ctx.createTarget(Column.class);

        IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TableColumn");
        target.setName(source.getName());
        target.setCol(2.0);
        target.setRow(1.0);
        target.setFormat("%s");
        target.setLabel(EsmDataColumnExtensions.getUiLabel(source));

        if (source.getSort() != null) {
            target.setSort(EsmDataColumnExtensions.getUiSort(source));
        }

        if (source.getSortPrecedence() != null) {
            target.setSortPrecedence(source.getSortPrecedence());
        }

        if (source.getWidth() != null) {
            target.setWidth(source.getWidth());
        }

        // FormatValue defaults to true if not specified
        target.setFormatValue(source.isFormatValue());

        LOG.debug("TableColumn: {}", target.getName());
        return target;
    }

    private hu.blackbelt.judo.meta.ui.data.Annotation getOrCreateAnnotation(
            hu.blackbelt.judo.meta.esm.namespace.Annotation esmAnnotation, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // Try to find existing annotation via equivalence
        hu.blackbelt.judo.meta.ui.data.Annotation uiAnnotation = ctx.equivalent(esmAnnotation, hu.blackbelt.judo.meta.ui.data.Annotation.class);
        if (uiAnnotation != null) {
            return uiAnnotation;
        }

        // Create new annotation and register with application
        uiAnnotation = ctx.createTarget(hu.blackbelt.judo.meta.ui.data.Annotation.class);
        IdExtensions.setId(uiAnnotation, actorType.getName() + "/(esm/" + IdExtensions.getId(esmAnnotation) + ")/Annotation");
        uiAnnotation.setName(esmAnnotation.getName());

        // Add to application's available annotations (containment reference)
        Application application = ctx.equivalent(actorType, Application.class);
        if (application != null) {
            application.getAvailableAnnotations().add(uiAnnotation);
        }

        return uiAnnotation;
    }

    private CheckboxSelection asUiCheckboxSelection(hu.blackbelt.judo.meta.esm.ui.CheckboxSelection esmValue) {
        if (esmValue == null) {
            return CheckboxSelection.AUTO;
        }
        switch (esmValue) {
            case DISABLED:
                return CheckboxSelection.DISABLED;
            case ENABLED:
                return CheckboxSelection.ENABLED;
            case AUTO:
            default:
                return CheckboxSelection.AUTO;
        }
    }

    // ==================== Table Page Actions ====================

    /**
     * Add actions to the table page.
     * Mirrors the ETL logic for access table actions.
     */
    private void addTablePageActions(PageDefinition target, Access source, TransferObjectType targetType,
            ActorType actorType, String discriminator, RelationType dataElement, EsmUtils esmUtils,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {

        // Back action
        Action backAction = createBackAction(source, actorType, discriminator, dataElement, ctx);
        target.getActions().add(backAction);

        // View row action - always add if view is defined
        if (EsmClassExtensions.isViewDefined(targetType)) {
            Action viewAction = createOpenPageAction(source, actorType, discriminator, dataElement, ctx);
            target.getActions().add(viewAction);
        }

        // Filter action
        Action filterAction = createFilterAction(source, actorType, discriminator, dataElement, ctx);
        target.getActions().add(filterAction);

        // Refresh action
        Action refreshAction = createRefreshAction(source, actorType, discriminator, dataElement, ctx);
        target.getActions().add(refreshAction);

        // OpenForm action (create new)
        if (EsmReferenceTypedElementExtensions.isCreateSupported(source, esmUtils)
                && EsmClassExtensions.isFormDefined(targetType)) {
            Action openFormAction = createOpenFormAction(source, actorType, discriminator, dataElement, ctx);
            target.getActions().add(openFormAction);
        }

        // Delete row action
        if (EsmAccessExtensions.isDeleteSupported(source)) {
            Action rowDeleteAction = createRowDeleteAction(source, actorType, discriminator, dataElement, ctx);
            target.getActions().add(rowDeleteAction);

            Action bulkDeleteAction = createBulkDeleteAction(source, actorType, discriminator, dataElement, ctx);
            target.getActions().add(bulkDeleteAction);
        }

        // Export action
        if (EsmReferenceTypedElementExtensions.isExportSupported(source, esmUtils)) {
            Action exportAction = createExportAction(source, actorType, discriminator, dataElement, ctx);
            target.getActions().add(exportAction);
        }

        // Row operations (row call actions)
        if (targetType.getTable() != null) {
            String tableDiscriminatorId = actorType.getName() + "/(esm/" + IdExtensions.getId(targetType.getTable()) + ")/TransferObjectTable";
            ClassType targetClassType = ctx.equivalent(targetType, ClassType.class);

            hu.blackbelt.judo.meta.esm.ui.TransferObjectTable table = targetType.getTable();
            for (hu.blackbelt.judo.meta.esm.ui.TableOperation rowOperation : table.getRowOperations()) {
                hu.blackbelt.judo.meta.esm.ui.OperationForm operationForm = rowOperation.getOperationForm();
                if (operationForm == null) continue;

                Action rowCallAction = createRowCallOperationAction(rowOperation, operationForm, table,
                        actorType, discriminator, tableDiscriminatorId, targetClassType, dataElement, ctx);
                if (rowCallAction != null && !target.getActions().contains(rowCallAction)) {
                    target.getActions().add(rowCallAction);
                }
            }

            // Table operations (bulk and non-bulk call actions)
            for (hu.blackbelt.judo.meta.esm.ui.TableOperation tableOperation : targetType.getTable().getTableOperations()) {
                hu.blackbelt.judo.meta.esm.ui.OperationForm operationForm = tableOperation.getOperationForm();
                if (operationForm == null) continue;

                if (tableOperation.isIsBulk()) {
                    // Bulk call operation action
                    Action bulkCallAction = ctx.equivalentDiscriminated(operationForm, Action.class,
                            "OperationFormTableBulkCallAction", discriminator);
                    if (bulkCallAction == null) {
                        bulkCallAction = createBulkCallOperationAction(tableOperation, operationForm,
                                actorType, discriminator, tableDiscriminatorId, targetClassType, dataElement, ctx);
                    }
                    if (bulkCallAction != null && !target.getActions().contains(bulkCallAction)) {
                        target.getActions().add(bulkCallAction);
                    }
                } else {
                    // Table call operation action (non-bulk)
                    Action tableCallAction = ctx.equivalentDiscriminated(operationForm, Action.class,
                            "OperationFormTableTableCallAction", discriminator);
                    if (tableCallAction == null) {
                        tableCallAction = createTableCallOperationAction(tableOperation, operationForm,
                                actorType, discriminator, tableDiscriminatorId, targetClassType, dataElement, ctx);
                    }
                    if (tableCallAction != null && !target.getActions().contains(tableCallAction)) {
                        target.getActions().add(tableCallAction);
                    }
                }
            }
        }
    }

    private Action createBackAction(Access source, ActorType actorType, String discriminator,
            RelationType dataElement, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/AccessTableBackAction");
        action.setName(EsmAccessExtensions.fqName(source) + "::Back");
        action.setOwnerDataElement(dataElement);

        // Use equivalentDiscriminated to get BackActionDefinition from target's Table
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        if (tot.getTable() != null) {
            BackActionDefinition actionDef = ctx.equivalentDiscriminated(tot.getTable(),
                BackActionDefinition.class, TRANSFER_OBJECT_TABLE_BACK_ACTION_DEFINITION, null);
            if (actionDef != null) {
                action.setActionDefinition(actionDef);
            }
        }

        return action;
    }

    private Action createOpenFormAction(Access source, ActorType actorType, String discriminator,
            RelationType dataElement, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        IdExtensions.setId(action, discriminator + "/AccessTableOpenFormAction");
        action.setName(EsmAccessExtensions.fqName(source) + "::Create::Open");
        action.setOwnerDataElement(dataElement);

        // Use equivalentDiscriminated to get CreateActionDefinition from target's Table
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        if (tot.getTable() != null) {
            CreateActionDefinition actionDef = ctx.equivalentDiscriminated(tot.getTable(),
                CreateActionDefinition.class, TRANSFER_OBJECT_TABLE_CREATE_OPEN_ACTION_DEFINITION, null);
            if (actionDef != null) {
                action.setActionDefinition(actionDef);
            }
        }

        return action;
    }

    private Action createRefreshAction(Access source, ActorType actorType, String discriminator,
            RelationType dataElement, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        IdExtensions.setId(action, discriminator + "/AccessTableRefreshAction");
        action.setName(EsmAccessExtensions.fqName(source) + "::Table::Refresh");
        action.setOwnerDataElement(dataElement);

        // Use equivalentDiscriminated to get RefreshActionDefinition from target's Table
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        if (tot.getTable() != null) {
            RefreshActionDefinition actionDef = ctx.equivalentDiscriminated(tot.getTable(),
                RefreshActionDefinition.class, TRANSFER_OBJECT_TABLE_TABLE_REFRESH_ACTION_DEFINITION, null);
            if (actionDef != null) {
                action.setActionDefinition(actionDef);
            }
        }

        return action;
    }

    private Action createFilterAction(Access source, ActorType actorType, String discriminator,
            RelationType dataElement, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        IdExtensions.setId(action, discriminator + "/AccessTableFilterAction");
        action.setName(EsmAccessExtensions.fqName(source) + "::Table::Filter");
        action.setOwnerDataElement(dataElement);

        // Use equivalentDiscriminated to get FilterActionDefinition from target's Table
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        if (tot.getTable() != null) {
            FilterActionDefinition actionDef = ctx.equivalentDiscriminated(tot.getTable(),
                FilterActionDefinition.class, TRANSFER_OBJECT_TABLE_TABLE_FILTER_ACTION_DEFINITION, null);
            if (actionDef != null) {
                action.setActionDefinition(actionDef);
            }
        }

        return action;
    }

    private Action createExportAction(Access source, ActorType actorType, String discriminator,
            RelationType dataElement, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        IdExtensions.setId(action, discriminator + "/AccessTableExportAction");
        action.setName(EsmAccessExtensions.fqName(source) + "::Export");
        action.setOwnerDataElement(dataElement);

        // Use equivalentDiscriminated to get ExportActionDefinition from target's Table
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        if (tot.getTable() != null) {
            ExportActionDefinition actionDef = ctx.equivalentDiscriminated(tot.getTable(),
                ExportActionDefinition.class, TRANSFER_OBJECT_TABLE_EXPORT_ACTION_DEFINITION, null);
            if (actionDef != null) {
                action.setActionDefinition(actionDef);
            }
        }

        return action;
    }

    private Action createOpenPageAction(Access source, ActorType actorType, String discriminator,
            RelationType dataElement, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        IdExtensions.setId(action, discriminator + "/AccessTableOpenPageAction");
        action.setName(EsmAccessExtensions.fqName(source) + "::View");
        action.setOwnerDataElement(dataElement);

        // Use equivalentDiscriminated to get OpenPageActionDefinition from target's Table
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        if (tot.getTable() != null) {
            OpenPageActionDefinition actionDef = ctx.equivalentDiscriminated(tot.getTable(),
                OpenPageActionDefinition.class, TRANSFER_OBJECT_TABLE_ROW_VIEW_ACTION_DEFINITION, null);
            if (actionDef != null) {
                action.setActionDefinition(actionDef);
            }
        }

        return action;
    }

    private Action createRowDeleteAction(Access source, ActorType actorType, String discriminator,
            RelationType dataElement, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        IdExtensions.setId(action, discriminator + "/AccessTableRowDeleteAction");
        action.setName(EsmAccessExtensions.fqName(source) + "::RowDelete");
        action.setOwnerDataElement(dataElement);

        // Use equivalentDiscriminated to get RowDeleteActionDefinition from target's Table
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        if (tot.getTable() != null) {
            RowDeleteActionDefinition actionDef = ctx.equivalentDiscriminated(tot.getTable(),
                RowDeleteActionDefinition.class, TRANSFER_OBJECT_TABLE_ROW_DELETE_ACTION_DEFINITION, null);
            if (actionDef != null) {
                action.setActionDefinition(actionDef);
            }
        }

        return action;
    }

    private Action createBulkDeleteAction(Access source, ActorType actorType, String discriminator,
            RelationType dataElement, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        IdExtensions.setId(action, discriminator + "/AccessTableBulkDeleteAction");
        action.setName(EsmAccessExtensions.fqName(source) + "::BulkDelete");
        action.setOwnerDataElement(dataElement);

        // Use equivalentDiscriminated to get BulkDeleteActionDefinition from target's Table
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        if (tot.getTable() != null) {
            BulkDeleteActionDefinition actionDef = ctx.equivalentDiscriminated(tot.getTable(),
                BulkDeleteActionDefinition.class, TRANSFER_OBJECT_TABLE_BULK_DELETE_ACTION_DEFINITION, null);
            if (actionDef != null) {
                action.setActionDefinition(actionDef);
            }
        }

        return action;
    }

    private Action createBulkCallOperationAction(hu.blackbelt.judo.meta.esm.ui.TableOperation tableOperation,
            hu.blackbelt.judo.meta.esm.ui.OperationForm operationForm, ActorType actorType, String discriminator,
            String tableDiscriminatorId, ClassType targetClassType, RelationType ownerDataElement,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        String operationFormName = operationForm.getName();
        IdExtensions.setId(action, discriminator + "/BulkCallAction/" + operationFormName);
        action.setName(operationFormName + "::BulkCall");
        action.setOwnerDataElement(ownerDataElement);

        // Create action definition - BulkCallOperationActionDefinition indicates this is a bulk call
        hu.blackbelt.judo.meta.ui.BulkCallOperationActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.BulkCallOperationActionDefinition.class);
        IdExtensions.setId(actionDef, tableDiscriminatorId + "/BulkCallActionDefinition/" + operationFormName);
        actionDef.setName(operationFormName + "::BulkCallDef");
        actionDef.setTargetType(targetClassType);
        actionDef.setIsBulk(true);

        // Set the operation reference (required)
        Operation op = getOperationMember(operationForm);
        if (op != null) {
            OperationType opType = mapOperationType(op, targetClassType, actorType, ctx);
            actionDef.setOperation(opType);
        }

        action.setActionDefinition(actionDef);

        LOG.debug("Created BulkCallOperationAction for: {}", operationFormName);
        return action;
    }

    private Action createTableCallOperationAction(hu.blackbelt.judo.meta.esm.ui.TableOperation tableOperation,
            hu.blackbelt.judo.meta.esm.ui.OperationForm operationForm, ActorType actorType, String discriminator,
            String tableDiscriminatorId, ClassType targetClassType, RelationType ownerDataElement,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        String operationFormName = operationForm.getName();
        IdExtensions.setId(action, discriminator + "/TableCallAction/" + operationFormName);
        action.setName(operationFormName + "::TableCall");
        action.setOwnerDataElement(ownerDataElement);

        // Create action definition - CallOperationActionDefinition for table (non-bulk) call
        hu.blackbelt.judo.meta.ui.CallOperationActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.CallOperationActionDefinition.class);
        IdExtensions.setId(actionDef, tableDiscriminatorId + "/TableCallActionDefinition/" + operationFormName);
        actionDef.setName(operationFormName + "::TableCallDef");
        actionDef.setTargetType(targetClassType);

        // Set the operation reference (required)
        Operation op = getOperationMember(operationForm);
        if (op != null) {
            OperationType opType = mapOperationType(op, targetClassType, actorType, ctx);
            actionDef.setOperation(opType);
        }

        action.setActionDefinition(actionDef);

        LOG.debug("Created TableCallOperationAction for: {}", operationFormName);
        return action;
    }

    private Action createRowCallOperationAction(hu.blackbelt.judo.meta.esm.ui.TableOperation rowOperation,
            hu.blackbelt.judo.meta.esm.ui.OperationForm operationForm, hu.blackbelt.judo.meta.esm.ui.TransferObjectTable table,
            ActorType actorType, String discriminator,
            String tableDiscriminatorId, ClassType targetClassType, RelationType ownerDataElement,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        String operationFormName = operationForm.getName();
        IdExtensions.setId(action, discriminator + "/RowCallAction/" + operationFormName);
        // Use table's fqName as prefix for action name to match ETL format
        action.setName(EsmVisualElementExtensions.fqName(table) + "::" + operationFormName + "::OperationFormTableRowCallAction");
        action.setOwnerDataElement(ownerDataElement);

        // Get operation info
        Operation op = getOperationMember(operationForm);

        // Determine action definition based on whether operation has input
        if (op != null && op.getInput() != null) {
            // Check if input is mapped (selector input)
            if (hasSelectorInput(op)) {
                // OpenOperationInputSelectorActionDefinition
                OpenOperationInputSelectorActionDefinition actionDef = ctx.createTarget(OpenOperationInputSelectorActionDefinition.class);
                IdExtensions.setId(actionDef, tableDiscriminatorId + "/RowCallSelectorActionDefinition/" + operationFormName);
                actionDef.setName(operationFormName + "::RowCallSelectorDef");
                actionDef.setTargetType(targetClassType);
                action.setActionDefinition(actionDef);
            } else {
                // OpenOperationInputFormActionDefinition for unmapped input
                hu.blackbelt.judo.meta.ui.OpenOperationInputFormActionDefinition actionDef =
                    ctx.createTarget(hu.blackbelt.judo.meta.ui.OpenOperationInputFormActionDefinition.class);
                IdExtensions.setId(actionDef, tableDiscriminatorId + "/RowCallFormActionDefinition/" + operationFormName);
                actionDef.setName(operationFormName + "::RowCallFormDef");
                actionDef.setTargetType(targetClassType);
                action.setActionDefinition(actionDef);
            }
        } else {
            // ParameterlessCallOperationActionDefinition
            ParameterlessCallOperationActionDefinition actionDef = ctx.createTarget(ParameterlessCallOperationActionDefinition.class);
            IdExtensions.setId(actionDef, tableDiscriminatorId + "/RowCallActionDefinition/" + operationFormName);
            actionDef.setName(operationFormName + "::RowCallDef");
            actionDef.setTargetType(targetClassType);
            if (op != null) {
                OperationType opType = mapOperationType(op, targetClassType, actorType, ctx);
                actionDef.setOperation(opType);
            }
            action.setActionDefinition(actionDef);
        }

        // Set target data element
        if (op != null) {
            OperationType opType = mapOperationType(op, targetClassType, actorType, ctx);
            action.setTargetDataElement(opType);
        }

        LOG.debug("Created RowCallOperationAction for: {}", operationFormName);
        return action;
    }

    /**
     * Check if operation has selector input (mapped input type).
     */
    private boolean hasSelectorInput(Operation op) {
        if (op.getInput() == null) {
            return false;
        }
        hu.blackbelt.judo.meta.esm.structure.Class inputTarget = op.getInput().getTarget();
        if (inputTarget instanceof TransferObjectType) {
            TransferObjectType tot = (TransferObjectType) inputTarget;
            return tot.getMapping() != null;
        }
        return false;
    }

    // ==================== Operation Mapping Helpers ====================

    /**
     * Get the operation member from operation reference.
     */
    private Operation getOperationMember(hu.blackbelt.judo.meta.esm.ui.OperationForm source) {
        if (source.getOperationReference() != null) {
            return source.getOperationReference().getMember();
        }
        return null;
    }

    /**
     * Map ESM Operation to UI OperationType.
     * Similar to mapOperationType operation from operation.eol.
     */
    private OperationType mapOperationType(Operation op, ClassType ownerClass, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (op == null) {
            return null;
        }

        // Try to get existing OperationType via equivalence
        try {
            OperationType opType = ctx.equivalent(op, OperationType.class);
            if (opType != null) {
                return opType;
            }
        } catch (Exception e) {
            LOG.debug("Could not find OperationType equivalent for: {}", op.getName());
        }

        // Create new OperationType inline if needed
        OperationType opType = ctx.create(OperationType.class);
        IdExtensions.setId(opType, actorType.getName() + "/(esm/" + IdExtensions.getId(op) + ")/OperationType");
        opType.setName(op.getName());

        // Add to owner class operations if owner class is provided
        if (ownerClass != null && !ownerClass.getOperations().contains(opType)) {
            ownerClass.getOperations().add(opType);
        }

        return opType;
    }
}
