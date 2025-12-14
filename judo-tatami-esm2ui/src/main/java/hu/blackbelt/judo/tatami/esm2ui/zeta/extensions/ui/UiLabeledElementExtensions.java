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
import hu.blackbelt.judo.meta.ui.LabeledElement;
import hu.blackbelt.judo.meta.ui.NamedElement;
import hu.blackbelt.judo.meta.ui.UiFactory;
import hu.blackbelt.judo.meta.ui.VisualElement;
import hu.blackbelt.judo.zeta.annotation.Cached;
import hu.blackbelt.judo.zeta.annotation.ExtensionMethod;

/**
 * Extension methods for UI LabeledElement elements.
 * Equivalent to operations/ui/labeledElement.eol
 */
@ExtensionMethod(LabeledElement.class)
public class UiLabeledElementExtensions {

    public UiLabeledElementExtensions() {
        // Required by Zeta framework
    }

    /**
     * Create an icon for a visual element (which is both NamedElement and LabeledElement).
     *
     * @param self the visual element
     * @param iconName the icon name
     * @param id the icon ID
     */
    public static void createIconForVisualElement(VisualElement self, String iconName, String id) {
        if (iconName != null && !iconName.trim().isEmpty()) {
            Icon icon = UiFactory.eINSTANCE.createIcon();
            icon.setIconName(iconName);
            if (self.getName() != null) {
                icon.setName(anchor(self.getName(), "Icon"));
            }
            self.setIcon(icon);
            // Note: setId would need to be handled through resource ID mechanism
        }
    }

    /**
     * Check if element has a label.
     *
     * @param self the labeled element
     * @return true if has non-empty label
     */
    @Cached
    public static boolean isLabeled(LabeledElement self) {
        return self.getLabel() != null && !self.getLabel().trim().isEmpty();
    }

    /**
     * Check if element has an icon.
     * Note: LabeledElement has getIcon() returning Icon, not getIconName()
     *
     * @param self the labeled element
     * @return true if has an icon
     */
    @Cached
    public static boolean hasIcon(LabeledElement self) {
        return self.getIcon() != null && self.getIcon().getIconName() != null 
            && !self.getIcon().getIconName().trim().isEmpty();
    }

    /**
     * Create an anchor string from base and anchor parts.
     *
     * @param base the base string
     * @param anchor the anchor part
     * @return the anchored string
     */
    private static String anchor(String base, String anchor) {
        return base + "::" + anchor;
    }
}
