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
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectForm;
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
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmDialogSizeExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmOperationFormExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmTabularReferenceFieldExtensions;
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
 * Transformation rules for ESM OperationForm input pages.
 *
 * <p>ETL Source: transformations/ui/modules/ui/operationFormInput.etl</p>
 */
@TransformationContext(
    source = OperationForm.class,
    target = PageDefinition.class
)
public class OperationFormInputTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(OperationFormInputTransformations.class);

    public OperationFormInputTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Operation Unmapped Input Page Definition ====================

    @TransformRule(
        name = OPERATION_UNMAPPED_INPUT_PAGE_DEFINITION,
        description = "Transform ESM OperationForm to UI PageDefinition for unmapped input"
    )
    @Greedy
    @Guard(method = "hasFormInput")
    public TransformFunction<OperationForm, PageDefinition> operationUnmappedInputPageDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Operation op = getOperationMember(source);
            TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
            ClassType targetClass = tot != null ? ctx.equivalent(tot, CLASS_TYPE) : null;
            OperationType uiOp = mapOperationType(op, targetClass, source, ctx);

            // ETL equivalent: t.dataElement = uiOp.input; (no null checks)
            // OperationParameterType is created lazily when needed
            OperationParameterType inputParam = uiOp != null ? uiOp.getInput() : null;

            PageDefinition target = ctx.createTarget(PageDefinition.class);

            // Set dataElement to uiOp.input (matches ETL: t.dataElement = uiOp.input;)
            target.setDataElement(inputParam);

            // Add to application pages
            // ETL: actorType.equivalent("Application").pages.add(t)
            Application app = ctx.equivalent(actorType, APPLICATION);
            if (app != null) {
                app.getPages().add(target);
            }

            // Set name based on containerIsRelation
            EObject root = getRoot(source);
            if (containerIsRelation(source)) {
                TabularReferenceField rootRelation = getRootRelation(source);
                String relationName = rootRelation != null ? rootRelation.getName() : "";
                target.setName(EsmVisualElementExtensions.fqName((VisualElement) root) + "::" + relationName + "::" + anchor(op.getName(), "Input::Form"));
            } else {
                target.setName(EsmVisualElementExtensions.fqName((VisualElement) root) + "::" + anchor(op.getName(), "Input::Form"));
            }

            // Set container from op.input.target.form
            // ETL: t.container = op.input.target.form.equivalent("TransferObjectFormPageContainer")
            TransferObjectForm inputForm = getInputForm(op);
            PageContainer container = null;
            if (inputForm != null) {
                container = ctx.equivalent(inputForm, TRANSFER_OBJECT_FORM_PAGE_CONTAINER);
            }
            // Create inline container if lookup failed
            if (container == null) {
                container = createPageContainer(source, actorType, "InputForm", ctx);
            }
            target.setContainer(container);

            String id = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationUnmappedInputPageDefinition";

            // Dialog settings
            target.setOpenInDialog(true);
            if (inputForm != null && inputForm.getDialogSize() != null) {
                target.setDialogSize(EsmDialogSizeExtensions.asUiDialogSize(inputForm.getDialogSize()));
            }

            // Add actions
            // ETL: t.actions.add(s.equivalent("OperationUnmappedInputBackAction"))
            Action backAction = ctx.equivalent(source, OPERATION_UNMAPPED_INPUT_BACK_ACTION);
            if (backAction != null) {
                target.getActions().add(backAction);
            }

            // ETL: t.actions.add(s.equivalent("OperationUnmappedCallOperationAction"))
            Action callAction = ctx.equivalent(source, OPERATION_UNMAPPED_CALL_OPERATION_ACTION);
            if (callAction != null) {
                target.getActions().add(callAction);
            }

            // ETL: t.actions.add(s.equivalent("OperationUnmappedGetTemplateAction"))
            Action getTemplateAction = ctx.equivalent(source, OPERATION_UNMAPPED_GET_TEMPLATE_ACTION);
            if (getTemplateAction != null) {
                target.getActions().add(getTemplateAction);
            }

            // Add tabular reference field actions
            // Mirrors ETL: t.actions.addAll(tabularReferenceField.calculateActions(id, uiOp, true))
            // Note: Input pages (Form-like) only call calculateActions, NOT calculateReferencedRelationTableAndRowActions
            hu.blackbelt.judo.meta.esm.runtime.EsmUtils esmUtils = ctx.getAttribute("esmUtils");
            if (inputForm != null) {
                for (TabularReferenceField tabularReferenceField : EsmContainerExtensions.getAllTabularReferenceFields(inputForm)) {
                    if (EsmTabularReferenceFieldExtensions.isAvailable(tabularReferenceField)) {
                        List<Action> tabularActions = TabularReferenceFieldActionUtils.calculateActions(
                                tabularReferenceField, uiOp, actorType, id, esmUtils, true, ctx);
                        target.getActions().addAll(tabularActions);
                    }
                }
            }

            // Set generateActionsHook if form has it set
            if (inputForm != null && inputForm.isGenerateActionsHook()) {
                target.setGenerateActionsHook(true);
            }

            LOG.info("CREATED OperationUnmappedInputPageDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Operation Unmapped Input Back Action ====================

    @TransformRule(
        name = OPERATION_UNMAPPED_INPUT_BACK_ACTION,
        description = "Transform ESM OperationForm to UI Action for back navigation"
    )
    @Lazy
    @Greedy
    public TransformFunction<OperationForm, Action> operationUnmappedInputBackAction() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            // Get actionDefinition FIRST to avoid orphaned Action
            // ETL: t.actionDefinition = s.getOperationReference().getMember().input.target.form.equivalent("TransferObjectFormBackActionDefinition")
            Operation op = getOperationMember(source);
            TransferObjectForm inputForm = getInputForm(op);
            ActionDefinition backDef = null;
            if (inputForm != null) {
                backDef = ctx.equivalent(inputForm, TRANSFER_OBJECT_FORM_BACK_ACTION_DEFINITION);
            }

            // If no valid actionDefinition, skip creating the Action
            if (backDef == null) {
                LOG.debug("Skipping OperationUnmappedInputBackAction - no valid actionDefinition for: {}", EsmVisualElementExtensions.fqName(source));
                return null;
            }

            Action target = ctx.createTarget(Action.class);

            target.setName(EsmVisualElementExtensions.fqName(source) + "::Back");

            // Set ownerDataElement
            TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
            ClassType targetClass = tot != null ? ctx.equivalent(tot, CLASS_TYPE) : null;
            OperationType uiOp = mapOperationType(op, targetClass, source, ctx);
            target.setOwnerDataElement(uiOp);

            // Set actionDefinition
            target.setActionDefinition(backDef);

            LOG.debug("OperationUnmappedInputBackAction: {}", target.getName());
            return target;
        };
    }

    // ==================== Operation Unmapped Get Template Action ====================

    @TransformRule(
        name = OPERATION_UNMAPPED_GET_TEMPLATE_ACTION,
        description = "Transform ESM OperationForm to UI Action for get template"
    )
    @Lazy
    @Greedy
    public TransformFunction<OperationForm, Action> operationUnmappedGetTemplateAction() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Action target = ctx.createTarget(Action.class);

            target.setName(EsmVisualElementExtensions.fqName(source) + "::OperationUnmappedGetTemplateAction");

            // Set ownerDataElement
            Operation op = getOperationMember(source);
            TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
            ClassType targetClass = tot != null ? ctx.equivalent(tot, CLASS_TYPE) : null;
            OperationType uiOp = mapOperationType(op, targetClass, source, ctx);
            target.setOwnerDataElement(uiOp);

            // Set actionDefinition from input form's GetTemplateActionDefinition
            // ETL: t.actionDefinition = op.input.target.form.equivalent("TransferObjectFormGetTemplateActionDefinition")
            TransferObjectForm inputForm = getInputForm(op);
            if (inputForm != null) {
                ActionDefinition getTemplateDef = ctx.equivalent(inputForm, TRANSFER_OBJECT_FORM_GET_TEMPLATE_ACTION_DEFINITION);
                if (getTemplateDef != null) {
                    target.setActionDefinition(getTemplateDef);
                }
            }

            LOG.debug("OperationUnmappedGetTemplateAction: {}", target.getName());
            return target;
        };
    }

    // ==================== Operation Unmapped Call Operation Action ====================

    @TransformRule(
        name = OPERATION_UNMAPPED_CALL_OPERATION_ACTION,
        description = "Transform ESM OperationForm to UI Action for call operation"
    )
    @Lazy
    @Greedy
    public TransformFunction<OperationForm, Action> operationUnmappedCallOperationAction() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Action target = ctx.createTarget(Action.class);

            String id = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationUnmappedCallOperationAction";
            target.setName(EsmVisualElementExtensions.fqName(source) + "::OperationUnmappedCallOperationAction");

            // Set ownerDataElement
            Operation op = getOperationMember(source);
            TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
            ClassType targetClass = tot != null ? ctx.equivalent(tot, CLASS_TYPE) : null;
            OperationType uiOp = mapOperationType(op, targetClass, source, ctx);
            target.setOwnerDataElement(uiOp);

            // Get action definition from OperationFormCallActionDefinition with discriminator
            // ETL: var operationCallActionDefinition = s.equivalentDiscriminated("OperationFormCallActionDefinition", s.getReferrerDiscriminator())
            String referrerDiscriminator = getReferrerDiscriminator(source, actorType);
            ActionDefinition callDef = ctx.equivalentDiscriminated(source, ActionDefinition.class,
                OPERATION_FORM_CALL_ACTION_DEFINITION, referrerDiscriminator);
            if (callDef != null) {
                target.setActionDefinition(callDef);
            }

            // Set targetPageDefinition if has output parameter
            // ETL: if (s.hasOutputParameter()) { t.targetPageDefinition = s.equivalent("OperationOutputPageDefinition") }
            if (EsmOperationFormExtensions.hasOutputParameter(source)) {
                PageDefinition outputPage = ctx.equivalent(source, OPERATION_OUTPUT_PAGE_DEFINITION);
                if (outputPage != null) {
                    target.setTargetPageDefinition(outputPage);
                    LOG.info("OperationUnmappedCallOperationAction: set targetPageDefinition={} (id={}) for action={}",
                        outputPage.getName(), System.identityHashCode(outputPage), target.getName());
                }
            }

            LOG.info("OperationUnmappedCallOperationAction: {} actionDef={}", target.getName(),
                target.getActionDefinition() != null ? target.getActionDefinition().getName() : "null");
            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean hasFormInput(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof OperationForm)) {
            return false;
        }
        OperationForm source = (OperationForm) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        Operation op = getOperationMember(source);

        // Debug: trace guard evaluation for all OperationForms
        String sourceFqName = EsmVisualElementExtensions.fqName(source);
        boolean opExists = op != null;
        boolean opInActorType = opExists && EsmActorTypeExtensions.getOperations(actorType).contains(op);
        boolean validPages = EsmOperationFormExtensions.hasValidParameterPages(source);
        boolean hasFormInputFlag = EsmOperationFormExtensions.hasFormInput(source);
        boolean result = opExists && opInActorType && validPages && hasFormInputFlag;

        if (!result) {
            LOG.info("hasFormInput GUARD FAILED for {}: op={}, opInActorType={}, validPages={}, hasFormInput={}",
                sourceFqName, opExists, opInActorType, validPages, hasFormInputFlag);
        } else {
            LOG.info("hasFormInput GUARD PASSED for {}", sourceFqName);
        }

        return result;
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
     * Get the input form from operation.
     */
    private TransferObjectForm getInputForm(Operation op) {
        if (op != null && op.getInput() != null && op.getInput().getTarget() != null) {
            if (op.getInput().getTarget() instanceof TransferObjectType) {
                TransferObjectType inputTot = (TransferObjectType) op.getInput().getTarget();
                return inputTot.getForm();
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
     * Check if container is a TabularReferenceField.
     * Mirrors containerIsRelation() from namedElement.eol
     */
    private boolean containerIsRelation(EObject self) {
        if (self.eContainer() instanceof TabularReferenceField) {
            return true;
        } else if (self.eContainer() != null) {
            return containerIsRelation(self.eContainer());
        }
        return false;
    }

    /**
     * Get the root TabularReferenceField container.
     * Mirrors getRootRelation() from namedElement.eol
     */
    private TabularReferenceField getRootRelation(EObject self) {
        if (self.eContainer() instanceof TabularReferenceField) {
            return (TabularReferenceField) self.eContainer();
        } else if (self.eContainer() != null) {
            return getRootRelation(self.eContainer());
        }
        return null;
    }

    /**
     * Get referrer discriminator for operation form call action.
     * Mirrors getReferrerDiscriminator() from operationForm.eol
     */
    private String getReferrerDiscriminator(OperationForm source, ActorType actorType) {
        Operation op = getOperationMember(source);
        TransferObjectForm form = getInputForm(op);
        if (form != null) {
            return actorType.getName() + "/(esm/" + IdExtensions.getId(form) + ")/TransferObjectForm";
        }
        return null;
    }

    /**
     * Create anchor string with suffix.
     */
    private String anchor(String name, String suffix) {
        return name + "::" + suffix;
    }

    /**
     * Map ESM Operation to UI OperationType.
     * ETL: op.mapOperationType(targetClass, s)
     */
    private OperationType mapOperationType(Operation op, ClassType ownerClass, OperationForm source,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (op == null) {
            return null;
        }

        // Try to get existing OperationType via equivalence
        OperationType opType = ctx.equivalent(op, OPERATION_TYPE);
        if (opType != null) {
            return opType;
        }

        // Create new OperationType inline if needed
        opType = ctx.createTarget(OperationType.class);
        opType.setName(op.getName());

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
        PageContainer container = ctx.createTarget(PageContainer.class);
        String id = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/" + suffix + "PageContainer";
        container.setName(EsmVisualElementExtensions.fqName(source) + "::" + suffix + "::Container");

        // Add to Application's containers to avoid dangling reference
        Application app = ctx.equivalent(actorType, APPLICATION);
        if (app != null) {
            app.getPageContainers().add(container);
        }

        LOG.debug("Created inline PageContainer: {}", container.getName());
        return container;
    }
}
