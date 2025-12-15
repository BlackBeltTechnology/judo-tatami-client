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
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.MenuItemAccess;
import hu.blackbelt.judo.meta.esm.ui.MenuItemGroup;
import hu.blackbelt.judo.meta.esm.ui.MenuItemOperation;
import hu.blackbelt.judo.meta.ui.Action;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmAccessExtensions;
import hu.blackbelt.judo.meta.ui.ActionDefinition;
import hu.blackbelt.judo.meta.ui.Icon;
import hu.blackbelt.judo.meta.ui.NavigationController;
import hu.blackbelt.judo.meta.ui.NavigationItem;
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.meta.ui.data.ClassType;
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
 * Transformation rules for ESM navigation elements to UI NavigationController and NavigationItems.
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
    @Guard(method = "isCurrentActor")
    public TransformFunction<ActorType, NavigationController> navigationController() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            NavigationController target = ctx.createTarget(NavigationController.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/NavigationController");
            LOG.debug("NavigationController: {}", source.getName());
            target.setName(fqName(source) + "::NavigationController");

            // Process menu items for operations
            source.getMenuItems().stream()
                .filter(mi -> mi instanceof MenuItemOperation)
                .map(mi -> (MenuItemOperation) mi)
                .forEach(menuItem -> {
                    // Create action for menu operation
                    Action action = ctx.equivalent(menuItem.getOperationForm(), Action.class);
                    if (action != null) {
                        action.setIsMenuAction(true);
                        target.getActions().add(action);
                    }
                });

            return target;
        };
    }

    // ==================== Menu Item Access (Table) ====================

    @TransformRule(
        name = ACCESS_MENU_NAVIGATION_ITEM_TABLE,
        description = "Transform ESM MenuItemAccess to UI NavigationItem for table"
    )
    @Greedy
    @Guard(method = "menuItemAccessTableGuard")
    public TransformFunction<MenuItemAccess, NavigationItem> accessMenuNavigationItemTable() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            NavigationItem target = createBaseNavigationItem(source, ctx, actorType);
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/AccessMenuNavigationItemTable");

            // Set target to access table page
            PageDefinition tablePage = ctx.equivalent(source.getAccess(), PageDefinition.class);
            target.setTarget(tablePage);

            return target;
        };
    }

    // ==================== Menu Item Access (View) ====================

    @TransformRule(
        name = ACCESS_MENU_NAVIGATION_ITEM_VIEW,
        description = "Transform ESM MenuItemAccess to UI NavigationItem for view"
    )
    @Greedy
    @Guard(method = "menuItemAccessViewGuard")
    public TransformFunction<MenuItemAccess, NavigationItem> accessMenuNavigationItemView() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            NavigationItem target = createBaseNavigationItem(source, ctx, actorType);
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/AccessMenuNavigationItemView");

            // Set target to access view page
            PageDefinition viewPage = ctx.equivalent(source.getAccess(), PageDefinition.class);
            target.setTarget(viewPage);

            return target;
        };
    }

    // ==================== Menu Item Group ====================

    @TransformRule(
        name = MENU_ITEM_GROUP,
        description = "Transform ESM MenuItemGroup to UI NavigationItem"
    )
    @Guard(method = "menuItemGroupGuard")
    public TransformFunction<MenuItemGroup, NavigationItem> menuItemGroup() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            NavigationItem target = ctx.createTarget(NavigationItem.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/MenuItemGroup");

            LOG.debug("Create Navigation Group: {}", source.getName());
            target.setName(fqName(actorType) + "::MenuItemGroup::" + source.getName());
            target.setLabel(source.getLabel());

            // Set icon
            if (hasIcon(source)) {
                Icon icon = ctx.equivalent(source, Icon.class);
                target.setIcon(icon);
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

    // ==================== Menu Item Group Icon ====================

    @TransformRule(
        name = MENU_ITEM_GROUP_ICON,
        description = "Transform ESM MenuItemGroup to UI Icon"
    )
    @Guard(method = "menuItemGroupIconGuard")
    public TransformFunction<MenuItemGroup, Icon> menuItemGroupIcon() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            Icon target = ctx.createTarget(Icon.class);

            target.setIconName(source.getIconName());
            target.setName(fqName(actorType) + "::MenuItemGroupIcon::" + source.getName());
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/MenuItemGroupIcon");

            return target;
        };
    }

    // ==================== Menu Item Operation ====================

    @TransformRule(
        name = MENU_ITEM_OPERATION,
        description = "Transform ESM MenuItemOperation to UI NavigationItem"
    )
    @Guard(method = "menuItemOperationGuard")
    public TransformFunction<MenuItemOperation, NavigationItem> menuItemOperation() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            NavigationItem target = ctx.createTarget(NavigationItem.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/MenuItemOperation");
            target.setName(fqName(actorType) + "::MenuItemOperation::" + source.getName());
            target.setLabel(source.getLabel());

            // Set icon
            Icon icon = ctx.equivalent(source, Icon.class);
            target.setIcon(icon);

            // Set action definition
            ActionDefinition actionDef = ctx.equivalent(source.getOperationForm(), ActionDefinition.class);
            target.setActionDefinition(actionDef);
            if (actionDef != null && source.getTargetTransferObjectType() != null) {
                ClassType targetType = ctx.equivalent(source.getTargetTransferObjectType(), ClassType.class);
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

    public boolean isCurrentActor(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof ActorType)) {
            return false;
        }
        ActorType source = (ActorType) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        return source.equals(actorType);
    }

    public boolean menuItemAccessTableGuard(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof MenuItemAccess)) {
            return false;
        }
        MenuItemAccess source = (MenuItemAccess) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        return source.eContainer() == actorType
            && !source.isHidden()
            && source.getAccess() != null
            && source.getAccess().getTarget() != null
            && isTableDefined(source.getAccess().getTarget())
            && source.getAccess().getUpper() != 1;
    }

    public boolean menuItemAccessViewGuard(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof MenuItemAccess)) {
            return false;
        }
        MenuItemAccess source = (MenuItemAccess) eObject;
        return source.getAccess() != null
            && source.getAccess().getTarget() != null
            && isViewDefined(source.getAccess().getTarget())
            && source.getAccess().getUpper() == 1;
    }

    public boolean menuItemGroupGuard(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof MenuItemGroup)) {
            return false;
        }
        MenuItemGroup source = (MenuItemGroup) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        return source.eContainer() == actorType;
    }

    public boolean menuItemGroupIconGuard(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof MenuItemGroup)) {
            return false;
        }
        MenuItemGroup source = (MenuItemGroup) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        return hasIcon(source) && source.eContainer() == actorType;
    }

    public boolean menuItemOperationGuard(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof MenuItemOperation)) {
            return false;
        }
        MenuItemOperation source = (MenuItemOperation) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        return source.eContainer() == actorType;
    }

    // ==================== Helper Methods ====================

    private NavigationItem createBaseNavigationItem(MenuItemAccess source, 
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx, ActorType actorType) {
        NavigationItem target = ctx.createTarget(NavigationItem.class);

        LOG.debug("Create Access Navigation: {}", EsmAccessExtensions.fqName(source.getAccess()));
        target.setName(EsmAccessExtensions.fqName(source.getAccess()) + "::NavigationItem");
        target.setLabel(source.getLabel());

        // Set icon
        Icon icon = ctx.equivalent(source, Icon.class);
        target.setIcon(icon);

        // Add annotations
        source.getAppliedAnnotations().forEach(annotation -> {
            hu.blackbelt.judo.meta.ui.data.Annotation uiAnnotation = 
                ctx.equivalent(annotation, hu.blackbelt.judo.meta.ui.data.Annotation.class);
            if (uiAnnotation != null) {
                target.getAnnotations().add(uiAnnotation);
            }
        });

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
    }

    private void addToParentNavigation(EObject source, NavigationItem target, 
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx, ActorType actorType) {
        MenuItemGroup menuGroup = getMenuGroup(source);
        if (menuGroup != null) {
            NavigationItem parentGroup = ctx.equivalent(menuGroup, NavigationItem.class);
            if (parentGroup != null) {
                parentGroup.getItems().add(target);
            }
        } else {
            NavigationController navController = ctx.equivalent(actorType, NavigationController.class);
            if (navController != null) {
                navController.getItems().add(target);
            }
        }
    }

    private MenuItemGroup getMenuGroup(EObject source) {
        if (source instanceof MenuItemAccess) {
            return ((MenuItemAccess) source).getMenuGroup();
        } else if (source instanceof MenuItemGroup) {
            return ((MenuItemGroup) source).getMenuGroup();
        } else if (source instanceof MenuItemOperation) {
            return ((MenuItemOperation) source).getMenuGroup();
        }
        return null;
    }

    private boolean hasIcon(Object element) {
        if (element instanceof MenuItemGroup) {
            return ((MenuItemGroup) element).getIconName() != null;
        }
        if (element instanceof MenuItemAccess) {
            return ((MenuItemAccess) element).getIconName() != null;
        }
        if (element instanceof NavigationItem) {
            return ((NavigationItem) element).getIcon() != null;
        }
        return false;
    }

    private boolean isLabeled(NavigationItem item) {
        return item.getLabel() != null && !item.getLabel().isEmpty();
    }

    private boolean hasIcon(NavigationItem item) {
        return item.getIcon() != null;
    }

    private String getUiLabel(Object element) {
        if (element instanceof MenuItemGroup) {
            return ((MenuItemGroup) element).getLabel();
        }
        if (element instanceof MenuItemAccess) {
            MenuItemAccess access = (MenuItemAccess) element;
            return access.getLabel() != null ? access.getLabel() : access.getAccess().getName();
        }
        if (element instanceof MenuItemOperation) {
            MenuItemOperation op = (MenuItemOperation) element;
            return op.getLabel() != null ? op.getLabel() : op.getName();
        }
        return "";
    }

    private boolean isTableDefined(hu.blackbelt.judo.meta.esm.structure.Class clazz) {
        // Table is only available on TransferObjectType
        if (clazz instanceof TransferObjectType) {
            TransferObjectType tot = (TransferObjectType) clazz;
            return tot.getTable() != null && !tot.getTable().getColumns().isEmpty();
        }
        return false;
    }

    private boolean isViewDefined(hu.blackbelt.judo.meta.esm.structure.Class clazz) {
        // View is only available on TransferObjectType
        if (clazz instanceof TransferObjectType) {
            TransferObjectType tot = (TransferObjectType) clazz;
            return tot.getView() != null && !tot.getView().getComponents().isEmpty();
        }
        return false;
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
}
