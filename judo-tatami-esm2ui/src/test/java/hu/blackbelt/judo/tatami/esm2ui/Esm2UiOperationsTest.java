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

import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.RelationKind;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.type.BooleanType;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.ui.ConfirmationType;
import hu.blackbelt.judo.meta.ui.*;
import hu.blackbelt.judo.meta.ui.data.*;
import hu.blackbelt.judo.tatami.client.utils.TransformationMode;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.Optional;

import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.*;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.*;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.*;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.*;
import static org.junit.jupiter.api.Assertions.*;

public class Esm2UiOperationsTest extends AbstractModelTest {
	@Override
	public String getModelName() {
		return "Model";
	}


    @ParameterizedTest(name = "{0}")
    @MethodSource("transformationModes")  // TODO: Change to transformationModes when ZETA is fully implemented
    void testCalculatePageActions(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);
        final String MODEL_NAME = "Model";
        final String ENTITY_TYPE_NAME_1 = "E1";
        final String ENTITY_TYPE_NAME_2 = "E2";
        final String ENTITY_TYPE_NAME_3 = "E3";
        final String ACTOR_TYPE_NAME = "Actor";

        ActorType actor = newActorTypeBuilder()
                .withName(ACTOR_TYPE_NAME)
                .withRealm("sandbox")
                .build();

        NumericType numeric = newNumericTypeBuilder().withName("numeric")
                .withPrecision(2).withScale(1).build();
        DataMember id1 = newDataMemberBuilder().withName("id").withDataType(numeric)
                .withMemberType(MemberType.STORED).build();
        DataMember id2 = newDataMemberBuilder().withName("id").withDataType(numeric)
                .withMemberType(MemberType.STORED).build();

