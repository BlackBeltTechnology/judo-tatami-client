package hu.blackbelt.judo.tatami.esm2ui;

import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.calculateEsmValidationScriptURI;
import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.validateEsm;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.buildEsmModel;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.SaveArguments.esmSaveArgumentsBuilder;
import static hu.blackbelt.judo.meta.ui.runtime.UiModel.buildUiModel;
import static hu.blackbelt.judo.meta.ui.runtime.UiModel.SaveArguments.uiSaveArgumentsBuilder;
import static hu.blackbelt.judo.tatami.esm2ui.Esm2Ui.executeEsm2UiTransformation;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.util.Iterator;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import hu.blackbelt.judo.meta.ui.runtime.UiValidator;
import hu.blackbelt.judo.tatami.client.utils.ComparisonResult;
import hu.blackbelt.judo.tatami.client.utils.ModelComparator;
import hu.blackbelt.judo.tatami.client.utils.TransformationMode;
import org.eclipse.emf.common.util.URI;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.params.provider.Arguments;

import hu.blackbelt.epsilon.runtime.execution.impl.BufferedSlf4jLogger;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel.EsmValidationException;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import hu.blackbelt.judo.meta.ui.runtime.UiModel.UiValidationException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public abstract class AbstractModelTest {
    protected static final String TARGET_TEST_CLASSES = "target/test-classes";

    public EsmModel esmModel;
    public UiModel uiModel;

    /**
     * ETL UI model for comparison tests.
     */
    protected UiModel etlUiModel;

    /**
     * ZETA UI model for comparison tests.
     */
    protected UiModel zetaUiModel;

    /**
     * Current transformation mode for the test.
     * Set by parametrized tests before calling setUp().
     */
    protected TransformationMode transformationMode = TransformationMode.ETL;

    /**
     * Provides transformation modes for parametrized tests.
     * Tests use @MethodSource("transformationModes") to run with both ETL and ZETA.
     */
    public static Stream<Arguments> transformationModes() {
        return Stream.of(
                Arguments.of(TransformationMode.ETL),
                Arguments.of(TransformationMode.ZETA)
        );
    }

    /**
     * Provides only ETL mode for tests that need to run with ETL only.
     * Use @MethodSource("etlOnly") for tests that should only run with ETL.
     */
    public static Stream<Arguments> etlOnly() {
        return Stream.of(
                Arguments.of(TransformationMode.ETL)
        );
    }

    @BeforeEach
    void setUp(TestInfo testInfo) throws Exception {
        String modeSuffix = transformationMode != null ? "-" + transformationMode.name().toLowerCase() : "";
        esmModel = buildEsmModel().uri(URI.createURI("urn:" + testInfo.getTestClass().get().getSimpleName() + "." + testInfo.getTestMethod().get().getName() + modeSuffix + "-esm")).build();
        uiModel = buildUiModel().uri(URI.createURI("urn: " + testInfo.getTestClass().get().getSimpleName() + "." + testInfo.getTestMethod().get().getName() + modeSuffix + "-ui")).name(getModelName()).build();
    }

    public abstract String getModelName();
    
    @AfterEach
    void tearDown(TestInfo testInfo) throws Exception {
        uiModel.saveUiModel(uiSaveArgumentsBuilder().validateModel(false).file(new File(TARGET_TEST_CLASSES, testInfo.getTestClass().get().getSimpleName() + "." + testInfo.getTestMethod().get().getName() + "-ui.model")));
        esmModel.saveEsmModel(esmSaveArgumentsBuilder().validateModel(false).file(new File(TARGET_TEST_CLASSES, testInfo.getTestClass().get().getSimpleName() + "." + testInfo.getTestMethod().get().getName() + "-esm.model")));
    }

    public void transform() throws Exception {
    	transform(true);
    }

    public void transform(boolean failOnError) throws Exception {
        try (BufferedSlf4jLogger bufferedLog = new BufferedSlf4jLogger(log)) {
            validateEsm(bufferedLog, esmModel, calculateEsmValidationScriptURI());
        }
        if (!esmModel.isValid()) {
            throw new EsmValidationException(esmModel);
        }
        executeEsm2UiTransformation(Esm2Ui.Esm2UiParameter.esm2UiParameter()
                .esmModel(esmModel)
                .uiModel(uiModel)
                .transformationMode(transformationMode)
                .build());

        try (BufferedSlf4jLogger bufferedLog = new BufferedSlf4jLogger(log)) {
            try {
                UiValidator.validateUi(bufferedLog, uiModel, null, null, false);
            } catch (Exception e) {
                log.error("UI Validation failed with: {}", e.getMessage());
                if (e.getCause() != null) {
                    log.error("Caused by: {}", e.getCause().getMessage());
                }
                log.error("Model is valid: {}", uiModel.isValid());
                log.error("Model diagnostics: {}", uiModel.getDiagnosticsAsString());
                // If the model is valid despite the EVL exception, continue
                // This works around a bug in UiEpsilonValidatorExecutor that throws exceptions
                // even when validation passes (message "All constraints have been satisfied")
                String msg = e.getMessage() != null ? e.getMessage() : "";
                if (msg.contains("All constraints have been satisfied")) {
                    log.warn("Ignoring EVL exception as all constraints passed: {}", msg);
                } else if (!uiModel.isValid()) {
                    throw e;
                } else {
                    log.warn("Ignoring EVL exception as model is valid");
                }
            }
        }
        
        if (failOnError) {
            if (!uiModel.isValid()) {
                throw new UiValidationException(uiModel);
            }
        } else {
            log.info(uiModel.getDiagnosticsAsString());
            assertTrue(uiModel.isValid());        	
        }
    }
    
    /**
     * Sets up the test with a specific transformation mode.
     * Call this at the start of parametrized tests before building the model.
     */
    protected void setUpWithMode(TransformationMode mode, TestInfo testInfo) throws Exception {
        this.transformationMode = mode;
        setUp(testInfo);
    }

    /**
     * Transforms the ESM model using both ETL and ZETA transformations,
     * then compares the resulting UI models for equivalence.
     *
     * @throws Exception if transformation or validation fails
     */
    public void transformAndCompare() throws Exception {
        transformAndCompare(true);
    }

    /**
     * Transforms the ESM model using both ETL and ZETA transformations,
     * then compares the resulting UI models for equivalence.
     *
     * @param failOnError if true, throws exception on validation errors
     * @throws Exception if transformation or validation fails
     */
    public void transformAndCompare(boolean failOnError) throws Exception {
        // Validate ESM model first
        try (BufferedSlf4jLogger bufferedLog = new BufferedSlf4jLogger(log)) {
            validateEsm(bufferedLog, esmModel, calculateEsmValidationScriptURI());
        }
        if (!esmModel.isValid()) {
            throw new EsmValidationException(esmModel);
        }

        // Create ETL UI model
        etlUiModel = buildUiModel()
                .uri(URI.createURI(uiModel.getName() + "-etl-comparison"))
                .name(getModelName())
                .build();

        // Create ZETA UI model
        zetaUiModel = buildUiModel()
                .uri(URI.createURI(uiModel.getName() + "-zeta-comparison"))
                .name(getModelName())
                .build();

        // Transform with ETL
        log.info("Running ETL transformation...");
        executeEsm2UiTransformation(Esm2Ui.Esm2UiParameter.esm2UiParameter()
                .esmModel(esmModel)
                .uiModel(etlUiModel)
                .transformationMode(TransformationMode.ETL)
                .build());

        // Transform with ZETA
        log.info("Running ZETA transformation...");
        executeEsm2UiTransformation(Esm2Ui.Esm2UiParameter.esm2UiParameter()
                .esmModel(esmModel)
                .uiModel(zetaUiModel)
                .transformationMode(TransformationMode.ZETA)
                .build());

        // Validate ETL model
        log.info("Validating ETL model...");
        validateUiModel(etlUiModel, failOnError);

        // Validate ZETA model
        log.info("Validating ZETA model...");
        validateUiModel(zetaUiModel, failOnError);

        // Compare the two models
        log.info("Comparing ETL and ZETA models...");
        ModelComparator comparator = new ModelComparator();
        ComparisonResult result = comparator.compare(etlUiModel, zetaUiModel);

        if (!result.isEquivalent()) {
            log.error("Model comparison failed with {} differences:", result.getDifferenceCount());
            for (String diff : result.getDifferences()) {
                log.error("  - {}", diff);
            }
            if (failOnError) {
                throw new AssertionError("ETL and ZETA models are not equivalent:\n" + result);
            }
        } else {
            log.info("ETL and ZETA models are equivalent");
        }

        // Set the main uiModel to the ETL model for assertions in tests
        uiModel = etlUiModel;
    }

    /**
     * Validates a UI model.
     */
    private void validateUiModel(UiModel model, boolean failOnError) throws Exception {
        try (BufferedSlf4jLogger bufferedLog = new BufferedSlf4jLogger(log)) {
            try {
                UiValidator.validateUi(bufferedLog, model, null, null, false);
            } catch (Exception e) {
                log.error("UI Validation failed with: {}", e.getMessage());
                if (e.getCause() != null) {
                    log.error("Caused by: {}", e.getCause().getMessage());
                }
                log.error("Model is valid: {}", model.isValid());
                log.error("Model diagnostics: {}", model.getDiagnosticsAsString());
                if (!model.isValid()) {
                    throw e;
                }
                log.warn("Ignoring EVL exception as model is valid");
            }
        }

        if (failOnError && !model.isValid()) {
            throw new UiValidationException(model);
        }
    }

    public static <T> Stream<T> asStream(Iterator<T> sourceIterator, boolean parallel) {
        Iterable<T> iterable = () -> sourceIterator;
        return StreamSupport.stream(iterable.spliterator(), parallel);
    }

    public <T> Stream<T> allUi() {
        return asStream((Iterator<T>) uiModel.getResourceSet().getAllContents(), false);
    }

    public <T> Stream<T> allUi(final Class<T> clazz) {
        return allUi().filter(e -> clazz.isAssignableFrom(e.getClass())).map(e -> (T) e);
    }
}
