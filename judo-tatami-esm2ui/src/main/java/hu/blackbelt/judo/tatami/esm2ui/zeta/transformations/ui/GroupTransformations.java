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
import hu.blackbelt.judo.meta.esm.ui.TabBar;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectForm;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;
import hu.blackbelt.judo.meta.ui.ButtonGroup;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.meta.ui.Flex;
import hu.blackbelt.judo.meta.ui.Frame;
import hu.blackbelt.judo.meta.ui.Icon;
import hu.blackbelt.judo.meta.ui.Tab;
import hu.blackbelt.judo.meta.ui.TabController;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmActorTypeExtensions;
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
            // Only set label if explicitly provided (don't fall back to name)
            if (source.getLabel() != null && !source.getLabel().isEmpty()) {
                target.setLabel(source.getLabel());
            }
            target.setSourceId(IdExtensions.getId(source));

            // Set sub-theme if defined
            if (source.getSubTheme() != null && !source.getSubTheme().isEmpty()) {
                target.setSubTheme(source.getSubTheme());
            }

            // Set stretch if defined
            if (source.getStretch() != null) {
                target.setStretch(asUiStretch(source.getStretch()));
            }

            // Set customImplementation
            if (source.isCustomImplementation()) {
                target.setCustomImplementation(true);
            }

            // Set layout properties
            target.setCol((double) source.getCol());
            target.setRow((double) source.getRow());

            // Calculate effective layout (handles parent inheritance for DEFAULT)
            hu.blackbelt.judo.meta.esm.ui.Layout effectiveLayout = getEffectiveLayout(source);

            // Set alignment properties based on effective layout direction
            // For HORIZONTAL: horizontal -> mainAxis, vertical -> crossAxis
            // For VERTICAL: vertical -> mainAxis, horizontal -> crossAxis
            boolean isHorizontal = effectiveLayout != hu.blackbelt.judo.meta.esm.ui.Layout.VERTICAL;
            if (isHorizontal) {
                target.setMainAxisAlignment(asUiMainAxisAlignmentFromHorizontal(source.getHorizontal()));
                target.setCrossAxisAlignment(asUiCrossAxisAlignmentFromVertical(source.getVertical()));
            } else {
                target.setMainAxisAlignment(asUiMainAxisAlignmentFromVertical(source.getVertical()));
                target.setCrossAxisAlignment(asUiCrossAxisAlignmentFromHorizontal(source.getHorizontal()));
            }

            // Override crossAxisAlignment to STRETCH when group has components
            // (all components in a vertical group stretch horizontally, all components in horizontal group stretch vertically)
            if (!source.getComponents().isEmpty()) {
                target.setCrossAxisAlignment(hu.blackbelt.judo.meta.ui.CrossAxisAlignment.STRETCH);
            }
            if (source.getFit() != null) {
                target.setFit(asUiFit(source.getFit()));
            }

            // Create icon inline if source has an iconName
            if (source.getIconName() != null && !source.getIconName().isEmpty()) {
                Icon icon = ctx.create(Icon.class);
                icon.setIconName(source.getIconName());
                icon.setName(source.getName() + "::Icon");
                IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/GroupIcon");
                target.setIcon(icon);
            }

            // Set direction/layout using effective layout
            if (effectiveLayout == hu.blackbelt.judo.meta.esm.ui.Layout.VERTICAL) {
                target.setDirection(hu.blackbelt.judo.meta.ui.Axis.VERTICAL);
            } else {
                target.setDirection(hu.blackbelt.judo.meta.ui.Axis.HORIZONTAL);
            }

            // Handle frame based on parent type
            // ETL: AbstractContainerVisualElement sets ContainerFrame for all containers with frame=true
            // ETL: GroupVisualElement sets GroupFrame only when NOT inside SwitchView (overwrites ContainerFrame)
            if (source.isFrame()) {
                try {
                    if (source.eContainer() instanceof SwitchView) {
                        // Groups inside SwitchView get ContainerFrame (from AbstractContainerVisualElement)
                        Frame frame = ctx.equivalentDiscriminated(source, Frame.class, CONTAINER_FRAME, null);
                        if (frame != null) {
                            target.setFrame(frame);
                            LOG.debug("GroupVisualElement: Set ContainerFrame for {} (inside SwitchView)", source.getName());
                        }
                    } else {
                        // Groups NOT inside SwitchView get GroupFrame
                        Frame frame = ctx.equivalentDiscriminated(source, Frame.class, "GroupFrame", null);
                        if (frame != null) {
                            target.setFrame(frame);
                            LOG.debug("GroupVisualElement: Set GroupFrame for {}", source.getName());
                        } else {
                            LOG.warn("GroupVisualElement: Frame is null for {} with isFrame=true", source.getName());
                        }
                    }
                } catch (Exception e) {
                    LOG.warn("GroupVisualElement: Failed to get Frame for {}: {}", source.getName(), e.getMessage());
                }
            }

            // Don't add to container if parent is a SwitchView
            if (!(source.eContainer() instanceof SwitchView)) {
                // Add to parent container
                addToContainer(source, target, ctx);
            }

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/GroupVisualElement");

            // If parent is TabBar, create the Tab inline to ensure proper ordering
            // (Flex must exist before Tab is created since Tab.element references the Flex)
            if (source.eContainer() instanceof TabBar) {
                TabBar tabBar = (TabBar) source.eContainer();
                TabController tabController = ctx.equivalent(tabBar, TabController.class);
                if (tabController != null) {
                    Tab tab = ctx.create(Tab.class);
                    tab.setElement(target);
                    tab.setName(target.getName());
                    tab.setSourceId(IdExtensions.getId(source));
                    IdExtensions.setId(tab, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/GroupTab");
                    tabController.getTabs().add(tab);
                    LOG.debug("GroupTab (inline): {}", tab.getName());
                }
            }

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

    // ==================== Group Tab (for TabBar) ====================

    @TransformRule(
        name = "GroupTab",
        description = "Transform ESM Group (inside TabBar) to UI Tab"
    )
    @Greedy
    @Guard(method = "isGroupInsideTabBar")
    public TransformFunction<Group, Tab> groupTab() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Tab target = ctx.createTarget(Tab.class);

            // Get parent TabBar and add this tab to it
            if (source.eContainer() instanceof TabBar) {
                TabBar tabBar = (TabBar) source.eContainer();
                TabController tabController = ctx.equivalent(tabBar, TabController.class);
                if (tabController != null) {
                    tabController.getTabs().add(target);
                }
            }

            // Set the element reference to the Group's Flex
            // First try to get from groupFlexMap (populated by GroupVisualElement rule)
            // Fall back to ctx.equivalent if needed
            @SuppressWarnings("unchecked")
            java.util.Map<Group, Flex> groupFlexMap = ctx.getAttribute("groupFlexMap");
            Flex groupFlex = null;
            if (groupFlexMap != null) {
                groupFlex = groupFlexMap.get(source);
            }
            if (groupFlex == null) {
                // Try to trigger the GroupVisualElement rule via equivalent
                try {
                    hu.blackbelt.judo.meta.ui.VisualElement element = ctx.equivalent(source, hu.blackbelt.judo.meta.ui.VisualElement.class);
                    if (element instanceof Flex) {
                        groupFlex = (Flex) element;
                    }
                } catch (Exception e) {
                    LOG.debug("Could not find Flex equivalent for Group: {}", source.getName());
                }
            }
            target.setElement(groupFlex);

            if (groupFlex != null) {
                target.setName(groupFlex.getName());
            } else {
                target.setName(source.getName());
            }

            target.setSourceId(IdExtensions.getId(source));

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/GroupTab");

            LOG.debug("GroupTab: {}", target.getName());
            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean isGroupInsideTabBar(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // Tab is now created inline in GroupVisualElement to ensure proper ordering
        // This guard always returns false to disable the separate GroupTab rule
        return false;
    }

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
        // Handle TabBar parent - the Flex is connected via Tab.element reference by GroupTab rule
        // so we don't need to add to container explicitly
        if (source.eContainer() instanceof TabBar) {
            return;
        }

        // Handle TransferObjectView parent - add to the view's Flex via viewContainerMap
        if (source.eContainer() instanceof TransferObjectView) {
            TransferObjectView view = (TransferObjectView) source.eContainer();
            @SuppressWarnings("unchecked")
            java.util.Map<Object, PageContainer> viewContainerMap = ctx.getAttribute("viewContainerMap");
            PageContainer pageContainer = viewContainerMap != null ? viewContainerMap.get(view) : null;
            if (pageContainer != null && !pageContainer.getChildren().isEmpty()) {
                hu.blackbelt.judo.meta.ui.VisualElement firstChild = pageContainer.getChildren().get(0);
                if (firstChild instanceof Flex) {
                    ((Flex) firstChild).getChildren().add(target);
                }
            }
            return;
        }

        // Handle TransferObjectForm parent - add to the form's Flex
        if (source.eContainer() instanceof TransferObjectForm) {
            TransferObjectForm form = (TransferObjectForm) source.eContainer();

            // Get the form's Flex from formFlexMap or trigger its creation
            Flex formFlex = getOrCreateFormFlex(form, ctx);
            if (formFlex != null) {
                formFlex.getChildren().add(target);
            }
            return;
        }

        if (source.eContainer() instanceof hu.blackbelt.judo.meta.esm.ui.Container) {
            hu.blackbelt.judo.meta.esm.ui.Container esmContainer =
                (hu.blackbelt.judo.meta.esm.ui.Container) source.eContainer();
            try {
                // Try to get as VisualElement first, then check if it's a Container
                hu.blackbelt.judo.meta.ui.VisualElement uiElement = ctx.equivalent(esmContainer,
                    hu.blackbelt.judo.meta.ui.VisualElement.class);
                if (uiElement instanceof hu.blackbelt.judo.meta.ui.Container) {
                    ((hu.blackbelt.judo.meta.ui.Container) uiElement).getChildren().add(target);
                } else if (uiElement instanceof Frame) {
                    // Frame is not a Container, but we can add to its container if it has one
                    LOG.debug("Parent is a Frame, not a Container - skipping addToContainer for {}", source.getName());
                }
            } catch (ClassCastException e) {
                LOG.debug("Could not cast equivalent to Container for {}: {}", source.getName(), e.getMessage());
            }
        }
    }

    /**
     * Gets the effective layout for a Group, handling parent inheritance for DEFAULT layout.
     * If layout is DEFAULT or null, inherits from parent. Defaults to HORIZONTAL if no parent has a layout.
     */
    private hu.blackbelt.judo.meta.esm.ui.Layout getEffectiveLayout(Group group) {
        if (group.getLayout() != null && group.getLayout() != hu.blackbelt.judo.meta.esm.ui.Layout.DEFAULT) {
            return group.getLayout();
        }
        // Layout is DEFAULT or null - inherit from parent
        org.eclipse.emf.ecore.EObject parent = group.eContainer();
        while (parent != null) {
            if (parent instanceof Group) {
                Group parentGroup = (Group) parent;
                if (parentGroup.getLayout() != null && parentGroup.getLayout() != hu.blackbelt.judo.meta.esm.ui.Layout.DEFAULT) {
                    return parentGroup.getLayout();
                }
            } else if (parent instanceof hu.blackbelt.judo.meta.esm.ui.Container) {
                // Check if container has a layout method (TabBar, TransferObjectForm, etc.)
                // For now, default to HORIZONTAL for these containers
                break;
            }
            parent = parent.eContainer();
        }
        // Default to HORIZONTAL if no explicit layout found
        return hu.blackbelt.judo.meta.esm.ui.Layout.HORIZONTAL;
    }

    /**
     * Gets or creates the Flex for a TransferObjectForm.
     * First checks formFlexMap, then tries to trigger the TransferObjectFormVisualElement rule.
     */
    private Flex getOrCreateFormFlex(TransferObjectForm form,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // First, check formFlexMap for existing Flex
        @SuppressWarnings("unchecked")
        java.util.Map<TransferObjectForm, Flex> formFlexMap = ctx.getAttribute("formFlexMap");
        if (formFlexMap != null && formFlexMap.containsKey(form)) {
            return formFlexMap.get(form);
        }

        // Try to trigger TransferObjectFormVisualElement rule via ctx.equivalent
        try {
            Flex flex = ctx.equivalent(form, Flex.class);
            if (flex != null) {
                return flex;
            }
        } catch (Exception e) {
            LOG.debug("Could not trigger TransferObjectFormVisualElement for form: {}", form.getName());
        }

        // Fall back to formContainerMap (for Flex created inline by AccessFormTransformations)
        @SuppressWarnings("unchecked")
        java.util.Map<Object, PageContainer> formContainerMap = ctx.getAttribute("formContainerMap");
        PageContainer pageContainer = formContainerMap != null ? formContainerMap.get(form) : null;
        if (pageContainer != null && !pageContainer.getChildren().isEmpty()) {
            hu.blackbelt.judo.meta.ui.VisualElement firstChild = pageContainer.getChildren().get(0);
            if (firstChild instanceof Flex) {
                return (Flex) firstChild;
            }
        }

        return null;
    }

    // ==================== Enum Conversion Helpers ====================

    private hu.blackbelt.judo.meta.ui.MainAxisAlignment asUiMainAxisAlignmentFromHorizontal(hu.blackbelt.judo.meta.esm.ui.Horizontal horizontal) {
        if (horizontal == null) {
            return hu.blackbelt.judo.meta.ui.MainAxisAlignment.START;
        }
        switch (horizontal) {
            case LEFT: return hu.blackbelt.judo.meta.ui.MainAxisAlignment.START;
            case RIGHT: return hu.blackbelt.judo.meta.ui.MainAxisAlignment.END;
            case CENTER: return hu.blackbelt.judo.meta.ui.MainAxisAlignment.CENTER;
            case SPACE_AROUND: return hu.blackbelt.judo.meta.ui.MainAxisAlignment.SPACEAROUND;
            case SPACE_BETWEEN: return hu.blackbelt.judo.meta.ui.MainAxisAlignment.SPACEBETWEEN;
            default: return hu.blackbelt.judo.meta.ui.MainAxisAlignment.START;
        }
    }

    private hu.blackbelt.judo.meta.ui.MainAxisAlignment asUiMainAxisAlignmentFromVertical(hu.blackbelt.judo.meta.esm.ui.Vertical vertical) {
        if (vertical == null) {
            return hu.blackbelt.judo.meta.ui.MainAxisAlignment.START;
        }
        switch (vertical) {
            case TOP: return hu.blackbelt.judo.meta.ui.MainAxisAlignment.START;
            case BOTTOM: return hu.blackbelt.judo.meta.ui.MainAxisAlignment.END;
            case CENTER: return hu.blackbelt.judo.meta.ui.MainAxisAlignment.CENTER;
            case SPACE_AROUND: return hu.blackbelt.judo.meta.ui.MainAxisAlignment.SPACEAROUND;
            case SPACE_BETWEEN: return hu.blackbelt.judo.meta.ui.MainAxisAlignment.SPACEBETWEEN;
            default: return hu.blackbelt.judo.meta.ui.MainAxisAlignment.START;
        }
    }

    private hu.blackbelt.judo.meta.ui.CrossAxisAlignment asUiCrossAxisAlignmentFromVertical(hu.blackbelt.judo.meta.esm.ui.Vertical vertical) {
        if (vertical == null) {
            return hu.blackbelt.judo.meta.ui.CrossAxisAlignment.START;
        }
        switch (vertical) {
            case TOP: return hu.blackbelt.judo.meta.ui.CrossAxisAlignment.START;
            case BOTTOM: return hu.blackbelt.judo.meta.ui.CrossAxisAlignment.END;
            case CENTER: return hu.blackbelt.judo.meta.ui.CrossAxisAlignment.CENTER;
            // SPACE_AROUND and SPACE_BETWEEN don't have crossAxis equivalent, default to CENTER
            case SPACE_AROUND:
            case SPACE_BETWEEN:
                return hu.blackbelt.judo.meta.ui.CrossAxisAlignment.CENTER;
            default: return hu.blackbelt.judo.meta.ui.CrossAxisAlignment.START;
        }
    }

    private hu.blackbelt.judo.meta.ui.CrossAxisAlignment asUiCrossAxisAlignmentFromHorizontal(hu.blackbelt.judo.meta.esm.ui.Horizontal horizontal) {
        if (horizontal == null) {
            return hu.blackbelt.judo.meta.ui.CrossAxisAlignment.START;
        }
        switch (horizontal) {
            case LEFT: return hu.blackbelt.judo.meta.ui.CrossAxisAlignment.START;
            case RIGHT: return hu.blackbelt.judo.meta.ui.CrossAxisAlignment.END;
            case CENTER: return hu.blackbelt.judo.meta.ui.CrossAxisAlignment.CENTER;
            // SPACE_AROUND and SPACE_BETWEEN don't have crossAxis equivalent, default to CENTER
            case SPACE_AROUND:
            case SPACE_BETWEEN:
                return hu.blackbelt.judo.meta.ui.CrossAxisAlignment.CENTER;
            default: return hu.blackbelt.judo.meta.ui.CrossAxisAlignment.START;
        }
    }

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
            return hu.blackbelt.judo.meta.ui.Stretch.NONE;
        }
        switch (stretch) {
            case HORIZONTAL: return hu.blackbelt.judo.meta.ui.Stretch.HORIZONTAL;
            case VERTICAL: return hu.blackbelt.judo.meta.ui.Stretch.VERTICAL;
            case BOTH: return hu.blackbelt.judo.meta.ui.Stretch.BOTH;
            case NONE: return hu.blackbelt.judo.meta.ui.Stretch.NONE;
            default: return hu.blackbelt.judo.meta.ui.Stretch.NONE;
        }
    }
}
