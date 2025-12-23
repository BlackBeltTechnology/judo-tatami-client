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
import hu.blackbelt.judo.meta.esm.ui.Group;
import hu.blackbelt.judo.meta.esm.ui.SwitchView;
import hu.blackbelt.judo.meta.ui.ButtonGroup;
import hu.blackbelt.judo.meta.ui.Flex;
import hu.blackbelt.judo.meta.ui.Frame;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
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
 * Transformation rules for ESM Group to UI Flex.
 *
 * <p>ETL Source: transformations/ui/modules/ui/group.etl</p>
 */
@TransformationContext(
    source = Group.class,
    target = Flex.class
)
public class GroupTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(GroupTransformations.class);

    public GroupTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Group Frame ====================

    @TransformRule(
        name = "GroupFrame",
        description = "Transform ESM Group to UI Frame"
    )
    @Lazy
    @Greedy
    public TransformFunction<Group, Frame> groupFrame() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Frame target = ctx.createTarget(Frame.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/GroupFrame");

            return target;
        };
    }

    // ==================== Group Visual Element ====================

    @TransformRule(
        name = GROUP,
        description = "Transform ESM Group to UI Flex"
    )
    @Greedy
    @Extends(ABSTRACT_CONTAINER_VISUAL_ELEMENT)
    @Guard(method = "isGenerated")
    public TransformFunction<Group, Flex> groupVisualElement() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Flex target = ctx.createTarget(Flex.class);

            // Set name (required) - from AbstractContainerVisualElement
            target.setName(source.getName());
            target.setLabel(source.getLabel() != null ? source.getLabel() : source.getName());
            target.setSourceId(IdExtensions.getId(source));

            // Set direction/layout
            if (source.getLayout() == hu.blackbelt.judo.meta.esm.ui.Layout.HORIZONTAL) {
                target.setDirection(hu.blackbelt.judo.meta.ui.Axis.HORIZONTAL);
            } else {
                target.setDirection(hu.blackbelt.judo.meta.ui.Axis.VERTICAL);
            }

            // Don't add to container if parent is a SwitchView
            if (!(source.eContainer() instanceof SwitchView)) {
                // Handle frame
                if (source.isFrame()) {
                    Frame frame = ctx.equivalent(source, Frame.class);
                    target.setFrame(frame);
                }

                // Add to parent container
                addToContainer(source, target, ctx);
            }

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/GroupVisualElement");

            LOG.debug("GroupVisualElement: {}", target.getName());
            return target;
        };
    }

    // ==================== Group Button Group ====================

    @TransformRule(
        name = "GroupButtonGroup",
        description = "Transform ESM Group to UI ButtonGroup for actions"
    )
    @Lazy
    @Greedy
    @Guard(method = "hasPerformableActions")
    public TransformFunction<Group, ButtonGroup> groupButtonGroup() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            ButtonGroup target = ctx.createTarget(ButtonGroup.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/GroupButtonGroup");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::GroupActions");
            target.setLabel("Actions");

            LOG.debug("GroupButtonGroup: {}", target.getName());
            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean isGenerated(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof Group)) {
            return false;
        }
        Group source = (Group) eObject;
        // Check if the visual element has an associated TransferObjectType
        return EsmVisualElementExtensions.getTransferObjectType(source) != null;
    }

    public boolean hasPerformableActions(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof Group)) {
            return false;
        }
        Group source = (Group) eObject;
        return source.getPerformableActions() != null && !source.getPerformableActions().isEmpty();
    }

    // ==================== Helper Methods ====================

    private void addToContainer(Group source, Flex target,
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
