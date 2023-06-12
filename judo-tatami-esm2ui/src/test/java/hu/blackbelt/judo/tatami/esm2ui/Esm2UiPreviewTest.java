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

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import hu.blackbelt.epsilon.runtime.execution.impl.BufferedSlf4jLogger;
import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.ui.*;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import hu.blackbelt.model.northwind.esm.NorthwindEsmModel;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.notify.Notifier;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.junit.jupiter.api.*;

import java.io.*;
import java.lang.Class;
import java.util.*;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.newAccessBuilder;
import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.newActorTypeBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.calculateEsmValidationScriptURI;
import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.validateEsm;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.SaveArguments.esmSaveArgumentsBuilder;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.buildEsmModel;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newStringTypeBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.*;
import static hu.blackbelt.judo.meta.ui.runtime.UiEpsilonValidator.calculateUiValidationScriptURI;
import static hu.blackbelt.judo.meta.ui.runtime.UiEpsilonValidator.validateUi;
import static hu.blackbelt.judo.meta.ui.runtime.UiModel.SaveArguments.uiSaveArgumentsBuilder;
import static hu.blackbelt.judo.meta.ui.runtime.UiModel.buildUiModel;
import static hu.blackbelt.judo.tatami.esm2ui.Esm2UiPreview.executeEsm2UiTransformation;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Slf4j
public class Esm2UiPreviewTest extends AbstractModelTest {
	@Override
	public String getModelName() {
		return "Model";
	}

	/*
    private void validateEsmTestModel() throws Exception {
        log.info(esmModel.getDiagnosticsAsString());
        assertTrue(esmModel.isValid());
        try (BufferedSlf4jLogger bufferedLog = new BufferedSlf4jLogger(log)) {
            validateEsm(bufferedLog, esmModel, calculateEsmValidationScriptURI());
        }
    }

    private void validateUiTestModel() throws Exception {
        log.info(uiModel.getDiagnosticsAsString());
        assertTrue(uiModel.isValid());
        try (BufferedSlf4jLogger bufferedLog = new BufferedSlf4jLogger(log)) {
            validateUi(bufferedLog, uiModel, calculateUiValidationScriptURI());
        }
    }

    @Test
    void testTransformViewForPreview() throws Exception {
        esmModel.addContent(SimpleOrderModel.createSimpleOrderModel());

        validateEsmTestModel();
        String json;
        try (BufferedSlf4jLogger bufferedLog = new BufferedSlf4jLogger(log)) {
            json = executeEsm2UiTransformation(esmModel, SimpleOrderModel.getViewForTest(), "default", 12, uiModel, bufferedLog);
        }
        saveJson(json, SimpleOrderModel.getViewForTest().getName());
        savePrettyJson(json, SimpleOrderModel.getViewForTest().getName());
        validateUiTestModel();

        final Optional<Application> application = allUi(Application.class).findAny();
        assertTrue(application.isPresent());
    }

    @Test
    void testTransformFormForPreview() throws Exception {
        esmModel.addContent(SimpleOrderModel.createSimpleOrderModel());

        validateEsmTestModel();
        String json;
        try (BufferedSlf4jLogger bufferedLog = new BufferedSlf4jLogger(log)) {
            json = executeEsm2UiTransformation(esmModel, SimpleOrderModel.getFormForTest(), "default", 12, uiModel, bufferedLog);
        }
        saveJson(json, SimpleOrderModel.getFormForTest().getName());
        savePrettyJson(json, SimpleOrderModel.getFormForTest().getName());
        validateUiTestModel();

        final Optional<Application> application = allUi(Application.class)
                .findAny();
        assertTrue(application.isPresent());
    }

    @Test
    void testTransformTableForPreview() throws Exception {
        esmModel.addContent(SimpleOrderModel.createSimpleOrderModel());

        validateEsmTestModel();
        String json;
        try (BufferedSlf4jLogger bufferedLog = new BufferedSlf4jLogger(log)) {
            json = executeEsm2UiTransformation(esmModel, SimpleOrderModel.getFormForTest(), "default", 12, uiModel, bufferedLog);
        }
        saveJson(json, SimpleOrderModel.getTableForTest().getName());
        savePrettyJson(json, SimpleOrderModel.getTableForTest().getName());
        validateUiTestModel();

        final Optional<Application> application = allUi(Application.class)
                .findAny();
        assertTrue(application.isPresent());
    }

    @Test
    void testNorthwindViewPreview(TestInfo testInfo) throws Exception {
        esmModel = NorthwindEsmModel.fullDemo();

        validateEsmTestModel();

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
        validateUiTestModel();
    }

    @Test
    void testNorthwindFormPreview(TestInfo testInfo) throws Exception {
        esmModel = NorthwindEsmModel.fullDemo();

        validateEsmTestModel();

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
        validateUiTestModel();
    }

    @Test
    void testNorthwindTablePreview(TestInfo testInfo) throws Exception {
        esmModel = NorthwindEsmModel.fullDemo();

        validateEsmTestModel();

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
        validateUiTestModel();
    }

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
        try (BufferedSlf4jLogger bufferedLog = new BufferedSlf4jLogger(log)) {
            json = executeEsm2UiTransformation(esmModel, view, "default", 12, uiModel, bufferedLog);
        }
        saveJson(json, testInfo.getTestClass().get().getSimpleName() + "." + testInfo.getTestMethod().get().getName());
        savePrettyJson(json, testInfo.getTestClass().get().getSimpleName() + "." + testInfo.getTestMethod().get().getName());
        validateUiTestModel();
    }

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
    */
}
