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
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.RelationKind;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.TableOperation;
import hu.blackbelt.judo.meta.ui.Action;
import hu.blackbelt.judo.meta.ui.UiFactory;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.BackActionDefinition;
import hu.blackbelt.judo.meta.ui.BulkCallOperationActionDefinition;
import hu.blackbelt.judo.meta.ui.BulkDeleteActionDefinition;
import hu.blackbelt.judo.meta.ui.BulkRemoveActionDefinition;
import hu.blackbelt.judo.meta.ui.CallOperationActionDefinition;
import hu.blackbelt.judo.meta.ui.ClearActionDefinition;
import hu.blackbelt.judo.meta.ui.DeleteActionDefinition;
import hu.blackbelt.judo.meta.ui.ExportActionDefinition;
import hu.blackbelt.judo.meta.ui.FilterActionDefinition;
import hu.blackbelt.judo.meta.ui.InlineCreateRowActionDefinition;
import hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition;
import hu.blackbelt.judo.meta.ui.OpenOperationInputFormActionDefinition;
import hu.blackbelt.judo.meta.ui.OpenOperationInputSelectorActionDefinition;
import hu.blackbelt.judo.meta.ui.OpenPageActionDefinition;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.meta.ui.ParameterlessCallOperationActionDefinition;
import hu.blackbelt.judo.meta.ui.RefreshActionDefinition;
import hu.blackbelt.judo.meta.ui.RemoveActionDefinition;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.OperationType;
import hu.blackbelt.judo.meta.ui.data.RelationType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmClassExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmOperationFormExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmRelationFeatureExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmVisualElementExtensions;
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
            LOG.debug("relationFeatureTableGuard: {} - eContainer == actorType", source.getName());
            return false;
        }
        if (source.isIsQuery()) {
            LOG.debug("relationFeatureTableGuard: {} - isQuery", source.getName());
            return false;
        }
        if (!(source.getTarget() instanceof TransferObjectType)) {
            LOG.debug("relationFeatureTableGuard: {} - target not TransferObjectType", source.getName());
            return false;
        }
        TransferObjectType target = (TransferObjectType) source.getTarget();
        if (!EsmClassExtensions.isTableDefined(target)) {
            LOG.debug("relationFeatureTableGuard: {} - table not defined on {}", source.getName(), target.getName());
            return false;
        }
        if (source.getRelationKind() != RelationKind.ASSOCIATION) {
            LOG.debug("relationFeatureTableGuard: {} - not ASSOCIATION but {}", source.getName(), source.getRelationKind());
            return false;
        }
        if (source.getUpper() != -1) {
            LOG.debug("relationFeatureTableGuard: {} - upper != -1 (is {})", source.getName(), source.getUpper());
            return false;
        }
        if (source.eContainer() instanceof TransferObjectType) {
            TransferObjectType container = (TransferObjectType) source.eContainer();
            if (!EsmClassExtensions.isGenerated(container, actorType)) {
                LOG.debug("relationFeatureTableGuard: {} - container {} not generated for actor", source.getName(), container.getName());
                return false;
            }
        }
        LOG.debug("relationFeatureTableGuard: {} - PASSED", source.getName());
        return true;
    }

    // ==================== Main Rule ====================

    @TransformRule(
        name = RELATION_FEATURE_TABLE_PAGE_DEFINITION,
        description = "Transform ESM RelationFeature to UI PageDefinition (Table)"
    )
    @Greedy
    @Guard(method = "relationFeatureTableGuard")
    public TransformFunction<RelationFeature, PageDefinition> relationFeatureTablePageDefinition() {
        return (source, ctx) -> {
            LOG.debug("RelationFeatureTablePageDefinition: ENTER for {}", source.getName());
            ActorType actorType = ctx.getAttribute("actorType");
            EsmUtils esmUtils = ctx.getAttribute("esmUtils");

            // Check for valid container BEFORE creating target
            TransferObjectType tot = (TransferObjectType) source.getTarget();
            if (tot.getTable() == null) {
                LOG.debug("RelationFeatureTablePageDefinition: {} - table is null", source.getName());
                return null;
            }

            // Get PageContainer - use equivalentDiscriminated with rule name like ETL
            PageContainer container = ctx.equivalentDiscriminated(tot.getTable(),
                PageContainer.class, TRANSFER_OBJECT_TABLE_PAGE_CONTAINER, null);
            if (container == null) {
                LOG.debug("RelationFeatureTablePageDefinition: {} - container is null for table {}",
                    source.getName(), tot.getTable() != null ? tot.getTable().getName() : "null");
                return null;
            }

            // Now create the target since we have a valid container
            PageDefinition target = ctx.createTarget(PageDefinition.class);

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

            // Set dataElement - map relation type
            ClassType containerClassType = ctx.equivalent(source.eContainer(), ClassType.class);
            RelationType relationType = mapRelationType(source, containerClassType, actorType, ctx);
            target.setDataElement(relationType);

            // Add to application pages
            Application application = ctx.equivalent(actorType, Application.class);
            if (application != null) {
                application.getPages().add(target);
            }

            // Add actions
            // Back action
            target.getActions().add(createBackAction(source, actorType, ctx));

            // Row view action
            target.getActions().add(createRowViewAction(source, actorType, ctx));

            // Table filter action
            target.getActions().add(createTableFilterAction(source, actorType, ctx));

            // Refresh action if supported
            if (esmUtils.isRefreshSupported(tot)) {
                target.getActions().add(createTableRefreshAction(source, actorType, ctx));
            }

            // Create action if supported and form is defined
            if (esmUtils.isCreateSupported(source) && EsmClassExtensions.isFormDefined(tot)) {
                if (tot.getTable() != null && tot.getTable().isIsInlineEditable()) {
                    target.getActions().add(createInlineCreateRowAction(source, actorType, ctx));
                } else {
                    target.getActions().add(createCreateAction(source, actorType, ctx));
                }
            }

            // Clear action if set is supported
            if (EsmRelationFeatureExtensions.isSetSupported(source, esmUtils)) {
                target.getActions().add(createClearAction(source, actorType, ctx));
            }

            // Add selector open page action if add is supported
            if (EsmRelationFeatureExtensions.isAddSupported(source, esmUtils)) {
                target.getActions().add(createAddSelectorOpenPageAction(source, actorType, ctx));
            }

            // Remove actions if remove is supported
            if (EsmRelationFeatureExtensions.isRemoveSupported(source, esmUtils)) {
                target.getActions().add(createRowRemoveAction(source, actorType, ctx));
                target.getActions().add(createBulkRemoveAction(source, actorType, ctx));
            }

            // Delete actions if delete is supported
            if (EsmRelationFeatureExtensions.isDeleteSupported(source)) {
                target.getActions().add(createRowDeleteAction(source, actorType, ctx));
                target.getActions().add(createBulkDeleteAction(source, actorType, ctx));
            }

            // Export action if supported
            if (esmUtils.isExportSupported(source)) {
                target.getActions().add(createExportAction(source, actorType, ctx));
            }

            // Row operations (row call actions)
            if (tot.getTable() != null) {
                String tableDiscriminatorId = actorType.getName() + "/(esm/" + IdExtensions.getId(tot.getTable()) + ")/TransferObjectTable";
                ClassType targetClassType = ctx.equivalent(tot, ClassType.class);

                for (TableOperation rowOperation : tot.getTable().getRowOperations()) {
                    OperationForm operationForm = rowOperation.getOperationForm();
                    if (operationForm == null) continue;

                    // Create row call action inline (mirrors ETL OperationFormTableRowCallAction rule)
                    Action rowCallAction = createRowCallAction(operationForm, source, id, tableDiscriminatorId, targetClassType, relationType, actorType, ctx);
                    target.getActions().add(rowCallAction);
                }

                // Table operations (bulk and non-bulk call actions)
                for (TableOperation tableOperation : tot.getTable().getTableOperations()) {
                    OperationForm operationForm = tableOperation.getOperationForm();
                    if (operationForm == null) continue;

                    if (tableOperation.isIsBulk()) {
                        // Create bulk call action inline (mirrors ETL OperationFormTableBulkCallAction rule)
                        Action bulkCallAction = createBulkCallAction(operationForm, source, id, tableDiscriminatorId, targetClassType, relationType, actorType, ctx);
                        target.getActions().add(bulkCallAction);
                    } else {
                        // Create table call action inline (mirrors ETL OperationFormTableTableCallAction rule)
                        Action tableCallAction = createTableCallAction(operationForm, source, id, tableDiscriminatorId, targetClassType, relationType, actorType, ctx);
                        target.getActions().add(tableCallAction);
                    }
                }
            }

            LOG.debug("Created RelationFeatureTable [{}] with {} actions", target.getName(), target.getActions().size());
            return target;
        };
    }

    // ==================== Action Rules ====================

    @TransformRule(name = RELATION_FEATURE_TABLE_BACK_ACTION, description = "Back action for table")
    @Lazy
    public TransformFunction<RelationFeature, Action> relationFeatureTableBackAction() {
        return (source, ctx) -> createBackAction(source, ctx.getAttribute("actorType"), ctx);
    }

    @TransformRule(name = RELATION_FEATURE_TABLE_FILTER_ACTION, description = "Filter action for table")
    @Lazy
    public TransformFunction<RelationFeature, Action> relationFeatureTableTableFilterAction() {
        return (source, ctx) -> createTableFilterAction(source, ctx.getAttribute("actorType"), ctx);
    }

    @TransformRule(name = RELATION_FEATURE_TABLE_REFRESH_ACTION, description = "Refresh action for table")
    @Lazy
    public TransformFunction<RelationFeature, Action> relationFeatureTableTableRefreshAction() {
        return (source, ctx) -> createTableRefreshAction(source, ctx.getAttribute("actorType"), ctx);
    }

    @TransformRule(name = RELATION_FEATURE_TABLE_CREATE_ACTION, description = "Create action for table")
    @Lazy
    public TransformFunction<RelationFeature, Action> relationFeatureTableCreateAction() {
        return (source, ctx) -> createCreateAction(source, ctx.getAttribute("actorType"), ctx);
    }

    @TransformRule(name = RELATION_FEATURE_TABLE_INLINE_CREATE_ROW_ACTION, description = "Inline create row action")
    @Lazy
    public TransformFunction<RelationFeature, Action> relationFeatureTableInlineCreateRowAction() {
        return (source, ctx) -> createInlineCreateRowAction(source, ctx.getAttribute("actorType"), ctx);
    }

    @TransformRule(name = RELATION_FEATURE_TABLE_CLEAR_ACTION, description = "Clear action for table")
    @Lazy
    public TransformFunction<RelationFeature, Action> relationFeatureTableClearAction() {
        return (source, ctx) -> createClearAction(source, ctx.getAttribute("actorType"), ctx);
    }

    @TransformRule(name = RELATION_FEATURE_TABLE_ROW_VIEW_ACTION, description = "Row view action")
    @Lazy
    public TransformFunction<RelationFeature, Action> relationFeatureTableRowViewAction() {
        return (source, ctx) -> createRowViewAction(source, ctx.getAttribute("actorType"), ctx);
    }

    @TransformRule(name = RELATION_FEATURE_TABLE_ROW_REMOVE_ACTION, description = "Row remove action")
    @Lazy
    public TransformFunction<RelationFeature, Action> relationFeatureTableRowRemoveAction() {
        return (source, ctx) -> createRowRemoveAction(source, ctx.getAttribute("actorType"), ctx);
    }

    @TransformRule(name = RELATION_FEATURE_TABLE_BULK_REMOVE_ACTION, description = "Bulk remove action")
    @Lazy
    public TransformFunction<RelationFeature, Action> relationFeatureTableBulkRemoveAction() {
        return (source, ctx) -> createBulkRemoveAction(source, ctx.getAttribute("actorType"), ctx);
    }

    @TransformRule(name = RELATION_FEATURE_TABLE_ROW_DELETE_ACTION, description = "Row delete action")
    @Lazy
    public TransformFunction<RelationFeature, Action> relationFeatureTableRowDeleteAction() {
        return (source, ctx) -> createRowDeleteAction(source, ctx.getAttribute("actorType"), ctx);
    }

    @TransformRule(name = RELATION_FEATURE_TABLE_BULK_DELETE_ACTION, description = "Bulk delete action")
    @Lazy
    public TransformFunction<RelationFeature, Action> relationFeatureTableBulkDeleteAction() {
        return (source, ctx) -> createBulkDeleteAction(source, ctx.getAttribute("actorType"), ctx);
    }

    @TransformRule(name = RELATION_FEATURE_TABLE_EXPORT_ACTION, description = "Export action")
    @Lazy
    public TransformFunction<RelationFeature, Action> relationFeatureTableExportAction() {
        return (source, ctx) -> createExportAction(source, ctx.getAttribute("actorType"), ctx);
    }

    @TransformRule(name = RELATION_FEATURE_TABLE_ADD_SELECTOR_OPEN_PAGE_ACTION, description = "Add selector open page action")
    @Lazy
    public TransformFunction<RelationFeature, Action> relationFeatureTableAddSelectorOpenPageAction() {
        return (source, ctx) -> createAddSelectorOpenPageAction(source, ctx.getAttribute("actorType"), ctx);
    }

    @TransformRule(name = RELATION_FEATURE_TABLE_SET_SELECTOR_OPEN_PAGE_ACTION, description = "Set selector open page action")
    @Lazy
    public TransformFunction<RelationFeature, Action> relationFeatureTableSetSelectorOpenPageAction() {
        return (source, ctx) -> createSetSelectorOpenPageAction(source, ctx.getAttribute("actorType"), ctx);
    }

    // ==================== Helper Methods ====================

    private Action createBackAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Back");
        action.setOwnerDataElement((RelationType) ctx.equivalent(source, RELATION_TYPE));

        // Use equivalentDiscriminated to get BackActionDefinition from target's Table
        hu.blackbelt.judo.meta.esm.structure.Class target = source.getTarget();
        if (target instanceof TransferObjectType) {
            TransferObjectType targetTot = (TransferObjectType) target;
            if (targetTot.getTable() != null) {
                BackActionDefinition actionDef = ctx.equivalentDiscriminated(targetTot.getTable(),
                    BackActionDefinition.class, TRANSFER_OBJECT_TABLE_BACK_ACTION_DEFINITION, null);
                if (actionDef != null) {
                    action.setActionDefinition(actionDef);
                }
            }
        }

        return action;
    }

    private Action createTableFilterAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Table::Filter");
        action.setOwnerDataElement((RelationType) ctx.equivalent(source, RELATION_TYPE));

        // Use equivalentDiscriminated to get FilterActionDefinition from target's Table
        hu.blackbelt.judo.meta.esm.structure.Class target = source.getTarget();
        if (target instanceof TransferObjectType) {
            TransferObjectType targetTot = (TransferObjectType) target;
            if (targetTot.getTable() != null) {
                FilterActionDefinition actionDef = ctx.equivalentDiscriminated(targetTot.getTable(),
                    FilterActionDefinition.class, TRANSFER_OBJECT_TABLE_TABLE_FILTER_ACTION_DEFINITION, null);
                if (actionDef != null) {
                    action.setActionDefinition(actionDef);
                }
            }
        }

        return action;
    }

    private Action createTableRefreshAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Table::Refresh");
        action.setOwnerDataElement((RelationType) ctx.equivalent(source, RELATION_TYPE));

        // Use equivalentDiscriminated to get RefreshActionDefinition from target's Table
        hu.blackbelt.judo.meta.esm.structure.Class target = source.getTarget();
        if (target instanceof TransferObjectType) {
            TransferObjectType targetTot = (TransferObjectType) target;
            if (targetTot.getTable() != null) {
                RefreshActionDefinition actionDef = ctx.equivalentDiscriminated(targetTot.getTable(),
                    RefreshActionDefinition.class, TRANSFER_OBJECT_TABLE_TABLE_REFRESH_ACTION_DEFINITION, null);
                if (actionDef != null) {
                    action.setActionDefinition(actionDef);
                }
            }
        }

        return action;
    }

    private Action createCreateAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Create::Open");
        action.setOwnerDataElement((RelationType) ctx.equivalent(source, RELATION_TYPE));

        // Reference shared ActionDefinition from TransferObjectTable
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        if (tot.getTable() != null) {
            OpenCreateFormActionDefinition actionDef = ctx.equivalentDiscriminated(tot.getTable(),
                OpenCreateFormActionDefinition.class, TRANSFER_OBJECT_TABLE_CREATE_OPEN_ACTION_DEFINITION, null);
            if (actionDef != null) {
                action.setActionDefinition(actionDef);
            }
        }

        return action;
    }

    private Action createInlineCreateRowAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Inline::Create::Row");
        action.setOwnerDataElement((RelationType) ctx.equivalent(source, RELATION_TYPE));

        // Reference shared ActionDefinition from TransferObjectTable
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        if (tot.getTable() != null) {
            InlineCreateRowActionDefinition actionDef = ctx.equivalentDiscriminated(tot.getTable(),
                InlineCreateRowActionDefinition.class, TRANSFER_OBJECT_TABLE_INLINE_CREATE_ROW_ACTION_DEFINITION, null);
            if (actionDef != null) {
                action.setActionDefinition(actionDef);
            }
        }

        return action;
    }

    private Action createClearAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Clear");
        RelationType relationType = (RelationType) ctx.equivalent(source, RELATION_TYPE);
        action.setOwnerDataElement(relationType);
        action.setTargetDataElement(relationType);

        // Reference shared ActionDefinition from TransferObjectTable
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        if (tot.getTable() != null) {
            ClearActionDefinition actionDef = ctx.equivalentDiscriminated(tot.getTable(),
                ClearActionDefinition.class, TRANSFER_OBJECT_TABLE_CLEAR_ACTION_DEFINITION, null);
            if (actionDef != null) {
                action.setActionDefinition(actionDef);
            }
        }

        return action;
    }

    private Action createRowViewAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmRelationFeatureExtensions.fqName(source) + "::View");
        action.setOwnerDataElement((RelationType) ctx.equivalent(source, RELATION_TYPE));

        // Reference shared ActionDefinition from TransferObjectTable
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

    private Action createRowRemoveAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Remove");
        RelationType relationType = (RelationType) ctx.equivalent(source, RELATION_TYPE);
        action.setOwnerDataElement(relationType);
        action.setTargetDataElement(relationType);

        // Reference shared ActionDefinition from TransferObjectTable
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        if (tot.getTable() != null) {
            RemoveActionDefinition actionDef = ctx.equivalentDiscriminated(tot.getTable(),
                RemoveActionDefinition.class, TRANSFER_OBJECT_TABLE_ROW_REMOVE_ACTION_DEFINITION, null);
            if (actionDef != null) {
                action.setActionDefinition(actionDef);
            }
        }

        return action;
    }

    private Action createBulkRemoveAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmRelationFeatureExtensions.fqName(source) + "::BulkRemove");
        RelationType relationType = (RelationType) ctx.equivalent(source, RELATION_TYPE);
        action.setOwnerDataElement(relationType);
        action.setTargetDataElement(relationType);

        // Reference shared ActionDefinition from TransferObjectTable
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        if (tot.getTable() != null) {
            BulkRemoveActionDefinition actionDef = ctx.equivalentDiscriminated(tot.getTable(),
                BulkRemoveActionDefinition.class, TRANSFER_OBJECT_TABLE_BULK_REMOVE_ACTION_DEFINITION, null);
            if (actionDef != null) {
                action.setActionDefinition(actionDef);
            }
        }

        return action;
    }

    private Action createRowDeleteAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmRelationFeatureExtensions.fqName(source) + "::RowDelete");
        action.setOwnerDataElement((RelationType) ctx.equivalent(source, RELATION_TYPE));

        // Reference shared ActionDefinition from TransferObjectTable
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        if (tot.getTable() != null) {
            DeleteActionDefinition actionDef = ctx.equivalentDiscriminated(tot.getTable(),
                DeleteActionDefinition.class, TRANSFER_OBJECT_TABLE_ROW_DELETE_ACTION_DEFINITION, null);
            if (actionDef != null) {
                action.setActionDefinition(actionDef);
            }
        }

        return action;
    }

    private Action createBulkDeleteAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmRelationFeatureExtensions.fqName(source) + "::BulkDelete");
        action.setOwnerDataElement((RelationType) ctx.equivalent(source, RELATION_TYPE));

        // Reference shared ActionDefinition from TransferObjectTable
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

    private Action createExportAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Export");
        action.setOwnerDataElement((RelationType) ctx.equivalent(source, RELATION_TYPE));

        // Reference shared ActionDefinition from TransferObjectTable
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

    private Action createAddSelectorOpenPageAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Add::Open");
        RelationType relationType = (RelationType) ctx.equivalent(source, RELATION_TYPE);
        action.setOwnerDataElement(relationType);
        action.setTargetDataElement(relationType);

        // Reference shared ActionDefinition from TransferObjectTable
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        if (tot.getTable() != null) {
            OpenPageActionDefinition actionDef = ctx.equivalentDiscriminated(tot.getTable(),
                OpenPageActionDefinition.class, TRANSFER_OBJECT_TABLE_ADD_SELECTOR_OPEN_PAGE_ACTION_DEFINITION, null);
            if (actionDef != null) {
                action.setActionDefinition(actionDef);
            }
        }

        // Set targetPageDefinition on Action to trigger the lazy page creation
        PageDefinition addSelectorPage = ctx.equivalentDiscriminated(source, PageDefinition.class,
            RELATION_FEATURE_TABLE_ADD_SELECTOR_PAGE_DEFINITION, null);
        if (addSelectorPage != null) {
            action.setTargetPageDefinition(addSelectorPage);
        }

        return action;
    }

    private Action createSetSelectorOpenPageAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Set::Open");
        RelationType relationType = (RelationType) ctx.equivalent(source, RELATION_TYPE);
        action.setOwnerDataElement(relationType);
        action.setTargetDataElement(relationType);

        // Create OpenPageActionDefinition inline for set selector
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        OpenPageActionDefinition actionDef = ctx.createTarget(OpenPageActionDefinition.class);
        actionDef.setName(EsmRelationFeatureExtensions.fqName(source) + "::Set::Open");
        ClassType classType = ctx.equivalent(tot, ClassType.class);
        actionDef.setTargetType(classType);
        action.setActionDefinition(actionDef);

        return action;
    }

    private RelationType mapRelationType(RelationFeature source, ClassType containerClassType,
            ActorType actorType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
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
        // (because CloneRelationType has a guard checking for exposed relations)
        // DO NOT create RelationType inline - this would bypass guards
        return (RelationType) ctx.equivalent(source, RELATION_TYPE);
    }

    // ==================== Operation Call Action Helpers ====================

    /**
     * Get action definition for table row operation.
     * Mirrors operationForm.getActionDefinitionForTableRow(discriminatorId) from operation.eol.
     */
    private hu.blackbelt.judo.meta.ui.ActionDefinition getActionDefinitionForTableRow(OperationForm operationForm,
            String discriminatorId, ClassType targetClassType, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Operation op = getOperationMember(operationForm);
        String operationFormName = operationForm.getName();

        if (op != null && op.getInput() != null) {
            if (hasSelectorInput(op)) {
                // OpenOperationInputSelectorActionDefinition for mapped input
                OpenOperationInputSelectorActionDefinition actionDef = ctx.equivalentDiscriminated(operationForm,
                        OpenOperationInputSelectorActionDefinition.class, "OperationFormTableRowCallSelectorActionDefinition", discriminatorId);
                if (actionDef == null) {
                    actionDef = ctx.createTarget(OpenOperationInputSelectorActionDefinition.class);
                    actionDef.setName(operationFormName + "::RowCallSelectorDef");
                    actionDef.setTargetType(targetClassType);
                }
                return actionDef;
            } else {
                // OpenOperationInputFormActionDefinition for unmapped input
                OpenOperationInputFormActionDefinition actionDef = ctx.equivalentDiscriminated(operationForm,
                        OpenOperationInputFormActionDefinition.class, "OperationFormTableRowCallFormActionDefinition", discriminatorId);
                if (actionDef == null) {
                    actionDef = ctx.createTarget(OpenOperationInputFormActionDefinition.class);
                    actionDef.setName(operationFormName + "::RowCallFormDef");
                    actionDef.setTargetType(targetClassType);
                }
                return actionDef;
            }
        } else {
            // ParameterlessCallOperationActionDefinition
            ParameterlessCallOperationActionDefinition actionDef = ctx.equivalentDiscriminated(operationForm,
                    ParameterlessCallOperationActionDefinition.class, "OperationFormTableRowCallActionDefinition", discriminatorId);
            if (actionDef == null) {
                actionDef = ctx.createTarget(ParameterlessCallOperationActionDefinition.class);
                actionDef.setName(operationFormName + "::RowCallDef");
                actionDef.setTargetType(targetClassType);
                if (op != null) {
                    OperationType opType = mapOperationType(op, targetClassType, actorType, ctx);
                    actionDef.setOperation(opType);
                }
            }
            return actionDef;
        }
    }

    /**
     * Get action definition for non-bulk table operation.
     * Mirrors operationForm.getActionDefinitionForTableNonBulk(discriminatorId) from operation.eol.
     */
    private hu.blackbelt.judo.meta.ui.ActionDefinition getActionDefinitionForTableNonBulk(OperationForm operationForm,
            String discriminatorId, ClassType targetClassType, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Operation op = getOperationMember(operationForm);
        String operationFormName = operationForm.getName();

        if (op != null && op.getInput() != null) {
            if (hasSelectorInput(op)) {
                // OpenOperationInputSelectorActionDefinition for mapped input
                OpenOperationInputSelectorActionDefinition actionDef = ctx.equivalentDiscriminated(operationForm,
                        OpenOperationInputSelectorActionDefinition.class, "OperationFormTableNonBulkMappedInputCallSelectorOpenPageActionDefinition", discriminatorId);
                if (actionDef == null) {
                    actionDef = ctx.createTarget(OpenOperationInputSelectorActionDefinition.class);
                    actionDef.setName(operationFormName + "::TableNonBulkSelectorDef");
                    actionDef.setTargetType(targetClassType);
                }
                return actionDef;
            } else {
                // OpenOperationInputFormActionDefinition for unmapped input
                OpenOperationInputFormActionDefinition actionDef = ctx.equivalentDiscriminated(operationForm,
                        OpenOperationInputFormActionDefinition.class, "OperationFormTableNonBulkOpenPageUnmappedInputActionDefinition", discriminatorId);
                if (actionDef == null) {
                    actionDef = ctx.createTarget(OpenOperationInputFormActionDefinition.class);
                    actionDef.setName(operationFormName + "::TableNonBulkFormDef");
                    actionDef.setTargetType(targetClassType);
                }
                return actionDef;
            }
        } else {
            // ParameterlessCallOperationActionDefinition
            ParameterlessCallOperationActionDefinition actionDef = ctx.equivalentDiscriminated(operationForm,
                    ParameterlessCallOperationActionDefinition.class, "OperationFormTableNonBulkCallActionDefinition", discriminatorId);
            if (actionDef == null) {
                actionDef = ctx.createTarget(ParameterlessCallOperationActionDefinition.class);
                actionDef.setName(operationFormName + "::TableNonBulkCallDef");
                actionDef.setTargetType(targetClassType);
                if (op != null) {
                    OperationType opType = mapOperationType(op, targetClassType, actorType, ctx);
                    actionDef.setOperation(opType);
                }
            }
            return actionDef;
        }
    }

    // ==================== Operation Mapping Helpers ====================

    /**
     * Get the operation member from operation reference.
     */
    private Operation getOperationMember(OperationForm source) {
        if (source.getOperationReference() != null) {
            return source.getOperationReference().getMember();
        }
        return null;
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

    /**
     * Map ESM Operation to UI OperationType.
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
        OperationType opType = ctx.createTarget(OperationType.class);
        opType.setName(op.getName());

        // Add to owner class operations if owner class is provided
        if (ownerClass != null && !ownerClass.getOperations().contains(opType)) {
            ownerClass.getOperations().add(opType);
        }

        return opType;
    }

    // ==================== Row/Table Operation Action Creation ====================

    /**
     * Create Action for row operation.
     * Mirrors ETL OperationFormTableRowCallAction rule.
     */
    private Action createRowCallAction(OperationForm operationForm, RelationFeature source, String pageId, String tableDiscriminatorId,
            ClassType targetClassType, RelationType ownerRelationType, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {

        // Use equivalentDiscriminated to get cached Action from @Detached lazy rule
        // This implements ETL's mutable cached action pattern - same Action returned for same discriminator
        // ETL: operationForm.equivalentDiscriminated("OperationFormTableRowCallAction", id)
        Action action = ctx.equivalentDiscriminated(operationForm, Action.class, "OperationFormTableRowCallAction", pageId);

        // Set action definition
        action.setActionDefinition(getActionDefinitionForTableRow(operationForm, tableDiscriminatorId, targetClassType, actorType, ctx));

        // Set targetDataElement from operation
        Operation op = getOperationMember(operationForm);
        if (op != null) {
            OperationType opType = mapOperationType(op, targetClassType, actorType, ctx);
            action.setTargetDataElement(opType);
        }

        // Set ownerDataElement
        action.setOwnerDataElement(ownerRelationType);

        // Set targetPageDefinition based on input/output parameters
        if (EsmOperationFormExtensions.hasInputParameter(operationForm)) {
            if (EsmOperationFormExtensions.hasSelectorInput(operationForm)) {
                // Mapped input - use selector page
                PageDefinition selectorPage = ctx.equivalentDiscriminated(operationForm, PageDefinition.class,
                    "OperationFormMappedInputSelectorCallOperationPageDefinition", null);
                action.setTargetPageDefinition(selectorPage);
            } else {
                // Unmapped input - use form page
                PageDefinition formPage = ctx.equivalentDiscriminated(operationForm, PageDefinition.class,
                    "OperationUnmappedInputPageDefinition", null);
                action.setTargetPageDefinition(formPage);
            }
        } else if (EsmOperationFormExtensions.hasOutputParameter(operationForm)) {
            // Output only - use output page
            PageDefinition outputPage = ctx.equivalentDiscriminated(operationForm, PageDefinition.class,
                "OperationOutputPageDefinition", null);
            action.setTargetPageDefinition(outputPage);
        }

        LOG.debug("Created RowCallAction for: {}", operationForm.getName());
        return action;
    }

    /**
     * Create Action for bulk table operation.
     * Mirrors ETL OperationFormTableBulkCallAction rule.
     */
    private Action createBulkCallAction(OperationForm operationForm, RelationFeature source, String pageId, String tableDiscriminatorId,
            ClassType targetClassType, RelationType ownerRelationType, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {

        // Use equivalentDiscriminated to get cached Action from @Detached lazy rule
        // This implements ETL's mutable cached action pattern - same Action returned for same discriminator
        // ETL: operationForm.equivalentDiscriminated("OperationFormTableBulkCallAction", id)
        Action action = ctx.equivalentDiscriminated(operationForm, Action.class, "OperationFormTableBulkCallAction", pageId);

        // Set action definition - BulkCallOperationActionDefinition
        BulkCallOperationActionDefinition actionDef = ctx.equivalentDiscriminated(operationForm,
                BulkCallOperationActionDefinition.class, "OperationFormTableBulkCallActionDefinition", tableDiscriminatorId);
        if (actionDef == null) {
            actionDef = ctx.createTarget(BulkCallOperationActionDefinition.class);
            actionDef.setName(EsmVisualElementExtensions.fqName(operationForm) + "::Bulk");
            actionDef.setIsBulk(true);
            actionDef.setTargetType(targetClassType);

            Operation op = getOperationMember(operationForm);
            if (op != null) {
                OperationType opType = mapOperationType(op, targetClassType, actorType, ctx);
                actionDef.setOperation(opType);
            }
        }
        action.setActionDefinition(actionDef);

        // Set targetDataElement from operation
        Operation op = getOperationMember(operationForm);
        if (op != null) {
            OperationType opType = mapOperationType(op, targetClassType, actorType, ctx);
            action.setTargetDataElement(opType);
        }

        // Set ownerDataElement
        action.setOwnerDataElement(ownerRelationType);

        LOG.debug("Created BulkCallAction for: {}", operationForm.getName());
        return action;
    }

    /**
     * Create Action for non-bulk table operation.
     * Mirrors ETL OperationFormTableTableCallAction rule.
     */
    private Action createTableCallAction(OperationForm operationForm, RelationFeature source, String pageId, String tableDiscriminatorId,
            ClassType targetClassType, RelationType ownerRelationType, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {

        // Use equivalentDiscriminated to get cached Action from @Detached lazy rule
        // This implements ETL's mutable cached action pattern - same Action returned for same discriminator
        // ETL: operationForm.equivalentDiscriminated("OperationFormTableTableCallAction", id)
        Action action = ctx.equivalentDiscriminated(operationForm, Action.class, "OperationFormTableTableCallAction", pageId);

        // Set action definition for non-bulk
        action.setActionDefinition(getActionDefinitionForTableNonBulk(operationForm, tableDiscriminatorId, targetClassType, actorType, ctx));

        // Set targetDataElement from operation
        Operation op = getOperationMember(operationForm);
        if (op != null) {
            OperationType opType = mapOperationType(op, targetClassType, actorType, ctx);
            action.setTargetDataElement(opType);
        }

        // Set ownerDataElement
        action.setOwnerDataElement(ownerRelationType);

        // Set targetPageDefinition based on input/output parameters
        if (EsmOperationFormExtensions.hasInputParameter(operationForm)) {
            if (EsmOperationFormExtensions.hasSelectorInput(operationForm)) {
                // Mapped input - use selector page
                PageDefinition selectorPage = ctx.equivalentDiscriminated(operationForm, PageDefinition.class,
                    "OperationFormMappedInputSelectorCallOperationPageDefinition", null);
                action.setTargetPageDefinition(selectorPage);
            } else {
                // Unmapped input - use form page
                PageDefinition formPage = ctx.equivalentDiscriminated(operationForm, PageDefinition.class,
                    "OperationUnmappedInputPageDefinition", null);
                action.setTargetPageDefinition(formPage);
            }
        } else if (EsmOperationFormExtensions.hasOutputParameter(operationForm)) {
            // Output only - use output page
            PageDefinition outputPage = ctx.equivalentDiscriminated(operationForm, PageDefinition.class,
                "OperationOutputPageDefinition", null);
            action.setTargetPageDefinition(outputPage);
        }

        LOG.debug("Created TableCallAction for: {}", operationForm.getName());
        return action;
    }
}
