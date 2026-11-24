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
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.ui.ColumnPin;
import hu.blackbelt.judo.meta.esm.ui.ColumnSort;
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;
import hu.blackbelt.judo.meta.ui.*;
import hu.blackbelt.judo.meta.ui.data.AttributeType;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.RelationType;
import hu.blackbelt.judo.tatami.core.TransformationMode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.*;

import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.*;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newStringTypeBuilder;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newNumericTypeBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.*;
import static org.junit.jupiter.api.Assertions.*;

public class Esm2UiTableTest extends AbstractModelTest {
	@Override
	public String getModelName() {
		return "Model";
	}
	
    @ParameterizedTest(name = "{0}")
    @MethodSource("transformationModes")
    void testSmallTables(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);
        final String MODEL_NAME = "Model";
        final String ENTITY_TYPE_NAME_1 = "E1";
        final String ENTITY_TYPE_NAME_2 = "E2";
        final String ACTOR_TYPE_NAME = "Actor";

        StringType string = newStringTypeBuilder().withName("string")
                .withMaxLength(256)
                .build();
        NumericType numeric = newNumericTypeBuilder().withName("numeric")
                .withPrecision(9)
                .withScale(2)
                .build();

        DataMember emailAttribute = newDataMemberBuilder()
                .withName("email")
                .withMemberType(MemberType.STORED)
                .withDataType(string)
                .build();
        emailAttribute.setBinding(emailAttribute);

