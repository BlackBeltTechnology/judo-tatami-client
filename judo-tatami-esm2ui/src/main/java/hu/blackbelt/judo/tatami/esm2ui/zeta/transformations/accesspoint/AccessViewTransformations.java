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
import hu.blackbelt.judo.meta.ui.CancelActionDefinition;
import hu.blackbelt.judo.meta.ui.DeleteActionDefinition;
import hu.blackbelt.judo.meta.ui.Flex;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.meta.ui.PageContainerType;
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.meta.ui.RefreshActionDefinition;
import hu.blackbelt.judo.meta.ui.UpdateActionDefinition;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.RelationType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmActorTypeExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmClassExtensions;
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
            ActorType actorType = ctx.getAttribute("actorType");

            PageDefinition target = ctx.createTarget(PageDefinition.class);

            String id = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/AccessViewPageDefinition";
            IdExtensions.setId(target, id);
            target.setName(fqName(source) + "::AccessViewPage");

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

            // TODO: Add operation form actions (for each operationForm in targetView.getAllOperationForms())
            // TODO: Add tabular reference field actions (for each tabularReferenceField in targetView.getAllTabularReferenceFields())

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

            Action target = ctx.createTarget(Action.class);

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

            Action target = ctx.createTarget(Action.class);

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

            Action target = ctx.createTarget(Action.class);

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

            Action target = ctx.createTarget(Action.class);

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

            Action target = ctx.createTarget(Action.class);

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
            return false;
        }
        TransferObjectType targetType = (TransferObjectType) source.getTarget();
        if (!EsmClassExtensions.isViewDefined(targetType)) {
            return false;
        }

        // Check if access is exposed by the actor type
        return EsmActorTypeExtensions.getExposedRelations(actorType).contains(source);
    }

    // ==================== Helper Methods ====================

    private String fqName(Access access) {
        return access.getName();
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
        Action action = ctx.createTarget(Action.class);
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
        Action action = ctx.createTarget(Action.class);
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
        Action action = ctx.createTarget(Action.class);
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
        Action action = ctx.createTarget(Action.class);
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
        Action action = ctx.createTarget(Action.class);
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
        container.setLabel(view.getLabel() != null ? view.getLabel() : view.getName());
        container.setType(PageContainerType.VIEW);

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
}
