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
import hu.blackbelt.judo.tatami.client.utils.TransformationMode;
import hu.blackbelt.judo.tatami.esm2ui.Esm2Ui;
import hu.blackbelt.judo.tatami.test.util.ModelComparator;
import hu.blackbelt.judo.tatami.test.util.ModelComparator.ComparisonMode;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.resource.Resource;
import org.junit.jupiter.api.TestInfo;

import java.util.List;
import java.util.stream.Collectors;

import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.calculateEsmValidationScriptURI;
import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.validateEsm;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.buildEsmModel;
import static hu.blackbelt.judo.meta.ui.runtime.UiModel.buildUiModel;
import static hu.blackbelt.judo.tatami.esm2ui.Esm2Ui.executeEsm2UiTransformation;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Base class for DUAL tests that run both ETL and Zeta transformations
 * on the same ESM model and compare outputs.
 *
 * <p>Provides {@link #runDual(Model, TestInfo)} which:
 * <ol>
 *   <li>Builds an ESM model from the provided Model element</li>
 *   <li>Runs ETL transformation → captures UI output</li>
 *   <li>Runs Zeta transformation → captures UI output</li>
 *   <li>Returns a {@link DualResult} with both outputs for assertion</li>
 * </ol>
 *
 * <p>Uses {@code ComparisonMode.STRICT} by default — all non-derived,
 * non-transient attributes and all references must match.
 */
@Slf4j
public abstract class AbstractDualTest {

    /**
     * Result of running both ETL and Zeta on the same model.
     */
    public record DualResult(
            UiModel etlUiModel,
            UiModel zetaUiModel,
            ModelComparator.ComparisonResult comparison,
            List<ModelComparator.Difference> xmiIdDifferences
    ) {
        public boolean isEquivalent() {
            return comparison.isEquivalent() && xmiIdDifferences.isEmpty();
        }

        public String getSummary() {
            StringBuilder sb = new StringBuilder();
            if (!comparison.isEquivalent()) {
                sb.append("Structural differences (").append(comparison.getDifferenceList().size()).append("):\n");
                comparison.getDifferenceList().forEach(d -> sb.append("  ").append(d.describe()).append("\n"));
            }
            if (!xmiIdDifferences.isEmpty()) {
                sb.append("XMI ID differences (").append(xmiIdDifferences.size()).append("):\n");
                xmiIdDifferences.forEach(d -> sb.append("  ").append(d.describe()).append("\n"));
            }
            if (isEquivalent()) {
                sb.append("ETL and Zeta outputs are equivalent.");
            }
            return sb.toString();
        }
    }

    /**
     * Runs both ETL and Zeta transformations on the given model
     * and returns comparison results.
     *
     * @param model the ESM model to transform
     * @param testInfo JUnit test info for naming
     * @return DualResult with both outputs and comparison
     */
    protected DualResult runDual(Model model, TestInfo testInfo) throws Exception {
        String testName = testInfo.getTestClass().map(Class::getSimpleName).orElse("DualTest")
                + "." + testInfo.getTestMethod().map(java.lang.reflect.Method::getName).orElse("test");

        // Build ESM model for ETL
        EsmModel etlEsmModel = buildEsmModel()
                .uri(URI.createURI("urn:" + testName + "-etl-esm"))
                .build();
        etlEsmModel.addContent(model);

        // Validate ESM
        try (BufferedSlf4jLogger bufferedLog = new BufferedSlf4jLogger(log)) {
            validateEsm(bufferedLog, etlEsmModel, calculateEsmValidationScriptURI());
        }
        assertTrue(etlEsmModel.isValid(),
                "ESM model validation failed:\n" + etlEsmModel.getDiagnosticsAsString());

        // Build ESM model for Zeta (separate resource to avoid shared state)
        EsmModel zetaEsmModel = buildEsmModel()
                .uri(URI.createURI("urn:" + testName + "-zeta-esm"))
                .build();
        // Re-add same model content - need to reload from ETL's resource
        // Since model elements can only be in one resource, we need to use the same ESM model
        // for both transformations. ETL and Zeta share the read-only source model.
        // Reset: move model back to ETL's resource
        // Actually - both transformations read from the same ESM model (it's read-only source)
        // We just need separate UI models as targets.

        // Create ETL UI model
        UiModel etlUiModel = buildUiModel()
                .uri(URI.createURI("urn:" + testName + "-etl-ui"))
                .name("DualTest")
                .build();

        // Create Zeta UI model
        UiModel zetaUiModel = buildUiModel()
                .uri(URI.createURI("urn:" + testName + "-zeta-ui"))
                .name("DualTest")
                .build();

        // Run ETL
        log.info("Running ETL transformation for {}...", testName);
        executeEsm2UiTransformation(Esm2Ui.Esm2UiParameter.esm2UiParameter()
                .esmModel(etlEsmModel)
                .uiModel(etlUiModel)
                .transformationMode(TransformationMode.ETL)
                .parallel(false)
                .build());

        // Run Zeta
        log.info("Running Zeta transformation for {}...", testName);
        executeEsm2UiTransformation(Esm2Ui.Esm2UiParameter.esm2UiParameter()
                .esmModel(etlEsmModel)  // Same source model (read-only)
                .uiModel(zetaUiModel)
                .transformationMode(TransformationMode.ZETA)
                .parallel(false)
                .build());

        // Compare using STRICT mode
        Application etlApp = getApplicationRoot(etlUiModel);
        Application zetaApp = getApplicationRoot(zetaUiModel);

        assertNotNull(etlApp, "ETL transformation produced no Application root element");
        assertNotNull(zetaApp, "Zeta transformation produced no Application root element");

        ModelComparator.ComparisonResult comparison = ModelComparator.compare(
                etlApp, zetaApp, ComparisonMode.STRICT);

        // Compare XMI IDs
        Resource etlResource = etlUiModel.getResource();
        Resource zetaResource = zetaUiModel.getResource();
        List<ModelComparator.Difference> xmiIdDiffs = ModelComparator.compareXmiIds(etlResource, zetaResource);

        DualResult result = new DualResult(etlUiModel, zetaUiModel, comparison, xmiIdDiffs);

        // Log summary
        if (result.isEquivalent()) {
            log.info("{}: ETL and Zeta outputs are EQUIVALENT", testName);
        } else {
            log.warn("{}: ETL and Zeta outputs DIFFER", testName);
            log.warn(result.getSummary());
        }

        return result;
    }

    /**
     * Assert that ETL and Zeta produced identical output.
     * Use this in tests that expect equivalence (GREEN phase).
     */
    protected void assertDualEquivalent(DualResult result) {
        if (!result.isEquivalent()) {
            fail("ETL and Zeta outputs are not equivalent:\n" + result.getSummary());
        }
    }

    /**
     * Assert that ETL and Zeta produced different output.
     * Use this in tests that document known differences (RED phase).
     */
    protected void assertDualDiffers(DualResult result) {
        assertFalse(result.isEquivalent(),
                "Expected ETL and Zeta to differ, but they are equivalent");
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
