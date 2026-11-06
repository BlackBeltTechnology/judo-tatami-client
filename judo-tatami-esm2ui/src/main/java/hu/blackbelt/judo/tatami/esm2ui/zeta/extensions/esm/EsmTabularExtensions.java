package hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm;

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

import hu.blackbelt.judo.meta.esm.ui.DataFilter;
import hu.blackbelt.judo.meta.esm.ui.FilterOperationType;
import hu.blackbelt.judo.meta.esm.ui.Tabular;
import hu.blackbelt.judo.meta.ui.CheckboxSelection;
import hu.blackbelt.judo.zeta.annotation.Cached;
import hu.blackbelt.judo.zeta.annotation.ExtensionMethod;

/**
 * Extension methods for ESM Tabular elements.
 * Equivalent to operations/esm/ui/tabular.eol
 */
@ExtensionMethod(Tabular.class)
public class EsmTabularExtensions {

    public EsmTabularExtensions() {
        // Required by Zeta framework
    }

    /**
     * Check if tabular has user-defined filters.
     *
     * @param self the tabular element
     * @return true if has filters defined
     */
    @Cached
    public static boolean userDefinedFilters(Tabular self) {
        return self.getFilters() != null && !self.getFilters().isEmpty();
    }

    /**
     * Get the checkbox selection UI enum value.
     *
     * @param self the tabular element
     * @return the checkbox selection enum
     */
    @Cached
    public static CheckboxSelection getCheckboxSelection(Tabular self) {
        hu.blackbelt.judo.meta.esm.ui.CheckboxSelection esmValue = self.getCheckboxSelection();
        if (esmValue == hu.blackbelt.judo.meta.esm.ui.CheckboxSelection.ENABLED) {
            return CheckboxSelection.ENABLED;
        } else if (esmValue == hu.blackbelt.judo.meta.esm.ui.CheckboxSelection.DISABLED) {
            return CheckboxSelection.DISABLED;
        }
        return CheckboxSelection.AUTO;
    }

    /**
     * Get the UI label for a data filter.
     *
     * @param self the data filter
     * @return the label string
     */
    @Cached
    public static String getUiLabel(DataFilter self) {
        String lab = self.getLabel();
        if (lab == null && self.getName() != null) {
            String name = self.getName();
            if (!name.isEmpty()) {
                name = Character.toUpperCase(name.charAt(0)) + name.substring(1);
            }
            return name.replaceAll(
                    "(?<=[A-Z])(?=[A-Z][a-z])|" +
                    "(?<=[^A-Z])(?=[A-Z])|" +
                    "(_)|" +
                    "(?<=[A-Za-z \\u0080-\\u9fff])(?=[^A-Za-z \\u0080-\\u9fff])",
                    " ");
        }
        return lab != null ? lab : "";
    }

    /**
     * Convert ESM filter operation type to UI filter operation type.
     *
     * @param type the ESM filter operation type
     * @return the UI filter operation type
     */
    @Cached
    public static hu.blackbelt.judo.meta.ui.FilterOperationType asUiFilterOperationType(FilterOperationType type) {
        if (type == null) {
            return null;
        }
        switch (type) {
            case EQUAL:
                return hu.blackbelt.judo.meta.ui.FilterOperationType.EQUAL;
            case NOT_EQUAL:
                return hu.blackbelt.judo.meta.ui.FilterOperationType.NOT_EQUAL;
            case LIKE:
                return hu.blackbelt.judo.meta.ui.FilterOperationType.LIKE;
            case LESS:
                return hu.blackbelt.judo.meta.ui.FilterOperationType.LESS;
            case LESS_OR_EQUAL:
                return hu.blackbelt.judo.meta.ui.FilterOperationType.LESS_OR_EQUAL;
            case GREATER:
                return hu.blackbelt.judo.meta.ui.FilterOperationType.GREATER;
            case GREATER_OR_EQUAL:
                return hu.blackbelt.judo.meta.ui.FilterOperationType.GREATER_OR_EQUAL;
            default:
                return null;
        }
    }
}
