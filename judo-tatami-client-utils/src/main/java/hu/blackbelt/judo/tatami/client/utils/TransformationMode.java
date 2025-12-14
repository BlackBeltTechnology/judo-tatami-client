package hu.blackbelt.judo.tatami.client.utils;

/*-
 * #%L
 * Judo :: Tatami :: Client :: Utils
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
 * Defines the transformation mode for ESM to UI transformations.
 * <p>
 * This enum allows selecting between different transformation engines:
 * <ul>
 *   <li>{@link #ZETA} - Use Zeta Java transformation (default, recommended)</li>
 *   <li>{@link #ETL} - Use Epsilon ETL transformation (legacy)</li>
 *   <li>{@link #BOTH} - Run both and compare results (for testing/validation)</li>
 * </ul>
 */
public enum TransformationMode {

    /**
     * Use Zeta Java transformation.
     * This is the default and recommended mode for production use.
     * Provides better performance and type safety.
     */
    ZETA,

    /**
     * Use Epsilon ETL transformation.
     * This is the legacy transformation mode, kept for backward compatibility.
     */
    ETL,

    /**
     * Run both ETL and Zeta transformations and compare results.
     * Useful for testing and validation during migration.
     * The Zeta result is used as the primary output.
     */
    BOTH
}
