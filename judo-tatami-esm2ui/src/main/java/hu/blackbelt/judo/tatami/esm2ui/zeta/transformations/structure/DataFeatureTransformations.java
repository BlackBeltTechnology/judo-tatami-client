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
import hu.blackbelt.judo.meta.esm.structure.Class;
import hu.blackbelt.judo.meta.esm.structure.DataFeature;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.type.BooleanType;
import hu.blackbelt.judo.meta.esm.type.DateType;
import hu.blackbelt.judo.meta.esm.type.EnumerationType;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.type.TimeType;
import hu.blackbelt.judo.meta.esm.type.TimestampType;
import hu.blackbelt.judo.meta.ui.data.AttributeType;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.DataType;
import hu.blackbelt.judo.meta.ui.data.MemberType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmActorTypeExtensions;
import hu.blackbelt.judo.zeta.annotation.Abstract;
import hu.blackbelt.judo.zeta.annotation.Extends;
import hu.blackbelt.judo.zeta.annotation.Greedy;
import hu.blackbelt.judo.zeta.annotation.Guard;
import hu.blackbelt.judo.zeta.annotation.Lazy;
import hu.blackbelt.judo.zeta.annotation.Primary;
import hu.blackbelt.judo.zeta.annotation.TransformRule;
import hu.blackbelt.judo.zeta.annotation.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.*;

/**
 * Transformation rules for ESM DataFeature to UI AttributeType.
 *
 * <p>Converts ESM structure data features (attributes) to UI data AttributeTypes.</p>
 *
 * <p>ETL Source: transformations/ui/modules/structure/dataFeature.etl</p>
 */
@TransformationContext(
    source = DataFeature.class,
    target = AttributeType.class
)
public class DataFeatureTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(DataFeatureTransformations.class);

    public DataFeatureTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    /**
     * Abstract rule for AttributeType base properties.
     */
    @TransformRule(
        name = ABSTRACT_ATTRIBUTE_TYPE,
        description = "Abstract base transformation for AttributeType"
    )
    @Abstract
    public TransformFunction<DataFeature, AttributeType> abstractAttributeType() {
        return (source, ctx) -> {
            AttributeType target = ctx.createTarget(AttributeType.class);

            // Set name
            target.setName(source.getName());

            // Set member type - DataFeature doesn't have getMemberType(), default to STORED
            // In ESM model, Attribute (subclass of DataFeature) might have this info
            target.setMemberType(MemberType.STORED);

            // Set read-only and required
            target.setIsReadOnly(source.isReadOnly());
            target.setIsRequired(source.isRequired());

            // Set filterable
            target.setIsFilterable(isFilterable(source));

            // Set data type
            DataType uiDataType = ctx.equivalent(source.getDataType(), DataType.class);
            target.setDataType(uiDataType);

            // Add annotations
            source.getAppliedAnnotations().forEach(annotation -> {
                hu.blackbelt.judo.meta.ui.data.Annotation uiAnnotation = 
                    ctx.equivalent(annotation, hu.blackbelt.judo.meta.ui.data.Annotation.class);
                if (uiAnnotation != null) {
                    target.getAnnotations().add(uiAnnotation);
                }
            });

            return target;
        };
    }

    /**
     * Transform ESM DataFeature to UI AttributeType.
     */
    @TransformRule(
        name = ATTRIBUTE_TYPE,
        description = "Transform ESM DataFeature to UI AttributeType"
    )
    @Greedy
    @Primary
    @Extends(ABSTRACT_ATTRIBUTE_TYPE)
    @Guard(method = "attributeTypeGuard")
    public TransformFunction<DataFeature, AttributeType> attributeType() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            // Execute parent rule first
            AttributeType target = ctx.executeParentRule(ABSTRACT_ATTRIBUTE_TYPE, source);

            // Set ID
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/AttributeType");

            // Add to class type
            if (source.eContainer() instanceof Class) {
                Class container = (Class) source.eContainer();
                ClassType classType = ctx.equivalent(container, ClassType.class);
                if (classType != null) {
                    classType.getAttributes().add(target);
                }
            }

            // Set profile picture flag
            target.setIsProfilePicture(source.getAppliedAnnotations().stream()
                .anyMatch(a -> "profilePicture".equals(a.getName())));

            LOG.debug("Created AttributeType [{}] into [{}]", target.getName(), 
                target.eContainer() != null ? ((ClassType) target.eContainer()).getName() : "null");

            return target;
        };
    }

    /**
     * Guard for attributeType rule - uses actorType from context.
     */
    public boolean attributeTypeGuard(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof DataFeature)) {
            return false;
        }
        DataFeature source = (DataFeature) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        return source.eContainer() instanceof Class
            && isGenerated((Class) source.eContainer(), actorType)
            && !source.isIsQuery();
    }

    /**
     * Clone AttributeType for lazy transformation.
     */
    @TransformRule(
        name = CLONE_ATTRIBUTE_TYPE,
        description = "Clone AttributeType for lazy transformation"
    )
    @Lazy
    @Greedy
    @Extends(ABSTRACT_ATTRIBUTE_TYPE)
    public TransformFunction<DataFeature, AttributeType> cloneAttributeType() {
        return (source, ctx) -> {
            AttributeType target = ctx.executeParentRule(ABSTRACT_ATTRIBUTE_TYPE, source);
            LOG.debug("Clone AttributeType [{}]", target.getName());
            return target;
        };
    }

    // Helper methods

    private boolean isFilterable(DataFeature feature) {
        // Check if container is a TransferObjectType with mapping
        if (feature.eContainer() instanceof TransferObjectType) {
            TransferObjectType container = (TransferObjectType) feature.eContainer();
            if (container.getMapping() == null) {
                return false;
            }
        } else {
            // Not a TransferObjectType, cannot determine mapping
            return false;
        }

        // Check if data type is filterable
        hu.blackbelt.judo.meta.esm.type.DataType dataType = feature.getDataType();
        return dataType instanceof StringType
            || dataType instanceof NumericType
            || dataType instanceof BooleanType
            || dataType instanceof DateType
            || dataType instanceof EnumerationType
            || dataType instanceof TimestampType
            || dataType instanceof TimeType;
    }

    private boolean isGenerated(Class clazz, ActorType actorType) {
        // Check if this class is part of the actor type's exposed transfer objects
        if (clazz instanceof TransferObjectType) {
            TransferObjectType tot = (TransferObjectType) clazz;
            // Check if actorType is null or matches
            ActorType classActorType = tot.getActorType();
            return classActorType == null || classActorType.equals(actorType);
        }
        // For non-TransferObjectType classes, assume they are generated
        return true;
    }
}
