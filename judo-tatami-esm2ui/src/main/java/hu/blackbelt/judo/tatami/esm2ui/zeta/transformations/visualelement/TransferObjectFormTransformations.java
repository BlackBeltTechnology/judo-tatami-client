package hu.blackbelt.judo.tatami.esm2ui.zeta.transformations.visualelement;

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
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.structure.Class;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectForm;
import hu.blackbelt.judo.meta.ui.ActionDefinition;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.BackActionDefinition;
import hu.blackbelt.judo.meta.ui.Button;
import hu.blackbelt.judo.meta.ui.ButtonGroup;
import hu.blackbelt.judo.meta.ui.Confirmation;
import hu.blackbelt.judo.meta.ui.CreateActionDefinition;
import hu.blackbelt.judo.meta.ui.Flex;
import hu.blackbelt.judo.meta.ui.GetTemplateActionDefinition;
import hu.blackbelt.judo.meta.ui.Icon;
import hu.blackbelt.judo.meta.ui.InputFormCallOperationActionDefinition;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.meta.ui.PageContainerType;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.OperationType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmActorTypeExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmOperationFormExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmVisualElementExtensions;

import java.util.List;
import java.util.stream.Collectors;
import hu.blackbelt.judo.zeta.annotation.Greedy;
import hu.blackbelt.judo.zeta.annotation.Guard;
import hu.blackbelt.judo.zeta.annotation.Lazy;
import hu.blackbelt.judo.zeta.annotation.TransformRule;
import hu.blackbelt.judo.zeta.annotation.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
import org.eclipse.emf.ecore.EObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.*;

/**
 * Transformation rules for ESM TransferObjectForm to UI PageContainer and related elements.
 *
 * <p>ETL Source: transformations/ui/modules/visualelement/transferObjectForm.etl</p>
 */
