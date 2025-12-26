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

import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.ui.ButtonGroup;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.zeta.annotation.ExtensionMethod;
import org.eclipse.emf.ecore.EObject;

/**
 * Extension methods for UI PageContainer elements.
 * Equivalent to operations/ui/pageContainer.eol
 */
@ExtensionMethod(PageContainer.class)
public class UiPageContainerExtensions {

    public UiPageContainerExtensions() {
        // Required by Zeta framework
    }

    /**
     * Set transfer package name tokens from source transfer object type.
     *
     * @param self the page container
     * @param source the source transfer object type
     */
    public static void setTransferPackageNameTokens(PageContainer self, TransferObjectType source) {
        EObject container = source.eContainer();
        while (container instanceof Package) {
            self.getTransferPackageNameTokens().add(0, ((Package) container).getName());
            container = container.eContainer();
        }
    }

    /**
     * Get the behaviour action group (first action button group).
     *
     * @param self the page container
     * @return the first button group or null
     */
    public static ButtonGroup getBehaviourActionGroup(PageContainer self) {
        if (self.getActionButtonGroups().isEmpty()) {
            return null;
        }
        return self.getActionButtonGroups().get(0);
    }
}
