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
import hu.blackbelt.judo.meta.esm.ui.ActionGroup;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectForm;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;
import hu.blackbelt.judo.meta.ui.ButtonGroup;
import hu.blackbelt.judo.meta.ui.Icon;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmVisualElementExtensions;
import hu.blackbelt.judo.zeta.annotation.Greedy;
import hu.blackbelt.judo.zeta.annotation.Guard;
import hu.blackbelt.judo.zeta.annotation.TransformRule;
import hu.blackbelt.judo.zeta.annotation.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.*;

/**
 * Transformation rules for ESM ActionGroup to UI ButtonGroup.
 *
 * <p>ETL Source: transformations/ui/modules/ui/buttonGroup.etl</p>
 */
@TransformationContext(
    source = ActionGroup.class,
    target = ButtonGroup.class
)
public class ButtonGroupTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(ButtonGroupTransformations.class);

    public ButtonGroupTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Button Group Visual Element ====================

    @TransformRule(
        name = BUTTON_GROUP,
        description = "Transform ESM ActionGroup to UI ButtonGroup"
    )
    @Greedy
    @Guard(method = "isGenerated")
    public TransformFunction<ActionGroup, ButtonGroup> buttonGroupVisualElement() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            ButtonGroup target = ctx.createTarget(ButtonGroup.class);

            // Determine where to add the button group
            if (source.getActionContainer() != null) {
                if (source.getActionContainer() instanceof TransferObjectView) {
                    // Look up the PageContainer from the viewContainerMap in context
                    @SuppressWarnings("unchecked")
                    java.util.Map<Object, PageContainer> viewContainerMap = ctx.getAttribute("viewContainerMap");
                    PageContainer pageContainer = viewContainerMap != null ? viewContainerMap.get(source.getActionContainer()) : null;
                    if (pageContainer != null) {
                        pageContainer.getActionButtonGroups().add(target);
                    }
                } else if (source.getActionContainer() instanceof TransferObjectForm) {
                    // Look up the PageContainer from the formContainerMap in context
                    @SuppressWarnings("unchecked")
                    java.util.Map<Object, PageContainer> formContainerMap = ctx.getAttribute("formContainerMap");
                    PageContainer pageContainer = formContainerMap != null ? formContainerMap.get(source.getActionContainer()) : null;
                    if (pageContainer != null) {
                        pageContainer.getActionButtonGroups().add(target);
                    }
                }
            } else {
                // Add to parent container's children
                addToContainer(source, target, ctx);
            }

            // Set visual properties
            target.setName(source.getName());
            if (source.getLabel() != null) {
                target.setLabel(source.getLabel());
            }

            // Set icon
            Icon icon = ctx.equivalent(source, Icon.class);
            target.setIcon(icon);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/ButtonGroupVisualElement");

            // Set featured actions count
            if (source.getFeaturedActions() > 0) {
                target.setFeaturedActions(source.getFeaturedActions());
            }

            LOG.debug("ButtonGroupVisualElement: {}", target.getName());
            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean isGenerated(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof ActionGroup)) {
            return false;
        }
        ActionGroup source = (ActionGroup) eObject;
        // Check if the visual element has an associated TransferObjectType
        return EsmVisualElementExtensions.getTransferObjectType(source) != null;
    }

    // ==================== Helper Methods ====================

    private void addToContainer(ActionGroup source, ButtonGroup target,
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
