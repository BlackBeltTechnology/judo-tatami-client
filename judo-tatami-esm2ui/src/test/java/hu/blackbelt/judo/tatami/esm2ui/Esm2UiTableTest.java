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
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectTable;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;
import hu.blackbelt.judo.meta.ui.*;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import lombok.extern.slf4j.Slf4j;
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
import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.calculateEsmValidationScriptURI;
import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.validateEsm;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.SaveArguments.esmSaveArgumentsBuilder;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.buildEsmModel;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newStringTypeBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.*;
import static hu.blackbelt.judo.meta.ui.runtime.UiEpsilonValidator.calculateUiValidationScriptURI;
import static hu.blackbelt.judo.meta.ui.runtime.UiEpsilonValidator.validateUi;
import static hu.blackbelt.judo.meta.ui.runtime.UiModel.SaveArguments.uiSaveArgumentsBuilder;
import static hu.blackbelt.judo.meta.ui.runtime.UiModel.buildUiModel;
import static hu.blackbelt.judo.tatami.esm2ui.Esm2Ui.executeEsm2UiTransformation;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Slf4j
public class Esm2UiTableTest {
    private final String TEST_SOURCE_MODEL_NAME = "urn:test.judo-meta-esm";
    private final String TEST = "Model";
    private final String TARGET_TEST_CLASSES = "target/test-classes";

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
    void testSmallTables() throws Exception {
        testName = "SmallTables";

        final String MODEL_NAME = "Model";
        final String ENTITY_TYPE_NAME_1 = "E1";
        final String ENTITY_TYPE_NAME_2 = "E2";
        final String ACTOR_TYPE_NAME = "Actor";

        StringType string = newStringTypeBuilder().withName("string")
                .withMaxLength(256)
                .build();

        DataMember emailAttribute = newDataMemberBuilder()
                .withName("email")
                .withMemberType(MemberType.STORED)
                .withDataType(string)
                .build();
        emailAttribute.setBinding(emailAttribute);

        ActorType actor = newActorTypeBuilder()
                .withName(ACTOR_TYPE_NAME)
                .withRealm("sandbox")
                .build();

        final EntityType e1 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_1)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .build();
        e1.setMappedEntity(e1);

        final EntityType e2 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_2)
                .withAttributes(emailAttribute)
                .withTable(
                        newTransferObjectTableBuilder()
                                .withName("e2Table")
                                .withRowsPerPage(32)
                                .withColumns(
                                        newDataColumnBuilder()
                                                .withName("email")
                                                .withLabel("email")
                                                .withDataFeature(emailAttribute)
                                                .build()
                                )
                )
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .build();
        e2.setMappedEntity(e2);

        OneWayRelationMember relation = newOneWayRelationMemberBuilder()
                .withName("e2s")
                .withTarget(e2)
                .withLower(0)
                .withUpper(-1)
                .withMemberType(MemberType.STORED)
                .withRelationKind(RelationKind.AGGREGATION)
                .build();
        relation.setBinding(relation);

        useEntityType(e1).withRelations(relation).build();

        Access access1 = newAccessBuilder().withName("e1")
                .withTarget(e1)
                .withLower(0)
                .withUpper(-1)
                .withCreateable(true)
                .withTargetDefinedCRUD(false)
                .build();
        
        Access access2 = newAccessBuilder().withName("e2")
                .withTarget(e2)
                .withLower(0)
                .withUpper(-1)
                .withCreateable(true)
                .withTargetDefinedCRUD(false)
                .build();

        useActorType(actor).withAccesses(access1, access2).build();

        TabularReferenceField tabular1 = newTabularReferenceFieldBuilder()
                .withName("TestTable")
                .withLabel("E2s Table")
                .withSmallTable(true)
                .withTargetDefinedTabular(false)
                .withRowsPerPage(25)
                .withRelationFeature(relation)
                .withColumns(
                        newDataColumnBuilder()
                                .withName(emailAttribute.getName())
                                .withLabel(emailAttribute.getName())
                                .withDataFeature(emailAttribute)
                                .build()
                )
                .build();

        TransferObjectView viewForE1 = newTransferObjectViewBuilder()
                .withName("viewForE1")
                .withComponents(
                        tabular1
                )
                .build();


        useEntityType(e1).withView(viewForE1).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(actor, e1, e2, string).build();

        esmModel.addContent(model);

        transform();

        final Optional<Application> application = allUi(Application.class).filter(a -> a.getName().equals(actor.getFQName()))
                .findAny();

        assertTrue(application.isPresent());

        final Optional<ClassType> uiE1 = application.get().getDataElements().stream().filter(e -> e instanceof ClassType && e.getName().equals(e1.getFQName()))
                .map(e -> (ClassType) e).findAny();
        assertTrue(uiE1.isPresent());

        final Optional<PageDefinition> e1ViewPage = application.get().getPages().stream()
                .filter(p -> p.getPageType().equals(PageType.VIEW) && p.getDataElement().getName().equals(access1.getName())).findAny();
        assertTrue(e1ViewPage.isPresent());

        final Optional<PageContainer> defaultContainer1 = e1ViewPage.get().getContainers().stream().filter(c -> c.getName().equals("default")).findAny();
        assertTrue(defaultContainer1.isPresent());

        final Optional<VisualElement> flexFromViewOpt1 = defaultContainer1.get().getChildren().stream().filter(c -> c instanceof Flex && c.getName().equals(e1.getView().getName())).findAny();
        assertTrue(flexFromViewOpt1.isPresent());

        Flex flexFromView1 = (Flex) flexFromViewOpt1.get();
        Optional<VisualElement> uiTable1opt = flexFromView1.getChildren().stream().filter(c -> c.getName().startsWith(tabular1.getName())).findAny();
        Flex uiTable1 = (Flex) uiTable1opt.get();

        assertTrue(uiTable1.getChildren().get(1) instanceof Table);

        assertTrue(((Table) uiTable1.getChildren().get(1)).isIsSmallTable());

        assertEquals(25, ((Table) uiTable1.getChildren().get(1)).getRowsPerPage());
        
        final Optional<PageDefinition> e2TablePage = application.get().getPages().stream()
                .filter(p -> p.getPageType().equals(PageType.TABLE) && p.getDataElement().getName().equals(access2.getName())).findAny();
        assertTrue(e2TablePage.isPresent());
        
        assertEquals(32, ((Table) ((Flex) e2TablePage.get().getOriginalPageContainer().getChildren().get(0)).getChildren().get(0)).getRowsPerPage());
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
