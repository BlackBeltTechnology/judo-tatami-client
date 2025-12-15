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

import hu.blackbelt.judo.meta.esm.accesspoint.ClaimType;
import hu.blackbelt.judo.meta.esm.accesspoint.*;
import hu.blackbelt.judo.meta.esm.namespace.Annotation;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.type.BooleanType;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.ui.*;
import hu.blackbelt.judo.meta.ui.*;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.RelationType;
import hu.blackbelt.judo.tatami.client.utils.TransformationMode;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.*;

import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.*;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newAnnotationBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newInheritedOperationReferenceBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newOperationBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newBooleanTypeBuilder;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newStringTypeBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.*;
import static org.junit.jupiter.api.Assertions.*;

public class EsmAccesspoint2UiApplicationTest extends AbstractModelTest {
	@Override
	public String getModelName() {
		return "Model";
	}
	
    @ParameterizedTest(name = "{0}")
    @MethodSource("etlOnly")  // TODO: Change to transformationModes when ZETA is fully implemented
    void testCreateApplication(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);
        final String MODEL_NAME = "Model";
        final String ACCESS_POINT_NAME = "AP";

        final TransferObjectType accessPoint = newTransferObjectTypeBuilder()
                .withName(ACCESS_POINT_NAME)
                .build();

        ActorType actor = newActorTypeBuilder()
                .withName("actor")
                .withPrincipal(accessPoint)
                .withRealm("sandbox")
                .build();
        useTransferObjectType(accessPoint).withActorType(actor).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(Arrays.asList(accessPoint, actor)).build();

        esmModel.addContent(model);

        transform();

        final Application application = allUi(Application.class)
                .findAny().orElseThrow();

