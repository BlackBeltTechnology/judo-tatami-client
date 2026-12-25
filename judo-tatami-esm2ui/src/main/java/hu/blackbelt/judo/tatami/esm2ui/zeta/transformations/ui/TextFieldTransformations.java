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
import hu.blackbelt.judo.meta.esm.ui.TextField;
import hu.blackbelt.judo.meta.ui.Icon;
import hu.blackbelt.judo.meta.ui.Text;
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
 * Transformation rules for ESM TextField to UI Text.
 *
 * <p>ETL Source: transformations/ui/modules/ui/textField.etl</p>
 */
@TransformationContext(
    source = TextField.class,
    target = Text.class
)
public class TextFieldTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(TextFieldTransformations.class);

    public TextFieldTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== TextField Visual Element ====================

    @TransformRule(
        name = TEXT_FIELD,
        description = "Transform ESM TextField to UI Text"
    )
    @Greedy
    @Guard(method = "isGenerated")
    public TransformFunction<TextField, Text> textFieldVisualElement() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Text target = ctx.createTarget(Text.class, source, TEXT_FIELD);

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

            // Set isInCard - ETL: self.isInCard = component.isInCard() (from setVisualProperties)
            target.setIsInCard(EsmVisualElementExtensions.isInCard(source));

            // Set conditional properties (enabledBy, hiddenBy, requiredBy) - ETL: t.setVisualProperties(s)
            hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.ui.UiVisualElementExtensions.setConditionalProperties(
                    target, source, ctx);

            // Set icon
            Icon icon = ctx.equivalent(source, VISUAL_ELEMENT_ICON);
            target.setIcon(icon);

            target.setSourceId(IdExtensions.getId(source));

            // Set text content
            if (source.getText() != null) {
                target.setText(source.getText());
            }

            LOG.debug("TextFieldVisualElement: {}", target.getName());
            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean isGenerated(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof TextField)) {
            return false;
        }
        TextField source = (TextField) eObject;
        return EsmVisualElementExtensions.getTransferObjectType(source) != null;
    }

    // ==================== Helper Methods ====================

    /**
     * Add TextField to its parent UI container.
     * ETL: s.eContainer.uiContainer().children.add(t)
     */
    private void addToContainer(TextField source, Text target,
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
