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

import com.google.common.collect.ImmutableList;
import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.measure.DurationType;
import hu.blackbelt.judo.meta.esm.namespace.Annotation;
import hu.blackbelt.judo.meta.esm.namespace.MimeType;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.RelationKind;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.type.BinaryType;
import hu.blackbelt.judo.meta.esm.type.BooleanType;
import hu.blackbelt.judo.meta.esm.type.DateType;
import hu.blackbelt.judo.meta.esm.type.EnumerationType;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import hu.blackbelt.judo.meta.esm.type.PasswordType;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.type.TimestampType;
import hu.blackbelt.judo.meta.esm.type.*;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.BinaryTypeInput;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.meta.ui.Table;
import hu.blackbelt.judo.meta.ui.data.DataType;
import hu.blackbelt.judo.meta.ui.data.*;
import hu.blackbelt.judo.tatami.client.utils.TransformationMode;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.*;

import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.*;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.*;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.*;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.*;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.*;
import static org.junit.jupiter.api.Assertions.*;


public class Esm2UiDataTest extends AbstractModelTest {

	@Override
	public String getModelName() {
		return "Model";
	}

    @ParameterizedTest(name = "{0}")
    @MethodSource("transformationModes")  // TODO: Change to transformationModes when ZETA is fully implemented
    void testCreateRelationTypeForClass(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);

        final String MODEL_NAME = "Model";
        final String TRANSFER_OBJECT_TYPE_NAME_1 = "T1";
        final String TRANSFER_OBJECT_TYPE_NAME_2 = "T2";
        final String TRANSFER_OBJECT_TYPE_NAME_3 = "T3";
        final String TRANSFER_OBJECT_TYPE_NAME_4 = "T4";
        final String ENTITY_TYPE_NAME_1 = "E1";
        final String ENTITY_TYPE_NAME_2 = "E2";
        final String ENTITY_TYPE_NAME_3 = "E3";
        final String ENTITY_TYPE_NAME_4 = "E4";
        final String ACTOR_TYPE_NAME = "Actor";

        Annotation hello = newAnnotationBuilder().withName("hello").build();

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
                .withGeneralizations(newGeneralizationBuilder().withTarget(e2).build())
                .build();
        useEntityType(e3).withMappedEntity(e3).build();

