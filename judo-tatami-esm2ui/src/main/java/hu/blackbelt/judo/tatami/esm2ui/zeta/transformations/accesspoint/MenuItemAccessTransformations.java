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
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.MenuItemAccess;
import hu.blackbelt.judo.meta.esm.ui.MenuItemGroup;
import hu.blackbelt.judo.meta.ui.Icon;
import hu.blackbelt.judo.meta.ui.NavigationController;
import hu.blackbelt.judo.meta.ui.NavigationItem;
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmAccessExtensions;
import hu.blackbelt.judo.zeta.annotation.Greedy;
import hu.blackbelt.judo.zeta.annotation.Guard;
import hu.blackbelt.judo.zeta.annotation.TransformRule;
import hu.blackbelt.judo.zeta.annotation.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.*;

/**
 * Transformation rules for ESM MenuItemAccess to UI NavigationItem.
 *
 * <p>ETL Source: transformations/ui/modules/accesspoint/navigation.etl</p>
 */
@TransformationContext(
    source = MenuItemAccess.class,
    target = NavigationItem.class
)
public class MenuItemAccessTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(MenuItemAccessTransformations.class);

    public MenuItemAccessTransformations() {
        // No-arg constructor required by TransformationRegistry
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

    // ==================== Guard Methods ====================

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
        ActorType actorType = ctx.getAttribute("actorType");
        return source.eContainer() == actorType
            && !source.isHidden()
            && source.getAccess() != null
            && source.getAccess().getTarget() != null
            && isViewDefined(source.getAccess().getTarget())
            && source.getAccess().getUpper() == 1;
    }

    // ==================== Helper Methods ====================

    private NavigationItem createBaseNavigationItem(MenuItemAccess source,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx, ActorType actorType) {
        NavigationItem target = ctx.createTarget(NavigationItem.class);

        LOG.debug("Create Access Navigation: {}", EsmAccessExtensions.fqName(source.getAccess()));
        target.setName(EsmAccessExtensions.fqName(source.getAccess()) + "::NavigationItem");
        target.setLabel(source.getLabel());

        // Set icon - create inline if source has icon
        // Use ctx.create() for Icon since it's contained in NavigationItem, not a separate transformation target
        if (hasIcon(source)) {
            Icon icon = ctx.create(Icon.class);
            IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/VisualElementIcon");
            icon.setIconName(source.getIconName());
            icon.setName(EsmAccessExtensions.fqName(source.getAccess()) + "::Icon");
            target.setIcon(icon);
        }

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

    private void addToParentNavigation(MenuItemAccess source, NavigationItem target,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx, ActorType actorType) {
        MenuItemGroup menuGroup = source.getMenuGroup();
        if (menuGroup != null) {
            // Get parent's NavigationItem using helper to handle disambiguation
            NavigationItem parentGroup = getMenuItemGroupNavigationItem(menuGroup, ctx);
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

    private NavigationItem getMenuItemGroupNavigationItem(MenuItemGroup menuGroup,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // First, try to get already-created equivalent using discriminated lookup
        try {
            NavigationItem result = ctx.equivalentDiscriminated(menuGroup, NavigationItem.class, MENU_ITEM_GROUP, null);
            if (result != null) {
                return result;
            }
        } catch (Exception e) {
            // Not yet created, will trigger below
        }
        // Trigger the transformation and check the result type
        Object equivalent = ctx.equivalent(menuGroup, NavigationItem.class);
        if (equivalent instanceof NavigationItem) {
            return (NavigationItem) equivalent;
        }
        LOG.debug("Could not get NavigationItem for MenuItemGroup: {}", menuGroup.getName());
        return null;
    }

    private boolean isLabeled(NavigationItem item) {
        return item.getLabel() != null && !item.getLabel().isEmpty();
    }

    private boolean hasIcon(MenuItemAccess source) {
        return source.getIconName() != null && !source.getIconName().isEmpty();
    }

    private boolean hasIcon(NavigationItem item) {
        return item.getIcon() != null;
    }

    private String getUiLabel(MenuItemAccess access) {
        return access.getLabel() != null ? access.getLabel() : access.getAccess().getName();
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
}
