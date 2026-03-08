package hu.blackbelt.judo.tatami.esm2ui.zeta.transformations.type;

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
import hu.blackbelt.judo.meta.esm.measure.MeasuredType;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.type.BinaryType;
import hu.blackbelt.judo.meta.esm.type.BooleanType;
import hu.blackbelt.judo.meta.esm.type.DateType;
import hu.blackbelt.judo.meta.esm.type.EnumerationMember;
import hu.blackbelt.judo.meta.esm.type.EnumerationType;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import hu.blackbelt.judo.meta.esm.type.PasswordType;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.type.TimeType;
import hu.blackbelt.judo.meta.esm.type.TimestampType;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.data.DataType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.zeta.annotation.Abstract;
import hu.blackbelt.judo.zeta.annotation.Extends;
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
 * Transformation rules for ESM data types to UI data types.
 *
 * <p>Converts ESM type definitions to UI data types.</p>
 *
 * <p>ETL Sources: transformations/ui/modules/type/*.etl</p>
 */
@TransformationContext(
    source = hu.blackbelt.judo.meta.esm.type.DataType.class,
    target = DataType.class
)
public class TypeTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(TypeTransformations.class);

    public TypeTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Abstract Base Rule ====================

    /**
     * Abstract base rule for DataType.
     */
    @TransformRule(
        name = ABSTRACT_DATA_TYPE,
        description = "Abstract base transformation for DataType"
    )
    @Abstract
    public TransformFunction<hu.blackbelt.judo.meta.esm.type.DataType, DataType> abstractDataType() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            DataType target = ctx.createTarget(DataType.class);
            target.setName(fqName(source));
            
            // Add to application's data types
            Application application = ctx.equivalent(actorType, APPLICATION);
            if (application != null) {
                application.getDataTypes().add(target);
            }
            
            return target;
        };
    }

    // ==================== String Type ====================

    @TransformRule(
        name = STRING_TYPE,
        description = "Transform ESM StringType to UI StringType"
    )
    @Greedy
    @Guard(method = "stringTypeGuard")
    @Extends(ABSTRACT_DATA_TYPE)
    public TransformFunction<StringType, hu.blackbelt.judo.meta.ui.data.StringType> stringType() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            hu.blackbelt.judo.meta.ui.data.StringType target = ctx.createTarget(hu.blackbelt.judo.meta.ui.data.StringType.class);
            
            // Set base properties
            target.setName(fqName(source));
            
            // Set string-specific properties
            target.setRegExp(source.getRegExp());
            target.setMaxLength(source.getMaxLength());

            // Set operator (ETL: t.operator = actorType.equivalent("StringOperation"))
            target.setOperator((hu.blackbelt.judo.meta.ui.data.EnumerationType) ctx.equivalent(actorType, STRING_OPERATION));

            // Add to application
            Application application = ctx.equivalent(actorType, APPLICATION);
            if (application != null) {
                application.getDataTypes().add(target);
            }

            LOG.debug("Created StringType: {}", target.getName());
            return target;
        };
    }

    // ==================== Numeric Type ====================

    @TransformRule(
        name = NUMERIC_TYPE,
        description = "Transform ESM NumericType to UI NumericType"
    )
    @Greedy
    @Guard(method = "numericTypeGuard")
    @Extends(ABSTRACT_DATA_TYPE)
    public TransformFunction<NumericType, hu.blackbelt.judo.meta.ui.data.NumericType> numericType() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            hu.blackbelt.judo.meta.ui.data.NumericType target = ctx.createTarget(hu.blackbelt.judo.meta.ui.data.NumericType.class);

            target.setName(fqName(source));
            target.setPrecision(source.getPrecision());
            target.setScale(source.getScale());

            // Set operator (ETL: t.operator = actorType.equivalent("NumericOperation"))
            target.setOperator((hu.blackbelt.judo.meta.ui.data.EnumerationType) ctx.equivalent(actorType, NUMERIC_OPERATION));

            Application application = ctx.equivalent(actorType, APPLICATION);
            if (application != null) {
                application.getDataTypes().add(target);
            }

            LOG.debug("Created NumericType: {}", target.getName());
            return target;
        };
    }

    // ==================== Boolean Type ====================

    @TransformRule(
        name = BOOLEAN_TYPE,
        description = "Transform ESM BooleanType to UI BooleanType"
    )
    @Greedy
    @Guard(method = "booleanTypeGuard")
    @Extends(ABSTRACT_DATA_TYPE)
    public TransformFunction<BooleanType, hu.blackbelt.judo.meta.ui.data.BooleanType> booleanType() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            hu.blackbelt.judo.meta.ui.data.BooleanType target = ctx.createTarget(hu.blackbelt.judo.meta.ui.data.BooleanType.class);
            
            target.setName(fqName(source));

            // Set operator (ETL: t.operator = actorType.equivalent("BooleanOperation"))
            target.setOperator((hu.blackbelt.judo.meta.ui.data.EnumerationType) ctx.equivalent(actorType, BOOLEAN_OPERATION));

            Application application = ctx.equivalent(actorType, APPLICATION);
            if (application != null) {
                application.getDataTypes().add(target);
            }

            LOG.debug("Created BooleanType: {}", target.getName());
            return target;
        };
    }

    // ==================== Date Type ====================

    @TransformRule(
        name = DATE_TYPE,
        description = "Transform ESM DateType to UI DateType"
    )
    @Greedy
    @Guard(method = "dateTypeGuard")
    @Extends(ABSTRACT_DATA_TYPE)
    public TransformFunction<DateType, hu.blackbelt.judo.meta.ui.data.DateType> dateType() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            hu.blackbelt.judo.meta.ui.data.DateType target = ctx.createTarget(hu.blackbelt.judo.meta.ui.data.DateType.class);

            target.setName(fqName(source));

            // Set operator (ETL: t.operator = actorType.equivalent("NumericOperation"))
            target.setOperator((hu.blackbelt.judo.meta.ui.data.EnumerationType) ctx.equivalent(actorType, NUMERIC_OPERATION));

            Application application = ctx.equivalent(actorType, APPLICATION);
            if (application != null) {
                application.getDataTypes().add(target);
            }

            LOG.debug("Created DateType: {}", target.getName());
            return target;
        };
    }

    // ==================== Time Type ====================

    @TransformRule(
        name = TIME_TYPE,
        description = "Transform ESM TimeType to UI TimeType"
    )
    @Greedy
    @Guard(method = "timeTypeGuard")
    @Extends(ABSTRACT_DATA_TYPE)
    public TransformFunction<TimeType, hu.blackbelt.judo.meta.ui.data.TimeType> timeType() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            hu.blackbelt.judo.meta.ui.data.TimeType target = ctx.createTarget(hu.blackbelt.judo.meta.ui.data.TimeType.class);

            target.setName(fqName(source));

            // Set operator (ETL: t.operator = actorType.equivalent("NumericOperation"))
            target.setOperator((hu.blackbelt.judo.meta.ui.data.EnumerationType) ctx.equivalent(actorType, NUMERIC_OPERATION));

            Application application = ctx.equivalent(actorType, APPLICATION);
            if (application != null) {
                application.getDataTypes().add(target);
            }

            LOG.debug("Created TimeType: {}", target.getName());
            return target;
        };
    }

    // ==================== Timestamp Type ====================

    @TransformRule(
        name = TIMESTAMP_TYPE,
        description = "Transform ESM TimestampType to UI TimestampType"
    )
    @Greedy
    @Guard(method = "timestampTypeGuard")
    @Extends(ABSTRACT_DATA_TYPE)
    public TransformFunction<TimestampType, hu.blackbelt.judo.meta.ui.data.TimestampType> timestampType() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            hu.blackbelt.judo.meta.ui.data.TimestampType target = ctx.createTarget(hu.blackbelt.judo.meta.ui.data.TimestampType.class);

            target.setName(fqName(source));

            // Set operator (ETL: t.operator = actorType.equivalent("NumericOperation"))
            target.setOperator((hu.blackbelt.judo.meta.ui.data.EnumerationType) ctx.equivalent(actorType, NUMERIC_OPERATION));

            Application application = ctx.equivalent(actorType, APPLICATION);
            if (application != null) {
                application.getDataTypes().add(target);
            }

            LOG.debug("Created TimestampType: {}", target.getName());
            return target;
        };
    }

    // ==================== Binary Type ====================

    @TransformRule(
        name = BINARY_TYPE,
        description = "Transform ESM BinaryType to UI BinaryType"
    )
    @Greedy
    @Guard(method = "binaryTypeGuard")
    @Extends(ABSTRACT_DATA_TYPE)
    public TransformFunction<BinaryType, hu.blackbelt.judo.meta.ui.data.BinaryType> binaryType() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            hu.blackbelt.judo.meta.ui.data.BinaryType target = ctx.createTarget(hu.blackbelt.judo.meta.ui.data.BinaryType.class);
            
            target.setName(fqName(source));
            target.setMaxFileSize(source.getMaxFileSize());
            
            // Set mime types
            source.getMimeTypes().forEach(mimeType -> {
                hu.blackbelt.judo.meta.ui.data.MimeType uiMimeType = ctx.equivalent(mimeType, hu.blackbelt.judo.meta.ui.data.MimeType.class);
                if (uiMimeType != null) {
                    target.getMimeTypes().add(uiMimeType);
                }
            });
            
            Application application = ctx.equivalent(actorType, APPLICATION);
            if (application != null) {
                application.getDataTypes().add(target);
            }
            
            LOG.debug("Created BinaryType: {}", target.getName());
            return target;
        };
    }

    // ==================== Password Type ====================

    @TransformRule(
        name = PASSWORD_TYPE,
        description = "Transform ESM PasswordType to UI PasswordType"
    )
    @Greedy
    @Guard(method = "passwordTypeGuard")
    @Extends(ABSTRACT_DATA_TYPE)
    public TransformFunction<PasswordType, hu.blackbelt.judo.meta.ui.data.PasswordType> passwordType() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            hu.blackbelt.judo.meta.ui.data.PasswordType target = ctx.createTarget(hu.blackbelt.judo.meta.ui.data.PasswordType.class);

            target.setName(fqName(source));

            // Set operator (ETL: t.operator = actorType.equivalent("StringOperation"))
            target.setOperator((hu.blackbelt.judo.meta.ui.data.EnumerationType) ctx.equivalent(actorType, STRING_OPERATION));

            Application application = ctx.equivalent(actorType, APPLICATION);
            if (application != null) {
                application.getDataTypes().add(target);
            }

            LOG.debug("Created PasswordType: {}", target.getName());
            return target;
        };
    }

    // ==================== Enumeration Type ====================

    @TransformRule(
        name = ENUMERATION_TYPE,
        description = "Transform ESM EnumerationType to UI EnumerationType"
    )
    @Lazy
    @Greedy
    @Guard(method = "enumerationTypeGuard")
    @Extends(ABSTRACT_DATA_TYPE)
    public TransformFunction<EnumerationType, hu.blackbelt.judo.meta.ui.data.EnumerationType> enumerationType() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            hu.blackbelt.judo.meta.ui.data.EnumerationType target = ctx.createTarget(hu.blackbelt.judo.meta.ui.data.EnumerationType.class);

            target.setName(fqName(source));

            // Set operator (ETL: t.operator = actorType.equivalent("EnumerationOperation"))
            target.setOperator((hu.blackbelt.judo.meta.ui.data.EnumerationType) ctx.equivalent(actorType, ENUMERATION_OPERATION));

            // Add members - they are created by enumerationTypeMember rule
            for (EnumerationMember esmMember : source.getMembers()) {
                hu.blackbelt.judo.meta.ui.data.EnumerationMember uiMember =
                    ctx.equivalent(esmMember, ENUMERATION_TYPE_MEMBER);
                if (uiMember != null && !target.getMembers().contains(uiMember)) {
                    target.getMembers().add(uiMember);
                }
            }

            Application application = ctx.equivalent(actorType, APPLICATION);
            if (application != null) {
                application.getDataTypes().add(target);
            }

            LOG.debug("Created EnumerationType: {} with {} members", target.getName(), target.getMembers().size());
            return target;
        };
    }

    // ==================== Enumeration Member ====================

    @TransformRule(
        name = ENUMERATION_TYPE_MEMBER,
        description = "Transform ESM EnumerationMember to UI EnumerationMember",
        sourceTypes = EnumerationMember.class,
        targetTypes = hu.blackbelt.judo.meta.ui.data.EnumerationMember.class
    )
    @Lazy
    @Greedy
    public TransformFunction<EnumerationMember, hu.blackbelt.judo.meta.ui.data.EnumerationMember> enumerationTypeMember() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            hu.blackbelt.judo.meta.ui.data.EnumerationMember target = ctx.createTarget(hu.blackbelt.judo.meta.ui.data.EnumerationMember.class);

            target.setName(source.getName());
            target.setOrdinal(source.getOrdinal());

            // Note: Member is added to parent EnumerationType by the enumerationType rule

            LOG.debug("Created EnumerationMember: {}", target.getName());
            return target;
        };
    }

    // ==================== Enumeration Member Option ====================

    @TransformRule(
        name = ENUMERATION_MEMBER_OPTION,
        description = "Transform ESM EnumerationMember to UI Option",
        sourceTypes = EnumerationMember.class,
        targetTypes = hu.blackbelt.judo.meta.ui.Option.class
    )
    @Lazy
    @Greedy
    public TransformFunction<EnumerationMember, hu.blackbelt.judo.meta.ui.Option> enumerationMemberOption() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            hu.blackbelt.judo.meta.ui.Option target = ctx.createTarget(hu.blackbelt.judo.meta.ui.Option.class);
            
            target.setSelected(false);
            target.setName(source.getName());

            // ETL: t.enumerationMember = s.equivalent("EnumerationTypeMember")
            // First ensure the parent EnumerationType exists with all members
            EnumerationType esmEnumType = (EnumerationType) source.eContainer();
            if (esmEnumType != null) {
                hu.blackbelt.judo.meta.ui.data.EnumerationType uiEnumType =
                    ctx.equivalent(esmEnumType, ENUMERATION_TYPE);
                if (uiEnumType != null) {
                    // Find the member by ordinal in the type's members
                    hu.blackbelt.judo.meta.ui.data.EnumerationMember foundMember = null;
                    for (hu.blackbelt.judo.meta.ui.data.EnumerationMember member : uiEnumType.getMembers()) {
                        if (member.getOrdinal() == source.getOrdinal()) {
                            foundMember = member;
                            break;
                        }
                    }

                    if (foundMember != null) {
                        target.setEnumerationMember(foundMember);
                    } else {
                        // Member not found in type's list - create it directly
                        // This handles the case where ctx.equivalent() creates an orphan member
                        hu.blackbelt.judo.meta.ui.data.EnumerationMember newMember =
                            ctx.createTarget(hu.blackbelt.judo.meta.ui.data.EnumerationMember.class);
                        newMember.setName(source.getName());
                        newMember.setOrdinal(source.getOrdinal());
                        uiEnumType.getMembers().add(newMember);
                        target.setEnumerationMember(newMember);
                        LOG.debug("EnumerationMemberOption: Created member {} for type {}",
                            source.getName(), uiEnumType.getName());
                    }
                }
            }

            if (target.getEnumerationMember() == null) {
                if (esmEnumType == null) {
                    LOG.warn("EnumerationMemberOption: esmEnumType is null for {}", source.getName());
                } else {
                    hu.blackbelt.judo.meta.ui.data.EnumerationType checkType =
                        ctx.equivalent(esmEnumType, ENUMERATION_TYPE);
                    LOG.warn("EnumerationMemberOption: Could not find EnumerationMember for {} (ordinal={}), uiEnumType={}, memberCount={}",
                        source.getName(), source.getOrdinal(),
                        checkType != null ? checkType.getName() : "null",
                        checkType != null ? checkType.getMembers().size() : 0);
                }
            }

            LOG.debug("Created EnumerationMemberOption: {}", target.getName());
            return target;
        };
    }

    // ==================== Measured Type ====================

    @TransformRule(
        name = MEASURED_TYPE,
        description = "Transform ESM MeasuredType to UI NumericType"
    )
    @Greedy
    @Guard(method = "measuredTypeGuard")
    @Extends(ABSTRACT_DATA_TYPE)
    public TransformFunction<MeasuredType, hu.blackbelt.judo.meta.ui.data.NumericType> measuredType() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            hu.blackbelt.judo.meta.ui.data.NumericType target = ctx.createTarget(hu.blackbelt.judo.meta.ui.data.NumericType.class);
            
            target.setName(fqName(source));
            target.setPrecision(source.getPrecision());
            target.setScale(source.getScale());

            // Set operator (ETL: t.operator = actorType.equivalent("NumericOperation"))
            target.setOperator((hu.blackbelt.judo.meta.ui.data.EnumerationType) ctx.equivalent(actorType, NUMERIC_OPERATION));

            Application application = ctx.equivalent(actorType, APPLICATION);
            if (application != null) {
                application.getDataTypes().add(target);
            }

            LOG.debug("Created MeasuredType: {}", target.getName());
            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean stringTypeGuard(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        return eObject instanceof StringType;
    }

    public boolean numericTypeGuard(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        return eObject instanceof NumericType && !(eObject instanceof MeasuredType);
    }

    public boolean booleanTypeGuard(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        return eObject instanceof BooleanType;
    }

    public boolean dateTypeGuard(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        return eObject instanceof DateType;
    }

    public boolean timeTypeGuard(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        return eObject instanceof TimeType;
    }

    public boolean timestampTypeGuard(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        return eObject instanceof TimestampType;
    }

    public boolean binaryTypeGuard(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        return eObject instanceof BinaryType;
    }

    public boolean passwordTypeGuard(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        return eObject instanceof PasswordType;
    }

    public boolean enumerationTypeGuard(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        return eObject instanceof EnumerationType;
    }

    public boolean measuredTypeGuard(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        return eObject instanceof MeasuredType;
    }

    // ==================== Helper Methods ====================

    private String fqName(NamespaceElement element) {
        StringBuilder fqName = new StringBuilder(element.getName());
        EObject container = element.eContainer();
        while (container instanceof Package) {
            fqName.insert(0, ((Package) container).getName() + "::");
            container = container.eContainer();
        }
        return fqName.toString();
    }
}
