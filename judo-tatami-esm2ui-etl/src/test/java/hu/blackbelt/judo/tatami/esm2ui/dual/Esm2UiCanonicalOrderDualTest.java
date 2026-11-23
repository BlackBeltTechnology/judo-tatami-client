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

import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.Container;
import hu.blackbelt.judo.meta.ui.NavigationController;
import hu.blackbelt.judo.meta.ui.NavigationItem;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import hu.blackbelt.judo.meta.ui.runtime.UiUtils;
import hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiZetaTransformation;
import hu.blackbelt.model.northwind.esm.NorthwindEsmModel;
import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.buildEsmModel;
import static hu.blackbelt.judo.meta.ui.runtime.UiModel.buildUiModel;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * DUAL tests for the canonical order of {@code Container.children}, {@code NavigationController.items} and
 * {@code NavigationItem.items} (change {@code zeta-esm2ui-canonical-order}, TP-1 .. TP-6).
 *
 * <p>{@code ModelComparator} ignores list order, so every test also compares the ordered lists by XMI id
 * ({@link OrderedUiLists#assertSameOrder}) and checks the modelled order explicitly where the model fixes it.</p>
 */
@Tag("dual")
@Tag("order")
class Esm2UiCanonicalOrderDualTest extends AbstractDualTest {

    /** Structural ETL/Zeta differences present on Northwind before this change (operation page dataElement). */
    private static final List<String> KNOWN_NORTHWIND_STRUCTURAL_DIFFERENCES = List.of(
            "pages[PageDefinition:services::OrderInfo::OrderInfoView::changeShipment::Input::Form].dataElement: null vs OperationParameterType:input",
            "pages[PageDefinition:services::OrderInfo::OrderInfoView::changeShipment::Output::View].dataElement: null vs OperationParameterType:output");

    /** XMI id differences on Northwind after this change (554 before: the link action ids now match ETL). */
    private static final int MAX_KNOWN_NORTHWIND_XMI_ID_DIFFERENCES = 539;

    @Test
    @DisplayName("TP-1: mixed widget kinds keep the modelled order")
    void tp01_mixedWidgetOrder(TestInfo testInfo) throws Exception {
        try (OrderedUiLists.LogCapture log = new OrderedUiLists.LogCapture()) {
            DualResult result = runDual(OrderModelBuilders.mixedWidgetOrder(), testInfo);
            assertTrue(OrderedUiLists.assertSameOrder(result) > 0, "no list with two or more members: vacuous test");
            assertModelledOrder(result, "SourceEntityView", List.of("name", "divider", "button", "targetRef"));
            log.assertNoCollisionAndNoAmbiguity();
        }
    }

    @Test
    @DisplayName("TP-2: nested containers keep the order at every level")
    void tp02_nestedContainers(TestInfo testInfo) throws Exception {
        try (OrderedUiLists.LogCapture log = new OrderedUiLists.LogCapture()) {
            DualResult result = runDual(OrderModelBuilders.nestedContainers(), testInfo);
            assertTrue(OrderedUiLists.assertSameOrder(result) > 0, "no list with two or more members: vacuous test");
            assertModelledOrder(result, "NestedEntityView", List.of("c", "tabBar", "a"));
            assertModelledOrder(result, "tabOne", List.of("b", "inner", "e"));
            assertModelledOrder(result, "inner", List.of("d", "innerDivider", "f"));
            assertModelledOrder(result, "tabTwo", List.of("tabTwoDivider", "g", "h"));
            log.assertNoCollisionAndNoAmbiguity();
        }
    }

    @Test
    @DisplayName("TP-3: empty and single-child containers")
    void tp03_emptyAndSingleChild(TestInfo testInfo) throws Exception {
        try (OrderedUiLists.LogCapture log = new OrderedUiLists.LogCapture()) {
            DualResult result = runDual(OrderModelBuilders.emptyAndSingleChildContainers(), testInfo);
            OrderedUiLists.assertSameOrder(result);
            for (var ui : List.of(result.zetaUiModel(), result.etlUiModel())) {
                assertEquals(List.of(), OrderedUiLists.childNames(ui, "emptyGroup"));
                assertEquals(List.of("name"), OrderedUiLists.childNames(ui, "singleGroup"));
                assertEquals(List.of("singleGroup", "emptyGroup", "other"),
                        OrderedUiLists.childNames(ui, "BoundaryEntityView"));
            }
            log.assertNoCollisionAndNoAmbiguity();
        }
    }

    @Test
    @DisplayName("TP-4: synthesized (position 0) siblings stay first, relative order as in ETL")
    void tp04_synthesizedSiblings(TestInfo testInfo) throws Exception {
        try (OrderedUiLists.LogCapture log = new OrderedUiLists.LogCapture()) {
            DualResult result = runDual(OrderModelBuilders.synthesizedSiblings(), testInfo);
            assertTrue(OrderedUiLists.assertSameOrder(result) > 0, "no list with two or more members: vacuous test");
            log.assertNoCollisionAndNoAmbiguity();
        }
    }

    /** Names of the children of the container named {@code owner}, restricted to the expected names, in order. */
    private static void assertModelledOrder(DualResult result, String owner, List<String> expected) {
        for (var ui : List.of(result.zetaUiModel(), result.etlUiModel())) {
            List<String> names = OrderedUiLists.childNames(ui, owner);
            List<String> modelled = names.stream().filter(expected::contains).toList();
            assertEquals(expected, modelled, "children of " + owner + " in " + names);
        }
    }

    @Test
    @DisplayName("TP-6: navigation items and group items follow the menu order")
    void tp06_navigationOrder(TestInfo testInfo) throws Exception {
        try (OrderedUiLists.LogCapture log = new OrderedUiLists.LogCapture()) {
            DualResult result = runDual(OrderModelBuilders.navigation(), testInfo);
            assertTrue(OrderedUiLists.assertSameOrder(result) > 0, "no list with two or more members: vacuous test");
            Map<String, List<String>> expected = Map.of("actor::NavigationController",
                    List.of("M0", "Group", "M2", "Group/G0", "Group/G1"));
            assertEquals(expected, OrderedUiLists.navigationLabels(result.etlUiModel()));
            assertEquals(expected, OrderedUiLists.navigationLabels(result.zetaUiModel()));
            log.assertNoCollisionAndNoAmbiguity();
        }
    }

    @Test
    @DisplayName("TP-7: two actors, each application ordered like ETL")
    void tp07_multipleActorsOrderedLikeEtl(TestInfo testInfo) throws Exception {
        try (OrderedUiLists.LogCapture log = new OrderedUiLists.LogCapture()) {
            DualResult result = runDual(OrderModelBuilders.twoActors(), testInfo);
            assertTrue(OrderedUiLists.assertSameOrder(result) > 0, "no list with two or more members: vacuous test");
            List<String> expected = List.of("M0", "Group", "M2", "Group/G0", "Group/G1");
            Map<String, List<String>> zeta = OrderedUiLists.navigationLabels(result.zetaUiModel());
            assertEquals(Map.of("alpha::NavigationController", expected, "beta::NavigationController", expected), zeta);
            assertEquals(zeta, OrderedUiLists.navigationLabels(result.etlUiModel()));
            log.assertNoCollisionAndNoAmbiguity();
        }
    }

    @Test
    @DisplayName("TP-7: the second actor's pass does not re-sort the first actor's application")
    void tp07_secondActorDoesNotTouchFirstActor() {
        Model model = OrderModelBuilders.twoActors();
        EsmModel esm = buildEsmModel().uri(URI.createURI("urn:tp07-esm")).build();
        esm.addContent(model);
        UiModel ui = buildUiModel().uri(URI.createURI("urn:tp07-ui")).name("tp07").build();
        Map<String, ActorType> actors = new LinkedHashMap<>();
        model.getElements().stream().filter(ActorType.class::isInstance).map(ActorType.class::cast)
                .forEach(a -> actors.put(a.getName(), a));

        Esm2UiZetaTransformation zeta = new Esm2UiZetaTransformation();
        EsmUtils esmUtils = new EsmUtils();
        UiUtils uiUtils = new UiUtils();
        zeta.executeForActorType(esm, ui, actors.get("alpha"), esmUtils, uiUtils, "default", 12, false);

        Application alpha = applicationOf(ui, "alpha");
        Map<String, List<String>> sortedAfterFirstPass = OrderedUiLists.orderedLists(ui, alpha);
        assertTrue(OrderedUiLists.sortableLists(sortedAfterFirstPass) > 0, "vacuous: no list to disturb");

        // Disturb the first application's lists: only a pass that wrongly re-sorts it can repair them.
        reverseOrderedLists(alpha);
        Map<String, List<String>> disturbed = OrderedUiLists.orderedLists(ui, alpha);
        assertNotEquals(sortedAfterFirstPass, disturbed, "the disturbance must change the lists");

        zeta.executeForActorType(esm, ui, actors.get("beta"), esmUtils, uiUtils, "default", 12, false);

        assertEquals(disturbed, OrderedUiLists.orderedLists(ui, applicationOf(ui, "alpha")),
                "the second actor's pass changed the first actor's lists");
        // and the second actor's own application got its canonical order
        Application beta = applicationOf(ui, "beta");
        assertEquals(List.of("M0", "Group", "M2", "Group/G0", "Group/G1"),
                OrderedUiLists.navigationLabels(ui).get("beta::NavigationController"));
        assertTrue(OrderedUiLists.sortableLists(OrderedUiLists.orderedLists(ui, beta)) > 0);
    }

    @Test
    @DisplayName("TP-8: Northwind - ordered lists equal ETL, no id collision, no ambiguous position")
    void tp08_northwindOrderedParity(TestInfo testInfo) throws Exception {
        try (OrderedUiLists.LogCapture log = new OrderedUiLists.LogCapture()) {
            DualResult result = runDualOn(NorthwindEsmModel.fullDemo(),
                    testInfo.getTestClass().map(Class::getSimpleName).orElse("DualTest") + ".tp08_northwind");
            assertTrue(OrderedUiLists.assertSameOrder(result) > 0, "no list with two or more members: vacuous test");
            log.assertNoCollisionAndNoAmbiguity();
            // Northwind is not id-clean against ETL on develop either (554 XMI id differences before this change, 2
            // structural ones): ratchet the known remainder so that a regression fails and a fix has to lower it.
            assertEquals(KNOWN_NORTHWIND_STRUCTURAL_DIFFERENCES,
                    result.comparison().getDifferenceList().stream().map(d -> d.describe()).sorted().toList(),
                    "structural ETL/Zeta differences on Northwind");
            assertTrue(result.xmiIdDifferences().size() <= MAX_KNOWN_NORTHWIND_XMI_ID_DIFFERENCES,
                    result.xmiIdDifferences().size() + " XMI id differences, known baseline "
                            + MAX_KNOWN_NORTHWIND_XMI_ID_DIFFERENCES + ": " + result.getSummary());
        }
    }

    private static Application applicationOf(UiModel ui, String actorName) {
        return ui.getResource().getContents().stream().filter(Application.class::isInstance)
                .map(Application.class::cast).filter(a -> a.getName().endsWith(actorName)).findFirst().orElseThrow();
    }

    private static void reverseOrderedLists(Application application) {
        List<EList<? extends EObject>> lists = new ArrayList<>();
        application.eAllContents().forEachRemaining(o -> {
            if (o instanceof Container c) {
                lists.add(c.getChildren());
            } else if (o instanceof NavigationController n) {
                lists.add(n.getItems());
            } else if (o instanceof NavigationItem i) {
                lists.add(i.getItems());
            }
        });
        for (EList<? extends EObject> list : lists) {
            @SuppressWarnings("unchecked")
            EList<EObject> typed = (EList<EObject>) list;
            List<EObject> copy = new ArrayList<>(typed);
            Collections.reverse(copy);
            typed.clear();
            typed.addAll(copy);
        }
    }
}
