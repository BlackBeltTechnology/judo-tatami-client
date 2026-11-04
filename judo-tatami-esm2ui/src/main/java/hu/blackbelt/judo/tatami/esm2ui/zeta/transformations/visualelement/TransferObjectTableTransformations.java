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
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.DataColumn;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.TableOperation;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectTable;
import hu.blackbelt.judo.meta.ui.ActionDefinition;
import hu.blackbelt.judo.meta.ui.AddActionDefinition;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.BackActionDefinition;
import hu.blackbelt.judo.meta.ui.BulkCallOperationActionDefinition;
import hu.blackbelt.judo.meta.ui.BulkDeleteActionDefinition;
import hu.blackbelt.judo.meta.ui.BulkRemoveActionDefinition;
import hu.blackbelt.judo.meta.ui.Button;
import hu.blackbelt.judo.meta.ui.ClearActionDefinition;
import hu.blackbelt.judo.meta.ui.ButtonGroup;
import hu.blackbelt.judo.meta.ui.CallOperationActionDefinition;
import hu.blackbelt.judo.meta.ui.Column;
import hu.blackbelt.judo.meta.ui.CreateActionDefinition;
import hu.blackbelt.judo.meta.ui.DeleteActionDefinition;
import hu.blackbelt.judo.meta.ui.ExportActionDefinition;
import hu.blackbelt.judo.meta.ui.Filter;
import hu.blackbelt.judo.meta.ui.FilterActionDefinition;
import hu.blackbelt.judo.meta.ui.Frame;
import hu.blackbelt.judo.meta.ui.Icon;
import hu.blackbelt.judo.meta.ui.OpenOperationInputFormActionDefinition;
import hu.blackbelt.judo.meta.ui.OpenOperationInputSelectorActionDefinition;
import hu.blackbelt.judo.meta.ui.OpenPageActionDefinition;
import hu.blackbelt.judo.meta.ui.OpenSetSelectorActionDefinition;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.meta.ui.PageContainerType;
import hu.blackbelt.judo.meta.ui.ParameterlessCallOperationActionDefinition;
import hu.blackbelt.judo.meta.ui.RefreshActionDefinition;
import hu.blackbelt.judo.meta.ui.RemoveActionDefinition;
import hu.blackbelt.judo.meta.ui.RowDeleteActionDefinition;
import hu.blackbelt.judo.meta.ui.SetActionDefinition;
import hu.blackbelt.judo.meta.ui.UiFactory;
import hu.blackbelt.judo.meta.ui.data.AttributeType;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.OperationType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.TabularReferenceFieldActionUtils;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmActorTypeExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmClassExtensions;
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

            PageContainer target = ctx.createTarget(PageContainer.class, source, TRANSFER_OBJECT_TABLE_PAGE_CONTAINER);

            target.setName(fqName(source));
            target.setLabel(source.getLabel());
            target.setType(PageContainerType.TABLE);

            // Set data element
            ClassType classType = ctx.equivalent(owner, CLASS_TYPE);
            target.setDataElement(classType);

            // Set generateVisualPropertiesHook if defined
            if (source.isGenerateVisualPropertiesHook()) {
                target.setGenerateVisualPropertiesHook(true);
            }

            // Add children: ETL: t.children.add(s.equivalent("TransferObjectTableVisualElement"))
            hu.blackbelt.judo.meta.ui.Flex flex = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_VISUAL_ELEMENT);
            if (flex != null) {
                target.getChildren().add(flex);
            }

            // Add page action button group to PageContainer's actionButtonGroups
            // ETL: t.actionButtonGroups.add(s.equivalent("TransferObjectTableButtonGroup"))
            ButtonGroup pageActionButtonGroup = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_BUTTON_GROUP);
            if (pageActionButtonGroup != null) {
                target.getActionButtonGroups().add(pageActionButtonGroup);
            }

            // ETL: if (s.eContainer.isTableDefined()) { t.onInit = s.equivalent("TransferObjectTableTableRefreshActionDefinition") }
            if (owner != null && hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmClassExtensions.isTableDefined(owner)) {
                RefreshActionDefinition onInit = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_TABLE_REFRESH_ACTION_DEFINITION);
                if (onInit != null) {
                    target.setOnInit(onInit);
                }
            }

            // ETL: for (dataFeature in s.additionalMaskFeatures) { t.additionalMaskAttributes.add(...) }
            for (var dataFeatureRef : source.getAdditionalMaskFeatures()) {
                hu.blackbelt.judo.meta.esm.structure.DataMember dataMember = dataFeatureRef.getMember();
                if (dataMember != null) {
                    try {
                        AttributeType attrType = hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.ui.UiVisualElementExtensions
                                .mapAttributeType(dataMember, classType, ctx);
                        if (attrType != null) {
                            target.getAdditionalMaskAttributes().add(attrType);
                        }
                    } catch (Exception e) {
                        LOG.debug("Could not map additional mask attribute for PageContainer: {}", dataMember.getName());
                    }
                }
            }

            // ETL: t.annotations.addAll(s.getAnnotations())
            source.getAppliedAnnotations().forEach(annotation -> {
                hu.blackbelt.judo.meta.ui.data.Annotation uiAnnotation = ctx.equivalent(annotation, ANNOTATION);
                if (uiAnnotation != null) {
                    target.getAnnotations().add(uiAnnotation);
                }
            });

            // Add to application
            Application application = ctx.equivalent(actorType, APPLICATION);
            if (application != null) {
                application.getPageContainers().add(target);
            }

            LOG.debug("TransferObjectTablePageContainer: {}", target.getName());
            return target;
        };
    }

    // ==================== Frame ====================

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_FRAME,
        description = "Transform ESM TransferObjectTable to UI Frame"
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, Frame> transferObjectTableFrame() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Frame target = ctx.createTarget(Frame.class, source, TRANSFER_OBJECT_TABLE_FRAME);


            LOG.debug("TransferObjectTableFrame created for: {}", source.getName());
            return target;
        };
    }

    // ==================== Visual Element (Flex) ====================

    /**
     * TransferObjectTableVisualElement - creates Flex container for PageContainer children.
     * ETL: lazy rule TransferObjectTableVisualElement creates Flex with VERTICAL direction.
     */
    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_VISUAL_ELEMENT,
        description = "Transform TransferObjectTable to Flex VisualElement"
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, hu.blackbelt.judo.meta.ui.Flex> transferObjectTableVisualElement() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            TransferObjectType owner = getOwner(source);
            Integer applicationColumns = ctx.getAttribute("applicationColumns");
            if (applicationColumns == null) {
                applicationColumns = 12;
            }

            hu.blackbelt.judo.meta.ui.Flex target = ctx.createTarget(hu.blackbelt.judo.meta.ui.Flex.class, source, TRANSFER_OBJECT_TABLE_VISUAL_ELEMENT);

            target.setName(source.getName());
            target.setDirection(hu.blackbelt.judo.meta.ui.Axis.VERTICAL);
            target.setMainAxisAlignment(hu.blackbelt.judo.meta.ui.MainAxisAlignment.START);
            target.setCrossAxisAlignment(hu.blackbelt.judo.meta.ui.CrossAxisAlignment.STRETCH);
            target.setCol(applicationColumns.doubleValue());

            // ETL: if (s.eContainer.isTableDefined()) { t.children.add(s.equivalent("TransferObjectTableTable")) }
            if (owner != null && hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmClassExtensions.isTableDefined(owner)) {
                hu.blackbelt.judo.meta.ui.Table table = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_TABLE);
                if (table != null) {
                    target.getChildren().add(table);
                }
            }

            // ETL: if (s.getTableRepresentation() != UI!ui::TableRepresentation#CARD) { t.frame = s.equivalent("TransferObjectTableFrame") }
            hu.blackbelt.judo.meta.ui.TableRepresentation tableRep = EsmVisualElementExtensions.getTableRepresentation(source);
            if (tableRep != hu.blackbelt.judo.meta.ui.TableRepresentation.CARD) {
                Frame frame = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_FRAME);
                if (frame != null) {
                    target.setFrame(frame);
                }
            }

            LOG.debug("TransferObjectTableVisualElement: {}", target.getName());
            return target;
        };
    }

    // ==================== Table ====================

    /**
     * TransferObjectTableTable - creates Table for the page container.
     * ETL: lazy rule TransferObjectTableTable extends TabularTable.
     */
    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_TABLE,
        description = "Transform TransferObjectTable to Table"
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, hu.blackbelt.judo.meta.ui.Table> transferObjectTableTable() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            TransferObjectType owner = getOwner(source);
            Integer applicationColumns = ctx.getAttribute("applicationColumns");
            if (applicationColumns == null) {
                applicationColumns = 12;
            }

            hu.blackbelt.judo.meta.ui.Table target = ctx.createTarget(hu.blackbelt.judo.meta.ui.Table.class, source, TRANSFER_OBJECT_TABLE_TABLE);

            // From TabularTable (abstract parent):
            target.setCol(applicationColumns.doubleValue());
            target.setLabel(source.getLabel());
            target.setSourceId(EsmVisualElementExtensions.getID(source));
            target.setRow(12.0);

            // Create icon for labeled element (from TabularTable abstract parent)
            if (source.getIconName() != null && !source.getIconName().isEmpty()) {
                Icon icon = ctx.createTarget(Icon.class,
                    actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/Icon");
                icon.setIconName(source.getIconName());
                if (source.getName() != null) {
                    icon.setName(source.getName() + "::Icon");
                }
                target.setIcon(icon);
            }

            // ETL: t.showTotalCount = s.countRows (from TabularTable)
            target.setShowTotalCount(source.isCountRows());

            // ETL: if (s.checkboxSelection.isDefined()) t.checkboxSelection = s.getCheckboxSelection() (from TabularTable)
            if (source.eIsSet(source.eClass().getEStructuralFeature("checkboxSelection"))) {
                target.setCheckboxSelection(EsmVisualElementExtensions.getCheckboxSelection(source));
            }

            // From TransferObjectTableTable:
            target.setName(source.getName());

            ClassType classType = ctx.equivalent(owner, CLASS_TYPE);
            target.setDataElement(classType);

            // Row action button group
            ButtonGroup rowButtonGroup = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_ROW_BUTTON_GROUP);
            if (rowButtonGroup != null) {
                target.setRowActionButtonGroup(rowButtonGroup);
            }

            // Table action button group
            ButtonGroup tableButtonGroup = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_TABLE_BUTTON_GROUP);
            if (tableButtonGroup != null) {
                target.setTableActionButtonGroup(tableButtonGroup);
            }

            target.setIsInlineEditable(source.isIsInlineEditable());
            hu.blackbelt.judo.meta.ui.TableRepresentation tableRep = EsmVisualElementExtensions.getTableRepresentation(source);
            target.setRepresentationComponent(tableRep);

            // Columns
            String tableId = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableTable";
            for (hu.blackbelt.judo.meta.esm.ui.Column column : source.getColumns()) {
                if (!hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmColumnExtensions.isQueryComponent(column)) {
                    // ETL: column.toUiColumn(id) — TableColumn or TableRelationColumn
                    hu.blackbelt.judo.meta.ui.Column uiCol = hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmColumnExtensions.toUiColumn(column, tableId, ctx);
                    if (uiCol != null) {
                        target.getColumns().add(uiCol);
                        // Add filter if filterable
                        if (uiCol.getAttributeType() != null && uiCol.getAttributeType().isIsFilterable()
                                && !EsmTabularExtensions.userDefinedFilters(source)) {
                            Filter filter = ctx.equivalentDiscriminated(column, Filter.class, "TableColumnFilter", tableId);
                            if (filter != null) {
                                target.getFilters().add(filter);
                            }
                        }
                    }
                }
            }

            // User-defined filters
            for (hu.blackbelt.judo.meta.esm.ui.Filter esmFilter : source.getFilters()) {
                Filter filter = ctx.equivalentDiscriminated(esmFilter, Filter.class, "TabularFilter", tableId);
                if (filter != null) {
                    target.getFilters().add(filter);
                }
            }

            // selectorRowsPerPage
            if (source.getSelectorRowsPerPage() != null) {
                target.setSelectorRowsPerPage(source.getSelectorRowsPerPage());
            } else if (source.getRowsPerPage() != null) {
                target.setSelectorRowsPerPage(source.getRowsPerPage());
            }

            // rowsPerPage (from TabularTable)
            if (source.getRowsPerPage() != null) {
                target.setRowsPerPage(source.getRowsPerPage());
            }

            // actionColumnWidth
            if (source.getActionColumnWidth() != null) {
                target.setActionColumnWidth(source.getActionColumnWidth());
            }

            // crudOperationsDisplayed
            if (source.getCrudOperationsDisplayed() != null) {
                target.setCrudOperationsDisplayed(source.getCrudOperationsDisplayed());
            }

            // transferOperationsDisplayed
            if (source.getTransferOperationsDisplayed() != null) {
                target.setTransferOperationsDisplayed(source.getTransferOperationsDisplayed());
            }

            // ETL: t.annotations.addAll(s.getAnnotations()) (from TransferObjectTableTable rule)
            source.getAppliedAnnotations().forEach(annotation -> {
                hu.blackbelt.judo.meta.ui.data.Annotation uiAnnotation = ctx.equivalent(annotation, ANNOTATION);
                if (uiAnnotation != null) {
                    target.getAnnotations().add(uiAnnotation);
                }
            });

            // ETL: TabularTable abstract: for (dataFeature in s.additionalMaskFeatures) { t.additionalMaskAttributes.add(...) }
            for (var dataFeatureRef : source.getAdditionalMaskFeatures()) {
                hu.blackbelt.judo.meta.esm.structure.DataMember dataMember = dataFeatureRef.getMember();
                if (dataMember != null) {
                    try {
                        AttributeType attrType = hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.ui.UiVisualElementExtensions
                                .mapAttributeType(dataMember, classType, ctx);
                        if (attrType != null) {
                            target.getAdditionalMaskAttributes().add(attrType);
                        }
                    } catch (Exception e) {
                        LOG.debug("Could not map additional mask attribute for Table: {}", dataMember.getName());
                    }
                }
            }

            LOG.debug("TransferObjectTableTable: {}", target.getName());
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
    public TransformFunction<TransferObjectTable, BackActionDefinition> transferObjectTableBackActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            TransferObjectType owner = getOwner(source);

            BackActionDefinition target = ctx.createTarget(BackActionDefinition.class, source, TRANSFER_OBJECT_TABLE_BACK_ACTION_DEFINITION);

            target.setName(fqName(source) + "::Back");
            target.setSourceId(EsmVisualElementExtensions.getID(source));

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
    public TransformFunction<TransferObjectTable, FilterActionDefinition> transferObjectTableTableFilterActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            TransferObjectType owner = getOwner(source);
            
            FilterActionDefinition target = ctx.createTarget(FilterActionDefinition.class, source, TRANSFER_OBJECT_TABLE_TABLE_FILTER_ACTION_DEFINITION);

            target.setName(fqName(source) + "::Table::Filter");
            target.setSourceId(EsmVisualElementExtensions.getID(source));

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
    public TransformFunction<TransferObjectTable, RefreshActionDefinition> transferObjectTableTableRefreshActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            TransferObjectType owner = getOwner(source);
            
            RefreshActionDefinition target = ctx.createTarget(RefreshActionDefinition.class, source, TRANSFER_OBJECT_TABLE_TABLE_REFRESH_ACTION_DEFINITION);

            target.setName(fqName(source) + "::Table::Refresh");
            target.setSourceId(EsmVisualElementExtensions.getID(source));

            LOG.debug("TransferObjectTableTableRefreshActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Create Open Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_CREATE_OPEN_ACTION_DEFINITION,
        description = "Transform TransferObjectTable to OpenCreateFormActionDefinition",
        targetTypes = hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition.class
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition> transferObjectTableCreateOpenActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            TransferObjectType owner = getOwner(source);

            hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition target = ctx.createTarget(hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition.class, source, TRANSFER_OBJECT_TABLE_CREATE_OPEN_ACTION_DEFINITION);

            target.setName(fqName(source) + "::Create::Open");
            target.setSourceId(EsmVisualElementExtensions.getID(source));

            // ETL: t.formFor = s.eContainer.form.equivalent("TransferObjectFormCreateActionDefinition")
            if (owner != null && owner.getForm() != null) {
                CreateActionDefinition formFor = ctx.equivalent(owner.getForm(), TRANSFER_OBJECT_FORM_CREATE_ACTION_DEFINITION);
                if (formFor != null) {
                    target.setFormFor(formFor);
                }
            }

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
    public TransformFunction<TransferObjectTable, OpenPageActionDefinition> transferObjectTableRowViewActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            TransferObjectType owner = getOwner(source);
            
            ClassType classType = ctx.equivalent(owner, CLASS_TYPE);

            OpenPageActionDefinition target = ctx.createTarget(OpenPageActionDefinition.class, source, TRANSFER_OBJECT_TABLE_ROW_VIEW_ACTION_DEFINITION);

            target.setName(fqName(source) + "::View");
            target.setSourceId(EsmVisualElementExtensions.getID(source));
            target.setTargetType(classType);

            LOG.debug("TransferObjectTableRowViewActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Row Delete Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_ROW_DELETE_ACTION_DEFINITION,
        description = "Transform TransferObjectTable to RowDeleteActionDefinition",
        targetTypes = RowDeleteActionDefinition.class
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, RowDeleteActionDefinition> transferObjectTableRowDeleteActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            TransferObjectType owner = getOwner(source);
            ClassType classType = ctx.equivalent(owner, CLASS_TYPE);

            RowDeleteActionDefinition target = ctx.createTarget(RowDeleteActionDefinition.class, source, TRANSFER_OBJECT_TABLE_ROW_DELETE_ACTION_DEFINITION);

            target.setName(fqName(source) + "::Delete");
            target.setSourceId(EsmVisualElementExtensions.getID(source));
            target.setTargetType(classType);

            LOG.debug("TransferObjectTableRowDeleteActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Row Remove Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_ROW_REMOVE_ACTION_DEFINITION,
        description = "Transform TransferObjectTable to RemoveActionDefinition",
        targetTypes = RemoveActionDefinition.class
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, RemoveActionDefinition> transferObjectTableRowRemoveActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            TransferObjectType owner = getOwner(source);
            ClassType classType = ctx.equivalent(owner, CLASS_TYPE);

            RemoveActionDefinition target = ctx.createTarget(RemoveActionDefinition.class, source, TRANSFER_OBJECT_TABLE_ROW_REMOVE_ACTION_DEFINITION);

            target.setName(fqName(source) + "::Remove");
            target.setSourceId(EsmVisualElementExtensions.getID(source));
            target.setTargetType(classType);

            LOG.debug("TransferObjectTableRowRemoveActionDefinition: {}", target.getName());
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
    public TransformFunction<TransferObjectTable, BulkDeleteActionDefinition> transferObjectTableBulkDeleteActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            TransferObjectType owner = getOwner(source);
            ClassType classType = ctx.equivalent(owner, CLASS_TYPE);

            BulkDeleteActionDefinition target = ctx.createTarget(BulkDeleteActionDefinition.class, source, TRANSFER_OBJECT_TABLE_BULK_DELETE_ACTION_DEFINITION);

            target.setName(fqName(source) + "::BulkDelete");
            target.setSourceId(EsmVisualElementExtensions.getID(source));
            target.setIsBulk(true);
            target.setTargetType(classType);

            LOG.debug("TransferObjectTableBulkDeleteActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Bulk Remove Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_BULK_REMOVE_ACTION_DEFINITION,
        description = "Transform TransferObjectTable to BulkRemoveActionDefinition",
        targetTypes = BulkRemoveActionDefinition.class
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, BulkRemoveActionDefinition> transferObjectTableBulkRemoveActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            TransferObjectType owner = getOwner(source);
            ClassType classType = ctx.equivalent(owner, CLASS_TYPE);

            BulkRemoveActionDefinition target = ctx.createTarget(BulkRemoveActionDefinition.class, source, TRANSFER_OBJECT_TABLE_BULK_REMOVE_ACTION_DEFINITION);

            target.setName(fqName(source) + "::BulkRemove");
            target.setSourceId(EsmVisualElementExtensions.getID(source));
            target.setIsBulk(true);
            target.setTargetType(classType);

            LOG.debug("TransferObjectTableBulkRemoveActionDefinition: {}", target.getName());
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
    public TransformFunction<TransferObjectTable, ExportActionDefinition> transferObjectTableExportActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            TransferObjectType owner = getOwner(source);

            ExportActionDefinition target = ctx.createTarget(ExportActionDefinition.class, source, TRANSFER_OBJECT_TABLE_EXPORT_ACTION_DEFINITION);

            target.setName(fqName(source) + "::Export");
            target.setSourceId(EsmVisualElementExtensions.getID(source));

            LOG.debug("TransferObjectTableExportActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Set Selector Set Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_SET_SELECTOR_SET_ACTION_DEFINITION,
        description = "Transform TransferObjectTable to SetActionDefinition",
        targetTypes = SetActionDefinition.class
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, SetActionDefinition> transferObjectTableSetSelectorSetActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            TransferObjectType owner = getOwner(source);
            ClassType classType = ctx.equivalent(owner, CLASS_TYPE);

            SetActionDefinition target = ctx.createTarget(SetActionDefinition.class, source, TRANSFER_OBJECT_TABLE_SET_SELECTOR_SET_ACTION_DEFINITION);

            target.setName(fqName(source) + "::Set");
            target.setSourceId(EsmVisualElementExtensions.getID(source));
            target.setTargetType(classType);

            LOG.debug("TransferObjectTableSetSelectorSetActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Add Selector Add Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_ADD_SELECTOR_ADD_ACTION_DEFINITION,
        description = "Transform TransferObjectTable to AddActionDefinition",
        targetTypes = AddActionDefinition.class
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, AddActionDefinition> transferObjectTableAddSelectorAddActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            TransferObjectType owner = getOwner(source);
            ClassType classType = ctx.equivalent(owner, CLASS_TYPE);

            AddActionDefinition target = ctx.createTarget(AddActionDefinition.class, source, TRANSFER_OBJECT_TABLE_ADD_SELECTOR_ADD_ACTION_DEFINITION);

            target.setName(fqName(source) + "::Add");
            target.setSourceId(EsmVisualElementExtensions.getID(source));
            target.setTargetType(classType);

            LOG.debug("TransferObjectTableAddSelectorAddActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Clear Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_CLEAR_ACTION_DEFINITION,
        description = "Transform TransferObjectTable to ClearActionDefinition",
        targetTypes = ClearActionDefinition.class
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, ClearActionDefinition> transferObjectTableClearActionDefinition() {
        return (source, ctx) -> {
            ClearActionDefinition target = ctx.createTarget(ClearActionDefinition.class, source, TRANSFER_OBJECT_TABLE_CLEAR_ACTION_DEFINITION);

            target.setName(fqName(source) + "::Clear");
            target.setSourceId(EsmVisualElementExtensions.getID(source));

            LOG.debug("TransferObjectTableClearActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Inline Create Row Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_INLINE_CREATE_ROW_ACTION_DEFINITION,
        description = "Transform TransferObjectTable to InlineCreateRowActionDefinition",
        targetTypes = hu.blackbelt.judo.meta.ui.InlineCreateRowActionDefinition.class
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, hu.blackbelt.judo.meta.ui.InlineCreateRowActionDefinition> transferObjectTableInlineCreateRowActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            TransferObjectType owner = getOwner(source);
            ClassType classType = ctx.equivalent(owner, CLASS_TYPE);

            hu.blackbelt.judo.meta.ui.InlineCreateRowActionDefinition target = ctx.createTarget(hu.blackbelt.judo.meta.ui.InlineCreateRowActionDefinition.class, source, TRANSFER_OBJECT_TABLE_INLINE_CREATE_ROW_ACTION_DEFINITION);

            target.setName(fqName(source) + "::Inline::Create::Row");
            target.setSourceId(EsmVisualElementExtensions.getID(source));
            target.setTargetType(classType);

            LOG.debug("TransferObjectTableInlineCreateRowActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Add Selector Open Page Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_ADD_SELECTOR_OPEN_PAGE_ACTION_DEFINITION,
        description = "Transform TransferObjectTable to OpenAddSelectorActionDefinition for AddSelector",
        targetTypes = hu.blackbelt.judo.meta.ui.OpenAddSelectorActionDefinition.class
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, hu.blackbelt.judo.meta.ui.OpenAddSelectorActionDefinition> transferObjectTableAddSelectorOpenPageActionDefinition() {
        return (source, ctx) -> {
            LOG.debug("TransferObjectTableAddSelectorOpenPageActionDefinition: INVOKED for source: {} (class: {})",
                source.getName(), source.getClass().getName());
            ActorType actorType = ctx.getAttribute("actorType");
            TransferObjectType owner = getOwner(source);
            LOG.debug("TransferObjectTableAddSelectorOpenPageActionDefinition: owner={} actorType={}",
                owner != null ? owner.getName() : "null", actorType != null ? actorType.getName() : "null");
            ClassType classType = ctx.equivalent(owner, CLASS_TYPE);

            hu.blackbelt.judo.meta.ui.OpenAddSelectorActionDefinition target = ctx.createTarget(hu.blackbelt.judo.meta.ui.OpenAddSelectorActionDefinition.class, source, TRANSFER_OBJECT_TABLE_ADD_SELECTOR_OPEN_PAGE_ACTION_DEFINITION);

            target.setName(fqName(source) + "::Add::Open::Selector");
            target.setSourceId(EsmVisualElementExtensions.getID(source));

            // ETL: t.selectorFor = s.eContainer.form.equivalent("TransferObjectTableAddSelectorAddActionDefinition")
            // In ETL, s.eContainer.form navigates to TransferObjectForm, but the rule transforms TransferObjectTable.
            // Since TransferObjectForm was never the source for this rule, ETL's equivalent() returns null.
            // So selectorFor is intentionally left null here.

            LOG.debug("TransferObjectTableAddSelectorOpenPageActionDefinition: CREATED {}", target.getName());
            return target;
        };
    }

    // ==================== Set Selector Open Page Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_SET_SELECTOR_OPEN_PAGE_ACTION_DEFINITION,
        description = "Transform TransferObjectTable to OpenSetSelectorActionDefinition for SetSelector",
        targetTypes = OpenSetSelectorActionDefinition.class
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, OpenSetSelectorActionDefinition> transferObjectTableSetSelectorOpenPageActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            TransferObjectType owner = getOwner(source);
            ClassType classType = ctx.equivalent(owner, CLASS_TYPE);

            OpenSetSelectorActionDefinition target = ctx.createTarget(OpenSetSelectorActionDefinition.class, source, TRANSFER_OBJECT_TABLE_SET_SELECTOR_OPEN_PAGE_ACTION_DEFINITION);

            target.setName(fqName(source) + "::Set::Open::Selector");
            target.setSourceId(EsmVisualElementExtensions.getID(source));

            // ETL: t.selectorFor = s.eContainer.form.equivalent("TransferObjectTableSetSelectorSetActionDefinition")
            // Same as Add: ETL navigates to TransferObjectForm but rule transforms TransferObjectTable.
            // ETL equivalent() returns null, so selectorFor is intentionally left null.

            LOG.debug("TransferObjectTableSetSelectorOpenPageActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Add Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_ADD_ACTION_DEFINITION,
        description = "Transform TransferObjectTable to AddActionDefinition",
        targetTypes = AddActionDefinition.class
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, AddActionDefinition> transferObjectTableAddActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            TransferObjectType owner = getOwner(source);
            ClassType classType = ctx.equivalent(owner, CLASS_TYPE);

            AddActionDefinition target = ctx.createTarget(AddActionDefinition.class, source, TRANSFER_OBJECT_TABLE_ADD_ACTION_DEFINITION);

            target.setName(fqName(source) + "::Add");
            target.setSourceId(EsmVisualElementExtensions.getID(source));
            target.setTargetType(classType);

            LOG.debug("TransferObjectTableAddActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Icon Rules ====================

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_BACK_BUTTON_ICON,
        description = "Transform TransferObjectTable to Icon for Back button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, Icon> transferObjectTableBackButtonIcon() {
        return (source, ctx) -> {
            Icon target = ctx.createTarget(Icon.class, source, TRANSFER_OBJECT_TABLE_BACK_BUTTON_ICON);
            target.setIconName("arrow-left");
            target.setName(source.getName() + "::Icon");
            LOG.debug("TransferObjectTableBackButtonIcon: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_SET_SELECTOR_SET_BUTTON_ICON,
        description = "Transform TransferObjectTable to Icon for SetSelectorSet button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, Icon> transferObjectTableSetSelectorSetButtonIcon() {
        return (source, ctx) -> {
            Icon target = ctx.createTarget(Icon.class, source, TRANSFER_OBJECT_TABLE_SET_SELECTOR_SET_BUTTON_ICON);
            target.setIconName("attachment-plus");
            target.setName(source.getName() + "::Icon");
            LOG.debug("TransferObjectTableSetSelectorSetButtonIcon: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_ADD_SELECTOR_ADD_BUTTON_ICON,
        description = "Transform TransferObjectTable to Icon for AddSelectorAdd button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, Icon> transferObjectTableAddSelectorAddButtonIcon() {
        return (source, ctx) -> {
            Icon target = ctx.createTarget(Icon.class, source, TRANSFER_OBJECT_TABLE_ADD_SELECTOR_ADD_BUTTON_ICON);
            target.setIconName("attachment-plus");
            target.setName(source.getName() + "::Icon");
            LOG.debug("TransferObjectTableAddSelectorAddButtonIcon: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_TABLE_FILTER_BUTTON_ICON,
        description = "Transform TransferObjectTable to Icon for TableFilter button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, Icon> transferObjectTableTableFilterButtonIcon() {
        return (source, ctx) -> {
            Icon target = ctx.createTarget(Icon.class, source, TRANSFER_OBJECT_TABLE_TABLE_FILTER_BUTTON_ICON);
            target.setIconName("filter");
            target.setName(source.getName() + "::Icon");
            LOG.debug("TransferObjectTableTableFilterButtonIcon: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_TABLE_REFRESH_BUTTON_ICON,
        description = "Transform TransferObjectTable to Icon for TableRefresh button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, Icon> transferObjectTableTableRefreshButtonIcon() {
        return (source, ctx) -> {
            Icon target = ctx.createTarget(Icon.class, source, TRANSFER_OBJECT_TABLE_TABLE_REFRESH_BUTTON_ICON);
            target.setIconName("refresh");
            target.setName(source.getName() + "::Icon");
            LOG.debug("TransferObjectTableTableRefreshButtonIcon: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_EXPORT_BUTTON_ICON,
        description = "Transform TransferObjectTable to Icon for Export button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, Icon> transferObjectTableExportButtonIcon() {
        return (source, ctx) -> {
            Icon target = ctx.createTarget(Icon.class, source, TRANSFER_OBJECT_TABLE_EXPORT_BUTTON_ICON);
            target.setIconName("file-export-outline");
            target.setName(source.getName() + "::Icon");
            LOG.debug("TransferObjectTableExportButtonIcon: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_CREATE_BUTTON_ICON,
        description = "Transform TransferObjectTable to Icon for Create button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, Icon> transferObjectTableCreateButtonIcon() {
        return (source, ctx) -> {
            Icon target = ctx.createTarget(Icon.class, source, TRANSFER_OBJECT_TABLE_CREATE_BUTTON_ICON);
            // ETL: t.iconName = s.getCreateButtonIconName()
            target.setIconName(EsmVisualElementExtensions.getCreateButtonIconName(source));
            target.setName(source.getName() + "::Icon");
            LOG.debug("TransferObjectTableCreateButtonIcon: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_INLINE_CREATE_BUTTON_ICON,
        description = "Transform TransferObjectTable to Icon for InlineCreate button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, Icon> transferObjectTableInlineCreateButtonIcon() {
        return (source, ctx) -> {
            Icon target = ctx.createTarget(Icon.class, source, TRANSFER_OBJECT_TABLE_INLINE_CREATE_BUTTON_ICON);
            // ETL: t.iconName = s.getCreateButtonIconName()
            target.setIconName(EsmVisualElementExtensions.getCreateButtonIconName(source));
            target.setName(source.getName() + "::Icon");
            LOG.debug("TransferObjectTableInlineCreateButtonIcon: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_ADD_SELECTOR_BUTTON_ICON,
        description = "Transform TransferObjectTable to Icon for AddSelector button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, Icon> transferObjectTableAddSelectorButtonIcon() {
        return (source, ctx) -> {
            Icon target = ctx.createTarget(Icon.class, source, TRANSFER_OBJECT_TABLE_ADD_SELECTOR_BUTTON_ICON);
            target.setIconName("attachment-plus");
            target.setName(source.getName() + "::Icon");
            LOG.debug("TransferObjectTableAddSelectorButtonIcon: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_SET_SELECTOR_BUTTON_ICON,
        description = "Transform TransferObjectTable to Icon for SetSelector button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, Icon> transferObjectTableSetSelectorButtonIcon() {
        return (source, ctx) -> {
            Icon target = ctx.createTarget(Icon.class, source, TRANSFER_OBJECT_TABLE_SET_SELECTOR_BUTTON_ICON);
            target.setIconName("attachment-plus");
            target.setName(source.getName() + "::Icon");
            LOG.debug("TransferObjectTableSetSelectorButtonIcon: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_ADD_BUTTON_ICON,
        description = "Transform TransferObjectTable to Icon for Add button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, Icon> transferObjectTableAddButtonIcon() {
        return (source, ctx) -> {
            Icon target = ctx.createTarget(Icon.class, source, TRANSFER_OBJECT_TABLE_ADD_BUTTON_ICON);
            target.setIconName("attachment-plus");
            target.setName(source.getName() + "::Icon");
            LOG.debug("TransferObjectTableAddButtonIcon: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_CLEAR_BUTTON_ICON,
        description = "Transform TransferObjectTable to Icon for Clear button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, Icon> transferObjectTableClearButtonIcon() {
        return (source, ctx) -> {
            Icon target = ctx.createTarget(Icon.class, source, TRANSFER_OBJECT_TABLE_CLEAR_BUTTON_ICON);
            target.setIconName("link_off");
            target.setName(source.getName() + "::Icon");
            LOG.debug("TransferObjectTableClearButtonIcon: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_BULK_REMOVE_BUTTON_ICON,
        description = "Transform TransferObjectTable to Icon for BulkRemove button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, Icon> transferObjectTableBulkRemoveButtonIcon() {
        return (source, ctx) -> {
            Icon target = ctx.createTarget(Icon.class, source, TRANSFER_OBJECT_TABLE_BULK_REMOVE_BUTTON_ICON);
            target.setIconName("link_off");
            target.setName(source.getName() + "::Icon");
            LOG.debug("TransferObjectTableBulkRemoveButtonIcon: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_BULK_DELETE_BUTTON_ICON,
        description = "Transform TransferObjectTable to Icon for BulkDelete button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, Icon> transferObjectTableBulkDeleteButtonIcon() {
        return (source, ctx) -> {
            Icon target = ctx.createTarget(Icon.class, source, TRANSFER_OBJECT_TABLE_BULK_DELETE_BUTTON_ICON);
            target.setIconName("delete_forever");
            target.setName(source.getName() + "::Icon");
            LOG.debug("TransferObjectTableBulkDeleteButtonIcon: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_ROW_VIEW_BUTTON_ICON,
        description = "Transform TransferObjectTable to Icon for RowView button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, Icon> transferObjectTableRowViewButtonIcon() {
        return (source, ctx) -> {
            Icon target = ctx.createTarget(Icon.class, source, TRANSFER_OBJECT_TABLE_ROW_VIEW_BUTTON_ICON);
            target.setIconName("visibility");
            target.setName(source.getName() + "::Icon");
            LOG.debug("TransferObjectTableRowViewButtonIcon: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_ROW_DELETE_BUTTON_ICON,
        description = "Transform TransferObjectTable to Icon for RowDelete button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, Icon> transferObjectTableRowDeleteButtonIcon() {
        return (source, ctx) -> {
            Icon target = ctx.createTarget(Icon.class, source, TRANSFER_OBJECT_TABLE_ROW_DELETE_BUTTON_ICON);
            target.setIconName("delete_forever");
            target.setName(source.getName() + "::Icon");
            LOG.debug("TransferObjectTableRowDeleteButtonIcon: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_ROW_REMOVE_BUTTON_ICON,
        description = "Transform TransferObjectTable to Icon for RowRemove button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, Icon> transferObjectTableRowRemoveButtonIcon() {
        return (source, ctx) -> {
            Icon target = ctx.createTarget(Icon.class, source, TRANSFER_OBJECT_TABLE_ROW_REMOVE_BUTTON_ICON);
            target.setIconName("link_off");
            target.setName(source.getName() + "::Icon");
            LOG.debug("TransferObjectTableRowRemoveButtonIcon: {}", target.getName());
            return target;
        };
    }

    // ==================== Button Rules ====================

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_BACK_BUTTON,
        description = "Transform TransferObjectTable to Back Button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, Button> transferObjectTableBackButton() {
        return (source, ctx) -> {
            Button target = ctx.createTarget(Button.class, source, TRANSFER_OBJECT_TABLE_BACK_BUTTON);

            target.setName(fqName(source) + "::Back");
            target.setLabel("Back");
            target.setButtonStyle("text");

            // ETL: t.icon = s.equivalent("TransferObjectTableBackButtonIcon")
            Icon icon = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_BACK_BUTTON_ICON);
            target.setIcon(icon);

            // ETL: t.actionDefinition = s.equivalent("TransferObjectTableBackActionDefinition")
            BackActionDefinition actionDef = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_BACK_ACTION_DEFINITION);
            target.setActionDefinition(actionDef);

            // ETL: AbstractVisualElement: t.annotations.addAll(s.getAnnotations())
            addSourceAnnotations(target, source, ctx);
            LOG.debug("TransferObjectTableBackButton: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_SET_SELECTOR_SET_BUTTON,
        description = "Transform TransferObjectTable to SetSelectorSet Button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, Button> transferObjectTableSetSelectorSetButton() {
        return (source, ctx) -> {
            Button target = ctx.createTarget(Button.class, source, TRANSFER_OBJECT_TABLE_SET_SELECTOR_SET_BUTTON);

            target.setName(fqName(source) + "::Set");
            target.setLabel("Set");
            target.setButtonStyle("contained");

            // ETL: t.icon = s.equivalent("TransferObjectTableSetSelectorSetButtonIcon")
            Icon icon = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_SET_SELECTOR_SET_BUTTON_ICON);
            target.setIcon(icon);

            // ETL: t.actionDefinition = s.equivalent("TransferObjectTableSetSelectorSetActionDefinition")
            SetActionDefinition actionDef = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_SET_SELECTOR_SET_ACTION_DEFINITION);
            target.setActionDefinition(actionDef);

            addSourceAnnotations(target, source, ctx);
            LOG.debug("TransferObjectTableSetSelectorSetButton: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_ADD_SELECTOR_ADD_BUTTON,
        description = "Transform TransferObjectTable to AddSelectorAdd Button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, Button> transferObjectTableAddSelectorAddButton() {
        return (source, ctx) -> {
            Button target = ctx.createTarget(Button.class, source, TRANSFER_OBJECT_TABLE_ADD_SELECTOR_ADD_BUTTON);

            target.setName(fqName(source) + "::Add");
            target.setLabel("Add");
            target.setButtonStyle("contained");

            // ETL: t.icon = s.equivalent("TransferObjectTableAddSelectorAddButtonIcon")
            Icon icon = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_ADD_SELECTOR_ADD_BUTTON_ICON);
            target.setIcon(icon);

            // ETL: t.actionDefinition = s.equivalent("TransferObjectTableAddSelectorAddActionDefinition")
            AddActionDefinition actionDef = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_ADD_SELECTOR_ADD_ACTION_DEFINITION);
            target.setActionDefinition(actionDef);

            addSourceAnnotations(target, source, ctx);
            LOG.debug("TransferObjectTableAddSelectorAddButton: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_TABLE_FILTER_BUTTON,
        description = "Transform TransferObjectTable to TableFilter Button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, Button> transferObjectTableTableFilterButton() {
        return (source, ctx) -> {
            Button target = ctx.createTarget(Button.class, source, TRANSFER_OBJECT_TABLE_TABLE_FILTER_BUTTON);

            target.setName(fqName(source) + "::Table::Filter");
            target.setLabel("Set Filters");
            target.setButtonStyle("text");

            // ETL: t.icon = s.equivalent("TransferObjectTableTableFilterButtonIcon")
            Icon icon = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_TABLE_FILTER_BUTTON_ICON);
            target.setIcon(icon);

            // ETL: t.actionDefinition = s.equivalent("TransferObjectTableTableFilterActionDefinition")
            FilterActionDefinition actionDef = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_TABLE_FILTER_ACTION_DEFINITION);
            target.setActionDefinition(actionDef);

            addSourceAnnotations(target, source, ctx);
            LOG.debug("TransferObjectTableTableFilterButton: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_TABLE_REFRESH_BUTTON,
        description = "Transform TransferObjectTable to TableRefresh Button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, Button> transferObjectTableTableRefreshButton() {
        return (source, ctx) -> {
            Button target = ctx.createTarget(Button.class, source, TRANSFER_OBJECT_TABLE_TABLE_REFRESH_BUTTON);

            target.setName(fqName(source) + "::Table::Refresh");
            target.setLabel("Refresh");
            target.setButtonStyle("text");

            // ETL: t.icon = s.equivalent("TransferObjectTableTableRefreshButtonIcon")
            Icon icon = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_TABLE_REFRESH_BUTTON_ICON);
            target.setIcon(icon);

            // ETL: t.actionDefinition = s.equivalent("TransferObjectTableTableRefreshActionDefinition")
            RefreshActionDefinition actionDef = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_TABLE_REFRESH_ACTION_DEFINITION);
            target.setActionDefinition(actionDef);

            addSourceAnnotations(target, source, ctx);
            LOG.debug("TransferObjectTableTableRefreshButton: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_EXPORT_BUTTON,
        description = "Transform TransferObjectTable to Export Button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, Button> transferObjectTableExportButton() {
        return (source, ctx) -> {
            Button target = ctx.createTarget(Button.class, source, TRANSFER_OBJECT_TABLE_EXPORT_BUTTON);

            target.setName(fqName(source) + "::Export");
            target.setLabel("Export");
            target.setButtonStyle("text");

            // ETL: t.icon = s.equivalent("TransferObjectTableExportButtonIcon")
            Icon icon = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_EXPORT_BUTTON_ICON);
            target.setIcon(icon);

            // ETL: t.actionDefinition = s.equivalent("TransferObjectTableExportActionDefinition")
            ExportActionDefinition actionDef = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_EXPORT_ACTION_DEFINITION);
            target.setActionDefinition(actionDef);

            addSourceAnnotations(target, source, ctx);
            LOG.debug("TransferObjectTableExportButton: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_CREATE_BUTTON,
        description = "Transform TransferObjectTable to Create Button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, Button> transferObjectTableCreateButton() {
        return (source, ctx) -> {
            Button target = ctx.createTarget(Button.class, source, TRANSFER_OBJECT_TABLE_CREATE_BUTTON);

            target.setName(fqName(source) + "::Create");
            target.setLabel("Create");
            target.setButtonStyle("text");

            // ETL: t.icon = s.equivalent("TransferObjectTableCreateButtonIcon")
            Icon icon = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_CREATE_BUTTON_ICON);
            target.setIcon(icon);

            // ETL: t.actionDefinition = s.equivalent("TransferObjectTableCreateOpenActionDefinition")
            hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition actionDef = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_CREATE_OPEN_ACTION_DEFINITION);
            target.setActionDefinition(actionDef);

            addSourceAnnotations(target, source, ctx);
            LOG.debug("TransferObjectTableCreateButton: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_INLINE_CREATE_BUTTON,
        description = "Transform TransferObjectTable to InlineCreate Button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, Button> transferObjectTableInlineCreateButton() {
        return (source, ctx) -> {
            Button target = ctx.createTarget(Button.class, source, TRANSFER_OBJECT_TABLE_INLINE_CREATE_BUTTON);

            target.setName(fqName(source) + "::InlineCreate");
            target.setLabel("Create");
            target.setButtonStyle("text");

            // ETL: t.icon = s.equivalent("TransferObjectTableInlineCreateButtonIcon")
            Icon icon = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_INLINE_CREATE_BUTTON_ICON);
            target.setIcon(icon);

            // ETL: t.actionDefinition = s.equivalent("TransferObjectTableInlineCreateRowActionDefinition")
            hu.blackbelt.judo.meta.ui.InlineCreateRowActionDefinition actionDef = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_INLINE_CREATE_ROW_ACTION_DEFINITION);
            target.setActionDefinition(actionDef);

            addSourceAnnotations(target, source, ctx);
            LOG.debug("TransferObjectTableInlineCreateButton: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_ADD_SELECTOR_BUTTON,
        description = "Transform TransferObjectTable to AddSelector Button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, Button> transferObjectTableAddSelectorButton() {
        return (source, ctx) -> {
            Button target = ctx.createTarget(Button.class, source, TRANSFER_OBJECT_TABLE_ADD_SELECTOR_BUTTON);

            target.setName(fqName(source) + "::Add");
            target.setLabel("Add");
            target.setButtonStyle("text");

            // ETL: t.icon = s.equivalent("TransferObjectTableAddSelectorButtonIcon")
            Icon icon = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_ADD_SELECTOR_BUTTON_ICON);
            target.setIcon(icon);

            // ETL: t.actionDefinition = s.equivalent("TransferObjectTableAddSelectorOpenPageActionDefinition")
            hu.blackbelt.judo.meta.ui.OpenAddSelectorActionDefinition actionDef = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_ADD_SELECTOR_OPEN_PAGE_ACTION_DEFINITION);
            target.setActionDefinition(actionDef);

            addSourceAnnotations(target, source, ctx);
            LOG.debug("TransferObjectTableAddSelectorButton: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_SET_SELECTOR_BUTTON,
        description = "Transform TransferObjectTable to SetSelector Button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, Button> transferObjectTableSetSelectorButton() {
        return (source, ctx) -> {
            Button target = ctx.createTarget(Button.class, source, TRANSFER_OBJECT_TABLE_SET_SELECTOR_BUTTON);

            target.setName(fqName(source) + "::Set");
            target.setLabel("Set");
            target.setButtonStyle("text");

            // ETL: t.icon = s.equivalent("TransferObjectTableSetSelectorButtonIcon")
            Icon icon = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_SET_SELECTOR_BUTTON_ICON);
            target.setIcon(icon);

            // ETL: t.actionDefinition = s.equivalent("TransferObjectTableSetSelectorOpenPageActionDefinition")
            OpenSetSelectorActionDefinition actionDef = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_SET_SELECTOR_OPEN_PAGE_ACTION_DEFINITION);
            target.setActionDefinition(actionDef);

            addSourceAnnotations(target, source, ctx);
            LOG.debug("TransferObjectTableSetSelectorButton: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_ADD_BUTTON,
        description = "Transform TransferObjectTable to Add Button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, Button> transferObjectTableAddButton() {
        return (source, ctx) -> {
            Button target = ctx.createTarget(Button.class, source, TRANSFER_OBJECT_TABLE_ADD_BUTTON);

            target.setName(fqName(source) + "::Add");
            target.setLabel("Add");
            target.setButtonStyle("text");

            // ETL: t.icon = s.equivalent("TransferObjectTableAddButtonIcon")
            Icon icon = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_ADD_BUTTON_ICON);
            target.setIcon(icon);

            // ETL: t.actionDefinition = s.equivalent("TransferObjectTableAddActionDefinition")
            AddActionDefinition actionDef = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_ADD_ACTION_DEFINITION);
            target.setActionDefinition(actionDef);

            addSourceAnnotations(target, source, ctx);
            LOG.debug("TransferObjectTableAddButton: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_CLEAR_BUTTON,
        description = "Transform TransferObjectTable to Clear Button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, Button> transferObjectTableClearButton() {
        return (source, ctx) -> {
            Button target = ctx.createTarget(Button.class, source, TRANSFER_OBJECT_TABLE_CLEAR_BUTTON);

            target.setName(fqName(source) + "::Clear");
            target.setLabel("Clear");
            target.setButtonStyle("text");

            // ETL: t.icon = s.equivalent("TransferObjectTableClearButtonIcon")
            Icon icon = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_CLEAR_BUTTON_ICON);
            target.setIcon(icon);

            // ETL: t.actionDefinition = s.equivalent("TransferObjectTableClearActionDefinition")
            ClearActionDefinition actionDef = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_CLEAR_ACTION_DEFINITION);
            target.setActionDefinition(actionDef);

            addSourceAnnotations(target, source, ctx);
            LOG.debug("TransferObjectTableClearButton: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_BULK_REMOVE_BUTTON,
        description = "Transform TransferObjectTable to BulkRemove Button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, Button> transferObjectTableBulkRemoveButton() {
        return (source, ctx) -> {
            Button target = ctx.createTarget(Button.class, source, TRANSFER_OBJECT_TABLE_BULK_REMOVE_BUTTON);

            target.setName(fqName(source) + "::BulkRemove");
            target.setLabel("Remove");
            target.setButtonStyle("text");

            // ETL: t.icon = s.equivalent("TransferObjectTableBulkRemoveButtonIcon")
            Icon icon = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_BULK_REMOVE_BUTTON_ICON);
            target.setIcon(icon);

            // ETL: t.actionDefinition = s.equivalent("TransferObjectTableBulkRemoveActionDefinition")
            BulkRemoveActionDefinition actionDef = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_BULK_REMOVE_ACTION_DEFINITION);
            target.setActionDefinition(actionDef);

            addSourceAnnotations(target, source, ctx);
            LOG.debug("TransferObjectTableBulkRemoveButton: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_BULK_DELETE_BUTTON,
        description = "Transform TransferObjectTable to BulkDelete Button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, Button> transferObjectTableBulkDeleteButton() {
        return (source, ctx) -> {
            Button target = ctx.createTarget(Button.class, source, TRANSFER_OBJECT_TABLE_BULK_DELETE_BUTTON);

            target.setName(fqName(source) + "::BulkDelete");
            target.setLabel("Delete");
            target.setButtonStyle("text");

            // ETL: t.icon = s.equivalent("TransferObjectTableBulkDeleteButtonIcon")
            Icon icon = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_BULK_DELETE_BUTTON_ICON);
            target.setIcon(icon);

            // ETL: t.actionDefinition = s.equivalent("TransferObjectTableBulkDeleteActionDefinition")
            BulkDeleteActionDefinition actionDef = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_BULK_DELETE_ACTION_DEFINITION);
            target.setActionDefinition(actionDef);

            addSourceAnnotations(target, source, ctx);
            LOG.debug("TransferObjectTableBulkDeleteButton: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_ROW_VIEW_BUTTON,
        description = "Transform TransferObjectTable to RowView Button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, Button> transferObjectTableRowViewButton() {
        return (source, ctx) -> {
            Button target = ctx.createTarget(Button.class, source, TRANSFER_OBJECT_TABLE_ROW_VIEW_BUTTON);

            target.setName(fqName(source) + "::View");
            target.setLabel("View");
            target.setButtonStyle("contained");

            // ETL: t.icon = s.equivalent("TransferObjectTableRowViewButtonIcon")
            Icon icon = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_ROW_VIEW_BUTTON_ICON);
            target.setIcon(icon);

            // ETL: t.actionDefinition = s.equivalent("TransferObjectTableRowViewActionDefinition")
            OpenPageActionDefinition actionDef = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_ROW_VIEW_ACTION_DEFINITION);
            target.setActionDefinition(actionDef);

            addSourceAnnotations(target, source, ctx);
            LOG.debug("TransferObjectTableRowViewButton: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_ROW_DELETE_BUTTON,
        description = "Transform TransferObjectTable to RowDelete Button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, Button> transferObjectTableRowDeleteButton() {
        return (source, ctx) -> {
            Button target = ctx.createTarget(Button.class, source, TRANSFER_OBJECT_TABLE_ROW_DELETE_BUTTON);

            target.setName(fqName(source) + "::Delete");
            target.setLabel("Delete");
            target.setButtonStyle("contained");

            // ETL: t.icon = s.equivalent("TransferObjectTableRowDeleteButtonIcon")
            Icon icon = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_ROW_DELETE_BUTTON_ICON);
            target.setIcon(icon);

            // ETL: t.actionDefinition = s.equivalent("TransferObjectTableRowDeleteActionDefinition")
            RowDeleteActionDefinition actionDef = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_ROW_DELETE_ACTION_DEFINITION);
            target.setActionDefinition(actionDef);

            addSourceAnnotations(target, source, ctx);
            LOG.debug("TransferObjectTableRowDeleteButton: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_ROW_REMOVE_BUTTON,
        description = "Transform TransferObjectTable to RowRemove Button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, Button> transferObjectTableRowRemoveButton() {
        return (source, ctx) -> {
            Button target = ctx.createTarget(Button.class, source, TRANSFER_OBJECT_TABLE_ROW_REMOVE_BUTTON);

            target.setName(fqName(source) + "::Remove");
            target.setLabel("Remove");
            target.setButtonStyle("contained");

            // ETL: t.icon = s.equivalent("TransferObjectTableRowRemoveButtonIcon")
            Icon icon = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_ROW_REMOVE_BUTTON_ICON);
            target.setIcon(icon);

            // ETL: t.actionDefinition = s.equivalent("TransferObjectTableRowRemoveActionDefinition")
            RemoveActionDefinition actionDef = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_ROW_REMOVE_ACTION_DEFINITION);
            target.setActionDefinition(actionDef);

            addSourceAnnotations(target, source, ctx);
            LOG.debug("TransferObjectTableRowRemoveButton: {}", target.getName());
            return target;
        };
    }

    // ==================== ButtonGroup Rules ====================

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_BUTTON_GROUP,
        description = "Transform TransferObjectTable to Page ButtonGroup"
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, ButtonGroup> transferObjectTableButtonGroup() {
        return (source, ctx) -> {
            ButtonGroup target = ctx.createTarget(ButtonGroup.class, source, TRANSFER_OBJECT_TABLE_BUTTON_GROUP);

            target.setName(fqName(source) + "::PageActions");
            target.setLabel("Actions");

            // ETL: t.buttons.add(s.equivalent("TransferObjectTableBackButton"))
            Button backButton = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_BACK_BUTTON);
            if (backButton != null) {
                target.getButtons().add(backButton);
            }

            // ETL: t.buttons.add(s.equivalent("TransferObjectTableSetSelectorSetButton"))
            Button setSelectorSetButton = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_SET_SELECTOR_SET_BUTTON);
            if (setSelectorSetButton != null) {
                target.getButtons().add(setSelectorSetButton);
            }

            // ETL: t.buttons.add(s.equivalent("TransferObjectTableAddSelectorAddButton"))
            Button addSelectorAddButton = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_ADD_SELECTOR_ADD_BUTTON);
            if (addSelectorAddButton != null) {
                target.getButtons().add(addSelectorAddButton);
            }

            LOG.debug("TransferObjectTableButtonGroup: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_ROW_BUTTON_GROUP,
        description = "Transform TransferObjectTable to Row ButtonGroup"
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, ButtonGroup> transferObjectTableRowButtonGroup() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            TransferObjectType owner = getOwner(source);
            ClassType classType = ctx.equivalent(owner, CLASS_TYPE);

            ButtonGroup target = ctx.createTarget(ButtonGroup.class, source, TRANSFER_OBJECT_TABLE_ROW_BUTTON_GROUP);

            target.setName(fqName(source) + "::RowActions");
            target.setLabel("Actions");

            // ETL: t.buttons.add(s.equivalent("TransferObjectTableRowViewButton"))
            Button rowViewButton = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_ROW_VIEW_BUTTON);
            if (rowViewButton != null) {
                target.getButtons().add(rowViewButton);
            }

            // ETL: t.buttons.add(s.equivalent("TransferObjectTableRowRemoveButton"))
            Button rowRemoveButton = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_ROW_REMOVE_BUTTON);
            if (rowRemoveButton != null) {
                target.getButtons().add(rowRemoveButton);
            }

            // ETL: t.buttons.add(s.equivalent("TransferObjectTableRowDeleteButton"))
            Button rowDeleteButton = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_ROW_DELETE_BUTTON);
            if (rowDeleteButton != null) {
                target.getButtons().add(rowDeleteButton);
            }

            // ETL: for (tableOperation in s.rowOperations) { ... }
            String discriminatorId = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTable";
            for (TableOperation tableOperation : source.getRowOperations()) {
                OperationForm operationForm = tableOperation.getOperationForm();
                if (operationForm != null) {
                    // Use equivalentDiscriminated to get the button
                    Button opButton = ctx.equivalentDiscriminated(operationForm, Button.class,
                        "OperationFormTableRowCallOperationButton", discriminatorId);
                    if (opButton != null) {
                        // ETL: button.dataElement = op.mapOperationType(operationForm.getTransferObjectType().equivalent("ClassType"), operationForm)
                        Operation op = TabularReferenceFieldActionUtils.getOperationMember(operationForm);
                        TransferObjectType opFormTot = EsmVisualElementExtensions.getTransferObjectType(operationForm);
                        if (op != null && opFormTot != null) {
                            hu.blackbelt.judo.meta.ui.data.ClassType opFormClassType = ctx.equivalent(opFormTot, CLASS_TYPE);
                            if (opFormClassType != null) {
                                hu.blackbelt.judo.meta.ui.data.OperationType opType =
                                    TabularReferenceFieldActionUtils.mapOperationType(op, opFormClassType, actorType, ctx);
                                if (opType != null) {
                                    opButton.setDataElement(opType);
                                }
                            }
                        }

                        // ETL: button.actionDefinition = operationForm.getActionDefinitionForTableRow(discriminatorId)
                        hu.blackbelt.judo.meta.ui.ActionDefinition actionDef =
                            TabularReferenceFieldActionUtils.getActionDefinitionForTableRow(operationForm, discriminatorId, ctx);
                        if (actionDef != null) {
                            opButton.setActionDefinition(actionDef);
                        }

                        // ETL: button.confirmation = operationForm.equivalentDiscriminated("OperationFormConfirmation", discriminatorId)
                        if (operationForm.getConfirmationMessage() != null
                                && !operationForm.getConfirmationMessage().trim().isEmpty()) {
                            hu.blackbelt.judo.meta.ui.Confirmation confirmation =
                                ctx.equivalentDiscriminated(operationForm, hu.blackbelt.judo.meta.ui.Confirmation.class,
                                    "OperationFormConfirmation", discriminatorId);
                            if (confirmation != null) {
                                opButton.setConfirmation(confirmation);
                            }
                        }

                        // ETL: button.icon = operationForm.equivalentDiscriminated("OperationFormTableRowCallOperationButtonIcon", discriminatorId)
                        if (operationForm.getIconName() != null && !operationForm.getIconName().isEmpty()) {
                            Icon icon = ctx.equivalentDiscriminated(operationForm, Icon.class,
                                "OperationFormTableRowCallOperationButtonIcon", discriminatorId);
                            if (icon != null) {
                                opButton.setIcon(icon);
                            }
                        }

                        target.getButtons().add(opButton);
                    }
                }
            }

            LOG.debug("TransferObjectTableRowButtonGroup: {}", target.getName());
            return target;
        };
    }

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_TABLE_BUTTON_GROUP,
        description = "Transform TransferObjectTable to Table ButtonGroup"
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, ButtonGroup> transferObjectTableTableButtonGroup() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            TransferObjectType owner = getOwner(source);
            ClassType classType = ctx.equivalent(owner, CLASS_TYPE);

            ButtonGroup target = ctx.createTarget(ButtonGroup.class, source, TRANSFER_OBJECT_TABLE_TABLE_BUTTON_GROUP);

            target.setName(fqName(source) + "::TableActions");
            target.setLabel("Actions");

            // ETL: t.buttons.add(s.equivalent("TransferObjectTableTableFilterButton"))
            Button filterButton = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_TABLE_FILTER_BUTTON);
            if (filterButton != null) {
                target.getButtons().add(filterButton);
            }

            // ETL: t.buttons.add(s.equivalent("TransferObjectTableTableRefreshButton"))
            Button refreshButton = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_TABLE_REFRESH_BUTTON);
            if (refreshButton != null) {
                target.getButtons().add(refreshButton);
            }

            // ETL: t.buttons.add(s.equivalent("TransferObjectTableExportButton"))
            Button exportButton = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_EXPORT_BUTTON);
            if (exportButton != null) {
                target.getButtons().add(exportButton);
            }

            // ETL: if (s.eContainer.isFormDefined()) { ... }
            // isFormDefined checks form != null AND form.components.size() > 0
            if (owner != null && EsmClassExtensions.isFormDefined(owner)) {
                Button createButton = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_CREATE_BUTTON);
                if (createButton != null) {
                    target.getButtons().add(createButton);
                }

                Button inlineCreateButton = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_INLINE_CREATE_BUTTON);
                if (inlineCreateButton != null) {
                    target.getButtons().add(inlineCreateButton);
                }
            }

            // ETL: t.buttons.add(s.equivalent("TransferObjectTableAddSelectorButton"))
            Button addSelectorButton = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_ADD_SELECTOR_BUTTON);
            if (addSelectorButton != null) {
                target.getButtons().add(addSelectorButton);
            }

            // ETL: t.buttons.add(s.equivalent("TransferObjectTableSetSelectorButton"))
            Button setSelectorButton = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_SET_SELECTOR_BUTTON);
            if (setSelectorButton != null) {
                target.getButtons().add(setSelectorButton);
            }

            // ETL: t.buttons.add(s.equivalent("TransferObjectTableClearButton"))
            Button clearButton = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_CLEAR_BUTTON);
            if (clearButton != null) {
                target.getButtons().add(clearButton);
            }

            // ETL: t.buttons.add(s.equivalent("TransferObjectTableBulkRemoveButton"))
            Button bulkRemoveButton = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_BULK_REMOVE_BUTTON);
            if (bulkRemoveButton != null) {
                target.getButtons().add(bulkRemoveButton);
            }

            // ETL: t.buttons.add(s.equivalent("TransferObjectTableBulkDeleteButton"))
            Button bulkDeleteButton = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_BULK_DELETE_BUTTON);
            if (bulkDeleteButton != null) {
                target.getButtons().add(bulkDeleteButton);
            }

            // ETL: for (tableOperation in s.tableOperations) { ... }
            String discriminatorId = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTable";
            String buttonGroupId = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableTableButtonGroup";
            for (TableOperation tableOperation : source.getTableOperations()) {
                OperationForm operationForm = tableOperation.getOperationForm();
                if (operationForm != null) {
                    if (tableOperation.isIsBulk()) {
                        // ETL: operationForm.equivalentDiscriminated("OperationFormTableBulkCallOperationButton", id)
                        Button opButton = ctx.equivalentDiscriminated(operationForm, Button.class,
                            "OperationFormTableBulkCallOperationButton", buttonGroupId);
                        if (opButton != null) {
                            // ETL: button.icon = operationForm.equivalent("OperationFormTableBulkCallOperationButtonIcon", id)
                            // Guard: only call equivalentDiscriminated when iconName is present, otherwise ETL returns null
                            if (operationForm.getIconName() != null && !operationForm.getIconName().isEmpty()) {
                                Icon opIcon = ctx.equivalentDiscriminated(operationForm, Icon.class,
                                    "OperationFormTableBulkCallOperationButtonIcon", buttonGroupId);
                                if (opIcon != null) {
                                    opButton.setIcon(opIcon);
                                }
                            }

                            // ETL: button.actionDefinition = operationForm.equivalentDiscriminated("OperationFormTableBulkCallActionDefinition", discriminatorId)
                            ActionDefinition actionDef = ctx.equivalentDiscriminated(operationForm,
                                ActionDefinition.class,
                                "OperationFormTableBulkCallActionDefinition", discriminatorId);
                            if (actionDef != null) {
                                opButton.setActionDefinition(actionDef);
                                // ETL: button.actionDefinition.targetType = s.eContainer.equivalent("ClassType")
                                if (classType != null) {
                                    actionDef.setTargetType(classType);
                                }
                            }

                            // ETL: button.confirmation = operationForm.equivalentDiscriminated("OperationFormConfirmation", id)
                            if (operationForm.getConfirmationMessage() != null
                                    && !operationForm.getConfirmationMessage().trim().isEmpty()) {
                                hu.blackbelt.judo.meta.ui.Confirmation confirmation = ctx.equivalentDiscriminated(
                                    operationForm, hu.blackbelt.judo.meta.ui.Confirmation.class,
                                    "OperationFormConfirmation", buttonGroupId);
                                if (confirmation != null) {
                                    opButton.setConfirmation(confirmation);
                                }
                            }

                            target.getButtons().add(opButton);
                        }
                    } else {
                        // ETL: operationForm.equivalentDiscriminated("OperationFormTableNonBulkCallOperationButton", id)
                        Button opButton = ctx.equivalentDiscriminated(operationForm, Button.class,
                            "OperationFormTableNonBulkCallOperationButton", buttonGroupId);
                        if (opButton != null) {
                            // ETL: button.icon = operationForm.equivalent("OperationFormTableNonBulkCallOperationButtonIcon", id)
                            // Guard: only call equivalentDiscriminated when iconName is present, otherwise ETL returns null
                            if (operationForm.getIconName() != null && !operationForm.getIconName().isEmpty()) {
                                Icon opIcon = ctx.equivalentDiscriminated(operationForm, Icon.class,
                                    "OperationFormTableNonBulkCallOperationButtonIcon", buttonGroupId);
                                if (opIcon != null) {
                                    opButton.setIcon(opIcon);
                                }
                            }

                            // ETL: button.actionDefinition = operationForm.getActionDefinitionForTableNonBulk(discriminatorId)
                            ActionDefinition actionDef =
                                TabularReferenceFieldActionUtils.getActionDefinitionForTableNonBulk(operationForm, discriminatorId, ctx);
                            if (actionDef != null) {
                                opButton.setActionDefinition(actionDef);
                            }

                            // ETL: button.confirmation = operationForm.equivalentDiscriminated("OperationFormConfirmation", id)
                            if (operationForm.getConfirmationMessage() != null
                                    && !operationForm.getConfirmationMessage().trim().isEmpty()) {
                                hu.blackbelt.judo.meta.ui.Confirmation confirmation = ctx.equivalentDiscriminated(
                                    operationForm, hu.blackbelt.judo.meta.ui.Confirmation.class,
                                    "OperationFormConfirmation", buttonGroupId);
                                if (confirmation != null) {
                                    opButton.setConfirmation(confirmation);
                                }
                            }

                            target.getButtons().add(opButton);
                        }
                    }
                }
            }

            LOG.debug("TransferObjectTableTableButtonGroup: {}", target.getName());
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
     * ETL: AbstractVisualElement abstract rule runs for all rules that extend it,
     * propagating t.annotations.addAll(s.getAnnotations()).
     * Zeta button rules don't use @Extends, so we propagate manually.
     */
    private void addSourceAnnotations(Button target, TransferObjectTable source,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        source.getAppliedAnnotations().forEach(annotation -> {
            hu.blackbelt.judo.meta.ui.data.Annotation uiAnnotation = ctx.equivalent(annotation, ANNOTATION);
            if (uiAnnotation != null) {
                target.getAnnotations().add(uiAnnotation);
            }
        });
    }
}
