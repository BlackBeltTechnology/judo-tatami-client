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

import hu.blackbelt.judo.meta.esm.ui.Tabular;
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
}
