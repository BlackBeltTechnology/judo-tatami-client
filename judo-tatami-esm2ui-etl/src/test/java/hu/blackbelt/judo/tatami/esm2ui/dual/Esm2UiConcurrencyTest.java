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

import hu.blackbelt.epsilon.runtime.execution.impl.BufferedSlf4jLogger;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import hu.blackbelt.judo.tatami.core.TransformationMode;
import hu.blackbelt.judo.tatami.esm2ui.etl.Esm2Ui;
import hu.blackbelt.judo.tatami.test.util.ModelComparator;
import hu.blackbelt.judo.tatami.test.util.ModelComparator.ComparisonMode;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.URI;
import org.junit.jupiter.api.*;

import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.calculateEsmValidationScriptURI;
import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.validateEsm;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.buildEsmModel;
import static hu.blackbelt.judo.meta.ui.runtime.UiModel.buildUiModel;
import static hu.blackbelt.judo.tatami.esm2ui.etl.Esm2Ui.executeEsm2UiTransformation;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Determinism test: runs Zeta twice sequentially on the same model
 * and verifies identical output.
 *
 * <p>Note: Parallel execution is NOT supported with RULE_BY_RULE +
 * CLONE_CURRENT_STATE execution strategy (throws IllegalStateException).
 * This test documents that constraint and verifies sequential determinism.
 */
@Tag("concurrency")
@Tag("dual")
@Slf4j
class Esm2UiConcurrencyTest {

    @Test
    @DisplayName("Zeta determinism: two sequential runs produce identical output (minimal model)")
    void testDeterminism_minimalModel(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildTabularReferenceFieldLinkModel();
        assertDeterministicRuns(model, testInfo);
    }

    @Test
    @DisplayName("Zeta determinism: two sequential runs produce identical output (operation model)")
    void testDeterminism_operationModel(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildOperationFormTableModel();
        assertDeterministicRuns(model, testInfo);
    }

    @Test
    @DisplayName("Zeta determinism: two sequential runs produce identical output (multi-operation model)")
    void testDeterminism_multiOperationModel(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildMultiOperationModel();
        assertDeterministicRuns(model, testInfo);
    }

    @Test
    @DisplayName("Parallel flag is silently ignored — CLONE_CURRENT_STATE forces sequential execution")
    void testParallelSilentlyIgnored(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildTabularReferenceFieldLinkModel();
        String testName = testInfo.getTestMethod().map(java.lang.reflect.Method::getName).orElse("test");

        EsmModel esmModel = buildEsmModel()
                .uri(URI.createURI("urn:" + testName + "-esm"))
                .build();
        esmModel.addContent(model);

        try (BufferedSlf4jLogger bufferedLog = new BufferedSlf4jLogger(log)) {
            validateEsm(bufferedLog, esmModel, calculateEsmValidationScriptURI());
        }

        UiModel uiModel = buildUiModel()
                .uri(URI.createURI("urn:" + testName + "-ui"))
                .name("ConcurrencyTest")
                .build();

        // parallel(true) is silently overridden to false inside Esm2UiZetaTransformation
        // because CLONE_CURRENT_STATE + RULE_BY_RULE requires deterministic sequential execution
        assertDoesNotThrow(() ->
                executeEsm2UiTransformation(Esm2Ui.Esm2UiParameter.esm2UiParameter()
                        .esmModel(esmModel)
                        .uiModel(uiModel)
                        .transformationMode(TransformationMode.ZETA)
                        .parallel(true)
                        .build()),
                "parallel(true) should be silently overridden to false"
        );
    }

    private void assertDeterministicRuns(Model model, TestInfo testInfo) throws Exception {
        String testName = testInfo.getTestMethod().map(java.lang.reflect.Method::getName).orElse("test");

        // Build ESM model
        EsmModel esmModel = buildEsmModel()
                .uri(URI.createURI("urn:" + testName + "-esm"))
                .build();
        esmModel.addContent(model);

        try (BufferedSlf4jLogger bufferedLog = new BufferedSlf4jLogger(log)) {
            validateEsm(bufferedLog, esmModel, calculateEsmValidationScriptURI());
        }
        assertTrue(esmModel.isValid(),
                "ESM model validation failed:\n" + esmModel.getDiagnosticsAsString());

        // First sequential Zeta run
        UiModel run1Model = buildUiModel()
                .uri(URI.createURI("urn:" + testName + "-run1-ui"))
                .name("ConcurrencyTest")
                .build();

        log.info("Running Zeta (run 1) for {}...", testName);
        executeEsm2UiTransformation(Esm2Ui.Esm2UiParameter.esm2UiParameter()
                .esmModel(esmModel)
                .uiModel(run1Model)
                .transformationMode(TransformationMode.ZETA)
                .parallel(false)
                .build());

        // Second sequential Zeta run
        UiModel run2Model = buildUiModel()
                .uri(URI.createURI("urn:" + testName + "-run2-ui"))
                .name("ConcurrencyTest")
                .build();

        log.info("Running Zeta (run 2) for {}...", testName);
        executeEsm2UiTransformation(Esm2Ui.Esm2UiParameter.esm2UiParameter()
                .esmModel(esmModel)
                .uiModel(run2Model)
                .transformationMode(TransformationMode.ZETA)
                .parallel(false)
                .build());

        // Compare
        Application run1App = getApplicationRoot(run1Model);
        Application run2App = getApplicationRoot(run2Model);

        assertNotNull(run1App, "Zeta run 1 produced no Application root element");
        assertNotNull(run2App, "Zeta run 2 produced no Application root element");

        ModelComparator.ComparisonResult result = ModelComparator.compare(
                run1App, run2App, ComparisonMode.STRICT);

        if (!result.isEquivalent()) {
            StringBuilder sb = new StringBuilder();
            sb.append("Two sequential Zeta runs produced different output (")
                    .append(result.getDifferenceList().size()).append(" differences):\n");
            result.getDifferenceList().forEach(d -> sb.append("  ").append(d.describe()).append("\n"));
            fail(sb.toString());
        }

        log.info("{}: Two sequential Zeta runs produced IDENTICAL output", testName);
    }

    private Application getApplicationRoot(UiModel uiModel) {
        for (var resource : uiModel.getResourceSet().getResources()) {
            for (var content : resource.getContents()) {
                if (content instanceof Application) {
                    return (Application) content;
                }
            }
        }
        return null;
    }
}
