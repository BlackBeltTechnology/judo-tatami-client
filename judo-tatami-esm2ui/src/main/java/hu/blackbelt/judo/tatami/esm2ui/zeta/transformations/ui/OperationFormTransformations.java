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
import hu.blackbelt.judo.meta.esm.ui.ActionGroup;
import hu.blackbelt.judo.meta.esm.ui.Group;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.TableOperation;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectForm;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectTable;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;
import hu.blackbelt.judo.meta.ui.Action;
import hu.blackbelt.judo.meta.ui.Button;
import hu.blackbelt.judo.meta.ui.ButtonGroup;
import hu.blackbelt.judo.meta.ui.Confirmation;
import hu.blackbelt.judo.meta.ui.CustomActionDefinition;
import hu.blackbelt.judo.meta.ui.Flex;
import hu.blackbelt.judo.meta.ui.GetTemplateActionDefinition;
import hu.blackbelt.judo.meta.ui.Icon;
import hu.blackbelt.judo.meta.ui.InputFormCallOperationActionDefinition;
import hu.blackbelt.judo.meta.ui.OpenOperationInputFormActionDefinition;
import hu.blackbelt.judo.meta.ui.OpenOperationInputSelectorActionDefinition;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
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

            // Set visual properties
            target.setName(source.getName());
            if (source.getLabel() != null) {
                target.setLabel(source.getLabel());
            }

            // Set icon
            Icon icon = ctx.equivalent(source, Icon.class);
            target.setIcon(icon);

            // Add to appropriate container
            addToContainer(source, target, ctx);

            // Set tooltip if defined
            if (source.getTooltipText() != null) {
                target.setTooltipText(source.getTooltipText());
            }

            // Set confirmation if message is defined
            if (source.getConfirmationMessage() != null && !source.getConfirmationMessage().trim().isEmpty()) {
                Confirmation confirmation = ctx.equivalentDiscriminated(source, Confirmation.class, OPERATION_FORM_CONFIRMATION, id);
                target.setConfirmation(confirmation);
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
    public TransformFunction<OperationForm, Button> operationFormCallButton() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Button target = ctx.createTarget(Button.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormCallButton");

            Icon icon = ctx.equivalentDiscriminated(source, Icon.class, "OperationFormCallButtonIcon", null);
            target.setIcon(icon);

            target.setName(EsmVisualElementExtensions.fqName(source) + "::OperationFormCallButton");
            target.setLabel("Submit");
            target.setButtonStyle("contained");

            if (source.getTooltipText() != null) {
                target.setTooltipText(source.getTooltipText());
            }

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

            LOG.debug("OperationFormCallAction: {}", target.getName());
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

        // Must have a transfer object type
        if (EsmVisualElementExtensions.getTransferObjectType(source) == null) {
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
            if (source.eContainer() instanceof ActionGroup) {
                ButtonGroup buttonGroup = ctx.equivalent(source.eContainer(), ButtonGroup.class);
                if (buttonGroup != null) {
                    buttonGroup.getButtons().add(target);
                }
            } else if (source.eContainer() instanceof TableOperation) {
                hu.blackbelt.judo.meta.ui.Container uiContainer = ctx.equivalent(source.eContainer(),
                    hu.blackbelt.judo.meta.ui.Container.class);
                if (uiContainer != null) {
                    uiContainer.getChildren().add(target);
                }
            } else if (source.eContainer() instanceof hu.blackbelt.judo.meta.esm.ui.Container) {
                hu.blackbelt.judo.meta.esm.ui.Container esmContainer =
                    (hu.blackbelt.judo.meta.esm.ui.Container) source.eContainer();
                hu.blackbelt.judo.meta.ui.Container uiContainer = ctx.equivalent(esmContainer,
                    hu.blackbelt.judo.meta.ui.Container.class);
                if (uiContainer != null) {
                    uiContainer.getChildren().add(target);
                }
            }
        }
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
}
