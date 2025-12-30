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

import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.ActionGroup;
import hu.blackbelt.judo.meta.esm.ui.Group;
import hu.blackbelt.judo.meta.esm.ui.MenuItemOperation;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.TableOperation;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectForm;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectTable;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;
import hu.blackbelt.judo.meta.ui.Action;
import hu.blackbelt.judo.meta.ui.UiFactory;
import hu.blackbelt.judo.meta.ui.ActionDefinition;
import hu.blackbelt.judo.meta.ui.Button;
import hu.blackbelt.judo.meta.ui.ButtonGroup;
import hu.blackbelt.judo.meta.ui.Confirmation;
import hu.blackbelt.judo.meta.ui.Flex;
import hu.blackbelt.judo.meta.ui.GetTemplateActionDefinition;
import hu.blackbelt.judo.meta.ui.Icon;
import hu.blackbelt.judo.meta.ui.InputFormCallOperationActionDefinition;
import hu.blackbelt.judo.meta.ui.InputSelectorCallOperationActionDefinition;
import hu.blackbelt.judo.meta.ui.OpenOperationInputFormActionDefinition;
import hu.blackbelt.judo.meta.ui.OpenOperationInputSelectorActionDefinition;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.meta.ui.data.AccessBasedNavigation;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.OperationType;
import hu.blackbelt.judo.meta.ui.data.RelationType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmActorTypeExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmClassExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmOperationFormExtensions;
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
 * Transformation rules for ESM OperationForm to UI Button and related elements.
 *
 * <p>ETL Source: transformations/ui/modules/ui/operationForm.etl</p>
 */
