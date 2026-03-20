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
import hu.blackbelt.judo.meta.esm.structure.ReferenceTypedElement;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;
import hu.blackbelt.judo.meta.ui.Action;
import hu.blackbelt.judo.meta.ui.UiFactory;
import hu.blackbelt.judo.meta.ui.ActionDefinition;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.InputFormCallOperationActionDefinition;
import hu.blackbelt.judo.meta.ui.OpenOperationInputFormActionDefinition;
import hu.blackbelt.judo.meta.ui.BackActionDefinition;
import hu.blackbelt.judo.meta.ui.CancelActionDefinition;
import hu.blackbelt.judo.meta.ui.DeleteActionDefinition;
import hu.blackbelt.judo.meta.ui.Flex;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.meta.ui.PageContainerType;
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.meta.ui.RefreshActionDefinition;
import hu.blackbelt.judo.meta.ui.UpdateActionDefinition;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.DataElement;
import hu.blackbelt.judo.meta.ui.data.OperationType;
import hu.blackbelt.judo.meta.ui.data.RelationType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmAccessExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmClassExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmContainerExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmOperationFormExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmRelationFeatureExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmReferenceTypedElementExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmTabularReferenceFieldExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmVisualElementExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.TabularReferenceFieldActionUtils;
import hu.blackbelt.judo.zeta.annotation.Greedy;
import hu.blackbelt.judo.zeta.annotation.Guard;
import hu.blackbelt.judo.zeta.annotation.Lazy;
import hu.blackbelt.judo.zeta.annotation.TransformRule;
import hu.blackbelt.judo.zeta.annotation.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Set;

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.*;

/**
 * Transformation rules for ESM Access to UI PageDefinition (View).
 *
 * <p>ETL Source: transformations/ui/modules/accesspoint/accessView.etl</p>
 */
