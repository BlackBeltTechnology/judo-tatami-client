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

import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.impl.BufferedSlf4jLogger;
import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.RelationKind;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.type.BooleanType;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.ui.ConfirmationType;
import hu.blackbelt.judo.meta.ui.*;
import hu.blackbelt.judo.meta.ui.data.*;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.junit.jupiter.api.*;

import java.io.File;
import java.lang.Class;
import java.util.List;
import java.util.*;
import java.util.stream.*;

import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.*;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.*;
import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.calculateEsmValidationScriptURI;
import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.validateEsm;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.SaveArguments.esmSaveArgumentsBuilder;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.buildEsmModel;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.*;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.*;
import static hu.blackbelt.judo.meta.ui.runtime.UiEpsilonValidator.calculateUiValidationScriptURI;
import static hu.blackbelt.judo.meta.ui.runtime.UiEpsilonValidator.validateUi;
import static hu.blackbelt.judo.meta.ui.runtime.UiModel.SaveArguments.uiSaveArgumentsBuilder;
import static hu.blackbelt.judo.meta.ui.runtime.UiModel.buildUiModel;
import static hu.blackbelt.judo.tatami.esm2ui.Esm2Ui.executeEsm2UiTransformation;
import static org.junit.jupiter.api.Assertions.*;

public class Esm2UiOperationsTest extends AbstractModelTest {
	@Override
	public String getModelName() {
		return "Model";
	}


