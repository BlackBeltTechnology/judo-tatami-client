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

import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.RelationBehaviourType;
import hu.blackbelt.judo.meta.ui.data.RelationKind;
import hu.blackbelt.judo.meta.ui.data.RelationType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.zeta.annotation.Greedy;
import hu.blackbelt.judo.zeta.annotation.Guard;
import hu.blackbelt.judo.zeta.annotation.Primary;
import hu.blackbelt.judo.zeta.annotation.TransformRule;
import hu.blackbelt.judo.zeta.annotation.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.ACCESS;
import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.ACTOR;

/**
 * Transformation rules for ESM Access to UI RelationType.
 *
 * <p>ETL Source: transformations/ui/modules/accesspoint/access.etl</p>
 */
@TransformationContext(
    source = Access.class,
    target = RelationType.class
)
public class AccessTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(AccessTransformations.class);

    public AccessTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    @TransformRule(
        name = ACCESS,
        description = "Transform ESM Access to UI RelationType"
    )
    @Greedy
    @Primary
    @Guard(method = "accessGuard")
    public TransformFunction<Access, RelationType> access() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            EsmUtils esmUtils = ctx.getAttribute("esmUtils");

            RelationType target = ctx.createTarget(RelationType.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/Access");
            target.setName(source.getName());
            target.setIsCollection(source.getUpper() == -1);
            target.setIsAccess(true);
            target.setMemberType(hu.blackbelt.judo.meta.ui.data.MemberType.ACCESS);
            target.setRelationKind(RelationKind.STATIC);

            // Set target class type
            ClassType targetType = ctx.equivalent(source.getTarget(), ClassType.class);
            target.setTarget(targetType);

            // Set behaviours
            if (esmUtils != null) {
                if (esmUtils.isListSupported(source)) {
                    target.getBehaviours().add(RelationBehaviourType.LIST);
                }
                if (esmUtils.isCreateSupported(source)) {
                    target.getBehaviours().add(RelationBehaviourType.CREATE);
                    if (targetType != null) {
                        targetType.setIsForCreateOrUpdateType(true);
                    }
                }
                if (esmUtils.isValidateCreateSupported(source)) {
                    target.getBehaviours().add(RelationBehaviourType.VALIDATE_CREATE);
                    if (targetType != null) {
                        targetType.setIsForCreateOrUpdateType(true);
                    }
                }
                if (isRefreshSupported(source)) {
                    target.getBehaviours().add(RelationBehaviourType.REFRESH);
                }
                if (esmUtils.isExportSupported(source)) {
                    target.getBehaviours().add(RelationBehaviourType.EXPORT);
                }
                if (isUpdateSupported(source)) {
                    target.getBehaviours().add(RelationBehaviourType.UPDATE);
                    if (targetType != null) {
                        targetType.setIsForCreateOrUpdateType(true);
                    }
                }
                if (isValidateUpdateSupported(source)) {
                    target.getBehaviours().add(RelationBehaviourType.VALIDATE_UPDATE);
                    if (targetType != null) {
                        targetType.setIsForCreateOrUpdateType(true);
                    }
                }
                if (isDeleteSupported(source)) {
                    target.getBehaviours().add(RelationBehaviourType.DELETE);
                }

                // Set orderable and filterable
                target.setIsOrderable(isOrderSupported(source));
                target.setIsFilterable(isFilterSupported(source));
            }

            // Add annotations
            source.getAppliedAnnotations().forEach(annotation -> {
                hu.blackbelt.judo.meta.ui.data.Annotation uiAnnotation =
                    ctx.equivalent(annotation, hu.blackbelt.judo.meta.ui.data.Annotation.class);
                if (uiAnnotation != null) {
                    target.getAnnotations().add(uiAnnotation);
                }
            });

            // Add to actor's relations - get actor from the Application
            hu.blackbelt.judo.meta.ui.Application application = ctx.equivalent(actorType, hu.blackbelt.judo.meta.ui.Application.class);
            ClassType actor = null;
            if (application != null) {
                actor = application.getActor();
            }
            if (actor == null) {
                // Fallback to direct lookup
                try {
                    actor = ctx.equivalentDiscriminated(actorType, ClassType.class, ACTOR, null);
                } catch (Exception e) {
                    actor = ctx.equivalent(actorType, ClassType.class);
                }
            }
            if (actor != null) {
                actor.getRelations().add(target);
            } else {
                LOG.warn("Could not find actor ClassType for {}", actorType.getName());
            }

            LOG.debug("Create relation {} in class type: {}", target.getName(),
                target.getTarget() != null ? target.getTarget().getName() : "null");

            return target;
        };
    }

    public boolean accessGuard(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof Access)) {
            return false;
        }
        Access source = (Access) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        return source.eContainer() == actorType && !source.isIsQuery();
    }

    // ==================== Helper Methods ====================

    /**
     * Check if refresh operation is supported.
     * Based on access.eol: self.target.mapping.isDefined()
     */
    private boolean isRefreshSupported(Access access) {
        return access.getTarget() instanceof TransferObjectType
                && ((TransferObjectType) access.getTarget()).getMapping() != null;
    }

    /**
     * Check if update operation is supported.
     * Based on access.eol: self.target.mapping.isDefined() and self.isUpdateAllowed()
     */
    private boolean isUpdateSupported(Access access) {
        return access.getTarget() instanceof TransferObjectType
                && ((TransferObjectType) access.getTarget()).getMapping() != null
                && access.isUpdateAllowed();
    }

    /**
     * Check if validate update operation is supported.
     * Based on access.eol
     */
    private boolean isValidateUpdateSupported(Access access) {
        return isUpdateSupported(access);
    }

    /**
     * Check if delete operation is supported.
     * Based on access.eol: self.target.mapping.isDefined() and self.isDeleteAllowed() and (self.lower < self.upper or self.upper == -1)
     */
    private boolean isDeleteSupported(Access access) {
        return access.getTarget() instanceof TransferObjectType
                && ((TransferObjectType) access.getTarget()).getMapping() != null
                && access.isDeleteAllowed()
                && (access.getLower() < access.getUpper() || access.getUpper() == -1);
    }

    /**
     * Check if order operation is supported.
     * Based on access.eol: self.target.mapping.isDefined() and (self.lower < self.upper or self.upper == -1)
     */
    private boolean isOrderSupported(Access access) {
        return access.getTarget() instanceof TransferObjectType
                && ((TransferObjectType) access.getTarget()).getMapping() != null
                && (access.getLower() < access.getUpper() || access.getUpper() == -1);
    }

    /**
     * Check if filter operation is supported.
     * Based on access.eol
     */
    private boolean isFilterSupported(Access access) {
        return access.getTarget() instanceof TransferObjectType
                && ((TransferObjectType) access.getTarget()).getMapping() != null
                && (access.getLower() < access.getUpper() || access.getUpper() == -1);
    }
}
