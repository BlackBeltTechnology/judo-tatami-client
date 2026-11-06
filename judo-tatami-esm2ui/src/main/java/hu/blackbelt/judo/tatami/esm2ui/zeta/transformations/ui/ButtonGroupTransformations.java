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
import hu.blackbelt.judo.meta.esm.ui.ActionGroupAlignment;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectForm;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;
import hu.blackbelt.judo.meta.ui.Alignment;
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

            ButtonGroup target = ctx.createTarget(ButtonGroup.class, source, BUTTON_GROUP);

            // Determine where to add the button group
            if (source.getActionContainer() != null) {
                if (source.getActionContainer() instanceof TransferObjectView) {
                    // Use named equivalent to get the PageContainer created by TransferObjectViewPageContainer rule
                    PageContainer pageContainer = ctx.equivalent(source.getActionContainer(), TRANSFER_OBJECT_VIEW_PAGE_CONTAINER);
                    if (pageContainer != null) {
                        pageContainer.getActionButtonGroups().add(target);
                    }
                } else if (source.getActionContainer() instanceof TransferObjectForm) {
                    // Use named equivalent to get the PageContainer created by TransferObjectFormPageContainer rule
                    PageContainer pageContainer = ctx.equivalent(source.getActionContainer(), TRANSFER_OBJECT_FORM_PAGE_CONTAINER);
                    if (pageContainer != null) {
                        pageContainer.getActionButtonGroups().add(target);
                    }
                }
            } else {
                // Add to parent container's children
                addToContainer(source, target, ctx);
            }

            // Set visual properties - ETL: t.setVisualProperties(s)
            hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.ui.UiVisualElementExtensions.setVisualProperties(
                    target, source, new java.util.HashMap<>());
            // Set conditional properties (enabledBy, hiddenBy)
            hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.ui.UiVisualElementExtensions.setConditionalProperties(
                    target, source, ctx);

            // Set icon
            Icon icon = ctx.equivalent(source, VISUAL_ELEMENT_ICON);
            target.setIcon(icon);

            // Set featured actions count
            if (source.getFeaturedActions() > 0) {
                target.setFeaturedActions(source.getFeaturedActions());
            }

            // ETL: t.isFab = s.isFloatingActionButton; t.alignment = s.getUiActionGroupAlignment();
            target.setIsFab(source.isIsFloatingActionButton());
            target.setAlignment(toUiAlignment(source.getAlignment()));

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

    /**
     * ETL: ESM!esm::ui::ActionGroup getUiActionGroupAlignment() (visualElement.eol).
     * Corner literals map 1:1; anything else (including unset) is BOTTOM_RIGHT.
     */
    static Alignment toUiAlignment(ActionGroupAlignment alignment) {
        if (alignment == ActionGroupAlignment.TOP_LEFT) {
            return Alignment.TOP_LEFT;
        } else if (alignment == ActionGroupAlignment.TOP_RIGHT) {
            return Alignment.TOP_RIGHT;
        } else if (alignment == ActionGroupAlignment.BOTTOM_LEFT) {
            return Alignment.BOTTOM_LEFT;
        }
        return Alignment.BOTTOM_RIGHT;
    }

    /**
     * Add ButtonGroup to its parent UI container.
     * ETL: s.eContainer.uiContainer().children.add(t)
     * uiContainer() dispatches based on source type to get the correct Flex equivalent.
     */
    private void addToContainer(ActionGroup source, ButtonGroup target,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (source.eContainer() instanceof hu.blackbelt.judo.meta.esm.ui.VisualElement) {
            hu.blackbelt.judo.meta.esm.ui.VisualElement esmContainer =
                (hu.blackbelt.judo.meta.esm.ui.VisualElement) source.eContainer();
            // Use named lookups matching ETL's uiContainer() dispatch
            hu.blackbelt.judo.meta.ui.VisualElement uiContainer = null;
            if (esmContainer instanceof TransferObjectForm) {
                uiContainer = ctx.equivalent(esmContainer, TRANSFER_OBJECT_FORM_VISUAL_ELEMENT);
            } else if (esmContainer instanceof TransferObjectView) {
                uiContainer = ctx.equivalent(esmContainer, TRANSFER_OBJECT_VIEW_VISUAL_ELEMENT);
            } else if (esmContainer instanceof hu.blackbelt.judo.meta.esm.ui.TransferObjectTable) {
                uiContainer = ctx.equivalent(esmContainer, TRANSFER_OBJECT_TABLE_VISUAL_ELEMENT);
            } else if (esmContainer instanceof hu.blackbelt.judo.meta.esm.ui.Group) {
                uiContainer = ctx.equivalent(esmContainer, GROUP);
            } else if (esmContainer instanceof hu.blackbelt.judo.meta.esm.ui.TabBar) {
                uiContainer = ctx.equivalent(esmContainer, TAB_BAR);
            }
            if (uiContainer instanceof hu.blackbelt.judo.meta.ui.Container) {
                ((hu.blackbelt.judo.meta.ui.Container) uiContainer).getChildren().add(target);
            }
        }
    }
}
