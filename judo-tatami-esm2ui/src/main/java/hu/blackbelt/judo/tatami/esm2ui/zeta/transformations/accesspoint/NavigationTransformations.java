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
import hu.blackbelt.judo.meta.esm.ui.MenuItemOperation;
import hu.blackbelt.judo.meta.ui.Action;
import hu.blackbelt.judo.meta.ui.UiFactory;
import hu.blackbelt.judo.meta.ui.NavigationController;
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

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/NavigationController");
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
                            action = UiFactory.eINSTANCE.createAction();
                            IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(operationForm) + ")/OperationFormCallAction");
                            action.setName(operationForm.getName() + "::OperationFormCallAction");

                            // Set actionDefinition
                            hu.blackbelt.judo.meta.ui.ActionDefinition actionDef = ctx.equivalentDiscriminated(operationForm,
                                hu.blackbelt.judo.meta.ui.ActionDefinition.class, "OperationFormCallActionDefinition", null);
                            if (actionDef == null) {
                                // Create inline ActionDefinition
                                hu.blackbelt.judo.meta.ui.InputFormCallOperationActionDefinition inlineDef =
                                    ctx.createTarget(hu.blackbelt.judo.meta.ui.InputFormCallOperationActionDefinition.class);
                                IdExtensions.setId(inlineDef, actorType.getName() + "/(esm/" + IdExtensions.getId(operationForm) + ")/OperationFormCallActionDefinition");
                                inlineDef.setName(operationForm.getName() + "::InputFormCallOperationActionDefinition");

                                // Set operation if available
                                if (menuOp.getTargetOperation() != null && menuOp.getTargetTransferObjectType() != null) {
                                    hu.blackbelt.judo.meta.ui.data.OperationType opType = ctx.equivalent(
                                        menuOp.getTargetOperation(), hu.blackbelt.judo.meta.ui.data.OperationType.class);
                                    inlineDef.setOperation(opType);
                                }
                                actionDef = inlineDef;
                            }
                            action.setActionDefinition(actionDef);

                            // Set ownerDataElement
                            if (menuOp.getTargetTransferObjectType() != null) {
                                hu.blackbelt.judo.meta.ui.data.ClassType ownerType = ctx.equivalent(
                                    menuOp.getTargetTransferObjectType(), hu.blackbelt.judo.meta.ui.data.ClassType.class);
                                action.setOwnerDataElement(ownerType);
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

    private String fqName(NamespaceElement element) {
        StringBuilder fqName = new StringBuilder(element.getName());
        EObject container = element.eContainer();
        while (container instanceof Package) {
            fqName.insert(0, ((Package) container).getName() + "::");
            container = container.eContainer();
        }
        return fqName.toString();
    }
}
