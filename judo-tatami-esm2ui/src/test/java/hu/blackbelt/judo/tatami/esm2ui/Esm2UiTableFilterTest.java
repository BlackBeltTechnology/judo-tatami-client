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
import hu.blackbelt.judo.meta.esm.ui.*;
import hu.blackbelt.judo.meta.esm.ui.FilterOperationType;
import hu.blackbelt.judo.meta.ui.*;
import hu.blackbelt.judo.meta.ui.DialogSize;
import hu.blackbelt.judo.meta.ui.Filter;
import hu.blackbelt.judo.meta.ui.VisualElement;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.tatami.client.utils.TransformationMode;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Optional;

import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.*;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newNumericTypeBuilder;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newStringTypeBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.*;
import static org.junit.jupiter.api.Assertions.*;

public class Esm2UiTableFilterTest extends AbstractModelTest {
	@Override
	public String getModelName() {
		return "Model";
	}
	
    @ParameterizedTest(name = "{0}")
    @MethodSource("transformationModes")  // TODO: Change to transformationModes when ZETA is fully implemented
    void testTableFilters(TransformationMode mode, TestInfo testInfo) throws Exception {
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
                .withFilters(
                        newDataFilterBuilder()
                                .withName(emailAttribute.getName() + "Filter")
                                .withDataFeature(emailAttribute)
                                .withAlwaysShown(true)
                                .withMultiValue(true)
                                .withRange(true)
                                .withCol(4)
                                .withLabel("FilterLabel")
                                .withIconName("icon-1")
                                .withDefaultOperation(FilterOperationType.EQUAL)
                                .build()
                )
                .build();


        TransferObjectView viewForE1 = newTransferObjectViewBuilder()
                .withName("viewForE1")
                .withGenerateVisualPropertiesHook(true)
                .withComponents(
                        tabular1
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
                .filter(p -> p.getDataElement().getName().equals(access1.getName())).findAny();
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

        assertTrue(uiTable1.isPresent());
        assertTrue(uiTable1.get() instanceof Table);


        Table table1 = (Table) uiTable1.get();

        assertEquals(1, table1.getFilters().size());
        Filter filter = table1.getFilters().get(0);
        assertTrue(filter.isRange());
        assertTrue(filter.isAlwaysShown());
        assertTrue(filter.isMultiValue());
        assertEquals(4, filter.getCol());
        assertEquals("emailFilter::Filter", filter.getName());
        assertEquals("FilterLabel", filter.getLabel());
    }
}
