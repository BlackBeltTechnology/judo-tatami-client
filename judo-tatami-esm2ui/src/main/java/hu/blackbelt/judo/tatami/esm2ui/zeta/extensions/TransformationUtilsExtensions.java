package hu.blackbelt.judo.tatami.esm2ui.zeta.extensions;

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


/**
 * Utility extension methods for transformations.
 * Equivalent to operations/transformationUtils.eol
 */
public class TransformationUtilsExtensions {

    public TransformationUtilsExtensions() {
        // Required by Zeta framework
    }

    /**
     * Create an anchor string from base and single anchor.
     *
     * @param base the base string
     * @param anchor1 first anchor part
     * @return the anchored string
     */
    public static String anchor(String base, String anchor1) {
        return anchor(base, anchor1, null);
    }

    /**
     * Create an anchor string from base and two anchors.
     *
     * @param base the base string
     * @param anchor1 first anchor part
     * @param anchor2 second anchor part
     * @return the anchored string
     */
    public static String anchor(String base, String anchor1, String anchor2) {
        if (anchor1 == null) {
            return base;
        } else {
            if (anchor2 == null) {
                return base + "::" + anchor1;
            } else {
                return anchor(base, anchor1, null) + "/" + anchor2;
            }
        }
    }

}
