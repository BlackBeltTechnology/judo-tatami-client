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
import hu.blackbelt.judo.meta.esm.namespace.Annotation;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.type.BooleanType;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.ui.TitleFrom;
import hu.blackbelt.judo.meta.ui.*;
import hu.blackbelt.judo.tatami.client.utils.TransformationMode;
import org.eclipse.emf.common.util.EList;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.*;
import java.util.stream.Collectors;

import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.*;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newAnnotationBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.*;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newBooleanTypeBuilder;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newStringTypeBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.*;
import static org.junit.jupiter.api.Assertions.*;

public class Esm2UiPageTitleTest extends AbstractModelTest {
	@Override
	public String getModelName() {
		return "Model";
	}

    @ParameterizedTest(name = "{0}")
    @MethodSource("transformationModes")  // TODO: Needs derived property getTables() fix in ZETA
    void testEntityPagesWithoutTitle(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);

        StringType string = newStringTypeBuilder().withName("string").withMaxLength(8).build();
        final String MODEL_NAME = "Model";
        final String ENTITY_TYPE_NAME_1 = "E1";
        final String ACTOR_TYPE_NAME = "Actor";

        Annotation hello = newAnnotationBuilder().withName("hello").build();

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
                                .withAppliedAnnotations(hello)
                                .withName("table")
                                .withGenerateActionsHook(true)
                                .withColumns(
                                        newDataColumnBuilder().withName("col").withDataFeature(attribute2).build()
                                )
                                .build()
                )
                .withView(
                        newTransferObjectViewBuilder()
                                .withAppliedAnnotations(hello)
                                .withName("view")
                                .withGenerateActionsHook(true)
                                .withComponents(
                                        newDataFieldBuilder().withName("data").withDataFeature(attribute2).build()
                                )
                                .build()
                )
                .withForm(
                        newTransferObjectFormBuilder()
                                .withAppliedAnnotations(hello)
                                .withName("form")
                                .withGenerateActionsHook(true)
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
                .build();

        useActorType(actor).withAccesses(access).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withAnnotations(hello)
                .withElements(actor, e1, string).build();

        esmModel.addContent(model);

        transform();

        final Optional<Application> application = allUi(Application.class).filter(a -> actor.getFQName().endsWith(a.getName()))
                .findAny();
        assertTrue(application.isPresent());

        EList<PageDefinition> pages = application.get().getPages();

        assertEquals(4, pages.size());

        Optional<PageDefinition> tablePage = pages.stream().filter(p -> p.getName().endsWith("::AccessTablePage")).findFirst();
        Optional<PageDefinition> createPage = pages.stream().filter(p -> p.getName().endsWith("::AccessFormPage")).findFirst();
        Optional<PageDefinition> viewPage = pages.stream().filter(p -> p.getName().endsWith("::AccessViewPage")).findFirst();
        Optional<PageDefinition> dashboardPage = pages.stream().filter(p -> p.getName().endsWith("::DashboardPage")).findFirst();

        assertTrue(tablePage.isPresent());
        assertTrue(createPage.isPresent());
        assertTrue(viewPage.isPresent());
        assertTrue(dashboardPage.isPresent());

        assertTrue(tablePage.get().isGenerateActionsHook());
        assertTrue(createPage.get().isGenerateActionsHook());
        assertTrue(viewPage.get().isGenerateActionsHook());

        Table table = (Table) tablePage.get().getContainer().getTables().get(0);

        assertNull(tablePage.get().getLabel());
        assertNull(createPage.get().getLabel());
        assertNull(viewPage.get().getLabel());
        assertEquals("Dashboard", dashboardPage.get().getContainer().getLabel());
        assertEquals(TableRepresentation.TABLE, table.getRepresentationComponent());

        assertEquals(Set.of("hello"), tablePage.get().getContainer().getAnnotations().stream().map(hu.blackbelt.judo.meta.ui.data.Annotation::getName).collect(Collectors.toSet()));
        assertEquals(Set.of("hello"), ((Table) tablePage.get().getContainer().getTables().get(0)).getAnnotations().stream().map(hu.blackbelt.judo.meta.ui.data.Annotation::getName).collect(Collectors.toSet()));
        assertEquals(Set.of("hello"), createPage.get().getContainer().getAnnotations().stream().map(hu.blackbelt.judo.meta.ui.data.Annotation::getName).collect(Collectors.toSet()));
        assertEquals(Set.of("hello"), viewPage.get().getContainer().getAnnotations().stream().map(hu.blackbelt.judo.meta.ui.data.Annotation::getName).collect(Collectors.toSet()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("transformationModes")  // TODO: Change to transformationModes when ZETA is fully implemented
    void testEntityPageTitlesFromLabels(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);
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
                                .withCrudOperationsDisplayed(1)
                                .withTransferOperationsDisplayed(1)
                                .withAdditionalMaskFeatures(attribute2)
                                .withCountRows(true)
                                .withCheckboxSelection(hu.blackbelt.judo.meta.esm.ui.CheckboxSelection.DISABLED)
                                .build()
                )
                .withView(
                        newTransferObjectViewBuilder()
                                .withName("view")
                                .withLabel("Label View")
                                .withComponents(
                                        newDataFieldBuilder().withName("data").withDataFeature(attribute2).build()
                                )
                                .withAdditionalMaskFeatures(attribute2)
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
                .build();

        useActorType(actor).withAccesses(access).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(actor, e1, string).build();

        esmModel.addContent(model);

        transform();

        final Optional<Application> application = allUi(Application.class).filter(a -> actor.getFQName().endsWith(a.getName()))
                .findAny();
        assertTrue(application.isPresent());

        EList<PageDefinition> pages = application.get().getPages();

        assertEquals(4, pages.size());

        Optional<PageDefinition> tablePage = pages.stream().filter(p -> p.getName().endsWith("::AccessTablePage")).findFirst();
        Optional<PageDefinition> createPage = pages.stream().filter(p -> p.getName().endsWith("::AccessFormPage")).findFirst();
        Optional<PageDefinition> viewPage = pages.stream().filter(p -> p.getName().endsWith("::AccessViewPage")).findFirst();
        Optional<PageDefinition> dashboardPage = pages.stream().filter(p -> p.getName().endsWith("::DashboardPage")).findFirst();

        assertTrue(tablePage.isPresent());
        assertTrue(createPage.isPresent());
        assertTrue(viewPage.isPresent());
        assertTrue(dashboardPage.isPresent());

        assertEquals("Label Table", tablePage.get().getContainer().getLabel());
        assertEquals("Label Form", createPage.get().getContainer().getLabel());
        assertEquals("Label View", viewPage.get().getContainer().getLabel());
        assertEquals("Dashboard", dashboardPage.get().getContainer().getLabel());

        Table table = (Table) tablePage.get().getContainer().getTables().get(0);

        assertEquals(1, table.getCrudOperationsDisplayed());
        assertEquals(1, table.getTransferOperationsDisplayed());

        assertEquals(1, table.getAdditionalMaskAttributes().size());
        assertEquals(attribute2.getName(), table.getAdditionalMaskAttributes().get(0).getName());
        assertTrue(table.isShowTotalCount());
        assertEquals(CheckboxSelection.DISABLED, table.getCheckboxSelection());

        assertEquals(1, viewPage.get().getContainer().getAdditionalMaskAttributes().size());
        assertEquals(attribute2.getName(), viewPage.get().getContainer().getAdditionalMaskAttributes().get(0).getName());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("transformationModes")  // TODO: Change to transformationModes when ZETA is fully implemented
    void testEntityViewTitleFromAttribute(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);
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
                                .withAutoCloseOnSave(true)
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
                                .withAutoOpenAfterCreate(true)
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
                .withUpdateable(true)
                .withDeleteable(false)
                .build();

        useActorType(actor).withAccesses(access).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(actor, e1, string).build();

        esmModel.addContent(model);

        transform();

        final Optional<Application> application = allUi(Application.class).filter(a -> actor.getFQName().endsWith(a.getName()))
                .findAny();
        assertTrue(application.isPresent());

        EList<PageDefinition> pages = application.get().getPages();

        assertEquals(3, pages.size());

        Optional<PageDefinition> viewPage = pages.stream().filter(p -> p.getName().endsWith("::AccessViewPage")).findFirst();
        Optional<PageDefinition> formPage = pages.stream().filter(p -> p.getName().endsWith("::AccessFormPage")).findFirst();
        Optional<PageDefinition> dashboardPage = pages.stream().filter(p -> p.getName().endsWith("::DashboardPage")).findFirst();

        assertTrue(viewPage.isPresent());
        assertTrue(formPage.isPresent());

        assertTrue(viewPage.get().isOpenInDialog());
        assertEquals(DialogSize.LG, viewPage.get().getDialogSize());
        assertEquals(DialogSize.MD, formPage.get().getDialogSize());
        assertNull(viewPage.get().getContainer().getLabel());
        assertEquals(hu.blackbelt.judo.meta.ui.TitleFrom.ATTRIBUTE, viewPage.get().getContainer().getTitleFrom());
        assertEquals("email", attribute2.getName());
        assertEquals(attribute2.getName(), viewPage.get().getContainer().getTitleAttribute().getName());

        Optional<CreateActionDefinition> createActionDefinition = formPage.get().getActions().stream()
                .map(Action::getActionDefinition)
                .filter(ActionDefinition::getIsCreateAction)
                .map(a -> ((CreateActionDefinition) a))
                .findFirst();
        assertTrue(createActionDefinition.isPresent());
        assertTrue(createActionDefinition.get().isAutoOpenAfterCreate());

        Optional<UpdateActionDefinition> updateActionDefinition = viewPage.get().getActions().stream()
                .map(Action::getActionDefinition)
                .filter(ActionDefinition::getIsUpdateAction)
                .map(a -> ((UpdateActionDefinition) a))
                .findFirst();
        assertTrue(updateActionDefinition.isPresent());
        assertTrue(updateActionDefinition.get().isAutoCloseOnSave());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("transformationModes")  // TODO: Change to transformationModes when ZETA is fully implemented
    void testOperationInputOutputFromLabelTitle(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);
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

        final Optional<Application> application = allUi(Application.class).filter(a -> actor.getFQName().endsWith(a.getName()))
                .findAny();
        assertTrue(application.isPresent());

        final Optional<PageDefinition> e1op1InputPage = application.get().getPages().stream()
                .filter(c -> c.getName().contains(e1.getName()) && c.getName().contains(operation1.getName())).findAny();
        assertTrue(e1op1InputPage.isPresent());
        assertEquals("Input Table", e1op1InputPage.get().getContainer().getLabel());

        final Optional<PageDefinition> e1op2OutputPage = application.get().getPages().stream()
                .filter(c -> c.getName().contains(e1.getName()) && c.getName().contains(operation2.getName())).findAny();
        assertTrue(e1op2OutputPage.isPresent());
        assertEquals("Output View", e1op2OutputPage.get().getContainer().getLabel());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("transformationModes")  // TODO: Change to transformationModes when ZETA is fully implemented
    void testOperationOutputFromAttributeTitle(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);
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

        final Optional<Application> application = allUi(Application.class).filter(a -> actor.getFQName().endsWith(a.getName()))
                .findAny();
        assertTrue(application.isPresent());

        final Optional<PageDefinition> e1op2OutputPage = application.get().getPages().stream()
                .filter(c -> c.getName().contains(e1.getName()) && c.getName().contains(operation2.getName())).findAny();
        assertTrue(e1op2OutputPage.isPresent());
        assertEquals(hu.blackbelt.judo.meta.ui.TitleFrom.ATTRIBUTE, e1op2OutputPage.get().getContainer().getTitleFrom());
        assertNull(e1op2OutputPage.get().getContainer().getLabel());
        assertEquals("id", outputID.getName());
        assertEquals(outputID.getName(), e1op2OutputPage.get().getContainer().getTitleAttribute().getName());
    }
}
