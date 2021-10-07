package hu.blackbelt.judo.tatami.ui2client;

import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.LayoutType;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import hu.blackbelt.judo.tatami.core.workflow.work.AbstractTransformationWork;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import hu.blackbelt.judo.tatami.ui2client.flutter.FlutterHelper;
import lombok.Builder;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.InputStream;
import java.net.URI;
import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

import static com.google.common.base.Preconditions.checkState;
import static hu.blackbelt.judo.tatami.ui2client.Ui2Client.executeUi2ClientGenerationAsZip;
import static hu.blackbelt.judo.tatami.ui2client.Ui2FlutterClient.generateFlutterClient;

@Slf4j
public class Ui2FlutterClientWork extends AbstractTransformationWork {

	public Ui2FlutterClientWork(TransformationContext transformationContext) {
		super(transformationContext);
	}

	@Builder(builderMethodName = "ui2FlutterClientWorkParameter")
	public static final class Ui2FlutterClientWorkParameter {
		@Builder.Default
		File outputDirectory = null;

		@Builder.Default
		List<URI> overridedURIS = Collections.EMPTY_LIST;

		@Builder.Default
		Predicate<Application> applicationPredicate =  x -> true;

		@Builder.Default
		Function<Application, Map<String, InputStream>> additionalFileResolver = a -> new HashMap<>();

		@Builder.Default
		Function<Application, File> targetDirectoryByApplicationResolver = null;

	}

	public static void putOutputStreams(TransformationContext transformationContext, Map<String, InputStream> ui2flutterZipsStreams) {
		transformationContext.put("ui2client:output", new HashMap<>(ui2flutterZipsStreams));
	}

	public static Optional<Map<String, InputStream>> getOutputStreams(TransformationContext transformationContext) {
		return Optional.ofNullable(transformationContext.get(HashMap.class, "ui2client:output").orElse(null));
	}

	public static Optional<File> getOutputDirectory(TransformationContext transformationContext) {
		return transformationContext.get(File.class, "ui2client:outputDirectory");
	}

	@Builder(builderMethodName = "ui2FlutterClientWorkOutput")
	@Getter
	public static final class Ui2FlutterClientOutput {
		@Builder.Default
		Map<String, InputStream>  ui2flutterZipsStreams = new HashMap<>();
	}

	@Override
	public void execute() throws Exception {

		UiModel uiModel = getTransformationContext().getByClass(UiModel.class)
				.orElseThrow(() -> new IllegalArgumentException("UI Model does not found in transformation context"));

		Ui2FlutterClientWorkParameter parameter = getTransformationContext().getByClass(Ui2FlutterClientWorkParameter.class)
				.orElseGet(() -> Ui2FlutterClientWorkParameter.ui2FlutterClientWorkParameter().build());

		if (Optional.ofNullable(parameter.outputDirectory).isPresent()) {
			getTransformationContext().put("ui2client:outputDirectory", parameter.outputDirectory);
			File targetDirectory = parameter.outputDirectory;
			if (!targetDirectory.exists()) {
				targetDirectory.mkdirs();
			}
			Function<Application, File> targetDirectoryByApplicationResolver =
					Optional.ofNullable(parameter.targetDirectoryByApplicationResolver)
					.orElseGet(() -> a -> new File(parameter.outputDirectory, FlutterHelper.dart(a.getName())));

			generateFlutterClient(uiModel,
					targetDirectoryByApplicationResolver,
					parameter.applicationPredicate,
					parameter.additionalFileResolver, parameter.overridedURIS);
		} else {
			Map<String, InputStream> ui2flutterZip = executeUi2ClientGenerationAsZip(Ui2FlutterClient.getFlutterClientGenerator(uiModel, parameter.overridedURIS),
					parameter.applicationPredicate,
					getTransformationContext().getByClass(Log.class).orElseGet(() -> new Slf4jLog(log)));

			checkState(ui2flutterZip != null, "No InputStream created");

			getTransformationContext().put(Ui2FlutterClientOutput.ui2FlutterClientWorkOutput().ui2flutterZipsStreams(ui2flutterZip).build());
		}
	}

}
