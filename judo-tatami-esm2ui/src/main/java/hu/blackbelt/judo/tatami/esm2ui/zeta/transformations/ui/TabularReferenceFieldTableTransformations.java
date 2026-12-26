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
import hu.blackbelt.judo.meta.ui.Action;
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
import hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition;
import hu.blackbelt.judo.meta.ui.OpenPageActionDefinition;
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.meta.ui.RefreshActionDefinition;
import hu.blackbelt.judo.meta.ui.RemoveActionDefinition;
import hu.blackbelt.judo.meta.ui.RowDeleteActionDefinition;
import hu.blackbelt.judo.meta.ui.Table;
import hu.blackbelt.judo.meta.ui.TableRepresentation;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.MemberType;
import hu.blackbelt.judo.meta.ui.data.RelationKind;
import hu.blackbelt.judo.meta.ui.data.RelationType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.TabularReferenceFieldActionUtils;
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

    // ==================== Guard Methods ====================

    public boolean isTableType(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof TabularReferenceField)) {
            return false;
        }
        TabularReferenceField source = (TabularReferenceField) eObject;
        ActorType actorType = ctx.getAttribute("actorType");

        if (!EsmTabularReferenceFieldExtensions.isTableType(source)) {
            return false;
        }
        if (!EsmTabularReferenceFieldExtensions.isAvailable(source)) {
            return false;
        }
        var tot = EsmVisualElementExtensions.getTransferObjectType(source);
        if (tot == null) {
            return false;
        }
        if (!EsmClassExtensions.isGenerated(tot, actorType)) {
            return false;
        }
        var relationFeature = source.getRelationFeature();
        ReferenceTypedElement relation = relationFeature != null ? relationFeature.getMember() : null;
        if (relation == null || relation.getUpper() != -1) {
            return false;
        }
        return true;
    }

    public boolean hasIcon(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof TabularReferenceField)) {
            return false;
        }
        TabularReferenceField source = (TabularReferenceField) eObject;
        return source.getIconName() != null && !source.getIconName().isEmpty();
    }

    // ==================== Main Table Rule ====================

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

            Table target = ctx.createTarget(Table.class, source, TABULAR_REFERENCE_FIELD_TABLE);
            target.setSourceId(IdExtensions.getId(source));

            // Set visual properties - ETL: t.setVisualProperties(s)
            target.setName(source.getName());
            target.setLabel(source.getLabel());
            target.setCol((double) source.getCol());
            target.setRow((double) source.getRow());
            // Set fit from source
            if (source.getFit() == hu.blackbelt.judo.meta.esm.ui.Fit.LOOSE) {
                target.setFit(hu.blackbelt.judo.meta.ui.Fit.LOOSE);
            } else if (source.getFit() == hu.blackbelt.judo.meta.esm.ui.Fit.TIGHT) {
                target.setFit(hu.blackbelt.judo.meta.ui.Fit.TIGHT);
            }
            // Set stretch from source
            if (source.getStretch() == hu.blackbelt.judo.meta.esm.ui.Stretch.HORIZONTAL) {
                target.setStretch(hu.blackbelt.judo.meta.ui.Stretch.HORIZONTAL);
            } else if (source.getStretch() == hu.blackbelt.judo.meta.esm.ui.Stretch.VERTICAL) {
                target.setStretch(hu.blackbelt.judo.meta.ui.Stretch.VERTICAL);
            } else if (source.getStretch() == hu.blackbelt.judo.meta.esm.ui.Stretch.BOTH) {
                target.setStretch(hu.blackbelt.judo.meta.ui.Stretch.BOTH);
            }
            // Set customImplementation
            target.setCustomImplementation(source.isCustomImplementation());

            // Set onBlur - TabularReferenceField extends Widget via ReferenceField
            if (source instanceof hu.blackbelt.judo.meta.esm.ui.Widget) {
                hu.blackbelt.judo.meta.esm.ui.Widget widget = (hu.blackbelt.judo.meta.esm.ui.Widget) source;
                if (widget.isOnBlur()) {
                    target.setOnBlur(true);
                }
            }

            // Set conditional properties (enabledBy, hiddenBy) - ETL: t.setVisualProperties(s)
            hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.ui.UiVisualElementExtensions.setAppearanceProperties(target, source);
            hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.ui.UiVisualElementExtensions.setConditionalProperties(
                    target, source, ctx);

            // ETL: t.icon = s.equivalent("TabularReferenceFieldTableIcon")
            if (source.getIconName() != null && !source.getIconName().isEmpty()) {
                Icon icon = ctx.equivalent(source, TABULAR_REFERENCE_FIELD_TABLE_ICON);
                target.setIcon(icon);
            }

            if (source.getRowsPerPage() != null) {
                target.setRowsPerPage(source.getRowsPerPage());
            }

            if (source.isSmallTable()) {
                target.setIsSmallTable(true);
            }

            target.setIsInlineEditable(source.isIsInlineEditable());
            target.setRepresentationComponent(EsmVisualElementExtensions.getTableRepresentation(source));

            var relationFeature = source.getRelationFeature();
            ReferenceTypedElement relation = relationFeature != null ? relationFeature.getMember() : null;
            RelationFeature relFeature = relation instanceof RelationFeature ? (RelationFeature) relation : null;

            // ETL: t.dataElement = relation.mapRelationType(s.getTransferObjectType().equivalent("ClassType"))
            if (relation != null) {
                RelationType dataElement = ctx.equivalent(relation, RELATION_TYPE);
                target.setDataElement(dataElement);
                target.setRelationName(relation.getName());
            }

            if (relation != null && EsmReferenceTypedElementExtensions.isEager(relation, getRoot(source))) {
                target.setIsEager(true);
            }

            // Set selector rows per page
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

            if (source.getActionColumnWidth() != null) {
                target.setActionColumnWidth(source.getActionColumnWidth());
            }

            if (source.getCrudOperationsDisplayed() != null) {
                target.setCrudOperationsDisplayed(source.getCrudOperationsDisplayed());
            }

            if (source.getTransferOperationsDisplayed() != null) {
                target.setTransferOperationsDisplayed(source.getTransferOperationsDisplayed());
            }

            target.setCheckboxSelection(EsmVisualElementExtensions.getCheckboxSelection(source));

            // Add columns and filters
            String id = baseId + "/TabularReferenceFieldRelationDefinedTable";
            boolean userDefinedFilters = EsmTabularExtensions.userDefinedFilters(source);
            for (hu.blackbelt.judo.meta.esm.ui.Column esmColumn : source.getColumns()) {
                if (hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmColumnExtensions.isQueryComponent(esmColumn)) {
                    continue;
                }
                // ETL: var col = column.toUiColumn(id) — TableColumn or TableRelationColumn
                Column uiColumn = hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmColumnExtensions.toUiColumn(esmColumn, id, ctx);
                if (uiColumn != null) {
                    target.getColumns().add(uiColumn);
                    // ETL: if (col.attributeType.isDefined() and col.attributeType.isFilterable ...) — a
                    // relation column has no attributeType, so it never gets a filter
                    if (!userDefinedFilters && uiColumn.getAttributeType() != null
                            && uiColumn.getAttributeType().isIsFilterable()) {
                        // ETL: t.filters.add(column.equivalentDiscriminated("TableColumnFilter", id))
                        Filter filter = ctx.equivalentDiscriminated(esmColumn, Filter.class, "TableColumnFilter", id);
                        if (filter != null) {
                            target.getFilters().add(filter);
                        }
                    }
                }
            }

            // ETL: for (filter in s.filters) { t.filters.add(filter.equivalentDiscriminated("TabularFilter", id)) }
            for (hu.blackbelt.judo.meta.esm.ui.Filter esmFilter : source.getFilters()) {
                Filter uiFilter = ctx.equivalentDiscriminated(esmFilter, Filter.class, "TabularFilter", id);
                if (uiFilter != null) {
                    target.getFilters().add(uiFilter);
                }
            }

            // Add annotations
            source.getAppliedAnnotations().forEach(annotation -> {
                hu.blackbelt.judo.meta.ui.data.Annotation uiAnnotation = ctx.equivalent(annotation, ANNOTATION);
                if (uiAnnotation != null) {
                    target.getAnnotations().add(uiAnnotation);
                }
            });

            // ETL: if (s.representationComponent == "tag") ...
            if (TableRepresentation.TAG.equals(target.getRepresentationComponent())) {
                target.setAutocompleteRangeActionDefinition(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_AUTOCOMPLETE_RANGE_ACTION_DEFINITION));
                target.setAutocompleteAddActionDefinition(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_AUTOCOMPLETE_ADD_ACTION_DEFINITION));
            }

            // ETL: t.tableActionButtonGroup = s.equivalent("TabularReferenceTableButtonGroup")
            // ETL: t.rowActionButtonGroup = s.equivalent("TabularReferenceTableRowButtonGroup")
            target.setTableActionButtonGroup(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_BUTTON_GROUP));
            target.setRowActionButtonGroup(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_ROW_BUTTON_GROUP));

            // Note: additionalMaskAttributes are already added by the abstract TabularTable rule (@Extends(TABULAR))

            // ETL: t.disabled = not (t.dataElement.memberType == STORED and t.dataElement.relationKind == AGGREGATION)
            if (target.getDataElement() != null) {
                RelationType relType = (RelationType) target.getDataElement();
                boolean disabled = !(relType.getMemberType() == MemberType.STORED
                        && relType.getRelationKind() == RelationKind.AGGREGATION);
                target.setDisabled(disabled);
            }

            // ETL: s.eContainer.uiContainer().children.add(t)
            addToContainer(source, target, ctx);

            LOG.debug("TabularReferenceFieldRelationDefinedTable: {}", target.getName());
            return target;
        };
    }

    // ==================== Icon Rules ====================

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_TABLE_ICON,
        description = "Create Icon for TabularReferenceField table"
    )
    @Lazy
    @Guard(method = "hasIcon")
    public TransformFunction<TabularReferenceField, Icon> tabularReferenceFieldTableIcon() {
        return (source, ctx) -> {
            Icon icon = ctx.createTarget(Icon.class, source, TABULAR_REFERENCE_FIELD_TABLE_ICON);
            icon.setIconName(source.getIconName());
            icon.setName(source.getName() + "::Icon");
            LOG.debug("TabularReferenceFieldTableIcon: {}", icon.getName());
            return icon;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_FILTER_BUTTON_ICON,
        description = "Create Filter button icon"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, Icon> tabularReferenceTableFilterButtonIcon() {
        return (source, ctx) -> {
            Icon icon = ctx.createTarget(Icon.class, source, TABULAR_REFERENCE_TABLE_FILTER_BUTTON_ICON);
            icon.setIconName("filter");
            icon.setName(source.getName() + "::Icon");
            return icon;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_REFRESH_BUTTON_ICON,
        description = "Create Refresh button icon"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, Icon> tabularReferenceTableRefreshButtonIcon() {
        return (source, ctx) -> {
            Icon icon = ctx.createTarget(Icon.class, source, TABULAR_REFERENCE_TABLE_REFRESH_BUTTON_ICON);
            icon.setIconName("refresh");
            icon.setName(source.getName() + "::Icon");
            return icon;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_EXPORT_BUTTON_ICON,
        description = "Create Export button icon"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, Icon> tabularReferenceTableExportButtonIcon() {
        return (source, ctx) -> {
            Icon icon = ctx.createTarget(Icon.class, source, TABULAR_REFERENCE_TABLE_EXPORT_BUTTON_ICON);
            icon.setIconName("file-export-outline");
            icon.setName(source.getName() + "::Icon");
            return icon;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_CREATE_BUTTON_ICON,
        description = "Create Create button icon"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, Icon> tabularReferenceTableCreateButtonIcon() {
        return (source, ctx) -> {
            Icon icon = ctx.createTarget(Icon.class, source, TABULAR_REFERENCE_TABLE_CREATE_BUTTON_ICON);
            icon.setIconName(EsmVisualElementExtensions.getCreateButtonIconName(source));
            icon.setName(source.getName() + "::Icon");
            return icon;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_INLINE_CREATE_BUTTON_ICON,
        description = "Create InlineCreate button icon"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, Icon> tabularReferenceTableInlineCreateButtonIcon() {
        return (source, ctx) -> {
            Icon icon = ctx.createTarget(Icon.class, source, TABULAR_REFERENCE_TABLE_INLINE_CREATE_BUTTON_ICON);
            icon.setIconName(EsmVisualElementExtensions.getCreateButtonIconName(source));
            icon.setName(source.getName() + "::Icon");
            return icon;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_ADD_SELECTOR_BUTTON_ICON,
        description = "Create AddSelector button icon"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, Icon> tabularReferenceTableAddSelectorButtonIcon() {
        return (source, ctx) -> {
            Icon icon = ctx.createTarget(Icon.class, source, TABULAR_REFERENCE_TABLE_ADD_SELECTOR_BUTTON_ICON);
            icon.setIconName("attachment-plus");
            icon.setName(source.getName() + "::Icon");
            return icon;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_CLEAR_BUTTON_ICON,
        description = "Create Clear button icon"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, Icon> tabularReferenceTableClearButtonIcon() {
        return (source, ctx) -> {
            Icon icon = ctx.createTarget(Icon.class, source, TABULAR_REFERENCE_TABLE_CLEAR_BUTTON_ICON);
            icon.setIconName("link_off");
            icon.setName(source.getName() + "::Icon");
            return icon;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_BULK_REMOVE_BUTTON_ICON,
        description = "Create BulkRemove button icon"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, Icon> tabularReferenceTableBulkRemoveButtonIcon() {
        return (source, ctx) -> {
            Icon icon = ctx.createTarget(Icon.class, source, TABULAR_REFERENCE_TABLE_BULK_REMOVE_BUTTON_ICON);
            icon.setIconName("link_off");
            icon.setName(source.getName() + "::Icon");
            return icon;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_BULK_DELETE_BUTTON_ICON,
        description = "Create BulkDelete button icon"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, Icon> tabularReferenceTableBulkDeleteButtonIcon() {
        return (source, ctx) -> {
            Icon icon = ctx.createTarget(Icon.class, source, TABULAR_REFERENCE_TABLE_BULK_DELETE_BUTTON_ICON);
            icon.setIconName("delete_forever");
            icon.setName(source.getName() + "::Icon");
            return icon;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_ROW_VIEW_BUTTON_ICON,
        description = "Create RowView button icon"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, Icon> tabularReferenceTableRowViewButtonIcon() {
        return (source, ctx) -> {
            Icon icon = ctx.createTarget(Icon.class, source, TABULAR_REFERENCE_TABLE_ROW_VIEW_BUTTON_ICON);
            icon.setIconName("visibility");
            icon.setName(source.getName() + "::Icon");
            return icon;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_ROW_REMOVE_BUTTON_ICON,
        description = "Create RowRemove button icon"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, Icon> tabularReferenceTableRowRemoveButtonIcon() {
        return (source, ctx) -> {
            Icon icon = ctx.createTarget(Icon.class, source, TABULAR_REFERENCE_TABLE_ROW_REMOVE_BUTTON_ICON);
            icon.setIconName("link_off");
            icon.setName(source.getName() + "::Icon");
            return icon;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_ROW_DELETE_BUTTON_ICON,
        description = "Create RowDelete button icon"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, Icon> tabularReferenceTableRowDeleteButtonIcon() {
        return (source, ctx) -> {
            Icon icon = ctx.createTarget(Icon.class, source, TABULAR_REFERENCE_TABLE_ROW_DELETE_BUTTON_ICON);
            icon.setIconName("delete_forever");
            icon.setName(source.getName() + "::Icon");
            return icon;
        };
    }

    // ==================== Button Rules ====================

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_FILTER_BUTTON,
        description = "Create Filter button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, Button> tabularReferenceTableFilterButton() {
        return (source, ctx) -> {
            Button button = ctx.createTarget(Button.class, source, TABULAR_REFERENCE_TABLE_FILTER_BUTTON);
            button.setName(EsmVisualElementExtensions.fqName(source) + "::Filter");
            button.setLabel("Set Filters");
            button.setButtonStyle("text");
            button.setIcon(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_FILTER_BUTTON_ICON));
            button.setActionDefinition(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_FILTER_ACTION_DEFINITION));
            LOG.debug("TabularReferenceTableFilterButton: {}", button.getName());
            return button;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_REFRESH_BUTTON,
        description = "Create Refresh button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, Button> tabularReferenceTableRefreshButton() {
        return (source, ctx) -> {
            Button button = ctx.createTarget(Button.class, source, TABULAR_REFERENCE_TABLE_REFRESH_BUTTON);
            button.setName(EsmVisualElementExtensions.fqName(source) + "::Refresh");
            button.setLabel("Refresh");
            button.setButtonStyle("text");
            button.setIcon(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_REFRESH_BUTTON_ICON));
            button.setActionDefinition(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_REFRESH_ACTION_DEFINITION));
            LOG.debug("TabularReferenceTableRefreshButton: {}", button.getName());
            return button;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_EXPORT_BUTTON,
        description = "Create Export button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, Button> tabularReferenceTableExportButton() {
        return (source, ctx) -> {
            Button button = ctx.createTarget(Button.class, source, TABULAR_REFERENCE_TABLE_EXPORT_BUTTON);
            button.setName(EsmVisualElementExtensions.fqName(source) + "::Export");
            button.setLabel("Export");
            button.setButtonStyle("text");
            button.setIcon(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_EXPORT_BUTTON_ICON));
            button.setActionDefinition(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_EXPORT_ACTION_DEFINITION));
            LOG.debug("TabularReferenceTableExportButton: {}", button.getName());
            return button;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_CREATE_BUTTON,
        description = "Create Create button"
    )
    @Greedy
    @Lazy

    public TransformFunction<TabularReferenceField, Button> tabularReferenceTableCreateButton() {
        return (source, ctx) -> {
            Button button = ctx.createTarget(Button.class, source, TABULAR_REFERENCE_TABLE_CREATE_BUTTON);
            button.setName(EsmVisualElementExtensions.fqName(source) + "::Create");
            button.setLabel("Create");
            button.setButtonStyle("text");
            button.setIcon(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_CREATE_BUTTON_ICON));
            button.setActionDefinition(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_OPEN_CREATE_FORM_ACTION_DEFINITION));
            LOG.debug("TabularReferenceTableCreateButton: {}", button.getName());
            return button;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_INLINE_CREATE_BUTTON,
        description = "Create InlineCreate button"
    )
    @Greedy
    @Lazy

    public TransformFunction<TabularReferenceField, Button> tabularReferenceTableInlineCreateButton() {
        return (source, ctx) -> {
            Button button = ctx.createTarget(Button.class, source, TABULAR_REFERENCE_TABLE_INLINE_CREATE_BUTTON);
            button.setName(EsmVisualElementExtensions.fqName(source) + "::InlineCreate");
            button.setLabel("Create");
            button.setButtonStyle("text");
            button.setIcon(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_INLINE_CREATE_BUTTON_ICON));
            button.setActionDefinition(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_INLINE_CREATE_ROW_ACTION_DEFINITION));
            LOG.debug("TabularReferenceTableInlineCreateButton: {}", button.getName());
            return button;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_ADD_SELECTOR_BUTTON,
        description = "Create AddSelector button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, Button> tabularReferenceTableAddSelectorButton() {
        return (source, ctx) -> {
            Button button = ctx.createTarget(Button.class, source, TABULAR_REFERENCE_TABLE_ADD_SELECTOR_BUTTON);
            button.setName(EsmVisualElementExtensions.fqName(source) + "::Add");
            button.setLabel("Add");
            button.setButtonStyle("text");
            button.setIcon(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_ADD_SELECTOR_BUTTON_ICON));
            button.setActionDefinition(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_OPEN_ADD_SELECTOR_ACTION_DEFINITION));
            LOG.debug("TabularReferenceTableAddSelectorOpenButton: {}", button.getName());
            return button;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_CLEAR_BUTTON,
        description = "Create Clear button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, Button> tabularReferenceTableClearButton() {
        return (source, ctx) -> {
            Button button = ctx.createTarget(Button.class, source, TABULAR_REFERENCE_TABLE_CLEAR_BUTTON);
            button.setName(EsmVisualElementExtensions.fqName(source) + "::Clear");
            button.setLabel("Clear");
            button.setButtonStyle("text");
            button.setIcon(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_CLEAR_BUTTON_ICON));
            button.setActionDefinition(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_CLEAR_ACTION_DEFINITION));
            LOG.debug("TabularReferenceTableClearButton: {}", button.getName());
            return button;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_BULK_REMOVE_BUTTON,
        description = "Create BulkRemove button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, Button> tabularReferenceTableBulkRemoveButton() {
        return (source, ctx) -> {
            Button button = ctx.createTarget(Button.class, source, TABULAR_REFERENCE_TABLE_BULK_REMOVE_BUTTON);
            button.setName(EsmVisualElementExtensions.fqName(source) + "::BulkRemove");
            button.setLabel("Remove");
            button.setButtonStyle("text");
            button.setIcon(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_BULK_REMOVE_BUTTON_ICON));
            button.setActionDefinition(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_BULK_REMOVE_ACTION_DEFINITION));
            LOG.debug("TabularReferenceTableBulkRemoveButton: {}", button.getName());
            return button;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_BULK_DELETE_BUTTON,
        description = "Create BulkDelete button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, Button> tabularReferenceTableBulkDeleteButton() {
        return (source, ctx) -> {
            Button button = ctx.createTarget(Button.class, source, TABULAR_REFERENCE_TABLE_BULK_DELETE_BUTTON);
            button.setName(EsmVisualElementExtensions.fqName(source) + "::BulkDelete");
            button.setLabel("Delete");
            button.setButtonStyle("text");
            button.setIcon(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_BULK_DELETE_BUTTON_ICON));
            button.setActionDefinition(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_BULK_DELETE_ACTION_DEFINITION));
            LOG.debug("TabularReferenceTableBulkDeleteButton: {}", button.getName());
            return button;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_ROW_VIEW_BUTTON,
        description = "Create RowView button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, Button> tabularReferenceTableRowViewButton() {
        return (source, ctx) -> {
            Button button = ctx.createTarget(Button.class, source, TABULAR_REFERENCE_TABLE_ROW_VIEW_BUTTON);
            button.setName(EsmVisualElementExtensions.fqName(source) + "::View");
            button.setLabel("View");
            button.setButtonStyle("contained");
            button.setIcon(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_ROW_VIEW_BUTTON_ICON));
            button.setActionDefinition(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_ROW_VIEW_ACTION_DEFINITION));
            LOG.debug("TabularReferenceTableRowViewButton: {}", button.getName());
            return button;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_ROW_REMOVE_BUTTON,
        description = "Create RowRemove button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, Button> tabularReferenceTableRowRemoveButton() {
        return (source, ctx) -> {
            Button button = ctx.createTarget(Button.class, source, TABULAR_REFERENCE_TABLE_ROW_REMOVE_BUTTON);
            button.setName(EsmVisualElementExtensions.fqName(source) + "::Remove");
            button.setLabel("Remove");
            button.setButtonStyle("contained");
            button.setIcon(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_ROW_REMOVE_BUTTON_ICON));
            button.setActionDefinition(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_ROW_REMOVE_ACTION_DEFINITION));
            LOG.debug("TabularReferenceTableRowRemoveButton: {}", button.getName());
            return button;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_ROW_DELETE_BUTTON,
        description = "Create RowDelete button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, Button> tabularReferenceTableRowDeleteButton() {
        return (source, ctx) -> {
            Button button = ctx.createTarget(Button.class, source, TABULAR_REFERENCE_TABLE_ROW_DELETE_BUTTON);
            button.setName(EsmVisualElementExtensions.fqName(source) + "::RowDelete");
            button.setLabel("Delete");
            button.setButtonStyle("contained");
            button.setIcon(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_ROW_DELETE_BUTTON_ICON));
            button.setActionDefinition(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_ROW_DELETE_ACTION_DEFINITION));
            LOG.debug("TabularReferenceTableRowDeleteButton: {}", button.getName());
            return button;
        };
    }

    // ==================== ButtonGroup Rules ====================

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_BUTTON_GROUP,
        description = "Create table action ButtonGroup"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, ButtonGroup> tabularReferenceTableButtonGroup() {
        return (source, ctx) -> {
            EsmUtils esmUtils = ctx.getAttribute("esmUtils");

            ButtonGroup buttonGroup = ctx.createTarget(ButtonGroup.class, source, TABULAR_REFERENCE_TABLE_BUTTON_GROUP);
            buttonGroup.setName(EsmVisualElementExtensions.fqName(source) + "::PageActions");
            buttonGroup.setLabel("Actions");

            var relationFeature = source.getRelationFeature();
            ReferenceTypedElement relation = relationFeature != null ? relationFeature.getMember() : null;
            RelationFeature relFeature = relation instanceof RelationFeature ? (RelationFeature) relation : null;

            // ETL: t.buttons.add(s.equivalent("TabularReferenceTableFilterButton"))
            Button filterButton = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_FILTER_BUTTON);
            if (filterButton != null) {
                buttonGroup.getButtons().add(filterButton);
            }

            if (relation != null) {
                // ETL: if (relation.isRefreshSupported()) t.buttons.add(s.equivalent("TabularReferenceTableRefreshButton"))
                if (EsmReferenceTypedElementExtensions.isRefreshSupported(relation)) {
                    Button refreshButton = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_REFRESH_BUTTON);
                    if (refreshButton != null) {
                        buttonGroup.getButtons().add(refreshButton);
                    }
                }

                // ETL: if (relation.isExportSupported()) t.buttons.add(s.equivalent("TabularReferenceTableExportButton"))
                if (esmUtils != null && EsmReferenceTypedElementExtensions.isExportSupported(relation, esmUtils)) {
                    Button exportButton = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_EXPORT_BUTTON);
                    if (exportButton != null) {
                        buttonGroup.getButtons().add(exportButton);
                    }
                }

                TransferObjectType targetTot = relation.getTarget() instanceof TransferObjectType
                    ? (TransferObjectType) relation.getTarget() : null;

                // ETL: if (relation.target.isFormDefined() and (relation.isCreateSupported() or relation.isInlineCreateSupported())) ...
                if (targetTot != null && EsmClassExtensions.isFormDefined(targetTot)) {
                    boolean isCreateSupported = esmUtils != null && EsmReferenceTypedElementExtensions.isCreateSupported(relation, esmUtils);
                    boolean isInlineCreateSupported = relFeature != null && EsmRelationFeatureExtensions.isInlineCreateSupported(relFeature, esmUtils);
                    if (isCreateSupported || isInlineCreateSupported) {
                        if (source.isIsInlineEditable()) {
                            Button inlineCreateButton = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_INLINE_CREATE_BUTTON);
                            if (inlineCreateButton != null) {
                                buttonGroup.getButtons().add(inlineCreateButton);
                            }
                        } else {
                            Button createButton = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_CREATE_BUTTON);
                            if (createButton != null) {
                                buttonGroup.getButtons().add(createButton);
                            }
                        }
                    }
                }

                // ETL: if (relation.isAddSupported() and s.relationFeature.getMember().target.isTableDefined()) ...
                if (relFeature != null && esmUtils != null
                        && EsmRelationFeatureExtensions.isAddSupported(relFeature, esmUtils)
                        && targetTot != null && EsmClassExtensions.isTableDefined(targetTot)) {
                    Button addSelectorButton = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_ADD_SELECTOR_BUTTON);
                    if (addSelectorButton != null) {
                        buttonGroup.getButtons().add(addSelectorButton);
                    }
                }

                // ETL: if (relation.isSetSupported() or relation.isInlineCreateSupported()) t.buttons.add(s.equivalent("TabularReferenceTableClearButton"))
                if (relFeature != null && esmUtils != null) {
                    boolean isSetSupported = EsmRelationFeatureExtensions.isSetSupported(relFeature, esmUtils);
                    boolean isInlineCreateSupported = EsmRelationFeatureExtensions.isInlineCreateSupported(relFeature, esmUtils);
                    if (isSetSupported || isInlineCreateSupported) {
                        Button clearButton = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_CLEAR_BUTTON);
                        if (clearButton != null) {
                            buttonGroup.getButtons().add(clearButton);
                        }
                    }
                }

                // ETL: if (relation.isRemoveSupported() or relation.isInlineCreateSupported()) t.buttons.add(s.equivalent("TabularReferenceTableBulkRemoveButton"))
                if (relFeature != null && esmUtils != null) {
                    boolean isRemoveSupported = EsmRelationFeatureExtensions.isRemoveSupported(relFeature, esmUtils);
                    boolean isInlineCreateSupported = EsmRelationFeatureExtensions.isInlineCreateSupported(relFeature, esmUtils);
                    if (isRemoveSupported || isInlineCreateSupported) {
                        Button bulkRemoveButton = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_BULK_REMOVE_BUTTON);
                        if (bulkRemoveButton != null) {
                            buttonGroup.getButtons().add(bulkRemoveButton);
                        }
                    }
                }

                // ETL: if (relation.isDeleteSupported()) t.buttons.add(s.equivalent("TabularReferenceTableBulkDeleteButton"))
                if (relFeature != null && EsmRelationFeatureExtensions.isDeleteSupported(relFeature)) {
                    Button bulkDeleteButton = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_BULK_DELETE_BUTTON);
                    if (bulkDeleteButton != null) {
                        buttonGroup.getButtons().add(bulkDeleteButton);
                    }
                }
            }

            // ETL: for (tableOperation in s.tableOperations) { ... }
            ActorType actorType = ctx.getAttribute("actorType");
            if (actorType != null) {
                String buttonGroupId = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableButtonGroup";
                String discriminator = EsmTabularReferenceFieldExtensions.getDiscriminator(source, actorType.getName());

                for (hu.blackbelt.judo.meta.esm.ui.TableOperation tableOperation : source.getTableOperations()) {
                    hu.blackbelt.judo.meta.esm.ui.OperationForm operationForm = tableOperation.getOperationForm();
                    if (operationForm != null) {
                        if (tableOperation.isIsBulk()) {
                            // ETL: operationForm.equivalentDiscriminated("OperationFormTableBulkCallOperationButton", id)
                            Button opButton = ctx.equivalentDiscriminated(operationForm, Button.class,
                                OPERATION_FORM_TABLE_BULK_CALL_OPERATION_BUTTON, buttonGroupId);
                            if (opButton != null) {
                                // ETL: button.icon = operationForm.equivalent("OperationFormTableBulkCallOperationButtonIcon", id)
                                Icon opIcon = ctx.equivalentDiscriminated(operationForm, Icon.class,
                                    OPERATION_FORM_TABLE_BULK_CALL_OPERATION_BUTTON_ICON, buttonGroupId);
                                if (opIcon != null) {
                                    opButton.setIcon(opIcon);
                                }

                                // ETL: button.actionDefinition = operationForm.equivalentDiscriminated("OperationFormTableBulkCallActionDefinition", s.getDiscriminator())
                                hu.blackbelt.judo.meta.ui.ActionDefinition actionDef = ctx.equivalentDiscriminated(operationForm,
                                    hu.blackbelt.judo.meta.ui.ActionDefinition.class,
                                    OPERATION_FORM_TABLE_BULK_CALL_ACTION_DEFINITION, discriminator);
                                if (actionDef != null) {
                                    opButton.setActionDefinition(actionDef);
                                    actionDef.setIsContainedRelationAction(true);
                                    // ETL: button.actionDefinition.targetType = relation.target.equivalent("ClassType")
                                    if (relation != null && relation.getTarget() instanceof TransferObjectType) {
                                        hu.blackbelt.judo.meta.ui.data.ClassType targetClassType = ctx.equivalent(
                                            (TransferObjectType) relation.getTarget(), CLASS_TYPE);
                                        if (targetClassType != null) {
                                            actionDef.setTargetType(targetClassType);
                                        }
                                    }
                                }

                                // ETL: button.confirmation = operationForm.equivalentDiscriminated("OperationFormConfirmation", id)
                                if (operationForm.getConfirmationMessage() != null
                                        && !operationForm.getConfirmationMessage().trim().isEmpty()) {
                                    hu.blackbelt.judo.meta.ui.Confirmation confirmation = ctx.equivalentDiscriminated(
                                        operationForm, hu.blackbelt.judo.meta.ui.Confirmation.class,
                                        OPERATION_FORM_CONFIRMATION, buttonGroupId);
                                    if (confirmation != null) {
                                        opButton.setConfirmation(confirmation);
                                    }
                                }

                                buttonGroup.getButtons().add(opButton);
                            }
                        } else {
                            // ETL: operationForm.equivalentDiscriminated("OperationFormTableNonBulkCallOperationButton", id)
                            Button opButton = ctx.equivalentDiscriminated(operationForm, Button.class,
                                OPERATION_FORM_TABLE_NON_BULK_CALL_OPERATION_BUTTON, buttonGroupId);
                            if (opButton != null) {
                                // ETL: button.icon = operationForm.equivalent("OperationFormTableNonBulkCallOperationButtonIcon", id)
                                // Guard: only call equivalentDiscriminated when iconName is present, otherwise ETL returns null
                                if (operationForm.getIconName() != null && !operationForm.getIconName().isEmpty()) {
                                    Icon opIcon = ctx.equivalentDiscriminated(operationForm, Icon.class,
                                        OPERATION_FORM_TABLE_NON_BULK_CALL_OPERATION_BUTTON_ICON, buttonGroupId);
                                    if (opIcon != null) {
                                        opButton.setIcon(opIcon);
                                    }
                                }

                                // ETL: button.actionDefinition = operationForm.getActionDefinitionForTableNonBulk(s.getDiscriminator())
                                hu.blackbelt.judo.meta.ui.ActionDefinition actionDef =
                                    TabularReferenceFieldActionUtils.getActionDefinitionForTableNonBulk(operationForm, discriminator, ctx);
                                if (actionDef != null) {
                                    opButton.setActionDefinition(actionDef);
                                    actionDef.setIsContainedRelationAction(false);
                                }

                                // ETL: button.confirmation = operationForm.equivalentDiscriminated("OperationFormConfirmation", id)
                                if (operationForm.getConfirmationMessage() != null
                                        && !operationForm.getConfirmationMessage().trim().isEmpty()) {
                                    hu.blackbelt.judo.meta.ui.Confirmation confirmation = ctx.equivalentDiscriminated(
                                        operationForm, hu.blackbelt.judo.meta.ui.Confirmation.class,
                                        OPERATION_FORM_CONFIRMATION, buttonGroupId);
                                    if (confirmation != null) {
                                        opButton.setConfirmation(confirmation);
                                    }
                                }

                                buttonGroup.getButtons().add(opButton);
                            }
                        }
                    }
                }
            }

            LOG.debug("TabularReferenceTableButtonGroup: {}", buttonGroup.getName());
            return buttonGroup;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_ROW_BUTTON_GROUP,
        description = "Create row action ButtonGroup"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, ButtonGroup> tabularReferenceTableRowButtonGroup() {
        return (source, ctx) -> {
            EsmUtils esmUtils = ctx.getAttribute("esmUtils");

            ButtonGroup buttonGroup = ctx.createTarget(ButtonGroup.class, source, TABULAR_REFERENCE_TABLE_ROW_BUTTON_GROUP);
            buttonGroup.setName(EsmVisualElementExtensions.fqName(source) + "::RowActions");
            buttonGroup.setLabel("Actions");

            var relationFeature = source.getRelationFeature();
            ReferenceTypedElement relation = relationFeature != null ? relationFeature.getMember() : null;
            RelationFeature relFeature = relation instanceof RelationFeature ? (RelationFeature) relation : null;

            // ETL: t.buttons.add(s.equivalent("TabularReferenceTableRowViewButton"))
            Button viewButton = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_ROW_VIEW_BUTTON);
            if (viewButton != null) {
                buttonGroup.getButtons().add(viewButton);
            }

            if (relFeature != null) {
                // ETL: if (s.relationFeature.getMember().isRemoveSupported() or relation.isInlineCreateSupported()) ...
                if (esmUtils != null) {
                    boolean isRemoveSupported = EsmRelationFeatureExtensions.isRemoveSupported(relFeature, esmUtils);
                    boolean isInlineCreateSupported = EsmRelationFeatureExtensions.isInlineCreateSupported(relFeature, esmUtils);
                    if (isRemoveSupported || isInlineCreateSupported) {
                        Button rowRemoveButton = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_ROW_REMOVE_BUTTON);
                        if (rowRemoveButton != null) {
                            buttonGroup.getButtons().add(rowRemoveButton);
                        }
                    }
                }

                // ETL: if (s.relationFeature.getMember().isDeleteSupported()) t.buttons.add(s.equivalent("TabularReferenceTableRowDeleteButton"))
                if (EsmRelationFeatureExtensions.isDeleteSupported(relFeature)) {
                    Button rowDeleteButton = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_ROW_DELETE_BUTTON);
                    if (rowDeleteButton != null) {
                        buttonGroup.getButtons().add(rowDeleteButton);
                    }
                }
            }

            // ETL: for (tableOperation in s.rowOperations) { ... }
            ActorType actorType = ctx.getAttribute("actorType");
            if (actorType != null) {
                String rowButtonGroupId = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRowButtonGroup";
                String discriminator = EsmTabularReferenceFieldExtensions.getDiscriminator(source, actorType.getName());

                for (hu.blackbelt.judo.meta.esm.ui.TableOperation tableOperation : source.getRowOperations()) {
                    hu.blackbelt.judo.meta.esm.ui.OperationForm operationForm = tableOperation.getOperationForm();
                    if (operationForm != null) {
                        // ETL: operationForm.equivalentDiscriminated("OperationFormTableRowCallOperationButton", id)
                        Button opButton = ctx.equivalentDiscriminated(operationForm, Button.class,
                            OPERATION_FORM_TABLE_ROW_CALL_OPERATION_BUTTON, rowButtonGroupId);
                        if (opButton != null) {
                            // ETL: button.dataElement = op.mapOperationType(s.relationFeature.getMember().target.equivalent("ClassType"), operationForm)
                            hu.blackbelt.judo.meta.esm.operation.Operation op = TabularReferenceFieldActionUtils.getOperationMember(operationForm);
                            if (op != null && relation != null && relation.getTarget() instanceof TransferObjectType) {
                                hu.blackbelt.judo.meta.ui.data.ClassType targetClassType = ctx.equivalent(
                                    (TransferObjectType) relation.getTarget(), CLASS_TYPE);
                                if (targetClassType != null) {
                                    hu.blackbelt.judo.meta.ui.data.OperationType opType =
                                        TabularReferenceFieldActionUtils.mapOperationType(op, targetClassType, actorType, ctx);
                                    if (opType != null) {
                                        opButton.setDataElement(opType);
                                    }
                                }
                            }

                            // ETL: if (operationForm.hasIcon()) button.icon = operationForm.equivalentDiscriminated("OperationFormTableRowCallOperationButtonIcon", id)
                            if (operationForm.getIconName() != null && !operationForm.getIconName().isEmpty()) {
                                Icon opIcon = ctx.equivalentDiscriminated(operationForm, Icon.class,
                                    OPERATION_FORM_TABLE_ROW_CALL_OPERATION_BUTTON_ICON, rowButtonGroupId);
                                if (opIcon != null) {
                                    opButton.setIcon(opIcon);
                                }
                            }

                            // ETL: button.actionDefinition = operationForm.getActionDefinitionForTableRow(s.getDiscriminator())
                            hu.blackbelt.judo.meta.ui.ActionDefinition actionDef =
                                TabularReferenceFieldActionUtils.getActionDefinitionForTableRow(operationForm, discriminator, ctx);
                            if (actionDef != null) {
                                opButton.setActionDefinition(actionDef);
                                actionDef.setIsContainedRelationAction(true);
                            }

                            // ETL: button.confirmation = operationForm.equivalentDiscriminated("OperationFormConfirmation", id)
                            if (operationForm.getConfirmationMessage() != null
                                    && !operationForm.getConfirmationMessage().trim().isEmpty()) {
                                hu.blackbelt.judo.meta.ui.Confirmation confirmation = ctx.equivalentDiscriminated(
                                    operationForm, hu.blackbelt.judo.meta.ui.Confirmation.class,
                                    OPERATION_FORM_CONFIRMATION, rowButtonGroupId);
                                if (confirmation != null) {
                                    opButton.setConfirmation(confirmation);
                                }
                            }

                            buttonGroup.getButtons().add(opButton);
                        }
                    }
                }
            }

            LOG.debug("TabularReferenceTableRowButtonGroup: {}", buttonGroup.getName());
            return buttonGroup;
        };
    }

    // ==================== ActionDefinition Rules ====================

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_FILTER_ACTION_DEFINITION,
        description = "Create FilterActionDefinition for TabularReferenceField table"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, FilterActionDefinition> tabularReferenceTableFilterActionDefinition() {
        return (source, ctx) -> {
            FilterActionDefinition target = ctx.createTarget(FilterActionDefinition.class, source, TABULAR_REFERENCE_TABLE_FILTER_ACTION_DEFINITION);
            target.setName(EsmVisualElementExtensions.fqName(source) + "::Filter");
            target.setSourceId(IdExtensions.getId(source));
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
    @Greedy
    public TransformFunction<TabularReferenceField, RefreshActionDefinition> tabularReferenceTableRefreshActionDefinition() {
        return (source, ctx) -> {
            RefreshActionDefinition target = ctx.createTarget(RefreshActionDefinition.class, source, TABULAR_REFERENCE_TABLE_REFRESH_ACTION_DEFINITION);
            target.setName(EsmVisualElementExtensions.fqName(source) + "::Refresh");
            target.setSourceId(IdExtensions.getId(source));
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
    @Greedy
    public TransformFunction<TabularReferenceField, ExportActionDefinition> tabularReferenceTableExportActionDefinition() {
        return (source, ctx) -> {
            ExportActionDefinition target = ctx.createTarget(ExportActionDefinition.class, source, TABULAR_REFERENCE_TABLE_EXPORT_ACTION_DEFINITION);
            target.setName(EsmVisualElementExtensions.fqName(source) + "::Export");
            target.setSourceId(IdExtensions.getId(source));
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
    @Greedy
    public TransformFunction<TabularReferenceField, OpenCreateFormActionDefinition> tabularReferenceTableOpenCreateFormActionDefinition() {
        return (source, ctx) -> {
            OpenCreateFormActionDefinition target = ctx.createTarget(OpenCreateFormActionDefinition.class, source, TABULAR_REFERENCE_TABLE_OPEN_CREATE_FORM_ACTION_DEFINITION);
            target.setName(EsmVisualElementExtensions.fqName(source) + "::Create::Open");
            target.setSourceId(IdExtensions.getId(source));
            target.setIsContainedRelationAction(true);

            // ETL: t.formFor = s.relationFeature.getMember().target.form.equivalent("TransferObjectFormCreateActionDefinition")
            var relationFeature = source.getRelationFeature();
            ReferenceTypedElement relation = relationFeature != null ? relationFeature.getMember() : null;
            if (relation != null && relation.getTarget() instanceof TransferObjectType) {
                TransferObjectType tot = (TransferObjectType) relation.getTarget();
                if (tot.getForm() != null) {
                    hu.blackbelt.judo.meta.ui.CreateActionDefinition formFor = ctx.equivalent(tot.getForm(), TRANSFER_OBJECT_FORM_CREATE_ACTION_DEFINITION);
                    target.setFormFor(formFor);
                }
            }

            LOG.debug("TabularReferenceTableOpenCreateFormActionDefinition: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_INLINE_CREATE_ROW_ACTION_DEFINITION,
        description = "Create InlineCreateRowActionDefinition for TabularReferenceField table"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, InlineCreateRowActionDefinition> tabularReferenceTableInlineCreateRowActionDefinition() {
        return (source, ctx) -> {
            InlineCreateRowActionDefinition target = ctx.createTarget(InlineCreateRowActionDefinition.class, source, TABULAR_REFERENCE_TABLE_INLINE_CREATE_ROW_ACTION_DEFINITION);
            target.setName(EsmVisualElementExtensions.fqName(source) + "::Inline::Create::Row");
            target.setSourceId(IdExtensions.getId(source));
            target.setIsContainedRelationAction(true);

            // ETL: t.targetType = s.relationFeature.getMember().target.equivalent("ClassType")
            var relationFeature = source.getRelationFeature();
            ReferenceTypedElement relation = relationFeature != null ? relationFeature.getMember() : null;
            if (relation != null && relation.getTarget() instanceof TransferObjectType) {
                TransferObjectType tot = (TransferObjectType) relation.getTarget();
                ClassType classType = ctx.equivalent(tot, CLASS_TYPE);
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
    @Greedy
    public TransformFunction<TabularReferenceField, OpenAddSelectorActionDefinition> tabularReferenceTableOpenAddSelectorActionDefinition() {
        return (source, ctx) -> {
            OpenAddSelectorActionDefinition target = ctx.createTarget(OpenAddSelectorActionDefinition.class, source, TABULAR_REFERENCE_TABLE_OPEN_ADD_SELECTOR_ACTION_DEFINITION);
            target.setName(EsmVisualElementExtensions.fqName(source) + "::Add::Open::Selector");
            target.setSourceId(IdExtensions.getId(source));
            target.setIsContainedRelationAction(true);

            // ETL: t.selectorFor = s.relationFeature.getMember().target.form.equivalent("TransferObjectTableAddSelectorAddActionDefinition")
            // ETL navigates to .target.form (TransferObjectForm), but the rule transforms TransferObjectTable.
            // Since TransferObjectForm is not a TransferObjectTable, ETL's equivalent() returns null.
            // So selectorFor is intentionally left null to match ETL behavior.

            LOG.debug("TabularReferenceTableOpenAddSelectorActionDefinition: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_CLEAR_ACTION_DEFINITION,
        description = "Create ClearActionDefinition for TabularReferenceField table"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, ClearActionDefinition> tabularReferenceTableClearActionDefinition() {
        return (source, ctx) -> {
            ClearActionDefinition target = ctx.createTarget(ClearActionDefinition.class, source, TABULAR_REFERENCE_TABLE_CLEAR_ACTION_DEFINITION);
            target.setName(EsmVisualElementExtensions.fqName(source) + "::Clear");
            target.setSourceId(IdExtensions.getId(source));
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
    @Greedy
    public TransformFunction<TabularReferenceField, BulkRemoveActionDefinition> tabularReferenceTableBulkRemoveActionDefinition() {
        return (source, ctx) -> {
            BulkRemoveActionDefinition target = ctx.createTarget(BulkRemoveActionDefinition.class, source, TABULAR_REFERENCE_TABLE_BULK_REMOVE_ACTION_DEFINITION);
            target.setName(EsmVisualElementExtensions.fqName(source) + "::BulkRemove");
            target.setSourceId(IdExtensions.getId(source));
            target.setIsContainedRelationAction(true);
            target.setIsBulk(true);

            var relationFeature = source.getRelationFeature();
            ReferenceTypedElement relation = relationFeature != null ? relationFeature.getMember() : null;
            if (relation != null && relation.getTarget() instanceof TransferObjectType) {
                TransferObjectType tot = (TransferObjectType) relation.getTarget();
                ClassType classType = ctx.equivalent(tot, CLASS_TYPE);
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
    @Greedy
    public TransformFunction<TabularReferenceField, BulkDeleteActionDefinition> tabularReferenceTableBulkDeleteActionDefinition() {
        return (source, ctx) -> {
            BulkDeleteActionDefinition target = ctx.createTarget(BulkDeleteActionDefinition.class, source, TABULAR_REFERENCE_TABLE_BULK_DELETE_ACTION_DEFINITION);
            target.setName(EsmVisualElementExtensions.fqName(source) + "::BulkDelete");
            target.setSourceId(IdExtensions.getId(source));
            target.setIsContainedRelationAction(true);
            target.setIsBulk(true);

            var relationFeature = source.getRelationFeature();
            ReferenceTypedElement relation = relationFeature != null ? relationFeature.getMember() : null;
            if (relation != null && relation.getTarget() instanceof TransferObjectType) {
                TransferObjectType tot = (TransferObjectType) relation.getTarget();
                ClassType classType = ctx.equivalent(tot, CLASS_TYPE);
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
    @Greedy
    public TransformFunction<TabularReferenceField, OpenPageActionDefinition> tabularReferenceTableRowViewActionDefinition() {
        return (source, ctx) -> {
            OpenPageActionDefinition target = ctx.createTarget(OpenPageActionDefinition.class, source, TABULAR_REFERENCE_TABLE_ROW_VIEW_ACTION_DEFINITION);
            target.setName(EsmVisualElementExtensions.fqName(source) + "::View");
            target.setSourceId(IdExtensions.getId(source));
            target.setIsContainedRelationAction(true);

            var relationFeature = source.getRelationFeature();
            ReferenceTypedElement relation = relationFeature != null ? relationFeature.getMember() : null;
            if (relation != null && relation.getTarget() instanceof TransferObjectType) {
                TransferObjectType tot = (TransferObjectType) relation.getTarget();
                ClassType classType = ctx.equivalent(tot, CLASS_TYPE);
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
    @Greedy
    public TransformFunction<TabularReferenceField, RemoveActionDefinition> tabularReferenceTableRowRemoveActionDefinition() {
        return (source, ctx) -> {
            RemoveActionDefinition target = ctx.createTarget(RemoveActionDefinition.class, source, TABULAR_REFERENCE_TABLE_ROW_REMOVE_ACTION_DEFINITION);
            target.setName(EsmVisualElementExtensions.fqName(source) + "::Remove");
            target.setSourceId(IdExtensions.getId(source));
            target.setIsContainedRelationAction(true);

            var relationFeature = source.getRelationFeature();
            ReferenceTypedElement relation = relationFeature != null ? relationFeature.getMember() : null;
            if (relation != null && relation.getTarget() instanceof TransferObjectType) {
                TransferObjectType tot = (TransferObjectType) relation.getTarget();
                ClassType classType = ctx.equivalent(tot, CLASS_TYPE);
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
    @Greedy
    public TransformFunction<TabularReferenceField, RowDeleteActionDefinition> tabularReferenceTableRowDeleteActionDefinition() {
        return (source, ctx) -> {
            RowDeleteActionDefinition target = ctx.createTarget(RowDeleteActionDefinition.class, source, TABULAR_REFERENCE_TABLE_ROW_DELETE_ACTION_DEFINITION);
            target.setName(EsmVisualElementExtensions.fqName(source) + "::Delete");
            target.setSourceId(IdExtensions.getId(source));
            target.setIsContainedRelationAction(true);

            var relationFeature = source.getRelationFeature();
            ReferenceTypedElement relation = relationFeature != null ? relationFeature.getMember() : null;
            if (relation != null && relation.getTarget() instanceof TransferObjectType) {
                TransferObjectType tot = (TransferObjectType) relation.getTarget();
                ClassType classType = ctx.equivalent(tot, CLASS_TYPE);
                target.setTargetType(classType);
            }

            LOG.debug("TabularReferenceTableRowDeleteActionDefinition: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_AUTOCOMPLETE_ADD_ACTION_DEFINITION,
        description = "Create AutocompleteAddActionDefinition for TabularReferenceField table"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, AutocompleteAddActionDefinition> tabularReferenceTableAutocompleteAddActionDefinition() {
        return (source, ctx) -> {
            AutocompleteAddActionDefinition target = ctx.createTarget(AutocompleteAddActionDefinition.class, source, TABULAR_REFERENCE_TABLE_AUTOCOMPLETE_ADD_ACTION_DEFINITION);
            target.setName(EsmVisualElementExtensions.fqName(source) + "::AutocompleteAdd");
            target.setSourceId(IdExtensions.getId(source));
            target.setIsContainedRelationAction(true);

            var relationFeature = source.getRelationFeature();
            ReferenceTypedElement relation = relationFeature != null ? relationFeature.getMember() : null;
            if (relation != null && relation.getTarget() instanceof TransferObjectType) {
                TransferObjectType tot = (TransferObjectType) relation.getTarget();
                ClassType classType = ctx.equivalent(tot, CLASS_TYPE);
                target.setTargetType(classType);
            }

            LOG.debug("TabularReferenceTableAutocompleteAddActionDefinition: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_AUTOCOMPLETE_RANGE_ACTION_DEFINITION,
        description = "Create AutocompleteRangeActionDefinition for TabularReferenceField table"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, AutocompleteRangeActionDefinition> tabularReferenceTableAutocompleteRangeActionDefinition() {
        return (source, ctx) -> {
            AutocompleteRangeActionDefinition target = ctx.createTarget(AutocompleteRangeActionDefinition.class, source, TABULAR_REFERENCE_TABLE_AUTOCOMPLETE_RANGE_ACTION_DEFINITION);
            target.setName(EsmVisualElementExtensions.fqName(source) + "::Autocomplete");
            target.setSourceId(IdExtensions.getId(source));
            target.setIsContainedRelationAction(true);

            var relationFeature = source.getRelationFeature();
            ReferenceTypedElement relation = relationFeature != null ? relationFeature.getMember() : null;
            if (relation != null && relation.getTarget() instanceof TransferObjectType) {
                TransferObjectType tot = (TransferObjectType) relation.getTarget();
                ClassType classType = ctx.equivalent(tot, CLASS_TYPE);
                target.setTargetType(classType);
            }

            LOG.debug("TabularReferenceTableAutocompleteRangeActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Action Rules ====================

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_FILTER_ACTION,
        description = "Create Filter action"
    )
    @Greedy
    @Lazy

    public TransformFunction<TabularReferenceField, Action> tabularReferenceTableFilterAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, TABULAR_REFERENCE_TABLE_FILTER_ACTION);
            action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableFilterAction");
            action.setActionDefinition(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_FILTER_ACTION_DEFINITION));
            LOG.debug("TabularReferenceTableFilterAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_REFRESH_ACTION,
        description = "Create Refresh action"
    )
    @Greedy
    @Lazy

    public TransformFunction<TabularReferenceField, Action> tabularReferenceTableRefreshAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, TABULAR_REFERENCE_TABLE_REFRESH_ACTION);
            action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableRefreshAction");
            action.setActionDefinition(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_REFRESH_ACTION_DEFINITION));
            LOG.debug("TabularReferenceTableRefreshAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_EXPORT_ACTION,
        description = "Create Export action"
    )
    @Greedy
    @Lazy

    public TransformFunction<TabularReferenceField, Action> tabularReferenceTableExportAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, TABULAR_REFERENCE_TABLE_EXPORT_ACTION);
            action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableExportAction");
            action.setActionDefinition(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_EXPORT_ACTION_DEFINITION));
            LOG.debug("TabularReferenceTableExportAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_CREATE_ACTION,
        description = "Create Create action"
    )
    @Greedy
    @Lazy

    public TransformFunction<TabularReferenceField, Action> tabularReferenceTableCreateAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, TABULAR_REFERENCE_TABLE_CREATE_ACTION);
            action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableCreateAction");
            action.setActionDefinition(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_OPEN_CREATE_FORM_ACTION_DEFINITION));

            // ETL: t.targetPageDefinition = s.relationFeature.getMember().equivalent("RelationFeatureForm")
            var relationFeature = source.getRelationFeature();
            ReferenceTypedElement relation = relationFeature != null ? relationFeature.getMember() : null;
            if (relation != null) {
                PageDefinition formPage = ctx.equivalent(relation, RELATION_FEATURE_FORM);
                action.setTargetPageDefinition(formPage);
            }

            LOG.debug("TabularReferenceTableCreateAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_INLINE_CREATE_ROW_ACTION,
        description = "Create InlineCreateRow action"
    )
    @Greedy
    @Lazy

    public TransformFunction<TabularReferenceField, Action> tabularReferenceTableInlineCreateRowAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, TABULAR_REFERENCE_TABLE_INLINE_CREATE_ROW_ACTION);
            action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableInlineCreateRowAction");
            action.setActionDefinition(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_INLINE_CREATE_ROW_ACTION_DEFINITION));

            // ETL: t.targetPageDefinition = s.relationFeature.getMember().equivalent("RelationFeatureForm")
            var relationFeature = source.getRelationFeature();
            ReferenceTypedElement relation = relationFeature != null ? relationFeature.getMember() : null;
            if (relation != null) {
                PageDefinition formPage = ctx.equivalent(relation, RELATION_FEATURE_FORM);
                action.setTargetPageDefinition(formPage);
            }

            LOG.debug("TabularReferenceTableInlineCreateRowAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_ADD_SELECTOR_OPEN_PAGE_ACTION,
        description = "Create AddSelectorOpenPage action"
    )
    @Greedy
    @Lazy

    public TransformFunction<TabularReferenceField, Action> tabularReferenceTableAddSelectorOpenPageAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, TABULAR_REFERENCE_TABLE_ADD_SELECTOR_OPEN_PAGE_ACTION);
            action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableAddSelectorOpenPageAction");
            action.setActionDefinition(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_OPEN_ADD_SELECTOR_ACTION_DEFINITION));

            // ETL: t.targetPageDefinition = s.equivalent("TabularReferenceFieldTableAddSelectorPageDefinition")
            PageDefinition addSelectorPage = ctx.equivalent(source, TABULAR_REFERENCE_FIELD_TABLE_ADD_SELECTOR_PAGE_DEFINITION);
            action.setTargetPageDefinition(addSelectorPage);

            LOG.debug("TabularReferenceTableAddSelectorOpenPageAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_CLEAR_ACTION,
        description = "Create Clear action"
    )
    @Greedy
    @Lazy

    public TransformFunction<TabularReferenceField, Action> tabularReferenceTableClearAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, TABULAR_REFERENCE_TABLE_CLEAR_ACTION);
            action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableClearAction");
            action.setActionDefinition(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_CLEAR_ACTION_DEFINITION));
            LOG.debug("TabularReferenceTableClearAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_BULK_REMOVE_ACTION,
        description = "Create BulkRemove action"
    )
    @Greedy
    @Lazy

    public TransformFunction<TabularReferenceField, Action> tabularReferenceTableBulkRemoveAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, TABULAR_REFERENCE_TABLE_BULK_REMOVE_ACTION);
            action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableBulkRemoveAction");
            action.setActionDefinition(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_BULK_REMOVE_ACTION_DEFINITION));
            LOG.debug("TabularReferenceTableBulkRemoveAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_BULK_DELETE_ACTION,
        description = "Create BulkDelete action"
    )
    @Greedy
    @Lazy

    public TransformFunction<TabularReferenceField, Action> tabularReferenceTableBulkDeleteAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, TABULAR_REFERENCE_TABLE_BULK_DELETE_ACTION);
            action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableBulkDeleteAction");
            action.setActionDefinition(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_BULK_DELETE_ACTION_DEFINITION));
            LOG.debug("TabularReferenceTableBulkDeleteAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_ROW_VIEW_ACTION,
        description = "Create RowView action"
    )
    @Greedy
    @Lazy

    public TransformFunction<TabularReferenceField, Action> tabularReferenceTableRowViewAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, TABULAR_REFERENCE_TABLE_ROW_VIEW_ACTION);
            action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableRowViewAction");
            action.setActionDefinition(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_ROW_VIEW_ACTION_DEFINITION));

            // ETL: t.targetPageDefinition = s.relationFeature.getMember().equivalent("RelationFeatureView")
            var relationFeature = source.getRelationFeature();
            ReferenceTypedElement relation = relationFeature != null ? relationFeature.getMember() : null;
            if (relation != null) {
                PageDefinition viewPage = ctx.equivalent(relation, RELATION_FEATURE_VIEW);
                action.setTargetPageDefinition(viewPage);
            }

            LOG.debug("TabularReferenceTableRowViewAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_ROW_REMOVE_ACTION,
        description = "Create RowRemove action"
    )
    @Greedy
    @Lazy

    public TransformFunction<TabularReferenceField, Action> tabularReferenceTableRowRemoveAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, TABULAR_REFERENCE_TABLE_ROW_REMOVE_ACTION);
            action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableRowRemoveAction");
            action.setActionDefinition(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_ROW_REMOVE_ACTION_DEFINITION));
            LOG.debug("TabularReferenceTableRowRemoveAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_ROW_DELETE_ACTION,
        description = "Create RowDelete action"
    )
    @Greedy
    @Lazy

    public TransformFunction<TabularReferenceField, Action> tabularReferenceTableRowDeleteAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, TABULAR_REFERENCE_TABLE_ROW_DELETE_ACTION);
            action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableRowDeleteAction");
            action.setActionDefinition(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_ROW_DELETE_ACTION_DEFINITION));
            LOG.debug("TabularReferenceTableRowDeleteAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_AUTOCOMPLETE_RANGE_ACTION,
        description = "Create AutocompleteRange action"
    )
    @Greedy
    @Lazy

    public TransformFunction<TabularReferenceField, Action> tabularReferenceTableAutocompleteRangeAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, TABULAR_REFERENCE_TABLE_AUTOCOMPLETE_RANGE_ACTION);
            action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableAutocompleteRangeAction");
            action.setActionDefinition(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_AUTOCOMPLETE_RANGE_ACTION_DEFINITION));
            LOG.debug("TabularReferenceTableAutocompleteRangeAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_TABLE_AUTOCOMPLETE_ADD_ACTION,
        description = "Create AutocompleteAdd action"
    )
    @Greedy
    @Lazy

    public TransformFunction<TabularReferenceField, Action> tabularReferenceTableAutocompleteAddAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, TABULAR_REFERENCE_TABLE_AUTOCOMPLETE_ADD_ACTION);
            action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableAutocompleteAddAction");
            action.setActionDefinition(ctx.equivalent(source, TABULAR_REFERENCE_TABLE_AUTOCOMPLETE_ADD_ACTION_DEFINITION));
            LOG.debug("TabularReferenceTableAutocompleteAddAction: {}", action.getName());
            return action;
        };
    }

    // ==================== Helper Methods ====================

    private void addToContainer(TabularReferenceField source, Table target,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        EObject parent = source.eContainer();

        // ETL: s.eContainer.uiContainer().children.add(t)
        // uiContainer() returns the VisualElement (Flex) equivalent based on container type
        hu.blackbelt.judo.meta.ui.Flex uiContainer = getUiContainer(parent, ctx);
        if (uiContainer != null) {
            uiContainer.getChildren().add(target);
            LOG.debug("Added Table {} to UI container {}", target.getName(), uiContainer.getName());
            return;
        }

        // Fallback: add to Application.tables
        try {
            ActorType actorType = ctx.getAttribute("actorType");
            hu.blackbelt.judo.meta.ui.Application application = ctx.equivalent(actorType, APPLICATION);
            if (application != null) {
                application.getTables().add(target);
                LOG.debug("Added Table {} to Application.tables as fallback", target.getName());
            }
        } catch (Exception e) {
            LOG.debug("Could not add Table to Application.tables: {}", e.getMessage());
        }
    }

    /**
     * Get the UI container (Flex) for a source element.
     * Implements ETL's uiContainer() operation which returns the VisualElement equivalent
     * based on the container type.
     *
     * ETL's uiContainer() uses specific rule names:
     * - TransferObjectForm -> TransferObjectFormVisualElement
     * - TransferObjectTable -> TransferObjectTableVisualElement
     * - TransferObjectView -> TransferObjectViewVisualElement
     * - Group -> GroupVisualElement (mapped to GROUP constant)
     * - TabBar -> TabBarVisualElement (mapped to TAB_BAR constant)
     * - ActionGroup -> ButtonGroupVisualElement (mapped to BUTTON_GROUP constant)
     */
    private hu.blackbelt.judo.meta.ui.Flex getUiContainer(EObject parent,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (parent instanceof hu.blackbelt.judo.meta.esm.ui.TransferObjectForm) {
            return ctx.equivalent(parent, TRANSFER_OBJECT_FORM_VISUAL_ELEMENT);
        } else if (parent instanceof hu.blackbelt.judo.meta.esm.ui.TransferObjectTable) {
            return ctx.equivalent(parent, TRANSFER_OBJECT_TABLE_VISUAL_ELEMENT);
        } else if (parent instanceof hu.blackbelt.judo.meta.esm.ui.TransferObjectView) {
            return ctx.equivalent(parent, TRANSFER_OBJECT_VIEW_VISUAL_ELEMENT);
        } else if (parent instanceof hu.blackbelt.judo.meta.esm.ui.Group) {
            // GROUP rule transforms Group to Flex
            return ctx.equivalent(parent, GROUP);
        } else if (parent instanceof hu.blackbelt.judo.meta.esm.ui.TabBar) {
            // TAB_BAR transforms to TabController which extends Flex
            hu.blackbelt.judo.meta.ui.VisualElement tabBar = ctx.equivalent(parent, TAB_BAR);
            if (tabBar instanceof hu.blackbelt.judo.meta.ui.Flex) {
                return (hu.blackbelt.judo.meta.ui.Flex) tabBar;
            }
            LOG.debug("TabBar equivalent is not a Flex: {}", tabBar != null ? tabBar.getClass().getSimpleName() : "null");
            return null;
        } else if (parent instanceof hu.blackbelt.judo.meta.esm.ui.ActionGroup) {
            // ActionGroup transforms to ButtonGroup, not Flex - skip
            LOG.debug("ActionGroup parent - ButtonGroup is not a valid children container");
            return null;
        }
        LOG.debug("Unknown container type for uiContainer: {}", parent != null ? parent.getClass().getSimpleName() : "null");
        return null;
    }

    private static EObject getRoot(VisualElement self) {
        EObject current = self;
        while (current.eContainer() instanceof VisualElement) {
            current = current.eContainer();
        }
        return current;
    }
}
