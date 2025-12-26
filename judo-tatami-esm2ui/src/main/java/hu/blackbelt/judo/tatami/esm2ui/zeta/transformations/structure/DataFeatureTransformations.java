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
                LOG.info("AttributeType {} - container={}, classType={} (id={})", source.getName(),
                    container.getName(),
                    classType != null ? classType.getName() : "null",
                    classType != null ? System.identityHashCode(classType) : 0);
                if (classType != null) {
                    classType.getAttributes().add(target);
                    LOG.info("Added to classType.attributes (size now {})", classType.getAttributes().size());
                }
            }

            // Set profile picture flag
            target.setIsProfilePicture(source.getAppliedAnnotations().stream()
                .anyMatch(a -> "profilePicture".equals(a.getName())));

            LOG.info("Created AttributeType [{}] into [{}], isProfilePicture={}",
                target.getName(),
                target.eContainer() != null ? ((ClassType) target.eContainer()).getName() : "null",
                target.isIsProfilePicture());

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
        boolean containerIsClass = source.eContainer() instanceof Class;
        boolean generated = containerIsClass && isGenerated((Class) source.eContainer(), actorType);
        boolean notQuery = !source.isIsQuery();
        boolean result = containerIsClass && generated && notQuery;

        LOG.info("attributeTypeGuard: {} in {} - containerIsClass={}, generated={}, notQuery={}, result={}",
            source.getName(),
            containerIsClass ? ((Class) source.eContainer()).getName() : "non-class",
            containerIsClass, generated, notQuery, result);

        return result;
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
        // Check if this class is part of the actor type's exposed classes
        java.util.Set<Class> exposedClasses = EsmActorTypeExtensions.getExposedClasses(actorType);
        boolean result = exposedClasses.contains(clazz);
        if (!result) {
            LOG.info("isGenerated: {} NOT in exposedClasses. Exposed: {}",
                clazz.getName(), exposedClasses.stream().map(c -> c.getName()).collect(java.util.stream.Collectors.toList()));
        }
        return result;
    }

    /**
     * Get or create DataType using type-specific lookup to avoid framework rule matching issues.
     * The Zeta framework has issues matching generic DataType lookups, so we do explicit type checks.
     */
    private DataType getOrCreateDataType(hu.blackbelt.judo.meta.esm.type.DataType source,
                                          hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (source == null) {
            return null;
        }

        // Try type-specific equivalent lookups
        if (source instanceof StringType) {
            hu.blackbelt.judo.meta.ui.data.StringType result = ctx.equivalent(source, hu.blackbelt.judo.meta.ui.data.StringType.class);
            if (result == null) {
                result = createStringType((StringType) source, ctx);
            }
            return result;
        }
        if (source instanceof NumericType) {
            hu.blackbelt.judo.meta.ui.data.NumericType result = ctx.equivalent(source, hu.blackbelt.judo.meta.ui.data.NumericType.class);
            if (result == null) {
                result = createNumericType((NumericType) source, ctx);
            }
            return result;
        }
        if (source instanceof BooleanType) {
            hu.blackbelt.judo.meta.ui.data.BooleanType result = ctx.equivalent(source, hu.blackbelt.judo.meta.ui.data.BooleanType.class);
            if (result == null) {
                result = createBooleanType((BooleanType) source, ctx);
            }
            return result;
        }
        if (source instanceof DateType) {
            hu.blackbelt.judo.meta.ui.data.DateType result = ctx.equivalent(source, hu.blackbelt.judo.meta.ui.data.DateType.class);
            if (result == null) {
                result = createDateType((DateType) source, ctx);
            }
            return result;
        }
        if (source instanceof TimeType) {
            hu.blackbelt.judo.meta.ui.data.TimeType result = ctx.equivalent(source, hu.blackbelt.judo.meta.ui.data.TimeType.class);
            if (result == null) {
                result = createTimeType((TimeType) source, ctx);
            }
            return result;
        }
        if (source instanceof TimestampType) {
            hu.blackbelt.judo.meta.ui.data.TimestampType result = ctx.equivalent(source, hu.blackbelt.judo.meta.ui.data.TimestampType.class);
            if (result == null) {
                result = createTimestampType((TimestampType) source, ctx);
            }
            return result;
        }
        if (source instanceof hu.blackbelt.judo.meta.esm.type.BinaryType) {
            hu.blackbelt.judo.meta.ui.data.BinaryType result = ctx.equivalent(source, hu.blackbelt.judo.meta.ui.data.BinaryType.class);
            if (result == null) {
                result = createBinaryType((hu.blackbelt.judo.meta.esm.type.BinaryType) source, ctx);
            }
            return result;
        }
        if (source instanceof EnumerationType) {
            hu.blackbelt.judo.meta.ui.data.EnumerationType result = ctx.equivalent(source, hu.blackbelt.judo.meta.ui.data.EnumerationType.class);
            if (result == null) {
                result = createEnumerationType((EnumerationType) source, ctx);
            }
            return result;
        }
        if (source instanceof PasswordType) {
            hu.blackbelt.judo.meta.ui.data.PasswordType result = ctx.equivalent(source, hu.blackbelt.judo.meta.ui.data.PasswordType.class);
            if (result == null) {
                result = createPasswordType((PasswordType) source, ctx);
            }
            return result;
        }

        // Fallback - try generic lookup (may have issues)
        LOG.warn("Unknown DataType subclass: {}, attempting generic lookup", source.getClass().getName());
        return ctx.equivalent(source, DataType.class);
    }

    // Inline creation methods for DataTypes

    private hu.blackbelt.judo.meta.ui.data.StringType createStringType(StringType source,
                                                                        hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        ActorType actorType = ctx.getAttribute("actorType");
        hu.blackbelt.judo.meta.ui.data.StringType target = ctx.createTarget(hu.blackbelt.judo.meta.ui.data.StringType.class);
        target.setName(fqName(source));
        IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/StringType");
        target.setRegExp(source.getRegExp());
        target.setMaxLength(source.getMaxLength());
        addDataTypeToApplication(target, ctx);
        return target;
    }

    private hu.blackbelt.judo.meta.ui.data.NumericType createNumericType(NumericType source,
                                                                          hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        ActorType actorType = ctx.getAttribute("actorType");
        hu.blackbelt.judo.meta.ui.data.NumericType target = ctx.createTarget(hu.blackbelt.judo.meta.ui.data.NumericType.class);
        target.setName(fqName(source));
        IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/NumericType");
        target.setPrecision(source.getPrecision());
        target.setScale(source.getScale());
        addDataTypeToApplication(target, ctx);
        return target;
    }

    private hu.blackbelt.judo.meta.ui.data.BooleanType createBooleanType(BooleanType source,
                                                                          hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        ActorType actorType = ctx.getAttribute("actorType");
        hu.blackbelt.judo.meta.ui.data.BooleanType target = ctx.createTarget(hu.blackbelt.judo.meta.ui.data.BooleanType.class);
        target.setName(fqName(source));
        IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/BooleanType");
        addDataTypeToApplication(target, ctx);
        return target;
    }

    private hu.blackbelt.judo.meta.ui.data.DateType createDateType(DateType source,
                                                                    hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        ActorType actorType = ctx.getAttribute("actorType");
        hu.blackbelt.judo.meta.ui.data.DateType target = ctx.createTarget(hu.blackbelt.judo.meta.ui.data.DateType.class);
        target.setName(fqName(source));
        IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/DateType");
        addDataTypeToApplication(target, ctx);
        return target;
    }

    private hu.blackbelt.judo.meta.ui.data.TimeType createTimeType(TimeType source,
                                                                    hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        ActorType actorType = ctx.getAttribute("actorType");
        hu.blackbelt.judo.meta.ui.data.TimeType target = ctx.createTarget(hu.blackbelt.judo.meta.ui.data.TimeType.class);
        target.setName(fqName(source));
        IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TimeType");
        addDataTypeToApplication(target, ctx);
        return target;
    }

    private hu.blackbelt.judo.meta.ui.data.TimestampType createTimestampType(TimestampType source,
                                                                              hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        ActorType actorType = ctx.getAttribute("actorType");
        hu.blackbelt.judo.meta.ui.data.TimestampType target = ctx.createTarget(hu.blackbelt.judo.meta.ui.data.TimestampType.class);
        target.setName(fqName(source));
        IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TimestampType");
        addDataTypeToApplication(target, ctx);
        return target;
    }

    private hu.blackbelt.judo.meta.ui.data.BinaryType createBinaryType(hu.blackbelt.judo.meta.esm.type.BinaryType source,
                                                                        hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        ActorType actorType = ctx.getAttribute("actorType");
        hu.blackbelt.judo.meta.ui.data.BinaryType target = ctx.createTarget(hu.blackbelt.judo.meta.ui.data.BinaryType.class);
        target.setName(fqName(source));
        IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/BinaryType");
        target.setMaxFileSize(source.getMaxFileSize());
        // Set mime types - required field
        source.getMimeTypes().forEach(mimeType -> {
            hu.blackbelt.judo.meta.ui.data.MimeType uiMimeType = ctx.equivalent(mimeType, hu.blackbelt.judo.meta.ui.data.MimeType.class);
            if (uiMimeType == null) {
                uiMimeType = createMimeType(mimeType, ctx);
            }
            if (uiMimeType != null) {
                target.getMimeTypes().add(uiMimeType);
            }
        });
        addDataTypeToApplication(target, ctx);
        return target;
    }

    private hu.blackbelt.judo.meta.ui.data.MimeType createMimeType(hu.blackbelt.judo.meta.esm.namespace.MimeType source,
                                                                    hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        ActorType actorType = ctx.getAttribute("actorType");
        hu.blackbelt.judo.meta.ui.data.MimeType target = ctx.createTarget(hu.blackbelt.judo.meta.ui.data.MimeType.class);
        IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/MimeType");
        target.setType(source.getType());
        target.setSubType(source.getSubType());
        // Add to application
        hu.blackbelt.judo.meta.ui.Application application = ctx.equivalent(actorType, hu.blackbelt.judo.meta.ui.Application.class);
        if (application != null) {
            application.getMimeTypes().add(target);
        }
        return target;
    }

    private hu.blackbelt.judo.meta.ui.data.EnumerationType createEnumerationType(EnumerationType source,
                                                                                  hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        ActorType actorType = ctx.getAttribute("actorType");
        hu.blackbelt.judo.meta.ui.data.EnumerationType target = ctx.createTarget(hu.blackbelt.judo.meta.ui.data.EnumerationType.class);
        target.setName(fqName(source));
        IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/EnumerationType");

        // Add members (required by validation)
        for (EnumerationMember esmMember : source.getMembers()) {
            hu.blackbelt.judo.meta.ui.data.EnumerationMember uiMember = ctx.create(hu.blackbelt.judo.meta.ui.data.EnumerationMember.class);
            IdExtensions.setId(uiMember, actorType.getName() + "/(esm/" + IdExtensions.getId(esmMember) + ")/EnumerationTypeMember");
            uiMember.setName(esmMember.getName());
            uiMember.setOrdinal(esmMember.getOrdinal());
            target.getMembers().add(uiMember);
        }

        addDataTypeToApplication(target, ctx);
        return target;
    }

    private hu.blackbelt.judo.meta.ui.data.PasswordType createPasswordType(PasswordType source,
                                                                            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        ActorType actorType = ctx.getAttribute("actorType");
        hu.blackbelt.judo.meta.ui.data.PasswordType target = ctx.createTarget(hu.blackbelt.judo.meta.ui.data.PasswordType.class);
        target.setName(fqName(source));
        IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/PasswordType");
        addDataTypeToApplication(target, ctx);
        return target;
    }

    private void addDataTypeToApplication(DataType dataType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        ActorType actorType = ctx.getAttribute("actorType");
        hu.blackbelt.judo.meta.ui.Application application = ctx.equivalent(actorType, hu.blackbelt.judo.meta.ui.Application.class);
        if (application != null) {
            application.getDataTypes().add(dataType);
        }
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