        final EntityType e1 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_1)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withAttributes(id1)
                .build();
        useEntityType(e1).withMappedEntity(e1).build();

        final EntityType e2 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_2)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withAttributes(newDataMemberBuilder().withName("name").withDataType(numeric).build())
                .build();
        useEntityType(e2).withMappedEntity(e2).build();

        OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("e2s")
                .withCreateable(false).withUpdateable(false).withDeleteable(false).withTarget(e2).withUpper(-1)
                .withRelationKind(RelationKind.ASSOCIATION).withMemberType(MemberType.STORED).build();

        final EntityType e3 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_3)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withAttributes(id2)
                .build();
        useEntityType(e3).withMappedEntity(e3).build();

        OneWayRelationMember relation2 = newOneWayRelationMemberBuilder().withName("e3s")
                .withCreateable(true).withUpdateable(true).withDeleteable(true).withTarget(e3).withUpper(-1)
                .withRelationKind(RelationKind.ASSOCIATION).withMemberType(MemberType.STORED).build();
        OneWayRelationMember relation3 = newOneWayRelationMemberBuilder().withName("e3s_single")
                .withCreateable(true).withUpdateable(true).withDeleteable(true).withTarget(e3).withUpper(1)
                .withRelationKind(RelationKind.ASSOCIATION).withMemberType(MemberType.STORED).build();

        OneWayRelationMember relation4 = newOneWayRelationMemberBuilder().withName("e3sContainment")
                .withCreateable(true).withUpdateable(true).withDeleteable(true).withTarget(e3).withUpper(-1)
                .withRelationKind(RelationKind.COMPOSITION).withMemberType(MemberType.STORED).build();
        OneWayRelationMember relation5 = newOneWayRelationMemberBuilder()
                .withName("e3s_singleContainment")
                .withCreateable(true)
                .withUpdateable(true)
                .withDeleteable(true)
                .withTarget(e3)
                .withUpper(1)
                .withRelationKind(RelationKind.COMPOSITION)
                .withMemberType(MemberType.STORED)
                .build();
        OneWayRelationMember relation6 = newOneWayRelationMemberBuilder().withName("e3s_lazy_assoc")
                .withCreateable(false).withUpdateable(false).withDeleteable(false).withTarget(e3).withUpper(-1)
                .withRelationKind(RelationKind.ASSOCIATION).withMemberType(MemberType.STORED).build();

        useEntityType(e1).withRelations(relation, relation2, relation3, relation4, relation5, relation6).build();

        Access access1 = newAccessBuilder().withName("e1")
                .withTarget(e1)
                .withLower(0)
                .withUpper(-1)
                .withCreateable(true)
                .withUpdateable(true)
                .withDeleteable(true)
                .withExportable(true)
                .build();

        useActorType(actor).withAccesses(access1).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(actor, e1, e2, e3, numeric).build();

        SimpleOrderModel.addUiElementsToTransferObjects(model);

        esmModel.addContent(model);

        esmModel.getEsmModelResourceSupport().getStreamOfEsmUiTabularReferenceField()
                .filter(c -> c.getName().equals("e3s_lazy_assoc"))
                .forEach(t -> {
                    t.setRepresentationComponent("table");
                });

        transform();

        // Collect to list first to force EMF proxy resolution
        final Application application = allUi(Application.class).collect(java.util.stream.Collectors.toList()).stream()
                .filter(a -> actor.getFQName().endsWith(a.getName()))
                .findAny().orElseThrow();
        final RelationType uiAccess = allUi(RelationType.class).filter(r -> r.getName().equals(access1.getName()))
        		.findAny().orElseThrow();
        final RelationType uiRelation = allUi(RelationType.class).filter(r -> r.getName().equals(relation.getName()))
        		.findAny().orElseThrow();
        final RelationType uiRelation2 = allUi(RelationType.class).filter(r -> r.getName().equals(relation2.getName()))
        		.findAny().orElseThrow();
        final RelationType uiRelation3 = allUi(RelationType.class).filter(r -> r.getName().equals(relation3.getName()))
        		.findAny().orElseThrow();
        final RelationType uiRelation4 = allUi(RelationType.class).filter(r -> r.getName().equals(relation4.getName()))
        		.findAny().orElseThrow();
        final RelationType uiRelation5 = allUi(RelationType.class).filter(r -> r.getName().equals(relation5.getName()))
        		.findAny().orElseThrow();
        final RelationType uiRelation6 = allUi(RelationType.class).filter(r -> r.getName().equals(relation6.getName()))
        		.findAny().orElseThrow();

        final PageDefinition e1ViewPage = application.getPages().stream()
                .filter(p -> p.getDataElement().getName().equals(access1.getName()) && p.getName().endsWith("AccessViewPage"))
                .findAny().orElseThrow();

        assertFalse(e1ViewPage.getContainer().isTable());
        assertTrue(e1ViewPage.getContainer().isView());
        assertEquals(25, e1ViewPage.getActions().size());

        assertTrue(e1ViewPage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof BackActionDefinition 
        				&& a.getOwnerDataElement().equals(uiAccess)));
        assertTrue(e1ViewPage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof DeleteActionDefinition 
        				&& a.getOwnerDataElement().equals(uiAccess)));
        assertTrue(e1ViewPage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof RefreshActionDefinition 
        				&& a.getOwnerDataElement().equals(uiAccess)));
        assertTrue(e1ViewPage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof UpdateActionDefinition 
        				&& a.getOwnerDataElement().equals(uiAccess)));
        assertTrue(e1ViewPage.getActions().stream()
                .anyMatch(a -> a.getActionDefinition() instanceof CancelActionDefinition
                        && a.getOwnerDataElement().equals(uiAccess)));

        assertTrue(e1ViewPage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof OpenFormActionDefinition 
        				&& a.getOwnerDataElement().equals(uiAccess)));
        assertTrue(e1ViewPage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof OpenPageActionDefinition 
        				&& a.getOwnerDataElement().equals(uiAccess)));
        assertTrue(e1ViewPage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof DeleteActionDefinition 
        				&& a.getOwnerDataElement().equals(uiAccess)));
        assertTrue(e1ViewPage.getActions().stream()
                .anyMatch(a -> a.getActionDefinition() instanceof BulkDeleteActionDefinition
                                        && a.getOwnerDataElement().equals(uiAccess)));

        assertTrue(e1ViewPage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof OpenPageActionDefinition 
        				&& a.getName().endsWith("TableRowViewAction") 
        				&& a.getTargetDataElement().equals(uiRelation6)));
        assertTrue(e1ViewPage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof RefreshActionDefinition 
        				&& a.getOwnerDataElement().equals(uiAccess)));
        assertTrue(e1ViewPage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof OpenSelectorActionDefinition
        				&& a.getName().endsWith("AddSelectorOpenPageAction") 
        				&& a.getTargetDataElement().equals(uiRelation6)));
        assertTrue(e1ViewPage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof ClearActionDefinition 
        				&& a.getTargetDataElement().equals(uiRelation6)));
        assertTrue(e1ViewPage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof RemoveActionDefinition 
        				&& a.getTargetDataElement().equals(uiRelation6)));
        assertTrue(e1ViewPage.getActions().stream()
                .anyMatch(a -> a.getActionDefinition() instanceof BulkRemoveActionDefinition
                        && a.getTargetDataElement().equals(uiRelation6)));

        assertTrue(e1ViewPage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof OpenFormActionDefinition 
        				&& a.getTargetDataElement().equals(uiRelation5)));
        assertTrue(e1ViewPage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof OpenPageActionDefinition
        				&& a.getTargetDataElement().equals(uiRelation5)));
        assertTrue(e1ViewPage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof DeleteActionDefinition 
        				&& a.getOwnerDataElement().equals(uiAccess)));

        assertTrue(e1ViewPage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof OpenPageActionDefinition 
        				&& a.getTargetDataElement().equals(uiRelation)));
        assertTrue(e1ViewPage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof OpenPageActionDefinition 
        				&& a.getTargetDataElement().equals(uiRelation2)));
        assertTrue(e1ViewPage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof OpenPageActionDefinition 
        				&& a.getTargetDataElement().equals(uiRelation3)));
        assertTrue(e1ViewPage.getActions().stream()
                .anyMatch(a -> a.getActionDefinition() instanceof BulkRemoveActionDefinition));
        assertTrue(e1ViewPage.getActions().stream()
                .anyMatch(a -> a.getActionDefinition() instanceof ClearActionDefinition));

        final PageDefinition e1CreatePage = application.getPages().stream()
                .filter(p -> p.getDataElement().getName().equals(access1.getName()) && p.getName().endsWith("AccessFormPage"))
                .findAny().orElseThrow();

        assertFalse(e1CreatePage.getContainer().isTable());
        assertTrue(e1CreatePage.getContainer().isForm());
        assertEquals(14, e1CreatePage.getActions().size());
        
        assertTrue(e1CreatePage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof BackActionDefinition 
        				&& a.getOwnerDataElement().equals(uiAccess)));
        assertTrue(e1CreatePage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof CreateActionDefinition 
        				&& a.getOwnerDataElement().equals(uiAccess)));
        assertTrue(e1CreatePage.getActions().stream()
                .anyMatch(a -> a.getActionDefinition() instanceof GetTemplateActionDefinition));
        
        assertTrue(e1CreatePage.getActions().stream()
                .anyMatch(a -> a.getActionDefinition() instanceof FilterActionDefinition));


        // no navigation from create
        assertFalse(e1CreatePage.getActions().stream()
                .anyMatch(a -> a.getActionDefinition() instanceof OpenPageActionDefinition
         				&& a.getTargetDataElement().equals(uiRelation)));
        assertFalse(e1CreatePage.getActions().stream()
         		.anyMatch(a -> a.getActionDefinition() instanceof OpenPageActionDefinition
         				&& a.getTargetDataElement().equals(uiRelation2)));
        assertFalse(e1CreatePage.getActions().stream()
         		.anyMatch(a -> a.getActionDefinition() instanceof OpenPageActionDefinition
         				&& a.getTargetDataElement().equals(uiRelation3)));

        final PageDefinition e1TablePage = application.getPages().stream()
                .filter(p -> p.getDataElement().getName().equals(access1.getName()) && p.getName().endsWith("AccessTablePage"))
                .findAny().orElseThrow();

        assertTrue(e1TablePage.getContainer().isTable());
        assertEquals(8, e1TablePage.getActions().size());

        assertTrue(e1TablePage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof OpenFormActionDefinition 
        				&& a.getOwnerDataElement().equals(uiAccess)));
        assertTrue(e1TablePage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof RefreshActionDefinition 
        				&& a.getOwnerDataElement().equals(uiAccess)));
        assertTrue(e1TablePage.getActions().stream()
                .anyMatch(a -> a.getActionDefinition() instanceof ExportActionDefinition
                        && a.getOwnerDataElement().equals(uiAccess)));
        assertTrue(e1TablePage.getRelationType().getIsExportable());

        assertTrue(e1TablePage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof OpenPageActionDefinition 
        				&& a.getOwnerDataElement().equals(uiAccess)));
        assertTrue(e1TablePage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof RowDeleteActionDefinition
        				&& a.getOwnerDataElement().equals(uiAccess)));
        assertTrue(e1TablePage.getActions().stream()
                .anyMatch(a -> a.getActionDefinition() instanceof BulkDeleteActionDefinition
                                        && a.getOwnerDataElement().equals(uiAccess)));
        

        final PageDefinition uiRelation2TablePage = e1ViewPage.getActions().stream()
        	.filter(a -> a.getActionDefinition() instanceof OpenPageActionDefinition && a.getTargetDataElement().equals(uiRelation2))
        	.map(a -> a.getTargetPageDefinition())
        	.findFirst().orElseThrow();
        
    	final Table uiTable5 = 
        		allUi(Table.class)
        		.filter(a -> a.getPageContainer().equals(uiRelation2TablePage.getContainer()))
                //.filter(a -> a.getRelationType() != null && a.getRelationType().getName().equals(uiRelation2.getName()))
                .findAny().orElseThrow();
        
        assertEquals(3, uiTable5.getRowActionDefinitions().size());
        assertTrue(uiTable5.getRowActionDefinitions().stream()
        		.anyMatch(a -> a instanceof OpenPageActionDefinition));
        assertTrue(uiTable5.getRowActionDefinitions().stream()
        		.anyMatch(a -> a instanceof RowDeleteActionDefinition));
        assertTrue(uiTable5.getRowActionDefinitions().stream()
        		.anyMatch(a -> a instanceof RemoveActionDefinition));

        assertTrue(uiRelation2TablePage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof OpenFormActionDefinition 
        				&& a.getOwnerDataElement().equals(uiRelation2)));
        assertTrue(uiRelation2TablePage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof ClearActionDefinition 
        				&& a.getOwnerDataElement().equals(uiRelation2)));
	    assertTrue(uiRelation2TablePage.getActions().stream()
	    		.anyMatch(a -> a.getActionDefinition() instanceof OpenPageActionDefinition 
	    				&& a.getOwnerDataElement().equals(uiRelation2)));
        assertTrue(uiRelation2TablePage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof RefreshActionDefinition 
        				&& a.getOwnerDataElement().equals(uiRelation2)));

        assertEquals(3, uiRelation2TablePage.getContainer().getPageActionDefinitions().size());
        assertTrue(uiRelation2TablePage.getContainer().getPageActionDefinitions().stream()
        		.anyMatch(a -> a instanceof BackActionDefinition));
        assertTrue(uiRelation2TablePage.getContainer().getPageActionDefinitions().stream()
                .anyMatch(a -> a instanceof AddActionDefinition));
        assertTrue(uiRelation2TablePage.getContainer().getPageActionDefinitions().stream()
                .anyMatch(a -> a instanceof SetActionDefinition));

        final Optional<PageDefinition> uiRelation3ViewPage = e1ViewPage.getActions().stream()
                .filter(a -> a.getActionDefinition() instanceof OpenPageActionDefinition && a.getTargetDataElement().equals(uiRelation3))
                .map(a -> a.getTargetPageDefinition())
                .findFirst();
        assertTrue(uiRelation3ViewPage.isPresent());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("transformationModes")  // TODO: Change to transformationModes when ZETA is fully implemented
    void testCallOperationActions(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);
        StringType str = newStringTypeBuilder().withName("string").withMaxLength(8).build();
        BooleanType bool = newBooleanTypeBuilder().withName("boolean").build();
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

        Access access6 = newAccessBuilder().withName("access6")
                .withTarget(outputType)
                .withLower(0)
                .withUpper(1)
                .build();

        Operation operation1 = newOperationBuilder().withName("op1")
