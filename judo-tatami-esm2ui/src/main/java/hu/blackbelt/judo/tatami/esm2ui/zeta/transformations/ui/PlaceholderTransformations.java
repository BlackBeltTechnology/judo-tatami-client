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
import hu.blackbelt.judo.meta.esm.ui.Placeholder;
import hu.blackbelt.judo.meta.ui.Spacer;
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
 * Transformation rules for ESM Placeholder to UI Spacer.
 *
 * <p>ETL Source: transformations/ui/modules/ui/placeholder.etl</p>
 */
@TransformationContext(
    source = Placeholder.class,
    target = Spacer.class
)
public class PlaceholderTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(PlaceholderTransformations.class);

    public PlaceholderTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Placeholder Visual Element ====================

    @TransformRule(
        name = PLACEHOLDER,
        description = "Transform ESM Placeholder to UI Spacer"
    )
    @Greedy
    @Guard(method = "isGenerated")
    public TransformFunction<Placeholder, Spacer> placeholderVisualElement() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Spacer target = ctx.createTarget(Spacer.class, source, PLACEHOLDER);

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
            target.setStretch(asUiStretch(source.getStretch()));

            // Set conditional properties (enabledBy, hiddenBy, requiredBy) - ETL: t.setVisualProperties(s)
            hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.ui.UiVisualElementExtensions.setConditionalProperties(
                    target, source, ctx);

            target.setSourceId(IdExtensions.getId(source));

            LOG.debug("PlaceholderVisualElement: {}", target.getName());
            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean isGenerated(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof Placeholder)) {
            return false;
        }
        Placeholder source = (Placeholder) eObject;
        return EsmVisualElementExtensions.getTransferObjectType(source) != null;
    }

    // ==================== Helper Methods ====================

    /**
     * Add Placeholder to its parent UI container.
     * ETL: s.eContainer.uiContainer().children.add(t)
     */
    private void addToContainer(Placeholder source, Spacer target,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        org.eclipse.emf.ecore.EObject parent = source.eContainer();
        if (parent instanceof hu.blackbelt.judo.meta.esm.ui.VisualElement) {
            hu.blackbelt.judo.meta.ui.VisualElement uiContainer =
                hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.ui.UiVisualElementExtensions.getUiContainer(
                    (hu.blackbelt.judo.meta.esm.ui.VisualElement) parent, ctx);
            if (uiContainer instanceof hu.blackbelt.judo.meta.ui.Container) {
                ((hu.blackbelt.judo.meta.ui.Container) uiContainer).getChildren().add(target);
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
            return hu.blackbelt.judo.meta.ui.Stretch.BOTH;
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
                return hu.blackbelt.judo.meta.ui.Stretch.BOTH;
        }
    }
}
