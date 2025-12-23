package hu.blackbelt.judo.tatami.esm2ui.zeta.transformations.accesspoint;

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
import hu.blackbelt.judo.meta.esm.accesspoint.Claim;
import hu.blackbelt.judo.meta.esm.accesspoint.ClaimType;
import hu.blackbelt.judo.meta.ui.Authentication;
import hu.blackbelt.judo.meta.ui.data.AttributeType;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.zeta.annotation.Guard;
import hu.blackbelt.judo.zeta.annotation.TransformRule;
import hu.blackbelt.judo.zeta.annotation.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.*;

/**
 * Transformation rules for ESM Claim to UI Claim.
 *
 * <p>ETL Source: transformations/ui/modules/accesspoint/claim.etl</p>
 */
@TransformationContext(
    source = Claim.class,
    target = hu.blackbelt.judo.meta.ui.Claim.class
)
public class ClaimTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(ClaimTransformations.class);

    public ClaimTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Claim ====================

    @TransformRule(
        name = CLAIM,
        description = "Transform ESM Claim to UI Claim"
    )
    @Guard(method = "isClaimForCurrentActor")
    public TransformFunction<Claim, hu.blackbelt.judo.meta.ui.Claim> claim() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            hu.blackbelt.judo.meta.ui.Claim target = ctx.createTarget(hu.blackbelt.judo.meta.ui.Claim.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/Claim");

            // Set claim type
            if (source.getClaimType() == ClaimType.EMAIL) {
                target.setType(hu.blackbelt.judo.meta.ui.ClaimType.EMAIL);
            } else if (source.getClaimType() == ClaimType.USERNAME) {
                target.setType(hu.blackbelt.judo.meta.ui.ClaimType.USERNAME);
            } else {
                target.setType(hu.blackbelt.judo.meta.ui.ClaimType.UNDEFINED);
            }

            // Set attributeType - find it in the principal's ClassType
            if (source.getAttribute() != null) {
                AttributeType attributeType = mapAttributeType(source.getAttribute(), ctx);
                target.setAttributeType(attributeType);
            }

            // Add claim to authentication
            Authentication authentication = ctx.equivalent(actorType, Authentication.class);
            if (authentication != null) {
                authentication.getClaims().add(target);
            }

            LOG.debug("Claim: {}", source.getClaimType());
            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean isClaimForCurrentActor(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof Claim)) {
            return false;
        }
        Claim source = (Claim) eObject;
        ActorType actorType = ctx.getAttribute("actorType");

        // Check if the claim's container is the current actor and actor has principal
        return source.eContainer() == actorType && actorType.getPrincipal() != null;
    }

    // ==================== Helper Methods ====================

    /**
     * Map an ESM DataFeature (attribute) to UI AttributeType.
     * Equivalent to ETL operation: s.attribute.mapAttributeType(null)
     */
    private AttributeType mapAttributeType(
            hu.blackbelt.judo.meta.esm.structure.DataFeature attribute,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {

        // Get the ClassType for the attribute's container (TransferObjectType)
        org.eclipse.emf.ecore.EObject container = attribute.eContainer();
        if (container == null) {
            return null;
        }

        ClassType classType = ctx.equivalent(container, ClassType.class);
        if (classType != null) {
            // Find the attribute by name in the ClassType
            for (AttributeType attr : classType.getAttributes()) {
                if (attr.getName().equals(attribute.getName())) {
                    return attr;
                }
            }
        }

        // Fallback: try to get equivalent directly
        return ctx.equivalent(attribute, AttributeType.class);
    }
}
