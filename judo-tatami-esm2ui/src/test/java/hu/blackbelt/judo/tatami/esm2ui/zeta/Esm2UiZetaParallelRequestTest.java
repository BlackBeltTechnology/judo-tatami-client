package hu.blackbelt.judo.tatami.esm2ui.zeta;

/*-
 * #%L
 * JUDO Tatami ESM to UI transformation
 * %%
 * Copyright (C) 2018 - 2026 BlackBelt Technology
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
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import hu.blackbelt.model.northwind.esm.NorthwindEsmModel;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.LoadArguments.esmLoadArgumentsBuilder;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.SaveArguments.esmSaveArgumentsBuilder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * A parallel esm2ui request must produce the sequential result: the parallel rule path corrupted EMF lists on
 * rackinspect (random IndexOutOfBounds / ClassCast, thousands of stray roots), so esm2ui runs sequentially.
 * See change: split-etl-artifacts.
 */
class Esm2UiZetaParallelRequestTest {

    @Test
    void parallelRequestRunsSequentially() {
        assertFalse(Esm2UiZetaTransformation.effectiveParallel(true));
        assertFalse(Esm2UiZetaTransformation.effectiveParallel(false));
    }

    /**
     * Northwind is below the size where the race shows; run it always for coverage. The race reproduces on
     * rackinspect (sibling checkout, skipped when absent — same convention as FullPipelineComparisonTest).
     */
    @Test
    void parallelRequestGivesTheSequentialResultOnNorthwind() throws Exception {
        ByteArrayOutputStream esmBytes = new ByteArrayOutputStream();
        // fullDemo() assigns fresh ids on each call: serialize once so every run sees the same input.
        NorthwindEsmModel.fullDemo().saveEsmModel(esmSaveArgumentsBuilder().validateModel(false).outputStream(esmBytes));
        assertParallelRequestMatchesSequential(esmBytes.toByteArray());
    }

    @Test
    void parallelRequestGivesTheSequentialResultOnRackinspect() throws Exception {
        File model = new File("../../../../rackinspect/model/rackinspect.model");
        Assumptions.assumeTrue(model.isFile(), "rackinspect sibling checkout not present");
        assertParallelRequestMatchesSequential(Files.readAllBytes(model.toPath()));
    }

    private static void assertParallelRequestMatchesSequential(byte[] input) throws Exception {
        List<String> sequential = transform(input, false);
        for (int i = 0; i < 3; i++) {
            assertEquals(sequential, transform(input, true), "parallel request run " + i);
        }
    }

    /**
     * Number of roots, then every element (class + XMI id) in document order, so the order of the containment lists
     * is compared as well. XMI ids are deterministic (Esm2UiZetaDeterministicIdTest), the order of the children and
     * navigation items is canonical (Esm2UiCanonicalOrder). See change: zeta-esm2ui-canonical-order.
     */
    private static List<String> transform(byte[] input, boolean parallel) throws Exception {
        EsmModel esm = EsmModel.loadEsmModel(esmLoadArgumentsBuilder().inputStream(new ByteArrayInputStream(input)));
        UiModel ui = UiModel.buildUiModel().name("model").build();
        new Esm2UiZetaTransformation().execute(esm, ui, "DESKTOP", 12, parallel);
        Resource resource = ui.getResource();
        List<String> elements = new ArrayList<>();
        elements.add("roots=" + resource.getContents().size());
        for (var it = resource.getAllContents(); it.hasNext(); ) {
            EObject o = it.next();
            elements.add(o.eClass().getName() + ":" + resource.getURIFragment(o));
        }
        return elements;
    }
}
