package hu.blackbelt.judo.tatami.esm2ui.zeta.transformations.accesspoint;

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

import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField;
import hu.blackbelt.judo.meta.ui.Action;
import hu.blackbelt.judo.meta.ui.ActionDefinition;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.BackActionDefinition;
import hu.blackbelt.judo.meta.ui.CreateActionDefinition;
import hu.blackbelt.judo.meta.ui.GetTemplateActionDefinition;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.OperationType;
import hu.blackbelt.judo.meta.ui.data.RelationType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmAccessExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmClassExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmContainerExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmOperationFormExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmReferenceTypedElementExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmTabularReferenceFieldExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmVisualElementExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.TabularReferenceFieldActionUtils;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.zeta.annotation.Greedy;
import hu.blackbelt.judo.zeta.annotation.Guard;
import hu.blackbelt.judo.zeta.annotation.Lazy;
import hu.blackbelt.judo.zeta.annotation.TransformRule;
import hu.blackbelt.judo.zeta.annotation.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Set;

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.*;

/**
 * Transformation rules for ESM Access to UI PageDefinition (Form).
 *
 * <p>ETL Source: transformations/ui/modules/accesspoint/accessForm.etl</p>
 */
@TransformationContext(
    source = Access.class,
    target = PageDefinition.class
)
public class AccessFormTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(AccessFormTransformations.class);

    public AccessFormTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Access Form Page Definition ====================

    @TransformRule(
        name = ACCESS_FORM_PAGE_DEFINITION,
        description = "Transform ESM Access to UI PageDefinition (Form)"
    )
    @Greedy
    @Guard(method = "accessFormGuard")
    public TransformFunction<Access, PageDefinition> accessFormPageDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            EsmUtils esmUtils = ctx.getAttribute("esmUtils");

            PageDefinition target = ctx.createTarget(PageDefinition.class, source, ACCESS_FORM_PAGE_DEFINITION);

            String id = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/AccessFormPageDefinition";
            target.setName(EsmAccessExtensions.fqName(source) + "::AccessFormPage");

            // Set container from form - ETL: t.container = s.target.form.equivalent("TransferObjectFormPageContainer")
            TransferObjectType targetType = (TransferObjectType) source.getTarget();
            PageContainer container = ctx.equivalent(targetType.getForm(), TRANSFER_OBJECT_FORM_PAGE_CONTAINER);
            target.setContainer(container);

            // Note: No need for formContainerMap - we use ctx.equivalent() to get the PageContainer

            // Set data element - use named equivalent to get Access -> RelationType
            RelationType dataElement = (RelationType) ctx.equivalent(source, ACCESS);
            target.setDataElement(dataElement);

            // Form pages always open in dialog
            target.setOpenInDialog(true);

            // Set dialog size if defined
            if (targetType.getForm() != null && targetType.getForm().getDialogSize() != null) {
                target.setDialogSize(hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmDialogSizeExtensions.asUiDialogSize(targetType.getForm().getDialogSize()));
            }

            // Add to application pages
            Application application = ctx.equivalent(actorType, APPLICATION);
            if (application != null) {
                application.getPages().add(target);
            }

            // Add back action - use ctx.equivalent() to invoke @Lazy rule
            Action backAction = ctx.equivalent(source, ACCESS_FORM_BACK_ACTION);
            if (backAction != null) {
                target.getActions().add(backAction);
            }

            // Add create action - use ctx.equivalent() to invoke @Lazy rule
            Action createAction = ctx.equivalent(source, ACCESS_FORM_CREATE_ACTION);
            if (createAction != null) {
                target.getActions().add(createAction);
            }

            // Add get template action - use ctx.equivalent() to invoke @Lazy rule
            Action getTemplateAction = ctx.equivalent(source, ACCESS_FORM_GET_TEMPLATE_ACTION);
            if (getTemplateAction != null) {
                target.getActions().add(getTemplateAction);
            }

            // Set generate actions hook if defined
            if (targetType.getForm() != null && targetType.getForm().isGenerateActionsHook()) {
                target.setGenerateActionsHook(true);
            }

            // Add operation form actions (for each operationForm in targetForm.getAllOperationForms())
            for (OperationForm operationForm : EsmContainerExtensions.getAllOperationForms(targetType.getForm())) {
                Action operationCallAction = createOperationFormCallAction(operationForm, source, actorType, id, ctx);
                if (operationCallAction != null) {
                    target.getActions().add(operationCallAction);
                }
            }

            // Add tabular reference field actions (for each tabularReferenceField in targetForm.getAllTabularReferenceFields())
            // Note: Form pages only call calculateActions, NOT calculateReferencedRelationTableAndRowActions
            for (TabularReferenceField tabularReferenceField : EsmContainerExtensions.getAllTabularReferenceFields(targetType.getForm())) {
                if (EsmTabularReferenceFieldExtensions.isAvailable(tabularReferenceField)) {
                    List<Action> tabularActions = TabularReferenceFieldActionUtils.calculateActions(
                            tabularReferenceField, dataElement, actorType, id, esmUtils, true, ctx);
                    target.getActions().addAll(tabularActions);
                }
            }

            LOG.debug("AccessFormPageDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Back Action ====================

    @TransformRule(
        name = ACCESS_FORM_BACK_ACTION,
        description = "Transform ESM Access to UI Back Action (Form)"
    )
    @Lazy
    @Greedy
    @Guard(method = "accessFormGuard")
    public TransformFunction<Access, Action> accessFormBackAction() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Action target = ctx.createTarget(Action.class, source, ACCESS_FORM_BACK_ACTION);

            target.setName(EsmAccessExtensions.fqName(source) + "::Back");

            // Set owner data element - use named equivalent for Access
            RelationType ownerDataElement = (RelationType) ctx.equivalent(source, ACCESS);
            target.setOwnerDataElement(ownerDataElement);

            // Set action definition - ETL: s.target.form.equivalent("TransferObjectFormBackActionDefinition")
            TransferObjectType tot = (TransferObjectType) source.getTarget();
            BackActionDefinition actionDef = ctx.equivalent(tot.getForm(), TRANSFER_OBJECT_FORM_BACK_ACTION_DEFINITION);
            target.setActionDefinition(actionDef);

            LOG.debug("AccessFormBackAction: {}", target.getName());
            return target;
        };
    }

    // ==================== Create Action ====================

    @TransformRule(
        name = ACCESS_FORM_CREATE_ACTION,
        description = "Transform ESM Access to UI Create Action (Form)"
    )
    @Lazy
    @Greedy
    @Guard(method = "accessFormGuard")
    public TransformFunction<Access, Action> accessFormCreateAction() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Action target = ctx.createTarget(Action.class, source, ACCESS_FORM_CREATE_ACTION);

            target.setName(EsmAccessExtensions.fqName(source) + "::Create");

            // Set owner data element - use named equivalent for Access
            RelationType ownerDataElement = (RelationType) ctx.equivalent(source, ACCESS);
            target.setOwnerDataElement(ownerDataElement);

            // Set action definition - ETL: s.target.form.equivalent("TransferObjectFormCreateActionDefinition")
            TransferObjectType tot = (TransferObjectType) source.getTarget();
            CreateActionDefinition actionDef = ctx.equivalent(tot.getForm(), TRANSFER_OBJECT_FORM_CREATE_ACTION_DEFINITION);
            target.setActionDefinition(actionDef);

            // Set target page definition (the view page to navigate to after create) - use named lookup
            PageDefinition viewPage = ctx.equivalent(source, ACCESS_VIEW_PAGE_DEFINITION);
            target.setTargetPageDefinition(viewPage);

            LOG.debug("AccessFormCreateAction: {}", target.getName());
            return target;
        };
    }

    // ==================== Get Template Action ====================

    @TransformRule(
        name = ACCESS_FORM_GET_TEMPLATE_ACTION,
        description = "Transform ESM Access to UI GetTemplate Action (Form)"
    )
    @Lazy
    @Greedy
    @Guard(method = "accessFormGuard")
    public TransformFunction<Access, Action> accessFormGetTemplateAction() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Action target = ctx.createTarget(Action.class, source, ACCESS_FORM_GET_TEMPLATE_ACTION);

            target.setName(EsmAccessExtensions.fqName(source) + "::GetTemplate");

            // Set action definition - ETL: s.target.form.equivalent("TransferObjectFormGetTemplateActionDefinition")
            TransferObjectType tot = (TransferObjectType) source.getTarget();
            GetTemplateActionDefinition actionDef = ctx.equivalent(tot.getForm(), TRANSFER_OBJECT_FORM_GET_TEMPLATE_ACTION_DEFINITION);
            target.setActionDefinition(actionDef);

            LOG.debug("AccessFormGetTemplateAction: {}", target.getName());
            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean accessFormGuard(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof Access)) {
            return false;
        }
        Access source = (Access) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        EsmUtils esmUtils = ctx.getAttribute("esmUtils");

        // Check if target has a form defined
        if (!(source.getTarget() instanceof TransferObjectType)) {
            return false;
        }
        TransferObjectType targetType = (TransferObjectType) source.getTarget();
        if (!EsmClassExtensions.isFormDefined(targetType)) {
            return false;
        }

        // Check if access is exposed by the actor type (use pre-computed set from context)
        Set<Object> exposedRelations = ctx.getAttribute("exposedRelations");
        if (exposedRelations == null || !exposedRelations.contains(source)) {
            return false;
        }

        // Check if create is supported
        return EsmReferenceTypedElementExtensions.isCreateSupported(source, esmUtils);
    }

    // ==================== Helper Methods ====================

    private String fqName(Access access) {
        return EsmAccessExtensions.fqName(access);
    }

    // ==================== Action Definition Helpers ====================

    // Note: createFormPageContainer() removed - use ctx.equivalent(form, TRANSFER_OBJECT_FORM_PAGE_CONTAINER) instead
    // Note: createFormFlex() removed - use ctx.equivalent(form, TRANSFER_OBJECT_FORM_VISUAL_ELEMENT) instead

    // ==================== Operation Form Call Action ====================

    /**
     * Create an operation form call action for a form.
     * Mirrors the ETL logic for operation forms.
     */
    private Action createOperationFormCallAction(OperationForm operationForm, Access source, ActorType actorType,
            String discriminator, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // Check action definition first BEFORE creating the Action to avoid orphaned objects
        // ETL: operationForm.getActionDefinitionForView(operationForm.getDiscriminator())
        String operationFormDiscriminator = getOperationFormDiscriminator(operationForm, actorType);
        ActionDefinition actionDef = getActionDefinitionForForm(operationForm, operationFormDiscriminator, ctx);
        if (actionDef == null) {
            LOG.debug("Skipping OperationFormCallAction - no valid action definition for: {}", EsmVisualElementExtensions.fqName(operationForm));
            return null;
        }

        String actionId = ctx.buildSourceBasedId(operationForm, "OperationFormCallAction");
        Action action = ctx.createTarget(Action.class, actionId);
        action.setName(EsmVisualElementExtensions.fqName(operationForm) + "::OperationFormCallAction");

        // Set owner data element (the access) - use named equivalent
        RelationType ownerDataElement = (RelationType) ctx.equivalent(source, ACCESS);
        action.setOwnerDataElement(ownerDataElement);

        // Set action definition
        action.setActionDefinition(actionDef);

        // Set target data element (the mapped OperationType)
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        ClassType classType = ctx.equivalent(tot, CLASS_TYPE);
        Operation op = operationForm.getOperationReference() != null ? operationForm.getOperationReference().getMember() : null;
        if (op != null && classType != null) {
            OperationType opType = mapOperationType(op, classType, operationForm, ctx);
            action.setTargetDataElement(opType);
        }

        LOG.debug("Created OperationFormCallAction for form: {}", action.getName());
        return action;
    }

    /**
     * Get action definition for form - creates appropriate action definition based on input type.
     * Mirrors getActionDefinitionForView from operationForm.eol.
     *
     * ETL pattern:
     * - hasInputParameter() && hasSelectorInput(): equivalentDiscriminated("OperationFormMappedInputCallSelectorOpenPageActionDefinition", discriminatorId)
     * - hasInputParameter() && !hasSelectorInput(): equivalentDiscriminated("OperationFormOpenPageUnmappedInputActionDefinition", discriminatorId)
     * - !hasInputParameter(): equivalentDiscriminated("OperationFormViewCallActionDefinition", discriminatorId)
     */
    private ActionDefinition getActionDefinitionForForm(OperationForm source, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (EsmOperationFormExtensions.hasInputParameter(source)) {
            if (EsmOperationFormExtensions.hasSelectorInput(source)) {
                // Selector input - get OpenOperationInputSelectorActionDefinition via equivalentDiscriminated
                // ETL: ret = self.equivalentDiscriminated("OperationFormMappedInputCallSelectorOpenPageActionDefinition", discriminatorId)
                hu.blackbelt.judo.meta.ui.OpenOperationInputSelectorActionDefinition actionDef =
                    ctx.equivalentDiscriminated(source, hu.blackbelt.judo.meta.ui.OpenOperationInputSelectorActionDefinition.class,
                        "OperationFormMappedInputCallSelectorOpenPageActionDefinition", discriminator);
                return actionDef;
            } else {
                // Form input - get OpenOperationInputFormActionDefinition via equivalentDiscriminated
                // ETL: ret = self.equivalentDiscriminated("OperationFormOpenPageUnmappedInputActionDefinition", discriminatorId)
                hu.blackbelt.judo.meta.ui.OpenOperationInputFormActionDefinition actionDef =
                    ctx.equivalentDiscriminated(source, hu.blackbelt.judo.meta.ui.OpenOperationInputFormActionDefinition.class,
                        "OperationFormOpenPageUnmappedInputActionDefinition", discriminator);
                return actionDef;
            }
        } else {
            // No input - get ParameterlessCallOperationActionDefinition via equivalentDiscriminated
            // ETL: ret = self.equivalentDiscriminated("OperationFormViewCallActionDefinition", discriminatorId)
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
     * Get the operationForm discriminator.
     * Mirrors getDiscriminator() / getOperationFormDiscriminator() from operationForm.eol.
     * Returns: actorType.name + "/(esm/" + operationForm.getId() + ")/OperationForm"
     */
    private String getOperationFormDiscriminator(OperationForm source, ActorType actorType) {
        return actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationForm";
    }

    /**
     * Map operation to OperationType.
     */
    private OperationType mapOperationType(Operation op, ClassType classType, OperationForm operationForm,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (classType == null || classType.getOperations() == null) {
            return null;
        }
        return classType.getOperations().stream()
            .filter(ot -> ot.getName().equals(op.getName()))
            .findFirst()
            .orElse(null);
    }
}
