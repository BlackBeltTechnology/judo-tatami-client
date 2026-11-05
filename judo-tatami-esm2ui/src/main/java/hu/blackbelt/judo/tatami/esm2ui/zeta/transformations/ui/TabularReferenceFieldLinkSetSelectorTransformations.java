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

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.*;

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
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmClassExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmDialogSizeExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmRelationFeatureExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmTabularReferenceFieldExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmVisualElementExtensions;
import hu.blackbelt.judo.zeta.annotation.Greedy;
import hu.blackbelt.judo.zeta.annotation.Guard;
import hu.blackbelt.judo.zeta.annotation.Lazy;
import hu.blackbelt.judo.zeta.annotation.TransformRule;
import hu.blackbelt.judo.zeta.annotation.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
import org.eclipse.emf.ecore.EObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Transformation rules for ESM TabularReferenceField (LINK type) set selector.
 * Creates PageDefinition with Set, Back, Filter, Range, CreateOpen and InlineCreateRow actions.
 *
 * <p>ETL Source: transformations/ui/modules/ui/tabularReferenceFieldLinkSetSelector.etl</p>
 */
@TransformationContext(
    source = TabularReferenceField.class,
    target = PageDefinition.class
)
public class TabularReferenceFieldLinkSetSelectorTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(TabularReferenceFieldLinkSetSelectorTransformations.class);

    public TabularReferenceFieldLinkSetSelectorTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Link Set Selector Page Definition ====================

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_PAGE_DEFINITION,
        description = "Transform ESM TabularReferenceField (LINK) to UI PageDefinition for set selector"
    )
    @Lazy  // Triggered via equivalent() from other rules - matches ETL @lazy @greedy
    @Greedy  // When invoked, applies to all matching elements
    @Guard(method = "linkSetSelectorGuard")
    public TransformFunction<TabularReferenceField, PageDefinition> linkSetSelectorPageDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            // Get relation info
            var relationFeature = source.getRelationFeature();
            ReferenceTypedElement member = relationFeature != null ? relationFeature.getMember() : null;
            TransferObjectType targetTot = member != null && member.getTarget() instanceof TransferObjectType
                ? (TransferObjectType) member.getTarget() : null;

            // Check if dataElement (member) exists - required for PageDefinition
            if (member == null) {
                LOG.debug("Skipping TabularReferenceFieldLinkSetSelectorPageDefinition for {} - no relation member",
                    EsmVisualElementExtensions.fqName(source));
                return null;
            }

            PageDefinition target = ctx.createTarget(PageDefinition.class, source, TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_PAGE_DEFINITION);

            String pageName = EsmVisualElementExtensions.fqName(source) + "::LinkSetSelectorPage";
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

            // Add actions via ctx.equivalent() so each gets its own XMI ID matching ETL
            target.getActions().add(ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_SET_ACTION));
            target.getActions().add(ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_BACK_ACTION));
            target.getActions().add(ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_TABLE_FILTER_ACTION));
            target.getActions().add(ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_TABLE_RANGE_ACTION));

            LOG.debug("TabularReferenceFieldLinkSetSelectorPageDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Set Action ====================

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_SET_ACTION,
        description = "Set action for link set selector page"
    )
    @Lazy
    @Greedy
    @Guard(method = "linkSetSelectorGuard")
    public TransformFunction<TabularReferenceField, Action> linkSetSelectorSetAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_SET_ACTION);
            action.setName(EsmVisualElementExtensions.fqName(source) + "::Set");

            var relationFeature = source.getRelationFeature();
            ReferenceTypedElement member = relationFeature != null ? relationFeature.getMember() : null;

            // ETL: t.ownerDataElement = s.relationFeature.getMember().mapRelationType(s.getTransferObjectType().equivalent("ClassType"))
            // ETL: t.targetDataElement = same
            RelationType dataElement = member != null ? (RelationType) ctx.equivalent(member, RELATION_TYPE) : null;
            action.setOwnerDataElement(dataElement);
            action.setTargetDataElement(dataElement);

            // ETL: t.actionDefinition = s.relationFeature.getMember().target.table.equivalent("TransferObjectTableSetSelectorSetActionDefinition")
            if (member != null && member.getTarget() instanceof TransferObjectType) {
                TransferObjectType targetTot = (TransferObjectType) member.getTarget();
                if (targetTot.getTable() != null) {
                    action.setActionDefinition(ctx.equivalent(targetTot.getTable(), TRANSFER_OBJECT_TABLE_SET_SELECTOR_SET_ACTION_DEFINITION));
                }
            }

            LOG.debug("TabularReferenceFieldLinkSetSelectorSetAction: {}", action.getName());
            return action;
        };
    }

    // ==================== Back Action ====================

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_BACK_ACTION,
        description = "Back action for link set selector page"
    )
    @Lazy
    @Greedy
    @Guard(method = "linkSetSelectorGuard")
    public TransformFunction<TabularReferenceField, Action> linkSetSelectorBackAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_BACK_ACTION);
            action.setName(EsmVisualElementExtensions.fqName(source) + "::Back");

            var relationFeature = source.getRelationFeature();
            ReferenceTypedElement member = relationFeature != null ? relationFeature.getMember() : null;

            // ETL: t.ownerDataElement = s.relationFeature.getMember().mapRelationType(s.getTransferObjectType().equivalent("ClassType"))
            RelationType dataElement = member != null ? (RelationType) ctx.equivalent(member, RELATION_TYPE) : null;
            action.setOwnerDataElement(dataElement);

            // ETL: t.actionDefinition = s.relationFeature.getMember().target.table.equivalent("TransferObjectTableBackActionDefinition")
            if (member != null && member.getTarget() instanceof TransferObjectType) {
                TransferObjectType targetTot = (TransferObjectType) member.getTarget();
                if (targetTot.getTable() != null) {
                    action.setActionDefinition(ctx.equivalent(targetTot.getTable(), TRANSFER_OBJECT_TABLE_BACK_ACTION_DEFINITION));
                }
            }

            LOG.debug("TabularReferenceFieldLinkSetSelectorBackAction: {}", action.getName());
            return action;
        };
    }

    // ==================== Table Filter Action ====================

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_TABLE_FILTER_ACTION,
        description = "Table filter action for link set selector page"
    )
    @Lazy
    @Greedy
    @Guard(method = "linkSetSelectorGuard")
    public TransformFunction<TabularReferenceField, Action> linkSetSelectorTableFilterAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_TABLE_FILTER_ACTION);
            action.setName(EsmVisualElementExtensions.fqName(source) + "::Table::Filter");

            var relationFeature = source.getRelationFeature();
            ReferenceTypedElement member = relationFeature != null ? relationFeature.getMember() : null;

            RelationType dataElement = member != null ? (RelationType) ctx.equivalent(member, RELATION_TYPE) : null;
            action.setOwnerDataElement(dataElement);
            action.setTargetDataElement(dataElement);

            // ETL: t.actionDefinition = s.relationFeature.getMember().target.table.equivalent("TransferObjectTableTableFilterActionDefinition")
            if (member != null && member.getTarget() instanceof TransferObjectType) {
                TransferObjectType targetTot = (TransferObjectType) member.getTarget();
                if (targetTot.getTable() != null) {
                    action.setActionDefinition(ctx.equivalent(targetTot.getTable(), TRANSFER_OBJECT_TABLE_TABLE_FILTER_ACTION_DEFINITION));
                }
            }

            LOG.debug("TabularReferenceFieldLinkSetSelectorTableFilterAction: {}", action.getName());
            return action;
        };
    }

    // ==================== Table Range Action ====================

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_TABLE_RANGE_ACTION,
        description = "Table range action for link set selector page"
    )
    @Lazy
    @Greedy
    @Guard(method = "linkSetSelectorGuard")
    public TransformFunction<TabularReferenceField, Action> linkSetSelectorTableRangeAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_TABLE_RANGE_ACTION);
            action.setName(EsmVisualElementExtensions.fqName(source) + "::Table::Range");

            var relationFeature = source.getRelationFeature();
            ReferenceTypedElement member = relationFeature != null ? relationFeature.getMember() : null;

            RelationType dataElement = member != null ? (RelationType) ctx.equivalent(member, RELATION_TYPE) : null;
            action.setOwnerDataElement(dataElement);
            action.setTargetDataElement(dataElement);

            // ETL: t.actionDefinition = s.relationFeature.getMember().target.table.equivalent("TransferObjectTableTableRefreshActionDefinition")
            // (range action is mapped to refresh in ETL)
            if (member != null && member.getTarget() instanceof TransferObjectType) {
                TransferObjectType targetTot = (TransferObjectType) member.getTarget();
                if (targetTot.getTable() != null) {
                    action.setActionDefinition(ctx.equivalent(targetTot.getTable(), TRANSFER_OBJECT_TABLE_TABLE_REFRESH_ACTION_DEFINITION));
                }
            }

            LOG.debug("TabularReferenceFieldLinkSetSelectorTableRangeAction: {}", action.getName());
            return action;
        };
    }

    // ==================== Table Create::Open Action ====================

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_TABLE_CREATE_OPEN_ACTION,
        description = "Create open action for link set selector page"
    )
    @Lazy
    @Greedy
    @Guard(method = "linkSetSelectorGuard")
    public TransformFunction<TabularReferenceField, Action> linkSetSelectorTableCreateOpenAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_TABLE_CREATE_OPEN_ACTION);
            // ETL: t.name = s.fqName() + "::Table::Create::Open"
            action.setName(EsmVisualElementExtensions.fqName(source) + "::Table::Create::Open");

            var relationFeature = source.getRelationFeature();
            ReferenceTypedElement member = relationFeature != null ? relationFeature.getMember() : null;

            // ETL: t.targetPageDefinition = s.relationFeature.getMember().equivalent("RelationFeatureForm")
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

            LOG.debug("TabularReferenceFieldLinkSetSelectorTableCreateOpenAction: {}", action.getName());
            return action;
        };
    }

    // ==================== Table Inline Create Row Action ====================

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_TABLE_INLINE_CREATE_ROW_ACTION,
        description = "Inline create row action for link set selector page"
    )
    @Lazy
    @Greedy
    @Guard(method = "linkSetSelectorGuard")
    public TransformFunction<TabularReferenceField, Action> linkSetSelectorTableInlineCreateRowAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_TABLE_INLINE_CREATE_ROW_ACTION);
            // ETL: t.name = s.fqName() + "::Inline::Create::Row"
            action.setName(EsmVisualElementExtensions.fqName(source) + "::Inline::Create::Row");

            var relationFeature = source.getRelationFeature();
            ReferenceTypedElement member = relationFeature != null ? relationFeature.getMember() : null;

            // ETL: t.targetPageDefinition = s.relationFeature.getMember().equivalent("RelationFeatureForm")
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

            LOG.debug("TabularReferenceFieldLinkSetSelectorTableInlineCreateRowAction: {}", action.getName());
            return action;
        };
    }

    // ==================== Guard Methods ====================

    public boolean linkSetSelectorGuard(EObject eObject,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof TabularReferenceField)) {
            return false;
        }
        TabularReferenceField source = (TabularReferenceField) eObject;
        ActorType actorType = ctx.getAttribute("actorType");

        // Must be link type and available
        if (!EsmTabularReferenceFieldExtensions.isLinkType(source)) {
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

        // Check if relation feature exists
        var relationFeature = source.getRelationFeature();
        if (relationFeature == null || relationFeature.getMember() == null) {
            return false;
        }

        ReferenceTypedElement member = relationFeature.getMember();

        // Must be single-valued (upper == 1) for link type
        if (member.getUpper() != 1) {
            return false;
        }

        // Check if set is supported
        if (member instanceof RelationFeature) {
            RelationFeature relFeature = (RelationFeature) member;
            EsmUtils esmUtils = ctx.getAttribute("esmUtils");
            if (!EsmRelationFeatureExtensions.isSetSupported(relFeature, esmUtils)) {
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

}
