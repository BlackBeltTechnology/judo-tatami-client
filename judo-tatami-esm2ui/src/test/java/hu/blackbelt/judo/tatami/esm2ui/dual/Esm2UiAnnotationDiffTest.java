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
 * DUAL tests for annotation diffs (CAT-1 through CAT-6).
 *
 * <p>Each test builds a minimal ESM model targeting a specific annotation
 * difference category, runs both ETL and Zeta, and asserts the outputs
 * are identical. Tests are {@code @Disabled} until the fix is applied.
 */
@Tag("annotation-diff")
@Tag("dual")
class Esm2UiAnnotationDiffTest extends AbstractDualTest {

    // ---- CAT-1: Extra @Greedy causes different element counts ----

    @Test
    @Disabled("Known difference: CAT-1 — extra @Greedy causes different element counts")
    @DisplayName("CAT-1: Extra @Greedy annotation effects")
    void testCat01_extraGreedy(TestInfo testInfo) throws Exception {
        // Uses data type attribute model with varied types that trigger @Greedy rules
        Model model = TestModelBuilders.buildDataTypeAttributeModel();
        DualResult result = runDual(model, testInfo);
        assertDualEquivalent(result);
    }

    // ---- CAT-2: Missing @Extends causes missing parent properties ----

    @Test
    @Disabled("Known difference: CAT-2 — missing @Extends causes missing parent properties")
    @DisplayName("CAT-2: Missing @Extends annotation effects")
    void testCat02_missingExtends(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildFormWithPropertiesModel();
        DualResult result = runDual(model, testInfo);
        assertDualEquivalent(result);
    }

    // ---- CAT-3: .class vs rule-name discriminated calls ----

    @Test
    @Disabled("Known difference: CAT-3 — .class vs rule-name in equivalentDiscriminated calls")
    @DisplayName("CAT-3: equivalentDiscriminated with .class vs rule name")
    void testCat03_discriminatedCalls(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildMultiOperationModel();
        DualResult result = runDual(model, testInfo);
        assertDualEquivalent(result);
    }

    // ---- CAT-4: Missing @Detached causes orphan elements ----

    @Test
    @Disabled("Known difference: CAT-4 — missing @Detached causes orphan elements at root")
    @DisplayName("CAT-4: Missing @Detached on lazy rules")
    void testCat04_missingDetached(TestInfo testInfo) throws Exception {
        // Same model as DIFF-002 — orphan elements at resource root
        Model model = TestModelBuilders.buildOperationFormTableModel();
        DualResult result = runDual(model, testInfo);
        assertDualEquivalent(result);
    }

    // ---- CAT-5: Missing ETL rules cause absent elements ----

    @Test
    @Disabled("Known difference: CAT-5 — absent elements from missing rules")
    @DisplayName("CAT-5: Missing rules cause absent elements")
    void testCat05_missingRules(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildActorTypeNavigationModel();
        DualResult result = runDual(model, testInfo);
        assertDualEquivalent(result);
    }

    // ---- CAT-6: Annotation mismatch effects ----

    @Test
    @Disabled("Known difference: CAT-6 — annotation mismatch effects on transformation")
    @DisplayName("CAT-6: Annotation mismatch effects")
    void testCat06_annotationMismatch(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildDataTypeAttributeModel();
        DualResult result = runDual(model, testInfo);
        assertDualEquivalent(result);
    }
}
