package hu.blackbelt.judo.tatami.esm2ui.zeta.transformations.accesspoint;

/*-
 * #%L
 * Judo :: Tatami :: Esm2Ui
 * %%
 * Copyright (C) 2018 - 2025 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.data.EnumerationMember;
import hu.blackbelt.judo.meta.ui.data.EnumerationType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.zeta.annotation.Greedy;
import hu.blackbelt.judo.zeta.annotation.Guard;
import hu.blackbelt.judo.zeta.annotation.TransformRule;
import hu.blackbelt.judo.zeta.annotation.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
import org.eclipse.emf.ecore.EObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.*;

/**
 * Transformation rules for creating filter operation enumerations.
 * Creates EnumerationType and EnumerationMember elements for Boolean, Numeric, Enumeration, and String operations.
 *
 * <p>ETL Source: transformations/ui/modules/accesspoint/dataTypeOperation.etl</p>
 */
@TransformationContext(
    source = ActorType.class,
    target = EnumerationType.class
)
public class DataTypeOperationTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(DataTypeOperationTransformations.class);

    // Cache references to created EnumerationTypes for adding members
    private EnumerationType booleanOperation;
    private EnumerationType numericOperation;
    private EnumerationType enumerationOperation;
    private EnumerationType stringOperation;

    public DataTypeOperationTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Guard ====================

    public boolean isCurrentActor(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof ActorType)) {
            return false;
        }
        ActorType source = (ActorType) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        return source == actorType;
    }

    // ==================== Boolean Operation ====================

    @TransformRule(
        name = BOOLEAN_OPERATION,
        description = "Create BooleanOperation EnumerationType"
    )
    @Greedy
    @Guard(method = "isCurrentActor")
    public TransformFunction<ActorType, EnumerationType> booleanOperation() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            EnumerationType target = ctx.createTarget(EnumerationType.class);
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/BooleanOperation");
            target.setName("BooleanOperation");

            // Add to application's dataTypes
            Application application = ctx.equivalent(actorType, Application.class);
            if (application != null) {
                application.getDataTypes().add(target);
            }

            // Cache for member rules
            this.booleanOperation = target;

            // Create members inline
            createBooleanOperationEquals(source, target, actorType, ctx);

            LOG.debug("Created BooleanOperation EnumerationType for actor: {}", actorType.getName());
            return target;
        };
    }

    private void createBooleanOperationEquals(ActorType source, EnumerationType parent, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        EnumerationMember member = ctx.createTarget(EnumerationMember.class);
        IdExtensions.setId(member, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/BooleanOperationEquals");
        member.setOrdinal(0);
        member.setName("equals");
        parent.getMembers().add(member);
    }

    // ==================== Numeric Operation ====================

    @TransformRule(
        name = NUMERIC_OPERATION,
        description = "Create NumericOperation EnumerationType"
    )
    @Greedy
    @Guard(method = "isCurrentActor")
    public TransformFunction<ActorType, EnumerationType> numericOperation() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            EnumerationType target = ctx.createTarget(EnumerationType.class);
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/NumericOperation");
            target.setName("NumericOperation");

            // Add to application's dataTypes
            Application application = ctx.equivalent(actorType, Application.class);
            if (application != null) {
                application.getDataTypes().add(target);
            }

            // Cache for member rules
            this.numericOperation = target;

            // Create members inline
            createNumericOperationMember(source, target, actorType, ctx, 0, "lessThan", "NumericOperationLessThan");
            createNumericOperationMember(source, target, actorType, ctx, 1, "greaterThan", "NumericOperationGreaterThan");
            createNumericOperationMember(source, target, actorType, ctx, 2, "lessOrEqual", "NumericOperationLessOrEqual");
            createNumericOperationMember(source, target, actorType, ctx, 3, "greaterOrEqual", "NumericOperationGreaterOrEqual");
            createNumericOperationMember(source, target, actorType, ctx, 4, "equal", "NumericOperationEqual");
            createNumericOperationMember(source, target, actorType, ctx, 5, "notEqual", "NumericOperationNotEqual");

            LOG.debug("Created NumericOperation EnumerationType for actor: {}", actorType.getName());
            return target;
        };
    }

    private void createNumericOperationMember(ActorType source, EnumerationType parent, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx,
            int ordinal, String name, String idSuffix) {
        EnumerationMember member = ctx.createTarget(EnumerationMember.class);
        IdExtensions.setId(member, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/" + idSuffix);
        member.setOrdinal(ordinal);
        member.setName(name);
        parent.getMembers().add(member);
    }

    // ==================== Enumeration Operation ====================

    @TransformRule(
        name = ENUMERATION_OPERATION,
        description = "Create EnumerationOperation EnumerationType"
    )
    @Greedy
    @Guard(method = "isCurrentActor")
    public TransformFunction<ActorType, EnumerationType> enumerationOperation() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            EnumerationType target = ctx.createTarget(EnumerationType.class);
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/EnumerationOperation");
            target.setName("EnumerationOperation");

            // Add to application's dataTypes
            Application application = ctx.equivalent(actorType, Application.class);
            if (application != null) {
                application.getDataTypes().add(target);
            }

            // Cache for member rules
            this.enumerationOperation = target;

            // Create members inline
            createEnumerationOperationMember(source, target, actorType, ctx, 0, "equals", "EnumerationOperationEquals");
            createEnumerationOperationMember(source, target, actorType, ctx, 1, "notEquals", "EnumerationOperationNotEquals");

            LOG.debug("Created EnumerationOperation EnumerationType for actor: {}", actorType.getName());
            return target;
        };
    }

    private void createEnumerationOperationMember(ActorType source, EnumerationType parent, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx,
            int ordinal, String name, String idSuffix) {
        EnumerationMember member = ctx.createTarget(EnumerationMember.class);
        IdExtensions.setId(member, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/" + idSuffix);
        member.setOrdinal(ordinal);
        member.setName(name);
        parent.getMembers().add(member);
    }

    // ==================== String Operation ====================

    @TransformRule(
        name = STRING_OPERATION,
        description = "Create StringOperation EnumerationType"
    )
    @Greedy
    @Guard(method = "isCurrentActor")
    public TransformFunction<ActorType, EnumerationType> stringOperation() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            EnumerationType target = ctx.createTarget(EnumerationType.class);
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/StringOperation");
            target.setName("StringOperation");

            // Add to application's dataTypes
            Application application = ctx.equivalent(actorType, Application.class);
            if (application != null) {
                application.getDataTypes().add(target);
            }

            // Cache for member rules
            this.stringOperation = target;

            // Create members inline
            createStringOperationMember(source, target, actorType, ctx, 0, "lessThan", "StringOperationLessThan");
            createStringOperationMember(source, target, actorType, ctx, 1, "greaterThan", "StringOperationGreaterThan");
            createStringOperationMember(source, target, actorType, ctx, 2, "lessOrEqual", "StringOperationLessOrEqual");
            createStringOperationMember(source, target, actorType, ctx, 3, "greaterOrEqual", "StringOperationGreaterOrEqual");
            createStringOperationMember(source, target, actorType, ctx, 4, "equal", "StringOperationEqual");
            createStringOperationMember(source, target, actorType, ctx, 5, "notEqual", "StringOperationNotEqual");
            createStringOperationMember(source, target, actorType, ctx, 6, "matches", "StringOperationMatches");
            createStringOperationMember(source, target, actorType, ctx, 7, "like", "StringOperationLike");

            LOG.debug("Created StringOperation EnumerationType for actor: {}", actorType.getName());
            return target;
        };
    }

    private void createStringOperationMember(ActorType source, EnumerationType parent, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx,
            int ordinal, String name, String idSuffix) {
        EnumerationMember member = ctx.createTarget(EnumerationMember.class);
        IdExtensions.setId(member, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/" + idSuffix);
        member.setOrdinal(ordinal);
        member.setName(name);
        parent.getMembers().add(member);
    }
}
