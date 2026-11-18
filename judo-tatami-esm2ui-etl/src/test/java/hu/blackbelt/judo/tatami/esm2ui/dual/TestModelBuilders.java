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
import hu.blackbelt.judo.meta.esm.namespace.Annotation;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.type.*;
import hu.blackbelt.judo.meta.esm.ui.*;

/**
 * Reusable minimal ESM model builders for DUAL tests.
 * Each builder method creates the minimal model needed to trigger
 * a specific ETL/Zeta difference pattern.
 */
public final class TestModelBuilders {

    private TestModelBuilders() {
    }

    // Shared data types
    private static StringType stringType() {
        return newStringTypeBuilder().withName("String").withMaxLength(256).build();
    }

    private static NumericType integerType() {
        return newNumericTypeBuilder().withName("Integer").withScale(0).withPrecision(9).build();
    }

    private static BooleanType booleanType() {
        return newBooleanTypeBuilder().withName("Boolean").build();
    }

    private static DateType dateType() {
        return newDateTypeBuilder().withName("Date").build();
    }

    private static Package typesPackage(DataType... types) {
        return newPackageBuilder().withName("types").withElements(types).build();
    }

    /**
     * Task 1.2: Tabular reference field link model.
     * Triggers DIFF-001 (targetPageDefinition null) and BODY-5 (relation chains).
     *
     * Structure: ActorType + EntityType with RelationFeature (upper=1) + TabularReferenceField + View
     */
    public static Model buildTabularReferenceFieldLinkModel() {
        StringType string = stringType();
        NumericType integer = integerType();

        // Target entity for the relation
        DataMember targetName = newDataMemberBuilder()
                .withName("name").withMemberType(MemberType.STORED).withDataType(string).build();
        targetName.setBinding(targetName);

        EntityType targetEntity = newEntityTypeBuilder()
                .withName("TargetEntity")
                .withAttributes(targetName)
                .build();
        targetEntity.setMapping(newMappingBuilder().withTarget(targetEntity).build());

        // Source entity with a single-valued relation (upper=1)
        DataMember sourceName = newDataMemberBuilder()
                .withName("name").withMemberType(MemberType.STORED).withDataType(string).build();
        sourceName.setBinding(sourceName);

        OneWayRelationMember relation = newOneWayRelationMemberBuilder()
                .withName("targetRef")
                .withTarget(targetEntity)
                .withMemberType(MemberType.STORED)
                .withRelationKind(RelationKind.ASSOCIATION)
                .withLower(0)
                .withUpper(1) // single-valued — triggers link view action
                .build();
        relation.setBinding(relation);

        EntityType sourceEntity = newEntityTypeBuilder()
                .withName("SourceEntity")
                .withAttributes(sourceName)
                .withRelations(relation)
                .build();
        sourceEntity.setMapping(newMappingBuilder().withTarget(sourceEntity).build());

        // UI: TabularReferenceField referencing the relation
        DataColumn targetNameCol = newDataColumnBuilder()
                .withName("name").withLabel("Name").withVisible(true).withDataFeature(targetName).build();

        TabularReferenceField tabularRef = newTabularReferenceFieldBuilder()
                .withName("targetRef")
                .withLabel("Target Ref")
                .withRelationFeature(relation)
                .withCol(12)
                .withColumns(targetNameCol)
                .build();

        // View for source entity with the tabular reference
        TransferObjectView sourceView = newTransferObjectViewBuilder()
                .withName("SourceEntityView")
                .withLabel("Source Entity View")
                .withFrame(false)
                .withComponents(
                        newDataFieldBuilder().withName("name").withLabel("Name")
                                .withDataFeature(sourceName).withCol(6).build(),
                        tabularRef)
                .build();
        sourceEntity.setView(sourceView);

        // Form and Table for source entity
        TransferObjectForm sourceForm = newTransferObjectFormBuilder()
                .withName("SourceEntityForm").withFrame(false)
                .withComponents(
                        newDataFieldBuilder().withName("name").withLabel("Name")
                                .withDataFeature(sourceName).withCol(6).build())
                .build();
        sourceEntity.setForm(sourceForm);

        TransferObjectTable sourceTable = newTransferObjectTableBuilder()
                .withName("SourceEntity").withLabel("Source Entities")
                .withColumns(newDataColumnBuilder().withName("name").withLabel("Name")
                        .withVisible(true).withDataFeature(sourceName).build())
                .build();
        sourceEntity.setTable(sourceTable);

        // Target entity UI elements
        TransferObjectView targetView = newTransferObjectViewBuilder()
                .withName("TargetEntityView").withLabel("Target Entity View").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("name").withLabel("Name")
                        .withDataFeature(targetName).withCol(6).build())
                .build();
        targetEntity.setView(targetView);

