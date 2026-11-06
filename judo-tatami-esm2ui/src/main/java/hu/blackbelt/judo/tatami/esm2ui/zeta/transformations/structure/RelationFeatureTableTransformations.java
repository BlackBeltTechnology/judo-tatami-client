package hu.blackbelt.judo.tatami.esm2ui.zeta.transformations.structure;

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

import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.RelationKind;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.TableOperation;
import hu.blackbelt.judo.meta.ui.Action;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.BackActionDefinition;
import hu.blackbelt.judo.meta.ui.BulkDeleteActionDefinition;
import hu.blackbelt.judo.meta.ui.BulkRemoveActionDefinition;
import hu.blackbelt.judo.meta.ui.ClearActionDefinition;
import hu.blackbelt.judo.meta.ui.ExportActionDefinition;
import hu.blackbelt.judo.meta.ui.FilterActionDefinition;
import hu.blackbelt.judo.meta.ui.InlineCreateRowActionDefinition;
import hu.blackbelt.judo.meta.ui.OpenPageActionDefinition;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.meta.ui.RefreshActionDefinition;
import hu.blackbelt.judo.meta.ui.RemoveActionDefinition;
import hu.blackbelt.judo.meta.ui.RowDeleteActionDefinition;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.OperationType;
import hu.blackbelt.judo.meta.ui.data.RelationType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.TabularReferenceFieldActionUtils;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmClassExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmOperationFormExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmRelationFeatureExtensions;
import hu.blackbelt.judo.zeta.annotation.Greedy;
import hu.blackbelt.judo.zeta.annotation.Guard;
import hu.blackbelt.judo.zeta.annotation.Lazy;
import hu.blackbelt.judo.zeta.annotation.TransformRule;
import hu.blackbelt.judo.zeta.annotation.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
import org.eclipse.emf.ecore.EObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.*;

/**
 * Transformation rules for ESM RelationFeature to UI PageDefinition (Table pages).
 *
 * <p>ETL Source: transformations/ui/modules/structure/relationFeatureTable.etl</p>
 */
