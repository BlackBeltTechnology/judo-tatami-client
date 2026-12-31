package hu.blackbelt.judo.tatami.esm2ui;


import hu.blackbelt.judo.tatami.esm2ui.etl.Esm2UiPreview;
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

import com.fasterxml.jackson.databind.ObjectMapper;
import hu.blackbelt.epsilon.runtime.execution.impl.BufferedSlf4jLogger;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectForm;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectTable;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.runtime.UiValidator;
import hu.blackbelt.model.northwind.esm.NorthwindEsmModel;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.notify.Notifier;
import org.eclipse.emf.ecore.resource.ResourceSet;
import hu.blackbelt.judo.tatami.core.TransformationMode;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Writer;
import java.util.Optional;
import java.util.stream.StreamSupport;

import static hu.blackbelt.judo.tatami.esm2ui.etl.Esm2UiPreview.executeEsm2UiTransformation;
import static org.junit.jupiter.api.Assertions.assertTrue;


@Slf4j
public class Esm2UiPreviewTest extends AbstractModelTest {
	@Override
	public String getModelName() {
		return "Model";
	}

    @ParameterizedTest(name = "{0}")
    @MethodSource("transformationModes")  // TODO: Change to transformationModes when ZETA is fully implemented
    void testTransformViewForPreview(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);

        esmModel.addContent(SimpleOrderModel.createSimpleOrderModel());

        String json;
        try (BufferedSlf4jLogger bufferedLog = new BufferedSlf4jLogger(log)) {
            json = executeEsm2UiTransformation(esmModel, SimpleOrderModel.getViewForTest(), "default", 12, uiModel, bufferedLog);
        }
        saveJson(json, SimpleOrderModel.getViewForTest().getName());
        savePrettyJson(json, SimpleOrderModel.getViewForTest().getName());

        try (BufferedSlf4jLogger bufferedLog = new BufferedSlf4jLogger(log)) {
            UiValidator.validateUi(bufferedLog, uiModel, null, null, true);
        }

        final Optional<Application> application = allUi(Application.class).findAny();
        assertTrue(application.isPresent());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("transformationModes")  // TODO: Change to transformationModes when ZETA is fully implemented
    void testTransformFormForPreview(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);

        esmModel.addContent(SimpleOrderModel.createSimpleOrderModel());

        String json;
        try (BufferedSlf4jLogger bufferedLog = new BufferedSlf4jLogger(log)) {
            json = executeEsm2UiTransformation(esmModel, SimpleOrderModel.getFormForTest(), "default", 12, uiModel, bufferedLog);
        }
        saveJson(json, SimpleOrderModel.getFormForTest().getName());
        savePrettyJson(json, SimpleOrderModel.getFormForTest().getName());

        try (BufferedSlf4jLogger bufferedLog = new BufferedSlf4jLogger(log)) {
            UiValidator.validateUi(bufferedLog, uiModel, null, null, true);
        }

        final Optional<Application> application = allUi(Application.class)
                .findAny();
        assertTrue(application.isPresent());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("transformationModes")  // TODO: Change to transformationModes when ZETA is fully implemented
    void testTransformTableForPreview(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);

        esmModel.addContent(SimpleOrderModel.createSimpleOrderModel());

        String json;
        try (BufferedSlf4jLogger bufferedLog = new BufferedSlf4jLogger(log)) {
            json = executeEsm2UiTransformation(esmModel, SimpleOrderModel.getTableForTest(), "default", 12, uiModel, bufferedLog);
        }
        assertTrue(json.contains("\"" + SimpleOrderModel.getTableForTest().getName() + "::Preview\""), json);
        saveJson(json, SimpleOrderModel.getTableForTest().getName());
        savePrettyJson(json, SimpleOrderModel.getTableForTest().getName());

        try (BufferedSlf4jLogger bufferedLog = new BufferedSlf4jLogger(log)) {
            UiValidator.validateUi(bufferedLog, uiModel, null, null, true);
        }

        final Optional<Application> application = allUi(Application.class)
                .findAny();
        assertTrue(application.isPresent());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("transformationModes")  // TODO: Change to transformationModes when ZETA is fully implemented
    void testNorthwindViewPreview(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);

        esmModel = NorthwindEsmModel.fullDemo();

        final ResourceSet resourceSet = esmModel.getResourceSet();
        final Iterable<Notifier> esmContents = resourceSet::getAllContents;

        Optional<TransferObjectView> view = StreamSupport.stream(esmContents.spliterator(), true)
                .filter(e -> (TransferObjectView.class).isAssignableFrom(e.getClass()))
                .map(e -> (TransferObjectView) e).filter(v -> v.getName().equals("InternationalOrderInfoView")).findAny();

        String json;
        try (BufferedSlf4jLogger bufferedLog = new BufferedSlf4jLogger(log)) {
            json = executeEsm2UiTransformation(esmModel, view.get(), "default", 12, uiModel, bufferedLog);
        }
        saveJson(json, testInfo.getTestClass().get().getSimpleName() + "." + testInfo.getTestMethod().get().getName());
        savePrettyJson(json, testInfo.getTestClass().get().getSimpleName() + "." + testInfo.getTestMethod().get().getName());

