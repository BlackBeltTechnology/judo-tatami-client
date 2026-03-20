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
import hu.blackbelt.judo.meta.ui.ParameterlessCallOperationActionDefinition;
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

            Icon target = ctx.createTarget(Icon.class, source, "OperationFormVisualElementIcon");

            target.setIconName(source.getIconName());
            target.setName(source.getName() + "::Icon");

            return target;
        };
    }

    // ==================== Operation Form Visual Element ====================

    @TransformRule(
        name = OPERATION_FORM_VISUAL_ELEMENT,
        description = "Transform ESM OperationForm to UI Button"
    )
    @Greedy
    @Guard(method = "isValidOperationForm")
    public TransformFunction<OperationForm, Button> operationFormVisualElement() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Button target = ctx.createTarget(Button.class, source, OPERATION_FORM_VISUAL_ELEMENT);

            // ETL: var id = actorType.name + "/(esm/" + s.getId() + ")/OperationFormVisualElement"
            // Used as discriminator for equivalentDiscriminated calls
            String id = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormVisualElement";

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

            // Set isInCard - ETL: t.isInCard = s.isInCard() (from setVisualProperties)
            target.setIsInCard(EsmVisualElementExtensions.isInCard(source));

            // ETL: t.icon = s.equivalent("OperationFormVisualElementIcon")
            // Uses the lazy OperationFormVisualElementIcon rule - guard checks hasIcon
            Icon icon = ctx.equivalent(source, "OperationFormVisualElementIcon");
            if (icon != null) {
                target.setIcon(icon);
            }

            // Add to appropriate container
            addToContainer(source, target, ctx);

            // Set dataElement (operation type)
            Operation op = getOperationMember(source);
            TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
            if (op != null && tot != null) {
                ClassType classType = ctx.equivalent(tot, CLASS_TYPE);
                OperationType opType = mapOperationType(op, classType, source, ctx);
                target.setDataElement(opType);
            }

            // Set actionDefinition using discriminator
            String discriminator = getDiscriminator(source, ctx);
            ActionDefinition actionDef = getActionDefinitionForView(source, discriminator, ctx);
            if (actionDef != null) {
                target.setActionDefinition(actionDef);
            }

            // ETL: if (component.customImplementation.isDefined()) self.customImplementation = component.customImplementation
            if (source.eIsSet(source.eClass().getEStructuralFeature("customImplementation"))) {
                target.setCustomImplementation(source.isCustomImplementation());
            }

            // Set conditional properties (enabledBy, hiddenBy) - ETL: t.setVisualProperties(s)
            hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.ui.UiVisualElementExtensions.setConditionalProperties(
                    target, source, ctx);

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

            OpenOperationInputSelectorActionDefinition target = ctx.createTarget(OpenOperationInputSelectorActionDefinition.class, source, "OperationFormMappedInputCallSelectorOpenPageActionDefinition");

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

            OpenOperationInputFormActionDefinition target = ctx.createTarget(OpenOperationInputFormActionDefinition.class, source, "OperationFormOpenPageUnmappedInputActionDefinition");

            target.setName(EsmVisualElementExtensions.fqName(source) + "::Open::Operation::Form");

            LOG.debug("OperationFormOpenPageUnmappedInputActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Operation Form View Call Action Definition ====================

    @TransformRule(
        name = OPERATION_FORM_VIEW_CALL_ACTION_DEFINITION,
        description = "Transform ESM OperationForm to UI ParameterlessCallOperationActionDefinition for view/form context"
    )
    @Lazy
    @Greedy
    @Guard(method = "isNotTableOperation")
    public TransformFunction<OperationForm, ParameterlessCallOperationActionDefinition> operationFormViewCallActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            ParameterlessCallOperationActionDefinition target = ctx.createTarget(ParameterlessCallOperationActionDefinition.class, source, OPERATION_FORM_VIEW_CALL_ACTION_DEFINITION);

            target.setName(EsmVisualElementExtensions.fqName(source) + "::ViewOperation");

            // Get operation info
            Operation op = getOperationMember(source);
            TransferObjectType tot = getTransferObjectTypeForOperationForm(source);
            if (op != null && tot != null) {
                ClassType targetClass = ctx.equivalent(tot, CLASS_TYPE);
                OperationType opType = mapOperationType(op, targetClass, source, ctx);
                target.setOperation(opType);
                target.setTargetType(targetClass);
            }

            LOG.debug("OperationFormViewCallActionDefinition: {}", target.getName());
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

            InputFormCallOperationActionDefinition target = ctx.createTarget(InputFormCallOperationActionDefinition.class, source, "OperationFormCallActionDefinition");

            target.setName(EsmVisualElementExtensions.fqName(source) + "::FormCall");

            // Set operation (with menu operation fallback)
            Operation op = getOperationMember(source);
            TransferObjectType tot = getTransferObjectTypeForOperationForm(source);
            if (op != null && tot != null) {
                ClassType targetClass = ctx.equivalent(tot, CLASS_TYPE);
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

            GetTemplateActionDefinition target = ctx.createTarget(GetTemplateActionDefinition.class, source, "OperationFormGetTemplateActionDefinition");

            target.setName(EsmVisualElementExtensions.fqName(source) + "::GetTemplate");

            // Set targetType from operation input target
            Operation op = getOperationMember(source);
            if (op != null && op.getInput() != null && op.getInput().getTarget() != null) {
                Object inputTarget = op.getInput().getTarget();
                if (inputTarget instanceof TransferObjectType) {
                    ClassType targetType = ctx.equivalent((TransferObjectType) inputTarget, CLASS_TYPE);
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

            Icon target = ctx.createTarget(Icon.class, source, "OperationFormCallButtonIcon");

            target.setIconName(source.getIconName());
            target.setName(source.getName() + "::Icon");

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

            Button target = ctx.createTarget(Button.class, source, "OperationFormCallButton");


            // ETL: t.icon = s.equivalent("OperationFormCallButtonIcon")
            // Uses the lazy OperationFormCallButtonIcon rule - guard checks hasIcon
            Icon icon = ctx.equivalent(source, "OperationFormCallButtonIcon");
            if (icon != null) {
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
                classType = ctx.equivalent(tot, CLASS_TYPE);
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
                String inlineId = ctx.buildSourceBasedId(source, "InlineCallOperationActionDefinition");
                actionDef = ctx.createTarget(InputFormCallOperationActionDefinition.class, inlineId);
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

            Action target = ctx.createTarget(Action.class, source, "OperationFormCallAction");

            target.setName(EsmVisualElementExtensions.fqName(source) + "::OperationFormCallAction");

            // Set actionDefinition - required field, caller may override with discriminated version
            String discriminator = actorType != null
                ? actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationForm"
                : null;
            ActionDefinition actionDef = getActionDefinitionForView(source, discriminator, ctx);
            if (actionDef != null) {
                target.setActionDefinition(actionDef);
            } else {
                // Fallback: create inline ActionDefinition
                String fallbackId = ctx.buildSourceBasedId(source, "FallbackCallOperationActionDefinition");
                InputFormCallOperationActionDefinition fallbackDef = ctx.createTarget(InputFormCallOperationActionDefinition.class, fallbackId);
                fallbackDef.setName(EsmVisualElementExtensions.fqName(source) + "::CallOperation");
                target.setActionDefinition(fallbackDef);
                LOG.debug("OperationFormCallAction: Created fallback ActionDefinition for: {}", EsmVisualElementExtensions.fqName(source));
            }

            // Set targetPageDefinition based on input/output parameters
            // ETL: s.equivalent("RuleName") - plain equivalent by rule name (NOT discriminated)
            if (EsmOperationFormExtensions.hasInputParameter(source)) {
                if (EsmOperationFormExtensions.hasSelectorInput(source)) {
                    // Has selector (mapped) input
                    if (source.eContainer() instanceof MenuItemOperation) {
                        PageDefinition selectorPage = (PageDefinition) ctx.equivalent(source,
                            "OperationFormMappedInputSelectorCallOperationPageDefinitionForMenuOperations");
                        target.setTargetPageDefinition(selectorPage);
                    } else {
                        PageDefinition selectorPage = (PageDefinition) ctx.equivalent(source,
                            "OperationFormMappedInputSelectorCallOperationPageDefinition");
                        target.setTargetPageDefinition(selectorPage);
                    }
                } else {
                    // Has unmapped (form) input
                    PageDefinition formPage = (PageDefinition) ctx.equivalent(source,
                        "OperationUnmappedInputPageDefinition");
                    target.setTargetPageDefinition(formPage);
                }
            } else if (EsmOperationFormExtensions.hasOutputParameter(source)) {
                // No input but has output
                PageDefinition outputPage = (PageDefinition) ctx.equivalent(source,
                    "OperationOutputPageDefinition");
                target.setTargetPageDefinition(outputPage);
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

            AccessBasedNavigation target = ctx.createTarget(AccessBasedNavigation.class, source, "OperationFormPostCallAccessNavigation");

            String id = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormPostCallAccessNavigation";

            // Set accessRelation from postCallAccessNavigation
            Access postCallAccess = source.getPostCallAccessNavigation();
            if (postCallAccess != null) {
                // Get accessRelation - guard already verified it exists - use named equivalent
                RelationType accessRelation = (RelationType) ctx.equivalent(postCallAccess, ACCESS);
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
                ClassType classType = ctx.equivalent(tot, CLASS_TYPE);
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
        RelationType accessRelation = (RelationType) ctx.equivalent(postCallAccess, ACCESS);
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

    /**
     * Guard for view/form OperationForms — fires only when NOT inside a TableOperation.
     * ETL: guard: not s.eContainer().isKindOf(ESM!esm::ui::TableOperation)
     */
    public boolean isNotTableOperation(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof OperationForm)) {
            return false;
        }
        OperationForm source = (OperationForm) eObject;
        return !(source.eContainer() instanceof hu.blackbelt.judo.meta.esm.ui.TableOperation);
    }

    // ==================== Helper Methods ====================

    private void addToContainer(OperationForm source, Button target,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // Check if actionContainer is defined
        if (source.getActionContainer() != null) {
            PageContainer pageContainer = null;
            if (source.getActionContainer() instanceof TransferObjectForm) {
                // Use named lookup for TransferObjectForm
                pageContainer = ctx.equivalent(source.getActionContainer(), TRANSFER_OBJECT_FORM_PAGE_CONTAINER);
            } else if (source.getActionContainer() instanceof TransferObjectView) {
                // Use named lookup for TransferObjectView
                pageContainer = ctx.equivalent(source.getActionContainer(), TRANSFER_OBJECT_VIEW_PAGE_CONTAINER);
            } else if (source.getActionContainer() instanceof TransferObjectTable) {
                // Use named lookup for TransferObjectTable
                pageContainer = ctx.equivalent(source.getActionContainer(), TRANSFER_OBJECT_TABLE_PAGE_CONTAINER);
            } else if (source.getActionContainer() instanceof Group) {
                Group group = (Group) source.getActionContainer();
                if (group.isFrame()) {
                    // For Group, use named lookup for Flex (GROUP rule produces Flex)
                    Flex flex = ctx.equivalent(group, GROUP);
                    if (flex != null) {
                        ButtonGroup behaviourGroup = getBehaviourActionGroup(flex);
                        if (behaviourGroup != null) {
                            behaviourGroup.getButtons().add(target);
                        }
                    }
                }
                return; // Group case handled above
            }

            if (pageContainer != null) {
                ButtonGroup behaviourGroup = getBehaviourActionGroup(pageContainer);
                if (behaviourGroup != null) {
                    behaviourGroup.getButtons().add(target);
                }
            }
        } else {
            // Add to parent container
            // ETL: s.eContainer.uiContainer().children.add(t) or s.eContainer.uiContainer().buttons.add(t)
            if (source.eContainer() instanceof ActionGroup) {
                // ETL: s.eContainer.uiContainer().buttons.add(t) — uiContainer() for ActionGroup returns ButtonGroup
                ButtonGroup buttonGroup = ctx.equivalent(source.eContainer(), BUTTON_GROUP);
                if (buttonGroup != null) {
                    buttonGroup.getButtons().add(target);
                }
            } else if (source.eContainer() instanceof hu.blackbelt.judo.meta.esm.ui.VisualElement) {
                // ETL: s.eContainer.uiContainer().children.add(t) — uiContainer() returns the Flex equivalent
                hu.blackbelt.judo.meta.ui.VisualElement uiElement = getUiContainer(
                    (hu.blackbelt.judo.meta.esm.ui.VisualElement) source.eContainer(), ctx);
                if (uiElement instanceof hu.blackbelt.judo.meta.ui.Container) {
                    ((hu.blackbelt.judo.meta.ui.Container) uiElement).getChildren().add(target);
                }
            }
        }
    }

    /**
     * Delegates to the shared uiContainer() dispatch in UiVisualElementExtensions.
     */
    private hu.blackbelt.judo.meta.ui.VisualElement getUiContainer(
            hu.blackbelt.judo.meta.esm.ui.VisualElement source,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        return hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.ui.UiVisualElementExtensions.getUiContainer(source, ctx);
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
     * For menu operations, falls back to MenuItemOperation.targetOperation.
     */
    private Operation getOperationMember(OperationForm source) {
        if (source.getOperationReference() != null) {
            return source.getOperationReference().getMember();
        }
        // Fallback for menu operations
        if (source.eContainer() instanceof hu.blackbelt.judo.meta.esm.ui.MenuItemOperation) {
            return ((hu.blackbelt.judo.meta.esm.ui.MenuItemOperation) source.eContainer()).getTargetOperation();
        }
        return null;
    }

    /**
     * Get the TransferObjectType for an OperationForm.
     * For regular operations, walks up the containment hierarchy.
     * For menu operations, uses MenuItemOperation.targetTransferObjectType.
     */
    private TransferObjectType getTransferObjectTypeForOperationForm(OperationForm source) {
        TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
        if (tot == null && source.eContainer() instanceof hu.blackbelt.judo.meta.esm.ui.MenuItemOperation) {
            tot = ((hu.blackbelt.judo.meta.esm.ui.MenuItemOperation) source.eContainer()).getTargetTransferObjectType();
        }
        return tot;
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
            OperationType opType = ctx.equivalent(op, OPERATION_TYPE);
            if (opType != null) {
                return opType;
            }
        } catch (Exception e) {
            LOG.debug("Could not find OperationType equivalent for: {}", op.getName());
        }

        // No inline fallback creation - trust the transformation rules
        return null;
    }

    /**
     * Get the discriminator string for the operation form.
     * This is used to look up the correct action definition.
     */
    private String getDiscriminator(OperationForm source, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // ETL: self.getOperationFormDiscriminator() = actorType.name + "/(esm/" + self.getId() + ")/OperationForm"
        ActorType actorType = ctx.getAttribute("actorType");
        String actorName = actorType != null ? actorType.getName() : "";
        return actorName + "/(esm/" + IdExtensions.getId(source) + ")/OperationForm";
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
                ActionDefinition result = null;
                try {
                    result = ctx.equivalentDiscriminated(source, OpenOperationInputFormActionDefinition.class,
                        "OperationFormOpenPageUnmappedInputActionDefinition", null);
                } catch (Exception e) {
                    LOG.debug("Lazy rule lookup failed, creating inline: {}", e.getMessage());
                }
                if (result == null) {
                    result = createOpenOperationInputFormActionDefinition(source, actorType, ctx);
                }
                // ETL: ret.formFor = self.equivalentDiscriminated("OperationFormCallActionDefinition", self.getReferrerDiscriminator())
                if (result instanceof OpenOperationInputFormActionDefinition) {
                    String referrerDiscriminator = getReferrerDiscriminator(source, ctx);
                    try {
                        InputFormCallOperationActionDefinition formFor = ctx.equivalentDiscriminated(source,
                            InputFormCallOperationActionDefinition.class, "OperationFormCallActionDefinition", referrerDiscriminator);
                        ((OpenOperationInputFormActionDefinition) result).setFormFor(formFor);
                    } catch (Exception e) {
                        LOG.debug("Could not set formFor: {}", e.getMessage());
                    }
                }
                return result;
            }
        } else {
            // No input - return ParameterlessCallOperationActionDefinition
            // ETL: ret = self.equivalentDiscriminated("OperationFormViewCallActionDefinition", discriminatorId)
            try {
                ActionDefinition result = ctx.equivalentDiscriminated(source, ParameterlessCallOperationActionDefinition.class,
                    OPERATION_FORM_VIEW_CALL_ACTION_DEFINITION, discriminator);
                if (result != null) {
                    return result;
                }
            } catch (Exception e) {
                LOG.debug("Lazy rule lookup failed, creating inline: {}", e.getMessage());
            }
            // Create inline
            return createParameterlessCallOperationActionDefinition(source, actorType, ctx);
        }
    }

    /**
     * Get the referrer discriminator for an operation form.
     * ETL: actorType.name + "/(esm/" + self.getOperationReference().getMember().input.target.form.getId() + ")/TransferObjectForm"
     */
    private String getReferrerDiscriminator(OperationForm source, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        ActorType actorType = ctx.getAttribute("actorType");
        String actorName = actorType != null ? actorType.getName() : "";
        try {
            hu.blackbelt.judo.meta.esm.operation.Operation op = source.getOperationReference().getMember();
            if (op != null && op.getInput() != null && op.getInput().getTarget() != null) {
                hu.blackbelt.judo.meta.esm.structure.TransferObjectType inputTarget =
                    (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) op.getInput().getTarget();
                if (inputTarget.getForm() != null) {
                    return actorName + "/(esm/" + IdExtensions.getId(inputTarget.getForm()) + ")/TransferObjectForm";
                }
            }
        } catch (Exception e) {
            LOG.debug("getReferrerDiscriminator failed: {}", e.getMessage());
        }
        return null;
    }

    /**
     * Create OpenOperationInputSelectorActionDefinition inline.
     */
    private OpenOperationInputSelectorActionDefinition createOpenOperationInputSelectorActionDefinition(
            OperationForm source, ActorType actorType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, "OpenOperationInputSelectorActionDefinition");
        OpenOperationInputSelectorActionDefinition target = ctx.createTarget(OpenOperationInputSelectorActionDefinition.class, id);
        target.setName(EsmVisualElementExtensions.fqName(source) + "::Open::Selector");
        LOG.debug("Created inline OpenOperationInputSelectorActionDefinition: {}", target.getName());
        return target;
    }

    /**
     * Create OpenOperationInputFormActionDefinition inline.
     */
    private OpenOperationInputFormActionDefinition createOpenOperationInputFormActionDefinition(
            OperationForm source, ActorType actorType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, "OpenOperationInputFormActionDefinition");
        OpenOperationInputFormActionDefinition target = ctx.createTarget(OpenOperationInputFormActionDefinition.class, id);
        target.setName(EsmVisualElementExtensions.fqName(source) + "::Open::Operation::Form");
        LOG.debug("Created inline OpenOperationInputFormActionDefinition: {}", target.getName());
        return target;
    }

    /**
     * Create InputFormCallOperationActionDefinition inline.
     */
    private InputFormCallOperationActionDefinition createInputFormCallOperationActionDefinition(
            OperationForm source, ActorType actorType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, "InputFormCallOperationActionDefinition");
        InputFormCallOperationActionDefinition target = ctx.createTarget(InputFormCallOperationActionDefinition.class, id);
        target.setName(EsmVisualElementExtensions.fqName(source) + "::FormCall");

        // Set operation
        Operation op = getOperationMember(source);
        TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
        if (op != null && tot != null) {
            ClassType targetClass = ctx.equivalent(tot, CLASS_TYPE);
            OperationType opType = mapOperationType(op, targetClass, source, ctx);
            target.setOperation(opType);
        }

        LOG.debug("Created inline InputFormCallOperationActionDefinition: {}", target.getName());
        return target;
    }

    /**
     * Create ParameterlessCallOperationActionDefinition inline.
     * Used for operations without input parameters (view context).
     */
    private ParameterlessCallOperationActionDefinition createParameterlessCallOperationActionDefinition(
            OperationForm source, ActorType actorType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, "ParameterlessCallOperationActionDefinition");
        ParameterlessCallOperationActionDefinition target = ctx.createTarget(ParameterlessCallOperationActionDefinition.class, id);
        target.setName(EsmVisualElementExtensions.fqName(source) + "::TableOperation");
        // ETL: OperationFormTableNonBulkCallActionDefinition does NOT extend AbstractVisualElementActionDefinition
        // so sourceId is NOT set

        // Set operation
        Operation op = getOperationMember(source);
        TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
        if (op != null && tot != null) {
            ClassType targetClass = ctx.equivalent(tot, CLASS_TYPE);
            OperationType opType = mapOperationType(op, targetClass, source, ctx);
            target.setOperation(opType);
            target.setTargetType(targetClass);
        }

        LOG.debug("Created inline ParameterlessCallOperationActionDefinition: {}", target.getName());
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
