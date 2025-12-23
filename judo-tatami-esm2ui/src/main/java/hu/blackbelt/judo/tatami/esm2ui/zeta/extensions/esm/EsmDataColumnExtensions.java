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

import hu.blackbelt.judo.meta.esm.ui.ColumnSort;
import hu.blackbelt.judo.meta.esm.ui.DataColumn;
import hu.blackbelt.judo.meta.ui.Sort;
import hu.blackbelt.judo.zeta.annotation.Cached;
import hu.blackbelt.judo.zeta.annotation.ExtensionMethod;

/**
 * Extension methods for ESM DataColumn elements.
 * Equivalent to operations/esm/ui/dataColumn.eol
 */
@ExtensionMethod(DataColumn.class)
public class EsmDataColumnExtensions {

    public EsmDataColumnExtensions() {
        // Required by Zeta framework
    }

    /**
     * Check if data column is a query component.
     *
     * @param self the data column
     * @return true if the data feature member is a query
     */
    @Cached
    public static boolean isQueryComponent(DataColumn self) {
        return self.getDataFeature() != null
                && self.getDataFeature().getMember() != null
                && self.getDataFeature().getMember().isIsQuery();
    }

    /**
     * Get the UI Sort enum value for a data column.
     *
     * @param self the data column
     * @return the UI Sort enum value
     */
    @Cached
    public static Sort getUiSort(DataColumn self) {
        if (self.getSort() == ColumnSort.ASC) {
            return Sort.ASC;
        } else if (self.getSort() == ColumnSort.DESC) {
            return Sort.DESC;
        }
        return Sort.NONE;
    }

    /**
     * Get the UI label for a data column.
     *
     * @param self the data column
     * @return the label string
     */
    @Cached
    public static String getUiLabel(DataColumn self) {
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
}
