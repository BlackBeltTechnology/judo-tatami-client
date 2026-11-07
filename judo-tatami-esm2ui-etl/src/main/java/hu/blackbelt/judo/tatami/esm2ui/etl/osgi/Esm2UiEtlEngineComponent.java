package hu.blackbelt.judo.tatami.esm2ui.etl.osgi;

import hu.blackbelt.judo.tatami.core.etl.EtlEngineRegistry;
import hu.blackbelt.judo.tatami.esm2ui.Esm2UiEtlEngine;
import hu.blackbelt.judo.tatami.esm2ui.etl.Esm2UiEtlEngineImpl;
import org.osgi.framework.BundleContext;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;

/**
 * Registers the ETL {@link Esm2UiEtlEngine} in the {@link EtlEngineRegistry} while this bundle is active. The script root
 * is the bundle entry the former Esm2UiTransformationService used. See change: split-etl-artifacts.
 */
@Component(immediate = true, service = Esm2UiEtlEngineComponent.class)
public class Esm2UiEtlEngineComponent {

    private Esm2UiEtlEngine engine;

    @Activate
    public void activate(BundleContext bundleContext) throws Exception {
        java.net.URI scriptRoot = bundleContext.getBundle()
                .getEntry("/tatami/esm2ui/transformations/ui/esmToUi.etl")
                .toURI()
                .resolve(".");
        engine = new Esm2UiEtlEngineImpl(scriptRoot);
        EtlEngineRegistry.register(Esm2UiEtlEngine.class, engine);
    }

    @Deactivate
    public void deactivate() {
        EtlEngineRegistry.unregister(Esm2UiEtlEngine.class, engine);
    }
}
