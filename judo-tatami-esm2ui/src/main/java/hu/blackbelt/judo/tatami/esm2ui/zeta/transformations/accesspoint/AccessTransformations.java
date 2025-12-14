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

            // Note: Access.getBehaviours() doesn't exist in current API
            // Behaviours would need to be determined through other means
            // For now, commenting out behaviour-related code
            /*
            // Set behaviours
            if (isListSupported(source)) {
                target.getBehaviours().add(RelationBehaviourType.LIST);
            }
            if (isCreateSupported(source)) {
                target.getBehaviours().add(RelationBehaviourType.CREATE);
                if (targetType != null) {
                    targetType.setIsForCreateOrUpdateType(true);
                }
            }
            if (isValidateCreateSupported(source)) {
                target.getBehaviours().add(RelationBehaviourType.VALIDATE_CREATE);
                if (targetType != null) {
                    targetType.setIsForCreateOrUpdateType(true);
                }
            }
            if (isRefreshSupported(source)) {
                target.getBehaviours().add(RelationBehaviourType.REFRESH);
            }
            if (isExportSupported(source)) {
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
            */

            // Add annotations
            source.getAppliedAnnotations().forEach(annotation -> {
                hu.blackbelt.judo.meta.ui.data.Annotation uiAnnotation = 
                    ctx.equivalent(annotation, hu.blackbelt.judo.meta.ui.data.Annotation.class);
                if (uiAnnotation != null) {
                    target.getAnnotations().add(uiAnnotation);
                }
            });

            // Add to actor's relations
            ClassType actor = ctx.equivalent(actorType, ClassType.class);
            if (actor != null) {
                actor.getRelations().add(target);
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

    // Behaviour check methods
    // Note: Access.getBehaviours() doesn't exist in current API
    // These methods are commented out until proper API is available
    /*
    private boolean hasBehaviour(Access access, String behaviourName) {
        return access.getBehaviours() != null &&
               access.getBehaviours().stream().anyMatch(b -> behaviourName.equals(b.getName()));
    }

    private boolean isListSupported(Access access) {
        return hasBehaviour(access, "list");
    }

    private boolean isCreateSupported(Access access) {
        return hasBehaviour(access, "create");
    }

    private boolean isValidateCreateSupported(Access access) {
        return hasBehaviour(access, "validateCreate");
    }

    private boolean isRefreshSupported(Access access) {
        return hasBehaviour(access, "refresh");
    }

    private boolean isExportSupported(Access access) {
        return hasBehaviour(access, "export");
    }

    private boolean isUpdateSupported(Access access) {
        return hasBehaviour(access, "update");
    }

    private boolean isValidateUpdateSupported(Access access) {
        return hasBehaviour(access, "validateUpdate");
    }

    private boolean isDeleteSupported(Access access) {
        return hasBehaviour(access, "delete");
    }

    private boolean isOrderSupported(Access access) {
        return hasBehaviour(access, "order");
    }

    private boolean isFilterSupported(Access access) {
        return hasBehaviour(access, "filter");
    }
    */
}