        final EntityType e4 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_4)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .build();
        useEntityType(e4).withMappedEntity(e4).build();

        final TransferObjectType t1 = newTransferObjectTypeBuilder()
                .withName(TRANSFER_OBJECT_TYPE_NAME_1)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .build();
        useTransferObjectType(t1).withMappedEntity(e1).build();
        final TransferObjectType t2 = newTransferObjectTypeBuilder()
                .withName(TRANSFER_OBJECT_TYPE_NAME_2)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withGeneralizations(newGeneralizationBuilder().withTarget(t1).build())
                .build();
        useTransferObjectType(t2).withMappedEntity(e2).build();
        final TransferObjectType t3 = newTransferObjectTypeBuilder()
                .withName(TRANSFER_OBJECT_TYPE_NAME_3)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withGeneralizations(newGeneralizationBuilder().withTarget(t2).build())
                .build();
        useTransferObjectType(t3).withMappedEntity(e3).build();
        final TransferObjectType t4 = newTransferObjectTypeBuilder()
                .withName(TRANSFER_OBJECT_TYPE_NAME_4)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .build();
        useTransferObjectType(t4).withMappedEntity(e4).build();

        Access access1 = newAccessBuilder().withName("t1")
                .withTarget(t1)
                .withLower(0)
                .withUpper(-1)
                .withCreateable(true)
                .build();

        Access access2 = newAccessBuilder().withName("t3")
                .withTarget(t3)
                .withLower(0)
                .withUpper(-1)
                .withCreateable(false)
                .build();

        OneWayRelationMember relation1 = newOneWayRelationMemberBuilder()
                .withName("transient")
                .withLower(0)
                .withUpper(-1)
                .withTarget(t4)
                .withAppliedAnnotations(hello)
                .withMemberType(MemberType.TRANSIENT)
                .withRelationKind(RelationKind.AGGREGATION)
                .build();
        OneWayRelationMember relation2 = newOneWayRelationMemberBuilder()
                .withName("binding")
                .withLower(0)
                .withUpper(-1)
                .withTarget(e4)
                .withMemberType(MemberType.STORED)
                .withRelationKind(RelationKind.ASSOCIATION)
                .build();
        OneWayRelationMember relation3 = newOneWayRelationMemberBuilder()
                .withName("mapped")
                .withLower(0)
                .withUpper(-1)
                .withTarget(t4)
                .withMemberType(MemberType.MAPPED)
                .withRelationKind(RelationKind.ASSOCIATION)
                .withBinding(relation2)
                .build();
        OneWayRelationMember relation4 = newOneWayRelationMemberBuilder()
                .withName("derived")
                .withLower(0)
                .withUpper(1)
                .withTarget(t4)
                .withMemberType(MemberType.DERIVED)
                .withRelationKind(RelationKind.AGGREGATION)
                .withGetterExpression("self.mapped!head()")
                .build();
        useEntityType(e1).withRelations(relation2).build();
        useTransferObjectType(t1).withRelations(relation1, relation3, relation4).build();

        useActorType(actor).withAccesses(access1, access2).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withAnnotations(hello)
                .withElements(actor, t1, t2, t3, t4, e1, e2, e3, e4).build();

        esmModel.addContent(model);

        transform();

        final Application application = allUi(Application.class)
        		.filter(a -> actor.getFQName().endsWith(a.getName()))
                .findAny().orElseThrow();
        final ClassType uiActor = application.getDataElements().stream()
        		.filter(e -> e instanceof ClassType)
                .map(e -> (ClassType) e).filter(c -> c.isIsActor()).findAny().orElseThrow();
        final ClassType uiT1 = application.getDataElements().stream()
        		.filter(e -> e instanceof ClassType && t1.getFQName().endsWith(e.getName()))
                .map(e -> (ClassType) e).findAny().orElseThrow();
        final ClassType uiT3 = application.getDataElements().stream()
        		.filter(e -> e instanceof ClassType && t3.getFQName().endsWith(e.getName()))
                .map(e -> (ClassType) e).findAny().orElseThrow();
        final ClassType uiT4 = application.getDataElements().stream()
        		.filter(e -> e instanceof ClassType && t4.getFQName().endsWith(e.getName()))
                .map(e -> (ClassType) e).findAny().orElseThrow();

        RelationType uiAccess1 = uiActor.getRelations().stream().filter(r -> r.isIsAccess() && r.getTarget().equals(uiT1)).findAny().orElseThrow();
        assertTrue(uiAccess1.isIsCollection());
        assertEquals(t1.getName().toLowerCase(), uiAccess1.getName());
        
        assertTrue(uiAccess1.getBehaviours().contains(RelationBehaviourType.CREATE));
        assertTrue(uiAccess1.getBehaviours().contains(RelationBehaviourType.VALIDATE_CREATE));
        assertTrue(uiAccess1.getBehaviours().contains(RelationBehaviourType.LIST));

        RelationType uiAccess2 = uiActor.getRelations().stream().filter(r -> r.isIsAccess() && r.getTarget().equals(uiT3)).findAny().orElseThrow();
        assertTrue(uiAccess2.isIsCollection());
        assertEquals("t3", uiAccess2.getName());
        assertFalse(uiAccess2.getBehaviours().contains(RelationBehaviourType.CREATE));
        assertFalse(uiAccess2.getBehaviours().contains(RelationBehaviourType.VALIDATE_CREATE));
        assertTrue(uiAccess2.getBehaviours().contains(RelationBehaviourType.LIST));

        RelationType uiRelation1 = uiT1.getRelations().stream()
        		.filter(r -> r.getName().equals(relation1.getName())).findAny().orElseThrow();
        assertTrue(uiRelation1.isIsCollection());
        assertEquals(uiT4, uiRelation1.getTarget());
        assertEquals("transient", uiRelation1.getName());
        assertEquals(hu.blackbelt.judo.meta.ui.data.MemberType.TRANSIENT, uiRelation1.getMemberType());
        assertEquals(hu.blackbelt.judo.meta.ui.data.RelationKind.AGGREGATION, uiRelation1.getRelationKind());
        assertEquals(1, uiRelation1.getAnnotations().size());
        assertEquals("hello", uiRelation1.getAnnotations().get(0).getName());

        RelationType uiRelation2 = uiT1.getRelations().stream()
        		.filter(r -> r.getName().equals(relation3.getName())).findAny().orElseThrow();
        assertTrue(uiRelation2.isIsCollection());
        assertEquals(uiT4, uiRelation2.getTarget());
        assertEquals(hu.blackbelt.judo.meta.ui.data.MemberType.STORED, uiRelation2.getMemberType());
        assertEquals(hu.blackbelt.judo.meta.ui.data.RelationKind.ASSOCIATION, uiRelation2.getRelationKind());

        RelationType uiRelation3 = uiT1.getRelations().stream()
        		.filter(r -> r.getName().equals(relation4.getName())).findAny().orElseThrow();
        assertFalse(uiRelation3.isIsCollection());
        assertEquals(uiT4, uiRelation3.getTarget());
        assertEquals(hu.blackbelt.judo.meta.ui.data.MemberType.DERIVED, uiRelation3.getMemberType());
        assertEquals(hu.blackbelt.judo.meta.ui.data.RelationKind.AGGREGATION, uiRelation3.getRelationKind());

        RelationType uiRelation1inherited = uiT3.getRelations().stream()
        		.filter(r -> r.getName().equals(relation1.getName())).findAny().orElseThrow();
        assertTrue(uiRelation1inherited.isIsCollection());
        assertEquals(uiT4, uiRelation1inherited.getTarget());
        assertEquals(hu.blackbelt.judo.meta.ui.data.MemberType.TRANSIENT, uiRelation1inherited.getMemberType());
        assertEquals(hu.blackbelt.judo.meta.ui.data.RelationKind.AGGREGATION, uiRelation1inherited.getRelationKind());

        RelationType uiRelation2inherited = uiT3.getRelations().stream()
        		.filter(r -> r.getName().equals(relation3.getName())).findAny().orElseThrow();
        assertTrue(uiRelation2inherited.isIsCollection());
        assertEquals(uiT4, uiRelation2inherited.getTarget());
        assertEquals(hu.blackbelt.judo.meta.ui.data.MemberType.STORED, uiRelation2inherited.getMemberType());
        assertEquals(hu.blackbelt.judo.meta.ui.data.RelationKind.ASSOCIATION, uiRelation2inherited.getRelationKind());

        RelationType uiRelation3inherited = uiT3.getRelations().stream()
        		.filter(r -> r.getName().equals(relation4.getName())).findAny().orElseThrow();
        assertFalse(uiRelation3inherited.isIsCollection());
        assertEquals(uiT4, uiRelation3inherited.getTarget());
        assertEquals(hu.blackbelt.judo.meta.ui.data.MemberType.DERIVED, uiRelation3inherited.getMemberType());
        assertEquals(hu.blackbelt.judo.meta.ui.data.RelationKind.AGGREGATION, uiRelation3inherited.getRelationKind());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("transformationModes")  // TODO: Change to transformationModes when ZETA is fully implemented
    void testCreateClassTypeFromActorType(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);

        final String MODEL_NAME = "Model";
        final String TRANSFER_OBJECT_TYPE_NAME_1 = "T1";
        final String TRANSFER_OBJECT_TYPE_NAME_2 = "T2";
        final String TRANSFER_OBJECT_TYPE_NAME_3 = "T3";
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
                .withGeneralizations(newGeneralizationBuilder().withTarget(e2).build())
                .build();
        useEntityType(e3).withMappedEntity(e3).build();

        final TransferObjectType t1 = newTransferObjectTypeBuilder()
                .withName(TRANSFER_OBJECT_TYPE_NAME_1)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .build();
        useTransferObjectType(t1).withMappedEntity(e1).build();
        final TransferObjectType t2 = newTransferObjectTypeBuilder()
                .withName(TRANSFER_OBJECT_TYPE_NAME_2)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withGeneralizations(newGeneralizationBuilder().withTarget(t1).build())
                .build();
        useTransferObjectType(t2).withMappedEntity(e2).build();
        final TransferObjectType t3 = newTransferObjectTypeBuilder()
                .withName(TRANSFER_OBJECT_TYPE_NAME_3)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withGeneralizations(newGeneralizationBuilder().withTarget(t2).build())
                .build();
        useTransferObjectType(t3).withMappedEntity(e3).build();

        Access access1 = newAccessBuilder().withName("t1")
                .withTarget(t1)
                .withLower(0)
                .withUpper(-1)
                .withCreateable(true)
                .build();

        Access access2 = newAccessBuilder().withName("t3")
                .withTarget(t3)
                .withLower(0)
                .withUpper(-1)
                .withCreateable(false)
                .build();

        useActorType(actor).withAccesses(access1, access2).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(actor, t1, t2, t3, e1, e2, e3).build();

        esmModel.addContent(model);

        transform();

        final Application application = allUi(Application.class)
        		.filter(a -> a.getName().equals(ACTOR_TYPE_NAME))
                .findAny().orElseThrow();

        final ClassType uiActor = application.getDataElements().stream()
        		.filter(e -> e instanceof ClassType)
                .map(e -> (ClassType) e).filter(c -> c.isIsActor()).findAny().orElseThrow();
        assertEquals(actor.getAccesses().size(), uiActor.getRelations().size());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("transformationModes")  // TODO: Change to transformationModes when ZETA is fully implemented
    void testCreateOperationType(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);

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
                                .withGenerateVisualPropertiesHook(true)
                                .withName("inputTable")
                                .withActionColumnWidth(321)
                                .withColumns(
                                        newDataColumnBuilder()
                                                .withName("id")
                                                .withLabel("id")
                                                .withDataFeature(inputID).build()))
                .withForm(
                        newTransferObjectFormBuilder()
                                .withGenerateVisualPropertiesHook(true)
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
                                .withGenerateVisualPropertiesHook(true)
                                .withComponents(
                                        newGroupBuilder()
                                                .withName("g")
                                                .withComponents(
                                                        newDataFieldBuilder()
                                                                .withName("id")
                                                                .withDataFeature(outputID).build()).build()))
                .build();
        useEntityType(outputType).withMappedEntity(outputType).build();

        final EntityType e1 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_1)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .build();
        useEntityType(e1).withMappedEntity(e1).build();

        Operation operation1 = newOperationBuilder().withName("op1")
                .withInput(newParameterBuilder().withName("input").withTarget(inputType).withUpper(-1).build())
                .withBinding("op1")
                .build();
        Operation operation2 = newOperationBuilder().withName("op2")
                .withOutput(newParameterBuilder().withName("output").withTarget(outputType).withUpper(-1).build())
                .withBinding("op2")
                .build();
        Operation operation3 = newOperationBuilder().withName("op3")
                .withInput(newParameterBuilder().withName("input").withTarget(inputType).withUpper(-1).build())
                .withOutput(newParameterBuilder().withName("output").withTarget(outputType).withUpper(-1).build())
                .withBinding("op3")
                .build();

        useEntityType(e1).withOperations().build();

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
                .withGeneralizations(newGeneralizationBuilder().withTarget(e2).build())
                .build();
        useEntityType(e3).withMappedEntity(e3).build();
        useEntityType(e3).withOperations(operation1, operation2, operation3).build();

        Access access2 = newAccessBuilder().withName("t3")
                .withTarget(e3)
                .withLower(0)
                .withUpper(-1)
                .withCreateable(false)
                .build();

        useActorType(actor).withAccesses(access2).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(actor, e1, e2, e3, inputType, outputType, str).build();

        esmModel.addContent(model);

        transform();

        final Application application = allUi(Application.class)
        		.filter(a -> a.getName().equals(ACTOR_TYPE_NAME))
                .findAny().orElseThrow();

        final PageContainer tableContainer = application.getPageContainers().stream().filter(c -> c.getName().equals("input::inputTable")).findAny().get();
        final PageContainer formContainer = application.getPageContainers().stream().filter(c -> c.getName().equals("input::inputForm")).findAny().get();
        final PageContainer viewContainer = application.getPageContainers().stream().filter(c -> c.getName().equals("output::outputView")).findAny().get();

        final ClassType uiE3 = application.getDataElements().stream()
        		.filter(e -> e instanceof ClassType)
                .map(e -> (ClassType) e).filter(c -> c.getName().equals(ENTITY_TYPE_NAME_3)).findAny().orElseThrow();
        assertEquals(3, uiE3.getOperations().size());

        final OperationType uiOp1 = uiE3.getOperations().stream()
        		.filter(o -> o.getName().equals(operation1.getName())).findFirst().orElseThrow();
        assertNotNull(uiOp1.getInput());
        assertTrue(uiOp1.getInput().getTarget().getName().equals(inputType.getName()));
        assertNull(uiOp1.getOutput());

        final OperationType uiOp2 = uiE3.getOperations().stream()
        		.filter(o -> o.getName().equals(operation2.getName())).findFirst().orElseThrow();
        assertNotNull(uiOp2.getOutput());
        assertTrue(uiOp2.getOutput().getTarget().getName().equals(outputType.getName()));
        assertNull(uiOp2.getInput());

        final OperationType uiOp3 = uiE3.getOperations().stream()
        		.filter(o -> o.getName().equals(operation3.getName())).findFirst().orElseThrow();
        assertNotNull(uiOp3.getInput());
        assertTrue(uiOp3.getInput().getTarget().getName().equals(inputType.getName()));
        assertNotNull(uiOp3.getOutput());
        assertTrue(uiOp3.getOutput().getTarget().getName().equals(outputType.getName()));

        assertTrue(tableContainer.isGenerateVisualPropertiesHook());
        assertTrue(formContainer.isGenerateVisualPropertiesHook());
        assertTrue(viewContainer.isGenerateVisualPropertiesHook());

        Table table = (Table) tableContainer.getTables().get(0);
        assertEquals(321, table.getActionColumnWidth());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("transformationModes")  // TODO: Change to transformationModes when ZETA is fully implemented
    void testCreateOperationTypeFromAbstract(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);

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
                .withAbstract_(true)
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
                .withAbstract_(true)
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

        final EntityType e1 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_1)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withAbstract_(true)
                .build();
        useEntityType(e1).withMappedEntity(e1).build();

        Operation operation1 = newOperationBuilder().withName("op1")
                .withInput(newParameterBuilder().withName("input").withTarget(inputType).withUpper(-1).build())
                .withOperationType(hu.blackbelt.judo.meta.esm.operation.OperationType.ABSTRACT)
                .withBinding("op1")
                .build();
        Operation operation2 = newOperationBuilder().withName("op2")
                .withOutput(newParameterBuilder().withName("output").withTarget(outputType).withUpper(-1).build())
                .withOperationType(hu.blackbelt.judo.meta.esm.operation.OperationType.ABSTRACT)
                .withBinding("op2")
                .build();
        Operation operation3 = newOperationBuilder().withName("op3")
                .withInput(newParameterBuilder().withName("input").withTarget(inputType).withUpper(-1).build())
                .withOutput(newParameterBuilder().withName("output").withTarget(outputType).withUpper(-1).build())
                .withBinding("op3")
                .build();
        Operation operation1impl = newOperationBuilder().withName("op1")
                .withInput(newParameterBuilder().withName("input").withTarget(inputType).withUpper(-1).build())
                .withBinding("op1")
                .build();
        Operation operation2impl = newOperationBuilder().withName("op2")
                .withOutput(newParameterBuilder().withName("output").withTarget(outputType).withUpper(-1).build())
                .withBinding("op2")
                .build();

        useEntityType(e1).withOperations().build();

        final EntityType e2 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_2)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withAbstract_(true)
                .withGeneralizations(newGeneralizationBuilder().withTarget(e1).build())
                .build();
        useEntityType(e2).withMappedEntity(e2).withOperations(operation1, operation2).build();
        final EntityType e3 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_3)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withGeneralizations(newGeneralizationBuilder().withTarget(e2).build())
                .build();
        useEntityType(e3).withMappedEntity(e3).build();
        useEntityType(e3).withOperations(operation3, operation1impl, operation2impl).build();

        Access access3 = newAccessBuilder().withName("e3")
                .withTarget(e3)
                .withLower(0)
                .withUpper(-1)
                .withCreateable(false)
                .build();
        Access access2 = newAccessBuilder().withName("e2")
                .withTarget(e2)
                .withLower(0)
                .withUpper(-1)
                .withCreateable(false)
                .build();

        useActorType(actor).withAccesses(access2, access3).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(actor, e1, e2, e3, inputType, outputType, str).build();

        esmModel.addContent(model);

        transform();

        final Application application = allUi(Application.class)
        		.filter(a -> a.getName().endsWith(ACTOR_TYPE_NAME))
                .findAny().orElseThrow();

        final ClassType uiE3 = application.getDataElements().stream()
        		.filter(e -> e instanceof ClassType)
                .map(e -> (ClassType) e).filter(c -> c.getName().equals(ENTITY_TYPE_NAME_3)).findAny().orElseThrow();
        assertEquals(3, uiE3.getOperations().size());

        final OperationType uiOp1 = uiE3.getOperations().stream()
        		.filter(o -> o.getName().equals(operation1.getName())).findFirst().orElseThrow();
        assertNotNull(uiOp1.getInput());
        assertEquals(inputType.getName(), uiOp1.getInput().getTarget().getName());
        assertNull(uiOp1.getOutput());

        final OperationType uiOp2 = uiE3.getOperations().stream()
        		.filter(o -> o.getName().equals(operation2.getName())).findFirst().orElseThrow();
        assertNotNull(uiOp2.getOutput());
        assertEquals(outputType.getName(), uiOp2.getOutput().getTarget().getName());
        assertNull(uiOp2.getInput());

        final OperationType uiOp3 = uiE3.getOperations().stream()
        		.filter(o -> o.getName().equals(operation3.getName())).findFirst().orElseThrow();
        assertNotNull(uiOp3.getInput());
        assertEquals(inputType.getName(), uiOp3.getInput().getTarget().getName());
        assertNotNull(uiOp3.getOutput());
        assertEquals(outputType.getName(), uiOp3.getOutput().getTarget().getName());

        final ClassType uiE2 = application.getDataElements().stream()
        		.filter(e -> e instanceof ClassType)
                .map(e -> (ClassType) e).filter(c -> c.getName().equals(e2.getName())).findAny().orElseThrow();
        assertEquals(2, uiE2.getOperations().size());

        final OperationType uiOp4 = uiE2.getOperations().stream()
        		.filter(o -> o.getName().equals(operation1.getName())).findFirst().orElseThrow();
        assertNotNull(uiOp4.getInput());
        assertEquals(inputType.getName(), uiOp4.getInput().getTarget().getName());
        assertNull(uiOp4.getOutput());

        final OperationType uiOp5 = uiE2.getOperations().stream()
        		.filter(o -> o.getName().equals(operation2.getName())).findFirst().orElseThrow();
        assertNotNull(uiOp5.getOutput());
        assertEquals(outputType.getName(), uiOp5.getOutput().getTarget().getName());
        assertNull(uiOp5.getInput());

        final ClassType uiE1 = application.getDataElements().stream().filter(e -> e instanceof ClassType)
                .map(e -> (ClassType) e).filter(c -> c.getName().equals(ENTITY_TYPE_NAME_2)).findAny().orElseThrow();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("transformationModes")  // TODO: Change to transformationModes when ZETA is fully implemented
    void testCreateClassTypeFromClassWithAttributes(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);
    	
        StringType str = newStringTypeBuilder().withName("string").withMaxLength(8).build();
        NumericType number = newNumericTypeBuilder().withName("number").withPrecision(2).withScale(1).build();
        final String MODEL_NAME = "Model";
        final String TRANSFER_OBJECT_TYPE_NAME_1 = "T1";
        final String TRANSFER_OBJECT_TYPE_NAME_2 = "T2";
        final String TRANSFER_OBJECT_TYPE_NAME_3 = "T3";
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

        Annotation hello = newAnnotationBuilder().withName("hello").build();
        Annotation bello = newAnnotationBuilder().withName("bello").build();

        DataMember stored1 = newDataMemberBuilder().withName("stored").withDataType(str).withMemberType(MemberType.STORED).build();
        DataMember derived1 = newDataMemberBuilder().withName("derived").withDataType(number).withGetterExpression("1+1").withMemberType(MemberType.DERIVED).build();
        final EntityType e1 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_1)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withAttributes(stored1, derived1)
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
        DataMember stored2 = newDataMemberBuilder().withName("stored2").withDataType(str).withMemberType(MemberType.STORED).build();
        DataMember derived2 = newDataMemberBuilder().withName("derived2").withDataType(number).withGetterExpression("1+1").withMemberType(MemberType.DERIVED).build();
        final EntityType e3 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_3)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withGeneralizations(newGeneralizationBuilder().withTarget(e2).build())
                .withAttributes(stored2, derived2)
                .build();
        useEntityType(e3).withMappedEntity(e3).build();

        DataMember stored3 = newDataMemberBuilder().withName("stored").withDataType(str).withMemberType(MemberType.STORED).build();
        DataMember derived3 = newDataMemberBuilder().withName("derived").withDataType(number).withGetterExpression("1+1").withMemberType(MemberType.DERIVED).build();
        final EntityType e4 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_4)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withAttributes(stored3, derived3)
                .build();
        useEntityType(e4).withMappedEntity(e4).build();

        final EntityType e5 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_5)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .build();
        useEntityType(e5).withMappedEntity(e5).build();

        final EntityType e6 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_6)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withGeneralizations(newGeneralizationBuilder().withTarget(e5).build())
                .build();
        useEntityType(e6).withMappedEntity(e6).build();

        OneWayRelationMember relation = newOneWayRelationMemberBuilder()
                .withName("e5s")
                .withLower(0)
                .withUpper(-1)
                .withTarget(e5)
                .withMemberType(MemberType.STORED)
                .withRelationKind(RelationKind.ASSOCIATION)
                .build();
        useEntityType(e4).withRelations(relation).build();

        DataMember stored1mapping = newDataMemberBuilder().withName("stored").withDataType(str).withMemberType(MemberType.MAPPED)
                .withBinding(stored1).build();
        final TransferObjectType t1 = newTransferObjectTypeBuilder()
                .withName(TRANSFER_OBJECT_TYPE_NAME_1)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .build();
        useTransferObjectType(t1).withMappedEntity(e1)
                .withAppliedAnnotations(hello)
                .withAttributes(stored1mapping).build();
        final TransferObjectType t2 = newTransferObjectTypeBuilder()
                .withName(TRANSFER_OBJECT_TYPE_NAME_2)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withGeneralizations(newGeneralizationBuilder().withTarget(t1).build())
                .build();
        useTransferObjectType(t2).withMappedEntity(e2).build();
        DataMember stored2mapping = newDataMemberBuilder().withName("stored2").withDataType(str).withMemberType(MemberType.MAPPED)
                .withBinding(stored2)
                .withAppliedAnnotations(hello)
                .build();
        DataMember derived2mapping = newDataMemberBuilder().withName("derived2").withDataType(number).withGetterExpression("1+1").withMemberType(MemberType.MAPPED)
                .withBinding(derived2)
                .withAppliedAnnotations(bello)
                .build();
        DataMember transientMember = newDataMemberBuilder().withName("transient").withDataType(str).withMemberType(MemberType.TRANSIENT)
                .withBinding(stored2).build();
        final TransferObjectType t3 = newTransferObjectTypeBuilder()
                .withName(TRANSFER_OBJECT_TYPE_NAME_3)
                .withAppliedAnnotations(bello)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withGeneralizations(newGeneralizationBuilder().withTarget(t2).build())
                .build();
        useTransferObjectType(t3).withMappedEntity(e3)
                .withAttributes(stored2mapping, derived2mapping, transientMember).build();

        Access access1 = newAccessBuilder().withName("t1")
                .withTarget(t1)
                .withLower(0)
                .withUpper(-1)
                .withCreateable(true)
                .build();

        Access access2 = newAccessBuilder().withName("t3")
                .withTarget(t3)
                .withLower(0)
                .withUpper(-1)
                .withCreateable(false)
                .build();

        Access access3 = newAccessBuilder().withName("e4")
                .withTarget(e4)
                .withLower(0)
                .withUpper(-1)
                .withCreateable(false)
                .build();

        useActorType(actor).withAccesses(access1, access2, access3).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withAnnotations(hello, bello)
                .withElements(actor, t1, t2, t3, e1, e2, e3, e4, e5, e6, str, number).build();

        esmModel.addContent(model);

        transform();

        final Application application = allUi(Application.class)
        		.filter(a -> a.getName().equals(ACTOR_TYPE_NAME))
                .findAny().orElseThrow();

        final ClassType uiT1 = application.getDataElements().stream().filter(e -> e instanceof ClassType)
                .map(e -> (ClassType) e)
                .filter(c -> c.getName().equals(t1.getName())).findAny().orElseThrow();
        assertTrue(uiT1.isIsMapped());
        assertEquals(1, uiT1.getAttributes().size());
        assertTrue(uiT1.getAttributes().get(0).getIsMemberTypeMapped());
        assertTrue(uiT1.getAttributes().get(0).getName().equals("stored"));

        assertEquals(List.of("bello", "hello"), application.getAvailableAnnotations().stream().map(hu.blackbelt.judo.meta.ui.data.Annotation::getName).sorted().toList());

        assertEquals(1, uiT1.getAnnotations().size());
        assertEquals("hello", uiT1.getAnnotations().get(0).getName());

        assertFalse(application.getDataElements().stream().filter(e -> e instanceof ClassType)
                .map(e -> (ClassType) e).filter(c -> c.getName().equals("T2")).findAny().isPresent());

        final ClassType uiT3 = application.getDataElements().stream().filter(e -> e instanceof ClassType)
                .map(e -> (ClassType) e).filter(c -> c.getName().equals("T3")).findAny().orElseThrow();
        assertTrue(uiT3.isIsMapped());
        assertEquals(4, uiT3.getAttributes().size());
        assertTrue(uiT3.getAttributes().stream().anyMatch(a -> a.getName().equals("stored") && a.getIsMemberTypeMapped()));
        assertTrue(uiT3.getAttributes().stream().anyMatch(a -> a.getName().equals("stored2") && a.getIsMemberTypeMapped()));
        assertTrue(uiT3.getAttributes().stream().anyMatch(a -> a.getName().equals("derived2") && a.getIsMemberTypeMapped()));
        assertTrue(uiT3.getAttributes().stream().anyMatch(a -> a.getName().equals("transient") && a.getIsMemberTypeTransient()));

        assertEquals(1, uiT3.getAnnotations().size());
        assertEquals("bello", uiT3.getAnnotations().get(0).getName());

        assertFalse(application.getDataElements().stream().filter(e -> e instanceof ClassType)
                .map(e -> (ClassType) e).filter(c -> c.getName().equals("E1")).findAny().isPresent());

        assertFalse(application.getDataElements().stream().filter(e -> e instanceof ClassType)
                .map(e -> (ClassType) e).filter(c -> c.getName().equals("E2")).findAny().isPresent());

        assertFalse(application.getDataElements().stream().filter(e -> e instanceof ClassType)
                .map(e -> (ClassType) e).filter(c -> c.getName().equals("E3")).findAny().isPresent());

        final ClassType uiE4 = application.getDataElements().stream().filter(e -> e instanceof ClassType)
                .map(e -> (ClassType) e).filter(c -> c.getName().equals("E4")).findAny().orElseThrow();
        assertTrue(uiE4.isIsMapped());
        assertEquals(2, uiE4.getAttributes().size());
        assertTrue(uiE4.getAttributes().stream().anyMatch(a -> a.getName().equals("stored") && a.getIsMemberTypeStored()));
        assertTrue(uiE4.getAttributes().stream().anyMatch(a -> a.getName().equals("derived") && a.getIsMemberTypeDerived()));

        final ClassType uiE5 = application.getDataElements().stream().filter(e -> e instanceof ClassType)
                .map(e -> (ClassType) e).filter(c -> c.getName().equals("E5")).findAny().orElseThrow();

        assertFalse(application.getDataElements().stream().filter(e -> e instanceof ClassType)
                .map(e -> (ClassType) e).filter(c -> c.getName().equals("E6")).findAny().isPresent());

        AttributeType stored2Attrib = uiT3.getAttributes().stream().filter(a -> a.getName().equals("stored2")).findFirst().orElseThrow();
        AttributeType derived2Attrib = uiT3.getAttributes().stream().filter(a -> a.getName().equals("derived2")).findFirst().orElseThrow();

        assertEquals(1, stored2Attrib.getAnnotations().size());
        assertEquals("hello", stored2Attrib.getAnnotations().get(0).getName());

        assertEquals(1, derived2Attrib.getAnnotations().size());
        assertEquals("bello", derived2Attrib.getAnnotations().get(0).getName());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("transformationModes")  // TODO: Change to transformationModes when ZETA is fully implemented
    void testCreateTypes(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);

        final String MODEL_NAME = "Model";
        final String ENTITY_TYPE_NAME_1 = "E1";
        final String ACTOR_TYPE_NAME_1 = "A1";
        final String ACTOR_TYPE_NAME_2 = "A2";
        //TODO JNG-2228
        XMLType xmlType = newXMLTypeBuilder().withName("xml").withXmlNamespace("namespace").withXmlElement("element").build();
        //TODO JNG-2229
        CustomType custom = newCustomTypeBuilder().withName("custom").build();

        MimeType mimeType1 = newMimeTypeBuilder().withType("image").withSubType("png").build();
        MimeType mimeType2 = newMimeTypeBuilder().withType("image").withSubType("jpeg").build();
        BinaryType binary = newBinaryTypeBuilder().withName("binarytype")
                .withMimeTypes(mimeType1, mimeType2)
                .withMaxFileSize(1024l)
                .build();

        PasswordType password = newPasswordTypeBuilder().withName("password").build();
        StringType string = newStringTypeBuilder().withName("string")
                .withMaxLength(256)
                .withRegExp(".*")
                .build();
        NumericType numeric = newNumericTypeBuilder().withName("numeric")
                .withPrecision(2)
                .withScale(1)
                .build();
        BooleanType booleanType = newBooleanTypeBuilder().withName("boolean").build();
        DateType dateType = newDateTypeBuilder().withName("date").build();
        TimestampType timestamp = newTimestampTypeBuilder().withName("timestamp").withBaseUnit(DurationType.HOUR)
                .build();
        EnumerationType enumeration = newEnumerationTypeBuilder().withName("enum")
                .withMembers(ImmutableList.of(
                        newEnumerationMemberBuilder().withName("m1").withOrdinal(1).build(),
                        newEnumerationMemberBuilder().withName("m2").withOrdinal(2).build()
                ))
                .build();
