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
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.type.BooleanType;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.ui.TitleFrom;
import hu.blackbelt.judo.meta.ui.*;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.junit.jupiter.api.*;

import java.io.File;
import java.lang.Class;
import java.util.List;
import java.util.*;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.*;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.*;
import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.calculateEsmValidationScriptURI;
import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.validateEsm;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.SaveArguments.esmSaveArgumentsBuilder;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.buildEsmModel;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newBooleanTypeBuilder;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newStringTypeBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.*;
import static hu.blackbelt.judo.meta.ui.runtime.UiEpsilonValidator.calculateUiValidationScriptURI;
import static hu.blackbelt.judo.meta.ui.runtime.UiEpsilonValidator.validateUi;
import static hu.blackbelt.judo.meta.ui.runtime.UiModel.SaveArguments.uiSaveArgumentsBuilder;
import static hu.blackbelt.judo.meta.ui.runtime.UiModel.buildUiModel;
import static hu.blackbelt.judo.tatami.esm2ui.Esm2Ui.executeEsm2UiTransformation;
import static org.junit.jupiter.api.Assertions.*;

@Slf4j
public class Esm2UiPageTitleTest {
    private static final String TEST_SOURCE_MODEL_NAME = "urn:test.judo-meta-esm";
    private final String TEST = "Model";
    private static final String TARGET_TEST_CLASSES = "target/test-classes";

    EsmModel esmModel;

    String testName;
    Map<EObject, List<EObject>> resolvedTrace;
    UiModel uiModel;
    Esm2UiTransformationTrace esm2UiTransformationTrace;

    @BeforeEach
    void setUp() throws Exception {
        // Loading ESM to isolated ResourceSet, because in Tatami
        // there is no new namespace registration made.
        esmModel = buildEsmModel().uri(URI.createURI(TEST_SOURCE_MODEL_NAME)).build();

        // Create empty UI model
        uiModel = buildUiModel().name(TEST).build();
    }

    @AfterEach
    void tearDown() throws Exception {
        final String traceFileName = testName + "-esm2ui.model";

        // Saving trace map
        esm2UiTransformationTrace.save(new File(TARGET_TEST_CLASSES, traceFileName));

        // Loading trace map
        Esm2UiTransformationTrace esm2UiTransformationTraceLoaded = Esm2UiTransformationTrace
                .fromModelsAndTrace(TEST, esmModel, uiModel, new File(TARGET_TEST_CLASSES, traceFileName));

        // Resolve serialized URI's as EObject map
        resolvedTrace = esm2UiTransformationTraceLoaded.getTransformationTrace();

        // Printing trace
        for (EObject e : resolvedTrace.keySet()) {
            for (EObject t : resolvedTrace.get(e)) {
                log.trace(e.toString() + " -> " + t.toString());
            }
        }

        uiModel.saveUiModel(uiSaveArgumentsBuilder().file(new File(TARGET_TEST_CLASSES, testName + "-ui.model")));
        esmModel.saveEsmModel(esmSaveArgumentsBuilder().file(new File(TARGET_TEST_CLASSES, testName + "-esm.model")));

    }

    @Test
    void testEntityPagesWithoutTitle() throws Exception {
        testName = "testEntityPagesWithoutTitle";

        StringType string = newStringTypeBuilder().withName("string").withMaxLength(8).build();
        final String MODEL_NAME = "Model";
        final String ENTITY_TYPE_NAME_1 = "E1";
        final String ACTOR_TYPE_NAME = "Actor";

        ActorType actor = newActorTypeBuilder()
                .withName(ACTOR_TYPE_NAME)
                .withRealm("sandbox")
                .build();

        DataMember attribute2 = newDataMemberBuilder()
                .withName("email")
                .withMemberType(MemberType.STORED)
                .withDataType(string)
                .build();
        attribute2.setBinding(attribute2);

        final EntityType e1 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_1)
                .withAttributes(attribute2)
                .withTable(
                        newTransferObjectTableBuilder()
                                .withName("table")
                                .withColumns(
                                        newDataColumnBuilder().withName("col").withDataFeature(attribute2).build()
                                )
                                .build()
                )
                .withView(
                        newTransferObjectViewBuilder()
                                .withName("view")
                                .withComponents(
                                        newDataFieldBuilder().withName("data").withDataFeature(attribute2).build()
                                )
                                .build()
                )
                .withForm(
                        newTransferObjectFormBuilder()
                                .withName("form")
                                .withComponents(
                                        newDataFieldBuilder().withName("data").withDataFeature(attribute2).build()
                                )
                                .build()
                )
                .build();
        e1.setMapping(newMappingBuilder().withTarget(e1).build());

