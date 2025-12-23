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
import hu.blackbelt.judo.meta.esm.ui.TransferObjectForm;
import hu.blackbelt.judo.meta.ui.Action;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.BackActionDefinition;
import hu.blackbelt.judo.meta.ui.CreateActionDefinition;
import hu.blackbelt.judo.meta.ui.Flex;
import hu.blackbelt.judo.meta.ui.GetTemplateActionDefinition;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.meta.ui.PageContainerType;
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.RelationType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmActorTypeExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmClassExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmReferenceTypedElementExtensions;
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
            target.setName(fqName(source) + "::AccessFormPage");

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

            // TODO: Add tabular reference field actions (for each tabularReferenceField in targetForm.getAllTabularReferenceFields())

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

            Action target = ctx.createTarget(Action.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/AccessFormBackAction");
            target.setName(fqName(source) + "::Back");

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

            Action target = ctx.createTarget(Action.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/AccessFormCreateAction");
            target.setName(fqName(source) + "::Create");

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

            Action target = ctx.createTarget(Action.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/AccessFormGetTemplateAction");
            target.setName(fqName(source) + "::GetTemplate");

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
        return access.getName();
    }

    private Action createBackAction(Access source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/AccessFormBackAction");
        action.setName(fqName(source) + "::Back");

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
        Action action = ctx.createTarget(Action.class);
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/AccessFormCreateAction");
        action.setName(fqName(source) + "::Create");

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
        Action action = ctx.createTarget(Action.class);
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/AccessFormGetTemplateAction");
        action.setName(fqName(source) + "::GetTemplate");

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
        Flex flex = ctx.createTarget(Flex.class);

        IdExtensions.setId(flex, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectFormVisualElement");
        flex.setName(source.getName());
        flex.setLabel(null); // we don't need labels for root visual elements
        flex.setCol(12.0);
        flex.setRow(12.0);

        LOG.debug("TransferObjectFormVisualElement (Flex): {}", flex.getName());
        return flex;
    }
}