//                .withInput(newParameterBuilder().withName("input").withTarget(inputType).withLower(0).withUpper(-1).build())
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .withBinding("op1")
                .build();
        Operation operation2 = newOperationBuilder().withName("op2")
                .withOutput(newParameterBuilder().withName("output").withTarget(outputType).withLower(0).withUpper(1).build())
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .withBinding("op2")
                .build();
        Operation operation3 = newOperationBuilder().withName("op3")
                .withInput(newParameterBuilder().withName("input").withTarget(inputType).withLower(1).withUpper(1).build())
                .withOutput(newParameterBuilder().withName("output").withTarget(outputType).withLower(0).withUpper(-1).build())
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
                                        .withPostCallAccessNavigation(access6)
                                        .build())
                                .build()))
                .build();
        useEntityType(e1).withMappedEntity(e1).build();
        useEntityType(e1).withOperations(operation1, operation2).build();

        DataMember e2ID = newDataMemberBuilder().withName("id").withDataType(str).build();
        DataMember e2Enabled = newDataMemberBuilder().withName("enabled").withDataType(bool).withMemberType(MemberType.STORED).build();
        DataMember e2Hidden = newDataMemberBuilder().withName("hidden").withDataType(bool).withMemberType(MemberType.STORED).build();

        final EntityType e2 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_2)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withAttributes(e2ID, e2Enabled, e2Hidden)
                .withGeneralizations(newGeneralizationBuilder().withTarget(e1).build())
                .withTable(
                        newTransferObjectTableBuilder()
                                .withName("e2Table")
                                .withColumns(
                                        newDataColumnBuilder()
                                                .withName("id")
                                                .withLabel("id")
                                                .withDataFeature(e2ID).build())
                                .withTableOperations(
                                        newTableOperationBuilder()
                                                .withName("tableop1")
                                                .withIsBulk(true)
                                                .withOperationForm(newOperationFormBuilder()
                                                        .withName("op1")
                                                        .withOperation("op1")
                                                        .withLabel("op1")
                                                        .withConfirmationType(ConfirmationType.NONE)
                                                        .withTooltipText("Hey how are you?")
                                                        .build())
                                                .withOperation(operation1)
                                                .build()
                                )
                )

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
                                        .withEnabledBy(e2Enabled)
                                        .withConfirmationMessage("Teszt")
                                        .withConfirmationType(ConfirmationType.CONDITIONAL)
                                        .withConfirmationCondition(e2Enabled)
                                        .build(),
                                        newOperationFormBuilder()
                                        .withName("op2")
                                        .withOperation("op2")
                                        .withLabel("op2")
                                        .withHiddenBy(e2Hidden)
                                        .build())
                                .build()))
                .build();
        useEntityType(e2).withMappedEntity(e2).build();

        DataMember e3ID = newDataMemberBuilder().withName("name").withDataType(str).build();
        final EntityType e3 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_3)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withAttributes(e3ID)
                .withGeneralizations(newGeneralizationBuilder().withTarget(e2).build())
                .withTable(
                        newTransferObjectTableBuilder()
                                .withName("e3Table")
                                .withColumns(
                                        newDataColumnBuilder()
                                                .withName("name")
                                                .withLabel("name")
                                                .withDataFeature(e3ID).build()
                                )
                                .withRowOperations(
                                        newTableOperationBuilder()
                                                .withName("tableop3")
                                                .withOperationForm(newOperationFormBuilder()
                                                        .withName("op3")
                                                        .withOperation("op3")
                                                        .withTooltipText("row tooltip")
                                                        .withLabel("op3")
                                                        .withConfirmationType(ConfirmationType.NONE)
                                                        .build())
                                                .withOperation(operation3)
                                                .build()
                                )
                )
                .withView(
                        newTransferObjectViewBuilder()
                        .withName("e3View")
                        .withComponents(
                                newGroupBuilder()
                                .withName("g")
                                .withComponents(
                                        newOperationFormBuilder()
                                        .withName("op2")
                                        .withOperation("op2")
                                        .withTooltipText("op2 tooltip")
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
                .build();
        Access access2 = newAccessBuilder().withName("e2")
                .withTarget(e2)
                .withLower(0)
                .withUpper(-1)
                .withCreateable(false)
                .build();

        useActorType(actor).withAccesses(access2, access3, access6).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(actor, e1, e2, e3, inputType, outputType, str, bool).build();

        esmModel.addContent(model);

        transform();

        final Application application = allUi(Application.class).filter(a -> actor.getFQName().endsWith(a.getName()))
                .findAny().orElseThrow();
        final ClassType uiE1 = application.getDataElements().stream().filter(e -> e instanceof ClassType)
                .map(e -> (ClassType) e).filter(c -> c.getName().equals("E1"))
                .findAny().orElseThrow();
        final ClassType uiE2 = application.getDataElements().stream().filter(e -> e instanceof ClassType)
                .map(e -> (ClassType) e).filter(c -> c.getName().equals("E2"))
                .findAny().orElseThrow();
        final ClassType uiE3 = application.getDataElements().stream().filter(e -> e instanceof ClassType)
                .map(e -> (ClassType) e).filter(c -> c.getName().equals("E3"))
                .findAny().orElseThrow();

        final OperationType uiE1Op2 = uiE1.getOperations().stream()
                    .filter(c -> c.getName().equals(operation2.getName()))
                    .findAny().orElseThrow();
        assertTrue(uiE1Op2.getPostCallAccessNavigation() != null);
        assertEquals("Actor::access6::AccessViewPage", uiE1Op2.getPostCallAccessNavigation().getPageDefinition().getName());
        assertEquals("access6", uiE1Op2.getPostCallAccessNavigation().getAccessRelation().getName());

        final OperationType uiE2Op1 = uiE2.getOperations().stream()
                    .filter(c -> c.getName().equals(operation1.getName()))
                    .findAny().orElseThrow();
        final OperationType uiE2Op2 = uiE2.getOperations().stream()
                .filter(c -> c.getName().equals(operation2.getName()))
                .findAny().orElseThrow();
        final OperationType uiE3Op2 = uiE3.getOperations().stream()
                .filter(c -> c.getName().equals(operation2.getName()))
                .findAny().orElseThrow();
        final OperationType uiE3Op3 = uiE3.getOperations().stream()
                .filter(c -> c.getName().equals(operation3.getName()))
                .findAny().orElseThrow();

        final PageDefinition access2PageTable = application.getPages().stream()
                .filter(c -> c.getName().equals("Actor::e2::AccessTablePage"))
                .findAny().orElseThrow();
        assertEquals(1, (int) access2PageTable.getActions().stream().filter(Action::getIsBulkCallOperationAction).count());
        assertEquals(1, (int) access2PageTable.getActions().stream().filter(Action::getIsOpenPageAction).count());
        assertEquals(0, (int) access2PageTable.getActions().stream().filter(Action::getIsOpenSelectorAction).count());

        final PageDefinition access3PageTable = application.getPages().stream()
                .filter(c -> c.getName().equals("Actor::e3::AccessTablePage"))
                .findAny().orElseThrow();
        assertEquals(0, (int) access3PageTable.getActions().stream().filter(Action::getIsCallOperationAction).count());
        assertEquals(1, (int) access3PageTable.getActions().stream().filter(Action::getIsOpenPageAction).count());
        assertEquals(1, (int) access3PageTable.getActions().stream().filter(Action::getIsOpenSelectorAction).count());
        assertTrue(access3PageTable.getContainer().isTable());

        final PageDefinition e2op2OutputPage = application.getPages().stream()
                .filter(c -> c.getName().contains(e2.getName()) && c.getName().contains(operation2.getName() + "::Output::View"))
                .findAny().orElseThrow();
        assertTrue(e2op2OutputPage.getDataElement() instanceof OperationParameterType);
        OperationParameterType param2 = (OperationParameterType) e2op2OutputPage.getDataElement();
        assertEquals(uiE2Op2.getOutput(), param2);
        assertFalse(param2.isIsCollection());
        assertTrue(param2.isIsOptional());
        assertFalse(e2op2OutputPage.getContainer().isTable());

        final PageDefinition e3op2OutputPage = application.getPages().stream()
                .filter(c -> c.getName().contains(e3.getName()) && c.getName().contains(operation2.getName() + "::Output::View"))
                .findAny().orElseThrow();
        assertTrue(e2op2OutputPage.getDataElement() instanceof OperationParameterType);
        OperationParameterType param4 = (OperationParameterType) e3op2OutputPage.getDataElement();
        assertEquals(uiE3Op2.getOutput(), param4);
        assertFalse(param4.isIsCollection());
        assertTrue(param4.isIsOptional());

        final PageDefinition e3op3InputPage = application.getPages().stream()
                .filter(c -> c.getName().contains(e3.getName()) && c.getName().contains(operation3.getName() + "::Relation::Table::CallSelector"))
                .findAny().orElseThrow();
        assertTrue(e3op3InputPage.getDataElement() instanceof OperationType);
        OperationParameterType param5 = ((OperationType) e3op3InputPage.getDataElement()).getInput();
        assertEquals(uiE3Op3.getInput(), param5);
        assertFalse(param5.isIsCollection());
        assertFalse(param5.isIsOptional());

        final PageDefinition e3op3OutputPage = application.getPages().stream()
                .filter(c -> c.getName().equals(e3.getName() + "::e3View::" + operation3.getName() + "::Output::View"))
                .findAny().orElseThrow();
        assertTrue(e3op3OutputPage.getDataElement() instanceof OperationParameterType);
        OperationParameterType param6 = (OperationParameterType) e3op3OutputPage.getDataElement();
        assertEquals(uiE3Op3.getOutput(), param6);
        assertTrue(param6.isIsCollection());
        assertTrue(param6.isIsOptional());

        final Optional<CallOperationActionDefinition> callOp1 = allUi(CallOperationActionDefinition.class).filter(o -> o.getOperation().equals(uiE2Op1)).findFirst();
        assertTrue(callOp1.isPresent());
        final Optional<Button> button1 = allUi(Button.class).filter(b -> b.getActionDefinition().equals(callOp1.get()) && b.getDataElement().equals(uiE2Op1)).findAny();
        assertTrue(button1.isPresent());
        assertEquals(((Button) callOp1.get().eContainer()).getPageContainer(), button1.get().getPageContainer());

        final Optional<CallOperationActionDefinition> callOp2 = allUi(CallOperationActionDefinition.class).filter(o -> o.getOperation().equals(uiE2Op2)).findFirst();
        assertTrue(callOp2.isPresent());
        assertEquals(e2op2OutputPage, application.getPages().stream()
                .filter(c -> c.getName().contains(e2.getName()) && c.getName().contains(operation2.getName() + "::Output::View"))
                .findAny().orElseThrow());
        final Optional<Button> button2 = allUi(Button.class).filter(b -> b.getActionDefinition().equals(callOp2.get()) && b.getDataElement().equals(uiE2Op2)).findAny();
        assertTrue(button2.isPresent());
        assertEquals(((Button) callOp2.get().eContainer()).getPageContainer(), button2.get().getPageContainer());

        final Optional<CallOperationActionDefinition> callOp4 = allUi(CallOperationActionDefinition.class).filter(o -> o.getOperation().equals(uiE3Op2)).findAny();
        assertTrue(callOp4.isPresent());
        assertEquals(e3op2OutputPage, application.getPages().stream()
                .filter(c -> c.getName().contains(e3.getName()) && c.getName().contains(operation2.getName() + "::Output::View"))
                .findAny().orElseThrow());
        final Optional<Button> button4 = allUi(Button.class).filter(b -> b.getActionDefinition().equals(callOp4.get()) && b.getDataElement().equals(uiE3Op2)).findAny();
        assertTrue(button4.isPresent());
        assertEquals(((Button) callOp4.get().eContainer()).getPageContainer(), button4.get().getPageContainer());

        final Optional<CallOperationActionDefinition> callOp5 = allUi(CallOperationActionDefinition.class).filter(o -> o.getOperation().equals(uiE3Op3)).findAny();
        assertTrue(callOp5.isPresent());
        assertEquals(e3op3OutputPage, application.getPages().stream()
                .filter(c -> c.getName().equals(e3.getName() + "::e3View::" + operation3.getName() + "::Output::View"))
                .findAny().orElseThrow());
        assertEquals(e3op3OutputPage, allUi(Action.class).filter(a -> a.getIsCallOperationAction() && a.getActionDefinition().equals(callOp5.get())).findFirst().get().getTargetPageDefinition());
        final Optional<Button> button5 = allUi(Button.class).filter(b -> b.getActionDefinition().equals(callOp5.get()) && b.getDataElement().equals(uiE3Op3)).findAny();
        assertTrue(button5.isPresent());
        assertEquals(((Button) callOp5.get().eContainer()).getPageContainer(), button5.get().getPageContainer());
        assertEquals(List.of(
                "Hey how are you?",
                "op2 tooltip",
                "row tooltip"
        ), allUi(Button.class).filter(b -> b.getTooltipText() != null).map(b -> b.getTooltipText()).sorted().toList());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("transformationModes")  // TODO: Change to transformationModes when ZETA is fully implemented
    void testClonePages(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);
        StringType str = newStringTypeBuilder().withName("string").withMaxLength(8).build();
        NumericType number = newNumericTypeBuilder().withName("number").withPrecision(2).withScale(1).build();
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

        ActorType actor = newActorTypeBuilder()
                .withName(ACTOR_TYPE_NAME)
                .withRealm("sandbox")
                .build();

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

        DataMember stored1mapping = newDataMemberBuilder().withName("stored").withDataType(str).withMemberType(MemberType.MAPPED)
                .withBinding(stored1).build();
        final TransferObjectType t1 = newTransferObjectTypeBuilder()
                .withName(TRANSFER_OBJECT_TYPE_NAME_1)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .build();
        useTransferObjectType(t1).withMappedEntity(e1)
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
                .withBinding(stored2).build();
        DataMember derived2mapping = newDataMemberBuilder().withName("derived2").withDataType(number).withGetterExpression("1+1").withMemberType(MemberType.MAPPED)
                .withBinding(derived2).build();
        DataMember transientMember = newDataMemberBuilder().withName("transient").withDataType(str).withMemberType(MemberType.TRANSIENT).build();
        final TransferObjectType t3 = newTransferObjectTypeBuilder()
                .withName(TRANSFER_OBJECT_TYPE_NAME_3)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withGeneralizations(newGeneralizationBuilder().withTarget(t2).build())
                .build();
        useTransferObjectType(t3).withMappedEntity(e3)
            .withAttributes(stored2mapping, derived2mapping, transientMember).build();
        final TransferObjectType t4 = newTransferObjectTypeBuilder()
                .withName(TRANSFER_OBJECT_TYPE_NAME_4)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withAttributes(newDataMemberBuilder().withName("mapped").withBinding(stored3).withMemberType(MemberType.MAPPED).withDataType(str).build())
                .build();
        useTransferObjectType(t4).withMappedEntity(e4).build();

        Access access1 = newAccessBuilder().withName("t1")
                .withTarget(t1)
                .withLower(0)
                .withUpper(-1)
                .withCreateable(true)
                .withUpdateable(true)
                .withDeleteable(true)
                .build();

        Access access2 = newAccessBuilder().withName("t3")
                .withTarget(t3)
                .withLower(0)
                .withUpper(-1)
                .withCreateable(true)
                .withUpdateable(true)
                .withDeleteable(true)
                .build();

        OneWayRelationMember relation1 = newOneWayRelationMemberBuilder()
                .withName("transientRelation")
                .withLower(0)
                .withUpper(-1)
                .withTarget(t4)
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
                .withCreateable(true)
                .withUpdateable(true)
                .withDeleteable(true)
                .withExportable(true)
                .build();
        OneWayRelationMember relation3 = newOneWayRelationMemberBuilder()
                .withName("mapped")
                .withLower(0)
                .withUpper(-1)
                .withTarget(t4)
                .withMemberType(MemberType.MAPPED)
                .withRelationKind(RelationKind.ASSOCIATION)
                .withCreateable(true)
                .withUpdateable(true)
                .withDeleteable(true)
                .withBinding(relation2)
                .build();
        OneWayRelationMember relation4 = newOneWayRelationMemberBuilder()
                .withName("derived")
                .withLower(0)
                .withUpper(1)
                .withTarget(t4)
                .withMemberType(MemberType.DERIVED)
                .withRelationKind(RelationKind.AGGREGATION)
                .withCreateable(true)
                .withUpdateable(true)
                .withDeleteable(true)
                .withGetterExpression("self.mapped!head()")
                .build();
        useEntityType(e1).withRelations(relation2).build();
        useTransferObjectType(t1).withRelations(relation1, relation3, relation4).build();

        useActorType(actor).withAccesses(access1, access2).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(actor, t1, t2, t3, t4, e1, e2, e3, e4, str, number).build();

        SimpleOrderModel.addUiElementsToTransferObjects(model);

        esmModel.addContent(model);

        transform();

        final Application application = allUi(Application.class).filter(a -> actor.getFQName().endsWith(a.getName()))
                .findAny().orElseThrow();

        final ClassType uiT1 = application.getDataElements().stream().filter(e -> e instanceof ClassType)
                .map(e -> (ClassType) e).filter(c -> c.getName().equals("T1"))
                .findAny().orElseThrow();

        final ClassType uiT3 = application.getDataElements().stream().filter(e -> e instanceof ClassType)
                .map(e -> (ClassType) e).filter(c -> c.getName().equals("T3"))
                .findAny().orElseThrow();

        RelationType uiRelation1 = uiT1.getRelations().stream().filter(r -> r.getName().equals(relation1.getName()))
        		.findAny().orElseThrow();

        RelationType uiRelation3 = uiT1.getRelations().stream().filter(r -> r.getName().equals(relation3.getName()))
        		.findAny().orElseThrow();

        RelationType uiRelation4 = uiT1.getRelations().stream().filter(r -> r.getName().equals(relation4.getName()))
        		.findAny().orElseThrow();

        RelationType uiRelation1inherited = uiT3.getRelations().stream().filter(r -> r.getName().equals(relation1.getName()))
        		.findAny().orElseThrow();

        RelationType uiRelation2inherited = uiT3.getRelations().stream().filter(r -> r.getName().equals(relation3.getName()))
        		.findAny().orElseThrow();

        RelationType uiRelation3inherited = uiT3.getRelations().stream().filter(r -> r.getName().equals(relation4.getName()))
        		.findAny().orElseThrow();

        final PageDefinition rel1Page = application.getPages().stream()
                .filter(c -> c.getName().equals("T1::" + relation1.getName() + "::RelationViewPage"))
                .findAny().orElseThrow();
        assertEquals(uiRelation1, rel1Page.getDataElement());

        final PageDefinition rel3Page = application.getPages().stream()
                .filter(c -> c.getName().equals("T1::" + relation3.getName() + "::RelationViewPage"))
                .findAny().orElseThrow();
        assertEquals(uiRelation3, rel3Page.getDataElement());

        final PageDefinition rel3PageCreate = application.getPages().stream()
                .filter(c -> c.getName().equals("T1::" + relation3.getName() + "::RelationFormPage"))
                .findAny().orElseThrow();
        assertEquals(uiRelation3, rel3PageCreate.getDataElement());

        final PageDefinition rel3PageTable = application.getPages().stream()
                .filter(c -> c.getName().equals("T1::" + relation3.getName() + "::RelationTablePage"))
                .findAny().orElseThrow();
        assertEquals(uiRelation3, rel3PageTable.getDataElement());

        final PageDefinition rel4Page = application.getPages().stream()
                .filter(c -> c.getName().equals("T1::" + relation4.getName() + "::RelationViewPage"))
                .findAny().orElseThrow();
        assertEquals(uiRelation4, rel4Page.getDataElement());
    }

}
