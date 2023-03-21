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
import hu.blackbelt.judo.tatami.core.workflow.engine.WorkFlowEngine;
import hu.blackbelt.judo.tatami.core.workflow.flow.WorkFlow;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import hu.blackbelt.judo.tatami.core.workflow.work.Work;
import hu.blackbelt.judo.tatami.core.workflow.work.WorkReport;
import hu.blackbelt.judo.tatami.core.workflow.work.WorkStatus;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.Comparator;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static hu.blackbelt.judo.tatami.core.workflow.engine.WorkFlowEngineBuilder.aNewWorkFlowEngine;
import static hu.blackbelt.judo.tatami.core.workflow.flow.ParallelFlow.Builder.aNewParallelFlow;
import static hu.blackbelt.judo.tatami.core.workflow.flow.SequentialFlow.Builder.aNewSequentialFlow;

@Slf4j
public abstract class AbstractTatamiClientPipelineWorkflow {

    @Getter
    protected final TransformationContext transformationContext;

    @Getter
    protected final DefaultClientWorkflowSetupParameters parameters;

    @Getter
    protected final WorkflowMetrics metrics;

    public AbstractTatamiClientPipelineWorkflow(DefaultClientWorkflowSetupParameters.DefaultClientWorkflowSetupParametersBuilder builder) {
        this(builder.build());
    }

    public AbstractTatamiClientPipelineWorkflow(DefaultClientWorkflowSetupParameters params) {
        this.parameters = params;
        this.transformationContext = new TransformationContext(this.parameters.getModelName());
        this.metrics = parameters.getEnableMetrics() ? new DefaultWorkflowMetricsCollector() : null;
    }

    abstract public void loadModels(WorkflowHelper workflowFactory, WorkflowMetrics metrics, TransformationContext transformationContext, DefaultClientWorkflowSetupParameters parameters);

    public WorkReport startDefaultWorkflow() {
        TransformationContext.TransformationContextVerifier verifier = transformationContext.transformationContextVerifier;
        WorkflowHelper workflowHelper = new WorkflowHelper(transformationContext, metrics);

        loadModels(workflowHelper, metrics, transformationContext, parameters);

        Optional<Work> validateEsmWork = (parameters.getValidateModels() && verifier.verifyClassPresent(EsmModel.class)) ?
                Optional.of(workflowHelper.createEsmValidateWork()) :
                Optional.empty();

        Optional<Work> createUiWork = (parameters.getIgnoreEsm2Ui() || (workflowHelper.esm2UiOutputPredicate().get())) ?
                Optional.empty() :
                Optional.of(workflowHelper.createEsm2UiWork());

        Optional<Work> createFlutterClientWork = (parameters.getIgnoreUi2FlutterClient() || workflowHelper.ui2FlutterClientPredicate().get()) ?
                Optional.empty() :
                Optional.of(workflowHelper.createUi2FlutterClientWork());


        WorkFlow workflow;

        if (parameters.getRunInParallel()) {
            workflow = aNewSequentialFlow()
                    .named("Validate ESM and execute UI transformations")
                    .execute(
                            Optional.of(
                                    aNewParallelFlow()
                                            .named("Parallel Validations")
                                            .execute(Stream.of(validateEsmWork))
                                            .build()),
                            Optional.of(
                                    aNewParallelFlow()
                                            .named("Parallel ESM Transformations")
                                            .execute(Stream.of(createUiWork))
                                            .build()),
                            Optional.of(
                                    aNewParallelFlow()
                                            .named("Parallel UI Transformations")
                                            .execute(Stream.of(createFlutterClientWork))
                                            .build())

                    ).build();
        } else {
            workflow = aNewSequentialFlow()
                    .named("Run all transformations sequentially")
                    .execute(
                                    Stream.of(validateEsmWork, createUiWork, createFlutterClientWork)
                    ).build();
        }

        WorkFlowEngine workFlowEngine = aNewWorkFlowEngine().build();
        WorkReport workReport = workFlowEngine.run(workflow);

        if (workReport.getStatus() == WorkStatus.FAILED) {
            throw new IllegalStateException("Transformation failed", workReport.getError());
        }

        if (parameters.getEnableMetrics()) {
            int maxRowWidth = metrics.getExecutionTimes().entrySet().stream().map(k -> k.getKey().length()).max(Comparator.comparing(k -> k)).orElse(0);
            log.info("Workflow summary: {}", metrics.getExecutionTimes().entrySet().stream()
                    .map(e -> "\n  - " + e.getKey() + " ".repeat(maxRowWidth - e.getKey().length()) + " " + ((double) e.getValue()) / 1000.0f + " s")
                    .collect(Collectors.joining()));
        }

        return workReport;
    }
}
