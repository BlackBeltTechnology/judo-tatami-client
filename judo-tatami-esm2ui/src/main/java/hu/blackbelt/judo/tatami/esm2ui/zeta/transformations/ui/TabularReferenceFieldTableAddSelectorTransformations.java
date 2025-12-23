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

import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.DialogSize;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.meta.ui.data.RelationType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmDialogSizeExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmTabularReferenceFieldExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmVisualElementExtensions;
import hu.blackbelt.judo.zeta.annotation.Greedy;
import hu.blackbelt.judo.zeta.annotation.Guard;
import hu.blackbelt.judo.zeta.annotation.TransformRule;
import hu.blackbelt.judo.zeta.annotation.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.*;

/**
 * Transformation rules for ESM TabularReferenceField (TABLE type) add selector.
 *
 * <p>ETL Source: transformations/ui/modules/ui/tabularReferenceFieldTableAddSelector.etl</p>
 */
@TransformationContext(
    source = TabularReferenceField.class,
    target = PageDefinition.class
)
public class TabularReferenceFieldTableAddSelectorTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(TabularReferenceFieldTableAddSelectorTransformations.class);

    public TabularReferenceFieldTableAddSelectorTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Table Add Selector Page Definition ====================

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_TABLE_ADD_SELECTOR,
        description = "Transform ESM TabularReferenceField (TABLE) to UI PageDefinition for add selector"
    )
    @Greedy
    @Guard(method = "tableAddSelectorGuard")
    public TransformFunction<TabularReferenceField, PageDefinition> tableAddSelectorPageDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            EsmUtils esmUtils = ctx.getAttribute("esmUtils");

            PageDefinition target = ctx.createTarget(PageDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldTableAddSelectorPageDefinition");
            String pageName = EsmVisualElementExtensions.fqName(source) + "::TableAddSelectorPage";
            target.setName(pageName);
            // Add to application pages
            Application application = ctx.equivalent(actorType, Application.class);
            if (application != null) {
                application.getPages().add(target);
            }

            // Set container from target type's table - always create inline to avoid ctx.equivalent type conflicts
            var relationFeature = source.getRelationFeature();
            if (relationFeature != null && relationFeature.getMember() != null) {
                var member = relationFeature.getMember();
                var targetType = member.getTarget();
                if (targetType instanceof TransferObjectType) {
                    TransferObjectType tot = (TransferObjectType) targetType;
                    if (tot.getTable() != null) {
                        // Always create container inline since ctx.equivalent can return wrong type
                        PageContainer container = createPageContainer(tot, actorType, ctx);
                        target.setContainer(container);
                    }
                }

                // Set dataElement - create RelationType inline
                RelationType dataElement = createRelationType(source, actorType, esmUtils, ctx);
                target.setDataElement(dataElement);
            }

            // Set selector flags
            target.setIsSelector(true);
            target.setIsRelationSelector(true);

            // Set dialog properties
            target.setOpenInDialog(true);
            if (source.getSelectorDialogSize() != null) {
                target.setDialogSize(EsmDialogSizeExtensions.asUiDialogSize(source.getSelectorDialogSize()));
            } else {
                target.setDialogSize(DialogSize.MD);
            }

            LOG.debug("TableAddSelectorPageDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean tableAddSelectorGuard(org.eclipse.emf.ecore.EObject eObject,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof TabularReferenceField)) {
            return false;
        }
        TabularReferenceField source = (TabularReferenceField) eObject;

        // Must be table type and available
        boolean isTableType = EsmTabularReferenceFieldExtensions.isTableType(source);
        boolean isAvailable = EsmTabularReferenceFieldExtensions.isAvailable(source);
        if (!isTableType || !isAvailable) {
            LOG.debug("tableAddSelectorGuard: {} isTableType={} isAvailable={}", source.getName(), isTableType, isAvailable);
            return false;
        }

        // Must have transfer object type
        var tot = EsmVisualElementExtensions.getTransferObjectType(source);
        if (tot == null) {
            LOG.debug("tableAddSelectorGuard: {} transferObjectType is null", source.getName());
            return false;
        }

        // Check if add is supported
        var relationFeature = source.getRelationFeature();
        if (relationFeature == null || relationFeature.getMember() == null) {
            LOG.debug("tableAddSelectorGuard: {} relationFeature or member is null", source.getName());
            return false;
        }

        EsmUtils esmUtils = ctx.getAttribute("esmUtils");
        var member = relationFeature.getMember();

        // Check esmUtils.isAddReferenceSupported or cardinality conditions
        if (esmUtils != null && esmUtils.isAddReferenceSupported(member)) {
            LOG.debug("tableAddSelectorGuard: {} isAddReferenceSupported=true", source.getName());
            return true;
        }

        // Fallback to cardinality check: upper != 1 AND (lower < upper OR upper == -1)
        int upper = member.getUpper();
        int lower = member.getLower();
        LOG.debug("tableAddSelectorGuard: {} lower={} upper={}", source.getName(), lower, upper);
        if (upper != 1 && (lower < upper || upper == -1)) {
            // Also check if target has table defined
            var target = member.getTarget();
            if (target instanceof TransferObjectType) {
                TransferObjectType targetTot = (TransferObjectType) target;
                boolean hasTable = targetTot.getTable() != null;
                LOG.debug("tableAddSelectorGuard: {} target hasTable={}", source.getName(), hasTable);
                return hasTable;
            }
        }

        LOG.debug("tableAddSelectorGuard: {} returning false", source.getName());
        return false;
    }

    // ==================== Helper Methods ====================

    private PageContainer createPageContainer(TransferObjectType targetType, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        PageContainer container = ctx.createTarget(PageContainer.class);
        IdExtensions.setId(container, actorType.getName() + "/(esm/" + IdExtensions.getId(targetType.getTable()) + ")/TransferObjectTablePageContainer");
        container.setName(targetType.getName() + "::Table");
        // Note: The type is set via TransferObjectTablePageContainer transformation
        // t.type = UI!ui::PageContainerType#TABLE in ETL
        container.setType(hu.blackbelt.judo.meta.ui.PageContainerType.TABLE);
        return container;
    }

    private RelationType createRelationType(TabularReferenceField source, ActorType actorType,
            EsmUtils esmUtils, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        var relationFeature = source.getRelationFeature();
        var member = relationFeature.getMember();

        RelationType relationType = ctx.createTarget(RelationType.class);
        IdExtensions.setId(relationType, actorType.getName() + "/(esm/" + IdExtensions.getId(member) + ")/RelationType");
        relationType.setName(member.getName());
        relationType.setIsCollection(member.getUpper() == -1);
        relationType.setIsAccess(false);

        // Set target class type
        var targetType = member.getTarget();
        if (targetType instanceof TransferObjectType) {
            TransferObjectType tot = (TransferObjectType) targetType;
            hu.blackbelt.judo.meta.ui.data.ClassType classType = ctx.equivalent(tot, hu.blackbelt.judo.meta.ui.data.ClassType.class);
            relationType.setTarget(classType);
        }

        return relationType;
    }
}
