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
import hu.blackbelt.judo.meta.ui.BulkCallOperationActionDefinition;
import hu.blackbelt.judo.meta.ui.Button;
import hu.blackbelt.judo.meta.ui.Icon;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.OperationType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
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
 * Transformation rules for ESM OperationForm bulk operation calls.
 * Creates buttons, action definitions, and actions for bulk (multi-select) operations on tables.
 *
 * <p>ETL Source: transformations/ui/modules/ui/operationFormTableBulkOperationCall.etl</p>
 */
@TransformationContext(
    source = OperationForm.class,
    target = Button.class
)
public class OperationFormTableBulkOperationCallTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(OperationFormTableBulkOperationCallTransformations.class);

    public OperationFormTableBulkOperationCallTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Bulk Call Operation Button Icon ====================

    @TransformRule(
        name = "OperationFormTableBulkCallOperationButtonIcon",
        description = "Transform ESM OperationForm to UI Icon for bulk call operation button"
    )
    @Lazy
    @Guard(method = "hasIcon")
    public TransformFunction<OperationForm, Icon> bulkCallOperationButtonIcon() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Icon target = ctx.createTarget(Icon.class);

            target.setIconName(source.getIconName());
            target.setName(source.getName() + "::Icon");
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormTableBulkCallOperationButtonIcon");

            LOG.debug("OperationFormTableBulkCallOperationButtonIcon: {}", target.getName());
            return target;
        };
    }

    // ==================== Bulk Call Operation Button ====================

    @TransformRule(
        name = "OperationFormTableBulkCallOperationButton",
        description = "Transform ESM OperationForm to UI Button for bulk call operation"
    )
    @Lazy
    @Guard(method = "isBulkOperation")
    public TransformFunction<OperationForm, Button> bulkCallOperationButton() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Button target = ctx.createTarget(Button.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormTableBulkCallOperationButton");

            // Set visual properties
            target.setName(source.getName());
            if (source.getLabel() != null) {
                target.setLabel(source.getLabel());
            }
            target.setButtonStyle("text");

            // Note: Icon is commented out in ETL, so we skip it here
            // Icon icon = ctx.equivalentDiscriminated(source, Icon.class, "OperationFormTableBulkCallOperationButtonIcon", null);
            // target.setIcon(icon);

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
            BulkCallOperationActionDefinition actionDef = ctx.equivalentDiscriminated(source,
                    BulkCallOperationActionDefinition.class, "OperationFormTableBulkCallActionDefinition", null);
            if (actionDef == null) {
                // Create inline fallback
                actionDef = ctx.create(BulkCallOperationActionDefinition.class);
                IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormTableBulkCallOperationButtonActionDefinitionFallback");
                actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Bulk");
                actionDef.setIsBulk(true);
                if (opType != null) {
                    actionDef.setOperation(opType);
                }
            }
            target.setActionDefinition(actionDef);

            LOG.debug("OperationFormTableBulkCallOperationButton: {}", target.getName());
            return target;
        };
    }

    // ==================== Bulk Call Action Definition ====================

    @TransformRule(
        name = "OperationFormTableBulkCallActionDefinition",
        description = "Transform ESM OperationForm to UI BulkCallOperationActionDefinition"
    )
    @Lazy
    @Greedy
    public TransformFunction<OperationForm, BulkCallOperationActionDefinition> bulkCallActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            BulkCallOperationActionDefinition target = ctx.createTarget(BulkCallOperationActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormTableBulkCallActionDefinition");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::Bulk");

            // Get operation info
            Operation op = getOperationMember(source);
            TransferObjectType targetTot = EsmVisualElementExtensions.getTransferObjectType(source);
            ClassType targetClass = targetTot != null ? ctx.equivalent(targetTot, ClassType.class) : null;

            // Map operation type
            if (op != null) {
                OperationType uiOp = mapOperationType(op, targetClass, source, ctx);
                target.setOperation(uiOp);
            }

            // Set isBulk flag
            target.setIsBulk(true);

            LOG.debug("OperationFormTableBulkCallActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Bulk Call Button Icon ====================

    @TransformRule(
        name = "OperationFormTableBulkCallButtonIcon",
        description = "Transform ESM OperationForm to UI Icon for bulk call button"
    )
    @Lazy
    @Guard(method = "hasIcon")
    public TransformFunction<OperationForm, Icon> bulkCallButtonIcon() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Icon target = ctx.createTarget(Icon.class);

            target.setIconName(source.getIconName());
            target.setName(source.getName() + "::Icon");
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormTableBulkCallButtonIcon");

            LOG.debug("OperationFormTableBulkCallButtonIcon: {}", target.getName());
            return target;
        };
    }

    // ==================== Bulk Call Button ====================

    @TransformRule(
        name = "OperationFormTableBulkCallButton",
        description = "Transform ESM OperationForm to UI Button for bulk call"
    )
    @Lazy
    @Guard(method = "isBulkOperation")
    public TransformFunction<OperationForm, Button> bulkCallButton() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Button target = ctx.createTarget(Button.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormTableBulkCallButton");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::OperationFormTableBulkCallButton");
            if (source.getLabel() != null) {
                target.setLabel(source.getLabel());
            }
            target.setButtonStyle("contained");

            // Create icon inline if source has iconName
            if (source.getIconName() != null && !source.getIconName().isEmpty()) {
                Icon icon = UiFactory.eINSTANCE.createIcon();
                IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormTableBulkCallButtonIcon");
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
            BulkCallOperationActionDefinition actionDef = ctx.equivalentDiscriminated(source,
                    BulkCallOperationActionDefinition.class, "OperationFormTableBulkCallActionDefinition", null);
            if (actionDef == null) {
                // Create inline fallback
                actionDef = ctx.create(BulkCallOperationActionDefinition.class);
                IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormTableBulkCallButtonActionDefinitionFallback");
                actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Bulk");
                actionDef.setIsBulk(true);
                if (opType != null) {
                    actionDef.setOperation(opType);
                }
            }
            target.setActionDefinition(actionDef);

            LOG.debug("OperationFormTableBulkCallButton: {}", target.getName());
            return target;
        };
    }

    // ==================== Bulk Call Action ====================

    @TransformRule(
        name = "OperationFormTableBulkCallAction",
        description = "Transform ESM OperationForm to UI Action for bulk call"
    )
    @Lazy
    @Greedy
    public TransformFunction<OperationForm, Action> bulkCallAction() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Action target = ctx.createTarget(Action.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormTableBulkCallAction");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::OperationFormTableBulkCallAction");

            LOG.debug("OperationFormTableBulkCallAction: {}", target.getName());
            return target;
        };
    }

    // ==================== Guard Methods ====================

    /**
     * Guard for bulk operation transformations.
     * Returns true only if the OperationForm is inside a TableOperation in tableOperations containment that IS a bulk operation.
     */
    public boolean isBulkOperation(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof OperationForm)) {
            return false;
        }
        OperationForm source = (OperationForm) eObject;
        // Check if parent is a TableOperation
        if (source.eContainer() instanceof hu.blackbelt.judo.meta.esm.ui.TableOperation) {
            hu.blackbelt.judo.meta.esm.ui.TableOperation tableOp = (hu.blackbelt.judo.meta.esm.ui.TableOperation) source.eContainer();
            // Bulk operations: in tableOperations containment AND isBulk=true
            org.eclipse.emf.ecore.EStructuralFeature containingFeature = tableOp.eContainingFeature();
            return containingFeature != null && "tableOperations".equals(containingFeature.getName()) && tableOp.isIsBulk();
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
