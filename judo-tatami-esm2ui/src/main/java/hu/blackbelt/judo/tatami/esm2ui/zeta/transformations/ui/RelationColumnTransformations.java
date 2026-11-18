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

import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.RelationColumn;
import hu.blackbelt.judo.meta.esm.ui.UiPackage;
import hu.blackbelt.judo.meta.ui.Column;
import hu.blackbelt.judo.meta.ui.data.AttributeType;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.RelationType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmColumnExtensions;
import hu.blackbelt.judo.zeta.annotation.Greedy;
import hu.blackbelt.judo.zeta.annotation.Lazy;
import hu.blackbelt.judo.zeta.annotation.TransformRule;
import hu.blackbelt.judo.zeta.annotation.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
import org.eclipse.emf.ecore.EObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.*;

/**
 * ESM RelationColumn to UI Column (aggregated collections in table, JNG-6266).
 *
 * <p>ETL Source: transformations/ui/modules/ui/column.etl, rule TableRelationColumn.</p>
 */
@TransformationContext(
    source = RelationColumn.class,
    target = Column.class
)
public class RelationColumnTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(RelationColumnTransformations.class);

    public RelationColumnTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    @TransformRule(
        name = TABLE_RELATION_COLUMN,
        description = "Transform ESM RelationColumn to UI Column",
        sourceTypes = RelationColumn.class,
        targetTypes = Column.class
    )
    @Lazy
    @Greedy
    public TransformFunction<RelationColumn, Column> tableRelationColumn() {
        return (source, ctx) -> {
            Column target = ctx.createTarget(Column.class, source, TABLE_RELATION_COLUMN);

            target.setName(source.getName());
            target.setCol(2.0);
            target.setRow(1.0);
            target.setFormat("%s");
            target.setLabel(EsmColumnExtensions.getUiLabel(source));
            target.setCustomImplementation(source.isCustomImplementation());

            if (source.getSort() != null) {
                target.setSort(EsmColumnExtensions.getUiSort(source));
            }
            if (source.getSortPrecedence() != null) {
                target.setSortPrecedence(source.getSortPrecedence());
            }
            if (source.getWidth() != null) {
                target.setWidth(source.getWidth());
            }

            target.setPinned(EsmColumnExtensions.getUiPin(source));
            if (source.eIsSet(UiPackage.Literals.COLUMN__FORMAT_VALUE)) {
                target.setFormatValue(source.isFormatValue());
            }

            ClassType tableClassType = tableClassType(source, ctx);

            // ETL: t.representsRelation = s.relationFeature.getMember().mapRelationType(<table ClassType>)
            if (source.getRelationFeature() != null && source.getRelationFeature().getMember() != null) {
                target.setRepresentsRelation(
                        mapRelationType(source.getRelationFeature().getMember(), tableClassType, ctx));
            }

            // ETL: t.representationOfRelation = s.dataFeatureOfRelationFeature.getMember().mapAttributeType(<table ClassType>)
            AttributeType representation = ColumnTransformations.mapAttributeType(
                    source.getDataFeatureOfRelationFeature(), source, ctx);
            if (representation != null) {
                target.setRepresentationOfRelation(representation);
            }

            LOG.debug("TableRelationColumn: {}", target.getName());
            return target;
        };
    }

    /** ETL: s.eContainer.eContainer.equivalent("ClassType"). */
    private static ClassType tableClassType(RelationColumn source, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        EObject tabular = source.eContainer();
        EObject owner = tabular != null ? tabular.eContainer() : null;
        return owner instanceof TransferObjectType ? ctx.equivalent((TransferObjectType) owner, CLASS_TYPE) : null;
    }

    /**
     * ETL: {@code ESM!esm::structure::RelationFeature mapRelationType(targetClassType)} (relationFeature.eol).
     * Same class: the relation by name, else equivalent("RelationType"). Other class: the relation by name in
     * the target, else a CloneRelationType clone (discriminated by the target ClassType id) linked to the
     * original and added to the target ClassType.
     */
    static RelationType mapRelationType(RelationFeature relation, ClassType targetClassType,
                                        hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (relation.isIsQuery()) {
            throw new IllegalStateException("Relation is query: " + relation.getName());
        }
        ClassType originalClassType = relation.eContainer() instanceof TransferObjectType
                ? ctx.equivalent((TransferObjectType) relation.eContainer(), CLASS_TYPE)
                : null;

        RelationType result;
        if (targetClassType == null || originalClassType == targetClassType) {
            result = findByName(originalClassType, relation.getName());
            if (result == null) {
                result = ctx.equivalent(relation, RELATION_TYPE);
            }
        } else {
            result = findByName(targetClassType, relation.getName());
            if (result == null) {
                result = ctx.equivalentDiscriminated(relation, RelationType.class, CLONE_RELATION_TYPE,
                        IdExtensions.getId(targetClassType));
                if (result == null) {
                    throw new IllegalStateException("Could not create relation: " + relation.getName()
                            + " in " + targetClassType.getName());
                }
                result.setOriginalRelationType(findByName(originalClassType, relation.getName()));
                if (!targetClassType.getRelations().contains(result)) {
                    targetClassType.getRelations().add(result);
                }
            }
        }
        if (result == null) {
            throw new IllegalStateException("Could not find relation: " + relation.getName()
                    + " in " + (targetClassType != null ? targetClassType.getName() : null));
        }
        return result;
    }

    private static RelationType findByName(ClassType classType, String name) {
        if (classType == null) {
            return null;
        }
        return classType.getRelations().stream()
                .filter(r -> name.equals(r.getName()))
                .findFirst()
                .orElse(null);
    }
}
