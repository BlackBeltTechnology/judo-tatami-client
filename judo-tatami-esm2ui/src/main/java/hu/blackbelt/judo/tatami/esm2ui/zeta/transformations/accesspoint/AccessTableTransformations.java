package hu.blackbelt.judo.tatami.esm2ui.zeta.transformations.accesspoint;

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

import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.DataColumn;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.Column;
import hu.blackbelt.judo.meta.ui.Flex;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.meta.ui.PageContainerType;
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.meta.ui.Table;
import hu.blackbelt.judo.meta.ui.data.RelationType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmActorTypeExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmDataColumnExtensions;
import hu.blackbelt.judo.zeta.annotation.Greedy;
import hu.blackbelt.judo.zeta.annotation.Guard;
import hu.blackbelt.judo.zeta.annotation.TransformRule;
import hu.blackbelt.judo.zeta.annotation.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.ACCESS_TABLE;

/**
 * Transformation rules for ESM Access (table) to UI PageDefinition.
 *
 * <p>ETL Source: transformations/ui/modules/accesspoint/accessTable.etl</p>
 */
@TransformationContext(
    source = Access.class,
    target = PageDefinition.class
)
public class AccessTableTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(AccessTableTransformations.class);

    public AccessTableTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Access Table Page Definition ====================

    @TransformRule(
        name = ACCESS_TABLE,
        description = "Transform ESM Access (table) to UI PageDefinition"
    )
    @Greedy
    @Guard(method = "accessTableGuard")
    public TransformFunction<Access, PageDefinition> accessTablePageDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            PageDefinition target = ctx.createTarget(PageDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/AccessTablePageDefinition");
            target.setName(fqName(source) + "::AccessTablePage");

            // Set container from target type's table - create inline with children
            TransferObjectType targetType = (TransferObjectType) source.getTarget();
            if (targetType != null && targetType.getTable() != null) {
                PageContainer container = createTablePageContainer(targetType, actorType, ctx);
                target.setContainer(container);
            }

            // Set dataElement - the Access RelationType
            RelationType dataElement = ctx.equivalent(source, RelationType.class);
            target.setDataElement(dataElement);

            // Add to application pages
            Application application = ctx.equivalent(actorType, Application.class);
            if (application != null) {
                application.getPages().add(target);
            }

            // Set dashboard flag from annotations
            boolean isDashboard = source.getAppliedAnnotations().stream()
                .anyMatch(a -> "dashboard".equals(a.getName()));
            target.setDashboard(isDashboard);

            LOG.debug("AccessTablePageDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean accessTableGuard(org.eclipse.emf.ecore.EObject eObject,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof Access)) {
            return false;
        }
        Access source = (Access) eObject;
        ActorType actorType = ctx.getAttribute("actorType");

        // Must be in the actor type and not a query
        if (source.eContainer() != actorType || source.isIsQuery()) {
            return false;
        }

        // Must be a collection (upper == -1)
        if (source.getUpper() != -1) {
            return false;
        }

        // Target must have table defined
        if (!(source.getTarget() instanceof TransferObjectType)) {
            return false;
        }
        TransferObjectType targetType = (TransferObjectType) source.getTarget();
        if (targetType.getTable() == null) {
            return false;
        }

        // Must be in exposed relations
        return EsmActorTypeExtensions.getExposedRelations(actorType).contains(source);
    }

    // ==================== Helper Methods ====================

    private String fqName(Access access) {
        StringBuilder fqName = new StringBuilder(access.getName());
        org.eclipse.emf.ecore.EObject container = access.eContainer();
        while (container instanceof hu.blackbelt.judo.meta.esm.namespace.Package) {
            fqName.insert(0, ((hu.blackbelt.judo.meta.esm.namespace.Package) container).getName() + "::");
            container = container.eContainer();
        }
        if (container instanceof ActorType) {
            fqName.insert(0, ((ActorType) container).getName() + "::");
        }
        return fqName.toString();
    }

    private PageContainer createTablePageContainer(TransferObjectType targetType, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        hu.blackbelt.judo.meta.esm.ui.TransferObjectTable esmTable = targetType.getTable();

        PageContainer container = ctx.createTarget(PageContainer.class);
        IdExtensions.setId(container, actorType.getName() + "/(esm/" + IdExtensions.getId(esmTable) + ")/TransferObjectTablePageContainer");
        container.setName(targetType.getName() + "::Table");
        container.setLabel(esmTable.getLabel());
        container.setType(PageContainerType.TABLE);

        // Create Flex visual element
        Flex flex = ctx.createTarget(Flex.class);
        IdExtensions.setId(flex, actorType.getName() + "/(esm/" + IdExtensions.getId(esmTable) + ")/TransferObjectTableVisualElement");
        flex.setName(esmTable.getName());
        flex.setCol(12.0);
        flex.setRow(12.0);
        container.getChildren().add(flex);

        // Create Table inside Flex
        Table table = ctx.createTarget(Table.class);
        IdExtensions.setId(table, actorType.getName() + "/(esm/" + IdExtensions.getId(esmTable) + ")/TransferObjectTableTable");
        table.setName(esmTable.getName());
        table.setCol(12.0);
        table.setRow(12.0);
        table.setIsInlineEditable(esmTable.isIsInlineEditable());

        // Set rows per page
        if (esmTable.getRowsPerPage() != null) {
            table.setRowsPerPage(esmTable.getRowsPerPage());
        }
        if (esmTable.getSelectorRowsPerPage() != null) {
            table.setSelectorRowsPerPage(esmTable.getSelectorRowsPerPage());
        }

        // Add columns from ESM table
        for (hu.blackbelt.judo.meta.esm.ui.Column esmColumn : esmTable.getColumns()) {
            if (esmColumn instanceof DataColumn) {
                DataColumn dataColumn = (DataColumn) esmColumn;
                if (EsmDataColumnExtensions.isQueryComponent(dataColumn)) {
                    continue;
                }
                Column uiColumn = createColumn(dataColumn, actorType, ctx);
                if (uiColumn != null) {
                    table.getColumns().add(uiColumn);
                }
            }
        }

        flex.getChildren().add(table);

        LOG.debug("TransferObjectTablePageContainer: {}", container.getName());
        return container;
    }

    private Column createColumn(DataColumn source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Column target = ctx.createTarget(Column.class);

        IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TableColumn");
        target.setName(source.getName());
        target.setCol(2.0);
        target.setRow(1.0);
        target.setFormat("%s");
        target.setLabel(EsmDataColumnExtensions.getUiLabel(source));

        if (source.getSort() != null) {
            target.setSort(EsmDataColumnExtensions.getUiSort(source));
        }

        if (source.getSortPrecedence() != null) {
            target.setSortPrecedence(source.getSortPrecedence());
        }

        if (source.getWidth() != null) {
            target.setWidth(source.getWidth());
        }

        // FormatValue defaults to true if not specified
        target.setFormatValue(source.isFormatValue());

        LOG.debug("TableColumn: {}", target.getName());
        return target;
    }
}
