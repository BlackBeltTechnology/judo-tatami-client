package hu.blackbelt.judo.tatami.esm2ui.osgi;

/*-
 * #%L
 * Judo :: Tatami :: Esm2Ui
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

import com.google.common.collect.Maps;
import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.impl.BufferedSlf4jLogger;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import hu.blackbelt.judo.tatami.core.TransformationTrace;
import hu.blackbelt.judo.tatami.esm2ui.Esm2Ui;
import hu.blackbelt.judo.tatami.esm2ui.Esm2UiTransformationTrace;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.URI;
import org.osgi.framework.BundleContext;
import org.osgi.framework.ServiceRegistration;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;

import java.util.Hashtable;
import java.util.Map;

import static hu.blackbelt.judo.tatami.esm2ui.Esm2Ui.executeEsm2UiTransformation;

@Component(immediate = true, service = Esm2UiTransformationService.class)
@Slf4j
public class Esm2UiTransformationService {

    Map<EsmModel, ServiceRegistration<TransformationTrace>> esm2UiTransformationTraceRegistration = Maps.newHashMap();

    BundleContext bundleContext;

    @Activate
    public void activate(BundleContext bundleContext) {
        this.bundleContext = bundleContext;
    }

    public UiModel install(EsmModel esmModel, String applicationType, Integer applicationColumns, boolean allRowActions) throws Exception {
        UiModel uiModel = UiModel.buildUiModel()
                .name(esmModel.getName())
                .version(esmModel.getVersion())
                .uri(URI.createURI("ui:" + esmModel.getName() + ".model"))
                .build();

        java.net.URI scriptUri =
                bundleContext.getBundle()
                        .getEntry("/tatami/esm2ui/transformations/ui/esmToUi.etl")
                        .toURI()
                        .resolve(".");
        try (Log bufferedLog = new BufferedSlf4jLogger(log)) {
            Esm2UiTransformationTrace transformationTrace = executeEsm2UiTransformation(Esm2Ui.Esm2UiParameter.esm2UiParameter()
                    .esmModel(esmModel)
                    .applicationType(applicationType)
                    .applicationColumns(applicationColumns)
                    .allRowActions(allRowActions)
                    .uiModel(uiModel)
                    .log(bufferedLog)
                    .scriptDir(scriptUri)
                    .build());

            esm2UiTransformationTraceRegistration.put(esmModel,
                    bundleContext.registerService(TransformationTrace.class, transformationTrace, new Hashtable<>()));
        }
        return uiModel;
    }


    public void uninstall(EsmModel esmModel) {
        if (esm2UiTransformationTraceRegistration.containsKey(esmModel)) {
            esm2UiTransformationTraceRegistration.get(esmModel).unregister();
        } else {
            log.error("UI model is not installed: " + esmModel.toString());
        }
    }

}