@TransformationContext(
    source = Access.class,
    target = PageDefinition.class
)
public class AccessViewTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(AccessViewTransformations.class);

    public AccessViewTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Access View Page Definition ====================

    @TransformRule(
        name = ACCESS_VIEW_PAGE_DEFINITION,
        description = "Transform ESM Access to UI PageDefinition (View)"
    )
    @Greedy
    @Guard(method = "accessViewGuard")
    public TransformFunction<Access, PageDefinition> accessViewPageDefinition() {
        return (source, ctx) -> {
            LOG.debug("accessViewPageDefinition: ENTER for {} - creating PageDefinition", source.getName());
            ActorType actorType = ctx.getAttribute("actorType");

            PageDefinition target = ctx.createTarget(PageDefinition.class, source, ACCESS_VIEW_PAGE_DEFINITION);

            String id = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/AccessViewPageDefinition";
            target.setName(EsmAccessExtensions.fqName(source) + "::AccessViewPage");

            // Set container from view - ETL: t.container = s.target.view.equivalent("TransferObjectViewPageContainer")
            TransferObjectType targetType = (TransferObjectType) source.getTarget();
            PageContainer container = ctx.equivalent(targetType.getView(), TRANSFER_OBJECT_VIEW_PAGE_CONTAINER);
            target.setContainer(container);

            // Note: No need for viewContainerMap - use ctx.equivalent() to get the PageContainer

            // Set data element - use named equivalent for Access
            RelationType dataElement = (RelationType) ctx.equivalent(source, ACCESS);
            target.setDataElement(dataElement);

            // Add to application pages
            Application application = ctx.equivalent(actorType, APPLICATION);
            if (application != null) {
                application.getPages().add(target);
            }

            // Add back action - use ctx.equivalent() to invoke @Lazy rule
            Action backAction = ctx.equivalent(source, ACCESS_VIEW_BACK_ACTION);
            if (backAction != null) {
                target.getActions().add(backAction);
            }

            // Add refresh action if supported
            if (isRefreshSupported(source)) {
                Action refreshAction = ctx.equivalent(source, ACCESS_VIEW_REFRESH_ACTION);
                if (refreshAction != null) {
                    target.getActions().add(refreshAction);
                }
            }

            // Add update/cancel actions if supported
            if (isUpdateSupported(source)) {
                Action cancelAction = ctx.equivalent(source, ACCESS_VIEW_CANCEL_ACTION);
                if (cancelAction != null) {
                    target.getActions().add(cancelAction);
                }
                Action updateAction = ctx.equivalent(source, ACCESS_VIEW_UPDATE_ACTION);
                if (updateAction != null) {
                    target.getActions().add(updateAction);
                }
            }

            // Add delete action if supported
            if (isDeleteSupported(source)) {
                Action deleteAction = ctx.equivalent(source, ACCESS_VIEW_DELETE_ACTION);
                if (deleteAction != null) {
                    target.getActions().add(deleteAction);
                }
            }

            // Set dialog properties
            TransferObjectType tot = (TransferObjectType) source.getTarget();
            if (tot.getView() != null) {
                target.setOpenInDialog(tot.getView().isOpenInDialog());
                if (tot.getView().getDialogSize() != null) {
                    target.setDialogSize(hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmDialogSizeExtensions.asUiDialogSize(tot.getView().getDialogSize()));
                }
                if (tot.getView().isGenerateActionsHook()) {
                    target.setGenerateActionsHook(true);
                }
            }

            // Set dashboard flag - only for non-collection accesses with dashboard annotation
            boolean isDashboard = source.getAppliedAnnotations().stream()
                .anyMatch(a -> "dashboard".equals(a.getName()))
                && source.getUpper() != -1;
            target.setDashboard(isDashboard);

            // Set profile page if access has profile annotation
            if (hasProfile(source) && application != null) {
                application.setProfilePage(target);
            }

            // Add operation form actions (for each operationForm in targetView.getAllOperationForms())
            EsmUtils esmUtils = ctx.getAttribute("esmUtils");
            for (OperationForm operationForm : EsmContainerExtensions.getAllOperationForms(tot.getView())) {
                Action operationCallAction = createOperationFormCallAction(operationForm, source, actorType, id, ctx);
                if (operationCallAction != null) {
                    target.getActions().add(operationCallAction);
                }
            }

            // Add tabular reference field actions (calculateActions and calculateReferencedRelationTableAndRowActions)
            RelationType accessDataElement = (RelationType) ctx.equivalent(source, ACCESS);
            for (TabularReferenceField tabularReferenceField : EsmContainerExtensions.getAllTabularReferenceFields(tot.getView())) {
                if (EsmTabularReferenceFieldExtensions.isAvailable(tabularReferenceField)) {
                    List<Action> tabularActions = calculateTabularReferenceFieldActions(tabularReferenceField, source, actorType, id, esmUtils, false, ctx);
                    target.getActions().addAll(tabularActions);
                    // Add row/table operation call actions
                    List<Action> rowTableActions = TabularReferenceFieldActionUtils.calculateReferencedRelationTableAndRowActions(
                        tabularReferenceField, accessDataElement, actorType, id, ctx);
                    target.getActions().addAll(rowTableActions);
                }
            }

            LOG.debug("AccessViewPageDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Back Action ====================

    @TransformRule(
        name = ACCESS_VIEW_BACK_ACTION,
        description = "Transform ESM Access to UI Back Action"
    )
    @Lazy
    @Greedy
    @Guard(method = "accessViewGuard")
    public TransformFunction<Access, Action> accessViewBackAction() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Action target = ctx.createTarget(Action.class, source, ACCESS_VIEW_BACK_ACTION);

            target.setName(fqName(source) + "::Back");

            // Set owner data element - use named equivalent for Access
            RelationType ownerDataElement = (RelationType) ctx.equivalent(source, ACCESS);
            target.setOwnerDataElement(ownerDataElement);

            // Set action definition - use named lookup for TransferObjectView ActionDefinition
            TransferObjectType tot = (TransferObjectType) source.getTarget();
            BackActionDefinition actionDef = ctx.equivalent(tot.getView(), TRANSFER_OBJECT_VIEW_BACK_ACTION_DEFINITION);
            target.setActionDefinition(actionDef);

            LOG.debug("AccessViewBackAction: {}", target.getName());
            return target;
        };
    }

    // ==================== Refresh Action ====================

    @TransformRule(
        name = ACCESS_VIEW_REFRESH_ACTION,
        description = "Transform ESM Access to UI Refresh Action"
    )
    @Lazy
    @Greedy
    @Guard(method = "accessViewGuard")
    public TransformFunction<Access, Action> accessViewRefreshAction() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Action target = ctx.createTarget(Action.class, source, ACCESS_VIEW_REFRESH_ACTION);

            target.setName(fqName(source) + "::Refresh");

            // Set owner data element - use named equivalent for Access
            RelationType ownerDataElement = (RelationType) ctx.equivalent(source, ACCESS);
            target.setOwnerDataElement(ownerDataElement);

            // Set action definition - use named lookup for TransferObjectView ActionDefinition
            TransferObjectType tot = (TransferObjectType) source.getTarget();
            RefreshActionDefinition actionDef = ctx.equivalent(tot.getView(), TRANSFER_OBJECT_VIEW_REFRESH_ACTION_DEFINITION);
            target.setActionDefinition(actionDef);

            LOG.debug("AccessViewRefreshAction: {}", target.getName());
            return target;
        };
    }

    // ==================== Update Action ====================

    @TransformRule(
        name = ACCESS_VIEW_UPDATE_ACTION,
        description = "Transform ESM Access to UI Update Action"
    )
    @Lazy
    @Greedy
    @Guard(method = "accessViewGuard")
    public TransformFunction<Access, Action> accessViewUpdateAction() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Action target = ctx.createTarget(Action.class, source, ACCESS_VIEW_UPDATE_ACTION);

            target.setName(fqName(source) + "::Update");

            // Set owner data element - use named equivalent for Access
            RelationType ownerDataElement = (RelationType) ctx.equivalent(source, ACCESS);
            target.setOwnerDataElement(ownerDataElement);

            // Set action definition - use named lookup for TransferObjectView ActionDefinition
            TransferObjectType tot = (TransferObjectType) source.getTarget();
            UpdateActionDefinition actionDef = ctx.equivalent(tot.getView(), TRANSFER_OBJECT_VIEW_UPDATE_ACTION_DEFINITION);
            target.setActionDefinition(actionDef);

            LOG.debug("AccessViewUpdateAction: {}", target.getName());
            return target;
        };
    }

    // ==================== Cancel Action ====================

    @TransformRule(
        name = ACCESS_VIEW_CANCEL_ACTION,
        description = "Transform ESM Access to UI Cancel Action"
    )
    @Lazy
    @Greedy
    @Guard(method = "accessViewGuard")
    public TransformFunction<Access, Action> accessViewCancelAction() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Action target = ctx.createTarget(Action.class, source, ACCESS_VIEW_CANCEL_ACTION);

            target.setName(fqName(source) + "::Cancel");

            // Set owner data element - use named equivalent for Access
            RelationType ownerDataElement = (RelationType) ctx.equivalent(source, ACCESS);
            target.setOwnerDataElement(ownerDataElement);

            // Set action definition - use named lookup for TransferObjectView ActionDefinition
            TransferObjectType tot = (TransferObjectType) source.getTarget();
            CancelActionDefinition actionDef = ctx.equivalent(tot.getView(), TRANSFER_OBJECT_VIEW_CANCEL_ACTION_DEFINITION);
            target.setActionDefinition(actionDef);

            LOG.debug("AccessViewCancelAction: {}", target.getName());
            return target;
        };
    }

    // ==================== Delete Action ====================

    @TransformRule(
        name = ACCESS_VIEW_DELETE_ACTION,
        description = "Transform ESM Access to UI Delete Action"
    )
    @Lazy
    @Greedy
    @Guard(method = "accessViewGuard")
    public TransformFunction<Access, Action> accessViewDeleteAction() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Action target = ctx.createTarget(Action.class, source, ACCESS_VIEW_DELETE_ACTION);

            target.setName(fqName(source) + "::Delete");

            // Set owner data element - use named equivalent for Access
            RelationType ownerDataElement = (RelationType) ctx.equivalent(source, ACCESS);
            target.setOwnerDataElement(ownerDataElement);

            // Set action definition - use named lookup for TransferObjectView ActionDefinition
            TransferObjectType tot = (TransferObjectType) source.getTarget();
            DeleteActionDefinition actionDef = ctx.equivalent(tot.getView(), TRANSFER_OBJECT_VIEW_DELETE_ACTION_DEFINITION);
            target.setActionDefinition(actionDef);

            LOG.debug("AccessViewDeleteAction: {}", target.getName());
            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean accessViewGuard(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof Access)) {
            return false;
        }
        Access source = (Access) eObject;
        ActorType actorType = ctx.getAttribute("actorType");

        // Check if target has a view defined
        if (!(source.getTarget() instanceof TransferObjectType)) {
            LOG.debug("accessViewGuard: {} - target not TransferObjectType", source.getName());
            return false;
        }
        TransferObjectType targetType = (TransferObjectType) source.getTarget();
        if (!EsmClassExtensions.isViewDefined(targetType)) {
            LOG.debug("accessViewGuard: {} - view not defined on {}", source.getName(), targetType.getName());
            return false;
        }

        // Check if access is exposed by the actor type (use pre-computed set from context)
        Set<Object> exposedRelations = ctx.getAttribute("exposedRelations");
        boolean isExposed = exposedRelations != null && exposedRelations.contains(source);
        if (isExposed) {
            LOG.debug("accessViewGuard: {} - PASSED", source.getName());
        }
        return isExposed;
    }

    // ==================== Helper Methods ====================

    private String fqName(Access access) {
        return EsmAccessExtensions.fqName(access);
    }

    private boolean isRefreshSupported(Access access) {
        return access.getTarget() instanceof TransferObjectType
                && ((TransferObjectType) access.getTarget()).getMapping() != null;
    }

    private boolean isUpdateSupported(Access access) {
        return access.getTarget() instanceof TransferObjectType
                && ((TransferObjectType) access.getTarget()).getMapping() != null
                && access.isUpdateAllowed();
    }

    private boolean isDeleteSupported(Access access) {
        return access.getTarget() instanceof TransferObjectType
                && ((TransferObjectType) access.getTarget()).getMapping() != null
                && access.isDeleteAllowed()
                && (access.getLower() < access.getUpper() || access.getUpper() == -1);
    }

    private boolean hasProfile(Access access) {
        return access.getAppliedAnnotations().stream()
            .anyMatch(a -> "profile".equals(a.getName()));
    }

    private Action createBackAction(Access source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, ACCESS_VIEW_BACK_ACTION);
        Action action = ctx.createTarget(Action.class, id);
        action.setName(fqName(source) + "::Back");

        RelationType ownerDataElement = (RelationType) ctx.equivalent(source, ACCESS);
        action.setOwnerDataElement(ownerDataElement);

        // Reference shared ActionDefinition from TransferObjectView
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        BackActionDefinition actionDef = (BackActionDefinition) ctx.equivalent(
            tot.getView(), TRANSFER_OBJECT_VIEW_BACK_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createRefreshAction(Access source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, ACCESS_VIEW_REFRESH_ACTION);
        Action action = ctx.createTarget(Action.class, id);
        action.setName(fqName(source) + "::Refresh");

        RelationType ownerDataElement = (RelationType) ctx.equivalent(source, ACCESS);
        action.setOwnerDataElement(ownerDataElement);

        // Reference shared ActionDefinition from TransferObjectView
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        RefreshActionDefinition actionDef = (RefreshActionDefinition) ctx.equivalent(
            tot.getView(), TRANSFER_OBJECT_VIEW_REFRESH_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createUpdateAction(Access source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, ACCESS_VIEW_UPDATE_ACTION);
        Action action = ctx.createTarget(Action.class, id);
        action.setName(fqName(source) + "::Update");

        RelationType ownerDataElement = (RelationType) ctx.equivalent(source, ACCESS);
        action.setOwnerDataElement(ownerDataElement);

        // Reference shared ActionDefinition from TransferObjectView
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        UpdateActionDefinition actionDef = (UpdateActionDefinition) ctx.equivalent(
            tot.getView(), TRANSFER_OBJECT_VIEW_UPDATE_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createCancelAction(Access source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, ACCESS_VIEW_CANCEL_ACTION);
        Action action = ctx.createTarget(Action.class, id);
        action.setName(fqName(source) + "::Cancel");

        RelationType ownerDataElement = (RelationType) ctx.equivalent(source, ACCESS);
        action.setOwnerDataElement(ownerDataElement);

        // Reference shared ActionDefinition from TransferObjectView
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        CancelActionDefinition actionDef = (CancelActionDefinition) ctx.equivalent(
            tot.getView(), TRANSFER_OBJECT_VIEW_CANCEL_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createDeleteAction(Access source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, ACCESS_VIEW_DELETE_ACTION);
        Action action = ctx.createTarget(Action.class, id);
        action.setName(fqName(source) + "::Delete");

        RelationType ownerDataElement = (RelationType) ctx.equivalent(source, ACCESS);
        action.setOwnerDataElement(ownerDataElement);

        // Reference shared ActionDefinition from TransferObjectView
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        DeleteActionDefinition actionDef = (DeleteActionDefinition) ctx.equivalent(
            tot.getView(), TRANSFER_OBJECT_VIEW_DELETE_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        return action;
    }

    // ==================== Action Definition Helpers ====================

    private BackActionDefinition createBackActionDefinition(TransferObjectType tot, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(tot, TRANSFER_OBJECT_VIEW_BACK_ACTION_DEFINITION);
        BackActionDefinition actionDef = ctx.createTarget(BackActionDefinition.class, id);
        actionDef.setName(tot.getName() + "::View::Back");
        return actionDef;
    }

    private RefreshActionDefinition createRefreshActionDefinition(TransferObjectType tot, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(tot, TRANSFER_OBJECT_VIEW_REFRESH_ACTION_DEFINITION);
        RefreshActionDefinition actionDef = ctx.createTarget(RefreshActionDefinition.class, id);
        actionDef.setName(tot.getName() + "::View::Refresh");
        return actionDef;
    }

    private UpdateActionDefinition createUpdateActionDefinition(TransferObjectType tot, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(tot, TRANSFER_OBJECT_VIEW_UPDATE_ACTION_DEFINITION);
        UpdateActionDefinition actionDef = ctx.createTarget(UpdateActionDefinition.class, id);
        actionDef.setName(tot.getName() + "::View::Update");

        // Set autoCloseOnSave if defined on the view
        if (tot.getView() != null && tot.getView().isAutoCloseOnSave()) {
            actionDef.setAutoCloseOnSave(true);
        }

        return actionDef;
    }

    private CancelActionDefinition createCancelActionDefinition(TransferObjectType tot, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(tot, TRANSFER_OBJECT_VIEW_CANCEL_ACTION_DEFINITION);
        CancelActionDefinition actionDef = ctx.createTarget(CancelActionDefinition.class, id);
        actionDef.setName(tot.getName() + "::View::Cancel");
        return actionDef;
    }

    private DeleteActionDefinition createDeleteActionDefinition(TransferObjectType tot, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(tot, TRANSFER_OBJECT_VIEW_DELETE_ACTION_DEFINITION);
        DeleteActionDefinition actionDef = ctx.createTarget(DeleteActionDefinition.class, id);
        actionDef.setName(tot.getName() + "::View::Delete");
        return actionDef;
    }

    // Note: createPageContainer() removed - use ctx.equivalent(view, TRANSFER_OBJECT_VIEW_PAGE_CONTAINER) instead
    // Note: createViewFlex() removed - use ctx.equivalent(view, TRANSFER_OBJECT_VIEW_VISUAL_ELEMENT) instead

    // ==================== Operation Form Call Action ====================

    /**
     * Create an operation form call action for a view.
     * Mirrors the ETL logic for operation forms in accessView.etl.
     */
    private Action createOperationFormCallAction(OperationForm operationForm, Access source, ActorType actorType,
            String discriminator, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // ETL: operationForm.equivalentDiscriminated("OperationFormCallAction", id)
        // Creates a discriminated clone from the lazy OperationFormCallAction rule
        Action action = ctx.equivalentDiscriminated(operationForm, Action.class, "OperationFormCallAction", discriminator);
        if (action == null) {
            LOG.debug("Skipping OperationFormCallAction - equivalentDiscriminated returned null for: {}", EsmVisualElementExtensions.fqName(operationForm));
            return null;
        }

        // ETL: operationCallAction.actionDefinition = operationForm.getActionDefinitionForView(operationForm.getDiscriminator())
        String operationFormDiscriminator = getOperationFormDiscriminator(operationForm, actorType);
        ActionDefinition actionDef = getActionDefinitionForView(operationForm, operationFormDiscriminator, ctx);
        if (actionDef != null) {
            action.setActionDefinition(actionDef);
        }

        // ETL: operationCallAction.ownerDataElement = s.equivalent("Access")
        RelationType ownerDataElement = (RelationType) ctx.equivalent(source, ACCESS);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: operationCallAction.targetDataElement = operationForm.getOperationReference().getMember().mapOperationType(...)
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        ClassType classType = ctx.equivalent(tot, CLASS_TYPE);
        Operation op = operationForm.getOperationReference() != null ? operationForm.getOperationReference().getMember() : null;
        if (op != null && classType != null) {
            OperationType opType = mapOperationType(op, classType, operationForm, ctx);
            action.setTargetDataElement(opType);
        }

        LOG.debug("Created OperationFormCallAction for view: {}", action.getName());
        return action;
    }

    /**
     * Get action definition for view - creates appropriate action definition based on input type.
     * Mirrors getActionDefinitionForView from operationForm.eol.
     *
     * ETL pattern:
     * - hasInputParameter() && hasSelectorInput(): equivalentDiscriminated("OperationFormMappedInputCallSelectorOpenPageActionDefinition", discriminatorId)
     * - hasInputParameter() && !hasSelectorInput(): equivalentDiscriminated("OperationFormOpenPageUnmappedInputActionDefinition", discriminatorId)
     * - !hasInputParameter(): equivalentDiscriminated("OperationFormViewCallActionDefinition", discriminatorId)
     */
    private ActionDefinition getActionDefinitionForView(OperationForm source, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (EsmOperationFormExtensions.hasInputParameter(source)) {
            if (EsmOperationFormExtensions.hasSelectorInput(source)) {
                // Selector input - get OpenOperationInputSelectorActionDefinition via equivalentDiscriminated
                // ETL: ret = self.equivalentDiscriminated("OperationFormMappedInputCallSelectorOpenPageActionDefinition", discriminatorId)
                hu.blackbelt.judo.meta.ui.OpenOperationInputSelectorActionDefinition actionDef =
                    ctx.equivalentDiscriminated(source, hu.blackbelt.judo.meta.ui.OpenOperationInputSelectorActionDefinition.class,
                        "OperationFormMappedInputCallSelectorOpenPageActionDefinition", discriminator);
                return actionDef;
            } else {
                // Form input - get OpenOperationInputFormActionDefinition via equivalentDiscriminated
                // ETL: ret = self.equivalentDiscriminated("OperationFormOpenPageUnmappedInputActionDefinition", discriminatorId)
                OpenOperationInputFormActionDefinition actionDef =
                    ctx.equivalentDiscriminated(source, OpenOperationInputFormActionDefinition.class,
                        "OperationFormOpenPageUnmappedInputActionDefinition", discriminator);
                // ETL: ret.formFor = self.equivalentDiscriminated("OperationFormCallActionDefinition", self.getReferrerDiscriminator())
                if (actionDef != null) {
                    String referrerDiscriminator = getReferrerDiscriminator(source, ctx);
                    if (referrerDiscriminator != null) {
                        try {
                            InputFormCallOperationActionDefinition formFor = ctx.equivalentDiscriminated(source,
                                InputFormCallOperationActionDefinition.class, "OperationFormCallActionDefinition", referrerDiscriminator);
                            if (formFor != null) {
                                actionDef.setFormFor(formFor);
                            }
                        } catch (Exception e) {
                            LOG.debug("Could not resolve formFor for OperationFormOpenPageUnmappedInputActionDefinition: {}", e.getMessage());
                        }
                    }
                }
                return actionDef;
            }
        } else {
            // No input - get ParameterlessCallOperationActionDefinition via equivalentDiscriminated
            // ETL: ret = self.equivalentDiscriminated("OperationFormViewCallActionDefinition", discriminatorId)
            hu.blackbelt.judo.meta.ui.ParameterlessCallOperationActionDefinition actionDef =
                ctx.equivalentDiscriminated(source, hu.blackbelt.judo.meta.ui.ParameterlessCallOperationActionDefinition.class,
                    OPERATION_FORM_VIEW_CALL_ACTION_DEFINITION, discriminator);
            if (actionDef == null) {
                LOG.debug("Skipping OperationFormCallAction - no OperationFormViewCallActionDefinition for: {}",
                    EsmVisualElementExtensions.fqName(source));
            }
            return actionDef;
        }
    }

    /**
     * Get the operationForm discriminator.
     * Mirrors getDiscriminator() / getOperationFormDiscriminator() from operationForm.eol.
     * Returns: actorType.name + "/(esm/" + operationForm.getId() + ")/OperationForm"
     */
    private String getOperationFormDiscriminator(OperationForm source, ActorType actorType) {
        return actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationForm";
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
            Operation op = source.getOperationReference().getMember();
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

    /**
     * Set targetPageDefinition based on input/output parameters.
     */
    private void setTargetPageDefinition(Action action, OperationForm source,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        try {
            if (EsmOperationFormExtensions.hasInputParameter(source)) {
                if (EsmOperationFormExtensions.hasSelectorInput(source)) {
                    // Selector page
                    PageDefinition selectorPage = ctx.equivalentDiscriminated(source, PageDefinition.class,
                        "OperationFormMappedInputSelectorCallOperationPageDefinition", null);
                    action.setTargetPageDefinition(selectorPage);
                } else {
                    // Form page
                    PageDefinition formPage = ctx.equivalentDiscriminated(source, PageDefinition.class,
                        "OperationUnmappedInputPageDefinition", null);
                    action.setTargetPageDefinition(formPage);
                }
            } else if (EsmOperationFormExtensions.hasOutputParameter(source)) {
                // Output page
                PageDefinition outputPage = ctx.equivalentDiscriminated(source, PageDefinition.class,
                    "OperationOutputPageDefinition", null);
                action.setTargetPageDefinition(outputPage);
            }
            // Note: for void operations (no input, no output), targetPageDefinition is left null.
            // ETL clone-from-base semantics propagate the output page's targetPageDefinition to all clones,
            // but this is handled in post-processing (propagateOutputPageTargetPageDefinitions).
        } catch (Exception e) {
            LOG.debug("Could not find target page for operation form: {}", EsmVisualElementExtensions.fqName(source));
        }
    }

    /**
     * Map operation to OperationType.
     */
    private OperationType mapOperationType(Operation op, ClassType classType, OperationForm operationForm,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (op == null) {
            return null;
        }

        // ETL: var originalClassType = self.eContainer.equivalent("ClassType");
        hu.blackbelt.judo.meta.esm.structure.Class originalContainer =
                (op.eContainer() instanceof hu.blackbelt.judo.meta.esm.structure.Class)
                    ? (hu.blackbelt.judo.meta.esm.structure.Class) op.eContainer() : null;
        ClassType originalClassType = originalContainer != null ? ctx.equivalent(originalContainer, CLASS_TYPE) : null;

        ClassType effectiveTarget = classType;

        // ETL: if form is a TableOperation row/bulk inside TabularReferenceField, reassign effectiveTarget
        if (operationForm != null
                && operationForm.eContainer() instanceof hu.blackbelt.judo.meta.esm.ui.TableOperation) {
            hu.blackbelt.judo.meta.esm.ui.TableOperation tableOp =
                    (hu.blackbelt.judo.meta.esm.ui.TableOperation) operationForm.eContainer();
            // Check if row operation by containment feature name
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

        // ETL: if effectiveTarget is null or same as original, look up in original
        if (effectiveTarget == null || effectiveTarget == originalClassType) {
            OperationType existing = null;
            if (originalClassType != null && originalClassType.getOperations() != null) {
                existing = originalClassType.getOperations().stream()
                        .filter(ot -> ot.getName().equals(op.getName()))
                        .findFirst().orElse(null);
            }
            if (existing == null) {
                try {
                    existing = ctx.equivalent(op, OPERATION_TYPE);
                } catch (Exception e) {
                    LOG.debug("Could not find OperationType equivalent for: {}", op.getName());
                }
            }
            return existing;
        }

        // Different class type - look up in effectiveTarget first
        OperationType existing = effectiveTarget.getOperations() != null
                ? effectiveTarget.getOperations().stream()
                    .filter(ot -> ot.getName().equals(op.getName()))
                    .findFirst().orElse(null)
                : null;
        if (existing != null) {
            return existing;
        }

        // Fall back to ctx.equivalent for the original OperationType
        try {
            return ctx.equivalent(op, OPERATION_TYPE);
        } catch (Exception e) {
            LOG.debug("Could not find OperationType equivalent for: {}", op.getName());
        }

        return null;
    }

    // ==================== Tabular Reference Field Actions ====================

    /**
     * Calculate all actions for a tabular reference field.
     * Mirrors calculateActions from tabularReferenceField.eol.
     */
    private List<Action> calculateTabularReferenceFieldActions(TabularReferenceField source, Access access,
            ActorType actorType, String discriminator, EsmUtils esmUtils, boolean isForm,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        java.util.List<Action> actionsToAdd = new java.util.ArrayList<>();

        if (!EsmTabularReferenceFieldExtensions.isAvailable(source)) {
            return actionsToAdd;
        }

        var relationFeature = source.getRelationFeature();
        ReferenceTypedElement relation = relationFeature != null ? relationFeature.getMember() : null;
        if (relation == null) {
            return actionsToAdd;
        }

        // Get target data element
        TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
        if (tot == null) {
            return actionsToAdd;
        }
        ClassType classType = ctx.equivalent(tot, CLASS_TYPE);
        RelationType targetDataElement = mapRelationType(relation, classType, ctx);

        // Get owner data element (the access) - use named equivalent for Access
        RelationType ownerDataElement = (RelationType) ctx.equivalent(access, ACCESS);

        RelationFeature relFeature = relation instanceof RelationFeature ? (RelationFeature) relation : null;

        boolean relationTargetActionsEnabled = !(isForm && !(targetDataElement != null
            && targetDataElement.getMemberType() == hu.blackbelt.judo.meta.ui.data.MemberType.STORED
            && targetDataElement.getRelationKind() == hu.blackbelt.judo.meta.ui.data.RelationKind.AGGREGATION));

        // Handle different tabular reference field types
        LOG.debug("calculateTabularReferenceFieldActions: source={} isButton={} upper={}", source.getName(), EsmTabularReferenceFieldExtensions.isButton(source), relation.getUpper());
        if (EsmTabularReferenceFieldExtensions.isButton(source) && !isForm) {
            // Button type actions
            actionsToAdd.add(createTabularReferenceFieldButtonOpenPageAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
            if (relation.getUpper() == 1) {
                actionsToAdd.add(createTabularReferenceFieldButtonPreFetchAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
            }
        } else if (!EsmTabularReferenceFieldExtensions.isButton(source) && relation.getUpper() == 1) {
            // Single-valued link actions
            TransferObjectType linkTargetTot = relation.getTarget() instanceof TransferObjectType ? (TransferObjectType) relation.getTarget() : null;

            if ((relationTargetActionsEnabled && EsmClassExtensions.isViewDefined(linkTargetTot)
                    && (relFeature == null || relFeature.getMemberType() != hu.blackbelt.judo.meta.esm.structure.MemberType.TRANSIENT)
                    && !isForm) || (relFeature != null && EsmRelationFeatureExtensions.isInlineCreateSupported(relFeature, esmUtils))) {
                Action linkViewAction = createTabularReferenceFieldLinkViewAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx);
                if (linkViewAction != null) {
                    actionsToAdd.add(linkViewAction);
                }
            }

            // Refresh action for association links
            // ETL: if (not isForm and relation.isRefreshSupported() and relation.relationKind == ASSOCIATION)
            if (!isForm && EsmReferenceTypedElementExtensions.isRefreshSupported(relation)
                    && relFeature != null && relFeature.getRelationKind() == hu.blackbelt.judo.meta.esm.structure.RelationKind.ASSOCIATION) {
                actionsToAdd.add(TabularReferenceFieldActionUtils.createTabularReferenceFieldLinkRefreshAction(
                    source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
            }

            // Create action for single-valued links
            if ((relationTargetActionsEnabled && esmUtils != null && EsmReferenceTypedElementExtensions.isCreateSupported(relation, esmUtils)
                    && linkTargetTot != null && EsmClassExtensions.isViewDefined(linkTargetTot))
                    || (relFeature != null && EsmRelationFeatureExtensions.isInlineCreateSupported(relFeature, esmUtils))) {
                actionsToAdd.add(createTabularReferenceFieldLinkCreateAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
            }

            if (relationTargetActionsEnabled && relFeature != null && EsmRelationFeatureExtensions.isDeleteSupported(relFeature)) {
                actionsToAdd.add(createTabularReferenceFieldLinkDeleteAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
            }

            if (relFeature != null && esmUtils != null && EsmRelationFeatureExtensions.isSetSupported(relFeature, esmUtils)) {
                actionsToAdd.add(createTabularReferenceFieldLinkAutocompleteSetAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
                Action setSelOpenPageAction = createTabularReferenceFieldLinkSetSelectorOpenPageAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx);
                actionsToAdd.add(setSelOpenPageAction);

                // ETL: Add Create::Open or InlineCreateRow to the setter page
                if (relationTargetActionsEnabled && esmUtils != null
                        && EsmReferenceTypedElementExtensions.isCreateSupported(relation, esmUtils) && !isForm) {
                    PageDefinition setterPage = setSelOpenPageAction.getTargetPageDefinition();
                    if (setterPage != null) {
                        // ETL uses equivalent() - last caller's ownerDataElement wins. Update existing action if present.
                        String expectedName = hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmVisualElementExtensions.fqName(source) + "::Table::Create::Open";
                        String expectedInlineName = hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmVisualElementExtensions.fqName(source) + "::Inline::Create::Row";
                        Action existingAction = setterPage.getActions().stream()
                                .filter(a -> expectedName.equals(a.getName()) || expectedInlineName.equals(a.getName()))
                                .findFirst().orElse(null);
                        if (existingAction != null) {
                            existingAction.setOwnerDataElement(ownerDataElement);
                        } else {
                            if (source.isIsInlineEditable()) {
                                Action inlineCreateRowAction = TabularReferenceFieldActionUtils.createTabularReferenceFieldLinkSetSelectorInlineCreateRowAction(
                                        source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx);
                                setterPage.getActions().add(inlineCreateRowAction);
                            } else {
                                Action createOpenAction = TabularReferenceFieldActionUtils.createTabularReferenceFieldLinkSetSelectorCreateOpenAction(
                                        source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx);
                                setterPage.getActions().add(createOpenAction);
                            }
                        }
                    }
                }
            }

            // Autocomplete range action for selection-supported relations
            boolean isSelectionSupported = linkTargetTot != null && EsmClassExtensions.isTableDefined(linkTargetTot)
                    && relFeature != null && esmUtils != null && EsmRelationFeatureExtensions.isSetSupported(relFeature, esmUtils);
            if (isSelectionSupported) {
                actionsToAdd.add(createTabularReferenceFieldLinkAutocompleteRangeAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
            }

            if ((relFeature != null && esmUtils != null && EsmRelationFeatureExtensions.isUnsetSupported(relFeature, esmUtils))
                    || (relFeature != null && EsmRelationFeatureExtensions.isInlineCreateSupported(relFeature, esmUtils) && isForm)) {
                actionsToAdd.add(createTabularReferenceFieldLinkUnsetAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
            }
        } else if (!EsmTabularReferenceFieldExtensions.isButton(source) && relation.getUpper() == -1) {
            // Multi-valued table actions
            if ((relationTargetActionsEnabled && EsmClassExtensions.isViewDefined((TransferObjectType) relation.getTarget()) && !isForm)
                    || (relFeature != null && EsmRelationFeatureExtensions.isInlineCreateSupported(relFeature, esmUtils))) {
                Action rowViewAction = ctx.equivalentDiscriminated(source, Action.class, TABULAR_REFERENCE_TABLE_ROW_VIEW_ACTION, discriminator);
                if (rowViewAction != null) {
                    rowViewAction.setTargetDataElement(targetDataElement);
                    rowViewAction.setOwnerDataElement(ownerDataElement);
                    // ETL: tabularReferenceTableRowViewAction.targetPageDefinition = self.relationFeature.getMember().equivalent("RelationFeatureView")
                    if (relation instanceof RelationFeature) {
                        PageDefinition viewPage = ctx.equivalent(relation, RELATION_FEATURE_VIEW);
                        rowViewAction.setTargetPageDefinition(viewPage);
                    }
                    actionsToAdd.add(rowViewAction);
                }
            }

            if (!(isForm && (relFeature != null && relFeature.getRelationKind() == hu.blackbelt.judo.meta.esm.structure.RelationKind.ASSOCIATION))) {
                addDiscriminatedTableAction(actionsToAdd, source, TABULAR_REFERENCE_TABLE_FILTER_ACTION, discriminator, targetDataElement, ownerDataElement, ctx);
            }

            if (!isForm && EsmReferenceTypedElementExtensions.isRefreshSupported(relation)
                    && (relFeature != null && relFeature.getRelationKind() == hu.blackbelt.judo.meta.esm.structure.RelationKind.ASSOCIATION)) {
                addDiscriminatedTableAction(actionsToAdd, source, TABULAR_REFERENCE_TABLE_REFRESH_ACTION, discriminator, targetDataElement, ownerDataElement, ctx);
            }

            // Export action
            if (!isForm && esmUtils != null && EsmReferenceTypedElementExtensions.isExportSupported(relation, esmUtils)) {
                addDiscriminatedTableAction(actionsToAdd, source, TABULAR_REFERENCE_TABLE_EXPORT_ACTION, discriminator, targetDataElement, ownerDataElement, ctx);
            }

            // Create action (OpenCreateForm or InlineCreate)
            TransferObjectType targetTot = relation.getTarget() instanceof TransferObjectType ? (TransferObjectType) relation.getTarget() : null;
            if (targetTot != null && EsmClassExtensions.isFormDefined(targetTot)
                    && ((relationTargetActionsEnabled && esmUtils != null && EsmReferenceTypedElementExtensions.isCreateSupported(relation, esmUtils))
                        || (relFeature != null && EsmRelationFeatureExtensions.isInlineCreateSupported(relFeature, esmUtils)))) {
                if (source.isIsInlineEditable()) {
                    addDiscriminatedTableAction(actionsToAdd, source, TABULAR_REFERENCE_TABLE_INLINE_CREATE_ROW_ACTION, discriminator, targetDataElement, ownerDataElement, ctx);
                } else {
                    addDiscriminatedTableAction(actionsToAdd, source, TABULAR_REFERENCE_TABLE_CREATE_ACTION, discriminator, targetDataElement, ownerDataElement, ctx);
                }
            }

            if (relFeature != null && esmUtils != null && EsmRelationFeatureExtensions.isAddSupported(relFeature, esmUtils)) {
                addDiscriminatedTableAction(actionsToAdd, source, TABULAR_REFERENCE_TABLE_ADD_SELECTOR_OPEN_PAGE_ACTION, discriminator, targetDataElement, ownerDataElement, ctx);

                // ETL: tag representation autocomplete actions
                if ("tag".equals(source.getRepresentationComponent())) {
                    addDiscriminatedTableAction(actionsToAdd, source, TABULAR_REFERENCE_TABLE_AUTOCOMPLETE_ADD_ACTION, discriminator, targetDataElement, ownerDataElement, ctx);
                    addDiscriminatedTableAction(actionsToAdd, source, TABULAR_REFERENCE_TABLE_AUTOCOMPLETE_RANGE_ACTION, discriminator, targetDataElement, ownerDataElement, ctx);
                }

                // ETL: Add Table::Create::Open or InlineCreateRow to the Add Selector page
                if (targetTot != null && EsmClassExtensions.isFormDefined(targetTot)
                        && relationTargetActionsEnabled
                        && EsmReferenceTypedElementExtensions.isCreateSupported(relation, esmUtils) && !isForm) {
                    try {
                        PageDefinition addSelectorPage = ctx.equivalent(source, TABULAR_REFERENCE_FIELD_TABLE_ADD_SELECTOR_PAGE_DEFINITION);
                        if (addSelectorPage != null) {
                            if (source.isIsInlineEditable()) {
                                Action inlineCreateRowAction = ctx.equivalent(source, TABULAR_REFERENCE_FIELD_TABLE_ADD_SELECTOR_TABLE_INLINE_CREATE_ROW_ACTION);
                                if (inlineCreateRowAction != null) {
                                    inlineCreateRowAction.setTargetDataElement(targetDataElement);
                                    inlineCreateRowAction.setOwnerDataElement(ownerDataElement);
                                    addSelectorPage.getActions().add(inlineCreateRowAction);
                                }
                            } else {
                                Action createOpenAction = ctx.equivalent(source, TABULAR_REFERENCE_FIELD_TABLE_ADD_SELECTOR_TABLE_CREATE_OPEN_ACTION);
                                if (createOpenAction != null) {
                                    createOpenAction.setTargetDataElement(targetDataElement);
                                    createOpenAction.setOwnerDataElement(ownerDataElement);
                                    addSelectorPage.getActions().add(createOpenAction);
                                }
                            }
                        }
                    } catch (Exception e) {
                        LOG.debug("Could not get Add Selector page for {}: {}", source.getName(), e.getMessage());
                    }
                }
            }

            if (relationTargetActionsEnabled && relFeature != null && esmUtils != null
                    && (EsmRelationFeatureExtensions.isSetSupported(relFeature, esmUtils) || EsmRelationFeatureExtensions.isInlineCreateSupported(relFeature, esmUtils))) {
                addDiscriminatedTableAction(actionsToAdd, source, TABULAR_REFERENCE_TABLE_CLEAR_ACTION, discriminator, targetDataElement, ownerDataElement, ctx);
            }

            if (relationTargetActionsEnabled && relFeature != null && EsmRelationFeatureExtensions.isDeleteSupported(relFeature)) {
                addDiscriminatedTableAction(actionsToAdd, source, TABULAR_REFERENCE_TABLE_ROW_DELETE_ACTION, discriminator, targetDataElement, ownerDataElement, ctx);
                addDiscriminatedTableAction(actionsToAdd, source, TABULAR_REFERENCE_TABLE_BULK_DELETE_ACTION, discriminator, targetDataElement, ownerDataElement, ctx);
            }

            if ((relFeature != null && esmUtils != null && EsmRelationFeatureExtensions.isRemoveSupported(relFeature, esmUtils))
                    || (relFeature != null && EsmRelationFeatureExtensions.isInlineCreateSupported(relFeature, esmUtils) && isForm)) {
                addDiscriminatedTableAction(actionsToAdd, source, TABULAR_REFERENCE_TABLE_ROW_REMOVE_ACTION, discriminator, targetDataElement, ownerDataElement, ctx);
                addDiscriminatedTableAction(actionsToAdd, source, TABULAR_REFERENCE_TABLE_BULK_REMOVE_ACTION, discriminator, targetDataElement, ownerDataElement, ctx);
            }
        }

        return actionsToAdd;
    }

    /**
     * Map relation to RelationType.
     * Matches ETL behavior: first looks up by name in classType.relations,
     * then falls back to ctx.equivalent if not found.
     */
    private RelationType mapRelationType(ReferenceTypedElement relation, ClassType classType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (classType == null || classType.getRelations() == null) {
            // Fallback: use named equivalent to get/create RelationType (matching ETL behavior)
            try {
                if (relation instanceof hu.blackbelt.judo.meta.esm.accesspoint.Access) {
                    return (RelationType) ctx.equivalent(relation, ACCESS);
                } else {
                    return (RelationType) ctx.equivalent(relation, RELATION_TYPE);
                }
            } catch (Exception e) {
                return null;
            }
        }
        // Find the RelationType with matching name in the classType
        RelationType found = classType.getRelations().stream()
            .filter(rt -> rt.getName().equals(relation.getName()))
            .findFirst()
            .orElse(null);

        // Fallback: use named equivalent to get/create RelationType (matching ETL behavior)
        if (found == null) {
            try {
                if (relation instanceof hu.blackbelt.judo.meta.esm.accesspoint.Access) {
                    found = (RelationType) ctx.equivalent(relation, ACCESS);
                } else {
                    found = (RelationType) ctx.equivalent(relation, RELATION_TYPE);
                }
            } catch (Exception e) {
                // Ignore - may not have equivalent
            }
        }
        return found;
    }

    private PageDefinition findPageByName(Application application, String pageName) {
        if (application == null || pageName == null) {
            return null;
        }
        return application.getPages().stream()
            .filter(p -> pageName.equals(p.getName()))
            .findFirst()
            .orElse(null);
    }

    // ==================== Tabular Reference Field Action Helpers ====================

    private Action createTabularReferenceFieldButtonOpenPageAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // ETL: self.equivalentDiscriminated("TabularReferenceFieldButtonOpenPageAction", discriminator)
        Action action = ctx.equivalentDiscriminated(source, Action.class,
                TABULAR_REFERENCE_FIELD_BUTTON_OPEN_PAGE_ACTION, discriminator);
        if (action != null) {
            action.setTargetDataElement(targetDataElement);
            action.setOwnerDataElement(ownerDataElement);
        }
        return action;
    }

    private Action createTabularReferenceFieldButtonPreFetchAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // ETL: self.equivalentDiscriminated("TabularReferenceFieldButtonPreFetchAction", discriminator)
        Action action = ctx.equivalentDiscriminated(source, Action.class,
                TABULAR_REFERENCE_FIELD_BUTTON_PRE_FETCH_ACTION, discriminator);
        if (action != null) {
            action.setTargetDataElement(targetDataElement);
            action.setOwnerDataElement(ownerDataElement);
        }
        return action;
    }

    private Action createTabularReferenceFieldLinkViewAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // ETL: var tabularReferenceFieldLinkViewAction = self.equivalentDiscriminated("TabularReferenceFieldLinkViewAction", discriminator);
        // Using equivalentDiscriminated matches ETL's cloning semantics for recursive calls.
        Action action = ctx.equivalentDiscriminated(source, Action.class,
                TABULAR_REFERENCE_FIELD_LINK_VIEW_ACTION, discriminator);
        if (action != null) {
            action.setTargetDataElement(targetDataElement);
            action.setOwnerDataElement(ownerDataElement);
        }
        return action;
    }

    private Action createTabularReferenceFieldLinkDeleteAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, TABULAR_REFERENCE_FIELD_LINK_DELETE_ACTION);
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkDeleteAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceFieldLinkDeleteActionDefinition")
        hu.blackbelt.judo.meta.ui.RowDeleteActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_DELETE_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceFieldLinkAutocompleteSetAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, TABULAR_REFERENCE_FIELD_LINK_AUTOCOMPLETE_SET_ACTION);
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkAutocompleteSetAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceFieldLinkAutocompleteSetActionDefinition")
        hu.blackbelt.judo.meta.ui.AutocompleteSetActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_AUTOCOMPLETE_SET_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceFieldLinkAutocompleteRangeAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, TABULAR_REFERENCE_FIELD_LINK_AUTOCOMPLETE_RANGE_ACTION);
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkAutocompleteRangeAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceFieldLinkAutocompleteRangeActionDefinition")
        hu.blackbelt.judo.meta.ui.AutocompleteRangeActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_AUTOCOMPLETE_RANGE_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceFieldLinkSetSelectorOpenPageAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_OPEN_PAGE_ACTION);
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkSetSelectorOpenPageAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceFieldLinkSetSelectorOpenPageActionDefinition")
        hu.blackbelt.judo.meta.ui.OpenSelectorActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_OPEN_PAGE_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        // ETL: t.targetPageDefinition = s.equivalent("TabularReferenceFieldLinkSetSelectorPageDefinition")
        PageDefinition selectorPage = ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_PAGE_DEFINITION);
        if (selectorPage != null) {
            action.setTargetPageDefinition(selectorPage);
        }

        return action;
    }

    private Action createTabularReferenceFieldLinkUnsetAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, TABULAR_REFERENCE_FIELD_LINK_UNSET_ACTION);
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkUnsetAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceFieldLinkUnsetActionDefinition")
        hu.blackbelt.judo.meta.ui.UnsetActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_UNSET_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceFieldLinkCreateAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, TABULAR_REFERENCE_FIELD_LINK_CREATE_ACTION);
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkCreateAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceFieldLinkCreateOpenActionDefinition")
        hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_CREATE_OPEN_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        // ETL: t.targetPageDefinition = s.relationFeature.getMember().equivalent("RelationFeatureForm")
        PageDefinition formPage = ctx.equivalent(relation, RELATION_FEATURE_FORM);
        if (formPage != null) {
            action.setTargetPageDefinition(formPage);
        }

        return action;
    }

    private void addDiscriminatedTableAction(List<Action> actionsToAdd, TabularReferenceField source,
            String ruleName, String discriminator, RelationType targetDataElement, RelationType ownerDataElement,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.equivalentDiscriminated(source, Action.class, ruleName, discriminator);
        if (action != null) {
            action.setTargetDataElement(targetDataElement);
            action.setOwnerDataElement(ownerDataElement);
            actionsToAdd.add(action);
        }
    }

    private Action createTabularReferenceTableRowViewAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, TABULAR_REFERENCE_TABLE_ROW_VIEW_ACTION);
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableRowViewAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceTableRowViewActionDefinition")
        hu.blackbelt.judo.meta.ui.OpenPageActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_ROW_VIEW_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        // ETL: t.targetPageDefinition = s.relationFeature.getMember().equivalent("RelationFeatureView")
        if (relation != null) {
            PageDefinition viewPage = ctx.equivalent(relation, RELATION_FEATURE_VIEW);
            if (viewPage != null) {
                action.setTargetPageDefinition(viewPage);
            }
        }

        return action;
    }

    private Action createTabularReferenceTableFilterAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, TABULAR_REFERENCE_TABLE_FILTER_ACTION);
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableFilterAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceTableFilterActionDefinition")
        hu.blackbelt.judo.meta.ui.FilterActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_FILTER_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceTableRefreshAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, TABULAR_REFERENCE_TABLE_REFRESH_ACTION);
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableRefreshAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceTableRefreshActionDefinition")
        hu.blackbelt.judo.meta.ui.RefreshActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_REFRESH_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceTableAddSelectorOpenPageAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, TABULAR_REFERENCE_TABLE_ADD_SELECTOR_OPEN_PAGE_ACTION);
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableAddSelectorOpenPageAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceTableOpenAddSelectorActionDefinition")
        hu.blackbelt.judo.meta.ui.OpenSelectorActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_OPEN_ADD_SELECTOR_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        // ETL: t.targetPageDefinition = s.equivalent("TabularReferenceFieldTableAddSelectorPageDefinition")
        PageDefinition selectorPage = ctx.equivalent(source, TABULAR_REFERENCE_FIELD_TABLE_ADD_SELECTOR_PAGE_DEFINITION);
        if (selectorPage != null) {
            action.setTargetPageDefinition(selectorPage);
        }

        return action;
    }

    private Action createTabularReferenceTableClearAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, TABULAR_REFERENCE_TABLE_CLEAR_ACTION);
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableClearAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceTableClearActionDefinition")
        hu.blackbelt.judo.meta.ui.ClearActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_CLEAR_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceTableRowDeleteAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, TABULAR_REFERENCE_TABLE_ROW_DELETE_ACTION);
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableRowDeleteAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceTableRowDeleteActionDefinition")
        hu.blackbelt.judo.meta.ui.RowDeleteActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_ROW_DELETE_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceTableBulkDeleteAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, TABULAR_REFERENCE_TABLE_BULK_DELETE_ACTION);
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableBulkDeleteAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceTableBulkDeleteActionDefinition")
        hu.blackbelt.judo.meta.ui.BulkDeleteActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_BULK_DELETE_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceTableRowRemoveAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, TABULAR_REFERENCE_TABLE_ROW_REMOVE_ACTION);
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableRowRemoveAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceTableRowRemoveActionDefinition")
        hu.blackbelt.judo.meta.ui.RemoveActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_ROW_REMOVE_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceTableBulkRemoveAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, TABULAR_REFERENCE_TABLE_BULK_REMOVE_ACTION);
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableBulkRemoveAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceTableBulkRemoveActionDefinition")
        hu.blackbelt.judo.meta.ui.BulkRemoveActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_BULK_REMOVE_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceTableExportAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, TABULAR_REFERENCE_TABLE_EXPORT_ACTION);
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableExportAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceTableExportActionDefinition")
        hu.blackbelt.judo.meta.ui.ExportActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_EXPORT_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceTableCreateAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, TABULAR_REFERENCE_TABLE_CREATE_ACTION);
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableCreateAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceTableOpenCreateFormActionDefinition")
        hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_OPEN_CREATE_FORM_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        // ETL: t.targetPageDefinition = s.relationFeature.getMember().equivalent("RelationFeatureForm")
        if (relation != null) {
            PageDefinition formPage = ctx.equivalent(relation, RELATION_FEATURE_FORM);
            if (formPage != null) {
                action.setTargetPageDefinition(formPage);
            }
        }

        return action;
    }

    private Action createTabularReferenceTableInlineCreateRowAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, TABULAR_REFERENCE_TABLE_INLINE_CREATE_ROW_ACTION);
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableInlineCreateRowAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceTableInlineCreateRowActionDefinition")
        hu.blackbelt.judo.meta.ui.InlineCreateRowActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_INLINE_CREATE_ROW_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        // Set target page definition - ETL: relation.equivalent("RelationFeatureForm")
        PageDefinition formPage = ctx.equivalent(relation, RELATION_FEATURE_FORM);
        if (formPage != null) {
            action.setTargetPageDefinition(formPage);
        }

        return action;
    }

    private hu.blackbelt.judo.meta.ui.TitleFrom asUiTitleFrom(hu.blackbelt.judo.meta.esm.ui.TitleFrom esmValue) {
        if (esmValue == null) {
            return hu.blackbelt.judo.meta.ui.TitleFrom.LABEL;
        }
        switch (esmValue) {
            case ATTRIBUTE:
                return hu.blackbelt.judo.meta.ui.TitleFrom.ATTRIBUTE;
            case LABEL:
            default:
                return hu.blackbelt.judo.meta.ui.TitleFrom.LABEL;
        }
    }
}
