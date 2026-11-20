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
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmColumnExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmDataColumnExtensions;
import hu.blackbelt.judo.zeta.annotation.Greedy;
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
 * <p>ETL Source: transformations/ui/modules/ui/dataColumn.etl</p>
 */
@TransformationContext(
    source = DataColumn.class,
    target = Column.class
)
public class DataColumnTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(DataColumnTransformations.class);

    public DataColumnTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Data Column ====================

    @TransformRule(
        name = DATA_COLUMN,
        description = "Transform ESM DataColumn to UI Column"
    )
    @Lazy
    @Greedy
    public TransformFunction<DataColumn, Column> dataColumn() {
        return (source, ctx) -> {
            Column target = ctx.createTarget(Column.class, source, DATA_COLUMN);

            target.setName(source.getName());
            target.setCol(2.0);
            target.setRow(1.0);
            target.setFormat("%s");
            target.setLabel(EsmDataColumnExtensions.getUiLabel(source));

            // Set sort if defined
            if (source.getSort() != null) {
                target.setSort(EsmDataColumnExtensions.getUiSort(source));
            }

            // Set sort precedence if defined
            if (source.getSortPrecedence() != null) {
                target.setSortPrecedence(source.getSortPrecedence());
            }

            // Set width if defined
            if (source.getWidth() != null) {
                target.setWidth(source.getWidth());
            }

            target.setPinned(EsmColumnExtensions.getUiPin(source));

            LOG.debug("DataColumn: {}", target.getName());
            return target;
        };
    }
}
