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

import hu.blackbelt.judo.meta.ui.Fit;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.meta.ui.Stretch;
import hu.blackbelt.judo.meta.ui.VisualElement;
import hu.blackbelt.judo.zeta.annotation.ExtensionMethod;
import org.eclipse.emf.ecore.EObject;

import java.util.Map;

/**
 * Extension methods for UI VisualElement elements.
 * Equivalent to operations/ui/visualElement.eol
 */
@ExtensionMethod(VisualElement.class)
public class UiVisualElementExtensions {

    public UiVisualElementExtensions() {
        // Required by Zeta framework
    }

    /**
     * Set visual properties from an ESM component.
     *
     * @param self the visual element
     * @param component the source ESM component
     * @param positionMap map for tracking element positions
     */
    public static void setVisualProperties(
            VisualElement self,
            hu.blackbelt.judo.meta.esm.ui.Component component,
            Map<Object, Integer> positionMap) {

        self.setName(component.getName());
        self.setLabel(component.getLabel());

        // Track position
        Integer pos = positionMap.get(component);
        if (pos != null) {
            positionMap.put(self, pos);
        } else {
            positionMap.put(self, 0);
        }

        if (component.getSubTheme() != null) {
            self.setSubTheme(component.getSubTheme());
        }

        // isCustomImplementation is a boolean method on VisualElement
        if (component.isCustomImplementation()) {
            self.setCustomImplementation(true);
        }

        // Note: isOnBlur() doesn't exist on ESM Component - skip this property

        self.setCol(component.getCol());
        self.setRow(component.getRow());

        // Map fit enum
        if (component.getFit() == hu.blackbelt.judo.meta.esm.ui.Fit.LOOSE) {
            self.setFit(Fit.LOOSE);
        } else if (component.getFit() == hu.blackbelt.judo.meta.esm.ui.Fit.TIGHT) {
            self.setFit(Fit.TIGHT);
        }

        // Map stretch enum
        if (component.getStretch() == hu.blackbelt.judo.meta.esm.ui.Stretch.NONE) {
            self.setStretch(Stretch.NONE);
        } else if (component.getStretch() == hu.blackbelt.judo.meta.esm.ui.Stretch.HORIZONTAL) {
            self.setStretch(Stretch.HORIZONTAL);
        } else if (component.getStretch() == hu.blackbelt.judo.meta.esm.ui.Stretch.VERTICAL) {
            self.setStretch(Stretch.VERTICAL);
        } else {
            self.setStretch(Stretch.BOTH);
        }

        self.setIsInCard(isInCard(component));

        // Note: enabledBy, hiddenBy, requiredBy, minValueBy, maxValueBy
        // require transformation context to resolve equivalent mappings
    }

    /**
     * Get the page container for a visual element.
     * Traverses up the container hierarchy.
     *
     * @param self the visual element
     * @return the page container or null
     */
    public static PageContainer getPageContainer(VisualElement self) {
        if (self instanceof PageContainer) {
            return (PageContainer) self;
        } else if (self.eContainer() != null && self.eContainer() instanceof VisualElement) {
            return getPageContainer((VisualElement) self.eContainer());
        }
        return null;
    }

    /**
     * Check if component is in a card.
     *
     * @param component the component
     * @return true if in card
     */
    private static boolean isInCard(hu.blackbelt.judo.meta.esm.ui.Component component) {
        // Implementation depends on component structure
        // This is a placeholder - actual logic needed based on ESM model
        return false;
    }
}
