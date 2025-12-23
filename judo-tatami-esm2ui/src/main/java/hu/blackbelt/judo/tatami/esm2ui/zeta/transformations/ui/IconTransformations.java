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

            // Set the icon reference
            Icon icon = ctx.equivalentDiscriminated(source, Icon.class, "IconIcon", null);
            target.setIcon(icon);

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
    @Greedy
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
