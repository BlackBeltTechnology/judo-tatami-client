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
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.zeta.annotation.Cached;
import hu.blackbelt.judo.zeta.annotation.ExtensionMethod;

/**
 * Extension methods for ESM Operation elements.
 * Equivalent to operations/esm/operation/operation.eol
 */
@ExtensionMethod(Operation.class)
public class EsmOperationExtensions {

    public EsmOperationExtensions() {
        // Required by Zeta framework
    }

    /**
     * Get the fully qualified name of an operation.
     *
     * @param self the operation
     * @return the fully qualified name
     */
    @Cached
    public static String fqName(Operation self) {
        return EsmNamespaceExtensions.namespaceElementFqName(
                (NamespaceElement) self.eContainer()) + "::" + self.getName();
    }

    /**
     * Check if operation has query parameters.
     *
     * @param self the operation
     * @return true if input or output is a query
     */
    @Cached
    public static boolean hasQueryParameters(Operation self) {
        return (self.getInput() != null && self.getInput().isIsQuery())
                || (self.getOutput() != null && self.getOutput().isIsQuery());
    }

    /**
     * Stateful flag of the operation the backend executes. A MAPPED operation runs the bound operation of the mapped
     * entity type, so its own flag is not used. An operation without implementation (abstract or unresolved) is
     * stateful, as in the JAX-RS generator.
     *
     * @param self the operation
     * @return true if the executed operation is stateful
     */
    public static boolean isExecutedStateful(Operation self) {
        Operation executed = self.getOperationType() == OperationType.MAPPED
                ? EsmUtils.resolveBindingOfOperation((TransferObjectType) self.eContainer(), self).orElse(null)
                : self;
        return executed == null || executed.getOperationType() == OperationType.ABSTRACT || executed.isStateful();
    }
}
