package hu.blackbelt.judo.tatami.esm2ui;

/*-
 * #%L
 * Judo :: Tatami :: Esm2Ui
 * %%
 * Copyright (C) 2018 - 2023 BlackBelt Technology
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

import org.slf4j.Logger;
import hu.blackbelt.epsilon.runtime.execution.impl.BufferedSlf4jLogger;
import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.ui.ActionButton;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;
import hu.blackbelt.judo.meta.esm.ui.util.builder.ActionButtonBuilder;
import hu.blackbelt.judo.meta.ui.Button;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.junit.jupiter.api.*;

import java.io.File;
import java.util.*;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.*;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.calculateEsmValidationScriptURI;
import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.validateEsm;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.SaveArguments.esmSaveArgumentsBuilder;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.buildEsmModel;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newActionButtonBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newTransferObjectViewBuilder;
import static hu.blackbelt.judo.meta.ui.runtime.UiEpsilonValidator.calculateUiValidationScriptURI;
import static hu.blackbelt.judo.meta.ui.runtime.UiEpsilonValidator.validateUi;
import static hu.blackbelt.judo.meta.ui.runtime.UiModel.SaveArguments.uiSaveArgumentsBuilder;
import static hu.blackbelt.judo.meta.ui.runtime.UiModel.buildUiModel;
import static hu.blackbelt.judo.tatami.esm2ui.Esm2Ui.executeEsm2UiTransformation;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Slf4j
public class Esm2UiLabelTest {
    private final String TEST_SOURCE_MODEL_NAME = "urn:test.judo-meta-esm";
    private final String TEST = "Model";
    private final String TARGET_TEST_CLASSES = "target/test-classes";

    EsmModel esmModel;
    UiModel uiModel;
    String testName;
    Esm2UiTransformationTrace esm2UiTransformationTrace;
    Map<EObject, List<EObject>> resolvedTrace;

    @BeforeEach
    void setUp() throws Exception {
        esmModel = buildEsmModel().uri(URI.createURI(TEST_SOURCE_MODEL_NAME)).build();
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
        try (BufferedSlf4jLogger bufferedLog = new BufferedSlf4jLogger(log)) {
            validateEsm(bufferedLog, esmModel, calculateEsmValidationScriptURI());
        }
        // Make transformation which returns the trace with the serialized URI's
        esm2UiTransformationTrace = executeEsm2UiTransformation(Esm2Ui.Esm2UiParameter.esm2UiParameter()
                .esmModel(esmModel)
                .uiModel(uiModel)
                .build());

        log.info(uiModel.getDiagnosticsAsString());
        assertTrue(uiModel.isValid());
        try (BufferedSlf4jLogger bufferedLog = new BufferedSlf4jLogger(log)) {
            validateUi(bufferedLog, uiModel, calculateUiValidationScriptURI());
        }
    }

    @Test
    void testNoLabelOnlyAttribute() throws Exception {
        testName = "testNoLabelOnlyAttribute";
        setUpEsmModel(TEST, "buttonName", null);

        transform();

        final Optional<Button> button = allUi(Button.class).findAny();

        assertTrue(button.isPresent());
        assertEquals("Button Name", button.get().getLabel());
    }

    @Test
    void testLabelAndAttribute() throws Exception {
        testName = "testLabelAndAttribute";
        setUpEsmModel(TEST, "buttonName", "Árvíztűrő, tükörfúrógép");

        transform();

        final Optional<Button> button = allUi(Button.class).findAny();

        assertTrue(button.isPresent());
        assertEquals("Árvíztűrő, tükörfúrógép", button.get().getLabel());
    }

    @Test
    void testOnlyNameSpecialCharacters() throws Exception {
        testName = "testOnlyNameSpecialCharacters";
        setUpEsmModel(TEST, "test_someField1", null);

        transform();

        final Optional<Button> button = allUi(Button.class).findAny();

        assertTrue(button.isPresent());
        assertEquals("Test some Field 1", button.get().getLabel());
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

        ActionButtonBuilder builder = newActionButtonBuilder();
        builder.withName(name);

        if (label != null) {
            builder.withLabel(label);
        }

        ActionButton button = builder.build();

        TransferObjectView view1 = newTransferObjectViewBuilder()
                .withName("VIEW")
                .withLabel(e1.getName())
                .withComponents(button)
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
