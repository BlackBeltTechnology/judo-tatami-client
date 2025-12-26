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

import hu.blackbelt.judo.meta.ui.FilterOperationType;

/**
 * Extension methods for ESM FilterOperationType enum conversion.
 * Equivalent to operations/esm/ui/filterOperationType.eol
 * 
 * Note: This class does not use @ExtensionMethod annotation because FilterOperationType
 * is an enum, not an EObject subtype. Methods are called statically.
 */
public class EsmFilterOperationTypeExtensions {

    public EsmFilterOperationTypeExtensions() {
        // Required by Zeta framework
    }

    /**
     * Convert ESM FilterOperationType to UI FilterOperationType.
     *
     * @param esmFilterType the ESM filter operation type enum value
     * @return the UI filter operation type enum value
     */
    public static FilterOperationType asUiFilterOperationType(
            hu.blackbelt.judo.meta.esm.ui.FilterOperationType esmFilterType) {
        
        if (esmFilterType == null) {
            return FilterOperationType.EQUAL;
        }
        
        switch (esmFilterType) {
            case EQUAL:
                return FilterOperationType.EQUAL;
            case NOT_EQUAL:
                return FilterOperationType.NOT_EQUAL;
            case IS_EMPTY:
                return FilterOperationType.IS_EMPTY;
            case IS_NOT_EMPTY:
                return FilterOperationType.IS_NOT_EMPTY;
            case LESS:
                return FilterOperationType.LESS;
            case LESS_OR_EQUAL:
                return FilterOperationType.LESS_OR_EQUAL;
            case GREATER:
                return FilterOperationType.GREATER;
            case GREATER_OR_EQUAL:
                return FilterOperationType.GREATER_OR_EQUAL;
            case LIKE:
                return FilterOperationType.LIKE;
            default:
                return FilterOperationType.EQUAL;
        }
    }
}
