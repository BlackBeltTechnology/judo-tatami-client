package hu.blackbelt.judo.tatami.esm2ui.zeta;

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

import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.type.BooleanType;
import hu.blackbelt.judo.meta.esm.ui.Component;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.ui.Button;
import hu.blackbelt.judo.meta.ui.Divider;
import hu.blackbelt.judo.meta.ui.IconImage;
import hu.blackbelt.judo.meta.ui.Spacer;
import hu.blackbelt.judo.meta.ui.TabController;
import hu.blackbelt.judo.meta.ui.Text;
import hu.blackbelt.judo.meta.ui.UiPackage;
import hu.blackbelt.judo.meta.ui.VisualElement;
import hu.blackbelt.judo.meta.ui.data.AttributeType;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.DataPackage;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmActorTypeExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmClassExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.transformations.structure.ClassTransformations;
import hu.blackbelt.judo.tatami.esm2ui.zeta.transformations.structure.DataFeatureTransformations;
import hu.blackbelt.judo.tatami.esm2ui.zeta.transformations.ui.OperationFormTableBulkOperationCallTransformations;
import hu.blackbelt.judo.tatami.esm2ui.zeta.transformations.ui.OperationFormTableRowTransformations;
import hu.blackbelt.judo.zeta.common.ExtensionMethodRegistry;
import hu.blackbelt.judo.zeta.common.ModelProvider;
import hu.blackbelt.judo.zeta.transformation.core.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.TransformationRegistry;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.newAccessBuilder;
import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.newActorTypeBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newDataMemberBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newEntityTypeBuilder;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newBooleanTypeBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newDividerBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newGroupBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newIconBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newOperationFormBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newPlaceholderBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newTabBarBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newTableOperationBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newTextFieldBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newTransferObjectTableBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newTransferObjectViewBuilder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * {@code hiddenBy} / {@code enabledBy} / {@code requiredBy} of the static ESM elements reach the UI model (JNG-6473).
 *
 * <p>ETL reference: {@code setVisualProperties} in {@code operations/ui/visualElement.eol}; it maps a condition when it
 * is defined and not a query. {@code requiredBy} exists on ESM {@code Widget} only, so not on {@code TabBar}.</p>
 */
class Esm2UiZetaConditionalPropertiesTest {

    private final BooleanType bool = newBooleanTypeBuilder().withName("Bool").build();
    private final DataMember hidden = flag("hidden", false);
    private final DataMember enabled = flag("enabled", false);
    private final DataMember required = flag("required", false);
    private final DataMember query = flag("query", true);

    @Test
    void textField() {
        assertConditions(transform(Text.class, newTextFieldBuilder().withName("element").withText("hint")
                .withHiddenBy(hidden).withEnabledBy(enabled).withRequiredBy(required).build()), true);
    }

    @Test
    void divider() {
        assertConditions(transform(Divider.class, newDividerBuilder().withName("element")
                .withHiddenBy(hidden).withEnabledBy(enabled).withRequiredBy(required).build()), true);
    }

    @Test
    void placeholder() {
        assertConditions(transform(Spacer.class, newPlaceholderBuilder().withName("element")
                .withHiddenBy(hidden).withEnabledBy(enabled).withRequiredBy(required).build()), true);
    }

    @Test
    void icon() {
        assertConditions(transform(IconImage.class, newIconBuilder().withName("element").withIconName("basket")
                .withHiddenBy(hidden).withEnabledBy(enabled).withRequiredBy(required).build()), true);
    }

    @Test
    void tabBar() {
        assertConditions(transform(TabController.class, newTabBarBuilder().withName("element")
                .withTabs(newGroupBuilder().withName("tab").build())
                .withHiddenBy(hidden).withEnabledBy(enabled).build()), false);
    }

    @Test
    void queryConditionsAreNotMapped() {
        assertNoConditions(transform(Text.class, newTextFieldBuilder().withName("element")
                .withHiddenBy(query).withEnabledBy(query).withRequiredBy(query).build()));
        assertNoConditions(transform(Divider.class, newDividerBuilder().withName("element")
                .withHiddenBy(query).withEnabledBy(query).withRequiredBy(query).build()));
        assertNoConditions(transform(Spacer.class, newPlaceholderBuilder().withName("element")
                .withHiddenBy(query).withEnabledBy(query).withRequiredBy(query).build()));
        assertNoConditions(transform(IconImage.class, newIconBuilder().withName("element").withIconName("basket")
                .withHiddenBy(query).withEnabledBy(query).withRequiredBy(query).build()));
        assertNoConditions(transform(TabController.class, newTabBarBuilder().withName("element")
                .withHiddenBy(query).withEnabledBy(query).build()));
    }

