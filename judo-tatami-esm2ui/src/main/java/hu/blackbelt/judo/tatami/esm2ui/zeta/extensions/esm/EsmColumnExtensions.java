package hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm;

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

import hu.blackbelt.judo.meta.esm.ui.Column;
import hu.blackbelt.judo.meta.esm.ui.ColumnPin;
import hu.blackbelt.judo.meta.esm.ui.ColumnSort;
import hu.blackbelt.judo.meta.esm.ui.DataColumn;
import hu.blackbelt.judo.meta.ui.Pin;
import hu.blackbelt.judo.meta.ui.Sort;
import hu.blackbelt.judo.zeta.transformation.core.TransformationContext;

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.COLUMN;
import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.TABLE_RELATION_COLUMN;

/**
 * Column helpers that work for every ESM column kind (DataColumn and RelationColumn).
 *
 * <p>ETL source: operations/esm/ui/column.eol (JNG-6266).</p>
 */
public final class EsmColumnExtensions {

    private EsmColumnExtensions() {
    }

    /**
     * ETL: {@code ESM!esm::ui::Column toUiColumn(id)} — DataColumn maps through
     * {@code TableColumn}, every other column through {@code TableRelationColumn}.
     */
    public static hu.blackbelt.judo.meta.ui.Column toUiColumn(Column column, String id, TransformationContext ctx) {
        String rule = column instanceof DataColumn ? COLUMN : TABLE_RELATION_COLUMN;
        return ctx.equivalentDiscriminated(column, hu.blackbelt.judo.meta.ui.Column.class, rule, id);
    }

    /**
     * ETL: {@code isQueryComponent()} — query data columns are skipped; RelationColumn never is.
     */
    public static boolean isQueryComponent(Column column) {
        return column instanceof DataColumn && EsmDataColumnExtensions.isQueryComponent((DataColumn) column);
    }

    /**
     * ETL: {@code ESM!esm::ui::Column getUiSort()}.
     */
    public static Sort getUiSort(Column column) {
        if (column.getSort() == ColumnSort.ASC) {
            return Sort.ASC;
        } else if (column.getSort() == ColumnSort.DESC) {
            return Sort.DESC;
        }
        return Sort.NONE;
    }

    /**
     * ETL: {@code ESM!esm::ui::Column getUiPin()}.
     */
    public static Pin getUiPin(Column column) {
        if (column.getPinned() == ColumnPin.LEFT) {
            return Pin.LEFT;
        } else if (column.getPinned() == ColumnPin.RIGHT) {
            return Pin.RIGHT;
        }
        return Pin.NONE;
    }

    /**
     * ETL: {@code ESM!esm::ui::VisualElement getUiLabel()} — label, else the name split into words.
     */
    public static String getUiLabel(Column column) {
        String lab = column.getLabel();
        if (lab == null && column.getName() != null) {
            String name = column.getName();
            if (!name.isEmpty()) {
                name = Character.toUpperCase(name.charAt(0)) + name.substring(1);
            }
            return name.replaceAll(
                    "(?<=[A-Z])(?=[A-Z][a-z])|" +
                    "(?<=[^A-Z])(?=[A-Z])|" +
                    "(_)|" +
                    "(?<=[A-Za-z \\u0080-\\u9fff])(?=[^A-Za-z \\u0080-\\u9fff])",
                    " ");
        }
        return lab != null ? lab : "";
    }
}
