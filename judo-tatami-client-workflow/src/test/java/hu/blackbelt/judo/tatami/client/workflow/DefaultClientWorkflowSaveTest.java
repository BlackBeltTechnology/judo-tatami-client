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


import com.fasterxml.jackson.databind.ObjectMapper;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import hu.blackbelt.judo.tatami.core.workflow.work.WorkStatus;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.emf.ecore.xmi.XMIResource;
import org.eclipse.emfcloud.jackson.module.EMFModule;
import org.eclipse.emfcloud.jackson.resource.JsonUuidResource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.SaveArguments.esmSaveArgumentsBuilder;
import static hu.blackbelt.judo.meta.ui.runtime.UiModel.SaveArguments.uiSaveArgumentsBuilder;
import static hu.blackbelt.judo.meta.ui.runtime.UiModel.loadUiModel;
import static hu.blackbelt.judo.meta.ui.runtime.UiModel.LoadArguments.uiLoadArgumentsBuilder;
import static hu.blackbelt.judo.tatami.client.workflow.DefaultClientWorkflowSave.saveModels;
import static hu.blackbelt.judo.tatami.client.workflow.DefaultClientWorkflowSave.saveUiModel;
import static hu.blackbelt.judo.tatami.client.workflow.EsmTestModel.FILE_LOCATION;
import static hu.blackbelt.judo.tatami.client.workflow.EsmTestModel.createEsmModelAndSave;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DefaultClientWorkflowSaveTest {

    private static final String ESM_MODEL = "-esm.model";
    private static final String UI_MODEL = "-ui.model";
    private static final String UI_JSON = "-ui.json";

    private String modelName;
    private TransformationContext context;

    @BeforeEach
    void setUp(TestInfo testInfo) throws Exception {
        modelName = testInfo.getTestClass().get().getSimpleName() + "." + testInfo.getTestMethod().get().getName();
        createEsmModelAndSave(modelName);

        EsmDefaultWorkflowClient workflow = new EsmDefaultWorkflowClient(DefaultClientWorkflowSetupParameters.defaultClientWorkflowSetupParameters()
                .esmModelSourceURI(new File(FILE_LOCATION, modelName + ESM_MODEL).toURI())
                .modelName(modelName));
        assertEquals(WorkStatus.COMPLETED, workflow.startDefaultWorkflow().getStatus());
        context = workflow.getTransformationContext();
    }

    private static Set<String> names(File dir) {
        return new TreeSet<>(Arrays.asList(dir.list()));
    }

    private static byte[] content(File file) throws Exception {
        return Files.readAllBytes(file.toPath());
    }

    /**
     * TP-1: saveModels output is byte-identical to the frozen pre-refactor reference. The reference does NOT call
     * any production save method of DefaultClientWorkflowSave.
     */
    @Test
    void saveModelsIsOutputIdenticalToFrozenPreRefactorReference(@TempDir File tmp) throws Exception {
        File viaSaveModels = new File(tmp, "saveModels");
        File viaReference = new File(tmp, "reference");
        assertTrue(viaSaveModels.mkdir());
        assertTrue(viaReference.mkdir());

        saveModels(context, viaSaveModels);
        frozenPreRefactorSaveModels(context, viaReference);

        Set<String> expected = new TreeSet<>(Arrays.asList(modelName + ESM_MODEL, modelName + UI_MODEL, modelName + UI_JSON));
        assertEquals(expected, names(viaReference));
        assertEquals(expected, names(viaSaveModels));
        for (String name : expected) {
            assertTrue(content(new File(viaReference, name)).length > 0, name);
            assertArrayEquals(content(new File(viaReference, name)), content(new File(viaSaveModels, name)), name);
        }
    }

    // ---- frozen pre-refactor reference (develop 8ff161aa): the saveModels body and its private helpers, verbatim ----

    private static void frozenPreRefactorSaveModels(TransformationContext transformationContext, File dest) throws Exception {
        EsmModel esm = transformationContext.getByClass(EsmModel.class).get();
        esm.saveEsmModel(esmSaveArgumentsBuilder().validateModel(false).file(new File(dest, transformationContext.getModelName() + "-esm.model")));

        UiModel m = transformationContext.getByClass(UiModel.class).get();
        m.saveUiModel(uiSaveArgumentsBuilder().validateModel(false).file(new File(dest, transformationContext.getModelName() + "-ui.model")));
        frozenSaveToJson(m, new File(dest, transformationContext.getModelName() + "-ui.json"));
    }

    private static String frozenGetXMIID(EObject element) {
        if (element.eResource() instanceof XMIResource) {
            return ((XMIResource) element.eResource()).getID(element);
        }
        return ((JsonUuidResource) element.eResource()).getID(element);
    }

    private static void frozenSetXMIID(EObject element, String xmiId) {
        if (element.eResource() instanceof XMIResource) {
            ((XMIResource) element.eResource()).setID(element, xmiId);
        }
        ((JsonUuidResource) element.eResource()).setID(element, xmiId);
    }

    private static void frozenSaveToJson(UiModel uiModel, File outFile) throws IOException {

        ObjectMapper mapper = new ObjectMapper();
        EMFModule module = new EMFModule();
        module.configure(EMFModule.Feature.OPTION_SERIALIZE_DEFAULT_VALUE, true);
        module.configure(EMFModule.Feature.OPTION_USE_ID, true);
        mapper.registerModule(module);

        Collection<EObject> eObjects =
                uiModel.getUiModelResourceSupport().getStreamOfUiApplication().collect(Collectors.toList());

        uiModel.getResource().getAllContents();
        Resource resource = new JsonUuidResource(
                org.eclipse.emf.common.util.URI.createFileURI(outFile.getAbsolutePath()), mapper);

        Map<EObject, String> map = new HashMap<>();
        EcoreUtil.Copier copier = new EcoreUtil.Copier() {
            @Override
            public EObject copy(EObject eObject) {
                EObject object = super.copy(eObject);
                map.put(object, frozenGetXMIID(eObject));
                return object;
            }
        };
        Collection results = copier.copyAll(eObjects);
        copier.copyReferences();
        resource.getContents().addAll(results);
        map.entrySet().forEach(e -> {
            frozenSetXMIID(e.getKey(), e.getValue());
        });

        try (FileWriter fw = new FileWriter(outFile)) {
            mapper.writeValue(fw, resource);
        }
    }

    /** TP-2: saveUiModel writes only the UI files. */
    @Test
    void saveUiModelWritesOnlyUiFiles(@TempDir File tmp) throws Exception {
        TransformationContext uiOnly = new TransformationContext(modelName);
        uiOnly.put(context.getByClass(UiModel.class).get());

        saveUiModel(false, uiOnly, tmp);

        assertEquals(new TreeSet<>(Arrays.asList(modelName + UI_MODEL, modelName + UI_JSON)), names(tmp));
        assertFalse(new File(tmp, modelName + ESM_MODEL).exists());
        assertTrue(new File(tmp, modelName + UI_JSON).length() > 0);

        try (FileInputStream in = new FileInputStream(new File(tmp, modelName + UI_MODEL))) {
            UiModel reloaded = loadUiModel(uiLoadArgumentsBuilder().inputStream(in).name(modelName));
            assertTrue(reloaded.getUiModelResourceSupport().getStreamOfUiApplication().count() >= 1);
        }
    }

    @Test
    void saveUiModelOverwritesExistingFiles(@TempDir File tmp) throws Exception {
        File uiModel = new File(tmp, modelName + UI_MODEL);
        File uiJson = new File(tmp, modelName + UI_JSON);
        Files.write(uiModel.toPath(), "stale-model".getBytes());
        Files.write(uiJson.toPath(), "stale-json".getBytes());

        saveUiModel(false, context, tmp);

        assertFalse(new String(content(uiModel)).contains("stale-model"));
        assertTrue(content(uiModel).length > 0);
        assertFalse(new String(content(uiJson)).contains("stale-json"));
        assertTrue(content(uiJson).length > 0);
    }

    @Test
    void saveUiModelWithoutUiModelWritesNothingAndKeepsExistingFiles(@TempDir File tmp) throws Exception {
        File uiModel = new File(tmp, modelName + UI_MODEL);
        File uiJson = new File(tmp, modelName + UI_JSON);
        Files.write(uiModel.toPath(), "keep-model".getBytes());
        Files.write(uiJson.toPath(), "keep-json".getBytes());
        TransformationContext empty = new TransformationContext(modelName);

        saveUiModel(false, empty, tmp);
        saveUiModel(true, empty, tmp);

        assertEquals(new TreeSet<>(Arrays.asList(modelName + UI_MODEL, modelName + UI_JSON)), names(tmp));
        assertEquals("keep-model", new String(content(uiModel)));
        assertEquals("keep-json", new String(content(uiJson)));
    }

    @Test
    void failingJsonExportPropagatesWithoutCatchErrorAndKeepsModelFile(@TempDir File tmp) {
        assertTrue(new File(tmp, modelName + UI_JSON).mkdir()); // a directory blocks the JSON write

        assertThrows(RuntimeException.class, () -> saveUiModel(false, context, tmp));

        File uiModel = new File(tmp, modelName + UI_MODEL);
        assertTrue(uiModel.isFile() && uiModel.length() > 0, ".model written before the JSON failure stays on disk");
    }

    @Test
    void failingJsonExportIsSwallowedWithCatchError(@TempDir File tmp) {
        assertTrue(new File(tmp, modelName + UI_JSON).mkdir());

        saveUiModel(true, context, tmp);

        assertTrue(new File(tmp, modelName + UI_MODEL).isFile());
    }

    @Test
    void failingModelWriteWithCatchErrorSkipsJsonAndLeavesExistingJsonUntouched(@TempDir File tmp) throws Exception {
        assertTrue(new File(tmp, modelName + UI_MODEL).mkdir()); // a directory blocks the .model write
        File uiJson = new File(tmp, modelName + UI_JSON);
        Files.write(uiJson.toPath(), "keep-json".getBytes());

        saveUiModel(true, context, tmp);

        assertEquals("keep-json", new String(content(uiJson)), ".json is neither deleted nor rewritten (one guarded step)");
    }

    @Test
    void failingModelWriteWithoutCatchErrorPropagatesAndLeavesExistingJsonUntouched(@TempDir File tmp) throws Exception {
        assertTrue(new File(tmp, modelName + UI_MODEL).mkdir());
        File uiJson = new File(tmp, modelName + UI_JSON);
        Files.write(uiJson.toPath(), "keep-json".getBytes());

        assertThrows(RuntimeException.class, () -> saveUiModel(false, context, tmp));

        assertEquals("keep-json", new String(content(uiJson)));
    }

    @Test
    void invalidDestinationIsRejected(@TempDir File tmp) {
        assertThrows(IllegalArgumentException.class, () -> saveUiModel(false, context, new File(tmp, "missing")));
    }
}
