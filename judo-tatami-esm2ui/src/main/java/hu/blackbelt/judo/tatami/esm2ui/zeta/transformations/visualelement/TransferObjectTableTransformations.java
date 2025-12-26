package hu.blackbelt.judo.tatami.esm2ui.zeta.transformations.visualelement;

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
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.DataColumn;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectTable;
import hu.blackbelt.judo.meta.ui.ActionDefinition;
import hu.blackbelt.judo.meta.ui.AddActionDefinition;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.BackActionDefinition;
import hu.blackbelt.judo.meta.ui.BulkCallOperationActionDefinition;
import hu.blackbelt.judo.meta.ui.BulkDeleteActionDefinition;
import hu.blackbelt.judo.meta.ui.Button;
import hu.blackbelt.judo.meta.ui.ButtonGroup;
import hu.blackbelt.judo.meta.ui.CallOperationActionDefinition;
import hu.blackbelt.judo.meta.ui.Column;
import hu.blackbelt.judo.meta.ui.CreateActionDefinition;
import hu.blackbelt.judo.meta.ui.DeleteActionDefinition;
import hu.blackbelt.judo.meta.ui.ExportActionDefinition;
import hu.blackbelt.judo.meta.ui.Filter;
import hu.blackbelt.judo.meta.ui.FilterActionDefinition;
import hu.blackbelt.judo.meta.ui.OpenOperationInputSelectorActionDefinition;
import hu.blackbelt.judo.meta.ui.OpenPageActionDefinition;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.meta.ui.PageContainerType;
import hu.blackbelt.judo.meta.ui.ParameterlessCallOperationActionDefinition;
import hu.blackbelt.judo.meta.ui.RefreshActionDefinition;
import hu.blackbelt.judo.meta.ui.RemoveActionDefinition;
import hu.blackbelt.judo.meta.ui.RowDeleteActionDefinition;
import hu.blackbelt.judo.meta.ui.SetActionDefinition;
import hu.blackbelt.judo.meta.ui.UiFactory;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.OperationType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmActorTypeExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmDataColumnExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmTabularExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmVisualElementExtensions;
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
 * Transformation rules for ESM TransferObjectTable to UI PageContainer and related elements.
 *
 * <p>ETL Source: transformations/ui/modules/visualelement/transferObjectTable.etl</p>
 */
