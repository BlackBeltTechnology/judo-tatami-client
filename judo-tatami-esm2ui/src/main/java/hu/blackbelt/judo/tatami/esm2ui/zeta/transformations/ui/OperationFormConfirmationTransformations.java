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
import hu.blackbelt.judo.meta.esm.structure.DataFeature;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.VisualElement;
import hu.blackbelt.judo.meta.ui.Confirmation;
import hu.blackbelt.judo.meta.ui.ConfirmationType;
import hu.blackbelt.judo.meta.ui.data.AttributeType;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmVisualElementExtensions;
import hu.blackbelt.judo.zeta.annotation.Greedy;
import hu.blackbelt.judo.zeta.annotation.Guard;
import hu.blackbelt.judo.zeta.annotation.Lazy;
import hu.blackbelt.judo.zeta.annotation.TransformRule;
import hu.blackbelt.judo.zeta.annotation.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
import org.eclipse.emf.ecore.EObject;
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
        name = "OperationFormConfirmation",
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

            // Map confirmation type
            if (source.getConfirmationType() != null) {
                if (source.getConfirmationType() == hu.blackbelt.judo.meta.esm.ui.ConfirmationType.CONDITIONAL) {
                    target.setConfirmationType(ConfirmationType.CONDITIONAL);
                } else if (source.getConfirmationType() == hu.blackbelt.judo.meta.esm.ui.ConfirmationType.MANDATORY) {
                    target.setConfirmationType(ConfirmationType.MANDATORY);
                }
            }

            // Handle confirmation condition
            DataFeature confirmationCondition = source.getConfirmationCondition();
            if (confirmationCondition != null) {
                // Get the root visual element's container (TransferObjectType)
                EObject root = getRoot(source);
                if (root != null && root.eContainer() instanceof TransferObjectType) {
                    TransferObjectType tot = (TransferObjectType) root.eContainer();

                    // Get the equivalent ClassType for the TransferObjectType
                    try {
                        ClassType classType = ctx.equivalent(tot, ClassType.class);
                        if (classType != null) {
                            // Ensure the attribute equivalent is created
                            try {
                                ctx.equivalent(confirmationCondition, AttributeType.class);
                            } catch (Exception e) {
                                LOG.debug("Could not find AttributeType equivalent for: {}", confirmationCondition.getName());
                            }

                            // Find the matching attribute in the ClassType by name
                            String conditionName = confirmationCondition.getName();
                            for (AttributeType attr : classType.getAttributes()) {
                                if (conditionName.equals(attr.getName())) {
                                    target.setConfirmationCondition(attr);
                                    break;
                                }
                            }
                        }
                    } catch (Exception e) {
                        LOG.debug("Could not find ClassType equivalent for TransferObjectType: {}", tot.getName());
                    }
                }
            }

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

    // ==================== Helper Methods ====================

    /**
     * Get the root visual element.
     *
     * @param self the visual element
     * @return the root element
     */
    private static EObject getRoot(VisualElement self) {
        EObject current = self;
        while (current.eContainer() instanceof VisualElement) {
            current = current.eContainer();
        }
        return current;
    }
}
