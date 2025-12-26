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
import hu.blackbelt.judo.meta.ui.Button;
import hu.blackbelt.judo.meta.ui.ButtonGroup;
import hu.blackbelt.judo.meta.ui.CancelActionDefinition;
import hu.blackbelt.judo.meta.ui.DeleteActionDefinition;
import hu.blackbelt.judo.meta.ui.Flex;
import hu.blackbelt.judo.meta.ui.Icon;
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
            target.setName(fqName(source));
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
        description = "Transform TransferObjectView to BackActionDefinition",
        targetTypes = BackActionDefinition.class
    )
    @Lazy
    @Greedy
    @Guard(method = "viewGuard")
    public TransformFunction<TransferObjectView, BackActionDefinition> transferObjectViewBackActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            BackActionDefinition target = ctx.createTarget(BackActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectViewBackActionDefinition");
            target.setName(fqName(source) + "::Back");

            LOG.debug("TransferObjectViewBackActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Refresh Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_VIEW_REFRESH_ACTION_DEFINITION,
        description = "Transform TransferObjectView to RefreshActionDefinition",
        targetTypes = RefreshActionDefinition.class
    )
    @Lazy
    @Greedy
    @Guard(method = "viewGuard")
    public TransformFunction<TransferObjectView, RefreshActionDefinition> transferObjectViewRefreshActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            RefreshActionDefinition target = ctx.createTarget(RefreshActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectViewRefreshActionDefinition");
            target.setName(fqName(source) + "::Refresh");

            LOG.debug("TransferObjectViewRefreshActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Update Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_VIEW_UPDATE_ACTION_DEFINITION,
        description = "Transform TransferObjectView to UpdateActionDefinition",
        targetTypes = UpdateActionDefinition.class
    )
    @Lazy
    @Greedy
    @Guard(method = "viewGuard")
    public TransformFunction<TransferObjectView, UpdateActionDefinition> transferObjectViewUpdateActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            UpdateActionDefinition target = ctx.createTarget(UpdateActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectViewUpdateActionDefinition");
            target.setName(fqName(source) + "::Update");

            LOG.debug("TransferObjectViewUpdateActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Cancel Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_VIEW_CANCEL_ACTION_DEFINITION,
        description = "Transform TransferObjectView to CancelActionDefinition",
        targetTypes = CancelActionDefinition.class
    )
    @Lazy
    @Greedy
    @Guard(method = "viewGuard")
    public TransformFunction<TransferObjectView, CancelActionDefinition> transferObjectViewCancelActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            CancelActionDefinition target = ctx.createTarget(CancelActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectViewCancelActionDefinition");
            target.setName(fqName(source) + "::Cancel");

            LOG.debug("TransferObjectViewCancelActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Delete Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_VIEW_DELETE_ACTION_DEFINITION,
        description = "Transform TransferObjectView to DeleteActionDefinition",
        targetTypes = DeleteActionDefinition.class
    )
    @Lazy
    @Greedy
    @Guard(method = "viewGuard")
    public TransformFunction<TransferObjectView, DeleteActionDefinition> transferObjectViewDeleteActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            DeleteActionDefinition target = ctx.createTarget(DeleteActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectViewDeleteActionDefinition");
            target.setName(fqName(source) + "::Delete");

            LOG.debug("TransferObjectViewDeleteActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Button Group ====================

    @TransformRule(
        name = "TransferObjectViewButtonGroup",
        description = "Transform TransferObjectView to ButtonGroup for page actions",
        targetTypes = ButtonGroup.class
    )
    @Greedy
    @Guard(method = "viewGuard")
    public TransformFunction<TransferObjectView, ButtonGroup> transferObjectViewButtonGroup() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            ButtonGroup target = ctx.createTarget(ButtonGroup.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectViewButtonGroup");
            target.setName(fqName(source) + "::PageActions");
            target.setLabel("Actions");

            // Add buttons for each action
            target.getButtons().add(createBackButton(source, actorType, ctx));
            target.getButtons().add(createRefreshButton(source, actorType, ctx));
            target.getButtons().add(createDeleteButton(source, actorType, ctx));
            target.getButtons().add(createCancelButton(source, actorType, ctx));
            target.getButtons().add(createUpdateButton(source, actorType, ctx));

            // Add to PageContainer's actionButtonGroups
            // Look up the PageContainer from viewContainerMap
            @SuppressWarnings("unchecked")
            java.util.Map<Object, PageContainer> viewContainerMap = ctx.getAttribute("viewContainerMap");
            PageContainer pageContainer = viewContainerMap != null ? viewContainerMap.get(source) : null;
            if (pageContainer != null) {
                pageContainer.getActionButtonGroups().add(target);
            }

            LOG.debug("TransferObjectViewButtonGroup: {}", target.getName());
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

    /**
     * Get the fully qualified name for a TransferObjectView.
     * This follows the ETL pattern: container.fqName() + "::" + self.name
     */
    private String fqName(TransferObjectView view) {
        TransferObjectType owner = getOwner(view);
        if (owner == null) {
            return view.getName();
        }
        return fqName(owner) + "::" + view.getName();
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

    private Button createBackButton(TransferObjectView source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Button button = ctx.create(Button.class);
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectViewBackButton");
        button.setName(fqName(source) + "::Back");
        button.setLabel("Back");

        // Set icon
        Icon icon = ctx.create(Icon.class);
        icon.setIconName("arrow-left");
        icon.setName(source.getName() + "::BackIcon");
        IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectViewBackButtonIcon");
        button.setIcon(icon);

        // Set action definition - create inline to avoid null from lazy lookup
        BackActionDefinition actionDef = ctx.create(BackActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectViewBackButtonActionDef");
        actionDef.setName(fqName(source) + "::Back");
        button.setActionDefinition(actionDef);

        return button;
    }

    private Button createRefreshButton(TransferObjectView source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Button button = ctx.create(Button.class);
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectViewRefreshButton");
        button.setName(fqName(source) + "::Refresh");
        button.setLabel("Refresh");

        // Set icon
        Icon icon = ctx.create(Icon.class);
        icon.setIconName("refresh");
        icon.setName(source.getName() + "::RefreshIcon");
        IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectViewRefreshButtonIcon");
        button.setIcon(icon);

        // Set action definition - create inline
        RefreshActionDefinition actionDef = ctx.create(RefreshActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectViewRefreshButtonActionDef");
        actionDef.setName(fqName(source) + "::Refresh");
        button.setActionDefinition(actionDef);

        return button;
    }

    private Button createDeleteButton(TransferObjectView source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Button button = ctx.create(Button.class);
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectViewDeleteButton");
        button.setName(fqName(source) + "::Delete");
        button.setLabel("Delete");

        // Set icon
        Icon icon = ctx.create(Icon.class);
        icon.setIconName("delete_forever");
        icon.setName(source.getName() + "::DeleteIcon");
        IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectViewDeleteButtonIcon");
        button.setIcon(icon);

        // Set action definition - create inline
        DeleteActionDefinition actionDef = ctx.create(DeleteActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectViewDeleteButtonActionDef");
        actionDef.setName(fqName(source) + "::Delete");
        button.setActionDefinition(actionDef);

        return button;
    }

    private Button createCancelButton(TransferObjectView source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Button button = ctx.create(Button.class);
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectViewCancelButton");
        button.setName(fqName(source) + "::Cancel");
        button.setLabel("Cancel");

        // Set icon
        Icon icon = ctx.create(Icon.class);
        icon.setIconName("cancel");
        icon.setName(source.getName() + "::CancelIcon");
        IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectViewCancelButtonIcon");
        button.setIcon(icon);

        // Set action definition - create inline
        CancelActionDefinition actionDef = ctx.create(CancelActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectViewCancelButtonActionDef");
        actionDef.setName(fqName(source) + "::Cancel");
        button.setActionDefinition(actionDef);

        return button;
    }

    private Button createUpdateButton(TransferObjectView source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Button button = ctx.create(Button.class);
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectViewUpdateButton");
        button.setName(fqName(source) + "::Update");
        button.setLabel("Save");

        // Set icon
        Icon icon = ctx.create(Icon.class);
        icon.setIconName("content-save");
        icon.setName(source.getName() + "::UpdateIcon");
        IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectViewUpdateButtonIcon");
        button.setIcon(icon);

        // Set action definition - create inline
        UpdateActionDefinition actionDef = ctx.create(UpdateActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectViewUpdateButtonActionDef");
        actionDef.setName(fqName(source) + "::Update");
        button.setActionDefinition(actionDef);

        return button;
    }
}
