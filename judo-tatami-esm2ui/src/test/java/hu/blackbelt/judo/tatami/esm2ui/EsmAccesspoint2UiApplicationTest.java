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
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.ui.*;
import hu.blackbelt.judo.meta.ui.*;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.RelationType;
import org.junit.jupiter.api.*;

import java.util.*;

import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.*;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newAnnotationBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newStringTypeBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.*;
import static org.junit.jupiter.api.Assertions.*;

public class EsmAccesspoint2UiApplicationTest extends AbstractModelTest {
	@Override
	public String getModelName() {
		return "Model";
	}
	
    @Test
    void testCreateApplication() throws Exception {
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

        final Optional<Application> application = allUi(Application.class)
                .findAny();
        assertTrue(application.isPresent());

        final Optional<NavigationController> navigationController = allUi(NavigationController.class)
                .findAny();
        assertTrue(navigationController.isPresent());
        assertEquals(navigationController.get(), application.get().getNavigationController());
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


    @Test
    void testCreateEntryPageFromExposedGraph() throws Exception {
        // Create String DataType
        StringType string = newStringTypeBuilder().withName("string").withMaxLength(256).build();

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

        final EntityType exposedEntity = newEntityTypeBuilder()
                .withName(EXPOSED_ENTITY_TYPE_NAME)
                .withAttributes(attribute)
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
                .withTargetDefinedCRUD(false)
                .build();
        useActorType(actor).withAccesses(exposedRelationForEntity2).build();

        // Add table representation for exposed relation
        final String EXPOSED_GRAPH_TABLE_NAME = "ExposedGraphTableName";

        final TransferObjectTable exposedEntityTable = newTransferObjectTableBuilder()
                .withMasterDetail(true)
                .withName(EXPOSED_GRAPH_TABLE_NAME)
                .withColumns(newDataColumnBuilder()
                        .withDataFeature(attribute)
                        .build())
                .build();
        exposedEntity.setTable(exposedEntityTable);

        // Add view representation for exposed relation
        final String EXPOSED_GRAPH_VIEW_NAME = "ExposedGraphViewName";
        final TransferObjectView exposedEntityView = newTransferObjectViewBuilder()
                .withName(EXPOSED_GRAPH_VIEW_NAME)
                .withComponents(createContainerTree("group_view", attribute))
                .build();
        exposedEntity.setView(exposedEntityView);

        // Add form representation for exposed relation
        final String EXPOSED_GRAPH_FORM_NAME = "ExposedGraphFormName";
        final TransferObjectForm exposedEntityForm = newTransferObjectFormBuilder()
                .withName(EXPOSED_GRAPH_FORM_NAME)
                .withComponents(createContainerTree("group_form", attribute))
                .build();
        exposedEntity.setForm(exposedEntityForm);

        final MenuItemAccess menu1 = newMenuItemAccessBuilder().withName("menu1").withAccess(exposedRelationSingle).build();
        final MenuItemAccess menu2 = newMenuItemAccessBuilder().withName("menu2").withAccess(exposedRelationMultiple).build();

        useActorType(actor).withMenuItems(menu1, menu2).build();

        ActorType actor2 = newActorTypeBuilder()
                .withName("actor2")
                .withRealm("sandbox")
                .withKind(ActorKind.HUMAN)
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
                .withElements(Arrays.asList(string, exposedEntity, exposedEntity2, actor, actor2, actor3))
                .withAnnotations(dashboardAnnotation)
                .build();

        esmModel.addContent(model);

        transform();

        final Optional<Application> application = allUi(Application.class).filter(a -> a.getName().equals(EsmUtils.getNamespaceElementFQName(actor))).findAny();
        assertTrue(application.isPresent());
        final Optional<ClassType> uiActor = application.get().getDataElements().stream()
                .filter(d -> d instanceof  ClassType && d.getName().equals(actor.getFQName())).map(c -> (ClassType)c).findAny();
        assertTrue(uiActor.isPresent());
        final Optional<RelationType> uiRelation = uiActor.get().getRelations().stream()
                .filter(r -> r.getName().equals(EXPOSED_GRAPH_SINGLE_NAME)).findAny();
        assertTrue(uiRelation.isPresent());

        final Optional<ClassType> uiEntity = application.get().getDataElements().stream().filter(e -> e instanceof ClassType)
                .map(e -> (ClassType) e).filter(c -> c.getName().equals(EsmUtils.getNamespaceElementFQName(exposedEntity))).findAny();
        assertTrue(uiEntity.isPresent());

        final Optional<ClassType> uiEntityForCreateAndUpdate = application.get().getDataElements().stream().filter(e -> e instanceof ClassType)
                .map(e -> (ClassType) e).filter(c -> c.getName().equals(EsmUtils.getNamespaceElementFQName(exposedEntity2))).findAny();
        assertTrue(uiEntityForCreateAndUpdate.isPresent());
        assertTrue(uiEntityForCreateAndUpdate.get().isIsForCreateOrUpdateType());

        final Optional<PageDefinition> uiDashboard = application.get().getPages().stream()
                .filter(d -> d.getName().startsWith(EsmUtils.getNamespaceElementFQName(actor)) &&  d.getName().endsWith("::Access::View::Page") && d.isDashboard()).findAny();
        assertTrue(uiDashboard.isPresent());
        assertEquals(uiRelation.get(), uiDashboard.get().getDataElement());
        assertTrue(uiDashboard.get().getContainer().getChildren().stream().anyMatch(c -> c instanceof Flex && c.getName().equals(exposedEntity.getView().getName())));

        final Optional<NavigationController> navigationController = allUi(NavigationController.class)
                .findAny();
        assertTrue(navigationController.isPresent());
        assertEquals(navigationController.get(), application.get().getNavigationController());
        assertTrue(navigationController.get().getItems().stream()
                .anyMatch(item -> item.getName().equals(EsmUtils.getNamespaceElementFQName(actor) + "::" + exposedRelationSingle.getName() + "::NavigationItem")));
        assertTrue(navigationController.get().getItems().stream()
                .anyMatch(item -> item.getName().equals(EsmUtils.getNamespaceElementFQName(actor) + "::" + exposedRelationMultiple.getName() + "::NavigationItem")));

        final Optional<Application> application2 = allUi(Application.class).filter(a -> a.getName().equals(EsmUtils.getNamespaceElementFQName(actor2))).findAny();
        assertTrue(application.isPresent());

        final Optional<ClassType> uiEntity2 = application2.get().getDataElements().stream().filter(e -> e instanceof ClassType)
                .map(e -> (ClassType) e).filter(c -> c.getName().equals(EsmUtils.getNamespaceElementFQName(exposedEntity))).findAny();
        assertTrue(uiEntity2.isPresent());

        final Optional<PageDefinition> uiDashboard2 = application2.get().getPages().stream()
                .filter(d -> d.getName().equals(EsmUtils.getNamespaceElementFQName(actor2) + "::Access::View::Page") && d.isDashboard()).findAny();
        assertFalse(uiDashboard2.isPresent());
        // assertNull(uiDashboard2.get().getDataElement());


        final Optional<Application> application3 = allUi(Application.class).filter(a -> a.getName().equals(EsmUtils.getNamespaceElementFQName(actor3))).findAny();
        assertTrue(application3.isPresent());
        final Optional<ClassType> uiActor3 = application3.get().getDataElements().stream()
                .filter(d -> d instanceof ClassType && d.getName().equals(actor3.getFQName())).map(c -> (ClassType)c).findAny();
        assertTrue(uiActor3.isPresent());
        final Optional<RelationType> uiRelation3 = uiActor3.get().getRelations().stream()
                .filter(r -> r.getName().equals(EXPOSED_GRAPH_MULTIPLE_NAME)).findAny();
        assertTrue(uiRelation3.isPresent());

        final Optional<PageDefinition> uiDashboard3 = application3.get().getPages().stream()
                .filter(d -> d.getName().startsWith(EsmUtils.getNamespaceElementFQName(actor3)) && d.getName().endsWith("::Access::Table::Page") && d.isDashboard()).findAny();
        assertTrue(uiDashboard3.isPresent());
        assertEquals(uiRelation3.get(), uiDashboard3.get().getDataElement());

    }
}
