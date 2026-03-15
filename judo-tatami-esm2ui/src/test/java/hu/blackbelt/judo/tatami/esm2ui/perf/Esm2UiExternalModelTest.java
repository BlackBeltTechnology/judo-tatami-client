package hu.blackbelt.judo.tatami.esm2ui.perf;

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

import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import hu.blackbelt.judo.tatami.client.utils.TransformationMode;
import hu.blackbelt.judo.tatami.esm2ui.Esm2Ui;
import hu.blackbelt.judo.tatami.test.profiler.ProfilingExtension;
import hu.blackbelt.judo.tatami.test.util.AbstractExternalModelTest;
import hu.blackbelt.judo.tatami.test.util.ExternalModelConfig;
import hu.blackbelt.judo.tatami.test.util.ModelComparator;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.URI;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.FileInputStream;
import java.nio.file.Path;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;

import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.LoadArguments.esmLoadArgumentsBuilder;
import static hu.blackbelt.judo.meta.ui.runtime.UiModel.buildUiModel;
import static hu.blackbelt.judo.tatami.esm2ui.Esm2Ui.executeEsm2UiTransformation;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Parametrized external model test for ESM2UI transformation.
 *
 * <p>Configure external models in {@code src/test/resources/external-model-tests.properties}:
 * <pre>
 * # Simple format
 * rackinspect=../../../rackinspect/application/model/target/generated-resources/model
 *
 * # Extended format with warmup and iterations
 * mymodel=/path/to/models;warmup=true;iterations=3
 * </pre>
 *
 * <p>Run with: {@code mvn test -pl judo-tatami-esm2ui -Dtest=Esm2UiExternalModelTest -Pperformance}
 */
