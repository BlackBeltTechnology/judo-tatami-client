
package hu.blackbelt.judo.tatami.esm2ui;

import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import hu.blackbelt.judo.tatami.core.TransformationMode;
import hu.blackbelt.judo.tatami.core.etl.EtlEngineMissingException;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import hu.blackbelt.model.northwind.esm.NorthwindEsmModel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Core esm2ui without the {@code judo-tatami-esm2ui-etl} add-on: ETL fails naming the add-on, ZETA (the default) runs,
 * DUAL is rejected. See change: split-etl-artifacts.
 */
class Esm2UiWorkEtlMissingTest {

    private TransformationContext context(TransformationMode mode) throws Exception {
        TransformationContext context = new TransformationContext("northwind");
        context.put(NorthwindEsmModel.fullDemo());
        if (mode != null) {
            context.put(Esm2UiWork.Esm2UiWorkParameter.esm2UiWorkParameter().transformationMode(mode).build());
        }
        return context;
    }

    @Test
    void etlModeWithoutAddOnNamesArtifact() throws Exception {
        EtlEngineMissingException e = assertThrows(EtlEngineMissingException.class,
                () -> new Esm2UiWork(context(TransformationMode.ETL)).execute());
        assertTrue(e.getMessage().contains(Esm2UiEtlEngine.ARTIFACT_COORDINATES), e.getMessage());
    }

    @Test
    void defaultModeRunsZetaWithoutAddOn() throws Exception {
        TransformationContext context = context(null);
        new Esm2UiWork(context).execute();
        UiModel uiModel = context.getByClass(UiModel.class).orElseThrow();
        assertFalse(uiModel.getResource().getContents().isEmpty(), "Zeta produced no UI content");
    }

    @Test
    void dualModeIsRejected() throws Exception {
        assertThrows(IllegalArgumentException.class, () -> new Esm2UiWork(context(TransformationMode.DUAL)).execute());
    }
}