@TransformationContext(
    source = TransferObjectForm.class,
    target = PageContainer.class
)
public class TransferObjectFormTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(TransferObjectFormTransformations.class);

    public TransferObjectFormTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Page Container ====================

    @TransformRule(
        name = TRANSFER_OBJECT_FORM_PAGE_CONTAINER,
        description = "Transform ESM TransferObjectForm to UI PageContainer"
    )
    @Guard(method = "formGuard")
    public TransformFunction<TransferObjectForm, PageContainer> transferObjectFormPageContainer() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            PageContainer target = ctx.createTarget(PageContainer.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectFormPageContainer");
            target.setName(fqName(source));
            target.setLabel(getUiLabel(source));
            target.setType(PageContainerType.FORM);

            // Set data element
            ClassType classType = ctx.equivalent(getOwner(source), ClassType.class);
            target.setDataElement(classType);

            // Set generateVisualPropertiesHook if defined
            if (source.isGenerateVisualPropertiesHook()) {
                target.setGenerateVisualPropertiesHook(true);
            }

            // Add to application
            Application application = ctx.equivalent(actorType, Application.class);
            if (application != null) {
                application.getPageContainers().add(target);
            }

            // Add Flex child - the visual element that contains the form components
            Flex flex = createFormFlex(source, actorType, ctx);
            target.getChildren().add(flex);

            // Add ButtonGroup with operation call buttons
            try {
                ButtonGroup buttonGroup = ctx.equivalent(source, ButtonGroup.class);
                if (buttonGroup != null) {
                    target.getActionButtonGroups().add(buttonGroup);
                }
            } catch (Exception e) {
                LOG.debug("Could not get ButtonGroup: {}", e.getMessage());
            }

            // Add to formContainerMap so other rules can find it
            @SuppressWarnings("unchecked")
            java.util.Map<Object, PageContainer> formContainerMap = ctx.getAttribute("formContainerMap");
            if (formContainerMap == null) {
                formContainerMap = new java.util.HashMap<>();
                ctx.setAttribute("formContainerMap", formContainerMap);
            }
            formContainerMap.put(source, target);

            LOG.debug("TransferObjectFormPageContainer: {}", target.getName());
            return target;
        };
    }

    // ==================== Back Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_FORM_BACK_ACTION_DEFINITION,
        description = "Transform TransferObjectForm to BackActionDefinition",
        targetTypes = BackActionDefinition.class
    )
    @Lazy
    @Greedy
    @Guard(method = "formGuard")
    public TransformFunction<TransferObjectForm, BackActionDefinition> transferObjectFormBackActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            BackActionDefinition target = ctx.createTarget(BackActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectFormBackActionDefinition");
            target.setName(fqName(source) + "::Back");

            LOG.debug("TransferObjectFormBackActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Create Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_FORM_CREATE_ACTION_DEFINITION,
        description = "Transform TransferObjectForm to CreateActionDefinition",
        targetTypes = CreateActionDefinition.class
    )
    @Lazy
    @Greedy
    @Guard(method = "formGuard")
    public TransformFunction<TransferObjectForm, CreateActionDefinition> transferObjectFormCreateActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            CreateActionDefinition target = ctx.createTarget(CreateActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectFormCreateActionDefinition");
            target.setName(fqName(source) + "::Create");

            LOG.debug("TransferObjectFormCreateActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Get Template Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_FORM_GET_TEMPLATE_ACTION_DEFINITION,
        description = "Transform TransferObjectForm to GetTemplateActionDefinition",
        targetTypes = GetTemplateActionDefinition.class
    )
    @Lazy
    @Greedy
    @Guard(method = "formGuard")
    public TransformFunction<TransferObjectForm, GetTemplateActionDefinition> transferObjectFormGetTemplateActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            GetTemplateActionDefinition target = ctx.createTarget(GetTemplateActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectFormGetTemplateActionDefinition");
            target.setName(fqName(source) + "::GetTemplate");

            LOG.debug("TransferObjectFormGetTemplateActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Button Group ====================

    @TransformRule(
        name = TRANSFER_OBJECT_FORM_BUTTON_GROUP,
        description = "Transform TransferObjectForm to ButtonGroup",
        targetTypes = ButtonGroup.class
    )
    @Lazy
    @Guard(method = "formGuard")
    public TransformFunction<TransferObjectForm, ButtonGroup> transferObjectFormButtonGroup() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            ButtonGroup target = ctx.createTarget(ButtonGroup.class);

            String id = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectFormButtonGroup";
            IdExtensions.setId(target, id);
            target.setName(fqName(source) + "::PageActions");
            target.setLabel("Actions");

            // Add Back button
            target.getButtons().add(createBackButton(source, actorType, ctx));

            // Add Create button
            target.getButtons().add(createCreateButton(source, actorType, ctx));

            // Add operation call buttons for all referrer operation forms
            List<OperationForm> referrerOperationForms = getAllReferrerOperationFormForForm(source, actorType, ctx);
            for (OperationForm operationForm : referrerOperationForms) {
                String discriminatorId = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectForm";

                Button operationCallButton = createOperationFormCallButton(operationForm, id, discriminatorId, actorType, ctx);
                if (operationCallButton != null) {
                    target.getButtons().add(operationCallButton);
                }
            }

            LOG.debug("TransferObjectFormButtonGroup: {} buttons={}", target.getName(), target.getButtons().size());
            return target;
        };
    }

    // ==================== Form Visual Element (Flex) ====================

    /**
     * Transform TransferObjectForm to Flex visual element.
     * This is a @Lazy rule that can be triggered by GroupTransformations when adding groups to a form.
     * It creates the Flex and ensures it's added to the form's PageContainer.
     */
    @TransformRule(
        name = TRANSFER_OBJECT_FORM_VISUAL_ELEMENT,
        description = "Transform TransferObjectForm to Flex visual element",
        targetTypes = Flex.class
    )
    @Lazy
    @Greedy
    @Guard(method = "formGuard")
    public TransformFunction<TransferObjectForm, Flex> transferObjectFormVisualElement() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            // Check if we already have a Flex for this form in formContainerMap
            @SuppressWarnings("unchecked")
            java.util.Map<Object, PageContainer> formContainerMap = ctx.getAttribute("formContainerMap");
            if (formContainerMap != null && formContainerMap.containsKey(source)) {
                PageContainer pc = formContainerMap.get(source);
                if (!pc.getChildren().isEmpty() && pc.getChildren().get(0) instanceof Flex) {
                    return (Flex) pc.getChildren().get(0);
                }
            }

            // Create the Flex
            Flex target = ctx.createTarget(Flex.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectFormVisualElement");
            target.setName(source.getName());
            target.setLabel(null); // we don't need labels for root visual elements
            target.setCol(12.0);
            target.setRow(12.0);

            // Store in formFlexMap for lookup
            @SuppressWarnings("unchecked")
            java.util.Map<TransferObjectForm, Flex> formFlexMap = ctx.getAttribute("formFlexMap");
            if (formFlexMap == null) {
                formFlexMap = new java.util.HashMap<>();
                ctx.setAttribute("formFlexMap", formFlexMap);
            }
            formFlexMap.put(source, target);

            LOG.debug("TransferObjectFormVisualElement: {}", target.getName());
            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean formGuard(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof TransferObjectForm)) {
            return false;
        }
        TransferObjectForm source = (TransferObjectForm) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        TransferObjectType owner = getOwner(source);
        return owner != null && isGenerated(owner, actorType);
    }

    // ==================== Helper Methods ====================

    private TransferObjectType getOwner(TransferObjectForm form) {
        // The form is contained in a TransferObjectType
        EObject container = form.eContainer();
        if (container instanceof TransferObjectType) {
            return (TransferObjectType) container;
        }
        return null;
    }

    private boolean isGenerated(TransferObjectType type, ActorType actorType) {
        // Check if this transfer object type is part of the actor type's exposed types
        return EsmActorTypeExtensions.getTransferObjects(actorType).contains(type);
    }

    private String fqName(NamespaceElement element) {
        StringBuilder fqName = new StringBuilder(element.getName());
        EObject container = element.eContainer();
        while (container instanceof Package) {
            fqName.insert(0, ((Package) container).getName() + "::");
            container = container.eContainer();
        }
        return fqName.toString();
    }

    /**
     * Get the fully qualified name for a TransferObjectForm.
     * This follows the ETL pattern: container.fqName() + "::" + self.name
     */
    private String fqName(TransferObjectForm form) {
        TransferObjectType owner = getOwner(form);
        if (owner == null) {
            return form.getName();
        }
        return fqName(owner) + "::" + form.getName();
    }

    private String getUiLabel(TransferObjectForm form) {
        if (form.getLabel() != null && !form.getLabel().isEmpty()) {
            return form.getLabel();
        }
        return form.getName();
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

    private Button createBackButton(TransferObjectForm source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Button button = ctx.create(Button.class);
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectFormBackButton");
        button.setName(fqName(source) + "::Back");
        button.setLabel("Back");

        // Set icon
        Icon icon = ctx.create(Icon.class);
        icon.setIconName("arrow-left");
        icon.setName(source.getName() + "::BackIcon");
        IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectFormBackButtonIcon");
        button.setIcon(icon);

        // Set action definition - create inline
        BackActionDefinition actionDef = ctx.create(BackActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectFormBackButtonActionDef");
        actionDef.setName(fqName(source) + "::Back");
        button.setActionDefinition(actionDef);

        return button;
    }

    private Button createCreateButton(TransferObjectForm source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Button button = ctx.create(Button.class);
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectFormCreateButton");
        button.setName(fqName(source) + "::Create");
        button.setLabel("Create");

        // Set icon
        Icon icon = ctx.create(Icon.class);
        icon.setIconName("content-save");
        icon.setName(source.getName() + "::CreateIcon");
        IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectFormCreateButtonIcon");
        button.setIcon(icon);

        // Set action definition - create inline
        CreateActionDefinition actionDef = ctx.create(CreateActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectFormCreateButtonActionDef");
        actionDef.setName(fqName(source) + "::Create");
        button.setActionDefinition(actionDef);

        return button;
    }

    /**
     * Get all OperationForms that refer to this TransferObjectForm as their input parameter form.
     * Mirrors getAllReferrerOperationFormForForm from container.eol.
     */
    private List<OperationForm> getAllReferrerOperationFormForForm(TransferObjectForm form, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        List<OperationForm> result = new java.util.ArrayList<>();

        // Iterate through actorType's operations and find OperationForms that match
        for (Operation op : EsmActorTypeExtensions.getOperations(actorType)) {
            // Check if operation has input that targets this form's container
            if (op.getInput() == null || op.getInput().getTarget() == null) {
                continue;
            }
            if (!(op.getInput().getTarget() instanceof TransferObjectType)) {
                continue;
            }
            TransferObjectType inputTot = (TransferObjectType) op.getInput().getTarget();
            if (inputTot.getForm() != form) {
                continue;
            }

            // Find OperationForms that reference this operation
            // We need to search through the actor's transfer objects to find operation forms
            for (TransferObjectType tot : EsmActorTypeExtensions.getTransferObjects(actorType)) {
                // Check view's operation forms
                if (tot.getView() != null) {
                    for (OperationForm opForm : getAllOperationForms(tot.getView())) {
                        if (opFormMatchesOperation(opForm, op) && EsmOperationFormExtensions.hasFormInput(opForm)) {
                            result.add(opForm);
                        }
                    }
                }
                // Check form's operation forms
                if (tot.getForm() != null) {
                    for (OperationForm opForm : getAllOperationForms(tot.getForm())) {
                        if (opFormMatchesOperation(opForm, op) && EsmOperationFormExtensions.hasFormInput(opForm)) {
                            result.add(opForm);
                        }
                    }
                }
            }
        }

        return result;
    }

    private boolean opFormMatchesOperation(OperationForm opForm, Operation op) {
        Operation opFormOp = getOperationMember(opForm);
        return opFormOp != null && opFormOp == op;
    }

    private List<OperationForm> getAllOperationForms(hu.blackbelt.judo.meta.esm.ui.Container container) {
        List<OperationForm> result = new java.util.ArrayList<>();
        collectOperationForms(container, result);
        return result;
    }

    private void collectOperationForms(org.eclipse.emf.ecore.EObject obj, List<OperationForm> result) {
        if (obj instanceof OperationForm) {
            result.add((OperationForm) obj);
        }
        for (org.eclipse.emf.ecore.EObject child : obj.eContents()) {
            collectOperationForms(child, result);
        }
    }

    private Operation getOperationMember(OperationForm opForm) {
        if (opForm.getOperationReference() != null) {
            return opForm.getOperationReference().getMember();
        }
        return null;
    }

    /**
     * Create an OperationFormCallButton for the given operation form.
     * This mirrors the ETL logic in TransferObjectFormButtonGroup.
     */
    private Button createOperationFormCallButton(OperationForm operationForm, String buttonGroupId,
            String discriminatorId, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Button button = ctx.create(Button.class);
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(operationForm) + ")/OperationFormCallButton");
        button.setName(EsmVisualElementExtensions.fqName(operationForm) + "::OperationFormCallButton");
        button.setLabel("Submit");
        button.setButtonStyle("contained");

        // Set tooltip if defined
        if (operationForm.getTooltipText() != null) {
            button.setTooltipText(operationForm.getTooltipText());
        }

        // Set icon if defined
        if (operationForm.getIconName() != null && !operationForm.getIconName().isEmpty()) {
            Icon icon = ctx.create(Icon.class);
            icon.setIconName(operationForm.getIconName());
            icon.setName(operationForm.getName() + "::Icon");
            IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(operationForm) + ")/OperationFormCallButtonIcon");
            button.setIcon(icon);
        }

        // Set dataElement (operation type)
        Operation op = getOperationMember(operationForm);
        TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(operationForm);
        if (op != null && tot != null) {
            ClassType classType = ctx.equivalent(tot, ClassType.class);
            OperationType opType = mapOperationType(op, classType, operationForm, actorType, ctx);
            button.setDataElement(opType);
        }

        // Set actionDefinition to OperationFormCallActionDefinition
        InputFormCallOperationActionDefinition actionDef = null;
        try {
            actionDef = ctx.equivalentDiscriminated(operationForm,
                InputFormCallOperationActionDefinition.class, "OperationFormCallActionDefinition", discriminatorId);
        } catch (Exception e) {
            LOG.debug("Could not find OperationFormCallActionDefinition: {}", e.getMessage());
        }
        if (actionDef == null) {
            // Create inline if lookup fails or returns null
            actionDef = ctx.create(InputFormCallOperationActionDefinition.class);
            IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(operationForm) + ")/OperationFormCallActionDefinition");
            actionDef.setName(EsmVisualElementExtensions.fqName(operationForm) + "::FormCall");

            // Set operation
            if (op != null && tot != null) {
                ClassType classType = ctx.equivalent(tot, ClassType.class);
                OperationType opType = mapOperationType(op, classType, operationForm, actorType, ctx);
                actionDef.setOperation(opType);
            }
        }
        button.setActionDefinition(actionDef);

        // Set confirmation if message is defined
        if (operationForm.getConfirmationMessage() != null && !operationForm.getConfirmationMessage().trim().isEmpty()) {
            try {
                Confirmation confirmation = ctx.equivalentDiscriminated(operationForm, Confirmation.class,
                    "OperationFormConfirmation", buttonGroupId);
                if (confirmation != null) {
                    button.setConfirmation(confirmation);
                }
            } catch (Exception e) {
                LOG.debug("Could not find confirmation for: {}", operationForm.getName());
            }
        }

        LOG.debug("Created OperationFormCallButton: {}", button.getName());
        return button;
    }

    /**
     * Map ESM Operation to UI OperationType.
     */
    private OperationType mapOperationType(Operation op, ClassType ownerClass, OperationForm source,
            ActorType actorType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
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
