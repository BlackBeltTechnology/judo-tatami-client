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
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.ui.Action;
import hu.blackbelt.judo.meta.ui.Button;
import hu.blackbelt.judo.meta.ui.Icon;
import hu.blackbelt.judo.meta.ui.OpenOperationInputFormActionDefinition;
import hu.blackbelt.judo.meta.ui.OpenOperationInputSelectorActionDefinition;
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.meta.ui.ParameterlessCallOperationActionDefinition;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.OperationType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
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
 * Transformation rules for ESM OperationForm table non-bulk operation calls.
 * Creates buttons, action definitions, and actions for table-level operations (non-bulk).
 *
 * <p>ETL Source: transformations/ui/modules/ui/operationFormTableTableOperationCall.etl</p>
 */
@TransformationContext(
    source = OperationForm.class,
    target = Button.class
)
public class OperationFormTableTableOperationCallTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(OperationFormTableTableOperationCallTransformations.class);

    public OperationFormTableTableOperationCallTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Table Table Call Action ====================

    @TransformRule(
        name = OPERATION_FORM_TABLE_TABLE_CALL_ACTION,
        description = "Transform ESM OperationForm to UI Action for table-level call"
    )
    @Lazy
    @Greedy
    @Detached  // Action should be added to PageDefinition.actions by caller, not Resource.contents
    public TransformFunction<OperationForm, Action> tableTableCallAction() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Action target = ctx.createTarget(Action.class, source, OPERATION_FORM_TABLE_TABLE_CALL_ACTION);

            target.setName(EsmVisualElementExtensions.fqName(source) + "::OperationFormTableTableCallAction");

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

            LOG.debug("OperationFormTableTableCallAction: {}", target.getName());
            return target;
        };
    }

    // ==================== Table Non-Bulk Mapped Input Call Selector Open Page Action Definition ====================

    @TransformRule(
        name = OPERATION_FORM_TABLE_NON_BULK_MAPPED_INPUT_CALL_SELECTOR_OPEN_PAGE_ACTION_DEFINITION,
        description = "Transform ESM OperationForm to UI OpenOperationInputSelectorActionDefinition for table non-bulk"
    )
    @Lazy
    @Greedy
    @Guard(method = "isNonBulkTableOperation")
    public TransformFunction<OperationForm, OpenOperationInputSelectorActionDefinition> tableNonBulkMappedInputCallSelectorOpenPageActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            OpenOperationInputSelectorActionDefinition target = ctx.createTarget(OpenOperationInputSelectorActionDefinition.class, source, OPERATION_FORM_TABLE_NON_BULK_MAPPED_INPUT_CALL_SELECTOR_OPEN_PAGE_ACTION_DEFINITION);

            target.setName(EsmVisualElementExtensions.fqName(source) + "::OperationFormTableNonBulkCallButton::Open::Selector");
            // Note: ETL does NOT extend AbstractVisualElementActionDefinition, so no sourceId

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

            LOG.debug("OperationFormTableNonBulkMappedInputCallSelectorOpenPageActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Table Non-Bulk Open Page Unmapped Input Action Definition ====================

    @TransformRule(
        name = OPERATION_FORM_TABLE_NON_BULK_OPEN_PAGE_UNMAPPED_INPUT_ACTION_DEFINITION,
        description = "Transform ESM OperationForm to UI OpenOperationInputFormActionDefinition for table non-bulk"
    )
    @Lazy
    @Greedy
    @Guard(method = "isNonBulkTableOperation")
    public TransformFunction<OperationForm, OpenOperationInputFormActionDefinition> tableNonBulkOpenPageUnmappedInputActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            OpenOperationInputFormActionDefinition target = ctx.createTarget(OpenOperationInputFormActionDefinition.class, source, OPERATION_FORM_TABLE_NON_BULK_OPEN_PAGE_UNMAPPED_INPUT_ACTION_DEFINITION);

            target.setName(EsmVisualElementExtensions.fqName(source) + "::Open::Operation::Form");
            // Note: ETL does NOT extend AbstractVisualElementActionDefinition, so no sourceId

            // Set target type from transfer object type
            // ETL: t.targetType = s.getTransferObjectType().equivalent("ClassType")
            TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
            if (tot != null) {
                ClassType classType = ctx.equivalent(tot, CLASS_TYPE);
                target.setTargetType(classType);
            }

            LOG.debug("OperationFormTableNonBulkOpenPageUnmappedInputActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Table Non-Bulk Call Action Definition ====================

    @TransformRule(
        name = OPERATION_FORM_TABLE_NON_BULK_CALL_ACTION_DEFINITION,
        description = "Transform ESM OperationForm to UI ParameterlessCallOperationActionDefinition for table non-bulk"
    )
    @Lazy
    @Greedy
    @Guard(method = "isNonBulkTableOperation")
    public TransformFunction<OperationForm, ParameterlessCallOperationActionDefinition> tableNonBulkCallActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            ParameterlessCallOperationActionDefinition target = ctx.createTarget(ParameterlessCallOperationActionDefinition.class, source, OPERATION_FORM_TABLE_NON_BULK_CALL_ACTION_DEFINITION);

            target.setName(EsmVisualElementExtensions.fqName(source) + "::TableOperation");
            // ETL: OperationFormTableNonBulkCallActionDefinition does NOT extend AbstractVisualElementActionDefinition
            // so sourceId is NOT set

            // Get operation info
            Operation op = getOperationMember(source);
            TransferObjectType targetTot = EsmVisualElementExtensions.getTransferObjectType(source);
            // ETL: s.getTransferObjectType().equivalent("ClassType")
            ClassType targetClass = targetTot != null ? ctx.equivalent(targetTot, CLASS_TYPE) : null;

            // Map operation type
            if (op != null) {
                OperationType uiOp = mapOperationType(op, targetClass, source, ctx);
                target.setOperation(uiOp);
            }

            // Set target type
            target.setTargetType(targetClass);

            LOG.debug("OperationFormTableNonBulkCallActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Table Non-Bulk Call Operation Button Icon ====================

    @TransformRule(
        name = OPERATION_FORM_TABLE_NON_BULK_CALL_OPERATION_BUTTON_ICON,
        description = "Transform ESM OperationForm to UI Icon for table non-bulk call operation button"
    )
    @Lazy
    @Greedy
    @Guard(method = "hasIcon")
    public TransformFunction<OperationForm, Icon> tableNonBulkCallOperationButtonIcon() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Icon target = ctx.createTarget(Icon.class, source, OPERATION_FORM_TABLE_NON_BULK_CALL_OPERATION_BUTTON_ICON);

            target.setIconName(source.getIconName());
            target.setName(source.getName() + "::Icon");

            LOG.debug("OperationFormTableNonBulkCallOperationButtonIcon: {}", target.getName());
            return target;
        };
    }

    // ==================== Table Non-Bulk Call Operation Button ====================

    @TransformRule(
        name = OPERATION_FORM_TABLE_NON_BULK_CALL_OPERATION_BUTTON,
        description = "Transform ESM OperationForm to UI Button for table non-bulk call operation"
    )
    @Lazy
    @Greedy
    @Guard(method = "isNonBulkTableOperation")
    public TransformFunction<OperationForm, Button> tableNonBulkCallOperationButton() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Button target = ctx.createTarget(Button.class, source, OPERATION_FORM_TABLE_NON_BULK_CALL_OPERATION_BUTTON);

            // ETL: t.setVisualProperties(s)
            hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.ui.UiVisualElementExtensions.setVisualProperties(
                    target, source, new java.util.HashMap<>());
            hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.ui.UiVisualElementExtensions.setConditionalProperties(
                    target, source, ctx);
            target.setButtonStyle("text");

            // ETL: t.icon = s.equivalent("OperationFormTableNonBulkCallOperationButtonIcon")
            if (source.getIconName() != null && !source.getIconName().isEmpty()) {
                Icon icon = ctx.equivalent(source, OPERATION_FORM_TABLE_NON_BULK_CALL_OPERATION_BUTTON_ICON);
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

            // Note: ETL OperationFormTableNonBulkCallOperationButton does NOT set actionDefinition.
            // The actionDefinition is set by the caller via getActionDefinitionForTableNonBulk().

            LOG.debug("OperationFormTableNonBulkCallOperationButton: {}", target.getName());
            return target;
        };
    }

    // ==================== Guard Methods ====================

    /**
     * Guard for non-bulk table operation transformations.
     * Returns true only if the OperationForm is inside a TableOperation in tableOperations containment that is NOT bulk.
     */
    public boolean isNonBulkTableOperation(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof OperationForm)) {
            return false;
        }
        OperationForm source = (OperationForm) eObject;
        // Check if parent is a TableOperation
        if (source.eContainer() instanceof hu.blackbelt.judo.meta.esm.ui.TableOperation) {
            hu.blackbelt.judo.meta.esm.ui.TableOperation tableOp = (hu.blackbelt.judo.meta.esm.ui.TableOperation) source.eContainer();
            // Non-bulk table operations: in tableOperations containment AND isBulk=false
            org.eclipse.emf.ecore.EStructuralFeature containingFeature = tableOp.eContainingFeature();
            return containingFeature != null && "tableOperations".equals(containingFeature.getName()) && !tableOp.isIsBulk();
        }
        return false;
    }

    /**
     * Guard for parameterless action definition — fires for everything EXCEPT bulk table operations.
     * Covers both non-bulk table OperationForms and view/form OperationForms.
     */
    public boolean isNotBulkTableOperation(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof OperationForm)) {
            return false;
        }
        OperationForm source = (OperationForm) eObject;
        if (source.eContainer() instanceof hu.blackbelt.judo.meta.esm.ui.TableOperation) {
            hu.blackbelt.judo.meta.esm.ui.TableOperation tableOp = (hu.blackbelt.judo.meta.esm.ui.TableOperation) source.eContainer();
            return !tableOp.isIsBulk();
        }
        return true;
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

        // No inline fallback creation - trust the transformation rules
        return null;
    }
}