@TransformationContext(
    source = RelationFeature.class,
    target = PageDefinition.class
)
public class RelationFeatureTableTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(RelationFeatureTableTransformations.class);

    public RelationFeatureTableTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Guards ====================

    public boolean relationFeatureTableGuard(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof RelationFeature)) {
            return false;
        }
        RelationFeature source = (RelationFeature) eObject;
        ActorType actorType = ctx.getAttribute("actorType");

        // guard: s.eContainer != actorType and not s.isQuery and s.target.isTableDefined()
        //        and s.relationKind == ASSOCIATION and s.upper == -1 and s.eContainer.isGenerated()
        if (source.eContainer() == actorType) {
            return false;
        }
        if (source.isIsQuery()) {
            return false;
        }
        if (!(source.getTarget() instanceof TransferObjectType)) {
            return false;
        }
        TransferObjectType target = (TransferObjectType) source.getTarget();
        if (!EsmClassExtensions.isTableDefined(target)) {
            return false;
        }
        if (source.getRelationKind() != RelationKind.ASSOCIATION) {
            return false;
        }
        if (source.getUpper() != -1) {
            return false;
        }
        // ETL: s.eContainer.isGenerated() — in ETL, calling isGenerated() on a non-TransferObjectType
        // returns undefined (falsy), so the guard fails. ZETA must match this behavior.
        if (!(source.eContainer() instanceof TransferObjectType)) {
            return false;
        }
        TransferObjectType container = (TransferObjectType) source.eContainer();
        if (!EsmClassExtensions.isGenerated(container, actorType)) {
            return false;
        }
        return true;
    }

    // ==================== Main Rule ====================

    @TransformRule(
        name = RELATION_FEATURE_TABLE,
        description = "Transform ESM RelationFeature to UI PageDefinition (Table)"
    )
    @Greedy
    @Guard(method = "relationFeatureTableGuard")
    public TransformFunction<RelationFeature, PageDefinition> relationFeatureTablePageDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            EsmUtils esmUtils = ctx.getAttribute("esmUtils");

            // Check for valid container BEFORE creating target
            TransferObjectType tot = (TransferObjectType) source.getTarget();
            if (tot.getTable() == null) {
                return null;
            }

            // ETL: t.container = s.target.table.equivalent("TransferObjectTablePageContainer")
            PageContainer container = ctx.equivalent(tot.getTable(), TRANSFER_OBJECT_TABLE_PAGE_CONTAINER);
            if (container == null) {
                return null;
            }

            // Now create the target since we have a valid container
            PageDefinition target = ctx.createTarget(PageDefinition.class, source, RELATION_FEATURE_TABLE);

            String id = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/RelationFeatureTable";

            // Set name using anchor pattern
            String fqName = EsmRelationFeatureExtensions.fqName(source);
            target.setName(fqName + "::RelationTablePage");

            // Set container
            target.setContainer(container);

            // Set generateActionsHook if defined
            if (tot.getTable().isGenerateActionsHook()) {
                target.setGenerateActionsHook(true);
            }

            // ETL: t.dataElement = s.mapRelationType(s.eContainer.equivalent("ClassType"))
            ClassType containerClassType = ctx.equivalent(source.eContainer(), "ClassType");
            RelationType relationType = mapRelationType(source, containerClassType, ctx);
            target.setDataElement(relationType);

            // Add to application pages
            Application application = ctx.equivalent(actorType, APPLICATION);
            if (application != null) {
                application.getPages().add(target);
            }

            // Add actions using @Lazy rules via ctx.equivalent()
            // ETL: t.actions.add(s.equivalent("RelationFeatureTableBackAction"))
            Action backAction = ctx.equivalent(source, RELATION_FEATURE_TABLE_BACK_ACTION);
            if (backAction != null) {
                target.getActions().add(backAction);
            }

            // ETL: t.actions.add(s.equivalent("RelationFeatureTableRowViewAction"))
            Action viewAction = ctx.equivalent(source, RELATION_FEATURE_TABLE_ROW_VIEW_ACTION);
            if (viewAction != null) {
                target.getActions().add(viewAction);
            }

            // ETL: t.actions.add(s.equivalent("RelationFeatureTableTableFilterAction"))
            Action filterAction = ctx.equivalent(source, RELATION_FEATURE_TABLE_FILTER_ACTION);
            if (filterAction != null) {
                target.getActions().add(filterAction);
            }

            // ETL: if (s.isRefreshSupported()) t.actions.add(s.equivalent("RelationFeatureTableTableRefreshAction"))
            if (esmUtils.isRefreshSupported(tot)) {
                Action refreshAction = ctx.equivalent(source, RELATION_FEATURE_TABLE_REFRESH_ACTION);
                if (refreshAction != null) {
                    target.getActions().add(refreshAction);
                }
            }

            // ETL: if (s.isCreateSupported() and s.target.isFormDefined()) ...
            if (esmUtils.isCreateSupported(source) && EsmClassExtensions.isFormDefined(tot)) {
                if (tot.getTable() != null && tot.getTable().isIsInlineEditable()) {
                    // ETL: t.actions.add(s.equivalent("RelationFeatureTableInlineCreateRowAction"))
                    Action inlineCreateAction = ctx.equivalent(source, RELATION_FEATURE_TABLE_INLINE_CREATE_ROW_ACTION);
                    if (inlineCreateAction != null) {
                        target.getActions().add(inlineCreateAction);
                    }
                } else {
                    // ETL: t.actions.add(s.equivalent("RelationFeatureTableCreateAction"))
                    Action createAction = ctx.equivalent(source, RELATION_FEATURE_TABLE_CREATE_ACTION);
                    if (createAction != null) {
                        target.getActions().add(createAction);
                    }
                }
            }

            // ETL: if (s.isSetSupported()) t.actions.add(s.equivalent("RelationFeatureTableClearAction"))
            if (EsmRelationFeatureExtensions.isSetSupported(source, esmUtils)) {
                Action clearAction = ctx.equivalent(source, RELATION_FEATURE_TABLE_CLEAR_ACTION);
                if (clearAction != null) {
                    target.getActions().add(clearAction);
                }
            }

            // ETL: if (s.isAddSupported()) t.actions.add(s.equivalent("RelationFeatureTableAddSelectorOpenPageAction"))
            if (EsmRelationFeatureExtensions.isAddSupported(source, esmUtils)) {
                Action addSelectorAction = ctx.equivalent(source, RELATION_FEATURE_TABLE_ADD_SELECTOR_OPEN_PAGE_ACTION);
                if (addSelectorAction != null) {
                    target.getActions().add(addSelectorAction);
                }
            }

            // ETL: if (s.isRemoveSupported()) ...
            if (EsmRelationFeatureExtensions.isRemoveSupported(source, esmUtils)) {
                Action rowRemoveAction = ctx.equivalent(source, RELATION_FEATURE_TABLE_ROW_REMOVE_ACTION);
                if (rowRemoveAction != null) {
                    target.getActions().add(rowRemoveAction);
                }
                Action bulkRemoveAction = ctx.equivalent(source, RELATION_FEATURE_TABLE_BULK_REMOVE_ACTION);
                if (bulkRemoveAction != null) {
                    target.getActions().add(bulkRemoveAction);
                }
            }

            // ETL: if (s.isDeleteSupported()) ...
            if (EsmRelationFeatureExtensions.isDeleteSupported(source)) {
                Action rowDeleteAction = ctx.equivalent(source, RELATION_FEATURE_TABLE_ROW_DELETE_ACTION);
                if (rowDeleteAction != null) {
                    target.getActions().add(rowDeleteAction);
                }
                Action bulkDeleteAction = ctx.equivalent(source, RELATION_FEATURE_TABLE_BULK_DELETE_ACTION);
                if (bulkDeleteAction != null) {
                    target.getActions().add(bulkDeleteAction);
                }
            }

            // Row operations from table
            if (tot.getTable() != null) {
                String tableDiscriminatorId = actorType.getName() + "/(esm/" + IdExtensions.getId(tot.getTable()) + ")/TransferObjectTable";
                // ETL: s.target.equivalent("ClassType")
                ClassType classType = ctx.equivalent(tot, CLASS_TYPE);

                // ETL: for (tableOperation in s.target.table.rowOperations) ...
                for (TableOperation rowOperation : tot.getTable().getRowOperations()) {
                    OperationForm operationForm = rowOperation.getOperationForm();
                    if (operationForm == null) continue;

                    // ETL: var operationCallAction = operationForm.equivalentDiscriminated("OperationFormTableRowCallAction", id)
                    // ETL: table page calls equivalentDiscriminated without appending suffix
                    // TabularReferenceFieldActionUtils.registerTablePageInvocation(operationForm,"OperationFormTableRowCallAction");
                    Action operationCallAction = ctx.equivalentDiscriminated(operationForm, Action.class,
                            "OperationFormTableRowCallAction", id);
                    if (operationCallAction != null) {
                        // ETL: operationCallAction.actionDefinition = operationForm.getActionDefinitionForTableRow(discriminatorId)
                        hu.blackbelt.judo.meta.ui.ActionDefinition actionDef = getActionDefinitionForTableRow(operationForm, tableDiscriminatorId, ctx);
                        operationCallAction.setActionDefinition(actionDef);
                        // ETL: operationCallAction.targetDataElement = operationForm.getOperationReference().getMember().mapOperationType(s.target.equivalent("ClassType"), operationForm)
                        setOperationTargetDataElement(operationCallAction, operationForm, classType, ctx);
                        // ETL: operationCallAction.ownerDataElement = s.equivalent("RelationType")
                        operationCallAction.setOwnerDataElement(relationType);
                        target.getActions().add(operationCallAction);
                    }
                }

                // ETL: for (tableOperation in s.target.table.tableOperations) ...
                for (TableOperation tableOperation : tot.getTable().getTableOperations()) {
                    OperationForm operationForm = tableOperation.getOperationForm();
                    if (operationForm == null) continue;

                    if (tableOperation.isIsBulk()) {
                        // ETL: var operationCallAction = operationForm.equivalentDiscriminated("OperationFormTableBulkCallAction", id)
                        // ETL: table page calls equivalentDiscriminated without appending suffix
                    // TabularReferenceFieldActionUtils.registerTablePageInvocation(operationForm,"OperationFormTableBulkCallAction");
                        Action operationCallAction = ctx.equivalentDiscriminated(operationForm, Action.class,
                                "OperationFormTableBulkCallAction", id);
                        if (operationCallAction != null) {
                            // ETL: operationCallAction.targetDataElement = operationForm.getOperationReference().getMember().mapOperationType(...)
                            setOperationTargetDataElement(operationCallAction, operationForm, classType, ctx);
                            operationCallAction.setOwnerDataElement(relationType);
                            target.getActions().add(operationCallAction);
                        }
                    } else {
                        // ETL: var operationCallAction = operationForm.equivalentDiscriminated("OperationFormTableTableCallAction", id)
                        // ETL: table page calls equivalentDiscriminated without appending suffix
                    // TabularReferenceFieldActionUtils.registerTablePageInvocation(operationForm,"OperationFormTableTableCallAction");
                        Action operationCallAction = ctx.equivalentDiscriminated(operationForm, Action.class,
                                "OperationFormTableTableCallAction", id);
                        if (operationCallAction != null) {
                            // ETL: operationCallAction.targetDataElement = operationForm.getOperationReference().getMember().mapOperationType(...)
                            setOperationTargetDataElement(operationCallAction, operationForm, classType, ctx);
                            operationCallAction.setOwnerDataElement(relationType);
                            target.getActions().add(operationCallAction);
                        }
                    }
                }
            }

            // ETL: if (s.isExportSupported()) t.actions.add(s.equivalent("RelationFeatureTableExportAction"))
            if (esmUtils.isExportSupported(source)) {
                Action exportAction = ctx.equivalent(source, RELATION_FEATURE_TABLE_EXPORT_ACTION);
                if (exportAction != null) {
                    target.getActions().add(exportAction);
                }
            }

            LOG.debug("Created RelationFeatureTable [{}] with {} actions", target.getName(), target.getActions().size());
            return target;
        };
    }

    // ==================== @Lazy Action Rules ====================

    @TransformRule(
        name = RELATION_FEATURE_TABLE_BACK_ACTION,
        description = "Back action for RelationFeatureTable"
    )
    @Lazy
    @Greedy
    public TransformFunction<RelationFeature, Action> relationFeatureTableBackAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, RELATION_FEATURE_TABLE_BACK_ACTION);
            action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Back");

            // ETL: t.ownerDataElement = s.equivalent("RelationType")
            RelationType ownerDataElement = ctx.equivalent(source, RELATION_TYPE);
            action.setOwnerDataElement(ownerDataElement);

            // ETL: t.actionDefinition = s.target.table.equivalent("TransferObjectTableBackActionDefinition")
            TransferObjectType targetType = (TransferObjectType) source.getTarget();
            if (targetType != null && targetType.getTable() != null) {
                BackActionDefinition actionDef = ctx.equivalent(targetType.getTable(), TRANSFER_OBJECT_TABLE_BACK_ACTION_DEFINITION);
                action.setActionDefinition(actionDef);
            }

            LOG.debug("RelationFeatureTableBackAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = RELATION_FEATURE_TABLE_FILTER_ACTION,
        description = "Filter action for RelationFeatureTable"
    )
    @Lazy
    @Greedy
    public TransformFunction<RelationFeature, Action> relationFeatureTableTableFilterAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, RELATION_FEATURE_TABLE_FILTER_ACTION);
            action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Table::Filter");

            // ETL: t.ownerDataElement = s.equivalent("RelationType")
            RelationType ownerDataElement = ctx.equivalent(source, RELATION_TYPE);
            action.setOwnerDataElement(ownerDataElement);

            // ETL: t.actionDefinition = s.target.table.equivalent("TransferObjectTableTableFilterActionDefinition")
            TransferObjectType targetType = (TransferObjectType) source.getTarget();
            if (targetType != null && targetType.getTable() != null) {
                FilterActionDefinition actionDef = ctx.equivalent(targetType.getTable(), TRANSFER_OBJECT_TABLE_TABLE_FILTER_ACTION_DEFINITION);
                action.setActionDefinition(actionDef);
            }

            LOG.debug("RelationFeatureTableTableFilterAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = RELATION_FEATURE_TABLE_REFRESH_ACTION,
        description = "Refresh action for RelationFeatureTable"
    )
    @Lazy
    @Greedy
    public TransformFunction<RelationFeature, Action> relationFeatureTableTableRefreshAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, RELATION_FEATURE_TABLE_REFRESH_ACTION);
            action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Table::Refresh");

            // ETL: t.ownerDataElement = s.equivalent("RelationType")
            RelationType ownerDataElement = ctx.equivalent(source, RELATION_TYPE);
            action.setOwnerDataElement(ownerDataElement);

            // ETL: t.actionDefinition = s.target.table.equivalent("TransferObjectTableTableRefreshActionDefinition")
            TransferObjectType targetType = (TransferObjectType) source.getTarget();
            if (targetType != null && targetType.getTable() != null) {
                RefreshActionDefinition actionDef = ctx.equivalent(targetType.getTable(), TRANSFER_OBJECT_TABLE_TABLE_REFRESH_ACTION_DEFINITION);
                action.setActionDefinition(actionDef);
            }

            LOG.debug("RelationFeatureTableTableRefreshAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = RELATION_FEATURE_TABLE_CREATE_ACTION,
        description = "Create action for RelationFeatureTable"
    )
    @Lazy
    @Greedy
    public TransformFunction<RelationFeature, Action> relationFeatureTableCreateAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, RELATION_FEATURE_TABLE_CREATE_ACTION);
            action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Create::Open");

            // ETL: t.ownerDataElement = s.equivalent("RelationType")
            RelationType ownerDataElement = ctx.equivalent(source, RELATION_TYPE);
            action.setOwnerDataElement(ownerDataElement);

            // ETL: t.actionDefinition = s.target.table.equivalent("TransferObjectTableCreateOpenActionDefinition")
            TransferObjectType targetType = (TransferObjectType) source.getTarget();
            if (targetType != null && targetType.getTable() != null) {
                hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition actionDef = ctx.equivalent(targetType.getTable(), TRANSFER_OBJECT_TABLE_CREATE_OPEN_ACTION_DEFINITION);
                action.setActionDefinition(actionDef);
            }

            // ETL: if (s.staticCreateAccess.isDefined()) { t.targetPageDefinition = s.staticCreateAccess.equivalent("AccessFormPageDefinition") }
            //      else { t.targetPageDefinition = s.equivalent("RelationFeatureForm") }
            if (source.getStaticCreateAccess() != null) {
                PageDefinition formPage = ctx.equivalent(source.getStaticCreateAccess(), ACCESS_FORM_PAGE_DEFINITION);
                action.setTargetPageDefinition(formPage);
            } else {
                PageDefinition formPage = ctx.equivalent(source, RELATION_FEATURE_FORM);
                action.setTargetPageDefinition(formPage);
            }

            LOG.debug("RelationFeatureTableCreateAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = RELATION_FEATURE_TABLE_INLINE_CREATE_ROW_ACTION,
        description = "Inline create row action for RelationFeatureTable"
    )
    @Lazy
    @Greedy
    public TransformFunction<RelationFeature, Action> relationFeatureTableInlineCreateRowAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, RELATION_FEATURE_TABLE_INLINE_CREATE_ROW_ACTION);
            action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Inline::Create::Row");

            // ETL: t.ownerDataElement = s.equivalent("RelationType")
            RelationType ownerDataElement = ctx.equivalent(source, RELATION_TYPE);
            action.setOwnerDataElement(ownerDataElement);

            // ETL: t.actionDefinition = s.target.table.equivalent("TransferObjectTableInlineCreateRowActionDefinition")
            TransferObjectType targetType = (TransferObjectType) source.getTarget();
            if (targetType != null && targetType.getTable() != null) {
                InlineCreateRowActionDefinition actionDef = ctx.equivalent(targetType.getTable(), TRANSFER_OBJECT_TABLE_INLINE_CREATE_ROW_ACTION_DEFINITION);
                action.setActionDefinition(actionDef);
            }

            // ETL: if (s.staticCreateAccess.isDefined()) { t.targetPageDefinition = s.staticCreateAccess.equivalent("AccessFormPageDefinition") }
            //      else { t.targetPageDefinition = s.equivalent("RelationFeatureForm") }
            if (source.getStaticCreateAccess() != null) {
                PageDefinition formPage = ctx.equivalent(source.getStaticCreateAccess(), ACCESS_FORM_PAGE_DEFINITION);
                action.setTargetPageDefinition(formPage);
            } else {
                PageDefinition formPage = ctx.equivalent(source, RELATION_FEATURE_FORM);
                action.setTargetPageDefinition(formPage);
            }

            LOG.debug("RelationFeatureTableInlineCreateRowAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = RELATION_FEATURE_TABLE_CLEAR_ACTION,
        description = "Clear action for RelationFeatureTable"
    )
    @Lazy
    @Greedy
    public TransformFunction<RelationFeature, Action> relationFeatureTableClearAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, RELATION_FEATURE_TABLE_CLEAR_ACTION);
            action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Clear");

            // ETL: t.ownerDataElement = s.equivalent("RelationType")
            // ETL: t.targetDataElement = s.equivalent("RelationType")
            RelationType relationType = ctx.equivalent(source, RELATION_TYPE);
            action.setOwnerDataElement(relationType);
            action.setTargetDataElement(relationType);

            // ETL: t.actionDefinition = s.target.table.equivalent("TransferObjectTableClearActionDefinition")
            TransferObjectType targetType = (TransferObjectType) source.getTarget();
            if (targetType != null && targetType.getTable() != null) {
                ClearActionDefinition actionDef = ctx.equivalent(targetType.getTable(), TRANSFER_OBJECT_TABLE_CLEAR_ACTION_DEFINITION);
                action.setActionDefinition(actionDef);
            }

            LOG.debug("RelationFeatureTableClearAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = RELATION_FEATURE_TABLE_ROW_VIEW_ACTION,
        description = "Row view action for RelationFeatureTable"
    )
    @Lazy
    @Greedy
    public TransformFunction<RelationFeature, Action> relationFeatureTableRowViewAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, RELATION_FEATURE_TABLE_ROW_VIEW_ACTION);
            action.setName(EsmRelationFeatureExtensions.fqName(source) + "::View");

            // ETL: t.ownerDataElement = s.equivalent("RelationType")
            RelationType ownerDataElement = ctx.equivalent(source, RELATION_TYPE);
            action.setOwnerDataElement(ownerDataElement);

            // ETL: t.actionDefinition = s.target.table.equivalent("TransferObjectTableRowViewActionDefinition")
            TransferObjectType targetType = (TransferObjectType) source.getTarget();
            if (targetType != null && targetType.getTable() != null) {
                OpenPageActionDefinition actionDef = ctx.equivalent(targetType.getTable(), TRANSFER_OBJECT_TABLE_ROW_VIEW_ACTION_DEFINITION);
                action.setActionDefinition(actionDef);
            }

            // ETL: t.targetPageDefinition = s.equivalent("RelationFeatureView")
            PageDefinition viewPage = ctx.equivalent(source, RELATION_FEATURE_VIEW);
            action.setTargetPageDefinition(viewPage);

            LOG.debug("RelationFeatureTableRowViewAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = RELATION_FEATURE_TABLE_ROW_REMOVE_ACTION,
        description = "Row remove action for RelationFeatureTable"
    )
    @Lazy
    @Greedy
    public TransformFunction<RelationFeature, Action> relationFeatureTableRowRemoveAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, RELATION_FEATURE_TABLE_ROW_REMOVE_ACTION);
            action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Remove");

            // ETL: t.ownerDataElement = s.equivalent("RelationType")
            // ETL: t.targetDataElement = s.equivalent("RelationType")
            RelationType relationType = ctx.equivalent(source, RELATION_TYPE);
            action.setOwnerDataElement(relationType);
            action.setTargetDataElement(relationType);

            // ETL: t.actionDefinition = s.target.table.equivalent("TransferObjectTableRowRemoveActionDefinition")
            TransferObjectType targetType = (TransferObjectType) source.getTarget();
            if (targetType != null && targetType.getTable() != null) {
                RemoveActionDefinition actionDef = ctx.equivalent(targetType.getTable(), TRANSFER_OBJECT_TABLE_ROW_REMOVE_ACTION_DEFINITION);
                action.setActionDefinition(actionDef);
            }

            LOG.debug("RelationFeatureTableRowRemoveAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = RELATION_FEATURE_TABLE_BULK_REMOVE_ACTION,
        description = "Bulk remove action for RelationFeatureTable"
    )
    @Lazy
    @Greedy
    public TransformFunction<RelationFeature, Action> relationFeatureTableBulkRemoveAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, RELATION_FEATURE_TABLE_BULK_REMOVE_ACTION);
            action.setName(EsmRelationFeatureExtensions.fqName(source) + "::BulkRemove");

            // ETL: t.ownerDataElement = s.equivalent("RelationType")
            // ETL: t.targetDataElement = s.equivalent("RelationType")
            RelationType relationType = ctx.equivalent(source, RELATION_TYPE);
            action.setOwnerDataElement(relationType);
            action.setTargetDataElement(relationType);

            // ETL: t.actionDefinition = s.target.table.equivalent("TransferObjectTableBulkRemoveActionDefinition")
            TransferObjectType targetType = (TransferObjectType) source.getTarget();
            if (targetType != null && targetType.getTable() != null) {
                BulkRemoveActionDefinition actionDef = ctx.equivalent(targetType.getTable(), TRANSFER_OBJECT_TABLE_BULK_REMOVE_ACTION_DEFINITION);
                action.setActionDefinition(actionDef);
            }

            LOG.debug("RelationFeatureTableBulkRemoveAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = RELATION_FEATURE_TABLE_ROW_DELETE_ACTION,
        description = "Row delete action for RelationFeatureTable"
    )
    @Lazy
    @Greedy
    public TransformFunction<RelationFeature, Action> relationFeatureTableRowDeleteAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, RELATION_FEATURE_TABLE_ROW_DELETE_ACTION);
            action.setName(EsmRelationFeatureExtensions.fqName(source) + "::RowDelete");

            // ETL: t.ownerDataElement = s.equivalent("RelationType")
            RelationType ownerDataElement = ctx.equivalent(source, RELATION_TYPE);
            action.setOwnerDataElement(ownerDataElement);

            // ETL: t.actionDefinition = s.target.table.equivalent("TransferObjectTableRowDeleteActionDefinition")
            TransferObjectType targetType = (TransferObjectType) source.getTarget();
            if (targetType != null && targetType.getTable() != null) {
                RowDeleteActionDefinition actionDef = ctx.equivalent(targetType.getTable(), TRANSFER_OBJECT_TABLE_ROW_DELETE_ACTION_DEFINITION);
                action.setActionDefinition(actionDef);
            }

            LOG.debug("RelationFeatureTableRowDeleteAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = RELATION_FEATURE_TABLE_BULK_DELETE_ACTION,
        description = "Bulk delete action for RelationFeatureTable"
    )
    @Lazy
    @Greedy
    public TransformFunction<RelationFeature, Action> relationFeatureTableBulkDeleteAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, RELATION_FEATURE_TABLE_BULK_DELETE_ACTION);
            action.setName(EsmRelationFeatureExtensions.fqName(source) + "::BulkDelete");

            // ETL: t.ownerDataElement = s.equivalent("RelationType")
            RelationType ownerDataElement = ctx.equivalent(source, RELATION_TYPE);
            action.setOwnerDataElement(ownerDataElement);

            // ETL: t.actionDefinition = s.target.table.equivalent("TransferObjectTableBulkDeleteActionDefinition")
            TransferObjectType targetType = (TransferObjectType) source.getTarget();
            if (targetType != null && targetType.getTable() != null) {
                BulkDeleteActionDefinition actionDef = ctx.equivalent(targetType.getTable(), TRANSFER_OBJECT_TABLE_BULK_DELETE_ACTION_DEFINITION);
                action.setActionDefinition(actionDef);
            }

            LOG.debug("RelationFeatureTableBulkDeleteAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = RELATION_FEATURE_TABLE_EXPORT_ACTION,
        description = "Export action for RelationFeatureTable"
    )
    @Lazy
    @Greedy
    public TransformFunction<RelationFeature, Action> relationFeatureTableExportAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, RELATION_FEATURE_TABLE_EXPORT_ACTION);
            action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Export");

            // ETL: t.ownerDataElement = s.equivalent("RelationType")
            RelationType ownerDataElement = ctx.equivalent(source, RELATION_TYPE);
            action.setOwnerDataElement(ownerDataElement);

            // ETL: t.actionDefinition = s.target.table.equivalent("TransferObjectTableExportActionDefinition")
            TransferObjectType targetType = (TransferObjectType) source.getTarget();
            if (targetType != null && targetType.getTable() != null) {
                ExportActionDefinition actionDef = ctx.equivalent(targetType.getTable(), TRANSFER_OBJECT_TABLE_EXPORT_ACTION_DEFINITION);
                action.setActionDefinition(actionDef);
            }

            LOG.debug("RelationFeatureTableExportAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = RELATION_FEATURE_TABLE_ADD_SELECTOR_OPEN_PAGE_ACTION,
        description = "Add selector open page action for RelationFeatureTable"
    )
    @Lazy
    @Greedy
    public TransformFunction<RelationFeature, Action> relationFeatureTableAddSelectorOpenPageAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, RELATION_FEATURE_TABLE_ADD_SELECTOR_OPEN_PAGE_ACTION);
            action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Add::Open");

            // ETL: t.ownerDataElement = s.equivalent("RelationType")
            // ETL: t.targetDataElement = s.equivalent("RelationType")
            RelationType relationType = ctx.equivalent(source, RELATION_TYPE);
            action.setOwnerDataElement(relationType);
            action.setTargetDataElement(relationType);

            // ETL: t.actionDefinition = s.target.table.equivalent("TransferObjectTableAddSelectorOpenPageActionDefinition")
            TransferObjectType targetType = (TransferObjectType) source.getTarget();
            if (targetType != null && targetType.getTable() != null) {
                hu.blackbelt.judo.meta.ui.OpenAddSelectorActionDefinition actionDef = ctx.equivalent(
                    targetType.getTable(), TRANSFER_OBJECT_TABLE_ADD_SELECTOR_OPEN_PAGE_ACTION_DEFINITION);
                action.setActionDefinition(actionDef);
            }

            // ETL: t.targetPageDefinition = s.equivalent("RelationFeatureTableAddSelectorPageDefinition")
            PageDefinition addSelectorPage = ctx.equivalent(source, RELATION_FEATURE_TABLE_ADD_SELECTOR_PAGE_DEFINITION);
            action.setTargetPageDefinition(addSelectorPage);

            LOG.debug("RelationFeatureTableAddSelectorOpenPageAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = RELATION_FEATURE_TABLE_SET_SELECTOR_OPEN_PAGE_ACTION,
        description = "Set selector open page action for RelationFeatureTable"
    )
    @Lazy
    @Greedy
    public TransformFunction<RelationFeature, Action> relationFeatureTableSetSelectorOpenPageAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, RELATION_FEATURE_TABLE_SET_SELECTOR_OPEN_PAGE_ACTION);
            action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Set::Open");

            // ETL: t.ownerDataElement = s.equivalent("RelationType")
            // ETL: t.targetDataElement = s.equivalent("RelationType")
            RelationType relationType = ctx.equivalent(source, RELATION_TYPE);
            action.setOwnerDataElement(relationType);
            action.setTargetDataElement(relationType);

            // ETL: t.actionDefinition = s.target.table.equivalent("TransferObjectTableSetSelectorOpenPageActionDefinition")
            TransferObjectType targetType = (TransferObjectType) source.getTarget();
            if (targetType != null && targetType.getTable() != null) {
                hu.blackbelt.judo.meta.ui.OpenSetSelectorActionDefinition actionDef = ctx.equivalent(
                    targetType.getTable(), TRANSFER_OBJECT_TABLE_SET_SELECTOR_OPEN_PAGE_ACTION_DEFINITION);
                action.setActionDefinition(actionDef);
            }

            // ETL: t.targetPageDefinition = s.equivalent("RelationFeatureTableSetSelectorPageDefinition")
            PageDefinition setSelectorPage = ctx.equivalent(source, RELATION_FEATURE_TABLE_SET_SELECTOR_PAGE_DEFINITION);
            action.setTargetPageDefinition(setSelectorPage);

            LOG.debug("RelationFeatureTableSetSelectorOpenPageAction: {}", action.getName());
            return action;
        };
    }

    // ==================== Helper Methods ====================

    private RelationType mapRelationType(RelationFeature source, ClassType containerClassType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // First, look for relation in containerClassType's relations list
        if (containerClassType != null && containerClassType.getRelations() != null) {
            RelationType existing = containerClassType.getRelations().stream()
                .filter(r -> r.getName().equals(source.getName()))
                .findFirst()
                .orElse(null);
            if (existing != null) {
                return existing;
            }
        }

        // Fallback: try to get via named equivalent()
        // Note: If the relation is not exposed, equivalent() should return null
        // DO NOT create RelationType inline - this would bypass guards
        return ctx.equivalent(source, RELATION_TYPE);
    }

    /**
     * Set targetDataElement on an operation call action.
     * ETL: operationCallAction.targetDataElement = operationForm.getOperationReference().getMember().mapOperationType(classType, operationForm)
     */
    private void setOperationTargetDataElement(Action action, OperationForm operationForm,
            ClassType classType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (operationForm.getOperationReference() != null && operationForm.getOperationReference().getMember() != null) {
            hu.blackbelt.judo.meta.esm.operation.Operation op = operationForm.getOperationReference().getMember();
            OperationType opType = mapOperationType(op, classType, operationForm, ctx);
            action.setTargetDataElement(opType);
        }
    }

    /**
     * Map operation to OperationType.
     * Mirrors mapOperationType from operation.eol.
     */
    private OperationType mapOperationType(hu.blackbelt.judo.meta.esm.operation.Operation op, ClassType classType,
            OperationForm operationForm, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (op == null) {
            return null;
        }

        hu.blackbelt.judo.meta.esm.structure.Class originalContainer =
                (op.eContainer() instanceof hu.blackbelt.judo.meta.esm.structure.Class)
                    ? (hu.blackbelt.judo.meta.esm.structure.Class) op.eContainer() : null;
        ClassType originalClassType = originalContainer != null ? ctx.equivalent(originalContainer, CLASS_TYPE) : null;

        ClassType effectiveTarget = classType;

        if (operationForm != null && operationForm.eContainer() instanceof TableOperation) {
            TableOperation tableOp = (TableOperation) operationForm.eContainer();
            boolean isRowOp = tableOp.eContainingFeature() != null
                    && "rowOperations".equals(tableOp.eContainingFeature().getName());
            if ((isRowOp || tableOp.isIsBulk())
                    && tableOp.eContainer() instanceof hu.blackbelt.judo.meta.esm.ui.TabularReferenceField) {
                hu.blackbelt.judo.meta.esm.ui.TabularReferenceField trf =
                        (hu.blackbelt.judo.meta.esm.ui.TabularReferenceField) tableOp.eContainer();
                if (trf.getRelationFeature() != null && trf.getRelationFeature().getMember() != null) {
                    var relation = trf.getRelationFeature().getMember();
                    if (relation.getTarget() != null) {
                        ClassType relTargetClassType = ctx.equivalent(relation.getTarget(), CLASS_TYPE);
                        if (relTargetClassType != null) {
                            effectiveTarget = relTargetClassType;
                        }
                    }
                }
            }
        }

        if (effectiveTarget == null || effectiveTarget == originalClassType) {
            OperationType existing = null;
            if (originalClassType != null && originalClassType.getOperations() != null) {
                existing = originalClassType.getOperations().stream()
                        .filter(ot -> ot.getName().equals(op.getName()))
                        .findFirst().orElse(null);
            }
            if (existing == null) {
                try { existing = ctx.equivalent(op, OPERATION_TYPE); } catch (Exception e) { /* skip */ }
            }
            return existing;
        }

        OperationType existing = effectiveTarget.getOperations() != null
                ? effectiveTarget.getOperations().stream()
                    .filter(ot -> ot.getName().equals(op.getName()))
                    .findFirst().orElse(null)
                : null;
        if (existing != null) return existing;
        try { return ctx.equivalent(op, OPERATION_TYPE); } catch (Exception e) { /* skip */ }
        return null;
    }

    /**
     * Get action definition for table row operations.
     * Mirrors getActionDefinitionForTableRow from operationForm.eol.
     */
    private hu.blackbelt.judo.meta.ui.ActionDefinition getActionDefinitionForTableRow(
            OperationForm source, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (EsmOperationFormExtensions.hasInputParameter(source)) {
            if (EsmOperationFormExtensions.hasSelectorInput(source)) {
                return ctx.equivalentDiscriminated(source, hu.blackbelt.judo.meta.ui.OpenOperationInputSelectorActionDefinition.class,
                    "OperationFormTableRowMappedInputCallSelectorOpenPageActionDefinition", discriminator);
            } else {
                hu.blackbelt.judo.meta.ui.OpenOperationInputFormActionDefinition ret = ctx.equivalentDiscriminated(source,
                    hu.blackbelt.judo.meta.ui.OpenOperationInputFormActionDefinition.class,
                    "OperationFormTableRowOpenPageUnmappedInputActionDefinition", discriminator);
                // ETL: ret.formFor = self.equivalentDiscriminated("OperationFormCallActionDefinition", self.getReferrerDiscriminator());
                if (ret != null) {
                    String referrerDiscriminator = getReferrerDiscriminator(source, ctx);
                    hu.blackbelt.judo.meta.ui.InputFormCallOperationActionDefinition formFor = ctx.equivalentDiscriminated(source,
                        hu.blackbelt.judo.meta.ui.InputFormCallOperationActionDefinition.class, "OperationFormCallActionDefinition", referrerDiscriminator);
                    if (formFor != null) {
                        ret.setFormFor(formFor);
                    }
                }
                return ret;
            }
        } else {
            return ctx.equivalentDiscriminated(source, hu.blackbelt.judo.meta.ui.ParameterlessCallOperationActionDefinition.class,
                "OperationFormTableRowCallActionDefinition", discriminator);
        }
    }

    /**
     * Get the referrer discriminator for an operation form.
     * ETL: actorType.name + "/(esm/" + self.getOperationReference().getMember().input.target.form.getId() + ")/TransferObjectForm"
     */
    private String getReferrerDiscriminator(OperationForm source,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        ActorType actorType = ctx.getAttribute("actorType");
        String actorName = actorType != null ? actorType.getName() : "";
        try {
            hu.blackbelt.judo.meta.esm.operation.Operation op = source.getOperationReference().getMember();
            if (op != null && op.getInput() != null && op.getInput().getTarget() != null) {
                TransferObjectType inputTarget = (TransferObjectType) op.getInput().getTarget();
                if (inputTarget.getForm() != null) {
                    return actorName + "/(esm/" + IdExtensions.getId(inputTarget.getForm()) + ")/TransferObjectForm";
                }
            }
        } catch (Exception e) {
            LOG.debug("getReferrerDiscriminator failed: {}", e.getMessage());
        }
        return null;
    }
}
