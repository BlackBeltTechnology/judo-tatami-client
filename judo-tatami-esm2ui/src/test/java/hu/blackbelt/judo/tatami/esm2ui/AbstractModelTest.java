package hu.blackbelt.judo.tatami.esm2ui;

import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.calculateEsmValidationScriptURI;
import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.validateEsm;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.buildEsmModel;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.SaveArguments.esmSaveArgumentsBuilder;
import static hu.blackbelt.judo.meta.ui.runtime.UiEpsilonValidator.calculateUiValidationScriptURI;
import static hu.blackbelt.judo.meta.ui.runtime.UiEpsilonValidator.validateUi;
import static hu.blackbelt.judo.meta.ui.runtime.UiModel.buildUiModel;
import static hu.blackbelt.judo.meta.ui.runtime.UiModel.SaveArguments.uiSaveArgumentsBuilder;
import static hu.blackbelt.judo.tatami.esm2ui.Esm2Ui.executeEsm2UiTransformation;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.util.Iterator;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import org.eclipse.emf.common.util.URI;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;

import hu.blackbelt.epsilon.runtime.execution.api.Log;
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

    @BeforeEach
    void setUp(TestInfo testInfo) throws Exception {
        esmModel = buildEsmModel().uri(URI.createURI("urn:" + testInfo.getTestClass().get().getSimpleName() + "." + testInfo.getTestMethod().get().getName() + "-esm")).build();
        uiModel = buildUiModel().uri(URI.createURI("urn: " + testInfo.getTestClass().get().getSimpleName() + "." + testInfo.getTestMethod().get().getName() + "-ui")).name(getModelName()).build();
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
        try (Log bufferedLog = new BufferedSlf4jLogger(log)) {        	
            validateEsm(bufferedLog, esmModel, calculateEsmValidationScriptURI());
        }
        if (!esmModel.isValid()) {
            throw new EsmValidationException(esmModel);
        }
        executeEsm2UiTransformation(Esm2Ui.Esm2UiParameter.esm2UiParameter()
                .esmModel(esmModel)
                .uiModel(uiModel)
                .build());

        try (Log bufferedLog = new BufferedSlf4jLogger(log)) {
            validateUi(bufferedLog, uiModel, calculateUiValidationScriptURI());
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
