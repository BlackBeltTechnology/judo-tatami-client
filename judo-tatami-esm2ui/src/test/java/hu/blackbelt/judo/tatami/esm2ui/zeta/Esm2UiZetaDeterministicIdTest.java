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
import org.eclipse.emf.ecore.resource.Resource;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.nio.file.Files;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;

import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.LoadArguments.esmLoadArgumentsBuilder;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.SaveArguments.esmSaveArgumentsBuilder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * esm2ui XMI ids are deterministic. Discriminators built from a UI target's id (e.g. CloneAttributeType /
 * OperationOutputParameterType discriminated by the owner ClassType) read the resource id while that ClassType
 * was still staged, i.e. its temporary EMF UUID, so ids changed on every run (16 on rackinspect). Fixed by
 * {@code IdExtensions.getTargetId(ctx, element)} (pending deterministic id first). See change: jng-6266-zeta-port.
 */
class Esm2UiZetaDeterministicIdTest {

    /** A discriminator that is a bare EMF UUID (22 chars, base64url), never a model-derived id. */
    private static final Pattern UUID_DISCRIMINATOR = Pattern.compile("\\(discriminator/_[A-Za-z0-9_-]{22}\\)");

    @Test
    void idsAreDeterministicOnNorthwind() throws Exception {
        ByteArrayOutputStream esmBytes = new ByteArrayOutputStream();
        // fullDemo() assigns fresh ids on each call: serialize once so every run sees the same input.
        NorthwindEsmModel.fullDemo().saveEsmModel(esmSaveArgumentsBuilder().validateModel(false).outputStream(esmBytes));
        assertDeterministic(esmBytes.toByteArray());
    }

    @Test
    void idsAreDeterministicOnRackinspect() throws Exception {
        File model = new File("../../../../rackinspect/model/rackinspect.model");
        Assumptions.assumeTrue(model.isFile(), "rackinspect sibling checkout not present");
        assertDeterministic(Files.readAllBytes(model.toPath()));
    }

    private static void assertDeterministic(byte[] input) throws Exception {
        Set<String> first = ids(input);
        List<String> uuidDiscriminated = first.stream().filter(id -> UUID_DISCRIMINATOR.matcher(id).find()).toList();
        assertTrue(uuidDiscriminated.isEmpty(), "ids discriminated by a temporary UUID: " + uuidDiscriminated);
        assertEquals(first, ids(input), "XMI ids of a second run");
    }

    private static Set<String> ids(byte[] input) throws Exception {
        EsmModel esm = EsmModel.loadEsmModel(esmLoadArgumentsBuilder().inputStream(new ByteArrayInputStream(input)));
        UiModel ui = UiModel.buildUiModel().name("model").build();
        new Esm2UiZetaTransformation().execute(esm, ui, "DESKTOP", 12, false);
        Resource resource = ui.getResource();
        Set<String> ids = new TreeSet<>();
        resource.getAllContents().forEachRemaining(o -> ids.add(resource.getURIFragment(o)));
        return ids;
    }
}
