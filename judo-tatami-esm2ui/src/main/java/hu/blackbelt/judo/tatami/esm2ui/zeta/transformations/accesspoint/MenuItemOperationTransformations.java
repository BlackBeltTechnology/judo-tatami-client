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

import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.ui.MenuItemGroup;
import hu.blackbelt.judo.meta.esm.ui.MenuItemOperation;
import hu.blackbelt.judo.meta.ui.ActionDefinition;
import hu.blackbelt.judo.meta.ui.Icon;
import hu.blackbelt.judo.meta.ui.NavigationController;
import hu.blackbelt.judo.meta.ui.NavigationItem;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.zeta.annotation.Greedy;
import hu.blackbelt.judo.zeta.annotation.Guard;
import hu.blackbelt.judo.zeta.annotation.TransformRule;
import hu.blackbelt.judo.zeta.annotation.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
import org.eclipse.emf.ecore.EObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.*;

/**
 * Transformation rules for ESM MenuItemOperation to UI NavigationItem.
 *
 * <p>ETL Source: transformations/ui/modules/accesspoint/navigation.etl</p>
 */
@TransformationContext(
    source = MenuItemOperation.class,
    target = NavigationItem.class
)
public class MenuItemOperationTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(MenuItemOperationTransformations.class);

    public MenuItemOperationTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Menu Item Operation ====================

    @TransformRule(
        name = MENU_ITEM_OPERATION,
        description = "Transform ESM MenuItemOperation to UI NavigationItem"
    )
    @Greedy
    @Guard(method = "menuItemOperationGuard")
    public TransformFunction<MenuItemOperation, NavigationItem> menuItemOperation() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            NavigationItem target = ctx.createTarget(NavigationItem.class, source, MENU_ITEM_OPERATION);

            // ETL: s.eContainer.fqName().anchor("MenuItemOperation", s.name) = "ActorName::MenuItemOperation/opName"
            target.setName(fqName(actorType) + "::MenuItemOperation/" + source.getName());
            target.setLabel(source.getLabel());

            // Set icon - use VISUAL_ELEMENT_ICON rule to create Icon (ETL: s.equivalent("VisualElementIcon"))
            if (source.getIconName() != null && !source.getIconName().isEmpty()) {
                Icon icon = ctx.equivalent(source, VISUAL_ELEMENT_ICON);
                if (icon != null) {
                    target.setIcon(icon);
                }
            }

            // Set action definition using the appropriate rule based on operation type
            ActionDefinition actionDef = getActionDefinitionForView(source, ctx);
            target.setActionDefinition(actionDef);
            if (actionDef != null && source.getTargetTransferObjectType() != null) {
                ClassType targetType = ctx.equivalent(source.getTargetTransferObjectType(), CLASS_TYPE);
                actionDef.setTargetType(targetType);
            }

            // Set hidden by
            if (source.getHiddenBy() != null) {
                target.setHiddenBy(source.getHiddenBy().getName());
            }

            // Set label if not labeled and no icon
            if (!isLabeled(target) && !hasIcon(target)) {
                target.setLabel(getUiLabel(source));
            }

            // Add to parent
            addToParentNavigation(source, target, ctx, actorType);

            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean menuItemOperationGuard(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof MenuItemOperation)) {
            return false;
        }
        MenuItemOperation source = (MenuItemOperation) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        return source.eContainer() == actorType;
    }

    // ==================== Helper Methods ====================

    private void addToParentNavigation(MenuItemOperation source, NavigationItem target,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx, ActorType actorType) {
        MenuItemGroup menuGroup = source.getMenuGroup();
        if (menuGroup != null) {
            NavigationItem parentGroup = ctx.equivalent(menuGroup, MENU_ITEM_GROUP);
            if (parentGroup != null) {
                parentGroup.getItems().add(target);
            }
        } else {
            NavigationController navController = ctx.equivalent(actorType, NAVIGATION_CONTROLLER);
            if (navController != null) {
                navController.getItems().add(target);
            }
        }
    }

    private boolean isLabeled(NavigationItem item) {
        return item.getLabel() != null && !item.getLabel().isEmpty();
    }

    private boolean hasIcon(NavigationItem item) {
        return item.getIcon() != null;
    }

    private String getUiLabel(MenuItemOperation op) {
        return op.getLabel() != null ? op.getLabel() : op.getName();
    }

    private String fqName(NamespaceElement element) {
        // ETL: ActorType.fqName() returns just the simple name
        if (element instanceof ActorType) {
            return hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmActorTypeExtensions.fqName((ActorType) element);
        }
        StringBuilder fqName = new StringBuilder(element.getName());
        EObject container = element.eContainer();
        while (container instanceof Package) {
            fqName.insert(0, ((Package) container).getName() + "::");
            container = container.eContainer();
        }
        return fqName.toString();
    }

    /**
     * Get the appropriate ActionDefinition for a MenuItemOperation.
     * Mirrors getActionDefinitionForView from operationForm.eol.
     */
    private ActionDefinition getActionDefinitionForView(MenuItemOperation source,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        hu.blackbelt.judo.meta.esm.ui.OperationForm operationForm = source.getOperationForm();
        if (operationForm == null) {
            return null;
        }

        hu.blackbelt.judo.meta.esm.operation.Operation targetOp = source.getTargetOperation();

        // Check if operation has input
        if (targetOp != null && targetOp.getInput() != null &&
            targetOp.getInput().getTarget() != null) {

            hu.blackbelt.judo.meta.esm.structure.Class inputTarget = targetOp.getInput().getTarget();
            if (inputTarget instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType) {
                hu.blackbelt.judo.meta.esm.structure.TransferObjectType inputType =
                    (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) inputTarget;

                // Check if input is mapped
                if (inputType.isMapped()) {
                    // Return OpenOperationInputSelectorActionDefinition
                    ActionDefinition result = ctx.equivalentDiscriminated(operationForm, ActionDefinition.class,
                        "OperationFormMappedInputCallSelectorOpenPageActionDefinition", null);
                    if (result != null) {
                        return result;
                    }
                    // Fallback to creating inline
                    return createOpenOperationInputSelectorActionDefinition(operationForm, ctx);
                } else {
                    // Return OpenOperationInputFormActionDefinition
                    ActionDefinition result = ctx.equivalentDiscriminated(operationForm, ActionDefinition.class,
                        "OperationFormOpenPageUnmappedInputActionDefinition", null);
                    if (result != null) {
                        return result;
                    }
                    // Fallback to creating inline
                    return createOpenOperationInputFormActionDefinition(operationForm, ctx);
                }
            }
        }

        // No input - use OperationFormViewCallActionDefinition (ParameterlessCallOperationActionDefinition)
        // ETL: ret = self.equivalentDiscriminated("OperationFormViewCallActionDefinition", discriminatorId)
        ActorType actorType = ctx.getAttribute("actorType");
        String discriminator = actorType.getName() + "/(esm/" + IdExtensions.getId(operationForm) + ")/OperationForm";
        ActionDefinition result = ctx.equivalentDiscriminated(operationForm, ActionDefinition.class,
            OPERATION_FORM_VIEW_CALL_ACTION_DEFINITION, discriminator);
        if (result != null) {
            return result;
        }
        // Fallback to creating inline
        return createParameterlessCallOperationActionDefinition(source, ctx);
    }

    private ActionDefinition createOpenOperationInputSelectorActionDefinition(
            hu.blackbelt.judo.meta.esm.ui.OperationForm source,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        ActorType actorType = ctx.getAttribute("actorType");
        String id = ctx.buildSourceBasedId(source, "OpenOperationInputSelectorActionDefinition");
        hu.blackbelt.judo.meta.ui.OpenOperationInputSelectorActionDefinition target =
            ctx.createTarget(hu.blackbelt.judo.meta.ui.OpenOperationInputSelectorActionDefinition.class, id);
        target.setName(source.getName() + "::OpenOperationInputSelectorActionDefinition");
        return target;
    }

    private ActionDefinition createOpenOperationInputFormActionDefinition(
            hu.blackbelt.judo.meta.esm.ui.OperationForm source,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        ActorType actorType = ctx.getAttribute("actorType");
        String id = ctx.buildSourceBasedId(source, "OpenOperationInputFormActionDefinition");
        hu.blackbelt.judo.meta.ui.OpenOperationInputFormActionDefinition target =
            ctx.createTarget(hu.blackbelt.judo.meta.ui.OpenOperationInputFormActionDefinition.class, id);
        target.setName(source.getName() + "::OpenOperationInputFormActionDefinition");
        return target;
    }

    private ActionDefinition createParameterlessCallOperationActionDefinition(
            MenuItemOperation menuItemOp,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        hu.blackbelt.judo.meta.esm.ui.OperationForm operationForm = menuItemOp.getOperationForm();
        String id = ctx.buildSourceBasedId(operationForm, "ParameterlessCallOperationActionDefinition");
        hu.blackbelt.judo.meta.ui.ParameterlessCallOperationActionDefinition target =
            ctx.createTarget(hu.blackbelt.judo.meta.ui.ParameterlessCallOperationActionDefinition.class, id);
        target.setName(operationForm.getName() + "::TableOperation");

        // Set operation
        hu.blackbelt.judo.meta.esm.operation.Operation op = menuItemOp.getTargetOperation();
        hu.blackbelt.judo.meta.esm.structure.TransferObjectType tot = menuItemOp.getTargetTransferObjectType();
        if (op != null && tot != null) {
            hu.blackbelt.judo.meta.ui.data.ClassType targetClass = ctx.equivalent(tot, CLASS_TYPE);
            hu.blackbelt.judo.meta.ui.data.OperationType opType = ctx.equivalent(op, OPERATION_TYPE);
            target.setOperation(opType);
            target.setTargetType(targetClass);
        }

        return target;
    }

    private ActionDefinition createInputFormCallOperationActionDefinition(
            MenuItemOperation menuItemOp,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        ActorType actorType = ctx.getAttribute("actorType");
        hu.blackbelt.judo.meta.esm.ui.OperationForm operationForm = menuItemOp.getOperationForm();
        String id = ctx.buildSourceBasedId(operationForm, "InputFormCallOperationActionDefinition");
        hu.blackbelt.judo.meta.ui.InputFormCallOperationActionDefinition target =
            ctx.createTarget(hu.blackbelt.judo.meta.ui.InputFormCallOperationActionDefinition.class, id);
        target.setName(operationForm.getName() + "::InputFormCallOperationActionDefinition");

        // Set operation
        hu.blackbelt.judo.meta.esm.operation.Operation op = menuItemOp.getTargetOperation();
        hu.blackbelt.judo.meta.esm.structure.TransferObjectType tot = menuItemOp.getTargetTransferObjectType();
        if (op != null && tot != null) {
            hu.blackbelt.judo.meta.ui.data.ClassType targetClass = ctx.equivalent(tot, CLASS_TYPE);
            hu.blackbelt.judo.meta.ui.data.OperationType opType = ctx.equivalent(op, OPERATION_TYPE);
            target.setOperation(opType);
        }

        return target;
    }
}
