package hu.blackbelt.judo.tatami.client.workflow;

import hu.blackbelt.judo.tatami.core.workflow.work.AbstractTransformationWork;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;

import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.impl.StringBuilderLogger;
import hu.blackbelt.judo.meta.ui.runtime.UiEpsilonValidator;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;

@Slf4j
public class UiValidationWork extends AbstractTransformationWork {

    public UiValidationWork(TransformationContext transformationContext) {
        super(transformationContext);
    }

    @Override
    public void execute() throws Exception {
        Optional<UiModel> uiModel = getTransformationContext().getByClass(UiModel.class);
        uiModel.orElseThrow(() -> new IllegalArgumentException("UI Model does not found in transformation context"));

        try (final Log logger = new StringBuilderLogger(log)) {
            UiEpsilonValidator.validateUi(logger, uiModel.get(), UiEpsilonValidator.calculateUiValidationScriptURI());
        }
    }
}