        final NavigationController navigationController = allUi(NavigationController.class)
                .findAny().orElseThrow();
        assertEquals(navigationController, application.getNavigationController());
    }


    private Component createContainerTree(String prefix, DataMember dataMember) {
        return newGroupBuilder()
                .withLayout(Layout.VERTICAL)
                .withName(prefix + "_grp1")
                .withComponents(newGroupBuilder()
                        .withLayout(Layout.VERTICAL)
                        .withName(prefix + "_grp2")
                        .withComponents(
                                newDataFieldBuilder()
                                    .withLabel("Label - " + dataMember.getName())
                                    .withDataFeature(dataMember).build())
                        .build())
                .build();
    }


    @ParameterizedTest(name = "{0}")
    @MethodSource("etlOnly")  // TODO: Change to transformationModes when ZETA is fully implemented
    void testCreateEntryPageFromExposedGraph(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);
        // Create String DataType
        StringType string = newStringTypeBuilder().withName("string").withMaxLength(256).build();
        BooleanType bool = newBooleanTypeBuilder().withName("boolean").build();

        // Create Access Point
        final String MODEL_NAME = "Model";

        ActorType actor = newActorTypeBuilder()
                .withName("actor")
                .withRealm("sandbox")
                .withKind(ActorKind.HUMAN)
                .build();

        // Exposed entity
        final String EXPOSED_ENTITY_TYPE_NAME = "ExposedEntity";

        DataMember attribute = newDataMemberBuilder()
                .withName("email")
                .withMemberType(MemberType.STORED)
                .withDataType(string)
                .withRequired(true)
                .withIdentifier(true)
                .build();
        attribute.setBinding(attribute);

        DataMember boolAttr = newDataMemberBuilder()
                .withName("menuEnabler")
                .withMemberType(MemberType.STORED)
                .withDataType(bool)
                .build();
        boolAttr.setBinding(boolAttr);

        final Operation staticOperation = newOperationBuilder()
                .withName("staticOperation")
                .withOperationType(OperationType.STATIC)
                .withBinding("")
                .withInitializer(false)
                .build();

        final EntityType exposedEntity = newEntityTypeBuilder()
                .withName(EXPOSED_ENTITY_TYPE_NAME)
                .withAttributes(attribute, boolAttr)
                .withOperations(staticOperation)
                .build();
        exposedEntity.setMapping(newMappingBuilder().withTarget(exposedEntity).build());

        DataMember attribute2 = newDataMemberBuilder()
                .withName("email")
                .withMemberType(MemberType.STORED)
                .withDataType(string)
                .build();
        attribute2.setBinding(attribute2);

        final EntityType exposedEntity2 = newEntityTypeBuilder()
                .withName(EXPOSED_ENTITY_TYPE_NAME + "2")
                .withAttributes(attribute2)
                .withTable(newTransferObjectTableBuilder().withName("table").withColumns(
                        newDataColumnBuilder().withName("col").withDataFeature(attribute2).build()
                        ).build())
                .withView(newTransferObjectViewBuilder().withName("view")
                        .withComponents(newDataFieldBuilder().withName("data").withDataFeature(attribute2).build())
                        .build())
                .withForm(newTransferObjectFormBuilder().withName("form")
                        .withComponents(newDataFieldBuilder().withName("data").withDataFeature(attribute2).build())
                        .build())
                .build();
        exposedEntity2.setMapping(newMappingBuilder().withTarget(exposedEntity2).build());

        final Annotation dashboardAnnotation = newAnnotationBuilder().withClassName("hu.blackbelt.judo.meta.esm.accesspoint.Access")
                .withName("dashboard").build();

        // Create multiple reference relation to mapped entity
        final String EXPOSED_GRAPH_MULTIPLE_NAME = "ExposedGraphMultiple";
        final Access exposedRelationMultiple = newAccessBuilder()
                .withName(EXPOSED_GRAPH_MULTIPLE_NAME)
                .withTarget(exposedEntity)
                .withGetterExpression(MODEL_NAME + EsmUtils.NAMESPACE_SEPARATOR + EXPOSED_ENTITY_TYPE_NAME)
                .withLower(0)
                .withUpper(-1)
                .withCreateable(true).withUpdateable(true).withDeleteable(true)
                .build();
        useActorType(actor).withAccesses(exposedRelationMultiple).build();

        // Create single reference relation to mapped entity
        final String EXPOSED_GRAPH_SINGLE_NAME = "ExposedGraphSingle";
        final Access exposedRelationSingle = newAccessBuilder()
                .withName(EXPOSED_GRAPH_SINGLE_NAME)
                .withTarget(exposedEntity)
                .withGetterExpression(MODEL_NAME + EsmUtils.NAMESPACE_SEPARATOR + EXPOSED_ENTITY_TYPE_NAME)
                .withLower(0)
                .withUpper(1)
                .withAppliedAnnotations(dashboardAnnotation)
                .withCreateable(true).withUpdateable(true).withDeleteable(true)
                .build();
        useActorType(actor).withAccesses(exposedRelationSingle).build();

        final Access exposedRelationForEntity2 = newAccessBuilder()
                .withName("entity2s")
                .withTarget(exposedEntity2)
                .withGetterExpression(MODEL_NAME + EsmUtils.NAMESPACE_SEPARATOR + EXPOSED_ENTITY_TYPE_NAME + "2")
                .withLower(0)
                .withUpper(1)
                .withAppliedAnnotations(dashboardAnnotation)
                .withCreateable(true).withUpdateable(false).withDeleteable(false)
                .build();
        useActorType(actor).withAccesses(exposedRelationForEntity2).build();

        // Add table representation for exposed relation
        final String EXPOSED_GRAPH_TABLE_NAME = "ExposedGraphTableName";

        final TransferObjectTable exposedEntityTable = newTransferObjectTableBuilder()
                .withMasterDetail(true)
                .withName(EXPOSED_GRAPH_TABLE_NAME)
                .withColumns(
                        newDataColumnBuilder()
                                .withDataFeature(attribute)
                                .build(),
                        newDataColumnBuilder()
                                .withDataFeature(boolAttr)
                                .build()
                )
                .build();
        exposedEntity.setTable(exposedEntityTable);

        // Add view representation for exposed relation
        final String EXPOSED_GRAPH_VIEW_NAME = "ExposedGraphViewName";
        final TransferObjectView exposedEntityView = newTransferObjectViewBuilder()
                .withName(EXPOSED_GRAPH_VIEW_NAME)
                .withComponents(createContainerTree("group_view", attribute))
                .withComponents(createContainerTree("group_view2", boolAttr))
                .build();
        exposedEntity.setView(exposedEntityView);

        // Add form representation for exposed relation
        final String EXPOSED_GRAPH_FORM_NAME = "ExposedGraphFormName";
        final TransferObjectForm exposedEntityForm = newTransferObjectFormBuilder()
                .withName(EXPOSED_GRAPH_FORM_NAME)
                .withComponents(createContainerTree("group_form", attribute))
                .withComponents(createContainerTree("group_form2", boolAttr))
                .build();
        exposedEntity.setForm(exposedEntityForm);

        final MenuItemGroup level1 = newMenuItemGroupBuilder().withName("level1").build();
        final MenuItemGroup level2 = newMenuItemGroupBuilder().withName("level2").withMenuGroup(level1).build();
        final MenuItemGroup level3 = newMenuItemGroupBuilder().withName("level3").withMenuGroup(level2).build();

        final MenuItemAccess menu1 = newMenuItemAccessBuilder()
                .withName("menu1")
                .withAccess(exposedRelationSingle)
                .withMenuGroup(level3)
                .withHiddenBy(boolAttr)
                .build();

        final MenuItemAccess menu2 = newMenuItemAccessBuilder()
                .withName("menu2")
                .withAccess(exposedRelationMultiple)
                .withMenuGroup(level3)
                .build();

        final MenuItemOperation menuItemOperation =  newMenuItemOperationBuilder()
                .withName("menu_operation")
                        .withTargetTransferObjectType(exposedEntity)
                        .withTargetOperation(staticOperation)
                        .withOperationForm(newOperationFormBuilder()
                                .withName(staticOperation.getName())
                                .withOperation(staticOperation.getName())
                        )
                        .build();

        useActorType(actor).withMenuItems(menu1, menu2, level1, level2, level3, menuItemOperation).build();

        ActorType actor2 = newActorTypeBuilder()
                .withName("actor2")
                .withRealm("sandbox")
                .withKind(ActorKind.HUMAN)
                .withPrincipal(exposedEntity)
                .withClaims(newClaimBuilder().withAttribute(attribute).withClaimType(ClaimType.EMAIL).build())
                .build();
        useTransferObjectType(exposedEntity).withActorType(actor2).build();

        ActorType actor3 = newActorTypeBuilder()
                .withName("actor3")
                .withKind(ActorKind.HUMAN)
                .build();

        final Access exposedRelationMultiple2 = newAccessBuilder()
                .withName(EXPOSED_GRAPH_MULTIPLE_NAME)
                .withTarget(exposedEntity)
                .withGetterExpression(MODEL_NAME + EsmUtils.NAMESPACE_SEPARATOR + EXPOSED_ENTITY_TYPE_NAME)
                .withLower(0)
                .withUpper(-1)
                .withAppliedAnnotations(dashboardAnnotation)
                .withCreateable(true).withUpdateable(true).withDeleteable(true)
                .build();
        useActorType(actor3).withAccesses(exposedRelationMultiple2).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(Arrays.asList(string, bool, exposedEntity, exposedEntity2, actor, actor2, actor3))
                .withAnnotations(dashboardAnnotation)
                .build();

        esmModel.addContent(model);

        transform();

        final Application application = allUi(Application.class)
        		.filter(a -> a.getName().equals("actor")).findAny().orElseThrow();
        final ClassType uiActor = application.getDataElements().stream()
                .filter(d -> d instanceof  ClassType && d.getName().equals("actor")).map(c -> (ClassType)c).findAny().orElseThrow();

        final RelationType uiRelation = uiActor.getRelations().stream()
                .filter(r -> r.getName().equals(EXPOSED_GRAPH_SINGLE_NAME)).findAny().orElseThrow();

        final ClassType uiEntity = application.getDataElements().stream().filter(e -> e instanceof ClassType)
                .map(e -> (ClassType) e).filter(c -> c.getName().equals(EXPOSED_ENTITY_TYPE_NAME)).findAny().orElseThrow();

        final ClassType uiEntityForCreateAndUpdate = application.getDataElements().stream().filter(e -> e instanceof ClassType)
                .map(e -> (ClassType) e).filter(c -> c.getName().equals(EXPOSED_ENTITY_TYPE_NAME + "2")).findAny().orElseThrow();
        assertTrue(uiEntityForCreateAndUpdate.isIsForCreateOrUpdateType());

        final PageDefinition uiDashboard = application.getPages().stream()
                .filter(d -> d.getName().equals("actor::ExposedGraphSingle::AccessViewPage") && d.isDashboard()).findAny().orElseThrow();
        assertEquals(uiRelation, uiDashboard.getDataElement());
        assertTrue(uiDashboard.getContainer().getChildren().stream().anyMatch(c -> c instanceof Flex && c.getName().equals(exposedEntity.getView().getName())));

        final NavigationController navigationController = allUi(NavigationController.class)
                .findAny().orElseThrow();
        assertEquals(navigationController, application.getNavigationController());
        assertEquals(2, navigationController.getItems().size());
        assertEquals(1, navigationController.getItems().stream().filter(navigationItem -> navigationItem.getActionDefinition() != null).count());
        assertEquals(1, navigationController.getItems().stream().filter(navigationItem -> navigationItem.getActionDefinition() == null).count());
        assertEquals(1, navigationController.getActions().size());
        NavigationItem navLevel1 = navigationController.getItems().get(0);
        assertEquals(1, navLevel1.getItems().size());
        NavigationItem navLevel2 = navLevel1.getItems().get(0);
        assertEquals(1, navLevel2.getItems().size());
        NavigationItem navLevel3 = navLevel2.getItems().get(0);
        assertEquals(2, navLevel3.getItems().size());

        assertTrue(navLevel3.getItems().stream()
                .anyMatch(item -> item.getName().equals( "actor::ExposedGraphSingle::NavigationItem")));
        assertTrue(navLevel3.getItems().stream()
                .anyMatch(item -> item.getName().equals("actor::ExposedGraphMultiple::NavigationItem")));

        final Application application2 = allUi(Application.class).filter(a -> a.getName().equals("actor2")).findAny().orElseThrow();

        final ClassType uiEntity2 = application2.getDataElements().stream().filter(e -> e instanceof ClassType)
                .map(e -> (ClassType) e).filter(c -> c.getName().equals(EXPOSED_ENTITY_TYPE_NAME)).findAny().orElseThrow();

        assertFalse(application2.getPages().stream()
                .filter(d -> d.getName().equals("actor2::AccessViewPage") && d.isDashboard()).findAny().isPresent());


        final Application application3 = allUi(Application.class).filter(a -> a.getName().equals("actor3")).findAny().orElseThrow();
        final ClassType uiActor3 = application3.getDataElements().stream()
                .filter(d -> d instanceof ClassType && actor3.getFQName().endsWith(d.getName())).map(c -> (ClassType)c).findAny().orElseThrow();
        final RelationType uiRelation3 = uiActor3.getRelations().stream()
                .filter(r -> r.getName().equals(EXPOSED_GRAPH_MULTIPLE_NAME)).findAny().orElseThrow();

        final PageDefinition uiDashboard3 = application3.getPages().stream()
                .filter(d -> d.getName().equals("actor3::ExposedGraphMultiple::AccessTablePage") && d.isDashboard()).findAny().orElseThrow();
        assertEquals(uiRelation3, uiDashboard3.getDataElement());

    }
}
