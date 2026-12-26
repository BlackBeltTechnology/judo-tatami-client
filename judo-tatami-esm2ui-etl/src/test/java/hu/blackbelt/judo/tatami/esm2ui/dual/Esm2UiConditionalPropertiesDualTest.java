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

import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.structure.DataFeature;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.RelationKind;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.type.BooleanType;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.ui.Component;
import hu.blackbelt.judo.meta.esm.ui.Container;
import hu.blackbelt.judo.meta.esm.ui.Fit;
import hu.blackbelt.judo.meta.esm.ui.Stretch;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectTable;
import hu.blackbelt.judo.meta.esm.ui.Widget;
import hu.blackbelt.judo.meta.ui.VisualElement;
import hu.blackbelt.judo.meta.ui.data.AttributeType;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmVisualElementExtensions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Supplier;

import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newDataMemberBuilder;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newBooleanTypeBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * DUAL audit of the ETL {@code setVisualProperties} (JNG-6473): every ESM component of the fixtures gets
 * {@code hiddenBy} / {@code enabledBy} / {@code requiredBy}; Zeta must set the same conditions on the same UI elements
 * as ETL. The same for the other visual properties, such as {@code subTheme} (JNG-6479).
 */
@Tag("dual")
@Tag("etl-parity")
class Esm2UiConditionalPropertiesDualTest extends AbstractDualTest {

    private static final String HIDDEN = "conditionHidden";
    private static final String ENABLED = "conditionEnabled";
    private static final String REQUIRED = "conditionRequired";

    private static final List<Supplier<Model>> FIXTURES = List.of(
            Esm2UiConditionalPropertiesDualTest::staticElements,
            Esm2UiConditionalPropertiesDualTest::link,
            Esm2UiConditionalPropertiesDualTest::rowOperation,
            OrderModelBuilders::mixedWidgetOrder,
            OrderModelBuilders::nestedContainers,
            OrderModelBuilders::synthesizedSiblings,
            OrderModelBuilders::buttonStyles,
            TestModelBuilders::buildTabularReferenceFieldLinkModel,
            TestModelBuilders::buildOperationFormTableModel,
            TestModelBuilders::buildFormWithPropertiesModel,
            TestModelBuilders::buildDataTypeAttributeModel,
            TestModelBuilders::buildMultiOperationModel,
            TestModelBuilders::buildVirtualActionButtonModel,
            TestModelBuilders::buildNonBulkTableOperationModel,
            TestModelBuilders::buildBulkTableOperationModel,
            TestModelBuilders::buildInheritedOperationFullParityModel);

    /** Reachable ETL rules calling {@code setVisualProperties} (data fields share one helper: one rule is enough). */
    private static final Set<String> EXPECTED_RULES = Set.of(
            "TextFieldVisualElement", "DividerVisualElement", "PlaceholderVisualElement", "IconVisualElement",
            "TabBarVisualElement", "GroupVisualElement", "ActionButtonVisualElement", "ButtonGroupVisualElement",
            "StringTypeTextInput", "OperationFormVisualElement", "TabularReferenceFieldButton",
            "TabularReferenceFieldRelationDefinedLink", "TabularReferenceFieldRelationDefinedTable",
            "OperationFormTableRowCallOperationButton", "OperationFormTableBulkCallOperationButton",
            "OperationFormTableNonBulkCallOperationButton");

    @Test
    @DisplayName("JNG-6473: every UI element carries the same conditions as in ETL")
    void conditionsEqualEtl(TestInfo testInfo) throws Exception {
        Set<String> rules = new TreeSet<>();
        Map<String, String> allEtl = new TreeMap<>();
        Map<String, String> allZeta = new TreeMap<>();
        for (int i = 0; i < FIXTURES.size(); i++) {
            Model model = FIXTURES.get(i).get();
            addConditions(model);
            DualResult result = runDual(model, testInfo);
            String fixture = "fixture " + i + " ";
            conditions(result.etlUiModel()).forEach((id, text) -> allEtl.put(fixture + id, text));
            conditions(result.zetaUiModel()).forEach((id, text) -> allZeta.put(fixture + id, text));
        }
        assertEquals(lines(allEtl), lines(allZeta));
        allEtl.keySet().forEach(id -> EXPECTED_RULES.stream().filter(r -> id.contains("/" + r)).forEach(rules::add));
        assertEquals(new TreeSet<>(EXPECTED_RULES), rules, "rules covered by the fixtures");
    }