@TransformationContext(
    source = TransferObjectTable.class,
    target = PageContainer.class
)
public class TransferObjectTableTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(TransferObjectTableTransformations.class);

    public TransferObjectTableTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Page Container ====================

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_PAGE_CONTAINER,
        description = "Transform ESM TransferObjectTable to UI PageContainer"
    )
    @Greedy
    @Guard(method = "tableGuard")
    public TransformFunction<TransferObjectTable, PageContainer> transferObjectTablePageContainer() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            TransferObjectType owner = getOwner(source);

            PageContainer target = ctx.createTarget(PageContainer.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTablePageContainer");
            target.setName(fqName(source));
            target.setLabel(getUiLabel(source));
            target.setType(PageContainerType.TABLE);

            // Set data element
            ClassType classType = ctx.equivalent(owner, ClassType.class);
            target.setDataElement(classType);

            // Set generateVisualPropertiesHook if defined
            if (source.isGenerateVisualPropertiesHook()) {
                target.setGenerateVisualPropertiesHook(true);
            }

            // Add children: Create Flex containing the Table inline (following ETL structure)
            hu.blackbelt.judo.meta.ui.Flex flex = createTableVisualElement(source, actorType, owner, ctx);
            if (flex != null) {
                target.getChildren().add(flex);
            }

            // Add page action button group to PageContainer's actionButtonGroups
            // ETL: t.actionButtonGroups.add(s.equivalent("TransferObjectTableButtonGroup"))
            ButtonGroup pageActionButtonGroup = createPageActionButtonGroup(source, actorType, classType, ctx);
            target.getActionButtonGroups().add(pageActionButtonGroup);

            // Add to application
            Application application = ctx.equivalent(actorType, Application.class);
            if (application != null) {
                application.getPageContainers().add(target);
            }

            LOG.debug("TransferObjectTablePageContainer: {}", target.getName());
            return target;
        };
    }

    // ==================== Back Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_BACK_ACTION_DEFINITION,
        description = "Transform TransferObjectTable to BackActionDefinition",
        targetTypes = BackActionDefinition.class
    )
    @Lazy
    @Greedy
    @Guard(method = "tableGuard")
    public TransformFunction<TransferObjectTable, BackActionDefinition> transferObjectTableBackActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            TransferObjectType owner = getOwner(source);
            
            BackActionDefinition target = ctx.createTarget(BackActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableBackActionDefinition");
            target.setName(fqName(source) + "::Back");

            LOG.debug("TransferObjectTableBackActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Filter Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_TABLE_FILTER_ACTION_DEFINITION,
        description = "Transform TransferObjectTable to FilterActionDefinition",
        targetTypes = FilterActionDefinition.class
    )
    @Lazy
    @Greedy
    @Guard(method = "tableGuard")
    public TransformFunction<TransferObjectTable, FilterActionDefinition> transferObjectTableTableFilterActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            TransferObjectType owner = getOwner(source);
            
            FilterActionDefinition target = ctx.createTarget(FilterActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableTableFilterActionDefinition");
            target.setName(fqName(source) + "::Filter");

            LOG.debug("TransferObjectTableTableFilterActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Refresh Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_TABLE_REFRESH_ACTION_DEFINITION,
        description = "Transform TransferObjectTable to RefreshActionDefinition",
        targetTypes = RefreshActionDefinition.class
    )
    @Lazy
    @Greedy
    @Guard(method = "tableGuard")
    public TransformFunction<TransferObjectTable, RefreshActionDefinition> transferObjectTableTableRefreshActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            TransferObjectType owner = getOwner(source);
            
            RefreshActionDefinition target = ctx.createTarget(RefreshActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableTableRefreshActionDefinition");
            target.setName(fqName(source) + "::Refresh");

            LOG.debug("TransferObjectTableTableRefreshActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Create Open Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_CREATE_OPEN_ACTION_DEFINITION,
        description = "Transform TransferObjectTable to CreateOpenActionDefinition",
        targetTypes = CreateActionDefinition.class
    )
    @Lazy
    @Greedy
    @Guard(method = "tableGuard")
    public TransformFunction<TransferObjectTable, CreateActionDefinition> transferObjectTableCreateOpenActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            TransferObjectType owner = getOwner(source);
            
            CreateActionDefinition target = ctx.createTarget(CreateActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableCreateOpenActionDefinition");
            target.setName(fqName(source) + "::Create::Open");
            target.setAutoOpenAfterCreate(true);

            LOG.debug("TransferObjectTableCreateOpenActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Row View Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_ROW_VIEW_ACTION_DEFINITION,
        description = "Transform TransferObjectTable to RowViewActionDefinition",
        targetTypes = OpenPageActionDefinition.class
    )
    @Lazy
    @Greedy
    @Guard(method = "tableGuard")
    public TransformFunction<TransferObjectTable, OpenPageActionDefinition> transferObjectTableRowViewActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            TransferObjectType owner = getOwner(source);
            
            OpenPageActionDefinition target = ctx.createTarget(OpenPageActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableRowViewActionDefinition");
            target.setName(fqName(source) + "::Row::View");

            LOG.debug("TransferObjectTableRowViewActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Row Delete Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_ROW_DELETE_ACTION_DEFINITION,
        description = "Transform TransferObjectTable to RowDeleteActionDefinition",
        targetTypes = DeleteActionDefinition.class
    )
    @Lazy
    @Greedy
    @Guard(method = "tableGuard")
    public TransformFunction<TransferObjectTable, DeleteActionDefinition> transferObjectTableRowDeleteActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            TransferObjectType owner = getOwner(source);
            
            DeleteActionDefinition target = ctx.createTarget(DeleteActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableRowDeleteActionDefinition");
            target.setName(fqName(source) + "::Row::Delete");

            LOG.debug("TransferObjectTableRowDeleteActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Bulk Delete Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_BULK_DELETE_ACTION_DEFINITION,
        description = "Transform TransferObjectTable to BulkDeleteActionDefinition",
        targetTypes = BulkDeleteActionDefinition.class
    )
    @Lazy
    @Greedy
    @Guard(method = "tableGuard")
    public TransformFunction<TransferObjectTable, BulkDeleteActionDefinition> transferObjectTableBulkDeleteActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            TransferObjectType owner = getOwner(source);
            
            BulkDeleteActionDefinition target = ctx.createTarget(BulkDeleteActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableBulkDeleteActionDefinition");
            target.setName(fqName(source) + "::Bulk::Delete");

            LOG.debug("TransferObjectTableBulkDeleteActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Export Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_EXPORT_ACTION_DEFINITION,
        description = "Transform TransferObjectTable to ExportActionDefinition",
        targetTypes = ExportActionDefinition.class
    )
    @Lazy
    @Greedy
    @Guard(method = "tableGuard")
    public TransformFunction<TransferObjectTable, ExportActionDefinition> transferObjectTableExportActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            TransferObjectType owner = getOwner(source);
            
            ExportActionDefinition target = ctx.createTarget(ExportActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableExportActionDefinition");
            target.setName(fqName(source) + "::Export");

            LOG.debug("TransferObjectTableExportActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean tableGuard(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof TransferObjectTable)) {
            return false;
        }
        TransferObjectTable source = (TransferObjectTable) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        TransferObjectType owner = getOwner(source);
        boolean isGen = owner != null && isGenerated(owner, actorType);
        LOG.debug("tableGuard: source={} owner={} result={}", fqName(source), owner != null ? owner.getName() : "null", isGen);
        return isGen;
    }

    // ==================== Helper Methods ====================

    private TransferObjectType getOwner(TransferObjectTable table) {
        // The table is contained in a TransferObjectType
        EObject container = table.eContainer();
        if (container instanceof TransferObjectType) {
            return (TransferObjectType) container;
        }
        // Alternative: use getColumnsOwner() if available
        return table.getColumnsOwner();
    }

    private boolean isGenerated(TransferObjectType type, ActorType actorType) {
        // Check if this transfer object type is part of the actor type's exposed types
        return EsmActorTypeExtensions.getTransferObjects(actorType).contains(type);
    }

    private String fqName(NamespaceElement element) {
        if (element == null) {
            return "";
        }
        StringBuilder fqName = new StringBuilder(element.getName());
        EObject container = element.eContainer();
        while (container instanceof Package) {
            fqName.insert(0, ((Package) container).getName() + "::");
            container = container.eContainer();
        }
        return fqName.toString();
    }

    /**
     * Get the fully qualified name for a TransferObjectTable.
     * This follows the ETL pattern: container.fqName() + "::" + self.name
     */
    private String fqName(TransferObjectTable table) {
        TransferObjectType owner = getOwner(table);
        if (owner == null) {
            return table.getName();
        }
        return fqName(owner) + "::" + table.getName();
    }

    private String getUiLabel(TransferObjectTable table) {
        String label = table.getDisplayLabel();
        if (label != null && !label.isEmpty()) {
            return label;
        }
        return table.getName();
    }

    /**
     * Create the visual element (Flex) containing the Table inline.
     * This follows the ETL pattern from TransferObjectTableVisualElement.
     */
    private hu.blackbelt.judo.meta.ui.Flex createTableVisualElement(TransferObjectTable source, ActorType actorType,
            TransferObjectType owner, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {

        hu.blackbelt.judo.meta.ui.Flex flex = ctx.createTarget(hu.blackbelt.judo.meta.ui.Flex.class);

        IdExtensions.setId(flex, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableVisualElement");
        flex.setName(source.getName());
        flex.setDirection(hu.blackbelt.judo.meta.ui.Axis.VERTICAL);
        flex.setMainAxisAlignment(hu.blackbelt.judo.meta.ui.MainAxisAlignment.START);
        flex.setCrossAxisAlignment(hu.blackbelt.judo.meta.ui.CrossAxisAlignment.STRETCH);
        flex.setCol(12.0); // applicationColumns

        // Add the Table as a child if table is defined on the owner AND has columns
        // Tables without columns fail validation (columns lowerBound = 1)
        if (owner != null && owner.getTable() != null && !source.getColumns().isEmpty()) {
            hu.blackbelt.judo.meta.ui.Table table = createTable(source, actorType, owner, ctx);
            if (table != null) {
                flex.getChildren().add(table);
            }
        }

        LOG.debug("TransferObjectTableVisualElement: {}", flex.getName());
        return flex;
    }

    /**
     * Create the Table element inline.
     * This follows the ETL pattern from TransferObjectTableTable.
     */
    private hu.blackbelt.judo.meta.ui.Table createTable(TransferObjectTable source, ActorType actorType,
            TransferObjectType owner, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {

        hu.blackbelt.judo.meta.ui.Table table = ctx.createTarget(hu.blackbelt.judo.meta.ui.Table.class);

        IdExtensions.setId(table, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableTable");
        table.setName(source.getName());
        table.setCol(12.0); // applicationColumns
        table.setLabel(getUiLabel(source));
        table.setRow(12.0);
        table.setIsInlineEditable(source.isIsInlineEditable());

        // Set representation component
        table.setRepresentationComponent(EsmVisualElementExtensions.getTableRepresentation(source));

        // Set data element
        ClassType classType = ctx.equivalent(owner, ClassType.class);
        table.setDataElement(classType);

        // Set actionColumnWidth if defined
        Integer actionColumnWidth = source.getActionColumnWidth();
        if (actionColumnWidth != null && actionColumnWidth > 0) {
            table.setActionColumnWidth(actionColumnWidth);
        }

        // Set rowsPerPage if defined
        Integer rowsPerPage = source.getRowsPerPage();
        if (rowsPerPage != null && rowsPerPage > 0) {
            table.setRowsPerPage(rowsPerPage);
        }

        // Set selectorRowsPerPage
        Integer selectorRowsPerPage = source.getSelectorRowsPerPage();
        if (selectorRowsPerPage != null && selectorRowsPerPage > 0) {
            table.setSelectorRowsPerPage(selectorRowsPerPage);
        } else if (rowsPerPage != null && rowsPerPage > 0) {
            table.setSelectorRowsPerPage(rowsPerPage);
        }

        // Set crudOperationsDisplayed if defined
        Integer crudOperationsDisplayed = source.getCrudOperationsDisplayed();
        if (crudOperationsDisplayed != null && crudOperationsDisplayed >= 0) {
            table.setCrudOperationsDisplayed(crudOperationsDisplayed);
        }

        // Set transferOperationsDisplayed if defined
        Integer transferOperationsDisplayed = source.getTransferOperationsDisplayed();
        if (transferOperationsDisplayed != null && transferOperationsDisplayed >= 0) {
            table.setTransferOperationsDisplayed(transferOperationsDisplayed);
        }

        // Add columns - ETL: for (column in s.columns.select(c | not c.isQueryComponent()))
        boolean userDefinedFilters = EsmTabularExtensions.userDefinedFilters(source);
        for (hu.blackbelt.judo.meta.esm.ui.Column esmColumn : source.getColumns()) {
            if (!(esmColumn instanceof DataColumn)) {
                continue;
            }
            DataColumn dataColumn = (DataColumn) esmColumn;

            // Skip query components
            if (EsmDataColumnExtensions.isQueryComponent(dataColumn)) {
                continue;
            }

            // Get or create the Column via equivalence
            Column col = ctx.equivalent(dataColumn, Column.class);
            if (col != null) {
                table.getColumns().add(col);

                // Add filter if attributeType is filterable and no user-defined filters
                // ETL: if (col.attributeType.isFilterable and not s.userDefinedFilters())
                if (!userDefinedFilters && col.getAttributeType() != null && col.getAttributeType().isIsFilterable()) {
                    try {
                        Filter filter = ctx.equivalent(dataColumn, Filter.class);
                        if (filter != null) {
                            table.getFilters().add(filter);
                        }
                    } catch (Exception e) {
                        LOG.debug("Could not create filter for column: {}", dataColumn.getName());
                    }
                }
            }
        }

        // Add row action button group
        ButtonGroup rowButtonGroup = createRowActionButtonGroup(source, actorType, classType, ctx);
        table.setRowActionButtonGroup(rowButtonGroup);

        // Add to application.getTables()
        Application application = ctx.equivalent(actorType, Application.class);
        if (application != null) {
            application.getTables().add(table);
        }

        LOG.debug("TransferObjectTableTable: {} with {} columns", table.getName(), table.getColumns().size());
        return table;
    }

    // ==================== Visual Element (Flex) ====================

    @TransformRule(
        name = "TransferObjectTableVisualElement",
        description = "Transform TransferObjectTable to Flex visual element",
        sourceTypes = TransferObjectTable.class,
        targetTypes = hu.blackbelt.judo.meta.ui.Flex.class
    )
    @Lazy
    @Greedy
    @Guard(method = "tableGuard")
    public TransformFunction<TransferObjectTable, hu.blackbelt.judo.meta.ui.Flex> transferObjectTableVisualElement() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            TransferObjectType owner = getOwner(source);

            hu.blackbelt.judo.meta.ui.Flex target = ctx.createTarget(hu.blackbelt.judo.meta.ui.Flex.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableVisualElement");
            target.setName(source.getName());
            target.setDirection(hu.blackbelt.judo.meta.ui.Axis.VERTICAL);
            target.setMainAxisAlignment(hu.blackbelt.judo.meta.ui.MainAxisAlignment.START);
            target.setCrossAxisAlignment(hu.blackbelt.judo.meta.ui.CrossAxisAlignment.STRETCH);
            target.setCol(12.0); // applicationColumns

            // Add the Table as a child if table is defined
            if (owner != null && owner.getTable() != null) {
                hu.blackbelt.judo.meta.ui.Table table = ctx.equivalent(source, hu.blackbelt.judo.meta.ui.Table.class);
                if (table != null) {
                    target.getChildren().add(table);
                }
            }

            LOG.debug("TransferObjectTableVisualElement: {}", target.getName());
            return target;
        };
    }

    // ==================== Table ====================

    @TransformRule(
        name = "TransferObjectTableTable",
        description = "Transform TransferObjectTable to UI Table",
        sourceTypes = TransferObjectTable.class,
        targetTypes = hu.blackbelt.judo.meta.ui.Table.class
    )
    @Lazy
    @Greedy
    @Guard(method = "tableGuard")
    public TransformFunction<TransferObjectTable, hu.blackbelt.judo.meta.ui.Table> transferObjectTableTable() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            TransferObjectType owner = getOwner(source);

            hu.blackbelt.judo.meta.ui.Table target = ctx.createTarget(hu.blackbelt.judo.meta.ui.Table.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableTable");
            target.setName(source.getName());
            target.setCol(12.0); // applicationColumns
            target.setLabel(getUiLabel(source));
            target.setRow(12.0);
            target.setIsInlineEditable(source.isIsInlineEditable());

            // Set representation component
            target.setRepresentationComponent(EsmVisualElementExtensions.getTableRepresentation(source));

            // Set data element
            ClassType classType = ctx.equivalent(owner, ClassType.class);
            target.setDataElement(classType);

            // Set actionColumnWidth if defined (default is 0, so check if > 0)
            if (source.getActionColumnWidth() > 0) {
                target.setActionColumnWidth(source.getActionColumnWidth());
            }

            // Set rowsPerPage if defined (default is 0, so check if > 0)
            if (source.getRowsPerPage() > 0) {
                target.setRowsPerPage(source.getRowsPerPage());
            }

            // Set selectorRowsPerPage
            if (source.getSelectorRowsPerPage() > 0) {
                target.setSelectorRowsPerPage(source.getSelectorRowsPerPage());
            } else if (source.getRowsPerPage() > 0) {
                target.setSelectorRowsPerPage(source.getRowsPerPage());
            }

            // Set crudOperationsDisplayed if defined (default is 0, so check if >= 0)
            if (source.getCrudOperationsDisplayed() >= 0) {
                target.setCrudOperationsDisplayed(source.getCrudOperationsDisplayed());
            }

            // Set transferOperationsDisplayed if defined
            if (source.getTransferOperationsDisplayed() >= 0) {
                target.setTransferOperationsDisplayed(source.getTransferOperationsDisplayed());
            }

            // Add columns - ETL: for (column in s.columns.select(c | not c.isQueryComponent()))
            boolean userDefinedFilters = EsmTabularExtensions.userDefinedFilters(source);
            for (hu.blackbelt.judo.meta.esm.ui.Column esmColumn : source.getColumns()) {
                if (!(esmColumn instanceof DataColumn)) {
                    continue;
                }
                DataColumn dataColumn = (DataColumn) esmColumn;

                // Skip query components
                if (EsmDataColumnExtensions.isQueryComponent(dataColumn)) {
                    continue;
                }

                // Get or create the Column via equivalence
                Column col = ctx.equivalent(dataColumn, Column.class);
                if (col != null) {
                    target.getColumns().add(col);

                    // Add filter if attributeType is filterable and no user-defined filters
                    if (!userDefinedFilters && col.getAttributeType() != null && col.getAttributeType().isIsFilterable()) {
                        try {
                            Filter filter = ctx.equivalent(dataColumn, Filter.class);
                            if (filter != null) {
                                target.getFilters().add(filter);
                            }
                        } catch (Exception e) {
                            LOG.debug("Could not create filter for column: {}", dataColumn.getName());
                        }
                    }
                }
            }

            // Add row action button group - ETL: t.rowActionButtonGroup = s.equivalent("TransferObjectTableRowButtonGroup");
            ButtonGroup rowButtonGroup = createRowActionButtonGroup(source, actorType, classType, ctx);
            target.setRowActionButtonGroup(rowButtonGroup);

            // Add to application.getTables()
            Application application = ctx.equivalent(actorType, Application.class);
            if (application != null) {
                application.getTables().add(target);
            }

            LOG.debug("TransferObjectTableTable: {} with {} columns", target.getName(), target.getColumns().size());
            return target;
        };
    }

    /**
     * Create page action button group for PageContainer.
     * ETL: TransferObjectTableButtonGroup rule
     */
    private ButtonGroup createPageActionButtonGroup(TransferObjectTable source, ActorType actorType,
            ClassType classType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        ButtonGroup buttonGroup = UiFactory.eINSTANCE.createButtonGroup();

        String fqName = EsmVisualElementExtensions.fqName(source);
        IdExtensions.setId(buttonGroup, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableButtonGroup");
        buttonGroup.setName(fqName + "::PageActions");
        buttonGroup.setLabel("Actions");

        // Add back button - ETL: t.buttons.add(s.equivalent("TransferObjectTableBackButton"))
        Button backButton = createPageBackButton(source, actorType, classType, ctx);
        buttonGroup.getButtons().add(backButton);

        // Add set selector set button - ETL: t.buttons.add(s.equivalent("TransferObjectTableSetSelectorSetButton"))
        Button setSelectorSetButton = createPageSetSelectorSetButton(source, actorType, classType, ctx);
        buttonGroup.getButtons().add(setSelectorSetButton);

        // Add add selector add button - ETL: t.buttons.add(s.equivalent("TransferObjectTableAddSelectorAddButton"))
        Button addSelectorAddButton = createPageAddSelectorAddButton(source, actorType, classType, ctx);
        buttonGroup.getButtons().add(addSelectorAddButton);

        // Note: Table operations buttons (bulk and non-bulk call operations) are NOT created here
        // because AccessTableTransformations.createPageActionButtonGroup already creates them
        // for access pages. Creating them here would cause duplicates.

        LOG.debug("TransferObjectTableButtonGroup: {}", buttonGroup.getName());
        return buttonGroup;
    }

    /**
     * Create page back button with BackActionDefinition.
     */
    private Button createPageBackButton(TransferObjectTable source, ActorType actorType,
            ClassType classType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String fqName = EsmVisualElementExtensions.fqName(source);

        Button button = UiFactory.eINSTANCE.createButton();
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableBackButton");
        button.setName(fqName + "::Back");
        button.setLabel("Back");
        button.setButtonStyle("text");

        // Create BackActionDefinition
        BackActionDefinition actionDef = UiFactory.eINSTANCE.createBackActionDefinition();
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableBackActionDefinition");
        actionDef.setName(fqName + "::Back");
        actionDef.setTargetType(classType);
        button.setActionDefinition(actionDef);

        return button;
    }

    /**
     * Create set selector set button with SetActionDefinition.
     */
    private Button createPageSetSelectorSetButton(TransferObjectTable source, ActorType actorType,
            ClassType classType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String fqName = EsmVisualElementExtensions.fqName(source);

        Button button = UiFactory.eINSTANCE.createButton();
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableSetSelectorSetButton");
        button.setName(fqName + "::SetSelector::Set");
        button.setLabel("Set");
        button.setButtonStyle("text");

        // Create SetActionDefinition
        SetActionDefinition actionDef = UiFactory.eINSTANCE.createSetActionDefinition();
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableSetSelectorSetActionDefinition");
        actionDef.setName(fqName + "::SetSelector::Set");
        actionDef.setTargetType(classType);
        button.setActionDefinition(actionDef);

        return button;
    }

    /**
     * Create add selector add button with AddActionDefinition.
     */
    private Button createPageAddSelectorAddButton(TransferObjectTable source, ActorType actorType,
            ClassType classType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String fqName = EsmVisualElementExtensions.fqName(source);

        Button button = UiFactory.eINSTANCE.createButton();
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableAddSelectorAddButton");
        button.setName(fqName + "::AddSelector::Add");
        button.setLabel("Add");
        button.setButtonStyle("text");

        // Create AddActionDefinition
        AddActionDefinition actionDef = UiFactory.eINSTANCE.createAddActionDefinition();
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableAddSelectorAddActionDefinition");
        actionDef.setName(fqName + "::AddSelector::Add");
        actionDef.setTargetType(classType);
        button.setActionDefinition(actionDef);

        return button;
    }

    /**
     * Create the row action button group for a Table.
     * ETL: TransferObjectTableRowButtonGroup rule
     */
    private ButtonGroup createRowActionButtonGroup(TransferObjectTable source, ActorType actorType,
            ClassType classType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        ButtonGroup buttonGroup = UiFactory.eINSTANCE.createButtonGroup();

        String fqName = EsmVisualElementExtensions.fqName(source);
        IdExtensions.setId(buttonGroup, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableRowButtonGroup");
        buttonGroup.setName(fqName + "::RowActions");
        buttonGroup.setLabel("Actions");

        // Add row view button - ETL: t.buttons.add(s.equivalent("TransferObjectTableRowViewButton"));
        Button rowViewButton = createRowViewButton(source, actorType, classType, ctx);
        buttonGroup.getButtons().add(rowViewButton);

        // Add row remove button - ETL: t.buttons.add(s.equivalent("TransferObjectTableRowRemoveButton"));
        Button rowRemoveButton = createRowRemoveButton(source, actorType, classType, ctx);
        buttonGroup.getButtons().add(rowRemoveButton);

        // Add row delete button - ETL: t.buttons.add(s.equivalent("TransferObjectTableRowDeleteButton"));
        Button rowDeleteButton = createRowDeleteButton(source, actorType, classType, ctx);
        buttonGroup.getButtons().add(rowDeleteButton);

        // Note: Row operations buttons (row call operations) are NOT created here
        // because AccessTableTransformations.createRowActionButtonGroup already creates them
        // for access pages. Creating them here would cause duplicates.

        LOG.debug("TransferObjectTableRowButtonGroup: {}", buttonGroup.getName());
        return buttonGroup;
    }

    /**
     * Create row view button with OpenPageActionDefinition.
     * ETL: TransferObjectTableRowViewButton
     */
    private Button createRowViewButton(TransferObjectTable source, ActorType actorType,
            ClassType classType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String fqName = EsmVisualElementExtensions.fqName(source);

        Button button = UiFactory.eINSTANCE.createButton();
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableRowViewButton");
        button.setName(fqName + "::Row::View");
        button.setLabel("View");
        button.setButtonStyle("text");

        // Create OpenPageActionDefinition - ETL: TransferObjectTableRowViewActionDefinition
        OpenPageActionDefinition actionDef = UiFactory.eINSTANCE.createOpenPageActionDefinition();
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableRowViewActionDefinition");
        actionDef.setName(fqName + "::Row::View");
        actionDef.setTargetType(classType);
        button.setActionDefinition(actionDef);

        LOG.debug("TransferObjectTableRowViewButton: {}", button.getName());
        return button;
    }

    /**
     * Create row remove button with RemoveActionDefinition.
     * ETL: TransferObjectTableRowRemoveButton
     */
    private Button createRowRemoveButton(TransferObjectTable source, ActorType actorType,
            ClassType classType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String fqName = EsmVisualElementExtensions.fqName(source);

        Button button = UiFactory.eINSTANCE.createButton();
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableRowRemoveButton");
        button.setName(fqName + "::Row::Remove");
        button.setLabel("Remove");
        button.setButtonStyle("text");

        // Create RemoveActionDefinition
        RemoveActionDefinition actionDef = UiFactory.eINSTANCE.createRemoveActionDefinition();
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableRowRemoveActionDefinition");
        actionDef.setName(fqName + "::Row::Remove");
        actionDef.setTargetType(classType);
        button.setActionDefinition(actionDef);

        LOG.debug("TransferObjectTableRowRemoveButton: {}", button.getName());
        return button;
    }

    /**
     * Create row delete button with RowDeleteActionDefinition.
     * ETL: TransferObjectTableRowDeleteButton
     */
    private Button createRowDeleteButton(TransferObjectTable source, ActorType actorType,
            ClassType classType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String fqName = EsmVisualElementExtensions.fqName(source);

        Button button = UiFactory.eINSTANCE.createButton();
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableRowDeleteButton");
        button.setName(fqName + "::Row::Delete");
        button.setLabel("Delete");
        button.setButtonStyle("text");

        // Create RowDeleteActionDefinition
        RowDeleteActionDefinition actionDef = UiFactory.eINSTANCE.createRowDeleteActionDefinition();
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableRowDeleteActionDefinition");
        actionDef.setName(fqName + "::Row::Delete");
        actionDef.setTargetType(classType);
        button.setActionDefinition(actionDef);

        LOG.debug("TransferObjectTableRowDeleteButton: {}", button.getName());
        return button;
    }

    /**
     * Create button for table operation (bulk or non-bulk).
     * ETL: OperationFormTableBulkCallOperationButton, OperationFormTableNonBulkCallOperationButton
     */
    private Button createTableOperationButton(hu.blackbelt.judo.meta.esm.ui.OperationForm operationForm,
            boolean isBulk, ActorType actorType, ClassType classType, String discriminatorId,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String fqName = EsmVisualElementExtensions.fqName(operationForm);
        String suffix = isBulk ? "Bulk" : "TableCall";

        Button button = UiFactory.eINSTANCE.createButton();
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(operationForm) + ")/OperationFormTable" + suffix + "CallOperationButton");
        button.setName(operationForm.getName());
        if (operationForm.getLabel() != null) {
            button.setLabel(operationForm.getLabel());
        }
        button.setButtonStyle("text");

        // Set tooltip
        if (operationForm.getTooltipText() != null && !operationForm.getTooltipText().isEmpty()) {
            button.setTooltipText(operationForm.getTooltipText());
        }

        // Set data element (operation type)
        hu.blackbelt.judo.meta.esm.operation.Operation op = getOperationFromForm(operationForm);
        if (op != null) {
            OperationType opType = mapOperationType(op, classType, actorType, ctx);
            button.setDataElement(opType);
        }

        // Create action definition
        if (isBulk) {
            BulkCallOperationActionDefinition actionDef = UiFactory.eINSTANCE.createBulkCallOperationActionDefinition();
            IdExtensions.setId(actionDef, discriminatorId + "/OperationFormTableBulkCallActionDefinition/" + operationForm.getName());
            actionDef.setName(fqName + "::Bulk");
            actionDef.setTargetType(classType);
            actionDef.setIsBulk(true);
            if (op != null) {
                OperationType opType = mapOperationType(op, classType, actorType, ctx);
                actionDef.setOperation(opType);
            }
            button.setActionDefinition(actionDef);
        } else {
            CallOperationActionDefinition actionDef = UiFactory.eINSTANCE.createCallOperationActionDefinition();
            IdExtensions.setId(actionDef, discriminatorId + "/OperationFormTableNonBulkCallActionDefinition/" + operationForm.getName());
            actionDef.setName(fqName + "::TableCall");
            actionDef.setTargetType(classType);
            if (op != null) {
                OperationType opType = mapOperationType(op, classType, actorType, ctx);
                actionDef.setOperation(opType);
            }
            button.setActionDefinition(actionDef);
        }

        LOG.debug("createTableOperationButton: {} (isBulk={})", button.getName(), isBulk);
        return button;
    }

    /**
     * Create button for row operation.
     * ETL: OperationFormTableRowCallButton
     */
    private Button createRowOperationButton(hu.blackbelt.judo.meta.esm.ui.OperationForm operationForm,
            ActorType actorType, ClassType classType, String discriminatorId,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // Must have a valid operation to create a button with actionDefinition
        hu.blackbelt.judo.meta.esm.operation.Operation op = getOperationFromForm(operationForm);
        if (op == null) {
            LOG.debug("createRowOperationButton: skipping {} - no operation member", operationForm.getName());
            return null;
        }

        String fqName = EsmVisualElementExtensions.fqName(operationForm);

        Button button = UiFactory.eINSTANCE.createButton();
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(operationForm) + ")/OperationFormTableRowCallButton");
        button.setName(operationForm.getName());
        if (operationForm.getLabel() != null) {
            button.setLabel(operationForm.getLabel());
        }
        button.setButtonStyle("text");

        // Set tooltip
        if (operationForm.getTooltipText() != null && !operationForm.getTooltipText().isEmpty()) {
            button.setTooltipText(operationForm.getTooltipText());
        }

        // Set data element (operation type)
        OperationType opType = mapOperationType(op, classType, actorType, ctx);
        button.setDataElement(opType);

        // Create action definition based on operation signature
        // For row operations with input, we create OpenOperationInputSelectorActionDefinition
        // For parameterless operations, we create ParameterlessCallOperationActionDefinition
        if (op.getInput() != null) {
            OpenOperationInputSelectorActionDefinition actionDef = UiFactory.eINSTANCE.createOpenOperationInputSelectorActionDefinition();
            IdExtensions.setId(actionDef, discriminatorId + "/OperationFormTableRowCallActionDefinition/" + operationForm.getName());
            actionDef.setName(fqName + "::OperationFormTableRowCallButton::Open::Selector");
            actionDef.setTargetType(classType);
            button.setActionDefinition(actionDef);
        } else {
            ParameterlessCallOperationActionDefinition actionDef = UiFactory.eINSTANCE.createParameterlessCallOperationActionDefinition();
            IdExtensions.setId(actionDef, discriminatorId + "/OperationFormTableRowCallActionDefinition/" + operationForm.getName());
            actionDef.setName(fqName + "::RowCall");
            actionDef.setTargetType(classType);
            actionDef.setOperation(opType);
            button.setActionDefinition(actionDef);
        }

        LOG.debug("createRowOperationButton: {}", button.getName());
        return button;
    }

    /**
     * Get Operation from OperationForm by following the operationReference.
     */
    private hu.blackbelt.judo.meta.esm.operation.Operation getOperationFromForm(
            hu.blackbelt.judo.meta.esm.ui.OperationForm operationForm) {
        if (operationForm.getOperationReference() != null) {
            return operationForm.getOperationReference().getMember();
        }
        return null;
    }

    /**
     * Map Operation to OperationType by looking it up in the ClassType.
     */
    private OperationType mapOperationType(hu.blackbelt.judo.meta.esm.operation.Operation op,
            ClassType classType, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (op == null) return null;

        // First try to find in classType's operations by name
        if (classType != null) {
            for (OperationType existingOp : classType.getOperations()) {
                if (op.getName().equals(existingOp.getName())) {
                    return existingOp;
                }
            }
        }

        // Fallback to ctx.equivalent
        try {
            return ctx.equivalent(op, OperationType.class);
        } catch (Exception e) {
            LOG.debug("Could not find OperationType equivalent for {}: {}", op.getName(), e.getMessage());
            return null;
        }
    }
}
