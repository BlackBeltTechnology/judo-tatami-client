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
import hu.blackbelt.judo.meta.esm.ui.Align;
import hu.blackbelt.judo.meta.esm.ui.Component;
import hu.blackbelt.judo.meta.esm.ui.Container;
import hu.blackbelt.judo.meta.esm.ui.Justify;
import hu.blackbelt.judo.meta.esm.ui.Layout;
import hu.blackbelt.judo.meta.ui.Axis;
import hu.blackbelt.judo.meta.ui.CrossAxisAlignment;
import hu.blackbelt.judo.meta.ui.Flex;
import hu.blackbelt.judo.meta.ui.Frame;
import hu.blackbelt.judo.meta.ui.Icon;
import hu.blackbelt.judo.meta.ui.MainAxisAlignment;
import hu.blackbelt.judo.meta.ui.Stretch;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.zeta.annotation.Abstract;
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
 * Transformation rules for ESM Container to UI Container/Flex.
 *
 * <p>ETL Source: transformations/ui/modules/ui/container.etl</p>
 */
@TransformationContext(
    source = Container.class,
    target = Flex.class
)
public class ContainerTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(ContainerTransformations.class);

    private static final double APPLICATION_COLUMNS = 12.0;

    public ContainerTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Container Visual Element Icon ====================

    @TransformRule(
        name = CONTAINER_VISUAL_ELEMENT_ICON,
        description = "Transform ESM Container to UI Icon"
    )
    @Lazy
    @Greedy
    @Guard(method = "containerHasIcon")
    public TransformFunction<Container, Icon> containerVisualElementIcon() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            Icon target = ctx.createTarget(Icon.class);
            
            target.setIconName(source.getIconName());
            target.setName(source.getName() + "::Icon");
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/ContainerVisualElementIcon");
            
            return target;
        };
    }

    // ==================== Container Frame ====================

    @TransformRule(
        name = CONTAINER_FRAME,
        description = "Transform ESM Container to UI Frame"
    )
    @Lazy
    @Greedy
    public TransformFunction<Container, Frame> containerFrame() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            Frame target = ctx.createTarget(Frame.class);
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/ContainerFrame");
            return target;
        };
    }

    // ==================== Abstract Container Visual Element ====================

    @TransformRule(
        name = ABSTRACT_CONTAINER_VISUAL_ELEMENT,
        description = "Abstract transformation for Container to Flex"
    )
    @Abstract
    public TransformFunction<Container, Flex> abstractContainerVisualElement() {
        return (source, ctx) -> {
            Flex target = ctx.createTarget(Flex.class);
            
            // Set properties based on container type
            if (source instanceof Component) {
                setVisualProperties(target, source);
                Icon icon = ctx.equivalent(source, Icon.class);
                target.setIcon(icon);
            } else {
                target.setName(source.getName());
                target.setLabel(getUiLabel(source));
                Icon icon = ctx.equivalent(source, Icon.class);
                target.setIcon(icon);
                target.setCol(APPLICATION_COLUMNS);
                target.setStretch(Stretch.BOTH);
            }
            
            target.setName(source.getName());
            target.setSourceId(IdExtensions.getId(source));
            
            // Set direction (layout)
            Layout effectiveLayout = getEffectiveLayout(source);
            if (effectiveLayout == Layout.HORIZONTAL) {
                target.setDirection(Axis.HORIZONTAL);
            }
            if (effectiveLayout == Layout.VERTICAL) {
                target.setDirection(Axis.VERTICAL);
            }
            
            // Set main axis alignment (justify)
            Justify effectiveJustify = getEffectiveJustify(source);
            target.setMainAxisAlignment(convertJustifyToMainAxisAlignment(effectiveJustify));
            
            // Set cross axis alignment (align)
            Align effectiveAlign = getEffectiveAlign(source);
            target.setCrossAxisAlignment(convertAlignToCrossAxisAlignment(effectiveAlign));
            
            // Handle stretch for all vertical/horizontal grow components
            if (effectiveLayout == Layout.HORIZONTAL && 
                !source.getComponents().isEmpty() && 
                source.getComponents().stream().allMatch(this::isVerticalGrow)) {
                target.setCrossAxisAlignment(CrossAxisAlignment.STRETCH);
            }
            if (effectiveLayout == Layout.VERTICAL && 
                !source.getComponents().isEmpty() && 
                source.getComponents().stream().allMatch(this::isHorizontalGrow)) {
                target.setCrossAxisAlignment(CrossAxisAlignment.STRETCH);
            }
            
            // Set frame if applicable - ETL: t.frame = s.equivalent("ContainerFrame")
            if (source.isFrame()) {
                try {
                    // Use equivalentDiscriminated with rule name "ContainerFrame" to trigger the lazy rule
                    Frame frame = ctx.equivalentDiscriminated(source, Frame.class, CONTAINER_FRAME, null);
                    if (frame != null) {
                        target.setFrame(frame);
                        LOG.debug("ContainerVisualElement: Set frame for {}", source.getName());
                    } else {
                        LOG.warn("ContainerVisualElement: Frame is null for {} with isFrame=true", source.getName());
                    }
                } catch (Exception e) {
                    LOG.warn("ContainerVisualElement: Failed to get Frame for {}: {}", source.getName(), e.getMessage());
                }
            }
            
            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean containerHasIcon(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof Container)) {
            return false;
        }
        Container source = (Container) eObject;
        return source.getIconName() != null && !source.getIconName().isEmpty();
    }

    // ==================== Helper Methods ====================

    private void setVisualProperties(Flex target, Container source) {
        // Set visual properties from source
        if (source.getLabel() != null) {
            target.setLabel(source.getLabel());
        }
        // Note: Container.getCol() doesn't exist in current API
        // if (source.getCol() != null) {
        //     target.setCol(source.getCol());
        // }
    }

    private String getUiLabel(Container container) {
        if (container.getLabel() != null && !container.getLabel().isEmpty()) {
            return container.getLabel();
        }
        return container.getName();
    }

    private Layout getEffectiveLayout(Container container) {
        if (container.getLayout() != null) {
            return container.getLayout();
        }
        // Default layout
        return Layout.VERTICAL;
    }

    private Justify getEffectiveJustify(Container container) {
        // Note: Container.getJustify() doesn't exist in current API
        // if (container.getJustify() != null) {
        //     return container.getJustify();
        // }
        return Justify.START;
    }

    private Align getEffectiveAlign(Container container) {
        // Note: Container.getAlign() doesn't exist in current API
        // if (container.getAlign() != null) {
        //     return container.getAlign();
        // }
        return Align.START;
    }

    private MainAxisAlignment convertJustifyToMainAxisAlignment(Justify justify) {
        if (justify == null) {
            return MainAxisAlignment.CENTER;
        }
        switch (justify) {
            case START:
                return MainAxisAlignment.START;
            case END:
                return MainAxisAlignment.END;
            case SPACE_AROUND:
                return MainAxisAlignment.SPACEAROUND;
            case SPACE_BETWEEN:
                return MainAxisAlignment.SPACEBETWEEN;
            default:
                return MainAxisAlignment.CENTER;
        }
    }

    private CrossAxisAlignment convertAlignToCrossAxisAlignment(Align align) {
        if (align == null) {
            return CrossAxisAlignment.START;
        }
        switch (align) {
            case END:
                return CrossAxisAlignment.END;
            case STRETCH:
                return CrossAxisAlignment.STRETCH;
            case CENTER:
                return CrossAxisAlignment.CENTER;
            default:
                return CrossAxisAlignment.START;
        }
    }

    private boolean isVerticalGrow(Component component) {
        // Note: Component.getVerticalStretch() doesn't exist in current API
        // Check if component has vertical grow setting
        // return component.getVerticalStretch() != null;
        return false;
    }

    private boolean isHorizontalGrow(Component component) {
        // Note: Component.getHorizontalStretch() doesn't exist in current API
        // Check if component has horizontal grow setting
        // return component.getHorizontalStretch() != null;
        return false;
    }
}
