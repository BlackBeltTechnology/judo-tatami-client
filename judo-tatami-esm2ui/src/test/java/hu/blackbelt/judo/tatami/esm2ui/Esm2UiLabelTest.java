package hu.blackbelt.judo.tatami.esm2ui;

import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.ui.TextField;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;
import hu.blackbelt.judo.meta.esm.ui.impl.TextFieldImpl;
import hu.blackbelt.judo.meta.esm.ui.util.builder.TextFieldBuilder;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.Text;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.*;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.calculateEsmValidationScriptURI;
import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.validateEsm;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.SaveArguments.esmSaveArgumentsBuilder;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.buildEsmModel;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newTextFieldBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newTransferObjectViewBuilder;
import static hu.blackbelt.judo.meta.ui.runtime.UiEpsilonValidator.calculateUiValidationScriptURI;
import static hu.blackbelt.judo.meta.ui.runtime.UiEpsilonValidator.validateUi;
import static hu.blackbelt.judo.meta.ui.runtime.UiModel.SaveArguments.uiSaveArgumentsBuilder;
import static hu.blackbelt.judo.meta.ui.runtime.UiModel.buildUiModel;
import static hu.blackbelt.judo.tatami.esm2ui.Esm2Ui.calculateEsm2UiTransformationScriptURI;
import static hu.blackbelt.judo.tatami.esm2ui.Esm2Ui.executeEsm2UiTransformation;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Slf4j
public class Esm2UiLabelTest {
    private final String TEST_SOURCE_MODEL_NAME = "urn:test.judo-meta-esm";
    private final String TEST = "test";
    private final String TARGET_TEST_CLASSES = "target/test-classes";

    Log slf4jlog;
    EsmModel esmModel;
    UiModel uiModel;
    String testName;
    Esm2UiTransformationTrace esm2UiTransformationTrace;
    Map<EObject, List<EObject>> resolvedTrace;

    @BeforeEach
    void setUp() throws Exception {
        slf4jlog = new Slf4jLog(log);
        esmModel = buildEsmModel().uri(URI.createURI(TEST_SOURCE_MODEL_NAME)).name(TEST).build();
        uiModel = buildUiModel().name(TEST).build();
    }

    @AfterEach
    void tearDown() throws Exception {
        final String traceFileName = testName + "-esm2ui.model";

        esm2UiTransformationTrace.save(new File(TARGET_TEST_CLASSES, traceFileName));

        Esm2UiTransformationTrace esm2UiTransformationTraceLoaded = Esm2UiTransformationTrace
                .fromModelsAndTrace(TEST, esmModel, uiModel, new File(TARGET_TEST_CLASSES, traceFileName));

        resolvedTrace = esm2UiTransformationTraceLoaded.getTransformationTrace();

        for (EObject e : resolvedTrace.keySet()) {
            for (EObject t : resolvedTrace.get(e)) {
                log.trace(e.toString() + " -> " + t.toString());
            }
        }

        uiModel.saveUiModel(uiSaveArgumentsBuilder().file(new File(TARGET_TEST_CLASSES, testName + "-ui.model")));
        esmModel.saveEsmModel(esmSaveArgumentsBuilder().file(new File(TARGET_TEST_CLASSES, testName + "-esm.model")));

    }

    private void transform() throws Exception {
        log.info(esmModel.getDiagnosticsAsString());
        assertTrue(esmModel.isValid());
        validateEsm(new Slf4jLog(log), esmModel, calculateEsmValidationScriptURI());
        // Make transformation which returns the trace with the serialized URI's
        esm2UiTransformationTrace = executeEsm2UiTransformation(Esm2Ui.Esm2UiParameter.esm2UiParameter()
                .esmModel(esmModel)
                .uiModel(uiModel)
                .build());

        log.info(uiModel.getDiagnosticsAsString());
        assertTrue(uiModel.isValid());
        validateUi(new Slf4jLog(log), uiModel, calculateUiValidationScriptURI());
    }

    @Test
    void testNoLabelOnlyAttribute() throws Exception {
        testName = "testNoLabelOnlyAttribute";
        setUpEsmModel("Test1", "textFieldName", null);

        transform();

        final Optional<Text> textField = allUi(Text.class).findAny();

        assertTrue(textField.isPresent());
        assertEquals("Text Field Name", textField.get().getLabel());
    }

    @Test
    void testLabelAndAttribute() throws Exception {
        testName = "testLabelAndAttribute";
        setUpEsmModel("Test2", "textFieldName", "Árvíztűrő, tükörfúrógép");

        transform();

        final Optional<Text> textField = allUi(Text.class).findAny();

        assertTrue(textField.isPresent());
        assertEquals("Árvíztűrő, tükörfúrógép", textField.get().getLabel());
    }

    @Test
    void testOnlyNameSpecialCharacters() throws Exception {
        testName = "testOnlyNameSpecialCharacters";
        setUpEsmModel("Test3", "test_someField1", null);

        transform();

        final Optional<Text> textField = allUi(Text.class).findAny();

        assertTrue(textField.isPresent());
        assertEquals("Test some Field 1", textField.get().getLabel());
    }

    private void setUpEsmModel(String modelName, String name, String label) {
        ActorType actor = newActorTypeBuilder()
                .withName("Actor")
                .withRealm("sandbox")
                .build();
        EntityType e1 = newEntityTypeBuilder()
                .withName("Entity1")
                .build();
        Access access1 = newAccessBuilder().withName("e1")
                .withTarget(e1)
                .build();
        useActorType(actor).withAccesses(access1).build();
        useEntityType(e1).withMapping(newMappingBuilder().withTarget(e1).build()).build();

        final Model model = newModelBuilder().withName(modelName)
                .withElements(actor, e1).build();

        TextFieldBuilder builder = newTextFieldBuilder();
        builder.withName(name);

        if (label != null) {
            builder.withLabel(label);
        }

        TextField textField = builder.build();

        TransferObjectView view1 = newTransferObjectViewBuilder()
                .withName("VIEW")
                .withLabel(e1.getName())
                .withComponents(textField)
                .build();

        useEntityType(e1).withView(view1).build();

        esmModel.addContent(model);
    }

    static <T> Stream<T> asStream(Iterator<T> sourceIterator, boolean parallel) {
        Iterable<T> iterable = () -> sourceIterator;
        return StreamSupport.stream(iterable.spliterator(), parallel);
    }

    <T> Stream<T> allUi() {
        return asStream((Iterator<T>) uiModel.getResourceSet().getAllContents(), false);
    }

    private <T> Stream<T> allUi(final Class<T> clazz) {
        return allUi().filter(e -> clazz.isAssignableFrom(e.getClass())).map(e -> (T) e);
    }
}
