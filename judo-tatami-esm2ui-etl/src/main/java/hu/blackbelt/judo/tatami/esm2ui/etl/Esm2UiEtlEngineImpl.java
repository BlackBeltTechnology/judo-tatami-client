package hu.blackbelt.judo.tatami.esm2ui.etl;

import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import hu.blackbelt.judo.tatami.core.TransformationMode;
import hu.blackbelt.judo.tatami.esm2ui.Esm2UiEtlEngine;
import hu.blackbelt.judo.tatami.esm2ui.Esm2UiWork;
import org.slf4j.Logger;

import java.net.URI;

/**
 * ETL implementation of {@link Esm2UiEtlEngine}: delegates to {@link Esm2Ui#executeEsm2UiTransformation} in ETL mode.
 * Found via META-INF/services (plain Java) or registered by {@code Esm2UiEtlEngineComponent} (OSGi, with the bundle's
 * script root). See change: split-etl-artifacts.
 */
public class Esm2UiEtlEngineImpl implements Esm2UiEtlEngine {

    private final URI scriptRoot;

    /** Scripts resolved next to this class (jar / target/classes). */
    public Esm2UiEtlEngineImpl() {
        this(Esm2Ui.calculateEsm2UiTransformationScriptURI());
    }

    public Esm2UiEtlEngineImpl(URI scriptRoot) {
        this.scriptRoot = scriptRoot;
    }

    @Override
    public void execute(EsmModel esmModel, UiModel uiModel, Logger log, Esm2UiWork.Esm2UiWorkParameter parameter) throws Exception {
        Esm2Ui.executeEsm2UiTransformation(Esm2Ui.Esm2UiParameter.esm2UiParameter()
                .esmModel(esmModel)
                .uiModel(uiModel)
                .applicationType(parameter.getApplicationType())
                .applicationColumns(parameter.getApplicationColumns())
                .log(log)
                .scriptDir(scriptRoot)
                .createTrace(parameter.getCreateTrace())
                .parallel(parameter.getParallel())
                .useCache(parameter.getUseCache())
                .transformationMode(TransformationMode.ETL)
                .build());
    }
}
