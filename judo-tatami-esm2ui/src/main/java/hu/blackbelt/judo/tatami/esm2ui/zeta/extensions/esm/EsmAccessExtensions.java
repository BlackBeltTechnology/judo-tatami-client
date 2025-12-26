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

import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.zeta.annotation.Cached;
import hu.blackbelt.judo.zeta.annotation.ExtensionMethod;

/**
 * Extension methods for ESM Access elements.
 * Equivalent to operations/esm/accesspoint/access.eol
 */
@ExtensionMethod(Access.class)
public class EsmAccessExtensions {

    public EsmAccessExtensions() {
        // Required by Zeta framework
    }

    /**
     * Get the fully qualified name of an access.
     *
     * @param self the access
     * @return the fully qualified name
     */
    @Cached
    public static String fqName(Access self) {
        return EsmNamespaceExtensions.namespaceElementFqName(
                (hu.blackbelt.judo.meta.esm.namespace.NamespaceElement) self.eContainer())
                + "::" + self.getName();
    }

    /**
     * Check if create operation is supported.
     *
     * @param self the access
     * @param esmUtils the ESM utility instance
     * @return true if create is supported
     */
    @Cached
    public static boolean isCreateSupported(Access self, EsmUtils esmUtils) {
        return esmUtils.isCreateSupported(self);
    }

    /**
     * Check if list operation is supported.
     *
     * @param self the access
     * @param esmUtils the ESM utility instance
     * @return true if list is supported
     */
    @Cached
    public static boolean isListSupported(Access self, EsmUtils esmUtils) {
        return esmUtils.isListSupported(self);
    }

    /**
     * Check if update operation is supported.
     *
     * @param self the access
     * @return true if update is supported
     */
    @Cached
    public static boolean isUpdateSupported(Access self) {
        return self.getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType
                && ((hu.blackbelt.judo.meta.esm.structure.TransferObjectType) self.getTarget()).getMapping() != null 
                && self.isUpdateAllowed();
    }

    /**
     * Check if delete operation is supported.
     *
     * @param self the access
     * @return true if delete is supported
     */
    @Cached
    public static boolean isDeleteSupported(Access self) {
        return self.getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType
                && ((hu.blackbelt.judo.meta.esm.structure.TransferObjectType) self.getTarget()).getMapping() != null
                && self.isDeleteAllowed()
                && (self.getLower() < self.getUpper() || self.getUpper() == -1);
    }

    /**
     * Check if access has a profile annotation.
     *
     * @param self the access
     * @return true if has profile annotation
     */
    @Cached
    public static boolean hasProfile(Access self) {
        return self.getAppliedAnnotations().stream()
                .anyMatch(annotation -> "profile".equals(annotation.getName()));
    }
}
