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

import hu.blackbelt.judo.meta.ui.Action;
import hu.blackbelt.judo.meta.ui.Button;
import hu.blackbelt.judo.meta.ui.Filter;
import hu.blackbelt.judo.meta.ui.data.AttributeType;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * DUAL tests for the ETL parity fixes of {@code zeta-esm2ui-canonical-order}: tabular filter {@code attributeType}
 * (TP-11 .. TP-13), {@code buttonStyle} (TP-14) and discriminated Link action ids (TP-15).
 *
 * <p>Each test compares the Zeta element with the ETL one explicitly and states the expected value itself, so the
 * result does not depend on unrelated differences between the engines.</p>
 */
@Tag("dual")
@Tag("etl-parity")
class Esm2UiEtlParityDualTest extends AbstractDualTest {

    @Test
    @DisplayName("TP-11: TRF filter attributeType is the relation target's attribute, not the view ClassType's")
    void tp11_referenceFilterAttributeType(TestInfo testInfo) throws Exception {
        DualResult result = runDual(OrderModelBuilders.referenceFilters(), testInfo);
        String zeta = filterAttribute(result.zetaUiModel(), "labelFilter::Filter");
        assertEquals(filterAttribute(result.etlUiModel(), "labelFilter::Filter"), zeta);
        assertTrue(zeta.startsWith("AttributeType:label in ") && zeta.endsWith("TargetEntity"), zeta);
    }

    @Test
    @DisplayName("TP-12: TRF filter on an inherited attribute resolves to the declaring ClassType, no clone")
    void tp12_referenceFilterInheritedAttributeType(TestInfo testInfo) throws Exception {
        DualResult result = runDual(OrderModelBuilders.referenceFilters(), testInfo);
        String zeta = filterAttribute(result.zetaUiModel(), "codeFilter::Filter");
        assertEquals(filterAttribute(result.etlUiModel(), "codeFilter::Filter"), zeta);
        assertTrue(zeta.startsWith("AttributeType:code in ") && zeta.endsWith("BaseEntity"), zeta);
        assertTrue(!zeta.contains(" original "), "no clone for a TRF filter: " + zeta);
    }

    @Test
    @DisplayName("TP-13: table filter - own member: the table ClassType's attribute; inherited: CloneAttributeType")
    void tp13_tableFilterOwnAndInherited(TestInfo testInfo) throws Exception {
        DualResult result = runDual(OrderModelBuilders.referenceFilters(), testInfo);
        String own = filterAttribute(result.zetaUiModel(), "extraFilter::Filter");
        String inherited = filterAttribute(result.zetaUiModel(), "baseExtraFilter::Filter");
        assertEquals(filterAttribute(result.etlUiModel(), "extraFilter::Filter"), own);
        assertEquals(filterAttribute(result.etlUiModel(), "baseExtraFilter::Filter"), inherited);
        assertTrue(own.startsWith("AttributeType:extra in ") && own.endsWith("TargetEntity"), own);
        assertTrue(!own.contains(" original "), "own member must not be a clone: " + own);
        assertTrue(inherited.startsWith("AttributeType:baseExtra in ") && inherited.contains("TargetEntity original "), inherited);
        assertTrue(inherited.endsWith(" original AttributeType:baseExtra in " + original(inherited)), inherited);
        assertTrue(original(inherited).endsWith("BaseEntity"), inherited);
    }

    @Test
    @DisplayName("TP-14: TRF button style null / empty / text")
    void tp14_buttonStyle(TestInfo testInfo) throws Exception {
        DualResult result = runDual(OrderModelBuilders.buttonStyles(), testInfo);
        for (UiModel ui : List.of(result.zetaUiModel(), result.etlUiModel())) {
            assertNull(button(ui, "styleNull").getButtonStyle(), "null style");
            assertNull(button(ui, "styleEmpty").getButtonStyle(), "empty style");
            assertEquals("text", button(ui, "styleText").getButtonStyle(), "text style");
        }
    }

    /** The Link action rules created by the AccessView helpers (the ones that collided before this change). */
    private static final List<String> ACCESS_VIEW_LINK_RULES = List.of(
            "TabularReferenceFieldLinkCreateAction", "TabularReferenceFieldLinkDeleteAction",
            "TabularReferenceFieldLinkAutocompleteSetAction", "TabularReferenceFieldLinkAutocompleteRangeAction",
            "TabularReferenceFieldLinkSetSelectorOpenPageAction", "TabularReferenceFieldLinkUnsetAction");

