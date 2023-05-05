package hu.blackbelt.judo.tatami.client.workflow;

/*-
 * #%L
 * Judo :: Tatami :: Client :: Workflow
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

import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.tatami.core.workflow.work.WorkReport;
import hu.blackbelt.judo.tatami.core.workflow.work.WorkStatus;
import hu.blackbelt.judo.tatami.ui2client.Ui2FlutterClientWork;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.util.*;

import static hu.blackbelt.judo.tatami.client.workflow.DefaultClientWorkflowSave.saveModels;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.MatcherAssert.assertThat;
import static hu.blackbelt.judo.tatami.client.workflow.EsmTestModel.*;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class EsmDefaultWorkflowTest {

    public static final String UI_MODEL = "-ui.model";
    public static final String ESM_MODEL = "-esm.model";
    public static final String FLUTTER_CLIENT_ZIP = "-flutter-client.zip";
    public static final String ACTOR_NAME = "-SimpleOrder__actor";

    EsmDefaultWorkflowClient defaultWorkflow;

    public static final File TARGET_TEST_CLASSES = new File("target/test-classes/esm");

    public static final String TARGET_CLASSES = "target/test-classes/esm";

    public static final List<String> ACTOR_LIST = new ArrayList<>(Arrays.asList("SimpleOrder::actor"));

    private WorkReport workReport;

    private File uiModel;
    private File flutterClient;


    @BeforeEach
    void setUp() throws IOException, EsmModel.EsmValidationException {
        createEsmModelAndSave();

        uiModel = new File(TARGET_CLASSES, MODEL_NAME + UI_MODEL);
        uiModel.delete();

        flutterClient = new File(TARGET_CLASSES, MODEL_NAME + ACTOR_NAME + FLUTTER_CLIENT_ZIP);
        flutterClient.delete();

        defaultWorkflow = new EsmDefaultWorkflowClient(DefaultClientWorkflowSetupParameters.defaultClientWorkflowSetupParameters()
                .esmModelSourceURI(new File(FILE_LOCATION).toURI())
                .modelName(MODEL_NAME));

        workReport = defaultWorkflow.startDefaultWorkflow();
        saveModels(defaultWorkflow.getTransformationContext(), TARGET_TEST_CLASSES, ACTOR_LIST);
    }



    @Test
    void testDefaultWorkflow() {

        assertThat(workReport.getStatus(), equalTo(WorkStatus.COMPLETED));

        assertTrue(uiModel.exists());
        assertTrue(flutterClient.exists());
    }

    @Test
    void testTrasformationContextLoad() {
        // Test reload
        defaultWorkflow = new EsmDefaultWorkflowClient(DefaultClientWorkflowSetupParameters.defaultClientWorkflowSetupParameters()
                .esmModelSourceURI(new File(FILE_LOCATION).toURI())
                .modelName(MODEL_NAME));

        WorkflowHelper workflowHelper = new WorkflowHelper(defaultWorkflow);

        workflowHelper.loadEsmModel(MODEL_NAME, null, new File(TARGET_CLASSES, MODEL_NAME + ESM_MODEL).toURI());

        workflowHelper.loadUiModel(MODEL_NAME, null, new File(TARGET_CLASSES, MODEL_NAME + UI_MODEL).toURI());

        workflowHelper.getUiModelClientApplications().forEach(a -> {
            workflowHelper.loadFlutterClient(a.getActor().getName(), null, new File(TARGET_CLASSES, MODEL_NAME + "-" + a.getActor().getName().replaceAll("::", "__") + FLUTTER_CLIENT_ZIP).toURI());
        });

        workReport = defaultWorkflow.startDefaultWorkflow();
    }


    @Test
    void testTrasformationContextPartialLoad() {
        // Test reload
        defaultWorkflow = new EsmDefaultWorkflowClient(DefaultClientWorkflowSetupParameters.defaultClientWorkflowSetupParameters()
                .esmModelSourceURI(new File(FILE_LOCATION).toURI())
                .modelName(MODEL_NAME));

        WorkflowHelper workflowHelper = new WorkflowHelper(defaultWorkflow);

        workflowHelper.loadEsmModel(MODEL_NAME, null, new File(TARGET_CLASSES, MODEL_NAME + ESM_MODEL).toURI());

        workflowHelper.loadUiModel(MODEL_NAME, null, new File(TARGET_CLASSES, MODEL_NAME + UI_MODEL).toURI());

        assertFalse(defaultWorkflow.getTransformationContext().getByClass(Ui2FlutterClientWork.Ui2FlutterClientOutput.class).isPresent());

        workReport = defaultWorkflow.startDefaultWorkflow();

        assertTrue(defaultWorkflow.getTransformationContext().getByClass(Ui2FlutterClientWork.Ui2FlutterClientOutput.class).isPresent());

    }
}
