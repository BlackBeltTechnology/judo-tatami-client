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
import hu.blackbelt.judo.meta.ui.Icon;
import hu.blackbelt.judo.meta.ui.IconImage;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmVisualElementExtensions;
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
 * Transformation rules for ESM Icon to UI IconImage.
 *
 * <p>ETL Source: transformations/ui/modules/ui/icon.etl</p>
 */
@TransformationContext(
    source = hu.blackbelt.judo.meta.esm.ui.Icon.class,
    target = IconImage.class
)
public class IconTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(IconTransformations.class);

    public IconTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Icon Visual Element ====================

    @TransformRule(
        name = ICON,
        description = "Transform ESM Icon to UI IconImage"
    )
    @Greedy
    @Guard(method = "isGenerated")
    public TransformFunction<hu.blackbelt.judo.meta.esm.ui.Icon, IconImage> iconVisualElement() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            IconImage target = ctx.createTarget(IconImage.class);

            // Add to parent container
            addToContainer(source, target, ctx);

            // Set visual properties
            target.setName(source.getName());
            if (source.getLabel() != null) {
                target.setLabel(source.getLabel());
            }

            // Set layout properties (col, row, fit, stretch)
            target.setCol((double) source.getCol());
            target.setRow((double) source.getRow());
            if (source.getFit() != null) {
                target.setFit(asUiFit(source.getFit()));
            }
            if (source.getStretch() != null) {
                target.setStretch(asUiStretch(source.getStretch()));
            }

            // Set the icon reference - create inline if iconName is present
            if (source.getIconName() != null && !source.getIconName().isEmpty()) {
                Icon icon = ctx.createTarget(Icon.class);
                IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/IconIcon");
                icon.setIconName(source.getIconName());
                icon.setName(source.getName() + "::Icon");
                target.setIcon(icon);
            }

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/IconVisualElement");
            target.setSourceId(IdExtensions.getId(source));

            LOG.debug("IconVisualElement: {}", target.getName());
            return target;
        };
    }

    // ==================== Icon Icon ====================

    @TransformRule(
        name = "IconIcon",
        description = "Transform ESM Icon to UI Icon (the actual icon)"
    )
    @Lazy
    @Guard(method = "hasIcon")
    public TransformFunction<hu.blackbelt.judo.meta.esm.ui.Icon, Icon> iconIcon() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Icon target = ctx.createTarget(Icon.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/IconIcon");
            target.setIconName(source.getIconName());
            target.setName(source.getName() + "::Icon");

            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean isGenerated(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof hu.blackbelt.judo.meta.esm.ui.Icon)) {
            return false;
        }
        hu.blackbelt.judo.meta.esm.ui.Icon source = (hu.blackbelt.judo.meta.esm.ui.Icon) eObject;
        return EsmVisualElementExtensions.getTransferObjectType(source) != null;
    }

    public boolean hasIcon(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof hu.blackbelt.judo.meta.esm.ui.Icon)) {
            return false;
        }
        hu.blackbelt.judo.meta.esm.ui.Icon source = (hu.blackbelt.judo.meta.esm.ui.Icon) eObject;
        return source.getIconName() != null && !source.getIconName().isEmpty();
    }

    // ==================== Helper Methods ====================

    private void addToContainer(hu.blackbelt.judo.meta.esm.ui.Icon source, IconImage target,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        org.eclipse.emf.ecore.EObject parent = source.eContainer();

        // For TransferObjectView/TransferObjectForm, add to the Flex child of PageContainer
        if (parent instanceof hu.blackbelt.judo.meta.esm.ui.TransferObjectView ||
            parent instanceof hu.blackbelt.judo.meta.esm.ui.TransferObjectForm) {
            @SuppressWarnings("unchecked")
            java.util.Map<Object, hu.blackbelt.judo.meta.ui.PageContainer> viewContainerMap =
                ctx.getAttribute("viewContainerMap");
            hu.blackbelt.judo.meta.ui.PageContainer pageContainer = null;
            if (viewContainerMap != null) {
                pageContainer = viewContainerMap.get(parent);
            }
            if (pageContainer == null) {
                try {
                    pageContainer = ctx.equivalent(parent, hu.blackbelt.judo.meta.ui.PageContainer.class);
                } catch (ClassCastException e) {
                    // ignore
                }
            }
            if (pageContainer != null && !pageContainer.getChildren().isEmpty()) {
                hu.blackbelt.judo.meta.ui.VisualElement firstChild = pageContainer.getChildren().get(0);
                if (firstChild instanceof hu.blackbelt.judo.meta.ui.Flex) {
                    ((hu.blackbelt.judo.meta.ui.Flex) firstChild).getChildren().add(target);
                    return;
                }
            }
        }

        if (parent instanceof hu.blackbelt.judo.meta.esm.ui.Container) {
            hu.blackbelt.judo.meta.esm.ui.Container esmContainer =
                (hu.blackbelt.judo.meta.esm.ui.Container) parent;
            hu.blackbelt.judo.meta.ui.Container uiContainer = ctx.equivalent(esmContainer,
                hu.blackbelt.judo.meta.ui.Container.class);
            if (uiContainer != null) {
                uiContainer.getChildren().add(target);
            }
        }
    }

    // ==================== Enum Conversion Helpers ====================

    private hu.blackbelt.judo.meta.ui.Fit asUiFit(hu.blackbelt.judo.meta.esm.ui.Fit fit) {
        if (fit == null) {
            return hu.blackbelt.judo.meta.ui.Fit.LOOSE;
        }
        switch (fit) {
            case TIGHT:
                return hu.blackbelt.judo.meta.ui.Fit.TIGHT;
            case LOOSE:
                return hu.blackbelt.judo.meta.ui.Fit.LOOSE;
            default:
                return hu.blackbelt.judo.meta.ui.Fit.LOOSE;
        }
    }

    private hu.blackbelt.judo.meta.ui.Stretch asUiStretch(hu.blackbelt.judo.meta.esm.ui.Stretch stretch) {
        if (stretch == null) {
            return hu.blackbelt.judo.meta.ui.Stretch.NONE;
        }
        switch (stretch) {
            case NONE:
                return hu.blackbelt.judo.meta.ui.Stretch.NONE;
            case HORIZONTAL:
                return hu.blackbelt.judo.meta.ui.Stretch.HORIZONTAL;
            case VERTICAL:
                return hu.blackbelt.judo.meta.ui.Stretch.VERTICAL;
            case BOTH:
                return hu.blackbelt.judo.meta.ui.Stretch.BOTH;
            default:
                return hu.blackbelt.judo.meta.ui.Stretch.NONE;
        }
    }
}
