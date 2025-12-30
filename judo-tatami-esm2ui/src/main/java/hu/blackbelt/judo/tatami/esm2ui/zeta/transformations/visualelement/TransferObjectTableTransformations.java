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

    // ==================== Frame ====================

    @TransformRule(
        name = "TransferObjectTableFrame",
        description = "Transform ESM TransferObjectTable to UI Frame"
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectTable, Frame> transferObjectTableFrame() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Frame target = ctx.createTarget(Frame.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableFrame");

            LOG.debug("TransferObjectTableFrame created for: {}", source.getName());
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
        targetTypes = RowDeleteActionDefinition.class
    )
    @Lazy
    @Guard(method = "tableGuard")
    public TransformFunction<TransferObjectTable, RowDeleteActionDefinition> transferObjectTableRowDeleteActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            TransferObjectType owner = getOwner(source);
            ClassType classType = ctx.equivalent(owner, ClassType.class);

            RowDeleteActionDefinition target = ctx.createTarget(RowDeleteActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableRowDeleteActionDefinition");
            target.setName(fqName(source) + "::Row::Delete");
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
    @Guard(method = "tableGuard")
    public TransformFunction<TransferObjectTable, RemoveActionDefinition> transferObjectTableRowRemoveActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            TransferObjectType owner = getOwner(source);
            ClassType classType = ctx.equivalent(owner, ClassType.class);

            RemoveActionDefinition target = ctx.createTarget(RemoveActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableRowRemoveActionDefinition");
            target.setName(fqName(source) + "::Row::Remove");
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
    @Guard(method = "tableGuard")
    public TransformFunction<TransferObjectTable, BulkDeleteActionDefinition> transferObjectTableBulkDeleteActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            TransferObjectType owner = getOwner(source);
            ClassType classType = ctx.equivalent(owner, ClassType.class);

            BulkDeleteActionDefinition target = ctx.createTarget(BulkDeleteActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableBulkDeleteActionDefinition");
            target.setName(fqName(source) + "::Bulk::Delete");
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
    @Guard(method = "tableGuard")
    public TransformFunction<TransferObjectTable, BulkRemoveActionDefinition> transferObjectTableBulkRemoveActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            TransferObjectType owner = getOwner(source);
            ClassType classType = ctx.equivalent(owner, ClassType.class);

            BulkRemoveActionDefinition target = ctx.createTarget(BulkRemoveActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableBulkRemoveActionDefinition");
            target.setName(fqName(source) + "::Bulk::Remove");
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

    // ==================== Set Selector Set Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_SET_SELECTOR_SET_ACTION_DEFINITION,
        description = "Transform TransferObjectTable to SetActionDefinition",
        targetTypes = SetActionDefinition.class
    )
    @Lazy
    @Guard(method = "tableGuard")
    public TransformFunction<TransferObjectTable, SetActionDefinition> transferObjectTableSetSelectorSetActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            TransferObjectType owner = getOwner(source);
            ClassType classType = ctx.equivalent(owner, ClassType.class);

            SetActionDefinition target = ctx.createTarget(SetActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableSetSelectorSetActionDefinition");
            target.setName(fqName(source) + "::SetSelector::Set");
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
    @Guard(method = "tableGuard")
    public TransformFunction<TransferObjectTable, AddActionDefinition> transferObjectTableAddSelectorAddActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            TransferObjectType owner = getOwner(source);
            ClassType classType = ctx.equivalent(owner, ClassType.class);

            AddActionDefinition target = ctx.createTarget(AddActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableAddSelectorAddActionDefinition");
            target.setName(fqName(source) + "::AddSelector::Add");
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
    @Guard(method = "tableGuard")
    public TransformFunction<TransferObjectTable, ClearActionDefinition> transferObjectTableClearActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            TransferObjectType owner = getOwner(source);
            ClassType classType = ctx.equivalent(owner, ClassType.class);

            ClearActionDefinition target = ctx.createTarget(ClearActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableClearActionDefinition");
            target.setName(fqName(source) + "::Clear");
            target.setTargetType(classType);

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
    @Guard(method = "tableGuard")
    public TransformFunction<TransferObjectTable, hu.blackbelt.judo.meta.ui.InlineCreateRowActionDefinition> transferObjectTableInlineCreateRowActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            TransferObjectType owner = getOwner(source);
            ClassType classType = ctx.equivalent(owner, ClassType.class);

            hu.blackbelt.judo.meta.ui.InlineCreateRowActionDefinition target = ctx.createTarget(hu.blackbelt.judo.meta.ui.InlineCreateRowActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableInlineCreateRowActionDefinition");
            target.setName(fqName(source) + "::InlineCreate");
            target.setTargetType(classType);

            LOG.debug("TransferObjectTableInlineCreateRowActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Add Selector Open Page Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_ADD_SELECTOR_OPEN_PAGE_ACTION_DEFINITION,
        description = "Transform TransferObjectTable to OpenPageActionDefinition for AddSelector",
        targetTypes = OpenPageActionDefinition.class
    )
    @Lazy
    @Guard(method = "tableGuard")
    public TransformFunction<TransferObjectTable, OpenPageActionDefinition> transferObjectTableAddSelectorOpenPageActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            TransferObjectType owner = getOwner(source);
            ClassType classType = ctx.equivalent(owner, ClassType.class);

            OpenPageActionDefinition target = ctx.createTarget(OpenPageActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableAddSelectorOpenPageActionDefinition");
            target.setName(fqName(source) + "::AddSelector::Open");
            target.setTargetType(classType);

            LOG.debug("TransferObjectTableAddSelectorOpenPageActionDefinition: {}", target.getName());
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

        // Set frame on Flex - ETL: t.frame = s.equivalent("TransferObjectTableFrame")
        // Only set if representation is not CARD
        hu.blackbelt.judo.meta.ui.TableRepresentation representation = EsmVisualElementExtensions.getTableRepresentation(source);
        if (representation != hu.blackbelt.judo.meta.ui.TableRepresentation.CARD) {
            try {
                // Use equivalentDiscriminated with rule name to trigger the lazy rule
                Frame frame = ctx.equivalentDiscriminated(source, Frame.class, "TransferObjectTableFrame", null);
                if (frame != null) {
                    flex.setFrame(frame);
                    LOG.debug("TransferObjectTableVisualElement: Set frame for {}", source.getName());
                }
            } catch (Exception e) {
                LOG.warn("TransferObjectTableVisualElement: Failed to get Frame for {}: {}", source.getName(), e.getMessage());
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
        String tableId = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableTable";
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
            Column col = ctx.equivalentDiscriminated(dataColumn, Column.class, "TableColumn", tableId);
            if (col != null) {
                table.getColumns().add(col);

                // Add filter if attributeType is filterable and no user-defined filters
                // ETL: if (col.attributeType.isFilterable and not s.userDefinedFilters())
                if (!userDefinedFilters && col.getAttributeType() != null && col.getAttributeType().isIsFilterable()) {
                    try {
                        // ETL: t.filters.add(column.equivalentDiscriminated("TableColumnFilter", id))
                        Filter filter = ctx.equivalentDiscriminated(dataColumn, Filter.class, "TableColumnFilter", tableId);
                        if (filter != null) {
                            table.getFilters().add(filter);
                        }
                    } catch (Exception e) {
                        LOG.debug("Could not create filter for column: {}", dataColumn.getName());
                    }
                }
            }
        }

        // Add user-defined filters (DataFilter elements) - ETL: for (filter in s.filters)
        for (hu.blackbelt.judo.meta.esm.ui.Filter esmFilter : source.getFilters()) {
            if (esmFilter instanceof hu.blackbelt.judo.meta.esm.ui.DataFilter) {
                hu.blackbelt.judo.meta.esm.ui.DataFilter dataFilter =
                    (hu.blackbelt.judo.meta.esm.ui.DataFilter) esmFilter;
                try {
                    // ETL: t.filters.add(filter.equivalentDiscriminated("TabularFilter", id))
                    Filter uiFilter = ctx.equivalentDiscriminated(dataFilter, Filter.class, "TabularFilter", tableId);
                    if (uiFilter != null) {
                        table.getFilters().add(uiFilter);
                    }
                } catch (Exception e) {
                    LOG.debug("Could not create TabularFilter for: {}", dataFilter.getName());
                }
            }
        }

        // Add row action button group
        ButtonGroup rowButtonGroup = createRowActionButtonGroup(source, actorType, classType, ctx);
        table.setRowActionButtonGroup(rowButtonGroup);

        // Add table action button group (includes filter, refresh, export buttons)
        ButtonGroup tableButtonGroup = createTableActionButtonGroup(source, actorType, classType, ctx);
        table.setTableActionButtonGroup(tableButtonGroup);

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
            String tableId = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableTable";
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
                Column col = ctx.equivalentDiscriminated(dataColumn, Column.class, "TableColumn", tableId);
                if (col != null) {
                    target.getColumns().add(col);

                    // Add filter if attributeType is filterable and no user-defined filters
                    if (!userDefinedFilters && col.getAttributeType() != null && col.getAttributeType().isIsFilterable()) {
                        try {
                            // ETL: t.filters.add(column.equivalentDiscriminated("TableColumnFilter", id))
                            Filter filter = ctx.equivalentDiscriminated(dataColumn, Filter.class, "TableColumnFilter", tableId);
                            if (filter != null) {
                                target.getFilters().add(filter);
                            }
                        } catch (Exception e) {
                            LOG.debug("Could not create filter for column: {}", dataColumn.getName());
                        }
                    }
                }
            }

            // Add user-defined filters (DataFilter elements) - ETL: for (filter in s.filters)
            for (hu.blackbelt.judo.meta.esm.ui.Filter esmFilter : source.getFilters()) {
                if (esmFilter instanceof hu.blackbelt.judo.meta.esm.ui.DataFilter) {
                    hu.blackbelt.judo.meta.esm.ui.DataFilter dataFilter =
                        (hu.blackbelt.judo.meta.esm.ui.DataFilter) esmFilter;
                    try {
                        // ETL: t.filters.add(filter.equivalentDiscriminated("TabularFilter", id))
                        Filter uiFilter = ctx.equivalentDiscriminated(dataFilter, Filter.class, "TabularFilter", tableId);
                        if (uiFilter != null) {
                            target.getFilters().add(uiFilter);
                        }
                    } catch (Exception e) {
                        LOG.debug("Could not create TabularFilter for: {}", dataFilter.getName());
                    }
                }
            }

            // Add row action button group - ETL: t.rowActionButtonGroup = s.equivalent("TransferObjectTableRowButtonGroup");
            ButtonGroup rowButtonGroup = createRowActionButtonGroup(source, actorType, classType, ctx);
            target.setRowActionButtonGroup(rowButtonGroup);

            // Add table action button group - ETL: t.tableActionButtonGroup = s.equivalent("TransferObjectTableTableButtonGroup");
            ButtonGroup tableButtonGroup = createTableActionButtonGroup(source, actorType, classType, ctx);
            target.setTableActionButtonGroup(tableButtonGroup);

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

        // Note: Clear, BulkRemove, BulkDelete, and table operations buttons are NOT created here
        // because they are created via equivalence in the ETL and should be handled by the
        // transformation that actually uses them (e.g., AccessTableTransformations).
        // Creating them here would cause duplicates.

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

        // Create Icon - ETL: TransferObjectTableBackButtonIcon
        Icon icon = createIcon(source, actorType, "arrow-left", "TransferObjectTableBackButtonIcon");
        button.setIcon(icon);

        // Get BackActionDefinition from lazy rule - ETL: s.equivalent("TransferObjectTableBackActionDefinition")
        BackActionDefinition actionDef = ctx.equivalentDiscriminated(source,
            BackActionDefinition.class, TRANSFER_OBJECT_TABLE_BACK_ACTION_DEFINITION, null);
        if (actionDef != null) {
            button.setActionDefinition(actionDef);
        }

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

        // Create Icon - ETL: TransferObjectTableSetSelectorSetButtonIcon
        Icon icon = createIcon(source, actorType, "attachment-plus", "TransferObjectTableSetSelectorSetButtonIcon");
        button.setIcon(icon);

        // Get SetActionDefinition from lazy rule - ETL: s.equivalent("TransferObjectTableSetSelectorSetActionDefinition")
        SetActionDefinition actionDef = ctx.equivalentDiscriminated(source,
            SetActionDefinition.class, TRANSFER_OBJECT_TABLE_SET_SELECTOR_SET_ACTION_DEFINITION, null);
        if (actionDef != null) {
            button.setActionDefinition(actionDef);
        }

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

        // Create Icon - ETL: TransferObjectTableAddSelectorAddButtonIcon
        Icon icon = createIcon(source, actorType, "attachment-plus", "TransferObjectTableAddSelectorAddButtonIcon");
        button.setIcon(icon);

        // Get AddActionDefinition from lazy rule - ETL: s.equivalent("TransferObjectTableAddSelectorAddActionDefinition")
        AddActionDefinition actionDef = ctx.equivalentDiscriminated(source,
            AddActionDefinition.class, TRANSFER_OBJECT_TABLE_ADD_SELECTOR_ADD_ACTION_DEFINITION, null);
        if (actionDef != null) {
            button.setActionDefinition(actionDef);
        }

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

        // Note: Row operations buttons are NOT created here because they are created via
        // equivalence in the ETL and should be handled by the transformation that actually
        // uses them. Creating them here would cause duplicates.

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

        // Create Icon - ETL: TransferObjectTableRowViewButtonIcon
        Icon icon = createIcon(source, actorType, "visibility", "TransferObjectTableRowViewButtonIcon");
        button.setIcon(icon);

        // Get OpenPageActionDefinition from lazy rule - ETL: s.equivalent("TransferObjectTableRowViewActionDefinition")
        OpenPageActionDefinition actionDef = ctx.equivalentDiscriminated(source,
            OpenPageActionDefinition.class, TRANSFER_OBJECT_TABLE_ROW_VIEW_ACTION_DEFINITION, null);
        if (actionDef != null) {
            button.setActionDefinition(actionDef);
        }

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

        // Create Icon - ETL: TransferObjectTableRowRemoveButtonIcon
        Icon icon = createIcon(source, actorType, "link_off", "TransferObjectTableRowRemoveButtonIcon");
        button.setIcon(icon);

        // Get RemoveActionDefinition from lazy rule - ETL: s.equivalent("TransferObjectTableRowRemoveActionDefinition")
        RemoveActionDefinition actionDef = ctx.equivalentDiscriminated(source,
            RemoveActionDefinition.class, TRANSFER_OBJECT_TABLE_ROW_REMOVE_ACTION_DEFINITION, null);
        if (actionDef != null) {
            button.setActionDefinition(actionDef);
        }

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

        // Create Icon - ETL: TransferObjectTableRowDeleteButtonIcon
        Icon icon = createIcon(source, actorType, "delete_forever", "TransferObjectTableRowDeleteButtonIcon");
        button.setIcon(icon);

        // Get RowDeleteActionDefinition from lazy rule - ETL: s.equivalent("TransferObjectTableRowDeleteActionDefinition")
        RowDeleteActionDefinition actionDef = ctx.equivalentDiscriminated(source,
            RowDeleteActionDefinition.class, TRANSFER_OBJECT_TABLE_ROW_DELETE_ACTION_DEFINITION, null);
        if (actionDef != null) {
            button.setActionDefinition(actionDef);
        }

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

    // ==================== Additional Button Creation Methods ====================

    /**
     * Create clear button with ClearActionDefinition.
     * ETL: TransferObjectTableClearButton
     */
    private Button createClearButton(TransferObjectTable source, ActorType actorType,
            ClassType classType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String fqName = EsmVisualElementExtensions.fqName(source);

        Button button = UiFactory.eINSTANCE.createButton();
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableClearButton");
        button.setName(fqName + "::Clear");
        button.setLabel("Clear");
        button.setButtonStyle("text");

        // Create Icon - ETL: TransferObjectTableClearButtonIcon
        Icon icon = createIcon(source, actorType, "link_off", "TransferObjectTableClearButtonIcon");
        button.setIcon(icon);

        // Get ClearActionDefinition from lazy rule - ETL: s.equivalent("TransferObjectTableClearActionDefinition")
        ClearActionDefinition actionDef = ctx.equivalentDiscriminated(source,
            ClearActionDefinition.class, TRANSFER_OBJECT_TABLE_CLEAR_ACTION_DEFINITION, null);
        if (actionDef != null) {
            button.setActionDefinition(actionDef);
        }

        return button;
    }

    /**
     * Create bulk remove button with BulkRemoveActionDefinition.
     * ETL: TransferObjectTableBulkRemoveButton
     */
    private Button createBulkRemoveButton(TransferObjectTable source, ActorType actorType,
            ClassType classType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String fqName = EsmVisualElementExtensions.fqName(source);

        Button button = UiFactory.eINSTANCE.createButton();
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableBulkRemoveButton");
        button.setName(fqName + "::BulkRemove");
        button.setLabel("Remove");
        button.setButtonStyle("text");

        // Create Icon - ETL: TransferObjectTableBulkRemoveButtonIcon
        Icon icon = createIcon(source, actorType, "link_off", "TransferObjectTableBulkRemoveButtonIcon");
        button.setIcon(icon);

        // Get BulkRemoveActionDefinition from lazy rule - ETL: s.equivalent("TransferObjectTableBulkRemoveActionDefinition")
        BulkRemoveActionDefinition actionDef = ctx.equivalentDiscriminated(source,
            BulkRemoveActionDefinition.class, TRANSFER_OBJECT_TABLE_BULK_REMOVE_ACTION_DEFINITION, null);
        if (actionDef != null) {
            button.setActionDefinition(actionDef);
        }

        return button;
    }

    /**
     * Create bulk delete button with BulkDeleteActionDefinition.
     * ETL: TransferObjectTableBulkDeleteButton
     */
    private Button createBulkDeleteButton(TransferObjectTable source, ActorType actorType,
            ClassType classType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String fqName = EsmVisualElementExtensions.fqName(source);

        Button button = UiFactory.eINSTANCE.createButton();
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableBulkDeleteButton");
        button.setName(fqName + "::BulkDelete");
        button.setLabel("Delete");
        button.setButtonStyle("text");

        // Create Icon - ETL: TransferObjectTableBulkDeleteButtonIcon
        Icon icon = createIcon(source, actorType, "delete_forever", "TransferObjectTableBulkDeleteButtonIcon");
        button.setIcon(icon);

        // Get BulkDeleteActionDefinition from lazy rule - ETL: s.equivalent("TransferObjectTableBulkDeleteActionDefinition")
        BulkDeleteActionDefinition actionDef = ctx.equivalentDiscriminated(source,
            BulkDeleteActionDefinition.class, TRANSFER_OBJECT_TABLE_BULK_DELETE_ACTION_DEFINITION, null);
        if (actionDef != null) {
            button.setActionDefinition(actionDef);
        }

        return button;
    }

    // ==================== Icon Creation Helper ====================

    /**
     * Create Icon for a button.
     */
    private Icon createIcon(TransferObjectTable source, ActorType actorType, String iconName, String ruleNameSuffix) {
        Icon icon = UiFactory.eINSTANCE.createIcon();
        IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/" + ruleNameSuffix);
        icon.setIconName(iconName);
        icon.setName(source.getName() + "::Icon");
        return icon;
    }

    // ==================== Table Action Button Group ====================

    /**
     * Create table action button group for Table element.
     * ETL: TransferObjectTableTableButtonGroup rule
     */
    private ButtonGroup createTableActionButtonGroup(TransferObjectTable source, ActorType actorType,
            ClassType classType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        ButtonGroup buttonGroup = UiFactory.eINSTANCE.createButtonGroup();

        String fqName = EsmVisualElementExtensions.fqName(source);
        String id = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableTableButtonGroup";
        IdExtensions.setId(buttonGroup, id);
        buttonGroup.setName(fqName + "::TableActions");
        buttonGroup.setLabel("Actions");

        // Add filter button - ETL: t.buttons.add(s.equivalent("TransferObjectTableTableFilterButton"))
        Button filterButton = createTableFilterButton(source, actorType, classType, ctx);
        buttonGroup.getButtons().add(filterButton);

        // Add refresh button - ETL: t.buttons.add(s.equivalent("TransferObjectTableTableRefreshButton"))
        Button refreshButton = createTableRefreshButton(source, actorType, classType, ctx);
        buttonGroup.getButtons().add(refreshButton);

        // Add export button - ETL: t.buttons.add(s.equivalent("TransferObjectTableExportButton"))
        Button exportButton = createTableExportButton(source, actorType, classType, ctx);
        buttonGroup.getButtons().add(exportButton);

        // Add create and inline create buttons if container has form defined
        // ETL: if (s.eContainer.isFormDefined()) { ... }
        TransferObjectType owner = getOwner(source);
        if (owner != null && owner.getForm() != null) {
            Button createButton = createTableCreateButton(source, actorType, classType, ctx);
            buttonGroup.getButtons().add(createButton);

            Button inlineCreateButton = createTableInlineCreateButton(source, actorType, classType, ctx);
            buttonGroup.getButtons().add(inlineCreateButton);
        }

        // Add add selector button - ETL: t.buttons.add(s.equivalent("TransferObjectTableAddSelectorButton"))
        Button addSelectorButton = createTableAddSelectorButton(source, actorType, classType, ctx);
        buttonGroup.getButtons().add(addSelectorButton);

        // Add set selector button - ETL: t.buttons.add(s.equivalent("TransferObjectTableSetSelectorButton"))
        Button setSelectorButton = createTableSetSelectorButton(source, actorType, classType, ctx);
        buttonGroup.getButtons().add(setSelectorButton);

        // Add clear button - ETL: t.buttons.add(s.equivalent("TransferObjectTableClearButton"))
        Button clearButton = createClearButton(source, actorType, classType, ctx);
        buttonGroup.getButtons().add(clearButton);

        // Add bulk remove button - ETL: t.buttons.add(s.equivalent("TransferObjectTableBulkRemoveButton"))
        Button bulkRemoveButton = createBulkRemoveButton(source, actorType, classType, ctx);
        buttonGroup.getButtons().add(bulkRemoveButton);

        // Add bulk delete button - ETL: t.buttons.add(s.equivalent("TransferObjectTableBulkDeleteButton"))
        Button bulkDeleteButton = createBulkDeleteButton(source, actorType, classType, ctx);
        buttonGroup.getButtons().add(bulkDeleteButton);

        // Add table operation buttons - ETL: for (tableOperation in s.tableOperations) { ... }
        String discriminatorId = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTable";
        for (TableOperation tableOperation : source.getTableOperations()) {
            OperationForm operationForm = tableOperation.getOperationForm();
            if (operationForm != null) {
                Button opButton = createTableOperationButton(operationForm, tableOperation.isIsBulk(),
                        actorType, classType, discriminatorId, ctx);
                if (opButton != null) {
                    buttonGroup.getButtons().add(opButton);
                }
            }
        }

        LOG.debug("TransferObjectTableTableButtonGroup: {} with {} buttons", buttonGroup.getName(), buttonGroup.getButtons().size());
        return buttonGroup;
    }

    /**
     * Create table filter button with FilterActionDefinition.
     * ETL: TransferObjectTableTableFilterButton
     */
    private Button createTableFilterButton(TransferObjectTable source, ActorType actorType,
            ClassType classType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String fqName = EsmVisualElementExtensions.fqName(source);

        Button button = UiFactory.eINSTANCE.createButton();
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableTableFilterButton");
        button.setName(fqName + "::Table::Filter");
        button.setLabel("Set Filters");
        button.setButtonStyle("text");

        Icon icon = createIcon(source, actorType, "filter", "TransferObjectTableTableFilterButtonIcon");
        button.setIcon(icon);

        // Get FilterActionDefinition from lazy rule - ETL: s.equivalent("TransferObjectTableTableFilterActionDefinition")
        FilterActionDefinition actionDef = ctx.equivalentDiscriminated(source,
            FilterActionDefinition.class, TRANSFER_OBJECT_TABLE_TABLE_FILTER_ACTION_DEFINITION, null);
        if (actionDef != null) {
            button.setActionDefinition(actionDef);
        }

        return button;
    }

    /**
     * Create table refresh button with RefreshActionDefinition.
     * ETL: TransferObjectTableTableRefreshButton
     */
    private Button createTableRefreshButton(TransferObjectTable source, ActorType actorType,
            ClassType classType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String fqName = EsmVisualElementExtensions.fqName(source);

        Button button = UiFactory.eINSTANCE.createButton();
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableTableRefreshButton");
        button.setName(fqName + "::Table::Refresh");
        button.setLabel("Refresh");
        button.setButtonStyle("text");

        Icon icon = createIcon(source, actorType, "refresh", "TransferObjectTableTableRefreshButtonIcon");
        button.setIcon(icon);

        // Get RefreshActionDefinition from lazy rule - ETL: s.equivalent("TransferObjectTableTableRefreshActionDefinition")
        RefreshActionDefinition actionDef = ctx.equivalentDiscriminated(source,
            RefreshActionDefinition.class, TRANSFER_OBJECT_TABLE_TABLE_REFRESH_ACTION_DEFINITION, null);
        if (actionDef != null) {
            button.setActionDefinition(actionDef);
        }

        return button;
    }

    /**
     * Create table export button with ExportActionDefinition.
     * ETL: TransferObjectTableExportButton
     */
    private Button createTableExportButton(TransferObjectTable source, ActorType actorType,
            ClassType classType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String fqName = EsmVisualElementExtensions.fqName(source);

        Button button = UiFactory.eINSTANCE.createButton();
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableExportButton");
        button.setName(fqName + "::Export");
        button.setLabel("Export");
        button.setButtonStyle("text");

        Icon icon = createIcon(source, actorType, "file-export", "TransferObjectTableExportButtonIcon");
        button.setIcon(icon);

        // Use lazy rule to get/create ExportActionDefinition
        ExportActionDefinition actionDef = ctx.equivalent(source, TRANSFER_OBJECT_TABLE_EXPORT_ACTION_DEFINITION);
        button.setActionDefinition(actionDef);

        return button;
    }

    /**
     * Create table create button with CreateActionDefinition.
     * ETL: TransferObjectTableCreateButton
     */
    private Button createTableCreateButton(TransferObjectTable source, ActorType actorType,
            ClassType classType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String fqName = EsmVisualElementExtensions.fqName(source);

        Button button = UiFactory.eINSTANCE.createButton();
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableCreateButton");
        button.setName(fqName + "::Create");
        button.setLabel("Create");
        button.setButtonStyle("text");

        Icon icon = createIcon(source, actorType, "file-document-plus", "TransferObjectTableCreateButtonIcon");
        button.setIcon(icon);

        // Get CreateActionDefinition from lazy rule - ETL: s.equivalent("TransferObjectTableCreateOpenActionDefinition")
        CreateActionDefinition actionDef = ctx.equivalentDiscriminated(source,
            CreateActionDefinition.class, TRANSFER_OBJECT_TABLE_CREATE_OPEN_ACTION_DEFINITION, null);
        if (actionDef != null) {
            button.setActionDefinition(actionDef);
        }

        return button;
    }

    /**
     * Create table inline create button with InlineCreateRowActionDefinition.
     * ETL: TransferObjectTableInlineCreateButton
     */
    private Button createTableInlineCreateButton(TransferObjectTable source, ActorType actorType,
            ClassType classType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String fqName = EsmVisualElementExtensions.fqName(source);

        Button button = UiFactory.eINSTANCE.createButton();
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableInlineCreateButton");
        button.setName(fqName + "::InlineCreate");
        button.setLabel("Add");
        button.setButtonStyle("text");

        Icon icon = createIcon(source, actorType, "table-row-plus-after", "TransferObjectTableInlineCreateButtonIcon");
        button.setIcon(icon);

        // Get InlineCreateRowActionDefinition from lazy rule - ETL: s.equivalent("TransferObjectTableInlineCreateRowActionDefinition")
        hu.blackbelt.judo.meta.ui.InlineCreateRowActionDefinition actionDef = ctx.equivalentDiscriminated(source,
            hu.blackbelt.judo.meta.ui.InlineCreateRowActionDefinition.class, TRANSFER_OBJECT_TABLE_INLINE_CREATE_ROW_ACTION_DEFINITION, null);
        if (actionDef != null) {
            button.setActionDefinition(actionDef);
        }

        return button;
    }

    /**
     * Create table add selector button with OpenPageActionDefinition.
     * ETL: TransferObjectTableAddSelectorButton
     */
    private Button createTableAddSelectorButton(TransferObjectTable source, ActorType actorType,
            ClassType classType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String fqName = EsmVisualElementExtensions.fqName(source);

        Button button = UiFactory.eINSTANCE.createButton();
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableAddSelectorButton");
        button.setName(fqName + "::AddSelector");
        button.setLabel("Add");
        button.setButtonStyle("text");

        Icon icon = createIcon(source, actorType, "attachment-plus", "TransferObjectTableAddSelectorButtonIcon");
        button.setIcon(icon);

        // Get OpenPageActionDefinition for add selector from lazy rule
        OpenPageActionDefinition actionDef = ctx.equivalentDiscriminated(source,
            OpenPageActionDefinition.class, TRANSFER_OBJECT_TABLE_ADD_SELECTOR_OPEN_PAGE_ACTION_DEFINITION, null);
        if (actionDef != null) {
            button.setActionDefinition(actionDef);
        }

        return button;
    }

    /**
     * Create table set selector button with OpenPageActionDefinition.
     * ETL: TransferObjectTableSetSelectorButton
     */
    private Button createTableSetSelectorButton(TransferObjectTable source, ActorType actorType,
            ClassType classType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String fqName = EsmVisualElementExtensions.fqName(source);

        Button button = UiFactory.eINSTANCE.createButton();
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableSetSelectorButton");
        button.setName(fqName + "::SetSelector");
        button.setLabel("Set");
        button.setButtonStyle("text");

        Icon icon = createIcon(source, actorType, "attachment-plus", "TransferObjectTableSetSelectorButtonIcon");
        button.setIcon(icon);

        // Note: SetSelector uses a different OpenPageActionDefinition than AddSelector
        // For now, create inline since it needs different target page
        OpenPageActionDefinition actionDef = UiFactory.eINSTANCE.createOpenPageActionDefinition();
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTableSetSelectorOpenPageActionDefinition");
        actionDef.setName(fqName + "::SetSelector::Open");
        actionDef.setTargetType(classType);
        button.setActionDefinition(actionDef);

        return button;
    }
}