    @Test
    void testCalculatePageActions() throws Exception {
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

        OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("e2s").withTargetDefinedCRUD(false)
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

        OneWayRelationMember relation2 = newOneWayRelationMemberBuilder().withName("e3s").withTargetDefinedCRUD(false)
                .withCreateable(true).withUpdateable(true).withDeleteable(true).withTarget(e3).withUpper(-1)
                .withRelationKind(RelationKind.ASSOCIATION).withMemberType(MemberType.STORED).build();
        OneWayRelationMember relation3 = newOneWayRelationMemberBuilder().withName("e3s_single").withTargetDefinedCRUD(false)
                .withCreateable(true).withUpdateable(true).withDeleteable(true).withTarget(e3).withUpper(1)
                .withRelationKind(RelationKind.ASSOCIATION).withMemberType(MemberType.STORED).build();

        OneWayRelationMember relation4 = newOneWayRelationMemberBuilder().withName("e3sContainment").withTargetDefinedCRUD(false)
                .withCreateable(true).withUpdateable(true).withDeleteable(true).withTarget(e3).withUpper(-1)
                .withRelationKind(RelationKind.COMPOSITION).withMemberType(MemberType.STORED).build();
        OneWayRelationMember relation5 = newOneWayRelationMemberBuilder().withName("e3s_singleContainment").withTargetDefinedCRUD(false)
                .withCreateable(true).withUpdateable(true).withDeleteable(true).withTarget(e3).withUpper(1)
                .withRelationKind(RelationKind.COMPOSITION).withMemberType(MemberType.STORED).build();
        OneWayRelationMember relation6 = newOneWayRelationMemberBuilder().withName("e3s_lazy_assoc").withTargetDefinedCRUD(false)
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
                .withTargetDefinedCRUD(false)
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
                    t.setTargetDefinedTabular(false);
                });

        transform();

        final Application application = allUi(Application.class).filter(a -> actor.getFQName().endsWith(a.getName()))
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
                .filter(p -> p.getDataElement().getName().equals(access1.getName()) && p.getName().endsWith("Access::View::Page"))
                .findAny().orElseThrow();

        
        // List<Action> actions = e1ViewPage.getActions();

        assertEquals(21, e1ViewPage.getActions().size());

        assertTrue(e1ViewPage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof BackActionDefinition 
        				&& a.getTargetDataElement().equals(uiAccess)));
        assertTrue(e1ViewPage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof DeleteActionDefinition 
        				&& a.getTargetDataElement().equals(uiAccess)));
        assertTrue(e1ViewPage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof RefreshActionDefinition 
        				&& a.getTargetDataElement().equals(uiAccess)));
        assertTrue(e1ViewPage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof UpdateActionDefinition 
        				&& a.getTargetDataElement().equals(uiAccess)));

        assertTrue(e1ViewPage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof CreateActionDefinition 
        				&& a.getTargetDataElement().equals(uiRelation4)));
        assertTrue(e1ViewPage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof OpenPageActionDefinition 
        				&& a.getTargetDataElement().equals(uiRelation4)));
        assertTrue(e1ViewPage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof DeleteActionDefinition 
        				&& a.getTargetDataElement().equals(uiRelation4)));

        assertTrue(e1ViewPage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof OpenPageActionDefinition 
        				&& a.getName().endsWith("TableRowViewAction") 
        				&& a.getTargetDataElement().equals(uiRelation6)));
        assertTrue(e1ViewPage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof RefreshActionDefinition 
        				&& a.getTargetDataElement().equals(uiRelation6)));
        assertTrue(e1ViewPage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof OpenPageActionDefinition 
        				&& a.getName().endsWith("AddSelectorOpenPageAction") 
        				&& a.getTargetDataElement().equals(uiRelation6)));
        assertTrue(e1ViewPage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof ClearActionDefinition 
        				&& a.getTargetDataElement().equals(uiRelation6)));
        assertTrue(e1ViewPage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof FilterActionDefinition 
        				&& a.getTargetDataElement().equals(uiRelation6)));
        assertTrue(e1ViewPage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof RemoveActionDefinition 
        				&& a.getTargetDataElement().equals(uiRelation6)));
        assertTrue(e1ViewPage.getActions().stream()
                .anyMatch(a -> a.getActionDefinition() instanceof SortActionDefinition
                        && a.getTargetDataElement().equals(uiRelation6)));
        assertTrue(e1ViewPage.getActions().stream()
                .anyMatch(a -> a.getActionDefinition() instanceof PaginateActionDefinition
                        && a.getTargetDataElement().equals(uiRelation6)));

        assertTrue(e1ViewPage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof CreateActionDefinition 
        				&& a.getTargetDataElement().equals(uiRelation5)));
        assertTrue(e1ViewPage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof OpenPageActionDefinition
        				&& a.getTargetDataElement().equals(uiRelation5)));
        assertTrue(e1ViewPage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof DeleteActionDefinition 
        				&& a.getTargetDataElement().equals(uiRelation5)));

        assertTrue(e1ViewPage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof OpenPageActionDefinition 
        				&& a.getTargetDataElement().equals(uiRelation)));
        assertTrue(e1ViewPage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof OpenPageActionDefinition 
        				&& a.getTargetDataElement().equals(uiRelation2)));
        assertTrue(e1ViewPage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof OpenPageActionDefinition 
        				&& a.getTargetDataElement().equals(uiRelation3)));        
        
        final PageDefinition e1CreatePage = application.getPages().stream()
                .filter(p -> p.getDataElement().getName().equals(access1.getName()) && p.getName().endsWith("Access::Form::Page"))
                .findAny().orElseThrow();

        //actions = e1CreatePage.getActions();
        assertEquals(3, e1CreatePage.getActions().size());
        
        assertTrue(e1CreatePage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof BackActionDefinition 
        				&& a.getTargetDataElement().equals(uiAccess)));
        assertTrue(e1CreatePage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof CreateActionDefinition 
        				&& a.getTargetDataElement().equals(uiAccess)));
        assertTrue(e1CreatePage.getActions().stream()
                .anyMatch(a -> a.getActionDefinition() instanceof GetTemplateActionDefinition
                        && a.getTargetDataElement().equals(uiAccess)));

        // assertTrue(e1CreatePage.getActions().stream(
        // 		).anyMatch(a -> a.getActionDefinition() instanceof OpenPageActionDefinition 
        // 				&& a.getTargetDataElement().equals(uiRelation)));
        // assertTrue(e1CreatePage.getActions().stream()
        // 		.anyMatch(a -> a.getActionDefinition() instanceof OpenPageActionDefinition 
        // 				&& a.getTargetDataElement().equals(uiRelation2)));
        // assertTrue(e1CreatePage.getActions().stream()
        // 		.anyMatch(a -> a.getActionDefinition() instanceof OpenPageActionDefinition 
        // 				&& a.getTargetDataElement().equals(uiRelation3)));

        final PageDefinition e1TablePage = application.getPages().stream()
                .filter(p -> p.getDataElement().getName().equals(access1.getName()) && p.getName().endsWith("Access::Table::Page"))
                .findAny().orElseThrow();

        //actions = e1TablePage.getActions();
        assertEquals(9, e1TablePage.getActions().size());

        assertTrue(e1TablePage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof CreateActionDefinition 
        				&& a.getTargetDataElement().equals(uiAccess)));
        assertTrue(e1TablePage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof RefreshActionDefinition 
        				&& a.getTargetDataElement().equals(uiAccess)));
        assertTrue(e1TablePage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof FilterActionDefinition 
        				&& a.getTargetDataElement().equals(uiAccess)));
        assertTrue(e1TablePage.getActions().stream()
                .anyMatch(a -> a.getActionDefinition() instanceof SortActionDefinition
                        && a.getTargetDataElement().equals(uiAccess)));
        assertTrue(e1TablePage.getActions().stream()
                .anyMatch(a -> a.getActionDefinition() instanceof PaginateActionDefinition
                        && a.getTargetDataElement().equals(uiAccess)));

        assertTrue(e1TablePage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof OpenPageActionDefinition 
        				&& a.getTargetDataElement().equals(uiAccess)));
        assertTrue(e1TablePage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof DeleteActionDefinition 
        				&& a.getTargetDataElement().equals(uiAccess)));
        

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
        		.anyMatch(a -> a instanceof DeleteActionDefinition));
        assertTrue(uiTable5.getRowActionDefinitions().stream()
        		.anyMatch(a -> a instanceof RemoveActionDefinition));

        //PageContainer pageContainer =  ((Table)uiTable5).getPageContainer();
        //PageDefinition pageDefinition = allUi(PageDefinition.class).filter(p -> p.getContainer().equals(((Table)uiTable5).getPageContainer())).findAny().orElseThrow();
       
        //actions = uiRelation2TablePage.getActions();

        assertTrue(uiRelation2TablePage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof CreateActionDefinition 
        				&& a.getTargetDataElement().equals(uiRelation2)));
        assertTrue(uiRelation2TablePage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof ClearActionDefinition 
        				&& a.getTargetDataElement().equals(uiRelation2)));
