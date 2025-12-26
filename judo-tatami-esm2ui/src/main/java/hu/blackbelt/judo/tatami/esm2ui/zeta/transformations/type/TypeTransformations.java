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
            Application application = ctx.equivalent(actorType, Application.class);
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
    @Extends(ABSTRACT_DATA_TYPE)
    public TransformFunction<StringType, hu.blackbelt.judo.meta.ui.data.StringType> stringType() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            hu.blackbelt.judo.meta.ui.data.StringType target = ctx.createTarget(hu.blackbelt.judo.meta.ui.data.StringType.class);
            
            // Set base properties
            target.setName(fqName(source));
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/StringType");
            
            // Set string-specific properties
            target.setRegExp(source.getRegExp());
            target.setMaxLength(source.getMaxLength());
            
            // Add to application
            Application application = ctx.equivalent(actorType, Application.class);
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
    @Extends(ABSTRACT_DATA_TYPE)
    public TransformFunction<NumericType, hu.blackbelt.judo.meta.ui.data.NumericType> numericType() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            hu.blackbelt.judo.meta.ui.data.NumericType target = ctx.createTarget(hu.blackbelt.judo.meta.ui.data.NumericType.class);
            
            target.setName(fqName(source));
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/NumericType");
            target.setPrecision(source.getPrecision());
            target.setScale(source.getScale());
            
            Application application = ctx.equivalent(actorType, Application.class);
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
    @Extends(ABSTRACT_DATA_TYPE)
    public TransformFunction<BooleanType, hu.blackbelt.judo.meta.ui.data.BooleanType> booleanType() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            hu.blackbelt.judo.meta.ui.data.BooleanType target = ctx.createTarget(hu.blackbelt.judo.meta.ui.data.BooleanType.class);
            
            target.setName(fqName(source));
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/BooleanType");
            
            Application application = ctx.equivalent(actorType, Application.class);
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
    @Extends(ABSTRACT_DATA_TYPE)
    public TransformFunction<DateType, hu.blackbelt.judo.meta.ui.data.DateType> dateType() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            hu.blackbelt.judo.meta.ui.data.DateType target = ctx.createTarget(hu.blackbelt.judo.meta.ui.data.DateType.class);
            
            target.setName(fqName(source));
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/DateType");
            
            Application application = ctx.equivalent(actorType, Application.class);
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
    @Extends(ABSTRACT_DATA_TYPE)
    public TransformFunction<TimeType, hu.blackbelt.judo.meta.ui.data.TimeType> timeType() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            hu.blackbelt.judo.meta.ui.data.TimeType target = ctx.createTarget(hu.blackbelt.judo.meta.ui.data.TimeType.class);
            
            target.setName(fqName(source));
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TimeType");
            
            Application application = ctx.equivalent(actorType, Application.class);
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
    @Extends(ABSTRACT_DATA_TYPE)
    public TransformFunction<TimestampType, hu.blackbelt.judo.meta.ui.data.TimestampType> timestampType() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            hu.blackbelt.judo.meta.ui.data.TimestampType target = ctx.createTarget(hu.blackbelt.judo.meta.ui.data.TimestampType.class);
            
            target.setName(fqName(source));
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TimestampType");
            
            Application application = ctx.equivalent(actorType, Application.class);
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
    @Extends(ABSTRACT_DATA_TYPE)
    public TransformFunction<BinaryType, hu.blackbelt.judo.meta.ui.data.BinaryType> binaryType() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            hu.blackbelt.judo.meta.ui.data.BinaryType target = ctx.createTarget(hu.blackbelt.judo.meta.ui.data.BinaryType.class);
            
            target.setName(fqName(source));
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/BinaryType");
            target.setMaxFileSize(source.getMaxFileSize());
            
            // Set mime types
            source.getMimeTypes().forEach(mimeType -> {
                hu.blackbelt.judo.meta.ui.data.MimeType uiMimeType = ctx.equivalent(mimeType, hu.blackbelt.judo.meta.ui.data.MimeType.class);
                if (uiMimeType != null) {
                    target.getMimeTypes().add(uiMimeType);
                }
            });
            
            Application application = ctx.equivalent(actorType, Application.class);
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
    @Extends(ABSTRACT_DATA_TYPE)
    public TransformFunction<PasswordType, hu.blackbelt.judo.meta.ui.data.PasswordType> passwordType() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            hu.blackbelt.judo.meta.ui.data.PasswordType target = ctx.createTarget(hu.blackbelt.judo.meta.ui.data.PasswordType.class);
            
            target.setName(fqName(source));
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/PasswordType");
            
            Application application = ctx.equivalent(actorType, Application.class);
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
    @Extends(ABSTRACT_DATA_TYPE)
    public TransformFunction<EnumerationType, hu.blackbelt.judo.meta.ui.data.EnumerationType> enumerationType() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            hu.blackbelt.judo.meta.ui.data.EnumerationType target = ctx.createTarget(hu.blackbelt.judo.meta.ui.data.EnumerationType.class);

            target.setName(fqName(source));
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/EnumerationType");

            // Add members via equivalent - they are created by enumerationTypeMember rule
            for (EnumerationMember esmMember : source.getMembers()) {
                hu.blackbelt.judo.meta.ui.data.EnumerationMember uiMember =
                    ctx.equivalent(esmMember, hu.blackbelt.judo.meta.ui.data.EnumerationMember.class);
                if (uiMember != null) {
                    target.getMembers().add(uiMember);
                }
            }

            Application application = ctx.equivalent(actorType, Application.class);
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
    @Greedy
    public TransformFunction<EnumerationMember, hu.blackbelt.judo.meta.ui.data.EnumerationMember> enumerationTypeMember() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            hu.blackbelt.judo.meta.ui.data.EnumerationMember target = ctx.createTarget(hu.blackbelt.judo.meta.ui.data.EnumerationMember.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/EnumerationTypeMember");
            target.setName(source.getName());
            target.setOrdinal(source.getOrdinal());

            // Note: The member will be added to the EnumerationType by the enumerationType rule via ctx.equivalent()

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
            
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/EnumerationMemberOption");
            target.setSelected(false);
            target.setName(source.getName());
            
            hu.blackbelt.judo.meta.ui.data.EnumerationMember enumMember = 
                ctx.equivalent(source, hu.blackbelt.judo.meta.ui.data.EnumerationMember.class);
            target.setEnumerationMember(enumMember);
            
            LOG.debug("Created EnumerationMemberOption: {}", target.getName());
            return target;
        };
    }

    // ==================== Measured Type ====================

    @TransformRule(
        name = MEASURED_TYPE,
        description = "Transform ESM MeasuredType to UI NumericType"
    )
    @Extends(ABSTRACT_DATA_TYPE)
    public TransformFunction<MeasuredType, hu.blackbelt.judo.meta.ui.data.NumericType> measuredType() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            hu.blackbelt.judo.meta.ui.data.NumericType target = ctx.createTarget(hu.blackbelt.judo.meta.ui.data.NumericType.class);
            
            target.setName(fqName(source));
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/MeasuredType");
            target.setPrecision(source.getPrecision());
            target.setScale(source.getScale());
            
            // Note: UI NumericType doesn't have setUnitName - unit info is not transferred
            
            Application application = ctx.equivalent(actorType, Application.class);
            if (application != null) {
                application.getDataTypes().add(target);
            }
            
            LOG.debug("Created MeasuredType: {}", target.getName());
            return target;
        };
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
