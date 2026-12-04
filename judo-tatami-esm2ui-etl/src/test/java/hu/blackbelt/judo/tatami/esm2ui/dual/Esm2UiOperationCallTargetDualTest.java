package hu.blackbelt.judo.tatami.esm2ui.dual;

/*-
 * #%L
 * Judo :: Tatami :: Esm2Ui
 * %%
 * Copyright (C) 2018 - 2026 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.ui.Action;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.OpenOperationInputFormActionDefinition;
import hu.blackbelt.judo.meta.ui.OpenOperationInputSelectorActionDefinition;
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import hu.blackbelt.judo.tatami.core.TransformationMode;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.model.northwind.esm.NorthwindEsmModel;
import org.eclipse.emf.common.util.URI;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.LoadArguments.esmLoadArgumentsBuilder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Regression tests of {@code adopt-yaml-pipeline} D9 (JNG-6460): the JNG-6004 "recursive outputs" rule
 * ({@code operationFormOutput.etl} / {@code OperationFormOutputTransformations}) lets an output page's operation-call
 * action target the output page itself only when the called operation has no input parameter. An input-form (or
 * input-selector) call action never targets its containing page.
 * <ul>
 *   <li>TP-30: Northwind, the inherited {@code changeShipment} call copy on the InternationalOrderInfo output page
 *       targets the changeShipment input page, ETL and Zeta equal.</li>
 *   <li>TP-31: ActionGroupTest (checked-in fixture), the parameterless {@code hateGod} call keeps its self-target.</li>
 *   <li>TP-32: the judo-tatami-tests models keep every output-page call target of the golden captured before the
 *       fix (skipped when {@code runtime/judo-tatami-tests/models} is absent).</li>
 * </ul>
 */
@Tag("dual")
class Esm2UiOperationCallTargetDualTest extends AbstractDualTest {

    private static final String FIXTURES = "esm2ui-call-targets/";
    private static final Path TATAMI_MODELS = Path.of("../../judo-tatami-tests/models");
    /** Capture switch for the TP-32 golden (run once on the pre-fix code): {@code -Desm2ui.captureCallTargetGolden=true}. */
    private static final boolean CAPTURE_GOLDEN = Boolean.getBoolean("esm2ui.captureCallTargetGolden");
    private static final Path GOLDEN_DIR = Path.of("src/test/resources/" + FIXTURES + "golden");
    private static final String NULL_TARGET = "<null>";

    private static final String CHANGE_SHIPMENT_FORM = "_sRFjSvKfEeqHK7TZJcAcOA";
    private static final String INTERNATIONAL_ORDER_INFO_CHANGE_SHIPMENT_FORM = "_bkO1JzSTEeuqJdxygIlDEw";

    @Test
    @DisplayName("TP-30: Northwind inherited input-form call targets the input page, never its container (ETL+Zeta)")
    void tp30_northwindInheritedInputFormCallTarget() throws Exception {
        DualResult result = runDualOn(NorthwindEsmModel.fullDemo(),
                "Esm2UiOperationCallTargetDualTest.tp30_northwind");

        Map<String, String> etl = outputPageCallTargets(result.etlUiModel());
        Map<String, String> zeta = outputPageCallTargets(result.zetaUiModel());

        Map<String, List<String>> selfTargets = new TreeMap<>(Map.of(
                "ETL", inputActionsTargetingContainer(result.etlUiModel()),
                "ZETA", inputActionsTargetingContainer(result.zetaUiModel())));
        assertEquals(Map.of("ETL", List.of(), "ZETA", List.of()), selfTargets,
                "input-form / input-selector call actions targeting their containing page, per engine");

        for (String actor : List.of("InternalUser", "AuthInternalUser")) {
            String action = actor + "/(esm/" + CHANGE_SHIPMENT_FORM + ")/OperationFormCallAction/(discriminator/"
                    + actor + "/(esm/" + INTERNATIONAL_ORDER_INFO_CHANGE_SHIPMENT_FORM + ")/OperationOutputPageDefinition)";
            String inputPage = actor + "/(esm/" + CHANGE_SHIPMENT_FORM + ")/OperationUnmappedInputPageDefinition";
            assertEquals(inputPage, etl.get(action), "ETL target of " + action);
            assertEquals(inputPage, zeta.get(action), "Zeta target of " + action);
        }

        assertEquals(etl, zeta, "output-page call targets differ between ETL and Zeta");
    }