//        assertTrue(uiRelation2TablePage.getActions().stream()
//        		.anyMatch(a -> a.getActionDefinition() instanceof AddActionDefinition 
//        				&& a.getTargetDataElement().equals(uiRelation2)));
	    assertTrue(uiRelation2TablePage.getActions().stream()
	    		.anyMatch(a -> a.getActionDefinition() instanceof OpenPageActionDefinition 
	    				&& a.getTargetDataElement().equals(uiRelation2)));
        assertTrue(uiRelation2TablePage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof RefreshActionDefinition 
        				&& a.getTargetDataElement().equals(uiRelation2)));
        assertTrue(uiRelation2TablePage.getActions().stream()
        		.anyMatch(a -> a.getActionDefinition() instanceof FilterActionDefinition 
        				&& a.getTargetDataElement().equals(uiRelation2)));

        assertEquals(6, uiRelation2TablePage.getContainer().getPageActionDefinitions().size());
        assertTrue(uiRelation2TablePage.getContainer().getPageActionDefinitions().stream()
        		.anyMatch(a -> a instanceof CreateActionDefinition));
        assertTrue(uiRelation2TablePage.getContainer().getPageActionDefinitions().stream()
        		.anyMatch(a -> a instanceof ClearActionDefinition));
        assertTrue(uiRelation2TablePage.getContainer().getPageActionDefinitions().stream()
        		.anyMatch(a -> a instanceof OpenPageActionDefinition));
        assertTrue(uiRelation2TablePage.getContainer().getPageActionDefinitions().stream()
        		.anyMatch(a -> a instanceof RefreshActionDefinition));
        assertTrue(uiRelation2TablePage.getContainer().getPageActionDefinitions().stream()
        		.anyMatch(a -> a instanceof FilterActionDefinition));

        final PageDefinition e2TablePage = application.getPages().stream()
                .filter(p -> p.getDataElement().getName().equals(relation.getName()))
                .findAny().orElseThrow();

        /*
        final PageDefinition uiRelation3TablePage = e1ViewPage.getActions().stream()
            	.filter(a -> a.getActionDefinition() instanceof OpenPageActionDefinition && a.getTargetDataElement().equals(uiRelation3))
            	.map(a -> a.getTargetPageDefinition())
            	.findFirst().orElseThrow();
        
        final Table uiTable6 = allUi(Table.class)
        		.filter(a -> a.getPageContainer().equals(uiRelation3TablePage.getContainer()))
//                .filter(a -> a.getName().equals(e3.getName()) && a.getRelationType().equals(uiRelation3))
                .findAny().orElseThrow();
        assertEquals(2, uiTable6.getRowActionDefinitions().size());
        assertTrue(uiTable6.getRowActionDefinitions().stream().anyMatch(a -> a instanceof OpenPageActionDefinition));
        assertTrue(uiTable6.getRowActionDefinitions().stream().anyMatch(a -> a instanceof DeleteActionDefinition));
		

        //pageContainer =  ((Table)uiTable6).getPageContainer();
        //pageDefinition = allUi(PageDefinition.class).filter(p -> p.getContainer().equals(((Table)uiTable6).getPageContainer())).findAny().orElseThrow();        
        //actions = pageDefinition.getActions().stream().collect(Collectors.toList());

        assertEquals(6, uiRelation3TablePage.getActions().size());
        assertTrue(uiRelation3TablePage.getActions().stream()
        		.anyMatch(a -> a instanceof CreateActionDefinition && a.getTargetDataElement().equals(uiRelation3)));
        assertTrue(uiRelation3TablePage.getActions().stream()
        		.anyMatch(a -> a instanceof UnsetActionDefinition && a.getTargetDataElement().equals(uiRelation3)));
        assertTrue(uiRelation3TablePage.getActions().stream()
        		.anyMatch(a -> a instanceof RefreshActionDefinition && a.getTargetDataElement().equals(uiRelation3)));
        assertTrue(uiRelation3TablePage.getActions().stream()
        		.anyMatch(a -> a instanceof FilterActionDefinition && a.getTargetDataElement().equals(uiRelation3)));
		*/
    }

    @Test
    void testCallOperationActions() throws Exception {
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

        Operation operation1 = newOperationBuilder().withName("op1")
                .withInput(newParameterBuilder().withName("input").withTarget(inputType).withLower(0).withUpper(-1).build())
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
                                        .build())
                                .build()))
                .build();
        useEntityType(e1).withMappedEntity(e1).build();
        useEntityType(e1).withOperations(operation1,operation2).build();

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
                                                .withDataFeature(e2ID).build()))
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
                                                .withDataFeature(e3ID).build()))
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

        final OperationType uiE2Op1 = uiE2.getOperations().stream()
                    .filter(c -> c.getName().equals(operation1.getName()))
                    .findAny().orElseThrow();
        final OperationType uiE2Op2 = uiE2.getOperations().stream()
                .filter(c -> c.getName().equals(operation2.getName()))
                .findAny().orElseThrow();
        final OperationType uiE3Op1 = uiE3.getOperations().stream()
                .filter(c -> c.getName().equals(operation1.getName()))
                .findAny().orElseThrow();
        final OperationType uiE3Op2 = uiE3.getOperations().stream()
                .filter(c -> c.getName().equals(operation2.getName()))
                .findAny().orElseThrow();
        final OperationType uiE3Op3 = uiE3.getOperations().stream()
                .filter(c -> c.getName().equals(operation3.getName()))
                .findAny().orElseThrow();

        final PageDefinition access2PageTable = application.getPages().stream()
                .filter(c -> c.getName().equals("Actor::e2::Access::Table::Page"))
                .findAny().orElseThrow();
        assertEquals(1, (int) access2PageTable.getActions().stream().filter(Action::getIsCallOperationAction).count());
        assertEquals(2, (int) access2PageTable.getActions().stream().filter(Action::getIsOpenPageAction).count());

        final PageDefinition access3PageTable = application.getPages().stream()
                .filter(c -> c.getName().equals("Actor::e3::Access::Table::Page"))
                .findAny().orElseThrow();
        assertEquals(1, (int) access3PageTable.getActions().stream().filter(Action::getIsCallOperationAction).count());
        assertEquals(3, (int) access3PageTable.getActions().stream().filter(Action::getIsOpenPageAction).count());

        
        /*
         * //!!!!
         * 
         */

        /*
        final PageDefinition e2op1InputPage = application.getPages().stream()
                .filter(c -> c.getName().contains(e2.getName()) && c.getName().contains(operation1.getName() + "::Input::Table::Page"))
                .findAny().orElseThrow();
        assertTrue(e2op1InputPage.getDataElement() instanceof OperationParameterType);
        OperationParameterType param1 = (OperationParameterType) e2op1InputPage.getDataElement();
        assertEquals(uiE2Op1.getInput(), param1);
        assertTrue(param1.isIsCollection());
        assertTrue(param1.isIsOptional());

        final PageDefinition e2op2OutputPage = application.getPages().stream()
                .filter(c -> c.getName().contains(e2.getName()) && c.getName().contains(operation2.getName() + "::Output::View::Page"))
                .findAny().orElseThrow();
        assertTrue(e2op2OutputPage.getDataElement() instanceof OperationParameterType);
        OperationParameterType param2 = (OperationParameterType) e2op2OutputPage.getDataElement();
        assertEquals(uiE2Op2.getOutput(), param2);
        assertFalse(param2.isIsCollection());
        assertTrue(param2.isIsOptional());

        final PageDefinition e3op1InputPage = application.getPages().stream()
                .filter(c -> c.getName().contains(e3.getName()) && c.getName().contains(operation1.getName() + "::Input::Table::Page"))
                .findAny().orElseThrow();
        assertTrue(e2op1InputPage.getDataElement() instanceof OperationParameterType);
        OperationParameterType param3 = (OperationParameterType) e3op1InputPage.getDataElement();
        assertEquals(uiE3Op1.getInput(), param3);
        assertTrue(param3.isIsCollection());
        assertTrue(param3.isIsOptional());

        final PageDefinition e3op2OutputPage = application.getPages().stream()
                .filter(c -> c.getName().contains(e3.getName()) && c.getName().contains(operation2.getName() + "::Output::View::Page"))
                .findAny().orElseThrow();
        assertTrue(e2op2OutputPage.getDataElement() instanceof OperationParameterType);
        OperationParameterType param4 = (OperationParameterType) e3op2OutputPage.getDataElement();
        assertEquals(uiE3Op2.getOutput(), param4);
        assertFalse(param4.isIsCollection());
        assertTrue(param4.isIsOptional());

        final PageDefinition e3op3InputPage = application.getPages().stream()
                .filter(c -> c.getName().contains(e3.getName()) && c.getName().contains(operation3.getName() + "::Input::Table::Page"))
                .findAny().orElseThrow();
        assertTrue(e3op3InputPage.getDataElement() instanceof OperationParameterType);
        OperationParameterType param5 = (OperationParameterType) e3op3InputPage.getDataElement();
        assertEquals(uiE3Op3.getInput(), param5);
        assertFalse(param5.isIsCollection());
        assertFalse(param5.isIsOptional());

        final PageDefinition e3op3OutputPage = application.getPages().stream()
                .filter(c -> c.getName().contains(e3.getName()) && c.getName().contains(operation3.getName() + "::Output::View::Page"))
                .findAny().orElseThrow();
        assertTrue(e3op3OutputPage.getDataElement() instanceof OperationParameterType);
        OperationParameterType param6 = (OperationParameterType) e3op3OutputPage.getDataElement();
        assertEquals(uiE3Op3.getOutput(), param6);
        assertTrue(param6.isIsCollection());
        assertTrue(param6.isIsOptional());
		*/

        
        /*
         * //!!!!
         * 
         */
        /*
        final Optional<CallOperationActionDefinition> callOp1 = allUi(CallOperationActionDefinition.class).filter(o -> o.getOperation().equals(uiE2Op1))
                .findAny().orElseThrow();
        assertTrue(callOp1.isPresent());
        assertEquals(e2op1InputPage, callOp1.getInputParameterPage());
        final Optional<Button> button1 = allUi(Button.class).filter(b -> b.getActionDefinition().equals(callOp1) && b.getDataElement().equals(uiE2Op1)).findAny().orElseThrow();
        assertTrue(button1.isPresent());
//        assertEquals(callOp1.eContainer(), button1.getPageDefinition());

        final Optional<CallOperationActionDefinition> callOp2 = allUi(CallOperationActionDefinition.class).filter(o -> o.getOperation().equals(uiE2Op2))
                .findAny().orElseThrow();
        assertTrue(callOp2.isPresent());
        assertEquals(e2op2OutputPage, callOp2.getOutputParameterPage());
        final Optional<Button> button2 = allUi(Button.class).filter(b -> b.getActionDefinition().equals(callOp2) && b.getDataElement().equals(uiE2Op2)).findAny().orElseThrow();
        assertTrue(button2.isPresent());
//        assertEquals(callOp2.eContainer(), button2.getPageDefinition());

        final Optional<CallOperationActionDefinition> callOp3 = allUi(CallOperationActionDefinition.class).filter(o -> o.getOperation().equals(uiE3Op1))
                .findAny().orElseThrow();
        assertTrue(callOp3.isPresent());
        assertEquals(e3op1InputPage, callOp3.getInputParameterPage());
        final Optional<Button> button3 = allUi(Button.class).filter(b -> b.getActionDefinition().equals(callOp3) && b.getDataElement().equals(uiE3Op1)).findAny().orElseThrow();
        assertTrue(button3.isPresent());
//        assertEquals(callOp3.eContainer(), button3.getPageDefinition());

        final Optional<CallOperationActionDefinition> callOp4 = allUi(CallOperationActionDefinition.class).filter(o -> o.getOperation().equals(uiE3Op2))
                .findAny().orElseThrow();
        assertTrue(callOp4.isPresent());
        assertEquals(e3op2OutputPage, callOp4.getOutputParameterPage());
        final Optional<Button> button4 = allUi(Button.class).filter(b -> b.getActionDefinition().equals(callOp4) && b.getDataElement().equals(uiE3Op2)).findAny().orElseThrow();
        assertTrue(button4.isPresent());
//        assertEquals(callOp4.eContainer(), button4.getPageDefinition());

        final Optional<CallOperationActionDefinition> callOp5 = allUi(CallOperationActionDefinition.class).filter(o -> o.getOperation().equals(uiE3Op3))
                .findAny().orElseThrow();
        assertTrue(callOp5.isPresent());
        assertEquals(e3op3OutputPage, callOp5.getOutputParameterPage());
        assertEquals(e3op3InputPage, callOp5.getInputParameterPage());
        final Optional<Button> button5 = allUi(Button.class).filter(b -> b.getActionDefinition().equals(callOp5) && b.getDataElement().equals(uiE3Op3)).findAny().orElseThrow();
        assertTrue(button5.isPresent());
//        assertEquals(callOp5.eContainer(), button5.getPageDefinition());
         */
    }

    @Test
    void testClonePages() throws Exception {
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
                .withTargetDefinedCRUD(false)
                .build();

        Access access2 = newAccessBuilder().withName("t3")
                .withTarget(t3)
                .withLower(0)
                .withUpper(-1)
                .withCreateable(true)
                .withUpdateable(true)
                .withDeleteable(true)
                .withTargetDefinedCRUD(false)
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
                .withTargetDefinedCRUD(false)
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
                .withTargetDefinedCRUD(false)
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
                .withTargetDefinedCRUD(false)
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

        RelationType uiRelation2 = uiT1.getRelations().stream().filter(r -> r.getName().equals(relation3.getName()))
        		.findAny().orElseThrow();

        RelationType uiRelation3 = uiT1.getRelations().stream().filter(r -> r.getName().equals(relation4.getName()))
        		.findAny().orElseThrow();

        RelationType uiRelation1inherited = uiT3.getRelations().stream().filter(r -> r.getName().equals(relation1.getName()))
        		.findAny().orElseThrow();

        RelationType uiRelation2inherited = uiT3.getRelations().stream().filter(r -> r.getName().equals(relation3.getName()))
        		.findAny().orElseThrow();

        RelationType uiRelation3inherited = uiT3.getRelations().stream().filter(r -> r.getName().equals(relation4.getName()))
        		.findAny().orElseThrow();

        final PageDefinition rel1Page = application.getPages().stream()
                .filter(c -> c.getName().equals("T1::" + relation1.getName() + "::Relation::View::Page"))
                .findAny().orElseThrow();
        assertEquals(uiRelation1, rel1Page.getDataElement());

        final PageDefinition rel3Page = application.getPages().stream()
                .filter(c -> c.getName().equals("T1::" + relation3.getName() + "::Relation::View::Page"))
                .findAny().orElseThrow();
        assertEquals(uiRelation2, rel3Page.getDataElement());

        final PageDefinition rel3PageCreate = application.getPages().stream()
                .filter(c -> c.getName().equals("T1::" + relation3.getName() + "::Relation::Form::Page"))
                .findAny().orElseThrow();
        assertEquals(uiRelation2, rel3PageCreate.getDataElement());

        final PageDefinition rel4Page = application.getPages().stream()
                .filter(c -> c.getName().equals("T1::" + relation4.getName() + "::Relation::View::Page"))
                .findAny().orElseThrow();
        assertEquals(uiRelation3, rel4Page.getDataElement());

        //final PageDefinition rel1PageInherited = application.getPages().stream()
        //        .filter(c -> c.getName().equals(EsmUtils.getNamespaceElementFQName(t3) + "." + relation1.getName() + "::Relation::View::Page"))
        //        .findAny().orElseThrow();
        //assertEquals(uiRelation1inherited, rel1PageInherited.getDataElement());

        //final PageDefinition rel3PageInherited = application.getPages().stream()
        //        .filter(c -> c.getName().equals(EsmUtils.getNamespaceElementFQName(t3) + "." + relation3.getName() + "::Relation::View::Page"))
        //        .findAny().orElseThrow();
        //assertEquals(uiRelation2inherited, rel3PageInherited.getDataElement());

        //final PageDefinition rel3PageInheritedCreate = application.getPages().stream()
        //        .filter(c -> c.getName().equals(EsmUtils.getNamespaceElementFQName(t3) + "." + relation3.getName() + "::Relation::Form::Page"))
        //        .findAny().orElseThrow();
        //assertEquals(uiRelation2inherited, rel3PageInheritedCreate.getDataElement());

        //final PageDefinition rel4PageInherited = application.getPages().stream()
        //        .filter(c -> c.getName().equals(EsmUtils.getNamespaceElementFQName(t3) + "." + relation4.getName() + "::Relation::View::Page"))
        //        .findAny().orElseThrow();
        //assertEquals(uiRelation3inherited, rel4PageInherited.getDataElement());
    }

}
