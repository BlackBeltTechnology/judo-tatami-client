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

import com.pivovarit.function.ThrowingSupplier;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import hu.blackbelt.judo.meta.ui.support.UiModelResourceSupport;
import hu.blackbelt.judo.tatami.core.workflow.work.WorkReportPredicate;
import hu.blackbelt.judo.tatami.esm2ui.Esm2UiWork;
import hu.blackbelt.judo.tatami.core.workflow.work.NoOpWork;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import hu.blackbelt.judo.tatami.core.workflow.work.Work;
import hu.blackbelt.judo.tatami.esm.validation.EsmValidationWork;

import java.net.URI;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.LoadArguments.esmLoadArgumentsBuilder;
import static hu.blackbelt.judo.meta.ui.runtime.UiModel.LoadArguments.uiLoadArgumentsBuilder;
import static hu.blackbelt.judo.tatami.core.workflow.flow.ConditionalFlow.Builder.aNewConditionalFlow;
import static hu.blackbelt.judo.tatami.core.workflow.flow.SequentialFlow.Builder.aNewSequentialFlow;
import static java.util.Optional.of;
import static java.util.Optional.ofNullable;

public class WorkflowHelper {
    final private TransformationContext transformationContext;
    final private WorkflowMetrics workflowMetrics;

    public WorkflowHelper(AbstractTatamiClientPipelineWorkflow workflow) {
        this.transformationContext = workflow.getTransformationContext();
        this.workflowMetrics = workflow.getMetrics();
    }

    public WorkflowHelper(TransformationContext transformationContext, WorkflowMetrics workflowMetrics) {
        this.transformationContext = transformationContext;
        this.workflowMetrics = workflowMetrics;
    }

    public void loadEsmModel(final String modelName,
                             final EsmModel esmModel,
                             final URI esmModelSourceURI) {

        if (esmModel == null && esmModelSourceURI == null) {
            return;
        }
        transformationContext.put(ofNullable(esmModel).orElseGet(ThrowingSupplier.sneaky(
        		() -> EsmModel.loadEsmModel(esmLoadArgumentsBuilder()
        				.validateModel(false)
                        .inputStream(
                                of(esmModelSourceURI).orElseThrow(() ->
                                        new IllegalArgumentException("esmModel or esmModelSourceUri have to be defined"))
                                        .toURL().openStream())))));
    }


    public void loadUiModel(final String modelName,
                                    final UiModel uiModel,
                                    final URI uiModelSourceURI) {

        if (uiModel == null && uiModelSourceURI == null) {
            return;
        }
        transformationContext.put(ofNullable(uiModel).orElseGet(ThrowingSupplier.sneaky(
                () -> UiModel.loadUiModel(uiLoadArgumentsBuilder()
                        .validateModel(false)
                		.inputStream(
                                of(uiModelSourceURI).orElseThrow(() ->
                                        new IllegalArgumentException("uiModel or uiModelSourceURI have to be defined"))
                                        .toURL().openStream())
                        .name(modelName)))));
    }

    public Stream<Application> getUiModelClientApplications() {
        UiModel uiModel = transformationContext.getByClass(UiModel.class).orElseThrow(() -> new IllegalArgumentException("uiModel have to be defined"));
        UiModelResourceSupport modelResourceSupport = UiModelResourceSupport.uiModelResourceSupportBuilder()
                .resourceSet(uiModel.getResourceSet())
                .uri(uiModel.getUri())
                .build();
        return modelResourceSupport.getStreamOfUiApplication();
    }

    public Work createEsmValidateWork() {
        return aNewConditionalFlow()
                .named("Conditional when Esm model exists then Execute EsmValidation")
                .execute(new CheckWork(() -> transformationContext.transformationContextVerifier.verifyClassPresent(EsmModel.class),
                        "Check ESM model in EsmValidate"))
                .when(WorkReportPredicate.COMPLETED)
                .then(
                        new EsmValidationWork(transformationContext).withMetricsCollector(workflowMetrics))
                .otherwise(new NoOpWork())
                .build();
    }

    public Supplier<Boolean> esm2UiOutputPredicate() {
        return () -> transformationContext.transformationContextVerifier.verifyClassPresent(UiModel.class);
    }

    public Work createEsm2UiWork() {
        return     aNewConditionalFlow()
                .named("Conditional when Esm model exists then Execute Esm2Ui")
                .execute(new CheckWork(() -> transformationContext.transformationContextVerifier.verifyClassPresent(EsmModel.class),
                        "Check ESM model in Esm2Ui"))
                .when(WorkReportPredicate.COMPLETED)
                .then(
                        aNewSequentialFlow()
                                .named("Execute Esm2Ui")
                                .execute(
                                        new Esm2UiWork(transformationContext).withMetricsCollector(workflowMetrics),
                                        new CheckWork(esm2UiOutputPredicate(), "Check UI model after Esm2Ui")
                                )
                                .build()
                )
                .otherwise(new NoOpWork())
                .build();
    }
    
    public Work createUiValidateWork() {
        return aNewConditionalFlow()
                .named("Conditional when UI model exists then Execute UiValidation")
                .execute(new CheckWork(() -> transformationContext.transformationContextVerifier.verifyClassPresent(UiModel.class),
                        "Check UI model in UiValidate"))
                .when(WorkReportPredicate.COMPLETED)
                .then(
                        new UiValidationWork(transformationContext).withMetricsCollector(workflowMetrics))
                .otherwise(new NoOpWork())
                .build();
    }

}
