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
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.zeta.annotation.Cached;
import hu.blackbelt.judo.zeta.annotation.ExtensionMethod;
import org.eclipse.emf.ecore.EObject;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Extension methods for ESM namespace elements.
 * Equivalent to operations/esm/namespace/namespaceElement.eol
 */
@ExtensionMethod(NamespaceElement.class)
public class EsmNamespaceExtensions {

    /**
     * Local cache for namespaceElementFqName results.
     * Uses identity-based key to avoid issues with overridden equals/hashCode.
     */
    private static final Map<Integer, String> FQNAME_CACHE = new ConcurrentHashMap<>();

    /**
     * Clear the fqName cache. Call this at the start of each transformation.
     */
    public static void clearCache() {
        FQNAME_CACHE.clear();
    }

    public EsmNamespaceExtensions() {
        // Required by Zeta framework
    }

    /**
     * Get the fully qualified name of a namespace element.
     * Traverses up the container hierarchy to build the full path.
     *
     * @param self the namespace element
     * @return the fully qualified name (e.g., "package1::package2::ElementName")
     */
    @Cached
    public static String namespaceElementFqName(NamespaceElement self) {
        int key = System.identityHashCode(self);
        String cached = FQNAME_CACHE.get(key);
        if (cached != null) {
            return cached;
        }

        StringBuilder fqName = new StringBuilder(self.getName());
        EObject container = self.eContainer();

        while (container instanceof Package) {
            fqName.insert(0, ((Package) container).getName() + "::");
            container = container.eContainer();
        }

        String result = fqName.toString();
        FQNAME_CACHE.put(key, result);
        return result;
    }
}
