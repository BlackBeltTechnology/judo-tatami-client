package hu.blackbelt.judo.tatami.ui2client;

import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import hu.blackbelt.judo.tatami.core.workflow.work.AbstractTransformationWork;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import hu.blackbelt.judo.tatami.ui2client.flutter.FlutterHelper;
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

	public static final String CLIENT_OUTPUT = "ui2client:output";
	public static final String OVERRDED_URIS = "ui2client:overrided-uris";
	public static final String OUTPUT_DIRECTORY = "ui2client:output-directory";
	public static final String APPLICATION_FIlTER = "ui2client:filter";
	public static final String APPLICATION_DIRECTORY_RESOLVER = "ui2client:application-directory-resolver";
	public static final String ADDITIONAL_FILES_RESOLVER = "ui2client:additional-files-resolver";

	public Ui2FlutterClientWork(TransformationContext transformationContext) {
		super(transformationContext);
	}

	@Override
	public void execute() throws Exception {

		UiModel uiModel = getTransformationContext().getByClass(UiModel.class)
				.orElseThrow(() -> new IllegalArgumentException("UI Model does not found in transformation context"));

		List<URI> overridedURIS = getTransformationContext().get(List.class, OVERRDED_URIS)
				.orElseGet(() -> Collections.EMPTY_LIST);

		Optional<File> outputDirectory = getTransformationContext().get(File.class, OUTPUT_DIRECTORY);

		Predicate<Application> applicationPredicate =  getTransformationContext().get(Predicate.class, APPLICATION_FIlTER)
				.orElseGet(() -> x -> true);

		Function<Application, Map<String, InputStream>> additionalFileResolver  =  getTransformationContext().get(Function.class, ADDITIONAL_FILES_RESOLVER)
				.orElseGet(() -> a -> new HashMap<>());

		if (outputDirectory.isPresent()) {
			File targetDirectory = outputDirectory.get();
			if (!targetDirectory.exists()) {
				targetDirectory.mkdirs();
			}
			Function<Application, File> targetDirectoryByApplicationResolver =  getTransformationContext().get(Function.class, APPLICATION_DIRECTORY_RESOLVER)
					.orElseGet((Supplier<Function<Application, File>>)() -> a -> new File(outputDirectory.get(), FlutterHelper.dart(a.getName())) );

			Map<Application, Map<String, InputStream>> additionalFiles = new HashMap<>();
			generateFlutterClient(uiModel, targetDirectoryByApplicationResolver, applicationPredicate, additionalFileResolver, overridedURIS);
		} else {
			Map<Application, InputStream> ui2flutterZip = executeUi2ClientGenerationAsZip(Ui2FlutterClient.getFlutterClientGenerator(uiModel, overridedURIS),
					getTransformationContext().getByClass(Log.class).orElseGet(() -> new Slf4jLog(log)));

			checkState(ui2flutterZip != null, "No InputStream created");

			getTransformationContext().put(CLIENT_OUTPUT, ui2flutterZip);
		}
	}

}
