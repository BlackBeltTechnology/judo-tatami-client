package hu.blackbelt.judo.tatami.client.workflow;

import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import lombok.Builder;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

import java.io.File;
import java.io.InputStream;
import java.net.URI;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Builder(builderMethodName = "defaultClientWorkflowSetupParameters")
@Getter
@Setter
public class DefaultClientWorkflowSetupParameters {

	/**
	 * When esmModel is defined esmModelSourceURI is ignored.
	 */
	private EsmModel esmModel;

	private URI esmModelSourceURI;

	@NonNull
	private String modelName;

	@Builder.Default
	private Boolean runInParallel = true;

	@Builder.Default
	private Boolean enableMetrics = true;

	@Builder.Default
	private Boolean ignoreEsm2Ui = false;

	@Builder.Default
	private Boolean ignoreUi2FlutterClient = false;

	@Builder.Default
	private Boolean validateModels = false;

}
