package hu.blackbelt.judo.tatami.esm2ui;

import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import hu.blackbelt.judo.tatami.core.BufferedSlf4jLogger;
import hu.blackbelt.judo.tatami.core.TransformationMode;
import hu.blackbelt.judo.tatami.core.etl.EtlEngineRegistry;
import hu.blackbelt.judo.tatami.core.workflow.work.AbstractTransformationWork;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiZetaTransformation;
import lombok.Builder;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;

import java.util.Optional;

import static hu.blackbelt.judo.meta.ui.runtime.UiModel.buildUiModel;

/**
 * ESM to UI work. ZETA (default, {@link TransformationMode#fromSystemProperty()}) runs {@link Esm2UiZetaTransformation}
 * in this artifact; ETL needs the optional {@code judo-tatami-esm2ui-etl} add-on ({@link Esm2UiEtlEngine} via
 * {@link EtlEngineRegistry}). DUAL is not supported (both engines would write the same UI model).
 * See change: split-etl-artifacts.
 */
@Slf4j
public class Esm2UiWork extends AbstractTransformationWork {

    @Builder(builderMethodName = "esm2UiWorkParameter")
    @Getter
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
        /** Engine; defaults to {@code judo.transformation.mode} (ZETA when unset). */
        @Builder.Default
        TransformationMode transformationMode = TransformationMode.fromSystemProperty();
    }

    public Esm2UiWork(TransformationContext transformationContext) {
        super(transformationContext);
    }

    @Override
    public void execute() throws Exception {
        Optional<EsmModel> esmModel = getTransformationContext().getByClass(EsmModel.class);
        esmModel.orElseThrow(() -> new IllegalArgumentException("ESM Model does not found in transformation context"));

        UiModel uiModel = getTransformationContext().getByClass(UiModel.class)
                .orElseGet(() -> buildUiModel().name(esmModel.get().getName()).build());
        getTransformationContext().put(uiModel);

        Esm2UiWorkParameter workParam = getTransformationContext().getByClass(Esm2UiWorkParameter.class)
                .orElseGet(() -> Esm2UiWorkParameter.esm2UiWorkParameter().build());
        TransformationMode mode = workParam.transformationMode;

        switch (mode) {
            case ZETA:
                new Esm2UiZetaTransformation().execute(esmModel.get(), uiModel,
                        workParam.applicationType, workParam.applicationColumns, workParam.parallel);
                break;
            case ETL:
                Esm2UiEtlEngine engine = EtlEngineRegistry.require(Esm2UiEtlEngine.class, Esm2UiEtlEngine.ARTIFACT_COORDINATES);
                Logger contextLog = getTransformationContext().getByClass(Logger.class).orElse(null);
                if (workParam.log != null || contextLog != null) {
                    engine.execute(esmModel.get(), uiModel, workParam.log != null ? workParam.log : contextLog, workParam);
                } else {
                    try (BufferedSlf4jLogger bufferedLog = new BufferedSlf4jLogger(log)) {
                        engine.execute(esmModel.get(), uiModel, bufferedLog, workParam);
                    }
                }
                break;
            default:
                throw new IllegalArgumentException("Unsupported transformation mode for esm2ui: " + mode
                        + " (use ZETA or ETL)");
        }
    }
}
