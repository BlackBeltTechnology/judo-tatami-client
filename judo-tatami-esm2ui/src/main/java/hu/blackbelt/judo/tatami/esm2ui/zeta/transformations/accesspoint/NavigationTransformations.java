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
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.MenuItemOperation;
import hu.blackbelt.judo.meta.ui.Action;
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.meta.ui.NavigationController;
import hu.blackbelt.judo.meta.ui.data.OperationType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmNamespaceExtensions;
import hu.blackbelt.judo.zeta.annotation.Greedy;
import hu.blackbelt.judo.zeta.annotation.Guard;
import hu.blackbelt.judo.zeta.annotation.TransformRule;
import hu.blackbelt.judo.zeta.annotation.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.*;

/**
 * Transformation rules for ESM ActorType to UI NavigationController.
 *
 * <p>ETL Source: transformations/ui/modules/accesspoint/navigation.etl</p>
 */
@TransformationContext(
    source = ActorType.class,
    target = NavigationController.class
)
public class NavigationTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(NavigationTransformations.class);

    public NavigationTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Navigation Controller ====================

    @TransformRule(
        name = NAVIGATION_CONTROLLER,
        description = "Transform ESM ActorType to UI NavigationController"
    )
    @Greedy
    @Guard(method = "isCurrentActor")
    public TransformFunction<ActorType, NavigationController> navigationController() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            NavigationController target = ctx.createTarget(NavigationController.class);

            LOG.debug("NavigationController: {}", source.getName());
            target.setName(fqName(source) + "::NavigationController");

            // Process menu items for operations
            for (hu.blackbelt.judo.meta.esm.ui.MenuItem menuItem : source.getMenuItems()) {
                if (menuItem instanceof MenuItemOperation) {
                    MenuItemOperation menuOp = (MenuItemOperation) menuItem;
                    hu.blackbelt.judo.meta.esm.ui.OperationForm operationForm = menuOp.getOperationForm();
                    if (operationForm != null) {
                        // Try to find existing Action via equivalentDiscriminated
                        Action action = ctx.equivalentDiscriminated(operationForm, Action.class,
                            "OperationFormCallAction", null);
                        if (action == null) {
                            // Create Action inline if not found
                            action = ctx.createTarget(Action.class);
                            action.setName(operationForm.getName() + "::OperationFormCallAction");
                        }

                        // Set actionDefinition using getActionDefinitionForView dispatch
                        // ETL: action.actionDefinition = menuItem.operationForm.getActionDefinitionForView(menuItem.operationForm.getDiscriminator())
                        if (action.getActionDefinition() == null) {
                            String opFormDiscriminator = actorType.getName() + "/(esm/" + IdExtensions.getId(operationForm) + ")/OperationForm";
                            hu.blackbelt.judo.meta.ui.ActionDefinition actionDef =
                                getActionDefinitionForView(operationForm, opFormDiscriminator, ctx);
                            if (actionDef != null) {
                                action.setActionDefinition(actionDef);
                            }
                        }

                        // ETL: action.ownerDataElement = menuItem.targetTransferObjectType.equivalent("ClassType")
                        hu.blackbelt.judo.meta.ui.data.ClassType ownerType = null;
                        if (menuOp.getTargetTransferObjectType() != null) {
                            ownerType = ctx.equivalent(menuOp.getTargetTransferObjectType(), CLASS_TYPE);
                            action.setOwnerDataElement(ownerType);
                        }

                        // ETL: action.targetDataElement = menuItem.targetOperation.mapOperationType(
                        //          menuItem.targetTransferObjectType.equivalent("ClassType"), menuItem.operationForm)
                        Operation targetOp = menuOp.getTargetOperation();
                        if (targetOp != null && ownerType != null) {
                            OperationType uiOp = mapOperationType(targetOp, ownerType, ctx);
                            if (uiOp != null) {
                                action.setTargetDataElement(uiOp);
                            }
                        }

                        // ETL: override targetPageDefinition based on menu operation's target
                        if (targetOp != null) {
                            if (targetOp.getInput() != null && targetOp.getInput().getTarget() != null
                                    && !((TransferObjectType) targetOp.getInput().getTarget()).isMapped()) {
                                // Unmapped input
                                try {
                                    PageDefinition formPage = ctx.equivalent(operationForm, "OperationUnmappedInputPageDefinition");
                                    if (formPage != null) {
                                        action.setTargetPageDefinition(formPage);
                                    }
                                } catch (Exception e) {
                                    LOG.debug("Could not find OperationUnmappedInputPageDefinition");
                                }
                            } else if (targetOp.getInput() != null && targetOp.getInput().getTarget() != null
                                    && ((TransferObjectType) targetOp.getInput().getTarget()).isMapped()) {
                                // Mapped input (selector)
                                try {
                                    PageDefinition selectorPage = ctx.equivalent(operationForm,
                                        "OperationFormMappedInputSelectorCallOperationPageDefinitionForMenuOperations");
                                    if (selectorPage != null) {
                                        action.setTargetPageDefinition(selectorPage);
                                    }
                                } catch (Exception e) {
                                    LOG.debug("Could not find OperationFormMappedInputSelectorCallOperationPageDefinitionForMenuOperations");
                                }
                            } else if (targetOp.getOutput() != null) {
                                // Output only
                                try {
                                    PageDefinition outputPage = ctx.equivalent(operationForm, "OperationOutputPageDefinition");
                                    if (outputPage != null) {
                                        action.setTargetPageDefinition(outputPage);
                                    }
                                } catch (Exception e) {
                                    LOG.debug("Could not find OperationOutputPageDefinition");
                                }
                            }
                        }

                        action.setIsMenuAction(true);
                        target.getActions().add(action);
                    }
                }
            }

            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean isCurrentActor(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof ActorType)) {
            return false;
        }
        ActorType source = (ActorType) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        return source.equals(actorType);
    }

    // ==================== Helper Methods ====================

    /**
     * Get the action definition for view context - dispatches based on input type.
     * ETL: operationForm.getActionDefinitionForView(discriminatorId)
     */
    private hu.blackbelt.judo.meta.ui.ActionDefinition getActionDefinitionForView(
            hu.blackbelt.judo.meta.esm.ui.OperationForm source, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmOperationFormExtensions.hasInputParameter(source)) {
            if (hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmOperationFormExtensions.hasSelectorInput(source)) {
                return ctx.equivalentDiscriminated(source, hu.blackbelt.judo.meta.ui.ActionDefinition.class,
                    "OperationFormMappedInputCallSelectorOpenPageActionDefinition", discriminator);
            } else {
                return ctx.equivalentDiscriminated(source, hu.blackbelt.judo.meta.ui.ActionDefinition.class,
                    "OperationFormOpenPageUnmappedInputActionDefinition", discriminator);
            }
        } else {
            return ctx.equivalentDiscriminated(source, hu.blackbelt.judo.meta.ui.ActionDefinition.class,
                OPERATION_FORM_TABLE_NON_BULK_CALL_ACTION_DEFINITION, discriminator);
        }
    }

    /**
     * Map ESM Operation to UI OperationType.
     * Searches ownerClass operations by name first, then falls back to ctx.equivalent.
     */
    private OperationType mapOperationType(Operation op, hu.blackbelt.judo.meta.ui.data.ClassType ownerClass,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (ownerClass != null) {
            for (OperationType existingOp : ownerClass.getOperations()) {
                if (op.getName().equals(existingOp.getName())) {
                    return existingOp;
                }
            }
        }
        try {
            return ctx.equivalent(op, OPERATION_TYPE);
        } catch (Exception e) {
            LOG.debug("Could not find OperationType for: {}", op.getName());
            return null;
        }
    }

    private String fqName(NamespaceElement element) {
        // ETL: ActorType.fqName() returns just the simple name
        if (element instanceof ActorType) {
            return hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmActorTypeExtensions.fqName((ActorType) element);
        }
        return EsmNamespaceExtensions.namespaceElementFqName(element);
    }
}