    @Test
    @DisplayName("JNG-6479: every UI element carries the same visual properties as in ETL")
    void visualPropertiesEqualEtl(TestInfo testInfo) throws Exception {
        Map<String, String> allEtl = new TreeMap<>();
        Map<String, String> allZeta = new TreeMap<>();
        for (int i = 0; i < FIXTURES.size(); i++) {
            Model model = FIXTURES.get(i).get();
            addVisualProperties(model);
            DualResult result = runDual(model, testInfo);
            String fixture = "fixture " + i + " ";
            visualProperties(result.etlUiModel()).forEach((id, text) -> allEtl.put(fixture + id, text));
            visualProperties(result.zetaUiModel()).forEach((id, text) -> allZeta.put(fixture + id, text));
        }
        assertEquals(lines(allEtl), lines(allZeta));
    }

    // ------------------------------------------------------------------ helpers

    /** View with a text, an icon, a placeholder, a divider and a tab bar. */
    private static Model staticElements() {
        StringType string = OrderModelBuilders.string();
        DataMember name = OrderModelBuilders.attribute(string, "name");
        EntityType entity = OrderModelBuilders.entity("StaticEntity", List.of(name), List.of());
        entity.setView(newTransferObjectViewBuilder().withName("StaticEntityView").withFrame(false)
                .withComponents(
                        newTextFieldBuilder().withName("text").withText("hint").withCol(12).build(),
                        newIconBuilder().withName("icon").withIconName("basket").withCol(2).build(),
                        newPlaceholderBuilder().withName("placeholder").withCol(2).build(),
                        newDividerBuilder().withName("divider").withCol(12).build(),
                        newTabBarBuilder().withName("tabBar").withCol(12)
                                .withTabs(newGroupBuilder().withName("tab").withLabel("Tab")
                                        .withComponents(OrderModelBuilders.dataField("name", name)).build())
                                .build())
                .build());
        OrderModelBuilders.formAndTable(entity);
        OrderModelBuilders.ActorParts actor = OrderModelBuilders.actor("actor", "TestApplication", entity);
        return OrderModelBuilders.model(string, entity, actor.application(), actor.actor());
    }

    /** Single-valued aggregation: a Link (an association gives a Button). */
    private static Model link() {
        Model model = TestModelBuilders.buildTabularReferenceFieldLinkModel();
        model.eAllContents().forEachRemaining(o -> {
            if (o instanceof OneWayRelationMember relation && relation.getUpper() == 1) {
                relation.setRelationKind(RelationKind.AGGREGATION);
            }
        });
        return model;
    }

    /** The table operation of the bulk fixture as a row operation. */
    private static Model rowOperation() {
        Model model = TestModelBuilders.buildBulkTableOperationModel();
        List<TransferObjectTable> tables = new ArrayList<>();
        model.eAllContents().forEachRemaining(o -> {
            if (o instanceof TransferObjectTable table) {
                tables.add(table);
            }
        });
        for (TransferObjectTable table : tables) {
            table.getTableOperations().forEach(operation -> operation.setIsBulk(false));
            table.getRowOperations().addAll(new ArrayList<>(table.getTableOperations()));
        }
        return model;
    }

    /** Sets all conditions the ESM type allows on every component, to boolean members of the owning type. */
    private static void addConditions(Model model) {
        BooleanType bool = newBooleanTypeBuilder().withName("ConditionBoolean").build();
        List<Component> components = new ArrayList<>();
        model.eAllContents().forEachRemaining(o -> {
            if (o instanceof Component c) {
                components.add(c);
            }
        });
        model.getElements().add(bool);
        for (Component component : components) {
            TransferObjectType owner = EsmVisualElementExtensions.getTransferObjectType(component);
            component.setHiddenBy(member(owner, HIDDEN, bool));
            component.setEnabledBy(member(owner, ENABLED, bool));
            if (component instanceof Widget widget) {
                widget.setRequiredBy(member(owner, REQUIRED, bool));
            }
        }
    }

