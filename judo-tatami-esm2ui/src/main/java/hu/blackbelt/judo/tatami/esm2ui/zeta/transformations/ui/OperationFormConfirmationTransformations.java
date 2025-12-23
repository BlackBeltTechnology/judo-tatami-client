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
import hu.blackbelt.judo.meta.ui.Confirmation;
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
 * Transformation rules for ESM OperationForm confirmation to UI Confirmation.
 *
 * <p>ETL Source: transformations/ui/modules/ui/operationFormConfirmation.etl</p>
 */
@TransformationContext(
    source = OperationForm.class,
    target = Confirmation.class
)
public class OperationFormConfirmationTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(OperationFormConfirmationTransformations.class);

    public OperationFormConfirmationTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Operation Form Confirmation ====================

    @TransformRule(
        name = OPERATION_FORM_CONFIRMATION,
        description = "Transform ESM OperationForm with confirmation to UI Confirmation"
    )
    @Lazy
    @Greedy
    @Guard(method = "hasConfirmation")
    public TransformFunction<OperationForm, Confirmation> operationFormConfirmation() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Confirmation target = ctx.createTarget(Confirmation.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormConfirmation");
            target.setConfirmationMessage(source.getConfirmationMessage());

            LOG.debug("OperationFormConfirmation for: {}", EsmVisualElementExtensions.fqName(source));
            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean hasConfirmation(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof OperationForm)) {
            return false;
        }
        OperationForm source = (OperationForm) eObject;
        return source.getConfirmationMessage() != null && !source.getConfirmationMessage().trim().isEmpty();
    }
}
