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
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.ui.Button;
import hu.blackbelt.judo.meta.ui.Icon;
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
 * Transformation rules for ESM OperationForm table row operations.
 *
 * <p>ETL Source: transformations/ui/modules/ui/operationFormTableRow.etl</p>
 */
@TransformationContext(
    source = OperationForm.class,
    target = Button.class
)
public class OperationFormTableRowTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(OperationFormTableRowTransformations.class);

    public OperationFormTableRowTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Table Row Call Operation Button Icon ====================

    @TransformRule(
        name = "OperationFormTableRowCallOperationButtonIcon",
        description = "Transform ESM OperationForm to UI Icon for table row call operation button"
    )
    @Lazy
    @Guard(method = "hasIcon")
    public TransformFunction<OperationForm, Icon> tableRowCallOperationButtonIcon() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Icon target = ctx.createTarget(Icon.class);

            target.setIconName(source.getIconName());
            target.setName(source.getName() + "::Icon");
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormTableRowCallOperationButtonIcon");

            LOG.debug("OperationFormTableRowCallOperationButtonIcon: {}", target.getName());
            return target;
        };
    }

    // ==================== Table Row Call Operation Button ====================

    @TransformRule(
        name = "OperationFormTableRowCallOperationButton",
        description = "Transform ESM OperationForm to UI Button for table row call operation"
    )
    @Lazy
    @Greedy
    public TransformFunction<OperationForm, Button> tableRowCallOperationButton() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Button target = ctx.createTarget(Button.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormTableRowCallOperationButton");
            target.setName(source.getName());
            if (source.getLabel() != null) {
                target.setLabel(source.getLabel());
            }
            target.setButtonStyle("contained");

            // Set icon
            Icon icon = ctx.equivalent(source, Icon.class);
            target.setIcon(icon);

            if (source.getTooltipText() != null && !source.getTooltipText().isEmpty()) {
                target.setTooltipText(source.getTooltipText());
            }

            LOG.debug("OperationFormTableRowCallOperationButton: {}", target.getName());
            return target;
        };
    }

    // ==================== Table Row Call Button ====================

    @TransformRule(
        name = "OperationFormTableRowCallButton",
        description = "Transform ESM OperationForm to UI Button for table row call"
    )
    @Lazy
    @Greedy
    public TransformFunction<OperationForm, Button> tableRowCallButton() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Button target = ctx.createTarget(Button.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormTableRowCallButton");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::OperationFormTableRowCallButton");
            if (source.getLabel() != null) {
                target.setLabel(source.getLabel());
            }
            target.setButtonStyle("contained");

            // Set icon
            Icon icon = ctx.equivalent(source, Icon.class);
            target.setIcon(icon);

            if (source.getTooltipText() != null && !source.getTooltipText().isEmpty()) {
                target.setTooltipText(source.getTooltipText());
            }

            LOG.debug("OperationFormTableRowCallButton: {}", target.getName());
            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean hasIcon(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof OperationForm)) {
            return false;
        }
        OperationForm source = (OperationForm) eObject;
        return source.getIconName() != null && !source.getIconName().isEmpty();
    }
}
