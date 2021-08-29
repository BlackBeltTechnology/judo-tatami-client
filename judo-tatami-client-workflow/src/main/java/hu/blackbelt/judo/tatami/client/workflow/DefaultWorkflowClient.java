package hu.blackbelt.judo.tatami.client.workflow;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DefaultWorkflowClient extends AbstractTatamiClientPipelineWorkflow {

	public DefaultWorkflowClient(DefaultClientWorkflowSetupParameters.DefaultClientWorkflowSetupParametersBuilder builder) {
		super(builder);
	}

	public DefaultWorkflowClient(DefaultClientWorkflowSetupParameters params) {
		super(params);
	}

	@Override
	public void loadModels(WorkflowHelper workflowHelper, WorkflowMetrics metrics, TransformationContext transformationContext, DefaultClientWorkflowSetupParameters parameters) {
		workflowHelper.loadEsmModel(parameters.getModelName(), parameters.getEsmModel(), parameters.getEsmModelSourceURI());
	}
}
