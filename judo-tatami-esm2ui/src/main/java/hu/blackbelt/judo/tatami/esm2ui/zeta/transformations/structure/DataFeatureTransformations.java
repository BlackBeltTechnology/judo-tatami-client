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
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.type.BooleanType;
import hu.blackbelt.judo.meta.esm.type.DateType;
import hu.blackbelt.judo.meta.esm.type.EnumerationMember;
import hu.blackbelt.judo.meta.esm.type.EnumerationType;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import hu.blackbelt.judo.meta.esm.type.PasswordType;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.type.TimeType;
import hu.blackbelt.judo.meta.esm.type.TimestampType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmClassExtensions;
import hu.blackbelt.judo.meta.ui.data.AttributeType;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.DataType;
import hu.blackbelt.judo.meta.ui.data.MemberType;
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
     * Helper method to set abstract AttributeType properties.
     * Called by child rules after they create the target with ctx.createTarget().
     */
    private void setAbstractAttributeTypeProperties(AttributeType target, DataFeature source,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // Set name
        target.setName(source.getName());

        // Set member type - check if source is DataMember which has getMemberType()
        target.setMemberType(convertMemberType(source));

        // Set read-only and required
        target.setIsReadOnly(source.isReadOnly());
        target.setIsRequired(source.isRequired());

        // Set filterable
        target.setIsFilterable(isFilterable(source));

        // Set data type - use safe lookup to avoid framework rule matching issues
        DataType uiDataType = getOrCreateDataType(source.getDataType(), ctx);
        target.setDataType(uiDataType);

        // Add annotations
        source.getAppliedAnnotations().forEach(annotation -> {
            hu.blackbelt.judo.meta.ui.data.Annotation uiAnnotation =
                ctx.equivalent(annotation, ANNOTATION);
            if (uiAnnotation != null) {
                target.getAnnotations().add(uiAnnotation);
            }
        });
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
    @Guard(method = "attributeTypeGuard")
    public TransformFunction<DataFeature, AttributeType> attributeType() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            // Create target with proper ID (using this rule's name)
            AttributeType target = ctx.createTarget(AttributeType.class, source, ATTRIBUTE_TYPE);

            // Set abstract properties
            setAbstractAttributeTypeProperties(target, source, ctx);

            // Add to class type (matches ETL's s.eContainer.equivalent("ClassType").attributes.add(t))
            if (source.eContainer() instanceof Class) {
                Class container = (Class) source.eContainer();
                ClassType classType = ctx.equivalent(container, CLASS_TYPE);
                if (classType != null) {
                    classType.getAttributes().add(target);
                }
            }

            // Set profile picture flag
            target.setIsProfilePicture(source.getAppliedAnnotations().stream()
                .anyMatch(a -> "profilePicture".equals(a.getName())));

            return target;
        };
    }

    /**
     * Guard for attributeType rule - uses actorType from context.
     * ETL guard: s.eContainer.isGenerated() and not s.isQuery
     */
    public boolean attributeTypeGuard(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof DataFeature)) {
            return false;
        }
        DataFeature source = (DataFeature) eObject;

        // Check if container is a TransferObjectType
        if (!(source.eContainer() instanceof TransferObjectType)) {
            return false;
        }

        TransferObjectType container = (TransferObjectType) source.eContainer();
        ActorType actorType = ctx.getAttribute("actorType");

        // ETL: s.eContainer.isGenerated() — only create attributes for TransferObjectTypes exposed to this actorType
        if (!EsmClassExtensions.isGenerated(container, actorType)) {
            return false;
        }

        // Check if not a query
        return !source.isIsQuery();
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
    public TransformFunction<DataFeature, AttributeType> cloneAttributeType() {
        return (source, ctx) -> {
            // Create target with proper ID (using this rule's name)
            AttributeType target = ctx.createTarget(AttributeType.class, source, CLONE_ATTRIBUTE_TYPE);

            // Set abstract properties
            setAbstractAttributeTypeProperties(target, source, ctx);

            LOG.debug("Clone AttributeType [{}]", target.getName());
            return target;
        };
    }

    // Helper methods

    /**
     * Convert ESM MemberType to UI MemberType.
     * DataFeature doesn't have getMemberType(), but DataMember (subclass) does.
     */
    private MemberType convertMemberType(DataFeature source) {
        if (!(source instanceof DataMember)) {
            return MemberType.STORED; // default
        }
        DataMember member = (DataMember) source;
        hu.blackbelt.judo.meta.esm.structure.MemberType esmMemberType = member.getMemberType();
        if (esmMemberType == null) {
            return MemberType.STORED;
        }
        switch (esmMemberType) {
            case STORED:
                return MemberType.STORED;
            case DERIVED:
                return MemberType.DERIVED;
            case MAPPED:
                return MemberType.MAPPED;
            case TRANSIENT:
                return MemberType.TRANSIENT;
            default:
                return MemberType.STORED;
        }
    }

    private boolean isFilterable(DataFeature feature) {
        // ETL: s.eContainer.mapping.isDefined() and s.memberType <> TRANSIENT and
        //      (s.memberType == MAPPED implies s.binding?.memberType <> TRANSIENT) and
        //      (s.memberType == DERIVED implies s.eContainer.mapping.isDefined()) and
        //      (dataType checks)

        // Check if container is a TransferObjectType with mapping
        if (!(feature.eContainer() instanceof TransferObjectType)) {
            return false;
        }
        TransferObjectType container = (TransferObjectType) feature.eContainer();
        if (container.getMapping() == null) {
            return false;
        }

        // Check memberType != TRANSIENT
        if (feature instanceof DataMember) {
            DataMember member = (DataMember) feature;
            hu.blackbelt.judo.meta.esm.structure.MemberType memberType = member.getMemberType();

            if (memberType == hu.blackbelt.judo.meta.esm.structure.MemberType.TRANSIENT) {
                return false;
            }

            // MAPPED implies binding.memberType != TRANSIENT
            if (memberType == hu.blackbelt.judo.meta.esm.structure.MemberType.MAPPED) {
                if (member.getBinding() == null
                        || (member.getBinding() instanceof DataMember
                            && ((DataMember) member.getBinding()).getMemberType() == hu.blackbelt.judo.meta.esm.structure.MemberType.TRANSIENT)) {
                    return false;
                }
            }

            // DERIVED implies eContainer.mapping.isDefined() — already checked above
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

    /**
     * Get DataType using class-based equivalent() call.
     * ETL uses: s.dataType.equivalent() — unnamed, dispatches to whichever concrete rule
     * (StringType, NumericType, etc.) transformed this DataType.
     * ZETA: Use class-based lookup since the concrete @Greedy rules already executed.
     */
    private DataType getOrCreateDataType(hu.blackbelt.judo.meta.esm.type.DataType source,
                                          hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (source == null) {
            return null;
        }
        return ctx.equivalent(source, DataType.class);
    }

    private String fqName(hu.blackbelt.judo.meta.esm.namespace.NamespaceElement element) {
        StringBuilder fqName = new StringBuilder(element.getName());
        org.eclipse.emf.ecore.EObject container = element.eContainer();
        while (container instanceof hu.blackbelt.judo.meta.esm.namespace.Package) {
            fqName.insert(0, ((hu.blackbelt.judo.meta.esm.namespace.Package) container).getName() + "::");
            container = container.eContainer();
        }
        return fqName.toString();
    }
}
