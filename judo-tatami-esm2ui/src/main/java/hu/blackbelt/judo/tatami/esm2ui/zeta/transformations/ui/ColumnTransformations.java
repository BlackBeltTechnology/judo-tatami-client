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

import hu.blackbelt.judo.meta.esm.structure.DataFeature;
import hu.blackbelt.judo.meta.esm.structure.DataFeatureReference;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.DataColumn;
import hu.blackbelt.judo.meta.esm.ui.Tabular;
import hu.blackbelt.judo.meta.ui.Column;
import hu.blackbelt.judo.meta.ui.Filter;
import hu.blackbelt.judo.meta.ui.data.AttributeType;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmDataColumnExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmTabularExtensions;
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
        description = "Transform ESM DataColumn to UI Column",
        sourceTypes = DataColumn.class,
        targetTypes = Column.class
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
            // ETL: t.attributeType = s.dataFeature.getMember().mapAttributeType(s.eContainer.eContainer.equivalent("ClassType"));
            AttributeType attrType = mapAttributeType(source, ctx);
            if (attrType != null) {
                target.setAttributeType(attrType);
            }

            LOG.debug("TableColumn: {}", target.getName());
            return target;
        };
    }

    // ==================== Table Column Filter ====================

    @TransformRule(
        name = "TableColumnFilter",
        description = "Transform ESM DataColumn to UI Filter",
        sourceTypes = DataColumn.class,
        targetTypes = Filter.class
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
            AttributeType attrType = mapAttributeType(source, ctx);
            if (attrType != null) {
                target.setAttributeType(attrType);
            }

            LOG.debug("TableColumnFilter: {}", target.getName());
            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean shouldCreateFilter(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof DataColumn)) {
            return false;
        }
        DataColumn source = (DataColumn) eObject;
        // Check if parent tabular has user-defined filters
        // If it does, don't auto-create column filters
        if (source.eContainer() instanceof Tabular) {
            Tabular tabular = (Tabular) source.eContainer();
            return !EsmTabularExtensions.userDefinedFilters(tabular);
        }
        return true;
    }

    // ==================== Helper Methods ====================

    /**
     * Map an ESM DataColumn's dataFeature.member to a UI AttributeType.
     *
     * ETL equivalent: s.dataFeature.getMember().mapAttributeType(s.eContainer.eContainer.equivalent("ClassType"))
     */
    private AttributeType mapAttributeType(DataColumn source, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        DataFeatureReference dataFeatureRef = source.getDataFeature();
        if (dataFeatureRef == null) {
            return null;
        }

        DataFeature member = dataFeatureRef.getMember();
        if (member == null) {
            // Fallback: try to get the feature itself if member is not set
            return null;
        }

        // Get the ClassType for the container (TransferObjectType)
        // ETL: s.eContainer.eContainer.equivalent("ClassType")
        // DataColumn -> Tabular -> TransferObjectTable/TabularReferenceField -> TransferObjectType
        EObject container = source.eContainer();
        if (container != null) {
            EObject grandparent = container.eContainer();
            if (grandparent instanceof TransferObjectType) {
                TransferObjectType tot = (TransferObjectType) grandparent;
                ClassType classType = ctx.equivalent(tot, ClassType.class);
                if (classType != null) {
                    // Look for existing attribute by name in the ClassType
                    String attrName = member.getName();
                    for (AttributeType attr : classType.getAttributes()) {
                        if (attrName.equals(attr.getName())) {
                            return attr;
                        }
                    }
                    // If not found by name, try to get via equivalence
                    try {
                        return ctx.equivalent(member, AttributeType.class);
                    } catch (Exception e) {
                        LOG.debug("Could not find AttributeType for member: {}", member.getName());
                    }
                }
            }
        }

        // Fallback: try direct equivalence
        try {
            return ctx.equivalent(member, AttributeType.class);
        } catch (Exception e) {
            LOG.debug("Could not map attributeType for column: {}", source.getName());
        }

        return null;
    }
}
