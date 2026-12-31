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

import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.*;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.*;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.*;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.*;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.*;

import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.RelationKind;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.tatami.esm2ui.SimpleOrderModel;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.ui.Action;
import hu.blackbelt.judo.meta.esm.ui.ActionGroup;
import hu.blackbelt.judo.meta.esm.ui.DataColumn;
import hu.blackbelt.judo.meta.esm.ui.DataField;
import hu.blackbelt.judo.meta.esm.ui.DataFilter;
import hu.blackbelt.judo.meta.esm.ui.Group;
import hu.blackbelt.judo.meta.esm.ui.MenuItemAccess;
import hu.blackbelt.judo.meta.esm.ui.MenuItemGroup;
import hu.blackbelt.judo.meta.esm.ui.MenuItemOperation;
import hu.blackbelt.judo.meta.esm.ui.TabBar;
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectForm;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectTable;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;

import java.util.ArrayList;
import java.util.List;

/**
 * ESM fixtures for the ordering / ETL-parity dual tests of {@code zeta-esm2ui-canonical-order}.
 *
 * <p>The fixtures keep the model skeleton of {@link TestModelBuilders#buildTabularReferenceFieldLinkModel()} (model
 * {@code TestModel}, derived principal relations, accesses) and differ in the UI elements of the entities.</p>
 */
final class OrderModelBuilders {

    static final String MODEL = "TestModel";

    private OrderModelBuilders() {
    }

    // ---------------------------------------------------------------- skeleton helpers

    static StringType string() {
        return newStringTypeBuilder().withName("String").withMaxLength(256).build();
    }

    static DataMember attribute(StringType type, String name) {
        DataMember member = newDataMemberBuilder()
                .withName(name).withMemberType(MemberType.STORED).withDataType(type).build();
        member.setBinding(member);
        return member;
    }

    static OneWayRelationMember relation(String name, EntityType target, int upper) {
        OneWayRelationMember relation = newOneWayRelationMemberBuilder()
                .withName(name)
                .withTarget(target)
                .withMemberType(MemberType.STORED)
                .withRelationKind(RelationKind.ASSOCIATION)
                .withLower(0)
                .withUpper(upper)
                .build();
        relation.setBinding(relation);
        return relation;
    }

    static EntityType entity(String name, List<DataMember> attributes, List<OneWayRelationMember> relations) {
        EntityType entity = newEntityTypeBuilder()
                .withName(name)
                .withAttributes(attributes)
                .withRelations(relations)
                .build();
        entity.setMapping(newMappingBuilder().withTarget(entity).build());
        return entity;
    }

    /** Default form and table of an entity (view is left to the caller). */
    static void formAndTable(TransferObjectType entity) {
        SimpleOrderModel.setFormForTransferObjectType(entity);
        SimpleOrderModel.setTableForTransferObjectType(entity, false);
    }

    /** Default view, form and table of an entity. */
    static void defaultUi(EntityType entity) {
        SimpleOrderModel.setViewForTransferObjectType(entity);
        formAndTable(entity);
    }

    static DataField dataField(String name, DataMember member) {
        return newDataFieldBuilder().withName(name).withLabel(name.toUpperCase())
                .withDataFeature(member).withCol(6).build();
    }

    static TabularReferenceField reference(String name, OneWayRelationMember relation, DataMember... columnMembers) {
        List<DataColumn> columns = new ArrayList<>();
        for (DataMember member : columnMembers) {
            columns.add(newDataColumnBuilder().withName(member.getName()).withLabel(member.getName().toUpperCase())
                    .withVisible(true).withDataFeature(member).build());
        }
        return newTabularReferenceFieldBuilder()
                .withName(name).withLabel(name.toUpperCase())
                .withRelationFeature(relation).withCol(12)
                .withColumns(columns)
                .build();
    }

    /** Principal application, actor and one access per target (named after the target, lower-cased). */
    record ActorParts(TransferObjectType application, ActorType actor, List<Access> accesses) {
    }

