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
import static hu.blackbelt.judo.tatami.client.workflow.ThrowingCosumerWrapper.executeWrapper;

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

        transformationContext.getByClass(Ui2FlutterClientWork.Ui2FlutterClientOutput.class).ifPresent(executeWrapper(catchError, (m) -> {
            for (Map.Entry<String, InputStream> e : m.getUi2flutterZipsStreams().entrySet()) {
                if (actors == null || actors.size() == 0 || actors.contains(e.getKey())) {
                    Files.copy(e.getValue(), deleteFileIfExists(new File(dest, transformationContext.getModelName() + "-" + e.getKey().replaceAll("::", "__")  + "-flutter-client.zip")).toPath());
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
