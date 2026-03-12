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
 * DUAL tests for body logic diffs (BODY-1 through BODY-11).
 *
 * <p>Each test builds a minimal ESM model targeting a specific body logic
 * difference category, runs both ETL and Zeta, and asserts the outputs
 * are identical.
 */
@Tag("body-logic")
@Tag("dual")
class Esm2UiBodyLogicDiffTest extends AbstractDualTest {

    // ---- BODY-1: Inline fallback createTarget duplicates ----

    @Test
    @DisplayName("BODY-1: Inline fallback createTarget in ActorType navigation")
    void testBody01_inlineFallback(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildActorTypeNavigationModel();
        DualResult result = runDual(model, testInfo);
        assertDualEquivalent(result);
    }

    // ---- BODY-2: Missing properties (titleFrom, annotations, actionButtonGroup) ----

    @Test
    @DisplayName("BODY-2: Missing property assignments in form")
    void testBody02_missingProperties(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildFormWithPropertiesModel();
        DualResult result = runDual(model, testInfo);
        assertDualEquivalent(result);
    }

    // ---- BODY-3: Hardcoded justify/align values ----

    @Test
    @DisplayName("BODY-3: Hardcoded justify/align in nested groups")
    void testBody03_hardcodedValues(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildNestedGroupModel();
        DualResult result = runDual(model, testInfo);
        assertDualEquivalent(result);
    }

    // ---- BODY-4: Guard/conditional differences ----

    @Test
    @DisplayName("BODY-4: Guard differences in form model")
    void testBody04_guardDifferences(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildFormWithPropertiesModel();
        DualResult result = runDual(model, testInfo);
        assertDualEquivalent(result);
    }

    // ---- BODY-5: Wrong equivalent() targets ----

    @Test
    @DisplayName("BODY-5: Wrong equivalent targets in data type attributes")
    void testBody05_wrongEquivalentTargets(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildDataTypeAttributeModel();
        DualResult result = runDual(model, testInfo);
        assertDualEquivalent(result);
    }

    // ---- BODY-6: Missing bulk/non-bulk actionDefinition ----

    @Test
    @DisplayName("BODY-6: Missing bulk/non-bulk operation table actions")
    void testBody06_missingBulkOps(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildOperationFormTableModel();
        DualResult result = runDual(model, testInfo);
        assertDualEquivalent(result);
    }

    // ---- BODY-7: Extra Zeta properties ----

    @Test
    @DisplayName("BODY-7: Extra properties in tabular reference field")
    void testBody07_extraZetaProperties(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildTabularReferenceFieldLinkModel();
        DualResult result = runDual(model, testInfo);
        assertDualEquivalent(result);
    }

    // ---- BODY-8: MAPPED RelationFeature semantic differences ----

    @Test
    @DisplayName("BODY-8: MAPPED RelationFeature memberType semantics")
    void testBody08_mappedMemberType(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildDataTypeAttributeModel();
        DualResult result = runDual(model, testInfo);
        assertDualEquivalent(result);
    }

    // ---- BODY-9: Missing __pos tracking ----

    @Test
    @DisplayName("BODY-9: Missing position tracking on visual elements")
    void testBody09_missingPosTracking(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildNestedGroupModel();
        DualResult result = runDual(model, testInfo);
        assertDualEquivalent(result);
    }

    // ---- BODY-10: Wrong operation selected by name-based search ----

    @Test
    @DisplayName("BODY-10: Inherited operation name clash")
    void testBody10_inheritedOperationNameClash(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildMultiOperationModel();
        DualResult result = runDual(model, testInfo);
        assertDualEquivalent(result);
    }

    // ---- BODY-11: isCreateSupported/isDeleteSupported guard differences ----

    @Test
    @DisplayName("BODY-11: Create/delete guard evaluation differences")
    void testBody11_createDeleteGuards(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildTabularReferenceFieldLinkModel();
        DualResult result = runDual(model, testInfo);
        assertDualEquivalent(result);
    }
}
