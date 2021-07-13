package hu.blackbelt.judo.tatami.client.workflow;

import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import hu.blackbelt.judo.tatami.ui2client.Ui2FlutterClientWork;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;

import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.SaveArguments.esmSaveArgumentsBuilder;
import static hu.blackbelt.judo.meta.ui.runtime.UiModel.SaveArguments.uiSaveArgumentsBuilder;
import static hu.blackbelt.judo.tatami.core.ThrowingConsumer.executeWrapper;

public class DefaultClientWorkflowSave {

	private static final boolean VALIDATE_MODELS_ON_SAVE = false; // do not validate models on save

	public static void saveModels(TransformationContext transformationContext, File dest, List<String> actors) {
		saveModels(true, transformationContext, dest, actors);
	}

	public static void saveModels(boolean catchError, TransformationContext transformationContext, File dest, List<String> actors) {

		if (!dest.exists()) {
			throw new IllegalArgumentException("Destination doesn't exist!");
		}
		if (!dest.isDirectory()) {
			throw new IllegalArgumentException("Destination is not a directory!");
		}

		transformationContext.getByClass(EsmModel.class).ifPresent(executeWrapper(catchError, (m) ->
				m.saveEsmModel(esmSaveArgumentsBuilder().validateModel(VALIDATE_MODELS_ON_SAVE).file(deleteFileIfExists(new File(dest, transformationContext.getModelName() + "-esm.model"))))));

		transformationContext.getByClass(UiModel.class).ifPresent(executeWrapper(catchError, (m) ->
				m.saveUiModel(uiSaveArgumentsBuilder().validateModel(VALIDATE_MODELS_ON_SAVE).file(deleteFileIfExists(new File(dest, transformationContext.getModelName() + "-ui.model"))))));

		transformationContext.get(Map.class, Ui2FlutterClientWork.CLIENT_OUTPUT).ifPresent(executeWrapper(catchError, (m) -> {
			for (Map.Entry<Application, InputStream> e : ((Map<Application, InputStream> ) m).entrySet()) {
				if (actors == null || actors.size() == 0 || actors.contains(e.getKey().getActor().getName())) {
					Files.copy(e.getValue(), deleteFileIfExists(new File(dest, transformationContext.getModelName() + "-" + e.getKey().getName().replaceAll("::", "__")  + "-flutter-client.zip")).toPath());
				}
				e.getValue().close();
			}
		}));
	}

	private static File deleteFileIfExists(File file) {
		if (!file.isDirectory() && file.exists()) {
			file.delete();
		}
		return file;
	}
}
