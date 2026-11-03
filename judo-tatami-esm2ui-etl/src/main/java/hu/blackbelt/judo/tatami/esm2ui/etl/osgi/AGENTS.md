# judo-tatami-esm2ui-etl/src/main/java/hu/blackbelt/judo/tatami/esm2ui/etl/osgi
OSGi wiring of the ETL add-on.
| File | Purpose |
|---|---|
| `Esm2UiEtlEngineComponent.java` | DS `@Component(immediate = true)`; `activate(BundleContext)` resolves bundle entry `/tatami/esm2ui/transformations/ui/esmToUi.etl` to `.`, builds `Esm2UiEtlEngineImpl(scriptRoot)`, calls `EtlEngineRegistry.register(Esm2UiEtlEngine.class, engine)`; `deactivate()` unregisters. Makes engine visible to core bundle in Karaf. See change: split-etl-artifacts. |
