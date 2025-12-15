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

import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.NamedElement;
import hu.blackbelt.judo.zeta.annotation.Cached;
import hu.blackbelt.judo.zeta.annotation.ExtensionMethod;
import org.eclipse.emf.ecore.EObject;

/**
 * Extension methods for UI NamedElement elements.
 * Equivalent to operations/ui/namedElement.eol
 */
@ExtensionMethod(NamedElement.class)
public class UiNamedElementExtensions {

    public UiNamedElementExtensions() {
        // Required by Zeta framework
    }

    /**
     * Get the root application for a named element.
     * Traverses up the container hierarchy to find the Application.
     *
     * @param self the named element
     * @return the root application
     */
    @Cached
    public static Application getRootApplication(NamedElement self) {
        EObject container = self.eContainer();
        if (container instanceof Application) {
            return (Application) container;
        } else if (container instanceof NamedElement) {
            return getRootApplication((NamedElement) container);
        }
        return null;
    }
}
