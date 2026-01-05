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

            Text target = ctx.createTarget(Text.class);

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

    private void addToContainer(TextField source, Text target,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        org.eclipse.emf.ecore.EObject parent = source.eContainer();

        // For TransferObjectView/TransferObjectForm, add to the Flex child of PageContainer
        if (parent instanceof hu.blackbelt.judo.meta.esm.ui.TransferObjectView) {
            // Use named equivalent to get the PageContainer created by TransferObjectViewPageContainer rule
            hu.blackbelt.judo.meta.ui.PageContainer pageContainer = ctx.equivalent(parent, TRANSFER_OBJECT_VIEW_PAGE_CONTAINER);
            if (pageContainer != null && !pageContainer.getChildren().isEmpty()) {
                hu.blackbelt.judo.meta.ui.VisualElement firstChild = pageContainer.getChildren().get(0);
                if (firstChild instanceof hu.blackbelt.judo.meta.ui.Flex) {
                    ((hu.blackbelt.judo.meta.ui.Flex) firstChild).getChildren().add(target);
                    return;
                }
            }
        } else if (parent instanceof hu.blackbelt.judo.meta.esm.ui.TransferObjectForm) {
            // Use named equivalent to get the PageContainer created by TransferObjectFormPageContainer rule
            hu.blackbelt.judo.meta.ui.PageContainer pageContainer = ctx.equivalent(parent, TRANSFER_OBJECT_FORM_PAGE_CONTAINER);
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
