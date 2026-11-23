package hu.blackbelt.judo.tatami.esm2ui.dual;

/*-
 * #%L
 * Judo :: Tatami :: Esm2Ui
 * %%
 * Copyright (C) 2018 - 2025 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import hu.blackbelt.judo.tatami.test.util.ModelComparator;
import org.eclipse.emf.common.util.URI;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.FileInputStream;
import java.nio.file.Path;

import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.LoadArguments.esmLoadArgumentsBuilder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * TP-16 of {@code zeta-esm2ui-canonical-order}: the real Tatami test models transformed by ETL and Zeta have equal
 * ordered {@code children} / {@code items} lists, a clean {@code ModelComparator} result (as
 * {@code Esm2UiCorrectnessTest}), no {@code XMI ID COLLISION DETECTED} and no {@code Ambiguous canonical position}.
 * Skipped when {@code runtime/judo-tatami-tests/models} is absent.
 */
@Tag("dual")
@Tag("order")
class Esm2UiTatamiModelsOrderTest extends AbstractDualTest {

    private static final Path MODELS = Path.of("../../judo-tatami-tests/models");

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"RelationTest", "CRUDActionsTest", "OperationParametersTest", "ActionGroupTest", "DebateTest"})
    void orderedListsEqualEtl(String modelName) throws Exception {
        Path file = MODELS.resolve(modelName).resolve("model").resolve(modelName + ".model");
        Assumptions.assumeTrue(file.toFile().isFile(), "model not present: " + file.toAbsolutePath());

        try (OrderedUiLists.LogCapture log = new OrderedUiLists.LogCapture();
             FileInputStream in = new FileInputStream(file.toFile())) {
            EsmModel esm = EsmModel.loadEsmModel(esmLoadArgumentsBuilder()
                    .uri(URI.createURI("urn:" + modelName + "-esm.model"))
                    .inputStream(in)
                    .validateModel(false));
            DualResult result = runDualOn(esm, "Esm2UiTatamiModelsOrderTest." + modelName);

            assertTrue(OrderedUiLists.assertSameOrder(result) > 0, "no list with two or more members: vacuous test");

            Application etlApp = application(result.etlUiModel());
            Application zetaApp = application(result.zetaUiModel());
            ModelComparator.ComparisonResult comparison =
                    ModelComparator.compare(etlApp, zetaApp, ModelComparator.getConfiguredMode());
            assertEquals(0, comparison.getDifferenceList().size(), comparison.getSummary());

            log.assertNoCollisionAndNoAmbiguity();
        }
    }

    private static Application application(UiModel ui) {
        Application application = ui.getResource().getContents().stream().filter(Application.class::isInstance)
                .map(Application.class::cast).findFirst().orElse(null);
        assertNotNull(application, "no Application root");
        return application;
    }
}
