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

import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.zeta.annotation.Cached;
import hu.blackbelt.judo.zeta.annotation.ExtensionMethod;

/**
 * Extension methods for ESM OperationForm elements.
 * Equivalent to operations/esm/ui/operationForm.eol
 */
@ExtensionMethod(OperationForm.class)
public class EsmOperationFormExtensions {

    public EsmOperationFormExtensions() {
        // Required by Zeta framework
    }

    /**
     * Check if operation form is a query component.
     *
     * @param self the operation form
     * @return true if the operation has query parameters
     */
    @Cached
    public static boolean isQueryComponent(OperationForm self) {
        Operation op = getOperationMember(self);
        return op != null && EsmOperationExtensions.hasQueryParameters(op);
    }

    /**
     * Check if operation form has valid parameter pages.
     *
     * @param self the operation form
     * @return true if has valid parameter pages
     */
    @Cached
    public static boolean hasValidParameterPages(OperationForm self) {
        Operation op = getOperationMember(self);
        if (op == null) {
            return false;
        }

        // Check input parameter validity
        boolean inputValid = !hasInputParameter(self)
                || (hasFormInput(self) && op.getInput() != null
                    && op.getInput().getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType
                    && EsmClassExtensions.isFormDefined((hu.blackbelt.judo.meta.esm.structure.TransferObjectType) op.getInput().getTarget()))
                || (hasSelectorInput(self) && op.getInput() != null
                    && op.getInput().getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType
                    && EsmClassExtensions.isTableDefined((hu.blackbelt.judo.meta.esm.structure.TransferObjectType) op.getInput().getTarget()));

        // Check output parameter validity
        boolean outputValid = !hasOutputParameter(self)
                || (op.getOutput() != null
                    && op.getOutput().getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType
                    && EsmClassExtensions.isViewDefined((hu.blackbelt.judo.meta.esm.structure.TransferObjectType) op.getOutput().getTarget()));

        return inputValid && outputValid;
    }

    /**
     * Check if operation form has form input (unmapped).
     *
     * @param self the operation form
     * @return true if has unmapped form input
     */
    @Cached
    public static boolean hasFormInput(OperationForm self) {
        Operation op = getOperationMember(self);
        return hasInputParameter(self)
                && op != null
                && op.getInput() != null
                && op.getInput().getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType
                && !((hu.blackbelt.judo.meta.esm.structure.TransferObjectType) op.getInput().getTarget()).isMapped();
    }

    /**
     * Check if operation form has selector input (mapped).
     *
     * @param self the operation form
     * @return true if has mapped selector input
     */
    @Cached
    public static boolean hasSelectorInput(OperationForm self) {
        Operation op = getOperationMember(self);
        return hasInputParameter(self)
                && op != null
                && op.getInput() != null
                && op.getInput().getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType
                && ((hu.blackbelt.judo.meta.esm.structure.TransferObjectType) op.getInput().getTarget()).isMapped();
    }

    /**
     * Check if operation form has input parameter.
     *
     * @param self the operation form
     * @return true if has input parameter
     */
    public static boolean hasInputParameter(OperationForm self) {
        Operation op = getOperationMember(self);
        return op != null && op.getInput() != null;
    }

    /**
     * Check if operation form has output parameter.
     *
     * @param self the operation form
     * @return true if has output parameter
     */
    public static boolean hasOutputParameter(OperationForm self) {
        Operation op = getOperationMember(self);
        return op != null && op.getOutput() != null;
    }

    /**
     * Check if input and output transfer objects are generated.
     *
     * @param self the operation form
     * @param actorType the actor type for checking generation
     * @return true if all required transfer objects are generated
     */
    @Cached
    public static boolean hasInputAndOutputTransferObjectGenerated(
            OperationForm self,
            hu.blackbelt.judo.meta.esm.accesspoint.ActorType actorType) {

        Operation op = getOperationMember(self);
        if (op == null) {
            return false;
        }

        // Check input
        boolean inputGenerated = !hasInputParameter(self)
                || (!hasFormInput(self) && !hasSelectorInput(self))
                || (op.getInput().getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType
                    && EsmClassExtensions.isGenerated((hu.blackbelt.judo.meta.esm.structure.TransferObjectType) op.getInput().getTarget(), actorType));

        // Check output
        boolean outputGenerated = !hasOutputParameter(self)
                || (op.getOutput().getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType
                    && EsmClassExtensions.isGenerated((hu.blackbelt.judo.meta.esm.structure.TransferObjectType) op.getOutput().getTarget(), actorType));

        return inputGenerated && outputGenerated;
    }

    /**
     * Get the operation member from operation reference.
     *
     * @param self the operation form
     * @return the operation or null
     */
    private static Operation getOperationMember(OperationForm self) {
        if (self.getOperationReference() != null) {
            return self.getOperationReference().getMember();
        }
        return null;
    }
}
