package hu.blackbelt.judo.tatami.esm2ui.zeta.transformations.visualelement;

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

import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.structure.Class;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.BackActionDefinition;
import hu.blackbelt.judo.meta.ui.CancelActionDefinition;
import hu.blackbelt.judo.meta.ui.DeleteActionDefinition;
import hu.blackbelt.judo.meta.ui.Flex;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.meta.ui.PageContainerType;
import hu.blackbelt.judo.meta.ui.RefreshActionDefinition;
import hu.blackbelt.judo.meta.ui.UpdateActionDefinition;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmActorTypeExtensions;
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
 * Transformation rules for ESM TransferObjectView to UI PageContainer and related elements.
 *
 * <p>ETL Source: transformations/ui/modules/visualelement/transferObjectView.etl</p>
 */
@TransformationContext(
    source = TransferObjectView.class,
    target = PageContainer.class
)
public class TransferObjectViewTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(TransferObjectViewTransformations.class);

    public TransferObjectViewTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Page Container ====================

    @TransformRule(
        name = TRANSFER_OBJECT_VIEW_PAGE_CONTAINER,
        description = "Transform ESM TransferObjectView to UI PageContainer"
    )
    @Guard(method = "viewGuard")
    public TransformFunction<TransferObjectView, PageContainer> transferObjectViewPageContainer() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            PageContainer target = ctx.createTarget(PageContainer.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectViewPageContainer");
            target.setName(fqName(getOwner(source)) + "::View");
            target.setLabel(getUiLabel(source));
            target.setType(PageContainerType.VIEW);

            // Set data element
            ClassType classType = ctx.equivalent(getOwner(source), ClassType.class);
            target.setDataElement(classType);

            // Add to application
            Application application = ctx.equivalent(actorType, Application.class);
            if (application != null) {
                application.getPageContainers().add(target);
            }

            // Add Flex child - the visual element that contains the view components
            // Create inline to avoid ctx.equivalent returning wrong type (e.g., FrameImpl)
            Flex flex = createViewFlex(source, actorType, ctx);
            target.getChildren().add(flex);

            // Set generateVisualPropertiesHook if defined
            if (source.isGenerateVisualPropertiesHook()) {
                target.setGenerateVisualPropertiesHook(true);
            }

            LOG.debug("TransferObjectViewPageContainer: {}", target.getName());
            return target;
        };
    }

    // ==================== Back Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_VIEW_BACK_ACTION_DEFINITION,
        description = "Transform TransferObjectView to BackActionDefinition"
    )
    @Lazy
    @Greedy
    @Guard(method = "viewGuard")
    public TransformFunction<TransferObjectView, BackActionDefinition> transferObjectViewBackActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            BackActionDefinition target = ctx.createTarget(BackActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectViewBackActionDefinition");
            target.setName(fqName(getOwner(source)) + "::View::Back");

            LOG.debug("TransferObjectViewBackActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Refresh Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_VIEW_REFRESH_ACTION_DEFINITION,
        description = "Transform TransferObjectView to RefreshActionDefinition"
    )
    @Lazy
    @Greedy
    @Guard(method = "viewGuard")
    public TransformFunction<TransferObjectView, RefreshActionDefinition> transferObjectViewRefreshActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            RefreshActionDefinition target = ctx.createTarget(RefreshActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectViewRefreshActionDefinition");
            target.setName(fqName(getOwner(source)) + "::View::Refresh");

            LOG.debug("TransferObjectViewRefreshActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Update Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_VIEW_UPDATE_ACTION_DEFINITION,
        description = "Transform TransferObjectView to UpdateActionDefinition"
    )
    @Lazy
    @Greedy
    @Guard(method = "viewGuard")
    public TransformFunction<TransferObjectView, UpdateActionDefinition> transferObjectViewUpdateActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            UpdateActionDefinition target = ctx.createTarget(UpdateActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectViewUpdateActionDefinition");
            target.setName(fqName(getOwner(source)) + "::View::Update");

            LOG.debug("TransferObjectViewUpdateActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Cancel Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_VIEW_CANCEL_ACTION_DEFINITION,
        description = "Transform TransferObjectView to CancelActionDefinition"
    )
    @Lazy
    @Greedy
    @Guard(method = "viewGuard")
    public TransformFunction<TransferObjectView, CancelActionDefinition> transferObjectViewCancelActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            CancelActionDefinition target = ctx.createTarget(CancelActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectViewCancelActionDefinition");
            target.setName(fqName(getOwner(source)) + "::View::Cancel");

            LOG.debug("TransferObjectViewCancelActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Delete Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_VIEW_DELETE_ACTION_DEFINITION,
        description = "Transform TransferObjectView to DeleteActionDefinition"
    )
    @Lazy
    @Greedy
    @Guard(method = "viewGuard")
    public TransformFunction<TransferObjectView, DeleteActionDefinition> transferObjectViewDeleteActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            DeleteActionDefinition target = ctx.createTarget(DeleteActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectViewDeleteActionDefinition");
            target.setName(fqName(getOwner(source)) + "::View::Delete");

            LOG.debug("TransferObjectViewDeleteActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean viewGuard(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof TransferObjectView)) {
            return false;
        }
        TransferObjectView source = (TransferObjectView) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        TransferObjectType owner = getOwner(source);
        return owner != null && isGenerated(owner, actorType);
    }

    // ==================== Helper Methods ====================

    private TransferObjectType getOwner(TransferObjectView view) {
        // The view is contained in a TransferObjectType
        EObject container = view.eContainer();
        if (container instanceof TransferObjectType) {
            return (TransferObjectType) container;
        }
        return null;
    }

    private boolean isGenerated(TransferObjectType type, ActorType actorType) {
        // Check if this transfer object type is part of the actor type's exposed types
        return EsmActorTypeExtensions.getTransferObjects(actorType).contains(type);
    }

    private String fqName(NamespaceElement element) {
        StringBuilder fqName = new StringBuilder(element.getName());
        EObject container = element.eContainer();
        while (container instanceof Package) {
            fqName.insert(0, ((Package) container).getName() + "::");
            container = container.eContainer();
        }
        return fqName.toString();
    }

    private String getUiLabel(TransferObjectView view) {
        if (view.getLabel() != null && !view.getLabel().isEmpty()) {
            return view.getLabel();
        }
        return view.getName();
    }

    private Flex createViewFlex(TransferObjectView source, ActorType actorType,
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
