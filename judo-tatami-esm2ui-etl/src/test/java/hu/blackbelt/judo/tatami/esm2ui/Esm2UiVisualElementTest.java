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
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.type.*;
import hu.blackbelt.judo.meta.esm.ui.Action;
import hu.blackbelt.judo.meta.esm.ui.Divider;
import hu.blackbelt.judo.meta.esm.ui.Fit;
import hu.blackbelt.judo.meta.esm.ui.Icon;
import hu.blackbelt.judo.meta.esm.ui.Placement;
import hu.blackbelt.judo.meta.esm.ui.Stretch;
import hu.blackbelt.judo.meta.esm.ui.*;
import hu.blackbelt.judo.meta.esm.ui.TabOrientation;
import hu.blackbelt.judo.meta.ui.VisualElement;
import hu.blackbelt.judo.meta.ui.*;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.tatami.core.TransformationMode;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.*;
import java.util.stream.Collectors;

import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.*;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newAnnotationBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newInheritedOperationReferenceBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newOperationBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newDataMemberBuilder;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.*;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.*;
import static org.junit.jupiter.api.Assertions.*;

public class Esm2UiVisualElementTest extends AbstractModelTest {
	@Override
	public String getModelName() {
		return "Model";
	}
	
	@ParameterizedTest(name = "{0}")
    @MethodSource("transformationModes")  // TODO: Change to transformationModes when ZETA is fully implemented
    void testCreateButtonFromActionButton(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);
        final String MODEL_NAME = "Model";
        final String ENTITY_TYPE_NAME_1 = "E1";
        final String ACTOR_TYPE_NAME = "Actor";

        ActorType actor = newActorTypeBuilder()
                .withName(ACTOR_TYPE_NAME)
                .withRealm("sandbox")
                .build();

        StringType str = newStringTypeBuilder().withName("string")
                .withMaxLength(256).build();

        DataMember attribute = newDataMemberBuilder().withName("attr")
                .withDataType(str).build();
        attribute.setBinding(attribute);