    static ActorParts actor(String actorName, String applicationName, TransferObjectType... targets) {
        TransferObjectType application = newTransferObjectTypeBuilder().withName(applicationName).build();
        List<OneWayRelationMember> relations = new ArrayList<>();
        List<Access> accesses = new ArrayList<>();
        for (TransferObjectType target : targets) {
            String relationName = applicationName + "_" + target.getName().toLowerCase();
            relations.add(newOneWayRelationMemberBuilder()
                    .withName(relationName).withTarget(target)
                    .withMemberType(MemberType.DERIVED).withRelationKind(RelationKind.AGGREGATION)
                    .withGetterExpression(MODEL + "::" + target.getName())
                    .withCreateable(true).withUpdateable(true).withDeleteable(true)
                    .withLower(0).withUpper(-1).build());
            accesses.add(newAccessBuilder()
                    .withName(actorName + "_" + target.getName().toLowerCase()).withTarget(target)
                    .withLower(0).withUpper(-1).withCreateable(true).build());
        }
        useTransferObjectType(application).withRelations(relations).build();
        ActorType actor = newActorTypeBuilder()
                .withName(actorName).withPrincipal(application).withRealm("sandbox").withManaged(false).build();
        useTransferObjectType(application).withActorType(actor).build();
        useActorType(actor).withAccesses(accesses).build();
        return new ActorParts(application, actor, accesses);
    }

    static Model model(StringType string, NamespaceElement... elements) {
        List<NamespaceElement> all = new ArrayList<>();
        all.add(newPackageBuilder().withName("types").withElements(string).build());
        all.addAll(List.of(elements));
        return newModelBuilder().withName(MODEL).withElements(all).build();
    }

    // ---------------------------------------------------------------- TP-1

    /** View of a source entity: data field, divider, action button, tabular reference field, in that order. */
    static Model mixedWidgetOrder() {
        StringType string = string();
        DataMember targetName = attribute(string, "name");
        EntityType target = entity("TargetEntity", List.of(targetName), List.of());
        DataMember sourceName = attribute(string, "name");
        OneWayRelationMember targetRef = relation("targetRef", target, 1);
        EntityType source = entity("SourceEntity", List.of(sourceName), List.of(targetRef));

        TransferObjectView view = newTransferObjectViewBuilder()
                .withName("SourceEntityView").withLabel("Source Entity View").withFrame(false)
                .withComponents(
                        dataField("name", sourceName),
                        newDividerBuilder().withName("divider").withLabel("Divider").withCol(12).build(),
                        newActionButtonBuilder().withName("button").withLabel("Button").withAction(Action.VIRTUAL).withCol(3).build(),
                        reference("targetRef", targetRef, targetName))
                .build();
        source.setView(view);
        formAndTable(source);
        defaultUi(target);

        ActorParts actor = actor("actor", "TestApplication", source, target);
        return model(string, source, target, actor.application(), actor.actor());
    }

    // ---------------------------------------------------------------- TP-2

    /** Group inside a tab bar inside a view; every level has several components (widget names are unique per view). */
    static Model nestedContainers() {
        StringType string = string();
        String[] names = {"a", "b", "c", "d", "e", "f", "g", "h"};
        DataMember[] members = new DataMember[names.length];
        for (int i = 0; i < names.length; i++) {
            members[i] = attribute(string, names[i]);
        }
        EntityType entity = entity("NestedEntity", List.of(members), List.of());

        Group inner = newGroupBuilder().withName("inner").withLabel("Inner").withCol(12)
                .withComponents(dataField("d", members[3]), newDividerBuilder().withName("innerDivider").withCol(12).build(),
                        dataField("f", members[5]))
                .build();
        Group tabOne = newGroupBuilder().withName("tabOne").withLabel("Tab One")
                .withComponents(dataField("b", members[1]), inner, dataField("e", members[4]))
                .build();
        Group tabTwo = newGroupBuilder().withName("tabTwo").withLabel("Tab Two")
                .withComponents(newDividerBuilder().withName("tabTwoDivider").withCol(12).build(),
                        dataField("g", members[6]), dataField("h", members[7]))
                .build();
        TabBar tabBar = newTabBarBuilder().withName("tabBar").withCol(12).withTabs(tabOne, tabTwo).build();

        TransferObjectView view = newTransferObjectViewBuilder()
                .withName("NestedEntityView").withLabel("Nested").withFrame(false)
                .withComponents(dataField("c", members[2]), tabBar, dataField("a", members[0]))
                .build();
        entity.setView(view);
        formAndTable(entity);

        ActorParts actor = actor("actor", "TestApplication", entity);
        return model(string, entity, actor.application(), actor.actor());
    }

    // ---------------------------------------------------------------- TP-3