    /** Sets the visual properties of every component to non-default values; frames make the content "in card". */
    private static void addVisualProperties(Model model) {
        int[] index = {0};
        model.eAllContents().forEachRemaining(o -> {
            if (o instanceof Component component) {
                int i = index[0]++;
                component.setSubTheme("theme" + i);
                component.setCustomImplementation(true);
                component.setStretch(Stretch.values()[i % Stretch.values().length]);
                component.setFit(Fit.values()[i % Fit.values().length]);
                component.setRow(1 + i % 5);
            }
            if (o instanceof Widget widget) {
                widget.setOnBlur(true);
            }
            if (o instanceof Container container) {
                // a framed group must not contain another one
                container.setFrame(!(container.eContainer() instanceof hu.blackbelt.judo.meta.esm.ui.VisualElement));
            }
        });
    }

    /** XMI id to visual properties of every UI element. */
    private static Map<String, String> visualProperties(UiModel ui) {
        Map<String, String> properties = new TreeMap<>();
        ui.getResource().getAllContents().forEachRemaining(o -> {
            if (o instanceof VisualElement e) {
                String previous = properties.put(ruleId(ui, e), e.eClass().getName() + " " + e.getName()
                        + " subTheme=" + e.getSubTheme() + " custom=" + e.isCustomImplementation()
                        + " onBlur=" + e.getOnBlur() + " isInCard=" + e.isIsInCard() + " stretch=" + e.getStretch()
                        + " fit=" + e.getFit() + " col=" + e.getCol() + " row=" + e.getRow());
                assertNull(previous, () -> "ambiguous id: " + ruleId(ui, e));
            }
        });
        return properties;
    }

    /** XMI id without the known rule name differences, which are not part of this test. */
    private static String ruleId(UiModel ui, VisualElement element) {
        return ui.getResource().getURIFragment(element)
                .replaceFirst("/(TextField|Placeholder|Divider|TabBar|ButtonGroup)$", "/$1VisualElement")
                .replaceFirst("/TabularReferenceFieldLink$", "/TabularReferenceFieldRelationDefinedLink")
                .replaceFirst("/TabularReferenceFieldLinkSetSelectorButton$", "/TabularReferenceTableSetSelectorOpenButton")
                .replaceFirst("/TabularReferenceFieldRelationDefinedLink\\)$", ")")
                .replaceFirst("(/OperationFormCallButton)/\\(discriminator/.*/TransferObjectFormButtonGroup\\)$", "$1");
    }

    private static DataFeature member(TransferObjectType owner, String name, BooleanType bool) {
        // members of a sub type must not hide the ones of its super type: names are unique per owner
        String unique = name + owner.getName();
        return owner.getAttributes().stream().filter(a -> unique.equals(a.getName())).findFirst().orElseGet(() -> {
            DataMember member = newDataMemberBuilder().withName(unique).withDataType(bool)
                    .withMemberType(owner instanceof EntityType ? MemberType.STORED : MemberType.TRANSIENT).build();
            if (owner instanceof EntityType) {
                member.setBinding(member);
            }
            owner.getAttributes().add(member);
            return member;
        });
    }

    /** XMI id to conditions of every UI element that has one. */
    private static Map<String, String> conditions(UiModel ui) {
        Map<String, String> conditions = new TreeMap<>();
        ui.getResource().getAllContents().forEachRemaining(o -> {
            if (o instanceof VisualElement e
                    && (e.getHiddenBy() != null || e.getEnabledBy() != null || e.getRequiredBy() != null)) {
                conditions.put(ruleId(ui, e), e.eClass().getName() + " " + e.getName()
                        + " hiddenBy=" + describe(e.getHiddenBy()) + " enabledBy=" + describe(e.getEnabledBy())
                        + " requiredBy=" + describe(e.getRequiredBy()));
            }
        });
        assertTrue(!conditions.isEmpty(), "no element with a condition: vacuous test");
        return conditions;
    }

    private static String lines(Map<String, String> conditions) {
        List<String> lines = new ArrayList<>();
        conditions.forEach((id, text) -> lines.add(id + ": " + text));
        return String.join("\n", lines);
    }

    private static String describe(AttributeType attribute) {
        return attribute == null ? null : ((ClassType) attribute.eContainer()).getName() + "." + attribute.getName();
    }
}