    @Test
    @DisplayName("TP-31: ActionGroupTest parameterless hateGod call keeps its self-target (ETL+Zeta)")
    void tp31_parameterlessSelfTargetKept() throws Exception {
        EsmModel esm;
        try (InputStream in = getClass().getClassLoader().getResourceAsStream(FIXTURES + "ActionGroupTest-esm.model")) {
            assertNotNull(in, "fixture missing: " + FIXTURES + "ActionGroupTest-esm.model");
            esm = EsmModel.loadEsmModel(esmLoadArgumentsBuilder()
                    .uri(URI.createURI("urn:ActionGroupTest-esm.model"))
                    .inputStream(in)
                    .validateModel(false));
        }
        DualResult result = runDualOn(esm, "Esm2UiOperationCallTargetDualTest.tp31_actionGroupTest");

        // hateGod (_VgFRYF...) on the chooseTheMessiah (_ZggBoT...) output view; both operations have no input.
        String outputPage = "God/(esm/_ZggBoT0wEe-oxNmZsPxMmA)/OperationOutputPageDefinition";
        String hateGod = "God/(esm/_VgFRYFysEeylCdga_wJIBQ)/OperationFormCallAction/(discriminator/" + outputPage + ")";
        assertEquals(outputPage, outputPageCallTargets(result.etlUiModel()).get(hateGod), "ETL target of hateGod");
        assertEquals(outputPage, outputPageCallTargets(result.zetaUiModel()).get(hateGod), "Zeta target of hateGod");
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"ActionGroupTest", "ApplicationSelectionTest", "CRUDActionsTest", "CardsAndLabelsTest",
            "DebateTest", "OperationParametersTest", "RelationTest", "Sandbox", "SimpleOrderManagement"})
    @DisplayName("TP-32: judo-tatami-tests models keep every golden output-page call target (Zeta)")
    void tp32_blastRadius(String modelName) throws Exception {
        Path file = TATAMI_MODELS.resolve(modelName).resolve("model").resolve(modelName + ".model");
        Assumptions.assumeTrue(file.toFile().isFile(), "model not present: " + file.toAbsolutePath());

        EsmModel esm;
        try (InputStream in = Files.newInputStream(file)) {
            esm = EsmModel.loadEsmModel(esmLoadArgumentsBuilder()
                    .uri(URI.createURI("urn:" + modelName + "-esm.model"))
                    .inputStream(in)
                    .validateModel(false));
        }
        UiModel zeta = runEngineOn(esm, "Esm2UiOperationCallTargetDualTest.tp32_" + modelName, TransformationMode.ZETA);
        String actual = format(outputPageCallTargets(zeta));

        if (CAPTURE_GOLDEN) {
            Files.createDirectories(GOLDEN_DIR);
            Files.writeString(GOLDEN_DIR.resolve(modelName + ".txt"), actual, StandardCharsets.UTF_8);
        }
        String golden = readGolden(modelName);
        assertEquals(golden, actual, "output-page call targets of " + modelName + " differ from the golden");
    }

    /**
     * Action id → target page id (or {@value #NULL_TARGET}) of every {@code OperationFormCallAction} on an
     * {@code OperationOutputPageDefinition} page, over all applications of the UI model.
     */
    private static Map<String, String> outputPageCallTargets(UiModel ui) {
        Map<String, String> targets = new TreeMap<>();
        for (PageDefinition page : pages(ui)) {
            String pageId = IdExtensions.getId(page);
            if (pageId == null || !pageId.endsWith("/OperationOutputPageDefinition")) {
                continue;
            }
            for (Action action : page.getActions()) {
                String actionId = IdExtensions.getId(action);
                if (actionId != null && actionId.contains("/OperationFormCallAction/")) {
                    PageDefinition target = action.getTargetPageDefinition();
                    targets.put(actionId, target == null ? NULL_TARGET : IdExtensions.getId(target));
                }
            }
        }
        return targets;
    }

    /** Ids of input-form / input-selector call actions whose target is their own containing page. */
    private static List<String> inputActionsTargetingContainer(UiModel ui) {
        List<String> violations = new ArrayList<>();
        for (PageDefinition page : pages(ui)) {
            for (Action action : page.getActions()) {
                boolean inputAction = action.getActionDefinition() instanceof OpenOperationInputFormActionDefinition
                        || action.getActionDefinition() instanceof OpenOperationInputSelectorActionDefinition;
                if (inputAction && action.getTargetPageDefinition() == page) {
                    violations.add(IdExtensions.getId(action));
                }
            }
        }
        return violations;
    }

    /** Pages of every Application root (none for a model without an actor, e.g. Sandbox). */
    private static List<PageDefinition> pages(UiModel ui) {
        return ui.getResource().getContents().stream()
                .filter(Application.class::isInstance).map(Application.class::cast)
                .flatMap(a -> a.getPages().stream()).collect(Collectors.toList());
    }

    private static String format(Map<String, String> targets) {
        return targets.entrySet().stream().map(e -> e.getKey() + " -> " + e.getValue())
                .collect(Collectors.joining("\n", "", "\n"));
    }

    private String readGolden(String modelName) throws IOException {
        if (CAPTURE_GOLDEN) {
            return Files.readString(GOLDEN_DIR.resolve(modelName + ".txt"), StandardCharsets.UTF_8);
        }
        try (InputStream in = getClass().getClassLoader().getResourceAsStream(FIXTURES + "golden/" + modelName + ".txt")) {
            assertNotNull(in, "golden missing for " + modelName
                    + " (capture on the pre-fix code with -Desm2ui.captureCallTargetGolden=true)");
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
