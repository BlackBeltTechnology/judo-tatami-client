package hu.blackbelt.judo.tatami.esm2ui;

import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.newAccessBuilder;
import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.newActorTypeBuilder;
import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.useActorType;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newInheritedOperationReferenceBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newOperationBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newParameterBuilder;
import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.calculateEsmValidationScriptURI;
import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.validateEsm;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.buildEsmModel;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.SaveArguments.esmSaveArgumentsBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newDataMemberBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newEntityTypeBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newTransferObjectTypeBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newGeneralizationBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newOneWayRelationMemberBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.useEntityType;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.useTransferObjectType;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newStringTypeBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newDataColumnBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newDataFieldBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newGroupBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newOperationFormBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newTransferObjectFormBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newTransferObjectTableBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newTransferObjectViewBuilder;
import static hu.blackbelt.judo.meta.ui.runtime.UiEpsilonValidator.calculateUiValidationScriptURI;
import static hu.blackbelt.judo.meta.ui.runtime.UiEpsilonValidator.validateUi;
import static hu.blackbelt.judo.meta.ui.runtime.UiModel.buildUiModel;
import static hu.blackbelt.judo.meta.ui.runtime.UiModel.SaveArguments.uiSaveArgumentsBuilder;
import static hu.blackbelt.judo.tatami.esm2ui.Esm2Ui.calculateEsm2UiTransformationScriptURI;
import static hu.blackbelt.judo.tatami.esm2ui.Esm2Ui.executeEsm2UiTransformation;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.File;
import java.lang.Class;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.ui.*;
import hu.blackbelt.judo.meta.ui.data.RelationType;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.OperationParameterType;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class Esm2UiPageDefinitionTest {
    private final String TEST_SOURCE_MODEL_NAME = "urn:test.judo-meta-esm";
    private final String TEST = "test";
    private final String TARGET_TEST_CLASSES = "target/test-classes";

    Log slf4jlog;
    EsmModel esmModel;

    String testName;
    Map<EObject, List<EObject>> resolvedTrace;
    UiModel uiModel;
    Esm2UiTransformationTrace esm2UiTransformationTrace;

    @BeforeEach
    void setUp() throws Exception {
        // Default logger
        slf4jlog = new Slf4jLog(log);

        // Loading ESM to isolated ResourceSet, because in Tatami
        // there is no new namespace registration made.
        esmModel = buildEsmModel().uri(URI.createURI(TEST_SOURCE_MODEL_NAME)).name(TEST).build();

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
    void testCreateParameterPages() throws Exception {
        testName = "CreateParameterPages";
        
        StringType str = newStringTypeBuilder().withName("string").withMaxLength(8).build();
        final String MODEL_NAME = "Model";
        final String ENTITY_TYPE_NAME_1 = "E1";
        final String ENTITY_TYPE_NAME_2 = "E2";
        final String ENTITY_TYPE_NAME_3 = "E3";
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
                        .withColumns(
                                newDataColumnBuilder()
                                .withName("id")
                                .withLabel("id")
                                .withDataFeature(inputID).build()))
                .withForm(
                        newTransferObjectFormBuilder()
                        .withName("inputForm")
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
                        .withColumns(
                                newDataColumnBuilder()
                                .withName("id")
                                .withLabel("id")
                                .withDataFeature(outputID).build()))
                .withView(
                        newTransferObjectViewBuilder()
                        .withName("outputView")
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
                .withInput(newParameterBuilder().withName("input").withTarget(inputType).withUpper(-1).build())
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .withBinding("op1")
                .build();
        Operation operation2 = newOperationBuilder().withName("op2")
                .withOutput(newParameterBuilder().withName("output").withTarget(outputType).withUpper(-1).build())
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .withBinding("op2")
                .build();
        Operation operation3 = newOperationBuilder().withName("op3")
                .withInput(newParameterBuilder().withName("input").withTarget(inputType).withUpper(-1).build())
                .withOutput(newParameterBuilder().withName("output").withTarget(outputType).withUpper(-1).build())
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .withBinding("op3")
                .build();
        
        final EntityType e1 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_1)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withView(
                        newTransferObjectViewBuilder()
                        .withName("e1View")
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
        useEntityType(e1).withOperations(operation1,operation2).build();
        
        final EntityType e2 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_2)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withGeneralizations(newGeneralizationBuilder().withTarget(e1).build())
                .withView(
                        newTransferObjectViewBuilder()
                        .withName("e2View")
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
        useEntityType(e2).withMappedEntity(e2).build();
        final EntityType e3 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_3)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withGeneralizations(newGeneralizationBuilder().withTarget(e2).build())
                .withView(
                        newTransferObjectViewBuilder()
                        .withName("e3View")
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
                                        .build(),
                                        newOperationFormBuilder()
                                        .withName("op3")
                                        .withOperation("op3")
                                        .withLabel("op3")
                                        .build())
                                .build()))
                .build();
        useEntityType(e3).withMappedEntity(e3).build();
        useEntityType(e3).withOperations(operation3).build();
        
        Access access3 = newAccessBuilder().withName("e3")
                .withTarget(e3)
                .withLower(0)
                .withUpper(-1)
                .withCreateable(false)
                .withTargetDefinedCRUD(false)
                .build();
        Access access2 = newAccessBuilder().withName("e2")
                .withTarget(e2)
                .withLower(0)
                .withUpper(-1)
                .withCreateable(false)
                .withTargetDefinedCRUD(false)
                .build();

        useActorType(actor).withAccesses(access2, access3).build();
        
        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(actor, e1, e2, e3, inputType, outputType, str).build();

        esmModel.addContent(model);

        transform();

        final Optional<Application> application = allUi(Application.class).filter(a -> a.getName().equals(actor.getFQName()))
                .findAny();
        assertTrue(application.isPresent());
        final Optional<ClassType> uiE1 = application.get().getDataElements().stream().filter(e -> e instanceof ClassType)
                .map(e -> (ClassType) e).filter(c -> c.getName().equals(EsmUtils.getNamespaceElementFQName(e1))).findAny();
        assertFalse(uiE1.isPresent());
        final Optional<ClassType> uiE2 = application.get().getDataElements().stream().filter(e -> e instanceof ClassType)
                .map(e -> (ClassType) e).filter(c -> c.getName().equals(EsmUtils.getNamespaceElementFQName(e2))).findAny();
        assertTrue(uiE2.isPresent());
        final Optional<ClassType> uiE3 = application.get().getDataElements().stream().filter(e -> e instanceof ClassType)
                .map(e -> (ClassType) e).filter(c -> c.getName().equals(EsmUtils.getNamespaceElementFQName(e3))).findAny();
        assertTrue(uiE3.isPresent());
        
        final Optional<PageDefinition> e2op1InputPage = application.get().getPages().stream()
                .filter(c -> c.getPageType().equals(PageType.OPERATION_INPUT) && c.getName().contains(e2.getName()) && c.getName().contains(operation1.getName())).findAny();
        assertTrue(e2op1InputPage.isPresent());
        assertTrue(e2op1InputPage.get().getDataElement() instanceof OperationParameterType);
        assertTrue(e2op1InputPage.get().getDataElement().eContainer().eContainer().equals(uiE2.get()));
        
        final Optional<PageDefinition> e2op2OutputPage = application.get().getPages().stream()
                .filter(c -> c.getPageType().equals(PageType.OPERATION_OUTPUT) && c.getName().contains(e2.getName()) && c.getName().contains(operation2.getName())).findAny();
        assertTrue(e2op2OutputPage.isPresent());
        assertTrue(e2op2OutputPage.get().getDataElement() instanceof OperationParameterType);
        assertTrue(e2op2OutputPage.get().getDataElement().eContainer().eContainer().equals(uiE2.get()));
        
        final Optional<PageDefinition> e3op1InputPage = application.get().getPages().stream()
                .filter(c -> c.getPageType().equals(PageType.OPERATION_INPUT) && c.getName().contains(e3.getName()) && c.getName().contains(operation1.getName())).findAny();
        assertTrue(e3op1InputPage.isPresent());
        assertTrue(e3op1InputPage.get().getDataElement() instanceof OperationParameterType);
        assertTrue(e3op1InputPage.get().getDataElement().eContainer().eContainer().equals(uiE3.get()));
        
        final Optional<PageDefinition> e3op2OutputPage = application.get().getPages().stream()
                .filter(c -> c.getPageType().equals(PageType.OPERATION_OUTPUT) && c.getName().contains(e3.getName()) && c.getName().contains(operation2.getName())).findAny();
        assertTrue(e3op2OutputPage.isPresent());
        assertTrue(e3op2OutputPage.get().getDataElement() instanceof OperationParameterType);
        assertTrue(e3op2OutputPage.get().getDataElement().eContainer().eContainer().equals(uiE3.get()));
        
        final Optional<PageDefinition> e3op3InputPage = application.get().getPages().stream()
                .filter(c -> c.getPageType().equals(PageType.OPERATION_INPUT) && c.getName().contains(e3.getName()) && c.getName().contains(operation3.getName())).findAny();
        assertTrue(e3op3InputPage.isPresent());
        assertTrue(e3op3InputPage.get().getDataElement() instanceof OperationParameterType);
        assertTrue(e3op3InputPage.get().getDataElement().eContainer().eContainer().equals(uiE3.get()));
        
        final Optional<PageDefinition> e3op3OutputPage = application.get().getPages().stream()
                .filter(c -> c.getPageType().equals(PageType.OPERATION_OUTPUT) && c.getName().contains(e3.getName()) && c.getName().contains(operation3.getName())).findAny();
        assertTrue(e3op3OutputPage.isPresent());
        assertTrue(e3op3OutputPage.get().getDataElement() instanceof OperationParameterType);
        assertTrue(e3op3OutputPage.get().getDataElement().eContainer().eContainer().equals(uiE3.get()));
    }

    @Test
    void testMappedOperationPage() throws Exception {
        testName = "testMappedOperationPage";

        StringType str = newStringTypeBuilder().withName("string").withMaxLength(8).build();
        final String MODEL_NAME = "Model";
        final String ENTITY_TYPE_NAME_1 = "E1";
        final String ACTOR_TYPE_NAME = "Actor";

        ActorType actor = newActorTypeBuilder()
                .withName(ACTOR_TYPE_NAME)
                .withRealm("sandbox")
                .build();

        DataMember outputID1 = newDataMemberBuilder().withName("id").withDataType(str).build();
        final EntityType mappedOutputType = newEntityTypeBuilder()
                .withName("mappedOutputType")
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withAttributes(outputID1)
                .withTable(
                        newTransferObjectTableBuilder()
                                .withName("outputTable")
                                .withColumns(
                                        newDataColumnBuilder()
                                                .withName("id")
                                                .withLabel("id")
                                                .withDataFeature(outputID1).build()))
                .withView(
                        newTransferObjectViewBuilder()
                                .withName("outputView")
                                .withComponents(
                                        newGroupBuilder()
                                                .withName("g")
                                                .withComponents(
                                                        newDataFieldBuilder()
                                                                .withName("id")
                                                                .withDataFeature(outputID1).build()).build()))
                .build();
        useEntityType(mappedOutputType).withMappedEntity(mappedOutputType).build();

        DataMember outputID2 = newDataMemberBuilder().withName("id").withDataType(str).build();
        final EntityType mappedDeletableUpdatableOutputType = newEntityTypeBuilder()
                .withName("mappedDeletableUpdatableOutputType")
                .withCreateable(true)
                .withUpdateable(true)
                .withDeleteable(true)
                .withAttributes(outputID2)
                .withTable(
                        newTransferObjectTableBuilder()
                                .withName("outputTable")
                                .withColumns(
                                        newDataColumnBuilder()
                                                .withName("id")
                                                .withLabel("id")
                                                .withDataFeature(outputID2).build()))
                .withView(
                        newTransferObjectViewBuilder()
                                .withName("outputView")
                                .withComponents(
                                        newGroupBuilder()
                                                .withName("g")
                                                .withComponents(
                                                        newDataFieldBuilder()
                                                                .withName("id")
                                                                .withDataFeature(outputID2).build()).build()))
                .build();
        useEntityType(mappedDeletableUpdatableOutputType).withMappedEntity(mappedDeletableUpdatableOutputType).build();

        DataMember outputID3 = newDataMemberBuilder().withName("id").withDataType(str).withMemberType(MemberType.TRANSIENT).build();
        final TransferObjectType unmappedOutputType = newTransferObjectTypeBuilder()
                .withName("unmappedOutputType")
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withAttributes(outputID3)
                .withTable(
                        newTransferObjectTableBuilder()
                                .withName("outputTable")
                                .withColumns(
                                        newDataColumnBuilder()
                                                .withName("id")
                                                .withLabel("id")
                                                .withDataFeature(outputID3).build()))
                .withView(
                        newTransferObjectViewBuilder()
                                .withName("outputView")
                                .withComponents(
                                        newGroupBuilder()
                                                .withName("g")
                                                .withComponents(
                                                        newDataFieldBuilder()
                                                                .withName("id")
                                                                .withDataFeature(outputID3).build()).build()))
                .build();

        Operation mappedOperation = newOperationBuilder().withName("op1")
                .withOutput(newParameterBuilder().withName("mappedOutputType").withTarget(mappedOutputType).withLower(0).withUpper(1).withTargetDefinedCRUD(true).build())
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .withBinding("op1")
                .build();
        Operation mappedDeletableUpdatableOperation = newOperationBuilder().withName("op2")
                .withOutput(newParameterBuilder().withName("mappedDeletableUpdatableOutputType").withTarget(mappedDeletableUpdatableOutputType).withLower(0).withUpper(1).withTargetDefinedCRUD(true).build())
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .withBinding("op2")
                .build();
        Operation unmappedOperation = newOperationBuilder().withName("op3")
                .withOutput(newParameterBuilder().withName("unmappedOutputType").withTarget(unmappedOutputType).withLower(0).withUpper(1).withTargetDefinedCRUD(true).build())
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .withBinding("op3")
                .build();

        final EntityType e1 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_1)
                .withCreateable(true)
                .withUpdateable(false)
                .withDeleteable(false)
                .withView(
                        newTransferObjectViewBuilder()
                                .withName("e1View")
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
                                                                .build(),
                                                        newOperationFormBuilder()
                                                                .withName("op3")
                                                                .withOperation("op3")
                                                                .withLabel("op3")
                                                                .build())
                                                .build()))
                .build();
        useEntityType(e1).withMappedEntity(e1).build();
        useEntityType(e1).withOperations(mappedOperation, mappedDeletableUpdatableOperation, unmappedOperation).build();

        Access access1 = newAccessBuilder().withName("e1")
                .withTarget(e1)
                .withLower(0)
                .withUpper(-1)
                .withTargetDefinedCRUD(true)
                .build();

        useActorType(actor).withAccesses(access1).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(actor, e1, mappedOutputType, mappedDeletableUpdatableOutputType, unmappedOutputType, str).build();

        esmModel.addContent(model);

        transform();

        final Optional<Application> application = allUi(Application.class).filter(a -> a.getName().equals(actor.getFQName()))
                .findAny();
        assertTrue(application.isPresent());
        final Optional<ClassType> uiE1 = application.get().getDataElements().stream().filter(e -> e instanceof ClassType)
                .map(e -> (ClassType) e).filter(c -> c.getName().equals(EsmUtils.getNamespaceElementFQName(e1))).findAny();
        assertTrue(uiE1.isPresent());

        final Optional<PageDefinition> e1op1OutputPage = application.get().getPages().stream()
                .filter(c -> c.getPageType().equals(PageType.OPERATION_OUTPUT) && c.getName().contains(e1.getName()) && c.getName().contains(mappedOperation.getName())).findAny();
        assertTrue(e1op1OutputPage.isPresent());
        assertTrue(e1op1OutputPage.get().getDataElement() instanceof OperationParameterType);
        assertTrue(e1op1OutputPage.get().getDataElement().eContainer().eContainer().equals(uiE1.get()));
        assertTrue(e1op1OutputPage.get().getPageActions().stream().anyMatch(action -> action instanceof RefreshAction));
        assertFalse(e1op1OutputPage.get().getPageActions().stream().anyMatch(action -> action instanceof DeleteAction));
        assertFalse(e1op1OutputPage.get().getPageActions().stream().anyMatch(action -> action instanceof EditAction));

        final Optional<PageDefinition> e1op1OutputUpdatePage = application.get().getPages().stream()
                .filter(c -> c.getPageType().equals(PageType.OPERATION_OUTPUT_UPDATE) && c.getName().contains(e1.getName()) && c.getName().contains(mappedOperation.getName())).findAny();
        assertFalse(e1op1OutputUpdatePage.isPresent());

        final Optional<PageDefinition> e1op2OutputPage = application.get().getPages().stream()
                .filter(c -> c.getPageType().equals(PageType.OPERATION_OUTPUT) && c.getName().contains(e1.getName()) && c.getName().contains(mappedDeletableUpdatableOperation.getName())).findAny();
        assertTrue(e1op2OutputPage.isPresent());
        assertTrue(e1op2OutputPage.get().getDataElement() instanceof OperationParameterType);
        assertTrue(e1op2OutputPage.get().getDataElement().eContainer().eContainer().equals(uiE1.get()));
        assertTrue(e1op2OutputPage.get().getPageActions().stream().anyMatch(action -> action instanceof RefreshAction));
        assertTrue(e1op2OutputPage.get().getPageActions().stream().anyMatch(action -> action instanceof DeleteAction));
        assertTrue(e1op2OutputPage.get().getPageActions().stream().anyMatch(action -> action instanceof EditAction));

        final Optional<PageDefinition> e1op2OutputUpdatePage = application.get().getPages().stream()
                .filter(c -> c.getPageType().equals(PageType.OPERATION_OUTPUT_UPDATE) && c.getName().contains(e1.getName()) && c.getName().contains(mappedDeletableUpdatableOperation.getName())).findAny();
        assertTrue(e1op2OutputUpdatePage.isPresent());
        assertTrue(e1op2OutputUpdatePage.get().getDataElement() instanceof OperationParameterType);
        assertTrue(e1op2OutputUpdatePage.get().getDataElement().eContainer().eContainer().equals(uiE1.get()));

        final Optional<PageDefinition> e1op3OutputPage = application.get().getPages().stream()
                .filter(c -> c.getPageType().equals(PageType.OPERATION_OUTPUT) && c.getName().contains(e1.getName()) && c.getName().contains(unmappedOperation.getName())).findAny();
        assertTrue(e1op3OutputPage.isPresent());
        assertTrue(e1op3OutputPage.get().getDataElement() instanceof OperationParameterType);
        assertTrue(e1op3OutputPage.get().getDataElement().eContainer().eContainer().equals(uiE1.get()));
        assertFalse(e1op3OutputPage.get().getPageActions().stream().anyMatch(action -> action instanceof RefreshAction));
        assertFalse(e1op3OutputPage.get().getPageActions().stream().anyMatch(action -> action instanceof DeleteAction));
        assertFalse(e1op3OutputPage.get().getPageActions().stream().anyMatch(action -> action instanceof EditAction));

        final Optional<PageDefinition> e1op3OutputUpdatePage = application.get().getPages().stream()
                .filter(c -> c.getPageType().equals(PageType.OPERATION_OUTPUT_UPDATE) && c.getName().contains(e1.getName()) && c.getName().contains(unmappedOperation.getName())).findAny();
        assertFalse(e1op3OutputUpdatePage.isPresent());
    }
    
    @Test
    void testCreatePageDefinitionFromReferenceTypedElement() throws Exception {
        testName = "CreatePageDefinitionFromReferenceTypedElement";
        
        StringType str = newStringTypeBuilder().withName("string").withMaxLength(8).build();
        
        final String MODEL_NAME = "Model";
        final String ENTITY_TYPE_NAME_1 = "E1";
        final String ENTITY_TYPE_NAME_2 = "E2";
        final String ENTITY_TYPE_NAME_3 = "E3";
        final String ENTITY_TYPE_NAME_4 = "E4";
        final String ENTITY_TYPE_NAME_5 = "E5";
        final String ENTITY_TYPE_NAME_6 = "E6";
        final String ACTOR_TYPE_NAME = "Actor";
        
        ActorType actor = newActorTypeBuilder()
                .withName(ACTOR_TYPE_NAME)
                .withRealm("sandbox")
                .build();
        
        final EntityType e1 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_1)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withAttributes(
                        newDataMemberBuilder().withName("id")
                            .withDataType(str)
                            .withMemberType(MemberType.STORED)
                            .build())
                .build();
        useEntityType(e1).withMappedEntity(e1).build();
        final EntityType e2 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_2)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withGeneralizations(newGeneralizationBuilder().withTarget(e1).build())
                .build();
        useEntityType(e2).withMappedEntity(e2).build();
        final EntityType e3 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_3)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withAttributes(
                        newDataMemberBuilder().withName("id")
                            .withDataType(str)
                            .withMemberType(MemberType.STORED)
                            .build())
                .build();
        useEntityType(e3).withMappedEntity(e3).build();
        
        final EntityType e4 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_4)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withAttributes(
                        newDataMemberBuilder().withName("id")
                            .withDataType(str)
                            .withMemberType(MemberType.STORED)
                            .build())
                .build();
        useEntityType(e4).withMappedEntity(e4).build();
        
        final EntityType e5 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_5)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withAttributes(
                        newDataMemberBuilder().withName("id")
                            .withDataType(str)
                            .withMemberType(MemberType.STORED)
                            .build())
                .build();
        useEntityType(e5).withMappedEntity(e5).build();
        
        final EntityType e6 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_6)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withAttributes(
                        newDataMemberBuilder().withName("id")
                            .withDataType(str)
                            .withMemberType(MemberType.STORED)
                            .build())
                .build();
        useEntityType(e6).withMappedEntity(e6).build();

        Access access1 = newAccessBuilder().withName("e2")
                .withTarget(e2)
                .withLower(0)
                .withUpper(-1)
                .withCreateable(true)
                .withTargetDefinedCRUD(false)
                .build();
        
        OneWayRelationMember relation1 = newOneWayRelationMemberBuilder()
                .withName("relation1")
                .withLower(0)
                .withUpper(-1)
                .withTarget(e3)
                .withMemberType(MemberType.STORED)
                .withRelationKind(RelationKind.ASSOCIATION)
                .withCreateable(true)
                .build();
        OneWayRelationMember relation2 = newOneWayRelationMemberBuilder()
                .withName("relation2")
                .withLower(0)
                .withUpper(-1)
                .withTarget(e4)
                .withMemberType(MemberType.STORED)
                .withRelationKind(RelationKind.COMPOSITION)
                .build();
        OneWayRelationMember relation3 = newOneWayRelationMemberBuilder()
                .withName("relation3")
                .withLower(0)
                .withUpper(-1)
                .withTarget(e5)
                .withMemberType(MemberType.DERIVED)
                .withRelationKind(RelationKind.ASSOCIATION)
                .withDeleteable(true)
                .withGetterExpression(MODEL_NAME + "::" + ENTITY_TYPE_NAME_5)
                .build();
        OneWayRelationMember relation4 = newOneWayRelationMemberBuilder()
                .withName("relation4")
                .withLower(0)
                .withUpper(1)
                .withTarget(e6)
                .withMemberType(MemberType.DERIVED)
                .withRelationKind(RelationKind.AGGREGATION)
                .withCreateable(true)
                .withUpdateable(true)
                .withGetterExpression(MODEL_NAME + "::" + ENTITY_TYPE_NAME_6)
                .build();
        useEntityType(e1).withRelations(relation1, relation2, relation3).build();
        useEntityType(e2).withRelations(relation4).build();

        useActorType(actor).withAccesses(access1).build();
       
        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(actor, e1, e2, e3, e4, e5, e6, str).build();
        SimpleOrderModel.addUiElementsToTransferObjects(model);
        
        esmModel.addContent(model);

        transform();
        
        final Optional<Application> application = allUi(Application.class).filter(a -> a.getName().equals(actor.getFQName()))
                .findAny();
        assertTrue(application.isPresent());
        final Optional<ClassType> uiE1 = application.get().getDataElements().stream().filter(e -> e instanceof ClassType)
                .map(e -> (ClassType) e).filter(c -> c.getName().equals(EsmUtils.getNamespaceElementFQName(e1))).findAny();
        assertFalse(uiE1.isPresent());
        final Optional<ClassType> uiE2 = application.get().getDataElements().stream().filter(e -> e instanceof ClassType)
                .map(e -> (ClassType) e).filter(c -> c.getName().equals(EsmUtils.getNamespaceElementFQName(e2))).findAny();
        assertTrue(uiE2.isPresent());
        final Optional<ClassType> uiE3 = application.get().getDataElements().stream().filter(e -> e instanceof ClassType)
                .map(e -> (ClassType) e).filter(c -> c.getName().equals(EsmUtils.getNamespaceElementFQName(e3))).findAny();
        assertTrue(uiE3.isPresent());
        final Optional<ClassType> uiE4 = application.get().getDataElements().stream().filter(e -> e instanceof ClassType)
                .map(e -> (ClassType) e).filter(c -> c.getName().equals(EsmUtils.getNamespaceElementFQName(e4))).findAny();
        assertTrue(uiE4.isPresent());
        final Optional<ClassType> uiE5 = application.get().getDataElements().stream().filter(e -> e instanceof ClassType)
                .map(e -> (ClassType) e).filter(c -> c.getName().equals(EsmUtils.getNamespaceElementFQName(e5))).findAny();
        assertTrue(uiE5.isPresent());
        final Optional<ClassType> uiE6 = application.get().getDataElements().stream().filter(e -> e instanceof ClassType)
                .map(e -> (ClassType) e).filter(c -> c.getName().equals(EsmUtils.getNamespaceElementFQName(e6))).findAny();
        assertTrue(uiE6.isPresent());
        
        //exposed stored creatable association: view, create, table
        final Optional<PageDefinition> rel1Page = application.get().getPages().stream()
                .filter(c -> c.getPageType().equals(PageType.VIEW) && c.getName().equals(EsmUtils.getNamespaceElementFQName(e2) + "." + relation1.getName() + "#View")).findAny();
        assertTrue(rel1Page.isPresent());
        assertTrue(uiE2.get().getRelations().contains(rel1Page.get().getDataElement()) && rel1Page.get().getDataElement().getName().equals(relation1.getName()));
        
        final Optional<PageDefinition> rel1PageCreate = application.get().getPages().stream()
                .filter(c -> c.getPageType().equals(PageType.CREATE) && c.getName().equals(EsmUtils.getNamespaceElementFQName(e2) + "." + relation1.getName() + "#Create")).findAny();
        assertTrue(rel1PageCreate.isPresent());
        assertTrue(uiE2.get().getRelations().contains(rel1PageCreate.get().getDataElement()) && rel1PageCreate.get().getDataElement().getName().equals(relation1.getName()));
        
        final Optional<PageDefinition> rel1PageUpdate = application.get().getPages().stream()
                .filter(c -> c.getPageType().equals(PageType.UPDATE) && c.getName().equals(EsmUtils.getNamespaceElementFQName(e2) + "." + relation1.getName() + "#Edit")).findAny();
        assertFalse(rel1PageUpdate.isPresent());

      //exposed stored composition: view
        final Optional<PageDefinition> rel2Page = application.get().getPages().stream()
                .filter(c -> c.getPageType().equals(PageType.VIEW) && c.getName().equals(EsmUtils.getNamespaceElementFQName(e2) + "." + relation2.getName() + "#View")).findAny();
        assertTrue(rel2Page.isPresent());
        assertTrue(uiE2.get().getRelations().contains(rel2Page.get().getDataElement()) && rel2Page.get().getDataElement().getName().equals(relation2.getName()));
        
        final Optional<PageDefinition> rel2PageCreate = application.get().getPages().stream()
                .filter(c -> c.getPageType().equals(PageType.CREATE) && c.getName().equals(EsmUtils.getNamespaceElementFQName(e2) + "." + relation2.getName() + "#Create")).findAny();
        assertFalse(rel2PageCreate.isPresent());
        
        final Optional<PageDefinition> rel2PageUpdate = application.get().getPages().stream()
                .filter(c -> c.getPageType().equals(PageType.UPDATE) && c.getName().equals(EsmUtils.getNamespaceElementFQName(e2) + "." + relation2.getName() + "#Edit")).findAny();
        assertFalse(rel2PageUpdate.isPresent());
        
        final Optional<PageDefinition> rel2PageTable = application.get().getPages().stream()
                .filter(c -> c.getPageType().equals(PageType.TABLE) && c.getName().equals(EsmUtils.getNamespaceElementFQName(e2) + "." + relation2.getName() + "#Table")).findAny();
        assertFalse(rel2PageTable.isPresent());
        
        //exposed derived deletable aggregation: view
        final Optional<PageDefinition> rel3Page = application.get().getPages().stream()
                .filter(c -> c.getPageType().equals(PageType.VIEW) && c.getName().equals(EsmUtils.getNamespaceElementFQName(e2) + "." + relation3.getName() + "#View")).findAny();
        assertTrue(rel3Page.isPresent());
        assertTrue(uiE2.get().getRelations().contains(rel3Page.get().getDataElement()) && rel3Page.get().getDataElement().getName().equals(relation3.getName()));
        
        final Optional<PageDefinition> rel3PageCreate = application.get().getPages().stream()
                .filter(c -> c.getPageType().equals(PageType.CREATE) && c.getName().equals(EsmUtils.getNamespaceElementFQName(e2) + "." + relation3.getName() + "#Create")).findAny();
        assertFalse(rel3PageCreate.isPresent());
        
        final Optional<PageDefinition> rel3PageUpdate = application.get().getPages().stream()
                .filter(c -> c.getPageType().equals(PageType.UPDATE) && c.getName().equals(EsmUtils.getNamespaceElementFQName(e2) + "." + relation3.getName() + "#Edit")).findAny();
        assertFalse(rel3PageUpdate.isPresent());
        
        //exposed derived updateable association: view, create, update, table
        final Optional<PageDefinition> rel4Page = application.get().getPages().stream()
                .filter(c -> c.getPageType().equals(PageType.VIEW) && c.getName().equals(EsmUtils.getNamespaceElementFQName(e2) + "." + relation4.getName() + "#View")).findAny();
        assertTrue(rel4Page.isPresent());
        assertTrue(uiE2.get().getRelations().contains(rel4Page.get().getDataElement()) && rel4Page.get().getDataElement().getName().equals(relation4.getName()));
        
        final Optional<PageDefinition> rel4PageCreate = application.get().getPages().stream()
                .filter(c -> c.getPageType().equals(PageType.CREATE) && c.getName().equals(EsmUtils.getNamespaceElementFQName(e2) + "." + relation4.getName() + "#Create")).findAny();
        assertFalse(rel4PageCreate.isPresent());
        
        final Optional<PageDefinition> rel4PageUpdate = application.get().getPages().stream()
                .filter(c -> c.getPageType().equals(PageType.UPDATE) && c.getName().equals(EsmUtils.getNamespaceElementFQName(e2) + "." + relation4.getName() + "#Edit")).findAny();
        assertTrue(rel4PageUpdate.isPresent());
        assertTrue(uiE2.get().getRelations().contains(rel4PageUpdate.get().getDataElement()) && rel4PageUpdate.get().getDataElement().getName().equals(relation4.getName()));
        
        final Optional<PageDefinition> rel4PageTable = application.get().getPages().stream()
                .filter(c -> c.getPageType().equals(PageType.TABLE) && c.getName().equals(EsmUtils.getNamespaceElementFQName(e2) + "." + relation4.getName() + "#Table")).findAny();
        assertFalse(rel4PageTable.isPresent());
    }

    @Test
    void testPageMask() throws Exception {
        testName = "testPageMask";

        StringType str = newStringTypeBuilder().withName("string").withMaxLength(8).build();

        final String MODEL_NAME = "Model";
        final String ENTITY_TYPE_NAME_1 = "E1";
        final String ENTITY_TYPE_NAME_2 = "E2";
        final String ENTITY_TYPE_NAME_3 = "E3";
        final String ACTOR_TYPE_NAME = "Actor";

        ActorType actor = newActorTypeBuilder()
                .withName(ACTOR_TYPE_NAME)
                .withRealm("sandbox")
                .build();

        final EntityType e1 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_1)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withAttributes(
                        newDataMemberBuilder().withName("atr1")
                                .withDataType(str)
                                .withMemberType(MemberType.STORED)
                                .build(),
                        newDataMemberBuilder().withName("atr2")
                                .withDataType(str)
                                .withMemberType(MemberType.STORED)
                                .build()
                )
                .build();
        useEntityType(e1).withMappedEntity(e1).build();
        final EntityType e2 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_2)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withAttributes(
                        newDataMemberBuilder().withName("atr3")
                                .withDataType(str)
                                .withMemberType(MemberType.STORED)
                                .build(),
                        newDataMemberBuilder().withName("atr4")
                                .withDataType(str)
                                .withMemberType(MemberType.STORED)
                                .build(),
                        newDataMemberBuilder().withName("atr5")
                                .withDataType(str)
                                .withMemberType(MemberType.STORED)
                                .build()
                )
                .build();
        useEntityType(e2).withMappedEntity(e2).build();

        final EntityType e3 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_3)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withGeneralizations(newGeneralizationBuilder().withTarget(e1).build())
                .build();
        useEntityType(e3).withMappedEntity(e3).build();

        Access access1 = newAccessBuilder()
                .withName("e3")
                .withTarget(e3)
                .withLower(0)
                .withUpper(-1)
                .build();

        OneWayRelationMember relation1 = newOneWayRelationMemberBuilder()
                .withName("relation1")
                .withLower(0)
                .withUpper(-1)
                .withTarget(e2)
                .withMemberType(MemberType.STORED)
                .withRelationKind(RelationKind.ASSOCIATION)
                .build();
        OneWayRelationMember relation2 = newOneWayRelationMemberBuilder()
                .withName("relation2")
                .withLower(0)
                .withUpper(-1)
                .withTarget(e2)
                .withMemberType(MemberType.STORED)
                .withRelationKind(RelationKind.COMPOSITION)
                .build();
        OneWayRelationMember relation3 = newOneWayRelationMemberBuilder()
                .withName("relation3")
                .withLower(0)
                .withUpper(1)
                .withTarget(e2)
                .withMemberType(MemberType.STORED)
                .withRelationKind(RelationKind.COMPOSITION)
                .build();
        useEntityType(e1).withRelations(relation1, relation2, relation3).build();

        useActorType(actor).withAccesses(access1).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(actor, e1, e2, e3, str).build();
        SimpleOrderModel.addUiElementsToTransferObjects(model);

        esmModel.addContent(model);

        transform();

        final Optional<Application> application = allUi(Application.class).filter(a -> a.getName().equals(actor.getFQName()))
                .findAny();
        assertTrue(application.isPresent());
        final Optional<ClassType> uiE1 = application.get().getDataElements().stream().filter(e -> e instanceof ClassType)
                .map(e -> (ClassType) e).filter(c -> c.getName().equals(EsmUtils.getNamespaceElementFQName(e1))).findAny();
        assertFalse(uiE1.isPresent());
        final Optional<ClassType> uiE2 = application.get().getDataElements().stream().filter(e -> e instanceof ClassType)
                .map(e -> (ClassType) e).filter(c -> c.getName().equals(EsmUtils.getNamespaceElementFQName(e2))).findAny();
        assertTrue(uiE2.isPresent());
        final Optional<ClassType> uiE3 = application.get().getDataElements().stream().filter(e -> e instanceof ClassType)
                .map(e -> (ClassType) e).filter(c -> c.getName().equals(EsmUtils.getNamespaceElementFQName(e3))).findAny();
        assertTrue(uiE3.isPresent());

        //exposed access: view, table
        final Optional<PageDefinition> access1PageTable = application.get().getPages().stream()
                .filter(c -> c.getPageType().equals(PageType.TABLE) && c.getName().equals(EsmUtils.getNamespaceElementFQName(actor) + "." + access1.getName() + "#Table")).findAny();
        assertTrue(access1PageTable.isPresent());
        assertEquals("{atr1,atr2}", ((Table) access1PageTable.get().getContainers().get(0).getTables().get(0)).getFormattedMask());

        final Optional<PageDefinition> access1PageView = application.get().getPages().stream()
                .filter(c -> c.getPageType().equals(PageType.VIEW) && c.getName().equals(EsmUtils.getNamespaceElementFQName(actor) + "." + access1.getName() + "#View")).findAny();
        assertTrue(access1PageView.isPresent());
        assertEquals("{atr1,atr2,relation2{atr3,atr4,atr5},relation3{atr3,atr4,atr5}}", access1PageView.get().getFormattedMask());

        //exposed stored association: view, table
        final Optional<PageDefinition> rel1PageTable = application.get().getPages().stream()
                .filter(c -> c.getPageType().equals(PageType.TABLE) && c.getName().equals(EsmUtils.getNamespaceElementFQName(e3) + "." + relation1.getName() + "#Table")).findAny();
        assertTrue(rel1PageTable.isPresent());
        assertEquals("{atr3,atr4,atr5}", ((Table) rel1PageTable.get().getContainers().get(0).getTables().get(0)).getFormattedMask());

        final Optional<PageDefinition> rel1PageView = application.get().getPages().stream()
                .filter(c -> c.getPageType().equals(PageType.VIEW) && c.getName().equals(EsmUtils.getNamespaceElementFQName(e3) + "." + relation1.getName() + "#View")).findAny();
        assertTrue(rel1PageView.isPresent());
        assertEquals("{atr3,atr4,atr5}", rel1PageView.get().getFormattedMask());

        //exposed stored compositions: view
        final Optional<PageDefinition> rel2PageView = application.get().getPages().stream()
                .filter(c -> c.getPageType().equals(PageType.VIEW) && c.getName().equals(EsmUtils.getNamespaceElementFQName(e3) + "." + relation2.getName() + "#View")).findAny();
        assertTrue(rel2PageView.isPresent());
        assertEquals("{atr3,atr4,atr5}", rel2PageView.get().getFormattedMask());

        final Optional<PageDefinition> rel3PageView = application.get().getPages().stream()
                .filter(c -> c.getPageType().equals(PageType.VIEW) && c.getName().equals(EsmUtils.getNamespaceElementFQName(e3) + "." + relation3.getName() + "#View")).findAny();
        assertTrue(rel3PageView.isPresent());
        assertEquals("{atr3,atr4,atr5}", rel3PageView.get().getFormattedMask());
    }

    @Test
    void testRangeMask() throws Exception {
        testName = "testRangeMask";

        StringType str = newStringTypeBuilder().withName("string").withMaxLength(8).build();

        final String MODEL_NAME = "Model";
        final String ENTITY_TYPE_NAME_1 = "A";
        final String ENTITY_TYPE_NAME_2 = "B";
        final String ENTITY_TYPE_NAME_3 = "C";
        final String ENTITY_TYPE_NAME_4 = "D";
        final String ENTITY_TYPE_NAME_5 = "E";
        final String ENTITY_TYPE_NAME_6 = "F";
        final String ENTITY_TYPE_NAME_7 = "G";
        final String TRANSFER_TYPE_NAME_1 = "transferA";
        final String TRANSFER_TYPE_NAME_2 = "transferB";
        final String TRANSFER_TYPE_NAME_3 = "transferC";
        final String TRANSFER_TYPE_NAME_4 = "transferD";
        final String TRANSFER_TYPE_NAME_5 = "transferE";
        final String TRANSFER_TYPE_NAME_6 = "transferF";
        final String TRANSFER_TYPE_NAME_7 = "transferG";
        final String ACTOR_TYPE_NAME = "Actor";

        ActorType actor = newActorTypeBuilder()
                .withName(ACTOR_TYPE_NAME)
                .withRealm("sandbox")
                .build();

        DataMember storedA = newDataMemberBuilder().withName("atr").withDataType(str).withMemberType(MemberType.STORED).build();
        DataMember storedAmapping = newDataMemberBuilder().withName("atr").withDataType(str).withMemberType(MemberType.MAPPED)
                .withBinding(storedA).build();
        final EntityType entityA = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_1)
                .withCreateable(true)
                .withUpdateable(true)
                .withDeleteable(true)
                .withAttributes(storedA)
                .build();
        useEntityType(entityA).withMappedEntity(entityA).build();

        final TransferObjectType transferObjA = newTransferObjectTypeBuilder()
                .withName(TRANSFER_TYPE_NAME_1)
                .withCreateable(true)
                .withUpdateable(true)
                .withDeleteable(true)
                .build();
        useTransferObjectType(transferObjA).withMappedEntity(entityA)
                .withAttributes(storedAmapping).build();

        DataMember storedB = newDataMemberBuilder().withName("atr").withDataType(str).withMemberType(MemberType.STORED).build();
        DataMember storedBmapping = newDataMemberBuilder().withName("atr").withDataType(str).withMemberType(MemberType.MAPPED)
                .withBinding(storedB).build();
        final EntityType entityB = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_2)
                .withCreateable(true)
                .withUpdateable(true)
                .withDeleteable(true)
                .withAttributes(storedB)
                .build();
        useEntityType(entityB).withMappedEntity(entityB).build();

        final TransferObjectType transferObjB = newTransferObjectTypeBuilder()
                .withName(TRANSFER_TYPE_NAME_2)
                .withCreateable(true)
                .withUpdateable(true)
                .withDeleteable(true)
                .build();
        useTransferObjectType(transferObjB).withMappedEntity(entityB)
                .withAttributes(storedBmapping).build();

        DataMember storedC = newDataMemberBuilder().withName("atr").withDataType(str).withMemberType(MemberType.STORED).build();
        DataMember storedCmapping = newDataMemberBuilder().withName("atr").withDataType(str).withMemberType(MemberType.MAPPED)
                .withBinding(storedC).build();
        final EntityType entityC = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_3)
                .withCreateable(true)
                .withUpdateable(true)
                .withDeleteable(true)
                .withAttributes(storedC)
                .build();
        useEntityType(entityC).withMappedEntity(entityC).build();

        final TransferObjectType transferObjC = newTransferObjectTypeBuilder()
                .withName(TRANSFER_TYPE_NAME_3)
                .withCreateable(true)
                .withUpdateable(true)
                .withDeleteable(true)
                .build();
        useTransferObjectType(transferObjC).withMappedEntity(entityC)
                .withAttributes(storedCmapping).build();

        DataMember storedD = newDataMemberBuilder().withName("atr").withDataType(str).withMemberType(MemberType.STORED).withRequired(true).build();
        DataMember storedDmapping = newDataMemberBuilder().withName("atr").withDataType(str).withMemberType(MemberType.MAPPED).withRequired(true)
                .withBinding(storedD).build();
        final EntityType entityD = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_4)
                .withCreateable(true)
                .withUpdateable(true)
                .withDeleteable(true)
                .withAttributes(storedD)
                .build();
        useEntityType(entityD).withMappedEntity(entityD).build();

        final TransferObjectType transferObjD = newTransferObjectTypeBuilder()
                .withName(TRANSFER_TYPE_NAME_4)
                .withCreateable(true)
                .withUpdateable(true)
                .withDeleteable(true)
                .build();
        useTransferObjectType(transferObjD).withMappedEntity(entityD)
                .withAttributes(storedDmapping).build();

        DataMember storedE = newDataMemberBuilder().withName("atr").withDataType(str).withMemberType(MemberType.STORED).withRequired(true).build();
        DataMember storedEmapping = newDataMemberBuilder().withName("atr").withDataType(str).withMemberType(MemberType.MAPPED).withRequired(true)
                .withBinding(storedE).build();
        final EntityType entityE = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_5)
                .withCreateable(true)
                .withUpdateable(true)
                .withDeleteable(true)
                .withAttributes(storedE)
                .build();
        useEntityType(entityE).withMappedEntity(entityE).build();

        final TransferObjectType transferObjE = newTransferObjectTypeBuilder()
                .withName(TRANSFER_TYPE_NAME_5)
                .withCreateable(true)
                .withUpdateable(true)
                .withDeleteable(true)
                .build();
        useTransferObjectType(transferObjE).withMappedEntity(entityE)
                .withAttributes(storedEmapping).build();

        DataMember storedF = newDataMemberBuilder().withName("atr").withDataType(str).withMemberType(MemberType.STORED).build();
        DataMember storedFmapping = newDataMemberBuilder().withName("atr").withDataType(str).withMemberType(MemberType.MAPPED)
                .withBinding(storedF).build();
        final EntityType entityF = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_6)
                .withCreateable(true)
                .withUpdateable(true)
                .withDeleteable(true)
                .withAttributes(storedF)
                .build();
        useEntityType(entityF).withMappedEntity(entityF).build();

        final TransferObjectType transferObjF = newTransferObjectTypeBuilder()
                .withName(TRANSFER_TYPE_NAME_6)
                .withCreateable(true)
                .withUpdateable(true)
                .withDeleteable(true)
                .build();
        useTransferObjectType(transferObjF).withMappedEntity(entityF)
                .withAttributes(storedFmapping).build();

        DataMember storedG = newDataMemberBuilder().withName("atr").withDataType(str).withMemberType(MemberType.STORED).withRequired(true).build();
        DataMember storedGmapping = newDataMemberBuilder().withName("atr").withDataType(str).withMemberType(MemberType.MAPPED).withRequired(true)
                .withBinding(storedG).build();
        final EntityType entityG = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_7)
                .withCreateable(true)
                .withUpdateable(true)
                .withDeleteable(true)
                .withAttributes(storedG)
                .build();
        useEntityType(entityG).withMappedEntity(entityG).build();

        final TransferObjectType transferObjG = newTransferObjectTypeBuilder()
                .withName(TRANSFER_TYPE_NAME_7)
                .withCreateable(true)
                .withUpdateable(true)
                .withDeleteable(true)
                .build();
        useTransferObjectType(transferObjG).withMappedEntity(entityG)
                .withAttributes(storedGmapping).build();

        Access access = newAccessBuilder()
                .withName("relationA")
                .withTarget(transferObjA)
                .withLower(0)
                .withUpper(-1)
                .withTargetDefinedCRUD(true)
                .build();

        OneWayRelationMember relationB = newOneWayRelationMemberBuilder()
                .withName("relationB")
                .withLower(1)
                .withUpper(1)
                .withTarget(entityB)
                .withMemberType(MemberType.STORED)
                .withRelationKind(RelationKind.ASSOCIATION)
                .withTargetDefinedCRUD(true)
                .build();
        OneWayRelationMember transferRelationB = newOneWayRelationMemberBuilder()
                .withName("transferRelationB")
                .withLower(1)
                .withUpper(1)
                .withTarget(transferObjB)
                .withMemberType(MemberType.MAPPED)
                .withRelationKind(RelationKind.AGGREGATION)
                .withTargetDefinedCRUD(true)
                .withBinding(relationB)
                .build();

        OneWayRelationMember relationE = newOneWayRelationMemberBuilder()
                .withName("relationE")
                .withLower(1)
                .withUpper(1)
                .withTarget(entityE)
                .withMemberType(MemberType.STORED)
                .withRelationKind(RelationKind.COMPOSITION)
                .withTargetDefinedCRUD(true)
                .build();
        OneWayRelationMember transferRelationE = newOneWayRelationMemberBuilder()
                .withName("transferRelationE")
                .withLower(1)
                .withUpper(1)
                .withTarget(transferObjE)
                .withMemberType(MemberType.MAPPED)
                .withRelationKind(RelationKind.AGGREGATION)
                .withTargetDefinedCRUD(true)
                .withBinding(relationE)
                .build();
        useEntityType(entityA).withRelations(relationB, relationE).build();
        useTransferObjectType(transferObjA).withRelations(transferRelationB, transferRelationE).build();

        OneWayRelationMember relationC = newOneWayRelationMemberBuilder()
                .withName("relationC")
                .withLower(1)
                .withUpper(1)
                .withTarget(entityC)
                .withMemberType(MemberType.STORED)
                .withRelationKind(RelationKind.ASSOCIATION)
                .withTargetDefinedCRUD(true)
                .build();
        OneWayRelationMember transferRelationC = newOneWayRelationMemberBuilder()
                .withName("transferRelationC")
                .withLower(1)
                .withUpper(1)
                .withTarget(transferObjC)
                .withMemberType(MemberType.MAPPED)
                .withRelationKind(RelationKind.AGGREGATION)
                .withTargetDefinedCRUD(true)
                .withBinding(relationC)
                .build();
        useEntityType(entityB).withRelations(relationC).build();
        useTransferObjectType(transferObjB).withRelations(transferRelationC).build();

        OneWayRelationMember relationD = newOneWayRelationMemberBuilder()
                .withName("relationD")
                .withLower(1)
                .withUpper(1)
                .withTarget(entityD)
                .withMemberType(MemberType.STORED)
                .withRelationKind(RelationKind.COMPOSITION)
                .withTargetDefinedCRUD(true)
                .build();
        OneWayRelationMember transferRelationD = newOneWayRelationMemberBuilder()
                .withName("transferRelationD")
                .withLower(1)
                .withUpper(1)
                .withTarget(transferObjD)
                .withMemberType(MemberType.MAPPED)
                .withRelationKind(RelationKind.AGGREGATION)
                .withTargetDefinedCRUD(true)
                .withBinding(relationD)
                .build();
        useEntityType(entityC).withRelations(relationD).build();
        useTransferObjectType(transferObjC).withRelations(transferRelationD).build();

        OneWayRelationMember relationF = newOneWayRelationMemberBuilder()
                .withName("relationF")
                .withLower(1)
                .withUpper(1)
                .withTarget(entityF)
                .withMemberType(MemberType.STORED)
                .withRelationKind(RelationKind.COMPOSITION)
                .withTargetDefinedCRUD(true)
                .build();
        OneWayRelationMember transferRelationF = newOneWayRelationMemberBuilder()
                .withName("transferRelationF")
                .withLower(1)
                .withUpper(1)
                .withTarget(transferObjF)
                .withMemberType(MemberType.MAPPED)
                .withRelationKind(RelationKind.AGGREGATION)
                .withTargetDefinedCRUD(true)
                .withBinding(relationF)
                .build();
        useEntityType(entityE).withRelations(relationF).build();
        useTransferObjectType(transferObjE).withRelations(transferRelationF).build();

        OneWayRelationMember relationG = newOneWayRelationMemberBuilder()
                .withName("relationG")
                .withLower(1)
                .withUpper(1)
                .withTarget(entityG)
                .withMemberType(MemberType.STORED)
                .withRelationKind(RelationKind.COMPOSITION)
                .withTargetDefinedCRUD(true)
                .build();
        OneWayRelationMember transferRelationG = newOneWayRelationMemberBuilder()
                .withName("transferRelationG")
                .withLower(1)
                .withUpper(1)
                .withTarget(transferObjG)
                .withMemberType(MemberType.MAPPED)
                .withRelationKind(RelationKind.AGGREGATION)
                .withTargetDefinedCRUD(true)
                .withBinding(relationG)
                .build();
        useEntityType(entityF).withRelations(relationG).build();
        useTransferObjectType(transferObjF).withRelations(transferRelationG).build();

        useActorType(actor).withAccesses(access).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(actor,
                        entityA, transferObjA, entityB, transferObjB,
                        entityC, transferObjC, entityD, transferObjD,
                        entityE, transferObjE, entityF, transferObjF,
                        entityG, transferObjG,
                        str
                ).build();
        SimpleOrderModel.addUiElementsToTransferObjects(model);

        esmModel.addContent(model);

        transform();

        final Optional<Application> application = allUi(Application.class).filter(a -> a.getName().equals(actor.getFQName()))
                .findAny();
        assertTrue(application.isPresent());

        // B relation
        final Optional<RelationType> uiRelationB = allUi(RelationType.class).filter(r -> r.getName().equals(transferRelationB.getName())).findAny();
        assertTrue(uiRelationB.isPresent());
        final Optional<Link> uiLinkB = allUi(Link.class)
                .filter(a -> a.getName().equals(transferRelationB.getName()) && a.getPageDefinition().getIsPageTypeCreate() && a.getRelationType().equals(uiRelationB.get()))
                .findAny();
        assertTrue(uiLinkB.isPresent());
        assertEquals("{atr,transferRelationC{}}", uiLinkB.get().getFormattedMaskForRange());

        // E relation
        final Optional<RelationType> uiRelationE = allUi(RelationType.class).filter(r -> r.getName().equals(transferRelationE.getName())).findAny();
        assertTrue(uiRelationE.isPresent());
        final Optional<Link> uiLinkE = allUi(Link.class)
                .filter(a -> a.getName().equals(transferRelationE.getName()) && a.getPageDefinition().getIsPageTypeCreate() && a.getRelationType().equals(uiRelationE.get()))
                .findAny();
        assertTrue(uiLinkE.isPresent());
        assertEquals("{atr,transferRelationF{transferRelationG{atr}}}", uiLinkE.get().getFormattedMaskForRange());

        // C relation
        final Optional<RelationType> uiRelationC = allUi(RelationType.class).filter(r -> r.getName().equals(transferRelationC.getName())).findAny();
        assertTrue(uiRelationC.isPresent());
        final Optional<Link> uiLinkC = allUi(Link.class)
                .filter(a -> a.getName().equals(transferRelationC.getName()) && a.getPageDefinition().getIsPageTypeUpdate() && a.getRelationType().equals(uiRelationC.get()))
                .findAny();
        assertTrue(uiLinkC.isPresent());
        assertEquals("{atr,transferRelationD{atr}}", uiLinkC.get().getFormattedMaskForRange());

        // D relation
        final Optional<RelationType> uiRelationD = allUi(RelationType.class).filter(r -> r.getName().equals(transferRelationD.getName())).findAny();
        assertTrue(uiRelationD.isPresent());
        final Optional<Link> uiLinkD = allUi(Link.class)
                .filter(a -> a.getName().equals(transferRelationD.getName()) && a.getPageDefinition().getIsPageTypeUpdate() && a.getRelationType().equals(uiRelationD.get()))
                .findAny();
        assertTrue(uiLinkD.isPresent());
        assertEquals("{atr}", uiLinkD.get().getFormattedMaskForRange());

        // F relation
        final Optional<RelationType> uiRelationF = allUi(RelationType.class).filter(r -> r.getName().equals(transferRelationF.getName())).findAny();
        assertTrue(uiRelationF.isPresent());
        final Optional<Link> uiLinkF = allUi(Link.class)
                .filter(a -> a.getName().equals(transferRelationF.getName()) && a.getPageDefinition().getIsPageTypeUpdate() && a.getRelationType().equals(uiRelationF.get()))
                .findAny();
        assertTrue(uiLinkF.isPresent());
        assertEquals("{atr,transferRelationG{atr}}", uiLinkF.get().getFormattedMaskForRange());

        // G relation
        final Optional<RelationType> uiRelationG = allUi(RelationType.class).filter(r -> r.getName().equals(transferRelationG.getName())).findAny();
        assertTrue(uiRelationG.isPresent());
        final Optional<Link> uiLinkG = allUi(Link.class)
                .filter(a -> a.getName().equals(transferRelationG.getName()) && a.getPageDefinition().getIsPageTypeUpdate() && a.getRelationType().equals(uiRelationG.get()))
                .findAny();
        assertTrue(uiLinkG.isPresent());
        assertEquals("{atr}", uiLinkG.get().getFormattedMaskForRange());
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
