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

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializerProvider;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.ui.ActionDefinition;
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.meta.ui.UiPackage;
import hu.blackbelt.judo.meta.ui.data.AttributeType;
import hu.blackbelt.judo.meta.ui.data.DataElement;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import hu.blackbelt.judo.meta.ui.support.UiModelResourceSupport;
import hu.blackbelt.judo.meta.ui.util.UiResourceFactoryImpl;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.emf.ecore.xmi.XMIResource;
import org.eclipse.emfcloud.jackson.module.EMFModule;
import org.eclipse.emfcloud.jackson.resource.JsonResourceFactory;
import org.eclipse.emfcloud.jackson.resource.JsonUuidResource;

import java.io.*;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.SaveArguments.esmSaveArgumentsBuilder;
import static hu.blackbelt.judo.meta.ui.runtime.UiModel.SaveArguments.uiSaveArgumentsBuilder;
import static hu.blackbelt.judo.tatami.client.workflow.ThrowingCosumerWrapper.executeWrapper;

public class DefaultClientWorkflowSave {

    private static final boolean VALIDATE_MODELS_ON_SAVE = false; // do not validate models on save

    public static void saveModels(TransformationContext transformationContext, File dest) {
        saveModels(true, transformationContext, dest);
    }

    public static void saveModels(boolean catchError, TransformationContext transformationContext, File dest) {

        if (!dest.exists()) {
            throw new IllegalArgumentException("Destination doesn't exist!");
        }
        if (!dest.isDirectory()) {
            throw new IllegalArgumentException("Destination is not a directory!");
        }

        transformationContext.getByClass(EsmModel.class).ifPresent(executeWrapper(catchError, (m) ->
                m.saveEsmModel(esmSaveArgumentsBuilder().validateModel(VALIDATE_MODELS_ON_SAVE).file(deleteFileIfExists(new File(dest, transformationContext.getModelName() + "-esm.model"))))));

        transformationContext.getByClass(UiModel.class).ifPresent(executeWrapper(catchError, (m) -> {
            m.saveUiModel(uiSaveArgumentsBuilder().validateModel(VALIDATE_MODELS_ON_SAVE).file(deleteFileIfExists(new File(dest, transformationContext.getModelName() + "-ui.model"))));
            saveToJson(m, deleteFileIfExists(new File(dest, transformationContext.getModelName() + "-ui.json")));
        }));
    }

    private static File deleteFileIfExists(File file) {
        if (!file.isDirectory() && file.exists()) {
            file.delete();
        }
        return file;
    }

    private static String getXMIID(EObject element) {
        if (element.eResource() instanceof XMIResource) {
            return ((XMIResource)element.eResource()).getID(element);
        }
        return ((JsonUuidResource) element.eResource()).getID(element);
    }

    private static void setXMIID(EObject element, String xmiId) {
        if (element.eResource() instanceof XMIResource) {
            ((XMIResource)element.eResource()).setID(element, xmiId);
        }
        ((JsonUuidResource) element.eResource()).setID(element, xmiId);
    }

    private static void saveToJson(UiModel uiModel, File outFile) throws IOException {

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
                map.put(object, getXMIID(eObject));
                return object;
            }
        };
        Collection results = copier.copyAll(eObjects);
        copier.copyReferences();
        resource.getContents().addAll(results);
        map.entrySet().forEach(e -> {
            setXMIID(e.getKey(), e.getValue());
        });

        try (FileWriter fw = new FileWriter(outFile)) {
            mapper.writeValue(fw, resource);
        }
    }

}
