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
import hu.blackbelt.judo.meta.ui.UiFactory;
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
        name = "OperationFormTableTableCallAction",
        description = "Transform ESM OperationForm to UI Action for table-level call"
    )
    @Lazy
    @Greedy
    public TransformFunction<OperationForm, Action> tableTableCallAction() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Action target = ctx.createTarget(Action.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormTableTableCallAction");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::OperationFormTableTableCallAction");

            // Set target page definition based on input/output parameters
            if (EsmOperationFormExtensions.hasInputParameter(source)) {
                if (EsmOperationFormExtensions.hasSelectorInput(source)) {
                    // Mapped input - use selector page
                    PageDefinition selectorPage = ctx.equivalentDiscriminated(source, PageDefinition.class,
                        "OperationFormMappedInputSelectorCallOperationPageDefinition", null);
                    target.setTargetPageDefinition(selectorPage);
                } else {
                    // Unmapped input - use form page
                    PageDefinition formPage = ctx.equivalentDiscriminated(source, PageDefinition.class,
                        "OperationUnmappedInputPageDefinition", null);
                    target.setTargetPageDefinition(formPage);
                }
            } else if (EsmOperationFormExtensions.hasOutputParameter(source)) {
                // Output only - use output page
                PageDefinition outputPage = ctx.equivalentDiscriminated(source, PageDefinition.class,
                    "OperationOutputPageDefinition", null);
                target.setTargetPageDefinition(outputPage);
            }

            LOG.debug("OperationFormTableTableCallAction: {}", target.getName());
            return target;
        };
    }

    // ==================== Table Non-Bulk Mapped Input Call Selector Open Page Action Definition ====================

    @TransformRule(
        name = "OperationFormTableNonBulkMappedInputCallSelectorOpenPageActionDefinition",
        description = "Transform ESM OperationForm to UI OpenOperationInputSelectorActionDefinition for table non-bulk"
    )
    @Lazy
    @Greedy
    public TransformFunction<OperationForm, OpenOperationInputSelectorActionDefinition> tableNonBulkMappedInputCallSelectorOpenPageActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            OpenOperationInputSelectorActionDefinition target = ctx.createTarget(OpenOperationInputSelectorActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormTableNonBulkMappedInputCallSelectorOpenPageActionDefinition");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::OperationFormTableNonBulkCallButton::Open::Selector");

            // Set target type from transfer object type
            TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
            if (tot != null) {
                ClassType classType = ctx.equivalent(tot, ClassType.class);
                target.setTargetType(classType);
            }

            // Set selectorFor - reference to the mapped input call operation selector action definition
            hu.blackbelt.judo.meta.ui.CallOperationActionDefinition selectorFor =
                ctx.equivalentDiscriminated(source, hu.blackbelt.judo.meta.ui.CallOperationActionDefinition.class,
                    "OperationFormMappedInputCallOperationSelectorCallOperationActionDefinition", null);
            target.setSelectorFor(selectorFor);

            LOG.debug("OperationFormTableNonBulkMappedInputCallSelectorOpenPageActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Table Non-Bulk Open Page Unmapped Input Action Definition ====================

    @TransformRule(
        name = "OperationFormTableNonBulkOpenPageUnmappedInputActionDefinition",
        description = "Transform ESM OperationForm to UI OpenOperationInputFormActionDefinition for table non-bulk"
    )
    @Lazy
    @Greedy
    public TransformFunction<OperationForm, OpenOperationInputFormActionDefinition> tableNonBulkOpenPageUnmappedInputActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            OpenOperationInputFormActionDefinition target = ctx.createTarget(OpenOperationInputFormActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormTableNonBulkOpenPageUnmappedInputActionDefinition");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::Open::Operation::Form");

            // Set target type from transfer object type
            TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
            if (tot != null) {
                ClassType classType = ctx.equivalent(tot, ClassType.class);
                target.setTargetType(classType);
            }

            LOG.debug("OperationFormTableNonBulkOpenPageUnmappedInputActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Table Non-Bulk Call Action Definition ====================

    @TransformRule(
        name = "OperationFormTableNonBulkCallActionDefinition",
        description = "Transform ESM OperationForm to UI ParameterlessCallOperationActionDefinition for table non-bulk"
    )
    @Lazy
    @Greedy
    public TransformFunction<OperationForm, ParameterlessCallOperationActionDefinition> tableNonBulkCallActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            ParameterlessCallOperationActionDefinition target = ctx.createTarget(ParameterlessCallOperationActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormTableNonBulkCallActionDefinition");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::TableOperation");

            // Get operation info
            Operation op = getOperationMember(source);
            TransferObjectType targetTot = EsmVisualElementExtensions.getTransferObjectType(source);
            ClassType targetClass = targetTot != null ? ctx.equivalent(targetTot, ClassType.class) : null;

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
        name = "OperationFormTableNonBulkCallOperationButtonIcon",
        description = "Transform ESM OperationForm to UI Icon for table non-bulk call operation button"
    )
    @Lazy
    @Guard(method = "hasIcon")
    public TransformFunction<OperationForm, Icon> tableNonBulkCallOperationButtonIcon() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Icon target = ctx.createTarget(Icon.class);

            target.setIconName(source.getIconName());
            target.setName(source.getName() + "::Icon");
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormTableNonBulkCallOperationButtonIcon");

            LOG.debug("OperationFormTableNonBulkCallOperationButtonIcon: {}", target.getName());
            return target;
        };
    }

    // ==================== Table Non-Bulk Call Operation Button ====================

    @TransformRule(
        name = "OperationFormTableNonBulkCallOperationButton",
        description = "Transform ESM OperationForm to UI Button for table non-bulk call operation"
    )
    @Lazy
    @Guard(method = "isNonBulkTableOperation")
    public TransformFunction<OperationForm, Button> tableNonBulkCallOperationButton() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Button target = ctx.createTarget(Button.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormTableNonBulkCallOperationButton");

            // Set visual properties
            target.setName(source.getName());
            if (source.getLabel() != null) {
                target.setLabel(source.getLabel());
            }
            target.setButtonStyle("text");

            // Create icon inline if source has iconName
            if (source.getIconName() != null && !source.getIconName().isEmpty()) {
                Icon icon = UiFactory.eINSTANCE.createIcon();
                IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormTableNonBulkCallOperationButtonIcon");
                icon.setIconName(source.getIconName());
                icon.setName(source.getName() + "::Icon");
                target.setIcon(icon);
            }

            // Set data element (operation type)
            Operation op = getOperationMember(source);
            TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
            ClassType classType = null;
            OperationType opType = null;
            if (op != null && tot != null) {
                classType = ctx.equivalent(tot, ClassType.class);
                opType = mapOperationType(op, classType, source, ctx);
                target.setDataElement(opType);
            }

            if (source.getTooltipText() != null && !source.getTooltipText().isEmpty()) {
                target.setTooltipText(source.getTooltipText());
            }

            // Set action definition - required field
            ParameterlessCallOperationActionDefinition actionDef = ctx.equivalentDiscriminated(source,
                    ParameterlessCallOperationActionDefinition.class, "OperationFormTableNonBulkCallActionDefinition", null);
            if (actionDef == null) {
                // Create inline fallback
                actionDef = ctx.create(ParameterlessCallOperationActionDefinition.class);
                IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormTableNonBulkCallOperationButtonActionDefinitionFallback");
                actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Call");
                if (opType != null) {
                    actionDef.setOperation(opType);
                }
            }
            target.setActionDefinition(actionDef);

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
     */
    private OperationType mapOperationType(Operation op, ClassType ownerClass, OperationForm source,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (op == null) {
            return null;
        }

        // Try to get existing OperationType via equivalence
        try {
            OperationType opType = ctx.equivalent(op, OperationType.class);
            if (opType != null) {
                return opType;
            }
        } catch (Exception e) {
            LOG.debug("Could not find OperationType equivalent for: {}", op.getName());
        }

        // Create new OperationType inline if needed
        ActorType actorType = ctx.getAttribute("actorType");
        OperationType opType = ctx.create(OperationType.class);
        IdExtensions.setId(opType, actorType.getName() + "/(esm/" + IdExtensions.getId(op) + ")/OperationType");
        opType.setName(op.getName());

        // Add to owner class operations if owner class is provided
        if (ownerClass != null && !ownerClass.getOperations().contains(opType)) {
            ownerClass.getOperations().add(opType);
        }

        return opType;
    }
}
