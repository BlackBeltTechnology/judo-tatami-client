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

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.ui.Divider;
import hu.blackbelt.judo.meta.esm.ui.Group;
import hu.blackbelt.judo.meta.esm.ui.MenuItemAccess;
import hu.blackbelt.judo.meta.esm.ui.MenuItemGroup;
import hu.blackbelt.judo.meta.ui.Flex;
import hu.blackbelt.judo.meta.ui.NavigationController;
import hu.blackbelt.judo.meta.ui.NavigationItem;
import hu.blackbelt.judo.meta.ui.UiFactory;
import hu.blackbelt.judo.meta.ui.VisualElement;
import hu.blackbelt.judo.zeta.common.ExtensionMethodRegistry;
import hu.blackbelt.judo.zeta.common.ModelProvider;
import hu.blackbelt.judo.zeta.transformation.core.TransformationContext;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

import java.util.Collection;
import java.util.List;

import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.newActorTypeBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newDividerBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newGroupBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newMenuItemAccessBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newMenuItemGroupBuilder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link Esm2UiCanonicalOrder} on hand-built models and traces (change {@code zeta-esm2ui-canonical-order}, TP-5 and
 * the ambiguity / scoping rules of D2 and D3): a container fed from two ESM containers, an ambiguous target, lists of
 * a foreign context, navigation items and the synthesized (position 0) elements.
 *
 * <p>No ESM model reaches the first case through the rules (every child is added to the UI container of its own ESM
 * container), so the trace is filled by hand.</p>
 */
class Esm2UiCanonicalOrderTest {

    private static final String RULE = "TestRule";

    private final UiFactory ui = UiFactory.eINSTANCE;
    private ListAppender<ILoggingEvent> logs;
    private Logger logger;

    @BeforeEach
    void captureLog() {
        logger = (Logger) LoggerFactory.getLogger(Esm2UiCanonicalOrder.class);
        logs = new ListAppender<>();
        logs.start();
        logger.addAppender(logs);
        logger.setLevel(Level.WARN);
    }

    @AfterEach
    void releaseLog() {
        logger.detachAppender(logs);
        logs.stop();
    }

    private static TransformationContext context() {
        ModelProvider provider = new ModelProvider() {
            @Override
            public <T extends EObject> Collection<T> getAllContents(ResourceSet resourceSet, Class<T> type) {
                return List.of();
            }
        };
        return new TransformationContext(provider, new ResourceSetImpl(), new ResourceSetImpl(), new ExtensionMethodRegistry());
    }

    private static int ruleCounter;

    /** One trace entry; every call uses its own rule name (the cache keeps one target per source and rule). */
    private static void trace(TransformationContext ctx, EObject source, EObject target) {
        ctx.getElementResolutionCache().addMapping(source, RULE + (ruleCounter++), target, true);
    }

    private static Divider esmDivider(String name) {
        return newDividerBuilder().withName(name).build();
    }

    private hu.blackbelt.judo.meta.ui.Divider uiDivider(String name) {
        hu.blackbelt.judo.meta.ui.Divider divider = ui.createDivider();
        divider.setName(name);
        return divider;
    }

    private static List<String> names(List<? extends VisualElement> elements) {
        return elements.stream().map(VisualElement::getName).toList();
    }

    /** TP-5: one UI container receives children created from components of two ESM containers. */
    @Test
    void childrenFromTwoEsmContainersInterleaveByIndexInTheirOwnContainer() {
        Group first = newGroupBuilder().withName("g1").withComponents(esmDivider("x1"), esmDivider("x2")).build();
        Group second = newGroupBuilder().withName("g2").withComponents(esmDivider("y1"), esmDivider("y2")).build();
        TransformationContext ctx = context();

        Flex flex = ui.createFlex();
        // creation order: y2 x2 (synthesized s) y1 x1
        List<hu.blackbelt.judo.meta.ui.Divider> created = List.of(uiDivider("y2"), uiDivider("x2"), uiDivider("s"),
                uiDivider("y1"), uiDivider("x1"));
        flex.getChildren().addAll(created);
        trace(ctx, second.getComponents().get(1), created.get(0));
        trace(ctx, first.getComponents().get(1), created.get(1));
        trace(ctx, second.getComponents().get(0), created.get(3));
        trace(ctx, first.getComponents().get(0), created.get(4));
        // s is not traced from a component: position 0, first; ties keep creation order (y1 before x1, y2 before x2)
        trace(ctx, first, created.get(2));

        int changed = Esm2UiCanonicalOrder.apply(ctx);

        assertEquals(List.of("s", "y1", "x1", "y2", "x2"), names(flex.getChildren()));
        assertEquals(1, changed);
        assertTrue(logs.list.isEmpty(), "no warning expected: " + logs.list);
    }

    @Test
    void emptyAndSingleChildContainersAreLeftAlone() {
        TransformationContext ctx = context();
        Flex empty = ui.createFlex();
        Flex single = ui.createFlex();
        hu.blackbelt.judo.meta.ui.Divider only = uiDivider("only");
        single.getChildren().add(only);
        Group group = newGroupBuilder().withName("g").withComponents(esmDivider("only")).build();
        trace(ctx, group.getComponents().get(0), only);

        assertEquals(0, Esm2UiCanonicalOrder.apply(ctx));
        assertEquals(List.of(), names(empty.getChildren()));
        assertEquals(List.of("only"), names(single.getChildren()));
    }

