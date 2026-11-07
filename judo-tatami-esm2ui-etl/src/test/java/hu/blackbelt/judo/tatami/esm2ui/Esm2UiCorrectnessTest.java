package hu.blackbelt.judo.tatami.esm2ui;


import hu.blackbelt.judo.tatami.esm2ui.etl.Esm2Ui;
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
import hu.blackbelt.judo.tatami.core.TransformationMode;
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

import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;

import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.LoadArguments.esmLoadArgumentsBuilder;
import static hu.blackbelt.judo.meta.ui.runtime.UiModel.buildUiModel;
import static hu.blackbelt.judo.tatami.esm2ui.etl.Esm2Ui.executeEsm2UiTransformation;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Correctness test for ESM2UI transformation: auto-discovers all ESM models
 * from {@code judo-tatami-tests/models/} and verifies ETL and ZETA produce
 * equivalent UI output.
 *
 * <p>Each model is an independent parameterized test case — one failure
 * does not prevent other models from being tested.
 *
 * <p>Run with: {@code mvn test -pl judo-tatami-esm2ui -Dtest=Esm2UiCorrectnessTest}
 * <p>Exclude with: {@code -DexcludedGroups=external}
 */
@Slf4j
@Tag("external")
@ExtendWith(ProfilingExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class Esm2UiCorrectnessTest extends AbstractExternalModelTest {

    @AfterAll
    void afterAll() {
        Path targetDir = resolveModuleBaseDir(Esm2UiCorrectnessTest.class).resolve("target");
        printSummary("ESM2UI Correctness");
        writeJsonResults("ESM2UI Correctness", targetDir);
    }

    private static final String MODELS_RELATIVE_PATH = "../../judo-tatami-tests/models";
    private static final String CONVENTION_SUB_PATH = "application/model/target/generated-resources/model";
    private static final String TATAMI_TESTS_SUB_PATH = "model";

    /**
     * Maximum known orphan ActionDefinition count per model.
     * These are lazy-created ActionDefinitions that end up at Resource root
     * because no consumer rule places them into a containment hierarchy.
     * Update this value when orphans are fixed (reduce) or new ones appear (investigate first!).
     */
    private static final int MAX_KNOWN_ORPHAN_ACTION_DEFINITIONS = 14;

    @ParameterizedTest(name = "{0}")
    @MethodSource("externalModels")
    void testExternalModel(ExternalModelConfig config) throws Exception {
        Assumptions.assumeTrue(checkModelExists(config),
                "Model directory does not exist: " + config.modelDirectory());

        Path modelFile = config.getModelFile("esm");
        Assumptions.assumeTrue(modelFile.toFile().exists(),
                "ESM model file not found: " + modelFile);

        log.info("Testing model '{}': {}", config.modelName(), modelFile);

        // Run ETL
        EsmModel etlEsm = loadEsmModel(modelFile, config.modelName() + "-etl");
        long etlStart = System.currentTimeMillis();
        UiModel etlResult = executeTransformation(etlEsm, TransformationMode.ETL, config.modelName() + "-etl");
        long etlTime = System.currentTimeMillis() - etlStart;

        // Run ZETA (capture stderr to count orphans)
        EsmModel zetaEsm = loadEsmModel(modelFile, config.modelName() + "-zeta");
        ByteArrayOutputStream stderrCapture = new ByteArrayOutputStream();
        PrintStream originalStderr = System.err;
        PrintStream teeStderr = new PrintStream(stderrCapture) {
            @Override public void println(String x) {
                originalStderr.println(x);
                super.println(x);
            }
        };
        System.setErr(teeStderr);
        UiModel zetaResult;
        long zetaTime;
        try {
            long zetaStart = System.currentTimeMillis();
            zetaResult = executeTransformation(zetaEsm, TransformationMode.ZETA, config.modelName() + "-zeta");
            zetaTime = System.currentTimeMillis() - zetaStart;
        } finally {
            System.setErr(originalStderr);
        }

        // Compare
        Application etlApp = getApplicationRoot(etlResult);
        Application zetaApp = getApplicationRoot(zetaResult);

        if (etlApp == null && zetaApp == null) {
            log.info("Model '{}': No Application root in either ETL or ZETA (model has no actors) — skipping comparison", config.modelName());
            return;
        }
        if (etlApp == null || zetaApp == null) {
            fail("Application root mismatch for '" + config.modelName() + "': ETL=" + (etlApp != null) + ", ZETA=" + (zetaApp != null));
            return;
        }

        ModelComparator.ComparisonResult result = ModelComparator.compare(
                etlApp, zetaApp,
                ModelComparator.getConfiguredMode()
        );

        String comparisonResult;
        if (!result.isEquivalent()) {
            log.warn("Model '{}' has {} difference(s)", config.modelName(), result.getDifferenceList().size());
            result.getDifferenceList().forEach(d -> log.warn("  {}", d.describe()));
            // Also write to file for analysis
            try {
                java.io.File reportDir = new java.io.File("target/diff-reports");
                reportDir.mkdirs();
                java.io.File reportFile = new java.io.File(reportDir, config.modelName() + "-diffs.txt");
                try (java.io.PrintWriter pw = new java.io.PrintWriter(new java.io.FileWriter(reportFile))) {
                    result.getDifferenceList().forEach(d -> pw.println(d.describe()));
                }
            } catch (Exception e) {
                log.warn("Could not write diff report: {}", e.getMessage());
            }
            recordResult(config.modelName(), etlTime, zetaTime, 0, 0, "UI Elements",
                    "FAILED", result.getDifferenceList().size());
            fail("ETL and ZETA models are not equivalent for '" + config.modelName() +
                    "': " + result.getDifferenceList().size() + " difference(s)\n" + result.getSummary());
            return;
        }

        log.info("Model '{}': ETL and ZETA are EQUIVALENT", config.modelName());
        comparisonResult = "EQUIVALENT";

        // Diagnostic: count root-level ParameterlessCallOperationActionDefinition in both ETL and ZETA
        long etlRootActionDefs = countRootActionDefinitions(etlResult);
        long zetaRootActionDefs = countRootActionDefinitions(zetaResult);
        if (etlRootActionDefs > 0 || zetaRootActionDefs > 0) {
            log.info("Model '{}': Root-level ActionDefinitions — ETL={}, ZETA={}",
                    config.modelName(), etlRootActionDefs, zetaRootActionDefs);
        }

        // Orphan detection: count [ORPHAN] lines from ZETA framework stderr
        String capturedStderr = stderrCapture.toString();
        long orphanCount = capturedStderr.lines()
                .filter(line -> line.startsWith("[ORPHAN]"))
                .count();
        if (orphanCount > 0) {
            log.warn("Model '{}': ZETA produced {} orphan element(s)", config.modelName(), orphanCount);
            capturedStderr.lines()
                    .filter(line -> line.startsWith("[ORPHAN]"))
                    .forEach(line -> log.info("  {}", line));
        }
        if (orphanCount > MAX_KNOWN_ORPHAN_ACTION_DEFINITIONS) {
            fail("Model '" + config.modelName() + "' has " + orphanCount +
                    " orphan element(s), exceeding the known baseline of " +
                    MAX_KNOWN_ORPHAN_ACTION_DEFINITIONS + ". Investigate before increasing the limit.");
        }

        recordResult(config.modelName(), etlTime, zetaTime, 0, 0, "UI Elements",
                comparisonResult, 0);
    }

    static Stream<ExternalModelConfig> externalModels() {
        Path moduleBase = resolveModuleBaseDir(Esm2UiCorrectnessTest.class);
        Path modelsDir = moduleBase.resolve(MODELS_RELATIVE_PATH).toAbsolutePath().normalize();

        // Discover models from build output convention (e.g., rackinspect)
        Stream<ExternalModelConfig> buildOutputModels = discoverModels(modelsDir, "esm", CONVENTION_SUB_PATH);
        // Discover models from tatami-tests convention (e.g., ActionGroupTest/model/ActionGroupTest.model)
        Stream<ExternalModelConfig> tatamiTestModels = discoverModels(modelsDir, "esm", TATAMI_TESTS_SUB_PATH);

        // Merge with properties file (properties override discovered entries by name)
        Stream<ExternalModelConfig> fromProperties = loadModelConfigs(Esm2UiCorrectnessTest.class);

        Map<String, ExternalModelConfig> merged = new LinkedHashMap<>();
        buildOutputModels.forEach(c -> merged.put(c.modelName(), c));
        tatamiTestModels.forEach(c -> merged.put(c.modelName(), c));
        fromProperties.forEach(c -> merged.put(c.modelName(), c));

        return merged.values().stream();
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
                .name("CorrectnessTest")
                .build();

        executeEsm2UiTransformation(Esm2Ui.Esm2UiParameter.esm2UiParameter()
                .esmModel(esmModel)
                .uiModel(uiModel)
                .transformationMode(mode)
                .parallel(mode == TransformationMode.ZETA)
                .build());

        return uiModel;
    }

    private long countRootActionDefinitions(UiModel uiModel) {
        long count = 0;
        for (var resource : uiModel.getResourceSet().getResources()) {
            for (var content : resource.getContents()) {
                if (content instanceof hu.blackbelt.judo.meta.ui.ParameterlessCallOperationActionDefinition) {
                    count++;
                }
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
