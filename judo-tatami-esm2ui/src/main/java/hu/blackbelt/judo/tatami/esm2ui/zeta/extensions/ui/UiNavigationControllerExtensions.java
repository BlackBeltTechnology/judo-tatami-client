package hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.ui;

/*-
 * #%L
 * Judo :: Tatami :: Esm2Ui
 * %%
 * Copyright (C) 2018 - 2025 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import hu.blackbelt.judo.meta.ui.Icon;
import hu.blackbelt.judo.meta.ui.NavigationController;
import hu.blackbelt.judo.meta.ui.NavigationItem;
import hu.blackbelt.judo.meta.ui.UiFactory;
import hu.blackbelt.judo.zeta.annotation.ExtensionMethod;

/**
 * Extension methods for UI NavigationController elements.
 * Equivalent to operations/ui/navigationController.eol
 */
@ExtensionMethod(NavigationController.class)
public class UiNavigationControllerExtensions {

    public UiNavigationControllerExtensions() {
        // Required by Zeta framework
    }

    /**
     * Add missing icons to navigation items.
     * If some items have icons and some don't, add default icons to those without.
     *
     * @param self the navigation controller
     */
    public static void addMissingIcons(NavigationController self) {
        boolean hasIconItems = self.getItems().stream()
                .anyMatch(UiLabeledElementExtensions::hasIcon);
        boolean hasMissingIcons = self.getItems().stream()
                .anyMatch(i -> !UiLabeledElementExtensions.hasIcon(i));

        if (hasIconItems && hasMissingIcons) {
            for (NavigationItem item : self.getItems()) {
                if (!UiLabeledElementExtensions.hasIcon(item)) {
                    Icon icon = UiFactory.eINSTANCE.createIcon();
                    icon.setIconName("texture");
                    icon.setName("icon");
                    item.setIcon(icon);
                }
                addMissingIconsToItem(item);
            }
        } else {
            for (NavigationItem item : self.getItems()) {
                addMissingIconsToItem(item);
            }
        }
    }

    /**
     * Add missing icons to a navigation item and its children.
     *
     * @param self the navigation item
     */
    public static void addMissingIconsToItem(NavigationItem self) {
        boolean hasIconItems = self.getItems().stream()
                .anyMatch(UiLabeledElementExtensions::hasIcon);
        boolean hasMissingIcons = self.getItems().stream()
                .anyMatch(i -> !UiLabeledElementExtensions.hasIcon(i));

        if (hasIconItems && hasMissingIcons) {
            for (NavigationItem item : self.getItems()) {
                if (!UiLabeledElementExtensions.hasIcon(item)) {
                    Icon icon = UiFactory.eINSTANCE.createIcon();
                    icon.setIconName("texture");
                    icon.setName("icon");
                    item.setIcon(icon);
                }
                addMissingIconsToItem(item);
            }
        } else {
            for (NavigationItem item : self.getItems()) {
                addMissingIconsToItem(item);
            }
        }
    }
}
