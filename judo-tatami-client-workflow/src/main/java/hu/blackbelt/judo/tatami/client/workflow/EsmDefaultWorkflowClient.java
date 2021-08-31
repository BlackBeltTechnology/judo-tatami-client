package hu.blackbelt.judo.tatami.client.workflow;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class EsmDefaultWorkflowClient extends AbstractTatamiClientPipelineWorkflow {

	public EsmDefaultWorkflowClient(DefaultClientWorkflowSetupParameters.DefaultClientWorkflowSetupParametersBuilder builder) {
		super(builder);
	}

	public EsmDefaultWorkflowClient(DefaultClientWorkflowSetupParameters params) {
		super(params);
	}

	@Override
	public void loadModels(WorkflowHelper workflowHelper, WorkflowMetrics metrics, TransformationContext transformationContext, DefaultClientWorkflowSetupParameters parameters) {
		workflowHelper.loadEsmModel(parameters.getModelName(), parameters.getEsmModel(), parameters.getEsmModelSourceURI());
	}
}
