package hu.blackbelt.judo.tatami.esm2ui.zeta.transformations.operation;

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
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.operation.Parameter;
import hu.blackbelt.judo.meta.esm.structure.Class;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.OperationParameterType;
import hu.blackbelt.judo.meta.ui.data.OperationTypeEnum;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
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

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.*;

/**
 * Transformation rules for ESM Operation to UI OperationType.
 *
 * <p>ETL Source: transformations/ui/modules/operation/operation.etl</p>
 */
@TransformationContext(
    source = Operation.class,
    target = hu.blackbelt.judo.meta.ui.data.OperationType.class
)
public class OperationTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(OperationTransformations.class);

    public OperationTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Abstract Operation Type ====================

    @TransformRule(
        name = ABSTRACT_OPERATION_TYPE,
        description = "Abstract base transformation for OperationType"
    )
    @Abstract
    public TransformFunction<Operation, hu.blackbelt.judo.meta.ui.data.OperationType> abstractOperationType() {
        return (source, ctx) -> {
            hu.blackbelt.judo.meta.ui.data.OperationType target = 
                ctx.createTarget(hu.blackbelt.judo.meta.ui.data.OperationType.class);

            target.setName(source.getName());
            target.setIsStateful(source.isStateful());

            // Set operation type
            if (source.getOperationType() == OperationType.MAPPED) {
                target.setOperationType(OperationTypeEnum.MAPPED);
            } else if (source.getOperationType() == OperationType.STATIC) {
                target.setOperationType(OperationTypeEnum.STATIC);
            }

            LOG.debug("Created OperationType [{}] into [{}]", source.getName(),
                source.eContainer() != null ? ((Class) source.eContainer()).getName() : "null");

            return target;
        };
    }

    // ==================== Operation Type ====================

    @TransformRule(
        name = OPERATION_TYPE,
        description = "Transform ESM Operation to UI OperationType"
    )
    @Extends(ABSTRACT_OPERATION_TYPE)
    public TransformFunction<Operation, hu.blackbelt.judo.meta.ui.data.OperationType> operationType() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            hu.blackbelt.judo.meta.ui.data.OperationType target = 
                ctx.executeParentRule(ABSTRACT_OPERATION_TYPE, source);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationType");

            // Add to class type
            if (source.eContainer() instanceof Class) {
                ClassType classType = ctx.equivalent((Class) source.eContainer(), ClassType.class);
                if (classType != null) {
                    classType.getOperations().add(target);
                }
            }

            // Map parameter types
            mapOperationParameterTypes(source, target, ctx);

            LOG.debug("Created OperationType [{}] into [{}]", source.getName(),
                source.eContainer() != null ? ((Class) source.eContainer()).getName() : "null");

            return target;
        };
    }

    // ==================== Clone Operation Type ====================

    @TransformRule(
        name = CLONE_OPERATION_TYPE,
        description = "Clone OperationType for lazy transformation"
    )
    @Lazy
    @Greedy
    @Extends(ABSTRACT_OPERATION_TYPE)
    public TransformFunction<Operation, hu.blackbelt.judo.meta.ui.data.OperationType> cloneOperationType() {
        return (source, ctx) -> {
            hu.blackbelt.judo.meta.ui.data.OperationType target = 
                ctx.executeParentRule(ABSTRACT_OPERATION_TYPE, source);
            LOG.debug("Created OperationType [{}]", source.getName());
            return target;
        };
    }

    // ==================== Parameter Type ====================

    @TransformRule(
        name = PARAMETER_TYPE,
        description = "Transform ESM Parameter to UI OperationParameterType"
    )
    @Guard(method = "isParameter")
    public TransformFunction<Parameter, OperationParameterType> parameterType() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            OperationParameterType target = ctx.createTarget(OperationParameterType.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationParameterType");
            target.setName(source.getName());
            target.setIsCollection(source.getUpper() == -1);
            target.setIsOptional(source.getLower() == 0);

            // Set target type
            if (source.getTarget() != null) {
                ClassType targetType = ctx.equivalent(source.getTarget(), ClassType.class);
                target.setTarget(targetType);
            }

            LOG.debug("Created OperationParameterType [{}]", target.getName());
            return target;
        };
    }

    // ==================== Input Parameter ====================

    @TransformRule(
        name = INPUT_PARAMETER,
        description = "Transform ESM input Parameter to UI OperationParameterType"
    )
    @Guard(method = "isInputParameter")
    public TransformFunction<Parameter, OperationParameterType> inputParameter() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            OperationParameterType target = ctx.createTarget(OperationParameterType.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/InputParameter");
            target.setName(source.getName());
            target.setIsCollection(source.getUpper() == -1);
            target.setIsOptional(source.getLower() == 0);

            // Set target type
            if (source.getTarget() != null) {
                ClassType targetType = ctx.equivalent(source.getTarget(), ClassType.class);
                target.setTarget(targetType);
            }

            // Add to operation's input
            if (source.eContainer() instanceof Operation) {
                hu.blackbelt.judo.meta.ui.data.OperationType opType = 
                    ctx.equivalent((Operation) source.eContainer(), hu.blackbelt.judo.meta.ui.data.OperationType.class);
                if (opType != null) {
                    opType.setInput(target);
                }
            }

            LOG.debug("Created InputParameter [{}]", target.getName());
            return target;
        };
    }

    // ==================== Output Parameter ====================

    @TransformRule(
        name = OUTPUT_PARAMETER,
        description = "Transform ESM output Parameter to UI OperationParameterType"
    )
    @Guard(method = "isOutputParameter")
    public TransformFunction<Parameter, OperationParameterType> outputParameter() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            OperationParameterType target = ctx.createTarget(OperationParameterType.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OutputParameter");
            target.setName(source.getName());
            target.setIsCollection(source.getUpper() == -1);
            target.setIsOptional(source.getLower() == 0);

            // Set target type
            if (source.getTarget() != null) {
                ClassType targetType = ctx.equivalent(source.getTarget(), ClassType.class);
                target.setTarget(targetType);
            }

            // Add to operation's output
            if (source.eContainer() instanceof Operation) {
                hu.blackbelt.judo.meta.ui.data.OperationType opType = 
                    ctx.equivalent((Operation) source.eContainer(), hu.blackbelt.judo.meta.ui.data.OperationType.class);
                if (opType != null) {
                    opType.setOutput(target);
                }
            }

            LOG.debug("Created OutputParameter [{}]", target.getName());
            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean isParameter(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        return eObject instanceof Parameter;
    }

    public boolean isInputParameter(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof Parameter)) {
            return false;
        }
        Parameter source = (Parameter) eObject;
        if (source.eContainer() instanceof Operation) {
            Operation op = (Operation) source.eContainer();
            return op.getInput() == source;
        }
        return false;
    }

    public boolean isOutputParameter(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof Parameter)) {
            return false;
        }
        Parameter source = (Parameter) eObject;
        if (source.eContainer() instanceof Operation) {
            Operation op = (Operation) source.eContainer();
            return op.getOutput() == source;
        }
        return false;
    }

    // ==================== Helper Methods ====================

    private void mapOperationParameterTypes(Operation source, hu.blackbelt.judo.meta.ui.data.OperationType target, 
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // Map input parameter
        if (source.getInput() != null) {
            OperationParameterType inputType = ctx.equivalent(source.getInput(), OperationParameterType.class);
            target.setInput(inputType);
        }

        // Map output parameter
        if (source.getOutput() != null) {
            OperationParameterType outputType = ctx.equivalent(source.getOutput(), OperationParameterType.class);
            target.setOutput(outputType);
        }

        // Map fault parameters
        source.getFaults().forEach(fault -> {
            OperationParameterType faultType = ctx.equivalent(fault, OperationParameterType.class);
            if (faultType != null) {
                target.getFaults().add(faultType);
            }
        });
    }
}
