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
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;
import hu.blackbelt.judo.meta.esm.ui.VisualElement;
import hu.blackbelt.judo.meta.ui.Action;
import hu.blackbelt.judo.meta.ui.UiFactory;
import hu.blackbelt.judo.meta.ui.ActionDefinition;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.OperationParameterType;
import hu.blackbelt.judo.meta.ui.data.OperationType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.TabularReferenceFieldActionUtils;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmActorTypeExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmContainerExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmTabularReferenceFieldExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmClassExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmDialogSizeExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmOperationFormExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmVisualElementExtensions;
import hu.blackbelt.judo.zeta.annotation.Greedy;
import hu.blackbelt.judo.zeta.annotation.Guard;
import hu.blackbelt.judo.zeta.annotation.Lazy;
import hu.blackbelt.judo.zeta.annotation.TransformRule;
import hu.blackbelt.judo.zeta.annotation.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
import org.eclipse.emf.ecore.EObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.*;

/**
 * Transformation rules for ESM OperationForm output pages.
 *
 * <p>ETL Source: transformations/ui/modules/ui/operationFormOutput.etl</p>
 */
@TransformationContext(
    source = OperationForm.class,
    target = PageDefinition.class
)
public class OperationFormOutputTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(OperationFormOutputTransformations.class);

    public OperationFormOutputTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Operation Output Page Definition ====================

    @TransformRule(
        name = "OperationOutputPageDefinition",
        description = "Transform ESM OperationForm to UI PageDefinition for output view"
    )
    @Greedy
    @Guard(method = "hasOutputParameter")
    public TransformFunction<OperationForm, PageDefinition> operationOutputPageDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            EsmUtils esmUtils = ctx.getAttribute("esmUtils");

            Operation op = getOperationMember(source);
            TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);

            // Get the ClassType from the TransferObjectType that contains the OperationForm
            // This is the ClassType (e.g., E2) whose OperationType.getOutput() we should use
            // to match what the test assertions expect
            ClassType containerClassType = null;
            if (tot != null) {
                try {
                    containerClassType = ctx.equivalent(tot, ClassType.class);
                } catch (Exception e) {
                    LOG.debug("Could not get ClassType for TOT: {}", tot.getName());
                }
            }

            // Determine if this is an inherited operation (operation defined in a parent class)
            // If so, we need to use discriminated equivalents to ensure the same OperationParameterType
            // is used by both PageDefinition.dataElement and the cloned OperationType.output
            boolean isInheritedOperation = false;
            ClassType operationOwnerClassType = null;
            if (op != null && op.eContainer() instanceof hu.blackbelt.judo.meta.esm.structure.Class) {
                try {
                    hu.blackbelt.judo.meta.esm.structure.Class opOwner = (hu.blackbelt.judo.meta.esm.structure.Class) op.eContainer();
                    operationOwnerClassType = ctx.equivalent(opOwner, ClassType.class);
                    // It's inherited if containerClassType exists and is different from the operation owner
                    isInheritedOperation = containerClassType != null && operationOwnerClassType != null
                        && containerClassType != operationOwnerClassType;
                } catch (Exception e) {
                    LOG.debug("Could not determine if operation is inherited: {}", op.getName());
                }
            }

            OperationParameterType outputParam = null;

            // For inherited operations, directly use discriminated equivalent with containerClassType's ID
            // This ensures the SAME OperationParameterType instance is used by:
            // 1. This PageDefinition's dataElement
            // 2. The cloned OperationType's output (created later in addMissedInheritedElements)
            if (isInheritedOperation && op.getOutput() != null) {
                String discriminator = IdExtensions.getId(containerClassType);
                LOG.info("OperationFormOutputTransformations (inherited): op={}, tot={}, discriminator={}",
                    op.getName(),
                    containerClassType != null ? containerClassType.getName() : "null",
                    discriminator);

                try {
                    outputParam = ctx.equivalentDiscriminated(op.getOutput(), OperationParameterType.class,
                        OPERATION_OUTPUT_PARAMETER_TYPE, discriminator);
                    LOG.info("Got discriminated OperationParameterType for inherited output: {} (id={}, discriminator={})",
                        outputParam != null ? outputParam.getName() : "null",
                        outputParam != null ? System.identityHashCode(outputParam) : "null",
                        discriminator);
                } catch (Exception e) {
                    LOG.debug("Could not get discriminated OperationParameterType for inherited operation: {}", op.getName());
                }
            }

            // For non-inherited operations, get output from OperationType
            if (outputParam == null && !isInheritedOperation) {
                // Get the OperationType from the container ClassType's operations by name
                OperationType uiOp = null;
                if (containerClassType != null && op != null) {
                    for (OperationType existingOp : containerClassType.getOperations()) {
                        if (op.getName().equals(existingOp.getName())) {
                            uiOp = existingOp;
                            break;
                        }
                    }
                }

                // Fallback to operation's owner ClassType if not found in container
                if (uiOp == null && operationOwnerClassType != null) {
                    for (OperationType existingOp : operationOwnerClassType.getOperations()) {
                        if (op.getName().equals(existingOp.getName())) {
                            uiOp = existingOp;
                            break;
                        }
                    }
                }

                // Last fallback: use ctx.equivalent to get/create OperationType
                if (uiOp == null && op != null) {
                    try {
                        uiOp = ctx.equivalent(op, OperationType.class);
                    } catch (Exception e) {
                        LOG.debug("Could not get OperationType for: {}", op.getName());
                    }
                }

                // Get the output from the OperationType
                outputParam = uiOp != null ? getEffectiveOutput(uiOp) : null;

                // If still null, try to create via ctx.equivalent (non-discriminated for same class)
                if (outputParam == null && op != null && op.getOutput() != null) {
                    try {
                        outputParam = ctx.equivalent(op.getOutput(), OperationParameterType.class);
                        LOG.info("Created non-discriminated OperationParameterType for output: {} (id={})",
                            outputParam != null ? outputParam.getName() : "null",
                            outputParam != null ? System.identityHashCode(outputParam) : "null");

                        // Update the OperationType's output if it's the original (non-cloned) type
                        if (outputParam != null && uiOp != null && uiOp.getOutput() == null && uiOp.getOriginalOperationType() == null) {
                            uiOp.setOutput(outputParam);
                            LOG.debug("Set OperationType output: {}", outputParam.getName());
                        }
                    } catch (Exception e) {
                        LOG.debug("Could not create OperationParameterType for output: {}", op.getName());
                    }
                }
            }

            // Check if dataElement (output) exists and is valid - required for PageDefinition
            if (outputParam == null || outputParam.getTarget() == null || outputParam.eResource() == null) {
                LOG.debug("Skipping OperationOutputPageDefinition for {} - no valid output parameter type",
                    EsmVisualElementExtensions.fqName(source));
                return null;
            }

            PageDefinition target = ctx.createTarget(PageDefinition.class);

            // Set dataElement to the output OperationParameterType (same instance as in OperationType)
            target.setDataElement(outputParam);

            // Add to application pages
            try {
                Application app = ctx.equivalent(actorType, Application.class);
                if (app != null) {
                    app.getPages().add(target);
                }
            } catch (Exception e) {
                LOG.debug("Could not find Application equivalent for actorType: {}", actorType.getName());
            }

            // Set name: root.fqName() + "::" + op.name.anchor("Output::View")
            EObject root = getRoot(source);
            target.setName(EsmVisualElementExtensions.fqName((VisualElement) root) + "::" + anchor(op.getName(), "Output::View"));

            // Set container from op.output.target.view
            TransferObjectView outputView = getOutputView(op);
            PageContainer container = null;
            if (outputView != null) {
                try {
                    container = ctx.equivalentDiscriminated(outputView, PageContainer.class,
                        "TransferObjectViewPageContainer", null);
                } catch (Exception e) {
                    LOG.debug("Could not find TransferObjectViewPageContainer equivalent for output view");
                }
            }
            // Create inline container if lookup failed
            if (container == null) {
                container = createPageContainer(source, actorType, "OutputView", ctx);
                // Set properties from view if available
                if (outputView != null) {
                    // Set titleFrom if defined
                    if (outputView.getTitleFrom() != null) {
                        container.setTitleFrom(asUiTitleFrom(outputView.getTitleFrom()));
                    }
                    // Set titleAttribute if defined
                    if (outputView.getTitleAttribute() != null) {
                        hu.blackbelt.judo.meta.ui.data.AttributeType titleAttr = ctx.equivalent(
                            outputView.getTitleAttribute(), hu.blackbelt.judo.meta.ui.data.AttributeType.class);
                        if (titleAttr != null) {
                            container.setTitleAttribute(titleAttr);
                        }
                    }
                    // Only set label if titleFrom is not ATTRIBUTE
                    if (outputView.getTitleFrom() != hu.blackbelt.judo.meta.esm.ui.TitleFrom.ATTRIBUTE
                            && outputView.getLabel() != null) {
                        container.setLabel(outputView.getLabel());
                    }
                }
            }
            target.setContainer(container);

            // Set ID
            String id = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationOutputPageDefinition";
            IdExtensions.setId(target, id);

            // OpenInDialog if view.openInDialog or !mapped
            TransferObjectType outputTarget = getOutputTarget(op);
            if (outputView != null && outputView.isOpenInDialog()) {
                target.setOpenInDialog(true);
            } else if (outputTarget != null && !outputTarget.isMapped()) {
                target.setOpenInDialog(true);
            }

            // Dialog size from view
            if (outputView != null && outputView.getDialogSize() != null) {
                target.setDialogSize(EsmDialogSizeExtensions.asUiDialogSize(outputView.getDialogSize()));
            }

            // generateActionsHook from view
            if (outputView != null && outputView.isGenerateActionsHook()) {
                target.setGenerateActionsHook(true);
            }

            // Add BackAction (always)
            try {
                Action backAction = ctx.equivalentDiscriminated(source, Action.class,
                    "OperationFormOutputBackAction", null);
                if (backAction != null) {
                    target.getActions().add(backAction);
                }
            } catch (Exception e) {
                LOG.debug("Could not find OperationFormOutputBackAction equivalent");
            }

            // Conditional actions based on mapped status
            if (outputTarget != null && outputTarget.isMapped()) {
                // Get OperationParameterType for action's ownerDataElement
                hu.blackbelt.judo.meta.ui.data.OperationParameterType outputParamType = null;
                try {
                    outputParamType = ctx.equivalent(op.getOutput(), hu.blackbelt.judo.meta.ui.data.OperationParameterType.class);
                } catch (Exception e) {
                    LOG.debug("Could not find OperationParameterType equivalent for output");
                }

                // RefreshAction if isRefreshSupported
                if (EsmClassExtensions.isRefreshSupported(outputTarget, esmUtils)) {
                    Action refreshAction = createRefreshAction(source, op, actorType, outputParamType, ctx);
                    target.getActions().add(refreshAction);
                }

                // CancelAction and UpdateAction if isUpdateSupported
                if (EsmClassExtensions.isUpdateSupported(outputTarget, esmUtils)) {
                    Action cancelAction = createCancelAction(source, op, actorType, outputParamType, ctx);
                    target.getActions().add(cancelAction);

                    Action updateAction = createUpdateAction(source, op, actorType, outputParamType, ctx);
                    target.getActions().add(updateAction);
                }

                // DeleteAction if isDeleteSupported
                if (EsmClassExtensions.isDeleteSupported(outputTarget, esmUtils)) {
                    Action deleteAction = createDeleteAction(source, op, actorType, outputParamType, ctx);
                    target.getActions().add(deleteAction);
                }

                // TODO: OperationForm call actions from targetView.getAllOperationForms()
                // This requires complex discriminated lookup and action configuration

                // Add tabular reference field actions
                // Mirrors ETL: t.actions.addAll(tabularReferenceField.calculateActions(id, uiOp, false))
                if (outputView != null) {
                    for (TabularReferenceField tabularReferenceField : EsmContainerExtensions.getAllTabularReferenceFields(outputView)) {
                        if (EsmTabularReferenceFieldExtensions.isAvailable(tabularReferenceField)) {
                            List<Action> tabularActions = TabularReferenceFieldActionUtils.calculateActions(
                                    tabularReferenceField, outputParamType, actorType, id, esmUtils, false, ctx);
                            target.getActions().addAll(tabularActions);
                            // Add row/table operation call actions
                            List<Action> rowTableActions = TabularReferenceFieldActionUtils.calculateReferencedRelationTableAndRowActions(
                                    tabularReferenceField, outputParamType, actorType, id, ctx);
                            target.getActions().addAll(rowTableActions);
                        }
                    }
                }
            }

            LOG.debug("OperationOutputPageDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Operation Form Output Back Action ====================

    @TransformRule(
        name = "OperationFormOutputBackAction",
        description = "Transform ESM OperationForm to UI Action for back navigation"
    )
    @Lazy
    public TransformFunction<OperationForm, Action> operationFormOutputBackAction() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Action target = UiFactory.eINSTANCE.createAction();

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormOutputBackAction");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::Back");

            // Set ownerDataElement
            Operation op = getOperationMember(source);
            TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
            ClassType targetClass = tot != null ? ctx.equivalent(tot, ClassType.class) : null;
            OperationType uiOp = mapOperationType(op, targetClass, source, ctx);
            target.setOwnerDataElement(uiOp);

            // Set actionDefinition from output view's BackActionDefinition
            TransferObjectView outputView = getOutputView(op);
            if (outputView != null) {
                try {
                    ActionDefinition backDef = ctx.equivalentDiscriminated(outputView, ActionDefinition.class,
                        "TransferObjectViewBackActionDefinition", null);
                    if (backDef != null) {
                        target.setActionDefinition(backDef);
                    }
                } catch (Exception e) {
                    LOG.debug("Could not find TransferObjectViewBackActionDefinition equivalent");
                }
            }

            LOG.debug("OperationFormOutputBackAction: {}", target.getName());
            return target;
        };
    }

    // ==================== Operation Form Output View Back Action ====================
    // Note: ETL has both OperationFormOutputBackAction and OperationFormOutputViewBackAction
    // They appear to be identical - keeping only one for simplicity

    // ==================== Operation Form Output Refresh Action ====================

    @TransformRule(
        name = "OperationFormOutputRefreshAction",
        description = "Transform ESM OperationForm to UI Action for refresh"
    )
    @Lazy
    public TransformFunction<OperationForm, Action> operationFormOutputRefreshAction() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Action target = UiFactory.eINSTANCE.createAction();

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormOutputRefreshAction");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::Refresh");

            // Set ownerDataElement
            Operation op = getOperationMember(source);
            TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
            ClassType targetClass = tot != null ? ctx.equivalent(tot, ClassType.class) : null;
            OperationType uiOp = mapOperationType(op, targetClass, source, ctx);
            target.setOwnerDataElement(uiOp);

            // Set actionDefinition from output view's RefreshActionDefinition
            TransferObjectView outputView = getOutputView(op);
            if (outputView != null) {
                try {
                    ActionDefinition refreshDef = ctx.equivalentDiscriminated(outputView, ActionDefinition.class,
                        "TransferObjectViewRefreshActionDefinition", null);
                    if (refreshDef != null) {
                        target.setActionDefinition(refreshDef);
                    }
                } catch (Exception e) {
                    LOG.debug("Could not find TransferObjectViewRefreshActionDefinition equivalent");
                }
            }

            LOG.debug("OperationFormOutputRefreshAction: {}", target.getName());
            return target;
        };
    }

    // ==================== Operation Form Output Update Action ====================

    @TransformRule(
        name = "OperationFormOutputUpdateAction",
        description = "Transform ESM OperationForm to UI Action for update"
    )
    @Lazy
    public TransformFunction<OperationForm, Action> operationFormOutputUpdateAction() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Action target = UiFactory.eINSTANCE.createAction();

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormOutputUpdateAction");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::Update");

            // Set ownerDataElement
            Operation op = getOperationMember(source);
            TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
            ClassType targetClass = tot != null ? ctx.equivalent(tot, ClassType.class) : null;
            OperationType uiOp = mapOperationType(op, targetClass, source, ctx);
            target.setOwnerDataElement(uiOp);

            // Set actionDefinition from output view's UpdateActionDefinition
            TransferObjectView outputView = getOutputView(op);
            if (outputView != null) {
                try {
                    ActionDefinition updateDef = ctx.equivalentDiscriminated(outputView, ActionDefinition.class,
                        "TransferObjectViewUpdateActionDefinition", null);
                    if (updateDef != null) {
                        target.setActionDefinition(updateDef);
                    }
                } catch (Exception e) {
                    LOG.debug("Could not find TransferObjectViewUpdateActionDefinition equivalent");
                }
            }

            LOG.debug("OperationFormOutputUpdateAction: {}", target.getName());
            return target;
        };
    }

    // ==================== Operation Form Output Cancel Action ====================

    @TransformRule(
        name = "OperationFormOutputCancelAction",
        description = "Transform ESM OperationForm to UI Action for cancel"
    )
    @Lazy
    public TransformFunction<OperationForm, Action> operationFormOutputCancelAction() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Action target = UiFactory.eINSTANCE.createAction();

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormOutputCancelAction");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::Cancel");

            // Note: ETL does NOT set ownerDataElement for CancelAction

            // Set actionDefinition from output view's CancelActionDefinition
            Operation op = getOperationMember(source);
            TransferObjectView outputView = getOutputView(op);
            if (outputView != null) {
                try {
                    ActionDefinition cancelDef = ctx.equivalentDiscriminated(outputView, ActionDefinition.class,
                        "TransferObjectViewCancelActionDefinition", null);
                    if (cancelDef != null) {
                        target.setActionDefinition(cancelDef);
                    }
                } catch (Exception e) {
                    LOG.debug("Could not find TransferObjectViewCancelActionDefinition equivalent");
                }
            }

            LOG.debug("OperationFormOutputCancelAction: {}", target.getName());
            return target;
        };
    }

    // ==================== Operation Form Output Delete Action ====================

    @TransformRule(
        name = "OperationFormOutputDeleteAction",
        description = "Transform ESM OperationForm to UI Action for delete"
    )
    @Lazy
    public TransformFunction<OperationForm, Action> operationFormOutputDeleteAction() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Action target = UiFactory.eINSTANCE.createAction();

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormOutputDeleteAction");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::Delete");

            // Set ownerDataElement
            Operation op = getOperationMember(source);
            TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
            ClassType targetClass = tot != null ? ctx.equivalent(tot, ClassType.class) : null;
            OperationType uiOp = mapOperationType(op, targetClass, source, ctx);
            target.setOwnerDataElement(uiOp);

            // Set actionDefinition from output view's DeleteActionDefinition
            TransferObjectView outputView = getOutputView(op);
            if (outputView != null) {
                try {
                    ActionDefinition deleteDef = ctx.equivalentDiscriminated(outputView, ActionDefinition.class,
                        "TransferObjectViewDeleteActionDefinition", null);
                    if (deleteDef != null) {
                        target.setActionDefinition(deleteDef);
                    }
                } catch (Exception e) {
                    LOG.debug("Could not find TransferObjectViewDeleteActionDefinition equivalent");
                }
            }

            LOG.debug("OperationFormOutputDeleteAction: {}", target.getName());
            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean hasOutputParameter(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof OperationForm)) {
            return false;
        }
        OperationForm source = (OperationForm) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        Operation op = getOperationMember(source);

        // Guard: actorType.getOperations().includes(op) AND hasValidParameterPages() AND hasOutputParameter()
        return op != null
            && EsmActorTypeExtensions.getOperations(actorType).contains(op)
            && EsmOperationFormExtensions.hasValidParameterPages(source)
            && EsmOperationFormExtensions.hasOutputParameter(source);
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
     * Get effective output from OperationType, following originalOperationType chain if needed.
     * This handles cloned OperationTypes where output is null due to EMF containment semantics.
     */
    private OperationParameterType getEffectiveOutput(OperationType uiOp) {
        if (uiOp == null) {
            return null;
        }
        // First check direct output
        if (uiOp.getOutput() != null) {
            return uiOp.getOutput();
        }
        // If null, follow originalOperationType chain
        OperationType current = uiOp.getOriginalOperationType();
        while (current != null) {
            if (current.getOutput() != null) {
                return current.getOutput();
            }
            current = current.getOriginalOperationType();
        }
        return null;
    }

    /**
     * Get the output view from operation.
     */
    private TransferObjectView getOutputView(Operation op) {
        TransferObjectType outputTarget = getOutputTarget(op);
        if (outputTarget != null) {
            return outputTarget.getView();
        }
        return null;
    }

    /**
     * Get the output target TransferObjectType from operation.
     */
    private TransferObjectType getOutputTarget(Operation op) {
        if (op != null && op.getOutput() != null && op.getOutput().getTarget() != null) {
            if (op.getOutput().getTarget() instanceof TransferObjectType) {
                return (TransferObjectType) op.getOutput().getTarget();
            }
        }
        return null;
    }

    /**
     * Get the root visual element.
     */
    private static EObject getRoot(VisualElement self) {
        EObject current = self;
        while (current.eContainer() instanceof VisualElement) {
            current = current.eContainer();
        }
        return current;
    }

    /**
     * Create anchor string with suffix.
     */
    private String anchor(String name, String suffix) {
        return name + "::" + suffix;
    }

    /**
     * Map ESM Operation to UI OperationType.
     * Retrieves the OperationType from the ClassType's operations to ensure the same instance is used.
     */
    private OperationType mapOperationType(Operation op, ClassType ownerClass, OperationForm source,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (op == null) {
            return null;
        }

        // Try to get existing OperationType via equivalence first
        try {
            OperationType opType = ctx.equivalent(op, OperationType.class);
            if (opType != null) {
                return opType;
            }
        } catch (Exception e) {
            LOG.debug("Could not find OperationType equivalent for: {}", op.getName());
        }

        // Try to find OperationType from ownerClass operations (ensures same instance as what test retrieves)
        if (ownerClass != null) {
            for (OperationType existingOp : ownerClass.getOperations()) {
                if (op.getName().equals(existingOp.getName())) {
                    return existingOp;
                }
            }
        }

        // Create new OperationType inline if needed (fallback)
        ActorType actorType = ctx.getAttribute("actorType");
        OperationType opType = ctx.create(OperationType.class);
        IdExtensions.setId(opType, actorType.getName() + "/(esm/" + IdExtensions.getId(op) + ")/OperationType");
        opType.setName(op.getName());

        // Map input/output parameter types to match what OperationTransformations does
        if (op.getInput() != null) {
            try {
                OperationParameterType inputType = ctx.equivalent(op.getInput(), OperationParameterType.class);
                if (inputType != null) {
                    opType.setInput(inputType);
                }
            } catch (Exception e) {
                LOG.debug("Could not get input OperationParameterType: {}", e.getMessage());
            }
        }
        if (op.getOutput() != null) {
            try {
                OperationParameterType outputType = ctx.equivalent(op.getOutput(), OperationParameterType.class);
                if (outputType != null) {
                    opType.setOutput(outputType);
                }
            } catch (Exception e) {
                LOG.debug("Could not get output OperationParameterType: {}", e.getMessage());
            }
        }

        // Add to owner class operations if owner class is provided
        if (ownerClass != null && !ownerClass.getOperations().contains(opType)) {
            ownerClass.getOperations().add(opType);
        }

        return opType;
    }

    /**
     * Create a PageContainer inline when lazy rule lookup fails.
     * The container is added to the Application's containers list to avoid dangling references.
     */
    private PageContainer createPageContainer(OperationForm source, ActorType actorType, String suffix,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        PageContainer container = ctx.create(PageContainer.class);
        String id = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/" + suffix + "PageContainer";
        IdExtensions.setId(container, id);
        container.setName(EsmVisualElementExtensions.fqName(source) + "::" + suffix + "::Container");
        // Set type to VIEW to ensure isTable() returns false
        container.setType(hu.blackbelt.judo.meta.ui.PageContainerType.VIEW);

        // Add to Application's containers to avoid dangling reference
        try {
            Application app = ctx.equivalent(actorType, Application.class);
            if (app != null) {
                app.getPageContainers().add(container);
            }
        } catch (Exception e) {
            LOG.debug("Could not add container to Application: {}", e.getMessage());
        }

        LOG.debug("Created inline PageContainer: {}", container.getName());
        return container;
    }

    /**
     * Convert ESM TitleFrom enum to UI TitleFrom enum.
     */
    private hu.blackbelt.judo.meta.ui.TitleFrom asUiTitleFrom(hu.blackbelt.judo.meta.esm.ui.TitleFrom esmValue) {
        if (esmValue == null) {
            return hu.blackbelt.judo.meta.ui.TitleFrom.LABEL;
        }
        switch (esmValue) {
            case ATTRIBUTE:
                return hu.blackbelt.judo.meta.ui.TitleFrom.ATTRIBUTE;
            case LABEL:
            default:
                return hu.blackbelt.judo.meta.ui.TitleFrom.LABEL;
        }
    }

    // ==================== Helper Methods for Creating Actions ====================

    private Action createRefreshAction(OperationForm source, Operation op, ActorType actorType,
            hu.blackbelt.judo.meta.ui.data.OperationParameterType outputParamType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.create(Action.class);
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormOutputRefreshAction");
        // fqName(source) already includes the operation name (e.g., ::getRackForRowAction), so don't add op.getName() again
        action.setName(EsmVisualElementExtensions.fqName(source) + "::Refresh");
        if (outputParamType != null) {
            action.setOwnerDataElement(outputParamType);
        }

        // Use ctx.createTarget() to properly register ActionDefinition in target model
        hu.blackbelt.judo.meta.ui.RefreshActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.RefreshActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormOutputRefreshActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Refresh");
        action.setActionDefinition(actionDef);

        LOG.debug("OperationFormOutputRefreshAction: {}", action.getName());
        return action;
    }

    private Action createCancelAction(OperationForm source, Operation op, ActorType actorType,
            hu.blackbelt.judo.meta.ui.data.OperationParameterType outputParamType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.create(Action.class);
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormOutputCancelAction");
        // fqName(source) already includes the operation name
        action.setName(EsmVisualElementExtensions.fqName(source) + "::Cancel");
        if (outputParamType != null) {
            action.setOwnerDataElement(outputParamType);
        }

        // Use ctx.createTarget() to properly register ActionDefinition in target model
        hu.blackbelt.judo.meta.ui.CancelActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.CancelActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormOutputCancelActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Cancel");
        action.setActionDefinition(actionDef);

        LOG.debug("OperationFormOutputCancelAction: {}", action.getName());
        return action;
    }

    private Action createUpdateAction(OperationForm source, Operation op, ActorType actorType,
            hu.blackbelt.judo.meta.ui.data.OperationParameterType outputParamType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.create(Action.class);
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormOutputUpdateAction");
        // fqName(source) already includes the operation name
        action.setName(EsmVisualElementExtensions.fqName(source) + "::Update");
        if (outputParamType != null) {
            action.setOwnerDataElement(outputParamType);
        }

        // Use ctx.createTarget() to properly register ActionDefinition in target model
        hu.blackbelt.judo.meta.ui.UpdateActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.UpdateActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormOutputUpdateActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Update");
        action.setActionDefinition(actionDef);

        LOG.debug("OperationFormOutputUpdateAction: {}", action.getName());
        return action;
    }

    private Action createDeleteAction(OperationForm source, Operation op, ActorType actorType,
            hu.blackbelt.judo.meta.ui.data.OperationParameterType outputParamType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.create(Action.class);
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormOutputDeleteAction");
        // fqName(source) already includes the operation name
        action.setName(EsmVisualElementExtensions.fqName(source) + "::Delete");
        if (outputParamType != null) {
            action.setOwnerDataElement(outputParamType);
        }

        // Use ctx.createTarget() to properly register ActionDefinition in target model
        hu.blackbelt.judo.meta.ui.DeleteActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.DeleteActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormOutputDeleteActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Delete");
        action.setActionDefinition(actionDef);

        LOG.debug("OperationFormOutputDeleteAction: {}", action.getName());
        return action;
    }
}
