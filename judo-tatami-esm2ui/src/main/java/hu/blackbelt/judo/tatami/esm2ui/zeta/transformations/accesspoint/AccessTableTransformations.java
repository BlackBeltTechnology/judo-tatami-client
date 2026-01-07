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
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.ui.Action;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.BackActionDefinition;
import hu.blackbelt.judo.meta.ui.BulkDeleteActionDefinition;
import hu.blackbelt.judo.meta.ui.CreateActionDefinition;
import hu.blackbelt.judo.meta.ui.ExportActionDefinition;
import hu.blackbelt.judo.meta.ui.FilterActionDefinition;
import hu.blackbelt.judo.meta.ui.InlineCreateRowActionDefinition;
import hu.blackbelt.judo.meta.ui.OpenPageActionDefinition;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.meta.ui.RefreshActionDefinition;
import hu.blackbelt.judo.meta.ui.RowDeleteActionDefinition;
import hu.blackbelt.judo.meta.ui.data.RelationType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmOperationFormExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmAccessExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmActorTypeExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmClassExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmReferenceTypedElementExtensions;
import hu.blackbelt.judo.zeta.annotation.Greedy;
import hu.blackbelt.judo.zeta.annotation.Guard;
import hu.blackbelt.judo.zeta.annotation.Lazy;
import hu.blackbelt.judo.zeta.annotation.TransformRule;
import hu.blackbelt.judo.zeta.annotation.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.*;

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

    // ==================== Main Rule ====================

    @TransformRule(
        name = ACCESS_TABLE_PAGE_DEFINITION,
        description = "Transform ESM Access (table) to UI PageDefinition"
    )
    @Greedy
    @Guard(method = "accessTableGuard")
    public TransformFunction<Access, PageDefinition> accessTablePageDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            EsmUtils esmUtils = ctx.getAttribute("esmUtils");

            PageDefinition target = ctx.createTarget(PageDefinition.class);

            target.setName(EsmAccessExtensions.fqName(source) + "::AccessTablePage");

            // ETL: t.container = s.target.table.equivalent("TransferObjectTablePageContainer")
            TransferObjectType targetType = (TransferObjectType) source.getTarget();
            if (targetType != null && targetType.getTable() != null) {
                PageContainer container = ctx.equivalent(targetType.getTable(), TRANSFER_OBJECT_TABLE_PAGE_CONTAINER);
                target.setContainer(container);

                // Set generateActionsHook if defined on the ESM table
                if (targetType.getTable().isGenerateActionsHook()) {
                    target.setGenerateActionsHook(true);
                }
            }

            // ETL: t.dataElement = s.equivalent("Access")
            RelationType dataElement = ctx.equivalent(source, ACCESS);
            target.setDataElement(dataElement);

            // Add to application pages
            Application application = ctx.equivalent(actorType, APPLICATION);
            if (application != null) {
                application.getPages().add(target);
            }

            // ETL: t.dashboard = s.appliedAnnotations.exists(annotation | annotation.name == "dashboard")
            boolean isDashboard = source.getAppliedAnnotations().stream()
                .anyMatch(a -> "dashboard".equals(a.getName()));
            target.setDashboard(isDashboard);

            // Add actions using @Lazy rules via ctx.equivalent()
            // ETL: t.actions.add(s.equivalent("AccessTableBackAction"))
            Action backAction = ctx.equivalent(source, ACCESS_TABLE_BACK_ACTION);
            if (backAction != null) {
                target.getActions().add(backAction);
            }

            // ETL: t.actions.add(s.equivalent("AccessTableRowViewAction"))
            if (EsmClassExtensions.isViewDefined(targetType)) {
                Action viewAction = ctx.equivalent(source, ACCESS_TABLE_ROW_VIEW_ACTION);
                if (viewAction != null) {
                    target.getActions().add(viewAction);
                }
            }

            // ETL: t.actions.add(s.equivalent("AccessTableTableFilterAction"))
            Action filterAction = ctx.equivalent(source, ACCESS_TABLE_TABLE_FILTER_ACTION);
            if (filterAction != null) {
                target.getActions().add(filterAction);
            }

            // ETL: t.actions.add(s.equivalent("AccessTableTableRefreshAction"))
            Action refreshAction = ctx.equivalent(source, ACCESS_TABLE_TABLE_REFRESH_ACTION);
            if (refreshAction != null) {
                target.getActions().add(refreshAction);
            }

            // ETL: if (s.isCreateAllowed() and s.target.isFormDefined()) ...
            if (EsmReferenceTypedElementExtensions.isCreateSupported(source, esmUtils)
                    && EsmClassExtensions.isFormDefined(targetType)) {
                if (targetType.getTable() != null && targetType.getTable().isIsInlineEditable()) {
                    // ETL: t.actions.add(s.equivalent("AccessTableInlineCreateRowAction"))
                    Action inlineCreateAction = ctx.equivalent(source, ACCESS_TABLE_INLINE_CREATE_ROW_ACTION);
                    if (inlineCreateAction != null) {
                        target.getActions().add(inlineCreateAction);
                    }
                } else {
                    // ETL: t.actions.add(s.equivalent("AccessTableCreateAction"))
                    Action createAction = ctx.equivalent(source, ACCESS_TABLE_CREATE_ACTION);
                    if (createAction != null) {
                        target.getActions().add(createAction);
                    }
                }
            }

            // ETL: if (s.isDeleteAllowed()) ...
            if (EsmAccessExtensions.isDeleteSupported(source)) {
                // ETL: t.actions.add(s.equivalent("AccessTableRowDeleteAction"))
                Action rowDeleteAction = ctx.equivalent(source, ACCESS_TABLE_ROW_DELETE_ACTION);
                if (rowDeleteAction != null) {
                    target.getActions().add(rowDeleteAction);
                }

                // ETL: t.actions.add(s.equivalent("AccessTableBulkDeleteAction"))
                Action bulkDeleteAction = ctx.equivalent(source, ACCESS_TABLE_BULK_DELETE_ACTION);
                if (bulkDeleteAction != null) {
                    target.getActions().add(bulkDeleteAction);
                }
            }

            // ETL: if (s.isExportSupported()) t.actions.add(s.equivalent("AccessTableExportAction"))
            if (EsmReferenceTypedElementExtensions.isExportSupported(source, esmUtils)) {
                Action exportAction = ctx.equivalent(source, ACCESS_TABLE_EXPORT_ACTION);
                if (exportAction != null) {
                    target.getActions().add(exportAction);
                }
            }

            // Row operations from table
            String id = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/AccessTablePageDefinition";
            if (targetType != null && targetType.getTable() != null) {
                String tableDiscriminatorId = actorType.getName() + "/(esm/" + IdExtensions.getId(targetType.getTable()) + ")/TransferObjectTable";

                // ETL: for (tableOperation in s.target.table.rowOperations) ...
                for (hu.blackbelt.judo.meta.esm.ui.TableOperation rowOperation : targetType.getTable().getRowOperations()) {
                    hu.blackbelt.judo.meta.esm.ui.OperationForm operationForm = rowOperation.getOperationForm();
                    if (operationForm == null) continue;

                    // ETL: var operationCallAction = operationForm.equivalentDiscriminated("OperationFormTableRowCallAction", id)
                    Action operationCallAction = ctx.equivalentDiscriminated(operationForm, Action.class,
                            "OperationFormTableRowCallAction", id);
                    if (operationCallAction != null) {
                        // ETL: operationCallAction.actionDefinition = operationForm.getActionDefinitionForTableRow(discriminatorId)
                        hu.blackbelt.judo.meta.ui.ActionDefinition actionDef = getActionDefinitionForTableRow(operationForm, tableDiscriminatorId, ctx);
                        operationCallAction.setActionDefinition(actionDef);
                        // ETL: operationCallAction.ownerDataElement = s.equivalent("Access")
                        operationCallAction.setOwnerDataElement(dataElement);
                        target.getActions().add(operationCallAction);
                    }
                }

                // ETL: for (tableOperation in s.target.table.tableOperations) ...
                for (hu.blackbelt.judo.meta.esm.ui.TableOperation tableOperation : targetType.getTable().getTableOperations()) {
                    hu.blackbelt.judo.meta.esm.ui.OperationForm operationForm = tableOperation.getOperationForm();
                    if (operationForm == null) continue;

                    if (tableOperation.isIsBulk()) {
                        // ETL: var operationCallAction = operationForm.equivalentDiscriminated("OperationFormTableBulkCallAction", id)
                        Action operationCallAction = ctx.equivalentDiscriminated(operationForm, Action.class,
                                "OperationFormTableBulkCallAction", id);
                        if (operationCallAction != null) {
                            // Note: Bulk actions have a different ActionDefinition pattern - not implementing here
                            operationCallAction.setOwnerDataElement(dataElement);
                            target.getActions().add(operationCallAction);
                        }
                    } else {
                        // ETL: var operationCallAction = operationForm.equivalentDiscriminated("OperationFormTableTableCallAction", id)
                        Action operationCallAction = ctx.equivalentDiscriminated(operationForm, Action.class,
                                "OperationFormTableTableCallAction", id);
                        if (operationCallAction != null) {
                            // ETL: operationCallAction.actionDefinition = operationForm.getActionDefinitionForTableNonBulk(discriminatorId)
                            hu.blackbelt.judo.meta.ui.ActionDefinition actionDef = getActionDefinitionForTableNonBulk(operationForm, tableDiscriminatorId, ctx);
                            operationCallAction.setActionDefinition(actionDef);
                            operationCallAction.setOwnerDataElement(dataElement);
                            target.getActions().add(operationCallAction);
                        }
                    }
                }
            }

            LOG.debug("AccessTablePageDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== @Lazy Action Rules ====================

    @TransformRule(
        name = ACCESS_TABLE_BACK_ACTION,
        description = "Create Back action for AccessTable"
    )
    @Lazy
    @Greedy
    public TransformFunction<Access, Action> accessTableBackAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class);
            action.setName(EsmAccessExtensions.fqName(source) + "::Back");

            // ETL: t.ownerDataElement = s.equivalent("Access")
            RelationType ownerDataElement = ctx.equivalent(source, ACCESS);
            action.setOwnerDataElement(ownerDataElement);

            // ETL: t.actionDefinition = s.target.table.equivalent("TransferObjectTableBackActionDefinition")
            TransferObjectType targetType = (TransferObjectType) source.getTarget();
            if (targetType != null && targetType.getTable() != null) {
                BackActionDefinition actionDef = ctx.equivalent(targetType.getTable(), TRANSFER_OBJECT_TABLE_BACK_ACTION_DEFINITION);
                action.setActionDefinition(actionDef);
            }

            LOG.debug("AccessTableBackAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = ACCESS_TABLE_TABLE_FILTER_ACTION,
        description = "Create Filter action for AccessTable"
    )
    @Lazy
    @Greedy
    public TransformFunction<Access, Action> accessTableTableFilterAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class);
            action.setName(EsmAccessExtensions.fqName(source) + "::Table::Filter");

            // ETL: t.ownerDataElement = s.equivalent("Access")
            RelationType ownerDataElement = ctx.equivalent(source, ACCESS);
            action.setOwnerDataElement(ownerDataElement);

            // ETL: t.actionDefinition = s.target.table.equivalent("TransferObjectTableTableFilterActionDefinition")
            TransferObjectType targetType = (TransferObjectType) source.getTarget();
            if (targetType != null && targetType.getTable() != null) {
                FilterActionDefinition actionDef = ctx.equivalent(targetType.getTable(), TRANSFER_OBJECT_TABLE_TABLE_FILTER_ACTION_DEFINITION);
                action.setActionDefinition(actionDef);
            }

            LOG.debug("AccessTableTableFilterAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = ACCESS_TABLE_TABLE_REFRESH_ACTION,
        description = "Create Refresh action for AccessTable"
    )
    @Lazy
    @Greedy
    public TransformFunction<Access, Action> accessTableTableRefreshAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class);
            action.setName(EsmAccessExtensions.fqName(source) + "::Table::Refresh");

            // ETL: t.ownerDataElement = s.equivalent("Access")
            RelationType ownerDataElement = ctx.equivalent(source, ACCESS);
            action.setOwnerDataElement(ownerDataElement);

            // ETL: t.actionDefinition = s.target.table.equivalent("TransferObjectTableTableRefreshActionDefinition")
            TransferObjectType targetType = (TransferObjectType) source.getTarget();
            if (targetType != null && targetType.getTable() != null) {
                RefreshActionDefinition actionDef = ctx.equivalent(targetType.getTable(), TRANSFER_OBJECT_TABLE_TABLE_REFRESH_ACTION_DEFINITION);
                action.setActionDefinition(actionDef);
            }

            LOG.debug("AccessTableTableRefreshAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = ACCESS_TABLE_CREATE_ACTION,
        description = "Create Create action for AccessTable"
    )
    @Lazy
    @Greedy
    public TransformFunction<Access, Action> accessTableCreateAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class);
            action.setName(EsmAccessExtensions.fqName(source) + "::Create::Open");

            // ETL: t.ownerDataElement = s.equivalent("Access")
            RelationType ownerDataElement = ctx.equivalent(source, ACCESS);
            action.setOwnerDataElement(ownerDataElement);

            // ETL: t.actionDefinition = s.target.table.equivalent("TransferObjectTableCreateOpenActionDefinition")
            TransferObjectType targetType = (TransferObjectType) source.getTarget();
            if (targetType != null && targetType.getTable() != null) {
                CreateActionDefinition actionDef = ctx.equivalent(targetType.getTable(), TRANSFER_OBJECT_TABLE_CREATE_OPEN_ACTION_DEFINITION);
                action.setActionDefinition(actionDef);
            }

            // ETL: t.targetPageDefinition = s.equivalent("AccessFormPageDefinition")
            PageDefinition formPage = ctx.equivalent(source, ACCESS_FORM_PAGE_DEFINITION);
            action.setTargetPageDefinition(formPage);

            LOG.debug("AccessTableCreateAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = ACCESS_TABLE_INLINE_CREATE_ROW_ACTION,
        description = "Create InlineCreateRow action for AccessTable"
    )
    @Lazy
    @Greedy
    public TransformFunction<Access, Action> accessTableInlineCreateRowAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class);
            action.setName(EsmAccessExtensions.fqName(source) + "::Inline::Create::Row");

            // ETL: t.ownerDataElement = s.equivalent("Access")
            RelationType ownerDataElement = ctx.equivalent(source, ACCESS);
            action.setOwnerDataElement(ownerDataElement);

            // ETL: t.actionDefinition = s.target.table.equivalent("TransferObjectTableInlineCreateRowActionDefinition")
            TransferObjectType targetType = (TransferObjectType) source.getTarget();
            if (targetType != null && targetType.getTable() != null) {
                InlineCreateRowActionDefinition actionDef = ctx.equivalent(targetType.getTable(), TRANSFER_OBJECT_TABLE_INLINE_CREATE_ROW_ACTION_DEFINITION);
                action.setActionDefinition(actionDef);
            }

            // ETL: t.targetPageDefinition = s.equivalent("AccessFormPageDefinition")
            PageDefinition formPage = ctx.equivalent(source, ACCESS_FORM_PAGE_DEFINITION);
            action.setTargetPageDefinition(formPage);

            LOG.debug("AccessTableInlineCreateRowAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = ACCESS_TABLE_ROW_VIEW_ACTION,
        description = "Create RowView action for AccessTable"
    )
    @Lazy
    @Greedy
    public TransformFunction<Access, Action> accessTableRowViewAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class);
            action.setName(EsmAccessExtensions.fqName(source) + "::View");

            // ETL: t.ownerDataElement = s.equivalent("Access")
            RelationType ownerDataElement = ctx.equivalent(source, ACCESS);
            action.setOwnerDataElement(ownerDataElement);

            // ETL: t.actionDefinition = s.target.table.equivalent("TransferObjectTableRowViewActionDefinition")
            TransferObjectType targetType = (TransferObjectType) source.getTarget();
            if (targetType != null && targetType.getTable() != null) {
                OpenPageActionDefinition actionDef = ctx.equivalent(targetType.getTable(), TRANSFER_OBJECT_TABLE_ROW_VIEW_ACTION_DEFINITION);
                action.setActionDefinition(actionDef);
            }

            // ETL: t.targetPageDefinition = s.equivalent("AccessViewPageDefinition")
            PageDefinition viewPage = ctx.equivalent(source, ACCESS_VIEW_PAGE_DEFINITION);
            action.setTargetPageDefinition(viewPage);

            LOG.debug("AccessTableRowViewAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = ACCESS_TABLE_ROW_DELETE_ACTION,
        description = "Create RowDelete action for AccessTable"
    )
    @Lazy
    @Greedy
    public TransformFunction<Access, Action> accessTableRowDeleteAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class);
            action.setName(EsmAccessExtensions.fqName(source) + "::RowDelete");

            // ETL: t.ownerDataElement = s.equivalent("Access")
            RelationType ownerDataElement = ctx.equivalent(source, ACCESS);
            action.setOwnerDataElement(ownerDataElement);

            // ETL: t.actionDefinition = s.target.table.equivalent("TransferObjectTableRowDeleteActionDefinition")
            TransferObjectType targetType = (TransferObjectType) source.getTarget();
            if (targetType != null && targetType.getTable() != null) {
                RowDeleteActionDefinition actionDef = ctx.equivalent(targetType.getTable(), TRANSFER_OBJECT_TABLE_ROW_DELETE_ACTION_DEFINITION);
                action.setActionDefinition(actionDef);
            }

            LOG.debug("AccessTableRowDeleteAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = ACCESS_TABLE_BULK_DELETE_ACTION,
        description = "Create BulkDelete action for AccessTable"
    )
    @Lazy
    @Greedy
    public TransformFunction<Access, Action> accessTableBulkDeleteAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class);
            action.setName(EsmAccessExtensions.fqName(source) + "::BulkDelete");

            // ETL: t.ownerDataElement = s.equivalent("Access")
            RelationType ownerDataElement = ctx.equivalent(source, ACCESS);
            action.setOwnerDataElement(ownerDataElement);

            // ETL: t.actionDefinition = s.target.table.equivalent("TransferObjectTableBulkDeleteActionDefinition")
            TransferObjectType targetType = (TransferObjectType) source.getTarget();
            if (targetType != null && targetType.getTable() != null) {
                BulkDeleteActionDefinition actionDef = ctx.equivalent(targetType.getTable(), TRANSFER_OBJECT_TABLE_BULK_DELETE_ACTION_DEFINITION);
                action.setActionDefinition(actionDef);
            }

            LOG.debug("AccessTableBulkDeleteAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = ACCESS_TABLE_EXPORT_ACTION,
        description = "Create Export action for AccessTable"
    )
    @Lazy
    @Greedy
    public TransformFunction<Access, Action> accessTableExportAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class);
            action.setName(EsmAccessExtensions.fqName(source) + "::Export");

            // ETL: t.ownerDataElement = s.equivalent("Access")
            RelationType ownerDataElement = ctx.equivalent(source, ACCESS);
            action.setOwnerDataElement(ownerDataElement);

            // ETL: t.actionDefinition = s.target.table.equivalent("TransferObjectTableExportActionDefinition")
            TransferObjectType targetType = (TransferObjectType) source.getTarget();
            if (targetType != null && targetType.getTable() != null) {
                ExportActionDefinition actionDef = ctx.equivalent(targetType.getTable(), TRANSFER_OBJECT_TABLE_EXPORT_ACTION_DEFINITION);
                action.setActionDefinition(actionDef);
            }

            LOG.debug("AccessTableExportAction: {}", action.getName());
            return action;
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

    /**
     * Get action definition for table row operations.
     * Mirrors getActionDefinitionForTableRow from operationForm.eol.
     *
     * ETL pattern:
     * - hasInputParameter() && hasSelectorInput(): OperationFormTableRowMappedInputCallSelectorOpenPageActionDefinition
     * - hasInputParameter() && !hasSelectorInput(): OperationFormTableRowOpenPageUnmappedInputActionDefinition
     * - !hasInputParameter(): OperationFormTableRowCallActionDefinition
     */
    private hu.blackbelt.judo.meta.ui.ActionDefinition getActionDefinitionForTableRow(
            hu.blackbelt.judo.meta.esm.ui.OperationForm source, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (EsmOperationFormExtensions.hasInputParameter(source)) {
            if (EsmOperationFormExtensions.hasSelectorInput(source)) {
                // ETL: ret = self.equivalentDiscriminated("OperationFormTableRowMappedInputCallSelectorOpenPageActionDefinition", discriminatorId)
                return ctx.equivalentDiscriminated(source, hu.blackbelt.judo.meta.ui.OpenOperationInputSelectorActionDefinition.class,
                    "OperationFormTableRowMappedInputCallSelectorOpenPageActionDefinition", discriminator);
            } else {
                // ETL: ret = self.equivalentDiscriminated("OperationFormTableRowOpenPageUnmappedInputActionDefinition", discriminatorId)
                return ctx.equivalentDiscriminated(source, hu.blackbelt.judo.meta.ui.OpenOperationInputFormActionDefinition.class,
                    "OperationFormTableRowOpenPageUnmappedInputActionDefinition", discriminator);
            }
        } else {
            // ETL: ret = self.equivalentDiscriminated("OperationFormTableRowCallActionDefinition", discriminatorId)
            return ctx.equivalentDiscriminated(source, hu.blackbelt.judo.meta.ui.ParameterlessCallOperationActionDefinition.class,
                "OperationFormTableRowCallActionDefinition", discriminator);
        }
    }

    /**
     * Get action definition for table non-bulk operations.
     * Mirrors getActionDefinitionForTableNonBulk from operationForm.eol.
     */
    private hu.blackbelt.judo.meta.ui.ActionDefinition getActionDefinitionForTableNonBulk(
            hu.blackbelt.judo.meta.esm.ui.OperationForm source, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (EsmOperationFormExtensions.hasInputParameter(source)) {
            if (EsmOperationFormExtensions.hasSelectorInput(source)) {
                // ETL: ret = self.equivalentDiscriminated("OperationFormTableNonBulkMappedInputCallSelectorOpenPageActionDefinition", discriminatorId)
                return ctx.equivalentDiscriminated(source, hu.blackbelt.judo.meta.ui.OpenOperationInputSelectorActionDefinition.class,
                    "OperationFormTableNonBulkMappedInputCallSelectorOpenPageActionDefinition", discriminator);
            } else {
                // ETL: ret = self.equivalentDiscriminated("OperationFormTableNonBulkOpenPageUnmappedInputActionDefinition", discriminatorId)
                return ctx.equivalentDiscriminated(source, hu.blackbelt.judo.meta.ui.OpenOperationInputFormActionDefinition.class,
                    "OperationFormTableNonBulkOpenPageUnmappedInputActionDefinition", discriminator);
            }
        } else {
            // ETL: ret = self.equivalentDiscriminated("OperationFormTableNonBulkCallActionDefinition", discriminatorId)
            return ctx.equivalentDiscriminated(source, hu.blackbelt.judo.meta.ui.ParameterlessCallOperationActionDefinition.class,
                "OperationFormTableNonBulkCallActionDefinition", discriminator);
        }
    }
}