//TODO JNG-2228
//        DataMember xmlAttribute = newDataMemberBuilder().withName("xml").withDataType(xmlType)
//        .withMemberType(MemberType.STORED).build();
//TODO JNG-2229
//        DataMember customAttribute = newDataMemberBuilder().withName("custom").withDataType(custom)
//        .withMemberType(MemberType.STORED).build();
        DataMember passwordAttribute = newDataMemberBuilder().withName("password").withDataType(password)
                .withMemberType(MemberType.STORED).build();
        DataMember stringAttribute = newDataMemberBuilder().withName("string").withDataType(string)
                .withMemberType(MemberType.STORED).build();
        DataMember numericAttribute = newDataMemberBuilder().withName("numeric").withDataType(numeric)
                .withMemberType(MemberType.STORED).build();
        DataMember booleanAttribute = newDataMemberBuilder().withName("boolean").withDataType(booleanType)
                .withMemberType(MemberType.STORED).build();
        DataMember dateAttribute = newDataMemberBuilder().withName("date").withDataType(dateType)
                .withMemberType(MemberType.STORED).build();
        DataMember timestampAttribute = newDataMemberBuilder().withName("timestamp").withDataType(timestamp)
                .withMemberType(MemberType.STORED).build();
        DataMember enumerationAttribute = newDataMemberBuilder().withName("enumeration").withDataType(enumeration)
                .withMemberType(MemberType.STORED).build();
        DataMember picAttribute = newDataMemberBuilder().withName("picture").withDataType(binary)
                .withMemberType(MemberType.STORED).build();

        ActorType actor = newActorTypeBuilder()
                .withName(ACTOR_TYPE_NAME_1)
                .withRealm("sandbox")
                .build();
        ActorType actor2 = newActorTypeBuilder()
                .withName(ACTOR_TYPE_NAME_2)
                .withRealm("sandbox")
                .build();

        final EntityType e1 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_1)
                .build();
        useEntityType(e1).withMappedEntity(e1).build();
        useEntityType(e1).withAttributes(passwordAttribute, stringAttribute, numericAttribute, booleanAttribute, dateAttribute, timestampAttribute, enumerationAttribute, picAttribute).build();

        Access access1 = newAccessBuilder().withName("e1")
                .withTarget(e1)
                .withLower(0)
                .withUpper(-1)
                .withCreateable(true).withUpdateable(true).withDeleteable(true)
                .build();
        useActorType(actor).withAccesses(access1).build();
        Access access2 = newAccessBuilder().withName("e1")
                .withTarget(e1)
                .withLower(0)
                .withUpper(-1)
                .withCreateable(true).withUpdateable(true).withDeleteable(true)
                .build();
        useActorType(actor2).withAccesses(access2).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(actor, actor2, e1, xmlType, password, string, numeric, dateType, custom, booleanType, enumeration, timestamp, binary)
                .withMimeTypes(mimeType1, mimeType2).build();
        SimpleOrderModel.addUiElementsToTransferObjects(model);
        esmModel.addContent(model);

        transform();

        final Application application = allUi(Application.class)
        		.filter(a -> actor.getFQName().endsWith(a.getName()))
                .findAny().orElseThrow();

        DataType uiPassword = application.getDataTypes().stream()
        		.filter(e -> e instanceof hu.blackbelt.judo.meta.ui.data.PasswordType).findAny().orElseThrow();
        DataType uiString = application.getDataTypes().stream()
        		.filter(e -> e instanceof hu.blackbelt.judo.meta.ui.data.StringType).findAny().orElseThrow();
        assertEquals(string.getMaxLength(), ((hu.blackbelt.judo.meta.ui.data.StringType) uiString).getMaxLength());
        assertEquals(string.getRegExp(), ((hu.blackbelt.judo.meta.ui.data.StringType) uiString).getRegExp());
        DataType uiNumeric = application.getDataTypes().stream()
        		.filter(e -> e instanceof hu.blackbelt.judo.meta.ui.data.NumericType).findAny().orElseThrow();
        assertEquals(numeric.getPrecision(), ((hu.blackbelt.judo.meta.ui.data.NumericType) uiNumeric).getPrecision());
        assertEquals(numeric.getScale(), ((hu.blackbelt.judo.meta.ui.data.NumericType) uiNumeric).getScale());
        DataType uiBbooleanType = application.getDataTypes().stream()
        		.filter(e -> e instanceof hu.blackbelt.judo.meta.ui.data.BooleanType).findAny().orElseThrow();
        DataType uiDateType = application.getDataTypes().stream()
        		.filter(e -> e instanceof hu.blackbelt.judo.meta.ui.data.DateType).findAny().orElseThrow();
        DataType uiTimestamp = application.getDataTypes().stream()
        		.filter(e -> e instanceof hu.blackbelt.judo.meta.ui.data.TimestampType).findAny().orElseThrow();
        DataType uiEnumeration = application.getDataTypes().stream()
        		.filter(e -> e instanceof hu.blackbelt.judo.meta.ui.data.EnumerationType).findAny().orElseThrow();
        DataType uiBinary = application.getDataTypes().stream()
        		.filter(e -> e instanceof hu.blackbelt.judo.meta.ui.data.BinaryType).findAny().orElseThrow();
        assertEquals(1024l, ((hu.blackbelt.judo.meta.ui.data.BinaryType)uiBinary).getMaxFileSize());
        BinaryTypeInput binaryInput = allUi(BinaryTypeInput.class)
        		.filter(b -> b.getAttributeType().getDataType().equals(uiBinary)).findAny().orElseThrow();
        assertEquals("picture", binaryInput.getName());
        assertEquals("image", binaryInput.getIcon().getIconName());
        assertEquals(2, ((hu.blackbelt.judo.meta.ui.data.BinaryType)uiBinary).getMimeTypes().size());
        hu.blackbelt.judo.meta.ui.data.MimeType uiMimeType1 = ((hu.blackbelt.judo.meta.ui.data.BinaryType)uiBinary).getMimeTypes().stream().filter(m -> m.getType().equals("image") && m.getSubType().equals("jpeg")).findAny().orElseThrow();
        assertEquals(application, uiMimeType1.eContainer());
        hu.blackbelt.judo.meta.ui.data.MimeType uiMimeType2 = ((hu.blackbelt.judo.meta.ui.data.BinaryType)uiBinary).getMimeTypes().stream().filter(m -> m.getType().equals("image") && m.getSubType().equals("png")).findAny().orElseThrow();
        assertEquals(application, uiMimeType2.eContainer());

        final Application application2 = allUi(Application.class)
        		.filter(a -> actor2.getFQName().endsWith(a.getName()))
                .findAny().orElseThrow();

        DataType uiPassword2 = application2.getDataTypes().stream()
        		.filter(e -> e instanceof hu.blackbelt.judo.meta.ui.data.PasswordType).findAny().orElseThrow();
        DataType uiString2 = application2.getDataTypes().stream()
        		.filter(e -> e instanceof hu.blackbelt.judo.meta.ui.data.StringType).findAny().orElseThrow();
        assertEquals(string.getMaxLength(), ((hu.blackbelt.judo.meta.ui.data.StringType) uiString2).getMaxLength());
        assertEquals(string.getRegExp(), ((hu.blackbelt.judo.meta.ui.data.StringType) uiString2).getRegExp());
        DataType uiNumeric2 = application2.getDataTypes().stream()
        		.filter(e -> e instanceof hu.blackbelt.judo.meta.ui.data.NumericType).findAny().orElseThrow();
        assertEquals(numeric.getPrecision(), ((hu.blackbelt.judo.meta.ui.data.NumericType) uiNumeric2).getPrecision());
        assertEquals(numeric.getScale(), ((hu.blackbelt.judo.meta.ui.data.NumericType) uiNumeric2).getScale());
        DataType uiBbooleanType2 = application2.getDataTypes().stream()
        		.filter(e -> e instanceof hu.blackbelt.judo.meta.ui.data.BooleanType).findAny().orElseThrow();
        DataType uiDateType2 = application2.getDataTypes().stream()
        		.filter(e -> e instanceof hu.blackbelt.judo.meta.ui.data.DateType).findAny().orElseThrow();
        DataType uiTimestamp2 = application2.getDataTypes().stream()
        		.filter(e -> e instanceof hu.blackbelt.judo.meta.ui.data.TimestampType).findAny().orElseThrow();
        DataType uiEnumeration2 = application2.getDataTypes().stream()
        		.filter(e -> e instanceof hu.blackbelt.judo.meta.ui.data.EnumerationType).findAny().orElseThrow();
        DataType uiBinary2 = application2.getDataTypes().stream()
        		.filter(e -> e instanceof hu.blackbelt.judo.meta.ui.data.BinaryType).findAny().orElseThrow();
        assertEquals(2, ((hu.blackbelt.judo.meta.ui.data.BinaryType)uiBinary2).getMimeTypes().size());
        hu.blackbelt.judo.meta.ui.data.MimeType uiMimeType3 = ((hu.blackbelt.judo.meta.ui.data.BinaryType)uiBinary2).getMimeTypes().stream().filter(m -> m.getType().equals("image") && m.getSubType().equals("jpeg")).findAny().orElseThrow();
        assertEquals(application2, uiMimeType3.eContainer());
        hu.blackbelt.judo.meta.ui.data.MimeType uiMimeType4 = ((hu.blackbelt.judo.meta.ui.data.BinaryType)uiBinary2).getMimeTypes().stream().filter(m -> m.getType().equals("image") && m.getSubType().equals("png")).findAny().orElseThrow();
        assertEquals(application2, uiMimeType4.eContainer());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("transformationModes")  // TODO: Change to transformationModes when ZETA is fully implemented
    void testQueryTypeFeatureFiltering(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);

        StringType str = newStringTypeBuilder().withName("string").withMaxLength(8).build();
        NumericType number = newNumericTypeBuilder().withName("number").withPrecision(2).withScale(1).build();
        final String MODEL_NAME = "Model";
        final String TRANSFER_OBJECT_TYPE_NAME_1 = "T1";
        final String ENTITY_TYPE_NAME_1 = "E1";
        final String ENTITY_TYPE_NAME_1_CHILD = "E1_Child";
        final String TRANSFER_OBJECT_TYPE_NAME_2 = "T2";
        final String ENTITY_TYPE_NAME_2 = "E2";
        final String ACTOR_TYPE_NAME = "Actor";
        final String QUERY_ATTRIBUTE_1 = "queryAttribute1";
        final String QUERY_ATTRIBUTE_2 = "queryAttribute2";
        final String QUERY_PARAM_1 = "output_q";
        final String QUERY_PARAM_2 = "input_q";
        final String QUERY_RELATION_1 = "queryRelation";

        ActorType actor = newActorTypeBuilder()
                .withName(ACTOR_TYPE_NAME)
                .withRealm("sandbox")
                .build();

        EntityType queryInput = newEntityTypeBuilder().withName("QueryInput")
                .withAttributes(
                        newDataMemberBuilder().withName("attribute").withDataType(str).build()
                )
                .build();
        queryInput.setMappedEntity(queryInput);

        DataMember attribute1E2 = newDataMemberBuilder().withName(QUERY_ATTRIBUTE_1).withDataType(str).withMemberType(MemberType.STORED)
                .withInput(queryInput)
                .withIsQuery(true).build();
        DataMember attribute2E2 = newDataMemberBuilder().withName("attribute2").withDataType(str).withMemberType(MemberType.STORED).build();
        final EntityType e2 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_2)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withAttributes(attribute1E2, attribute2E2)
                .build();
        useEntityType(e2).withMappedEntity(e2).build();
        DataMember queryAttr1 = newDataMemberBuilder().withName(QUERY_ATTRIBUTE_1).withDataType(str).withMemberType(MemberType.STORED)
                .withInput(queryInput)
                .withIsQuery(true).build();
        DataMember queryAttr2 = newDataMemberBuilder().withName(QUERY_ATTRIBUTE_2).withDataType(number).withGetterExpression("1+1")
                .withIsQuery(true).withInput(queryInput).withMemberType(MemberType.DERIVED).build();
        DataMember attribute3 = newDataMemberBuilder().withName("attribute3").withDataType(str).withMemberType(MemberType.STORED).build();
        DataMember attribute4 = newDataMemberBuilder().withName("attribute4").withDataType(number).withGetterExpression("1+1").withMemberType(MemberType.DERIVED).build();
        OneWayRelationMember relation1 = newOneWayRelationMemberBuilder()
                .withName("entities1")
                .withLower(0)
                .withUpper(-1)
                .withTarget(e2)
                .withMemberType(MemberType.STORED)
                .withRelationKind(RelationKind.ASSOCIATION)
                .build();
        OneWayRelationMember relation2 = newOneWayRelationMemberBuilder()
                .withName("entities2")
                .withLower(0)
                .withUpper(-1)
                .withTarget(e2)
                .withMemberType(MemberType.DERIVED)
                .withRelationKind(RelationKind.ASSOCIATION)
                .withGetterExpression("//TODO")
                .build();

        Operation operation1 = newOperationBuilder().withName("op1")
                .withOutput(newParameterBuilder().withName(QUERY_PARAM_1).withTarget(e2).withUpper(-1)
                        .withInput(queryInput)
                        .withIsQuery(true).build())
                .withBinding("op1")
                .withBody("//TODO")
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .build();
        Operation operation2 = newOperationBuilder().withName("op2")
                .withInput(newParameterBuilder().withName(QUERY_PARAM_2).withTarget(e2).withUpper(-1)
                        .withInput(queryInput)
                        .withIsQuery(true).build())
                .withOutput(newParameterBuilder().withName("output").withTarget(e2).withUpper(-1).build())
                .withBinding("op3")
                .withBody("//TODO")
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .build();
        Operation operation3 = newOperationBuilder().withName("op3")
                .withInput(newParameterBuilder().withName(QUERY_PARAM_2).withTarget(e2).withUpper(-1)
                        .withInput(queryInput)
                        .withIsQuery(true).build())
                .withOutput(newParameterBuilder().withName("output").withTarget(e2).withUpper(-1).build())
                .withBinding("op3")
                .withBody("//TODO")
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .build();
        final EntityType e1 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_1)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withAttributes(queryAttr1, queryAttr2, attribute3, attribute4)
                .withRelations(relation1, relation2)
                .withOperations(operation2, operation3)
                .build();
        useEntityType(e1).withMappedEntity(e1).withOperations(operation1).build();

        final EntityType e1child = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_1_CHILD)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withGeneralizations(newGeneralizationBuilder().withTarget(e1).build())
                .build();
        useEntityType(e1child).withMappedEntity(e1child).build();

        final TransferObjectType t2 = newTransferObjectTypeBuilder()
                .withName(TRANSFER_OBJECT_TYPE_NAME_2)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withAttributes(
                        newDataMemberBuilder().withName(QUERY_ATTRIBUTE_1).withDataType(str).withMemberType(MemberType.MAPPED).withBinding(attribute1E2)
                                .withInput(queryInput)
                                .withIsQuery(true).build(),
                        newDataMemberBuilder().withName("attribute2").withDataType(str).withMemberType(MemberType.MAPPED).withBinding(attribute2E2).build()
                )
                .build();
        useTransferObjectType(t2).withMappedEntity(e2).build();
        DataMember queryAttr1mapping = newDataMemberBuilder().withName(QUERY_ATTRIBUTE_1).withDataType(str)
                .withInput(queryInput)
                .withIsQuery(true).withMemberType(MemberType.MAPPED)
                .withBinding(queryAttr1).build();
        DataMember queryAttr2mapping = newDataMemberBuilder().withName(QUERY_ATTRIBUTE_2).withDataType(number)
                .withInput(queryInput)
                .withIsQuery(true).withMemberType(MemberType.MAPPED)
                .withBinding(queryAttr2).build();
        DataMember attribute3mapping = newDataMemberBuilder().withName("attribute3").withDataType(str).withMemberType(MemberType.MAPPED)
                .withBinding(attribute3).build();
        DataMember attribute4mapping = newDataMemberBuilder().withName("attribute4").withDataType(number).withMemberType(MemberType.MAPPED)
                .withBinding(attribute4).build();
        OneWayRelationMember relation1Mapping = newOneWayRelationMemberBuilder()
                .withName("entities1")
                .withLower(0)
                .withUpper(-1)
                .withTarget(t2)
                .withMemberType(MemberType.MAPPED)
                .withRelationKind(RelationKind.AGGREGATION)
                .withBinding(relation1)
                .build();

        Operation operation1Mapping = newOperationBuilder().withName("op1")
                .withOperationType(hu.blackbelt.judo.meta.esm.operation.OperationType.MAPPED)
                .withOutput(newParameterBuilder().withName(QUERY_PARAM_1).withTarget(e2).withUpper(-1)
                        .withInput(queryInput)
                        .withIsQuery(true).build())
                .withBinding("op1")
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .build();
        Operation operation2Mapping = newOperationBuilder().withName("op2")
                .withOperationType(hu.blackbelt.judo.meta.esm.operation.OperationType.MAPPED)
                .withInput(newParameterBuilder().withName(QUERY_PARAM_2).withTarget(e2).withUpper(-1)
                        .withInput(queryInput)
                        .withIsQuery(true).build())
                .withOutput(newParameterBuilder().withName("output").withTarget(e2).withUpper(-1).build())
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .withBinding("op3")
                .build();
        Operation operation3Mapping = newOperationBuilder().withName("op3")
                .withOperationType(hu.blackbelt.judo.meta.esm.operation.OperationType.MAPPED)
                .withInput(newParameterBuilder().withName(QUERY_PARAM_2).withTarget(e2).withUpper(-1)
                        .withInput(queryInput)
                        .withIsQuery(true).build())
                .withOutput(newParameterBuilder().withName("output").withTarget(e2).withUpper(-1).build())
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .withBinding("op3")
                .build();

        OneWayRelationMember queryRelation = newOneWayRelationMemberBuilder()
                .withName(QUERY_RELATION_1)
                .withLower(0)
                .withUpper(-1)
                .withTarget(t2)
                .withMemberType(MemberType.DERIVED)
                .withGetterExpression("//TODO")
                .withRelationKind(RelationKind.ASSOCIATION)
                .withBinding(relation2)
                .withIsQuery(true)
                .withInput(queryInput)
                .build();
        final TransferObjectType t1 = newTransferObjectTypeBuilder()
                .withName(TRANSFER_OBJECT_TYPE_NAME_1)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withMappedEntity(e1)
                .withAttributes(queryAttr1mapping, queryAttr2mapping, attribute3mapping, attribute4mapping)
                .withRelations(relation1Mapping, queryRelation)
                .withOperations(operation1Mapping, operation2Mapping, operation3Mapping)
                .build();

        Access access1 = newAccessBuilder().withName("t1s")
                .withTarget(t1)
                .withLower(0)
                .withUpper(-1)
                .withCreateable(true)
                .build();
        Access access2 = newAccessBuilder().withName("e1s")
                .withTarget(e1child)
                .withLower(0)
                .withUpper(-1)
                .withCreateable(true)
                .build();
        Access access3 = newAccessBuilder().withName("query_e1s")
                .withTarget(e1child)
                .withLower(0)
                .withUpper(-1)
                .withCreateable(true)
                .withIsQuery(true)
                .withInput(e1child)
                .build();

        useActorType(actor).withAccesses(access1, access2, access3).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(actor, t1, t2, e1, e2, str, number, queryInput, e1child).build();
        SimpleOrderModel.addUiElementsToTransferObjects(model);

        esmModel.addContent(model);

        transform();

        final Application application = allUi(Application.class)
        		.filter(a -> actor.getFQName().endsWith(a.getName()))
                .findAny().orElseThrow();


        assertFalse(application.getDataElements().stream()
        		.filter(e -> e instanceof AttributeType)
                .map(e -> (AttributeType) e).filter(c -> c.getName().equals(QUERY_ATTRIBUTE_1)).findAny().isPresent());

        assertFalse(application.getDataElements().stream()
        		.filter(e -> e instanceof AttributeType)
                .map(e -> (AttributeType) e).filter(c -> c.getName().equals(QUERY_ATTRIBUTE_2)).findAny().isPresent());

        assertFalse(application.getDataElements().stream()
        		.filter(e -> e instanceof OperationParameterType)
                .map(e -> (OperationParameterType) e).filter(c -> c.getName().equals(QUERY_PARAM_1)).findAny().isPresent());
        
        assertFalse(application.getDataElements().stream()
        		.filter(e -> e instanceof OperationParameterType)
                .map(e -> (OperationParameterType) e).filter(c -> c.getName().equals(QUERY_PARAM_2)).findAny().isPresent());

        assertFalse(application.getDataElements().stream()
        		.filter(e -> e instanceof RelationType)
                .map(e -> (RelationType) e).filter(c -> c.getName().equals(QUERY_RELATION_1)).findAny().isPresent());

        assertFalse(application.getDataElements().stream()
        		.filter(e -> e instanceof RelationType)
                .map(e -> (RelationType) e).filter(c -> c.getName().equals(access3.getName())).findAny().isPresent());

    }

}
