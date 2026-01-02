package hu.blackbelt.judo.tatami.esm2ui.zeta.transformations.ui;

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
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.ReferenceField;
import hu.blackbelt.judo.meta.esm.ui.TableOperation;
import hu.blackbelt.judo.meta.ui.Action;
import hu.blackbelt.judo.meta.ui.Button;
import hu.blackbelt.judo.meta.ui.Icon;
import hu.blackbelt.judo.meta.ui.OpenOperationInputFormActionDefinition;
import hu.blackbelt.judo.meta.ui.OpenOperationInputSelectorActionDefinition;
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.meta.ui.ParameterlessCallOperationActionDefinition;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.OperationType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmOperationFormExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmVisualElementExtensions;
import hu.blackbelt.judo.zeta.annotation.Detached;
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
 * Transformation rules for ESM OperationForm table row operations.
 * Creates buttons and action definitions for operations invoked on table rows.
 *
 * <p>ETL Source: transformations/ui/modules/ui/operationFormTableRow.etl</p>
 */
@TransformationContext(
    source = OperationForm.class,
    target = Button.class
)
public class OperationFormTableRowTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(OperationFormTableRowTransformations.class);

    public OperationFormTableRowTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Table Row Call Operation Button Icon ====================

    @TransformRule(
        name = OPERATION_FORM_TABLE_ROW_CALL_OPERATION_BUTTON_ICON,
        description = "Transform ESM OperationForm to UI Icon for table row call operation button"
    )
    @Lazy
    @Greedy
    @Guard(method = "hasIcon")
    public TransformFunction<OperationForm, Icon> tableRowCallOperationButtonIcon() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Icon target = ctx.createTarget(Icon.class);

            target.setIconName(source.getIconName());
            target.setName(source.getName() + "::Icon");

            LOG.debug("OperationFormTableRowCallOperationButtonIcon: {}", target.getName());
            return target;
        };
    }

    // ==================== Table Row Call Operation Button ====================

    @TransformRule(
        name = OPERATION_FORM_TABLE_ROW_CALL_OPERATION_BUTTON,
        description = "Transform ESM OperationForm to UI Button for table row call operation"
    )
    @Lazy
    @Greedy
    @Guard(method = "isRowOperation")
    public TransformFunction<OperationForm, Button> tableRowCallOperationButton() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Button target = ctx.createTarget(Button.class);

            // Set visual properties
            target.setName(source.getName());
            if (source.getLabel() != null) {
                target.setLabel(source.getLabel());
            }
            target.setButtonStyle("contained");

            // ETL: t.icon = s.equivalent("OperationFormTableRowCallOperationButtonIcon")
            if (source.getIconName() != null && !source.getIconName().isEmpty()) {
                Icon icon = ctx.equivalent(source, OPERATION_FORM_TABLE_ROW_CALL_OPERATION_BUTTON_ICON);
                target.setIcon(icon);
            }

            if (source.getTooltipText() != null && !source.getTooltipText().isEmpty()) {
                target.setTooltipText(source.getTooltipText());
            }

            // Set action definition - check if this is a mapped input operation
            Operation op = getOperationMember(source);
            if (op != null && op.getInput() != null) {
                // For operations with input, use OpenOperationInputSelectorActionDefinition
                // ETL: t.actionDefinition = s.equivalent("OperationFormTableRowMappedInputCallSelectorOpenPageActionDefinition")
                OpenOperationInputSelectorActionDefinition actionDef = ctx.equivalent(source,
                        OPERATION_FORM_TABLE_ROW_MAPPED_INPUT_CALL_SELECTOR_OPEN_PAGE_ACTION_DEFINITION);
                target.setActionDefinition(actionDef);
            } else {
                // For parameterless operations, use ParameterlessCallOperationActionDefinition
                // ETL: t.actionDefinition = s.equivalent("OperationFormTableRowCallActionDefinition")
                ParameterlessCallOperationActionDefinition actionDef = ctx.equivalent(source,
                        OPERATION_FORM_TABLE_ROW_CALL_ACTION_DEFINITION);
                target.setActionDefinition(actionDef);
            }

            LOG.debug("OperationFormTableRowCallOperationButton: {}", target.getName());
            return target;
        };
    }

    // ==================== Table Row Mapped Input Call Selector Open Page Action Definition ====================

    @TransformRule(
        name = OPERATION_FORM_TABLE_ROW_MAPPED_INPUT_CALL_SELECTOR_OPEN_PAGE_ACTION_DEFINITION,
        description = "Transform ESM OperationForm to UI OpenOperationInputSelectorActionDefinition for table row"
    )
    @Lazy
    @Greedy
    public TransformFunction<OperationForm, OpenOperationInputSelectorActionDefinition> tableRowMappedInputCallSelectorOpenPageActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            OpenOperationInputSelectorActionDefinition target = ctx.createTarget(OpenOperationInputSelectorActionDefinition.class);

            target.setName(EsmVisualElementExtensions.fqName(source) + "::OperationFormTableRowCallButton::Open::Selector");

            // Set target type from transfer object type
            // ETL: t.targetType = s.getTransferObjectType().equivalent("ClassType")
            TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
            if (tot != null) {
                ClassType classType = ctx.equivalent(tot, CLASS_TYPE);
                target.setTargetType(classType);
            }

            // Set selectorFor - reference to the mapped input call operation selector action definition
            // ETL: t.selectorFor = s.equivalent("OperationFormMappedInputCallOperationSelectorCallOperationActionDefinition")
            hu.blackbelt.judo.meta.ui.CallOperationActionDefinition selectorFor =
                ctx.equivalent(source, OPERATION_FORM_MAPPED_INPUT_CALL_OPERATION_SELECTOR_CALL_OPERATION_ACTION_DEFINITION);
            target.setSelectorFor(selectorFor);

            LOG.debug("OperationFormTableRowMappedInputCallSelectorOpenPageActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Table Row Open Page Unmapped Input Action Definition ====================

    @TransformRule(
        name = OPERATION_FORM_TABLE_ROW_OPEN_PAGE_UNMAPPED_INPUT_ACTION_DEFINITION,
        description = "Transform ESM OperationForm to UI OpenOperationInputFormActionDefinition for table row"
    )
    @Lazy
    @Greedy
    public TransformFunction<OperationForm, OpenOperationInputFormActionDefinition> tableRowOpenPageUnmappedInputActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            OpenOperationInputFormActionDefinition target = ctx.createTarget(OpenOperationInputFormActionDefinition.class);

            target.setName(EsmVisualElementExtensions.fqName(source) + "::Open::Operation::Form");

            // Set target type from transfer object type
            // ETL: t.targetType = s.getTransferObjectType().equivalent("ClassType")
            TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
            if (tot != null) {
                ClassType classType = ctx.equivalent(tot, CLASS_TYPE);
                target.setTargetType(classType);
            }

            LOG.debug("OperationFormTableRowOpenPageUnmappedInputActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Table Row Call Action Definition ====================

    @TransformRule(
        name = OPERATION_FORM_TABLE_ROW_CALL_ACTION_DEFINITION,
        description = "Transform ESM OperationForm to UI ParameterlessCallOperationActionDefinition for table row"
    )
    @Lazy
    @Greedy
    public TransformFunction<OperationForm, ParameterlessCallOperationActionDefinition> tableRowCallActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            ParameterlessCallOperationActionDefinition target = ctx.createTarget(ParameterlessCallOperationActionDefinition.class);

            target.setName(EsmVisualElementExtensions.fqName(source) + "::RowOperation");

            // Get operation info
            Operation op = getOperationMember(source);
            TransferObjectType targetTot = EsmVisualElementExtensions.getTransferObjectType(source);
            // ETL: s.getTransferObjectType().equivalent("ClassType")
            ClassType targetClass = targetTot != null ? ctx.equivalent(targetTot, CLASS_TYPE) : null;

            // Determine relation target if inside TableOperation > ReferenceField
            RelationFeature relation = null;
            ClassType relationTargetClass = null;

            if (source.eContainer() instanceof TableOperation) {
                TableOperation tableOp = (TableOperation) source.eContainer();
                if (tableOp.eContainer() instanceof ReferenceField) {
                    ReferenceField refField = (ReferenceField) tableOp.eContainer();
                    if (refField.getRelationFeature() != null && refField.getRelationFeature().getMember() instanceof RelationFeature) {
                        relation = (RelationFeature) refField.getRelationFeature().getMember();
                        if (relation.getTarget() instanceof TransferObjectType) {
                            TransferObjectType relTargetTot = (TransferObjectType) relation.getTarget();
                            // ETL: relation.target.equivalent("ClassType")
                            relationTargetClass = ctx.equivalent(relTargetTot, CLASS_TYPE);
                        }
                    }
                }
            }

            // Map operation type
            if (op != null) {
                OperationType uiOp = mapOperationType(op, relation != null ? relationTargetClass : targetClass, source, ctx);
                target.setOperation(uiOp);
            }

            // Set target type
            target.setTargetType(relation != null ? relationTargetClass : targetClass);

            LOG.debug("OperationFormTableRowCallActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Table Row Call Button Icon ====================

    @TransformRule(
        name = OPERATION_FORM_TABLE_ROW_CALL_BUTTON_ICON,
        description = "Transform ESM OperationForm to UI Icon for table row call button"
    )
    @Lazy
    @Greedy
    @Guard(method = "hasIcon")
    public TransformFunction<OperationForm, Icon> tableRowCallButtonIcon() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Icon target = ctx.createTarget(Icon.class);

            target.setIconName(source.getIconName());
            target.setName(source.getName() + "::Icon");

            LOG.debug("OperationFormTableRowCallButtonIcon: {}", target.getName());
            return target;
        };
    }

    // ==================== Table Row Call Button ====================

    @TransformRule(
        name = OPERATION_FORM_TABLE_ROW_CALL_BUTTON,
        description = "Transform ESM OperationForm to UI Button for table row call"
    )
    @Lazy
    @Greedy
    @Guard(method = "isRowOperation")
    public TransformFunction<OperationForm, Button> tableRowCallButton() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Button target = ctx.createTarget(Button.class);

            target.setName(EsmVisualElementExtensions.fqName(source) + "::OperationFormTableRowCallButton");
            if (source.getLabel() != null) {
                target.setLabel(source.getLabel());
            }
            target.setButtonStyle("contained");

            // ETL: t.icon = s.equivalent("OperationFormTableRowCallButtonIcon")
            if (source.getIconName() != null && !source.getIconName().isEmpty()) {
                Icon icon = ctx.equivalent(source, OPERATION_FORM_TABLE_ROW_CALL_BUTTON_ICON);
                target.setIcon(icon);
            }

            // Set data element (operation type)
            Operation op = getOperationMember(source);
            TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
            ClassType classType = null;
            OperationType opType = null;
            if (op != null && tot != null) {
                // ETL: s.getTransferObjectType().equivalent("ClassType")
                classType = ctx.equivalent(tot, CLASS_TYPE);
                opType = mapOperationType(op, classType, source, ctx);
                target.setDataElement(opType);
            }

            if (source.getTooltipText() != null && !source.getTooltipText().isEmpty()) {
                target.setTooltipText(source.getTooltipText());
            }

            // Set action definition
            // ETL: t.actionDefinition = s.equivalent("OperationFormTableRowCallActionDefinition")
            ParameterlessCallOperationActionDefinition actionDef = ctx.equivalent(source, OPERATION_FORM_TABLE_ROW_CALL_ACTION_DEFINITION);
            target.setActionDefinition(actionDef);

            LOG.debug("OperationFormTableRowCallButton: {}", target.getName());
            return target;
        };
    }

    // ==================== Table Row Call Action ====================

    @TransformRule(
        name = OPERATION_FORM_TABLE_ROW_CALL_ACTION,
        description = "Transform ESM OperationForm to UI Action for table row call"
    )
    @Lazy
    @Greedy
    @Detached  // Action should be added to PageDefinition.actions by caller, not Resource.contents
    public TransformFunction<OperationForm, Action> tableRowCallAction() {
        return (source, ctx) -> {
            LOG.debug("OperationFormTableRowCallAction ENTERED for: {}", source.getName());
            ActorType actorType = ctx.getAttribute("actorType");

            Action target = ctx.createTarget(Action.class);

            target.setName(EsmVisualElementExtensions.fqName(source) + "::OperationFormTableRowCallAction");

            // Set target page definition based on input/output parameters
            if (EsmOperationFormExtensions.hasInputParameter(source)) {
                if (EsmOperationFormExtensions.hasSelectorInput(source)) {
                    // Mapped input - use selector page
                    // ETL: t.targetPageDefinition = s.equivalent("OperationFormMappedInputSelectorCallOperationPageDefinition")
                    PageDefinition selectorPage = ctx.equivalent(source,
                        OPERATION_FORM_MAPPED_INPUT_SELECTOR_CALL_OPERATION_PAGE_DEFINITION);
                    target.setTargetPageDefinition(selectorPage);
                } else {
                    // Unmapped input - use form page
                    // ETL: t.targetPageDefinition = s.equivalent("OperationUnmappedInputPageDefinition")
                    PageDefinition formPage = ctx.equivalent(source, OPERATION_UNMAPPED_INPUT_PAGE_DEFINITION);
                    target.setTargetPageDefinition(formPage);
                }
            } else if (EsmOperationFormExtensions.hasOutputParameter(source)) {
                // Output only - use output page
                // ETL: t.targetPageDefinition = s.equivalent("OperationOutputPageDefinition")
                PageDefinition outputPage = ctx.equivalent(source, OPERATION_OUTPUT_PAGE_DEFINITION);
                target.setTargetPageDefinition(outputPage);
            }

            LOG.debug("OperationFormTableRowCallAction: {}", target.getName());
            return target;
        };
    }

    // ==================== Guard Methods ====================

    /**
     * Guard for row operation transformations.
     * Returns true only if the OperationForm is inside a TableOperation that is in the rowOperations containment.
     */
    public boolean isRowOperation(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof OperationForm)) {
            return false;
        }
        OperationForm source = (OperationForm) eObject;
        // Check if parent is a TableOperation
        if (source.eContainer() instanceof TableOperation) {
            TableOperation tableOp = (TableOperation) source.eContainer();
            // Row operations are in the "rowOperations" containment feature
            org.eclipse.emf.ecore.EStructuralFeature containingFeature = tableOp.eContainingFeature();
            return containingFeature != null && "rowOperations".equals(containingFeature.getName());
        }
        return false;
    }

    public boolean hasIcon(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof OperationForm)) {
            return false;
        }
        OperationForm source = (OperationForm) eObject;
        return source.getIconName() != null && !source.getIconName().isEmpty();
    }

    // ==================== Helper Methods ====================

    /**
     * Get the operation member from operation reference.
     */
    private Operation getOperationMember(OperationForm source) {
        if (source.getOperationReference() != null) {
            return source.getOperationReference().getMember();
        }
        return null;
    }

    /**
     * Map ESM Operation to UI OperationType.
     * Mirrors the mapOperationType operation from operation.eol.
     * ETL: op.mapOperationType(ownerClass)
     */
    private OperationType mapOperationType(Operation op, ClassType ownerClass, OperationForm source,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (op == null) {
            return null;
        }

        // ETL: op.equivalent("OperationType")
        OperationType opType = ctx.equivalent(op, OPERATION_TYPE);
        if (opType != null) {
            return opType;
        }

        // Fallback: Create new OperationType inline if not found
        opType = ctx.createTarget(OperationType.class);
        opType.setName(op.getName());

        // Add to owner class operations if owner class is provided
        if (ownerClass != null && !ownerClass.getOperations().contains(opType)) {
            ownerClass.getOperations().add(opType);
        }

        return opType;
    }
}