    /** One view holding a group without components, a group with exactly one component, and a trailing field. */
    static Model emptyAndSingleChildContainers() {
        StringType string = string();
        DataMember name = attribute(string, "name");
        DataMember other = attribute(string, "other");
        EntityType entity = entity("BoundaryEntity", List.of(name, other), List.of());

        Group empty = newGroupBuilder().withName("emptyGroup").withLabel("Empty").withCol(12).build();
        Group single = newGroupBuilder().withName("singleGroup").withLabel("Single").withCol(12)
                .withComponents(dataField("name", name)).build();
        entity.setView(newTransferObjectViewBuilder().withName("BoundaryEntityView").withLabel("Boundary").withFrame(false)
                .withComponents(single, empty, dataField("other", other)).build());
        formAndTable(entity);

        ActorParts actor = actor("actor", "TestApplication", entity);
        return model(string, entity, actor.application(), actor.actor());
    }

    // ---------------------------------------------------------------- TP-4

    /**
     * Group (framed) with an action group, icon and modelled children: the action group and the icon (and the
     * wrapper containers of the page) have no ESM component position or a position of their own.
     */
    static Model synthesizedSiblings() {
        StringType string = string();
        DataMember a = attribute(string, "a");
        DataMember b = attribute(string, "b");
        DataMember c = attribute(string, "c");
        DataMember targetName = attribute(string, "name");
        EntityType target = entity("TargetEntity", List.of(targetName), List.of());
        OneWayRelationMember targetRef = relation("targetRef", target, -1);
        EntityType entity = entity("SynthEntity", List.of(a, b, c), List.of(targetRef));

        ActionGroup actions = newActionGroupBuilder().withName("actions").withLabel("Actions").build();
        Group group = newGroupBuilder().withName("framed").withLabel("Framed").withFrame(true).withCol(12)
                .withComponents(
                        newIconBuilder().withName("icon").withIconName("basket").withCol(2).build(),
                        dataField("a", a),
                        actions,
                        reference("targetRef", targetRef, targetName),
                        dataField("b", b))
                .build();
        TransferObjectView view = newTransferObjectViewBuilder()
                .withName("SynthEntityView").withLabel("Synth").withFrame(false)
                .withComponents(dataField("c", c), group)
                .build();
        entity.setView(view);
        formAndTable(entity);
        defaultUi(target);

        ActorParts actor = actor("actor", "TestApplication", entity, target);
        return model(string, entity, target, actor.application(), actor.actor());
    }

    // ---------------------------------------------------------------- TP-6 / TP-7

    /** Actor with ungrouped menu items and a menu group with nested items, in a deliberately mixed order. */
    static Model navigation() {
        StringType string = string();
        EntityType first = entity("First", List.of(attribute(string, "name")), List.of());
        EntityType second = entity("Second", List.of(attribute(string, "name")), List.of());
        EntityType third = entity("Third", List.of(attribute(string, "name")), List.of());
        EntityType fourth = entity("Fourth", List.of(attribute(string, "name")), List.of());
        for (EntityType e : List.of(first, second, third, fourth)) {
            defaultUi(e);
        }

        ActorParts actor = actor("actor", "TestApplication", first, second, third, fourth);
        addMenu(actor, "");
        return model(string, first, second, third, fourth, actor.application(), actor.actor());
    }

    /** Actor with a menu group {@code orderGroup} and a menu operation {@code createOrder} that have no label and icon. */
    static Model navigationWithoutLabels() {
        StringType string = string();
        EntityType order = entity("Order", List.of(attribute(string, "name")), List.of());
        Operation create = newOperationBuilder().withName("create").withOperationType(OperationType.STATIC)
                .withBinding("").withInitializer(false).build();
        useEntityType(order).withOperations(create).build();
        defaultUi(order);

        ActorParts actor = actor("actor", "TestApplication", order);
        MenuItemGroup group = newMenuItemGroupBuilder().withName("orderGroup").build();
        MenuItemAccess orders = newMenuItemAccessBuilder().withName("orders").withLabel("Orders")
                .withAccess(actor.accesses().get(0)).build();
        MenuItemOperation createOrder = newMenuItemOperationBuilder().withName("createOrder")
                .withTargetTransferObjectType(order).withTargetOperation(create)
                .withOperationForm(newOperationFormBuilder().withName("create").withOperation("create")).build();
        useActorType(actor.actor()).withMenuItems(group, orders, createOrder).build();
        orders.setMenuGroup(group);
        return model(string, order, actor.application(), actor.actor());
    }

