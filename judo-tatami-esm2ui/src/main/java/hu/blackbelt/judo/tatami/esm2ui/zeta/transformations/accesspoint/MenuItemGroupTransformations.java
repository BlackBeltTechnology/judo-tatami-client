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
import hu.blackbelt.judo.meta.ui.Icon;
import hu.blackbelt.judo.meta.ui.NavigationController;
import hu.blackbelt.judo.meta.ui.NavigationItem;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmVisualElementExtensions;
import hu.blackbelt.judo.zeta.annotation.Guard;
import hu.blackbelt.judo.zeta.annotation.TransformRule;
import hu.blackbelt.judo.zeta.annotation.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
import org.eclipse.emf.ecore.EObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.*;

/**
 * Transformation rules for ESM MenuItemGroup to UI NavigationItem.
 *
 * <p>ETL Source: transformations/ui/modules/accesspoint/navigation.etl</p>
 */
@TransformationContext(
    source = MenuItemGroup.class,
    target = NavigationItem.class
)
public class MenuItemGroupTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(MenuItemGroupTransformations.class);

    public MenuItemGroupTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Menu Item Group ====================

    @TransformRule(
        name = MENU_ITEM_GROUP,
        description = "Transform ESM MenuItemGroup to UI NavigationItem"
    )
    // Not @Greedy - transformed on-demand when requested via equivalent()
    // This ensures parent MenuItemGroups are transformed before children
    @Guard(method = "menuItemGroupGuard")
    public TransformFunction<MenuItemGroup, NavigationItem> menuItemGroup() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            NavigationItem target = ctx.createTarget(NavigationItem.class, source, MENU_ITEM_GROUP);


            LOG.debug("Create Navigation Group: {}", source.getName());
            // ETL: s.eContainer.fqName().anchor("MenuItemGroup", s.name) = "ActorName::MenuItemGroup/groupName"
            target.setName(fqName(actorType) + "::MenuItemGroup/" + source.getName());
            target.setLabel(source.getLabel());

            // Set icon
            if (hasIcon(source)) {
                Icon icon = ctx.equivalent(source, MENU_ITEM_GROUP_ICON);
                target.setIcon(icon);
            }

            // Set hidden by
            if (source.getHiddenBy() != null) {
                target.setHiddenBy(source.getHiddenBy().getName());
            }

            // Set label if not labeled and no icon
            if (!isLabeled(target) && !hasIcon(target)) {
                target.setLabel(EsmVisualElementExtensions.getUiLabel(source));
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

            Icon target = ctx.createTarget(Icon.class, source, MENU_ITEM_GROUP_ICON);

            target.setIconName(source.getIconName());
            // ETL: s.eContainer.fqName().anchor("MenuItemGroupIcon", s.name)
            target.setName(fqName(actorType) + "::MenuItemGroupIcon/" + source.getName());

            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean menuItemGroupGuard(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof MenuItemGroup)) {
            return false;
        }
        MenuItemGroup source = (MenuItemGroup) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        // Check if it's a direct child of the actorType (via menuItems containment)
        return isContainedByActorType(source, actorType);
    }

    public boolean menuItemGroupIconGuard(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof MenuItemGroup)) {
            return false;
        }
        MenuItemGroup source = (MenuItemGroup) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        return hasIcon(source) && isContainedByActorType(source, actorType);
    }

    // ==================== Helper Methods ====================

    private boolean isContainedByActorType(MenuItemGroup source, ActorType actorType) {
        // MenuItemGroup is contained in ActorType.menuItems
        return source.eContainer() == actorType;
    }

    private void addToParentNavigation(MenuItemGroup source, NavigationItem target,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx, ActorType actorType) {
        MenuItemGroup menuGroup = source.getMenuGroup();
        if (menuGroup != null) {
            // Use equivalentDiscriminated to get specifically the NavigationItem (not Icon)
            // First trigger the transformation with equivalent(), then get the specific result
            NavigationItem parentGroup = getMenuItemGroupNavigationItem(menuGroup, ctx);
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

    private NavigationItem getMenuItemGroupNavigationItem(MenuItemGroup menuGroup,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // Use rule-named equivalent lookup - ETL: s.equivalent("MenuItemGroup")
        NavigationItem result = ctx.equivalent(menuGroup, MENU_ITEM_GROUP);
        if (result != null) {
            return result;
        }
        LOG.debug("Could not get NavigationItem for MenuItemGroup: {}", menuGroup.getName());
        return null;
    }

    private boolean hasIcon(MenuItemGroup element) {
        return element.getIconName() != null;
    }

    private boolean isLabeled(NavigationItem item) {
        return item.getLabel() != null && !item.getLabel().isEmpty();
    }

    private boolean hasIcon(NavigationItem item) {
        return item.getIcon() != null;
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
}
