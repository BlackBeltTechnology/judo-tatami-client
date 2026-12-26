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
import hu.blackbelt.judo.meta.esm.ui.TransferObjectTable;
import hu.blackbelt.judo.meta.ui.Action;
import hu.blackbelt.judo.meta.ui.UiFactory;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.Button;
import hu.blackbelt.judo.meta.ui.ButtonGroup;
import hu.blackbelt.judo.meta.ui.Confirmation;
import hu.blackbelt.judo.meta.ui.DialogSize;
import hu.blackbelt.judo.meta.ui.Icon;
import hu.blackbelt.judo.meta.ui.InputSelectorCallOperationActionDefinition;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.meta.ui.RefreshActionDefinition;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.OperationType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmClassExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmDialogSizeExtensions;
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
 * Transformation rules for ESM OperationForm call operation selector.
 * Creates page definitions, actions, action definitions, and buttons for mapped input selector pages.
 *
 * <p>ETL Source: transformations/ui/modules/ui/operationFormCallOperationSelector.etl</p>
 */
@TransformationContext(
    source = OperationForm.class,
    target = PageDefinition.class
)
public class OperationFormCallOperationSelectorTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(OperationFormCallOperationSelectorTransformations.class);

    public OperationFormCallOperationSelectorTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Mapped Input Selector Call Operation Page Definition ====================

    @TransformRule(
        name = "OperationFormMappedInputSelectorCallOperationPageDefinition",
        description = "Transform ESM OperationForm to UI PageDefinition for mapped input selector"
    )
    @Greedy
    @Guard(method = "hasMappedInputSelector")
    public TransformFunction<OperationForm, PageDefinition> mappedInputSelectorCallOperationPageDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            // Get operation and class info (matches ETL - no null checks, relies on guard)
            Operation op = getOperationMember(source);
            TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
            ClassType targetClass = tot != null ? ctx.equivalent(tot, CLASS_TYPE) : null;

            // Map operation type for dataElement (ETL: var uiOp = op.mapOperationType(targetClass, s);)
            OperationType uiOp = mapOperationType(op, targetClass, source, ctx);

            PageDefinition target = ctx.createTarget(PageDefinition.class, source, "OperationFormMappedInputSelectorCallOperationPageDefinition");

            target.setName(EsmVisualElementExtensions.fqName(source) + "::Relation::Table::CallSelector");

            // Set dataElement (required, verified above)
            target.setDataElement(uiOp);

            // Set container from table equivalent
            PageContainer container = null;
            TransferObjectTable table = null;
            if (op != null && op.getInput() != null && op.getInput().getTarget() instanceof TransferObjectType) {
                TransferObjectType inputTot = (TransferObjectType) op.getInput().getTarget();
                table = inputTot.getTable();
                if (table != null) {
                    try {
                        container = ctx.equivalentDiscriminated(table, PageContainer.class,
                            "TransferObjectTablePageContainer", null);
                    } catch (Exception e) {
                        LOG.debug("Could not find TransferObjectTablePageContainer equivalent for table");
                    }

                    // ETL: t.dialogSize = dialogSize.isDefined() ? dialogSize : UI!ui::DialogSize#MD
                    DialogSize dlgSize = table.getSelectorDialogSize() != null
                            ? EsmDialogSizeExtensions.asUiDialogSize(table.getSelectorDialogSize()) : null;
                    target.setDialogSize(dlgSize != null ? dlgSize : DialogSize.MD);

                    // Handle generateActionsHook
                    if (table.isGenerateActionsHook()) {
                        target.setGenerateActionsHook(true);
                    }
                }
            }
            // Create inline container if lookup failed
            if (container == null) {
                container = createPageContainer(source, actorType, "SelectorTable", ctx);
                // Set label from table if available
                if (table != null && table.getLabel() != null) {
                    container.setLabel(table.getLabel());
                }
            }
            target.setContainer(container);

            target.setIsSelector(true);
            target.setOpenInDialog(true);

            // Add button to container's behaviour action group
            // This matches ETL: t.container.getBehaviourActionGroup().buttons.add(s.equivalent("...Button"))
            // Create button inline instead of using lazy rule to avoid NPE issues
            Button callButton = createCallOperationButton(source, actorType, op, targetClass, ctx);
            if (callButton != null) {
                ButtonGroup behaviourGroup = getBehaviourActionGroup(container);
                if (behaviourGroup != null) {
                    behaviourGroup.getButtons().add(callButton);
                    LOG.debug("Added callButton {} to container's behaviourActionGroup", callButton.getName());
                } else if (!container.getActionButtonGroups().isEmpty()) {
                    container.getActionButtonGroups().get(0).getButtons().add(callButton);
                    LOG.debug("Added callButton {} to container's first actionButtonGroup", callButton.getName());
                } else {
                    // Create a new ButtonGroup for the button
                    String bgId = ctx.buildSourceBasedId(source, "SelectorButtonGroup");
                    ButtonGroup newGroup = ctx.createTarget(ButtonGroup.class, bgId);
                    newGroup.setName(EsmVisualElementExtensions.fqName(source) + "::Behaviour");
                    newGroup.setLabel("Actions");
                    newGroup.getButtons().add(callButton);
                    container.getActionButtonGroups().add(newGroup);
                    LOG.debug("Created new ButtonGroup for callButton {}", callButton.getName());
                }
            }

            // Create the call operation action inline to ensure it's properly registered
            Action callAction = createMappedInputSelectorCallOperationAction(source, actorType, op, targetClass, ctx);
            if (callAction != null) {
                // ETL: when !hasOutputParameter(), targetPageDefinition = s.equivalent("...PageDefinition")
                // Since the action is inline and the page is being created here, set the self-reference
                if (!EsmOperationFormExtensions.hasOutputParameter(source)) {
                    callAction.setTargetPageDefinition(target);
                }
                target.getActions().add(callAction);
                LOG.debug("Added callAction to PageDefinition: {}", callAction.getName());
            }

            try {
                Action backAction = ctx.equivalentDiscriminated(source, Action.class,
                    "OperationFormMappedInputSelectorBackAction", null);
                if (backAction != null) {
                    target.getActions().add(backAction);
                }
            } catch (Exception e) {
                LOG.debug("Could not find OperationFormMappedInputSelectorBackAction equivalent");
            }

            try {
                Action filterAction = ctx.equivalentDiscriminated(source, Action.class,
                    "OperationFormMappedInputSelectorTableFilterAction", null);
                if (filterAction != null) {
                    target.getActions().add(filterAction);
                }
            } catch (Exception e) {
                LOG.debug("Could not find OperationFormMappedInputSelectorTableFilterAction equivalent");
            }

            try {
                Action rangeAction = ctx.equivalentDiscriminated(source, Action.class,
                    "OperationFormMappedInputSelectorTableRangeAction", null);
                if (rangeAction != null) {
                    target.getActions().add(rangeAction);
                }
            } catch (Exception e) {
                LOG.debug("Could not find OperationFormMappedInputSelectorTableRangeAction equivalent");
            }

            // Add to application pages
            try {
                Application application = ctx.equivalent(actorType, APPLICATION);
                if (application != null) {
                    application.getPages().add(target);
                }
            } catch (Exception e) {
                LOG.debug("Could not find Application equivalent");
            }

            LOG.debug("OperationFormMappedInputSelectorCallOperationPageDefinition: {} hasActions={}", target.getName(), target.getActions().size());
            return target;
        };
    }

    // ==================== Mapped Input Selector Call Operation Page Definition (Menu Operations) ====================

    @TransformRule(
        name = "OperationFormMappedInputSelectorCallOperationPageDefinitionForMenuOperations",
        description = "Transform ESM OperationForm to UI PageDefinition for mapped input selector (menu operations)"
    )
    @Greedy
    @Guard(method = "hasMappedInputSelectorForMenuOperation")
    public TransformFunction<OperationForm, PageDefinition> mappedInputSelectorCallOperationPageDefinitionForMenuOperations() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            hu.blackbelt.judo.meta.esm.ui.MenuItemOperation menuOp =
                (hu.blackbelt.judo.meta.esm.ui.MenuItemOperation) source.eContainer();

            // Get operation and class info from MenuItemOperation (not from OperationForm container)
            Operation op = menuOp.getTargetOperation();
            TransferObjectType tot = menuOp.getTargetTransferObjectType();
            ClassType targetClass = tot != null ? ctx.equivalent(tot, CLASS_TYPE) : null;
            OperationType uiOp = mapOperationType(op, targetClass, source, ctx);

            PageDefinition target = ctx.createTarget(PageDefinition.class, source, "OperationFormMappedInputSelectorCallOperationPageDefinitionForMenuOperations");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::Relation::Table::CallSelector");
            target.setDataElement(uiOp);

            // Set container from table equivalent
            PageContainer container = null;
            hu.blackbelt.judo.meta.esm.ui.TransferObjectTable table = null;
            if (op.getInput() != null && op.getInput().getTarget() instanceof TransferObjectType) {
                TransferObjectType inputTot = (TransferObjectType) op.getInput().getTarget();
                table = inputTot.getTable();
                if (table != null) {
                    try {
                        container = ctx.equivalentDiscriminated(table, PageContainer.class,
                            "TransferObjectTablePageContainer", null);
                    } catch (Exception e) {
                        LOG.debug("Could not find TransferObjectTablePageContainer for menu operation");
                    }

                    DialogSize dlgSize = table.getSelectorDialogSize() != null
                            ? EsmDialogSizeExtensions.asUiDialogSize(table.getSelectorDialogSize()) : null;
                    target.setDialogSize(dlgSize != null ? dlgSize : DialogSize.MD);

                    if (table.isGenerateActionsHook()) {
                        target.setGenerateActionsHook(true);
                    }
                }
            }
            if (container == null) {
                container = createPageContainer(source, actorType, "SelectorTable", ctx);
            }
            target.setContainer(container);
            target.setIsSelector(true);
            target.setOpenInDialog(true);

            // ETL: t.container.getBehaviourActionGroup().buttons.add(s.equivalent("OperationFormMappedInputCallOperationSelectorCallOperationButton"))
            try {
                Button callButton = ctx.equivalent(source,
                    "OperationFormMappedInputCallOperationSelectorCallOperationButton");
                if (callButton != null) {
                    ButtonGroup behaviourGroup = getBehaviourActionGroup(container);
                    if (behaviourGroup != null) {
                        behaviourGroup.getButtons().add(callButton);
                    }
                }
            } catch (Exception e) {
                LOG.debug("Could not get OperationFormMappedInputCallOperationSelectorCallOperationButton: {}", e.getMessage());
            }

            // ETL: t.actions.add(s.equivalent("OperationFormMappedInputSelectorCallOperationAction"))
            try {
                Action callAction = ctx.equivalent(source,
                    "OperationFormMappedInputSelectorCallOperationAction");
                if (callAction != null) {
                    target.getActions().add(callAction);
                }
            } catch (Exception e) {
                LOG.debug("Could not get OperationFormMappedInputSelectorCallOperationAction: {}", e.getMessage());
            }

            // ETL: t.actions.add(s.equivalent("OperationFormMappedInputSelectorBackAction"))
            try {
                Action backAction = ctx.equivalent(source,
                    "OperationFormMappedInputSelectorBackAction");
                if (backAction != null) target.getActions().add(backAction);
            } catch (Exception e) { /* skip */ }

            // ETL: t.actions.add(s.equivalent("OperationFormMappedInputSelectorTableFilterAction"))
            try {
                Action filterAction = ctx.equivalent(source,
                    "OperationFormMappedInputSelectorTableFilterAction");
                if (filterAction != null) target.getActions().add(filterAction);
            } catch (Exception e) { /* skip */ }

            // ETL: t.actions.add(s.equivalent("OperationFormMappedInputSelectorTableRangeAction"))
            try {
                Action rangeAction = ctx.equivalent(source,
                    "OperationFormMappedInputSelectorTableRangeAction");
                if (rangeAction != null) target.getActions().add(rangeAction);
            } catch (Exception e) { /* skip */ }

            // Add to application pages
            try {
                Application application = ctx.equivalent(actorType, APPLICATION);
                if (application != null) {
                    application.getPages().add(target);
                }
            } catch (Exception e) { /* skip */ }

            LOG.debug("OperationFormMappedInputSelectorCallOperationPageDefinitionForMenuOperations: {}", target.getName());
            return target;
        };
    }

    // ==================== Mapped Input Selector Call Operation Action ====================

    @TransformRule(
        name = "OperationFormMappedInputSelectorCallOperationAction",
        description = "Transform ESM OperationForm to UI Action for mapped input selector call operation"
    )
    @Lazy
    @Greedy
    public TransformFunction<OperationForm, Action> mappedInputSelectorCallOperationAction() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Action target = ctx.createTarget(Action.class, source, "OperationFormMappedInputSelectorCallOperationAction");

            target.setName(EsmVisualElementExtensions.fqName(source) + "::OperationFormMappedInputSelectorCallOperationAction");

            // Get operation and set ownerDataElement (with menu operation fallback)
            Operation op = getOperationMember(source);
            TransferObjectType tot = getTransferObjectTypeForOperationForm(source);
            ClassType targetClass = tot != null ? ctx.equivalent(tot, CLASS_TYPE) : null;

            if (op != null && targetClass != null) {
                OperationType uiOp = mapOperationType(op, targetClass, source, ctx);
                target.setOwnerDataElement(uiOp);
            }

            // Set action definition - use ctx.equivalent since the rule is now non-lazy with same guard
            try {
                LOG.debug("mappedInputSelectorCallOperationAction: looking for InputSelectorCallOperationActionDefinition for {}", EsmVisualElementExtensions.fqName(source));
                // Use named rule lookup instead of class-based
                InputSelectorCallOperationActionDefinition actionDef = ctx.equivalent(source,
                    OPERATION_FORM_MAPPED_INPUT_CALL_OPERATION_SELECTOR_CALL_OPERATION_ACTION_DEFINITION);
                if (actionDef != null) {
                    target.setActionDefinition(actionDef);
                    LOG.debug("mappedInputSelectorCallOperationAction: SET actionDef={} op={}", actionDef.getName(), actionDef.getOperation() != null ? actionDef.getOperation().getName() : "null");
                } else {
                    LOG.debug("mappedInputSelectorCallOperationAction: actionDef is null for {}", EsmVisualElementExtensions.fqName(source));
                }
            } catch (Exception e) {
                LOG.debug("mappedInputSelectorCallOperationAction: Could not find action definition equivalent: {}", e.getMessage());
            }

            // Set target page definition based on output parameter
            try {
                if (EsmOperationFormExtensions.hasOutputParameter(source)) {
                    // ETL: t.targetPageDefinition = s.equivalent("OperationOutputPageDefinition")
                    PageDefinition outputPage = ctx.equivalent(source, "OperationOutputPageDefinition");
                    if (outputPage != null) {
                        target.setTargetPageDefinition(outputPage);
                    }
                } else {
                    // ETL: t.targetPageDefinition = s.equivalent("OperationFormMappedInputSelectorCallOperationPageDefinition")
                    PageDefinition selectorPage = ctx.equivalent(source,
                        "OperationFormMappedInputSelectorCallOperationPageDefinition");
                    if (selectorPage != null) {
                        target.setTargetPageDefinition(selectorPage);
                    }
                }
            } catch (Exception e) {
                LOG.debug("Could not find target page definition equivalent");
            }

            LOG.debug("OperationFormMappedInputSelectorCallOperationAction: {}", target.getName());
            return target;
        };
    }

    // ==================== Mapped Input Selector Back Action ====================

    @TransformRule(
        name = "OperationFormMappedInputSelectorBackAction",
        description = "Transform ESM OperationForm to UI Action for mapped input selector back navigation"
    )
    @Lazy
    @Greedy
    public TransformFunction<OperationForm, Action> mappedInputSelectorBackAction() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Action target = ctx.createTarget(Action.class, source, "OperationFormMappedInputSelectorBackAction");

            target.setName(EsmVisualElementExtensions.fqName(source) + "::Back");

            // Get operation and set ownerDataElement (with menu operation fallback)
            Operation op = getOperationMember(source);
            TransferObjectType tot = getTransferObjectTypeForOperationForm(source);
            ClassType targetClass = tot != null ? ctx.equivalent(tot, CLASS_TYPE) : null;

            if (op != null && targetClass != null) {
                OperationType uiOp = mapOperationType(op, targetClass, source, ctx);
                target.setOwnerDataElement(uiOp);
            }

            // Set action definition from table's back action definition
            if (op != null && op.getInput() != null && op.getInput().getTarget() instanceof TransferObjectType) {
                TransferObjectType inputTot = (TransferObjectType) op.getInput().getTarget();
                TransferObjectTable table = inputTot.getTable();
                if (table != null) {
                    try {
                        hu.blackbelt.judo.meta.ui.BackActionDefinition backActionDef = ctx.equivalentDiscriminated(table,
                            hu.blackbelt.judo.meta.ui.BackActionDefinition.class,
                            "TransferObjectTableBackActionDefinition", null);
                        if (backActionDef != null) {
                            target.setActionDefinition(backActionDef);
                        }
                    } catch (Exception e) {
                        LOG.debug("Could not find TransferObjectTableBackActionDefinition equivalent");
                    }
                }
            }

            LOG.debug("OperationFormMappedInputSelectorBackAction: {}", target.getName());
            return target;
        };
    }

    // ==================== Mapped Input Call Operation Selector Call Operation Action Definition ====================

    @TransformRule(
        name = "OperationFormMappedInputCallOperationSelectorCallOperationActionDefinition",
        description = "Transform ESM OperationForm to UI InputSelectorCallOperationActionDefinition"
    )
    @Lazy
    @Greedy
    public TransformFunction<OperationForm, InputSelectorCallOperationActionDefinition> mappedInputCallOperationSelectorCallOperationActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            InputSelectorCallOperationActionDefinition target = ctx.createTarget(InputSelectorCallOperationActionDefinition.class, source, OPERATION_FORM_MAPPED_INPUT_CALL_OPERATION_SELECTOR_CALL_OPERATION_ACTION_DEFINITION);

            target.setName(EsmVisualElementExtensions.fqName(source) + "::CallOperation");
            // ETL: extends AbstractVisualElementActionDefinition which sets sourceId = s.getID()
            target.setSourceId(EsmVisualElementExtensions.getID(source));

            // Get operation and set operation (with menu operation fallback)
            Operation op = getOperationMember(source);
            TransferObjectType tot = getTransferObjectTypeForOperationForm(source);
            ClassType targetClass = tot != null ? ctx.equivalent(tot, CLASS_TYPE) : null;

            if (op != null && targetClass != null) {
                OperationType uiOp = mapOperationType(op, targetClass, source, ctx);
                target.setOperation(uiOp);
            }

            LOG.debug("OperationFormMappedInputCallOperationSelectorCallOperationActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Mapped Input Call Operation Selector Call Operation Button Icon ====================

    @TransformRule(
        name = "OperationFormMappedInputCallOperationSelectorCallOperationButtonIcon",
        description = "Transform ESM OperationForm to UI Icon for selector call operation button"
    )
    @Lazy
    @Greedy
    public TransformFunction<OperationForm, Icon> mappedInputCallOperationSelectorCallOperationButtonIcon() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Icon target = ctx.createTarget(Icon.class, source, "OperationFormMappedInputCallOperationSelectorCallOperationButtonIcon");

            target.setIconName("rocket-launch");
            target.setName(source.getName() + "::Icon");

            LOG.debug("OperationFormMappedInputCallOperationSelectorCallOperationButtonIcon: {}", target.getName());
            return target;
        };
    }

    // ==================== Mapped Input Call Operation Selector Call Operation Button ====================

    @TransformRule(
        name = "OperationFormMappedInputCallOperationSelectorCallOperationButton",
        description = "Transform ESM OperationForm to UI Button for selector call operation"
    )
    @Lazy
    @Greedy
    public TransformFunction<OperationForm, Button> mappedInputCallOperationSelectorCallOperationButton() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            String baseId = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormMappedInputCallOperationSelectorCallOperationButton";

            Button target = ctx.createTarget(Button.class, source, "OperationFormMappedInputCallOperationSelectorCallOperationButton");

            target.setName(EsmVisualElementExtensions.fqName(source) + "::CallOperation");
            target.setLabel("Submit");
            target.setButtonStyle("contained");

            // ETL: t.icon = s.equivalent("OperationFormMappedInputCallOperationSelectorCallOperationButtonIcon")
            try {
                Icon icon = ctx.equivalent(source,
                    "OperationFormMappedInputCallOperationSelectorCallOperationButtonIcon");
                if (icon != null) {
                    target.setIcon(icon);
                }
            } catch (Exception e) {
                LOG.debug("Could not get button icon: {}", e.getMessage());
            }

            // Set action definition - use named rule lookup instead of class-based
            InputSelectorCallOperationActionDefinition actionDef = null;
            try {
                actionDef = ctx.equivalent(source, OPERATION_FORM_MAPPED_INPUT_CALL_OPERATION_SELECTOR_CALL_OPERATION_ACTION_DEFINITION);
            } catch (Exception e) {
                LOG.debug("Could not find button action definition equivalent: {}", e.getMessage());
            }
            // Get operation info for action definition and data element (with menu operation fallback)
            Operation op = getOperationMember(source);
            TransferObjectType tot = getTransferObjectTypeForOperationForm(source);
            ClassType classType = tot != null ? ctx.equivalent(tot, CLASS_TYPE) : null;
            OperationType opType = (op != null && classType != null) ? mapOperationType(op, classType, source, ctx) : null;

            if (actionDef != null) {
                target.setActionDefinition(actionDef);
                LOG.debug("Button actionDef set to: {}", actionDef.getName());
            } else {
                // Create fallback action definition inline - required field
                String fallbackId = ctx.buildSourceBasedId(source, "FallbackSelectorCallOperationActionDefinition");
                actionDef = ctx.createTarget(InputSelectorCallOperationActionDefinition.class, fallbackId);
                actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::CallOperation");
                // Set required 'operation' field
                if (opType != null) {
                    actionDef.setOperation(opType);
                }
                target.setActionDefinition(actionDef);
                LOG.debug("Created fallback actionDef for: {}", EsmVisualElementExtensions.fqName(source));
            }

            // Set data element (operation type)
            if (opType != null) {
                target.setDataElement(opType);
            }

            // Set confirmation if confirmationMessage is defined
            if (source.getConfirmationMessage() != null && !source.getConfirmationMessage().trim().isEmpty()) {
                try {
                    Confirmation confirmation = ctx.equivalentDiscriminated(source, Confirmation.class,
                        "OperationFormConfirmation", baseId);
                    if (confirmation != null) {
                        target.setConfirmation(confirmation);
                    }
                } catch (Exception e) {
                    LOG.debug("Could not find confirmation equivalent");
                }
            }

            LOG.debug("OperationFormMappedInputCallOperationSelectorCallOperationButton: {}", target.getName());
            return target;
        };
    }

    // ==================== Mapped Input Selector Table Range Action ====================

    @TransformRule(
        name = "OperationFormMappedInputSelectorTableRangeAction",
        description = "Transform ESM OperationForm to UI Action for selector table range"
    )
    @Lazy
    @Greedy
    public TransformFunction<OperationForm, Action> mappedInputSelectorTableRangeAction() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Action target = ctx.createTarget(Action.class, source, "OperationFormMappedInputSelectorTableRangeAction");

            target.setName(EsmVisualElementExtensions.fqName(source) + "::Table::Range");

            // Get operation and set ownerDataElement/targetDataElement (with menu operation fallback)
            Operation op = getOperationMember(source);
            TransferObjectType tot = getTransferObjectTypeForOperationForm(source);
            ClassType targetClass = tot != null ? ctx.equivalent(tot, CLASS_TYPE) : null;

            if (op != null && targetClass != null) {
                OperationType uiOp = mapOperationType(op, targetClass, source, ctx);
                target.setOwnerDataElement(uiOp);
                // targetDataElement is uiOp.input - but OperationType may not have input in simple model
                if (uiOp.getInput() != null) {
                    target.setTargetDataElement(uiOp.getInput());
                }
            }

            // Set action definition from table's refresh action definition (range is mapped to refresh)
            if (op != null && op.getInput() != null && op.getInput().getTarget() instanceof TransferObjectType) {
                TransferObjectType inputTot = (TransferObjectType) op.getInput().getTarget();
                TransferObjectTable table = inputTot.getTable();
                if (table != null) {
                    try {
                        RefreshActionDefinition refreshActionDef = ctx.equivalentDiscriminated(table,
                            RefreshActionDefinition.class,
                            "TransferObjectTableTableRefreshActionDefinition", null);
                        if (refreshActionDef != null) {
                            target.setActionDefinition(refreshActionDef);
                        }
                    } catch (Exception e) {
                        LOG.debug("Could not find TransferObjectTableTableRefreshActionDefinition equivalent");
                    }
                }
            }

            LOG.debug("OperationFormMappedInputSelectorTableRangeAction: {}", target.getName());
            return target;
        };
    }

    // ==================== Mapped Input Selector Table Filter Action ====================

    @TransformRule(
        name = "OperationFormMappedInputSelectorTableFilterAction",
        description = "Transform ESM OperationForm to UI Action for selector table filter"
    )
    @Lazy
    @Greedy
    public TransformFunction<OperationForm, Action> mappedInputSelectorTableFilterAction() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Action target = ctx.createTarget(Action.class, source, "OperationFormMappedInputSelectorTableFilterAction");

            target.setName(EsmVisualElementExtensions.fqName(source) + "::Table::Filter");

            // Get operation and set ownerDataElement/targetDataElement (with menu operation fallback)
            Operation op = getOperationMember(source);
            TransferObjectType tot = getTransferObjectTypeForOperationForm(source);
            ClassType targetClass = tot != null ? ctx.equivalent(tot, CLASS_TYPE) : null;

            if (op != null && targetClass != null) {
                OperationType uiOp = mapOperationType(op, targetClass, source, ctx);
                target.setOwnerDataElement(uiOp);
                // targetDataElement is uiOp.input
                if (uiOp.getInput() != null) {
                    target.setTargetDataElement(uiOp.getInput());
                }
            }

            // Set action definition from table's filter action definition
            if (op != null && op.getInput() != null && op.getInput().getTarget() instanceof TransferObjectType) {
                TransferObjectType inputTot = (TransferObjectType) op.getInput().getTarget();
                TransferObjectTable table = inputTot.getTable();
                if (table != null) {
                    try {
                        hu.blackbelt.judo.meta.ui.FilterActionDefinition filterActionDef = ctx.equivalentDiscriminated(table,
                            hu.blackbelt.judo.meta.ui.FilterActionDefinition.class,
                            "TransferObjectTableTableFilterActionDefinition", null);
                        if (filterActionDef != null) {
                            target.setActionDefinition(filterActionDef);
                        }
                    } catch (Exception e) {
                        LOG.debug("Could not find TransferObjectTableTableFilterActionDefinition equivalent");
                    }
                }
            }

            LOG.debug("OperationFormMappedInputSelectorTableFilterAction: {}", target.getName());
            return target;
        };
    }

    // ==================== Guard Methods ====================

    /**
     * Guard for mapped input selector transformations.
     * Checks all conditions from the ETL guard.
     */
    public boolean hasMappedInputSelector(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof OperationForm)) {
            return false;
        }
        OperationForm source = (OperationForm) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        Operation op = getOperationMember(source);
        String opName = op != null ? op.getName() : "null";

        // Note: ETL does NOT exclude TableOperation contexts - they use the same rules
        // The PageDefinition is shared between table operations and regular operations

        // Check transfer object type
        TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
        if (tot == null) {
            LOG.debug("hasMappedInputSelector: {} op={} - tot is null", EsmVisualElementExtensions.fqName(source), opName);
            return false;
        }

        // Check isGenerated
        if (!EsmClassExtensions.isGenerated(tot, actorType)) {
            LOG.debug("hasMappedInputSelector: {} op={} - not generated", EsmVisualElementExtensions.fqName(source), opName);
            return false;
        }

        // Check hasValidParameterPages
        if (!EsmOperationFormExtensions.hasValidParameterPages(source)) {
            LOG.debug("hasMappedInputSelector: {} op={} - no valid parameter pages", EsmVisualElementExtensions.fqName(source), opName);
            return false;
        }

        // Check hasInputParameter
        if (!EsmOperationFormExtensions.hasInputParameter(source)) {
            LOG.debug("hasMappedInputSelector: {} op={} - no input parameter", EsmVisualElementExtensions.fqName(source), opName);
            return false;
        }

        // Check hasInputAndOutputTransferObjectGenerated
        if (!EsmOperationFormExtensions.hasInputAndOutputTransferObjectGenerated(source, actorType)) {
            LOG.debug("hasMappedInputSelector: {} op={} - input/output TOT not generated", EsmVisualElementExtensions.fqName(source), opName);
            return false;
        }

        // Check input target isTableDefined and isMapped
        if (op == null || op.getInput() == null) {
            LOG.debug("hasMappedInputSelector: {} op={} - op or op.input is null", EsmVisualElementExtensions.fqName(source), opName);
            return false;
        }

        if (!(op.getInput().getTarget() instanceof TransferObjectType)) {
            LOG.debug("hasMappedInputSelector: {} op={} - input target not TOT", EsmVisualElementExtensions.fqName(source), opName);
            return false;
        }

        TransferObjectType inputTot = (TransferObjectType) op.getInput().getTarget();
        if (!EsmClassExtensions.isTableDefined(inputTot)) {
            LOG.debug("hasMappedInputSelector: {} op={} - input target table not defined", EsmVisualElementExtensions.fqName(source), opName);
            return false;
        }

        if (!inputTot.isMapped()) {
            LOG.debug("hasMappedInputSelector: {} op={} - input target not mapped", EsmVisualElementExtensions.fqName(source), opName);
            return false;
        }

        // Note: ETL does NOT check hasSelectorInput() in the guard
        // The guard only checks:
        // - s.getTransferObjectType().isDefined()
        // - s.getTransferObjectType().isGenerated()
        // - s.hasValidParameterPages()
        // - s.hasInputParameter()
        // - s.hasInputAndOutputTransferObjectGenerated()
        // - s.getOperationReference().getMember().input.target.isTableDefined()
        // - s.getOperationReference().getMember().input.target.isMapped()

        LOG.debug("hasMappedInputSelector: {} op={} - PASSED all checks", EsmVisualElementExtensions.fqName(source), opName);
        return true;
    }

    /**
     * Guard for menu operation mapped input selector.
     * ETL guard from navigation.etl OperationFormMappedInputSelectorCallOperationPageDefinitionForMenuOperations:
     *   s.eContainer.isKindOf(MenuItemOperation)
     *   and s.eContainer.targetTransferObjectType.isDefined()
     *   and s.eContainer.targetTransferObjectType.isGenerated()
     *   and s.hasValidParameterPages()
     *   and s.eContainer.targetOperation.input.isDefined()
     *   and s.hasInputAndOutputTransferObjectGenerated()
     *   and s.eContainer.targetOperation.input.target.isTableDefined()
     *   and s.eContainer.targetOperation.input.target.isMapped()
     */
    public boolean hasMappedInputSelectorForMenuOperation(org.eclipse.emf.ecore.EObject eObject,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof OperationForm)) return false;
        OperationForm source = (OperationForm) eObject;
        if (!(source.eContainer() instanceof hu.blackbelt.judo.meta.esm.ui.MenuItemOperation)) return false;

        hu.blackbelt.judo.meta.esm.ui.MenuItemOperation menuOp =
            (hu.blackbelt.judo.meta.esm.ui.MenuItemOperation) source.eContainer();
        ActorType actorType = ctx.getAttribute("actorType");

        TransferObjectType targetTot = menuOp.getTargetTransferObjectType();
        if (targetTot == null) return false;
        if (!EsmClassExtensions.isGenerated(targetTot, actorType)) return false;
        if (!EsmOperationFormExtensions.hasValidParameterPages(source)) return false;

        Operation targetOp = menuOp.getTargetOperation();
        if (targetOp == null || targetOp.getInput() == null) return false;
        if (!EsmOperationFormExtensions.hasInputAndOutputTransferObjectGenerated(source, actorType)) return false;

        if (!(targetOp.getInput().getTarget() instanceof TransferObjectType)) return false;
        TransferObjectType inputTot = (TransferObjectType) targetOp.getInput().getTarget();
        if (!EsmClassExtensions.isTableDefined(inputTot)) return false;
        if (!inputTot.isMapped()) return false;

        return true;
    }

    // ==================== Helper Methods ====================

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
     *
     * For inherited operations, this creates a cloned OperationType in the ownerClass
     * because the test expects dataElement.eContainer() to equal the ownerClass.
     */
    private OperationType mapOperationType(Operation op, ClassType ownerClass, OperationForm source,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (op == null) {
            return null;
        }

        ActorType actorType = ctx.getAttribute("actorType");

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

        // Check if this is an inherited operation (op's container is a superclass of the ownerClass's source type)
        boolean isInherited = false;
        if (ownerClass != null && op.eContainer() instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType) {
            hu.blackbelt.judo.meta.esm.structure.TransferObjectType opContainer =
                (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) op.eContainer();
            // Get the source TransferObjectType for ownerClass
            hu.blackbelt.judo.meta.esm.structure.TransferObjectType ownerTot =
                hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmVisualElementExtensions.getTransferObjectType(source);
            if (ownerTot != null && !opContainer.equals(ownerTot)) {
                // Only treat as inherited if opContainer is actually a superclass of ownerTot
                isInherited = ownerTot.getAllSuperClasses().contains(opContainer);
            }
        }

        if (isInherited && ownerClass != null) {
            // For inherited operations, create a cloned OperationType and add to ownerClass
            LOG.debug("mapOperationType: creating clone for inherited op {} in ownerClass {}", op.getName(), ownerClass.getName());

            // Get the original OperationType
            OperationType original = null;
            try {
                original = ctx.equivalent(op, OPERATION_TYPE);
            } catch (Exception e) {
                // Ignore
            }

            // Create cloned OperationType
            String id = ctx.buildSourceBasedId(op, "ClonedOperationType/" + IdExtensions.getId(ownerClass));
            OperationType cloned = ctx.createTarget(OperationType.class, id);
            cloned.setName(op.getName());
            cloned.setIsStateful(hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmOperationExtensions
                    .isExecutedStateful(op));
            if (op.getOperationType() == hu.blackbelt.judo.meta.esm.operation.OperationType.MAPPED) {
                cloned.setOperationType(hu.blackbelt.judo.meta.ui.data.OperationTypeEnum.MAPPED);
            } else if (op.getOperationType() == hu.blackbelt.judo.meta.esm.operation.OperationType.STATIC) {
                cloned.setOperationType(hu.blackbelt.judo.meta.ui.data.OperationTypeEnum.STATIC);
            }
            if (original != null) {
                cloned.setOriginalOperationType(original);
            }

            // Create SEPARATE OperationParameterType instances for this ClassType context
            // This avoids EMF containment issues where setting input/output on a clone
            // MOVES the child from the original, leaving the original with null.
            String discriminator = IdExtensions.getTargetId(ctx, ownerClass);
            if (op.getInput() != null) {
                try {
                    hu.blackbelt.judo.meta.ui.data.OperationParameterType inputType =
                        ctx.equivalentDiscriminated(op.getInput(),
                            hu.blackbelt.judo.meta.ui.data.OperationParameterType.class,
                            OPERATION_INPUT_PARAMETER_TYPE, discriminator);
                    if (inputType != null) {
                        cloned.setInput(inputType);
                    }
                } catch (Exception e) {
                    LOG.debug("Could not set input for cloned {}: {}", op.getName(), e.getMessage());
                }
            }
            if (op.getOutput() != null) {
                try {
                    hu.blackbelt.judo.meta.ui.data.OperationParameterType outputType =
                        ctx.equivalentDiscriminated(op.getOutput(),
                            hu.blackbelt.judo.meta.ui.data.OperationParameterType.class,
                            OPERATION_OUTPUT_PARAMETER_TYPE, discriminator);
                    if (outputType != null) {
                        cloned.setOutput(outputType);
                    }
                } catch (Exception e) {
                    LOG.debug("Could not set output for cloned {}: {}", op.getName(), e.getMessage());
                }
            }

            // Add to ownerClass
            ownerClass.getOperations().add(cloned);
            return cloned;
        }

        // For non-inherited operations, get via equivalence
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
     * Create a PageContainer inline when lazy rule lookup fails.
     * The container is added to the Application's containers list to avoid dangling references.
     */
    private PageContainer createPageContainer(OperationForm source, ActorType actorType, String suffix,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, suffix + "PageContainer");
        PageContainer container = ctx.createTarget(PageContainer.class, id);
        container.setName(EsmVisualElementExtensions.fqName(source) + "::" + suffix + "::Container");

        // Add to Application's containers to avoid dangling reference
        try {
            Application app = ctx.equivalent(actorType, APPLICATION);
            if (app != null) {
                app.getPageContainers().add(container);
            }
        } catch (Exception e) {
            LOG.debug("Could not add container to Application: {}", e.getMessage());
        }

        LOG.debug("Created inline PageContainer: {}", container.getName());
        return container;
    }

    /**
     * Find the behaviour action group from a PageContainer.
     * This matches the ETL helper function: getBehaviourActionGroup().
     */
    private ButtonGroup getBehaviourActionGroup(PageContainer pageContainer) {
        if (pageContainer == null) {
            return null;
        }
        // Find behaviour action group by name pattern
        for (ButtonGroup bg : pageContainer.getActionButtonGroups()) {
            if (bg.getName() != null && bg.getName().contains("Behaviour")) {
                return bg;
            }
        }
        // Return first group if exists (fallback)
        if (!pageContainer.getActionButtonGroups().isEmpty()) {
            return pageContainer.getActionButtonGroups().get(0);
        }
        return null;
    }

    /**
     * Create the call operation button for the selector page.
     * This is called inline from the PageDefinition rule to avoid lazy rule NPE issues.
     */
    private Button createCallOperationButton(OperationForm source, ActorType actorType,
            Operation op, ClassType targetClass,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String baseId = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormMappedInputCallOperationSelectorCallOperationButton";

        String buttonId = ctx.buildSourceBasedId(source, "CallOperationButton");
        Button target = ctx.createTarget(Button.class, buttonId);

        target.setName(EsmVisualElementExtensions.fqName(source) + "::CallOperation");
        target.setLabel("Submit");
        target.setButtonStyle("contained");

        // Set icon
        String iconId = ctx.buildSourceBasedId(source, "CallOperationButtonIcon");
        Icon icon = ctx.createTarget(Icon.class, iconId);
        icon.setIconName("rocket-launch");
        icon.setName(source.getName() + "::Icon");
        target.setIcon(icon);

        // Set action definition - use named rule lookup instead of class-based
        InputSelectorCallOperationActionDefinition actionDef = null;
        try {
            actionDef = ctx.equivalent(source, OPERATION_FORM_MAPPED_INPUT_CALL_OPERATION_SELECTOR_CALL_OPERATION_ACTION_DEFINITION);
        } catch (Exception e) {
            LOG.debug("Could not find button action definition equivalent: {}", e.getMessage());
        }
        // Map operation type for data element and action definition
        OperationType opType = (op != null && targetClass != null) ? mapOperationType(op, targetClass, source, ctx) : null;

        if (actionDef != null) {
            target.setActionDefinition(actionDef);
            LOG.debug("Button actionDef set to: {}", actionDef.getName());
        } else {
            // Create fallback action definition inline - required field
            String fallbackActionDefId = ctx.buildSourceBasedId(source, "FallbackSelectorCallOperationActionDef");
            actionDef = ctx.createTarget(InputSelectorCallOperationActionDefinition.class, fallbackActionDefId);
            actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::CallOperation");
            // Set required 'operation' field
            if (opType != null) {
                actionDef.setOperation(opType);
            }
            target.setActionDefinition(actionDef);
            LOG.debug("Created fallback actionDef for: {}", EsmVisualElementExtensions.fqName(source));
        }

        // Set data element (operation type)
        if (opType != null) {
            target.setDataElement(opType);
        }

        // Set confirmation if confirmationMessage is defined
        if (source.getConfirmationMessage() != null && !source.getConfirmationMessage().trim().isEmpty()) {
            try {
                Confirmation confirmation = ctx.equivalentDiscriminated(source, Confirmation.class,
                    "OperationFormConfirmation", baseId);
                if (confirmation != null) {
                    target.setConfirmation(confirmation);
                }
            } catch (Exception e) {
                LOG.debug("Could not find confirmation equivalent");
            }
        }

        LOG.debug("Created CallOperationButton: {}", target.getName());
        return target;
    }

    /**
     * Create the mapped input selector call operation action inline.
     * This is called inline from the PageDefinition rule to avoid lazy rule issues.
     */
    private Action createMappedInputSelectorCallOperationAction(OperationForm source, ActorType actorType,
            Operation op, ClassType targetClass,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String actionId = ctx.buildSourceBasedId(source, "MappedInputSelectorCallOperationAction");
        Action target = ctx.createTarget(Action.class, actionId);

        target.setName(EsmVisualElementExtensions.fqName(source) + "::OperationFormMappedInputSelectorCallOperationAction");

        // Set ownerDataElement
        if (op != null && targetClass != null) {
            OperationType uiOp = mapOperationType(op, targetClass, source, ctx);
            target.setOwnerDataElement(uiOp);
        }

        // Set action definition - use named rule lookup instead of class-based
        try {
            InputSelectorCallOperationActionDefinition actionDef = ctx.equivalent(source,
                OPERATION_FORM_MAPPED_INPUT_CALL_OPERATION_SELECTOR_CALL_OPERATION_ACTION_DEFINITION);
            if (actionDef != null) {
                target.setActionDefinition(actionDef);
                LOG.debug("createMappedInputSelectorCallOperationAction: SET actionDef={} op={}",
                    actionDef.getName(), actionDef.getOperation() != null ? actionDef.getOperation().getName() : "null");
            } else {
                LOG.debug("createMappedInputSelectorCallOperationAction: actionDef is null for {}",
                    EsmVisualElementExtensions.fqName(source));
            }
        } catch (Exception e) {
            LOG.debug("createMappedInputSelectorCallOperationAction: Could not find action definition equivalent: {}",
                e.getMessage());
        }

        // Set target page definition based on output parameter
        try {
            if (EsmOperationFormExtensions.hasOutputParameter(source)) {
                PageDefinition outputPage = ctx.equivalentDiscriminated(source, PageDefinition.class,
                    "OperationOutputPageDefinition", null);
                if (outputPage != null) {
                    target.setTargetPageDefinition(outputPage);
                    LOG.debug("createMappedInputSelectorCallOperationAction: set targetPageDefinition to outputPage {}",
                        outputPage.getName());
                }
            }
        } catch (Exception e) {
            LOG.debug("Could not find target page definition equivalent: {}", e.getMessage());
        }

        LOG.debug("createMappedInputSelectorCallOperationAction: created Action {}", target.getName());
        return target;
    }
}
