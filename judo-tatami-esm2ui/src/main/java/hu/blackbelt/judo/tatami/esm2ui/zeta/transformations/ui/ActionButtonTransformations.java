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
    @Greedy
    @Extends(ABSTRACT_VISUAL_ELEMENT_ACTION_DEFINITION)
    @Guard(method = "isSubmitAction")
    public TransformFunction<ActionButton, CustomActionDefinition> actionButtonSubmitActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            CustomActionDefinition target = ctx.createTarget(CustomActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/ActionButtonSubmitActionDefinition");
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
    @Greedy
    @Extends(ABSTRACT_VISUAL_ELEMENT_ACTION_DEFINITION)
    @Guard(method = "isCancelAction")
    public TransformFunction<ActionButton, BackActionDefinition> actionButtonCancelActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            BackActionDefinition target = ctx.createTarget(BackActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/ActionButtonCancelActionDefinition");

            LOG.debug("ActionButtonCancelActionDefinition: {}", target.getName());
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

            Button target = ctx.createTarget(Button.class);

            // Add to parent container
            addToContainer(source, target, ctx);

            // Set visual properties
            target.setName(source.getName());
            if (source.getLabel() != null) {
                target.setLabel(source.getLabel());
            }

            // Set icon
            Icon icon = ctx.equivalent(source, Icon.class);
            target.setIcon(icon);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/ActionButtonVisualElement");

            // Set action definition based on action type
            if (source.getAction() == Action.SUBMIT) {
                CustomActionDefinition submitAction = ctx.equivalent(source, CustomActionDefinition.class);
                target.setActionDefinition(submitAction);
                target.setButtonStyle("contained");
            } else if (source.getAction() == Action.CANCEL) {
                BackActionDefinition cancelAction = ctx.equivalent(source, BackActionDefinition.class);
                target.setActionDefinition(cancelAction);
                target.setButtonStyle("text");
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

    public boolean isGenerated(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof ActionButton)) {
            return false;
        }
        ActorType actorType = ctx.getAttribute("actorType");
        return isGenerated((ActionButton) eObject, actorType);
    }

    // ==================== Helper Methods ====================

    private boolean isGenerated(ActionButton source, ActorType actorType) {
        // Check if the visual element has an associated TransferObjectType that is generated for this actorType
        TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
        if (tot == null) {
            return false;
        }
        return EsmClassExtensions.isGenerated(tot, actorType);
    }

    private void addToContainer(ActionButton source, Button target,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (source.eContainer() instanceof hu.blackbelt.judo.meta.esm.ui.Container) {
            hu.blackbelt.judo.meta.esm.ui.Container esmContainer =
                (hu.blackbelt.judo.meta.esm.ui.Container) source.eContainer();
            hu.blackbelt.judo.meta.ui.Container uiContainer = ctx.equivalent(esmContainer,
                hu.blackbelt.judo.meta.ui.Container.class);
            if (uiContainer != null) {
                uiContainer.getChildren().add(target);
            }
        }
    }
}
