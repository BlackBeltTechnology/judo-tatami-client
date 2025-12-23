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

import hu.blackbelt.judo.meta.esm.ui.DataColumn;
import hu.blackbelt.judo.meta.ui.Column;
import hu.blackbelt.judo.meta.ui.Filter;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmDataColumnExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmTabularExtensions;
import hu.blackbelt.judo.zeta.annotation.Greedy;
import hu.blackbelt.judo.zeta.annotation.Guard;
import hu.blackbelt.judo.zeta.annotation.Lazy;
import hu.blackbelt.judo.zeta.annotation.TransformRule;
import hu.blackbelt.judo.zeta.annotation.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.*;

/**
 * Transformation rules for ESM DataColumn to UI Column.
 *
 * <p>ETL Source: transformations/ui/modules/ui/column.etl</p>
 */
@TransformationContext(
    source = DataColumn.class,
    target = Column.class
)
public class ColumnTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(ColumnTransformations.class);

    public ColumnTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Table Column ====================

    @TransformRule(
        name = COLUMN,
        description = "Transform ESM DataColumn to UI Column"
    )
    @Lazy
    @Greedy
    public TransformFunction<DataColumn, Column> tableColumn() {
        return (source, ctx) -> {
            Column target = ctx.createTarget(Column.class);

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

            // Set attribute type mapping
            // Note: This requires mapping through the data feature
            // For now, the implementation is simplified

            LOG.debug("TableColumn: {}", target.getName());
            return target;
        };
    }

    // ==================== Table Column Filter ====================

    @TransformRule(
        name = "TableColumnFilter",
        description = "Transform ESM DataColumn to UI Filter"
    )
    @Lazy
    @Greedy
    @Guard(method = "shouldCreateFilter")
    public TransformFunction<DataColumn, Filter> tableColumnFilter() {
        return (source, ctx) -> {
            Filter target = ctx.createTarget(Filter.class);

            target.setName(source.getName() + "::Filter");
            target.setLabel(EsmDataColumnExtensions.getUiLabel(source));

            // Set attribute type mapping
            // Note: This requires mapping through the data feature

            LOG.debug("TableColumnFilter: {}", target.getName());
            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean shouldCreateFilter(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof DataColumn)) {
            return false;
        }
        DataColumn source = (DataColumn) eObject;
        // Check if parent tabular has user-defined filters
        // If it does, don't auto-create column filters
        if (source.eContainer() instanceof hu.blackbelt.judo.meta.esm.ui.Tabular) {
            hu.blackbelt.judo.meta.esm.ui.Tabular tabular = (hu.blackbelt.judo.meta.esm.ui.Tabular) source.eContainer();
            return !EsmTabularExtensions.userDefinedFilters(tabular);
        }
        return true;
    }
}
