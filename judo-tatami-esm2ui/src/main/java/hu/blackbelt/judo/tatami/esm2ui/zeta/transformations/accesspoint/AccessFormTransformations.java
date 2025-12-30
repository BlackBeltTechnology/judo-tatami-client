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
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmActorTypeExtensions;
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

            PageDefinition target = ctx.createTarget(PageDefinition.class);

            String id = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/AccessFormPageDefinition";
            IdExtensions.setId(target, id);
            target.setName(EsmAccessExtensions.fqName(source) + "::AccessFormPage");

            // Set container from form - create inline
            TransferObjectType targetType = (TransferObjectType) source.getTarget();
            PageContainer container = createFormPageContainer(targetType, actorType, ctx);
            target.setContainer(container);

            // Store form -> PageContainer mapping in context for child transformations
            @SuppressWarnings("unchecked")
            java.util.Map<Object, PageContainer> formContainerMap = ctx.getAttribute("formContainerMap");
            if (formContainerMap == null) {
                formContainerMap = new java.util.HashMap<>();
                ctx.setAttribute("formContainerMap", formContainerMap);
            }
            formContainerMap.put(targetType.getForm(), container);

            // Add ActionGroup-based ButtonGroups to the container
            // (triggered here to ensure formContainerMap is populated first)
            if (targetType.getForm() != null) {
                for (hu.blackbelt.judo.meta.esm.ui.VisualElement component : targetType.getForm().getComponents()) {
                    if (component instanceof hu.blackbelt.judo.meta.esm.ui.ActionGroup) {
                        hu.blackbelt.judo.meta.esm.ui.ActionGroup actionGroup =
                            (hu.blackbelt.judo.meta.esm.ui.ActionGroup) component;
                        if (actionGroup.getActionContainer() == targetType.getForm()) {
                            // Trigger ButtonGroup transformation
                            hu.blackbelt.judo.meta.ui.ButtonGroup buttonGroup = ctx.equivalent(actionGroup,
                                hu.blackbelt.judo.meta.ui.ButtonGroup.class);
                            if (buttonGroup != null && !container.getActionButtonGroups().contains(buttonGroup)) {
                                container.getActionButtonGroups().add(buttonGroup);
                            }
                        }
                    }
                }
            }

            // Set data element
            RelationType dataElement = ctx.equivalent(source, RelationType.class);
            if (dataElement == null) {
                dataElement = createRelationType(source, actorType, ctx);
            }
            target.setDataElement(dataElement);

            // Form pages always open in dialog
            target.setOpenInDialog(true);

            // Set dialog size if defined
            if (targetType.getForm() != null && targetType.getForm().getDialogSize() != null) {
                target.setDialogSize(hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmDialogSizeExtensions.asUiDialogSize(targetType.getForm().getDialogSize()));
            }

            // Add to application pages
            Application application = ctx.equivalent(actorType, Application.class);
            if (application != null) {
                application.getPages().add(target);
            }

            // Add back action
            Action backAction = createBackAction(source, actorType, ctx);
            target.getActions().add(backAction);

            // Add create action
            Action createAction = createCreateAction(source, actorType, ctx);
            target.getActions().add(createAction);

            // Add get template action
            Action getTemplateAction = createGetTemplateAction(source, actorType, ctx);
            target.getActions().add(getTemplateAction);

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

            Action target = UiFactory.eINSTANCE.createAction();

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/AccessFormBackAction");
            target.setName(EsmAccessExtensions.fqName(source) + "::Back");

            // Set owner data element
            RelationType ownerDataElement = ctx.equivalent(source, RelationType.class);
            target.setOwnerDataElement(ownerDataElement);

            // Set action definition
            TransferObjectType tot = (TransferObjectType) source.getTarget();
            BackActionDefinition actionDef = ctx.equivalent(tot.getForm(), BackActionDefinition.class);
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

            Action target = UiFactory.eINSTANCE.createAction();

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/AccessFormCreateAction");
            target.setName(EsmAccessExtensions.fqName(source) + "::Create");

            // Set owner data element
            RelationType ownerDataElement = ctx.equivalent(source, RelationType.class);
            target.setOwnerDataElement(ownerDataElement);

            // Set action definition
            TransferObjectType tot = (TransferObjectType) source.getTarget();
            CreateActionDefinition actionDef = ctx.equivalent(tot.getForm(), CreateActionDefinition.class);
            target.setActionDefinition(actionDef);

            // Set target page definition (the view page to navigate to after create)
            PageDefinition viewPage = ctx.equivalent(source, PageDefinition.class);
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

            Action target = UiFactory.eINSTANCE.createAction();

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/AccessFormGetTemplateAction");
            target.setName(EsmAccessExtensions.fqName(source) + "::GetTemplate");

            // Set action definition
            TransferObjectType tot = (TransferObjectType) source.getTarget();
            GetTemplateActionDefinition actionDef = ctx.equivalent(tot.getForm(), GetTemplateActionDefinition.class);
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

        // Check if access is exposed by the actor type
        if (!EsmActorTypeExtensions.getExposedRelations(actorType).contains(source)) {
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
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/AccessFormBackAction");
        action.setName(EsmAccessExtensions.fqName(source) + "::Back");

        RelationType ownerDataElement = ctx.equivalent(source, RelationType.class);
        action.setOwnerDataElement(ownerDataElement);

        // Create action definition inline
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        BackActionDefinition actionDef = createBackActionDefinition(tot, actorType, ctx);
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createCreateAction(Access source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/AccessFormCreateAction");
        action.setName(EsmAccessExtensions.fqName(source) + "::Create");

        RelationType ownerDataElement = ctx.equivalent(source, RelationType.class);
        action.setOwnerDataElement(ownerDataElement);

        // Create action definition inline
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        CreateActionDefinition actionDef = createCreateActionDefinition(tot, actorType, ctx);
        action.setActionDefinition(actionDef);

        // Note: targetPageDefinition would link to AccessViewPageDefinition but may not be created yet
        // This is handled by the @Lazy rule if needed

        return action;
    }

    private Action createGetTemplateAction(Access source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/AccessFormGetTemplateAction");
        action.setName(EsmAccessExtensions.fqName(source) + "::GetTemplate");

        // Create action definition inline
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        GetTemplateActionDefinition actionDef = createGetTemplateActionDefinition(tot, actorType, ctx);
        action.setActionDefinition(actionDef);

        return action;
    }

    // ==================== Action Definition Helpers ====================

    private BackActionDefinition createBackActionDefinition(TransferObjectType tot, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        BackActionDefinition actionDef = ctx.createTarget(BackActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(tot.getForm()) + ")/TransferObjectFormBackActionDefinition");
        actionDef.setName(tot.getName() + "::Form::Back");
        return actionDef;
    }

    private CreateActionDefinition createCreateActionDefinition(TransferObjectType tot, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        CreateActionDefinition actionDef = ctx.createTarget(CreateActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(tot.getForm()) + ")/TransferObjectFormCreateActionDefinition");
        actionDef.setName(tot.getName() + "::Form::Create");

        // Set autoOpenAfterCreate if defined on the form
        if (tot.getForm() != null && tot.getForm().isAutoOpenAfterCreate()) {
            actionDef.setAutoOpenAfterCreate(true);
        }

        return actionDef;
    }

    private GetTemplateActionDefinition createGetTemplateActionDefinition(TransferObjectType tot, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        GetTemplateActionDefinition actionDef = ctx.createTarget(GetTemplateActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(tot.getForm()) + ")/TransferObjectFormGetTemplateActionDefinition");
        actionDef.setName(tot.getName() + "::Form::GetTemplate");
        return actionDef;
    }

    private RelationType createRelationType(Access source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        RelationType relationType = ctx.createTarget(RelationType.class);

        IdExtensions.setId(relationType, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/Access");
        relationType.setName(source.getName());
        relationType.setIsCollection(source.getUpper() == -1);
        relationType.setIsAccess(true);
        relationType.setMemberType(hu.blackbelt.judo.meta.ui.data.MemberType.ACCESS);
        relationType.setRelationKind(hu.blackbelt.judo.meta.ui.data.RelationKind.STATIC);

        // Set target class type
        ClassType targetClassType = ctx.equivalent(source.getTarget(), ClassType.class);
        relationType.setTarget(targetClassType);

        // Add to actor's relations
        ClassType actorClassType = ctx.equivalent(actorType, ClassType.class);
        if (actorClassType != null) {
            actorClassType.getRelations().add(relationType);
        }

        LOG.debug("Created RelationType inline: {}", relationType.getName());
        return relationType;
    }

    private PageContainer createFormPageContainer(TransferObjectType targetType, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        TransferObjectForm form = targetType.getForm();

        PageContainer container = ctx.createTarget(PageContainer.class);

        IdExtensions.setId(container, actorType.getName() + "/(esm/" + IdExtensions.getId(form) + ")/TransferObjectFormPageContainer");
        container.setName(targetType.getName() + "::Form");
        container.setLabel(form.getLabel() != null ? form.getLabel() : form.getName());
        container.setType(PageContainerType.FORM);

        // Copy annotations from ESM form to UI container
        for (hu.blackbelt.judo.meta.esm.namespace.Annotation esmAnnotation : form.getAppliedAnnotations()) {
            hu.blackbelt.judo.meta.ui.data.Annotation uiAnnotation = getOrCreateAnnotation(esmAnnotation, actorType, ctx);
            container.getAnnotations().add(uiAnnotation);
        }

        // Set data element
        ClassType classType = ctx.equivalent(targetType, ClassType.class);
        container.setDataElement(classType);

        // Set generate visual properties hook if defined
        if (form.isGenerateVisualPropertiesHook()) {
            container.setGenerateVisualPropertiesHook(true);
        }

        // Add Flex child - the visual element that contains the form components
        Flex flex = createFormFlex(form, actorType, ctx);
        container.getChildren().add(flex);

        // Add PageActions ButtonGroup with Back and Create buttons
        hu.blackbelt.judo.meta.ui.ButtonGroup pageActions = createFormPageActionsButtonGroup(form, targetType, actorType, ctx);
        container.getActionButtonGroups().add(pageActions);

        // Add to application
        Application application = ctx.equivalent(actorType, Application.class);
        if (application != null) {
            application.getPageContainers().add(container);
        }

        LOG.debug("PageContainer for form: {}", container.getName());
        return container;
    }

    private Flex createFormFlex(TransferObjectForm source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // First check if Flex already exists in formFlexMap
        @SuppressWarnings("unchecked")
        java.util.Map<TransferObjectForm, Flex> formFlexMap = ctx.getAttribute("formFlexMap");
        if (formFlexMap != null && formFlexMap.containsKey(source)) {
            return formFlexMap.get(source);
        }

        Flex flex = ctx.createTarget(Flex.class);

        IdExtensions.setId(flex, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectFormVisualElement");
        flex.setName(source.getName());
        flex.setLabel(null); // we don't need labels for root visual elements
        flex.setCol(12.0);
        flex.setRow(12.0);

        // Store in formFlexMap for lookup
        if (formFlexMap == null) {
            formFlexMap = new java.util.HashMap<>();
            ctx.setAttribute("formFlexMap", formFlexMap);
        }
        formFlexMap.put(source, flex);

        LOG.debug("TransferObjectFormVisualElement (Flex): {}", flex.getName());
        return flex;
    }

    private ButtonGroup createFormPageActionsButtonGroup(TransferObjectForm form,
            TransferObjectType targetType, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        ButtonGroup buttonGroup = ctx.create(ButtonGroup.class);

        String fqName = targetType.getName() + "::" + form.getName();
        IdExtensions.setId(buttonGroup, actorType.getName() + "/(esm/" + IdExtensions.getId(form) + ")/FormPageActionsButtonGroup");
        buttonGroup.setName(fqName + "::PageActions");
        buttonGroup.setLabel("Actions");

        // Add Back button
        Button backButton = ctx.create(Button.class);
        IdExtensions.setId(backButton, actorType.getName() + "/(esm/" + IdExtensions.getId(form) + ")/FormPageActionsBackButton");
        backButton.setName(fqName + "::Back");
        backButton.setLabel("Back");
        Icon backIcon = ctx.create(Icon.class);
        backIcon.setIconName("arrow-left");
        backIcon.setName(form.getName() + "::BackIcon");
        IdExtensions.setId(backIcon, actorType.getName() + "/(esm/" + IdExtensions.getId(form) + ")/FormPageActionsBackButtonIcon");
        backButton.setIcon(backIcon);
        BackActionDefinition backActionDef = ctx.create(BackActionDefinition.class);
        IdExtensions.setId(backActionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(form) + ")/FormPageActionsBackButtonActionDef");
        backActionDef.setName(fqName + "::Back");
        backButton.setActionDefinition(backActionDef);
        buttonGroup.getButtons().add(backButton);

        // Add Create button
        Button createButton = ctx.create(Button.class);
        IdExtensions.setId(createButton, actorType.getName() + "/(esm/" + IdExtensions.getId(form) + ")/FormPageActionsCreateButton");
        createButton.setName(fqName + "::Create");
        createButton.setLabel("Create");
        Icon createIcon = ctx.create(Icon.class);
        createIcon.setIconName("content-save");
        createIcon.setName(form.getName() + "::CreateIcon");
        IdExtensions.setId(createIcon, actorType.getName() + "/(esm/" + IdExtensions.getId(form) + ")/FormPageActionsCreateButtonIcon");
        createButton.setIcon(createIcon);
        CreateActionDefinition createActionDef = ctx.create(CreateActionDefinition.class);
        IdExtensions.setId(createActionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(form) + ")/FormPageActionsCreateButtonActionDef");
        createActionDef.setName(fqName + "::Create");
        createButton.setActionDefinition(createActionDef);
        buttonGroup.getButtons().add(createButton);

        LOG.debug("FormPageActionsButtonGroup: {}", buttonGroup.getName());
        return buttonGroup;
    }

    private hu.blackbelt.judo.meta.ui.data.Annotation getOrCreateAnnotation(
            hu.blackbelt.judo.meta.esm.namespace.Annotation esmAnnotation, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // Try to find existing annotation via equivalence
        hu.blackbelt.judo.meta.ui.data.Annotation uiAnnotation = ctx.equivalent(esmAnnotation, hu.blackbelt.judo.meta.ui.data.Annotation.class);
        if (uiAnnotation != null) {
            return uiAnnotation;
        }

        // Create new annotation and register with application
        uiAnnotation = ctx.createTarget(hu.blackbelt.judo.meta.ui.data.Annotation.class);
        IdExtensions.setId(uiAnnotation, actorType.getName() + "/(esm/" + IdExtensions.getId(esmAnnotation) + ")/Annotation");
        uiAnnotation.setName(esmAnnotation.getName());

        // Add to application's available annotations (containment reference)
        Application application = ctx.equivalent(actorType, Application.class);
        if (application != null) {
            application.getAvailableAnnotations().add(uiAnnotation);
        }

        return uiAnnotation;
    }

    // ==================== Operation Form Call Action ====================

    /**
     * Create an operation form call action for a form.
     * Mirrors the ETL logic for operation forms.
     */
    private Action createOperationFormCallAction(OperationForm operationForm, Access source, ActorType actorType,
            String discriminator, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // Check action definition first BEFORE creating the Action to avoid orphaned objects
        ActionDefinition actionDef = getActionDefinitionForForm(operationForm, actorType, ctx);
        if (actionDef == null) {
            LOG.debug("Skipping OperationFormCallAction - no valid action definition for: {}", EsmVisualElementExtensions.fqName(operationForm));
            return null;
        }

        Action action = UiFactory.eINSTANCE.createAction();

        String actionId = discriminator + "/(esm/" + IdExtensions.getId(operationForm) + ")/OperationFormCallAction";
        IdExtensions.setId(action, actionId);
        action.setName(EsmVisualElementExtensions.fqName(operationForm) + "::OperationFormCallAction");

        // Set owner data element (the access)
        RelationType ownerDataElement = ctx.equivalent(source, RelationType.class);
        if (ownerDataElement == null) {
            ownerDataElement = createRelationType(source, actorType, ctx);
        }
        action.setOwnerDataElement(ownerDataElement);

        // Set action definition
        action.setActionDefinition(actionDef);

        // Set target data element (the mapped OperationType)
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        ClassType classType = ctx.equivalent(tot, ClassType.class);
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
     */
    private ActionDefinition getActionDefinitionForForm(OperationForm source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (EsmOperationFormExtensions.hasInputParameter(source)) {
            if (EsmOperationFormExtensions.hasSelectorInput(source)) {
                // Selector input
                hu.blackbelt.judo.meta.ui.OpenOperationInputSelectorActionDefinition actionDef =
                    ctx.createTarget(hu.blackbelt.judo.meta.ui.OpenOperationInputSelectorActionDefinition.class);
                IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormMappedInputCallSelectorOpenPageActionDefinition");
                actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Open::Selector");
                return actionDef;
            } else {
                // Form input
                hu.blackbelt.judo.meta.ui.OpenOperationInputFormActionDefinition actionDef =
                    ctx.createTarget(hu.blackbelt.judo.meta.ui.OpenOperationInputFormActionDefinition.class);
                IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormOpenPageUnmappedInputActionDefinition");
                actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Open::Operation::Form");
                return actionDef;
            }
        } else {
            // No input - create CallOperationActionDefinition
            Operation op = source.getOperationReference() != null ? source.getOperationReference().getMember() : null;
            TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
            OperationType opType = null;
            if (op != null && tot != null) {
                ClassType targetClass = ctx.equivalent(tot, ClassType.class);
                opType = mapOperationType(op, targetClass, source, ctx);
            }

            if (opType == null) {
                LOG.debug("Skipping CallOperationActionDefinition - operation not found for: {}", EsmVisualElementExtensions.fqName(source));
                return null;
            }

            hu.blackbelt.judo.meta.ui.CallOperationActionDefinition actionDef =
                ctx.createTarget(hu.blackbelt.judo.meta.ui.CallOperationActionDefinition.class);
            IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormCallActionDefinition");
            actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::FormCall");
            actionDef.setOperation(opType);
            return actionDef;
        }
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
        ClassType classType = ctx.equivalent(tot, ClassType.class);
        RelationType targetDataElement = mapRelationType(relation, classType, ctx);

        // Get owner data element (the access)
        RelationType ownerDataElement = ctx.equivalent(access, RelationType.class);
        if (ownerDataElement == null) {
            ownerDataElement = createRelationType(access, actorType, ctx);
        }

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
                actionsToAdd.add(createTabularReferenceFieldLinkViewAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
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
                actionsToAdd.add(createTabularReferenceTableRowViewAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
            }

            if (!(isForm && (relFeature != null && relFeature.getRelationKind() == hu.blackbelt.judo.meta.esm.structure.RelationKind.ASSOCIATION))) {
                actionsToAdd.add(createTabularReferenceTableFilterAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
            }

            // Create action (OpenCreateForm or InlineCreate)
            TransferObjectType targetTot = relation.getTarget() instanceof TransferObjectType ? (TransferObjectType) relation.getTarget() : null;
            if (targetTot != null && EsmClassExtensions.isFormDefined(targetTot)
                    && ((relationTargetActionsEnabled && esmUtils != null && EsmReferenceTypedElementExtensions.isCreateSupported(relation, esmUtils))
                        || (relFeature != null && EsmRelationFeatureExtensions.isInlineCreateSupported(relFeature, esmUtils)))) {
                if (source.isIsInlineEditable()) {
                    actionsToAdd.add(createTabularReferenceTableInlineCreateRowAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
                } else {
                    actionsToAdd.add(createTabularReferenceTableCreateAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
                }
            }

            if (relFeature != null && esmUtils != null && EsmRelationFeatureExtensions.isAddSupported(relFeature, esmUtils)) {
                actionsToAdd.add(createTabularReferenceTableAddSelectorOpenPageAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
            }

            if (relationTargetActionsEnabled && relFeature != null && esmUtils != null
                    && (EsmRelationFeatureExtensions.isSetSupported(relFeature, esmUtils) || EsmRelationFeatureExtensions.isInlineCreateSupported(relFeature, esmUtils))) {
                actionsToAdd.add(createTabularReferenceTableClearAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
            }

            if (relationTargetActionsEnabled && relFeature != null && EsmRelationFeatureExtensions.isDeleteSupported(relFeature)) {
                actionsToAdd.add(createTabularReferenceTableRowDeleteAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
                actionsToAdd.add(createTabularReferenceTableBulkDeleteAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
            }

            if ((relFeature != null && esmUtils != null && EsmRelationFeatureExtensions.isRemoveSupported(relFeature, esmUtils))
                    || (relFeature != null && EsmRelationFeatureExtensions.isInlineCreateSupported(relFeature, esmUtils) && isForm)) {
                actionsToAdd.add(createTabularReferenceTableRowRemoveAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
                actionsToAdd.add(createTabularReferenceTableBulkRemoveAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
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
                return ctx.equivalent(relation, RelationType.class);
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
                found = ctx.equivalent(relation, RelationType.class);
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
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkViewAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkViewAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.OpenPageActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.OpenPageActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkViewActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::View");
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceFieldLinkDeleteAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkDeleteAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkDeleteAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.DeleteActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.DeleteActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkDeleteActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Delete");
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceFieldLinkAutocompleteSetAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkAutocompleteSetAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkAutocompleteSetAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.AutocompleteSetActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.AutocompleteSetActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkAutocompleteSetActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::AutocompleteSet");
        actionDef.setIsContainedRelationAction(true);
        if (relation.getTarget() instanceof TransferObjectType) {
            ClassType targetType = ctx.equivalent(relation.getTarget(), ClassType.class);
            if (targetType != null) {
                actionDef.setTargetType(targetType);
            }
        }
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceFieldLinkAutocompleteRangeAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkAutocompleteRangeAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkAutocompleteRangeAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.AutocompleteRangeActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.AutocompleteRangeActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkAutocompleteRangeActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Autocomplete");
        actionDef.setIsContainedRelationAction(true);
        if (relation.getTarget() instanceof TransferObjectType) {
            ClassType targetType = ctx.equivalent(relation.getTarget(), ClassType.class);
            if (targetType != null) {
                actionDef.setTargetType(targetType);
            }
        }
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceFieldLinkSetSelectorOpenPageAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkSetSelectorOpenPageAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkSetSelectorOpenPageAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.OpenSelectorActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.OpenSelectorActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkSetSelectorOpenPageActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Set::Open::Selector");
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceFieldLinkUnsetAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkUnsetAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkUnsetAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.UnsetActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.UnsetActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkUnsetActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Unset");
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceFieldLinkCreateAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkCreateAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkCreateAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkCreateActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Create::Open");
        actionDef.setIsContainedRelationAction(true);
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceTableRowViewAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRowViewAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableRowViewAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.OpenPageActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.OpenPageActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRowViewActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::View");
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceTableFilterAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableFilterAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableFilterAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.FilterActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.FilterActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableFilterActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Filter");
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceTableAddSelectorOpenPageAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableAddSelectorOpenPageAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableAddSelectorOpenPageAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.OpenSelectorActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.OpenSelectorActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableAddSelectorOpenPageActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Add::Open::Selector");
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceTableClearAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableClearAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableClearAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.ClearActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.ClearActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableClearActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Clear");
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceTableRowDeleteAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRowDeleteAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableRowDeleteAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.RowDeleteActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.RowDeleteActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRowDeleteActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Delete");
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceTableBulkDeleteAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableBulkDeleteAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableBulkDeleteAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.BulkDeleteActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.BulkDeleteActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableBulkDeleteActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::BulkDelete");
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceTableRowRemoveAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRowRemoveAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableRowRemoveAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.RemoveActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.RemoveActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRowRemoveActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Remove");
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceTableBulkRemoveAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableBulkRemoveAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableBulkRemoveAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.BulkRemoveActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.BulkRemoveActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableBulkRemoveActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::BulkRemove");
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceTableCreateAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableCreateAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableCreateAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableCreateActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Create::Open");
        actionDef.setIsContainedRelationAction(true);
        action.setActionDefinition(actionDef);

        return action;
    }

    private Action createTabularReferenceTableInlineCreateRowAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, RelationType ownerDataElement, ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableInlineCreateRowAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableInlineCreateRowAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.InlineCreateRowActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.InlineCreateRowActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableInlineCreateRowActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Inline::Create::Row");
        actionDef.setIsContainedRelationAction(true);
        if (relation.getTarget() instanceof TransferObjectType) {
            TransferObjectType tot = (TransferObjectType) relation.getTarget();
            ClassType classType = ctx.equivalent(tot, ClassType.class);
            actionDef.setTargetType(classType);
        }
        action.setActionDefinition(actionDef);

        return action;
    }
}
