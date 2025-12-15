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

import static hu.blackbelt.judo.meta.ui.runtime.UiModel.SaveArguments.uiSaveArgumentsBuilder;
import static hu.blackbelt.judo.tatami.core.workflow.engine.WorkFlowEngineBuilder.aNewWorkFlowEngine;
import static hu.blackbelt.judo.tatami.core.workflow.flow.SequentialFlow.Builder.aNewSequentialFlow;
import static hu.blackbelt.judo.tatami.esm2ui.Esm2Ui.calculateEsm2UiTransformationScriptURI;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.util.Optional;

import hu.blackbelt.judo.tatami.client.utils.TransformationMode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import hu.blackbelt.judo.tatami.core.workflow.engine.WorkFlowEngine;
import hu.blackbelt.judo.tatami.core.workflow.flow.WorkFlow;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import hu.blackbelt.judo.tatami.core.workflow.work.WorkReport;
import hu.blackbelt.judo.tatami.core.workflow.work.WorkStatus;
import hu.blackbelt.model.northwind.esm.NorthwindEsmModel;

class Esm2UiWorkTest {

    public static final String NORTHWIND = "northwind";
    public static final String NORTHWIND_ESM_MODEL = NORTHWIND + "-esm.model";
    public static final String NORTHWIND_UI_MODEL = NORTHWIND + "-ui.model";
    public static final String TARGET_TEST_CLASSES = "target/test-classes";

    Esm2UiWork esm2UiWork;
    TransformationContext transformationContext;

    @BeforeEach
    void setUp() throws Exception {
        EsmModel esmModel = NorthwindEsmModel.fullDemo();
        transformationContext = new TransformationContext(NORTHWIND);
        transformationContext.put(esmModel);
        transformationContext.put(Esm2UiWork.Esm2UiWorkParameter.esm2UiWorkParameter().build());

        esm2UiWork = new Esm2UiWork(transformationContext, calculateEsm2UiTransformationScriptURI());
    }

//    @Test
//    void testSimpleWorkflow() throws IOException, UiModel.UiValidationException {
//        WorkFlow workflow = aNewSequentialFlow().execute(esm2UiWork).build();
//
//        WorkFlowEngine workFlowEngine = aNewWorkFlowEngine().build();
//        WorkReport workReport = workFlowEngine.run(workflow);
//
//        assertThat(workReport.getStatus(), equalTo(WorkStatus.COMPLETED));
//
//        Optional<UiModel> uiModel = transformationContext.getByClass(UiModel.class);
//        assertTrue(uiModel.isPresent());
//        uiModel.get().saveUiModel(uiSaveArgumentsBuilder().file(new File(TARGET_TEST_CLASSES, NORTHWIND_UI_MODEL)));
//    }

}
