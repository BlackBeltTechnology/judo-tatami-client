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

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.Container;
import hu.blackbelt.judo.meta.ui.NavigationController;
import hu.blackbelt.judo.meta.ui.NavigationItem;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EStructuralFeature;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test support for order-sensitive Zeta vs ETL comparison.
 *
 * <p>{@code ModelComparator} / {@code StructuralModelComparator} ignore the order of lists, so the ordered content of
 * the three lists ETL sorts ({@code Container.children}, {@code NavigationController.items},
 * {@code NavigationItem.items}) is compared here explicitly, by XMI id, owner by owner. Also captures the log events
 * that signal a wrong id or an ambiguous trace.</p>
 */
final class OrderedUiLists {

    static final String ID_COLLISION = "XMI ID COLLISION DETECTED";
    static final String AMBIGUOUS_POSITION = "Ambiguous canonical position";

    private OrderedUiLists() {
    }

    /**
     * Owner signature (containment path of {@code EClass:name}, list kind prefixed) to the {@code EClass:name}
     * signatures of its list members, in list order. Signatures instead of XMI ids keep the order check independent
     * of unrelated id differences between the engines; equal signatures of different owners get a {@code #n} suffix
     * in traversal order.
     */
    static Map<String, List<String>> orderedLists(UiModel uiModel) {
        Map<String, List<String>> result = new TreeMap<>();
        uiModel.getResource().getAllContents().forEachRemaining(o -> {
            if (o instanceof Container container) {
                put(result, "children@" + path(o), signatures(container.getChildren()));
            } else if (o instanceof NavigationController controller) {
                put(result, "items@" + path(o), signatures(controller.getItems()));
            } else if (o instanceof NavigationItem item) {
                put(result, "items@" + path(o), signatures(item.getItems()));
            }
        });
        return result;
    }

    /** As {@link #orderedLists(UiModel)}, restricted to the lists owned by elements of {@code application}. */
    static Map<String, List<String>> orderedLists(UiModel uiModel, Application application) {
        String prefix = "@" + signature(application);
        Map<String, List<String>> result = new TreeMap<>();
        orderedLists(uiModel).forEach((key, value) -> {
            if (key.contains(prefix)) {
                result.put(key, value);
            }
        });
        return result;
    }

    private static void put(Map<String, List<String>> result, String key, List<String> members) {
        String unique = key;
        for (int n = 2; result.containsKey(unique); n++) {
            unique = key + "#" + n;
        }
        result.put(unique, members);
    }

    private static String signature(EObject o) {
        EStructuralFeature name = o.eClass().getEStructuralFeature("name");
        Object value = name == null ? null : o.eGet(name);
        return o.eClass().getName() + ":" + value;
    }

    private static String path(EObject o) {
        StringBuilder path = new StringBuilder(signature(o));
        for (EObject parent = o.eContainer(); parent != null; parent = parent.eContainer()) {
            path.insert(0, signature(parent) + "/");
        }
        return path.toString();
    }

    private static List<String> signatures(List<? extends EObject> members) {
        List<String> result = new ArrayList<>();
        members.forEach(m -> result.add(signature(m)));
        return result;
    }

    /** Number of lists with at least two members: the lists where an order can differ at all. */
    static long sortableLists(Map<String, List<String>> lists) {
        return lists.values().stream().filter(l -> l.size() > 1).count();
    }

    /**
     * Asserts that every ordered list of the Zeta UI model equals the ETL one, element by element, and returns the
     * number of lists with at least two members (so callers can assert the check was not vacuous).
     */
    static long assertSameOrder(AbstractDualTest.DualResult result) {
        Map<String, List<String>> etl = orderedLists(result.etlUiModel());
        Map<String, List<String>> zeta = orderedLists(result.zetaUiModel());
        assertEquals(etl.keySet(), zeta.keySet(), "owners of ordered lists differ between ETL and Zeta");
        for (Map.Entry<String, List<String>> entry : etl.entrySet()) {
            assertEquals(entry.getValue(), zeta.get(entry.getKey()), "ordered list differs: " + entry.getKey());
        }
        return sortableLists(etl);
    }