    /** Two actors, each with its own entities, views and menu. */
    static Model twoActors() {
        StringType string = string();
        EntityType a1 = entity("AlphaOne", List.of(attribute(string, "name")), List.of());
        EntityType a2 = entity("AlphaTwo", List.of(attribute(string, "name")), List.of());
        EntityType a3 = entity("AlphaThree", List.of(attribute(string, "name")), List.of());
        EntityType a4 = entity("AlphaFour", List.of(attribute(string, "name")), List.of());
        EntityType b1 = entity("BetaOne", List.of(attribute(string, "name")), List.of());
        EntityType b2 = entity("BetaTwo", List.of(attribute(string, "name")), List.of());
        EntityType b3 = entity("BetaThree", List.of(attribute(string, "name")), List.of());
        EntityType b4 = entity("BetaFour", List.of(attribute(string, "name")), List.of());
        List<EntityType> all = List.of(a1, a2, a3, a4, b1, b2, b3, b4);
        all.forEach(OrderModelBuilders::defaultUi);

        ActorParts alpha = actor("alpha", "AlphaApplication", a1, a2, a3, a4);
        ActorParts beta = actor("beta", "BetaApplication", b1, b2, b3, b4);
        addMenu(alpha, "A");
        addMenu(beta, "B");

        List<NamespaceElement> elements = new ArrayList<>(all);
        elements.addAll(List.of(alpha.application(), alpha.actor(), beta.application(), beta.actor()));
        return model(string, elements.toArray(new NamespaceElement[0]));
    }

    /** menu items: [m0, group, m2] ungrouped, group items [g0, g1]; actor.menuItems = [m0, group, m2, g0, g1]. */
    private static void addMenu(ActorParts actor, String prefix) {
        List<Access> accesses = actor.accesses();
        MenuItemAccess m0 = newMenuItemAccessBuilder().withName(prefix + "m0").withLabel("M0").withAccess(accesses.get(3)).build();
        MenuItemGroup group = newMenuItemGroupBuilder().withName(prefix + "group").withLabel("Group").build();
        MenuItemAccess m2 = newMenuItemAccessBuilder().withName(prefix + "m2").withLabel("M2").withAccess(accesses.get(0)).build();
        MenuItemAccess g0 = newMenuItemAccessBuilder().withName(prefix + "g0").withLabel("G0").withAccess(accesses.get(2)).build();
        MenuItemAccess g1 = newMenuItemAccessBuilder().withName(prefix + "g1").withLabel("G1").withAccess(accesses.get(1)).build();
        useActorType(actor.actor()).withMenuItems(m0, group, m2, g0, g1).build();
        g0.setMenuGroup(group);
        g1.setMenuGroup(group);
    }

    // ---------------------------------------------------------------- TP-11 .. TP-14

    /**
     * TRF on a relation target whose attribute {@code label} is also declared on the source (view ClassType), with a
     * filter on the target's {@code label}; the target inherits {@code code} from a supertype and the TRF filters it
     * too. The same entity also has a table with filters (own and inherited member).
     */
    static Model referenceFilters() {
        StringType string = string();
        DataMember baseCode = attribute(string, "code");
        DataMember baseExtra = attribute(string, "baseExtra");
        EntityType base = entity("BaseEntity", List.of(baseCode, baseExtra), List.of());
        DataMember targetLabel = attribute(string, "label");
        DataMember targetExtra = attribute(string, "extra");
        EntityType target = entity("TargetEntity", List.of(targetLabel, targetExtra), List.of());
        target.getGeneralizations().add(newGeneralizationBuilder().withTarget(base).build());
        DataMember sourceLabel = attribute(string, "label");
        OneWayRelationMember targetRef = relation("targetRef", target, -1);
        EntityType source = entity("SourceEntity", List.of(sourceLabel), List.of(targetRef));

        TabularReferenceField reference = reference("targetRef", targetRef, targetLabel);
        reference.setRepresentationComponent("table");
        // the filter name is derived from the member: labelFilter / codeFilter
        reference.getFilters().add(newDataFilterBuilder().withLabel("Label").withDataFeature(targetLabel).build());
        reference.getFilters().add(newDataFilterBuilder().withLabel("Code").withDataFeature(baseCode).build());
        TransferObjectView view = newTransferObjectViewBuilder()
                .withName("SourceEntityView").withLabel("Source").withFrame(false)
                .withComponents(dataField("label", sourceLabel), reference)
                .build();
        source.setView(view);
        formAndTable(source);

        // table of the target with an own and an inherited filter
        TransferObjectTable table = newTransferObjectTableBuilder()
                .withName("TargetEntity").withLabel("Targets")
                .withColumns(newDataColumnBuilder().withName("label").withLabel("Label").withVisible(true)
                        .withDataFeature(targetLabel).build())
                .withFilters(
                        newDataFilterBuilder().withLabel("Own").withDataFeature(targetExtra).build(),
                        newDataFilterBuilder().withLabel("Inherited").withDataFeature(baseExtra).build())
                .build();
        target.setTable(table);
        SimpleOrderModel.setViewForTransferObjectType(target);
        SimpleOrderModel.setFormForTransferObjectType(target);
        defaultUi(base);

        ActorParts actor = actor("actor", "TestApplication", source, target, base);
        return model(string, base, source, target, actor.application(), actor.actor());
    }

