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
        name = OPERATION_OUTPUT_PAGE_DEFINITION,
        description = "Transform ESM OperationForm to UI PageDefinition for output view"
    )
    // ETL rule has no @lazy/@greedy annotation, which means it runs automatically.
    // In Zeta, this is equivalent to @Greedy (runs for all matching sources)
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
            // ETL: var targetClass = s.getTransferObjectType().equivalent("ClassType")
            ClassType containerClassType = null;
            if (tot != null) {
                containerClassType = ctx.equivalent(tot, CLASS_TYPE);
            }

            // Determine if this is an inherited operation (operation defined in a parent class)
            // If so, we need to use discriminated equivalents to ensure the same OperationParameterType
            // is used by both PageDefinition.dataElement and the cloned OperationType.output
            boolean isInheritedOperation = false;
            ClassType operationOwnerClassType = null;
            if (op != null && op.eContainer() instanceof hu.blackbelt.judo.meta.esm.structure.Class) {
                hu.blackbelt.judo.meta.esm.structure.Class opOwner = (hu.blackbelt.judo.meta.esm.structure.Class) op.eContainer();
                operationOwnerClassType = ctx.equivalent(opOwner, CLASS_TYPE);
                // It's inherited if containerClassType exists and is different from the operation owner
                isInheritedOperation = containerClassType != null && operationOwnerClassType != null
                    && containerClassType != operationOwnerClassType;
            }

            OperationParameterType outputParam = null;

            // For inherited operations, directly use discriminated equivalent with containerClassType's ID
            // This ensures the SAME OperationParameterType instance is used by:
            // 1. This PageDefinition's dataElement
            // 2. The cloned OperationType's output (created later in addMissedInheritedElements)
            if (isInheritedOperation && op.getOutput() != null) {
                String discriminator = IdExtensions.getTargetId(ctx, containerClassType);
                LOG.debug("OperationFormOutputTransformations (inherited): op={}, tot={}, discriminator={}",
                    op.getName(),
                    containerClassType != null ? containerClassType.getName() : "null",
                    discriminator);

                try {
                    outputParam = ctx.equivalentDiscriminated(op.getOutput(), OperationParameterType.class,
                        OPERATION_OUTPUT_PARAMETER_TYPE, discriminator);
                    LOG.debug("Got discriminated OperationParameterType for inherited output: {} (id={}, discriminator={})",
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
                    uiOp = ctx.equivalent(op, OPERATION_TYPE);
                }

                // Get the output from the OperationType
                outputParam = uiOp != null ? getEffectiveOutput(uiOp) : null;

                // If still null, try to create via ctx.equivalent (non-discriminated for same class)
                if (outputParam == null && op != null && op.getOutput() != null) {
                    outputParam = ctx.equivalent(op.getOutput(), OPERATION_OUTPUT_PARAMETER_TYPE);
                    LOG.debug("Created non-discriminated OperationParameterType for output: {} (id={})",
                        outputParam != null ? outputParam.getName() : "null",
                        outputParam != null ? System.identityHashCode(outputParam) : "null");

                    // Update the OperationType's output if it's the original (non-cloned) type
                    if (outputParam != null && uiOp != null && uiOp.getOutput() == null && uiOp.getOriginalOperationType() == null) {
                        uiOp.setOutput(outputParam);
                        LOG.debug("Set OperationType output: {}", outputParam.getName());
                    }
                }
            }

            // ETL equivalent: t.dataElement = uiOp.output; (no null checks for target/eResource)
            PageDefinition target = ctx.createTarget(PageDefinition.class, source, OPERATION_OUTPUT_PAGE_DEFINITION);

            // Set dataElement to the output OperationParameterType (matches ETL: t.dataElement = uiOp.output;)
            target.setDataElement(outputParam);

            // Add to application pages
            // ETL: actorType.equivalent("Application").pages.add(t)
            Application app = ctx.equivalent(actorType, APPLICATION);
            if (app != null) {
                app.getPages().add(target);
            }

            // Set name: root.fqName() + "::" + op.name.anchor("Output::View")
            EObject root = getRoot(source);
            target.setName(EsmVisualElementExtensions.fqName((VisualElement) root) + "::" + anchor(op.getName(), "Output::View"));

            // Set container from op.output.target.view
            // ETL: t.container = op.output.target.view.equivalent("TransferObjectViewPageContainer")
            TransferObjectView outputView = getOutputView(op);
            PageContainer container = null;
            if (outputView != null) {
                container = ctx.equivalent(outputView, TRANSFER_OBJECT_VIEW_PAGE_CONTAINER);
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
                            outputView.getTitleAttribute(), ATTRIBUTE_TYPE);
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
            // ETL: t.actions.add(s.equivalent("OperationFormOutputBackAction"))
            Action backAction = ctx.equivalent(source, OPERATION_FORM_OUTPUT_BACK_ACTION);
            if (backAction != null) {
                target.getActions().add(backAction);
            }

            // Conditional actions based on mapped status
            if (outputTarget != null && outputTarget.isMapped()) {
                // RefreshAction if isRefreshSupported
                // ETL: t.actions.add(s.equivalent("OperationFormOutputRefreshAction"))
                if (EsmClassExtensions.isRefreshSupported(outputTarget, esmUtils)) {
                    Action refreshAction = ctx.equivalent(source, OPERATION_FORM_OUTPUT_REFRESH_ACTION);
                    if (refreshAction != null) {
                        target.getActions().add(refreshAction);
                    }
                }

                // CancelAction and UpdateAction if isUpdateSupported
                // ETL: t.actions.add(s.equivalent("OperationFormOutputCancelAction"))
                // ETL: t.actions.add(s.equivalent("OperationFormOutputUpdateAction"))
                if (EsmClassExtensions.isUpdateSupported(outputTarget, esmUtils)) {
                    Action cancelAction = ctx.equivalent(source, OPERATION_FORM_OUTPUT_CANCEL_ACTION);
                    if (cancelAction != null) {
                        target.getActions().add(cancelAction);
                    }

                    Action updateAction = ctx.equivalent(source, OPERATION_FORM_OUTPUT_UPDATE_ACTION);
                    if (updateAction != null) {
                        target.getActions().add(updateAction);
                    }
                }

                // DeleteAction if isDeleteSupported
                // ETL: t.actions.add(s.equivalent("OperationFormOutputDeleteAction"))
                if (EsmClassExtensions.isDeleteSupported(outputTarget, esmUtils)) {
                    Action deleteAction = ctx.equivalent(source, OPERATION_FORM_OUTPUT_DELETE_ACTION);
                    if (deleteAction != null) {
                        target.getActions().add(deleteAction);
                    }
                }

                // OperationForm call actions from targetView.getAllOperationForms()
                // ETL: for (operationForm in targetView.getAllOperationForms()) {
                //   var operationCallAction = operationForm.equivalentDiscriminated("OperationFormCallAction", id);
                //   operationCallAction.actionDefinition = operationForm.getActionDefinitionForView(operationForm.getDiscriminator());
                //   operationCallAction.ownerDataElement = uiOp;
                //   operationCallAction.targetDataElement = uiOp;
                //   if (op?.input?.target == operationForm?.getOperationReference()?.getMember()?.input?.target) {
                //       operationCallAction.targetPageDefinition = t;
                //   }
                //   t.actions.add(operationCallAction);
                // }
                TransferObjectView targetView = getOutputView(op);
                if (targetView != null) {
                    // Get the uiOp (OperationType) for ownerDataElement/targetDataElement
                    OperationType uiOp = null;
                    if (containerClassType != null && op != null) {
                        for (OperationType existingOp : containerClassType.getOperations()) {
                            if (op.getName().equals(existingOp.getName())) {
                                uiOp = existingOp;
                                break;
                            }
                        }
                    }
                    if (uiOp == null && operationOwnerClassType != null && op != null) {
                        for (OperationType existingOp : operationOwnerClassType.getOperations()) {
                            if (op.getName().equals(existingOp.getName())) {
                                uiOp = existingOp;
                                break;
                            }
                        }
                    }
                    if (uiOp == null && op != null) {
                        uiOp = ctx.equivalent(op, OPERATION_TYPE);
                    }

                    for (OperationForm operationForm : EsmContainerExtensions.getAllOperationForms(targetView)) {
                        // ETL: operationForm.equivalentDiscriminated("OperationFormCallAction", id)
                        Action operationCallAction = ctx.equivalentDiscriminated(operationForm, Action.class,
                            "OperationFormCallAction", id);
                        if (operationCallAction != null) {
                            // ETL: operationCallAction.actionDefinition = operationForm.getActionDefinitionForView(operationForm.getDiscriminator())
                            String opFormDiscriminator = actorType.getName() + "/(esm/" + IdExtensions.getId(operationForm) + ")/OperationForm";
                            ActionDefinition actionDef = getActionDefinitionForView(operationForm, opFormDiscriminator, ctx);
                            if (actionDef != null) {
                                operationCallAction.setActionDefinition(actionDef);
                            }

                            // ETL: operationCallAction.ownerDataElement = uiOp
                            operationCallAction.setOwnerDataElement(uiOp);
                            // ETL: operationCallAction.targetDataElement = uiOp
                            operationCallAction.setTargetDataElement(uiOp);

                            // ETL: if (not operationForm.hasInputParameter()
                            //          and op?.input?.target == operationForm?.getOperationReference()?.getMember()?.input?.target)
                            //          operationCallAction.targetPageDefinition = t;
                            // JNG-6004 "recursive outputs": a parameterless call re-runs the operation and shows the
                            // result in place, so it targets this output page (stops endless output-page generation).
                            // An input-form / input-selector call must open its input page and never targets its
                            // container (JNG-6460, shared ETL+Zeta change); it keeps the canonical target set by
                            // the lazy OperationFormCallAction rule.
                            // In Epsilon, ?. returns null when receiver is null, and null == null is true.
                            // So we compare the full chain results with null propagation.
                            Object opInputTarget = (op != null && op.getInput() != null)
                                ? op.getInput().getTarget() : null;
                            Operation formOp = (operationForm != null && operationForm.getOperationReference() != null)
                                ? operationForm.getOperationReference().getMember() : null;
                            Object formOpInputTarget = (formOp != null && formOp.getInput() != null)
                                ? formOp.getInput().getTarget() : null;
                            if (!EsmOperationFormExtensions.hasInputParameter(operationForm)
                                    && opInputTarget == formOpInputTarget) {
                                operationCallAction.setTargetPageDefinition(target);
                            }

                            target.getActions().add(operationCallAction);
                        }
                    }
                }

                // Add tabular reference field actions
                // Mirrors ETL: t.actions.addAll(tabularReferenceField.calculateActions(id, uiOp, false))
                // ETL passes uiOp (OperationType) as ownerDataElement, NOT the output OperationParameterType
                OperationType operationTypeForActions = null;
                if (op != null) {
                    // Try to find the OperationType from containerClassType first
                    if (containerClassType != null) {
                        for (OperationType existingOp : containerClassType.getOperations()) {
                            if (op.getName().equals(existingOp.getName())) {
                                operationTypeForActions = existingOp;
                                break;
                            }
                        }
                    }
                    // Fallback to operation owner ClassType
                    if (operationTypeForActions == null && operationOwnerClassType != null) {
                        for (OperationType existingOp : operationOwnerClassType.getOperations()) {
                            if (op.getName().equals(existingOp.getName())) {
                                operationTypeForActions = existingOp;
                                break;
                            }
                        }
                    }
                    // Last fallback
                    if (operationTypeForActions == null) {
                        operationTypeForActions = ctx.equivalent(op, OPERATION_TYPE);
                    }
                }

                if (outputView != null) {
                    for (TabularReferenceField tabularReferenceField : EsmContainerExtensions.getAllTabularReferenceFields(outputView)) {
                        if (EsmTabularReferenceFieldExtensions.isAvailable(tabularReferenceField)) {
                            List<Action> tabularActions = TabularReferenceFieldActionUtils.calculateActions(
                                    tabularReferenceField, operationTypeForActions, actorType, id, esmUtils, false, ctx);
                            target.getActions().addAll(tabularActions);
                            // Add row/table operation call actions
                            List<Action> rowTableActions = TabularReferenceFieldActionUtils.calculateReferencedRelationTableAndRowActions(
                                    tabularReferenceField, operationTypeForActions, actorType, id, ctx);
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
        name = OPERATION_FORM_OUTPUT_BACK_ACTION,
        description = "Transform ESM OperationForm to UI Action for back navigation"
    )
    @Lazy
    @Greedy
    public TransformFunction<OperationForm, Action> operationFormOutputBackAction() {
        return (source, ctx) -> {
            Action target = ctx.createTarget(Action.class, source, OPERATION_FORM_OUTPUT_BACK_ACTION);

            target.setName(EsmVisualElementExtensions.fqName(source) + "::Back");

            // Set ownerDataElement
            // ETL: t.ownerDataElement = s.getOperationReference().getMember().mapOperationType(...)
            Operation op = getOperationMember(source);
            TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
            ClassType targetClass = tot != null ? ctx.equivalent(tot, CLASS_TYPE) : null;
            OperationType uiOp = mapOperationType(op, targetClass, source, ctx);
            target.setOwnerDataElement(uiOp);

            // Set actionDefinition from output view's BackActionDefinition
            // ETL: t.actionDefinition = s.getOperationReference().getMember().output.target.view.equivalent("TransferObjectViewBackActionDefinition")
            TransferObjectView outputView = getOutputView(op);
            if (outputView != null) {
                ActionDefinition backDef = ctx.equivalent(outputView, TRANSFER_OBJECT_VIEW_BACK_ACTION_DEFINITION);
                if (backDef != null) {
                    target.setActionDefinition(backDef);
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
        name = OPERATION_FORM_OUTPUT_REFRESH_ACTION,
        description = "Transform ESM OperationForm to UI Action for refresh"
    )
    @Lazy
    @Greedy
    public TransformFunction<OperationForm, Action> operationFormOutputRefreshAction() {
        return (source, ctx) -> {
            Action target = ctx.createTarget(Action.class, source, OPERATION_FORM_OUTPUT_REFRESH_ACTION);

            target.setName(EsmVisualElementExtensions.fqName(source) + "::Refresh");

            // Set ownerDataElement
            // ETL: t.ownerDataElement = s.getOperationReference().getMember().mapOperationType(...)
            Operation op = getOperationMember(source);
            TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
            ClassType targetClass = tot != null ? ctx.equivalent(tot, CLASS_TYPE) : null;
            OperationType uiOp = mapOperationType(op, targetClass, source, ctx);
            target.setOwnerDataElement(uiOp);

            // Set actionDefinition from output view's RefreshActionDefinition
            // ETL: t.actionDefinition = s.getOperationReference().getMember().output.target.view.equivalent("TransferObjectViewRefreshActionDefinition")
            TransferObjectView outputView = getOutputView(op);
            if (outputView != null) {
                ActionDefinition refreshDef = ctx.equivalent(outputView, TRANSFER_OBJECT_VIEW_REFRESH_ACTION_DEFINITION);
                if (refreshDef != null) {
                    target.setActionDefinition(refreshDef);
                }
            }

            LOG.debug("OperationFormOutputRefreshAction: {}", target.getName());
            return target;
        };
    }

    // ==================== Operation Form Output Update Action ====================

    @TransformRule(
        name = OPERATION_FORM_OUTPUT_UPDATE_ACTION,
        description = "Transform ESM OperationForm to UI Action for update"
    )
    @Lazy
    @Greedy
    public TransformFunction<OperationForm, Action> operationFormOutputUpdateAction() {
        return (source, ctx) -> {
            Action target = ctx.createTarget(Action.class, source, OPERATION_FORM_OUTPUT_UPDATE_ACTION);

            target.setName(EsmVisualElementExtensions.fqName(source) + "::Update");

            // Set ownerDataElement
            // ETL: t.ownerDataElement = s.getOperationReference().getMember().mapOperationType(...)
            Operation op = getOperationMember(source);
            TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
            ClassType targetClass = tot != null ? ctx.equivalent(tot, CLASS_TYPE) : null;
            OperationType uiOp = mapOperationType(op, targetClass, source, ctx);
            target.setOwnerDataElement(uiOp);

            // Set actionDefinition from output view's UpdateActionDefinition
            // ETL: t.actionDefinition = s.getOperationReference().getMember().output.target.view.equivalent("TransferObjectViewUpdateActionDefinition")
            TransferObjectView outputView = getOutputView(op);
            if (outputView != null) {
                ActionDefinition updateDef = ctx.equivalent(outputView, TRANSFER_OBJECT_VIEW_UPDATE_ACTION_DEFINITION);
                if (updateDef != null) {
                    target.setActionDefinition(updateDef);
                }
            }

            LOG.debug("OperationFormOutputUpdateAction: {}", target.getName());
            return target;
        };
    }

    // ==================== Operation Form Output Cancel Action ====================

    @TransformRule(
        name = OPERATION_FORM_OUTPUT_CANCEL_ACTION,
        description = "Transform ESM OperationForm to UI Action for cancel"
    )
    @Lazy
    @Greedy
    public TransformFunction<OperationForm, Action> operationFormOutputCancelAction() {
        return (source, ctx) -> {
            Action target = ctx.createTarget(Action.class, source, OPERATION_FORM_OUTPUT_CANCEL_ACTION);

            target.setName(EsmVisualElementExtensions.fqName(source) + "::Cancel");

            // Note: ETL does NOT set ownerDataElement for CancelAction

            // Set actionDefinition from output view's CancelActionDefinition
            // ETL: t.actionDefinition = s.getOperationReference().getMember().output.target.view.equivalent("TransferObjectViewCancelActionDefinition")
            Operation op = getOperationMember(source);
            TransferObjectView outputView = getOutputView(op);
            if (outputView != null) {
                ActionDefinition cancelDef = ctx.equivalent(outputView, TRANSFER_OBJECT_VIEW_CANCEL_ACTION_DEFINITION);
                if (cancelDef != null) {
                    target.setActionDefinition(cancelDef);
                }
            }

            LOG.debug("OperationFormOutputCancelAction: {}", target.getName());
            return target;
        };
    }

    // ==================== Operation Form Output Delete Action ====================

    @TransformRule(
        name = OPERATION_FORM_OUTPUT_DELETE_ACTION,
        description = "Transform ESM OperationForm to UI Action for delete"
    )
    @Lazy
    @Greedy
    public TransformFunction<OperationForm, Action> operationFormOutputDeleteAction() {
        return (source, ctx) -> {
            Action target = ctx.createTarget(Action.class, source, OPERATION_FORM_OUTPUT_DELETE_ACTION);

            target.setName(EsmVisualElementExtensions.fqName(source) + "::Delete");

            // Set ownerDataElement
            // ETL: t.ownerDataElement = s.getOperationReference().getMember().mapOperationType(...)
            Operation op = getOperationMember(source);
            TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
            ClassType targetClass = tot != null ? ctx.equivalent(tot, CLASS_TYPE) : null;
            OperationType uiOp = mapOperationType(op, targetClass, source, ctx);
            target.setOwnerDataElement(uiOp);

            // Set actionDefinition from output view's DeleteActionDefinition
            // ETL: t.actionDefinition = s.getOperationReference().getMember().output.target.view.equivalent("TransferObjectViewDeleteActionDefinition")
            TransferObjectView outputView = getOutputView(op);
            if (outputView != null) {
                ActionDefinition deleteDef = ctx.equivalent(outputView, TRANSFER_OBJECT_VIEW_DELETE_ACTION_DEFINITION);
                if (deleteDef != null) {
                    target.setActionDefinition(deleteDef);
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
     * ETL: op.mapOperationType(targetClass, s)
     */
    private OperationType mapOperationType(Operation op, ClassType ownerClass, OperationForm source,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (op == null) {
            return null;
        }

        // Try to get existing OperationType via equivalence first
        OperationType opType = ctx.equivalent(op, OPERATION_TYPE);
        if (opType != null) {
            return opType;
        }

        // Try to find OperationType from ownerClass operations (ensures same instance as what test retrieves)
        if (ownerClass != null) {
            for (OperationType existingOp : ownerClass.getOperations()) {
                if (op.getName().equals(existingOp.getName())) {
                    return existingOp;
                }
            }
        }

        // No inline fallback creation - trust the transformation rules
        return null;
    }

    /**
     * Get the action definition for view context - dispatches based on input type.
     * Mirrors getActionDefinitionForView from operationForm.eol.
     *
     * ETL pattern:
     * - hasInputParameter() && hasSelectorInput(): equivalentDiscriminated("OperationFormMappedInputCallSelectorOpenPageActionDefinition", discriminatorId)
     * - hasInputParameter() && !hasSelectorInput(): equivalentDiscriminated("OperationFormOpenPageUnmappedInputActionDefinition", discriminatorId)
     * - !hasInputParameter(): equivalentDiscriminated("OperationFormViewCallActionDefinition", discriminatorId)
     */
    private ActionDefinition getActionDefinitionForView(OperationForm source, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (EsmOperationFormExtensions.hasInputParameter(source)) {
            if (EsmOperationFormExtensions.hasSelectorInput(source)) {
                return ctx.equivalentDiscriminated(source, hu.blackbelt.judo.meta.ui.OpenOperationInputSelectorActionDefinition.class,
                    "OperationFormMappedInputCallSelectorOpenPageActionDefinition", discriminator);
            } else {
                return ctx.equivalentDiscriminated(source, hu.blackbelt.judo.meta.ui.OpenOperationInputFormActionDefinition.class,
                    "OperationFormOpenPageUnmappedInputActionDefinition", discriminator);
            }
        } else {
            hu.blackbelt.judo.meta.ui.ParameterlessCallOperationActionDefinition actionDef =
                ctx.equivalentDiscriminated(source, hu.blackbelt.judo.meta.ui.ParameterlessCallOperationActionDefinition.class,
                    OPERATION_FORM_VIEW_CALL_ACTION_DEFINITION, discriminator);
            if (actionDef == null) {
                LOG.debug("Skipping OperationFormCallAction - no OperationFormViewCallActionDefinition for: {}",
                    EsmVisualElementExtensions.fqName(source));
            }
            return actionDef;
        }
    }

    /**
     * Create a PageContainer inline when lazy rule lookup fails.
     * The container is added to the Application's containers list to avoid dangling references.
     */
    private PageContainer createPageContainer(OperationForm source, ActorType actorType, String suffix,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, suffix + "PageContainer");
        PageContainer container = ctx.createTarget(PageContainer.class, id);
        container.setName(EsmVisualElementExtensions.fqName(source) + "::" + suffix + "::Container");
        // Set type to VIEW to ensure isTable() returns false
        container.setType(hu.blackbelt.judo.meta.ui.PageContainerType.VIEW);

        // Add to Application's containers to avoid dangling reference
        Application app = ctx.equivalent(actorType, APPLICATION);
        if (app != null) {
            app.getPageContainers().add(container);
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

}
