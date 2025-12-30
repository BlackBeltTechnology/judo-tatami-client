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
        name = "OperationUnmappedInputPageDefinition",
        description = "Transform ESM OperationForm to UI PageDefinition for unmapped input"
    )
    @Greedy
    @Guard(method = "hasFormInput")
    public TransformFunction<OperationForm, PageDefinition> operationUnmappedInputPageDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Operation op = getOperationMember(source);
            TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
            ClassType targetClass = tot != null ? ctx.equivalent(tot, ClassType.class) : null;
            OperationType uiOp = mapOperationType(op, targetClass, source, ctx);

            // Check if dataElement (uiOp.input) exists and is valid - required for PageDefinition
            OperationParameterType inputParam = uiOp != null ? uiOp.getInput() : null;
            if (inputParam == null || inputParam.getTarget() == null || inputParam.eResource() == null) {
                LOG.debug("Skipping OperationUnmappedInputPageDefinition for {} - no valid input parameter type",
                    EsmVisualElementExtensions.fqName(source));
                return null;
            }

            PageDefinition target = ctx.createTarget(PageDefinition.class);

            // Set dataElement to uiOp.input (required, verified above)
            target.setDataElement(uiOp.getInput());

            // Add to application pages
            try {
                Application app = ctx.equivalent(actorType, Application.class);
                if (app != null) {
                    app.getPages().add(target);
                }
            } catch (Exception e) {
                LOG.debug("Could not find Application equivalent for actorType: {}", actorType.getName());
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
            TransferObjectForm inputForm = getInputForm(op);
            PageContainer container = null;
            if (inputForm != null) {
                try {
                    container = ctx.equivalentDiscriminated(inputForm, PageContainer.class,
                        "TransferObjectFormPageContainer", null);
                } catch (Exception e) {
                    LOG.debug("Could not find TransferObjectFormPageContainer equivalent for input form");
                }
            }
            // Create inline container if lookup failed
            if (container == null) {
                container = createPageContainer(source, actorType, "InputForm", ctx);
            }
            target.setContainer(container);

            String id = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationUnmappedInputPageDefinition";
            IdExtensions.setId(target, id);

            // Dialog settings
            target.setOpenInDialog(true);
            if (inputForm != null && inputForm.getDialogSize() != null) {
                target.setDialogSize(EsmDialogSizeExtensions.asUiDialogSize(inputForm.getDialogSize()));
            }

            // Add actions
            try {
                Action backAction = ctx.equivalentDiscriminated(source, Action.class,
                    "OperationUnmappedInputBackAction", null);
                if (backAction != null) {
                    target.getActions().add(backAction);
                }
            } catch (Exception e) {
                LOG.debug("Could not find OperationUnmappedInputBackAction equivalent");
            }

            try {
                Action callAction = ctx.equivalentDiscriminated(source, Action.class,
                    "OperationUnmappedCallOperationAction", null);
                if (callAction != null) {
                    target.getActions().add(callAction);
                }
            } catch (Exception e) {
                LOG.debug("Could not find OperationUnmappedCallOperationAction equivalent");
            }

            try {
                Action getTemplateAction = ctx.equivalentDiscriminated(source, Action.class,
                    "OperationUnmappedGetTemplateAction", null);
                if (getTemplateAction != null) {
                    target.getActions().add(getTemplateAction);
                }
            } catch (Exception e) {
                LOG.debug("Could not find OperationUnmappedGetTemplateAction equivalent");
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

            LOG.debug("OperationUnmappedInputPageDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Operation Unmapped Input Back Action ====================

    @TransformRule(
        name = "OperationUnmappedInputBackAction",
        description = "Transform ESM OperationForm to UI Action for back navigation"
    )
    @Lazy
    public TransformFunction<OperationForm, Action> operationUnmappedInputBackAction() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            // Get actionDefinition FIRST to avoid orphaned Action
            Operation op = getOperationMember(source);
            TransferObjectForm inputForm = getInputForm(op);
            ActionDefinition backDef = null;
            if (inputForm != null) {
                try {
                    backDef = ctx.equivalentDiscriminated(inputForm, ActionDefinition.class,
                        "TransferObjectFormBackActionDefinition", null);
                } catch (Exception e) {
                    LOG.debug("Could not find TransferObjectFormBackActionDefinition equivalent");
                }
            }

            // If no valid actionDefinition, skip creating the Action
            if (backDef == null) {
                LOG.debug("Skipping OperationUnmappedInputBackAction - no valid actionDefinition for: {}", EsmVisualElementExtensions.fqName(source));
                return null;
            }

            Action target = UiFactory.eINSTANCE.createAction();

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationUnmappedInputBackAction");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::Back");

            // Set ownerDataElement
            TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
            ClassType targetClass = tot != null ? ctx.equivalent(tot, ClassType.class) : null;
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
        name = "OperationUnmappedGetTemplateAction",
        description = "Transform ESM OperationForm to UI Action for get template"
    )
    @Lazy
    @Greedy
    public TransformFunction<OperationForm, Action> operationUnmappedGetTemplateAction() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Action target = UiFactory.eINSTANCE.createAction();

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationUnmappedGetTemplateAction");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::OperationUnmappedGetTemplateAction");

            // Set ownerDataElement
            Operation op = getOperationMember(source);
            TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
            ClassType targetClass = tot != null ? ctx.equivalent(tot, ClassType.class) : null;
            OperationType uiOp = mapOperationType(op, targetClass, source, ctx);
            target.setOwnerDataElement(uiOp);

            // Set actionDefinition from input form's GetTemplateActionDefinition
            TransferObjectForm inputForm = getInputForm(op);
            if (inputForm != null) {
                try {
                    ActionDefinition getTemplateDef = ctx.equivalentDiscriminated(inputForm, ActionDefinition.class,
                        "TransferObjectFormGetTemplateActionDefinition", null);
                    if (getTemplateDef != null) {
                        target.setActionDefinition(getTemplateDef);
                    }
                } catch (Exception e) {
                    LOG.debug("Could not find TransferObjectFormGetTemplateActionDefinition equivalent");
                }
            }

            LOG.debug("OperationUnmappedGetTemplateAction: {}", target.getName());
            return target;
        };
    }

    // ==================== Operation Unmapped Call Operation Action ====================

    @TransformRule(
        name = "OperationUnmappedCallOperationAction",
        description = "Transform ESM OperationForm to UI Action for call operation"
    )
    @Lazy
    @Greedy
    public TransformFunction<OperationForm, Action> operationUnmappedCallOperationAction() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Action target = UiFactory.eINSTANCE.createAction();

            String id = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationUnmappedCallOperationAction";
            IdExtensions.setId(target, id);
            target.setName(EsmVisualElementExtensions.fqName(source) + "::OperationUnmappedCallOperationAction");

            // Set ownerDataElement
            Operation op = getOperationMember(source);
            TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
            ClassType targetClass = tot != null ? ctx.equivalent(tot, ClassType.class) : null;
            OperationType uiOp = mapOperationType(op, targetClass, source, ctx);
            target.setOwnerDataElement(uiOp);

            // Get action definition from OperationFormCallActionDefinition with discriminator
            String referrerDiscriminator = getReferrerDiscriminator(source, actorType);
            try {
                ActionDefinition callDef = ctx.equivalentDiscriminated(source, ActionDefinition.class,
                    "OperationFormCallActionDefinition", referrerDiscriminator);
                if (callDef != null) {
                    target.setActionDefinition(callDef);
                }
            } catch (Exception e) {
                LOG.debug("Could not find OperationFormCallActionDefinition equivalent with discriminator: {}", referrerDiscriminator);
            }

            // Set targetPageDefinition if has output parameter
            if (EsmOperationFormExtensions.hasOutputParameter(source)) {
                try {
                    PageDefinition outputPage = ctx.equivalentDiscriminated(source, PageDefinition.class,
                        "OperationOutputPageDefinition", null);
                    if (outputPage != null) {
                        target.setTargetPageDefinition(outputPage);
                        LOG.info("OperationUnmappedCallOperationAction: set targetPageDefinition={} (id={}) for action={}",
                            outputPage.getName(), System.identityHashCode(outputPage), target.getName());
                    }
                } catch (Exception e) {
                    LOG.debug("Could not find OperationOutputPageDefinition equivalent");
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

        // Guard: actorType.getOperations().includes(op) AND hasValidParameterPages() AND hasFormInput()
        return op != null
            && EsmActorTypeExtensions.getOperations(actorType).contains(op)
            && EsmOperationFormExtensions.hasValidParameterPages(source)
            && EsmOperationFormExtensions.hasFormInput(source);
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
}
