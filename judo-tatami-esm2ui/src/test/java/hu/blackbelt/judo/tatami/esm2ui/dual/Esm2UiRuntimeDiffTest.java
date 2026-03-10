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
 * DUAL tests for runtime diffs (DIFF-001, DIFF-002).
 *
 * <p>Each test builds a minimal ESM model, runs both ETL and Zeta,
 * and asserts the outputs are identical. Tests are {@code @Disabled}
 * until the corresponding fix is applied (TDD RED phase).
 */
@Tag("runtime-diff")
@Tag("dual")
class Esm2UiRuntimeDiffTest extends AbstractDualTest {

    // ---- DIFF-001: targetPageDefinition null on TabularReferenceFieldLinkViewAction ----

    @Test
    @Disabled("Known difference: DIFF-001 — targetPageDefinition null in Zeta")
    @DisplayName("DIFF-001: TabularReferenceFieldLinkViewAction.targetPageDefinition")
    void testDiff001_targetPageDefinitionNull(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildTabularReferenceFieldLinkModel();
        DualResult result = runDual(model, testInfo);
        assertDualEquivalent(result);
    }

    // ---- DIFF-002: Orphan ParameterlessCallOperationActionDefinition at resource root ----

    @Test
    @Disabled("Known difference: DIFF-002 — orphan ActionDefinitions at Zeta resource root")
    @DisplayName("DIFF-002: Orphan ActionDefinitions at resource root")
    void testDiff002_orphanActionDefinitions(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildOperationFormTableModel();
        DualResult result = runDual(model, testInfo);
        assertDualEquivalent(result);
    }
}