@TransformationContext(
    source = OperationForm.class,
    target = Button.class
)
public class OperationFormTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(OperationFormTransformations.class);

    public OperationFormTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Operation Form Visual Element Icon ====================

    @TransformRule(
        name = "OperationFormVisualElementIcon",
        description = "Transform ESM OperationForm to UI Icon"
    )
    @Lazy
    @Greedy
    @Guard(method = "hasIcon")
    public TransformFunction<OperationForm, Icon> operationFormVisualElementIcon() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Icon target = ctx.createTarget(Icon.class);

            target.setIconName(source.getIconName());
            target.setName(source.getName() + "::Icon");
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormVisualElementIcon");

            return target;
        };
    }

    // ==================== Operation Form Visual Element ====================

    @TransformRule(
        name = OPERATION_FORM,
        description = "Transform ESM OperationForm to UI Button"
    )
    @Greedy
    @Guard(method = "isValidOperationForm")
    public TransformFunction<OperationForm, Button> operationFormVisualElement() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Button target = ctx.createTarget(Button.class);

            String id = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormVisualElement";
            IdExtensions.setId(target, id);

            // Set visual properties (setVisualProperties equivalent)
            target.setName(source.getName());
            if (source.getLabel() != null) {
                target.setLabel(source.getLabel());
            }
            // Set layout properties (col, row, fit, stretch)
            target.setCol((double) source.getCol());
            target.setRow((double) source.getRow());
            if (source.getFit() != null) {
                target.setFit(asUiFit(source.getFit()));
            }
            if (source.getStretch() != null) {
                target.setStretch(asUiStretch(source.getStretch()));
            }
            // sourceId is set via the id naming convention

            // Create icon inline if source has iconName
            if (source.getIconName() != null && !source.getIconName().isEmpty()) {
                Icon icon = UiFactory.eINSTANCE.createIcon();
                IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormVisualElementIcon");
                icon.setIconName(source.getIconName());
                icon.setName(source.getName() + "::Icon");
                target.setIcon(icon);
            }

            // Add to appropriate container
            addToContainer(source, target, ctx);

            // Set dataElement (operation type)
            Operation op = getOperationMember(source);
            TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
            if (op != null && tot != null) {
                ClassType classType = ctx.equivalent(tot, ClassType.class);
                OperationType opType = mapOperationType(op, classType, source, ctx);
                target.setDataElement(opType);
            }

            // Set actionDefinition using discriminator
            String discriminator = getDiscriminator(source);
            ActionDefinition actionDef = getActionDefinitionForView(source, discriminator, ctx);
            if (actionDef != null) {
                target.setActionDefinition(actionDef);
            }

            // Set tooltip if defined
            if (source.getTooltipText() != null) {
                target.setTooltipText(source.getTooltipText());
            }

            // Set confirmation if message is defined
            if (source.getConfirmationMessage() != null && !source.getConfirmationMessage().trim().isEmpty()) {
                try {
                    Confirmation confirmation = ctx.equivalentDiscriminated(source, Confirmation.class, OPERATION_FORM_CONFIRMATION, id);
                    target.setConfirmation(confirmation);
                } catch (Exception e) {
                    LOG.debug("Could not find confirmation for: {}", source.getName());
                }
            }

            LOG.debug("OperationFormVisualElement: {}", target.getName());
            return target;
        };
    }

    // ==================== Operation Form Mapped Input Call Selector Open Page Action Definition ====================

    @TransformRule(
        name = "OperationFormMappedInputCallSelectorOpenPageActionDefinition",
        description = "Transform ESM OperationForm to UI OpenOperationInputSelectorActionDefinition"
    )
    @Lazy
    @Greedy
    public TransformFunction<OperationForm, OpenOperationInputSelectorActionDefinition> operationFormMappedInputCallSelectorOpenPageActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            OpenOperationInputSelectorActionDefinition target = ctx.createTarget(OpenOperationInputSelectorActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormMappedInputCallSelectorOpenPageActionDefinition");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::Open::Selector");

            // Set selectorFor - refers to the call operation action definition from the selector
            try {
                InputSelectorCallOperationActionDefinition selectorFor =
                    ctx.equivalentDiscriminated(source, InputSelectorCallOperationActionDefinition.class,
                        "OperationFormMappedInputCallOperationSelectorCallOperationActionDefinition", null);
                target.setSelectorFor(selectorFor);
            } catch (Exception e) {
                LOG.debug("Could not find selectorFor for: {}", EsmVisualElementExtensions.fqName(source));
            }

            LOG.debug("OperationFormMappedInputCallSelectorOpenPageActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Operation Form Open Page Unmapped Input Action Definition ====================

    @TransformRule(
        name = "OperationFormOpenPageUnmappedInputActionDefinition",
        description = "Transform ESM OperationForm to UI OpenOperationInputFormActionDefinition"
    )
    @Lazy
    @Greedy
    public TransformFunction<OperationForm, OpenOperationInputFormActionDefinition> operationFormOpenPageUnmappedInputActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            OpenOperationInputFormActionDefinition target = ctx.createTarget(OpenOperationInputFormActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormOpenPageUnmappedInputActionDefinition");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::Open::Operation::Form");

            LOG.debug("OperationFormOpenPageUnmappedInputActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Operation Form Call Action Definition ====================

    @TransformRule(
        name = "OperationFormCallActionDefinition",
        description = "Transform ESM OperationForm to UI InputFormCallOperationActionDefinition"
    )
    @Lazy
    @Greedy
    public TransformFunction<OperationForm, InputFormCallOperationActionDefinition> operationFormCallActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            InputFormCallOperationActionDefinition target = ctx.createTarget(InputFormCallOperationActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormCallActionDefinition");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::FormCall");

            // Set operation
            Operation op = getOperationMember(source);
            TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
            if (op != null && tot != null) {
                ClassType targetClass = ctx.equivalent(tot, ClassType.class);
                OperationType opType = mapOperationType(op, targetClass, source, ctx);
                target.setOperation(opType);
            }

            LOG.debug("OperationFormCallActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Operation Form Get Template Action Definition ====================

    @TransformRule(
        name = "OperationFormGetTemplateActionDefinition",
        description = "Transform ESM OperationForm to UI GetTemplateActionDefinition"
    )
    @Lazy
    @Greedy
    public TransformFunction<OperationForm, GetTemplateActionDefinition> operationFormGetTemplateActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            GetTemplateActionDefinition target = ctx.createTarget(GetTemplateActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormGetTemplateActionDefinition");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::GetTemplate");

            // Set targetType from operation input target
            Operation op = getOperationMember(source);
            if (op != null && op.getInput() != null && op.getInput().getTarget() != null) {
                Object inputTarget = op.getInput().getTarget();
                if (inputTarget instanceof TransferObjectType) {
                    ClassType targetType = ctx.equivalent((TransferObjectType) inputTarget, ClassType.class);
                    target.setTargetType(targetType);
                }
            }

            LOG.debug("OperationFormGetTemplateActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Operation Form Call Button Icon ====================

    @TransformRule(
        name = "OperationFormCallButtonIcon",
        description = "Transform ESM OperationForm to UI Icon for call button"
    )
    @Lazy
    @Greedy
    @Guard(method = "hasIcon")
    public TransformFunction<OperationForm, Icon> operationFormCallButtonIcon() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Icon target = ctx.createTarget(Icon.class);

            target.setIconName(source.getIconName());
            target.setName(source.getName() + "::Icon");
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormCallButtonIcon");

            return target;
        };
    }

    // ==================== Operation Form Call Button ====================

    @TransformRule(
        name = "OperationFormCallButton",
        description = "Transform ESM OperationForm to UI Button for operation call"
    )
    @Lazy
    @Greedy
    @Guard(method = "isValidOperationForm")
    public TransformFunction<OperationForm, Button> operationFormCallButton() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Button target = ctx.createTarget(Button.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormCallButton");

            // Create icon inline if source has iconName
            if (source.getIconName() != null && !source.getIconName().isEmpty()) {
                Icon icon = UiFactory.eINSTANCE.createIcon();
                IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormCallButtonIcon");
                icon.setIconName(source.getIconName());
                icon.setName(source.getName() + "::Icon");
                target.setIcon(icon);
            }

            target.setName(EsmVisualElementExtensions.fqName(source) + "::OperationFormCallButton");
            target.setLabel("Submit");
            target.setButtonStyle("contained");

            if (source.getTooltipText() != null) {
                target.setTooltipText(source.getTooltipText());
            }

            // Set dataElement (operation type)
            Operation op = getOperationMember(source);
            TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
            ClassType classType = null;
            OperationType opType = null;
            if (op != null && tot != null) {
                classType = ctx.equivalent(tot, ClassType.class);
                opType = mapOperationType(op, classType, source, ctx);
                target.setDataElement(opType);
            }

            // Set actionDefinition - required field
            InputFormCallOperationActionDefinition actionDef = null;
            try {
                actionDef = ctx.equivalentDiscriminated(source, InputFormCallOperationActionDefinition.class,
                    "OperationFormCallActionDefinition", null);
            } catch (Exception e) {
                LOG.debug("Could not find OperationFormCallActionDefinition equivalent: {}", e.getMessage());
            }
            if (actionDef == null) {
                // Create inline
                actionDef = ctx.create(InputFormCallOperationActionDefinition.class);
                IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormCallButtonActionDefinition");
                actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::CallOperation");
                if (opType != null) {
                    actionDef.setOperation(opType);
                }
            }
            target.setActionDefinition(actionDef);

            LOG.debug("OperationFormCallButton: {}", target.getName());
            return target;
        };
    }

    // ==================== Operation Form Call Action ====================

    @TransformRule(
        name = "OperationFormCallAction",
        description = "Transform ESM OperationForm to UI Action"
    )
    @Lazy
    @Greedy
    public TransformFunction<OperationForm, Action> operationFormCallAction() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Action target = ctx.createTarget(Action.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormCallAction");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::OperationFormCallAction");

            // Set targetPageDefinition based on input/output parameters
            if (EsmOperationFormExtensions.hasInputParameter(source)) {
                if (EsmOperationFormExtensions.hasSelectorInput(source)) {
                    // Has selector (mapped) input
                    try {
                        if (source.eContainer() instanceof MenuItemOperation) {
                            // Menu operations use different discriminator
                            PageDefinition selectorPage = ctx.equivalentDiscriminated(source, PageDefinition.class,
                                "OperationFormMappedInputSelectorCallOperationPageDefinitionForMenuOperations", null);
                            target.setTargetPageDefinition(selectorPage);
                        } else {
                            PageDefinition selectorPage = ctx.equivalentDiscriminated(source, PageDefinition.class,
                                "OperationFormMappedInputSelectorCallOperationPageDefinition", null);
                            target.setTargetPageDefinition(selectorPage);
                        }
                    } catch (Exception e) {
                        LOG.debug("Could not find selector page for: {}", EsmVisualElementExtensions.fqName(source));
                    }
                } else {
                    // Has unmapped (form) input
                    try {
                        PageDefinition formPage = ctx.equivalentDiscriminated(source, PageDefinition.class,
                            "OperationUnmappedInputPageDefinition", null);
                        target.setTargetPageDefinition(formPage);
                    } catch (Exception e) {
                        LOG.debug("Could not find form page for: {}", EsmVisualElementExtensions.fqName(source));
                    }
                }
            } else if (EsmOperationFormExtensions.hasOutputParameter(source)) {
                // No input but has output
                try {
                    PageDefinition outputPage = ctx.equivalentDiscriminated(source, PageDefinition.class,
                        "OperationOutputPageDefinition", null);
                    target.setTargetPageDefinition(outputPage);
                } catch (Exception e) {
                    LOG.debug("Could not find output page for: {}", EsmVisualElementExtensions.fqName(source));
                }
            }

            LOG.debug("OperationFormCallAction: {}", target.getName());
            return target;
        };
    }

    // ==================== Operation Form Post Call Access Navigation ====================

    @TransformRule(
        name = "OperationFormPostCallAccessNavigation",
        description = "Transform ESM OperationForm to UI AccessBasedNavigation for post-call navigation"
    )
    @Greedy
    @Guard(method = "hasPostCallAccessNavigation")
    public TransformFunction<OperationForm, AccessBasedNavigation> operationFormPostCallAccessNavigation() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            AccessBasedNavigation target = ctx.createTarget(AccessBasedNavigation.class);

            String id = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormPostCallAccessNavigation";
            IdExtensions.setId(target, id);

            // Set accessRelation from postCallAccessNavigation
            Access postCallAccess = source.getPostCallAccessNavigation();
            if (postCallAccess != null) {
                // Get accessRelation - guard already verified it exists
                RelationType accessRelation = ctx.equivalent(postCallAccess, RelationType.class);
                target.setAccessRelation(accessRelation);

                // Get pageDefinition - guard already verified it exists
                String pageId = actorType.getName() + "/(esm/" + IdExtensions.getId(postCallAccess) + ")/AccessViewPageDefinition";
                PageDefinition pageDefinition = ctx.equivalentDiscriminated(postCallAccess, PageDefinition.class, ACCESS_VIEW_PAGE_DEFINITION, pageId);
                target.setPageDefinition(pageDefinition);
            }

            // Set postCallAccessNavigation on the operation type
            Operation op = getOperationMember(source);
            TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
            if (op != null && tot != null) {
                ClassType classType = ctx.equivalent(tot, ClassType.class);
                OperationType opType = mapOperationType(op, classType, source, ctx);
                if (opType != null) {
                    opType.setPostCallAccessNavigation(target);
                }
            }

            LOG.debug("OperationFormPostCallAccessNavigation: {}", source.getName());
            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean hasIcon(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof OperationForm)) {
            return false;
        }
        OperationForm source = (OperationForm) eObject;
        return source.getIconName() != null && !source.getIconName().isEmpty();
    }

    public boolean isValidOperationForm(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof OperationForm)) {
            return false;
        }
        OperationForm source = (OperationForm) eObject;
        ActorType actorType = ctx.getAttribute("actorType");

        TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);

        // Must have a transfer object type
        if (tot == null) {
            return false;
        }

        // Must be generated (in actor's transfer objects)
        if (!EsmClassExtensions.isGenerated(tot, actorType)) {
            return false;
        }

        // Must have valid parameter pages
        if (!EsmOperationFormExtensions.hasValidParameterPages(source)) {
            return false;
        }

        // Must not be inside a TableOperation
        if (source.eContainer() instanceof TableOperation) {
            return false;
        }

        return true;
    }

    public boolean hasPostCallAccessNavigation(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof OperationForm)) {
            return false;
        }
        OperationForm source = (OperationForm) eObject;
        ActorType actorType = ctx.getAttribute("actorType");

        // Must have postCallAccessNavigation defined
        Access postCallAccess = source.getPostCallAccessNavigation();
        if (postCallAccess == null) {
            return false;
        }

        // Operation must be in actor's operations
        Operation op = getOperationMember(source);
        if (op == null) {
            return false;
        }

        if (!EsmActorTypeExtensions.getOperations(actorType).contains(op)) {
            return false;
        }

        // Check if the accessRelation (RelationType) exists - required for AccessBasedNavigation
        RelationType accessRelation = ctx.equivalent(postCallAccess, RelationType.class);
        if (accessRelation == null) {
            return false;
        }

        // Check if the PageDefinition exists - required for AccessBasedNavigation
        String pageId = actorType.getName() + "/(esm/" + IdExtensions.getId(postCallAccess) + ")/AccessViewPageDefinition";
        try {
            PageDefinition pageDefinition = ctx.equivalentDiscriminated(postCallAccess, PageDefinition.class, ACCESS_VIEW_PAGE_DEFINITION, pageId);
            if (pageDefinition == null) {
                return false;
            }
        } catch (Exception e) {
            return false;
        }

        return true;
    }

    // ==================== Helper Methods ====================

    private void addToContainer(OperationForm source, Button target,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // Check if actionContainer is defined
        if (source.getActionContainer() != null) {
            if (source.getActionContainer() instanceof TransferObjectForm) {
                PageContainer pageContainer = ctx.equivalent(source.getActionContainer(), PageContainer.class);
                if (pageContainer != null) {
                    ButtonGroup behaviourGroup = getBehaviourActionGroup(pageContainer);
                    if (behaviourGroup != null) {
                        behaviourGroup.getButtons().add(target);
                    }
                }
            } else if (source.getActionContainer() instanceof TransferObjectView) {
                PageContainer pageContainer = ctx.equivalent(source.getActionContainer(), PageContainer.class);
                if (pageContainer != null) {
                    ButtonGroup behaviourGroup = getBehaviourActionGroup(pageContainer);
                    if (behaviourGroup != null) {
                        behaviourGroup.getButtons().add(target);
                    }
                }
            } else if (source.getActionContainer() instanceof TransferObjectTable) {
                PageContainer pageContainer = ctx.equivalent(source.getActionContainer(), PageContainer.class);
                if (pageContainer != null) {
                    ButtonGroup behaviourGroup = getBehaviourActionGroup(pageContainer);
                    if (behaviourGroup != null) {
                        behaviourGroup.getButtons().add(target);
                    }
                }
            } else if (source.getActionContainer() instanceof Group) {
                Group group = (Group) source.getActionContainer();
                if (group.isFrame()) {
                    Flex flex = ctx.equivalent(group, Flex.class);
                    if (flex != null) {
                        ButtonGroup behaviourGroup = getBehaviourActionGroup(flex);
                        if (behaviourGroup != null) {
                            behaviourGroup.getButtons().add(target);
                        }
                    }
                }
            }
        } else {
            // Add to parent container
            // Note: TableOperation case is excluded by the isValidOperationForm guard,
            // so we don't need to handle it here
            if (source.eContainer() instanceof ActionGroup) {
                ButtonGroup buttonGroup = ctx.equivalent(source.eContainer(), ButtonGroup.class);
                if (buttonGroup != null) {
                    buttonGroup.getButtons().add(target);
                }
            } else if (source.eContainer() instanceof TransferObjectView ||
                       source.eContainer() instanceof TransferObjectForm) {
                // Add to the Flex child of PageContainer for views/forms
                @SuppressWarnings("unchecked")
                java.util.Map<Object, hu.blackbelt.judo.meta.ui.PageContainer> viewContainerMap =
                    ctx.getAttribute("viewContainerMap");
                hu.blackbelt.judo.meta.ui.PageContainer pageContainer = null;
                if (viewContainerMap != null) {
                    pageContainer = viewContainerMap.get(source.eContainer());
                }
                if (pageContainer == null) {
                    try {
                        pageContainer = ctx.equivalent(source.eContainer(), hu.blackbelt.judo.meta.ui.PageContainer.class);
                    } catch (ClassCastException e) {
                        // ignore
                    }
                }
                if (pageContainer != null && !pageContainer.getChildren().isEmpty()) {
                    hu.blackbelt.judo.meta.ui.VisualElement firstChild = pageContainer.getChildren().get(0);
                    if (firstChild instanceof hu.blackbelt.judo.meta.ui.Flex) {
                        ((hu.blackbelt.judo.meta.ui.Flex) firstChild).getChildren().add(target);
                    }
                }
            } else if (source.eContainer() instanceof hu.blackbelt.judo.meta.esm.ui.Container) {
                hu.blackbelt.judo.meta.esm.ui.Container esmContainer =
                    (hu.blackbelt.judo.meta.esm.ui.Container) source.eContainer();
                hu.blackbelt.judo.meta.ui.VisualElement uiElement = getUiContainer(esmContainer, ctx);
                if (uiElement instanceof hu.blackbelt.judo.meta.ui.Container) {
                    ((hu.blackbelt.judo.meta.ui.Container) uiElement).getChildren().add(target);
                }
            }
        }
    }

    /**
     * Get the UI container equivalent for an ESM VisualElement.
     * Mirrors the uiContainer() operation from visualElement.eol.
     *
     * Note: Due to Zeta framework behavior with type matching, we need to safely
     * try to get the Flex equivalent and handle cases where a different type is returned.
     */
    private hu.blackbelt.judo.meta.ui.VisualElement getUiContainer(
            hu.blackbelt.judo.meta.esm.ui.VisualElement source,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (source instanceof TransferObjectForm || source instanceof TransferObjectTable
                || source instanceof TransferObjectView || source instanceof Group
                || source instanceof hu.blackbelt.judo.meta.esm.ui.TabBar) {
            // Try to get Flex equivalent, with type checking to handle framework quirks
            try {
                Object equiv = ctx.equivalent(source, Flex.class);
                if (equiv instanceof Flex) {
                    return (Flex) equiv;
                } else if (equiv != null) {
                    LOG.debug("Expected Flex but got {} for: {}", equiv.getClass().getSimpleName(), source.getName());
                }
            } catch (ClassCastException e) {
                LOG.debug("ClassCastException getting Flex equivalent for: {}", source.getName());
            }
            return null;
        } else if (source instanceof ActionGroup) {
            return ctx.equivalent(source, ButtonGroup.class);
        }
        LOG.warn("Missing UI container for: {}", source.getName());
        return null;
    }

    private ButtonGroup getBehaviourActionGroup(PageContainer pageContainer) {
        // Find or create behaviour action group
        for (ButtonGroup bg : pageContainer.getActionButtonGroups()) {
            if (bg.getName() != null && bg.getName().contains("Behaviour")) {
                return bg;
            }
        }
        // Return first group if exists
        if (!pageContainer.getActionButtonGroups().isEmpty()) {
            return pageContainer.getActionButtonGroups().get(0);
        }
        return null;
    }

    private ButtonGroup getBehaviourActionGroup(Flex flex) {
        // TODO: Flex.getActionButtonGroup() is not available in current meta-model
        // This needs to be addressed when the meta-model is updated
        return null;
    }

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

        // IMPORTANT: For inherited operations, we need to return the OperationType from
        // the container ClassType (ownerClass), not the original OperationType from ctx.equivalent.
        // The test expects CallOperationActionDefinition.getOperation() to match the
        // OperationType from ClassType.getOperations(), which for inherited operations
        // is a cloned OperationType.

        // First, try to find OperationType from ownerClass operations
        // This ensures we get the correct (possibly cloned) OperationType for inherited operations
        if (ownerClass != null) {
            for (OperationType existingOp : ownerClass.getOperations()) {
                if (op.getName().equals(existingOp.getName())) {
                    LOG.debug("mapOperationType: found {} in ownerClass {}", op.getName(), ownerClass.getName());
                    return existingOp;
                }
            }
        }

        // Fallback to getting OperationType via equivalence (for non-inherited operations)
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
     * Get the discriminator string for the operation form.
     * This is used to look up the correct action definition.
     */
    private String getDiscriminator(OperationForm source) {
        if (EsmOperationFormExtensions.hasInputParameter(source)) {
            if (EsmOperationFormExtensions.hasSelectorInput(source)) {
                // Mapped (selector) input - look for selector action definition
                return "OperationFormMappedInputCallSelectorOpenPageActionDefinition";
            } else {
                // Unmapped (form) input - look for form action definition
                return "OperationFormOpenPageUnmappedInputActionDefinition";
            }
        } else {
            // No input (possibly output only or parameterless)
            return "OperationFormCallActionDefinition";
        }
    }

    /**
     * Get the action definition for the operation form based on discriminator.
     * Mirrors getActionDefinitionForView from operationForm.eol.
     * Creates action definitions inline if lazy rule lookup fails.
     */
    private ActionDefinition getActionDefinitionForView(OperationForm source, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        ActorType actorType = ctx.getAttribute("actorType");

        if (EsmOperationFormExtensions.hasInputParameter(source)) {
            if (EsmOperationFormExtensions.hasSelectorInput(source)) {
                // Return OpenOperationInputSelectorActionDefinition
                try {
                    ActionDefinition result = ctx.equivalentDiscriminated(source, OpenOperationInputSelectorActionDefinition.class,
                        "OperationFormMappedInputCallSelectorOpenPageActionDefinition", null);
                    if (result != null) {
                        return result;
                    }
                } catch (Exception e) {
                    LOG.debug("Lazy rule lookup failed, creating inline: {}", e.getMessage());
                }
                // Create inline
                return createOpenOperationInputSelectorActionDefinition(source, actorType, ctx);
            } else {
                // Return OpenOperationInputFormActionDefinition
                try {
                    ActionDefinition result = ctx.equivalentDiscriminated(source, OpenOperationInputFormActionDefinition.class,
                        "OperationFormOpenPageUnmappedInputActionDefinition", null);
                    if (result != null) {
                        return result;
                    }
                } catch (Exception e) {
                    LOG.debug("Lazy rule lookup failed, creating inline: {}", e.getMessage());
                }
                // Create inline
                return createOpenOperationInputFormActionDefinition(source, actorType, ctx);
            }
        } else {
            // No input - return call action definition
            try {
                ActionDefinition result = ctx.equivalentDiscriminated(source, InputFormCallOperationActionDefinition.class,
                    "OperationFormCallActionDefinition", null);
                if (result != null) {
                    return result;
                }
            } catch (Exception e) {
                LOG.debug("Lazy rule lookup failed, creating inline: {}", e.getMessage());
            }
            // Create inline
            return createInputFormCallOperationActionDefinition(source, actorType, ctx);
        }
    }

    /**
     * Create OpenOperationInputSelectorActionDefinition inline.
     */
    private OpenOperationInputSelectorActionDefinition createOpenOperationInputSelectorActionDefinition(
            OperationForm source, ActorType actorType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        OpenOperationInputSelectorActionDefinition target = ctx.create(OpenOperationInputSelectorActionDefinition.class);
        IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormMappedInputCallSelectorOpenPageActionDefinition");
        target.setName(EsmVisualElementExtensions.fqName(source) + "::Open::Selector");
        LOG.debug("Created inline OpenOperationInputSelectorActionDefinition: {}", target.getName());
        return target;
    }

    /**
     * Create OpenOperationInputFormActionDefinition inline.
     */
    private OpenOperationInputFormActionDefinition createOpenOperationInputFormActionDefinition(
            OperationForm source, ActorType actorType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        OpenOperationInputFormActionDefinition target = ctx.create(OpenOperationInputFormActionDefinition.class);
        IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormOpenPageUnmappedInputActionDefinition");
        target.setName(EsmVisualElementExtensions.fqName(source) + "::Open::Operation::Form");
        LOG.debug("Created inline OpenOperationInputFormActionDefinition: {}", target.getName());
        return target;
    }

    /**
     * Create InputFormCallOperationActionDefinition inline.
     */
    private InputFormCallOperationActionDefinition createInputFormCallOperationActionDefinition(
            OperationForm source, ActorType actorType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        InputFormCallOperationActionDefinition target = ctx.create(InputFormCallOperationActionDefinition.class);
        IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormCallActionDefinition");
        target.setName(EsmVisualElementExtensions.fqName(source) + "::FormCall");

        // Set operation
        Operation op = getOperationMember(source);
        TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
        if (op != null && tot != null) {
            ClassType targetClass = ctx.equivalent(tot, ClassType.class);
            OperationType opType = mapOperationType(op, targetClass, source, ctx);
            target.setOperation(opType);
        }

        LOG.debug("Created inline InputFormCallOperationActionDefinition: {}", target.getName());
        return target;
    }

    // ==================== Enum Conversion Helpers ====================

    private hu.blackbelt.judo.meta.ui.Fit asUiFit(hu.blackbelt.judo.meta.esm.ui.Fit fit) {
        if (fit == null) {
            return hu.blackbelt.judo.meta.ui.Fit.LOOSE;
        }
        switch (fit) {
            case TIGHT:
                return hu.blackbelt.judo.meta.ui.Fit.TIGHT;
            case LOOSE:
                return hu.blackbelt.judo.meta.ui.Fit.LOOSE;
            default:
                return hu.blackbelt.judo.meta.ui.Fit.LOOSE;
        }
    }

    private hu.blackbelt.judo.meta.ui.Stretch asUiStretch(hu.blackbelt.judo.meta.esm.ui.Stretch stretch) {
        if (stretch == null) {
            return hu.blackbelt.judo.meta.ui.Stretch.NONE;
        }
        switch (stretch) {
            case NONE:
                return hu.blackbelt.judo.meta.ui.Stretch.NONE;
            case HORIZONTAL:
                return hu.blackbelt.judo.meta.ui.Stretch.HORIZONTAL;
            case VERTICAL:
                return hu.blackbelt.judo.meta.ui.Stretch.VERTICAL;
            case BOTH:
                return hu.blackbelt.judo.meta.ui.Stretch.BOTH;
            default:
                return hu.blackbelt.judo.meta.ui.Stretch.NONE;
        }
    }
}