    /** D2: several qualifying sources with different positions: smallest wins, WARN with the id; equal ones are fine. */
    @Test
    void ambiguousTargetTakesTheSmallestPositionAndWarns() {
        Group group = newGroupBuilder().withName("g")
                .withComponents(esmDivider("c1"), esmDivider("c2"), esmDivider("c3")).build();
        Group otherGroup = newGroupBuilder().withName("other")
                .withComponents(esmDivider("d1"), esmDivider("d2")).build();
        TransformationContext ctx = context();
        Flex flex = ui.createFlex();
        hu.blackbelt.judo.meta.ui.Divider ambiguous = uiDivider("ambiguous");
        hu.blackbelt.judo.meta.ui.Divider middle = uiDivider("middle");
        hu.blackbelt.judo.meta.ui.Divider same = uiDivider("same");
        flex.getChildren().addAll(List.of(ambiguous, same, middle));
        // positions 3 and 1 -> 1; registered in the "wrong" order on purpose (hash order must not matter)
        trace(ctx, group.getComponents().get(2), ambiguous);
        trace(ctx, group.getComponents().get(0), ambiguous);
        // two sources with the same position do not warn
        trace(ctx, group.getComponents().get(1), same);
        trace(ctx, otherGroup.getComponents().get(1), same);
        trace(ctx, group.getComponents().get(1), middle);

        Esm2UiCanonicalOrder.apply(ctx);

        assertEquals(List.of("ambiguous", "same", "middle"), names(flex.getChildren()));
        List<String> warnings = logs.list.stream().map(ILoggingEvent::getFormattedMessage).toList();
        assertEquals(1, warnings.size(), warnings.toString());
        assertTrue(warnings.get(0).startsWith("Ambiguous canonical position"), warnings.get(0));
        assertTrue(warnings.get(0).contains("ambiguous"), warnings.get(0));
    }

    /** D3: only lists owned by targets traced in this context are sorted. */
    @Test
    void listsOfOtherContextsAreNotTouched() {
        Group group = newGroupBuilder().withName("g").withComponents(esmDivider("a"), esmDivider("b")).build();
        TransformationContext own = context();
        TransformationContext foreign = context();

        Flex ownFlex = ui.createFlex();
        Flex foreignFlex = ui.createFlex();
        hu.blackbelt.judo.meta.ui.Divider ownB = uiDivider("ownB");
        hu.blackbelt.judo.meta.ui.Divider ownA = uiDivider("ownA");
        hu.blackbelt.judo.meta.ui.Divider foreignB = uiDivider("foreignB");
        hu.blackbelt.judo.meta.ui.Divider foreignA = uiDivider("foreignA");
        ownFlex.getChildren().addAll(List.of(ownB, ownA));
        foreignFlex.getChildren().addAll(List.of(foreignB, foreignA));
        trace(own, group.getComponents().get(1), ownB);
        trace(own, group.getComponents().get(0), ownA);
        trace(foreign, group.getComponents().get(1), foreignB);
        trace(foreign, group.getComponents().get(0), foreignA);

        Esm2UiCanonicalOrder.apply(own);

        assertEquals(List.of("ownA", "ownB"), names(ownFlex.getChildren()));
        assertEquals(List.of("foreignB", "foreignA"), names(foreignFlex.getChildren()));
    }

    /** Navigation: 0-based menu item index in the group's or actor's menuItems; group items sort inside the group. */
    @Test
    void navigationItemsFollowTheMenuItemIndex() {
        MenuItemAccess m0 = newMenuItemAccessBuilder().withName("m0").build();
        MenuItemGroup group = newMenuItemGroupBuilder().withName("group").build();
        MenuItemAccess m2 = newMenuItemAccessBuilder().withName("m2").build();
        MenuItemAccess g0 = newMenuItemAccessBuilder().withName("g0").build();
        MenuItemAccess g1 = newMenuItemAccessBuilder().withName("g1").build();
        ActorType actor = newActorTypeBuilder().withName("actor").withRealm("sandbox")
                .withMenuItems(m0, group, m2, g0, g1).build();
        g0.setMenuGroup(group);
        g1.setMenuGroup(group);
        assertEquals(List.of(g0, g1), group.getMenuItems());

        TransformationContext ctx = context();
        NavigationController controller = ui.createNavigationController();
        NavigationItem navM0 = navigationItem("m0");
        NavigationItem navGroup = navigationItem("group");
        NavigationItem navM2 = navigationItem("m2");
        NavigationItem navG0 = navigationItem("g0");
        NavigationItem navG1 = navigationItem("g1");
        // creation order differs from the menu order
        controller.getItems().addAll(List.of(navM2, navGroup, navM0));
        navGroup.getItems().addAll(List.of(navG1, navG0));
        trace(ctx, m0, navM0);
        trace(ctx, group, navGroup);
        trace(ctx, m2, navM2);
        trace(ctx, g0, navG0);
        trace(ctx, g1, navG1);

        assertEquals(actor, m0.eContainer());
        Esm2UiCanonicalOrder.apply(ctx);

        assertEquals(List.of("m0", "group", "m2"), controller.getItems().stream().map(NavigationItem::getName).toList());
        assertEquals(List.of("g0", "g1"), navGroup.getItems().stream().map(NavigationItem::getName).toList());
        assertFalse(logs.list.stream().anyMatch(e -> e.getFormattedMessage().startsWith("Ambiguous")));
    }

    private NavigationItem navigationItem(String name) {
        NavigationItem item = ui.createNavigationItem();
        item.setName(name);
        return item;
    }
}
