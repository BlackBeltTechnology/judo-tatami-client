package hu.blackbelt.judo.tatami.esm2ui;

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

import org.slf4j.Logger;
import hu.blackbelt.epsilon.runtime.execution.impl.BufferedSlf4jLogger;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import hu.blackbelt.judo.tatami.client.utils.TransformationMode;
import hu.blackbelt.judo.tatami.core.workflow.work.AbstractTransformationWork;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import lombok.Builder;
import lombok.extern.slf4j.Slf4j;

import java.io.Closeable;
import java.net.URI;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

import static hu.blackbelt.judo.meta.ui.runtime.UiModel.buildUiModel;
import static hu.blackbelt.judo.tatami.esm2ui.Esm2Ui.calculateEsm2UiTransformationScriptURI;
import static hu.blackbelt.judo.tatami.esm2ui.Esm2Ui.executeEsm2UiTransformation;

@Slf4j
public class Esm2UiWork extends AbstractTransformationWork {

    @Builder(builderMethodName = "esm2UiWorkParameter")
    public static final class Esm2UiWorkParameter {
        @Builder.Default
        String applicationType = "default";

        @Builder.Default
        Integer applicationColumns = 12;

        Logger log;

        @Builder.Default
        Boolean createTrace = true;

        @Builder.Default
        Boolean parallel = true;

        @Builder.Default
        Boolean useCache = true;

        /**
         * Transformation mode to use.
         * Defaults to ETL for backward compatibility during migration.
         * Set to ZETA to use the new Java-based transformation.
         * Set to BOTH to run both and compare results (for testing/validation).
         */
        @Builder.Default
        TransformationMode transformationMode = TransformationMode.ETL;
    }


    final URI transformationScriptRoot;

    public Esm2UiWork(TransformationContext transformationContext) {
        this(transformationContext, calculateEsm2UiTransformationScriptURI());
    }

    public Esm2UiWork(TransformationContext transformationContext, URI transformationScriptRoot) {
        super(transformationContext);
        this.transformationScriptRoot = transformationScriptRoot;
    }

    @Override
    public void execute() throws Exception {
        Optional<EsmModel> esmModel = getTransformationContext().getByClass(EsmModel.class);
        esmModel.orElseThrow(() -> new IllegalArgumentException("ESM Model does not found in transformation context"));

        /*
        getTransformationContext().get(URI.class, ESM_VALIDATION_SCRIPT_URI)
            .ifPresent(ThrowingConsumer.throwingConsumerWrapper(validationScriptUri ->
                validateEsm( getTransformationContext().getByClass(Logger.class).orElseGet(() ->
                    log), esmModel.get(), validationScriptUri)));
         */

        UiModel uiModel = getTransformationContext().getByClass(UiModel.class)
                .orElseGet(() -> buildUiModel().name(esmModel.get().getName()).build());
        getTransformationContext().put(uiModel);

        Esm2UiWorkParameter workParam = getTransformationContext().getByClass(Esm2UiWorkParameter.class)
                .orElseGet(() -> Esm2UiWork.Esm2UiWorkParameter.esm2UiWorkParameter().build());

        final AtomicBoolean loggerToBeClosed = new AtomicBoolean(false);
        Logger log = Objects.requireNonNullElseGet(workParam.log,
                                                () -> {
                                                    loggerToBeClosed.set(true);
                                                    return new BufferedSlf4jLogger(Esm2UiWork.log);
                                                });
        try {
            executeEsm2UiTransformation(
                    Esm2Ui.Esm2UiParameter.esm2UiParameter()
                                          .esmModel(esmModel.get())
                                          .uiModel(uiModel)
                                          .applicationType(workParam.applicationType)
                                          .applicationColumns(workParam.applicationColumns)
                                          .log(log)
                                          .scriptDir(transformationScriptRoot)
                                          .createTrace(workParam.createTrace)
                                          .parallel(workParam.parallel)
                                          .useCache(workParam.useCache)
                                          .transformationMode(workParam.transformationMode)
                            .build());
        } finally {
            if (loggerToBeClosed.get()) {
                try {
                    if (log instanceof Closeable) {
                        ((Closeable) log).close();
                    }
                } catch (Exception e) {
                    //noinspection ThrowFromFinallyBlock
                    throw new RuntimeException(e);
                }
            }
        }
    }
}