    @Test
    @DisplayName("TP-15: the same TRF reached from two accesses gets distinct discriminated Link action ids")
    void tp15_discriminatedLinkActionIds(TestInfo testInfo) throws Exception {
        try (OrderedUiLists.LogCapture log = new OrderedUiLists.LogCapture()) {
            DualResult result = runDual(OrderModelBuilders.sameReferenceFromTwoAccesses(), testInfo);
            Set<String> zeta = accessViewLinkActionIds(result.zetaUiModel());
            Set<String> etl = accessViewLinkActionIds(result.etlUiModel());
            assertTrue(zeta.stream().allMatch(id -> id.contains("/(discriminator/")), "not discriminated: " + zeta);
            List<String> presentRules = ACCESS_VIEW_LINK_RULES.stream()
                    .filter(rule -> zeta.stream().anyMatch(id -> id.contains("/" + rule + "/"))).toList();
            assertTrue(presentRules.size() >= 4, "too few Link action rules reached: " + shorten(zeta));
            for (String rule : presentRules) {
                assertEquals(2, zeta.stream().filter(id -> id.contains("/" + rule + "/")).count(),
                        "expected one " + rule + " per access: " + shorten(zeta));
            }
            assertEquals(etl, zeta, "Link action ids differ between ETL and Zeta");
            log.assertNoCollision();
        }
    }

    // ------------------------------------------------------------------ helpers

    private static List<String> shorten(Set<String> ids) {
        return ids.stream().map(id -> id.replaceAll("\\(esm/_[A-Za-z0-9_-]{6}[A-Za-z0-9_-]*\\)", "(esm/..)")).toList();
    }

    private static String filterAttribute(UiModel ui, String filterName) {
        List<Filter> filters = new ArrayList<>();
        List<String> allNames = new ArrayList<>();
        ui.getResource().getAllContents().forEachRemaining(o -> {
            if (o instanceof Filter f) {
                allNames.add(f.getName());
                if (filterName.equals(f.getName())) {
                    filters.add(f);
                }
            }
        });
        assertEquals(1, filters.size(), "filter " + filterName + " among " + allNames);
        AttributeType attribute = filters.get(0).getAttributeType();
        assertNotNull(attribute, "attributeType of " + filterName);
        return describe(attribute);
    }

    private static String describe(AttributeType attribute) {
        String owner = attribute.eContainer() instanceof ClassType c ? c.getName() : String.valueOf(attribute.eContainer());
        String text = "AttributeType:" + attribute.getName() + " in " + owner;
        if (attribute.getOriginalAttributeType() != null) {
            // clone (ETL / Zeta rule CloneAttributeType): points at the declaring ClassType's attribute
            text += " original " + describe(attribute.getOriginalAttributeType());
        }
        return text;
    }

    /** Owner ClassType name of the original attribute of a clone description. */
    private static String original(String cloneDescription) {
        return cloneDescription.substring(cloneDescription.lastIndexOf(" in ") + 4);
    }

    private static Button button(UiModel ui, String name) {
        List<Button> buttons = new ArrayList<>();
        ui.getResource().getAllContents().forEachRemaining(o -> {
            if (o instanceof Button b && name.equals(b.getName())) {
                buttons.add(b);
            }
        });
        assertEquals(1, buttons.size(), "button " + name);
        return buttons.get(0);
    }

    /** XMI ids of the Link actions of the access view pages (discriminator {@code .../AccessViewPageDefinition}). */
    private static Set<String> accessViewLinkActionIds(UiModel ui) {
        Set<String> ids = new TreeSet<>();
        ui.getResource().getAllContents().forEachRemaining(o -> {
            if (o instanceof Action) {
                String id = ui.getResource().getURIFragment(o);
                if (ACCESS_VIEW_LINK_RULES.stream().anyMatch(rule -> id.contains("/" + rule))
                        && id.endsWith("/AccessViewPageDefinition)")) {
                    ids.add(id);
                }
            }
        });
        return ids;
    }
}
