package hu.blackbelt.judo.tatami.esm2ui.zeta.transformations.ui;

/*-
 * #%L
 * Judo :: Tatami :: ESM2UI :: Zeta Transformations
 * %%
 * Copyright (C) 2018 - 2024 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * SPDX-License-Identifier: EPL-2.0
 * #L%
 */

import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.ReferenceTypedElement;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.DataColumn;
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField;
import hu.blackbelt.judo.meta.esm.ui.VisualElement;
import hu.blackbelt.judo.meta.ui.AutocompleteAddActionDefinition;
import hu.blackbelt.judo.meta.ui.AutocompleteRangeActionDefinition;
import hu.blackbelt.judo.meta.ui.BulkDeleteActionDefinition;
import hu.blackbelt.judo.meta.ui.BulkRemoveActionDefinition;
import hu.blackbelt.judo.meta.ui.Button;
import hu.blackbelt.judo.meta.ui.ButtonGroup;
import hu.blackbelt.judo.meta.ui.ClearActionDefinition;
import hu.blackbelt.judo.meta.ui.Column;
import hu.blackbelt.judo.meta.ui.ExportActionDefinition;
import hu.blackbelt.judo.meta.ui.Filter;
import hu.blackbelt.judo.meta.ui.FilterActionDefinition;
import hu.blackbelt.judo.meta.ui.Icon;
import hu.blackbelt.judo.meta.ui.InlineCreateRowActionDefinition;
import hu.blackbelt.judo.meta.ui.OpenAddSelectorActionDefinition;
import hu.blackbelt.judo.meta.ui.OpenPageActionDefinition;
import hu.blackbelt.judo.meta.ui.RefreshActionDefinition;
import hu.blackbelt.judo.meta.ui.RemoveActionDefinition;
import hu.blackbelt.judo.meta.ui.RowDeleteActionDefinition;
import hu.blackbelt.judo.meta.ui.Table;
import hu.blackbelt.judo.meta.ui.TableRepresentation;
import hu.blackbelt.judo.meta.ui.data.AttributeType;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.MemberType;
import hu.blackbelt.judo.meta.ui.data.RelationKind;
import hu.blackbelt.judo.meta.ui.data.RelationType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmClassExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmDataColumnExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmReferenceTypedElementExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmRelationFeatureExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmTabularExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmTabularReferenceFieldExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmVisualElementExtensions;
import hu.blackbelt.judo.zeta.annotation.Extends;
import hu.blackbelt.judo.zeta.annotation.Greedy;
import hu.blackbelt.judo.zeta.annotation.Guard;
import hu.blackbelt.judo.zeta.annotation.Lazy;
import hu.blackbelt.judo.zeta.annotation.TransformRule;
import hu.blackbelt.judo.zeta.annotation.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
import org.eclipse.emf.ecore.EObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.*;

/**
 * Transformation rules for ESM TabularReferenceField (TABLE type) to UI Table.
 * Includes all action definitions, buttons, icons, and button groups.
 *
 * <p>ETL Source: transformations/ui/modules/ui/tabularReferenceFieldTable.etl</p>
 */
