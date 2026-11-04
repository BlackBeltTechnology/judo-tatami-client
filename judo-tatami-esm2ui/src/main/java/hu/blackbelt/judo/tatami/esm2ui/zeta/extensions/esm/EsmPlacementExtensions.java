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

import hu.blackbelt.judo.meta.ui.Placement;

/**
 * Extension methods for ESM Placement enum conversion.
 * Equivalent to operations/esm/ui/placement.eol
 * 
 * Note: This class does not use @ExtensionMethod annotation because Placement
 * is an enum, not an EObject subtype. Methods are called statically.
 */
public class EsmPlacementExtensions {

    public EsmPlacementExtensions() {
        // Required by Zeta framework
    }

    /**
     * Convert ESM Placement to UI Placement.
     *
     * @param esmPlacement the ESM placement enum value
     * @return the UI placement enum value
     */
    public static Placement asUiPlacement(hu.blackbelt.judo.meta.esm.ui.Placement esmPlacement) {
        if (esmPlacement == null) {
            return Placement.DEFAULT;
        }
        
        switch (esmPlacement) {
            case DEFAULT:
                return Placement.DEFAULT;
            case TOP:
                return Placement.TOP;
            case BOTTOM:
                return Placement.BOTTOM;
            case START:
                return Placement.START;
            case END:
                return Placement.END;
            default:
                return Placement.DEFAULT;
        }
    }
}
