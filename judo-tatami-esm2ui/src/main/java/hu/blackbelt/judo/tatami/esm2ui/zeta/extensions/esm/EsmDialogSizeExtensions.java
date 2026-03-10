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

import hu.blackbelt.judo.meta.ui.DialogSize;

/**
 * Extension methods for ESM DialogSize enum conversion.
 * Equivalent to operations/esm/ui/dialogSize.eol
 * 
 * Note: This class does not use @ExtensionMethod annotation because DialogSize
 * is an enum, not an EObject subtype. Methods are called statically.
 */
public class EsmDialogSizeExtensions {

    public EsmDialogSizeExtensions() {
        // Required by Zeta framework
    }

    /**
     * Convert ESM DialogSize to UI DialogSize.
     *
     * @param esmDialogSize the ESM dialog size enum value
     * @return the UI dialog size enum value
     */
    public static DialogSize asUiDialogSize(hu.blackbelt.judo.meta.esm.ui.DialogSize esmDialogSize) {
        if (esmDialogSize == null) {
            return null;
        }

        // ETL's asUiDialogSize() only handles XS/SM/MD/LG/XL - returns null for UNDEFINED
        // In ETL, assigning null to PageDefinition.dialogSize leaves the EMF default (XS)
        switch (esmDialogSize) {
            case XS:
                return DialogSize.XS;
            case SM:
                return DialogSize.SM;
            case MD:
                return DialogSize.MD;
            case LG:
                return DialogSize.LG;
            case XL:
                return DialogSize.XL;
            default:
                return null;
        }
    }
}