        try (BufferedSlf4jLogger bufferedLog = new BufferedSlf4jLogger(log)) {
            UiValidator.validateUi(bufferedLog, uiModel, null, null, true);
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("transformationModes")  // TODO: Change to transformationModes when ZETA is fully implemented
    void testNorthwindFormPreview(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);

        esmModel = NorthwindEsmModel.fullDemo();

        final ResourceSet resourceSet = esmModel.getResourceSet();
        final Iterable<Notifier> esmContents = resourceSet::getAllContents;

        Optional<TransferObjectForm> form = StreamSupport.stream(esmContents.spliterator(), true)
                .filter(e -> (TransferObjectForm.class).isAssignableFrom(e.getClass()))
                .map(e -> (TransferObjectForm) e).filter(v -> v.getName().equals("InternationalOrderInfoForm")).findAny();

        String json;
        try (BufferedSlf4jLogger bufferedLog = new BufferedSlf4jLogger(log)) {
            json = executeEsm2UiTransformation(esmModel, form.get(), "default", 12, uiModel, bufferedLog);
        }

        saveJson(json, testInfo.getTestClass().get().getSimpleName() + "." + testInfo.getTestMethod().get().getName());
        savePrettyJson(json, testInfo.getTestClass().get().getSimpleName() + "." + testInfo.getTestMethod().get().getName());

        try (BufferedSlf4jLogger bufferedLog = new BufferedSlf4jLogger(log)) {
            UiValidator.validateUi(bufferedLog, uiModel, null, null, true);
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("transformationModes")  // TODO: Change to transformationModes when ZETA is fully implemented
    void testNorthwindTablePreview(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);

        esmModel = NorthwindEsmModel.fullDemo();

        final ResourceSet resourceSet = esmModel.getResourceSet();
        final Iterable<Notifier> esmContents = resourceSet::getAllContents;

        Optional<TransferObjectTable> table = StreamSupport.stream(esmContents.spliterator(), true)
                .filter(e -> (TransferObjectTable.class).isAssignableFrom(e.getClass()))
                .map(e -> (TransferObjectTable) e).filter(v -> v.getName().equals("InternationalOrderInfoTable")).findAny();

        String json;
        try (BufferedSlf4jLogger bufferedLog = new BufferedSlf4jLogger(log)) {
            json = executeEsm2UiTransformation(esmModel, table.get(), "default", 12, uiModel, bufferedLog);
        }
        saveJson(json, testInfo.getTestClass().get().getSimpleName() + "." + testInfo.getTestMethod().get().getName());
        savePrettyJson(json, testInfo.getTestClass().get().getSimpleName() + "." + testInfo.getTestMethod().get().getName());

        try (BufferedSlf4jLogger bufferedLog = new BufferedSlf4jLogger(log)) {
            UiValidator.validateUi(bufferedLog, uiModel, null, null, true);
        }
    }
/*
    @Test
    void testInstanceActionButtons(TestInfo testInfo) throws Exception {
        StringType stringType = newStringTypeBuilder().withName("String").withMaxLength(256).build();

        DataMember orderCustomer = newDataMemberBuilder()
                .withName("customer")
                .withMemberType(MemberType.STORED)
                .withDataType(stringType)
                .withRequired(true)
                .build();
        orderCustomer.setBinding(orderCustomer);

        EntityType order = newEntityTypeBuilder()
                .withName("Order")
                .withAttributes(orderCustomer)
                .withCreateable(true)
                .withUpdateable(true)
                .withDeleteable(true)
                .build();
        order.setMapping(newMappingBuilder().withTarget(order).build());

        TransferObjectView view = newTransferObjectViewBuilder()
                .withName(order.getName() + "View")
                .withLabel(order.getName() + "View")
                .withLayout(Layout.HORIZONTAL)
                .withHorizontal(Horizontal.LEFT)
                .withVertical(Vertical.TOP)
                .withFrame(true)
                .withComponents(newDataFieldBuilder()
                        .withName(orderCustomer.getName())
                        .withLabel(orderCustomer.getName().toUpperCase())
                        .withIconName("text_fields")
                        .withDataFeature(orderCustomer)
                        .withCol(2)
                        .build())
                .build();

        useTransferObjectType(order).withView(view).build();

        Access access = newAccessBuilder()
                .withName("orders")
                .withLower(0)
                .withUpper(-1)
                .withTarget(order)
                .withTargetDefinedCRUD(true)
                .build();

        ActorType actor = newActorTypeBuilder()
                .withName("actor")
                .withAccesses(access)
                .withManaged(false)
                .withMenuItems(newMenuItemAccessBuilder().withName("order").withAccess(access).build())
                .build();

        // Create model
        Model model = newModelBuilder()
                .withName("SimpleOrder")
                .withElements(stringType)
                .withElements(order)
                .withElements(actor)
                .build();
        esmModel.addContent(model);

        validateEsmTestModel();

        String json;
        try (Log bufferedLog = new BufferedSlf4jLogger(log)) {
            json = executeEsm2UiTransformation(esmModel, view, "default", 12, uiModel, bufferedLog);
        }
        saveJson(json, testInfo.getTestClass().get().getSimpleName() + "." + testInfo.getTestMethod().get().getName());
        savePrettyJson(json, testInfo.getTestClass().get().getSimpleName() + "." + testInfo.getTestMethod().get().getName());
        validateUiTestModel();
    }
*/
    private void saveJson(String json, String name) {
         final File jsonFile = new File(TARGET_TEST_CLASSES, name + ".json");
         try (final Writer targetFileWriter = new FileWriter(jsonFile)) {
             targetFileWriter.append(json);
         } catch (IOException ex) {
             log.error("Unable to create JSON output", ex);
         }
    }

    private void savePrettyJson(String json, String name) {

            final File jsonFile = new File(TARGET_TEST_CLASSES, name + "Pretty" + ".json");
         try (final Writer targetFileWriter = new FileWriter(jsonFile)) {

                ObjectMapper mapper = new ObjectMapper();
            Object jsonObject = mapper.readValue(json, Object.class);
            String pretty = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(jsonObject);
            targetFileWriter.append(pretty);
         } catch (IOException ex) {
            log.error("Unable to create JSON output", ex);
         }
    }

}
