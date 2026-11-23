package hu.blackbelt.judo.tatami.esm2ui.zeta;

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
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.ui.ButtonGroup;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import hu.blackbelt.model.northwind.esm.NorthwindEsmModel;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.LoadArguments.esmLoadArgumentsBuilder;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.SaveArguments.esmSaveArgumentsBuilder;
import static hu.blackbelt.judo.meta.ui.runtime.UiModel.SaveArguments.uiSaveArgumentsBuilder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Zeta esm2ui output is byte-identical between runs (change {@code zeta-esm2ui-canonical-order}, TP-9 / TP-10).
 *
 * <p>The former run-to-run differences came from hash-ordered iteration over model objects (identity hashes), which
 * reproduces reliably only across JVM processes. The same serialized ESM model is therefore transformed in two
 * child JVMs ({@link #main}, mechanism as {@code Esm2PsmZetaDeterminismTest}) and the saved UI models are compared
 * byte by byte.</p>
 */
class Esm2UiZetaDeterministicOrderTest {

    private static final Path MODELS = Path.of("../../judo-tatami-tests/models");

    /** TP-9: Northwind (always) - two JVM runs give a byte-identical UI model. */
    @Test
    void northwindUiModelIsIdenticalAcrossJvms(@TempDir Path dir) throws Exception {
        Path esm = writeNorthwind(dir);
        assertIdenticalAcrossJvms(esm, dir);
    }

    /** TP-9: the Tatami test models (skipped when {@code judo-tatami-tests/models} is absent). */
    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"RelationTest", "CRUDActionsTest", "OperationParametersTest", "ActionGroupTest", "DebateTest"})
    void tatamiModelUiModelIsIdenticalAcrossJvms(String modelName, @TempDir Path dir) throws Exception {
        Path model = MODELS.resolve(modelName).resolve("model").resolve(modelName + ".model");
        Assumptions.assumeTrue(Files.isRegularFile(model), "model not present: " + model.toAbsolutePath());
        assertIdenticalAcrossJvms(model, dir);
    }

    /**
     * TP-10: operation forms referring to a form's transfer object put their call buttons into the form button
     * group in the same order in every run. The models contain forms referenced by several operations (e.g.
     * {@code View::MatterCreator::Form}, six referrer buttons); skipped when the models are absent.
     */
    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"ActionGroupTest", "OperationParametersTest"})
    void referrerOperationFormButtonsHaveTheSameOrderAcrossJvms(String modelName, @TempDir Path dir) throws Exception {
        Path model = MODELS.resolve(modelName).resolve("model").resolve(modelName + ".model");
        Assumptions.assumeTrue(Files.isRegularFile(model), "model not present: " + model.toAbsolutePath());
        transformInNewJvm(model, dir.resolve("ui-1.model"));
        transformInNewJvm(model, dir.resolve("ui-2.model"));
        List<String> groups1 = Files.readAllLines(dir.resolve("ui-1.model.buttons"), StandardCharsets.UTF_8);
        List<String> groups2 = Files.readAllLines(dir.resolve("ui-2.model.buttons"), StandardCharsets.UTF_8);
        assertTrue(groups1.stream().anyMatch(g -> g.contains("Form::PageActions=") && referrerButtons(g) >= 2),
                "vacuous: no form button group with two or more referrer operation buttons");
        assertEquals(groups1, groups2, "ButtonGroup button order differs between two JVM runs");
    }

    private static Path writeNorthwind(Path dir) throws Exception {
        ByteArrayOutputStream esmBytes = new ByteArrayOutputStream();
        // fullDemo() assigns fresh ids on each call: serialize once so every run sees the same input.
        NorthwindEsmModel.fullDemo().saveEsmModel(esmSaveArgumentsBuilder().validateModel(false).outputStream(esmBytes));
        return Files.write(dir.resolve("northwind-esm.model"), esmBytes.toByteArray());
    }

    private static void assertIdenticalAcrossJvms(Path esm, Path dir) throws Exception {
        String first = transformInNewJvm(esm, dir.resolve("ui-1.model"));
        String second = transformInNewJvm(esm, dir.resolve("ui-2.model"));
        assertTrue(first.equals(second), "UI model differs between two JVM runs on the same ESM input ("
                + first.lines().count() + " lines)");
    }

    private static String transformInNewJvm(Path esm, Path ui) throws Exception {
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        Process process = new ProcessBuilder(java, "-Xmx4g", "-cp", System.getProperty("java.class.path"),
                Esm2UiZetaDeterministicOrderTest.class.getName(), esm.toString(), ui.toString())
                .redirectErrorStream(true)
                .redirectOutput(ui.resolveSibling(ui.getFileName() + ".log").toFile())
                .start();
        assertTrue(process.waitFor(10, TimeUnit.MINUTES), "transformation JVM timed out");
        assertEquals(0, process.exitValue(), "transformation JVM failed, see " + ui + ".log");
        return Files.readString(ui, StandardCharsets.UTF_8);
    }

    /** Number of operation call buttons of a {@code name=[b1, b2, ..]} line written by {@link #main}. */
    private static long referrerButtons(String line) {
        return line.lines().flatMap(l -> java.util.Arrays.stream(l.split(", ")))
                .filter(b -> b.endsWith("::OperationFormCallButton") || b.endsWith("::OperationFormCallButton]")).count();
    }

    /**
     * Forked-JVM entry point: {@code <esm-file> <ui-file>}. Transforms (sequential request), saves the UI model to
     * {@code <ui-file>} and writes the buttons of every form button group, in list order, to
     * {@code <ui-file>.buttons}.
     */
    public static void main(String[] args) throws Exception {
        EsmModel esm = EsmModel.loadEsmModel(esmLoadArgumentsBuilder()
                .inputStream(new ByteArrayInputStream(Files.readAllBytes(Path.of(args[0]))))
                .validateModel(false));
        UiModel ui = UiModel.buildUiModel().name("model").build();
        new Esm2UiZetaTransformation().execute(esm, ui, "DESKTOP", 12, false);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ui.saveUiModel(uiSaveArgumentsBuilder().validateModel(false).outputStream(out));
        Files.writeString(Path.of(args[1]), out.toString(StandardCharsets.UTF_8), StandardCharsets.UTF_8);

        List<String> lines = new ArrayList<>();
        ui.getResource().getAllContents().forEachRemaining(o -> {
            if (o instanceof ButtonGroup group) {
                List<String> buttons = new ArrayList<>();
                group.getButtons().forEach(b -> buttons.add(b.getName()));
                lines.add(group.getName() + "=" + buttons);
            }
        });
        Files.write(Path.of(args[1] + ".buttons"), lines, StandardCharsets.UTF_8);
    }
}
