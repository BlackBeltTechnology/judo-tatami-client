package hu.blackbelt.judo.tatami.esm2ui;

import hu.blackbelt.judo.tatami.core.workflow.work.AbstractTransformationWork;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import lombok.Builder;
import lombok.extern.slf4j.Slf4j;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;

import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.LoadArguments.esmLoadArgumentsBuilder;
import static hu.blackbelt.judo.meta.ui.runtime.UiModel.SaveArguments.uiSaveArgumentsBuilder;
import static hu.blackbelt.judo.tatami.esm2ui.Esm2Ui.calculateEsm2UiTransformationScriptURI;
import static hu.blackbelt.judo.tatami.esm2ui.Esm2Ui.executeEsm2UiTransformation;
import static hu.blackbelt.judo.meta.ui.runtime.UiModel.buildUiModel;

import java.io.File;
import java.net.URI;
import java.util.Optional;

@Slf4j
public class Esm2UiWork extends AbstractTransformationWork {

    @Builder(builderMethodName = "esm2UiWorkParameter")
    public static final class Esm2UiWorkParameter {
        @Builder.Default
        String applicationType = "default";

        @Builder.Default
        Integer applicationColumns = 12;

        @Builder.Default
        Boolean allRowActions = false;

        @Builder.Default
        Log log = new Slf4jLog(Esm2UiWork.log);

        @Builder.Default
        Boolean createTrace = true;

        @Builder.Default
        Boolean parallel = true;

        @Builder.Default
        LayoutTypeResolver layoutTypeResolver = LayoutDefaults.defaultLayouts();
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
                validateEsm( getTransformationContext().getByClass(Log.class).orElseGet(() ->
                    new Slf4jLog(log)), esmModel.get(), validationScriptUri)));
         */

        UiModel uiModel = getTransformationContext().getByClass(UiModel.class)
                .orElseGet(() -> buildUiModel().name(esmModel.get().getName()).build());
        getTransformationContext().put(uiModel);

        Esm2UiWorkParameter workParam = getTransformationContext().getByClass(Esm2UiWorkParameter.class)
                .orElseGet(() -> Esm2UiWork.Esm2UiWorkParameter.esm2UiWorkParameter().build());

        Esm2UiTransformationTrace esm2UiTransformationTrace = executeEsm2UiTransformation(Esm2Ui.Esm2UiParameter.esm2UiParameter()
                .esmModel(esmModel.get())
                .uiModel(uiModel)
                .applicationType(workParam.applicationType)
                .applicationColumns(workParam.applicationColumns)
                .allRowActions(workParam.allRowActions)
                .log(workParam.log)
                .scriptDir(transformationScriptRoot)
                .createTrace(workParam.createTrace)
                .parallel(workParam.parallel)
                .layoutTypeResolver(workParam.layoutTypeResolver)
                .build());

        getTransformationContext().put(esm2UiTransformationTrace);
    }
}