        Access access = newAccessBuilder().withName("e1")
                .withTarget(e1)
                .withLower(0)
                .withUpper(-1)
                .withCreateable(true)
                .withUpdateable(false)
                .withDeleteable(false)
                .withTargetDefinedCRUD(false)
                .build();

        useActorType(actor).withAccesses(access).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(actor, e1, string).build();

        esmModel.addContent(model);

        transform();

        final Optional<Application> application = allUi(Application.class).filter(a -> a.getName().equals(actor.getFQName()))
                .findAny();
        assertTrue(application.isPresent());

        EList<PageDefinition> pages = application.get().getPages();

        assertEquals(4, pages.size());

        Optional<PageDefinition> tablePage = pages.stream().filter(PageDefinition::getIsPageTypeTable).findFirst();
        Optional<PageDefinition> createPage = pages.stream().filter(PageDefinition::getIsPageTypeCreate).findFirst();
        Optional<PageDefinition> viewPage = pages.stream().filter(PageDefinition::getIsPageTypeView).findFirst();

        assertTrue(tablePage.isPresent());
        assertTrue(createPage.isPresent());
        assertTrue(viewPage.isPresent());

        assertNull(tablePage.get().getLabel());
        assertNull(createPage.get().getLabel());
        assertNull(viewPage.get().getLabel());
    }

    @Test
    void testEntityPageTitlesFromLabels() throws Exception {
        testName = "testEntityPageTitlesFromLabels";

        StringType string = newStringTypeBuilder().withName("string").withMaxLength(8).build();
        final String MODEL_NAME = "Model";
        final String ENTITY_TYPE_NAME_1 = "E1";
        final String ACTOR_TYPE_NAME = "Actor";

        ActorType actor = newActorTypeBuilder()
                .withName(ACTOR_TYPE_NAME)
                .withRealm("sandbox")
                .build();

        DataMember attribute2 = newDataMemberBuilder()
                .withName("email")
                .withMemberType(MemberType.STORED)
                .withDataType(string)
                .build();
        attribute2.setBinding(attribute2);

        final EntityType e1 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_1)
                .withAttributes(attribute2)
                .withTable(
                        newTransferObjectTableBuilder()
                                .withName("table")
                                .withLabel("Label Table")
                                .withColumns(
                                        newDataColumnBuilder().withName("col").withDataFeature(attribute2).build()
                                )
                                .build()
                )
                .withView(
                        newTransferObjectViewBuilder()
                                .withName("view")
                                .withLabel("Label View")
                                .withComponents(
                                        newDataFieldBuilder().withName("data").withDataFeature(attribute2).build()
                                )
                                .build()
                )
                .withForm(
                        newTransferObjectFormBuilder()
                                .withName("form")
                                .withLabel("Label Form")
                                .withComponents(
                                        newDataFieldBuilder().withName("data").withDataFeature(attribute2).build()
                                )
                                .build()
                )
                .build();
        e1.setMapping(newMappingBuilder().withTarget(e1).build());

        Access access = newAccessBuilder().withName("e1")
                .withTarget(e1)
                .withLower(0)
                .withUpper(-1)
                .withCreateable(true)
                .withUpdateable(false)
                .withDeleteable(false)
                .withTargetDefinedCRUD(false)
                .build();

        useActorType(actor).withAccesses(access).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(actor, e1, string).build();

        esmModel.addContent(model);

        transform();

        final Optional<Application> application = allUi(Application.class).filter(a -> a.getName().equals(actor.getFQName()))
                .findAny();
        assertTrue(application.isPresent());

        EList<PageDefinition> pages = application.get().getPages();

        assertEquals(4, pages.size());

        Optional<PageDefinition> tablePage = pages.stream().filter(PageDefinition::getIsPageTypeTable).findFirst();
        Optional<PageDefinition> createPage = pages.stream().filter(PageDefinition::getIsPageTypeCreate).findFirst();
        Optional<PageDefinition> viewPage = pages.stream().filter(PageDefinition::getIsPageTypeView).findFirst();

        assertTrue(tablePage.isPresent());
        assertTrue(createPage.isPresent());
        assertTrue(viewPage.isPresent());

        assertEquals("Label Table", tablePage.get().getLabel());
        assertEquals("Label Form", createPage.get().getLabel());
        assertEquals("Label View", viewPage.get().getLabel());
    }

    @Test
    void testEntityViewTitleFromAttribute() throws Exception {
        testName = "testEntityViewTitleFromAttribute";

        StringType string = newStringTypeBuilder().withName("string").withMaxLength(8).build();
        final String MODEL_NAME = "Model";
        final String ENTITY_TYPE_NAME_1 = "E1";
        final String ACTOR_TYPE_NAME = "Actor";

        ActorType actor = newActorTypeBuilder()
                .withName(ACTOR_TYPE_NAME)
                .withRealm("sandbox")
                .build();

        DataMember attribute2 = newDataMemberBuilder()
                .withName("email")
                .withMemberType(MemberType.STORED)
                .withDataType(string)
                .build();
        attribute2.setBinding(attribute2);

        final EntityType e1 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_1)
                .withAttributes(attribute2)
                .withView(
                        newTransferObjectViewBuilder()
                                .withName("view")
                                .withOpenInDialog(true)
                                .withDialogSize(hu.blackbelt.judo.meta.esm.ui.DialogSize.LG)
                                .withTitleFrom(TitleFrom.ATTRIBUTE)
                                .withTitleAttribute(attribute2)
                                .withComponents(
                                        newDataFieldBuilder().withName("data").withDataFeature(attribute2).build()
                                )
                                .build()
                )
                .withForm(
                        newTransferObjectFormBuilder()
                                .withName("form")
                                .withDialogSize(hu.blackbelt.judo.meta.esm.ui.DialogSize.MD)
                                .withComponents(
                                        newDataFieldBuilder().withName("data").withDataFeature(attribute2).build()
                                )
                                .build()
                )
                .build();
        e1.setMapping(newMappingBuilder().withTarget(e1).build());

        Access access = newAccessBuilder().withName("e1")
                .withTarget(e1)
                .withLower(0)
                .withUpper(-1)
                .withCreateable(true)
                .withUpdateable(false)
                .withDeleteable(false)
                .withTargetDefinedCRUD(false)
                .build();

        useActorType(actor).withAccesses(access).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(actor, e1, string).build();

        esmModel.addContent(model);

        transform();

        final Optional<Application> application = allUi(Application.class).filter(a -> a.getName().equals(actor.getFQName()))
                .findAny();
        assertTrue(application.isPresent());

        EList<PageDefinition> pages = application.get().getPages();

        assertEquals(3, pages.size());

        Optional<PageDefinition> viewPage = pages.stream().filter(PageDefinition::getIsPageTypeView).findFirst();
        Optional<PageDefinition> formPage = pages.stream().filter(PageDefinition::getIsPageTypeCreate).findFirst();

        assertTrue(viewPage.isPresent());
        assertTrue(formPage.isPresent());

        assertTrue(viewPage.get().isOpenInDialog());
        assertEquals(DialogSize.LG, viewPage.get().getDialogSize());
        assertEquals(DialogSize.MD, formPage.get().getDialogSize());
        assertNull(viewPage.get().getLabel());
        assertEquals(hu.blackbelt.judo.meta.ui.TitleFrom.ATTRIBUTE, viewPage.get().getTitleFrom());
        assertEquals("email", attribute2.getName());
        assertEquals(attribute2.getName(), viewPage.get().getTitleAttribute().getName());
    }

    @Test
    void testOperationInputOutputFromLabelTitle() throws Exception {
        testName = "testOperationInputOutputFromLabelTitle";

        StringType str = newStringTypeBuilder().withName("string").withMaxLength(8).build();
        BooleanType bool = newBooleanTypeBuilder().withName("boolean").build();
        final String MODEL_NAME = "Model";
        final String ENTITY_TYPE_NAME_1 = "E1";
        final String ACTOR_TYPE_NAME = "Actor";

        ActorType actor = newActorTypeBuilder()
                .withName(ACTOR_TYPE_NAME)
                .withRealm("sandbox")
                .build();

        DataMember inputID = newDataMemberBuilder().withName("id").withDataType(str).build();
        final EntityType inputType = newEntityTypeBuilder()
                .withName("input")
                .withCreateable(true)
                .withUpdateable(true)
                .withDeleteable(true)
                .withAttributes(inputID)
                .withTable(
                        newTransferObjectTableBuilder()
                                .withName("inputTable")
                                .withLabel("Input Table")
                                .withColumns(
                                        newDataColumnBuilder()
                                                .withName("id")
                                                .withLabel("id")
                                                .withDataFeature(inputID).build()))
                .withForm(
                        newTransferObjectFormBuilder()
                                .withName("inputForm")
                                .withLabel("Input Form")
                                .withComponents(
                                        newGroupBuilder()
                                                .withName("g")
                                                .withComponents(
                                                        newDataFieldBuilder()
                                                                .withName("id")
                                                                .withDataFeature(inputID).build()).build()))
                .build();
        useEntityType(inputType).withMappedEntity(inputType).build();

        DataMember outputID = newDataMemberBuilder().withName("id").withDataType(str).build();
        final EntityType outputType = newEntityTypeBuilder()
                .withName("output")
                .withCreateable(true)
                .withUpdateable(true)
                .withDeleteable(true)
                .withAttributes(outputID)
                .withTable(
                        newTransferObjectTableBuilder()
                                .withName("outputTable")
                                .withLabel("Output Table")
                                .withColumns(
                                        newDataColumnBuilder()
                                                .withName("id")
                                                .withLabel("id")
                                                .withDataFeature(outputID).build()))
                .withView(
                        newTransferObjectViewBuilder()
                                .withName("outputView")
                                .withLabel("Output View")
                                .withComponents(
                                        newGroupBuilder()
                                                .withName("g")
                                                .withComponents(
                                                        newDataFieldBuilder()
                                                                .withName("id")
                                                                .withDataFeature(outputID).build()).build()))
                .build();
        useEntityType(outputType).withMappedEntity(outputType).build();

        Operation operation1 = newOperationBuilder().withName("op1")
                .withInput(newParameterBuilder().withName("input").withTarget(inputType).withLower(0).withUpper(1).build())
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .withBinding("op1")
                .build();
        Operation operation2 = newOperationBuilder().withName("op2")
                .withOutput(newParameterBuilder().withName("output").withTarget(outputType).withLower(0).withUpper(1).build())
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .withBinding("op2")
                .build();

        final EntityType e1 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_1)
                .withView(
                        newTransferObjectViewBuilder()
                                .withName("e1View")
                                .withLabel("E1 View")
                                .withComponents(
                                        newGroupBuilder()
                                                .withName("g")
                                                .withComponents(
                                                        newOperationFormBuilder()
                                                                .withName("op1")
                                                                .withOperation("op1")
                                                                .withLabel("op1")
                                                                .build(),
                                                        newOperationFormBuilder()
                                                                .withName("op2")
                                                                .withOperation("op2")
                                                                .withLabel("op2")
                                                                .build())
                                                .build()))
                .build();
        useEntityType(e1).withMappedEntity(e1).build();
        useEntityType(e1).withOperations(operation1, operation2).build();

        Access access1 = newAccessBuilder().withName("e1")
                .withTarget(e1)
                .withLower(0)
                .withUpper(-1)
                .build();

        useActorType(actor).withAccesses(access1).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(actor, e1, inputType, outputType, str, bool).build();

        esmModel.addContent(model);

        transform();

        final Optional<Application> application = allUi(Application.class).filter(a -> a.getName().equals(actor.getFQName()))
                .findAny();
        assertTrue(application.isPresent());

        final Optional<PageDefinition> e1op1InputPage = application.get().getPages().stream()
                .filter(c -> c.getPageType().equals(PageType.OPERATION_INPUT) && c.getName().contains(e1.getName()) && c.getName().contains(operation1.getName())).findAny();
        assertTrue(e1op1InputPage.isPresent());
        assertEquals("Input Table", e1op1InputPage.get().getLabel());

        final Optional<PageDefinition> e1op2OutputPage = application.get().getPages().stream()
                .filter(c -> c.getPageType().equals(PageType.OPERATION_OUTPUT) && c.getName().contains(e1.getName()) && c.getName().contains(operation2.getName())).findAny();
        assertTrue(e1op2OutputPage.isPresent());
        assertEquals("Output View", e1op2OutputPage.get().getLabel());
    }

    @Test
    void testOperationOutputFromAttributeTitle() throws Exception {
        testName = "testOperationOutputFromAttributeTitle";

        StringType str = newStringTypeBuilder().withName("string").withMaxLength(8).build();
        BooleanType bool = newBooleanTypeBuilder().withName("boolean").build();
        final String MODEL_NAME = "Model";
        final String ENTITY_TYPE_NAME_1 = "E1";
        final String ACTOR_TYPE_NAME = "Actor";

        ActorType actor = newActorTypeBuilder()
                .withName(ACTOR_TYPE_NAME)
                .withRealm("sandbox")
                .build();

        DataMember inputID = newDataMemberBuilder().withName("id").withDataType(str).build();
        inputID.setBinding(inputID);

        final EntityType inputType = newEntityTypeBuilder()
                .withName("input")
                .withCreateable(true)
                .withUpdateable(true)
                .withDeleteable(true)
                .withAttributes(inputID)
                .withTable(
                        newTransferObjectTableBuilder()
                                .withName("inputTable")
                                .withLabel("Input Table")
                                .withColumns(
                                        newDataColumnBuilder()
                                                .withName("id")
                                                .withLabel("id")
                                                .withDataFeature(inputID).build()))
                .withForm(
                        newTransferObjectFormBuilder()
                                .withName("inputForm")
                                .withLabel("Input Form")
                                .withComponents(
                                        newGroupBuilder()
                                                .withName("g")
                                                .withComponents(
                                                        newDataFieldBuilder()
                                                                .withName("id")
                                                                .withDataFeature(inputID).build()).build()))
                .build();
        useEntityType(inputType).withMappedEntity(inputType).build();

        DataMember outputID = newDataMemberBuilder().withName("id").withDataType(str).build();
        final EntityType outputType = newEntityTypeBuilder()
                .withName("output")
                .withCreateable(true)
                .withUpdateable(true)
                .withDeleteable(true)
                .withAttributes(outputID)
                .withTable(
                        newTransferObjectTableBuilder()
                                .withName("outputTable")
                                .withLabel("Output Table")
                                .withColumns(
                                        newDataColumnBuilder()
                                                .withName("id")
                                                .withLabel("id")
                                                .withDataFeature(outputID).build()))
                .withView(
                        newTransferObjectViewBuilder()
                                .withName("outputView")
                                .withTitleFrom(TitleFrom.ATTRIBUTE)
                                .withTitleAttribute(outputID)
                                .withComponents(
                                        newGroupBuilder()
                                                .withName("g")
                                                .withComponents(
                                                        newDataFieldBuilder()
                                                                .withName("id")
                                                                .withDataFeature(outputID).build()).build()))
                .build();
        useEntityType(outputType).withMappedEntity(outputType).build();

        Operation operation1 = newOperationBuilder().withName("op1")
                .withInput(newParameterBuilder().withName("input").withTarget(inputType).withLower(0).withUpper(1).build())
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .withBinding("op1")
                .build();
        Operation operation2 = newOperationBuilder().withName("op2")
                .withOutput(newParameterBuilder().withName("output").withTarget(outputType).withLower(0).withUpper(1).build())
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .withBinding("op2")
                .build();

        final EntityType e1 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_1)
                .withView(
                        newTransferObjectViewBuilder()
                                .withName("e1View")
                                .withLabel("E1 View")
                                .withComponents(
                                        newGroupBuilder()
                                                .withName("g")
                                                .withComponents(
                                                        newOperationFormBuilder()
                                                                .withName("op1")
                                                                .withOperation("op1")
                                                                .withLabel("op1")
                                                                .build(),
                                                        newOperationFormBuilder()
                                                                .withName("op2")
                                                                .withOperation("op2")
                                                                .withLabel("op2")
                                                                .build())
                                                .build()))
                .build();
        useEntityType(e1).withMappedEntity(e1).build();
        useEntityType(e1).withOperations(operation1, operation2).build();

        Access access1 = newAccessBuilder().withName("e1")
                .withTarget(e1)
                .withLower(0)
                .withUpper(-1)
                .build();

        useActorType(actor).withAccesses(access1).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(actor, e1, inputType, outputType, str, bool).build();

        esmModel.addContent(model);

        transform();

        final Optional<Application> application = allUi(Application.class).filter(a -> a.getName().equals(actor.getFQName()))
                .findAny();
        assertTrue(application.isPresent());

        final Optional<PageDefinition> e1op2OutputPage = application.get().getPages().stream()
                .filter(c -> c.getPageType().equals(PageType.OPERATION_OUTPUT) && c.getName().contains(e1.getName()) && c.getName().contains(operation2.getName())).findAny();
        assertTrue(e1op2OutputPage.isPresent());
        assertEquals(hu.blackbelt.judo.meta.ui.TitleFrom.ATTRIBUTE, e1op2OutputPage.get().getTitleFrom());
        assertNull(e1op2OutputPage.get().getLabel());
        assertEquals("id", outputID.getName());
        assertEquals(outputID.getName(), e1op2OutputPage.get().getTitleAttribute().getName());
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
