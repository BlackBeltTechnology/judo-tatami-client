package hu.blackbelt.judo.tatami.esm2ui;

import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import org.slf4j.Logger;

/**
 * ETL (Epsilon) ESM to UI engine, contributed by the optional {@code judo-tatami-esm2ui-etl} add-on.
 * {@link Esm2UiWork} looks it up via {@link hu.blackbelt.judo.tatami.core.etl.EtlEngineRegistry} in ETL mode only.
 * See change: split-etl-artifacts.
 */
public interface Esm2UiEtlEngine {

    /** Maven coordinates of the add-on implementing this engine (named in EtlEngineMissingException). */
    String ARTIFACT_COORDINATES = "hu.blackbelt.judo.tatami:judo-tatami-esm2ui-etl";

    /** Runs the ETL transformation into {@code uiModel}. */
    void execute(EsmModel esmModel, UiModel uiModel, Logger log, Esm2UiWork.Esm2UiWorkParameter parameter) throws Exception;
}
