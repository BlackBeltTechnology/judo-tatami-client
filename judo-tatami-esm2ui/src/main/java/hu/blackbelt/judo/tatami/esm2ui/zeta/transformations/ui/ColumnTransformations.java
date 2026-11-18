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
import hu.blackbelt.judo.meta.esm.ui.UiPackage;
import hu.blackbelt.judo.meta.ui.Column;
import hu.blackbelt.judo.meta.ui.Filter;
import hu.blackbelt.judo.meta.ui.data.AttributeType;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmColumnExtensions;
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
            Column target = ctx.createTarget(Column.class, source, COLUMN);

            target.setName(source.getName());
            target.setCol(2.0);
            target.setRow(1.0);
            target.setFormat("%s");
            target.setLabel(EsmDataColumnExtensions.getUiLabel(source));
            // ETL: if (s.customImplementation.isDefined()) { t.customImplementation = s.customImplementation; }
            // (primitive boolean, always defined)
            target.setCustomImplementation(source.isCustomImplementation());

            if (source.getSort() != null) {
                target.setSort(EsmDataColumnExtensions.getUiSort(source));
            }

            if (source.getSortPrecedence() != null) {
                target.setSortPrecedence(source.getSortPrecedence());
            }

            if (source.getWidth() != null) {
                target.setWidth(source.getWidth());
            }

            target.setPinned(EsmColumnExtensions.getUiPin(source));

            // ETL: if (s.formatValue.isDefined()) { t.formatValue = s.formatValue; }
            if (source.eIsSet(UiPackage.Literals.COLUMN__FORMAT_VALUE)) {
                target.setFormatValue(source.isFormatValue());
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
            Filter target = ctx.createTarget(Filter.class, source, "TableColumnFilter");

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
     *
     * The ETL mapAttributeType logic:
     * 1. Gets originalClassType = dataFeature.eContainer.equivalent("ClassType")
     * 2. If targetClassType == originalClassType: look up attribute by name, fallback to equivalent("AttributeType")
     * 3. If targetClassType != originalClassType: look up in targetClassType by name,
     *    if not found: clone via equivalentDiscriminated("CloneAttributeType", discriminator, targetClassType.getId())
     */
    private AttributeType mapAttributeType(DataColumn source, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        return mapAttributeType(source.getDataFeature(), source, ctx);
    }

    /**
     * Shared by DataColumn (dataFeature) and RelationColumn (dataFeatureOfRelationFeature):
     * maps {@code dataFeatureRef.member} into the ClassType of the column's table owner
     * ({@code column.eContainer.eContainer}).
     */
    static AttributeType mapAttributeType(DataFeatureReference dataFeatureRef, EObject source,
                                          hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (dataFeatureRef == null) {
            return null;
        }

        DataFeature member = dataFeatureRef.getMember();
        if (member == null) {
            return null;
        }

        // Get targetClassType: s.eContainer.eContainer.equivalent("ClassType")
        // DataColumn -> Tabular/TabularReferenceField -> TransferObjectType
        ClassType targetClassType = null;
        EObject container = source.eContainer();
        if (container != null) {
            EObject grandparent = container.eContainer();
            if (grandparent instanceof TransferObjectType) {
                targetClassType = ctx.equivalent((TransferObjectType) grandparent, CLASS_TYPE);
            }
        }

        // Get originalClassType: member.eContainer.equivalent("ClassType")
        ClassType originalClassType = null;
        if (member.eContainer() instanceof TransferObjectType) {
            originalClassType = ctx.equivalent((TransferObjectType) member.eContainer(), CLASS_TYPE);
        }

        if (targetClassType == null || originalClassType == null || originalClassType == targetClassType) {
            // Same class or undefined: look up attribute by name in originalClassType
            ClassType lookupClass = originalClassType != null ? originalClassType : targetClassType;
            if (lookupClass != null) {
                String attrName = member.getName();
                for (AttributeType attr : lookupClass.getAttributes()) {
                    if (attrName.equals(attr.getName())) {
                        return attr;
                    }
                }
            }
            // Fallback to direct equivalent
            try {
                return ctx.equivalent(member, ATTRIBUTE_TYPE);
            } catch (Exception e) {
                LOG.debug("Could not find AttributeType for member: {}", member.getName());
            }
        } else {
            // Different class: look up in targetClassType first
            String attrName = member.getName();
            for (AttributeType attr : targetClassType.getAttributes()) {
                if (attrName.equals(attr.getName())) {
                    return attr;
                }
            }
            // Not found — clone via equivalentDiscriminated
            // ETL: self.equivalentDiscriminated("CloneAttributeType", actorType.name + "/(esm/" + self.getId() + ")/AttributeType", targetClassType.getId())
            String targetClassId = hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions.getTargetId(ctx, targetClassType);
            try {
                AttributeType cloned = ctx.equivalentDiscriminated(member, AttributeType.class, CLONE_ATTRIBUTE_TYPE, targetClassId);
                if (cloned != null) {
                    // Set originalAttributeType reference
                    AttributeType origAttr = null;
                    for (AttributeType attr : originalClassType.getAttributes()) {
                        if (attrName.equals(attr.getName())) {
                            origAttr = attr;
                            break;
                        }
                    }
                    if (origAttr != null) {
                        cloned.setOriginalAttributeType(origAttr);
                    }
                    targetClassType.getAttributes().add(cloned);
                    return cloned;
                }
            } catch (Exception e) {
                LOG.debug("Could not clone AttributeType for member: {} in {}", member.getName(), targetClassType.getName());
            }
        }

        return null;
    }
}
