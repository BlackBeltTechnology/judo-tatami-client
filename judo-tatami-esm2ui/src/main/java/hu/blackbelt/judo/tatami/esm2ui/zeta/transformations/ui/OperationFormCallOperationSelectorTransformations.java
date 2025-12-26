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

            // Get operation and class info
            Operation op = getOperationMember(source);
            TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
            ClassType targetClass = tot != null ? ctx.equivalent(tot, ClassType.class) : null;

            // Check if dataElement (OperationType) can be created - required for PageDefinition
            if (op == null || targetClass == null) {
                LOG.debug("Skipping OperationFormMappedInputSelectorCallOperationPageDefinition for {} - missing operation or target class",
                    EsmVisualElementExtensions.fqName(source));
                return null;
            }

            // Map operation type for dataElement
            OperationType uiOp = mapOperationType(op, targetClass, source, ctx);
            if (uiOp == null) {
                LOG.debug("Skipping OperationFormMappedInputSelectorCallOperationPageDefinition for {} - could not create OperationType",
                    EsmVisualElementExtensions.fqName(source));
                return null;
            }

            PageDefinition target = ctx.createTarget(PageDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormMappedInputSelectorCallOperationPageDefinition");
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

                    // Handle dialog size
                    if (table.getSelectorDialogSize() != null) {
                        DialogSize dialogSize = EsmDialogSizeExtensions.asUiDialogSize(table.getSelectorDialogSize());
                        target.setDialogSize(dialogSize);
                    } else {
                        target.setDialogSize(DialogSize.MD);
                    }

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
                    LOG.info("Added callButton {} to container's behaviourActionGroup", callButton.getName());
                } else if (!container.getActionButtonGroups().isEmpty()) {
                    container.getActionButtonGroups().get(0).getButtons().add(callButton);
                    LOG.info("Added callButton {} to container's first actionButtonGroup", callButton.getName());
                } else {
                    // Create a new ButtonGroup for the button
                    ButtonGroup newGroup = ctx.create(ButtonGroup.class);
                    IdExtensions.setId(newGroup, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormBehaviourButtonGroup");
                    newGroup.setName(EsmVisualElementExtensions.fqName(source) + "::Behaviour");
                    newGroup.setLabel("Actions");
                    newGroup.getButtons().add(callButton);
                    container.getActionButtonGroups().add(newGroup);
                    LOG.info("Created new ButtonGroup for callButton {}", callButton.getName());
                }
            }

            // Create the call operation action inline to ensure it's properly registered
            Action callAction = createMappedInputSelectorCallOperationAction(source, actorType, op, targetClass, ctx);
            if (callAction != null) {
                target.getActions().add(callAction);
                LOG.info("Added callAction to PageDefinition: {}", callAction.getName());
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
                Application application = ctx.equivalent(actorType, Application.class);
                if (application != null) {
                    application.getPages().add(target);
                }
            } catch (Exception e) {
                LOG.debug("Could not find Application equivalent");
            }

            LOG.info("OperationFormMappedInputSelectorCallOperationPageDefinition: {} hasActions={}", target.getName(), target.getActions().size());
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
    @Guard(method = "hasMappedInputSelector")
    public TransformFunction<OperationForm, Action> mappedInputSelectorCallOperationAction() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Action target = ctx.createTarget(Action.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormMappedInputSelectorCallOperationAction");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::OperationFormMappedInputSelectorCallOperationAction");

            // Get operation and set ownerDataElement
            Operation op = getOperationMember(source);
            TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
            ClassType targetClass = tot != null ? ctx.equivalent(tot, ClassType.class) : null;

            if (op != null && targetClass != null) {
                OperationType uiOp = mapOperationType(op, targetClass, source, ctx);
                target.setOwnerDataElement(uiOp);
            }

            // Set action definition - use ctx.equivalent since the rule is now non-lazy with same guard
            try {
                LOG.info("mappedInputSelectorCallOperationAction: looking for InputSelectorCallOperationActionDefinition for {}", EsmVisualElementExtensions.fqName(source));
                InputSelectorCallOperationActionDefinition actionDef = ctx.equivalent(source,
                    InputSelectorCallOperationActionDefinition.class);
                if (actionDef != null) {
                    target.setActionDefinition(actionDef);
                    LOG.info("mappedInputSelectorCallOperationAction: SET actionDef={} op={}", actionDef.getName(), actionDef.getOperation() != null ? actionDef.getOperation().getName() : "null");
                } else {
                    LOG.info("mappedInputSelectorCallOperationAction: actionDef is null for {}", EsmVisualElementExtensions.fqName(source));
                }
            } catch (Exception e) {
                LOG.info("mappedInputSelectorCallOperationAction: Could not find action definition equivalent: {}", e.getMessage());
            }

            // Set target page definition based on output parameter
            try {
                if (EsmOperationFormExtensions.hasOutputParameter(source)) {
                    PageDefinition outputPage = ctx.equivalentDiscriminated(source, PageDefinition.class,
                        "OperationOutputPageDefinition", null);
                    if (outputPage != null) {
                        target.setTargetPageDefinition(outputPage);
                    }
                } else {
                    // Placeholder - mapped input selector call actions should not have inputs
                    PageDefinition selectorPage = ctx.equivalentDiscriminated(source, PageDefinition.class,
                        "OperationFormMappedInputSelectorCallOperationPageDefinition", null);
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

            Action target = UiFactory.eINSTANCE.createAction();

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormMappedInputSelectorBackAction");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::Back");

            // Get operation and set ownerDataElement
            Operation op = getOperationMember(source);
            TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
            ClassType targetClass = tot != null ? ctx.equivalent(tot, ClassType.class) : null;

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
    @Greedy
    @Guard(method = "hasMappedInputSelector")
    public TransformFunction<OperationForm, InputSelectorCallOperationActionDefinition> mappedInputCallOperationSelectorCallOperationActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            InputSelectorCallOperationActionDefinition target = ctx.createTarget(InputSelectorCallOperationActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormMappedInputCallOperationSelectorCallOperationActionDefinition");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::CallOperation");

            // Get operation and set operation
            Operation op = getOperationMember(source);
            TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
            ClassType targetClass = tot != null ? ctx.equivalent(tot, ClassType.class) : null;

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
    @Guard(method = "hasMappedInputSelector")
    public TransformFunction<OperationForm, Icon> mappedInputCallOperationSelectorCallOperationButtonIcon() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Icon target = ctx.createTarget(Icon.class);

            target.setIconName("rocket-launch");
            target.setName(source.getName() + "::Icon");
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormMappedInputCallOperationSelectorCallOperationButtonIcon");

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
    @Guard(method = "hasMappedInputSelector")
    public TransformFunction<OperationForm, Button> mappedInputCallOperationSelectorCallOperationButton() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            String baseId = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormMappedInputCallOperationSelectorCallOperationButton";

            Button target = ctx.createTarget(Button.class);

            IdExtensions.setId(target, baseId);
            target.setName(EsmVisualElementExtensions.fqName(source) + "::CallOperation");
            target.setLabel("Submit");
            target.setButtonStyle("contained");

            // Set icon
            try {
                Icon icon = ctx.equivalentDiscriminated(source, Icon.class,
                    "OperationFormMappedInputCallOperationSelectorCallOperationButtonIcon", null);
                if (icon != null) {
                    target.setIcon(icon);
                }
            } catch (Exception e) {
                LOG.debug("Could not find button icon equivalent");
            }

            // Set action definition - use ctx.equivalent since both rules have same guard
            InputSelectorCallOperationActionDefinition actionDef = null;
            try {
                actionDef = ctx.equivalent(source, InputSelectorCallOperationActionDefinition.class);
            } catch (Exception e) {
                LOG.debug("Could not find button action definition equivalent: {}", e.getMessage());
            }
            // Get operation info for action definition and data element
            Operation op = getOperationMember(source);
            TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
            ClassType classType = tot != null ? ctx.equivalent(tot, ClassType.class) : null;
            OperationType opType = (op != null && classType != null) ? mapOperationType(op, classType, source, ctx) : null;

            if (actionDef != null) {
                target.setActionDefinition(actionDef);
                LOG.debug("Button actionDef set to: {}", actionDef.getName());
            } else {
                // Create fallback action definition inline - required field
                actionDef = UiFactory.eINSTANCE.createInputSelectorCallOperationActionDefinition();
                IdExtensions.setId(actionDef, baseId + "ActionDefinition");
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

            Action target = UiFactory.eINSTANCE.createAction();

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormMappedInputSelectorTableRangeAction");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::Table::Range");

            // Get operation and set ownerDataElement/targetDataElement
            Operation op = getOperationMember(source);
            TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
            ClassType targetClass = tot != null ? ctx.equivalent(tot, ClassType.class) : null;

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

            Action target = UiFactory.eINSTANCE.createAction();

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormMappedInputSelectorTableFilterAction");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::Table::Filter");

            // Get operation and set ownerDataElement/targetDataElement
            Operation op = getOperationMember(source);
            TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
            ClassType targetClass = tot != null ? ctx.equivalent(tot, ClassType.class) : null;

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

        // Exclude TableOperation contexts - those have their own separate rules in OperationFormTableRowTransformations
        // This matches ETL guard: not s.eContainer().isKindOf(ESM!esm::ui::TableOperation)
        if (source.eContainer() instanceof hu.blackbelt.judo.meta.esm.ui.TableOperation) {
            LOG.info("hasMappedInputSelector: {} op={} - excluded (TableOperation context)", EsmVisualElementExtensions.fqName(source), opName);
            return false;
        }

        // Check transfer object type
        TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
        if (tot == null) {
            LOG.info("hasMappedInputSelector: {} op={} - tot is null", EsmVisualElementExtensions.fqName(source), opName);
            return false;
        }

        // Check isGenerated
        if (!EsmClassExtensions.isGenerated(tot, actorType)) {
            LOG.info("hasMappedInputSelector: {} op={} - not generated", EsmVisualElementExtensions.fqName(source), opName);
            return false;
        }

        // Check hasValidParameterPages
        if (!EsmOperationFormExtensions.hasValidParameterPages(source)) {
            LOG.info("hasMappedInputSelector: {} op={} - no valid parameter pages", EsmVisualElementExtensions.fqName(source), opName);
            return false;
        }

        // Check hasInputParameter
        if (!EsmOperationFormExtensions.hasInputParameter(source)) {
            LOG.info("hasMappedInputSelector: {} op={} - no input parameter", EsmVisualElementExtensions.fqName(source), opName);
            return false;
        }

        // Check hasInputAndOutputTransferObjectGenerated
        if (!EsmOperationFormExtensions.hasInputAndOutputTransferObjectGenerated(source, actorType)) {
            LOG.info("hasMappedInputSelector: {} op={} - input/output TOT not generated", EsmVisualElementExtensions.fqName(source), opName);
            return false;
        }

        // Check input target isTableDefined and isMapped
        if (op == null || op.getInput() == null) {
            LOG.info("hasMappedInputSelector: {} op={} - op or op.input is null", EsmVisualElementExtensions.fqName(source), opName);
            return false;
        }

        if (!(op.getInput().getTarget() instanceof TransferObjectType)) {
            LOG.info("hasMappedInputSelector: {} op={} - input target not TOT", EsmVisualElementExtensions.fqName(source), opName);
            return false;
        }

        TransferObjectType inputTot = (TransferObjectType) op.getInput().getTarget();
        if (!EsmClassExtensions.isTableDefined(inputTot)) {
            LOG.info("hasMappedInputSelector: {} op={} - input target table not defined", EsmVisualElementExtensions.fqName(source), opName);
            return false;
        }

        if (!inputTot.isMapped()) {
            LOG.info("hasMappedInputSelector: {} op={} - input target not mapped", EsmVisualElementExtensions.fqName(source), opName);
            return false;
        }

        // Check hasSelectorInput - this is the key check to distinguish from form input
        if (!EsmOperationFormExtensions.hasSelectorInput(source)) {
            LOG.info("hasMappedInputSelector: {} op={} - no selector input (uses form input)", EsmVisualElementExtensions.fqName(source), opName);
            return false;
        }

        LOG.info("hasMappedInputSelector: {} op={} - PASSED all checks", EsmVisualElementExtensions.fqName(source), opName);
        return true;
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

        // Check if this is an inherited operation (op's container differs from the TransferObjectType that maps to ownerClass)
        boolean isInherited = false;
        if (ownerClass != null && op.eContainer() instanceof hu.blackbelt.judo.meta.esm.structure.Class) {
            hu.blackbelt.judo.meta.esm.structure.Class opContainer = (hu.blackbelt.judo.meta.esm.structure.Class) op.eContainer();
            ClassType opContainerClassType = null;
            try {
                opContainerClassType = ctx.equivalent(opContainer, ClassType.class);
            } catch (Exception e) {
                // Ignore
            }
            isInherited = opContainerClassType != null && !opContainerClassType.equals(ownerClass);
        }

        if (isInherited && ownerClass != null) {
            // For inherited operations, create a cloned OperationType and add to ownerClass
            LOG.debug("mapOperationType: creating clone for inherited op {} in ownerClass {}", op.getName(), ownerClass.getName());

            // Get the original OperationType
            OperationType original = null;
            try {
                original = ctx.equivalent(op, OperationType.class);
            } catch (Exception e) {
                // Ignore
            }

            // Create cloned OperationType
            OperationType cloned = ctx.create(OperationType.class);
            String id = actorType.getName() + "/(esm/" + IdExtensions.getId(op) + ")/ClonedOperationType/" + IdExtensions.getId(ownerClass);
            IdExtensions.setId(cloned, id);
            cloned.setName(op.getName());
            cloned.setIsStateful(op.isStateful());
            if (op.getOperationType() == hu.blackbelt.judo.meta.esm.operation.OperationType.MAPPED) {
                cloned.setOperationType(hu.blackbelt.judo.meta.ui.data.OperationTypeEnum.MAPPED);
            } else if (op.getOperationType() == hu.blackbelt.judo.meta.esm.operation.OperationType.STATIC) {
                cloned.setOperationType(hu.blackbelt.judo.meta.ui.data.OperationTypeEnum.STATIC);
            }
            if (original != null) {
                cloned.setOriginalOperationType(original);
            }

            // Add to ownerClass
            ownerClass.getOperations().add(cloned);
            return cloned;
        }

        // For non-inherited operations, get via equivalence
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

        Button target = ctx.create(Button.class);

        IdExtensions.setId(target, baseId);
        target.setName(EsmVisualElementExtensions.fqName(source) + "::CallOperation");
        target.setLabel("Submit");
        target.setButtonStyle("contained");

        // Set icon
        Icon icon = ctx.create(Icon.class);
        icon.setIconName("rocket-launch");
        icon.setName(source.getName() + "::Icon");
        IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormMappedInputCallOperationSelectorCallOperationButtonIcon");
        target.setIcon(icon);

        // Set action definition - use ctx.equivalent since both rules have same guard
        InputSelectorCallOperationActionDefinition actionDef = null;
        try {
            actionDef = ctx.equivalent(source, InputSelectorCallOperationActionDefinition.class);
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
            actionDef = UiFactory.eINSTANCE.createInputSelectorCallOperationActionDefinition();
            IdExtensions.setId(actionDef, baseId + "ActionDefinition");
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
        Action target = ctx.create(Action.class);

        IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormMappedInputSelectorCallOperationAction");
        target.setName(EsmVisualElementExtensions.fqName(source) + "::OperationFormMappedInputSelectorCallOperationAction");

        // Set ownerDataElement
        if (op != null && targetClass != null) {
            OperationType uiOp = mapOperationType(op, targetClass, source, ctx);
            target.setOwnerDataElement(uiOp);
        }

        // Set action definition
        try {
            InputSelectorCallOperationActionDefinition actionDef = ctx.equivalent(source,
                InputSelectorCallOperationActionDefinition.class);
            if (actionDef != null) {
                target.setActionDefinition(actionDef);
                LOG.info("createMappedInputSelectorCallOperationAction: SET actionDef={} op={}",
                    actionDef.getName(), actionDef.getOperation() != null ? actionDef.getOperation().getName() : "null");
            } else {
                LOG.info("createMappedInputSelectorCallOperationAction: actionDef is null for {}",
                    EsmVisualElementExtensions.fqName(source));
            }
        } catch (Exception e) {
            LOG.info("createMappedInputSelectorCallOperationAction: Could not find action definition equivalent: {}",
                e.getMessage());
        }

        // Set target page definition based on output parameter
        try {
            if (EsmOperationFormExtensions.hasOutputParameter(source)) {
                PageDefinition outputPage = ctx.equivalentDiscriminated(source, PageDefinition.class,
                    "OperationOutputPageDefinition", null);
                if (outputPage != null) {
                    target.setTargetPageDefinition(outputPage);
                    LOG.info("createMappedInputSelectorCallOperationAction: set targetPageDefinition to outputPage {}",
                        outputPage.getName());
                }
            }
        } catch (Exception e) {
            LOG.debug("Could not find target page definition equivalent: {}", e.getMessage());
        }

        LOG.info("createMappedInputSelectorCallOperationAction: created Action {}", target.getName());
        return target;
    }
}
