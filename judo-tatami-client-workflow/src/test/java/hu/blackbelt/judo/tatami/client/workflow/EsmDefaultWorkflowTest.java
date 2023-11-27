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
import hu.blackbelt.judo.meta.ui.runtime.UiModel.UiValidationException;
import hu.blackbelt.judo.tatami.core.workflow.work.WorkReport;
import hu.blackbelt.judo.tatami.core.workflow.work.WorkStatus;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;

import java.io.File;
import java.io.IOException;

import static hu.blackbelt.judo.tatami.client.workflow.DefaultClientWorkflowSave.saveModels;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.MatcherAssert.assertThat;
import static hu.blackbelt.judo.tatami.client.workflow.EsmTestModel.*;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class EsmDefaultWorkflowTest {

    public static final String UI_MODEL = "-ui.model";
    public static final String ESM_MODEL = "-esm.model";

    private WorkReport workReport;

    @BeforeEach
    void setUp(TestInfo testInfo) throws IOException, EsmModel.EsmValidationException, UiValidationException {
    	String modelName = testInfo.getTestClass().get().getSimpleName() + "." + testInfo.getTestMethod().get().getName();
    	createEsmModelAndSave(modelName);

        File esmModelFile = new File(FILE_LOCATION, modelName + ESM_MODEL);
        File uiModelFile = new File(FILE_LOCATION, modelName + UI_MODEL);
        uiModelFile.delete();

        EsmDefaultWorkflowClient defaultWorkflow = new EsmDefaultWorkflowClient(DefaultClientWorkflowSetupParameters.defaultClientWorkflowSetupParameters()
                .esmModelSourceURI(esmModelFile.toURI())
                .modelName(modelName));

        workReport = defaultWorkflow.startDefaultWorkflow();
        saveModels(defaultWorkflow.getTransformationContext(), new File(FILE_LOCATION));    
    }



    @Test
    void testDefaultWorkflow(TestInfo testInfo) {
    	String modelName = testInfo.getTestClass().get().getSimpleName() + "." + testInfo.getTestMethod().get().getName();

        assertThat(workReport.getStatus(), equalTo(WorkStatus.COMPLETED));

        assertTrue( new File(FILE_LOCATION, modelName + UI_MODEL).exists());
    }

    @Test
    void testTrasformationContextLoad(TestInfo testInfo) {
    	String modelName = testInfo.getTestClass().get().getSimpleName() + "." + testInfo.getTestMethod().get().getName();

    	// Test reload
    	EsmDefaultWorkflowClient defaultWorkflow = new EsmDefaultWorkflowClient(DefaultClientWorkflowSetupParameters.defaultClientWorkflowSetupParameters()
                .esmModelSourceURI(new File(FILE_LOCATION, modelName + ESM_MODEL).toURI())
                .validateModels(true)
                .modelName(modelName));

        WorkflowHelper workflowHelper = new WorkflowHelper(defaultWorkflow);

        workflowHelper.loadEsmModel(modelName, null, new File(FILE_LOCATION, modelName + ESM_MODEL).toURI());

        workflowHelper.loadUiModel(modelName, null, new File(FILE_LOCATION, modelName + UI_MODEL).toURI());

        workReport = defaultWorkflow.startDefaultWorkflow();
    }


    @Test
    void testTrasformationContextPartialLoad(TestInfo testInfo) {
    	String modelName = testInfo.getTestClass().get().getSimpleName() + "." + testInfo.getTestMethod().get().getName();
    	
    	// Test reload
    	EsmDefaultWorkflowClient defaultWorkflow = new EsmDefaultWorkflowClient(DefaultClientWorkflowSetupParameters.defaultClientWorkflowSetupParameters()
                .esmModelSourceURI(new File(FILE_LOCATION, modelName + ESM_MODEL).toURI())
                .validateModels(true)
                .modelName(modelName));

        WorkflowHelper workflowHelper = new WorkflowHelper(defaultWorkflow);

        workflowHelper.loadEsmModel(modelName, null, new File(FILE_LOCATION, modelName + ESM_MODEL).toURI());

        workflowHelper.loadUiModel(modelName, null, new File(FILE_LOCATION, modelName + UI_MODEL).toURI());

        workReport = defaultWorkflow.startDefaultWorkflow();
    }
}