        DataMember someNumberAttribute = newDataMemberBuilder()
                .withName("someNumber")
                .withMemberType(MemberType.STORED)
                .withDataType(numeric)
                .build();
        someNumberAttribute.setBinding(someNumberAttribute);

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
                .withAttributes(emailAttribute, someNumberAttribute)
                .withForm(
                        newTransferObjectFormBuilder()
                                .withName("e2Form")
                                .withLabel("E2 Form")
                                .withComponents(
                                        newGroupBuilder()
                                                .withName("g")
                                                .withComponents(
                                                        newDataFieldBuilder()
                                                                .withName("email")
                                                                .withDataFeature(emailAttribute)
                                                                .build()
                                                )
                                                .build()
                                )
                                .build()
                )
                .withTable(
                        newTransferObjectTableBuilder()
                                .withName("e2Table")
                                .withRowsPerPage(32)
                                .withSelectorRowsPerPage(15)
                                .withColumns(
                                        newDataColumnBuilder()
                                                .withName("email")
                                                .withLabel("email")
                                                .withWidth("300")
                                                .withPinned(ColumnPin.LEFT)
                                                .withDataFeature(emailAttribute)
                                                .build(),
                                        newDataColumnBuilder()
                                                .withName("someNumber")
                                                .withLabel("someNumber")
                                                .withWidth("100")
                                                .withFormatValue(false)
                                                .withDataFeature(someNumberAttribute)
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
                .withExportable(true)
                .withCreateable(true)
                .build();
        relation.setBinding(relation);

        useEntityType(e1).withRelations(relation).build();

        Access access1 = newAccessBuilder().withName("e1")
                .withTarget(e1)
                .withLower(0)
                .withUpper(-1)
                .withCreateable(true)
                .build();
        
        Access access2 = newAccessBuilder().withName("e2")
                .withTarget(e2)
                .withLower(0)
                .withUpper(-1)
                .withCreateable(true)
                .build();

        useActorType(actor).withAccesses(access1, access2).build();

        TabularReferenceField tabular1 = newTabularReferenceFieldBuilder()
                .withName("TestTable")
                .withLabel("E2s Table")
                .withSmallTable(true)
                .withSelectorDialogSize(hu.blackbelt.judo.meta.esm.ui.DialogSize.LG)
                .withRowsPerPage(25)
                .withSelectorRowsPerPage(10)
                .withActionColumnWidth(123)
                .withRelationFeature(relation)
                .withAdditionalMaskFeatures(emailAttribute)
                .withCountRows(true)
                .withIsInlineEditable(true)
                .withCheckboxSelection(hu.blackbelt.judo.meta.esm.ui.CheckboxSelection.DISABLED)
                .withCrudOperationsDisplayed(3)
                .withTransferOperationsDisplayed(3)
                .withRepresentationComponent("tag")
                .withColumns(
                        newDataColumnBuilder()
                                .withSort(ColumnSort.DESC)
                                .withSortPrecedence(5)
                                .withName(emailAttribute.getName())
                                .withLabel(emailAttribute.getName())
                                .withDataFeature(emailAttribute)
                                .withCustomImplementation(true)
                                .build(),
                        newDataColumnBuilder()
                                .withSort(ColumnSort.ASC)
                                .withSortPrecedence(1)
                                .withName(someNumberAttribute.getName())
                                .withLabel(someNumberAttribute.getName())
                                .withDataFeature(someNumberAttribute)
                                .build()
                )
                .build();

        TabularReferenceField tabular2 = newTabularReferenceFieldBuilder()
                .withName("TestTableCard")
                .withLabel("E2s Table Card")
                .withSmallTable(true)
                .withSelectorDialogSize(hu.blackbelt.judo.meta.esm.ui.DialogSize.LG)
                .withRowsPerPage(25)
                .withSelectorRowsPerPage(10)
                .withRelationFeature(relation)
                .withAdditionalMaskFeatures(emailAttribute)
                .withCountRows(true)
                .withIsInlineEditable(true)
                .withCheckboxSelection(hu.blackbelt.judo.meta.esm.ui.CheckboxSelection.DISABLED)
                .withCrudOperationsDisplayed(3)
                .withTransferOperationsDisplayed(3)
                .withRepresentationComponent("card")
                .withColumns(
                        newDataColumnBuilder()
                                .withSort(ColumnSort.DESC)
                                .withSortPrecedence(5)
                                .withName(emailAttribute.getName())
                                .withLabel(emailAttribute.getName())
                                .withDataFeature(emailAttribute)
                                .withCustomImplementation(true)
                                .build(),
                        newDataColumnBuilder()
                                .withSort(ColumnSort.ASC)
                                .withSortPrecedence(1)
                                .withName(someNumberAttribute.getName())
                                .withLabel(someNumberAttribute.getName())
                                .withDataFeature(someNumberAttribute)
                                .build()
                )
                .build();

        TransferObjectView viewForE1 = newTransferObjectViewBuilder()
                .withName("viewForE1")
                .withGenerateVisualPropertiesHook(true)
                .withComponents(
                        tabular1,
                        tabular2
                )
                .build();


        useEntityType(e1).withView(viewForE1).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(actor, e1, e2, string, numeric).build();

        esmModel.addContent(model);

        transform();

        final Optional<Application> application = allUi(Application.class).filter(a -> actor.getFQName().endsWith(a.getName()))
                .findAny();

        assertTrue(application.isPresent());

        final Optional<ClassType> uiE1 = application.get().getDataElements().stream().filter(e -> e instanceof ClassType && e1.getFQName().endsWith(e.getName()))
                .map(e -> (ClassType) e).findAny();
        assertTrue(uiE1.isPresent());

        final Optional<PageDefinition> e1ViewPage = application.get().getPages().stream()
                .filter(p -> p.getDataElement() != null && p.getDataElement().getName().equals(access1.getName())).findAny();
        assertTrue(e1ViewPage.isPresent());

        final Optional<PageDefinition> e2sAddSelector = application.get().getPages().stream()
                .filter(p -> p.getName().equals("E1::viewForE1::TestTable::TableAddSelectorPage")).findAny();
        assertTrue(e2sAddSelector.isPresent());

        assertEquals(DialogSize.LG, e2sAddSelector.get().getDialogSize());

        final PageContainer defaultContainer1 = e1ViewPage.get().getContainer();
        assertTrue(defaultContainer1.isGenerateVisualPropertiesHook());
        
        final Optional<VisualElement> flexFromViewOpt1 = defaultContainer1.getChildren().stream().filter(c -> c instanceof Flex && c.getName().equals(e1.getView().getName())).findAny();
        assertTrue(flexFromViewOpt1.isPresent());

        Flex flexFromView1 = (Flex) flexFromViewOpt1.get();
        Optional<VisualElement> uiTable1 = flexFromView1.getChildren().stream().filter(c -> c.getName().startsWith(tabular1.getName())).findAny();
        Optional<VisualElement> uiTable3 = flexFromView1.getChildren().stream().filter(c -> c.getName().startsWith(tabular2.getName())).findAny();

        assertTrue(uiTable1.isPresent());
        assertTrue(uiTable1.get() instanceof Table);

        assertTrue(uiTable3.isPresent());
        assertTrue(uiTable3.get() instanceof Table);

        Table table1 = (Table) uiTable1.get();
        Table table3 = (Table) uiTable3.get();

        assertTrue(table1.isIsSmallTable());

        assertEquals(3, table1.getCrudOperationsDisplayed());
        assertEquals(3, table1.getTransferOperationsDisplayed());
        assertEquals(25, table1.getRowsPerPage());
        assertEquals(true, table1.isIsInlineEditable());
        assertEquals(10, table1.getSelectorRowsPerPage());
        assertEquals(123, table1.getActionColumnWidth());
        assertEquals(Sort.DESC, table1.getColumns().get(0).getSort());
        assertEquals(5, table1.getColumns().get(0).getSortPrecedence());
        assertEquals(Sort.ASC, table1.getColumns().get(1).getSort());
        assertEquals(1, table1.getColumns().get(1).getSortPrecedence());
        assertTrue(table1.getTableActionButtonGroup().getButtons().stream().anyMatch(b -> b.getActionDefinition().getIsExportAction()));
        assertTrue(table1.getRelationType().getIsExportable());
        assertEquals(1, table1.getAdditionalMaskAttributes().size());
        assertEquals(TableRepresentation.TAG, table1.getRepresentationComponent());
        assertTrue(table1.isShowTotalCount());
        assertEquals(CheckboxSelection.DISABLED, table1.getCheckboxSelection());
        assertEquals(emailAttribute.getName(), table1.getAdditionalMaskAttributes().get(0).getName());
        assertTrue(table1.getColumns().get(1).isFormatValue());
        assertNotNull(table1.getAutocompleteAddActionDefinition());
        assertNotNull(table1.getAutocompleteRangeActionDefinition());
        assertTrue(table1.getTableActionButtonGroup().getButtons().stream().map(Button::getActionDefinition).anyMatch(ActionDefinition::getIsInlineCreateRowAction));

        final Optional<PageDefinition> e2TablePage = application.get().getPages().stream()
                .filter(p -> p.getContainer().isTable() && p.getDataElement() != null && p.getDataElement().getName().equals(access2.getName())).findAny();
        assertTrue(e2TablePage.isPresent());

        Table table2 = (Table) ((Flex) e2TablePage.get().getContainer().getChildren().get(0)).getChildren().get(0);
        assertEquals(32, table2.getRowsPerPage());
        assertEquals(false, table2.isIsInlineEditable());
        assertEquals(15, table2.getSelectorRowsPerPage());
        assertEquals(Sort.NONE, table2.getColumns().get(0).getSort());
        assertEquals("300", table2.getColumns().get(0).getWidth());
        assertEquals(Pin.LEFT, table2.getColumns().get(0).getPinned());
        assertEquals(Pin.NONE, table2.getColumns().get(1).getPinned());
        assertFalse(table2.getColumns().get(1).isFormatValue());

        assertEquals(TableRepresentation.CARD, table3.getRepresentationComponent());
    }

    @ParameterizedTest
    @MethodSource("transformationModes")
    void testRelationColumns(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);
        final String MODEL_NAME = "Model";

        StringType string = newStringTypeBuilder().withName("string")
                .withMaxLength(256)
                .build();

        // E3 is the target entity — has an attribute "label" that will be the display attribute
        DataMember labelAttribute = newDataMemberBuilder()
                .withName("label")
                .withMemberType(MemberType.STORED)
                .withDataType(string)
                .build();
        labelAttribute.setBinding(labelAttribute);

        final EntityType e3 = newEntityTypeBuilder()
                .withName("E3")
                .withAttributes(labelAttribute)
                .withTable(
                        newTransferObjectTableBuilder()
                                .withName("e3Table")
                                .withColumns(
                                        newDataColumnBuilder()
                                                .withName("label")
                                                .withDataFeature(labelAttribute)
                                                .build()
                                )
                )
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .build();
        e3.setMappedEntity(e3);

        // E2 has a data attribute and a relation to E3
        DataMember emailAttribute = newDataMemberBuilder()
                .withName("email")
                .withMemberType(MemberType.STORED)
                .withDataType(string)
                .build();
        emailAttribute.setBinding(emailAttribute);

        OneWayRelationMember e3Relation = newOneWayRelationMemberBuilder()
                .withName("relatedE3")
                .withTarget(e3)
                .withLower(0)
                .withUpper(-1)
                .withMemberType(MemberType.STORED)
                .withRelationKind(RelationKind.AGGREGATION)
                .build();
        e3Relation.setBinding(e3Relation);

        final EntityType e2 = newEntityTypeBuilder()
                .withName("E2")
                .withAttributes(emailAttribute)
                .withRelations(e3Relation)
                .withForm(
                        newTransferObjectFormBuilder()
                                .withName("e2Form")
                                .withLabel("E2 Form")
                                .withComponents(
                                        newGroupBuilder()
                                                .withName("g")
                                                .withComponents(
                                                        newDataFieldBuilder()
                                                                .withName("email")
                                                                .withDataFeature(emailAttribute)
                                                                .build()
                                                )
                                                .build()
                                )
                                .build()
                )
                .withTable(
                        newTransferObjectTableBuilder()
                                .withName("e2Table")
                                .withColumns(
                                        newDataColumnBuilder()
                                                .withName("email")
                                                .withDataFeature(emailAttribute)
                                                .build(),
                                        newRelationColumnBuilder()
                                                .withName("relatedE3")
                                                .withRelationFeature(e3Relation)
                                                .withDataFeatureOfRelationFeature(labelAttribute)
                                                .build()
                                )
                )
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .build();
        e2.setMappedEntity(e2);

        // E1 has a collection relation to E2 — this drives the TabularReferenceField
        OneWayRelationMember e2sRelation = newOneWayRelationMemberBuilder()
                .withName("e2s")
                .withTarget(e2)
                .withLower(0)
                .withUpper(-1)
                .withMemberType(MemberType.STORED)
                .withRelationKind(RelationKind.AGGREGATION)
                .build();
        e2sRelation.setBinding(e2sRelation);

        final EntityType e1 = newEntityTypeBuilder()
                .withName("E1")
                .withRelations(e2sRelation)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .build();
        e1.setMappedEntity(e1);

        TabularReferenceField tabularWithMixedColumns = newTabularReferenceFieldBuilder()
                .withName("MixedTable")
                .withLabel("Mixed Table")
                .withRelationFeature(e2sRelation)
                .withColumns(
                        newDataColumnBuilder()
                                .withName("email")
                                .withSort(ColumnSort.ASC)
                                .withCustomImplementation(true)
                                .withDataFeature(emailAttribute)
                                .build(),
                        newRelationColumnBuilder()
                                .withName("relatedE3")
                                .withSort(ColumnSort.DESC)
                                .withWidth("150")
                                .withPinned(ColumnPin.RIGHT)
                                .withRelationFeature(e3Relation)
                                .withDataFeatureOfRelationFeature(labelAttribute)
                                .build()
                )
                .build();

        TransferObjectView viewForE1 = newTransferObjectViewBuilder()
                .withName("viewForE1")
                .withComponents(tabularWithMixedColumns)
                .build();

        useEntityType(e1).withView(viewForE1).build();

        ActorType actor = newActorTypeBuilder()
                .withName("Actor")
                .withRealm("sandbox")
                .build();

        Access access1 = newAccessBuilder().withName("e1")
                .withTarget(e1)
                .withLower(0)
                .withUpper(-1)
                .build();

        useActorType(actor).withAccesses(access1).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(actor, e1, e2, e3, string).build();

        esmModel.addContent(model);

        transform();

        // Find the application
        final Optional<Application> application = allUi(Application.class)
                .filter(a -> actor.getFQName().endsWith(a.getName()))
                .findAny();
        assertTrue(application.isPresent());

        // Find the view page for E1
        final Optional<PageDefinition> e1ViewPage = application.get().getPages().stream()
                .filter(p -> p.getDataElement().getName().equals(access1.getName())).findAny();
        assertTrue(e1ViewPage.isPresent());

        // Navigate to the table
        final PageContainer container = e1ViewPage.get().getContainer();
        final Flex flexFromView = (Flex) container.getChildren().stream()
                .filter(c -> c instanceof Flex && c.getName().equals(e1.getView().getName()))
                .findAny().orElseThrow();

        final Table table = (Table) flexFromView.getChildren().stream()
                .filter(c -> c.getName().startsWith(tabularWithMixedColumns.getName()))
                .findAny().orElseThrow();

        // 6.2: Assert correct number of columns (both DataColumn and RelationColumn mapped)
        assertEquals(2, table.getColumns().size());

        // Find columns by name
        Column emailCol = table.getColumns().stream()
                .filter(c -> c.getName().equals("email")).findAny().orElseThrow();
        Column relationCol = table.getColumns().stream()
                .filter(c -> c.getName().equals("relatedE3")).findAny().orElseThrow();

        // 6.3: DataColumn-based column has attributeType set and representsRelation null
        assertNotNull(emailCol.getAttributeType());
        assertEquals("email", emailCol.getAttributeType().getName());
        assertNull(emailCol.getRepresentsRelation());
        assertEquals(Sort.ASC, emailCol.getSort());
        // customImplementation is carried to the UI column (ETL TableColumn rule)
        assertTrue(emailCol.isCustomImplementation());
        assertFalse(table.getColumns().stream()
                .filter(c -> c.getName().equals("relatedE3")).findAny().orElseThrow().isCustomImplementation());

        // 6.4: RelationColumn-based column has representsRelation and representationOfRelation set, attributeType null
        assertNull(relationCol.getAttributeType());
        assertNotNull(relationCol.getRepresentsRelation());
        assertTrue(relationCol.getRepresentsRelation() instanceof RelationType);
        assertEquals("relatedE3", relationCol.getRepresentsRelation().getName());
        assertNotNull(relationCol.getRepresentationOfRelation());
        assertTrue(relationCol.getRepresentationOfRelation() instanceof AttributeType);
        assertEquals("label", relationCol.getRepresentationOfRelation().getName());
        assertEquals(Sort.DESC, relationCol.getSort());
        assertEquals(Pin.RIGHT, relationCol.getPinned());

        // 6.5: No filter created for the RelationColumn
        assertTrue(table.getFilters().stream()
                .noneMatch(f -> f.getName().contains("relatedE3")));
    }

