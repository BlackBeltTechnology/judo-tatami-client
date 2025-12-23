package hu.blackbelt.judo.tatami.esm2ui;

/*-
 * #%L
 * Judo :: Tatami :: Esm2Ui
 * %%
 * Copyright (C) 2018 - 2023 BlackBelt Technology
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

import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.ui.ActionButton;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;
import hu.blackbelt.judo.meta.esm.ui.util.builder.ActionButtonBuilder;
import hu.blackbelt.judo.meta.ui.Button;
import hu.blackbelt.judo.tatami.client.utils.TransformationMode;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.*;

import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.*;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newActionButtonBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newTransferObjectViewBuilder;
import static org.junit.jupiter.api.Assertions.*;

public class Esm2UiLabelTest extends AbstractModelTest {
	@Override
	public String getModelName() {
		return "Model";
	}

    @ParameterizedTest(name = "{0}")
    @MethodSource("etlOnly")  // TODO: Change to transformationModes when ZETA ActionButton is fully implemented
    void testOnlyLabel(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);

        setUpEsmModel("buttonName", "Árvíztűrő, tükörfúrógép", null);

        transform();

        final Optional<Button> button = allUi(Button.class).findAny();

        assertTrue(button.isPresent());
        assertEquals("Árvíztűrő, tükörfúrógép", button.get().getLabel());
        assertNull(button.get().getIcon());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("etlOnly")  // TODO: Change to transformationModes when ZETA ActionButton is fully implemented
    void testOnlyIcon(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);

        setUpEsmModel("test_someField1", null, "some-icon");

        transform();

        final Optional<Button> button = allUi(Button.class).findAny();

        assertTrue(button.isPresent());
        assertNull(button.get().getLabel());
        assertEquals("some-icon", button.get().getIcon().getIconName());
    }

    private void setUpEsmModel(String name, String label, String iconName) {
        ActorType actor = newActorTypeBuilder()
                .withName("Actor")
                .withRealm("sandbox")
                .build();
        EntityType e1 = newEntityTypeBuilder()
                .withName("Entity1")
                .build();
        Access access1 = newAccessBuilder().withName("e1")
                .withTarget(e1)
                .build();
        useActorType(actor).withAccesses(access1).build();
        useEntityType(e1).withMapping(newMappingBuilder().withTarget(e1).build()).build();

        final Model model = newModelBuilder().withName(getModelName())
                .withElements(actor, e1).build();

        ActionButtonBuilder builder = newActionButtonBuilder();
        builder.withName(name);

        if (label != null) {
            builder.withLabel(label);
        }

        if (iconName != null) {
            builder.withIconName(iconName);
        }

        ActionButton button = builder.build();

        TransferObjectView view1 = newTransferObjectViewBuilder()
                .withName("VIEW")
                .withLabel(e1.getName())
                .withComponents(button)
                .build();

        useEntityType(e1).withView(view1).build();

        esmModel.addContent(model);
    }
}