@TransformationContext(
    source = TabularReferenceField.class,
    target = Table.class
)
public class TabularReferenceFieldTableTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(TabularReferenceFieldTableTransformations.class);

    private static final double APPLICATION_COLUMNS = 12.0;

    public TabularReferenceFieldTableTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Main Table Visual Element ====================

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_TABLE,
        description = "Transform ESM TabularReferenceField (TABLE type) to UI Table"
    )
    @Greedy
    @Extends(TABULAR)
    @Guard(method = "isTableType")
    public TransformFunction<TabularReferenceField, Table> tabularReferenceFieldTableVisualElement() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            EsmUtils esmUtils = ctx.getAttribute("esmUtils");
            String baseId = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")";

            Table target = ctx.createTarget(Table.class);
            IdExtensions.setId(target, baseId + "/TabularReferenceFieldRelationDefinedTable");
            target.setSourceId(IdExtensions.getId(source));

            // Set visual properties
            target.setName(source.getName());
            target.setLabel(source.getLabel());
            target.setCol(APPLICATION_COLUMNS);
            target.setRow(12.0);

            // Set icon
            if (source.getIconName() != null && !source.getIconName().isEmpty()) {
                Icon icon = createTableIcon(source, actorType, ctx);
                target.setIcon(icon);
            }

            // Set rows per page if defined
            if (source.getRowsPerPage() != null) {
                target.setRowsPerPage(source.getRowsPerPage());
            }

            // Set small table flag
            if (source.isSmallTable()) {
                target.setIsSmallTable(true);
            }

            // Set inline editable and representation component
            target.setIsInlineEditable(source.isIsInlineEditable());
            target.setRepresentationComponent(EsmVisualElementExtensions.getTableRepresentation(source));

            // Get relation feature and member
            var relationFeature = source.getRelationFeature();
            ReferenceTypedElement relation = relationFeature != null ? relationFeature.getMember() : null;
            RelationFeature relFeature = relation instanceof RelationFeature ? (RelationFeature) relation : null;

            // Create and set dataElement (RelationType)
            if (relation != null) {
                RelationType dataElement = createRelationType(source, relation, actorType, esmUtils, ctx);
                target.setDataElement(dataElement);
                target.setRelationName(relation.getName());
            }

            // Set isEager
            if (relation != null && EsmReferenceTypedElementExtensions.isEager(relation, getRoot(source))) {
                target.setIsEager(true);
            }

            // Set selector rows per page (with fallback to target table)
            if (source.getSelectorRowsPerPage() != null) {
                target.setSelectorRowsPerPage(source.getSelectorRowsPerPage());
            } else if (relation != null && relation.getTarget() instanceof TransferObjectType) {
                TransferObjectType tot = (TransferObjectType) relation.getTarget();
                if (tot.getTable() != null) {
                    if (tot.getTable().getSelectorRowsPerPage() != null) {
                        target.setSelectorRowsPerPage(tot.getTable().getSelectorRowsPerPage());
                    } else if (tot.getTable().getRowsPerPage() != null) {
                        target.setSelectorRowsPerPage(tot.getTable().getRowsPerPage());
                    }
                }
            }

            // Set action column width
            if (source.getActionColumnWidth() != null) {
                target.setActionColumnWidth(source.getActionColumnWidth());
            }

            // Set crud operations displayed
            if (source.getCrudOperationsDisplayed() != null) {
                target.setCrudOperationsDisplayed(source.getCrudOperationsDisplayed());
            }

            // Set transfer operations displayed
            if (source.getTransferOperationsDisplayed() != null) {
                target.setTransferOperationsDisplayed(source.getTransferOperationsDisplayed());
            }

            // Set checkbox selection
            target.setCheckboxSelection(EsmVisualElementExtensions.getCheckboxSelection(source));

            // Add columns and filters
            boolean userDefinedFilters = EsmTabularExtensions.userDefinedFilters(source);
            for (hu.blackbelt.judo.meta.esm.ui.Column esmColumn : source.getColumns()) {
                if (esmColumn instanceof DataColumn) {
                    DataColumn dataColumn = (DataColumn) esmColumn;
                    if (EsmDataColumnExtensions.isQueryComponent(dataColumn)) {
                        continue;
                    }
                    Column uiColumn = createColumn(dataColumn, actorType, ctx);
                    if (uiColumn != null) {
                        target.getColumns().add(uiColumn);
                        // Add filter for filterable columns if not user-defined filters
                        if (!userDefinedFilters && uiColumn.getAttributeType() != null
                                && uiColumn.getAttributeType().isIsFilterable()) {
                            Filter filter = createColumnFilter(dataColumn, uiColumn, actorType, ctx);
                            if (filter != null) {
                                target.getFilters().add(filter);
                            }
                        }
                    }
                }
            }

            // Add user-defined filters (DataFilter elements) - create inline
            // Get ClassType from the relation's target for attributeType lookup
            ClassType filterClassType = null;
            if (relation != null && relation.getTarget() instanceof TransferObjectType) {
                TransferObjectType tot = (TransferObjectType) relation.getTarget();
                filterClassType = ctx.equivalent(tot, ClassType.class);
            }
            for (hu.blackbelt.judo.meta.esm.ui.Filter esmFilter : source.getFilters()) {
                if (esmFilter instanceof hu.blackbelt.judo.meta.esm.ui.DataFilter) {
                    hu.blackbelt.judo.meta.esm.ui.DataFilter dataFilter =
                        (hu.blackbelt.judo.meta.esm.ui.DataFilter) esmFilter;
                    Filter uiFilter = createFilter(dataFilter, filterClassType, actorType, ctx);
                    if (uiFilter != null) {
                        target.getFilters().add(uiFilter);
                    }
                }
            }

            // Add annotations
            source.getAppliedAnnotations().forEach(annotation -> {
                hu.blackbelt.judo.meta.ui.data.Annotation uiAnnotation =
                    ctx.equivalent(annotation, hu.blackbelt.judo.meta.ui.data.Annotation.class);
                if (uiAnnotation != null) {
                    target.getAnnotations().add(uiAnnotation);
                }
            });

            // Set showTotalCount if countRows is defined
            if (source.isCountRows()) {
                target.setShowTotalCount(true);
            }

            // Set autocomplete action definitions if representation is TAG
            if (TableRepresentation.TAG.equals(target.getRepresentationComponent())) {
                target.setAutocompleteRangeActionDefinition(createAutocompleteRangeActionDefinition(source, relation, actorType, ctx));
                target.setAutocompleteAddActionDefinition(createAutocompleteAddActionDefinition(source, relation, actorType, ctx));
            }

            // Create button groups
            target.setTableActionButtonGroup(createTableActionButtonGroup(source, relation, relFeature, actorType, esmUtils, ctx));
            target.setRowActionButtonGroup(createRowActionButtonGroup(source, relation, relFeature, actorType, esmUtils, ctx));

            // Add additional mask attributes from mask features
            if (source.getAdditionalMaskFeatures() != null) {
                for (var maskFeature : source.getAdditionalMaskFeatures()) {
                    if (maskFeature.getMember() != null) {
                        AttributeType attrType = ctx.equivalent(maskFeature.getMember(), AttributeType.class);
                        if (attrType != null) {
                            target.getAdditionalMaskAttributes().add(attrType);
                        }
                    }
                }
            }

            // Set disabled flag based on dataElement properties
            if (target.getDataElement() != null) {
                RelationType relType = (RelationType) target.getDataElement();
                boolean disabled = !(relType.getMemberType() == MemberType.STORED
                        && relType.getRelationKind() == RelationKind.AGGREGATION);
                target.setDisabled(disabled);
            }

            // Add to parent container
            addToContainer(source, target, ctx);

            LOG.debug("TabularReferenceFieldRelationDefinedTable: {}", target.getName());
            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean isTableType(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof TabularReferenceField)) {
            return false;
        }
        TabularReferenceField source = (TabularReferenceField) eObject;
        ActorType actorType = ctx.getAttribute("actorType");

        // Must be table type (not button, not link)
        if (!EsmTabularReferenceFieldExtensions.isTableType(source)) {
            return false;
        }
        // Must be available
        if (!EsmTabularReferenceFieldExtensions.isAvailable(source)) {
            return false;
        }
        // Must have transfer object type
        var tot = EsmVisualElementExtensions.getTransferObjectType(source);
        if (tot == null) {
            return false;
        }
        // Must be generated for this actor
        if (!EsmClassExtensions.isGenerated(tot, actorType)) {
            return false;
        }
        // Relation must have upper == -1 (multi-valued)
        var relationFeature = source.getRelationFeature();
        ReferenceTypedElement relation = relationFeature != null ? relationFeature.getMember() : null;
        if (relation == null || relation.getUpper() != -1) {
            return false;
        }
        return true;
    }

    // ==================== Lazy ActionDefinition Rules ====================
    // These rules create ActionDefinitions that can be shared between Buttons and Actions

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_FILTER_ACTION_DEFINITION,
        description = "Create FilterActionDefinition for TabularReferenceField table"
    )
    @Lazy
    @Guard(method = "isTableType")
    public TransformFunction<TabularReferenceField, FilterActionDefinition> tabularReferenceTableFilterActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            LOG.debug("LAZY RULE: Creating FilterActionDefinition for {}", source.getName());

            FilterActionDefinition target = ctx.createTarget(FilterActionDefinition.class);
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableFilterActionDefinition");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::Filter");
            target.setIsContainedRelationAction(true);

            LOG.debug("TabularReferenceTableFilterActionDefinition: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_REFRESH_ACTION_DEFINITION,
        description = "Create RefreshActionDefinition for TabularReferenceField table"
    )
    @Lazy
    @Guard(method = "isTableType")
    public TransformFunction<TabularReferenceField, RefreshActionDefinition> tabularReferenceTableRefreshActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            LOG.debug("LAZY RULE: Creating RefreshActionDefinition for {}", source.getName());

            RefreshActionDefinition target = ctx.createTarget(RefreshActionDefinition.class);
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRefreshActionDefinition");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::Refresh");
            target.setIsContainedRelationAction(true);

            LOG.debug("TabularReferenceTableRefreshActionDefinition: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_EXPORT_ACTION_DEFINITION,
        description = "Create ExportActionDefinition for TabularReferenceField table"
    )
    @Lazy
    @Guard(method = "isTableType")
    public TransformFunction<TabularReferenceField, ExportActionDefinition> tabularReferenceTableExportActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            LOG.debug("LAZY RULE: Creating ExportActionDefinition for {}", source.getName());

            ExportActionDefinition target = ctx.createTarget(ExportActionDefinition.class);
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableExportActionDefinition");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::Export");
            target.setIsContainedRelationAction(true);

            LOG.debug("TabularReferenceTableExportActionDefinition: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_OPEN_CREATE_FORM_ACTION_DEFINITION,
        description = "Create OpenCreateFormActionDefinition for TabularReferenceField table"
    )
    @Lazy
    @Guard(method = "isTableType")
    public TransformFunction<TabularReferenceField, hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition> tabularReferenceTableOpenCreateFormActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            LOG.debug("LAZY RULE: Creating OpenCreateFormActionDefinition for {}", source.getName());

            hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition target =
                ctx.createTarget(hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition.class);
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableCreateOpenActionDefinition");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::Create::Open");
            target.setIsContainedRelationAction(true);

            LOG.debug("TabularReferenceTableOpenCreateFormActionDefinition: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_INLINE_CREATE_ROW_ACTION_DEFINITION,
        description = "Create InlineCreateRowActionDefinition for TabularReferenceField table"
    )
    @Lazy
    @Guard(method = "isTableType")
    public TransformFunction<TabularReferenceField, InlineCreateRowActionDefinition> tabularReferenceTableInlineCreateRowActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            LOG.debug("LAZY RULE: Creating InlineCreateRowActionDefinition for {}", source.getName());

            var relationFeature = source.getRelationFeature();
            ReferenceTypedElement relation = relationFeature != null ? relationFeature.getMember() : null;

            InlineCreateRowActionDefinition target = ctx.createTarget(InlineCreateRowActionDefinition.class);
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableInlineCreateRowActionDefinition");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::Inline::Create::Row");
            target.setIsContainedRelationAction(true);

            if (relation != null && relation.getTarget() instanceof TransferObjectType) {
                TransferObjectType tot = (TransferObjectType) relation.getTarget();
                ClassType classType = ctx.equivalent(tot, ClassType.class);
                target.setTargetType(classType);
            }

            LOG.debug("TabularReferenceTableInlineCreateRowActionDefinition: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_OPEN_ADD_SELECTOR_ACTION_DEFINITION,
        description = "Create OpenAddSelectorActionDefinition for TabularReferenceField table"
    )
    @Lazy
    @Guard(method = "isTableType")
    public TransformFunction<TabularReferenceField, OpenAddSelectorActionDefinition> tabularReferenceTableOpenAddSelectorActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            LOG.debug("LAZY RULE: Creating OpenAddSelectorActionDefinition for {}", source.getName());

            OpenAddSelectorActionDefinition target = ctx.createTarget(OpenAddSelectorActionDefinition.class);
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableAddSelectorOpenPageActionDefinition");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::Add::Open::Selector");
            target.setIsContainedRelationAction(true);

            LOG.debug("TabularReferenceTableOpenAddSelectorActionDefinition: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_CLEAR_ACTION_DEFINITION,
        description = "Create ClearActionDefinition for TabularReferenceField table"
    )
    @Lazy
    @Guard(method = "isTableType")
    public TransformFunction<TabularReferenceField, ClearActionDefinition> tabularReferenceTableClearActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            LOG.debug("LAZY RULE: Creating ClearActionDefinition for {}", source.getName());

            ClearActionDefinition target = ctx.createTarget(ClearActionDefinition.class);
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableClearActionDefinition");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::Clear");
            target.setIsContainedRelationAction(true);

            LOG.debug("TabularReferenceTableClearActionDefinition: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_BULK_REMOVE_ACTION_DEFINITION,
        description = "Create BulkRemoveActionDefinition for TabularReferenceField table"
    )
    @Lazy
    @Guard(method = "isTableType")
    public TransformFunction<TabularReferenceField, BulkRemoveActionDefinition> tabularReferenceTableBulkRemoveActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            LOG.debug("LAZY RULE: Creating BulkRemoveActionDefinition for {}", source.getName());

            var relationFeature = source.getRelationFeature();
            ReferenceTypedElement relation = relationFeature != null ? relationFeature.getMember() : null;

            BulkRemoveActionDefinition target = ctx.createTarget(BulkRemoveActionDefinition.class);
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableBulkRemoveActionDefinition");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::BulkRemove");
            target.setIsContainedRelationAction(true);
            target.setIsBulk(true);

            if (relation != null && relation.getTarget() instanceof TransferObjectType) {
                TransferObjectType tot = (TransferObjectType) relation.getTarget();
                ClassType classType = ctx.equivalent(tot, ClassType.class);
                target.setTargetType(classType);
            }

            LOG.debug("TabularReferenceTableBulkRemoveActionDefinition: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_BULK_DELETE_ACTION_DEFINITION,
        description = "Create BulkDeleteActionDefinition for TabularReferenceField table"
    )
    @Lazy
    @Guard(method = "isTableType")
    public TransformFunction<TabularReferenceField, BulkDeleteActionDefinition> tabularReferenceTableBulkDeleteActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            LOG.debug("LAZY RULE: Creating BulkDeleteActionDefinition for {}", source.getName());

            var relationFeature = source.getRelationFeature();
            ReferenceTypedElement relation = relationFeature != null ? relationFeature.getMember() : null;

            BulkDeleteActionDefinition target = ctx.createTarget(BulkDeleteActionDefinition.class);
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableBulkDeleteActionDefinition");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::BulkDelete");
            target.setIsContainedRelationAction(true);
            target.setIsBulk(true);

            if (relation != null && relation.getTarget() instanceof TransferObjectType) {
                TransferObjectType tot = (TransferObjectType) relation.getTarget();
                ClassType classType = ctx.equivalent(tot, ClassType.class);
                target.setTargetType(classType);
            }

            LOG.debug("TabularReferenceTableBulkDeleteActionDefinition: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_ROW_VIEW_ACTION_DEFINITION,
        description = "Create OpenPageActionDefinition for TabularReferenceField table row view"
    )
    @Lazy
    @Guard(method = "isTableType")
    public TransformFunction<TabularReferenceField, OpenPageActionDefinition> tabularReferenceTableRowViewActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            LOG.debug("LAZY RULE: Creating OpenPageActionDefinition (row view) for {}", source.getName());

            var relationFeature = source.getRelationFeature();
            ReferenceTypedElement relation = relationFeature != null ? relationFeature.getMember() : null;

            OpenPageActionDefinition target = ctx.createTarget(OpenPageActionDefinition.class);
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRowViewActionDefinition");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::View");
            target.setIsContainedRelationAction(true);

            if (relation != null && relation.getTarget() instanceof TransferObjectType) {
                TransferObjectType tot = (TransferObjectType) relation.getTarget();
                ClassType classType = ctx.equivalent(tot, ClassType.class);
                target.setTargetType(classType);
            }

            LOG.debug("TabularReferenceTableRowViewActionDefinition: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_ROW_REMOVE_ACTION_DEFINITION,
        description = "Create RemoveActionDefinition for TabularReferenceField table row"
    )
    @Lazy
    @Guard(method = "isTableType")
    public TransformFunction<TabularReferenceField, RemoveActionDefinition> tabularReferenceTableRowRemoveActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            LOG.debug("LAZY RULE: Creating RemoveActionDefinition for {}", source.getName());

            var relationFeature = source.getRelationFeature();
            ReferenceTypedElement relation = relationFeature != null ? relationFeature.getMember() : null;

            RemoveActionDefinition target = ctx.createTarget(RemoveActionDefinition.class);
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRowRemoveActionDefinition");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::Remove");
            target.setIsContainedRelationAction(true);

            if (relation != null && relation.getTarget() instanceof TransferObjectType) {
                TransferObjectType tot = (TransferObjectType) relation.getTarget();
                ClassType classType = ctx.equivalent(tot, ClassType.class);
                target.setTargetType(classType);
            }

            LOG.debug("TabularReferenceTableRowRemoveActionDefinition: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_ROW_DELETE_ACTION_DEFINITION,
        description = "Create RowDeleteActionDefinition for TabularReferenceField table row"
    )
    @Lazy
    @Guard(method = "isTableType")
    public TransformFunction<TabularReferenceField, RowDeleteActionDefinition> tabularReferenceTableRowDeleteActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            LOG.debug("LAZY RULE: Creating RowDeleteActionDefinition for {}", source.getName());

            var relationFeature = source.getRelationFeature();
            ReferenceTypedElement relation = relationFeature != null ? relationFeature.getMember() : null;

            RowDeleteActionDefinition target = ctx.createTarget(RowDeleteActionDefinition.class);
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRowDeleteActionDefinition");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::Delete");
            target.setIsContainedRelationAction(true);

            if (relation != null && relation.getTarget() instanceof TransferObjectType) {
                TransferObjectType tot = (TransferObjectType) relation.getTarget();
                ClassType classType = ctx.equivalent(tot, ClassType.class);
                target.setTargetType(classType);
            }

            LOG.debug("TabularReferenceTableRowDeleteActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Icon Creation ====================

    private Icon createTableIcon(TabularReferenceField source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Icon icon = ctx.create(Icon.class);
        IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldTableIcon");
        icon.setIconName(source.getIconName());
        icon.setName(source.getName() + "::Icon");
        return icon;
    }

    // ==================== Column and Filter Creation ====================

    private Column createColumn(DataColumn source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Column target = ctx.createTarget(Column.class);

        IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TableColumn");
        target.setName(source.getName());
        target.setCol(2.0);
        target.setRow(1.0);
        target.setFormat("%s");
        target.setLabel(EsmDataColumnExtensions.getUiLabel(source));

        if (source.isCustomImplementation()) {
            target.setCustomImplementation(true);
        }

        if (source.getSort() != null) {
            target.setSort(EsmDataColumnExtensions.getUiSort(source));
        }

        if (source.getSortPrecedence() != null) {
            target.setSortPrecedence(source.getSortPrecedence());
        }

        if (source.getWidth() != null) {
            target.setWidth(source.getWidth());
        }

        target.setFormatValue(source.isFormatValue());

        // Set attributeType from data feature
        if (source.getDataFeature() != null && source.getDataFeature().getMember() != null) {
            AttributeType attrType = ctx.equivalent(source.getDataFeature().getMember(), AttributeType.class);
            target.setAttributeType(attrType);
        }

        LOG.debug("TableColumn: {}", target.getName());
        return target;
    }

    private Filter createColumnFilter(DataColumn source, Column uiColumn, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Filter filter = ctx.createTarget(Filter.class);
        IdExtensions.setId(filter, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TableColumnFilter");
        filter.setName(source.getName() + "::Filter");
        filter.setAttributeType(uiColumn.getAttributeType());
        LOG.debug("TableColumnFilter: {}", filter.getName());
        return filter;
    }

    private Filter createFilter(hu.blackbelt.judo.meta.esm.ui.DataFilter source, ClassType classType,
            ActorType actorType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Filter filter = ctx.create(Filter.class);
        IdExtensions.setId(filter, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularFilter");
        filter.setName(source.getName() + "::Filter");
        filter.setLabel(EsmTabularExtensions.getUiLabel(source));
        filter.setAlwaysShown(source.isAlwaysShown());
        filter.setRange(source.isRange());
        filter.setMultiValue(source.isMultiValue());
        filter.setCol((double) source.getCol());
        filter.setRow((double) source.getRow());
        filter.setSourceId(IdExtensions.getId(source));

        // Set attributeType from dataFeature
        if (source.getDataFeature() != null && source.getDataFeature().getMember() != null && classType != null) {
            hu.blackbelt.judo.meta.esm.structure.DataFeature dataFeature = source.getDataFeature().getMember();
            for (AttributeType attr : classType.getAttributes()) {
                if (attr.getName().equals(dataFeature.getName())) {
                    filter.setAttributeType(attr);
                    break;
                }
            }
        }

        // Create icon if iconName is present
        if (source.getIconName() != null && !source.getIconName().isEmpty()) {
            Icon icon = ctx.create(Icon.class);
            icon.setIconName(source.getIconName());
            icon.setName(source.getName() + "::Icon");
            IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularFilter/Icon");
            filter.setIcon(icon);
        }

        // Set default operation if present
        if (source.getDefaultOperation() != null) {
            filter.setDefaultOperation(EsmTabularExtensions.asUiFilterOperationType(source.getDefaultOperation()));
        }

        LOG.debug("TabularFilter: {}", filter.getName());
        return filter;
    }

    // ==================== RelationType Creation ====================

    private RelationType createRelationType(TabularReferenceField source, ReferenceTypedElement relation,
            ActorType actorType, EsmUtils esmUtils,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        RelationType relationType = ctx.createTarget(RelationType.class);
        IdExtensions.setId(relationType, actorType.getName() + "/(esm/" + IdExtensions.getId(relation) + ")/TabularRelationType");
        relationType.setName(relation.getName());
        relationType.setIsCollection(relation.getUpper() == -1);
        relationType.setIsAccess(false);

        // Set target class type
        if (relation.getTarget() instanceof TransferObjectType) {
            TransferObjectType tot = (TransferObjectType) relation.getTarget();
            ClassType classType = ctx.equivalent(tot, ClassType.class);
            relationType.setTarget(classType);
        }

        // Add EXPORT behaviour if export is supported
        if (esmUtils != null && EsmReferenceTypedElementExtensions.isExportSupported(relation, esmUtils)) {
            relationType.getBehaviours().add(hu.blackbelt.judo.meta.ui.data.RelationBehaviourType.EXPORT);
        }

        LOG.debug("TabularRelationType: {}", relationType.getName());
        return relationType;
    }

    // ==================== Table Action Button Group ====================

    private ButtonGroup createTableActionButtonGroup(TabularReferenceField source, ReferenceTypedElement relation,
            RelationFeature relFeature, ActorType actorType, EsmUtils esmUtils,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        ButtonGroup buttonGroup = ctx.createTarget(ButtonGroup.class);
        IdExtensions.setId(buttonGroup, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableButtonGroup");
        buttonGroup.setName(EsmVisualElementExtensions.fqName(source) + "::PageActions");
        buttonGroup.setLabel("Actions");

        // Add filter button (always)
        buttonGroup.getButtons().add(createFilterButton(source, actorType, ctx));

        if (relation != null) {
            // Add refresh button if supported
            if (EsmReferenceTypedElementExtensions.isRefreshSupported(relation)) {
                buttonGroup.getButtons().add(createRefreshButton(source, actorType, ctx));
            }

            // Add export button if supported
            if (esmUtils != null && EsmReferenceTypedElementExtensions.isExportSupported(relation, esmUtils)) {
                buttonGroup.getButtons().add(createExportButton(source, actorType, ctx));
            }

            TransferObjectType targetTot = relation.getTarget() instanceof TransferObjectType
                ? (TransferObjectType) relation.getTarget() : null;

            // Add create/inline create button if supported
            if (targetTot != null && EsmClassExtensions.isFormDefined(targetTot)) {
                boolean isCreateSupported = esmUtils != null && EsmReferenceTypedElementExtensions.isCreateSupported(relation, esmUtils);
                boolean isInlineCreateSupported = relFeature != null && EsmRelationFeatureExtensions.isInlineCreateSupported(relFeature, esmUtils);
                if (isCreateSupported || isInlineCreateSupported) {
                    if (source.isIsInlineEditable()) {
                        buttonGroup.getButtons().add(createInlineCreateButton(source, relation, actorType, ctx));
                    } else {
                        buttonGroup.getButtons().add(createCreateButton(source, actorType, ctx));
                    }
                }
            }

            // Add selector button if add is supported and target has table
            if (relFeature != null && esmUtils != null
                    && EsmRelationFeatureExtensions.isAddSupported(relFeature, esmUtils)
                    && targetTot != null && EsmClassExtensions.isTableDefined(targetTot)) {
                buttonGroup.getButtons().add(createAddSelectorButton(source, actorType, ctx));
            }

            // Add clear button if set or inline create is supported
            if (relFeature != null && esmUtils != null) {
                boolean isSetSupported = EsmRelationFeatureExtensions.isSetSupported(relFeature, esmUtils);
                boolean isInlineCreateSupported = EsmRelationFeatureExtensions.isInlineCreateSupported(relFeature, esmUtils);
                if (isSetSupported || isInlineCreateSupported) {
                    buttonGroup.getButtons().add(createClearButton(source, actorType, ctx));
                }
            }

            // Add bulk remove button if remove or inline create is supported
            if (relFeature != null && esmUtils != null) {
                boolean isRemoveSupported = EsmRelationFeatureExtensions.isRemoveSupported(relFeature, esmUtils);
                boolean isInlineCreateSupported = EsmRelationFeatureExtensions.isInlineCreateSupported(relFeature, esmUtils);
                if (isRemoveSupported || isInlineCreateSupported) {
                    buttonGroup.getButtons().add(createBulkRemoveButton(source, relation, actorType, ctx));
                }
            }

            // Add bulk delete button if delete is supported
            if (relFeature != null && EsmRelationFeatureExtensions.isDeleteSupported(relFeature)) {
                buttonGroup.getButtons().add(createBulkDeleteButton(source, relation, actorType, ctx));
            }
        }

        LOG.debug("TabularReferenceTableButtonGroup: {}", buttonGroup.getName());
        return buttonGroup;
    }

    // ==================== Row Action Button Group ====================

    private ButtonGroup createRowActionButtonGroup(TabularReferenceField source, ReferenceTypedElement relation,
            RelationFeature relFeature, ActorType actorType, EsmUtils esmUtils,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        ButtonGroup buttonGroup = ctx.createTarget(ButtonGroup.class);
        IdExtensions.setId(buttonGroup, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRowButtonGroup");
        buttonGroup.setName(EsmVisualElementExtensions.fqName(source) + "::RowActions");
        buttonGroup.setLabel("Actions");

        // Add view button (always)
        buttonGroup.getButtons().add(createRowViewButton(source, relation, actorType, ctx));

        if (relFeature != null) {
            // Add row remove button if remove or inline create is supported
            if (esmUtils != null) {
                boolean isRemoveSupported = EsmRelationFeatureExtensions.isRemoveSupported(relFeature, esmUtils);
                boolean isInlineCreateSupported = EsmRelationFeatureExtensions.isInlineCreateSupported(relFeature, esmUtils);
                if (isRemoveSupported || isInlineCreateSupported) {
                    buttonGroup.getButtons().add(createRowRemoveButton(source, relation, actorType, ctx));
                }
            }

            // Add row delete button if delete is supported
            if (EsmRelationFeatureExtensions.isDeleteSupported(relFeature)) {
                buttonGroup.getButtons().add(createRowDeleteButton(source, relation, actorType, ctx));
            }
        }

        LOG.debug("TabularReferenceTableRowButtonGroup: {}", buttonGroup.getName());
        return buttonGroup;
    }

    // ==================== Filter Button ====================

    private Button createFilterButton(TabularReferenceField source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Button button = ctx.createTarget(Button.class);
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableFilterButton");
        button.setName(EsmVisualElementExtensions.fqName(source) + "::Filter");
        button.setLabel("Set Filters");
        button.setButtonStyle("text");

        Icon icon = ctx.create(Icon.class);
        IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableFilterButtonIcon");
        icon.setIconName("filter");
        icon.setName(source.getName() + "::Icon");
        button.setIcon(icon);

        // Use lazy rule to get/create ActionDefinition
        FilterActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_FILTER_ACTION_DEFINITION);
        button.setActionDefinition(actionDef);

        LOG.debug("TabularReferenceTableFilterButton: {}", button.getName());
        return button;
    }

    // ==================== Refresh Button ====================

    private Button createRefreshButton(TabularReferenceField source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Button button = ctx.createTarget(Button.class);
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRefreshButton");
        button.setName(EsmVisualElementExtensions.fqName(source) + "::Refresh");
        button.setLabel("Refresh");
        button.setButtonStyle("text");

        Icon icon = ctx.create(Icon.class);
        IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRefreshButtonIcon");
        icon.setIconName("refresh");
        icon.setName(source.getName() + "::Icon");
        button.setIcon(icon);

        // Use lazy rule to get/create ActionDefinition
        RefreshActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_REFRESH_ACTION_DEFINITION);
        button.setActionDefinition(actionDef);

        LOG.debug("TabularReferenceTableRefreshButton: {}", button.getName());
        return button;
    }

    // ==================== Export Button ====================

    private Button createExportButton(TabularReferenceField source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Button button = ctx.createTarget(Button.class);
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableExportButton");
        button.setName(EsmVisualElementExtensions.fqName(source) + "::Export");
        button.setLabel("Export");
        button.setButtonStyle("text");

        Icon icon = ctx.create(Icon.class);
        IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableExportButtonIcon");
        icon.setIconName("file-export-outline");
        icon.setName(source.getName() + "::Icon");
        button.setIcon(icon);

        // Use lazy rule to get/create ActionDefinition
        ExportActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_EXPORT_ACTION_DEFINITION);
        button.setActionDefinition(actionDef);

        LOG.debug("TabularReferenceTableExportButton: {}", button.getName());
        return button;
    }

    // ==================== Create Button ====================

    private Button createCreateButton(TabularReferenceField source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Button button = ctx.createTarget(Button.class);
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableCreateButton");
        button.setName(EsmVisualElementExtensions.fqName(source) + "::Create");
        button.setLabel("Create");
        button.setButtonStyle("text");

        Icon icon = ctx.create(Icon.class);
        IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableCreateButtonIcon");
        icon.setIconName(EsmVisualElementExtensions.getCreateButtonIconName(source));
        icon.setName(source.getName() + "::Icon");
        button.setIcon(icon);

        // Use lazy rule to get/create ActionDefinition
        hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition actionDef =
            ctx.equivalent(source, TABULAR_REFERENCE_TABLE_OPEN_CREATE_FORM_ACTION_DEFINITION);
        button.setActionDefinition(actionDef);

        LOG.debug("TabularReferenceTableCreateButton: {}", button.getName());
        return button;
    }

    // ==================== Inline Create Button ====================

    private Button createInlineCreateButton(TabularReferenceField source, ReferenceTypedElement relation,
            ActorType actorType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Button button = ctx.createTarget(Button.class);
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableInlineCreateButton");
        button.setName(EsmVisualElementExtensions.fqName(source) + "::InlineCreate");
        button.setLabel("Create");
        button.setButtonStyle("text");

        Icon icon = ctx.create(Icon.class);
        IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableInlineCreateButtonIcon");
        icon.setIconName(EsmVisualElementExtensions.getCreateButtonIconName(source));
        icon.setName(source.getName() + "::Icon");
        button.setIcon(icon);

        // Use lazy rule to get/create ActionDefinition
        InlineCreateRowActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_INLINE_CREATE_ROW_ACTION_DEFINITION);
        button.setActionDefinition(actionDef);

        LOG.debug("TabularReferenceTableInlineCreateButton: {}", button.getName());
        return button;
    }

    // ==================== Add Selector Button ====================

    private Button createAddSelectorButton(TabularReferenceField source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Button button = ctx.createTarget(Button.class);
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableAddSelectorOpenButton");
        button.setName(EsmVisualElementExtensions.fqName(source) + "::Add");
        button.setLabel("Add");
        button.setButtonStyle("text");

        Icon icon = ctx.create(Icon.class);
        IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableAddSelectorButtonIcon");
        icon.setIconName("attachment-plus");
        icon.setName(source.getName() + "::Icon");
        button.setIcon(icon);

        // Use lazy rule to get/create ActionDefinition
        OpenAddSelectorActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_OPEN_ADD_SELECTOR_ACTION_DEFINITION);
        button.setActionDefinition(actionDef);

        LOG.debug("TabularReferenceTableAddSelectorOpenButton: {}", button.getName());
        return button;
    }

    // ==================== Clear Button ====================

    private Button createClearButton(TabularReferenceField source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Button button = ctx.createTarget(Button.class);
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableClearButton");
        button.setName(EsmVisualElementExtensions.fqName(source) + "::Clear");
        button.setLabel("Clear");
        button.setButtonStyle("text");

        Icon icon = ctx.create(Icon.class);
        IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableClearButtonIcon");
        icon.setIconName("link_off");
        icon.setName(source.getName() + "::Icon");
        button.setIcon(icon);

        // Use lazy rule to get/create ActionDefinition
        ClearActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_CLEAR_ACTION_DEFINITION);
        button.setActionDefinition(actionDef);

        LOG.debug("TabularReferenceTableClearButton: {}", button.getName());
        return button;
    }

    // ==================== Bulk Remove Button ====================

    private Button createBulkRemoveButton(TabularReferenceField source, ReferenceTypedElement relation,
            ActorType actorType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Button button = ctx.createTarget(Button.class);
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableBulkRemoveButton");
        button.setName(EsmVisualElementExtensions.fqName(source) + "::BulkRemove");
        button.setLabel("Remove");
        button.setButtonStyle("text");

        Icon icon = ctx.create(Icon.class);
        IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableBulkRemoveButtonIcon");
        icon.setIconName("link_off");
        icon.setName(source.getName() + "::Icon");
        button.setIcon(icon);

        // Use lazy rule to get/create ActionDefinition
        BulkRemoveActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_BULK_REMOVE_ACTION_DEFINITION);
        button.setActionDefinition(actionDef);

        LOG.debug("TabularReferenceTableBulkRemoveButton: {}", button.getName());
        return button;
    }

    // ==================== Bulk Delete Button ====================

    private Button createBulkDeleteButton(TabularReferenceField source, ReferenceTypedElement relation,
            ActorType actorType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Button button = ctx.createTarget(Button.class);
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableBulkDeleteButton");
        button.setName(EsmVisualElementExtensions.fqName(source) + "::BulkDelete");
        button.setLabel("Delete");
        button.setButtonStyle("text");

        Icon icon = ctx.create(Icon.class);
        IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableBulkDeleteButtonIcon");
        icon.setIconName("delete_forever");
        icon.setName(source.getName() + "::Icon");
        button.setIcon(icon);

        // Use lazy rule to get/create ActionDefinition
        BulkDeleteActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_BULK_DELETE_ACTION_DEFINITION);
        button.setActionDefinition(actionDef);

        LOG.debug("TabularReferenceTableBulkDeleteButton: {}", button.getName());
        return button;
    }

    // ==================== Row View Button ====================

    private Button createRowViewButton(TabularReferenceField source, ReferenceTypedElement relation,
            ActorType actorType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Button button = ctx.createTarget(Button.class);
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRowViewButton");
        button.setName(EsmVisualElementExtensions.fqName(source) + "::View");
        button.setLabel("View");
        button.setButtonStyle("contained");

        Icon icon = ctx.create(Icon.class);
        IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRowViewButtonIcon");
        icon.setIconName("visibility");
        icon.setName(source.getName() + "::Icon");
        button.setIcon(icon);

        // Use lazy rule to get/create ActionDefinition
        OpenPageActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_ROW_VIEW_ACTION_DEFINITION);
        button.setActionDefinition(actionDef);

        LOG.debug("TabularReferenceTableRowViewButton: {}", button.getName());
        return button;
    }

    // ==================== Row Remove Button ====================

    private Button createRowRemoveButton(TabularReferenceField source, ReferenceTypedElement relation,
            ActorType actorType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Button button = ctx.createTarget(Button.class);
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRowRemoveButton");
        button.setName(EsmVisualElementExtensions.fqName(source) + "::Remove");
        button.setLabel("Remove");
        button.setButtonStyle("contained");

        Icon icon = ctx.create(Icon.class);
        IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRowRemoveButtonIcon");
        icon.setIconName("link_off");
        icon.setName(source.getName() + "::Icon");
        button.setIcon(icon);

        // Use lazy rule to get/create ActionDefinition
        RemoveActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_ROW_REMOVE_ACTION_DEFINITION);
        button.setActionDefinition(actionDef);

        LOG.debug("TabularReferenceTableRowRemoveButton: {}", button.getName());
        return button;
    }

    // ==================== Row Delete Button ====================

    private Button createRowDeleteButton(TabularReferenceField source, ReferenceTypedElement relation,
            ActorType actorType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Button button = ctx.createTarget(Button.class);
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRowDeleteButton");
        button.setName(EsmVisualElementExtensions.fqName(source) + "::RowDelete");
        button.setLabel("Delete");
        button.setButtonStyle("contained");

        Icon icon = ctx.create(Icon.class);
        IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRowDeleteButtonIcon");
        icon.setIconName("delete_forever");
        icon.setName(source.getName() + "::Icon");
        button.setIcon(icon);

        // Use lazy rule to get/create ActionDefinition
        RowDeleteActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_ROW_DELETE_ACTION_DEFINITION);
        button.setActionDefinition(actionDef);

        LOG.debug("TabularReferenceTableRowDeleteButton: {}", button.getName());
        return button;
    }

    // ==================== Autocomplete Actions ====================

    private AutocompleteRangeActionDefinition createAutocompleteRangeActionDefinition(TabularReferenceField source,
            ReferenceTypedElement relation, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        AutocompleteRangeActionDefinition target = ctx.createTarget(AutocompleteRangeActionDefinition.class);
        IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableAutocompleteRangeActionDefinition");
        target.setName(EsmVisualElementExtensions.fqName(source) + "::Autocomplete");
        target.setIsContainedRelationAction(true);
        if (relation != null && relation.getTarget() instanceof TransferObjectType) {
            TransferObjectType tot = (TransferObjectType) relation.getTarget();
            ClassType classType = ctx.equivalent(tot, ClassType.class);
            target.setTargetType(classType);
        }
        LOG.debug("TabularReferenceTableAutocompleteRangeActionDefinition: {}", target.getName());
        return target;
    }

    private AutocompleteAddActionDefinition createAutocompleteAddActionDefinition(TabularReferenceField source,
            ReferenceTypedElement relation, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        AutocompleteAddActionDefinition target = ctx.createTarget(AutocompleteAddActionDefinition.class);
        IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableAutocompleteAddActionDefinition");
        target.setName(EsmVisualElementExtensions.fqName(source) + "::AutocompleteAdd");
        target.setIsContainedRelationAction(true);
        if (relation != null && relation.getTarget() instanceof TransferObjectType) {
            TransferObjectType tot = (TransferObjectType) relation.getTarget();
            ClassType classType = ctx.equivalent(tot, ClassType.class);
            target.setTargetType(classType);
        }
        LOG.debug("TabularReferenceTableAutocompleteAddActionDefinition: {}", target.getName());
        return target;
    }

    // ==================== Helper Methods ====================

    private void addToContainer(TabularReferenceField source, Table target,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        EObject parent = source.eContainer();

        // For TransferObjectView/TransferObjectForm, add to the Flex child of PageContainer
        if (parent instanceof hu.blackbelt.judo.meta.esm.ui.TransferObjectView ||
            parent instanceof hu.blackbelt.judo.meta.esm.ui.TransferObjectForm) {
            @SuppressWarnings("unchecked")
            java.util.Map<Object, hu.blackbelt.judo.meta.ui.PageContainer> viewContainerMap =
                ctx.getAttribute("viewContainerMap");
            hu.blackbelt.judo.meta.ui.PageContainer pageContainer = null;
            if (viewContainerMap != null) {
                pageContainer = viewContainerMap.get(parent);
            }
            if (pageContainer == null) {
                try {
                    pageContainer = ctx.equivalent(parent, hu.blackbelt.judo.meta.ui.PageContainer.class);
                } catch (ClassCastException e) {
                    // ctx.equivalent may return wrong type, ignore
                }
            }
            if (pageContainer != null && !pageContainer.getChildren().isEmpty()) {
                hu.blackbelt.judo.meta.ui.VisualElement firstChild = pageContainer.getChildren().get(0);
                if (firstChild instanceof hu.blackbelt.judo.meta.ui.Flex) {
                    hu.blackbelt.judo.meta.ui.Flex flex = (hu.blackbelt.judo.meta.ui.Flex) firstChild;
                    flex.getChildren().add(target);
                    return;
                }
            }
        }

        // For other containers, add directly
        if (parent instanceof hu.blackbelt.judo.meta.esm.ui.Container) {
            hu.blackbelt.judo.meta.esm.ui.Container esmContainer =
                (hu.blackbelt.judo.meta.esm.ui.Container) parent;
            hu.blackbelt.judo.meta.ui.Container uiContainer = ctx.equivalent(esmContainer,
                hu.blackbelt.judo.meta.ui.Container.class);
            if (uiContainer != null) {
                uiContainer.getChildren().add(target);
            }
        }
    }

    /**
     * Get the root visual element.
     */
    private static EObject getRoot(VisualElement self) {
        EObject current = self;
        while (current.eContainer() instanceof VisualElement) {
            current = current.eContainer();
        }
        return current;
    }
}