    /**
     * ETL AccessTablePageDefinition guard: s.target.isTableDefined() (at least one non-query column; an empty table has none).
     * Zeta checked only table != null, so a table without usable columns got an AccessTablePage whose
     * Filter/Refresh actions referenced uncontained action definitions (rackinspect AiService).
     */
    @ParameterizedTest
    @MethodSource("transformationModes")
    void testAccessTablePageRequiresNonQueryColumn(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);

        StringType string = newStringTypeBuilder().withName("string").withMaxLength(64).build();

        DataMember withColumnName = newDataMemberBuilder().withName("name")
                .withMemberType(MemberType.STORED).withDataType(string).build();
        withColumnName.setBinding(withColumnName);
        EntityType withColumn = newEntityTypeBuilder().withName("WithColumn")
                .withAttributes(withColumnName)
                .withTable(newTransferObjectTableBuilder().withName("withColumnTable")
                        .withColumns(newDataColumnBuilder().withName("name").withDataFeature(withColumnName).build())
                        .build())
                .build();
        withColumn.setMapping(newMappingBuilder().withTarget(withColumn).build());

        DataMember noColumnName = newDataMemberBuilder().withName("name")
                .withMemberType(MemberType.STORED).withDataType(string).build();
        noColumnName.setBinding(noColumnName);
        EntityType noColumns = newEntityTypeBuilder().withName("NoColumns")
                .withAttributes(noColumnName)
                .withTable(newTransferObjectTableBuilder().withName("noColumnsTable").build())
                .build();
        noColumns.setMapping(newMappingBuilder().withTarget(noColumns).build());

