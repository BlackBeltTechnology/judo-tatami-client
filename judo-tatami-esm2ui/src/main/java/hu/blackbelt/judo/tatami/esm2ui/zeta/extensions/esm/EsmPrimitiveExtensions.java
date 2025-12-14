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

import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.type.Primitive;
import hu.blackbelt.judo.zeta.annotation.Cached;
import hu.blackbelt.judo.zeta.annotation.ExtensionMethod;

/**
 * Extension methods for ESM Primitive type elements.
 * Equivalent to operations/esm/type/primitive.eol
 */
@ExtensionMethod(Primitive.class)
public class EsmPrimitiveExtensions {

    public EsmPrimitiveExtensions() {
        // Required by Zeta framework
    }

    /**
     * Get the fully qualified name of a primitive type.
     *
     * @param self the primitive type
     * @return the fully qualified name
     */
    @Cached
    public static String fqName(Primitive self) {
        if (self.eContainer() instanceof NamespaceElement) {
            return EsmNamespaceExtensions.namespaceElementFqName(
                    (NamespaceElement) self.eContainer()) + "::" + self.getName();
        } else {
            return self.getName();
        }
    }
}
