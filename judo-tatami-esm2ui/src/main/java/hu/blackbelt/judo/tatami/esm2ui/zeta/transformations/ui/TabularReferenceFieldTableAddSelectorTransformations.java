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

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.RELATION_TYPE;

import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.ReferenceTypedElement;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField;
import hu.blackbelt.judo.meta.ui.Action;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.DialogSize;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.meta.ui.data.RelationType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmClassExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmDialogSizeExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmRelationFeatureExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmTabularReferenceFieldExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmVisualElementExtensions;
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
 * Transformation rules for ESM TabularReferenceField (TABLE type) add selector.
 * Creates PageDefinition with Add, Back, Filter, and Range actions.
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
        name = TABULAR_REFERENCE_FIELD_TABLE_ADD_SELECTOR_PAGE_DEFINITION,
        description = "Transform ESM TabularReferenceField (TABLE) to UI PageDefinition for add selector"
    )
    @Lazy  // Triggered via equivalent() from other rules - matches ETL @lazy @greedy
    @Greedy  // When invoked, applies to all matching elements
    public TransformFunction<TabularReferenceField, PageDefinition> tableAddSelectorPageDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            EsmUtils esmUtils = ctx.getAttribute("esmUtils");
            String baseId = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")";

            // Get relation info
            var relationFeature = source.getRelationFeature();
            ReferenceTypedElement member = relationFeature != null ? relationFeature.getMember() : null;
            RelationFeature relFeature = member instanceof RelationFeature ? (RelationFeature) member : null;
            TransferObjectType targetTot = member != null && member.getTarget() instanceof TransferObjectType
                ? (TransferObjectType) member.getTarget() : null;

            // Check if dataElement (member) exists - required for PageDefinition
            if (member == null) {
                LOG.debug("Skipping TabularReferenceFieldTableAddSelectorPageDefinition for {} - no relation member",
                    EsmVisualElementExtensions.fqName(source));
                return null;
            }

            PageDefinition target = ctx.createTarget(PageDefinition.class, source, TABULAR_REFERENCE_FIELD_TABLE_ADD_SELECTOR_PAGE_DEFINITION);

            String pageName = EsmVisualElementExtensions.fqName(source) + "::TableAddSelectorPage";
            target.setName(pageName);

            // Set dataElement - use named equivalent for RelationType
            RelationType dataElement = (RelationType) ctx.equivalent(member, RELATION_TYPE);
            target.setDataElement(dataElement);

            // Add to application pages
            Application application = ctx.equivalent(actorType, APPLICATION);
            if (application != null) {
                application.getPages().add(target);
            }

            // Set container - ETL: t.container = s.relationFeature.getMember().target.table.equivalent("TransferObjectTablePageContainer")
            if (targetTot != null && targetTot.getTable() != null) {
                PageContainer container = ctx.equivalent(targetTot.getTable(), TRANSFER_OBJECT_TABLE_PAGE_CONTAINER);
                target.setContainer(container);
            }

            // Set selector flags
            target.setIsSelector(true);
            target.setIsRelationSelector(true);

            // Set dialog properties
            target.setOpenInDialog(true);
            // ETL: t.dialogSize = dialogSize.isDefined() ? dialogSize : UI!ui::DialogSize#MD
            DialogSize dialogSize = source.getSelectorDialogSize() != null
                    ? EsmDialogSizeExtensions.asUiDialogSize(source.getSelectorDialogSize()) : null;
            target.setDialogSize(dialogSize != null ? dialogSize : DialogSize.MD);

            // Create and add actions
            RelationType ownerDataElement = target.getDataElement() instanceof RelationType
                ? (RelationType) target.getDataElement() : null;

            // Add action
            Action addAction = createAddAction(source, member, ownerDataElement, actorType, ctx);
            target.getActions().add(addAction);

            // Back action
            Action backAction = createBackAction(source, member, ownerDataElement, actorType, ctx);
            target.getActions().add(backAction);

            // Filter action
            Action filterAction = createFilterAction(source, member, ownerDataElement, actorType, ctx);
            target.getActions().add(filterAction);

            // Range action (mapped to refresh)
            Action rangeAction = createRangeAction(source, member, ownerDataElement, actorType, ctx);
            target.getActions().add(rangeAction);

            // Note: Table::Create::Open action is NOT added here in the @Greedy rule.
            // In ETL, this action is added from calculateActions only when 'not isForm'.
            // Since this @Greedy rule doesn't know if we're in a Form context, the action
            // should be added from calculateActions in TabularReferenceFieldActionUtils.

            LOG.debug("TabularReferenceFieldTableAddSelectorPageDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean tableAddSelectorGuard(EObject eObject,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof TabularReferenceField)) {
            return false;
        }
        TabularReferenceField source = (TabularReferenceField) eObject;
        ActorType actorType = ctx.getAttribute("actorType");

        // Must be table type and available
        if (!EsmTabularReferenceFieldExtensions.isTableType(source)) {
            return false;
        }
        if (!EsmTabularReferenceFieldExtensions.isAvailable(source)) {
            return false;
        }

        // Must have transfer object type
        var tot = EsmVisualElementExtensions.getTransferObjectType(source);
        if (tot == null) {
            return false;
        }

        // Must be generated for this actor
        if (!EsmClassExtensions.isGenerated(tot, actorType)) {
            return false;
        }

        // Check if add is supported
        var relationFeature = source.getRelationFeature();
        if (relationFeature == null || relationFeature.getMember() == null) {
            return false;
        }

        ReferenceTypedElement member = relationFeature.getMember();

        // Must be multi-valued (upper == -1)
        if (member.getUpper() != -1) {
            return false;
        }

        // Check if add is supported
        if (member instanceof RelationFeature) {
            RelationFeature relFeature = (RelationFeature) member;
            EsmUtils esmUtils = ctx.getAttribute("esmUtils");
            if (!EsmRelationFeatureExtensions.isAddSupported(relFeature, esmUtils)) {
                return false;
            }
        }

        // Target must have table defined
        var target = member.getTarget();
        if (target instanceof TransferObjectType) {
            TransferObjectType targetTot = (TransferObjectType) target;
            if (targetTot.getTable() == null) {
                return false;
            }
        } else {
            return false;
        }

        return true;
    }

    // ==================== Action Creation Methods ====================

    private Action createAddAction(TabularReferenceField source, ReferenceTypedElement member,
            RelationType ownerDataElement, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, "TableAddSelectorAddAction");
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::Add");
        action.setOwnerDataElement(ownerDataElement);
        action.setTargetDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.relationFeature.getMember().target.table.equivalent("TransferObjectTableAddSelectorAddActionDefinition")
        if (member != null && member.getTarget() instanceof TransferObjectType) {
            TransferObjectType targetTot = (TransferObjectType) member.getTarget();
            if (targetTot.getTable() != null) {
                action.setActionDefinition(ctx.equivalent(targetTot.getTable(), TRANSFER_OBJECT_TABLE_ADD_SELECTOR_ADD_ACTION_DEFINITION));
            }
        }

        LOG.debug("TabularReferenceFieldTableAddSelectorAddAction: {}", action.getName());
        return action;
    }

    private Action createBackAction(TabularReferenceField source, ReferenceTypedElement member,
            RelationType ownerDataElement, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, "TableAddSelectorBackAction");
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::Back");
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.relationFeature.getMember().target.table.equivalent("TransferObjectTableBackActionDefinition")
        if (member != null && member.getTarget() instanceof TransferObjectType) {
            TransferObjectType targetTot = (TransferObjectType) member.getTarget();
            if (targetTot.getTable() != null) {
                action.setActionDefinition(ctx.equivalent(targetTot.getTable(), TRANSFER_OBJECT_TABLE_BACK_ACTION_DEFINITION));
            }
        }

        LOG.debug("TabularReferenceFieldTableAddSelectorBackAction: {}", action.getName());
        return action;
    }

    private Action createFilterAction(TabularReferenceField source, ReferenceTypedElement member,
            RelationType ownerDataElement, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, "TableAddSelectorFilterAction");
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::Table::Filter");
        action.setOwnerDataElement(ownerDataElement);
        action.setTargetDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.relationFeature.getMember().target.table.equivalent("TransferObjectTableTableFilterActionDefinition")
        if (member != null && member.getTarget() instanceof TransferObjectType) {
            TransferObjectType targetTot = (TransferObjectType) member.getTarget();
            if (targetTot.getTable() != null) {
                action.setActionDefinition(ctx.equivalent(targetTot.getTable(), TRANSFER_OBJECT_TABLE_TABLE_FILTER_ACTION_DEFINITION));
            }
        }

        LOG.debug("TabularReferenceFieldTableAddSelectorTableFilterAction: {}", action.getName());
        return action;
    }

    private Action createRangeAction(TabularReferenceField source, ReferenceTypedElement member,
            RelationType ownerDataElement, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, "TableAddSelectorRangeAction");
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::Table::Range");
        action.setOwnerDataElement(ownerDataElement);
        action.setTargetDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.relationFeature.getMember().target.table.equivalent("TransferObjectTableTableRefreshActionDefinition")
        if (member != null && member.getTarget() instanceof TransferObjectType) {
            TransferObjectType targetTot = (TransferObjectType) member.getTarget();
            if (targetTot.getTable() != null) {
                action.setActionDefinition(ctx.equivalent(targetTot.getTable(), TRANSFER_OBJECT_TABLE_TABLE_REFRESH_ACTION_DEFINITION));
            }
        }

        LOG.debug("TabularReferenceFieldTableAddSelectorTableRangeAction: {}", action.getName());
        return action;
    }

    // ==================== Add Selector Create/InlineCreate Action Rules ====================

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_TABLE_ADD_SELECTOR_TABLE_CREATE_OPEN_ACTION,
        description = "Create open action for add selector page"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, Action> tableAddSelectorTableCreateOpenAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, TABULAR_REFERENCE_FIELD_TABLE_ADD_SELECTOR_TABLE_CREATE_OPEN_ACTION);
            // ETL: t.name = s.fqName() + "::Table::Create::Open"
            action.setName(EsmVisualElementExtensions.fqName(source) + "::Table::Create::Open");

            // ETL: t.targetPageDefinition = s.relationFeature.getMember().equivalent("RelationFeatureForm")
            var relationFeature = source.getRelationFeature();
            ReferenceTypedElement member = relationFeature != null ? relationFeature.getMember() : null;
            if (member instanceof RelationFeature) {
                PageDefinition formPage = ctx.equivalent(member, RELATION_FEATURE_FORM);
                action.setTargetPageDefinition(formPage);
            }

            // ETL: t.actionDefinition = s.relationFeature.getMember().target.table.equivalent("TransferObjectTableCreateOpenActionDefinition")
            if (member != null && member.getTarget() instanceof TransferObjectType) {
                TransferObjectType targetTot = (TransferObjectType) member.getTarget();
                if (targetTot.getTable() != null) {
                    action.setActionDefinition(ctx.equivalent(targetTot.getTable(), TRANSFER_OBJECT_TABLE_CREATE_OPEN_ACTION_DEFINITION));
                }
            }

            LOG.debug("TabularReferenceFieldTableAddSelectorTableCreateOpenAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_TABLE_ADD_SELECTOR_TABLE_INLINE_CREATE_ROW_ACTION,
        description = "Inline create row action for add selector page"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, Action> tableAddSelectorTableInlineCreateRowAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, TABULAR_REFERENCE_FIELD_TABLE_ADD_SELECTOR_TABLE_INLINE_CREATE_ROW_ACTION);
            // ETL: t.name = s.fqName() + "::Inline::Create::Row"
            action.setName(EsmVisualElementExtensions.fqName(source) + "::Inline::Create::Row");

            // ETL: t.targetPageDefinition = s.relationFeature.getMember().equivalent("RelationFeatureForm")
            var relationFeature = source.getRelationFeature();
            ReferenceTypedElement member = relationFeature != null ? relationFeature.getMember() : null;
            if (member instanceof RelationFeature) {
                PageDefinition formPage = ctx.equivalent(member, RELATION_FEATURE_FORM);
                action.setTargetPageDefinition(formPage);
            }

            // ETL: t.actionDefinition = s.relationFeature.getMember().target.table.equivalent("TransferObjectTableInlineCreateRowActionDefinition")
            if (member != null && member.getTarget() instanceof TransferObjectType) {
                TransferObjectType targetTot = (TransferObjectType) member.getTarget();
                if (targetTot.getTable() != null) {
                    action.setActionDefinition(ctx.equivalent(targetTot.getTable(), TRANSFER_OBJECT_TABLE_INLINE_CREATE_ROW_ACTION_DEFINITION));
                }
            }

            LOG.debug("TabularReferenceFieldTableAddSelectorTableInlineCreateRowAction: {}", action.getName());
            return action;
        };
    }
}
