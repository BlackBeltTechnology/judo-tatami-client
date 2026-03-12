package hu.blackbelt.judo.tatami.esm2ui.dual;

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
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import hu.blackbelt.judo.meta.esm.namespace.Model;
import org.junit.jupiter.api.*;

/**
 * Regression tests for the 4 ETL/Zeta parity failures found in the rackinspect
 * external model STRICT comparison.
 *
 * <p>Each test uses a minimal isolated ESM model that reproduces one failure
 * category. Tests are {@code @Disabled} (RED state) until the corresponding
 * Zeta rule is fixed; remove {@code @Disabled} after the fix is applied and
 * the test passes.
 *
 * <ul>
 *   <li>PROB-1: Missing Create::Open action on AddSelectorPage when target has a form</li>
 *   <li>PROB-3: VIRTUAL ActionButton missing actionDefinition and buttonStyle</li>
 *   <li>PROB-4: Non-bulk static TableOperation Button.icon — Zeta incorrectly produces OperationFormTableNonBulkCallOperationButtonIcon; ETL produces null</li>
 * </ul>
 */
@Tag("external-diff")
@Tag("dual")
class Esm2UiExternalDiffTest extends AbstractDualTest {

    // ---- PROB-1: Missing Create::Open action on AddSelectorPage ----

    @Test
    @DisplayName("PROB-1: Create::Open action present on AddSelectorPage when target has form (correctness test)")
    void testProb01_createOpenActionMissing(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildRelationWithCreateSupportedModel();
        DualResult result = runDual(model, testInfo);
        assertDualEquivalent(result);
    }

    // ---- PROB-3: VIRTUAL ActionButton missing actionDefinition and buttonStyle ----

    @Test
    @DisplayName("PROB-3: VIRTUAL ActionButton produces CustomActionDefinition and buttonStyle=contained")
    void testProb03_virtualActionButton(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildVirtualActionButtonModel();
        DualResult result = runDual(model, testInfo);
        assertDualEquivalent(result);
    }

    // ---- PROB-4: Non-bulk TableOperation button icon mismatch ----

    @Test
    @DisplayName("PROB-4: Non-bulk static TableOperation Button.icon is null (ETL/Zeta parity)")
    void testProb04_orphanNonBulkCallActionDefinition(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildNonBulkTableOperationModel();
        DualResult result = runDual(model, testInfo);
        assertDualEquivalent(result);
    }
}
