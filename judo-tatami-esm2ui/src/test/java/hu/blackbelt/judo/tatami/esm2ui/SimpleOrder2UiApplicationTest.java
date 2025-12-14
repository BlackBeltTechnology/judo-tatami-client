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

import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.NavigationController;
import hu.blackbelt.judo.meta.ui.data.OperationType;
import hu.blackbelt.judo.meta.ui.data.impl.ClassTypeImpl;
import hu.blackbelt.judo.tatami.client.utils.TransformationMode;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.*;

import static hu.blackbelt.judo.meta.ui.data.OperationTargetBehaviourType.VALIDATE_INPUT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SimpleOrder2UiApplicationTest extends AbstractModelTest {
	@Override
	public String getModelName() {
		return "Model";
	}
	
    @ParameterizedTest(name = "{0}")
    @MethodSource("etlOnly")  // TODO: Change to transformationModes when ZETA is fully implemented
    void testSimpleOrderApplication(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);
        esmModel.addContent(SimpleOrderModel.createSimpleOrderModel());

        transform();

        final Optional<Application> application = allUi(Application.class)
                .findAny();
        assertTrue(application.isPresent());

        final Optional<NavigationController> navigationController = allUi(NavigationController.class)
                .findAny();
        assertTrue(navigationController.isPresent());
        assertEquals(navigationController.get(), application.get().getNavigationController());
        
        var cls = application.get().getDataElements().stream().filter(d -> d.getName().equals("Deliverer")).findFirst().orElseThrow();
        OperationType asd = ((ClassTypeImpl) cls).getOperations().stream().filter(o -> o.getName().equals("registerReturn")).findFirst().orElseThrow();
        var behaviors = asd.getInput().getBehaviours();
        
        assertEquals(1, behaviors.size());
        assertEquals(VALIDATE_INPUT, behaviors.get(0));
    }
}
