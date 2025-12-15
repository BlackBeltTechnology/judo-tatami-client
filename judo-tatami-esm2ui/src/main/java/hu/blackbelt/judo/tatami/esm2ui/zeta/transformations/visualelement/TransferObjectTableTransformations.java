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
import hu.blackbelt.judo.meta.esm.ui.TransferObjectTable;
import hu.blackbelt.judo.meta.ui.ActionDefinition;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.BackActionDefinition;
import hu.blackbelt.judo.meta.ui.BulkDeleteActionDefinition;
import hu.blackbelt.judo.meta.ui.CreateActionDefinition;
import hu.blackbelt.judo.meta.ui.DeleteActionDefinition;
import hu.blackbelt.judo.meta.ui.ExportActionDefinition;
import hu.blackbelt.judo.meta.ui.FilterActionDefinition;
import hu.blackbelt.judo.meta.ui.OpenPageActionDefinition;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.meta.ui.PageContainerType;
import hu.blackbelt.judo.meta.ui.RefreshActionDefinition;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmActorTypeExtensions;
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
    @Guard(method = "tableGuard")
    public TransformFunction<TransferObjectTable, PageContainer> transferObjectTablePageContainer() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            TransferObjectType owner = getOwner(source);
            
            PageContainer target = ctx.createTarget(PageContainer.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectTablePageContainer");
            target.setName(fqName(owner) + "::Table");
            target.setLabel(getUiLabel(source));
            target.setType(PageContainerType.TABLE);

            // Set data element
            ClassType classType = ctx.equivalent(owner, ClassType.class);
            target.setDataElement(classType);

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
        description = "Transform TransferObjectTable to BackActionDefinition"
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
            target.setName(fqName(owner) + "::Table::Back");

            LOG.debug("TransferObjectTableBackActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Filter Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_TABLE_FILTER_ACTION_DEFINITION,
        description = "Transform TransferObjectTable to FilterActionDefinition"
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
            target.setName(fqName(owner) + "::Table::Filter");

            LOG.debug("TransferObjectTableTableFilterActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Refresh Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_TABLE_REFRESH_ACTION_DEFINITION,
        description = "Transform TransferObjectTable to RefreshActionDefinition"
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
            target.setName(fqName(owner) + "::Table::Refresh");

            LOG.debug("TransferObjectTableTableRefreshActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Create Open Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_CREATE_OPEN_ACTION_DEFINITION,
        description = "Transform TransferObjectTable to CreateOpenActionDefinition"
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
            target.setName(fqName(owner) + "::Table::Create::Open");
            target.setAutoOpenAfterCreate(true);

            LOG.debug("TransferObjectTableCreateOpenActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Row View Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_ROW_VIEW_ACTION_DEFINITION,
        description = "Transform TransferObjectTable to RowViewActionDefinition"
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
            target.setName(fqName(owner) + "::Table::Row::View");

            LOG.debug("TransferObjectTableRowViewActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Row Delete Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_ROW_DELETE_ACTION_DEFINITION,
        description = "Transform TransferObjectTable to RowDeleteActionDefinition"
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
            target.setName(fqName(owner) + "::Table::Row::Delete");

            LOG.debug("TransferObjectTableRowDeleteActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Bulk Delete Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_BULK_DELETE_ACTION_DEFINITION,
        description = "Transform TransferObjectTable to BulkDeleteActionDefinition"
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
            target.setName(fqName(owner) + "::Table::Bulk::Delete");

            LOG.debug("TransferObjectTableBulkDeleteActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Export Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_TABLE_EXPORT_ACTION_DEFINITION,
        description = "Transform TransferObjectTable to ExportActionDefinition"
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
            target.setName(fqName(owner) + "::Table::Export");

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
        return owner != null && isGenerated(owner, actorType);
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

    private String getUiLabel(TransferObjectTable table) {
        String label = table.getDisplayLabel();
        if (label != null && !label.isEmpty()) {
            return label;
        }
        return table.getName();
    }
}
