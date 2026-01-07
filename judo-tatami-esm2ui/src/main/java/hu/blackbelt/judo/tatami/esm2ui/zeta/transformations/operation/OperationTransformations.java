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
import hu.blackbelt.judo.meta.esm.structure.DataFeature;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.type.*;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.OperationParameterType;
import hu.blackbelt.judo.meta.ui.data.OperationTargetBehaviourType;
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

    // ==================== Helper Methods for Abstract Properties ====================

    /**
     * Helper method to set abstract OperationType properties.
     * Called by child rules after they create the target with ctx.createTarget().
     */
    private void setAbstractOperationTypeProperties(hu.blackbelt.judo.meta.ui.data.OperationType target,
            Operation source, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        target.setName(source.getName());
        target.setIsStateful(source.isStateful());

        // Set operation type
        if (source.getOperationType() == OperationType.MAPPED) {
            target.setOperationType(OperationTypeEnum.MAPPED);
        } else if (source.getOperationType() == OperationType.STATIC) {
            target.setOperationType(OperationTypeEnum.STATIC);
        }

        LOG.debug("Set OperationType properties [{}] into [{}]", source.getName(),
            source.eContainer() != null ? ((Class) source.eContainer()).getName() : "null");
    }

    // ==================== Operation Type ====================

    @TransformRule(
        name = OPERATION_TYPE,
        description = "Transform ESM Operation to UI OperationType"
    )
    @Greedy
    public TransformFunction<Operation, hu.blackbelt.judo.meta.ui.data.OperationType> operationType() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            // Create target with proper ID (using this rule's name)
            hu.blackbelt.judo.meta.ui.data.OperationType target =
                ctx.createTarget(hu.blackbelt.judo.meta.ui.data.OperationType.class);

            // Set abstract properties
            setAbstractOperationTypeProperties(target, source, ctx);

            // Add to class type
            if (source.eContainer() instanceof Class) {
                ClassType classType = ctx.equivalent((Class) source.eContainer(), CLASS_TYPE);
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
    public TransformFunction<Operation, hu.blackbelt.judo.meta.ui.data.OperationType> cloneOperationType() {
        return (source, ctx) -> {
            LOG.info("cloneOperationType: creating target for {}", source.getName());

            // Create target with proper ID (using this rule's name)
            hu.blackbelt.judo.meta.ui.data.OperationType target =
                ctx.createTarget(hu.blackbelt.judo.meta.ui.data.OperationType.class);

            // Set abstract properties
            setAbstractOperationTypeProperties(target, source, ctx);

            LOG.info("cloneOperationType: target created for {} - target.output={}",
                source.getName(),
                target.getOutput() != null ? System.identityHashCode(target.getOutput()) : "null");

            // Note: input/output/faults will be set by mapOperationType in Esm2UiZetaTransformation
            // after this rule returns. That code copies from the original OperationType or
            // uses ctx.equivalent to get the cached OperationParameterType instances.

            LOG.info("Created CloneOperationType [{}] with output={}", source.getName(),
                target.getOutput() != null ? System.identityHashCode(target.getOutput()) : "null");
            return target;
        };
    }

    // Note: parameterType, inputParameter, outputParameter rules were removed.
    // OperationParameterType objects are created by the @Lazy @Greedy rules below
    // (operationOutputParameterType, operationInputParameterType, operationFaultParameterType)
    // and connected via mapOperationParameterTypes() using ctx.equivalent().

    // ==================== Helper Methods ====================

    /**
     * Map OperationParameterTypes to an OperationType using ctx.equivalent() to trigger the lazy rules.
     * This mirrors the ETL mapParameterTypes() operation.
     */
    private void mapOperationParameterTypes(Operation source, hu.blackbelt.judo.meta.ui.data.OperationType target,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        LOG.info("mapOperationParameterTypes: source={}, hasInput={}, inputParamId={}",
            source.getName(), source.getInput() != null,
            source.getInput() != null ? System.identityHashCode(source.getInput()) : "null");
        // Map input parameter using named rule lookup - OPERATION_INPUT_PARAMETER_TYPE
        if (source.getInput() != null && target.getInput() == null) {
            try {
                OperationParameterType inputType = ctx.equivalent(source.getInput(), OPERATION_INPUT_PARAMETER_TYPE);
                LOG.info("mapOperationParameterTypes: source={}, inputType={}, inputParamId={}",
                    source.getName(), inputType != null ? inputType.getName() : "null",
                    System.identityHashCode(source.getInput()));
                if (inputType != null) {
                    target.setInput(inputType);
                    LOG.info("Mapped OperationInputParameterType [{}] to OperationType [{}]", inputType.getName(), target.getName());
                } else {
                    LOG.info("mapOperationParameterTypes: inputType is NULL for source={}, paramId={}",
                        source.getName(), System.identityHashCode(source.getInput()));
                }
            } catch (Exception e) {
                LOG.info("Could not get OperationInputParameterType for {}: {}", source.getInput().getName(), e.getMessage());
            }
        }

        // Map output parameter using named rule lookup - OPERATION_OUTPUT_PARAMETER_TYPE
        if (source.getOutput() != null && target.getOutput() == null) {
            try {
                OperationParameterType outputType = ctx.equivalent(source.getOutput(), OPERATION_OUTPUT_PARAMETER_TYPE);
                if (outputType != null) {
                    target.setOutput(outputType);
                    LOG.debug("Mapped OperationOutputParameterType [{}]", outputType.getName());
                }
            } catch (Exception e) {
                LOG.debug("Could not get OperationOutputParameterType for {}: {}", source.getOutput().getName(), e.getMessage());
            }
        }

        // Map fault parameters using named rule lookup - OPERATION_FAULT_PARAMETER_TYPE
        for (Parameter fault : source.getFaults()) {
            if (!target.getFaults().stream().anyMatch(f -> f.getName().equals(fault.getName()))) {
                try {
                    OperationParameterType faultType = ctx.equivalent(fault, OPERATION_FAULT_PARAMETER_TYPE);
                    if (faultType != null) {
                        target.getFaults().add(faultType);
                        LOG.debug("Mapped OperationFaultParameterType [{}]", faultType.getName());
                    }
                } catch (Exception e) {
                    LOG.debug("Could not get OperationFaultParameterType for {}: {}", fault.getName(), e.getMessage());
                }
            }
        }
    }

    // ==================== Lazy/Greedy Parameter Types (from parameter.etl) ====================

    /**
     * Transform ESM output Parameter to UI OperationParameterType with behaviors.
     * ETL Source: transformations/ui/modules/operation/parameter.etl - OperationOutputParameterType
     */
    // ETL has @lazy @greedy without explicit guard - the rule runs for all Parameters.
    // We use @Guard with isOutputParameter to only run for Parameters that are outputs of Operations.
    @TransformRule(
        name = OPERATION_OUTPUT_PARAMETER_TYPE,
        description = "Transform ESM output Parameter to UI OperationParameterType with behaviors",
        sourceTypes = Parameter.class,
        targetTypes = OperationParameterType.class
    )
    @Lazy
    @Greedy
    @Guard(method = "isOutputParameter")
    public TransformFunction<Parameter, OperationParameterType> operationOutputParameterType() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            // Get target type - skip creating if ClassType doesn't exist (target is required)
            ClassType targetType = source.getTarget() != null ?
                ctx.equivalent(source.getTarget(), CLASS_TYPE) : null;
            if (targetType == null) {
                LOG.debug("Skipping OperationOutputParameterType [{}] - no valid target ClassType", source.getName());
                return null;
            }

            OperationParameterType target = ctx.createTarget(OperationParameterType.class);

            target.setName(source.getName());
            target.setIsCollection(source.getUpper() > 1 || source.getUpper() == -1);
            target.setIsOptional(source.getLower() == 0);
            target.setTarget(targetType);

            // Add behaviors based on target type capabilities
            if (targetType.getIsRefreshable()) {
                target.getBehaviours().add(OperationTargetBehaviourType.REFRESH);
            }

            // Check if update/delete is allowed on the parameter
            if (source.isUpdateAllowed()) {
                target.getBehaviours().add(OperationTargetBehaviourType.UPDATE);
            }
            if (source.isDeleteAllowed()) {
                target.getBehaviours().add(OperationTargetBehaviourType.DELETE);
            }

            LOG.debug("Created OperationOutputParameterType [{}]", target.getName());
            return target;
        };
    }

    /**
     * Guard method for operationOutputParameterType - checks if parameter is an output of an Operation.
     */
    public boolean isOutputParameter(org.eclipse.emf.ecore.EObject eObject,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof Parameter)) {
            return false;
        }
        Parameter param = (Parameter) eObject;
        if (param.eContainer() instanceof Operation) {
            Operation op = (Operation) param.eContainer();
            return op.getOutput() == param;
        }
        return false;
    }

    /**
     * Transform ESM input Parameter to UI OperationParameterType with behaviors.
     * ETL Source: transformations/ui/modules/operation/parameter.etl - OperationInputParameterType
     */
    // ETL has @lazy @greedy without explicit guard - the rule runs for all Parameters.
    // We use @Guard with isInputParameter to only run for Parameters that are inputs of Operations.
    @TransformRule(
        name = OPERATION_INPUT_PARAMETER_TYPE,
        description = "Transform ESM input Parameter to UI OperationParameterType with behaviors",
        sourceTypes = Parameter.class,
        targetTypes = OperationParameterType.class
    )
    @Lazy
    @Greedy
    public TransformFunction<Parameter, OperationParameterType> operationInputParameterType() {
        return (source, ctx) -> {
            try {
                LOG.info("ENTERING operationInputParameterType rule body for {}, paramId={}",
                    source.getName(), System.identityHashCode(source));
                ActorType actorType = ctx.getAttribute("actorType");

                // Get target type - create inline if ClassType doesn't exist
                // This is needed because the ClassType rule may not have run yet when we're called
                ClassType targetType = null;
                if (source.getTarget() != null) {
                    targetType = ctx.equivalent(source.getTarget(), CLASS_TYPE);
                }

                LOG.info("operationInputParameterType: Creating target for {}", source.getName());
                OperationParameterType target = ctx.createTarget(OperationParameterType.class);

                target.setName(source.getName());
                target.setIsCollection(source.getUpper() > 1 || source.getUpper() == -1);
                target.setIsOptional(source.getLower() == 0);
                // Set target even if null - it will be fixed up later or is legitimately null
                target.setTarget(targetType);

                // Add VALIDATE_INPUT behavior if target is not mapped (no mapping defined)
                if (source.getTarget() instanceof TransferObjectType) {
                    TransferObjectType tot = (TransferObjectType) source.getTarget();
                    if (tot.getMapping() == null) {
                        LOG.debug("Adding VALIDATE_INPUT behavior for unmapped input target: {}", tot.getName());
                        target.getBehaviours().add(OperationTargetBehaviourType.VALIDATE_INPUT);
                    }
                }

                // Set isOrderable and isFilterable based on target attributes
                target.setIsOrderable(isOrderable(source));
                target.setIsFilterable(isFilterable(source));

                LOG.info("CREATED OperationInputParameterType [{}] for paramId={}", target.getName(), System.identityHashCode(source));
                return target;
            } catch (Exception e) {
                LOG.info("operationInputParameterType EXCEPTION for {}: {}", source.getName(), e.getMessage(), e);
                return null;
            }
        };
    }

    /**
     * Guard method for operationInputParameterType - checks if parameter is an input of an Operation.
     */
    public boolean isInputParameter(org.eclipse.emf.ecore.EObject eObject,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof Parameter)) {
            return false;
        }
        Parameter param = (Parameter) eObject;
        if (param.eContainer() instanceof Operation) {
            Operation op = (Operation) param.eContainer();
            boolean result = op.getInput() == param;
            LOG.info("isInputParameter guard: param={}, op={}, isInput={}, paramId={}",
                param.getName(), op.getName(), result, System.identityHashCode(param));
            return result;
        }
        LOG.info("isInputParameter guard: param={}, container is NOT Operation ({}), paramId={}",
            param.getName(),
            param.eContainer() != null ? param.eContainer().getClass().getSimpleName() : "null",
            System.identityHashCode(param));
        return false;
    }

    /**
     * Transform ESM fault Parameter to UI OperationParameterType.
     * ETL Source: transformations/ui/modules/operation/parameter.etl - OperationFaultParameterType
     */
    // ETL has @lazy @greedy without explicit guard - the rule runs for all Parameters.
    // We use @Guard with isFaultParameter to only run for Parameters that are faults of Operations.
    @TransformRule(
        name = OPERATION_FAULT_PARAMETER_TYPE,
        description = "Transform ESM fault Parameter to UI OperationParameterType",
        sourceTypes = Parameter.class,
        targetTypes = OperationParameterType.class
    )
    @Lazy
    @Greedy
    @Guard(method = "isFaultParameter")
    public TransformFunction<Parameter, OperationParameterType> operationFaultParameterType() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            // Get target type - skip creating if ClassType doesn't exist (target is required)
            ClassType targetType = source.getTarget() != null ?
                ctx.equivalent(source.getTarget(), CLASS_TYPE) : null;
            if (targetType == null) {
                LOG.debug("Skipping OperationFaultParameterType [{}] - no valid target ClassType", source.getName());
                return null;
            }

            OperationParameterType target = ctx.createTarget(OperationParameterType.class);

            target.setName(source.getName());
            target.setIsCollection(source.getUpper() > 1 || source.getUpper() == -1);
            target.setIsOptional(source.getLower() == 0);
            target.setTarget(targetType);

            LOG.debug("Created OperationFaultParameterType [{}]", target.getName());
            return target;
        };
    }

    /**
     * Guard method for operationFaultParameterType - checks if parameter is a fault of an Operation.
     */
    public boolean isFaultParameter(org.eclipse.emf.ecore.EObject eObject,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof Parameter)) {
            return false;
        }
        Parameter param = (Parameter) eObject;
        if (param.eContainer() instanceof Operation) {
            Operation op = (Operation) param.eContainer();
            return op.getFaults().contains(param);
        }
        return false;
    }

    // ==================== Orderable/Filterable Helper Methods ====================

    /**
     * Check if parameter target has orderable attributes.
     * Mirrors ETL logic from parameter.etl
     */
    private boolean isOrderable(Parameter param) {
        if (param.getTarget() == null) {
            return false;
        }
        if (!(param.getTarget() instanceof TransferObjectType)) {
            return false;
        }
        TransferObjectType target = (TransferObjectType) param.getTarget();
        if (target.getMapping() == null) {
            return false;
        }

        // Check if any attribute has an orderable data type
        return target.getAllAttributes().stream().anyMatch(this::hasOrderableDataType);
    }

    /**
     * Check if parameter target has filterable attributes.
     * Mirrors ETL logic from parameter.etl
     */
    private boolean isFilterable(Parameter param) {
        if (param.getTarget() == null) {
            return false;
        }
        if (!(param.getTarget() instanceof TransferObjectType)) {
            return false;
        }
        TransferObjectType target = (TransferObjectType) param.getTarget();
        if (target.getMapping() == null) {
            return false;
        }

        // Check if any attribute has a filterable data type
        return target.getAllAttributes().stream().anyMatch(this::hasFilterableDataType);
    }

    private boolean hasOrderableDataType(DataFeature attr) {
        // Check data type is orderable (String, Numeric, Date, Timestamp, Time)
        DataType dataType = attr.getDataType();
        if (dataType == null) {
            return false;
        }
        return dataType instanceof StringType
            || dataType instanceof NumericType
            || dataType instanceof DateType
            || dataType instanceof TimestampType
            || dataType instanceof TimeType;
    }

    private boolean hasFilterableDataType(DataFeature attr) {
        // Check data type is filterable (String, Numeric, Boolean, Date, Enumeration, Timestamp, Time)
        DataType dataType = attr.getDataType();
        if (dataType == null) {
            return false;
        }
        return dataType instanceof StringType
            || dataType instanceof NumericType
            || dataType instanceof BooleanType
            || dataType instanceof DateType
            || dataType instanceof EnumerationType
            || dataType instanceof TimestampType
            || dataType instanceof TimeType;
    }
}
