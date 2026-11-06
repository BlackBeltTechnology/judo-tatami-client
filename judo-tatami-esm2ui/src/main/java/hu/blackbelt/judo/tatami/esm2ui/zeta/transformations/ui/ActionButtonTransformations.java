package hu.blackbelt.judo.tatami.esm2ui.zeta.transformations.ui;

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
import hu.blackbelt.judo.meta.esm.ui.Action;
import hu.blackbelt.judo.meta.esm.ui.ActionButton;
import hu.blackbelt.judo.meta.ui.BackActionDefinition;
import hu.blackbelt.judo.meta.ui.Button;
import hu.blackbelt.judo.meta.ui.CustomActionDefinition;
import hu.blackbelt.judo.meta.ui.Icon;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmClassExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmVisualElementExtensions;
import hu.blackbelt.judo.zeta.annotation.Extends;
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
 * Transformation rules for ESM ActionButton to UI Button and ActionDefinitions.
 *
 * <p>ETL Source: transformations/ui/modules/ui/actionButton.etl</p>
 */
@TransformationContext(
    source = ActionButton.class,
    target = Button.class
)
public class ActionButtonTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(ActionButtonTransformations.class);

    public ActionButtonTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Action Button Submit Action Definition ====================

    @TransformRule(
        name = "ActionButtonSubmitActionDefinition",
        description = "Transform ESM ActionButton with SUBMIT action to UI CustomActionDefinition"
    )
    @Lazy
    @Extends(ABSTRACT_VISUAL_ELEMENT_ACTION_DEFINITION)
    public TransformFunction<ActionButton, CustomActionDefinition> actionButtonSubmitActionDefinition() {
        return (source, ctx) -> {
            CustomActionDefinition target = ctx.createTarget(CustomActionDefinition.class, source, "ActionButtonSubmitActionDefinition");

            // ETL: AbstractVisualElementActionDefinition sets name = s.fqName() + "::" + t.resolveActionNameAnchor(null)
            // For CustomActionDefinition, resolveActionNameAnchor returns "Action" (the default)
            target.setName(EsmVisualElementExtensions.fqName(source) + "::Action");
            target.setSourceId(EsmVisualElementExtensions.getID(source));
            target.setActionName("SUBMIT");

            LOG.debug("ActionButtonSubmitActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Action Button Cancel Action Definition ====================

    @TransformRule(
        name = "ActionButtonCancelActionDefinition",
        description = "Transform ESM ActionButton with CANCEL action to UI BackActionDefinition"
    )
    @Lazy
    @Extends(ABSTRACT_VISUAL_ELEMENT_ACTION_DEFINITION)
    public TransformFunction<ActionButton, BackActionDefinition> actionButtonCancelActionDefinition() {
        return (source, ctx) -> {
            BackActionDefinition target = ctx.createTarget(BackActionDefinition.class, source, "ActionButtonCancelActionDefinition");

            // ETL: AbstractVisualElementActionDefinition sets name = s.fqName() + "::" + t.resolveActionNameAnchor(null)
            // For BackActionDefinition, resolveActionNameAnchor returns "Back"
            target.setName(EsmVisualElementExtensions.fqName(source) + "::Back");
            target.setSourceId(EsmVisualElementExtensions.getID(source));

            LOG.debug("ActionButtonCancelActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Action Button Virtual Action Definition ====================

    @TransformRule(
        name = "ActionButtonVirtualActionDefinition",
        description = "Transform ESM ActionButton with VIRTUAL action to UI CustomActionDefinition"
    )
    @Lazy
    @Extends(ABSTRACT_VISUAL_ELEMENT_ACTION_DEFINITION)
    public TransformFunction<ActionButton, CustomActionDefinition> actionButtonVirtualActionDefinition() {
        return (source, ctx) -> {
            CustomActionDefinition target = ctx.createTarget(CustomActionDefinition.class, source, "ActionButtonVirtualActionDefinition");

            target.setName(EsmVisualElementExtensions.fqName(source) + "::Action");
            target.setSourceId(EsmVisualElementExtensions.getID(source));
            target.setActionName("VIRTUAL");

            LOG.debug("ActionButtonVirtualActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Action Button Visual Element ====================

    @TransformRule(
        name = ACTION_BUTTON,
        description = "Transform ESM ActionButton to UI Button"
    )
    @Greedy
    @Guard(method = "isGenerated")
    public TransformFunction<ActionButton, Button> actionButtonVisualElement() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Button target = ctx.createTarget(Button.class, source, ACTION_BUTTON);

            // Add to parent container
            addToContainer(source, target, ctx);

            // Set visual properties
            target.setName(source.getName());
            if (source.getLabel() != null) {
                target.setLabel(source.getLabel());
            }

            // Set layout properties (col, row)
            target.setCol((double) source.getCol());
            target.setRow((double) source.getRow());

            // Set fit if defined
            if (source.getFit() != null) {
                target.setFit(asUiFit(source.getFit()));
            }

            target.setStretch(asUiStretch(source.getStretch()));

            // Set isInCard - ETL: t.isInCard = s.isInCard()
            target.setIsInCard(EsmVisualElementExtensions.isInCard(source));

            // ETL: if (component.customImplementation.isDefined()) self.customImplementation = component.customImplementation
            // isDefined() on EBoolean is always true (primitives are never null), so always set value
            target.setCustomImplementation(source.isCustomImplementation());

            // Set conditional properties (enabledBy, hiddenBy, etc.) - ETL: t.setVisualProperties(s)
            hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.ui.UiVisualElementExtensions.setConditionalProperties(target, source, ctx);

            // Set icon - ETL: s.equivalent("VisualElementIcon")
            Icon icon = ctx.equivalent(source, VISUAL_ELEMENT_ICON);
            target.setIcon(icon);

            // Set action definition based on action type
            LOG.debug("ActionButton action type: {} for {}", source.getAction(), source.getName());
            if (source.getAction() == Action.SUBMIT) {
                // ETL: s.equivalent("ActionButtonSubmitActionDefinition")
                CustomActionDefinition submitAction = ctx.equivalent(source, "ActionButtonSubmitActionDefinition");
                target.setActionDefinition(submitAction);
                target.setButtonStyle("contained");
            } else if (source.getAction() == Action.CANCEL) {
                // ETL: s.equivalent("ActionButtonCancelActionDefinition")
                BackActionDefinition cancelAction = ctx.equivalent(source, "ActionButtonCancelActionDefinition");
                target.setActionDefinition(cancelAction);
                target.setButtonStyle("text");
            } else if (source.getAction() == Action.VIRTUAL) {
                // ETL: s.equivalent("ActionButtonVirtualActionDefinition")
                CustomActionDefinition virtualAction = ctx.equivalent(source, "ActionButtonVirtualActionDefinition");
                target.setActionDefinition(virtualAction);
                target.setButtonStyle("contained");
            }

            LOG.debug("ActionButtonVisualElement: {}", target.getName());
            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean isSubmitAction(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof ActionButton)) {
            return false;
        }
        ActionButton source = (ActionButton) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        return source.getAction() == Action.SUBMIT && isGenerated(source, actorType);
    }

    public boolean isCancelAction(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof ActionButton)) {
            return false;
        }
        ActionButton source = (ActionButton) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        return source.getAction() == Action.CANCEL && isGenerated(source, actorType);
    }

    public boolean isVirtualAction(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof ActionButton)) {
            return false;
        }
        ActionButton source = (ActionButton) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        return source.getAction() == Action.VIRTUAL && isGenerated(source, actorType);
    }

    public boolean isGenerated(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof ActionButton)) {
            return false;
        }
        ActorType actorType = ctx.getAttribute("actorType");
        return isGenerated((ActionButton) eObject, actorType);
    }

    // ==================== Helper Methods ====================

    private boolean isGenerated(ActionButton source, ActorType actorType) {
        TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
        return (tot != null) && EsmClassExtensions.isGenerated(tot, actorType);
    }

    /**
     * Add ActionButton to its parent UI container.
     * ETL: s.eContainer.uiContainer().children.add(t)
     * uiContainer() dispatches based on source type to get the correct Flex equivalent.
     */
    private void addToContainer(ActionButton source, Button target,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (source.eContainer() instanceof hu.blackbelt.judo.meta.esm.ui.VisualElement) {
            hu.blackbelt.judo.meta.esm.ui.VisualElement esmContainer =
                (hu.blackbelt.judo.meta.esm.ui.VisualElement) source.eContainer();
            // Use named lookups matching ETL's uiContainer() dispatch
            hu.blackbelt.judo.meta.ui.VisualElement uiContainer = null;
            if (esmContainer instanceof hu.blackbelt.judo.meta.esm.ui.TransferObjectForm) {
                uiContainer = ctx.equivalent(esmContainer, TRANSFER_OBJECT_FORM_VISUAL_ELEMENT);
            } else if (esmContainer instanceof hu.blackbelt.judo.meta.esm.ui.TransferObjectView) {
                uiContainer = ctx.equivalent(esmContainer, TRANSFER_OBJECT_VIEW_VISUAL_ELEMENT);
            } else if (esmContainer instanceof hu.blackbelt.judo.meta.esm.ui.TransferObjectTable) {
                uiContainer = ctx.equivalent(esmContainer, TRANSFER_OBJECT_TABLE_VISUAL_ELEMENT);
            } else if (esmContainer instanceof hu.blackbelt.judo.meta.esm.ui.Group) {
                uiContainer = ctx.equivalent(esmContainer, GROUP);
            } else if (esmContainer instanceof hu.blackbelt.judo.meta.esm.ui.TabBar) {
                uiContainer = ctx.equivalent(esmContainer, TAB_BAR);
            } else if (esmContainer instanceof hu.blackbelt.judo.meta.esm.ui.ActionGroup) {
                hu.blackbelt.judo.meta.ui.ButtonGroup bg = ctx.equivalent(esmContainer, BUTTON_GROUP);
                if (bg != null) {
                    bg.getButtons().add(target);
                }
                return;
            }
            if (uiContainer instanceof hu.blackbelt.judo.meta.ui.Container) {
                ((hu.blackbelt.judo.meta.ui.Container) uiContainer).getChildren().add(target);
            }
        }
    }

    private Icon createIcon(ActionButton source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, "ActionButtonIcon");
        Icon icon = ctx.createTarget(Icon.class, id);
        icon.setIconName(source.getIconName());
        icon.setName(source.getName() + "::Icon");
        return icon;
    }

    private CustomActionDefinition createSubmitActionDefinition(ActionButton source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, "SubmitActionDefinition");
        CustomActionDefinition action = ctx.createTarget(CustomActionDefinition.class, id);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::ActionButtonSubmitActionDefinition");
        action.setSourceId(IdExtensions.getId(source));
        action.setActionName("SUBMIT");
        return action;
    }

    private BackActionDefinition createCancelActionDefinition(ActionButton source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, "CancelActionDefinition");
        BackActionDefinition action = ctx.createTarget(BackActionDefinition.class, id);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::ActionButtonCancelActionDefinition");
        action.setSourceId(IdExtensions.getId(source));
        return action;
    }

    private CustomActionDefinition createCustomActionDefinition(ActionButton source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, "CustomActionDefinition");
        CustomActionDefinition action = ctx.createTarget(CustomActionDefinition.class, id);
        String actionName = source.getAction() != null ? source.getAction().name() : "CUSTOM";
        action.setName(EsmVisualElementExtensions.fqName(source) + "::ActionButton" + actionName + "ActionDefinition");
        action.setSourceId(IdExtensions.getId(source));
        action.setActionName(actionName);
        return action;
    }

    // ==================== Enum Conversion Helpers ====================

    private hu.blackbelt.judo.meta.ui.Fit asUiFit(hu.blackbelt.judo.meta.esm.ui.Fit fit) {
        if (fit == null) {
            return hu.blackbelt.judo.meta.ui.Fit.LOOSE;
        }
        switch (fit) {
            case TIGHT: return hu.blackbelt.judo.meta.ui.Fit.TIGHT;
            case LOOSE: return hu.blackbelt.judo.meta.ui.Fit.LOOSE;
            default: return hu.blackbelt.judo.meta.ui.Fit.LOOSE;
        }
    }

    private hu.blackbelt.judo.meta.ui.Stretch asUiStretch(hu.blackbelt.judo.meta.esm.ui.Stretch stretch) {
        if (stretch == null) {
            return hu.blackbelt.judo.meta.ui.Stretch.BOTH;
        }
        switch (stretch) {
            case NONE: return hu.blackbelt.judo.meta.ui.Stretch.NONE;
            case HORIZONTAL: return hu.blackbelt.judo.meta.ui.Stretch.HORIZONTAL;
            case VERTICAL: return hu.blackbelt.judo.meta.ui.Stretch.VERTICAL;
            default: return hu.blackbelt.judo.meta.ui.Stretch.BOTH;
        }
    }
}
