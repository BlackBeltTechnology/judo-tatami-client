package hu.blackbelt.judo.tatami.esm2ui.osgi;

import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import hu.blackbelt.judo.tatami.esm2ui.Esm2UiWork;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.URI;
import org.osgi.framework.BundleContext;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.slf4j.Logger;

/**
 * Karaf ESM to UI service. Delegates to {@link Esm2UiWork}: Zeta by default ({@code judo.transformation.mode}); ETL needs
 * the {@code judo-tatami-esm2ui-etl} bundle. See change: split-etl-artifacts.
 */
@Component(immediate = true, service = Esm2UiTransformationService.class)
@Slf4j
public class Esm2UiTransformationService {

    BundleContext bundleContext;

    @Activate
    public void activate(BundleContext bundleContext) {
        this.bundleContext = bundleContext;
    }

    public UiModel install(EsmModel esmModel, String applicationType, Integer applicationColumns) throws Exception {
        UiModel uiModel = UiModel.buildUiModel()
                .name(esmModel.getName())
                .version(esmModel.getVersion())
                .uri(URI.createURI("ui:" + esmModel.getName() + ".model"))
                .build();

        TransformationContext context = new TransformationContext(esmModel.getName());
        context.put(esmModel);
        context.put(uiModel);
        context.put(Logger.class, log);
        context.put(Esm2UiWork.Esm2UiWorkParameter.esm2UiWorkParameter()
                .applicationType(applicationType)
                .applicationColumns(applicationColumns)
                .build());
        new Esm2UiWork(context).execute();
        return uiModel;
    }

    public void uninstall(EsmModel esmModel) {
    }
}
