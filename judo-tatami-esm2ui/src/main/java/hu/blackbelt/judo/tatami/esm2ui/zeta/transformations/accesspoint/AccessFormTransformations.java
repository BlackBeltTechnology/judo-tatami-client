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
import hu.blackbelt.judo.meta.esm.structure.ReferenceTypedElement;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectForm;
import hu.blackbelt.judo.meta.ui.Action;
import hu.blackbelt.judo.meta.ui.UiFactory;
import hu.blackbelt.judo.meta.ui.ActionDefinition;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.BackActionDefinition;
import hu.blackbelt.judo.meta.ui.Button;
import hu.blackbelt.judo.meta.ui.ButtonGroup;
import hu.blackbelt.judo.meta.ui.CreateActionDefinition;
import hu.blackbelt.judo.meta.ui.Flex;
import hu.blackbelt.judo.meta.ui.GetTemplateActionDefinition;
import hu.blackbelt.judo.meta.ui.Icon;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.meta.ui.PageContainerType;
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
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmRelationFeatureExtensions;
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

    private Action createBackAction(Access source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, "BackAction");
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmAccessExtensions.fqName(source) + "::Back");

        RelationType ownerDataElement = (RelationType) ctx.equivalent(source, ACCESS);
        action.setOwnerDataElement(ownerDataElement);

        // Reference shared ActionDefinition from TransferObjectForm
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        BackActionDefinition actionDef = (BackActionDefinition) ctx.equivalent(
            tot.getForm(), TRANSFER_OBJECT_FORM_BACK_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createCreateAction(Access source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, "CreateAction");
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmAccessExtensions.fqName(source) + "::Create");

        RelationType ownerDataElement = (RelationType) ctx.equivalent(source, ACCESS);
        action.setOwnerDataElement(ownerDataElement);

        // Reference shared ActionDefinition from TransferObjectForm
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        CreateActionDefinition actionDef = (CreateActionDefinition) ctx.equivalent(
            tot.getForm(), TRANSFER_OBJECT_FORM_CREATE_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        // Note: targetPageDefinition would link to AccessViewPageDefinition but may not be created yet
        // This is handled by the @Lazy rule if needed

        return action;
    }

    private Action createGetTemplateAction(Access source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, "GetTemplateAction");
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmAccessExtensions.fqName(source) + "::GetTemplate");

        // Reference shared ActionDefinition from TransferObjectForm
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        GetTemplateActionDefinition actionDef = (GetTemplateActionDefinition) ctx.equivalent(
            tot.getForm(), TRANSFER_OBJECT_FORM_GET_TEMPLATE_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        return action;
    }

    // ==================== Action Definition Helpers ====================

    private BackActionDefinition createBackActionDefinition(TransferObjectType tot, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(tot, "BackActionDefinition");
        BackActionDefinition actionDef = ctx.createTarget(BackActionDefinition.class, id);
        actionDef.setName(tot.getName() + "::Form::Back");
        return actionDef;
    }

    private CreateActionDefinition createCreateActionDefinition(TransferObjectType tot, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(tot, "CreateActionDefinition");
        CreateActionDefinition actionDef = ctx.createTarget(CreateActionDefinition.class, id);
        actionDef.setName(tot.getName() + "::Form::Create");

        // ETL: if (s.autoOpenAfterCreate.isDefined()) t.autoOpenAfterCreate = s.autoOpenAfterCreate
        // isDefined() on EBoolean is always true, so always set the value
        if (tot.getForm() != null) {
            actionDef.setAutoOpenAfterCreate(tot.getForm().isAutoOpenAfterCreate());
        }

        return actionDef;
    }

    private GetTemplateActionDefinition createGetTemplateActionDefinition(TransferObjectType tot, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(tot, "GetTemplateActionDefinition");
        GetTemplateActionDefinition actionDef = ctx.createTarget(GetTemplateActionDefinition.class, id);
        actionDef.setName(tot.getName() + "::Form::GetTemplate");
        return actionDef;
    }

    // Note: createFormPageContainer() removed - use ctx.equivalent(form, TRANSFER_OBJECT_FORM_PAGE_CONTAINER) instead
    // Note: createFormFlex() removed - use ctx.equivalent(form, TRANSFER_OBJECT_FORM_VISUAL_ELEMENT) instead

    private ButtonGroup createFormPageActionsButtonGroup(TransferObjectForm form,
            TransferObjectType targetType, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // Use equivalent() to get ButtonGroup from @Lazy rule
        // ETL: form.equivalent("TransferObjectFormButtonGroup")
        ButtonGroup buttonGroup = ctx.equivalent(form, TRANSFER_OBJECT_FORM_BUTTON_GROUP);

        LOG.debug("FormPageActionsButtonGroup: {}", buttonGroup != null ? buttonGroup.getName() : "null");
        return buttonGroup;
    }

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

    // ==================== Tabular Reference Field Actions ====================

    /**
     * Calculate all actions for a tabular reference field.
     * Mirrors calculateActions from tabularReferenceField.eol.
     */
    private List<Action> calculateTabularReferenceFieldActions(TabularReferenceField source, Access access,
            ActorType actorType, String discriminator, EsmUtils esmUtils, boolean isForm,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        java.util.List<Action> actionsToAdd = new java.util.ArrayList<>();

        if (!EsmTabularReferenceFieldExtensions.isAvailable(source)) {
            return actionsToAdd;
        }

        var relationFeature = source.getRelationFeature();
        ReferenceTypedElement relation = relationFeature != null ? relationFeature.getMember() : null;
        if (relation == null) {
            return actionsToAdd;
        }

        // Get target data element
        TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
        if (tot == null) {
            return actionsToAdd;
        }
        ClassType classType = ctx.equivalent(tot, CLASS_TYPE);
        RelationType targetDataElement = mapRelationType(relation, classType, ctx);

        // Get owner data element (the access) - use named equivalent
        RelationType ownerDataElement = (RelationType) ctx.equivalent(access, ACCESS);

        RelationFeature relFeature = relation instanceof RelationFeature ? (RelationFeature) relation : null;

        boolean relationTargetActionsEnabled = !(isForm && !(targetDataElement != null
            && targetDataElement.getMemberType() == hu.blackbelt.judo.meta.ui.data.MemberType.STORED
            && targetDataElement.getRelationKind() == hu.blackbelt.judo.meta.ui.data.RelationKind.AGGREGATION));

        // Handle different tabular reference field types
        if (EsmTabularReferenceFieldExtensions.isButton(source) && !isForm) {
            // Button type actions - not applicable for forms
        } else if (!EsmTabularReferenceFieldExtensions.isButton(source) && relation.getUpper() == 1) {
            // Single-valued link actions
            TransferObjectType linkTargetTot = relation.getTarget() instanceof TransferObjectType ? (TransferObjectType) relation.getTarget() : null;

            if ((relationTargetActionsEnabled && EsmClassExtensions.isViewDefined(linkTargetTot)
                    && (relFeature == null || relFeature.getMemberType() != hu.blackbelt.judo.meta.esm.structure.MemberType.TRANSIENT)
                    && !isForm) || (relFeature != null && EsmRelationFeatureExtensions.isInlineCreateSupported(relFeature, esmUtils))) {
                Action linkViewAction = createTabularReferenceFieldLinkViewAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx);
                if (linkViewAction != null) {
                    actionsToAdd.add(linkViewAction);
                }
            }

            if ((relationTargetActionsEnabled && esmUtils != null && EsmReferenceTypedElementExtensions.isCreateSupported(relation, esmUtils)
                    && linkTargetTot != null && EsmClassExtensions.isViewDefined(linkTargetTot))
                    || (relFeature != null && EsmRelationFeatureExtensions.isInlineCreateSupported(relFeature, esmUtils))) {
                actionsToAdd.add(createTabularReferenceFieldLinkCreateAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
            }

            if (relationTargetActionsEnabled && relFeature != null && EsmRelationFeatureExtensions.isDeleteSupported(relFeature)) {
                actionsToAdd.add(createTabularReferenceFieldLinkDeleteAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
            }

            if (relFeature != null && esmUtils != null && EsmRelationFeatureExtensions.isSetSupported(relFeature, esmUtils)) {
                actionsToAdd.add(createTabularReferenceFieldLinkSetSelectorOpenPageAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
            }

            if ((relFeature != null && esmUtils != null && EsmRelationFeatureExtensions.isUnsetSupported(relFeature, esmUtils))
                    || (relFeature != null && EsmRelationFeatureExtensions.isInlineCreateSupported(relFeature, esmUtils) && isForm)) {
                actionsToAdd.add(createTabularReferenceFieldLinkUnsetAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
            }
        } else if (!EsmTabularReferenceFieldExtensions.isButton(source) && relation.getUpper() == -1) {
            // Multi-valued table actions
            if ((relationTargetActionsEnabled && EsmClassExtensions.isViewDefined((TransferObjectType) relation.getTarget()) && !isForm)
                    || (relFeature != null && EsmRelationFeatureExtensions.isInlineCreateSupported(relFeature, esmUtils))) {
                Action rowViewAction = ctx.equivalentDiscriminated(source, Action.class, TABULAR_REFERENCE_TABLE_ROW_VIEW_ACTION, discriminator);
                if (rowViewAction != null) {
                    rowViewAction.setTargetDataElement(targetDataElement);
                    rowViewAction.setOwnerDataElement(ownerDataElement);
                    // ETL: tabularReferenceTableRowViewAction.targetPageDefinition = self.relationFeature.getMember().equivalent("RelationFeatureView")
                    if (relation instanceof RelationFeature) {
                        PageDefinition viewPage = ctx.equivalent(relation, RELATION_FEATURE_VIEW);
                        rowViewAction.setTargetPageDefinition(viewPage);
                    }
                    actionsToAdd.add(rowViewAction);
                }
            }

            if (!(isForm && (relFeature != null && relFeature.getRelationKind() == hu.blackbelt.judo.meta.esm.structure.RelationKind.ASSOCIATION))) {
                addDiscriminatedTableAction(actionsToAdd, source, TABULAR_REFERENCE_TABLE_FILTER_ACTION, discriminator, targetDataElement, ownerDataElement, ctx);
            }

            // Create action (OpenCreateForm or InlineCreate)
            TransferObjectType targetTot = relation.getTarget() instanceof TransferObjectType ? (TransferObjectType) relation.getTarget() : null;
            if (targetTot != null && EsmClassExtensions.isFormDefined(targetTot)
                    && ((relationTargetActionsEnabled && esmUtils != null && EsmReferenceTypedElementExtensions.isCreateSupported(relation, esmUtils))
                        || (relFeature != null && EsmRelationFeatureExtensions.isInlineCreateSupported(relFeature, esmUtils)))) {
                if (source.isIsInlineEditable()) {
                    addDiscriminatedTableAction(actionsToAdd, source, TABULAR_REFERENCE_TABLE_INLINE_CREATE_ROW_ACTION, discriminator, targetDataElement, ownerDataElement, ctx);
                } else {
                    addDiscriminatedTableAction(actionsToAdd, source, TABULAR_REFERENCE_TABLE_CREATE_ACTION, discriminator, targetDataElement, ownerDataElement, ctx);
                }
            }

            if (relFeature != null && esmUtils != null && EsmRelationFeatureExtensions.isAddSupported(relFeature, esmUtils)) {
                addDiscriminatedTableAction(actionsToAdd, source, TABULAR_REFERENCE_TABLE_ADD_SELECTOR_OPEN_PAGE_ACTION, discriminator, targetDataElement, ownerDataElement, ctx);
            }

            if (relationTargetActionsEnabled && relFeature != null && esmUtils != null
                    && (EsmRelationFeatureExtensions.isSetSupported(relFeature, esmUtils) || EsmRelationFeatureExtensions.isInlineCreateSupported(relFeature, esmUtils))) {
                addDiscriminatedTableAction(actionsToAdd, source, TABULAR_REFERENCE_TABLE_CLEAR_ACTION, discriminator, targetDataElement, ownerDataElement, ctx);
            }

            if (relationTargetActionsEnabled && relFeature != null && EsmRelationFeatureExtensions.isDeleteSupported(relFeature)) {
                addDiscriminatedTableAction(actionsToAdd, source, TABULAR_REFERENCE_TABLE_ROW_DELETE_ACTION, discriminator, targetDataElement, ownerDataElement, ctx);
                addDiscriminatedTableAction(actionsToAdd, source, TABULAR_REFERENCE_TABLE_BULK_DELETE_ACTION, discriminator, targetDataElement, ownerDataElement, ctx);
            }

            if ((relFeature != null && esmUtils != null && EsmRelationFeatureExtensions.isRemoveSupported(relFeature, esmUtils))
                    || (relFeature != null && EsmRelationFeatureExtensions.isInlineCreateSupported(relFeature, esmUtils) && isForm)) {
                addDiscriminatedTableAction(actionsToAdd, source, TABULAR_REFERENCE_TABLE_ROW_REMOVE_ACTION, discriminator, targetDataElement, ownerDataElement, ctx);
                addDiscriminatedTableAction(actionsToAdd, source, TABULAR_REFERENCE_TABLE_BULK_REMOVE_ACTION, discriminator, targetDataElement, ownerDataElement, ctx);
            }
        }

        return actionsToAdd;
    }

    /**
     * Map relation to RelationType.
     * Matches ETL behavior: first looks up by name in classType.relations,
     * then falls back to ctx.equivalent if not found.
     */
    private RelationType mapRelationType(ReferenceTypedElement relation, ClassType classType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (classType == null || classType.getRelations() == null) {
            try {
                // Use named equivalent based on type
                if (relation instanceof hu.blackbelt.judo.meta.esm.accesspoint.Access) {
                    return (RelationType) ctx.equivalent(relation, ACCESS);
                } else {
                    return (RelationType) ctx.equivalent(relation, RELATION_TYPE);
                }
            } catch (Exception e) {
                return null;
            }
        }
        RelationType found = classType.getRelations().stream()
            .filter(rt -> rt.getName().equals(relation.getName()))
            .findFirst()
            .orElse(null);

        if (found == null) {
            try {
                // Use named equivalent based on type
                if (relation instanceof hu.blackbelt.judo.meta.esm.accesspoint.Access) {
                    found = (RelationType) ctx.equivalent(relation, ACCESS);
                } else {
                    found = (RelationType) ctx.equivalent(relation, RELATION_TYPE);
                }
            } catch (Exception e) {
                // Ignore
            }
        }
        return found;
    }

    // ==================== Tabular Reference Field Action Helpers ====================

    private Action createTabularReferenceFieldLinkViewAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // ETL: var tabularReferenceFieldLinkViewAction = self.equivalentDiscriminated("TabularReferenceFieldLinkViewAction", discriminator);
        // Using equivalentDiscriminated matches ETL's cloning semantics for recursive calls.
        Action action = ctx.equivalentDiscriminated(source, Action.class,
                TABULAR_REFERENCE_FIELD_LINK_VIEW_ACTION, discriminator);
        if (action != null) {
            action.setTargetDataElement(targetDataElement);
            action.setOwnerDataElement(ownerDataElement);
        }
        return action;
    }

    private Action createTabularReferenceFieldLinkDeleteAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, "TabularReferenceFieldLinkDeleteAction");
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkDeleteAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceFieldLinkDeleteActionDefinition")
        hu.blackbelt.judo.meta.ui.RowDeleteActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_DELETE_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceFieldLinkAutocompleteSetAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, "TabularReferenceFieldLinkAutocompleteSetAction");
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkAutocompleteSetAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceFieldLinkAutocompleteSetActionDefinition")
        hu.blackbelt.judo.meta.ui.AutocompleteSetActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_AUTOCOMPLETE_SET_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceFieldLinkAutocompleteRangeAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, "TabularReferenceFieldLinkAutocompleteRangeAction");
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkAutocompleteRangeAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceFieldLinkAutocompleteRangeActionDefinition")
        hu.blackbelt.judo.meta.ui.AutocompleteRangeActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_AUTOCOMPLETE_RANGE_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceFieldLinkSetSelectorOpenPageAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, "TabularReferenceFieldLinkSetSelectorOpenPageAction");
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkSetSelectorOpenPageAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceFieldLinkSetSelectorOpenPageActionDefinition")
        hu.blackbelt.judo.meta.ui.OpenSelectorActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_OPEN_PAGE_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        // ETL: t.targetPageDefinition = s.equivalent("TabularReferenceFieldLinkSetSelectorPageDefinition")
        PageDefinition selectorPage = ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_PAGE_DEFINITION);
        if (selectorPage != null) {
            action.setTargetPageDefinition(selectorPage);
        }

        return action;
    }

    private Action createTabularReferenceFieldLinkUnsetAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, "TabularReferenceFieldLinkUnsetAction");
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkUnsetAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceFieldLinkUnsetActionDefinition")
        hu.blackbelt.judo.meta.ui.UnsetActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_UNSET_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceFieldLinkCreateAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, "TabularReferenceFieldLinkCreateAction");
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkCreateAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceFieldLinkCreateOpenActionDefinition")
        hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_CREATE_OPEN_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        return action;
    }

    private void addDiscriminatedTableAction(List<Action> actionsToAdd, TabularReferenceField source,
            String ruleName, String discriminator, RelationType targetDataElement, RelationType ownerDataElement,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.equivalentDiscriminated(source, Action.class, ruleName, discriminator);
        if (action != null) {
            action.setTargetDataElement(targetDataElement);
            action.setOwnerDataElement(ownerDataElement);
            actionsToAdd.add(action);
        }
    }

    private Action createTabularReferenceTableRowViewAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, "TabularReferenceTableRowViewAction");
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableRowViewAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceTableRowViewActionDefinition")
        hu.blackbelt.judo.meta.ui.OpenPageActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_ROW_VIEW_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        // ETL: t.targetPageDefinition = s.relationFeature.getMember().equivalent("RelationFeatureView")
        if (relation != null) {
            PageDefinition viewPage = ctx.equivalent(relation, RELATION_FEATURE_VIEW);
            if (viewPage != null) {
                action.setTargetPageDefinition(viewPage);
            }
        }

        return action;
    }

    private Action createTabularReferenceTableFilterAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, "TabularReferenceTableFilterAction");
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableFilterAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceTableFilterActionDefinition")
        hu.blackbelt.judo.meta.ui.FilterActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_FILTER_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceTableAddSelectorOpenPageAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, "TabularReferenceTableAddSelectorOpenPageAction");
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableAddSelectorOpenPageAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceTableOpenAddSelectorActionDefinition")
        hu.blackbelt.judo.meta.ui.OpenSelectorActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_OPEN_ADD_SELECTOR_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        // ETL: t.targetPageDefinition = s.equivalent("TabularReferenceFieldTableAddSelectorPageDefinition")
        PageDefinition selectorPage = ctx.equivalent(source, TABULAR_REFERENCE_FIELD_TABLE_ADD_SELECTOR_PAGE_DEFINITION);
        if (selectorPage != null) {
            action.setTargetPageDefinition(selectorPage);
        }

        return action;
    }

    private Action createTabularReferenceTableClearAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, "TabularReferenceTableClearAction");
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableClearAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceTableClearActionDefinition")
        hu.blackbelt.judo.meta.ui.ClearActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_CLEAR_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceTableRowDeleteAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, "TabularReferenceTableRowDeleteAction");
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableRowDeleteAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceTableRowDeleteActionDefinition")
        hu.blackbelt.judo.meta.ui.RowDeleteActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_ROW_DELETE_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceTableBulkDeleteAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, "TabularReferenceTableBulkDeleteAction");
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableBulkDeleteAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceTableBulkDeleteActionDefinition")
        hu.blackbelt.judo.meta.ui.BulkDeleteActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_BULK_DELETE_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceTableRowRemoveAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, "TabularReferenceTableRowRemoveAction");
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableRowRemoveAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceTableRowRemoveActionDefinition")
        hu.blackbelt.judo.meta.ui.RemoveActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_ROW_REMOVE_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceTableBulkRemoveAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, "TabularReferenceTableBulkRemoveAction");
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableBulkRemoveAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceTableBulkRemoveActionDefinition")
        hu.blackbelt.judo.meta.ui.BulkRemoveActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_BULK_REMOVE_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceTableCreateAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, "TabularReferenceTableCreateAction");
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableCreateAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceTableOpenCreateFormActionDefinition")
        hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_OPEN_CREATE_FORM_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        // ETL: t.targetPageDefinition = s.relationFeature.getMember().equivalent("RelationFeatureForm")
        if (relation != null) {
            PageDefinition formPage = ctx.equivalent(relation, RELATION_FEATURE_FORM);
            if (formPage != null) {
                action.setTargetPageDefinition(formPage);
            }
        }

        return action;
    }

    private Action createTabularReferenceTableInlineCreateRowAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, "TabularReferenceTableInlineCreateRowAction");
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableInlineCreateRowAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceTableInlineCreateRowActionDefinition")
        hu.blackbelt.judo.meta.ui.InlineCreateRowActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_INLINE_CREATE_ROW_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        return action;
    }
}
