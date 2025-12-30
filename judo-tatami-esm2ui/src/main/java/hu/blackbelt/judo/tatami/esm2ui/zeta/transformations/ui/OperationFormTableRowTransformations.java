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
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmOperationExtensions;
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
        name = "OperationFormTableRowCallOperationButtonIcon",
        description = "Transform ESM OperationForm to UI Icon for table row call operation button"
    )
    @Lazy
    @Guard(method = "hasIcon")
    public TransformFunction<OperationForm, Icon> tableRowCallOperationButtonIcon() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Icon target = ctx.createTarget(Icon.class);

            target.setIconName(source.getIconName());
            target.setName(source.getName() + "::Icon");
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormTableRowCallOperationButtonIcon");

            LOG.debug("OperationFormTableRowCallOperationButtonIcon: {}", target.getName());
            return target;
        };
    }

    // ==================== Table Row Call Operation Button ====================

    @TransformRule(
        name = "OperationFormTableRowCallOperationButton",
        description = "Transform ESM OperationForm to UI Button for table row call operation"
    )
    @Lazy
    @Guard(method = "isRowOperation")
    public TransformFunction<OperationForm, Button> tableRowCallOperationButton() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Button target = ctx.createTarget(Button.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormTableRowCallOperationButton");

            // Set visual properties
            target.setName(source.getName());
            if (source.getLabel() != null) {
                target.setLabel(source.getLabel());
            }
            target.setButtonStyle("contained");

            // Create icon inline if source has iconName
            if (source.getIconName() != null && !source.getIconName().isEmpty()) {
                Icon icon = UiFactory.eINSTANCE.createIcon();
                IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormTableRowCallOperationButtonIcon");
                icon.setIconName(source.getIconName());
                icon.setName(source.getName() + "::Icon");
                target.setIcon(icon);
            }

            if (source.getTooltipText() != null && !source.getTooltipText().isEmpty()) {
                target.setTooltipText(source.getTooltipText());
            }

            // Set action definition - check if this is a mapped input operation
            Operation op = getOperationMember(source);
            if (op != null && op.getInput() != null) {
                // For operations with input, use OpenOperationInputSelectorActionDefinition
                OpenOperationInputSelectorActionDefinition actionDef = ctx.equivalentDiscriminated(source,
                        OpenOperationInputSelectorActionDefinition.class, "OperationFormTableRowMappedInputCallSelectorOpenPageActionDefinition", null);
                if (actionDef == null) {
                    // Create inline fallback
                    actionDef = ctx.create(OpenOperationInputSelectorActionDefinition.class);
                    IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormTableRowMappedInputCallSelectorOpenPageActionDefinitionFallback");
                    actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Open::Selector");
                }
                target.setActionDefinition(actionDef);
            } else {
                // For parameterless operations, use ParameterlessCallOperationActionDefinition
                ParameterlessCallOperationActionDefinition actionDef = ctx.equivalentDiscriminated(source,
                        ParameterlessCallOperationActionDefinition.class, "OperationFormTableRowCallActionDefinition", null);
                if (actionDef == null) {
                    // Create inline fallback
                    actionDef = ctx.create(ParameterlessCallOperationActionDefinition.class);
                    IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormTableRowCallActionDefinitionFallback");
                    actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Call");
                    // Set operation if available
                    TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
                    if (op != null && tot != null) {
                        ClassType classType = ctx.equivalent(tot, ClassType.class);
                        OperationType opType = mapOperationType(op, classType, source, ctx);
                        actionDef.setOperation(opType);
                    }
                }
                target.setActionDefinition(actionDef);
            }

            LOG.debug("OperationFormTableRowCallOperationButton: {}", target.getName());
            return target;
        };
    }

    // ==================== Table Row Mapped Input Call Selector Open Page Action Definition ====================

    @TransformRule(
        name = "OperationFormTableRowMappedInputCallSelectorOpenPageActionDefinition",
        description = "Transform ESM OperationForm to UI OpenOperationInputSelectorActionDefinition for table row"
    )
    @Lazy
    @Greedy
    public TransformFunction<OperationForm, OpenOperationInputSelectorActionDefinition> tableRowMappedInputCallSelectorOpenPageActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            OpenOperationInputSelectorActionDefinition target = ctx.createTarget(OpenOperationInputSelectorActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormTableRowMappedInputCallSelectorOpenPageActionDefinition");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::OperationFormTableRowCallButton::Open::Selector");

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

            LOG.debug("OperationFormTableRowMappedInputCallSelectorOpenPageActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Table Row Open Page Unmapped Input Action Definition ====================

    @TransformRule(
        name = "OperationFormTableRowOpenPageUnmappedInputActionDefinition",
        description = "Transform ESM OperationForm to UI OpenOperationInputFormActionDefinition for table row"
    )
    @Lazy
    @Greedy
    public TransformFunction<OperationForm, OpenOperationInputFormActionDefinition> tableRowOpenPageUnmappedInputActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            OpenOperationInputFormActionDefinition target = ctx.createTarget(OpenOperationInputFormActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormTableRowOpenPageUnmappedInputActionDefinition");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::Open::Operation::Form");

            // Set target type from transfer object type
            TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
            if (tot != null) {
                ClassType classType = ctx.equivalent(tot, ClassType.class);
                target.setTargetType(classType);
            }

            LOG.debug("OperationFormTableRowOpenPageUnmappedInputActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Table Row Call Action Definition ====================

    @TransformRule(
        name = "OperationFormTableRowCallActionDefinition",
        description = "Transform ESM OperationForm to UI ParameterlessCallOperationActionDefinition for table row"
    )
    @Lazy
    @Greedy
    public TransformFunction<OperationForm, ParameterlessCallOperationActionDefinition> tableRowCallActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            ParameterlessCallOperationActionDefinition target = ctx.createTarget(ParameterlessCallOperationActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormTableRowCallActionDefinition");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::RowOperation");

            // Get operation info
            Operation op = getOperationMember(source);
            TransferObjectType targetTot = EsmVisualElementExtensions.getTransferObjectType(source);
            ClassType targetClass = targetTot != null ? ctx.equivalent(targetTot, ClassType.class) : null;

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
                            relationTargetClass = ctx.equivalent(relTargetTot, ClassType.class);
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
        name = "OperationFormTableRowCallButtonIcon",
        description = "Transform ESM OperationForm to UI Icon for table row call button"
    )
    @Lazy
    @Guard(method = "hasIcon")
    public TransformFunction<OperationForm, Icon> tableRowCallButtonIcon() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Icon target = ctx.createTarget(Icon.class);

            target.setIconName(source.getIconName());
            target.setName(source.getName() + "::Icon");
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormTableRowCallButtonIcon");

            LOG.debug("OperationFormTableRowCallButtonIcon: {}", target.getName());
            return target;
        };
    }

    // ==================== Table Row Call Button ====================

    @TransformRule(
        name = "OperationFormTableRowCallButton",
        description = "Transform ESM OperationForm to UI Button for table row call"
    )
    @Lazy
    @Guard(method = "isRowOperation")
    public TransformFunction<OperationForm, Button> tableRowCallButton() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Button target = ctx.createTarget(Button.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormTableRowCallButton");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::OperationFormTableRowCallButton");
            if (source.getLabel() != null) {
                target.setLabel(source.getLabel());
            }
            target.setButtonStyle("contained");

            // Create icon inline if source has iconName
            if (source.getIconName() != null && !source.getIconName().isEmpty()) {
                Icon icon = UiFactory.eINSTANCE.createIcon();
                IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormTableRowCallButtonIcon");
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

            // Set action definition
            ParameterlessCallOperationActionDefinition actionDef = ctx.equivalentDiscriminated(source,
                    ParameterlessCallOperationActionDefinition.class, "OperationFormTableRowCallActionDefinition", null);
            if (actionDef == null) {
                // Create inline fallback
                actionDef = ctx.create(ParameterlessCallOperationActionDefinition.class);
                IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormTableRowCallButtonActionDefinitionFallback");
                actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Call");
                if (opType != null) {
                    actionDef.setOperation(opType);
                }
            }
            target.setActionDefinition(actionDef);

            LOG.debug("OperationFormTableRowCallButton: {}", target.getName());
            return target;
        };
    }

    // ==================== Table Row Call Action ====================

    @TransformRule(
        name = "OperationFormTableRowCallAction",
        description = "Transform ESM OperationForm to UI Action for table row call"
    )
    @Lazy
    @Greedy
    public TransformFunction<OperationForm, Action> tableRowCallAction() {
        return (source, ctx) -> {
            LOG.info("OperationFormTableRowCallAction ENTERED for: {}", source.getName());
            ActorType actorType = ctx.getAttribute("actorType");

            Action target = ctx.createTarget(Action.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormTableRowCallAction");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::OperationFormTableRowCallAction");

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