    /** Three entities, each with a TRF whose button style is null, empty and "text" (reference with a single relation). */
    static Model buttonStyles() {
        StringType string = string();
        DataMember targetName = attribute(string, "name");
        EntityType target = entity("TargetEntity", List.of(targetName), List.of());
        defaultUi(target);

        List<NamespaceElement> elements = new ArrayList<>();
        List<EntityType> sources = new ArrayList<>();
        String[] styles = {null, "", "text"};
        String[] names = {"NullStyle", "EmptyStyle", "TextStyle"};
        String[] referenceNames = {"styleNull", "styleEmpty", "styleText"};
        for (int i = 0; i < styles.length; i++) {
            DataMember name = attribute(string, "name");
            OneWayRelationMember ref = relation("targetRef", target, 1);
            EntityType source = entity(names[i], List.of(name), List.of(ref));
            TabularReferenceField reference = reference(referenceNames[i], ref, targetName);
            reference.setRepresentationComponent("button");
            reference.setButtonStyle(styles[i]);
            source.setView(newTransferObjectViewBuilder().withName(names[i] + "View").withLabel(names[i]).withFrame(false)
                    .withComponents(dataField("name", name), reference).build());
            formAndTable(source);
            sources.add(source);
        }

        ActorParts actor = actor("actor", "TestApplication", sources.toArray(new EntityType[0]));
        elements.add(target);
        elements.addAll(sources);
        elements.add(actor.application());
        elements.add(actor.actor());
        return model(string, elements.toArray(new NamespaceElement[0]));
    }

    // ---------------------------------------------------------------- TP-15

    /** The same TRF (view of Source) reached from two Access relations of one actor. */
    static Model sameReferenceFromTwoAccesses() {
        StringType string = string();
        DataMember targetName = attribute(string, "name");
        EntityType target = entity("TargetEntity", List.of(targetName), List.of());
        DataMember sourceName = attribute(string, "name");
        OneWayRelationMember targetRef = relation("targetRef", target, 1);
        EntityType source = entity("SourceEntity", List.of(sourceName), List.of(targetRef));
        TabularReferenceField link = reference("targetRef", targetRef, targetName);
        link.setRepresentationComponent("link");
        source.setView(newTransferObjectViewBuilder().withName("SourceEntityView").withLabel("Source").withFrame(false)
                .withComponents(dataField("name", sourceName), link).build());
        formAndTable(source);
        defaultUi(target);

        // two accesses to the same view-bearing entity: single-valued so each access shows the view
        TransferObjectType application = newTransferObjectTypeBuilder().withName("TestApplication").build();
        OneWayRelationMember one = newOneWayRelationMemberBuilder()
                .withName("first").withTarget(source)
                .withMemberType(MemberType.DERIVED).withRelationKind(RelationKind.AGGREGATION)
                .withGetterExpression(MODEL + "::SourceEntity!any()")
                .withCreateable(true).withUpdateable(true).withDeleteable(true)
                .withLower(0).withUpper(1).build();
        OneWayRelationMember two = newOneWayRelationMemberBuilder()
                .withName("second").withTarget(source)
                .withMemberType(MemberType.DERIVED).withRelationKind(RelationKind.AGGREGATION)
                .withGetterExpression(MODEL + "::SourceEntity!any()")
                .withCreateable(true).withUpdateable(true).withDeleteable(true)
                .withLower(0).withUpper(1).build();
        useTransferObjectType(application).withRelations(one, two).build();
        ActorType actor = newActorTypeBuilder()
                .withName("actor").withPrincipal(application).withRealm("sandbox").withManaged(false).build();
        useTransferObjectType(application).withActorType(actor).build();
        Access first = newAccessBuilder().withName("first").withTarget(source).withLower(0).withUpper(1).build();
        Access second = newAccessBuilder().withName("second").withTarget(source).withLower(0).withUpper(1).build();
        useActorType(actor).withAccesses(first, second).build();
        return model(string, source, target, application, actor);
    }
}