        Access withColumnAccess = newAccessBuilder().withName("withColumns").withTarget(withColumn)
                .withLower(0).withUpper(-1).withCreateable(false).withUpdateable(false).withDeleteable(false).build();
        Access noColumnsAccess = newAccessBuilder().withName("noColumns").withTarget(noColumns)
                .withLower(0).withUpper(-1).withCreateable(false).withUpdateable(false).withDeleteable(false).build();

        // SYSTEM actor, like rackinspect AiService: ESM validation allows its accessed tables to have no columns
        ActorType actor = newActorTypeBuilder().withName("Actor").withRealm("sandbox")
                .withKind(hu.blackbelt.judo.meta.esm.accesspoint.ActorKind.SYSTEM).build();
        useActorType(actor).withAccesses(withColumnAccess, noColumnsAccess).build();

        esmModel.addContent(newModelBuilder().withName("Model")
                .withElements(actor, withColumn, noColumns, string).build());

        transform();

        Application application = allUi(Application.class)
                .filter(a -> actor.getFQName().endsWith(a.getName())).findAny().orElseThrow();
        assertTrue(application.getPages().stream()
                        .anyMatch(p -> p.getName().endsWith("withColumns::AccessTablePage")),
                "table with a column gets an AccessTablePage");
        assertTrue(application.getPages().stream()
                        .noneMatch(p -> p.getName().endsWith("noColumns::AccessTablePage")),
                "table without a non-query column gets no AccessTablePage");
        // Nothing may be left outside the Application (uncontained action definitions)
        assertTrue(uiModel.getResource().getContents().stream().allMatch(o -> o instanceof Application),
                "UI resource roots: " + uiModel.getResource().getContents().stream()
                        .map(o -> o.eClass().getName()).toList());
    }

    /**
     * ETL TabularReferenceFieldLinkButtonGroup: View/Create need relation.target.isViewDefined() (view with
     * components), Set/Unset need isTableDefined(). Zeta checked only view/table != null, so a link to a
     * target with an empty view got a View button (rackinspect WorkReport.supervisor).
     */
    @ParameterizedTest
    @MethodSource("transformationModes")
    void testLinkViewButtonRequiresNonEmptyTargetView(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);

        StringType string = newStringTypeBuilder().withName("string").withMaxLength(64).build();

        DataMember personName = newDataMemberBuilder().withName("name")
                .withMemberType(MemberType.STORED).withDataType(string).build();
        personName.setBinding(personName);
        EntityType person = newEntityTypeBuilder().withName("Person")
                .withAttributes(personName)
                .withTable(newTransferObjectTableBuilder().withName("personTable")
                        .withColumns(newDataColumnBuilder().withName("name").withLabel("Name").withDataFeature(personName).build())
                        .build())
                .withView(newTransferObjectViewBuilder().withName("personView").build()) // empty view
                .build();
        person.setMapping(newMappingBuilder().withTarget(person).build());

        DataMember reportTitle = newDataMemberBuilder().withName("title")
                .withMemberType(MemberType.STORED).withDataType(string).build();
        reportTitle.setBinding(reportTitle);
        OneWayRelationMember supervisor = newOneWayRelationMemberBuilder().withName("supervisor")
                .withTarget(person).withLower(0).withUpper(1)
                .withMemberType(MemberType.STORED).withRelationKind(RelationKind.AGGREGATION)
                .withCreateable(false).withUpdateable(false).withDeleteable(false)
                .build();
        supervisor.setBinding(supervisor);

        TabularReferenceField supervisorLink = newTabularReferenceFieldBuilder()
                .withName("supervisorLink").withLabel("Supervisor")
                .withRelationFeature(supervisor)
                .withColumns(newDataColumnBuilder().withName("name").withLabel("Name").withDataFeature(personName).build())
                .build();
        EntityType report = newEntityTypeBuilder().withName("Report")
                .withAttributes(reportTitle)
                .withRelations(supervisor)
                .withTable(newTransferObjectTableBuilder().withName("reportTable")
                        .withColumns(newDataColumnBuilder().withName("title").withLabel("Title").withDataFeature(reportTitle).build())
                        .build())
                .withView(newTransferObjectViewBuilder().withName("reportView").withComponents(supervisorLink).build())
                .build();
        report.setMapping(newMappingBuilder().withTarget(report).build());

        Access reports = newAccessBuilder().withName("reports").withTarget(report)
                .withLower(0).withUpper(-1).withCreateable(false).withUpdateable(false).withDeleteable(false).build();
        ActorType actor = newActorTypeBuilder().withName("Actor").withRealm("sandbox").build();
        useActorType(actor).withAccesses(reports).build();

        esmModel.addContent(newModelBuilder().withName("Model")
                .withElements(actor, person, report, string).build());

        transform();

        List<String> linkButtons = allUi(Link.class)
                .filter(l -> l.getName().startsWith("supervisorLink"))
                .filter(l -> l.getActionButtonGroup() != null)
                .flatMap(l -> l.getActionButtonGroup().getButtons().stream())
                .map(NamedElement::getName)
                .toList();
        assertFalse(allUi(Link.class).noneMatch(l -> l.getName().startsWith("supervisorLink")), "supervisor link generated");
        assertTrue(linkButtons.stream().noneMatch(n -> n.endsWith("::View")),
                "no View button for a target with an empty view: " + linkButtons);
    }
}
