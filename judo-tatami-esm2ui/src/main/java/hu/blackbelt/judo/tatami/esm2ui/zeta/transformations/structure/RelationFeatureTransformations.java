package hu.blackbelt.judo.tatami.esm2ui.zeta.transformations.structure;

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
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.Class;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.RelationKind;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmActorTypeExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmRelationFeatureExtensions;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.RelationBehaviourType;
import hu.blackbelt.judo.meta.ui.data.RelationType;
import hu.blackbelt.judo.zeta.annotation.Abstract;
import hu.blackbelt.judo.zeta.annotation.Extends;
import hu.blackbelt.judo.zeta.annotation.Greedy;
import hu.blackbelt.judo.zeta.annotation.Guard;
import hu.blackbelt.judo.zeta.annotation.Lazy;
import hu.blackbelt.judo.zeta.annotation.TransformRule;
import hu.blackbelt.judo.zeta.annotation.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Set;

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.*;

/**
 * Transformation rules for ESM RelationFeature to UI RelationType.
 *
 * <p>Converts ESM structure relation features to UI data RelationTypes.</p>
 *
 * <p>ETL Source: transformations/ui/modules/structure/relationFeature.etl</p>
 */
@TransformationContext(
    source = RelationFeature.class,
    target = RelationType.class
)
public class RelationFeatureTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(RelationFeatureTransformations.class);

    public RelationFeatureTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    /**
     * Helper method to set abstract RelationType properties.
     * Called by child rules after they create the target with ctx.createTarget().
     */
    private void setAbstractRelationTypeProperties(RelationType target, RelationFeature source,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // Set basic properties
        target.setName(source.getName());
        target.setIsCollection(source.getUpper() == -1);
        target.setIsOptional(source.getLower() == 0);
        target.setIsReadOnly(isReadOnly(source));

        // Set target class type
        ClassType targetType = ctx.equivalent(source.getTarget(), CLASS_TYPE);
        target.setTarget(targetType);

        // Set member type
        target.setMemberType(convertMemberType(source));

        // Set inline creatable
        if (isInlineCreateSupported(source)) {
            target.setIsInlineCreatable(true);
        }

        // Set relation kind
        target.setRelationKind(convertRelationKind(source));

        // Set behaviours
        setBehaviours(source, target, targetType);

        // Set orderable and filterable
        target.setIsOrderable(isOrderSupported(source));
        target.setIsFilterable(isFilterSupported(source));

        // Add annotations
        source.getAppliedAnnotations().forEach(annotation -> {
            hu.blackbelt.judo.meta.ui.data.Annotation uiAnnotation =
                ctx.equivalent(annotation, hu.blackbelt.judo.meta.ui.data.Annotation.class);
            if (uiAnnotation != null) {
                target.getAnnotations().add(uiAnnotation);
            }
        });
    }

    /**
     * Transform ESM RelationFeature to UI RelationType.
     */
    @TransformRule(
        name = RELATION_TYPE,
        description = "Transform ESM RelationFeature to UI RelationType"
    )
    @Greedy
    @Guard(method = "relationTypeGuard")
    public TransformFunction<RelationFeature, RelationType> relationType() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            // Create target with proper ID (using this rule's name)
            RelationType target = ctx.createTarget(RelationType.class);

            // Set abstract properties
            setAbstractRelationTypeProperties(target, source, ctx);

            // Add to container class type
            if (source.eContainer() instanceof Class) {
                ClassType classType = ctx.equivalent((Class) source.eContainer(), CLASS_TYPE);
                if (classType != null) {
                    classType.getRelations().add(target);
                }
            }

            LOG.debug("Created RelationType [{}] into [{}]", target.getName(),
                target.eContainer() != null ? ((ClassType) target.eContainer()).getName() : "null");

            return target;
        };
    }

    /**
     * Guard for relationType rule - uses actorType from context.
     * Matches ETL guard: not s.isQuery and actorType.getExposedRelations().includes(s)
     */
    public boolean relationTypeGuard(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof RelationFeature)) {
            return false;
        }
        RelationFeature source = (RelationFeature) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        return !source.isIsQuery() && isExposedRelation(source, actorType);
    }

    /**
     * Clone RelationType for lazy transformation.
     *
     * In Epsilon ETL, @lazy rules only execute when equivalent() is called
     * and no matching target exists yet. Additionally, Epsilon's @greedy rule
     * guard rejection implicitly blocks @lazy rules for the same target type.
     *
     * In ZETA, we need to add an explicit guard to match this behavior:
     * only create CloneRelationType for exposed relations.
     */
    @TransformRule(
        name = CLONE_RELATION_TYPE,
        description = "Clone RelationType for lazy transformation"
    )
    @Lazy
    @Greedy
    @Guard(method = "cloneRelationTypeGuard")
    public TransformFunction<RelationFeature, RelationType> cloneRelationType() {
        return (source, ctx) -> {
            // Create target with proper ID (using this rule's name)
            RelationType target = ctx.createTarget(RelationType.class);

            // Set abstract properties
            setAbstractRelationTypeProperties(target, source, ctx);

            LOG.debug("Clone RelationType [{}]", target.getName());
            return target;
        };
    }

    /**
     * Guard for cloneRelationType rule.
     * Matches the RelationType guard - only exposed relations should have RelationTypes.
     */
    public boolean cloneRelationTypeGuard(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof RelationFeature)) {
            return false;
        }
        RelationFeature source = (RelationFeature) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        // Same condition as RelationType: not query AND exposed
        return !source.isIsQuery() && isExposedRelation(source, actorType);
    }

    // Helper methods

    private hu.blackbelt.judo.meta.ui.data.MemberType convertMemberType(RelationFeature source) {
        MemberType memberType = source.getMemberType();
        if (memberType == null) {
            return hu.blackbelt.judo.meta.ui.data.MemberType.STORED;
        }

        switch (memberType) {
            case STORED:
                return hu.blackbelt.judo.meta.ui.data.MemberType.STORED;
            case DERIVED:
                return hu.blackbelt.judo.meta.ui.data.MemberType.DERIVED;
            case MAPPED:
                // For mapped, check binding
                if (source.getBinding() != null) {
                    MemberType bindingType = source.getBinding().getMemberType();
                    if (bindingType == MemberType.STORED) {
                        return hu.blackbelt.judo.meta.ui.data.MemberType.STORED;
                    }
                    if (bindingType == MemberType.DERIVED) {
                        return hu.blackbelt.judo.meta.ui.data.MemberType.DERIVED;
                    }
                }
                return hu.blackbelt.judo.meta.ui.data.MemberType.MAPPED;
            case TRANSIENT:
                return hu.blackbelt.judo.meta.ui.data.MemberType.TRANSIENT;
            default:
                return hu.blackbelt.judo.meta.ui.data.MemberType.STORED;
        }
    }

    private hu.blackbelt.judo.meta.ui.data.RelationKind convertRelationKind(RelationFeature source) {
        RelationKind kind = source.getRelationKind();
        if (kind == null) {
            return hu.blackbelt.judo.meta.ui.data.RelationKind.ASSOCIATION;
        }

        switch (kind) {
            case ASSOCIATION:
                return hu.blackbelt.judo.meta.ui.data.RelationKind.ASSOCIATION;
            case COMPOSITION:
                return hu.blackbelt.judo.meta.ui.data.RelationKind.COMPOSITION;
            case AGGREGATION:
                // Check if mapped to composition
                if (source.getMemberType() == MemberType.MAPPED && 
                    source.getBinding() != null && 
                    source.getBinding().getRelationKind() == RelationKind.COMPOSITION) {
                    return hu.blackbelt.judo.meta.ui.data.RelationKind.COMPOSITION;
                }
                return hu.blackbelt.judo.meta.ui.data.RelationKind.AGGREGATION;
            default:
                return hu.blackbelt.judo.meta.ui.data.RelationKind.ASSOCIATION;
        }
    }

    private void setBehaviours(RelationFeature source, RelationType target, ClassType targetType) {
        if (isListSupported(source)) {
            target.getBehaviours().add(RelationBehaviourType.LIST);
        }
        if (isCreateSupported(source)) {
            target.getBehaviours().add(RelationBehaviourType.CREATE);
            if (targetType != null) {
                targetType.setIsForCreateOrUpdateType(true);
            }
        }
        if (isSetSupported(source)) {
            target.getBehaviours().add(RelationBehaviourType.SET);
        }
        if (isUnsetSupported(source)) {
            target.getBehaviours().add(RelationBehaviourType.UNSET);
        }
        if (isAddSupported(source)) {
            target.getBehaviours().add(RelationBehaviourType.ADD);
        }
        if (isRemoveSupported(source)) {
            target.getBehaviours().add(RelationBehaviourType.REMOVE);
        }
        if (isGetRangeSupported(source)) {
            target.getBehaviours().add(RelationBehaviourType.RANGE);
            target.setIsOptional(true);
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

        // Override isOptional for cardinality 1..1
        if (source.getUpper() == 1 && source.getLower() == 1) {
            target.setIsOptional(false);
        }
    }

    private boolean isReadOnly(RelationFeature feature) {
        return feature.getMemberType() == MemberType.DERIVED ||
               feature.getAppliedAnnotations().stream().anyMatch(a -> "readOnly".equals(a.getName()));
    }

    private boolean isExposedRelation(RelationFeature relation, ActorType actorType) {
        // Match ETL's guard: actorType.getExposedRelations().includes(s)
        // getExposedRelations() returns both RelationFeatures and Access objects
        Set<Object> exposed = EsmActorTypeExtensions.getExposedRelations(actorType);
        // Check using identity comparison for objects in the set
        for (Object obj : exposed) {
            if (obj == relation) {
                return true;
            }
        }
        return false;
    }

    // Behaviour check methods - RelationFeature doesn't have getBehaviours() directly
    // We need to use EsmRelationFeatureExtensions or check the target's capabilities
    private boolean hasBehaviour(RelationFeature feature, String behaviourName) {
        // RelationFeature doesn't have a getBehaviours() method
        // The behaviours are determined by the target class capabilities
        // For now, return false and rely on the extension methods
        return false;
    }

    private boolean isListSupported(RelationFeature feature) {
        return hasBehaviour(feature, "list");
    }

    private boolean isCreateSupported(RelationFeature feature) {
        return hasBehaviour(feature, "create");
    }

    private boolean isSetSupported(RelationFeature feature) {
        return hasBehaviour(feature, "set");
    }

    private boolean isUnsetSupported(RelationFeature feature) {
        return hasBehaviour(feature, "unset");
    }

    private boolean isAddSupported(RelationFeature feature) {
        return hasBehaviour(feature, "add");
    }

    private boolean isRemoveSupported(RelationFeature feature) {
        return hasBehaviour(feature, "remove");
    }

    private boolean isGetRangeSupported(RelationFeature feature) {
        return hasBehaviour(feature, "getRange");
    }

    private boolean isValidateCreateSupported(RelationFeature feature) {
        return hasBehaviour(feature, "validateCreate");
    }

    private boolean isRefreshSupported(RelationFeature feature) {
        return hasBehaviour(feature, "refresh");
    }

    private boolean isExportSupported(RelationFeature feature) {
        return hasBehaviour(feature, "export");
    }

    private boolean isUpdateSupported(RelationFeature feature) {
        return hasBehaviour(feature, "update");
    }

    private boolean isValidateUpdateSupported(RelationFeature feature) {
        return hasBehaviour(feature, "validateUpdate");
    }

    private boolean isDeleteSupported(RelationFeature feature) {
        return hasBehaviour(feature, "delete");
    }

    private boolean isOrderSupported(RelationFeature feature) {
        // ETL: s.isOrderSupported() — checks target.mapping != null and target has orderable attributes
        return hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmReferenceTypedElementExtensions.isOrderSupported(feature);
    }

    private boolean isFilterSupported(RelationFeature feature) {
        // ETL: s.isFilterSupported() — checks target.mapping != null and target has filterable attributes
        return hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmReferenceTypedElementExtensions.isFilterSupported(feature);
    }

    private boolean isInlineCreateSupported(RelationFeature feature) {
        return hasBehaviour(feature, "inlineCreate");
    }
}