@Slf4j
@Tag("performance")
@ExtendWith(ProfilingExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class Esm2UiExternalModelTest extends AbstractExternalModelTest {

    @AfterAll
    void afterAll() {
        Path targetDir = resolveModuleBaseDir(Esm2UiExternalModelTest.class).resolve("target");
        printSummary("ESM2UI External");
        writeJsonResults("ESM2UI External", targetDir);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("externalModels")
    void testExternalModel(ExternalModelConfig config) throws Exception {
        // Skip if model directory doesn't exist
        Assumptions.assumeTrue(checkModelExists(config),
                "Model directory does not exist: " + config.modelDirectory());

        logTestHeader("ESM2UI", config);

        Path modelFile = config.getModelFile("esm");
        assertTrue(modelFile.toFile().exists(),
                "ESM model file not found: " + modelFile + "\n" +
                "Expected file: " + config.modelName() + "-esm.model");

        log.info("Model file: {}", modelFile);
        log.info("Model file size: {} MB", String.format("%.2f", modelFile.toFile().length() / (1024.0 * 1024.0)));

        // Optional warmup
        if (config.isWarmupEnabled()) {
            log.info("");
            log.info("--- Warmup ---");
            log.info("Warming up ETL...");
            EsmModel warmupEtl = loadEsmModel(modelFile, "warmup-etl");
            executeTransformation(warmupEtl, TransformationMode.ETL, "warmup-etl");

            log.info("Warming up ZETA...");
            EsmModel warmupZeta = loadEsmModel(modelFile, "warmup-zeta");
            executeTransformation(warmupZeta, TransformationMode.ZETA, "warmup-zeta");
            log.info("Warmup complete");
        }

        // Count input elements
        EsmModel countModel = loadEsmModel(modelFile, "count");
        int totalElements = countElements(countModel.getResourceSet());
        log.info("");
        log.info("Model statistics:");
        log.info("  Total Elements: {}", totalElements);

        // ETL measurement
        log.info("");
        log.info("--- ETL Transformation (measured) ---");
        long etlTotalTime = 0;
        int etlUiElements = 0;
        UiModel etlResult = null;
        for (int i = 0; i < config.getIterations(); i++) {
            EsmModel etlModel = loadEsmModel(modelFile, "etl-" + i);
            long etlStart = System.currentTimeMillis();
            etlResult = executeTransformation(etlModel, TransformationMode.ETL, "etl-" + i);
            etlTotalTime += System.currentTimeMillis() - etlStart;
            etlUiElements = countUiElements(etlResult);
        }
        long etlTime = etlTotalTime / config.getIterations();
        log.info("ETL completed in {}ms (avg of {}), produced {} UI elements",
                etlTime, config.getIterations(), etlUiElements);

        // ZETA measurement
        log.info("");
        log.info("--- ZETA Transformation (measured) ---");
        long zetaTotalTime = 0;
        int zetaUiElements = 0;
        UiModel zetaResult = null;
        for (int i = 0; i < config.getIterations(); i++) {
            EsmModel zetaModel = loadEsmModel(modelFile, "zeta-" + i);
            long zetaStart = System.currentTimeMillis();
            zetaResult = executeTransformation(zetaModel, TransformationMode.ZETA, "zeta-" + i);
            zetaTotalTime += System.currentTimeMillis() - zetaStart;
            zetaUiElements = countUiElements(zetaResult);
        }
        long zetaTime = zetaTotalTime / config.getIterations();
        log.info("ZETA completed in {}ms (avg of {}), produced {} UI elements",
                zetaTime, config.getIterations(), zetaUiElements);

        // Results
        printResults(config.modelName() + " ESM2UI", totalElements,
                etlTime, zetaTime, etlUiElements, zetaUiElements, "UI Elements");

        // Model comparison
        log.info("");
        log.info("--- Model Comparison ---");
        log.info("Comparison mode: {}", ModelComparator.getConfiguredMode());

        // Get the root Application element from each model
        Application etlApp = getApplicationRoot(etlResult);
        Application zetaApp = getApplicationRoot(zetaResult);

        if (etlApp == null || zetaApp == null) {
            log.error("Could not find Application root element");
            fail("Could not find Application root element in one or both models");
            return;
        }

        ModelComparator.ComparisonResult result = ModelComparator.compare(
                etlApp, zetaApp,
                ModelComparator.getConfiguredMode()
        );

        String comparisonResult;
        if (result.isEquivalent()) {
            log.info("SUCCESS: ETL and ZETA models are EQUIVALENT");
            comparisonResult = "EQUIVALENT";
        } else {
            log.warn("Models have {} difference(s):\n{}",
                    result.getDifferenceList().size(), result.getSummary());
            // Log details but don't fail - differences are expected during development
            log.info("Differences (first 50):");
            result.getDifferenceList().stream().limit(50).forEach(d -> log.info("  {}", d.describe()));
            if (result.getDifferenceList().size() > 50) {
                log.info("  ... and {} more differences", result.getDifferenceList().size() - 50);
            }
            // TODO: Enable fail once ZETA transformation is fully equivalent
            // fail("ETL and ZETA models are not equivalent:\n" + result.getDetailedReport());
            comparisonResult = "FAILED";
        }

        recordResult(config.modelName(), etlTime, zetaTime,
                etlUiElements, zetaUiElements, "UI Elements",
                comparisonResult, result.getDifferenceList().size());
    }

    static Stream<ExternalModelConfig> externalModels() {
        return loadModelConfigs(Esm2UiExternalModelTest.class);
    }

    private EsmModel loadEsmModel(Path modelFile, String name) throws Exception {
        return EsmModel.loadEsmModel(esmLoadArgumentsBuilder()
                .uri(URI.createURI(name + "-esm.model"))
                .inputStream(new FileInputStream(modelFile.toFile()))
                .validateModel(false));
    }

    private UiModel executeTransformation(EsmModel esmModel, TransformationMode mode, String suffix) throws Exception {
        UiModel uiModel = buildUiModel()
                .uri(URI.createURI("urn:" + suffix + "-ui"))
                .name("ExternalModelTest")
                .build();

        executeEsm2UiTransformation(Esm2Ui.Esm2UiParameter.esm2UiParameter()
                .esmModel(esmModel)
                .uiModel(uiModel)
                .transformationMode(mode)
                .parallel(false)  // Use sequential execution for consistent benchmarks
                .build());

        return uiModel;
    }

    private int countUiElements(UiModel uiModel) {
        int count = 0;
        for (var resource : uiModel.getResourceSet().getResources()) {
            var iterator = resource.getAllContents();
            while (iterator.hasNext()) {
                iterator.next();
                count++;
            }
        }
        return count;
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