        final EntityType e1 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_1)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withAttributes(attribute)
                .build();
        useEntityType(e1).withMappedEntity(e1).build();

        Access access1 = newAccessBuilder().withName("e1")
                .withTarget(e1)
                .withLower(0)
                .withUpper(-1)
                .withCreateable(true)
                .build();

        useActorType(actor).withAccesses(access1).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(actor, e1, str).build();

        SimpleOrderModel.addUiElementsToTransferObjects(model);

        useTransferObjectForm(e1.getForm()).withComponents(
                newGroupBuilder().withName("groupForActionButtons")
                    .withComponents(
                            newActionButtonBuilder().withName("action1").withLabel("CANCEL").withRow(4).withCol(2).withFit(Fit.LOOSE).withAction(Action.CANCEL).build(),
                            newActionButtonBuilder().withName("action2").withLabel("SUBMIT").withRow(1).withCol(3).withFit(Fit.TIGHT).withAction(Action.SUBMIT).build()
                            ).build()
                ).build();

        esmModel.addContent(model);

        transform();

        final Optional<Application> application = allUi(Application.class).filter(a -> actor.getFQName().endsWith(a.getName()))
                .findAny();
        assertTrue(application.isPresent());

        final Optional<PageDefinition> e1FormPage = application.get().getPages().stream().filter(p -> p.getName().endsWith("FormPage") && p.getDataElement().getName().equals(access1.getName())).findAny();
        assertTrue(e1FormPage.isPresent());

        final Optional<Button> uiButton1 = allUi(Button.class).filter(b -> b.getPageContainer().equals(e1FormPage.get().getContainer()) && b.getName().equals("action1")).findAny();
        assertTrue(uiButton1.isPresent());
        assertEquals(2d, uiButton1.get().getCol());
        assertEquals(4d, uiButton1.get().getRow());
        assertEquals("CANCEL", uiButton1.get().getLabel());
        assertTrue(uiButton1.get().getActionDefinition() instanceof BackActionDefinition);
        assertEquals(hu.blackbelt.judo.meta.ui.Fit.LOOSE, uiButton1.get().getFit());

        final Optional<Button> uiButton2 = allUi(Button.class).filter(b -> b.getPageContainer().equals(e1FormPage.get().getContainer()) && b.getName().equals("action2")).findAny();
        assertTrue(uiButton2.isPresent());
        assertEquals(3d, uiButton2.get().getCol());
        assertEquals(1d, uiButton2.get().getRow());
        assertEquals("SUBMIT", uiButton2.get().getLabel());
        assertTrue(uiButton2.get().getActionDefinition() instanceof CustomActionDefinition);
        assertEquals(hu.blackbelt.judo.meta.ui.Fit.TIGHT, uiButton2.get().getFit());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("transformationModes")  // TODO: Change to transformationModes when ZETA is fully implemented
    void testCreateFlexFromContainer(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);
        final String MODEL_NAME = "Model";
        final String ENTITY_TYPE_NAME_1 = "E1";
        final String ENTITY_TYPE_NAME_2 = "E2";
        final String ACTOR_TYPE_NAME = "Actor";

        PasswordType password = newPasswordTypeBuilder().withName("password").build();
        StringType string = newStringTypeBuilder().withName("string").withMaxLength(256)
                .withRegExp(".*").build();
        NumericType numeric = newNumericTypeBuilder().withName("numeric")
                .withPrecision(2).withScale(1).build();
        DataMember passwordAttribute = newDataMemberBuilder().withName("password").withDataType(password)
                .withMemberType(MemberType.STORED).build();
        DataMember stringAttribute = newDataMemberBuilder().withName("name").withDataType(string)
                .withMemberType(MemberType.STORED).build();
        DataMember numericAttribute = newDataMemberBuilder().withName("id").withDataType(numeric)
                .withMemberType(MemberType.STORED).build();
        DataMember stringAttribute2 = newDataMemberBuilder().withName("name").withDataType(string)
                .withMemberType(MemberType.STORED).build();

        ActorType actor = newActorTypeBuilder()
                .withName(ACTOR_TYPE_NAME)
                .withRealm("sandbox")
                .build();

        final EntityType e1 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_1)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withAttributes(numericAttribute, stringAttribute, passwordAttribute)
                .build();
        useEntityType(e1).withMappedEntity(e1).build();
        final EntityType e2 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_2)
                .withCreateable(true)
                .withUpdateable(true)
                .withDeleteable(true)
                .withAttributes(stringAttribute2)
                .build();
        useEntityType(e2).withMappedEntity(e2).build();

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

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(actor, e1, numeric, password, string, e2).build();

        DataField dataField1 = newDataFieldBuilder().withName(stringAttribute.getName()).withLabel(stringAttribute.getName().toUpperCase())
                    .withIconName(SimpleOrderModel.getIconName(stringAttribute)).withDataFeature(stringAttribute).withCol(3).withStretch(Stretch.BOTH).build();
        DataField dataField2 = newDataFieldBuilder().withName(numericAttribute.getName()).withLabel(numericAttribute.getName().toUpperCase())
                .withIconName(SimpleOrderModel.getIconName(numericAttribute)).withDataFeature(numericAttribute).withCol(3).withStretch(Stretch.BOTH).build();
        DataField dataField3 = newDataFieldBuilder().withName(passwordAttribute.getName()).withLabel(passwordAttribute.getName().toUpperCase())
                .withIconName(SimpleOrderModel.getIconName(passwordAttribute)).withDataFeature(passwordAttribute).withCol(3).withStretch(Stretch.BOTH).build();

        //stretch NONE, HORIZONTAL, VERTICAL, BOTH
        //fit LOOSE, TIGHT
        Group group1 = newGroupBuilder().withName("group1").withCol(4).withRow(6)
                .withFrame(true)
                .withSubTheme("bello")
                .withStretch(Stretch.NONE)
                .withFit(Fit.LOOSE)
                .withComponents(newPlaceholderBuilder().withName("ph1").build())
                .build();

        Group group2 = newGroupBuilder().withName("group2").withCol(8).withRow(2)
                .withFrame(false)
                .withStretch(Stretch.HORIZONTAL)
                .withFit(Fit.LOOSE)
                .withComponents(newPlaceholderBuilder().withName("ph2").build())
                .build();

        Group group3 = newGroupBuilder().withName("group3").withCol(4).withRow(6)
                .withFrame(true)
                .withStretch(Stretch.VERTICAL)
                .withFit(Fit.TIGHT)
                .withComponents(newPlaceholderBuilder().withName("ph3").build())
                .build();

        Group group4 = newGroupBuilder().withName("group4").withCol(8).withRow(2)
                .withFrame(false)
                .withStretch(Stretch.BOTH)
                .withFit(Fit.TIGHT)
                .withComponents(newPlaceholderBuilder().withName("ph4").build())
                .build();

        //direction HORIZONTAL / VERTICAL / DEFAULT (gets the root's direction, which is horizontal if default)

        Group group5 = newGroupBuilder().withName("group5").withCol(4).withRow(6)
                .withFrame(true)
                .withLayout(Layout.HORIZONTAL)
                .build();

        Group group6 = newGroupBuilder().withName("group6").withCol(8).withRow(2)
                .withFrame(false)
                .withLayout(Layout.VERTICAL)
                .build();

        Group group7 = newGroupBuilder().withName("group7").withCol(8).withRow(2)
                .withFrame(false)
                .withLayout(Layout.DEFAULT)
                .build();

        Group group8 = newGroupBuilder().withName("group8").withCol(8).withRow(2)
                .withFrame(false)
                .withLayout(Layout.VERTICAL)
                .withComponents(newGroupBuilder().withName("group").withLayout(Layout.DEFAULT).build())
                .build();

        TransferObjectView view2 = newTransferObjectViewBuilder().withName("VIEW").withLabel(e2.getName())
                .withComponents(group1, group2, group3, group4).build();
        TransferObjectForm form2 = newTransferObjectFormBuilder().withName("FORM").withLabel(e2.getName())
                .withComponents(group5, group6, group7, group8).build();

        useEntityType(e2).withForm(form2).withView(view2).build();

        //justify  START, END, SPACE_A, SPACE-B, CENTER
        //align  START, END, STRETCH, CENTER

        Group group9 = newGroupBuilder().withName("group9").withCol(4).withRow(6)
                .withFrame(true)
                .withLayout(Layout.HORIZONTAL)
                .withHorizontal(Horizontal.LEFT)
                .withVertical(Vertical.TOP)
                .build();

        Group group10 = newGroupBuilder().withName("group10").withCol(8).withRow(2)
                .withFrame(false)
                .withLayout(Layout.VERTICAL)
                .withHorizontal(Horizontal.RIGHT)
                .withVertical(Vertical.BOTTOM)
                .build();

        Group group11 = newGroupBuilder().withName("group11").withCol(8).withRow(2)
                .withFrame(false)
                .withLayout(Layout.DEFAULT)
                .withHorizontal(Horizontal.CENTER)
                .withVertical(Vertical.CENTER)
                .build();

        Group group12 = newGroupBuilder().withName("group12").withCol(8).withRow(2)
                .withFrame(false)
                .withLayout(Layout.VERTICAL)
                .withHorizontal(Horizontal.CENTER)
                .withVertical(Vertical.CENTER)
                .withComponents(dataField1, dataField2, dataField3)
                .build();

        Group group13 = newGroupBuilder().withName("group13").withCol(8).withRow(2)
                .withFrame(false)
                .withLayout(Layout.VERTICAL)
                .withHorizontal(Horizontal.SPACE_AROUND)
                .withVertical(Vertical.SPACE_AROUND)
                .build();

        Group group14 = newGroupBuilder().withName("group14").withCol(8).withRow(2)
                .withFrame(false)
                .withLayout(Layout.HORIZONTAL)
                .withHorizontal(Horizontal.SPACE_BETWEEN)
                .withVertical(Vertical.SPACE_BETWEEN)
                .build();

        TransferObjectView view1 = newTransferObjectViewBuilder().withName("VIEW").withLabel(e1.getName())
                .withComponents(group9, group10, group11, group12, group13, group14).build();

        useEntityType(e1).withView(view1).build();

        esmModel.addContent(model);

        transform();

        final Optional<Application> application = allUi(Application.class).filter(a -> actor.getFQName().endsWith(a.getName()))
                .findAny();
        assertTrue(application.isPresent());

        final Optional<PageDefinition> e1ViewPage = application.get().getPages().stream().filter(p -> p.getName().endsWith("ViewPage") &&  p.getDataElement().getName().equals(access1.getName())).findAny();
        assertTrue(e1ViewPage.isPresent());

        final PageContainer defaultContainer1 = e1ViewPage.get().getContainer();
        final Optional<VisualElement> flexFromView1 = defaultContainer1.getChildren().stream().filter(c -> c instanceof Flex && c.getName().equals(view1.getName())).findAny();
        assertTrue(flexFromView1.isPresent());
        assertEquals(6, ((Flex) flexFromView1.get()).getChildren().size());
        Optional<Flex> uiGroup9 = ((Flex) flexFromView1.get()).getChildren().stream().filter(c -> c instanceof Flex && c.getName().equals(group9.getName())).map(c -> (Flex)c).findAny();
        assertTrue(uiGroup9.isPresent());
        assertTrue(uiGroup9.get().getChildren().isEmpty());
        assertEquals(4d, uiGroup9.get().getCol());
        assertEquals(6d, uiGroup9.get().getRow());
        assertNull(uiGroup9.get().getLabel());
        assertEquals(hu.blackbelt.judo.meta.ui.Fit.LOOSE, uiGroup9.get().getFit());
        assertEquals(hu.blackbelt.judo.meta.ui.Axis.HORIZONTAL, uiGroup9.get().getDirection());
        assertEquals(hu.blackbelt.judo.meta.ui.MainAxisAlignment.START, uiGroup9.get().getMainAxisAlignment());
        assertEquals(hu.blackbelt.judo.meta.ui.CrossAxisAlignment.START, uiGroup9.get().getCrossAxisAlignment());

        Optional<Flex> uiGroup10 = ((Flex) flexFromView1.get()).getChildren().stream().filter(c -> c instanceof Flex && c.getName().equals(group10.getName())).map(c -> (Flex)c).findAny();
        assertTrue(uiGroup10.isPresent());
        assertTrue(uiGroup10.get().getChildren().isEmpty());
        assertEquals(8d, uiGroup10.get().getCol());
        assertEquals(2d, uiGroup10.get().getRow());
        assertNull(uiGroup10.get().getLabel());
        assertEquals(hu.blackbelt.judo.meta.ui.Fit.LOOSE, uiGroup10.get().getFit());
        assertEquals(hu.blackbelt.judo.meta.ui.Axis.VERTICAL, uiGroup10.get().getDirection());
        assertEquals(hu.blackbelt.judo.meta.ui.MainAxisAlignment.END, uiGroup10.get().getMainAxisAlignment());
        assertEquals(hu.blackbelt.judo.meta.ui.CrossAxisAlignment.END, uiGroup10.get().getCrossAxisAlignment());

        Optional<Flex> uiGroup11 = ((Flex) flexFromView1.get()).getChildren().stream().filter(c -> c instanceof Flex && c.getName().equals(group11.getName())).map(c -> (Flex)c).findAny();
        assertTrue(uiGroup11.isPresent());
        assertTrue(uiGroup11.get().getChildren().isEmpty());
        assertEquals(8d, uiGroup11.get().getCol());
        assertEquals(2d, uiGroup11.get().getRow());
        assertNull(uiGroup11.get().getLabel());
        assertEquals(hu.blackbelt.judo.meta.ui.Fit.LOOSE, uiGroup11.get().getFit());
        assertEquals(hu.blackbelt.judo.meta.ui.Axis.HORIZONTAL, uiGroup11.get().getDirection());
        assertEquals(hu.blackbelt.judo.meta.ui.MainAxisAlignment.CENTER, uiGroup11.get().getMainAxisAlignment());
        assertEquals(hu.blackbelt.judo.meta.ui.CrossAxisAlignment.CENTER, uiGroup11.get().getCrossAxisAlignment());

        Optional<Flex> uiGroup12 = ((Flex) flexFromView1.get()).getChildren().stream().filter(c -> c instanceof Flex && c.getName().equals(group12.getName())).map(c -> (Flex)c).findAny();
        assertTrue(uiGroup12.isPresent());
        assertEquals(3, uiGroup12.get().getChildren().size());
        assertEquals(8d, uiGroup12.get().getCol());
        assertEquals(2d, uiGroup12.get().getRow());
        assertNull(uiGroup12.get().getLabel());
        assertEquals(hu.blackbelt.judo.meta.ui.Fit.LOOSE, uiGroup12.get().getFit());
        assertEquals(hu.blackbelt.judo.meta.ui.Axis.VERTICAL, uiGroup12.get().getDirection());
        assertEquals(hu.blackbelt.judo.meta.ui.MainAxisAlignment.CENTER, uiGroup12.get().getMainAxisAlignment());
        assertEquals(hu.blackbelt.judo.meta.ui.CrossAxisAlignment.STRETCH, uiGroup12.get().getCrossAxisAlignment());

        Optional<Flex> uiGroup13 = ((Flex) flexFromView1.get()).getChildren().stream().filter(c -> c instanceof Flex && c.getName().equals(group13.getName())).map(c -> (Flex)c).findAny();
        assertTrue(uiGroup13.isPresent());
        assertTrue(uiGroup13.get().getChildren().isEmpty());
        assertEquals(8d, uiGroup13.get().getCol());
        assertEquals(2d, uiGroup13.get().getRow());
        assertNull(uiGroup13.get().getLabel());
        assertEquals(hu.blackbelt.judo.meta.ui.Fit.LOOSE, uiGroup13.get().getFit());
        assertEquals(hu.blackbelt.judo.meta.ui.Axis.VERTICAL, uiGroup13.get().getDirection());
        assertEquals(hu.blackbelt.judo.meta.ui.MainAxisAlignment.SPACEAROUND, uiGroup13.get().getMainAxisAlignment());
        assertEquals(hu.blackbelt.judo.meta.ui.CrossAxisAlignment.CENTER, uiGroup13.get().getCrossAxisAlignment());

        Optional<Flex> uiGroup14 = ((Flex) flexFromView1.get()).getChildren().stream().filter(c -> c instanceof Flex && c.getName().equals(group14.getName())).map(c -> (Flex)c).findAny();
        assertTrue(uiGroup14.isPresent());
        assertTrue(uiGroup14.get().getChildren().isEmpty());
        assertEquals(8d, uiGroup14.get().getCol());
        assertEquals(2d, uiGroup14.get().getRow());
        assertNull(uiGroup14.get().getLabel());
        assertEquals(hu.blackbelt.judo.meta.ui.Fit.LOOSE, uiGroup14.get().getFit());
        assertEquals(hu.blackbelt.judo.meta.ui.Axis.HORIZONTAL, uiGroup14.get().getDirection());
        assertEquals(hu.blackbelt.judo.meta.ui.MainAxisAlignment.SPACEBETWEEN, uiGroup14.get().getMainAxisAlignment());
        assertEquals(hu.blackbelt.judo.meta.ui.CrossAxisAlignment.CENTER, uiGroup14.get().getCrossAxisAlignment());

        final Optional<PageDefinition> e2ViewPage = application.get().getPages().stream().filter(p -> p.getName().endsWith("ViewPage") && p.getDataElement().getName().equals(access2.getName())).findAny();
        assertTrue(e2ViewPage.isPresent());
        final PageContainer defaultContainer2 = e2ViewPage.get().getContainer();
        final Optional<VisualElement> flexFromView2 = defaultContainer2.getChildren().stream().filter(c -> c instanceof Flex && c.getName().equals(view2.getName())).findAny();
        assertTrue(flexFromView2.isPresent());
        assertEquals(4, ((Flex) flexFromView2.get()).getChildren().size());

        Optional<Flex> uiGroup1 = ((Flex) flexFromView2.get()).getChildren().stream().filter(c -> c instanceof Flex && c.getName().equals(group1.getName())).map(c -> (Flex)c).findAny();
        assertTrue(uiGroup1.isPresent());
        assertEquals("bello", uiGroup1.get().getSubTheme());
        assertEquals(1, uiGroup1.get().getChildren().size());
        assertEquals(hu.blackbelt.judo.meta.ui.Fit.LOOSE, uiGroup1.get().getFit());
        assertEquals(hu.blackbelt.judo.meta.ui.Stretch.NONE, uiGroup1.get().getStretch());

        Optional<Flex> uiGroup2 = ((Flex) flexFromView2.get()).getChildren().stream().filter(c -> c instanceof Flex && c.getName().equals(group2.getName())).map(c -> (Flex)c).findAny();
        assertTrue(uiGroup2.isPresent());
        assertEquals(1, uiGroup2.get().getChildren().size());
        assertEquals(hu.blackbelt.judo.meta.ui.Fit.LOOSE, uiGroup2.get().getFit());
        assertEquals(hu.blackbelt.judo.meta.ui.Stretch.HORIZONTAL, uiGroup2.get().getStretch());

        Optional<Flex> uiGroup3 = ((Flex) flexFromView2.get()).getChildren().stream().filter(c -> c instanceof Flex && c.getName().equals(group3.getName())).map(c -> (Flex)c).findAny();
        assertTrue(uiGroup3.isPresent());
        assertEquals(1, uiGroup3.get().getChildren().size());
        assertEquals(hu.blackbelt.judo.meta.ui.Fit.TIGHT, uiGroup3.get().getFit());
        assertEquals(hu.blackbelt.judo.meta.ui.Stretch.VERTICAL, uiGroup3.get().getStretch());

        Optional<Flex> uiGroup4 = ((Flex) flexFromView2.get()).getChildren().stream().filter(c -> c instanceof Flex && c.getName().equals(group4.getName())).map(c -> (Flex)c).findAny();
        assertTrue(uiGroup4.isPresent());
        assertEquals(1, uiGroup4.get().getChildren().size());
        assertEquals(hu.blackbelt.judo.meta.ui.Fit.TIGHT, uiGroup4.get().getFit());
        assertEquals(hu.blackbelt.judo.meta.ui.Stretch.BOTH, uiGroup4.get().getStretch());


        final Optional<PageDefinition> e2CreatePage = application.get().getPages().stream().filter(p -> p.getName().endsWith("FormPage") && p.getDataElement().getName().equals(access2.getName())).findAny();
        assertTrue(e2CreatePage.isPresent());
        final PageContainer defaultContainer3 = e2CreatePage.get().getContainer();
        final Optional<VisualElement> flexFromForm = defaultContainer3.getChildren().stream().filter(c -> c instanceof Flex && c.getName().equals(form2.getName())).findAny();
        assertTrue(flexFromForm.isPresent());
        assertEquals(4, ((Flex) flexFromForm.get()).getChildren().size());

        Optional<Flex> uiGroup5 = ((Flex) flexFromForm.get()).getChildren().stream().filter(c -> c instanceof Flex && c.getName().equals(group5.getName())).map(c -> (Flex)c).findAny();
        assertTrue(uiGroup5.isPresent());
        assertTrue(uiGroup5.get().getChildren().isEmpty());
        assertEquals(hu.blackbelt.judo.meta.ui.Axis.HORIZONTAL, uiGroup5.get().getDirection());

        Optional<Flex> uiGroup6 = ((Flex) flexFromForm.get()).getChildren().stream().filter(c -> c instanceof Flex && c.getName().equals(group6.getName())).map(c -> (Flex)c).findAny();
        assertTrue(uiGroup6.isPresent());
        assertTrue(uiGroup6.get().getChildren().isEmpty());
        assertEquals(hu.blackbelt.judo.meta.ui.Axis.VERTICAL, uiGroup6.get().getDirection());

        Optional<Flex> uiGroup7 = ((Flex) flexFromForm.get()).getChildren().stream().filter(c -> c instanceof Flex && c.getName().equals(group7.getName())).map(c -> (Flex)c).findAny();
        assertTrue(uiGroup7.isPresent());
        assertTrue(uiGroup7.get().getChildren().isEmpty());
        assertEquals(hu.blackbelt.judo.meta.ui.Axis.HORIZONTAL, uiGroup7.get().getDirection());

        Optional<Flex> uiGroup8 = ((Flex) flexFromForm.get()).getChildren().stream().filter(c -> c instanceof Flex && c.getName().equals(group8.getName())).map(c -> (Flex)c).findAny();
        assertTrue(uiGroup8.isPresent());
        assertEquals(1, uiGroup8.get().getChildren().size());
        assertEquals(hu.blackbelt.judo.meta.ui.Axis.VERTICAL, uiGroup8.get().getDirection());
        assertEquals(hu.blackbelt.judo.meta.ui.Axis.VERTICAL, ((Flex) uiGroup8.get().getChildren().get(0)).getDirection());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("transformationModes")  // TODO: Change to transformationModes when ZETA is fully implemented
    void testTransformTabularReferenceField(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);
        /*
         * 1. if no columns are defined - placeholder is created
         * 2. if the relation represented by the tabular ref field is association - button is created, button action target is the table page of the relation target
         * 3. if the relation represented by the tabular ref field is composition / aggregation - table is created - target defined / not target defined
         */
        final String MODEL_NAME = "Model";
        final String ENTITY_TYPE_NAME_1 = "E1";
        final String ENTITY_TYPE_NAME_2 = "E2";
        final String ENTITY_TYPE_NAME_3 = "E3";
        final String ENTITY_TYPE_NAME_4 = "E4";
        final String ENTITY_TYPE_NAME_5 = "E5";
        final String ENTITY_TYPE_NAME_6 = "E6";
        final String ACTOR_TYPE_NAME = "Actor";

        StringType string = newStringTypeBuilder().withName("string").withMaxLength(256)
                .withRegExp(".*").build();
        NumericType numeric = newNumericTypeBuilder().withName("numeric")
                .withPrecision(2).withScale(0).build();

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

        DataMember idE4 = newDataMemberBuilder().withName("id").withDataType(numeric).withRequired(true).withIdentifier(true).build();
        DataMember nameE4 = newDataMemberBuilder().withName("name").withDataType(string).build();
        final EntityType e4 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_4)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withAttributes(idE4, nameE4)
                .build();
        useEntityType(e4).withMappedEntity(e4).build();
        final EntityType e5 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_5)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .build();
        useEntityType(e5).withMappedEntity(e5).build();

        DataMember idE6 = newDataMemberBuilder().withName("id").withDataType(numeric).withRequired(true).withIdentifier(true).build();
        DataMember nameE6 = newDataMemberBuilder().withName("name").withDataType(string).build();
        final EntityType e6 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_6)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withAttributes(idE6, nameE6)
                .build();
        useEntityType(e6).withMappedEntity(e6).build();

        ActorType actor = newActorTypeBuilder()
                .withName(ACTOR_TYPE_NAME)
                .withRealm("sandbox")
                .build();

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
                .withCreateable(false)
                .build();

        Access access3 = newAccessBuilder().withName("e3")
                .withTarget(e3)
                .withLower(0)
                .withUpper(-1)
                .withCreateable(false)
                .build();

        /*
         * 2. if the relation represented by the tabular ref field is association - button is created, button action target is the table page of the relation target
         */
        OneWayRelationMember association = newOneWayRelationMemberBuilder()
                .withName("association")
                .withLower(0)
                .withUpper(-1)
                .withTarget(e6)
                .withMemberType(MemberType.STORED)
                .withRelationKind(RelationKind.ASSOCIATION)
                .build();

        useEntityType(e2).withRelations(association).build();

        TabularReferenceField tabular5 = newTabularReferenceFieldBuilder().withName(association.getName())
                .withLabel(association.getName().toUpperCase()).withRelationFeature(association).withCol(12)
                .withColumns(newDataColumnBuilder().withName(idE6.getName()).withDataFeature(idE6).build(),
                        newDataColumnBuilder().withName(nameE6.getName()).withDataFeature(nameE6).build())
                .build();

        useEntityType(e6).withTable(
                newTransferObjectTableBuilder().withName(e6.getName() + "TABLE")
                    .withColumns(newDataColumnBuilder().withName(idE6.getName()).withDataFeature(idE6).build(),
                            newDataColumnBuilder().withName(nameE6.getName()).withDataFeature(nameE6).build())
                    .build()
                ).build();

        useEntityType(e2).withView(
                newTransferObjectViewBuilder().withName(e2.getName() + "VIEW")
                    .withComponents(tabular5)
                ).build();

        final TransferObjectType t3 = newTransferObjectTypeBuilder()
                .withName("transfer3")
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .build();
        useTransferObjectType(t3).withMappedEntity(e3).build();
        final TransferObjectType t4 = newTransferObjectTypeBuilder()
                .withName("transfer4")
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .build();
        useTransferObjectType(t4).withMappedEntity(e4).build();

        /*
         * 3. if the relation represented by the tabular ref field is composition / aggregation - table is created - target defined / not target defined
         */
        OneWayRelationMember composition = newOneWayRelationMemberBuilder()
                .withName("composition")
                .withLower(0)
                .withUpper(-1)
                .withTarget(e4)
                .withMemberType(MemberType.STORED)
                .withRelationKind(RelationKind.COMPOSITION)
                .build();
        OneWayRelationMember associationSingle = newOneWayRelationMemberBuilder()
                .withName("associationSingle")
                .withLower(0)
                .withUpper(1)
                .withTarget(e4)
                .withMemberType(MemberType.STORED)
                .withRelationKind(RelationKind.ASSOCIATION)
                .build();
        OneWayRelationMember associationSingleMapped = newOneWayRelationMemberBuilder()
                .withName("associationSingleMapped")
                .withLower(0)
                .withUpper(1)
                .withTarget(t4)
                .withMemberType(MemberType.MAPPED)
                .withRelationKind(RelationKind.ASSOCIATION)
                .withBinding(associationSingle)
                .build();

        useEntityType(e3).withRelations(composition, associationSingle).build();

        useTransferObjectType(t3).withRelations(associationSingleMapped).build();

        TabularReferenceField tabular7 = newTabularReferenceFieldBuilder().withName(composition.getName())
                .withLabel(composition.getName().toUpperCase()).withRelationFeature(composition).withCol(12)
                .withColumns(newDataColumnBuilder().withName(idE4.getName()).withDataFeature(idE4).build(),
                        newDataColumnBuilder().withName(nameE4.getName()).withDataFeature(nameE4).withCustomImplementation(true).build())
                .build();
        TabularReferenceField tabular9 = newTabularReferenceFieldBuilder().withName(associationSingle.getName())
                .withLabel(associationSingle.getName().toUpperCase())
                .withRelationFeature(associationSingle)
                .withCol(12)
                .withRepresentationComponent("table")
                .withColumns(newDataColumnBuilder().withName(idE4.getName()).withDataFeature(idE4).build(),
                        newDataColumnBuilder().withName(nameE4.getName()).withDataFeature(nameE4).build())
                .build();

        useEntityType(e4).withTable(
                newTransferObjectTableBuilder().withName(e4.getName() + "TABLE")
                    .withColumns(newDataColumnBuilder().withName(idE4.getName()).withDataFeature(idE4).build(),
                            newDataColumnBuilder().withName(nameE4.getName()).withDataFeature(nameE4).withCustomImplementation(true).build())
                    .build()
                ).build();

        useEntityType(e3).withView(
                newTransferObjectViewBuilder().withName(e3.getName() + "VIEW")
                    .withComponents(tabular7, tabular9)
                ).build();

        useActorType(actor).withAccesses(access1, access2, access3).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(actor, e1, e2, e3, e4, e5, e6, t3, t4, string, numeric).build();

        esmModel.addContent(model);

        transform();

        final Optional<Application> application = allUi(Application.class).filter(a -> actor.getFQName().endsWith(a.getName())).findAny();
        assertTrue(application.isPresent());

        final Optional<PageDefinition> e2ViewPage = application.get().getPages().stream().filter(p -> p.getDataElement().getName().equals(access2.getName())).findAny();
        assertTrue(e2ViewPage.isPresent());
        final PageContainer defaultContainer2 = e2ViewPage.get().getContainer();
        final Optional<VisualElement> flexFromViewOpt2 = defaultContainer2.getChildren().stream().filter(c -> c instanceof Flex && c.getName().equals(e2.getView().getName())).findAny();
        assertTrue(flexFromViewOpt2.isPresent());
        Flex flexFromView2 = (Flex) flexFromViewOpt2.get();
        assertEquals(1, flexFromView2.getChildren().size());
        assertTrue(flexFromView2.getChildren().stream().allMatch(c -> c instanceof Button));

        final Optional<PageDefinition> e3ViewPage = application.get().getPages().stream().filter(p ->  p.getName().endsWith("ViewPage") && p.getDataElement().getName().equals(access3.getName())).findAny();
        assertTrue(e3ViewPage.isPresent());
        final PageContainer defaultContainer3 = e3ViewPage.get().getContainer();
        final Optional<VisualElement> flexFromViewOpt3 = defaultContainer3.getChildren().stream().filter(c -> c instanceof Flex && c.getName().equals(e3.getView().getName())).findAny();
        assertTrue(flexFromViewOpt3.isPresent());
        Flex flexFromView3 = (Flex) flexFromViewOpt3.get();
        assertEquals(2, flexFromView3.getChildren().size());
        assertTrue(flexFromView3.getChildren().stream().anyMatch(c -> c instanceof Table));
        assertTrue(flexFromView3.getChildren().stream().anyMatch(c -> c instanceof Link));

        final List<Table> e3ViewPageTables = e3ViewPage.get().getContainer().getTables();
        assertEquals(1, e3ViewPageTables.size());

        Optional<VisualElement> uiTable1opt = flexFromView3.getChildren().stream().filter(c -> c.getName().startsWith(tabular7.getName())).findAny();
        Optional<VisualElement> uiField1opt = flexFromView3.getChildren().stream().filter(c -> c.getName().startsWith(tabular9.getName())).findAny();
        assertTrue(uiTable1opt.isPresent());
        assertTrue(uiTable1opt.get() instanceof Table);
        Table uiTable1 = (Table) uiTable1opt.get();
        assertTrue(uiField1opt.isPresent());
        assertTrue(uiField1opt.get() instanceof Link);
        Link uiLink1 = (Link) uiField1opt.get();

        assertTrue(uiTable1.getColumns().stream().anyMatch(c -> c.getAttributeType().getName().equals(idE4.getName())));
        assertTrue(uiTable1.getColumns().stream().anyMatch(c -> c.getAttributeType().getName().equals(nameE4.getName())));

        assertTrue(uiLink1.getActionDefinitions().stream().anyMatch(e -> e instanceof RefreshActionDefinition));
        assertTrue(uiLink1.getActionDefinitions().stream().anyMatch(e -> e instanceof AutocompleteSetActionDefinition));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("transformationModes")  // TODO: Change to transformationModes when ZETA is fully implemented
    void testCreateVisualElements(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);
        final String MODEL_NAME = "Model";
        final String ENTITY_TYPE_NAME_0 = "E0";
        final String ENTITY_TYPE_NAME_1 = "E1";
        final String ACTOR_TYPE_NAME = "Actor";

        Annotation hello = newAnnotationBuilder().withName("hello").build();
        Annotation bello = newAnnotationBuilder().withName("bello").build();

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
        TimeType timeType = newTimeTypeBuilder().withName("time").build();
        EnumerationType enumeration = newEnumerationTypeBuilder().withName("enum")
                .withMembers(ImmutableList.of(
                        newEnumerationMemberBuilder().withName("m1").withOrdinal(1).build(),
                        newEnumerationMemberBuilder().withName("m2").withOrdinal(2).build()
                        ))
                .build();

        DataMember passwordAttribute = newDataMemberBuilder().withName("password").withDataType(password)
                .withMemberType(MemberType.STORED).build();
        DataMember stringAttribute1 = newDataMemberBuilder().withName("string1").withDataType(string)
                .withMemberType(MemberType.STORED).build();
        DataMember stringAttribute2 = newDataMemberBuilder().withName("string2").withDataType(string)
                .withMemberType(MemberType.STORED).build();
        DataMember stringAttribute3 = newDataMemberBuilder().withName("string3").withDataType(string)
                .withMemberType(MemberType.STORED).build();
        DataMember stringAttribute4 = newDataMemberBuilder().withName("string4").withDataType(string)
                .withMemberType(MemberType.STORED).build();
        DataMember numericAttribute = newDataMemberBuilder().withName("numeric").withDataType(numeric)
                .withMemberType(MemberType.STORED).build();

        // We no longer differentiate UI Component mapping by `required` attribute, instead use explicit configuration `booleanWidget`
        DataMember booleanAttribute = newDataMemberBuilder().withName("boolean").withDataType(booleanType)
                .withMemberType(MemberType.STORED).build();
        DataMember trinaryLogicAttribute = newDataMemberBuilder().withName("trinaryLogic").withDataType(booleanType)
                .withMemberType(MemberType.STORED).build();

        DataMember dateAttribute = newDataMemberBuilder().withName("date").withDataType(dateType)
                .withMemberType(MemberType.STORED).build();
        DataMember timeAttribute = newDataMemberBuilder().withName("time").withDataType(timeType)
                .withMemberType(MemberType.STORED).build();
        DataMember timestampAttribute = newDataMemberBuilder().withName("timestamp").withDataType(timestamp)
                .withMemberType(MemberType.STORED).build();
        DataMember enumerationAttribute1 = newDataMemberBuilder().withName("enumeration1").withDataType(enumeration)
                .withMemberType(MemberType.STORED).build();
        DataMember enumerationAttribute2 = newDataMemberBuilder().withName("enumeration2").withDataType(enumeration)
                .withMemberType(MemberType.STORED).build();
        DataMember enumerationAttribute3 = newDataMemberBuilder().withName("enumeration3").withDataType(enumeration)
                .withMemberType(MemberType.STORED).build();

        DataMember timeMinValue = newDataMemberBuilder()
                .withName("timeMinValue")
                .withDataType(timeType)
                .withMemberType(MemberType.STORED)
                .build();

        DataMember timeMaxValue = newDataMemberBuilder()
                .withName("timeMaxValue")
                .withDataType(timeType)
                .withMemberType(MemberType.STORED)
                .build();

        DataMember dateMinValue = newDataMemberBuilder()
                .withName("dateMinValue")
                .withDataType(dateType)
                .withMemberType(MemberType.STORED)
                .build();

        DataMember dateMaxValue = newDataMemberBuilder()
                .withName("dateMaxValue")
                .withDataType(dateType)
                .withMemberType(MemberType.STORED)
                .build();

        DataMember dateTimeMinValue = newDataMemberBuilder()
                .withName("dateTimeMinValue")
                .withDataType(timestamp)
                .withMemberType(MemberType.STORED)
                .build();

        DataMember dateTimeMaxValue = newDataMemberBuilder()
                .withName("dateTimeMaxValue")
                .withDataType(timestamp)
                .withMemberType(MemberType.STORED)
                .build();

        Operation operation = newOperationBuilder().withName("operation").withOperationType(OperationType.INSTANCE)
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .withBinding("operation")
                .build();

        ActorType actor = newActorTypeBuilder()
                .withName(ACTOR_TYPE_NAME)
                .withRealm("sandbox")
                .build();

        final EntityType e0 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_0)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withAttributes(dateAttribute, timestampAttribute, timeAttribute, timeMinValue, timeMaxValue, dateMinValue, dateMaxValue,
                        dateTimeMinValue, dateTimeMaxValue, enumerationAttribute1, enumerationAttribute2, enumerationAttribute3)
                .build();
        e0.setMappedEntity(e0);

        useEntityType(e0).withTable(
                newTransferObjectTableBuilder()
                        .withName(e0.getName() + "TABLE")
                        .withColumns(
                                newDataColumnBuilder().withName(dateAttribute.getName()).withDataFeature(dateAttribute).build(),
                                newDataColumnBuilder().withName(timeAttribute.getName()).withDataFeature(timeAttribute).build(),
                                newDataColumnBuilder().withName(timestampAttribute.getName()).withDataFeature(timestampAttribute).build(),
                                newDataColumnBuilder().withName(enumerationAttribute1.getName()).withDataFeature(enumerationAttribute1).build(),
                                newDataColumnBuilder().withName(enumerationAttribute2.getName()).withDataFeature(enumerationAttribute2).build(),
                                newDataColumnBuilder().withName(enumerationAttribute3.getName()).withDataFeature(enumerationAttribute3).build()
                        )
                        .withRepresentationComponent("card")
                        .withRowsPerPage(70)
                        .withSelectorRowsPerPage(11)
                        .build()
        ).build();

        final EntityType e1 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_1)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withAttributes(passwordAttribute, stringAttribute1, stringAttribute2, stringAttribute3, stringAttribute4, numericAttribute, booleanAttribute, trinaryLogicAttribute)
                .withOperations(operation)
                .build();
        e1.setMappedEntity(e1);

        OneWayRelationMember e0s = newOneWayRelationMemberBuilder()
                .withName("e0s")
                .withCreateable(true)
                .withUpdateable(true)
                .withDeleteable(true)
                .withTarget(e0)
                .withUpper(1)
                .withRelationKind(RelationKind.COMPOSITION)
                .withMemberType(MemberType.STORED)
                .build();

        e1.addGeneralization(e0);

        Access access1 = newAccessBuilder().withName("e1")
                .withTarget(e1)
                .withLower(0)
                .withUpper(-1)
                .withCreateable(true)
                .build();

        useActorType(actor).withAccesses(access1).build();

        DataField dataFieldTextInput = newDataFieldBuilder().withName("TextInput").withLabel(stringAttribute1.getName().toUpperCase())
                .withIconName(SimpleOrderModel.getIconName(stringAttribute1)).withDataFeature(stringAttribute1).withTextWidget(TextWidget.INPUT)
                .withOnBlur(true)
                .withSubTheme("hello")
                .withTooltipText("text tooltip")
                .withTextMultiLine(false).withCol(2).withRow(4)
                .withIsTypeAheadField(true)
                .withAppliedAnnotations(hello)
                .withStretch(Stretch.NONE).withFit(Fit.LOOSE).build();
        DataField dataFieldText = newDataFieldBuilder().withName("Text").withLabel(stringAttribute2.getName().toUpperCase())
                .withIconName(SimpleOrderModel.getIconName(stringAttribute2)).withDataFeature(stringAttribute2).withTextWidget(TextWidget.TEXT)
                .withTextMultiLine(false).withCol(2).withRow(4)
                .withStretch(Stretch.HORIZONTAL).withFit(Fit.TIGHT).build();
        DataField dataFieldTextAreaInput = newDataFieldBuilder().withName("TextAreaInput").withLabel(stringAttribute3.getName().toUpperCase())
                .withIconName(SimpleOrderModel.getIconName(stringAttribute3)).withDataFeature(stringAttribute3).withTextWidget(TextWidget.INPUT)
                .withTextMultiLine(true).withCol(2).withRow(6)
                .withStretch(Stretch.HORIZONTAL).withFit(Fit.LOOSE).build();
        DataField dataFieldTextArea = newDataFieldBuilder().withName("TextArea").withLabel(stringAttribute4.getName().toUpperCase())
                .withIconName(SimpleOrderModel.getIconName(stringAttribute4)).withDataFeature(stringAttribute4).withTextWidget(TextWidget.TEXT)
                .withTextMultiLine(true).withCol(2).withRow(6)
                .withCustomImplementation(true)
                .withStretch(Stretch.VERTICAL).withFit(Fit.TIGHT).build();
        DataField dataFieldNumeric = newDataFieldBuilder().withName(numericAttribute.getName()).withLabel(numericAttribute.getName().toUpperCase())
                .withAppliedAnnotations(hello)
                .withTooltipText("numeric tooltip")
                .withIconName(SimpleOrderModel.getIconName(numericAttribute)).withDataFeature(numericAttribute).withCol(3)
                .withStretch(Stretch.HORIZONTAL).withFit(Fit.LOOSE).withFormatValue(false).build();
        DataField dataFieldCheckbox = newDataFieldBuilder().withName(booleanAttribute.getName()).withLabel(booleanAttribute.getName().toUpperCase())
                .withIconName(SimpleOrderModel.getIconName(booleanAttribute)).withDataFeature(booleanAttribute).withCol(3)
                .withValueLabelPlacement(Placement.END)
                .withStretch(Stretch.BOTH).withFit(Fit.TIGHT).build();
        DataField dataFieldTrinaryLogicCombo = newDataFieldBuilder().withName(trinaryLogicAttribute.getName()).withLabel(trinaryLogicAttribute.getName().toUpperCase())
                .withIconName(SimpleOrderModel.getIconName(trinaryLogicAttribute)).withDataFeature(trinaryLogicAttribute).withCol(3)
                .withBooleanWidget(BooleanWidget.COMBO)
                .withTooltipText("trinary tooltip")
                .withStretch(Stretch.BOTH).withFit(Fit.TIGHT).build();
        DataField dataFieldDate = newDataFieldBuilder().withName(dateAttribute.getName()).withLabel(dateAttribute.getName().toUpperCase())
                .withIconName(SimpleOrderModel.getIconName(dateAttribute)).withDataFeature(dateAttribute).withCol(3)
                .withMinValueBy(dateMinValue)
                .withMaxValueBy(dateMaxValue)
                .withTooltipText("date tooltip")
                .withStretch(Stretch.NONE).withFit(Fit.LOOSE).build();
        DataField dataFieldDateTime = newDataFieldBuilder().withName(timestampAttribute.getName()).withLabel(timestampAttribute.getName().toUpperCase())
                .withIconName(SimpleOrderModel.getIconName(timestampAttribute)).withDataFeature(timestampAttribute).withCol(3)
                .withTooltipText("timestamp tooltip")
                .withMinValueBy(dateTimeMinValue)
                .withMaxValueBy(dateTimeMaxValue)
                .withStretch(Stretch.BOTH).withFit(Fit.LOOSE).build();
        DataField dataFieldTime = newDataFieldBuilder().withName(timeAttribute.getName()).withLabel(timeAttribute.getName().toUpperCase())
                .withIconName(SimpleOrderModel.getIconName(timeAttribute)).withDataFeature(timeAttribute).withCol(3)
                .withTooltipText("time tooltip")
                .withMinValueBy(timeMinValue)
                .withMaxValueBy(timeMaxValue)
                .withStretch(Stretch.BOTH).withFit(Fit.LOOSE).build();
        DataField dataFieldRadio = newDataFieldBuilder().withName("radio").withLabel(enumerationAttribute1.getName().toUpperCase())
                .withIconName(SimpleOrderModel.getIconName(enumerationAttribute1)).withDataFeature(enumerationAttribute1).withEnumWidget(EnumWidget.RADIO).withCol(3)
                .withStretch(Stretch.HORIZONTAL).withFit(Fit.TIGHT).build();
        DataField dataFieldCombo = newDataFieldBuilder().withName("combo").withLabel(enumerationAttribute2.getName().toUpperCase())
                .withIconName(SimpleOrderModel.getIconName(enumerationAttribute2)).withDataFeature(enumerationAttribute2).withEnumWidget(EnumWidget.COMBO).withCol(3)
                .withStretch(Stretch.VERTICAL).withFit(Fit.LOOSE).build();
        DataField dataFieldToggleButtonbar = newDataFieldBuilder().withName("togglebuttonbar").withLabel(enumerationAttribute3.getName().toUpperCase())
                .withIconName(SimpleOrderModel.getIconName(enumerationAttribute2)).withDataFeature(enumerationAttribute3).withEnumWidget(EnumWidget.TOGGLE_BUTTONBAR).withCol(3)
                .withStretch(Stretch.VERTICAL).withFit(Fit.LOOSE).build();
        DataField dataFieldPassword = newDataFieldBuilder().withName(passwordAttribute.getName()).withLabel(passwordAttribute.getName().toUpperCase())
                 .withIconName(SimpleOrderModel.getIconName(passwordAttribute)).withDataFeature(passwordAttribute).withCol(3)
                 .withStretch(Stretch.NONE).withFit(Fit.LOOSE).build();
        OperationForm operationForm = newOperationFormBuilder().withName("operation").withOperation("operation")
                .withLabel("operation")
                .withRow(1).withCol(2).withFit(Fit.LOOSE).withStretch(Stretch.NONE)
                .build();
        TabularReferenceField tabular1 = newTabularReferenceFieldBuilder()
                .withName("link")
                .withLabel("Link E0")
                .withOnBlur(true)
                .withAppliedAnnotations(hello, bello)
                .withRelationFeature(e0s)
                .withColumns(
                        newDataColumnBuilder()
                                .withName(enumerationAttribute1.getName())
                                .withLabel(enumerationAttribute1.getName())
                                .withDataFeature(enumerationAttribute1)
                                .build()
                )
                .build();
        TabularReferenceField tabular2 = newTabularReferenceFieldBuilder()
                .withName("link2")
                .withLabel("Link E0 - 2")
                .withOnBlur(true)
                .withRelationFeature(e0s)
                .withSelectorRowsPerPage(15)
                .withAutocompleteRows(33)
                .withColumns(
                        newDataColumnBuilder()
                                .withName(enumerationAttribute1.getName())
                                .withLabel(enumerationAttribute1.getName())
                                .withDataFeature(enumerationAttribute1)
                                .build()
                )
                .build();

        Divider divider = newDividerBuilder().withName("divider").withCustomImplementation(true).withCol(4).withRow(2).withStretch(Stretch.HORIZONTAL).withFit(Fit.TIGHT).build();
        Icon icon = newIconBuilder().withName("icon").withCol(2).withRow(2).withIconName("basket").withStretch(Stretch.NONE).withFit(Fit.LOOSE).build();
        Placeholder placeholder = newPlaceholderBuilder().withName("placeholder").withCol(4).withRow(2).withStretch(Stretch.BOTH).withFit(Fit.TIGHT).build();
        TextField textField = newTextFieldBuilder().withName("textField").withText("hello").withCol(3).withRow(2).withStretch(Stretch.HORIZONTAL).withFit(Fit.LOOSE).build();
        Group group = newGroupBuilder().withName("group").withCol(12).withRow(1).withFrame(true).withCustomImplementation(true).withComponents(textField, placeholder).build();

        useEntityType(e1).withRelations(e0s).withView(
                    newTransferObjectViewBuilder().withName("View")
                        .withComponents(dataFieldTextInput, dataFieldText, dataFieldTextAreaInput,
                                dataFieldTextArea, dataFieldNumeric, dataFieldCheckbox, dataFieldDate,
                                dataFieldDateTime, dataFieldTime, dataFieldRadio, dataFieldCombo, dataFieldToggleButtonbar, dataFieldPassword,
                                divider, icon, placeholder, textField, operationForm, dataFieldTrinaryLogicCombo, group, tabular1, tabular2)
                        .build()
                ).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withAnnotations(hello, bello)
                .withElements(actor, e0, e1, password, string, numeric, booleanType, dateType, timestamp, timeType, enumeration).build();

        esmModel.addContent(model);

        transform();

        final Optional<Application> application = allUi(Application.class).filter(a -> actor.getFQName().endsWith(a.getName()))
                .findAny();
        assertTrue(application.isPresent());

        assertEquals(Set.of("bello", "hello"), application.get().getAvailableAnnotations().stream().map(hu.blackbelt.judo.meta.ui.data.Annotation::getName).collect(Collectors.toSet()));

        final Optional<ClassType> uiE1 = application.get().getDataElements().stream().filter(e -> e instanceof ClassType && e1.getFQName().endsWith(e.getName()))
                .map(e -> (ClassType) e).findAny();
        assertTrue(uiE1.isPresent());

        final Optional<PageDefinition> e1ViewPage = application.get().getPages().stream().filter(p -> p.getDataElement().getName().equals(access1.getName())).findAny();
        assertTrue(e1ViewPage.isPresent());
        final PageContainer defaultContainer = e1ViewPage.get().getContainer();
        final Optional<VisualElement> flexFromViewOpt = defaultContainer.getChildren().stream().filter(c -> c instanceof Flex && c.getName().equals(e1.getView().getName())).findAny();
        assertTrue(flexFromViewOpt.isPresent());
        Flex flexFromView = (Flex) flexFromViewOpt.get();

        final Optional<Formatted> uiText1 = flexFromView.getChildren().stream().filter(c -> c instanceof Formatted)
                .map(f -> (Formatted) f).filter(f -> f.getName().equals(dataFieldText.getName())).findAny();
        assertTrue(uiText1.isPresent());
        assertNull(uiText1.get().getOnBlur());
        assertEquals(2d, uiText1.get().getCol());
        assertEquals(4d, uiText1.get().getRow());
        assertEquals(string.getName(), uiText1.get().getAttributeType().getDataType().getName());
        assertEquals(stringAttribute2.getName(), uiText1.get().getAttributeType().getName());
        assertEquals(uiE1.get(), uiText1.get().getAttributeType().eContainer());
        assertEquals(hu.blackbelt.judo.meta.ui.Fit.TIGHT, uiText1.get().getFit());
        assertEquals(hu.blackbelt.judo.meta.ui.Stretch.HORIZONTAL, uiText1.get().getStretch());

        final Optional<Formatted> uiText2 = flexFromView.getChildren().stream().filter(c -> c instanceof Formatted)
                .map(f -> (Formatted) f).filter(f -> f.getName().equals(dataFieldTextArea.getName())).findAny();
        assertTrue(uiText2.isPresent());
        assertTrue(uiText2.get().isCustomImplementation());
        assertEquals(2d, uiText2.get().getCol());
        assertEquals(6d, uiText2.get().getRow());
        assertEquals(string.getName(), uiText2.get().getAttributeType().getDataType().getName());
        assertEquals(stringAttribute4.getName(), uiText2.get().getAttributeType().getName());
        assertEquals(uiE1.get(), uiText2.get().getAttributeType().eContainer());
        assertEquals(hu.blackbelt.judo.meta.ui.Fit.TIGHT, uiText2.get().getFit());
        assertEquals(hu.blackbelt.judo.meta.ui.Stretch.VERTICAL, uiText2.get().getStretch());

        final Optional<TextInput> uiText3 = flexFromView.getChildren().stream().filter(c -> c instanceof TextInput)
                .map(f -> (TextInput) f).filter(f -> f.getName().equals(dataFieldTextInput.getName())).findAny();
        assertTrue(uiText3.isPresent());
        assertTrue(uiText3.get().getOnBlur());
        assertTrue(uiText3.get().isIsTypeAheadField());
        assertEquals(Set.of("hello"), uiText3.get().getAnnotations().stream().map(hu.blackbelt.judo.meta.ui.data.Annotation::getName).collect(Collectors.toSet()));
        assertEquals("hello", uiText3.get().getSubTheme());
        assertEquals("text tooltip", uiText3.get().getTooltipText());
        assertEquals(2d, uiText3.get().getCol());
        assertEquals(4d, uiText3.get().getRow());
        assertEquals(string.getName(), uiText3.get().getAttributeType().getDataType().getName());
        assertEquals(stringAttribute1.getName(), uiText3.get().getAttributeType().getName());
        assertEquals(uiE1.get(), uiText3.get().getAttributeType().eContainer());
        assertEquals(hu.blackbelt.judo.meta.ui.Fit.LOOSE, uiText3.get().getFit());
        assertEquals(hu.blackbelt.judo.meta.ui.Stretch.NONE, uiText3.get().getStretch());

        final Optional<Link> uiLink = ((Flex) flexFromViewOpt.get()).getChildren().stream().filter(c -> c instanceof Link)
                .map(f -> (Link) f).filter(f -> f.getName().equals("link")).findAny();
        assertTrue(uiLink.isPresent());
        assertTrue(uiLink.get().getOnBlur());
        assertTrue(uiLink.get().getRelationType().isIsOptional());
        assertEquals(10, uiLink.get().getSelectorRowsPerPage());
        assertEquals(10, uiLink.get().getAutoCompleteRows());

        final Optional<Link> uiLink2 = ((Flex) flexFromViewOpt.get()).getChildren().stream().filter(c -> c instanceof Link)
                .map(f -> (Link) f).filter(f -> f.getName().equals("link2")).findAny();
        assertTrue(uiLink2.isPresent());
        assertEquals(15, uiLink2.get().getSelectorRowsPerPage());
        assertEquals(33, uiLink2.get().getAutoCompleteRows());

        final Optional<TextArea> uiText4 = flexFromView.getChildren().stream().filter(c -> c instanceof TextArea)
                .map(f -> (TextArea) f).filter(f -> f.getName().equals(dataFieldTextAreaInput.getName())).findAny();
        assertTrue(uiText4.isPresent());
        assertEquals(2d, uiText4.get().getCol());
        assertEquals(6d, uiText4.get().getRow());
        assertEquals(string.getName(), uiText4.get().getAttributeType().getDataType().getName());
        assertEquals(stringAttribute3.getName(), uiText4.get().getAttributeType().getName());
        assertEquals(uiE1.get(), uiText4.get().getAttributeType().eContainer());
        assertEquals(hu.blackbelt.judo.meta.ui.Fit.LOOSE, uiText4.get().getFit());
        assertEquals(hu.blackbelt.judo.meta.ui.Stretch.HORIZONTAL, uiText4.get().getStretch());

        final Optional<NumericInput> uiNumeric = flexFromView.getChildren().stream().filter(c -> c instanceof NumericInput)
                .map(f -> (NumericInput) f).filter(f -> f.getName().equals(dataFieldNumeric.getName())).findAny();
        assertTrue(uiNumeric.isPresent());
        assertFalse(uiNumeric.get().isCustomImplementation());
        assertFalse(uiNumeric.get().isFormatValue());
        assertEquals("numeric tooltip", uiNumeric.get().getTooltipText());
        assertEquals(3d, uiNumeric.get().getCol());
        assertEquals(1d, uiNumeric.get().getRow());
        assertEquals(Set.of("hello"), uiNumeric.get().getAnnotations().stream().map(hu.blackbelt.judo.meta.ui.data.Annotation::getName).collect(Collectors.toSet()));
        assertEquals(numeric.getName(), uiNumeric.get().getAttributeType().getDataType().getName());
        assertEquals(numericAttribute.getName(), uiNumeric.get().getAttributeType().getName());
        assertEquals(uiE1.get(), uiNumeric.get().getAttributeType().eContainer());
        assertEquals(hu.blackbelt.judo.meta.ui.Fit.LOOSE, uiNumeric.get().getFit());
        assertEquals(hu.blackbelt.judo.meta.ui.Stretch.HORIZONTAL, uiNumeric.get().getStretch());

        final Optional<Checkbox> uiCheckbox = flexFromView.getChildren().stream().filter(c -> c instanceof Checkbox)
                .map(f -> (Checkbox) f).filter(f -> f.getName().equals(dataFieldCheckbox.getName())).findAny();
        assertTrue(uiCheckbox.isPresent());
        assertEquals(3d, uiCheckbox.get().getCol());
        assertEquals(1d, uiCheckbox.get().getRow());
        assertEquals(booleanType.getName(), uiCheckbox.get().getAttributeType().getDataType().getName());
        assertEquals(booleanAttribute.getName(), uiCheckbox.get().getAttributeType().getName());
        assertEquals(uiE1.get(), uiCheckbox.get().getAttributeType().eContainer());
        assertEquals(hu.blackbelt.judo.meta.ui.Fit.TIGHT, uiCheckbox.get().getFit());
        assertEquals(hu.blackbelt.judo.meta.ui.Stretch.BOTH, uiCheckbox.get().getStretch());
        assertEquals(hu.blackbelt.judo.meta.ui.Placement.END, uiCheckbox.get().getValueLabelPlacement());

        final Optional<TrinaryLogicCombo> uiTrinaryLogicCombo = flexFromView.getChildren().stream().filter(c -> c instanceof TrinaryLogicCombo)
                .map(f -> (TrinaryLogicCombo) f).filter(f -> f.getName().equals(dataFieldTrinaryLogicCombo.getName())).findAny();
        assertTrue(uiTrinaryLogicCombo.isPresent());
        assertFalse(uiTrinaryLogicCombo.get().isCustomImplementation());
        assertEquals(3d, uiTrinaryLogicCombo.get().getCol());
        assertEquals(1d, uiTrinaryLogicCombo.get().getRow());
        assertEquals("trinary tooltip", uiTrinaryLogicCombo.get().getTooltipText());
        assertEquals(booleanType.getName(), uiTrinaryLogicCombo.get().getAttributeType().getDataType().getName());
        assertEquals(trinaryLogicAttribute.getName(), uiTrinaryLogicCombo.get().getAttributeType().getName());
        assertEquals(uiE1.get(), uiTrinaryLogicCombo.get().getAttributeType().eContainer());
        assertEquals(hu.blackbelt.judo.meta.ui.Fit.TIGHT, uiTrinaryLogicCombo.get().getFit());
        assertEquals(hu.blackbelt.judo.meta.ui.Stretch.BOTH, uiTrinaryLogicCombo.get().getStretch());

        final Optional<TimeInput> uiTimeInput = flexFromView.getChildren().stream().filter(c -> c instanceof TimeInput)
                .map(f -> (TimeInput) f).filter(f -> f.getName().equals(dataFieldTime.getName())).findAny();
        assertTrue(uiTimeInput.isPresent());
        assertEquals(3d, uiTimeInput.get().getCol());
        assertEquals(1d, uiTimeInput.get().getRow());
        assertEquals("time tooltip", uiTimeInput.get().getTooltipText());
        assertEquals(timeType.getName(), uiTimeInput.get().getAttributeType().getDataType().getName());
        assertEquals(timeAttribute.getName(), uiTimeInput.get().getAttributeType().getName());
        assertEquals(uiE1.get(), uiTimeInput.get().getAttributeType().eContainer());
        assertEquals(hu.blackbelt.judo.meta.ui.Fit.LOOSE, uiTimeInput.get().getFit());
        assertEquals(hu.blackbelt.judo.meta.ui.Stretch.BOTH, uiTimeInput.get().getStretch());
        assertEquals("timeMinValue", uiTimeInput.get().getMinValueBy().getName());
        assertEquals("timeMaxValue", uiTimeInput.get().getMaxValueBy().getName());

        final Optional<DateInput> uiDateInput = flexFromView.getChildren().stream().filter(c -> c instanceof DateInput)
                .map(f -> (DateInput) f).filter(f -> f.getName().equals(dataFieldDate.getName())).findAny();
        assertTrue(uiDateInput.isPresent());
        assertEquals(3d, uiDateInput.get().getCol());
        assertEquals(1d, uiDateInput.get().getRow());
        assertEquals("date tooltip", uiDateInput.get().getTooltipText());
        assertEquals(dateType.getName(), uiDateInput.get().getAttributeType().getDataType().getName());
        assertEquals(dateAttribute.getName(), uiDateInput.get().getAttributeType().getName());
        assertEquals(uiE1.get(), uiDateInput.get().getAttributeType().eContainer());
        assertEquals(hu.blackbelt.judo.meta.ui.Fit.LOOSE, uiDateInput.get().getFit());
        assertEquals(hu.blackbelt.judo.meta.ui.Stretch.NONE, uiDateInput.get().getStretch());
        assertEquals("dateMinValue", uiDateInput.get().getMinValueBy().getName());
        assertEquals("dateMaxValue", uiDateInput.get().getMaxValueBy().getName());

        final Optional<DateTimeInput> uiDateTimeInput = flexFromView.getChildren().stream().filter(c -> c instanceof DateTimeInput)
                .map(f -> (DateTimeInput) f).filter(f -> f.getName().equals(dataFieldDateTime.getName())).findAny();
        assertTrue(uiDateTimeInput.isPresent());
        assertEquals(3d, uiDateTimeInput.get().getCol());
        assertEquals(1d, uiDateTimeInput.get().getRow());
        assertEquals("timestamp tooltip", uiDateTimeInput.get().getTooltipText());
        assertEquals(timestamp.getName(), uiDateTimeInput.get().getAttributeType().getDataType().getName());
        assertEquals(timestampAttribute.getName(), uiDateTimeInput.get().getAttributeType().getName());
        assertEquals(uiE1.get(), uiDateTimeInput.get().getAttributeType().eContainer());
        assertEquals(hu.blackbelt.judo.meta.ui.Fit.LOOSE, uiDateTimeInput.get().getFit());
        assertEquals(hu.blackbelt.judo.meta.ui.Stretch.BOTH, uiDateTimeInput.get().getStretch());
        assertEquals("dateTimeMinValue", uiDateTimeInput.get().getMinValueBy().getName());
        assertEquals("dateTimeMaxValue", uiDateTimeInput.get().getMaxValueBy().getName());

        final Optional<EnumerationRadio> uiEnumerationRadio = flexFromView.getChildren().stream().filter(c -> c instanceof EnumerationRadio)
                .map(f -> (EnumerationRadio) f).filter(f -> f.getName().equals(dataFieldRadio.getName())).findAny();
        assertTrue(uiEnumerationRadio.isPresent());
        assertEquals(3d, uiEnumerationRadio.get().getCol());
        assertEquals(1d, uiEnumerationRadio.get().getRow());
        assertEquals(enumeration.getName(), uiEnumerationRadio.get().getAttributeType().getDataType().getName());
        assertEquals(enumerationAttribute1.getName(), uiEnumerationRadio.get().getAttributeType().getName());
        assertEquals(uiE1.get(), uiEnumerationRadio.get().getAttributeType().eContainer());
        assertEquals(hu.blackbelt.judo.meta.ui.Fit.TIGHT, uiEnumerationRadio.get().getFit());
        assertEquals(hu.blackbelt.judo.meta.ui.Stretch.HORIZONTAL, uiEnumerationRadio.get().getStretch());

        final Optional<EnumerationCombo> uiEnumerationCombo = flexFromView.getChildren().stream().filter(c -> c instanceof EnumerationCombo)
                .map(f -> (EnumerationCombo) f).filter(f -> f.getName().equals(dataFieldCombo.getName())).findAny();
        assertTrue(uiEnumerationCombo.isPresent());
        assertEquals(3d, uiEnumerationCombo.get().getCol());
        assertEquals(1d, uiEnumerationCombo.get().getRow());
        assertEquals(enumeration.getName(), uiEnumerationCombo.get().getAttributeType().getDataType().getName());
        assertEquals(enumerationAttribute2.getName(), uiEnumerationCombo.get().getAttributeType().getName());
        assertEquals(uiE1.get(), uiEnumerationCombo.get().getAttributeType().eContainer());
        assertEquals(hu.blackbelt.judo.meta.ui.Fit.LOOSE, uiEnumerationCombo.get().getFit());
        assertEquals(hu.blackbelt.judo.meta.ui.Stretch.VERTICAL, uiEnumerationCombo.get().getStretch());

        final Optional<EnumerationToggleButtonbar> uiEnumerationToggleButtonbar = flexFromView.getChildren().stream().filter(c -> c instanceof EnumerationToggleButtonbar)
                .map(f -> (EnumerationToggleButtonbar) f).filter(f -> f.getName().equals(dataFieldToggleButtonbar.getName())).findAny();
        assertTrue(uiEnumerationToggleButtonbar.isPresent());
        assertEquals(3d, uiEnumerationToggleButtonbar.get().getCol());
        assertEquals(1d, uiEnumerationToggleButtonbar.get().getRow());
        assertEquals(enumeration.getName(), uiEnumerationToggleButtonbar.get().getAttributeType().getDataType().getName());
        assertEquals(enumerationAttribute3.getName(), uiEnumerationToggleButtonbar.get().getAttributeType().getName());
        assertEquals(uiE1.get(), uiEnumerationToggleButtonbar.get().getAttributeType().eContainer());
        assertEquals(hu.blackbelt.judo.meta.ui.Fit.LOOSE, uiEnumerationToggleButtonbar.get().getFit());
        assertEquals(hu.blackbelt.judo.meta.ui.Stretch.VERTICAL, uiEnumerationToggleButtonbar.get().getStretch());

        final Optional<PasswordInput> uiPasswordInput = flexFromView.getChildren().stream().filter(c -> c instanceof PasswordInput)
                .map(f -> (PasswordInput) f).filter(f -> f.getName().equals(dataFieldPassword.getName())).findAny();
        assertTrue(uiPasswordInput.isPresent());
        assertEquals(3d, uiPasswordInput.get().getCol());
        assertEquals(1d, uiPasswordInput.get().getRow());
        assertEquals(password.getName(), uiPasswordInput.get().getAttributeType().getDataType().getName());
        assertEquals(passwordAttribute.getName(), uiPasswordInput.get().getAttributeType().getName());
        assertEquals(uiE1.get(), uiPasswordInput.get().getAttributeType().eContainer());
        assertEquals(hu.blackbelt.judo.meta.ui.Fit.LOOSE, uiPasswordInput.get().getFit());
        assertEquals(hu.blackbelt.judo.meta.ui.Stretch.NONE, uiPasswordInput.get().getStretch());

        final Optional<Button> uiOperationButton = flexFromView.getChildren().stream().filter(c -> c instanceof Button)
                .map(f -> (Button) f).filter(f -> f.getName().equals(operationForm.getName())).findAny();
        assertTrue(uiOperationButton.isPresent());
        assertEquals(2d, uiOperationButton.get().getCol());
        assertEquals(1d, uiOperationButton.get().getRow());
        assertEquals("operation", uiOperationButton.get().getDataElement().getName());
        assertEquals(hu.blackbelt.judo.meta.ui.Fit.LOOSE, uiOperationButton.get().getFit());
        assertEquals(hu.blackbelt.judo.meta.ui.Stretch.NONE, uiOperationButton.get().getStretch());
        assertTrue(uiOperationButton.get().getActionDefinition() instanceof CallOperationActionDefinition);
        assertEquals("operation", ((CallOperationActionDefinition) uiOperationButton.get().getActionDefinition()).getOperation().getName());
        assertEquals(uiE1.get(), ((CallOperationActionDefinition) uiOperationButton.get().getActionDefinition()).getOperation().eContainer());
        assertEquals(((CallOperationActionDefinition) uiOperationButton.get().getActionDefinition()).getOperation(), uiOperationButton.get().getDataElement());

        final Optional<hu.blackbelt.judo.meta.ui.Divider> uiDivider = flexFromView.getChildren().stream().filter(c -> c instanceof hu.blackbelt.judo.meta.ui.Divider)
                .map(f -> (hu.blackbelt.judo.meta.ui.Divider) f).filter(f -> f.getName().equals(divider.getName())).findAny();
        assertTrue(uiDivider.isPresent());
        assertTrue(uiDivider.get().isCustomImplementation());
        assertEquals(4d, uiDivider.get().getCol());
        assertEquals(2d, uiDivider.get().getRow());
        assertEquals(hu.blackbelt.judo.meta.ui.Fit.TIGHT, uiDivider.get().getFit());
        assertEquals(hu.blackbelt.judo.meta.ui.Stretch.HORIZONTAL, uiDivider.get().getStretch());

        final Optional<IconImage> uiIconImage = flexFromView.getChildren().stream().filter(c -> c instanceof IconImage)
                .map(f -> (IconImage) f).filter(f -> f.getName().equals(icon.getName())).findAny();
        assertTrue(uiIconImage.isPresent());
        assertEquals(icon.getIconName(), uiIconImage.get().getIcon().getIconName());
        assertEquals(2d, uiIconImage.get().getCol());
        assertEquals(2d, uiIconImage.get().getRow());
        assertEquals(hu.blackbelt.judo.meta.ui.Fit.LOOSE, uiIconImage.get().getFit());
        assertEquals(hu.blackbelt.judo.meta.ui.Stretch.NONE, uiIconImage.get().getStretch());

        final Optional<Spacer> uiSpacer = flexFromView.getChildren().stream().filter(c -> c instanceof Spacer)
                .map(f -> (Spacer) f).filter(f -> f.getName().equals(placeholder.getName())).findAny();
        assertTrue(uiSpacer.isPresent());
        assertEquals(4d, uiSpacer.get().getCol());
        assertEquals(2d, uiSpacer.get().getRow());
        assertEquals(hu.blackbelt.judo.meta.ui.Fit.TIGHT, uiSpacer.get().getFit());
        assertEquals(hu.blackbelt.judo.meta.ui.Stretch.BOTH, uiSpacer.get().getStretch());

        final Optional<Text> uiText = flexFromView.getChildren().stream().filter(c -> c instanceof Text)
                .map(f -> (Text) f).filter(f -> f.getName().equals(textField.getName())).findAny();
        assertTrue(uiText.isPresent());
        assertEquals(3d, uiText.get().getCol());
        assertEquals(2d, uiText.get().getRow());
        assertEquals(hu.blackbelt.judo.meta.ui.Fit.LOOSE, uiText.get().getFit());
        assertEquals(hu.blackbelt.judo.meta.ui.Stretch.HORIZONTAL, uiText.get().getStretch());

        final Optional<Flex> uiGroup = ((Flex) flexFromViewOpt.get()).getChildren().stream().filter(c -> c instanceof Flex)
                .map(f -> (Flex) f).filter(f -> f.getName().equals(group.getName())).findAny();
        assertTrue(uiGroup.isPresent());
        assertTrue(uiGroup.get().isCustomImplementation());

        Table e0table = (Table) application.get().getTables().stream().filter(t -> ((Table) t).getName().equals(e0.getName() + "TABLE")).findFirst().orElse(null);

        assertNotNull(e0table);
        assertEquals(TableRepresentation.CARD, e0table.getRepresentationComponent());

        Link tabular1Field = (Link) application.get().getPageContainers().stream()
                .filter(c -> c.getName().equals("E1::View")).findFirst().get().getLinks().stream()
                .filter(l -> ((Link) l).getName().equals("link")).findFirst().orElseThrow();

        assertEquals(Set.of("bello", "hello"), tabular1Field.getAnnotations().stream().map(hu.blackbelt.judo.meta.ui.data.Annotation::getName).collect(Collectors.toSet()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("transformationModes")  // TODO: Change to transformationModes when ZETA is fully implemented
    void testCreateTabBar(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);
        final String MODEL_NAME = "Model";
        final String ENTITY_TYPE_NAME_1 = "E1";
        final String ACTOR_TYPE_NAME = "Actor";

        PasswordType password = newPasswordTypeBuilder().withName("password").build();
        StringType string = newStringTypeBuilder().withName("string")
                .withMaxLength(256)
                .withRegExp(".*")
                .build();
        NumericType numeric = newNumericTypeBuilder().withName("numeric")
                .withPrecision(2)
                .withScale(1)
                .build();

        DataMember passwordAttribute = newDataMemberBuilder().withName("password").withDataType(password)
                .withMemberType(MemberType.STORED).build();
        DataMember stringAttribute1 = newDataMemberBuilder().withName("string1").withDataType(string)
                .withMemberType(MemberType.STORED).build();
        DataMember stringAttribute2 = newDataMemberBuilder().withName("string2").withDataType(string)
                .withMemberType(MemberType.STORED).build();
        DataMember stringAttribute3 = newDataMemberBuilder().withName("string3").withDataType(string)
                .withMemberType(MemberType.STORED).build();
        DataMember stringAttribute4 = newDataMemberBuilder().withName("string4").withDataType(string)
                .withMemberType(MemberType.STORED).build();
        DataMember numericAttribute = newDataMemberBuilder().withName("numeric").withDataType(numeric)
                .withMemberType(MemberType.STORED).build();

        ActorType actor = newActorTypeBuilder()
                .withName(ACTOR_TYPE_NAME)
                .withRealm("sandbox")
                .build();

        final EntityType e1 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_1)
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withAttributes(passwordAttribute, stringAttribute1, stringAttribute2, stringAttribute3, stringAttribute4, numericAttribute)
                .build();
        e1.setMappedEntity(e1);

        Access access1 = newAccessBuilder().withName("e1")
                .withTarget(e1)
                .withLower(0)
                .withUpper(-1)
                .withCreateable(true)
                .build();

        useActorType(actor).withAccesses(access1).build();

        DataField dataFieldTextInput = newDataFieldBuilder().withName("TextInput").withLabel(stringAttribute1.getName().toUpperCase())
                .withIconName(SimpleOrderModel.getIconName(stringAttribute1)).withDataFeature(stringAttribute1).withTextWidget(TextWidget.INPUT)
                .withTextMultiLine(false).withCol(2).withRow(4)
                .withStretch(Stretch.NONE).withFit(Fit.LOOSE).build();
        DataField dataFieldText = newDataFieldBuilder().withName("Text").withLabel(stringAttribute2.getName().toUpperCase())
                .withIconName(SimpleOrderModel.getIconName(stringAttribute2)).withDataFeature(stringAttribute2).withTextWidget(TextWidget.TEXT)
                .withTextMultiLine(false).withCol(2).withRow(4)
                .withStretch(Stretch.HORIZONTAL).withFit(Fit.TIGHT).build();
        DataField dataFieldTextAreaInput = newDataFieldBuilder().withName("TextAreaInput").withLabel(stringAttribute3.getName().toUpperCase())
                .withIconName(SimpleOrderModel.getIconName(stringAttribute3)).withDataFeature(stringAttribute3).withTextWidget(TextWidget.INPUT)
                .withTextMultiLine(true).withCol(2).withRow(6)
                .withStretch(Stretch.HORIZONTAL).withFit(Fit.LOOSE).build();
        DataField dataFieldTextArea = newDataFieldBuilder().withName("TextArea").withLabel(stringAttribute4.getName().toUpperCase())
                .withIconName(SimpleOrderModel.getIconName(stringAttribute4)).withDataFeature(stringAttribute4).withTextWidget(TextWidget.TEXT)
                .withTextMultiLine(true).withCol(2).withRow(6)
                .withStretch(Stretch.VERTICAL).withFit(Fit.TIGHT).build();
        DataField dataFieldNumeric = newDataFieldBuilder().withName(numericAttribute.getName()).withLabel(numericAttribute.getName().toUpperCase())
                .withIconName(SimpleOrderModel.getIconName(numericAttribute)).withDataFeature(numericAttribute).withCol(3)
                .withStretch(Stretch.HORIZONTAL).withFit(Fit.LOOSE).build();
        DataField dataFieldPassword = newDataFieldBuilder().withName(passwordAttribute.getName()).withLabel(passwordAttribute.getName().toUpperCase())
                 .withIconName(SimpleOrderModel.getIconName(passwordAttribute)).withDataFeature(passwordAttribute).withCol(3)
                 .withStretch(Stretch.NONE).withFit(Fit.LOOSE).build();

        Divider divider = newDividerBuilder().withName("divider").withCol(4).withRow(2).withStretch(Stretch.HORIZONTAL).withFit(Fit.TIGHT).withLabel("label").build();
        Icon icon = newIconBuilder().withName("icon").withCol(2).withRow(2).withIconName("basket").withStretch(Stretch.NONE).withFit(Fit.LOOSE).build();
        Placeholder placeholder = newPlaceholderBuilder().withName("placeholder").withCol(4).withRow(2).withStretch(Stretch.BOTH).withFit(Fit.TIGHT).build();
        TextField textField = newTextFieldBuilder().withName("textField").withText("hello").withCol(3).withRow(2).withStretch(Stretch.HORIZONTAL).withFit(Fit.LOOSE).build();

        Group group1 = newGroupBuilder().withName("Tab1").withLabel("Tab1").withIconName("gesture")
            .withComponents(dataFieldTextInput, dataFieldText, dataFieldTextAreaInput, dataFieldTextArea).build();
        Group group2 = newGroupBuilder().withName("Tab2").withLabel("Tab2").withIconName(" ")
            .withComponents(dataFieldNumeric, dataFieldPassword, divider).build();
        Group group3 = newGroupBuilder().withName("Tab3").withLabel("Tab3")
            .withComponents(icon, placeholder, textField).build();

        TabBar tabBar = newTabBarBuilder().withName("tabbar").withCol(8).withRow(10)
                .withOrientation(TabOrientation.VERTICAL)
                .withTabs(group1, group2, group3)
                .build();

        useEntityType(e1).withView(
                    newTransferObjectViewBuilder().withName("View")
                        .withComponents(tabBar)
                        .build()
                ).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(actor, e1, password, string, numeric).build();

        esmModel.addContent(model);

        transform();

        final Optional<Application> application = allUi(Application.class).filter(a -> actor.getFQName().endsWith(a.getName()))
                .findAny();
        assertTrue(application.isPresent());
        final Optional<ClassType> uiE1 = application.get().getDataElements().stream().filter(e -> e instanceof ClassType && e1.getFQName().endsWith(e.getName()))
                .map(e -> (ClassType) e).findAny();
        assertTrue(uiE1.isPresent());

        final Optional<PageDefinition> e1ViewPage = application.get().getPages().stream().filter(p -> p.getDataElement().getName().equals(access1.getName())).findAny();
        assertTrue(e1ViewPage.isPresent());
        final PageContainer defaultContainer = e1ViewPage.get().getContainer();
        final Optional<VisualElement> flexFromViewOpt = defaultContainer.getChildren().stream().filter(c -> c instanceof Flex && c.getName().equals(e1.getView().getName())).findAny();
        assertTrue(flexFromViewOpt.isPresent());
        Flex flexFromView = (Flex) flexFromViewOpt.get();

        final Optional<TabController> tabController = flexFromView.getChildren().stream().filter(c -> c instanceof TabController)
                .map(f -> (TabController) f).filter(f -> f.getName().equals(tabBar.getName())).findAny();
        assertTrue(tabController.isPresent());
        assertEquals(8d, tabController.get().getCol());
        assertEquals(10d, tabController.get().getRow());
        assertEquals(3, tabController.get().getTabs().size());
        assertEquals(hu.blackbelt.judo.meta.ui.TabOrientation.VERTICAL, tabController.get().getOrientation());

        final Optional<Flex> tab1 = tabController.get().getTabs().stream().map(t -> (Flex) t.getElement())
                .filter(t -> t.getName().equals("Tab1")).findAny();
        assertTrue(tab1.isPresent());
        assertNotNull(tab1.get().getIcon());
        assertEquals(group1.getIconName(), tab1.get().getIcon().getIconName());
        assertEquals(4, tab1.get().getChildren().size());
        final Optional<Flex> tab2 = tabController.get().getTabs().stream().map(t -> (Flex) t.getElement())
                .filter(t -> t.getName().equals("Tab2")).findAny();
        assertTrue(tab2.isPresent());
        assertEquals(3, tab2.get().getChildren().size());
        final Optional<Flex> tab3 = tabController.get().getTabs().stream().map(t -> (Flex) t.getElement())
                .filter(t -> t.getName().equals("Tab3")).findAny();
        assertTrue(tab3.isPresent());
        assertEquals(3, tab3.get().getChildren().size());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("transformationModes")  // TODO: Change to transformationModes when ZETA is fully implemented
    void testActionGroupWithTransferObjectViewAsActionContainer(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);
        final String MODEL_NAME = "Model";
        final String ENTITY_TYPE_NAME_1 = "E1";
        final String ACTOR_TYPE_NAME = "Actor";

        ActorType actor = newActorTypeBuilder()
                .withName(ACTOR_TYPE_NAME)
                .withRealm("sandbox")
                .build();

        StringType str = newStringTypeBuilder().withName("string")
                .withMaxLength(256).build();

        DataMember attribute = newDataMemberBuilder().withName("attr")
                .withDataType(str).build();
        attribute.setBinding(attribute);

        // Create operations on the entity
        Operation operation1 = newOperationBuilder()
                .withName("operation1")
                .withOperationType(OperationType.INSTANCE)
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .withBinding("operation1")
                .build();

        Operation operation2 = newOperationBuilder()
                .withName("operation2")
                .withOperationType(OperationType.INSTANCE)
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .withBinding("operation2")
                .build();

        Operation operation3 = newOperationBuilder()
                .withName("operation3")
                .withOperationType(OperationType.INSTANCE)
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .withBinding("operation3")
                .build();

        final EntityType e1 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_1)
                .withCreateable(true)
                .withUpdateable(true)
                .withDeleteable(true)
                .withAttributes(attribute)
                .withOperations(operation1, operation2, operation3)
                .build();
        useEntityType(e1).withMappedEntity(e1).build();

        Access access1 = newAccessBuilder().withName("e1")
                .withTarget(e1)
                .withLower(0)
                .withUpper(-1)
                .withCreateable(true)
                .build();

        useActorType(actor).withAccesses(access1).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(actor, e1, str).build();

        SimpleOrderModel.addUiElementsToTransferObjects(model);

        // Create OperationForms for the operations
        OperationForm operationForm1 = newOperationFormBuilder()
                .withName("operation1Form")
                .withLabel("Operation 1")
                .withOperation("operation1")
                .build();

        OperationForm operationForm2 = newOperationFormBuilder()
                .withName("operation2Form")
                .withLabel("Operation 2")
                .withOperation("operation2")
                .build();

        OperationForm operationForm3 = newOperationFormBuilder()
          .withName("operation3Form")
          .withLabel("Operation 3")
          .withOperation("operation3")
          .build();

        // Create an ActionGroup with operation actions
        ActionGroup actionGroup1 = newActionGroupBuilder()
                .withActionContainer(e1.getView())
                .withName("actionGroup1")
                .withLabel("Custom Actions")
                .withActions(operationForm1, operationForm2)
                .withFeaturedActions(1)
                .build();

        ActionGroup actionGroup2 = newActionGroupBuilder()
              .withActionContainer(e1.getView())
              .withName("actionGroup2")
              .withLabel("Custom Actions 2")
              .withActions(operationForm3)
              .build();

        // Add the ActionGroup to the TransferObjectView
        useTransferObjectView(e1.getView())
                .withComponents(actionGroup1, actionGroup2)
                .build();

        esmModel.addContent(model);

        transform();

        final Optional<Application> application = allUi(Application.class)
                .filter(a -> actor.getFQName().endsWith(a.getName()))
                .findAny();
        assertTrue(application.isPresent());

        final Optional<PageDefinition> e1ViewPage = application.get().getPages().stream()
                .filter(p -> p.getName().endsWith("ViewPage") && p.getDataElement().getName().equals(access1.getName()))
                .findAny();
        assertTrue(e1ViewPage.isPresent());

        final List<ButtonGroup> actionButtonGroups = e1ViewPage.get().getContainer().getActionButtonGroups();
        
        assertEquals(3, e1ViewPage.get().getContainer().getActionButtonGroups().size());
        assertEquals(Set.of("E1::E1View::PageActions", "actionGroup1", "actionGroup2"), actionButtonGroups.stream().map(NamedElement::getName).collect(Collectors.toSet()));
        assertEquals(Set.of("Actions", "Custom Actions", "Custom Actions 2"), actionButtonGroups.stream().map(LabeledElement::getLabel).collect(Collectors.toSet()));

        ButtonGroup firstGroup = actionButtonGroups.stream().filter(b -> b.getName().equals("E1::E1View::PageActions")).findFirst().orElseThrow();
        assertEquals(Set.of("E1::E1View::Cancel", "E1::E1View::Refresh", "E1::E1View::Delete", "E1::E1View::Update", "E1::E1View::Back"), firstGroup.getButtons().stream().map(NamedElement::getName).collect(Collectors.toSet()));
        assertEquals(Set.of("Refresh", "Delete", "Cancel", "Back", "Save"), firstGroup.getButtons().stream().map(VisualElement::getLabel).collect(Collectors.toSet()));
        assertEquals(0, firstGroup.getFeaturedActions());
        
        ButtonGroup secondGroup = actionButtonGroups.stream().filter(b -> b.getName().equals("actionGroup1")).findFirst().orElseThrow();
        assertEquals(Set.of("operation1Form", "operation2Form"), secondGroup.getButtons().stream().map(NamedElement::getName).collect(Collectors.toSet()));
        assertEquals(Set.of("Operation 1", "Operation 2"), secondGroup.getButtons().stream().map(VisualElement::getLabel).collect(Collectors.toSet()));
        assertEquals(1, secondGroup.getFeaturedActions());

        ButtonGroup thirdGroup = actionButtonGroups.stream().filter(b -> b.getName().equals("actionGroup2")).findFirst().orElseThrow();
        assertEquals(Set.of("operation3Form"), thirdGroup.getButtons().stream().map(NamedElement::getName).collect(Collectors.toSet()));
        assertEquals(Set.of("Operation 3"), thirdGroup.getButtons().stream().map(VisualElement::getLabel).collect(Collectors.toSet()));
        assertEquals(0, thirdGroup.getFeaturedActions());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("transformationModes")  // TODO: Change to transformationModes when ZETA is fully implemented
    void testActionGroupWithoutTransferObjectViewAsActionContainer(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);
        final String MODEL_NAME = "Model";
        final String ENTITY_TYPE_NAME_1 = "E1";
        final String ACTOR_TYPE_NAME = "Actor";

        ActorType actor = newActorTypeBuilder()
                .withName(ACTOR_TYPE_NAME)
                .withRealm("sandbox")
                .build();

        StringType str = newStringTypeBuilder().withName("string")
                .withMaxLength(256).build();

        DataMember attribute = newDataMemberBuilder().withName("attr")
                .withDataType(str).build();
        attribute.setBinding(attribute);

        Operation operation1 = newOperationBuilder()
                .withName("nestedOperation")
                .withOperationType(OperationType.INSTANCE)
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .withBinding("nestedOperation")
                .build();

        final EntityType e1 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_1)
                .withCreateable(true)
                .withUpdateable(true)
                .withDeleteable(true)
                .withAttributes(attribute)
                .withOperations(operation1)
                .build();
        useEntityType(e1).withMappedEntity(e1).build();

        Access access1 = newAccessBuilder().withName("e1")
                .withTarget(e1)
                .withLower(0)
                .withUpper(-1)
                .withCreateable(true)
                .build();

        useActorType(actor).withAccesses(access1).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(actor, e1, str).build();

        SimpleOrderModel.addUiElementsToTransferObjects(model);

        OperationForm operationForm1 = newOperationFormBuilder()
                .withName("nestedOperationForm")
                .withLabel("Nested Operation")
                .withOperation("nestedOperation")
                .build();

        Group containerGroup = newGroupBuilder()
                .withName("containerGroup")
                .withLabel("Container")
                .withComponents(
                        newActionGroupBuilder()
                                .withName("nestedActionGroup")
                                .withLabel("Nested Actions")
                                .withActions(operationForm1)
                                .build()
                )
                .build();

        useTransferObjectView(e1.getView())
                .withComponents(containerGroup)
                .build();

        esmModel.addContent(model);

        transform();

        final Optional<Application> application = allUi(Application.class)
                .filter(a -> actor.getFQName().endsWith(a.getName()))
                .findAny();
        assertTrue(application.isPresent());

        final Optional<PageDefinition> e1ViewPage = application.get().getPages().stream()
                .filter(p -> p.getName().endsWith("ViewPage") && p.getDataElement().getName().equals(access1.getName()))
                .findAny();
        assertTrue(e1ViewPage.isPresent());

        final Optional<VisualElement> flexFromViewOpt = e1ViewPage.get().getContainer().getChildren().stream()
                .filter(c -> c instanceof Flex && c.getName().equals(e1.getView().getName()))
                .findAny();
        assertTrue(flexFromViewOpt.isPresent());
        Flex flexFromView = (Flex) flexFromViewOpt.get();

        final Optional<Flex> containerFlex = flexFromView.getChildren().stream()
                .filter(c -> c instanceof Flex && c.getName().equals(containerGroup.getName()))
                .map(c -> (Flex) c)
                .findAny();
        assertTrue(containerFlex.isPresent(), "Container group should be present");

        final Optional<ButtonGroup> nestedButtonGroup = containerFlex.get().getChildren().stream()
                .filter(c -> c instanceof ButtonGroup && c.getName().contains("nestedActionGroup"))
                .map(c -> (ButtonGroup) c)
                .findAny();
        assertTrue(nestedButtonGroup.isPresent(), "Nested ButtonGroup should be in container's children");
        assertEquals("Nested Actions", nestedButtonGroup.get().getLabel());
        assertNotNull(nestedButtonGroup.get().getButtons());
        assertTrue(nestedButtonGroup.get().getButtons().size() >= 1, 
                "Nested ButtonGroup should have at least 1 button");

        final Optional<ButtonGroup> pageActionButtonGroup = Optional.ofNullable(e1ViewPage.get().getContainer().getActionButtonGroups().get(0));
        assertTrue(pageActionButtonGroup.isPresent());

        assertNotEquals(pageActionButtonGroup.get().getName(), nestedButtonGroup.get().getName(),
                "Nested action group should NOT be the page action button group");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("transformationModes")  // TODO: Change to transformationModes when ZETA is fully implemented
    void testActionGroupWithTransferObjectFormAsActionContainer(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);
        final String MODEL_NAME = "Model";
        final String ENTITY_TYPE_NAME_1 = "E1";
        final String ACTOR_TYPE_NAME = "Actor";

        ActorType actor = newActorTypeBuilder()
                .withName(ACTOR_TYPE_NAME)
                .withRealm("sandbox")
                .build();

        StringType str = newStringTypeBuilder().withName("string")
                .withMaxLength(256).build();

        DataMember attribute = newDataMemberBuilder().withName("attr")
                .withDataType(str).build();
        attribute.setBinding(attribute);

        Operation operation1 = newOperationBuilder()
                .withName("operation1")
                .withOperationType(OperationType.STATIC)
                .withBinding("operation1")
                .build();

        Operation operation2 = newOperationBuilder()
                .withName("operation2")
                .withOperationType(OperationType.STATIC)
                .withBinding("operation2")
                .build();

        Operation operation3 = newOperationBuilder()
                .withName("operation3")
                .withOperationType(OperationType.STATIC)
                .withBinding("operation3")
                .build();

        final EntityType e1 = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_NAME_1)
                .withCreateable(true)
                .withUpdateable(true)
                .withDeleteable(true)
                .withAttributes(attribute)
                .withOperations(operation1, operation2, operation3)
                .build();
        useEntityType(e1).withMappedEntity(e1).build();

        Access access1 = newAccessBuilder().withName("e1")
                .withTarget(e1)
                .withLower(0)
                .withUpper(-1)
                .withCreateable(true)
                .build();

        useActorType(actor).withAccesses(access1).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(actor, e1, str).build();

        SimpleOrderModel.addUiElementsToTransferObjects(model);

        OperationForm operationForm1 = newOperationFormBuilder()
                .withName("operation1Form")
                .withLabel("Operation 1")
                .withOperation("operation1")
                .build();

        OperationForm operationForm2 = newOperationFormBuilder()
                .withName("operation2Form")
                .withLabel("Operation 2")
                .withOperation("operation2")
                .build();

        OperationForm operationForm3 = newOperationFormBuilder()
                .withName("operation3Form")
                .withLabel("Operation 3")
                .withOperation("operation3")
                .build();

        ActionGroup actionGroup1 = newActionGroupBuilder()
                .withActionContainer(e1.getForm())
                .withName("actionGroup1")
                .withLabel("Custom Actions")
                .withActions(operationForm1, operationForm2)
                .withFeaturedActions(1)
                .build();

        ActionGroup actionGroup2 = newActionGroupBuilder()
                .withActionContainer(e1.getForm())
                .withName("actionGroup2")
                .withLabel("Custom Actions 2")
                .withActions(operationForm3)
                .build();

        useTransferObjectForm(e1.getForm())
                .withComponents(actionGroup1, actionGroup2)
                .build();

        esmModel.addContent(model);

        transform();

        final Optional<Application> application = allUi(Application.class)
                .filter(a -> actor.getFQName().endsWith(a.getName()))
                .findAny();
        assertTrue(application.isPresent());

        final Optional<PageDefinition> e1FormPage = application.get().getPages().stream()
                .filter(p -> p.getName().endsWith("FormPage") && p.getDataElement().getName().equals(access1.getName()))
                .findAny();
        assertTrue(e1FormPage.isPresent());

        final List<ButtonGroup> actionButtonGroups = e1FormPage.get().getContainer().getActionButtonGroups();
        
        assertEquals(3, e1FormPage.get().getContainer().getActionButtonGroups().size());
        assertEquals(Set.of("E1::E1Form::PageActions", "actionGroup1", "actionGroup2"), actionButtonGroups.stream().map(NamedElement::getName).collect(Collectors.toSet()));
        assertEquals(Set.of("Actions", "Custom Actions", "Custom Actions 2"), actionButtonGroups.stream().map(LabeledElement::getLabel).collect(Collectors.toSet()));

        ButtonGroup firstGroup = actionButtonGroups.stream().filter(b -> b.getName().equals("E1::E1Form::PageActions")).findFirst().orElseThrow();
        assertEquals(Set.of("E1::E1Form::Back", "E1::E1Form::Create"), firstGroup.getButtons().stream().map(NamedElement::getName).collect(Collectors.toSet()));
        assertEquals(Set.of("Back", "Create"), firstGroup.getButtons().stream().map(VisualElement::getLabel).collect(Collectors.toSet()));
        assertEquals(0, firstGroup.getFeaturedActions());
        
        ButtonGroup secondGroup = actionButtonGroups.stream().filter(b -> b.getName().equals("actionGroup1")).findFirst().orElseThrow();
        assertEquals(Set.of("operation1Form", "operation2Form"), secondGroup.getButtons().stream().map(NamedElement::getName).collect(Collectors.toSet()));
        assertEquals(Set.of("Operation 1", "Operation 2"), secondGroup.getButtons().stream().map(VisualElement::getLabel).collect(Collectors.toSet()));
        assertEquals(1, secondGroup.getFeaturedActions());

        ButtonGroup thirdGroup = actionButtonGroups.stream().filter(b -> b.getName().equals("actionGroup2")).findFirst().orElseThrow();
        assertEquals(Set.of("operation3Form"), thirdGroup.getButtons().stream().map(NamedElement::getName).collect(Collectors.toSet()));
        assertEquals(Set.of("Operation 3"), thirdGroup.getButtons().stream().map(VisualElement::getLabel).collect(Collectors.toSet()));
        assertEquals(0, thirdGroup.getFeaturedActions());
    }

    @ParameterizedTest
    @MethodSource("transformationModes")
    void testActionGroupFabAndAlignment(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);
        final String MODEL_NAME = "Model";
        final String ACTOR_TYPE_NAME = "Actor";

        ActorType actor = newActorTypeBuilder()
                .withName(ACTOR_TYPE_NAME)
                .withRealm("sandbox")
                .build();

        StringType str = newStringTypeBuilder().withName("string").withMaxLength(256).build();

        DataMember attribute = newDataMemberBuilder().withName("attr").withDataType(str).build();
        attribute.setBinding(attribute);

        Operation operation1 = newOperationBuilder()
                .withName("operation1")
                .withOperationType(OperationType.INSTANCE)
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .withBinding("operation1")
                .build();

        final EntityType e1 = newEntityTypeBuilder()
                .withName("E1")
                .withAttributes(attribute)
                .withOperations(operation1)
                .build();
        useEntityType(e1).withMappedEntity(e1).build();

        Access access1 = newAccessBuilder().withName("e1")
                .withTarget(e1).withLower(0).withUpper(-1).build();

        useActorType(actor).withAccesses(access1).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(actor, e1, str).build();

        SimpleOrderModel.addUiElementsToTransferObjects(model);

        OperationForm operationForm1 = newOperationFormBuilder()
                .withName("opForm1")
                .withLabel("Op 1")
                .withOperation("operation1")
                .build();

        ActionGroup actionGroup = newActionGroupBuilder()
                .withActionContainer(e1.getView())
                .withName("fabGroup")
                .withLabel("FAB Group")
                .withActions(operationForm1)
                .withIsFloatingActionButton(true)
                .withAlignment(ActionGroupAlignment.TOP_LEFT)
                .withFeaturedActions(1)
                .build();

        useTransferObjectView(e1.getView())
                .withComponents(actionGroup)
                .build();

        esmModel.addContent(model);
        transform();

        final Optional<Application> application = allUi(Application.class)
                .filter(a -> actor.getFQName().endsWith(a.getName()))
                .findAny();
        assertTrue(application.isPresent());

        final Optional<PageDefinition> e1ViewPage = application.get().getPages().stream()
                .filter(p -> p.getName().endsWith("ViewPage") && p.getDataElement().getName().equals(access1.getName()))
                .findAny();
        assertTrue(e1ViewPage.isPresent());

        ButtonGroup fabGroup = e1ViewPage.get().getContainer().getActionButtonGroups().stream()
                .filter(b -> b.getName().equals("fabGroup"))
                .findFirst().orElseThrow();

        assertTrue(fabGroup.isIsFab());
        assertEquals(hu.blackbelt.judo.meta.ui.Alignment.TOP_LEFT, fabGroup.getAlignment());
        assertEquals(1, fabGroup.getFeaturedActions());
    }

    @ParameterizedTest
    @MethodSource("transformationModes")
    void testVirtualActionButton(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);
        final String MODEL_NAME = "Model";
        final String ACTOR_TYPE_NAME = "Actor";

        ActorType actor = newActorTypeBuilder()
                .withName(ACTOR_TYPE_NAME)
                .withRealm("sandbox")
                .build();

        StringType str = newStringTypeBuilder().withName("string").withMaxLength(256).build();

        DataMember attribute = newDataMemberBuilder().withName("attr").withDataType(str).build();
        attribute.setBinding(attribute);

        final EntityType e1 = newEntityTypeBuilder()
                .withName("E1")
                .withCreateable(true)
                .withAttributes(attribute)
                .build();
        useEntityType(e1).withMappedEntity(e1).build();

        Access access1 = newAccessBuilder().withName("e1")
                .withTarget(e1).withLower(0).withUpper(-1).withCreateable(true).build();

        useActorType(actor).withAccesses(access1).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(actor, e1, str).build();

        SimpleOrderModel.addUiElementsToTransferObjects(model);

        useTransferObjectForm(e1.getForm()).withComponents(
                newGroupBuilder().withName("groupForButtons")
                        .withComponents(
                                newActionButtonBuilder().withName("virtualBtn")
                                        .withLabel("Custom")
                                        .withRow(1).withCol(1)
                                        .withAction(Action.VIRTUAL)
                                        .build(),
                                newActionButtonBuilder().withName("submitBtn")
                                        .withLabel("Submit")
                                        .withRow(2).withCol(1)
                                        .withAction(Action.SUBMIT)
                                        .build()
                        ).build()
        ).build();

        esmModel.addContent(model);
        transform();

        final Optional<Application> application = allUi(Application.class)
                .filter(a -> actor.getFQName().endsWith(a.getName()))
                .findAny();
        assertTrue(application.isPresent());

        final Optional<PageDefinition> e1FormPage = application.get().getPages().stream()
                .filter(p -> p.getName().endsWith("FormPage") && p.getDataElement().getName().equals(access1.getName()))
                .findAny();
        assertTrue(e1FormPage.isPresent());

        final Optional<Button> virtualButton = allUi(Button.class)
                .filter(b -> b.getPageContainer().equals(e1FormPage.get().getContainer()) && b.getName().equals("virtualBtn"))
                .findAny();
        assertTrue(virtualButton.isPresent());
        assertTrue(virtualButton.get().getActionDefinition() instanceof CustomActionDefinition);
        assertEquals("VIRTUAL", ((CustomActionDefinition) virtualButton.get().getActionDefinition()).getActionName());
        assertEquals("contained", virtualButton.get().getButtonStyle());

        final Optional<Button> submitButton = allUi(Button.class)
                .filter(b -> b.getPageContainer().equals(e1FormPage.get().getContainer()) && b.getName().equals("submitBtn"))
                .findAny();
        assertTrue(submitButton.isPresent());
        assertTrue(submitButton.get().getActionDefinition() instanceof CustomActionDefinition);
        assertEquals("SUBMIT", ((CustomActionDefinition) submitButton.get().getActionDefinition()).getActionName());
    }

    @ParameterizedTest
    @MethodSource("transformationModes")
    void testActionButtonInActionGroup(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);
        final String MODEL_NAME = "Model";
        final String ACTOR_TYPE_NAME = "Actor";

        ActorType actor = newActorTypeBuilder()
                .withName(ACTOR_TYPE_NAME)
                .withRealm("sandbox")
                .build();

        StringType str = newStringTypeBuilder().withName("string").withMaxLength(256).build();

        DataMember attribute = newDataMemberBuilder().withName("attr").withDataType(str).build();
        attribute.setBinding(attribute);

        Operation operation1 = newOperationBuilder()
                .withName("operation1")
                .withOperationType(OperationType.INSTANCE)
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .withBinding("operation1")
                .build();

        final EntityType e1 = newEntityTypeBuilder()
                .withName("E1")
                .withCreateable(true)
                .withUpdateable(true)
                .withDeleteable(true)
                .withAttributes(attribute)
                .withOperations(operation1)
                .build();
        useEntityType(e1).withMappedEntity(e1).build();

        Access access1 = newAccessBuilder().withName("e1")
                .withTarget(e1).withLower(0).withUpper(-1).withCreateable(true).build();

        useActorType(actor).withAccesses(access1).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(actor, e1, str).build();

        SimpleOrderModel.addUiElementsToTransferObjects(model);

        OperationForm operationForm1 = newOperationFormBuilder()
                .withName("opForm1")
                .withLabel("Op 1")
                .withOperation("operation1")
                .build();

        ActionButton virtualButton = newActionButtonBuilder()
                .withName("virtualBtn")
                .withLabel("Virtual")
                .withAction(Action.VIRTUAL)
                .build();

        ActionGroup actionGroup = newActionGroupBuilder()
                .withActionContainer(e1.getView())
                .withName("mixedGroup")
                .withLabel("Mixed Group")
                .withActions(operationForm1, virtualButton)
                .build();

        useTransferObjectView(e1.getView())
                .withComponents(actionGroup)
                .build();

        esmModel.addContent(model);
        transform();

        final Optional<Application> application = allUi(Application.class)
                .filter(a -> actor.getFQName().endsWith(a.getName()))
                .findAny();
        assertTrue(application.isPresent());

        final Optional<PageDefinition> e1ViewPage = application.get().getPages().stream()
                .filter(p -> p.getName().endsWith("ViewPage") && p.getDataElement().getName().equals(access1.getName()))
                .findAny();
        assertTrue(e1ViewPage.isPresent());

        ButtonGroup mixedGroup = e1ViewPage.get().getContainer().getActionButtonGroups().stream()
                .filter(b -> b.getName().equals("mixedGroup"))
                .findFirst().orElseThrow();

        assertEquals(2, mixedGroup.getButtons().size());
        assertEquals(Set.of("opForm1", "virtualBtn"),
                mixedGroup.getButtons().stream().map(NamedElement::getName).collect(Collectors.toSet()));
    }

    @ParameterizedTest
    @MethodSource("transformationModes")
    void testBooleanSwitchWidget(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);
        final String MODEL_NAME = "Model";
        final String ACTOR_TYPE_NAME = "Actor";

        ActorType actor = newActorTypeBuilder()
                .withName(ACTOR_TYPE_NAME)
                .withRealm("sandbox")
                .build();

        BooleanType boolType = newBooleanTypeBuilder().withName("boolean").build();

        DataMember switchAttribute = newDataMemberBuilder().withName("isActive").withDataType(boolType).build();
        switchAttribute.setBinding(switchAttribute);

        DataMember checkboxAttribute = newDataMemberBuilder().withName("isEnabled").withDataType(boolType).build();
        checkboxAttribute.setBinding(checkboxAttribute);

        final EntityType e1 = newEntityTypeBuilder()
                .withName("E1")
                .withCreateable(true)
                .withAttributes(switchAttribute, checkboxAttribute)
                .build();
        useEntityType(e1).withMappedEntity(e1).build();

        Access access1 = newAccessBuilder().withName("e1")
                .withTarget(e1).withLower(0).withUpper(-1).withCreateable(true).build();

        useActorType(actor).withAccesses(access1).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(actor, e1, boolType).build();

        SimpleOrderModel.addUiElementsToTransferObjects(model);

        useTransferObjectForm(e1.getForm()).withComponents(
                newDataFieldBuilder()
                        .withName("switchField")
                        .withLabel("Is Active")
                        .withDataFeature(switchAttribute)
                        .withBooleanWidget(BooleanWidget.SWITCH)
                        .build(),
                newDataFieldBuilder()
                        .withName("checkboxField")
                        .withLabel("Is Enabled")
                        .withDataFeature(checkboxAttribute)
                        .build()
        ).build();

        esmModel.addContent(model);
        transform();

        final Optional<Application> application = allUi(Application.class)
                .filter(a -> actor.getFQName().endsWith(a.getName()))
                .findAny();
        assertTrue(application.isPresent());

        final Optional<PageDefinition> e1FormPage = application.get().getPages().stream()
                .filter(p -> p.getName().endsWith("FormPage") && p.getDataElement().getName().equals(access1.getName()))
                .findAny();
        assertTrue(e1FormPage.isPresent());

        // Switch widget should be produced for BooleanWidget.SWITCH
        Optional<hu.blackbelt.judo.meta.ui.Switch> switchWidget = allUi(hu.blackbelt.judo.meta.ui.Switch.class)
                .filter(s -> s.getPageContainer().equals(e1FormPage.get().getContainer()) && s.getName().equals("switchField"))
                .findAny();
        assertTrue(switchWidget.isPresent(), "BooleanWidget.SWITCH should produce a Switch widget");

        // Checkbox should still be produced for default boolean
        Optional<Checkbox> checkboxWidget = allUi(Checkbox.class)
                .filter(c -> c.getPageContainer().equals(e1FormPage.get().getContainer()) && c.getName().equals("checkboxField"))
                .findAny();
        assertTrue(checkboxWidget.isPresent(), "Default boolean should still produce a Checkbox widget");

        // Verify no Switch for the checkbox field
        Optional<hu.blackbelt.judo.meta.ui.Switch> noSwitch = allUi(hu.blackbelt.judo.meta.ui.Switch.class)
                .filter(s -> s.getPageContainer().equals(e1FormPage.get().getContainer()) && s.getName().equals("checkboxField"))
                .findAny();
        assertFalse(noSwitch.isPresent(), "Default boolean should NOT produce a Switch widget");
    }
}