    /**
     * Per navigation controller (by name): labels of its top level items followed by {@code "<group>/<item>"} labels
     * of the nested items, each in list order, e.g. {@code ["M0", "Group", "M2", "Group/G0", "Group/G1"]}.
     */
    static Map<String, List<String>> navigationLabels(UiModel uiModel) {
        Map<String, List<String>> result = new TreeMap<>();
        uiModel.getResource().getAllContents().forEachRemaining(o -> {
            if (o instanceof NavigationController controller) {
                List<String> labels = new ArrayList<>();
                for (NavigationItem item : controller.getItems()) {
                    labels.add(item.getLabel());
                }
                for (NavigationItem item : controller.getItems()) {
                    for (NavigationItem nested : item.getItems()) {
                        labels.add(item.getLabel() + "/" + nested.getLabel());
                    }
                }
                result.put(controller.getName(), labels);
            }
        });
        return result;
    }

    /** Ordered names of the members of the container (or navigation owner) whose own name is {@code ownerName}. */
    static List<String> childNames(UiModel uiModel, String ownerName) {
        List<String> names = new ArrayList<>();
        boolean[] found = {false};
        uiModel.getResource().getAllContents().forEachRemaining(o -> {
            if (!found[0] && o instanceof Container container && ownerName.equals(container.getName())) {
                found[0] = true;
                container.getChildren().forEach(c -> names.add(c.getName()));
            }
        });
        assertTrue(found[0], "no container named " + ownerName);
        return names;
    }

    /** Captures WARN/ERROR events of the loggers that report id collisions and ambiguous canonical positions. */
    static final class LogCapture implements AutoCloseable {
        private static final String[] LOGGERS = {
                "hu.blackbelt.judo.zeta.transformation.core.TransformationContext",
                "hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiCanonicalOrder"
        };

        private final Map<Logger, Level> previousLevels = new LinkedHashMap<>();
        private final ListAppender<ILoggingEvent> appender = new ListAppender<>();

        LogCapture() {
            appender.start();
            for (String name : LOGGERS) {
                Logger logger = (Logger) LoggerFactory.getLogger(name);
                previousLevels.put(logger, logger.getLevel());
                if (!logger.isWarnEnabled()) {
                    logger.setLevel(Level.WARN);
                }
                logger.addAppender(appender);
            }
        }

        List<String> messages() {
            return appender.list.stream().map(ILoggingEvent::getFormattedMessage).toList();
        }

        /** Asserts that neither an id collision nor an ambiguous canonical position was logged. */
        void assertNoCollisionAndNoAmbiguity() {
            List<String> collisions = messages().stream().filter(m -> m.contains(ID_COLLISION)).toList();
            assertTrue(collisions.isEmpty(), collisions.size() + " x " + ID_COLLISION + ", first: "
                    + (collisions.isEmpty() ? "" : collisions.get(0)));
            List<String> ambiguous = messages().stream().filter(m -> m.contains(AMBIGUOUS_POSITION)).toList();
            assertTrue(ambiguous.isEmpty(), ambiguous.size() + " x " + AMBIGUOUS_POSITION + ", first: "
                    + (ambiguous.isEmpty() ? "" : ambiguous.get(0)));
        }

        /** Asserts that no id collision was logged (ambiguity is not asserted). */
        void assertNoCollision() {
            assertFalse(messages().stream().anyMatch(m -> m.contains(ID_COLLISION)),
                    "XMI id collision logged: " + messages());
        }

        @Override
        public void close() {
            previousLevels.forEach((logger, level) -> {
                logger.detachAppender(appender);
                logger.setLevel(level);
            });
            appender.stop();
        }
    }
}
