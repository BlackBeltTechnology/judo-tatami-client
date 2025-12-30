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
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmActorTypeExtensions;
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

            PageDefinition target = ctx.createTarget(PageDefinition.class);

            String id = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/AccessViewPageDefinition";
            IdExtensions.setId(target, id);
            target.setName(EsmAccessExtensions.fqName(source) + "::AccessViewPage");

            // Set container from view - always create inline to avoid ctx.equivalent type conflicts
            // ctx.equivalent(view, PageContainer.class) may return RefreshActionDefinition etc.
            // Store the mapping in context for TabularReferenceFieldTableTransformations to use
            TransferObjectType targetType = (TransferObjectType) source.getTarget();
            PageContainer container = createPageContainer(targetType, actorType, ctx);
            target.setContainer(container);

            // Store view -> PageContainer mapping in context for child transformations
            @SuppressWarnings("unchecked")
            java.util.Map<Object, PageContainer> viewContainerMap = ctx.getAttribute("viewContainerMap");
            if (viewContainerMap == null) {
                viewContainerMap = new java.util.HashMap<>();
                ctx.setAttribute("viewContainerMap", viewContainerMap);
            }
            viewContainerMap.put(targetType.getView(), container);

            // Set data element - create inline if ctx.equivalent returns null
            RelationType dataElement = ctx.equivalent(source, RelationType.class);
            if (dataElement == null) {
                dataElement = createRelationType(source, actorType, ctx);
            }
            target.setDataElement(dataElement);

            // Add to application pages
            Application application = ctx.equivalent(actorType, Application.class);
            if (application != null) {
                application.getPages().add(target);
            }

            // Add back action
            Action backAction = createBackAction(source, actorType, ctx);
            if (backAction != null) {
                target.getActions().add(backAction);
            }

            // Add refresh action if supported
            if (isRefreshSupported(source)) {
                Action refreshAction = createRefreshAction(source, actorType, ctx);
                if (refreshAction != null) {
                    target.getActions().add(refreshAction);
                }
            }

            // Add update/cancel actions if supported
            if (isUpdateSupported(source)) {
                Action cancelAction = createCancelAction(source, actorType, ctx);
                if (cancelAction != null) {
                    target.getActions().add(cancelAction);
                }
                Action updateAction = createUpdateAction(source, actorType, ctx);
                if (updateAction != null) {
                    target.getActions().add(updateAction);
                }
            }

            // Add delete action if supported
            if (isDeleteSupported(source)) {
                Action deleteAction = createDeleteAction(source, actorType, ctx);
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
            RelationType accessDataElement = ctx.equivalent(source, RelationType.class);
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

            Action target = UiFactory.eINSTANCE.createAction();

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/AccessViewBackAction");
            target.setName(fqName(source) + "::Back");

            // Set owner data element
            RelationType ownerDataElement = ctx.equivalent(source, RelationType.class);
            target.setOwnerDataElement(ownerDataElement);

            // Set action definition
            TransferObjectType tot = (TransferObjectType) source.getTarget();
            BackActionDefinition actionDef = ctx.equivalent(tot.getView(), BackActionDefinition.class);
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

            Action target = UiFactory.eINSTANCE.createAction();

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/AccessViewRefreshAction");
            target.setName(fqName(source) + "::Refresh");

            // Set owner data element
            RelationType ownerDataElement = ctx.equivalent(source, RelationType.class);
            target.setOwnerDataElement(ownerDataElement);

            // Set action definition
            TransferObjectType tot = (TransferObjectType) source.getTarget();
            RefreshActionDefinition actionDef = ctx.equivalent(tot.getView(), RefreshActionDefinition.class);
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

            Action target = UiFactory.eINSTANCE.createAction();

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/AccessViewUpdateAction");
            target.setName(fqName(source) + "::Update");

            // Set owner data element
            RelationType ownerDataElement = ctx.equivalent(source, RelationType.class);
            target.setOwnerDataElement(ownerDataElement);

            // Set action definition
            TransferObjectType tot = (TransferObjectType) source.getTarget();
            UpdateActionDefinition actionDef = ctx.equivalent(tot.getView(), UpdateActionDefinition.class);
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

            Action target = UiFactory.eINSTANCE.createAction();

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/AccessViewCancelAction");
            target.setName(fqName(source) + "::Cancel");

            // Set owner data element
            RelationType ownerDataElement = ctx.equivalent(source, RelationType.class);
            target.setOwnerDataElement(ownerDataElement);

            // Set action definition
            TransferObjectType tot = (TransferObjectType) source.getTarget();
            CancelActionDefinition actionDef = ctx.equivalent(tot.getView(), CancelActionDefinition.class);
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

            Action target = UiFactory.eINSTANCE.createAction();

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/AccessViewDeleteAction");
            target.setName(fqName(source) + "::Delete");

            // Set owner data element
            RelationType ownerDataElement = ctx.equivalent(source, RelationType.class);
            target.setOwnerDataElement(ownerDataElement);

            // Set action definition
            TransferObjectType tot = (TransferObjectType) source.getTarget();
            DeleteActionDefinition actionDef = ctx.equivalent(tot.getView(), DeleteActionDefinition.class);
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

        // Check if access is exposed by the actor type
        boolean isExposed = EsmActorTypeExtensions.getExposedRelations(actorType).contains(source);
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
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/AccessViewBackAction");
        action.setName(fqName(source) + "::Back");

        RelationType ownerDataElement = ctx.equivalent(source, RelationType.class);
        action.setOwnerDataElement(ownerDataElement);

        // Create action definition inline to avoid ctx.equivalent type conflicts
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        BackActionDefinition actionDef = createBackActionDefinition(tot, actorType, ctx);
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createRefreshAction(Access source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/AccessViewRefreshAction");
        action.setName(fqName(source) + "::Refresh");

        RelationType ownerDataElement = ctx.equivalent(source, RelationType.class);
        action.setOwnerDataElement(ownerDataElement);

        // Create action definition inline to avoid ctx.equivalent type conflicts
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        RefreshActionDefinition actionDef = createRefreshActionDefinition(tot, actorType, ctx);
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createUpdateAction(Access source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/AccessViewUpdateAction");
        action.setName(fqName(source) + "::Update");

        RelationType ownerDataElement = ctx.equivalent(source, RelationType.class);
        action.setOwnerDataElement(ownerDataElement);

        // Create action definition inline to avoid ctx.equivalent type conflicts
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        UpdateActionDefinition actionDef = createUpdateActionDefinition(tot, actorType, ctx);
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createCancelAction(Access source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/AccessViewCancelAction");
        action.setName(fqName(source) + "::Cancel");

        RelationType ownerDataElement = ctx.equivalent(source, RelationType.class);
        action.setOwnerDataElement(ownerDataElement);

        // Create action definition inline to avoid ctx.equivalent type conflicts
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        CancelActionDefinition actionDef = createCancelActionDefinition(tot, actorType, ctx);
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createDeleteAction(Access source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/AccessViewDeleteAction");
        action.setName(fqName(source) + "::Delete");

        RelationType ownerDataElement = ctx.equivalent(source, RelationType.class);
        action.setOwnerDataElement(ownerDataElement);

        // Create action definition inline to avoid ctx.equivalent type conflicts
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        DeleteActionDefinition actionDef = createDeleteActionDefinition(tot, actorType, ctx);
        action.setActionDefinition(actionDef);

        return action;
    }

    // ==================== Action Definition Helpers ====================

    private BackActionDefinition createBackActionDefinition(TransferObjectType tot, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        BackActionDefinition actionDef = ctx.createTarget(BackActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(tot.getView()) + ")/TransferObjectViewBackActionDefinition");
        actionDef.setName(tot.getName() + "::View::Back");
        return actionDef;
    }

    private RefreshActionDefinition createRefreshActionDefinition(TransferObjectType tot, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        RefreshActionDefinition actionDef = ctx.createTarget(RefreshActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(tot.getView()) + ")/TransferObjectViewRefreshActionDefinition");
        actionDef.setName(tot.getName() + "::View::Refresh");
        return actionDef;
    }

    private UpdateActionDefinition createUpdateActionDefinition(TransferObjectType tot, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        UpdateActionDefinition actionDef = ctx.createTarget(UpdateActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(tot.getView()) + ")/TransferObjectViewUpdateActionDefinition");
        actionDef.setName(tot.getName() + "::View::Update");

        // Set autoCloseOnSave if defined on the view
        if (tot.getView() != null && tot.getView().isAutoCloseOnSave()) {
            actionDef.setAutoCloseOnSave(true);
        }

        return actionDef;
    }

    private CancelActionDefinition createCancelActionDefinition(TransferObjectType tot, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        CancelActionDefinition actionDef = ctx.createTarget(CancelActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(tot.getView()) + ")/TransferObjectViewCancelActionDefinition");
        actionDef.setName(tot.getName() + "::View::Cancel");
        return actionDef;
    }

    private DeleteActionDefinition createDeleteActionDefinition(TransferObjectType tot, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        DeleteActionDefinition actionDef = ctx.createTarget(DeleteActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(tot.getView()) + ")/TransferObjectViewDeleteActionDefinition");
        actionDef.setName(tot.getName() + "::View::Delete");
        return actionDef;
    }

    private RelationType createRelationType(Access source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        RelationType relationType = ctx.createTarget(RelationType.class);

        IdExtensions.setId(relationType, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/Access");
        relationType.setName(source.getName());
        relationType.setIsCollection(source.getUpper() == -1);
        relationType.setIsAccess(true);
        relationType.setMemberType(hu.blackbelt.judo.meta.ui.data.MemberType.ACCESS);
        relationType.setRelationKind(hu.blackbelt.judo.meta.ui.data.RelationKind.STATIC);

        // Set target class type
        ClassType targetClassType = ctx.equivalent(source.getTarget(), ClassType.class);
        relationType.setTarget(targetClassType);

        // Add to actor's relations
        ClassType actorClassType = ctx.equivalent(actorType, ClassType.class);
        if (actorClassType != null) {
            actorClassType.getRelations().add(relationType);
        }

        LOG.debug("Created RelationType inline: {}", relationType.getName());
        return relationType;
    }

    private PageContainer createPageContainer(TransferObjectType targetType, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        hu.blackbelt.judo.meta.esm.ui.TransferObjectView view = targetType.getView();

        PageContainer container = ctx.createTarget(PageContainer.class);

        IdExtensions.setId(container, actorType.getName() + "/(esm/" + IdExtensions.getId(view) + ")/TransferObjectViewPageContainer");
        container.setName(targetType.getName() + "::View");
        // Only set label if titleFrom is not ATTRIBUTE (when using attribute for title, label should be null)
        if (view.getTitleFrom() != hu.blackbelt.judo.meta.esm.ui.TitleFrom.ATTRIBUTE) {
            container.setLabel(view.getLabel() != null ? view.getLabel() : view.getName());
        }
        container.setType(PageContainerType.VIEW);

        // Set titleFrom if defined
        if (view.getTitleFrom() != null) {
            container.setTitleFrom(asUiTitleFrom(view.getTitleFrom()));
        }

        // Set titleAttribute if defined
        if (view.getTitleAttribute() != null) {
            hu.blackbelt.judo.meta.ui.data.AttributeType titleAttr = ctx.equivalent(view.getTitleAttribute(), hu.blackbelt.judo.meta.ui.data.AttributeType.class);
            if (titleAttr != null) {
                container.setTitleAttribute(titleAttr);
            }
        }

        // Copy annotations from ESM view to UI container
        for (hu.blackbelt.judo.meta.esm.namespace.Annotation esmAnnotation : view.getAppliedAnnotations()) {
            hu.blackbelt.judo.meta.ui.data.Annotation uiAnnotation = getOrCreateAnnotation(esmAnnotation, actorType, ctx);
            container.getAnnotations().add(uiAnnotation);
        }

        // Set additionalMaskAttributes
        for (hu.blackbelt.judo.meta.esm.structure.DataFeature feature : view.getAdditionalMaskFeatures()) {
            hu.blackbelt.judo.meta.ui.data.AttributeType attrType = ctx.equivalent(feature, hu.blackbelt.judo.meta.ui.data.AttributeType.class);
            if (attrType != null) {
                container.getAdditionalMaskAttributes().add(attrType);
            }
        }

        // Set data element
        ClassType classType = ctx.equivalent(targetType, ClassType.class);
        container.setDataElement(classType);

        // Set generate visual properties hook if defined
        if (view.isGenerateVisualPropertiesHook()) {
            container.setGenerateVisualPropertiesHook(true);
        }

        // Add Flex child - the visual element that contains the view components
        Flex flex = createViewFlex(view, actorType, ctx);
        container.getChildren().add(flex);

        // Add to application
        Application application = ctx.equivalent(actorType, Application.class);
        if (application != null) {
            application.getPageContainers().add(container);
        }

        LOG.debug("PageContainer for view: {}", container.getName());
        return container;
    }

    private Flex createViewFlex(hu.blackbelt.judo.meta.esm.ui.TransferObjectView source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Flex flex = ctx.createTarget(Flex.class);

        IdExtensions.setId(flex, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectViewVisualElement");
        flex.setName(source.getName());
        flex.setLabel(null); // we don't need labels for root visual elements
        flex.setCol(12.0);
        flex.setRow(12.0);

        LOG.debug("TransferObjectViewVisualElement (Flex): {}", flex.getName());
        return flex;
    }

    // ==================== Operation Form Call Action ====================

    /**
     * Create an operation form call action for a view.
     * Mirrors the ETL logic for operation forms in accessView.etl.
     */
    private Action createOperationFormCallAction(OperationForm operationForm, Access source, ActorType actorType,
            String discriminator, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // Check action definition first BEFORE creating the Action to avoid orphaned objects
        ActionDefinition actionDef = getActionDefinitionForView(operationForm, actorType, ctx);
        if (actionDef == null) {
            // Could not create valid action definition - skip this action
            LOG.debug("Skipping OperationFormCallAction - no valid action definition for: {}", EsmVisualElementExtensions.fqName(operationForm));
            return null;
        }

        Action action = UiFactory.eINSTANCE.createAction();

        String actionId = discriminator + "/(esm/" + IdExtensions.getId(operationForm) + ")/OperationFormCallAction";
        IdExtensions.setId(action, actionId);
        action.setName(EsmVisualElementExtensions.fqName(operationForm) + "::OperationFormCallAction");

        // Set owner data element (the access)
        RelationType ownerDataElement = ctx.equivalent(source, RelationType.class);
        if (ownerDataElement == null) {
            ownerDataElement = createRelationType(source, actorType, ctx);
        }
        action.setOwnerDataElement(ownerDataElement);

        // Set action definition
        action.setActionDefinition(actionDef);

        // Set target data element (the mapped OperationType)
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        ClassType classType = ctx.equivalent(tot, ClassType.class);
        Operation op = operationForm.getOperationReference() != null ? operationForm.getOperationReference().getMember() : null;
        if (op != null && classType != null) {
            OperationType opType = mapOperationType(op, classType, operationForm, ctx);
            action.setTargetDataElement(opType);
        }

        // Set targetPageDefinition based on input/output parameters
        setTargetPageDefinition(action, operationForm, ctx);

        LOG.debug("Created OperationFormCallAction for view: {}", action.getName());
        return action;
    }

    /**
     * Get action definition for view - creates appropriate action definition based on input type.
     */
    private ActionDefinition getActionDefinitionForView(OperationForm source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (EsmOperationFormExtensions.hasInputParameter(source)) {
            if (EsmOperationFormExtensions.hasSelectorInput(source)) {
                // Selector input - create OpenOperationInputSelectorActionDefinition
                hu.blackbelt.judo.meta.ui.OpenOperationInputSelectorActionDefinition actionDef =
                    ctx.createTarget(hu.blackbelt.judo.meta.ui.OpenOperationInputSelectorActionDefinition.class);
                IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormMappedInputCallSelectorOpenPageActionDefinition");
                actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Open::Selector");
                return actionDef;
            } else {
                // Form input - create OpenOperationInputFormActionDefinition
                hu.blackbelt.judo.meta.ui.OpenOperationInputFormActionDefinition actionDef =
                    ctx.createTarget(hu.blackbelt.judo.meta.ui.OpenOperationInputFormActionDefinition.class);
                IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormOpenPageUnmappedInputActionDefinition");
                actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Open::Operation::Form");
                return actionDef;
            }
        } else {
            // No input - get ParameterlessCallOperationActionDefinition via equivalentDiscriminated
            // This mirrors ETL: ret = self.equivalentDiscriminated("OperationFormTableNonBulkCallActionDefinition", discriminatorId);
            hu.blackbelt.judo.meta.ui.ParameterlessCallOperationActionDefinition actionDef =
                ctx.equivalentDiscriminated(source, hu.blackbelt.judo.meta.ui.ParameterlessCallOperationActionDefinition.class,
                    "OperationFormTableNonBulkCallActionDefinition", null);
            if (actionDef == null) {
                LOG.debug("Skipping OperationFormCallAction - no OperationFormTableNonBulkCallActionDefinition for: {}",
                    EsmVisualElementExtensions.fqName(source));
            }
            return actionDef;
        }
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
        } catch (Exception e) {
            LOG.debug("Could not find target page for operation form: {}", EsmVisualElementExtensions.fqName(source));
        }
    }

    /**
     * Map operation to OperationType.
     */
    private OperationType mapOperationType(Operation op, ClassType classType, OperationForm operationForm,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (classType == null || classType.getOperations() == null) {
            return null;
        }
        // Find the OperationType with matching name in the classType
        return classType.getOperations().stream()
            .filter(ot -> ot.getName().equals(op.getName()))
            .findFirst()
            .orElse(null);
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
        ClassType classType = ctx.equivalent(tot, ClassType.class);
        RelationType targetDataElement = mapRelationType(relation, classType, ctx);

        // Get owner data element (the access)
        RelationType ownerDataElement = ctx.equivalent(access, RelationType.class);
        if (ownerDataElement == null) {
            ownerDataElement = createRelationType(access, actorType, ctx);
        }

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
                actionsToAdd.add(createTabularReferenceFieldLinkViewAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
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
                actionsToAdd.add(createTabularReferenceFieldLinkSetSelectorOpenPageAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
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
                actionsToAdd.add(createTabularReferenceTableRowViewAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
            }

            if (!(isForm && (relFeature != null && relFeature.getRelationKind() == hu.blackbelt.judo.meta.esm.structure.RelationKind.ASSOCIATION))) {
                actionsToAdd.add(createTabularReferenceTableFilterAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
            }

            if (!isForm && EsmReferenceTypedElementExtensions.isRefreshSupported(relation)
                    && (relFeature != null && relFeature.getRelationKind() == hu.blackbelt.judo.meta.esm.structure.RelationKind.ASSOCIATION)) {
                actionsToAdd.add(createTabularReferenceTableRefreshAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
            }

            // Export action
            if (!isForm && esmUtils != null && EsmReferenceTypedElementExtensions.isExportSupported(relation, esmUtils)) {
                actionsToAdd.add(createTabularReferenceTableExportAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
            }

            // Create action (OpenCreateForm or InlineCreate)
            TransferObjectType targetTot = relation.getTarget() instanceof TransferObjectType ? (TransferObjectType) relation.getTarget() : null;
            if (targetTot != null && EsmClassExtensions.isFormDefined(targetTot)
                    && ((relationTargetActionsEnabled && esmUtils != null && EsmReferenceTypedElementExtensions.isCreateSupported(relation, esmUtils))
                        || (relFeature != null && EsmRelationFeatureExtensions.isInlineCreateSupported(relFeature, esmUtils)))) {
                if (source.isIsInlineEditable()) {
                    actionsToAdd.add(createTabularReferenceTableInlineCreateRowAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
                } else {
                    actionsToAdd.add(createTabularReferenceTableCreateAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
                }
            }

            if (relFeature != null && esmUtils != null && EsmRelationFeatureExtensions.isAddSupported(relFeature, esmUtils)) {
                actionsToAdd.add(createTabularReferenceTableAddSelectorOpenPageAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
            }

            if (relationTargetActionsEnabled && relFeature != null && esmUtils != null
                    && (EsmRelationFeatureExtensions.isSetSupported(relFeature, esmUtils) || EsmRelationFeatureExtensions.isInlineCreateSupported(relFeature, esmUtils))) {
                actionsToAdd.add(createTabularReferenceTableClearAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
            }

            if (relationTargetActionsEnabled && relFeature != null && EsmRelationFeatureExtensions.isDeleteSupported(relFeature)) {
                actionsToAdd.add(createTabularReferenceTableRowDeleteAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
                actionsToAdd.add(createTabularReferenceTableBulkDeleteAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
            }

            if ((relFeature != null && esmUtils != null && EsmRelationFeatureExtensions.isRemoveSupported(relFeature, esmUtils))
                    || (relFeature != null && EsmRelationFeatureExtensions.isInlineCreateSupported(relFeature, esmUtils) && isForm)) {
                actionsToAdd.add(createTabularReferenceTableRowRemoveAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
                actionsToAdd.add(createTabularReferenceTableBulkRemoveAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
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
            // Fallback: use ctx.equivalent to get/create RelationType (matching ETL behavior)
            try {
                return ctx.equivalent(relation, RelationType.class);
            } catch (Exception e) {
                return null;
            }
        }
        // Find the RelationType with matching name in the classType
        RelationType found = classType.getRelations().stream()
            .filter(rt -> rt.getName().equals(relation.getName()))
            .findFirst()
            .orElse(null);

        // Fallback: use ctx.equivalent to get/create RelationType (matching ETL behavior)
        if (found == null) {
            try {
                found = ctx.equivalent(relation, RelationType.class);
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
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldButtonOpenPageAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::ButtonOpenPageAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.OpenPageActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.OpenPageActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldButtonOpenPageActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::View");
        action.setActionDefinition(actionDef);

        // Note: targetPageDefinition will be set in post-processing (fixTargetPageDefinitions)
        // because RelationFeature pages are created after AccessView pages
        // The post-processing step will use ctx.equivalent to find the correct page

        return action;
    }

    private Action createTabularReferenceFieldButtonPreFetchAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldButtonPreFetchAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::ButtonPreFetchAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.RefreshActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.RefreshActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldButtonPreFetchActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::PreFetch");
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceFieldLinkViewAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkViewAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkViewAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.OpenPageActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.OpenPageActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkViewActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::View");
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceFieldLinkDeleteAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkDeleteAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkDeleteAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.DeleteActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.DeleteActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkDeleteActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Delete");
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceFieldLinkAutocompleteSetAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkAutocompleteSetAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkAutocompleteSetAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.AutocompleteSetActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.AutocompleteSetActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkAutocompleteSetActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::AutocompleteSet");
        actionDef.setIsContainedRelationAction(true);
        if (relation.getTarget() instanceof TransferObjectType) {
            ClassType targetType = ctx.equivalent(relation.getTarget(), ClassType.class);
            if (targetType != null) {
                actionDef.setTargetType(targetType);
            }
        }
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceFieldLinkAutocompleteRangeAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkAutocompleteRangeAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkAutocompleteRangeAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.AutocompleteRangeActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.AutocompleteRangeActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkAutocompleteRangeActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Autocomplete");
        actionDef.setIsContainedRelationAction(true);
        if (relation.getTarget() instanceof TransferObjectType) {
            ClassType targetType = ctx.equivalent(relation.getTarget(), ClassType.class);
            if (targetType != null) {
                actionDef.setTargetType(targetType);
            }
        }
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceFieldLinkSetSelectorOpenPageAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkSetSelectorOpenPageAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkSetSelectorOpenPageAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.OpenSelectorActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.OpenSelectorActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkSetSelectorOpenPageActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Set::Open::Selector");
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceFieldLinkUnsetAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkUnsetAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkUnsetAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.UnsetActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.UnsetActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkUnsetActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Unset");
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceFieldLinkCreateAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkCreateAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkCreateAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkCreateActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Create::Open");
        actionDef.setIsContainedRelationAction(true);
        action.setActionDefinition(actionDef);

        // Set target page definition - find from RelationFeatureForm using discriminated lookup
        try {
            PageDefinition formPage = ctx.equivalentDiscriminated(relation, PageDefinition.class, RELATION_FEATURE_FORM, null);
            if (formPage != null) {
                action.setTargetPageDefinition(formPage);
            }
        } catch (Exception e) {
            LOG.debug("Could not find RelationFeatureForm for: {}", relation.getName());
        }

        return action;
    }

    private Action createTabularReferenceTableRowViewAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRowViewAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableRowViewAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.OpenPageActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.OpenPageActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRowViewActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::View");
        action.setActionDefinition(actionDef);

        // Set targetPageDefinition to the RelationFeatureView page
        if (relation instanceof RelationFeature) {
            RelationFeature relFeature = (RelationFeature) relation;
            try {
                // Use discriminated equivalent to get the view page specifically
                PageDefinition viewPage = ctx.equivalentDiscriminated(relFeature, PageDefinition.class,
                    hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.RELATION_FEATURE_VIEW, null);
                if (viewPage != null) {
                    action.setTargetPageDefinition(viewPage);
                } else {
                    LOG.debug("RelationFeatureView page not found for {}", relation.getName());
                }
            } catch (Exception e) {
                LOG.debug("Could not find RelationFeatureView for {}: {}", relation.getName(), e.getMessage());
            }
        }

        return action;
    }

    private Action createTabularReferenceTableFilterAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableFilterAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableFilterAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.FilterActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.FilterActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableFilterActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Filter");
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceTableRefreshAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRefreshAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableRefreshAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.RefreshActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.RefreshActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRefreshActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Refresh");
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceTableAddSelectorOpenPageAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableAddSelectorOpenPageAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableAddSelectorOpenPageAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.OpenSelectorActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.OpenSelectorActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableAddSelectorOpenPageActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Add::Open::Selector");
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceTableClearAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableClearAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableClearAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.ClearActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.ClearActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableClearActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Clear");
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceTableRowDeleteAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRowDeleteAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableRowDeleteAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.RowDeleteActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.RowDeleteActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRowDeleteActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Delete");
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceTableBulkDeleteAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableBulkDeleteAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableBulkDeleteAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.BulkDeleteActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.BulkDeleteActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableBulkDeleteActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::BulkDelete");
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceTableRowRemoveAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRowRemoveAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableRowRemoveAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.RemoveActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.RemoveActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRowRemoveActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Remove");
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceTableBulkRemoveAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableBulkRemoveAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableBulkRemoveAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.BulkRemoveActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.BulkRemoveActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableBulkRemoveActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::BulkRemove");
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceTableExportAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableExportAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableExportAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.ExportActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.ExportActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableExportActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Export");
        actionDef.setIsContainedRelationAction(true);
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceTableCreateAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableCreateAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableCreateAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableCreateActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Create::Open");
        actionDef.setIsContainedRelationAction(true);
        action.setActionDefinition(actionDef);

        // Set target page definition - find from RelationFeatureForm using discriminated lookup
        try {
            PageDefinition formPage = ctx.equivalentDiscriminated(relation, PageDefinition.class, RELATION_FEATURE_FORM, null);
            if (formPage != null) {
                action.setTargetPageDefinition(formPage);
            }
        } catch (Exception e) {
            LOG.debug("Could not find RelationFeatureForm for: {}", relation.getName());
        }

        return action;
    }

    private Action createTabularReferenceTableInlineCreateRowAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableInlineCreateRowAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableInlineCreateRowAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.InlineCreateRowActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.InlineCreateRowActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableInlineCreateRowActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Inline::Create::Row");
        actionDef.setIsContainedRelationAction(true);
        if (relation.getTarget() instanceof TransferObjectType) {
            TransferObjectType tot = (TransferObjectType) relation.getTarget();
            ClassType classType = ctx.equivalent(tot, ClassType.class);
            actionDef.setTargetType(classType);
        }
        action.setActionDefinition(actionDef);

        // Set target page definition - find from RelationFeatureForm using discriminated lookup
        try {
            PageDefinition formPage = ctx.equivalentDiscriminated(relation, PageDefinition.class, RELATION_FEATURE_FORM, null);
            if (formPage != null) {
                action.setTargetPageDefinition(formPage);
            }
        } catch (Exception e) {
            LOG.debug("Could not find RelationFeatureForm for: {}", relation.getName());
        }

        return action;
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