        TransferObjectForm targetForm = newTransferObjectFormBuilder()
                .withName("TargetEntityForm").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("name").withLabel("Name")
                        .withDataFeature(targetName).withCol(6).build())
                .build();
        targetEntity.setForm(targetForm);

        TransferObjectTable targetTable = newTransferObjectTableBuilder()
                .withName("TargetEntity").withLabel("Target Entities")
                .withColumns(newDataColumnBuilder().withName("name").withLabel("Name")
                        .withVisible(true).withDataFeature(targetName).build())
                .build();
        targetEntity.setTable(targetTable);

        // Actor type with accesses
        TransferObjectType application = newTransferObjectTypeBuilder()
                .withName("TestApplication").build();

        OneWayRelationMember appSources = newOneWayRelationMemberBuilder()
                .withName("sources").withTarget(sourceEntity)
                .withMemberType(MemberType.DERIVED).withRelationKind(RelationKind.AGGREGATION)
                .withGetterExpression("TestModel::SourceEntity")
                .withCreateable(true).withUpdateable(true).withDeleteable(true)
                .withLower(0).withUpper(-1).build();
        useTransferObjectType(application).withRelations(appSources).build();

        ActorType actor = newActorTypeBuilder()
                .withName("actor").withPrincipal(application).withRealm("sandbox").withManaged(false).build();
        useTransferObjectType(application).withActorType(actor).build();

        Access accessSource = newAccessBuilder()
                .withName("sources").withTarget(sourceEntity)
                .withLower(0).withUpper(-1).withCreateable(true).build();
        Access accessTarget = newAccessBuilder()
                .withName("targets").withTarget(targetEntity)
                .withLower(0).withUpper(-1).build();
        useActorType(actor).withAccesses(accessSource, accessTarget).build();

        return newModelBuilder()
                .withName("TestModel")
                .withElements(typesPackage(string, integer), sourceEntity, targetEntity, application, actor)
                .build();
    }

    /**
     * Task 1.3: Operation form table model.
     * Triggers DIFF-002 (orphan ActionDefinitions), CAT-4, BODY-6 (bulk/non-bulk ops).
     *
     * Structure: ActorType + EntityType with BoundOperation + OperationForm with Table
     */
    public static Model buildOperationFormTableModel() {
        StringType string = stringType();
        NumericType integer = integerType();

        // Entity with attributes
        DataMember itemName = newDataMemberBuilder()
                .withName("name").withMemberType(MemberType.STORED).withDataType(string).build();
        itemName.setBinding(itemName);

        DataMember itemCount = newDataMemberBuilder()
                .withName("count").withMemberType(MemberType.STORED).withDataType(integer).build();
        itemCount.setBinding(itemCount);

        EntityType item = newEntityTypeBuilder()
                .withName("Item")
                .withAttributes(itemName, itemCount)
                .build();
        item.setMapping(newMappingBuilder().withTarget(item).build());

        // Result transfer object
        DataMember resultMsg = newDataMemberBuilder()
                .withName("message").withMemberType(MemberType.TRANSIENT).withDataType(string).build();

        TransferObjectType result = newTransferObjectTypeBuilder()
                .withName("ProcessResult")
                .withAttributes(resultMsg)
                .build();

        // ProcessResult needs UI elements since it's used as operation output
        result.setView(newTransferObjectViewBuilder()
                .withName("ProcessResultView").withLabel("Process Result").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("message").withLabel("Message")
                        .withDataFeature(resultMsg).withCol(12).build())
                .build());
        result.setForm(newTransferObjectFormBuilder()
                .withName("ProcessResultForm").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("message").withLabel("Message")
                        .withDataFeature(resultMsg).withCol(12).build())
                .build());
        result.setTable(newTransferObjectTableBuilder()
                .withName("ProcessResult").withLabel("Process Results")
                .withColumns(newDataColumnBuilder().withName("message").withLabel("Message")
                        .withVisible(true).withDataFeature(resultMsg).build())
                .build());

        // Bound operation on entity
        Operation processOp = newOperationBuilder()
                .withName("process")
                .withOperationType(OperationType.INSTANCE)
                .withOutput(newParameterBuilder().withName("output").withTarget(result)
                        .withLower(1).withUpper(1).build())
                .withBinding("")
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .build();
        useEntityType(item).withOperations(processOp).build();

        // UI elements for item
        TransferObjectView itemView = newTransferObjectViewBuilder()
                .withName("ItemView").withLabel("Item View").withFrame(false)
                .withComponents(
                        newDataFieldBuilder().withName("name").withLabel("Name")
                                .withDataFeature(itemName).withCol(6).build(),
                        newDataFieldBuilder().withName("count").withLabel("Count")
                                .withDataFeature(itemCount).withCol(6).build(),
                        newOperationFormBuilder().withName("process").withLabel("Process")
                                .withCol(12).withStretch(Stretch.BOTH).withOperation("process").build())
                .build();
        item.setView(itemView);

        TransferObjectForm itemForm = newTransferObjectFormBuilder()
                .withName("ItemForm").withFrame(false)
                .withComponents(
                        newDataFieldBuilder().withName("name").withLabel("Name")
                                .withDataFeature(itemName).withCol(6).build(),
                        newDataFieldBuilder().withName("count").withLabel("Count")
                                .withDataFeature(itemCount).withCol(6).build())
                .build();
        item.setForm(itemForm);

        TransferObjectTable itemTable = newTransferObjectTableBuilder()
                .withName("Item").withLabel("Items")
                .withColumns(
                        newDataColumnBuilder().withName("name").withLabel("Name")
                                .withVisible(true).withDataFeature(itemName).build(),
                        newDataColumnBuilder().withName("count").withLabel("Count")
                                .withVisible(true).withDataFeature(itemCount).build())
                .build();
        item.setTable(itemTable);

        // Actor type
        TransferObjectType application = newTransferObjectTypeBuilder()
                .withName("TestApplication").build();

        OneWayRelationMember appItems = newOneWayRelationMemberBuilder()
                .withName("items").withTarget(item)
                .withMemberType(MemberType.DERIVED).withRelationKind(RelationKind.AGGREGATION)
                .withGetterExpression("TestModel::Item")
                .withCreateable(true).withUpdateable(true).withDeleteable(true)
                .withLower(0).withUpper(-1).build();
        useTransferObjectType(application).withRelations(appItems).build();

        ActorType actor = newActorTypeBuilder()
                .withName("actor").withPrincipal(application).withRealm("sandbox").withManaged(false).build();
        useTransferObjectType(application).withActorType(actor).build();

        Access access = newAccessBuilder()
                .withName("items").withTarget(item)
                .withLower(0).withUpper(-1).withCreateable(true).build();
        useActorType(actor).withAccesses(access).build();

        return newModelBuilder()
                .withName("TestModel")
                .withElements(typesPackage(string, integer), item, result, application, actor)
                .build();
    }

    /**
     * Task 1.4: Actor type navigation model.
     * Triggers BODY-1 (inline fallback paths in ActorTypeTransformations).
     *
     * Structure: ActorType with principal + Access elements
     */
    public static Model buildActorTypeNavigationModel() {
        StringType string = stringType();

        // Simple entity
        DataMember entityName = newDataMemberBuilder()
                .withName("name").withMemberType(MemberType.STORED).withDataType(string).build();
        entityName.setBinding(entityName);

        EntityType entity = newEntityTypeBuilder()
                .withName("NavEntity")
                .withAttributes(entityName)
                .build();
        entity.setMapping(newMappingBuilder().withTarget(entity).build());

        // UI for entity
        TransferObjectView entityView = newTransferObjectViewBuilder()
                .withName("NavEntityView").withLabel("Nav Entity View").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("name").withLabel("Name")
                        .withDataFeature(entityName).withCol(6).build())
                .build();
        entity.setView(entityView);

        TransferObjectForm entityForm = newTransferObjectFormBuilder()
                .withName("NavEntityForm").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("name").withLabel("Name")
                        .withDataFeature(entityName).withCol(6).build())
                .build();
        entity.setForm(entityForm);

        TransferObjectTable entityTable = newTransferObjectTableBuilder()
                .withName("NavEntity").withLabel("Nav Entities")
                .withColumns(newDataColumnBuilder().withName("name").withLabel("Name")
                        .withVisible(true).withDataFeature(entityName).build())
                .build();
        entity.setTable(entityTable);

        // Actor with principal
        TransferObjectType application = newTransferObjectTypeBuilder()
                .withName("NavApplication").build();

        OneWayRelationMember appEntities = newOneWayRelationMemberBuilder()
                .withName("entities").withTarget(entity)
                .withMemberType(MemberType.DERIVED).withRelationKind(RelationKind.AGGREGATION)
                .withGetterExpression("TestModel::NavEntity")
                .withCreateable(true).withUpdateable(true).withDeleteable(true)
                .withLower(0).withUpper(-1).build();
        useTransferObjectType(application).withRelations(appEntities).build();

        ActorType actor = newActorTypeBuilder()
                .withName("actor").withPrincipal(application).withRealm("sandbox").withManaged(false).build();
        useTransferObjectType(application).withActorType(actor).build();

        Access access = newAccessBuilder()
                .withName("entities").withTarget(entity)
                .withLower(0).withUpper(-1).withCreateable(true).build();
        useActorType(actor).withAccesses(access).build();

        return newModelBuilder()
                .withName("TestModel")
                .withElements(typesPackage(string), entity, application, actor)
                .build();
    }

    /**
     * Task 1.5: Form with properties model.
     * Triggers BODY-2 (missing titleFrom, annotations, formatValue) and BODY-3 (hardcoded values).
     *
     * Structure: EntityType with TransferObjectForm/Table + DataFields with columns
     */
    public static Model buildFormWithPropertiesModel() {
        StringType string = stringType();
        NumericType integer = integerType();
        DateType date = dateType();

        // Entity with varied data types
        DataMember name = newDataMemberBuilder()
                .withName("name").withMemberType(MemberType.STORED).withDataType(string).withRequired(true).build();
        name.setBinding(name);

        DataMember count = newDataMemberBuilder()
                .withName("count").withMemberType(MemberType.STORED).withDataType(integer).build();
        count.setBinding(count);

        DataMember created = newDataMemberBuilder()
                .withName("created").withMemberType(MemberType.STORED).withDataType(date).build();
        created.setBinding(created);

        EntityType entity = newEntityTypeBuilder()
                .withName("FormEntity")
                .withAttributes(name, count, created)
                .build();
        entity.setMapping(newMappingBuilder().withTarget(entity).build());

        // Form with data fields
        TransferObjectForm form = newTransferObjectFormBuilder()
                .withName("FormEntityForm").withFrame(false)
                .withComponents(
                        newDataFieldBuilder().withName("name").withLabel("Name")
                                .withIconName("text_fields").withDataFeature(name).withCol(6).build(),
                        newDataFieldBuilder().withName("count").withLabel("Count")
                                .withIconName("dialpad").withDataFeature(count).withCol(3).build(),
                        newDataFieldBuilder().withName("created").withLabel("Created")
                                .withIconName("calendar_today").withDataFeature(created).withCol(3).build())
                .build();
        entity.setForm(form);

        // View
        TransferObjectView view = newTransferObjectViewBuilder()
                .withName("FormEntityView").withLabel("Form Entity View").withFrame(false)
                .withComponents(
                        newDataFieldBuilder().withName("name").withLabel("Name")
                                .withDataFeature(name).withCol(6).build(),
                        newDataFieldBuilder().withName("count").withLabel("Count")
                                .withDataFeature(count).withCol(3).build(),
                        newDataFieldBuilder().withName("created").withLabel("Created")
                                .withDataFeature(created).withCol(3).build())
                .build();
        entity.setView(view);

        // Table with columns
        TransferObjectTable table = newTransferObjectTableBuilder()
                .withName("FormEntity").withLabel("Form Entities")
                .withColumns(
                        newDataColumnBuilder().withName("name").withLabel("Name")
                                .withVisible(true).withDataFeature(name).build(),
                        newDataColumnBuilder().withName("count").withLabel("Count")
                                .withVisible(true).withDataFeature(count).build(),
                        newDataColumnBuilder().withName("created").withLabel("Created")
                                .withVisible(true).withDataFeature(created).build())
                .build();
        entity.setTable(table);

        // Actor
        TransferObjectType application = newTransferObjectTypeBuilder()
                .withName("TestApplication").build();

        OneWayRelationMember appEntities = newOneWayRelationMemberBuilder()
                .withName("entities").withTarget(entity)
                .withMemberType(MemberType.DERIVED).withRelationKind(RelationKind.AGGREGATION)
                .withGetterExpression("TestModel::FormEntity")
                .withCreateable(true).withUpdateable(true).withDeleteable(true)
                .withLower(0).withUpper(-1).build();
        useTransferObjectType(application).withRelations(appEntities).build();

        ActorType actor = newActorTypeBuilder()
                .withName("actor").withPrincipal(application).withRealm("sandbox").withManaged(false).build();
        useTransferObjectType(application).withActorType(actor).build();

        Access access = newAccessBuilder()
                .withName("entities").withTarget(entity)
                .withLower(0).withUpper(-1).withCreateable(true).build();
        useActorType(actor).withAccesses(access).build();

        return newModelBuilder()
                .withName("TestModel")
                .withElements(typesPackage(string, integer, date), entity, application, actor)
                .build();
    }

    /**
     * Task 1.6: Nested group model.
     * Triggers BODY-3 (getEffectiveJustify/Align).
     *
     * Structure: EntityType with nested Groups (justify/align set) + DataFields
     */
    public static Model buildNestedGroupModel() {
        StringType string = stringType();

        DataMember field1 = newDataMemberBuilder()
                .withName("field1").withMemberType(MemberType.STORED).withDataType(string).build();
        field1.setBinding(field1);

        DataMember field2 = newDataMemberBuilder()
                .withName("field2").withMemberType(MemberType.STORED).withDataType(string).build();
        field2.setBinding(field2);

        EntityType entity = newEntityTypeBuilder()
                .withName("GroupEntity")
                .withAttributes(field1, field2)
                .build();
        entity.setMapping(newMappingBuilder().withTarget(entity).build());

        // Form with nested groups that have justify/align set
        Group innerGroup = newGroupBuilder()
                .withName("innerGroup")
                .withLabel("Inner Group")
                .withCol(12)
                .withHorizontal(Horizontal.CENTER)
                .withVertical(Vertical.CENTER)
                .withComponents(
                        newDataFieldBuilder().withName("field2").withLabel("Field 2")
                                .withDataFeature(field2).withCol(6).build())
                .build();

        Group outerGroup = newGroupBuilder()
                .withName("outerGroup")
                .withLabel("Outer Group")
                .withCol(12)
                .withHorizontal(Horizontal.LEFT)
                .withVertical(Vertical.TOP)
                .withComponents(
                        newDataFieldBuilder().withName("field1").withLabel("Field 1")
                                .withDataFeature(field1).withCol(6).build(),
                        innerGroup)
                .build();

        TransferObjectForm form = newTransferObjectFormBuilder()
                .withName("GroupEntityForm").withFrame(false)
                .withComponents(outerGroup)
                .build();
        entity.setForm(form);

        // Simple view and table
        TransferObjectView view = newTransferObjectViewBuilder()
                .withName("GroupEntityView").withLabel("Group Entity View").withFrame(false)
                .withComponents(
                        newDataFieldBuilder().withName("field1").withLabel("Field 1")
                                .withDataFeature(field1).withCol(6).build(),
                        newDataFieldBuilder().withName("field2").withLabel("Field 2")
                                .withDataFeature(field2).withCol(6).build())
                .build();
        entity.setView(view);

        TransferObjectTable table = newTransferObjectTableBuilder()
                .withName("GroupEntity").withLabel("Group Entities")
                .withColumns(
                        newDataColumnBuilder().withName("field1").withLabel("Field 1")
                                .withVisible(true).withDataFeature(field1).build(),
                        newDataColumnBuilder().withName("field2").withLabel("Field 2")
                                .withVisible(true).withDataFeature(field2).build())
                .build();
        entity.setTable(table);

        // Actor
        TransferObjectType application = newTransferObjectTypeBuilder()
                .withName("TestApplication").build();

        OneWayRelationMember appEntities = newOneWayRelationMemberBuilder()
                .withName("entities").withTarget(entity)
                .withMemberType(MemberType.DERIVED).withRelationKind(RelationKind.AGGREGATION)
                .withGetterExpression("TestModel::GroupEntity")
                .withCreateable(true).withUpdateable(true).withDeleteable(true)
                .withLower(0).withUpper(-1).build();
        useTransferObjectType(application).withRelations(appEntities).build();

        ActorType actor = newActorTypeBuilder()
                .withName("actor").withPrincipal(application).withRealm("sandbox").withManaged(false).build();
        useTransferObjectType(application).withActorType(actor).build();

        Access access = newAccessBuilder()
                .withName("entities").withTarget(entity)
                .withLower(0).withUpper(-1).withCreateable(true).build();
        useActorType(actor).withAccesses(access).build();

        return newModelBuilder()
                .withName("TestModel")
                .withElements(typesPackage(string), entity, application, actor)
                .build();
    }

    /**
     * Task 1.7: Data type attribute model.
     * Triggers BODY-5 (equivalent targets) and CAT-3 (discriminated calls).
     *
     * Structure: EntityType with various DataType attributes + RelationFeature with annotations
     */
    public static Model buildDataTypeAttributeModel() {
        StringType string = stringType();
        NumericType integer = integerType();
        BooleanType bool = booleanType();

        // Entity with multiple data types
        DataMember nameAttr = newDataMemberBuilder()
                .withName("name").withMemberType(MemberType.STORED).withDataType(string).withRequired(true).build();
        nameAttr.setBinding(nameAttr);

        DataMember countAttr = newDataMemberBuilder()
                .withName("count").withMemberType(MemberType.STORED).withDataType(integer).build();
        countAttr.setBinding(countAttr);

        DataMember activeAttr = newDataMemberBuilder()
                .withName("active").withMemberType(MemberType.STORED).withDataType(bool).build();
        activeAttr.setBinding(activeAttr);

        // Related entity
        DataMember relatedName = newDataMemberBuilder()
                .withName("name").withMemberType(MemberType.STORED).withDataType(string).build();
        relatedName.setBinding(relatedName);

        EntityType relatedEntity = newEntityTypeBuilder()
                .withName("RelatedEntity")
                .withAttributes(relatedName)
                .build();
        relatedEntity.setMapping(newMappingBuilder().withTarget(relatedEntity).build());

        // Relation
        OneWayRelationMember relation = newOneWayRelationMemberBuilder()
                .withName("related").withTarget(relatedEntity)
                .withMemberType(MemberType.STORED).withRelationKind(RelationKind.ASSOCIATION)
                .withLower(0).withUpper(-1).build();
        relation.setBinding(relation);

        EntityType mainEntity = newEntityTypeBuilder()
                .withName("MainEntity")
                .withAttributes(nameAttr, countAttr, activeAttr)
                .withRelations(relation)
                .build();
        mainEntity.setMapping(newMappingBuilder().withTarget(mainEntity).build());

        // UI for related entity
        TransferObjectView relView = newTransferObjectViewBuilder()
                .withName("RelatedEntityView").withLabel("Related Entity View").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("name").withLabel("Name")
                        .withDataFeature(relatedName).withCol(6).build())
                .build();
        relatedEntity.setView(relView);
        relatedEntity.setForm(newTransferObjectFormBuilder().withName("RelatedEntityForm").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("name").withLabel("Name")
                        .withDataFeature(relatedName).withCol(6).build()).build());
        relatedEntity.setTable(newTransferObjectTableBuilder().withName("RelatedEntity").withLabel("Related Entities")
                .withColumns(newDataColumnBuilder().withName("name").withLabel("Name")
                        .withVisible(true).withDataFeature(relatedName).build()).build());

        // UI for main entity with tabular reference
        TabularReferenceField tabRef = newTabularReferenceFieldBuilder()
                .withName("related").withLabel("Related").withRelationFeature(relation).withCol(12)
                .withColumns(newDataColumnBuilder().withName("name").withLabel("Name")
                        .withVisible(true).withDataFeature(relatedName).build())
                .build();

        TransferObjectView mainView = newTransferObjectViewBuilder()
                .withName("MainEntityView").withLabel("Main Entity View").withFrame(false)
                .withComponents(
                        newDataFieldBuilder().withName("name").withLabel("Name")
                                .withDataFeature(nameAttr).withCol(4).build(),
                        newDataFieldBuilder().withName("count").withLabel("Count")
                                .withDataFeature(countAttr).withCol(4).build(),
                        newDataFieldBuilder().withName("active").withLabel("Active")
                                .withDataFeature(activeAttr).withCol(4).build(),
                        tabRef)
                .build();
        mainEntity.setView(mainView);

        mainEntity.setForm(newTransferObjectFormBuilder().withName("MainEntityForm").withFrame(false)
                .withComponents(
                        newDataFieldBuilder().withName("name").withLabel("Name")
                                .withDataFeature(nameAttr).withCol(4).build(),
                        newDataFieldBuilder().withName("count").withLabel("Count")
                                .withDataFeature(countAttr).withCol(4).build(),
                        newDataFieldBuilder().withName("active").withLabel("Active")
                                .withDataFeature(activeAttr).withCol(4).build())
                .build());

        mainEntity.setTable(newTransferObjectTableBuilder().withName("MainEntity").withLabel("Main Entities")
                .withColumns(
                        newDataColumnBuilder().withName("name").withLabel("Name")
                                .withVisible(true).withDataFeature(nameAttr).build(),
                        newDataColumnBuilder().withName("count").withLabel("Count")
                                .withVisible(true).withDataFeature(countAttr).build(),
                        newDataColumnBuilder().withName("active").withLabel("Active")
                                .withVisible(true).withDataFeature(activeAttr).build())
                .build());

        // Actor
        TransferObjectType application = newTransferObjectTypeBuilder()
                .withName("TestApplication").build();

        OneWayRelationMember appMains = newOneWayRelationMemberBuilder()
                .withName("mains").withTarget(mainEntity)
                .withMemberType(MemberType.DERIVED).withRelationKind(RelationKind.AGGREGATION)
                .withGetterExpression("TestModel::MainEntity")
                .withCreateable(true).withUpdateable(true).withDeleteable(true)
                .withLower(0).withUpper(-1).build();
        useTransferObjectType(application).withRelations(appMains).build();

        ActorType actor = newActorTypeBuilder()
                .withName("actor").withPrincipal(application).withRealm("sandbox").withManaged(false).build();
        useTransferObjectType(application).withActorType(actor).build();

        Access accessMain = newAccessBuilder()
                .withName("mains").withTarget(mainEntity)
                .withLower(0).withUpper(-1).withCreateable(true).build();
        Access accessRelated = newAccessBuilder()
                .withName("relateds").withTarget(relatedEntity)
                .withLower(0).withUpper(-1).build();
        useActorType(actor).withAccesses(accessMain, accessRelated).build();

        return newModelBuilder()
                .withName("TestModel")
                .withElements(typesPackage(string, integer, bool), mainEntity, relatedEntity, application, actor)
                .build();
    }

    /**
     * Task 1.8: Multi-operation model.
     * Triggers CAT-3 (equivalentDiscriminated with .class).
     *
     * Structure: EntityType with multiple BoundOperations on same TabularReferenceField
     */
    public static Model buildMultiOperationModel() {
        StringType string = stringType();
        NumericType integer = integerType();

        // Target entity for relations
        DataMember targetName = newDataMemberBuilder()
                .withName("name").withMemberType(MemberType.STORED).withDataType(string).build();
        targetName.setBinding(targetName);

        EntityType targetEntity = newEntityTypeBuilder()
                .withName("OpTarget")
                .withAttributes(targetName)
                .build();
        targetEntity.setMapping(newMappingBuilder().withTarget(targetEntity).build());

        // Main entity with multiple operations
        DataMember mainName = newDataMemberBuilder()
                .withName("name").withMemberType(MemberType.STORED).withDataType(string).build();
        mainName.setBinding(mainName);

        OneWayRelationMember targets = newOneWayRelationMemberBuilder()
                .withName("targets").withTarget(targetEntity)
                .withMemberType(MemberType.STORED).withRelationKind(RelationKind.COMPOSITION)
                .withCreateable(true).withUpdateable(true).withDeleteable(true)
                .withLower(0).withUpper(-1).build();
        targets.setBinding(targets);

        // Multiple operations
        Operation op1 = newOperationBuilder()
                .withName("processA").withOperationType(OperationType.INSTANCE)
                .withBinding("")
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .build();

        Operation op2 = newOperationBuilder()
                .withName("processB").withOperationType(OperationType.INSTANCE)
                .withBinding("")
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .build();

        EntityType mainEntity = newEntityTypeBuilder()
                .withName("OpMain")
                .withAttributes(mainName)
                .withRelations(targets)
                .withOperations(op1, op2)
                .build();
        mainEntity.setMapping(newMappingBuilder().withTarget(mainEntity).build());

        // UI for target
        targetEntity.setView(newTransferObjectViewBuilder()
                .withName("OpTargetView").withLabel("Op Target View").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("name").withLabel("Name")
                        .withDataFeature(targetName).withCol(6).build()).build());
        targetEntity.setForm(newTransferObjectFormBuilder().withName("OpTargetForm").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("name").withLabel("Name")
                        .withDataFeature(targetName).withCol(6).build()).build());
        targetEntity.setTable(newTransferObjectTableBuilder().withName("OpTarget").withLabel("Op Targets")
                .withColumns(newDataColumnBuilder().withName("name").withLabel("Name")
                        .withVisible(true).withDataFeature(targetName).build()).build());

        // UI for main entity with tabular reference + operations
        TabularReferenceField tabRef = newTabularReferenceFieldBuilder()
                .withName("targets").withLabel("Targets").withRelationFeature(targets).withCol(12)
                .withColumns(newDataColumnBuilder().withName("name").withLabel("Name")
                        .withVisible(true).withDataFeature(targetName).build())
                .build();

        mainEntity.setView(newTransferObjectViewBuilder()
                .withName("OpMainView").withLabel("Op Main View").withFrame(false)
                .withComponents(
                        newDataFieldBuilder().withName("name").withLabel("Name")
                                .withDataFeature(mainName).withCol(6).build(),
                        tabRef,
                        newOperationFormBuilder().withName("processA").withLabel("Process A")
                                .withCol(6).withStretch(Stretch.BOTH).withOperation("processA").build(),
                        newOperationFormBuilder().withName("processB").withLabel("Process B")
                                .withCol(6).withStretch(Stretch.BOTH).withOperation("processB").build())
                .build());
        mainEntity.setForm(newTransferObjectFormBuilder().withName("OpMainForm").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("name").withLabel("Name")
                        .withDataFeature(mainName).withCol(6).build()).build());
        mainEntity.setTable(newTransferObjectTableBuilder().withName("OpMain").withLabel("Op Mains")
                .withColumns(newDataColumnBuilder().withName("name").withLabel("Name")
                        .withVisible(true).withDataFeature(mainName).build()).build());

        // Actor
        TransferObjectType application = newTransferObjectTypeBuilder()
                .withName("TestApplication").build();

        OneWayRelationMember appMains = newOneWayRelationMemberBuilder()
                .withName("mains").withTarget(mainEntity)
                .withMemberType(MemberType.DERIVED).withRelationKind(RelationKind.AGGREGATION)
                .withGetterExpression("TestModel::OpMain")
                .withCreateable(true).withUpdateable(true).withDeleteable(true)
                .withLower(0).withUpper(-1).build();
        useTransferObjectType(application).withRelations(appMains).build();

        ActorType actor = newActorTypeBuilder()
                .withName("actor").withPrincipal(application).withRealm("sandbox").withManaged(false).build();
        useTransferObjectType(application).withActorType(actor).build();

        Access access = newAccessBuilder()
                .withName("mains").withTarget(mainEntity)
                .withLower(0).withUpper(-1).withCreateable(true).build();
        Access accessTarget = newAccessBuilder()
                .withName("targets").withTarget(targetEntity)
                .withLower(0).withUpper(-1).build();
        useActorType(actor).withAccesses(access, accessTarget).build();

        return newModelBuilder()
                .withName("TestModel")
                .withElements(typesPackage(string, integer), mainEntity, targetEntity, application, actor)
                .build();
    }

    /**
     * PROB-1 (correctness test): RelationFeature with createable=true + target has form defined.
     *
     * Verifies that both ETL and Zeta generate the Create::Open action on AddSelectorPage
     * when the target entity has a form defined and the relation is createable.
     * Initially suspected a Zeta bug (EsmClassExtensions.isFormDefined direct call), but
     * confirmed both transformations produce identical output — this is a GREEN test.
     */
    public static Model buildRelationWithCreateSupportedModel() {
        StringType string = stringType();

        // Child entity with a form (makes isFormDefined()=true)
        DataMember childName = newDataMemberBuilder()
                .withName("name").withMemberType(MemberType.STORED).withDataType(string).build();
        childName.setBinding(childName);

        EntityType childEntity = newEntityTypeBuilder()
                .withName("ChildEntity")
                .withAttributes(childName)
                .build();
        childEntity.setMapping(newMappingBuilder().withTarget(childEntity).build());
        childEntity.setView(newTransferObjectViewBuilder()
                .withName("ChildEntityView").withLabel("Child Entity View").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("name").withLabel("Name")
                        .withDataFeature(childName).withCol(6).build())
                .build());
        childEntity.setForm(newTransferObjectFormBuilder()
                .withName("ChildEntityForm").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("name").withLabel("Name")
                        .withDataFeature(childName).withCol(6).build())
                .build());
        childEntity.setTable(newTransferObjectTableBuilder()
                .withName("ChildEntity").withLabel("Child Entities")
                .withColumns(newDataColumnBuilder().withName("name").withLabel("Name")
                        .withVisible(true).withDataFeature(childName).build())
                .build());

        // Parent entity with multi-valued ASSOCIATION relation (createable=true) to child
        DataMember parentName = newDataMemberBuilder()
                .withName("name").withMemberType(MemberType.STORED).withDataType(string).build();
        parentName.setBinding(parentName);

        OneWayRelationMember childrenRelation = newOneWayRelationMemberBuilder()
                .withName("children")
                .withTarget(childEntity)
                .withMemberType(MemberType.STORED)
                .withRelationKind(RelationKind.ASSOCIATION)
                .withLower(0)
                .withUpper(-1)  // multi-valued → triggers AddSelector page
                .withCreateable(true)  // makes isCreateSupported()=true
                .build();
        childrenRelation.setBinding(childrenRelation);

        EntityType parentEntity = newEntityTypeBuilder()
                .withName("ParentEntity")
                .withAttributes(parentName)
                .withRelations(childrenRelation)
                .build();
        parentEntity.setMapping(newMappingBuilder().withTarget(parentEntity).build());

        // View for parent with TabularReferenceField (triggers AddSelectorPage creation)
        TabularReferenceField tabRef = newTabularReferenceFieldBuilder()
                .withName("children").withLabel("Children").withRelationFeature(childrenRelation).withCol(12)
                .withColumns(newDataColumnBuilder().withName("name").withLabel("Name")
                        .withVisible(true).withDataFeature(childName).build())
                .build();

        parentEntity.setView(newTransferObjectViewBuilder()
                .withName("ParentEntityView").withLabel("Parent Entity View").withFrame(false)
                .withComponents(
                        newDataFieldBuilder().withName("name").withLabel("Name")
                                .withDataFeature(parentName).withCol(6).build(),
                        tabRef)
                .build());
        parentEntity.setForm(newTransferObjectFormBuilder()
                .withName("ParentEntityForm").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("name").withLabel("Name")
                        .withDataFeature(parentName).withCol(6).build())
                .build());
        parentEntity.setTable(newTransferObjectTableBuilder()
                .withName("ParentEntity").withLabel("Parent Entities")
                .withColumns(newDataColumnBuilder().withName("name").withLabel("Name")
                        .withVisible(true).withDataFeature(parentName).build())
                .build());

        // Actor
        TransferObjectType application = newTransferObjectTypeBuilder()
                .withName("TestApplication").build();

        OneWayRelationMember appParents = newOneWayRelationMemberBuilder()
                .withName("parents").withTarget(parentEntity)
                .withMemberType(MemberType.DERIVED).withRelationKind(RelationKind.AGGREGATION)
                .withGetterExpression("TestModel::ParentEntity")
                .withCreateable(true).withUpdateable(true).withDeleteable(true)
                .withLower(0).withUpper(-1).build();
        useTransferObjectType(application).withRelations(appParents).build();

        ActorType actor = newActorTypeBuilder()
                .withName("actor").withPrincipal(application).withRealm("sandbox").withManaged(false).build();
        useTransferObjectType(application).withActorType(actor).build();

        Access accessParent = newAccessBuilder()
                .withName("parents").withTarget(parentEntity)
                .withLower(0).withUpper(-1).withCreateable(true).build();
        Access accessChild = newAccessBuilder()
                .withName("children").withTarget(childEntity)
                .withLower(0).withUpper(-1).build();
        useActorType(actor).withAccesses(accessParent, accessChild).build();

        return newModelBuilder()
                .withName("TestModel")
                .withElements(typesPackage(string), parentEntity, childEntity, application, actor)
                .build();
    }

    /**
     * PROB-3: ActionButton with action=VIRTUAL inside a TransferObjectView.
     *
     * Triggers the missing VIRTUAL branch in Zeta's ActionButtonTransformations.
     * ETL sets actionDefinition=CustomActionDefinition(actionName="VIRTUAL") and
     * buttonStyle="contained"; Zeta's else block does nothing.
     */
    public static Model buildVirtualActionButtonModel() {
        StringType string = stringType();

        DataMember entityName = newDataMemberBuilder()
                .withName("name").withMemberType(MemberType.STORED).withDataType(string).build();
        entityName.setBinding(entityName);

        EntityType entity = newEntityTypeBuilder()
                .withName("ButtonEntity")
                .withAttributes(entityName)
                .build();
        entity.setMapping(newMappingBuilder().withTarget(entity).build());

        // View with a VIRTUAL ActionButton
        entity.setView(newTransferObjectViewBuilder()
                .withName("ButtonEntityView").withLabel("Button Entity View").withFrame(false)
                .withComponents(
                        newDataFieldBuilder().withName("name").withLabel("Name")
                                .withDataFeature(entityName).withCol(10).build(),
                        newActionButtonBuilder()
                                .withName("doVirtual").withLabel("Do Virtual")
                                .withAction(Action.VIRTUAL)
                                .withCol(2)
                                .build())
                .build());
        entity.setForm(newTransferObjectFormBuilder()
                .withName("ButtonEntityForm").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("name").withLabel("Name")
                        .withDataFeature(entityName).withCol(6).build())
                .build());
        entity.setTable(newTransferObjectTableBuilder()
                .withName("ButtonEntity").withLabel("Button Entities")
                .withColumns(newDataColumnBuilder().withName("name").withLabel("Name")
                        .withVisible(true).withDataFeature(entityName).build())
                .build());

        // Actor
        TransferObjectType application = newTransferObjectTypeBuilder()
                .withName("TestApplication").build();

        OneWayRelationMember appEntities = newOneWayRelationMemberBuilder()
                .withName("entities").withTarget(entity)
                .withMemberType(MemberType.DERIVED).withRelationKind(RelationKind.AGGREGATION)
                .withGetterExpression("TestModel::ButtonEntity")
                .withCreateable(true).withUpdateable(true).withDeleteable(true)
                .withLower(0).withUpper(-1).build();
        useTransferObjectType(application).withRelations(appEntities).build();

        ActorType actor = newActorTypeBuilder()
                .withName("actor").withPrincipal(application).withRealm("sandbox").withManaged(false).build();
        useTransferObjectType(application).withActorType(actor).build();

        Access access = newAccessBuilder()
                .withName("entities").withTarget(entity)
                .withLower(0).withUpper(-1).withCreateable(true).build();
        useActorType(actor).withAccesses(access).build();

        return newModelBuilder()
                .withName("TestModel")
                .withElements(typesPackage(string), entity, application, actor)
                .build();
    }

    /**
     * PROB-4: TransferObjectTable with non-bulk TableOperation.
     *
     * Triggers the orphaned ParameterlessCallOperationActionDefinition in Zeta's
     * OperationFormTableTableOperationCallTransformations: the action definition is
     * created but not attached to a containing element.
     */
    public static Model buildNonBulkTableOperationModel() {
        StringType string = stringType();

        DataMember entityName = newDataMemberBuilder()
                .withName("name").withMemberType(MemberType.STORED).withDataType(string).build();
        entityName.setBinding(entityName);

        EntityType entity = newEntityTypeBuilder()
                .withName("OpEntity")
                .withAttributes(entityName)
                .build();
        entity.setMapping(newMappingBuilder().withTarget(entity).build());

        // Static operation (no input, no output) — EVL requires non-bulk TableOperation in TransferObjectTable to be STATIC
        Operation doAction = newOperationBuilder()
                .withName("doAction")
                .withOperationType(OperationType.STATIC)
                .withBinding("")
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .build();
        useEntityType(entity).withOperations(doAction).build();

        // OperationForm referencing the operation (used inside the TableOperation)
        OperationForm opForm = newOperationFormBuilder()
                .withName("doAction").withLabel("Do Action")
                .withCol(12).withStretch(Stretch.BOTH)
                .withOperation("doAction")
                .build();

        // Table with non-bulk TableOperation containing the OperationForm
        // NOTE: withOperation(doAction) is required — getOperationReference() on OperationForm
        // returns tableOperation.getOperation() directly when inside a TableOperation
        TransferObjectTable table = newTransferObjectTableBuilder()
                .withName("OpEntity").withLabel("Op Entities")
                .withColumns(newDataColumnBuilder().withName("name").withLabel("Name")
                        .withVisible(true).withDataFeature(entityName).build())
                .withTableOperations(newTableOperationBuilder()
                        .withName("doAction").withLabel("Do Action")
                        .withIsBulk(false)    // non-bulk → OperationFormTableNonBulkCallActionDefinition
                        .withOperation(doAction)  // required for getOperationReference() resolution
                        .withOperationForm(opForm)
                        .build())
                .build();
        entity.setTable(table);

        entity.setView(newTransferObjectViewBuilder()
                .withName("OpEntityView").withLabel("Op Entity View").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("name").withLabel("Name")
                        .withDataFeature(entityName).withCol(6).build())
                .build());
        entity.setForm(newTransferObjectFormBuilder()
                .withName("OpEntityForm").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("name").withLabel("Name")
                        .withDataFeature(entityName).withCol(6).build())
                .build());

        // Actor
        TransferObjectType application = newTransferObjectTypeBuilder()
                .withName("TestApplication").build();

        OneWayRelationMember appEntities = newOneWayRelationMemberBuilder()
                .withName("entities").withTarget(entity)
                .withMemberType(MemberType.DERIVED).withRelationKind(RelationKind.AGGREGATION)
                .withGetterExpression("TestModel::OpEntity")
                .withCreateable(true).withUpdateable(true).withDeleteable(true)
                .withLower(0).withUpper(-1).build();
        useTransferObjectType(application).withRelations(appEntities).build();

        ActorType actor = newActorTypeBuilder()
                .withName("actor").withPrincipal(application).withRealm("sandbox").withManaged(false).build();
        useTransferObjectType(application).withActorType(actor).build();

        Access access = newAccessBuilder()
                .withName("entities").withTarget(entity)
                .withLower(0).withUpper(-1).withCreateable(true).build();
        useActorType(actor).withAccesses(access).build();

        return newModelBuilder()
                .withName("TestModel")
                .withElements(typesPackage(string), entity, application, actor)
                .build();
    }

    /**
     * PROB-5: LinkSetSelector Create::Open action missing in Zeta.
     *
     * Triggers the link-set-selector path (single-valued ASSOCIATION relation with
     * setSupported=true and createable=true). In ETL, calculateActions calls
     * self.equivalent("TabularReferenceFieldLinkSetSelectorTableCreateOpenAction") which
     * succeeds. In Zeta no @TransformRule with that name exists so it returns null.
     *
     * Structure: ActorType → OwnerEntity (has view), OwnerEntity has single-valued
     * ASSOCIATION relation to LinkedEntity (setable=true, createable=true),
     * LinkedEntity has view, form, and table.
     */
    public static Model buildLinkSetSelectorCreateSupportedModel() {
        StringType string = stringType();

        // LinkedEntity — must have form, view and table
        DataMember linkedName = newDataMemberBuilder()
                .withName("name").withMemberType(MemberType.STORED).withDataType(string).build();
        linkedName.setBinding(linkedName);

        EntityType linkedEntity = newEntityTypeBuilder()
                .withName("LinkedEntity")
                .withAttributes(linkedName)
                .build();
        linkedEntity.setMapping(newMappingBuilder().withTarget(linkedEntity).build());
        linkedEntity.setView(newTransferObjectViewBuilder()
                .withName("LinkedEntityView").withLabel("Linked Entity View").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("name").withLabel("Name")
                        .withDataFeature(linkedName).withCol(6).build())
                .build());
        linkedEntity.setForm(newTransferObjectFormBuilder()
                .withName("LinkedEntityForm").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("name").withLabel("Name")
                        .withDataFeature(linkedName).withCol(6).build())
                .build());
        linkedEntity.setTable(newTransferObjectTableBuilder()
                .withName("LinkedEntity").withLabel("Linked Entities")
                .withColumns(newDataColumnBuilder().withName("name").withLabel("Name")
                        .withVisible(true).withDataFeature(linkedName).build())
                .build());

        // OwnerEntity with single-valued (upper=1) ASSOCIATION relation — setable + createable
        DataMember ownerName = newDataMemberBuilder()
                .withName("name").withMemberType(MemberType.STORED).withDataType(string).build();
        ownerName.setBinding(ownerName);

        OneWayRelationMember linkedRelation = newOneWayRelationMemberBuilder()
                .withName("linked")
                .withTarget(linkedEntity)
                .withMemberType(MemberType.STORED)
                .withRelationKind(RelationKind.ASSOCIATION)
                .withLower(0)
                .withUpper(1)           // single-valued → link branch (LinkSetSelector path)
                .withCreateable(true)   // isCreateSupported() = true → triggers Create::Open action
                .build();
        linkedRelation.setBinding(linkedRelation);

        EntityType ownerEntity = newEntityTypeBuilder()
                .withName("OwnerEntity")
                .withAttributes(ownerName)
                .withRelations(linkedRelation)
                .build();
        ownerEntity.setMapping(newMappingBuilder().withTarget(ownerEntity).build());

        // TabularReferenceField referencing the single-valued relation
        TabularReferenceField tabRef = newTabularReferenceFieldBuilder()
                .withName("linked").withLabel("Linked").withRelationFeature(linkedRelation).withCol(12)
                .withColumns(newDataColumnBuilder().withName("name").withLabel("Name")
                        .withVisible(true).withDataFeature(linkedName).build())
                .build();

        ownerEntity.setView(newTransferObjectViewBuilder()
                .withName("OwnerEntityView").withLabel("Owner Entity View").withFrame(false)
                .withComponents(
                        newDataFieldBuilder().withName("name").withLabel("Name")
                                .withDataFeature(ownerName).withCol(6).build(),
                        tabRef)
                .build());
        ownerEntity.setForm(newTransferObjectFormBuilder()
                .withName("OwnerEntityForm").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("name").withLabel("Name")
                        .withDataFeature(ownerName).withCol(6).build())
                .build());
        ownerEntity.setTable(newTransferObjectTableBuilder()
                .withName("OwnerEntity").withLabel("Owner Entities")
                .withColumns(newDataColumnBuilder().withName("name").withLabel("Name")
                        .withVisible(true).withDataFeature(ownerName).build())
                .build());

        // Actor
        TransferObjectType application = newTransferObjectTypeBuilder()
                .withName("TestApplication").build();

        OneWayRelationMember appOwners = newOneWayRelationMemberBuilder()
                .withName("owners").withTarget(ownerEntity)
                .withMemberType(MemberType.DERIVED).withRelationKind(RelationKind.AGGREGATION)
                .withGetterExpression("TestModel::OwnerEntity")
                .withCreateable(true).withUpdateable(true).withDeleteable(true)
                .withLower(0).withUpper(-1).build();
        useTransferObjectType(application).withRelations(appOwners).build();

        ActorType actor = newActorTypeBuilder()
                .withName("actor").withPrincipal(application).withRealm("sandbox").withManaged(false).build();
        useTransferObjectType(application).withActorType(actor).build();

        Access accessOwner = newAccessBuilder()
                .withName("owners").withTarget(ownerEntity)
                .withLower(0).withUpper(-1).withCreateable(true).build();
        Access accessLinked = newAccessBuilder()
                .withName("linked").withTarget(linkedEntity)
                .withLower(0).withUpper(-1).build();
        useActorType(actor).withAccesses(accessOwner, accessLinked).build();

        return newModelBuilder()
                .withName("TestModel")
                .withElements(typesPackage(string), ownerEntity, linkedEntity, application, actor)
                .build();
    }

    /**
     * BUG-B: Table with additionalMaskFeatures set.
     * Zeta was adding additionalMaskAttributes twice (once in abstract TABULAR rule,
     * once in concrete TabularReferenceFieldRelationDefinedTable rule).
     *
     * Structure: Actor → EntityType E1 with email attribute, table with additionalMaskFeatures=[email]
     */
    public static Model buildTableWithAdditionalMaskFeaturesModel() {
        StringType string = stringType();

        DataMember email = newDataMemberBuilder()
                .withName("email").withMemberType(MemberType.STORED).withDataType(string).build();
        email.setBinding(email);

        EntityType entity = newEntityTypeBuilder()
                .withName("E1")
                .withAttributes(email)
                .build();
        entity.setMapping(newMappingBuilder().withTarget(entity).build());

        entity.setView(newTransferObjectViewBuilder()
                .withName("E1View").withLabel("E1 View").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("email").withLabel("Email")
                        .withDataFeature(email).withCol(6).build())
                .build());
        entity.setForm(newTransferObjectFormBuilder()
                .withName("E1Form").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("email").withLabel("Email")
                        .withDataFeature(email).withCol(6).build())
                .build());
        entity.setTable(newTransferObjectTableBuilder()
                .withName("E1").withLabel("E1s")
                .withColumns(newDataColumnBuilder().withName("email").withLabel("Email")
                        .withVisible(true).withDataFeature(email).build())
                .withAdditionalMaskFeatures(email)
                .build());

        TransferObjectType application = newTransferObjectTypeBuilder()
                .withName("TestApplication").build();

        OneWayRelationMember appItems = newOneWayRelationMemberBuilder()
                .withName("items").withTarget(entity)
                .withMemberType(MemberType.DERIVED).withRelationKind(RelationKind.AGGREGATION)
                .withGetterExpression("TestModel::E1")
                .withCreateable(true).withUpdateable(true).withDeleteable(true)
                .withLower(0).withUpper(-1).build();
        useTransferObjectType(application).withRelations(appItems).build();

        ActorType actor = newActorTypeBuilder()
                .withName("actor").withPrincipal(application).withRealm("sandbox").withManaged(false).build();
        useTransferObjectType(application).withActorType(actor).build();

        Access access = newAccessBuilder()
                .withName("items").withTarget(entity)
                .withLower(0).withUpper(-1).withCreateable(true).build();
        useActorType(actor).withAccesses(access).build();

        return newModelBuilder()
                .withName("TestModel")
                .withElements(typesPackage(string), entity, application, actor)
                .build();
    }

    /**
     * Column pinning: a table with a LEFT, a RIGHT and an unpinned column. ETL and Zeta must emit the same UI pinned values.
     */
    public static Model buildPinnedColumnsModel() {
        StringType string = stringType();

        DataMember code = newDataMemberBuilder()
                .withName("code").withMemberType(MemberType.STORED).withDataType(string).build();
        code.setBinding(code);
        DataMember name = newDataMemberBuilder()
                .withName("name").withMemberType(MemberType.STORED).withDataType(string).build();
        name.setBinding(name);
        DataMember note = newDataMemberBuilder()
                .withName("note").withMemberType(MemberType.STORED).withDataType(string).build();
        note.setBinding(note);

        EntityType entity = newEntityTypeBuilder()
                .withName("E1")
                .withAttributes(code, name, note)
                .build();
        entity.setMapping(newMappingBuilder().withTarget(entity).build());

        entity.setView(newTransferObjectViewBuilder()
                .withName("E1View").withLabel("E1 View").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("code").withLabel("Code")
                        .withDataFeature(code).withCol(6).build())
                .build());
        entity.setForm(newTransferObjectFormBuilder()
                .withName("E1Form").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("code").withLabel("Code")
                        .withDataFeature(code).withCol(6).build())
                .build());
        entity.setTable(newTransferObjectTableBuilder()
                .withName("E1").withLabel("E1s")
                .withColumns(
                        newDataColumnBuilder().withName("code").withLabel("Code").withVisible(true)
                                .withDataFeature(code).withWidth("120").withPinned(ColumnPin.LEFT).build(),
                        newDataColumnBuilder().withName("note").withLabel("Note").withVisible(true)
                                .withDataFeature(note).build(),
                        newDataColumnBuilder().withName("name").withLabel("Name").withVisible(true)
                                .withDataFeature(name).withWidth("200").withPinned(ColumnPin.RIGHT).build())
                .build());

        TransferObjectType application = newTransferObjectTypeBuilder()
                .withName("TestApplication").build();

        OneWayRelationMember appItems = newOneWayRelationMemberBuilder()
                .withName("items").withTarget(entity)
                .withMemberType(MemberType.DERIVED).withRelationKind(RelationKind.AGGREGATION)
                .withGetterExpression("TestModel::E1")
                .withCreateable(true).withUpdateable(true).withDeleteable(true)
                .withLower(0).withUpper(-1).build();
        useTransferObjectType(application).withRelations(appItems).build();

        ActorType actor = newActorTypeBuilder()
                .withName("actor").withPrincipal(application).withRealm("sandbox").withManaged(false).build();
        useTransferObjectType(application).withActorType(actor).build();

        Access access = newAccessBuilder()
                .withName("items").withTarget(entity)
                .withLower(0).withUpper(-1).withCreateable(true).build();
        useActorType(actor).withAccesses(access).build();

        return newModelBuilder()
                .withName("TestModel")
                .withElements(typesPackage(string), entity, application, actor)
                .build();
    }

    /**
     * BUG-C: Unreachable TransferObjectType should NOT produce ClassType in dataElements.
     *
     * Structure:
     *   - E1 (EntityType, accessible via access)
     *   - E2 (EntityType, extends E1, NOT directly accessible)
     *   - E3 (EntityType, extends E2, accessible via access)
     *   - Actor has accesses to E1 and E3, but NOT E2
     *
     * ETL only creates ClassType for E1 and E3 (reachable types).
     * Zeta was creating ClassType for E2 as well.
     */
    public static Model buildUnreachableTransferObjectTypeModel() {
        StringType string = stringType();

        // E1: accessible (in actor accesses), has table/view/form
        DataMember e1Name = newDataMemberBuilder()
                .withName("name").withMemberType(MemberType.STORED).withDataType(string).build();
        e1Name.setBinding(e1Name);
        EntityType e1 = newEntityTypeBuilder().withName("E1").withAttributes(e1Name).build();
        e1.setMapping(newMappingBuilder().withTarget(e1).build());

        // E2: NOT accessible (not in actor accesses) — should NOT produce ClassType in dataElements
        // E2 is independent (no inheritance) to avoid attribute cloning issues
        DataMember e2Name = newDataMemberBuilder()
                .withName("code").withMemberType(MemberType.STORED).withDataType(string).build();
        e2Name.setBinding(e2Name);
        EntityType e2 = newEntityTypeBuilder().withName("E2").withAttributes(e2Name).build();
        e2.setMapping(newMappingBuilder().withTarget(e2).build());

        e1.setTable(newTransferObjectTableBuilder()
                .withName("E1").withLabel("E1s")
                .withColumns(newDataColumnBuilder().withName("name").withLabel("Name")
                        .withVisible(true).withDataFeature(e1Name).build())
                .build());
        e1.setView(newTransferObjectViewBuilder()
                .withName("E1View").withLabel("E1").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("name").withLabel("Name")
                        .withDataFeature(e1Name).withCol(6).build())
                .build());
        e1.setForm(newTransferObjectFormBuilder()
                .withName("E1Form").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("name").withLabel("Name")
                        .withDataFeature(e1Name).withCol(6).build())
                .build());

        // E2 has no table/view/form — unreachable, not exposed at all
        TransferObjectType application = newTransferObjectTypeBuilder()
                .withName("TestApplication").build();

        OneWayRelationMember itemsE1 = newOneWayRelationMemberBuilder()
                .withName("items1").withTarget(e1)
                .withMemberType(MemberType.DERIVED).withRelationKind(RelationKind.AGGREGATION)
                .withGetterExpression("TestModel::E1")
                .withLower(0).withUpper(-1).build();
        useTransferObjectType(application).withRelations(itemsE1).build();

        ActorType actor = newActorTypeBuilder()
                .withName("actor").withPrincipal(application).withRealm("sandbox").withManaged(false).build();
        useTransferObjectType(application).withActorType(actor).build();

        Access access1 = newAccessBuilder()
                .withName("items1").withTarget(e1)
                .withLower(0).withUpper(-1).withCreateable(false).build();
        useActorType(actor).withAccesses(access1).build();

        // E2 is in the model but NOT accessible via any actor access
        return newModelBuilder()
                .withName("TestModel")
                .withElements(typesPackage(string), e1, e2, application, actor)
                .build();
    }

    /**
     * BUG-D: Annotations on TransferObjectTable/View/Form should be propagated to PageContainer.
     *
     * ETL's TransferObjectTablePageContainer adds t.annotations.addAll(s.getAnnotations()),
     * but Zeta's transferObjectTablePageContainer() was missing this propagation.
     *
     * Structure: Actor → E1 with table/view/form each annotated with @hello
     */
    public static Model buildAnnotatedTableViewModel() {
        StringType string = stringType();

        Annotation hello = newAnnotationBuilder().withName("hello").build();

        DataMember name = newDataMemberBuilder()
                .withName("name").withMemberType(MemberType.STORED).withDataType(string).build();
        name.setBinding(name);

        EntityType entity = newEntityTypeBuilder()
                .withName("E1")
                .withAttributes(name)
                .build();
        entity.setMapping(newMappingBuilder().withTarget(entity).build());

        entity.setTable(newTransferObjectTableBuilder()
                .withName("E1").withLabel("E1s")
                .withAppliedAnnotations(hello)
                .withColumns(newDataColumnBuilder().withName("name").withLabel("Name")
                        .withVisible(true).withDataFeature(name).build())
                .build());
        entity.setView(newTransferObjectViewBuilder()
                .withName("E1View").withLabel("E1 View").withFrame(false)
                .withAppliedAnnotations(hello)
                .withComponents(newDataFieldBuilder().withName("name").withLabel("Name")
                        .withDataFeature(name).withCol(6).build())
                .build());
        entity.setForm(newTransferObjectFormBuilder()
                .withName("E1Form").withFrame(false)
                .withAppliedAnnotations(hello)
                .withComponents(newDataFieldBuilder().withName("name").withLabel("Name")
                        .withDataFeature(name).withCol(6).build())
                .build());

        TransferObjectType application = newTransferObjectTypeBuilder()
                .withName("TestApplication").build();

        OneWayRelationMember appItems = newOneWayRelationMemberBuilder()
                .withName("items").withTarget(entity)
                .withMemberType(MemberType.DERIVED).withRelationKind(RelationKind.AGGREGATION)
                .withGetterExpression("TestModel::E1")
                .withLower(0).withUpper(-1).build();
        useTransferObjectType(application).withRelations(appItems).build();

        ActorType actor = newActorTypeBuilder()
                .withName("actor").withPrincipal(application).withRealm("sandbox").withManaged(false).build();
        useTransferObjectType(application).withActorType(actor).build();

        Access access = newAccessBuilder()
                .withName("items").withTarget(entity)
                .withLower(0).withUpper(-1).withCreateable(false).withUpdateable(false).withDeleteable(false).build();
        useActorType(actor).withAccesses(access).build();

        return newModelBuilder()
                .withName("TestModel")
                .withAnnotations(hello)
                .withElements(typesPackage(string), entity, application, actor)
                .build();
    }

    /**
     * BUG-A: Icon visual element with iconName set.
     * Triggers IconIcon rule — Zeta was calling ctx.equivalent(source, ICON) which
     * returned IconImage instead of Icon, causing ClassCastException.
     *
     * Structure: Actor → EntityType E1 with View containing one Icon element (iconName="gesture")
     */
    public static Model buildIconWithIconNameModel() {
        StringType string = stringType();

        DataMember name = newDataMemberBuilder()
                .withName("name").withMemberType(MemberType.STORED).withDataType(string).build();
        name.setBinding(name);

        EntityType entity = newEntityTypeBuilder()
                .withName("E1")
                .withAttributes(name)
                .build();
        entity.setMapping(newMappingBuilder().withTarget(entity).build());

        hu.blackbelt.judo.meta.esm.ui.Icon iconElement = newIconBuilder()
                .withName("gestureIcon")
                .withIconName("gesture")
                .withCol(2)
                .withRow(0)
                .build();

        entity.setView(newTransferObjectViewBuilder()
                .withName("E1View").withLabel("E1 View").withFrame(false)
                .withComponents(
                        newDataFieldBuilder().withName("name").withLabel("Name")
                                .withDataFeature(name).withCol(6).build(),
                        iconElement)
                .build());
        entity.setForm(newTransferObjectFormBuilder()
                .withName("E1Form").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("name").withLabel("Name")
                        .withDataFeature(name).withCol(6).build())
                .build());
        entity.setTable(newTransferObjectTableBuilder()
                .withName("E1").withLabel("E1s")
                .withColumns(newDataColumnBuilder().withName("name").withLabel("Name")
                        .withVisible(true).withDataFeature(name).build())
                .build());

        TransferObjectType application = newTransferObjectTypeBuilder()
                .withName("TestApplication").build();

        OneWayRelationMember appItems = newOneWayRelationMemberBuilder()
                .withName("items").withTarget(entity)
                .withMemberType(MemberType.DERIVED).withRelationKind(RelationKind.AGGREGATION)
                .withGetterExpression("TestModel::E1")
                .withCreateable(true).withUpdateable(true).withDeleteable(true)
                .withLower(0).withUpper(-1).build();
        useTransferObjectType(application).withRelations(appItems).build();

        ActorType actor = newActorTypeBuilder()
                .withName("actor").withPrincipal(application).withRealm("sandbox").withManaged(false).build();
        useTransferObjectType(application).withActorType(actor).build();

        Access access = newAccessBuilder()
                .withName("items").withTarget(entity)
                .withLower(0).withUpper(-1).withCreateable(true).build();
        useActorType(actor).withAccesses(access).build();

        return newModelBuilder()
                .withName("TestModel")
                .withElements(typesPackage(string), entity, application, actor)
                .build();
    }

    /**
     * BUG-E: TransferObjectTable with bulk TableOperation — Zeta misses setting
     * operationCallAction.actionDefinition in the AccessTablePageDefinition bulk branch.
     *
     * Structure: Actor → EntityType E1 with a static operation "bulkProcess" and a
     * TransferObjectTable having a bulk TableOperation containing an OperationForm.
     */
    public static Model buildBulkTableOperationModel() {
        StringType string = stringType();

        DataMember entityName = newDataMemberBuilder()
                .withName("name").withMemberType(MemberType.STORED).withDataType(string).build();
        entityName.setBinding(entityName);

        EntityType entity = newEntityTypeBuilder()
                .withName("BulkEntity")
                .withAttributes(entityName)
                .build();
        entity.setMapping(newMappingBuilder().withTarget(entity).build());

        // Bulk operations must be INSTANCE or MAPPED (EVL constraint)
        Operation bulkProcess = newOperationBuilder()
                .withName("bulkProcess")
                .withOperationType(OperationType.INSTANCE)
                .withBinding("")
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .build();
        useEntityType(entity).withOperations(bulkProcess).build();

        // OperationForm referencing the bulk operation
        OperationForm opForm = newOperationFormBuilder()
                .withName("bulkProcess").withLabel("Bulk Process")
                .withCol(12).withStretch(Stretch.BOTH)
                .withOperation("bulkProcess")
                .build();

        // Table with bulk TableOperation
        TransferObjectTable table = newTransferObjectTableBuilder()
                .withName("BulkEntity").withLabel("Bulk Entities")
                .withColumns(newDataColumnBuilder().withName("name").withLabel("Name")
                        .withVisible(true).withDataFeature(entityName).build())
                .withTableOperations(newTableOperationBuilder()
                        .withName("bulkProcess").withLabel("Bulk Process")
                        .withIsBulk(true)    // bulk → OperationFormTableBulkCallActionDefinition
                        .withOperation(bulkProcess)
                        .withOperationForm(opForm)
                        .build())
                .build();
        entity.setTable(table);

        entity.setView(newTransferObjectViewBuilder()
                .withName("BulkEntityView").withLabel("Bulk Entity View").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("name").withLabel("Name")
                        .withDataFeature(entityName).withCol(6).build())
                .build());
        entity.setForm(newTransferObjectFormBuilder()
                .withName("BulkEntityForm").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("name").withLabel("Name")
                        .withDataFeature(entityName).withCol(6).build())
                .build());

        TransferObjectType application = newTransferObjectTypeBuilder()
                .withName("TestApplication").build();

        OneWayRelationMember appEntities = newOneWayRelationMemberBuilder()
                .withName("entities").withTarget(entity)
                .withMemberType(MemberType.DERIVED).withRelationKind(RelationKind.AGGREGATION)
                .withGetterExpression("TestModel::BulkEntity")
                .withCreateable(true).withUpdateable(true).withDeleteable(true)
                .withLower(0).withUpper(-1).build();
        useTransferObjectType(application).withRelations(appEntities).build();

        ActorType actor = newActorTypeBuilder()
                .withName("actor").withPrincipal(application).withRealm("sandbox").withManaged(false).build();
        useTransferObjectType(application).withActorType(actor).build();

        Access access = newAccessBuilder()
                .withName("entities").withTarget(entity)
                .withLower(0).withUpper(-1).withCreateable(true).build();
        useActorType(actor).withAccesses(access).build();

        return newModelBuilder()
                .withName("TestModel")
                .withElements(typesPackage(string), entity, application, actor)
                .build();
    }

    /**
     * BUG-F: Orphan OperationFormTableNonBulkCallActionDefinition at resource root.
     *
     * The Zeta rule for OperationFormTableNonBulkCallActionDefinition is @Lazy @Greedy
     * without @Detached. When any non-bulk button triggers the rule, @Greedy creates
     * ActionDefinitions for ALL OperationForm instances. Only non-bulk OperationForms
     * get consumed by Button.actionDefinition (containment). OperationForms in bulk
     * TableOperations produce ActionDefinitions that stay orphaned at resource root.
     *
     * This model has TWO OperationForms:
     * - One in a non-bulk TableOperation → consumed correctly
     * - One in a bulk TableOperation → orphan in Zeta (not in ETL)
     */
    public static Model buildOrphanNonBulkActionDefinitionModel() {
        StringType string = stringType();

        DataMember entityName = newDataMemberBuilder()
                .withName("name").withMemberType(MemberType.STORED).withDataType(string).build();
        entityName.setBinding(entityName);

        EntityType entity = newEntityTypeBuilder()
                .withName("MixedOpEntity")
                .withAttributes(entityName)
                .build();
        entity.setMapping(newMappingBuilder().withTarget(entity).build());

        // Two operations: one static (non-bulk), one instance (bulk)
        Operation doStatic = newOperationBuilder()
                .withName("doStatic")
                .withOperationType(OperationType.STATIC)
                .withBinding("")
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .build();
        Operation doBulk = newOperationBuilder()
                .withName("doBulk")
                .withOperationType(OperationType.INSTANCE)
                .withBinding("")
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .build();
        useEntityType(entity).withOperations(doStatic, doBulk).build();

        // Non-bulk OperationForm
        OperationForm nonBulkForm = newOperationFormBuilder()
                .withName("doStatic").withLabel("Do Static")
                .withCol(12).withStretch(Stretch.BOTH)
                .withOperation("doStatic")
                .build();

        // Bulk OperationForm
        OperationForm bulkForm = newOperationFormBuilder()
                .withName("doBulk").withLabel("Do Bulk")
                .withCol(12).withStretch(Stretch.BOTH)
                .withOperation("doBulk")
                .build();

        // Table with both non-bulk and bulk TableOperations
        TransferObjectTable table = newTransferObjectTableBuilder()
                .withName("MixedOpEntity").withLabel("Mixed Op Entities")
                .withColumns(newDataColumnBuilder().withName("name").withLabel("Name")
                        .withVisible(true).withDataFeature(entityName).build())
                .withTableOperations(
                        newTableOperationBuilder()
                                .withName("doStatic").withLabel("Do Static")
                                .withIsBulk(false)
                                .withOperation(doStatic)
                                .withOperationForm(nonBulkForm)
                                .build(),
                        newTableOperationBuilder()
                                .withName("doBulk").withLabel("Do Bulk")
                                .withIsBulk(true)
                                .withOperation(doBulk)
                                .withOperationForm(bulkForm)
                                .build())
                .build();
        entity.setTable(table);

        entity.setView(newTransferObjectViewBuilder()
                .withName("MixedOpEntityView").withLabel("Mixed Op Entity View").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("name").withLabel("Name")
                        .withDataFeature(entityName).withCol(6).build())
                .build());
        entity.setForm(newTransferObjectFormBuilder()
                .withName("MixedOpEntityForm").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("name").withLabel("Name")
                        .withDataFeature(entityName).withCol(6).build())
                .build());

        TransferObjectType application = newTransferObjectTypeBuilder()
                .withName("TestApplication").build();

        OneWayRelationMember appEntities = newOneWayRelationMemberBuilder()
                .withName("entities").withTarget(entity)
                .withMemberType(MemberType.DERIVED).withRelationKind(RelationKind.AGGREGATION)
                .withGetterExpression("TestModel::MixedOpEntity")
                .withCreateable(true).withUpdateable(true).withDeleteable(true)
                .withLower(0).withUpper(-1).build();
        useTransferObjectType(application).withRelations(appEntities).build();

        ActorType actor = newActorTypeBuilder()
                .withName("actor").withPrincipal(application).withRealm("sandbox").withManaged(false).build();
        useTransferObjectType(application).withActorType(actor).build();

        Access access = newAccessBuilder()
                .withName("entities").withTarget(entity)
                .withLower(0).withUpper(-1).withCreateable(true).build();
        useActorType(actor).withAccesses(access).build();

        return newModelBuilder()
                .withName("TestModel")
                .withElements(typesPackage(string), entity, application, actor)
                .build();
    }

    /**
     * CROSS-1: Cross-service relation view — transitively exposed entity.
     *
     * Tests that RelationFeatureView guard passes for relations on entities that are
     * transitively reachable (not directly accessed). The key scenario:
     * - ActorType accesses EntityA (directly exposed)
     * - EntityA has relation relToB → EntityB (transitively exposed via collectExposed)
     * - EntityB has relation relToC → EntityC (transitively exposed)
     * - EntityA's view has TabularReferenceField for relToB
     * - EntityB's view has TabularReferenceField for relToC
     * - The RelationViewPage for relToB should contain TabularReferenceTableRowViewAction
     *   for relToC with a non-null targetPageDefinition
     *
     * If isGenerated() fails for EntityB, the RelationFeatureView guard rejects relToC,
     * and targetPageDefinition will be null in Zeta but non-null in ETL.
     */
    public static Model buildCrossServiceRelationViewModel() {
        StringType string = stringType();

        // EntityC — deepest entity, transitively reachable
        DataMember cName = newDataMemberBuilder()
                .withName("name").withMemberType(MemberType.STORED).withDataType(string).build();
        cName.setBinding(cName);

        EntityType entityC = newEntityTypeBuilder()
                .withName("EntityC")
                .withAttributes(cName)
                .build();
        entityC.setMapping(newMappingBuilder().withTarget(entityC).build());
        entityC.setView(newTransferObjectViewBuilder()
                .withName("EntityCView").withLabel("Entity C View").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("name").withLabel("Name")
                        .withDataFeature(cName).withCol(6).build())
                .build());
        entityC.setForm(newTransferObjectFormBuilder()
                .withName("EntityCForm").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("name").withLabel("Name")
                        .withDataFeature(cName).withCol(6).build())
                .build());
        entityC.setTable(newTransferObjectTableBuilder()
                .withName("EntityC").withLabel("Entity C")
                .withColumns(newDataColumnBuilder().withName("name").withLabel("Name")
                        .withVisible(true).withDataFeature(cName).build())
                .build());

        // EntityB — has relation to EntityC, transitively reachable from ActorType
        DataMember bName = newDataMemberBuilder()
                .withName("name").withMemberType(MemberType.STORED).withDataType(string).build();
        bName.setBinding(bName);

        OneWayRelationMember relToC = newOneWayRelationMemberBuilder()
                .withName("relToC")
                .withTarget(entityC)
                .withMemberType(MemberType.STORED)
                .withRelationKind(RelationKind.ASSOCIATION)
                .withLower(0).withUpper(-1)
                .build();
        relToC.setBinding(relToC);

        EntityType entityB = newEntityTypeBuilder()
                .withName("EntityB")
                .withAttributes(bName)
                .withRelations(relToC)
                .build();
        entityB.setMapping(newMappingBuilder().withTarget(entityB).build());

        // EntityB view with TabularReferenceField for relToC
        TabularReferenceField tabRefToC = newTabularReferenceFieldBuilder()
                .withName("relToC").withLabel("Rel To C").withRelationFeature(relToC).withCol(12)
                .withColumns(newDataColumnBuilder().withName("name").withLabel("Name")
                        .withVisible(true).withDataFeature(cName).build())
                .build();

        entityB.setView(newTransferObjectViewBuilder()
                .withName("EntityBView").withLabel("Entity B View").withFrame(false)
                .withComponents(
                        newDataFieldBuilder().withName("name").withLabel("Name")
                                .withDataFeature(bName).withCol(6).build(),
                        tabRefToC)
                .build());
        entityB.setForm(newTransferObjectFormBuilder()
                .withName("EntityBForm").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("name").withLabel("Name")
                        .withDataFeature(bName).withCol(6).build())
                .build());
        entityB.setTable(newTransferObjectTableBuilder()
                .withName("EntityB").withLabel("Entity B")
                .withColumns(newDataColumnBuilder().withName("name").withLabel("Name")
                        .withVisible(true).withDataFeature(bName).build())
                .build());

        // EntityA — directly accessed by ActorType, has relation to EntityB
        DataMember aName = newDataMemberBuilder()
                .withName("name").withMemberType(MemberType.STORED).withDataType(string).build();
        aName.setBinding(aName);

        OneWayRelationMember relToB = newOneWayRelationMemberBuilder()
                .withName("relToB")
                .withTarget(entityB)
                .withMemberType(MemberType.STORED)
                .withRelationKind(RelationKind.ASSOCIATION)
                .withLower(0).withUpper(-1)
                .build();
        relToB.setBinding(relToB);

        EntityType entityA = newEntityTypeBuilder()
                .withName("EntityA")
                .withAttributes(aName)
                .withRelations(relToB)
                .build();
        entityA.setMapping(newMappingBuilder().withTarget(entityA).build());

        // EntityA view with TabularReferenceField for relToB
        TabularReferenceField tabRefToB = newTabularReferenceFieldBuilder()
                .withName("relToB").withLabel("Rel To B").withRelationFeature(relToB).withCol(12)
                .withColumns(newDataColumnBuilder().withName("name").withLabel("Name")
                        .withVisible(true).withDataFeature(bName).build())
                .build();

        entityA.setView(newTransferObjectViewBuilder()
                .withName("EntityAView").withLabel("Entity A View").withFrame(false)
                .withComponents(
                        newDataFieldBuilder().withName("name").withLabel("Name")
                                .withDataFeature(aName).withCol(6).build(),
                        tabRefToB)
                .build());
        entityA.setForm(newTransferObjectFormBuilder()
                .withName("EntityAForm").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("name").withLabel("Name")
                        .withDataFeature(aName).withCol(6).build())
                .build());
        entityA.setTable(newTransferObjectTableBuilder()
                .withName("EntityA").withLabel("Entity A")
                .withColumns(newDataColumnBuilder().withName("name").withLabel("Name")
                        .withVisible(true).withDataFeature(aName).build())
                .build());

        // Actor — only accesses EntityA directly (not B or C)
        TransferObjectType application = newTransferObjectTypeBuilder()
                .withName("TestApplication").build();

        OneWayRelationMember appEntities = newOneWayRelationMemberBuilder()
                .withName("entitiesA").withTarget(entityA)
                .withMemberType(MemberType.DERIVED).withRelationKind(RelationKind.AGGREGATION)
                .withGetterExpression("TestModel::EntityA")
                .withCreateable(true).withUpdateable(true).withDeleteable(true)
                .withLower(0).withUpper(-1).build();
        useTransferObjectType(application).withRelations(appEntities).build();

        ActorType actor = newActorTypeBuilder()
                .withName("actor").withPrincipal(application).withRealm("sandbox").withManaged(false).build();
        useTransferObjectType(application).withActorType(actor).build();

        // Only access to EntityA — EntityB and EntityC are transitively exposed
        Access accessA = newAccessBuilder()
                .withName("entitiesA").withTarget(entityA)
                .withLower(0).withUpper(-1).withCreateable(true).build();
        useActorType(actor).withAccesses(accessA).build();

        return newModelBuilder()
                .withName("TestModel")
                .withElements(typesPackage(string), entityA, entityB, entityC, application, actor)
                .build();
    }

    // ========================================================================
    // DIFF tests — reproduce ETL/Zeta parity bugs before fixing
    // ========================================================================

    /**
     * DIFF-1: NavigationItem label fallback divergence.
     *
     * MenuItemAccess has no label but has its own name ("ordersByCustomer").
     * The Access it points to has a different name ("orders").
     *
     * ETL uses VisualElement.getUiLabel() → falls back to self.getName()
     *   → "ordersByCustomer" → "Orders By Customer" (camelCase split)
     * Zeta uses local getUiLabel() → falls back to access.getAccess().getName()
     *   → "orders"
     */
    public static Model buildNavigationItemLabelModel() {
        StringType string = stringType();

        // Entity accessed via the menu item
        DataMember entityName = newDataMemberBuilder()
                .withName("name").withMemberType(MemberType.STORED).withDataType(string).build();
        entityName.setBinding(entityName);

        EntityType entity = newEntityTypeBuilder()
                .withName("Order")
                .withAttributes(entityName)
                .build();
        entity.setMapping(newMappingBuilder().withTarget(entity).build());

        entity.setView(newTransferObjectViewBuilder()
                .withName("OrderView").withLabel("Order View").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("name").withLabel("Name")
                        .withDataFeature(entityName).withCol(6).build())
                .build());
        entity.setForm(newTransferObjectFormBuilder()
                .withName("OrderForm").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("name").withLabel("Name")
                        .withDataFeature(entityName).withCol(6).build())
                .build());
        entity.setTable(newTransferObjectTableBuilder()
                .withName("Order").withLabel("Orders")
                .withColumns(newDataColumnBuilder().withName("name").withLabel("Name")
                        .withVisible(true).withDataFeature(entityName).build())
                .build());

        // Actor
        TransferObjectType application = newTransferObjectTypeBuilder()
                .withName("TestApplication").build();

        OneWayRelationMember appOrders = newOneWayRelationMemberBuilder()
                .withName("orders").withTarget(entity)
                .withMemberType(MemberType.DERIVED).withRelationKind(RelationKind.AGGREGATION)
                .withGetterExpression("TestModel::Order")
                .withCreateable(true).withUpdateable(true).withDeleteable(true)
                .withLower(0).withUpper(-1).build();
        useTransferObjectType(application).withRelations(appOrders).build();

        ActorType actor = newActorTypeBuilder()
                .withName("actor").withPrincipal(application).withRealm("sandbox").withManaged(false).build();
        useTransferObjectType(application).withActorType(actor).build();

        // Access with name "orders" (different from MenuItemAccess name)
        Access access = newAccessBuilder()
                .withName("orders").withTarget(entity)
                .withLower(0).withUpper(-1).withCreateable(true).build();
        useActorType(actor).withAccesses(access).build();

        // MenuItemAccess: name="ordersByCustomer" (no label set), access points to "orders"
        // ETL label → "Orders By Customer" (from self.getName() + camelCase split)
        // Zeta label → "orders" (from access.getAccess().getName())
        MenuItemAccess menuItem = newMenuItemAccessBuilder()
                .withName("ordersByCustomer")
                // NO .withLabel() — forces fallback path
                .withAccess(access)
                .build();
        useActorType(actor).withMenuItems(menuItem).build();

        return newModelBuilder()
                .withName("TestModel")
                .withElements(typesPackage(string), entity, application, actor)
                .build();
    }

    /**
     * DIFF-2: ActionButton stretch not mapped in Zeta.
     *
     * ActionButton with stretch=HORIZONTAL. ETL maps stretch via setVisualProperties(s),
     * but Zeta only calls setConditionalProperties() which omits stretch.
     * Result: ETL button has stretch=HORIZONTAL, Zeta button has stretch=BOTH (default).
     */
    public static Model buildActionButtonStretchModel() {
        StringType string = stringType();

        DataMember entityName = newDataMemberBuilder()
                .withName("name").withMemberType(MemberType.STORED).withDataType(string).build();
        entityName.setBinding(entityName);

        EntityType entity = newEntityTypeBuilder()
                .withName("StretchEntity")
                .withAttributes(entityName)
                .build();
        entity.setMapping(newMappingBuilder().withTarget(entity).build());

        // View with ActionButton that has explicit stretch=HORIZONTAL
        entity.setView(newTransferObjectViewBuilder()
                .withName("StretchEntityView").withLabel("Stretch Entity View").withFrame(false)
                .withComponents(
                        newDataFieldBuilder().withName("name").withLabel("Name")
                                .withDataFeature(entityName).withCol(10).build(),
                        newActionButtonBuilder()
                                .withName("doAction").withLabel("Do Action")
                                .withAction(Action.VIRTUAL)
                                .withCol(2)
                                .withStretch(Stretch.HORIZONTAL) // ETL maps this; Zeta misses it
                                .build())
                .build());
        entity.setForm(newTransferObjectFormBuilder()
                .withName("StretchEntityForm").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("name").withLabel("Name")
                        .withDataFeature(entityName).withCol(6).build())
                .build());
        entity.setTable(newTransferObjectTableBuilder()
                .withName("StretchEntity").withLabel("Stretch Entities")
                .withColumns(newDataColumnBuilder().withName("name").withLabel("Name")
                        .withVisible(true).withDataFeature(entityName).build())
                .build());

        // Actor
        TransferObjectType application = newTransferObjectTypeBuilder()
                .withName("TestApplication").build();

        OneWayRelationMember appEntities = newOneWayRelationMemberBuilder()
                .withName("entities").withTarget(entity)
                .withMemberType(MemberType.DERIVED).withRelationKind(RelationKind.AGGREGATION)
                .withGetterExpression("TestModel::StretchEntity")
                .withCreateable(true).withUpdateable(true).withDeleteable(true)
                .withLower(0).withUpper(-1).build();
        useTransferObjectType(application).withRelations(appEntities).build();

        ActorType actor = newActorTypeBuilder()
                .withName("actor").withPrincipal(application).withRealm("sandbox").withManaged(false).build();
        useTransferObjectType(application).withActorType(actor).build();

        Access access = newAccessBuilder()
                .withName("entities").withTarget(entity)
                .withLower(0).withUpper(-1).withCreateable(true).build();
        useActorType(actor).withAccesses(access).build();

        return newModelBuilder()
                .withName("TestModel")
                .withElements(typesPackage(string), entity, application, actor)
                .build();
    }

    /**
     * DIFF-3: Inherited operation faults not mapped on cloned OperationType.
     *
     * ParentEntity defines operation "changeShipment" with a fault parameter.
     * ChildEntity extends ParentEntity, inheriting the operation.
     * Both are accessible via actor accesses.
     *
     * ETL's mapParameterTypes() has two branches:
     *   - same class: f.equivalent("OperationFaultParameterType")
     *   - inherited: f.equivalentDiscriminated("OperationFaultParameterType", targetClassType.getId())
     *
     * Zeta's mapOperationType() sets input/output via equivalentDiscriminated but
     * NEVER maps faults for cloned operations → faults missing on ChildEntity's OperationType.
     */
    public static Model buildInheritedOperationFaultModel() {
        StringType string = stringType();

        // Fault transfer object type
        DataMember faultMsg = newDataMemberBuilder()
                .withName("message").withMemberType(MemberType.TRANSIENT).withDataType(string).build();

        TransferObjectType faultType = newTransferObjectTypeBuilder()
                .withName("ShipmentFault")
                .withAttributes(faultMsg)
                .build();
        faultType.setView(newTransferObjectViewBuilder()
                .withName("ShipmentFaultView").withLabel("Shipment Fault").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("message").withLabel("Message")
                        .withDataFeature(faultMsg).withCol(12).build())
                .build());
        faultType.setForm(newTransferObjectFormBuilder()
                .withName("ShipmentFaultForm").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("message").withLabel("Message")
                        .withDataFeature(faultMsg).withCol(12).build())
                .build());
        faultType.setTable(newTransferObjectTableBuilder()
                .withName("ShipmentFault").withLabel("Shipment Faults")
                .withColumns(newDataColumnBuilder().withName("message").withLabel("Message")
                        .withVisible(true).withDataFeature(faultMsg).build())
                .build());

        // Input transfer object type
        DataMember inputAddr = newDataMemberBuilder()
                .withName("address").withMemberType(MemberType.TRANSIENT).withDataType(string).build();

        TransferObjectType inputType = newTransferObjectTypeBuilder()
                .withName("ShipmentInput")
                .withAttributes(inputAddr)
                .build();
        inputType.setView(newTransferObjectViewBuilder()
                .withName("ShipmentInputView").withLabel("Shipment Input").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("address").withLabel("Address")
                        .withDataFeature(inputAddr).withCol(12).build())
                .build());
        inputType.setForm(newTransferObjectFormBuilder()
                .withName("ShipmentInputForm").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("address").withLabel("Address")
                        .withDataFeature(inputAddr).withCol(12).build())
                .build());
        inputType.setTable(newTransferObjectTableBuilder()
                .withName("ShipmentInput").withLabel("Shipment Inputs")
                .withColumns(newDataColumnBuilder().withName("address").withLabel("Address")
                        .withVisible(true).withDataFeature(inputAddr).build())
                .build());

        // Parent entity with operation that has fault
        DataMember parentName = newDataMemberBuilder()
                .withName("name").withMemberType(MemberType.STORED).withDataType(string).build();
        parentName.setBinding(parentName);

        EntityType parentEntity = newEntityTypeBuilder()
                .withName("OrderInfo")
                .withAttributes(parentName)
                .build();
        parentEntity.setMapping(newMappingBuilder().withTarget(parentEntity).build());

        Operation changeShipment = newOperationBuilder()
                .withName("changeShipment")
                .withOperationType(hu.blackbelt.judo.meta.esm.operation.OperationType.INSTANCE)
                .withInput(newParameterBuilder().withName("input").withTarget(inputType)
                        .withLower(1).withUpper(1).build())
                .withFaults(newParameterBuilder().withName("shipmentFault").withTarget(faultType)
                        .withLower(1).withUpper(1).build())
                .withBinding("")
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .build();
        useEntityType(parentEntity).withOperations(changeShipment).build();

        // Parent UI with OperationForm
        parentEntity.setView(newTransferObjectViewBuilder()
                .withName("OrderInfoView").withLabel("Order Info").withFrame(false)
                .withComponents(
                        newDataFieldBuilder().withName("name").withLabel("Name")
                                .withDataFeature(parentName).withCol(6).build(),
                        newOperationFormBuilder().withName("changeShipment").withLabel("Change Shipment")
                                .withCol(6).withStretch(Stretch.BOTH).withOperation("changeShipment").build())
                .build());
        parentEntity.setForm(newTransferObjectFormBuilder()
                .withName("OrderInfoForm").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("name").withLabel("Name")
                        .withDataFeature(parentName).withCol(6).build())
                .build());
        parentEntity.setTable(newTransferObjectTableBuilder()
                .withName("OrderInfo").withLabel("Order Infos")
                .withColumns(newDataColumnBuilder().withName("name").withLabel("Name")
                        .withVisible(true).withDataFeature(parentName).build())
                .build());

        // Child entity inheriting from parent
        DataMember childExtra = newDataMemberBuilder()
                .withName("country").withMemberType(MemberType.STORED).withDataType(string).build();
        childExtra.setBinding(childExtra);

        EntityType childEntity = newEntityTypeBuilder()
                .withName("InternationalOrderInfo")
                .withAttributes(childExtra)
                .withGeneralizations(newGeneralizationBuilder().withTarget(parentEntity).build())
                .build();
        childEntity.setMapping(newMappingBuilder().withTarget(childEntity).build());

        // Child UI (inherits operation from parent)
        childEntity.setView(newTransferObjectViewBuilder()
                .withName("InternationalOrderInfoView").withLabel("International Order Info").withFrame(false)
                .withComponents(
                        newDataFieldBuilder().withName("country").withLabel("Country")
                                .withDataFeature(childExtra).withCol(6).build(),
                        newOperationFormBuilder().withName("changeShipment").withLabel("Change Shipment")
                                .withCol(6).withStretch(Stretch.BOTH).withOperation("changeShipment").build())
                .build());
        childEntity.setForm(newTransferObjectFormBuilder()
                .withName("InternationalOrderInfoForm").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("country").withLabel("Country")
                        .withDataFeature(childExtra).withCol(6).build())
                .build());
        childEntity.setTable(newTransferObjectTableBuilder()
                .withName("InternationalOrderInfo").withLabel("International Order Infos")
                .withColumns(newDataColumnBuilder().withName("country").withLabel("Country")
                        .withVisible(true).withDataFeature(childExtra).build())
                .build());

        // Actor
        TransferObjectType application = newTransferObjectTypeBuilder()
                .withName("TestApplication").build();

        OneWayRelationMember appParents = newOneWayRelationMemberBuilder()
                .withName("orders").withTarget(parentEntity)
                .withMemberType(MemberType.DERIVED).withRelationKind(RelationKind.AGGREGATION)
                .withGetterExpression("TestModel::OrderInfo")
                .withCreateable(true).withUpdateable(true).withDeleteable(true)
                .withLower(0).withUpper(-1).build();
        OneWayRelationMember appChildren = newOneWayRelationMemberBuilder()
                .withName("intlOrders").withTarget(childEntity)
                .withMemberType(MemberType.DERIVED).withRelationKind(RelationKind.AGGREGATION)
                .withGetterExpression("TestModel::InternationalOrderInfo")
                .withCreateable(true).withUpdateable(true).withDeleteable(true)
                .withLower(0).withUpper(-1).build();
        useTransferObjectType(application).withRelations(appParents, appChildren).build();

        ActorType actor = newActorTypeBuilder()
                .withName("actor").withPrincipal(application).withRealm("sandbox").withManaged(false).build();
        useTransferObjectType(application).withActorType(actor).build();

        Access accessParent = newAccessBuilder()
                .withName("orders").withTarget(parentEntity)
                .withLower(0).withUpper(-1).withCreateable(true).build();
        Access accessChild = newAccessBuilder()
                .withName("intlOrders").withTarget(childEntity)
                .withLower(0).withUpper(-1).withCreateable(true).build();
        useActorType(actor).withAccesses(accessParent, accessChild).build();

        return newModelBuilder()
                .withName("TestModel")
                .withElements(typesPackage(string), parentEntity, childEntity,
                        faultType, inputType, application, actor)
                .build();
    }

    /**
     * DIFF-4: Operation form page dataElement for inherited operations.
     *
     * Parent defines operation with input parameter. Child inherits via Generalization.
     * Both are accessible via actor accesses.
     *
     * ETL sets PageDefinition.dataElement = null for the inheriting entity's operation
     * form pages (Input::Form, Output::View), because the cloned OperationType has no
     * parameters of its own. Zeta incorrectly sets dataElement to the original
     * OperationParameterType.
     */
    public static Model buildOperationFormPageDataElementModel() {
        StringType string = stringType();

        // Input transfer object type
        DataMember inputAddr = newDataMemberBuilder()
                .withName("address").withMemberType(MemberType.TRANSIENT).withDataType(string).build();

        TransferObjectType inputType = newTransferObjectTypeBuilder()
                .withName("ShipmentInput")
                .withAttributes(inputAddr)
                .build();
        inputType.setView(newTransferObjectViewBuilder()
                .withName("ShipmentInputView").withLabel("Shipment Input").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("address").withLabel("Address")
                        .withDataFeature(inputAddr).withCol(12).build())
                .build());
        inputType.setForm(newTransferObjectFormBuilder()
                .withName("ShipmentInputForm").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("address").withLabel("Address")
                        .withDataFeature(inputAddr).withCol(12).build())
                .build());
        inputType.setTable(newTransferObjectTableBuilder()
                .withName("ShipmentInput").withLabel("Shipment Inputs")
                .withColumns(newDataColumnBuilder().withName("address").withLabel("Address")
                        .withVisible(true).withDataFeature(inputAddr).build())
                .build());

        // Parent entity with operation
        DataMember parentName = newDataMemberBuilder()
                .withName("name").withMemberType(MemberType.STORED).withDataType(string).build();
        parentName.setBinding(parentName);

        EntityType parentEntity = newEntityTypeBuilder()
                .withName("OrderInfo")
                .withAttributes(parentName)
                .build();
        parentEntity.setMapping(newMappingBuilder().withTarget(parentEntity).build());

        Operation changeShipment = newOperationBuilder()
                .withName("changeShipment")
                .withOperationType(hu.blackbelt.judo.meta.esm.operation.OperationType.INSTANCE)
                .withInput(newParameterBuilder().withName("input").withTarget(inputType)
                        .withLower(1).withUpper(1).build())
                .withBinding("")
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .build();
        useEntityType(parentEntity).withOperations(changeShipment).build();

        parentEntity.setView(newTransferObjectViewBuilder()
                .withName("OrderInfoView").withLabel("Order Info").withFrame(false)
                .withComponents(
                        newDataFieldBuilder().withName("name").withLabel("Name")
                                .withDataFeature(parentName).withCol(6).build(),
                        newOperationFormBuilder().withName("changeShipment").withLabel("Change Shipment")
                                .withCol(6).withStretch(Stretch.BOTH).withOperation("changeShipment").build())
                .build());
        parentEntity.setForm(newTransferObjectFormBuilder()
                .withName("OrderInfoForm").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("name").withLabel("Name")
                        .withDataFeature(parentName).withCol(6).build())
                .build());
        parentEntity.setTable(newTransferObjectTableBuilder()
                .withName("OrderInfo").withLabel("Order Infos")
                .withColumns(newDataColumnBuilder().withName("name").withLabel("Name")
                        .withVisible(true).withDataFeature(parentName).build())
                .build());

        // Child entity inheriting from parent
        DataMember childExtra = newDataMemberBuilder()
                .withName("country").withMemberType(MemberType.STORED).withDataType(string).build();
        childExtra.setBinding(childExtra);

        EntityType childEntity = newEntityTypeBuilder()
                .withName("InternationalOrderInfo")
                .withAttributes(childExtra)
                .withGeneralizations(newGeneralizationBuilder().withTarget(parentEntity).build())
                .build();
        childEntity.setMapping(newMappingBuilder().withTarget(childEntity).build());

        childEntity.setView(newTransferObjectViewBuilder()
                .withName("InternationalOrderInfoView").withLabel("International Order Info").withFrame(false)
                .withComponents(
                        newDataFieldBuilder().withName("country").withLabel("Country")
                                .withDataFeature(childExtra).withCol(6).build(),
                        newOperationFormBuilder().withName("changeShipment").withLabel("Change Shipment")
                                .withCol(6).withStretch(Stretch.BOTH).withOperation("changeShipment").build())
                .build());
        childEntity.setForm(newTransferObjectFormBuilder()
                .withName("InternationalOrderInfoForm").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("country").withLabel("Country")
                        .withDataFeature(childExtra).withCol(6).build())
                .build());
        childEntity.setTable(newTransferObjectTableBuilder()
                .withName("InternationalOrderInfo").withLabel("International Order Infos")
                .withColumns(newDataColumnBuilder().withName("country").withLabel("Country")
                        .withVisible(true).withDataFeature(childExtra).build())
                .build());

        // Actor
        TransferObjectType application = newTransferObjectTypeBuilder()
                .withName("TestApplication").build();

        OneWayRelationMember appParents = newOneWayRelationMemberBuilder()
                .withName("orders").withTarget(parentEntity)
                .withMemberType(MemberType.DERIVED).withRelationKind(RelationKind.AGGREGATION)
                .withGetterExpression("TestModel::OrderInfo")
                .withCreateable(true).withUpdateable(true).withDeleteable(true)
                .withLower(0).withUpper(-1).build();
        OneWayRelationMember appChildren = newOneWayRelationMemberBuilder()
                .withName("intlOrders").withTarget(childEntity)
                .withMemberType(MemberType.DERIVED).withRelationKind(RelationKind.AGGREGATION)
                .withGetterExpression("TestModel::InternationalOrderInfo")
                .withCreateable(true).withUpdateable(true).withDeleteable(true)
                .withLower(0).withUpper(-1).build();
        useTransferObjectType(application).withRelations(appParents, appChildren).build();

        ActorType actor = newActorTypeBuilder()
                .withName("actor").withPrincipal(application).withRealm("sandbox").withManaged(false).build();
        useTransferObjectType(application).withActorType(actor).build();

        Access accessParent = newAccessBuilder()
                .withName("orders").withTarget(parentEntity)
                .withLower(0).withUpper(-1).withCreateable(true).build();
        Access accessChild = newAccessBuilder()
                .withName("intlOrders").withTarget(childEntity)
                .withLower(0).withUpper(-1).withCreateable(true).build();
        useActorType(actor).withAccesses(accessParent, accessChild).build();

        return newModelBuilder()
                .withName("TestModel")
                .withElements(typesPackage(string), parentEntity, childEntity,
                        inputType, application, actor)
                .build();
    }

    /**
     * DIFF-5: OperationFormCallAction.targetDataElement null for inherited operations.
     *
     * Parent defines two operations (changeShipment with input, ship without params).
     * Child inherits both. Actor accesses only the child via a relation (RelationViewPage).
     *
     * ETL sets targetDataElement on OperationFormCallAction to the OperationType.
     * Zeta leaves it null because the cloned OperationType lookup fails for inherited ops.
     */
    public static Model buildOperationFormCallActionTargetDataElementModel() {
        StringType string = stringType();

        // Input transfer object type for changeShipment
        DataMember inputAddr = newDataMemberBuilder()
                .withName("address").withMemberType(MemberType.TRANSIENT).withDataType(string).build();

        TransferObjectType inputType = newTransferObjectTypeBuilder()
                .withName("ShipmentInput")
                .withAttributes(inputAddr)
                .build();
        inputType.setView(newTransferObjectViewBuilder()
                .withName("ShipmentInputView").withLabel("Shipment Input").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("address").withLabel("Address")
                        .withDataFeature(inputAddr).withCol(12).build())
                .build());
        inputType.setForm(newTransferObjectFormBuilder()
                .withName("ShipmentInputForm").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("address").withLabel("Address")
                        .withDataFeature(inputAddr).withCol(12).build())
                .build());
        inputType.setTable(newTransferObjectTableBuilder()
                .withName("ShipmentInput").withLabel("Shipment Inputs")
                .withColumns(newDataColumnBuilder().withName("address").withLabel("Address")
                        .withVisible(true).withDataFeature(inputAddr).build())
                .build());

        // Parent entity with two operations
        DataMember parentName = newDataMemberBuilder()
                .withName("name").withMemberType(MemberType.STORED).withDataType(string).build();
        parentName.setBinding(parentName);

        EntityType parentEntity = newEntityTypeBuilder()
                .withName("OrderInfo")
                .withAttributes(parentName)
                .build();
        parentEntity.setMapping(newMappingBuilder().withTarget(parentEntity).build());

        Operation changeShipment = newOperationBuilder()
                .withName("changeShipment")
                .withOperationType(hu.blackbelt.judo.meta.esm.operation.OperationType.INSTANCE)
                .withInput(newParameterBuilder().withName("input").withTarget(inputType)
                        .withLower(1).withUpper(1).build())
                .withBinding("")
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .build();
        Operation ship = newOperationBuilder()
                .withName("ship")
                .withOperationType(hu.blackbelt.judo.meta.esm.operation.OperationType.INSTANCE)
                .withBinding("")
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .build();
        useEntityType(parentEntity).withOperations(changeShipment, ship).build();

        parentEntity.setView(newTransferObjectViewBuilder()
                .withName("OrderInfoView").withLabel("Order Info").withFrame(false)
                .withComponents(
                        newDataFieldBuilder().withName("name").withLabel("Name")
                                .withDataFeature(parentName).withCol(6).build(),
                        newOperationFormBuilder().withName("changeShipment").withLabel("Change Shipment")
                                .withCol(6).withStretch(Stretch.BOTH).withOperation("changeShipment").build(),
                        newOperationFormBuilder().withName("ship").withLabel("Ship")
                                .withCol(6).withStretch(Stretch.BOTH).withOperation("ship").build())
                .build());
        parentEntity.setForm(newTransferObjectFormBuilder()
                .withName("OrderInfoForm").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("name").withLabel("Name")
                        .withDataFeature(parentName).withCol(6).build())
                .build());
        parentEntity.setTable(newTransferObjectTableBuilder()
                .withName("OrderInfo").withLabel("Order Infos")
                .withColumns(newDataColumnBuilder().withName("name").withLabel("Name")
                        .withVisible(true).withDataFeature(parentName).build())
                .build());

        // Child entity inheriting from parent
        DataMember childExtra = newDataMemberBuilder()
                .withName("country").withMemberType(MemberType.STORED).withDataType(string).build();
        childExtra.setBinding(childExtra);

        EntityType childEntity = newEntityTypeBuilder()
                .withName("InternationalOrderInfo")
                .withAttributes(childExtra)
                .withGeneralizations(newGeneralizationBuilder().withTarget(parentEntity).build())
                .build();
        childEntity.setMapping(newMappingBuilder().withTarget(childEntity).build());

        childEntity.setView(newTransferObjectViewBuilder()
                .withName("InternationalOrderInfoView").withLabel("International Order Info").withFrame(false)
                .withComponents(
                        newDataFieldBuilder().withName("country").withLabel("Country")
                                .withDataFeature(childExtra).withCol(6).build(),
                        newOperationFormBuilder().withName("changeShipment").withLabel("Change Shipment")
                                .withCol(6).withStretch(Stretch.BOTH).withOperation("changeShipment").build(),
                        newOperationFormBuilder().withName("ship").withLabel("Ship")
                                .withCol(6).withStretch(Stretch.BOTH).withOperation("ship").build())
                .build());
        childEntity.setForm(newTransferObjectFormBuilder()
                .withName("InternationalOrderInfoForm").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("country").withLabel("Country")
                        .withDataFeature(childExtra).withCol(6).build())
                .build());
        childEntity.setTable(newTransferObjectTableBuilder()
                .withName("InternationalOrderInfo").withLabel("International Order Infos")
                .withColumns(newDataColumnBuilder().withName("country").withLabel("Country")
                        .withVisible(true).withDataFeature(childExtra).build())
                .build());

        // Actor with access to child only (triggers RelationViewPage)
        TransferObjectType application = newTransferObjectTypeBuilder()
                .withName("TestApplication").build();

        OneWayRelationMember appChildren = newOneWayRelationMemberBuilder()
                .withName("intlOrders").withTarget(childEntity)
                .withMemberType(MemberType.DERIVED).withRelationKind(RelationKind.AGGREGATION)
                .withGetterExpression("TestModel::InternationalOrderInfo")
                .withCreateable(true).withUpdateable(true).withDeleteable(true)
                .withLower(0).withUpper(-1).build();
        useTransferObjectType(application).withRelations(appChildren).build();

        ActorType actor = newActorTypeBuilder()
                .withName("actor").withPrincipal(application).withRealm("sandbox").withManaged(false).build();
        useTransferObjectType(application).withActorType(actor).build();

        Access accessChild = newAccessBuilder()
                .withName("intlOrders").withTarget(childEntity)
                .withLower(0).withUpper(-1).withCreateable(true).build();
        useActorType(actor).withAccesses(accessChild).build();

        return newModelBuilder()
                .withName("TestModel")
                .withElements(typesPackage(string), parentEntity, childEntity,
                        inputType, application, actor)
                .build();
    }

    /**
     * DIFF-6: Full inherited operation parity — integration test covering all 3 categories.
     *
     * Combines: input + output + fault parameters, inherited ops, 2 actor accesses.
     * Mirrors the Northwind pattern that produces 15 differences.
     *
     * Categories covered:
     *   1. Operation parameters on correct ClassType (parent has params, child has discriminated copies)
     *   2. OperationFormCallAction.targetDataElement non-null for inherited ops
     *   3. PageDefinition.dataElement correct for inherited operation forms
     */
    public static Model buildInheritedOperationFullParityModel() {
        StringType string = stringType();

        // Fault transfer object type
        DataMember faultMsg = newDataMemberBuilder()
                .withName("message").withMemberType(MemberType.TRANSIENT).withDataType(string).build();
        TransferObjectType faultType = newTransferObjectTypeBuilder()
                .withName("ShipmentFault")
                .withAttributes(faultMsg)
                .build();
        faultType.setView(newTransferObjectViewBuilder()
                .withName("ShipmentFaultView").withLabel("Shipment Fault").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("message").withLabel("Message")
                        .withDataFeature(faultMsg).withCol(12).build())
                .build());
        faultType.setForm(newTransferObjectFormBuilder()
                .withName("ShipmentFaultForm").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("message").withLabel("Message")
                        .withDataFeature(faultMsg).withCol(12).build())
                .build());
        faultType.setTable(newTransferObjectTableBuilder()
                .withName("ShipmentFault").withLabel("Shipment Faults")
                .withColumns(newDataColumnBuilder().withName("message").withLabel("Message")
                        .withVisible(true).withDataFeature(faultMsg).build())
                .build());

        // Input transfer object type
        DataMember inputAddr = newDataMemberBuilder()
                .withName("address").withMemberType(MemberType.TRANSIENT).withDataType(string).build();
        TransferObjectType inputType = newTransferObjectTypeBuilder()
                .withName("ShipmentInput")
                .withAttributes(inputAddr)
                .build();
        inputType.setView(newTransferObjectViewBuilder()
                .withName("ShipmentInputView").withLabel("Shipment Input").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("address").withLabel("Address")
                        .withDataFeature(inputAddr).withCol(12).build())
                .build());
        inputType.setForm(newTransferObjectFormBuilder()
                .withName("ShipmentInputForm").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("address").withLabel("Address")
                        .withDataFeature(inputAddr).withCol(12).build())
                .build());
        inputType.setTable(newTransferObjectTableBuilder()
                .withName("ShipmentInput").withLabel("Shipment Inputs")
                .withColumns(newDataColumnBuilder().withName("address").withLabel("Address")
                        .withVisible(true).withDataFeature(inputAddr).build())
                .build());

        // Output transfer object type
        DataMember outputStatus = newDataMemberBuilder()
                .withName("status").withMemberType(MemberType.TRANSIENT).withDataType(string).build();
        TransferObjectType outputType = newTransferObjectTypeBuilder()
                .withName("ShipmentOutput")
                .withAttributes(outputStatus)
                .build();
        outputType.setView(newTransferObjectViewBuilder()
                .withName("ShipmentOutputView").withLabel("Shipment Output").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("status").withLabel("Status")
                        .withDataFeature(outputStatus).withCol(12).build())
                .build());
        outputType.setForm(newTransferObjectFormBuilder()
                .withName("ShipmentOutputForm").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("status").withLabel("Status")
                        .withDataFeature(outputStatus).withCol(12).build())
                .build());
        outputType.setTable(newTransferObjectTableBuilder()
                .withName("ShipmentOutput").withLabel("Shipment Outputs")
                .withColumns(newDataColumnBuilder().withName("status").withLabel("Status")
                        .withVisible(true).withDataFeature(outputStatus).build())
                .build());

        // Parent entity with operation that has input, output, and fault
        DataMember parentName = newDataMemberBuilder()
                .withName("name").withMemberType(MemberType.STORED).withDataType(string).build();
        parentName.setBinding(parentName);

        EntityType parentEntity = newEntityTypeBuilder()
                .withName("OrderInfo")
                .withAttributes(parentName)
                .build();
        parentEntity.setMapping(newMappingBuilder().withTarget(parentEntity).build());

        Operation changeShipment = newOperationBuilder()
                .withName("changeShipment")
                .withOperationType(hu.blackbelt.judo.meta.esm.operation.OperationType.INSTANCE)
                .withInput(newParameterBuilder().withName("input").withTarget(inputType)
                        .withLower(1).withUpper(1).build())
                .withOutput(newParameterBuilder().withName("output").withTarget(outputType)
                        .withLower(1).withUpper(1).build())
                .withFaults(newParameterBuilder().withName("shipmentFault").withTarget(faultType)
                        .withLower(1).withUpper(1).build())
                .withBinding("")
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .build();
        useEntityType(parentEntity).withOperations(changeShipment).build();

        parentEntity.setView(newTransferObjectViewBuilder()
                .withName("OrderInfoView").withLabel("Order Info").withFrame(false)
                .withComponents(
                        newDataFieldBuilder().withName("name").withLabel("Name")
                                .withDataFeature(parentName).withCol(6).build(),
                        newOperationFormBuilder().withName("changeShipment").withLabel("Change Shipment")
                                .withCol(6).withStretch(Stretch.BOTH).withOperation("changeShipment").build())
                .build());
        parentEntity.setForm(newTransferObjectFormBuilder()
                .withName("OrderInfoForm").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("name").withLabel("Name")
                        .withDataFeature(parentName).withCol(6).build())
                .build());
        parentEntity.setTable(newTransferObjectTableBuilder()
                .withName("OrderInfo").withLabel("Order Infos")
                .withColumns(newDataColumnBuilder().withName("name").withLabel("Name")
                        .withVisible(true).withDataFeature(parentName).build())
                .build());

        // Child entity inheriting from parent, plus its own operation "ship"
        DataMember childExtra = newDataMemberBuilder()
                .withName("country").withMemberType(MemberType.STORED).withDataType(string).build();
        childExtra.setBinding(childExtra);

        EntityType childEntity = newEntityTypeBuilder()
                .withName("InternationalOrderInfo")
                .withAttributes(childExtra)
                .withGeneralizations(newGeneralizationBuilder().withTarget(parentEntity).build())
                .build();
        childEntity.setMapping(newMappingBuilder().withTarget(childEntity).build());

        Operation ship = newOperationBuilder()
                .withName("ship")
                .withOperationType(hu.blackbelt.judo.meta.esm.operation.OperationType.INSTANCE)
                .withBinding("")
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .build();
        useEntityType(childEntity).withOperations(ship).build();

        childEntity.setView(newTransferObjectViewBuilder()
                .withName("InternationalOrderInfoView").withLabel("International Order Info").withFrame(false)
                .withComponents(
                        newDataFieldBuilder().withName("country").withLabel("Country")
                                .withDataFeature(childExtra).withCol(6).build(),
                        newOperationFormBuilder().withName("changeShipment").withLabel("Change Shipment")
                                .withCol(6).withStretch(Stretch.BOTH).withOperation("changeShipment").build(),
                        newOperationFormBuilder().withName("ship").withLabel("Ship")
                                .withCol(6).withStretch(Stretch.BOTH).withOperation("ship").build())
                .build());
        childEntity.setForm(newTransferObjectFormBuilder()
                .withName("InternationalOrderInfoForm").withFrame(false)
                .withComponents(newDataFieldBuilder().withName("country").withLabel("Country")
                        .withDataFeature(childExtra).withCol(6).build())
                .build());
        childEntity.setTable(newTransferObjectTableBuilder()
                .withName("InternationalOrderInfo").withLabel("International Order Infos")
                .withColumns(newDataColumnBuilder().withName("country").withLabel("Country")
                        .withVisible(true).withDataFeature(childExtra).build())
                .build());

        // Actor with two accesses
        TransferObjectType application = newTransferObjectTypeBuilder()
                .withName("TestApplication").build();

        OneWayRelationMember appParents = newOneWayRelationMemberBuilder()
                .withName("orders").withTarget(parentEntity)
                .withMemberType(MemberType.DERIVED).withRelationKind(RelationKind.AGGREGATION)
                .withGetterExpression("TestModel::OrderInfo")
                .withCreateable(true).withUpdateable(true).withDeleteable(true)
                .withLower(0).withUpper(-1).build();
        OneWayRelationMember appChildren = newOneWayRelationMemberBuilder()
                .withName("intlOrders").withTarget(childEntity)
                .withMemberType(MemberType.DERIVED).withRelationKind(RelationKind.AGGREGATION)
                .withGetterExpression("TestModel::InternationalOrderInfo")
                .withCreateable(true).withUpdateable(true).withDeleteable(true)
                .withLower(0).withUpper(-1).build();
        useTransferObjectType(application).withRelations(appParents, appChildren).build();

        ActorType actor = newActorTypeBuilder()
                .withName("actor").withPrincipal(application).withRealm("sandbox").withManaged(false).build();
        useTransferObjectType(application).withActorType(actor).build();

        Access accessParent = newAccessBuilder()
                .withName("orders").withTarget(parentEntity)
                .withLower(0).withUpper(-1).withCreateable(true).build();
        Access accessChild = newAccessBuilder()
                .withName("intlOrders").withTarget(childEntity)
                .withLower(0).withUpper(-1).withCreateable(true).build();
        useActorType(actor).withAccesses(accessParent, accessChild).build();

        return newModelBuilder()
                .withName("TestModel")
                .withElements(typesPackage(string), parentEntity, childEntity,
                        faultType, inputType, outputType, application, actor)
                .build();
    }
}