    /** Lazy rules without a caller, in ETL and in Zeta alike: evaluated directly. */
    @Test
    void tableOperationCallButtonRules() {
        OperationForm rowForm = newOperationFormBuilder().withName("row")
                .withHiddenBy(hidden).withEnabledBy(enabled).withRequiredBy(required).build();
        OperationForm bulkForm = newOperationFormBuilder().withName("bulk")
                .withHiddenBy(hidden).withEnabledBy(enabled).withRequiredBy(required).build();
        EntityType entity = newEntityTypeBuilder().withName("E").withAttributes(hidden, enabled, required)
                .withTable(newTransferObjectTableBuilder().withName("Table")
                        .withRowOperations(newTableOperationBuilder().withName("row").withOperationForm(rowForm).build())
                        .withTableOperations(newTableOperationBuilder().withName("bulk").withIsBulk(true)
                                .withOperationForm(bulkForm).build())
                        .build())
                .build();
        entity.setMappedEntity(entity);
        ActorType actor = newActorTypeBuilder().withName("Actor").withRealm("sandbox")
                .withAccesses(newAccessBuilder().withName("e").withTarget(entity).withLower(0).withUpper(-1).build())
                .build();
        EsmModel esm = EsmModel.buildEsmModel().uri(URI.createURI("urn:conditional-esm")).build();
        esm.addContent(newModelBuilder().withName("Model").withElements(actor, entity, bool).build());
        UiModel ui = UiModel.buildUiModel().uri(URI.createURI("urn:conditional-ui")).name("Model").build();
        TransformationContext ctx = context(esm, ui, actor);

        Button row = ctx.equivalent(rowForm, Esm2UiConstraintNames.OPERATION_FORM_TABLE_ROW_CALL_BUTTON);
        Button bulk = ctx.equivalent(bulkForm, Esm2UiConstraintNames.OPERATION_FORM_TABLE_BULK_CALL_BUTTON);

        assertConditions(row, true);
        assertConditions(bulk, true);
    }

    // ------------------------------------------------------------------ helpers

    /** Context with the rules the two table operation buttons need, set up as in {@link Esm2UiZetaTransformation}. */
    private static TransformationContext context(EsmModel esm, UiModel ui, ActorType actor) {
        TransformationRegistry registry = new TransformationRegistry();
        registry.register(OperationFormTableRowTransformations.class);
        registry.register(OperationFormTableBulkOperationCallTransformations.class);
        registry.register(ClassTransformations.class);
        registry.register(DataFeatureTransformations.class);
        TransformationContext ctx = new TransformationContext(new ModelProvider() {
            @Override
            public <T extends EObject> Collection<T> getAllContents(ResourceSet resourceSet, Class<T> type) {
                return List.of();
            }
        }, esm.getResourceSet(), ui.getResourceSet(), new ExtensionMethodRegistry());
        ctx.registerTargetPackage(UiPackage.eINSTANCE, false);
        ctx.registerTargetPackage(DataPackage.eINSTANCE, false);
        ctx.setAutoAddRootElements(false);
        ctx.setTransformationRegistry(registry);
        ctx.setAttribute("actorType", actor);
        ctx.setAttribute("exposedRelations", EsmActorTypeExtensions.getExposedRelations(actor));
        EsmClassExtensions.clearCache();
        return ctx;
    }

    private DataMember flag(String name, boolean isQuery) {
        return newDataMemberBuilder().withName(name).withDataType(bool)
                .withMemberType(isQuery ? MemberType.DERIVED : MemberType.STORED).withIsQuery(isQuery).build();
    }

    /** Runs Zeta on a view holding only {@code component}, returns the UI element named {@code element}. */
    private <T extends VisualElement> T transform(Class<T> uiType, Component component) {
        EntityType entity = newEntityTypeBuilder().withName("E").withAttributes(hidden, enabled, required, query)
                .withView(newTransferObjectViewBuilder().withName("View").withComponents(component).build())
                .build();
        entity.setMappedEntity(entity);
        ActorType actor = newActorTypeBuilder().withName("Actor").withRealm("sandbox")
                .withAccesses(newAccessBuilder().withName("e").withTarget(entity).withLower(0).withUpper(-1).build())
                .build();
        Model model = newModelBuilder().withName("Model").withElements(actor, entity, bool).build();
        EsmModel esm = EsmModel.buildEsmModel().uri(URI.createURI("urn:conditional-esm")).build();
        esm.addContent(model);
        UiModel ui = UiModel.buildUiModel().uri(URI.createURI("urn:conditional-ui")).name("Model").build();

        new Esm2UiZetaTransformation().execute(esm, ui, "DESKTOP", 12, false);

        List<T> elements = new ArrayList<>();
        ui.getResource().getAllContents().forEachRemaining(o -> {
            if (uiType.isInstance(o) && "element".equals(uiType.cast(o).getName())) {
                elements.add(uiType.cast(o));
            }
        });
        assertEquals(1, elements.size(), uiType.getSimpleName());
        return elements.get(0);
    }

    private static void assertConditions(VisualElement element, boolean withRequiredBy) {
        assertEquals("E.hidden", describe(element.getHiddenBy()), "hiddenBy");
        assertEquals("E.enabled", describe(element.getEnabledBy()), "enabledBy");
        assertEquals(withRequiredBy ? "E.required" : null, describe(element.getRequiredBy()), "requiredBy");
    }

    private static void assertNoConditions(VisualElement element) {
        assertNull(element.getHiddenBy(), "hiddenBy");
        assertNull(element.getEnabledBy(), "enabledBy");
        assertNull(element.getRequiredBy(), "requiredBy");
    }

    private static String describe(AttributeType attribute) {
        return attribute == null ? null : ((ClassType) attribute.eContainer()).getName() + "." + attribute.getName();
    }
}
