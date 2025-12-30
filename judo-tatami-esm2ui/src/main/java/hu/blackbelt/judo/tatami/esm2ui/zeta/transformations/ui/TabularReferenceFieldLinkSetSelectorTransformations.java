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
import hu.blackbelt.judo.meta.esm.structure.ReferenceTypedElement;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField;
import hu.blackbelt.judo.meta.ui.Action;
import hu.blackbelt.judo.meta.ui.UiFactory;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.BackActionDefinition;
import hu.blackbelt.judo.meta.ui.DialogSize;
import hu.blackbelt.judo.meta.ui.FilterActionDefinition;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.meta.ui.PageContainerType;
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.meta.ui.RefreshActionDefinition;
import hu.blackbelt.judo.meta.ui.SetActionDefinition;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.RelationType;
import hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmReferenceTypedElementExtensions;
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

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.*;

/**
 * Transformation rules for ESM TabularReferenceField (LINK type) set selector.
 * Creates PageDefinition with Set, Back, Filter, and Range actions.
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
        name = TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR,
        description = "Transform ESM TabularReferenceField (LINK) to UI PageDefinition for set selector"
    )
    @Greedy
    @Guard(method = "linkSetSelectorGuard")
    public TransformFunction<TabularReferenceField, PageDefinition> linkSetSelectorPageDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            String baseId = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")";

            // Get relation info
            var relationFeature = source.getRelationFeature();
            ReferenceTypedElement member = relationFeature != null ? relationFeature.getMember() : null;
            RelationFeature relFeature = member instanceof RelationFeature ? (RelationFeature) member : null;
            TransferObjectType targetTot = member != null && member.getTarget() instanceof TransferObjectType
                ? (TransferObjectType) member.getTarget() : null;

            // Check if dataElement (member) exists - required for PageDefinition
            if (member == null) {
                LOG.debug("Skipping TabularReferenceFieldLinkSetSelectorPageDefinition for {} - no relation member",
                    EsmVisualElementExtensions.fqName(source));
                return null;
            }

            PageDefinition target = ctx.createTarget(PageDefinition.class);
            IdExtensions.setId(target, baseId + "/TabularReferenceFieldLinkSetSelectorPageDefinition");

            String pageName = EsmVisualElementExtensions.fqName(source) + "::LinkSetSelectorPage";
            target.setName(pageName);

            // Set dataElement - create RelationType (required, verified above)
            RelationType dataElement = createRelationType(source, member, actorType, ctx);
            target.setDataElement(dataElement);

            // Add to application pages
            Application application = ctx.equivalent(actorType, Application.class);
            if (application != null) {
                application.getPages().add(target);
            }

            // Set container from target type's table
            if (targetTot != null && targetTot.getTable() != null) {
                PageContainer container = createPageContainer(targetTot, actorType, ctx);
                target.setContainer(container);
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

            // Create and add actions
            RelationType ownerDataElement = target.getDataElement() instanceof RelationType
                ? (RelationType) target.getDataElement() : null;

            // Set action
            Action setAction = createSetAction(source, member, ownerDataElement, actorType, ctx);
            target.getActions().add(setAction);

            // Back action
            Action backAction = createBackAction(source, member, ownerDataElement, actorType, ctx);
            target.getActions().add(backAction);

            // Filter action
            Action filterAction = createFilterAction(source, member, ownerDataElement, actorType, ctx);
            target.getActions().add(filterAction);

            // Range action (mapped to refresh)
            Action rangeAction = createRangeAction(source, member, ownerDataElement, actorType, ctx);
            target.getActions().add(rangeAction);

            LOG.debug("TabularReferenceFieldLinkSetSelectorPageDefinition: {}", target.getName());
            return target;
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

    // ==================== Action Creation Methods ====================

    private Action createSetAction(TabularReferenceField source, ReferenceTypedElement member,
            RelationType ownerDataElement, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkSetSelectorSetAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::Set");
        action.setOwnerDataElement(ownerDataElement);
        action.setTargetDataElement(ownerDataElement);

        // Create action definition inline
        SetActionDefinition actionDef = ctx.createTarget(SetActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkSetSelectorSetActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::SetSelector::Set");
        if (member != null && member.getTarget() instanceof TransferObjectType) {
            TransferObjectType targetTot = (TransferObjectType) member.getTarget();
            ClassType classType = ctx.equivalent(targetTot, ClassType.class);
            actionDef.setTargetType(classType);
        }
        action.setActionDefinition(actionDef);

        LOG.debug("TabularReferenceFieldLinkSetSelectorSetAction: {}", action.getName());
        return action;
    }

    private Action createBackAction(TabularReferenceField source, ReferenceTypedElement member,
            RelationType ownerDataElement, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkSetSelectorBackAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::Back");
        action.setOwnerDataElement(ownerDataElement);

        // Create action definition inline
        BackActionDefinition actionDef = ctx.createTarget(BackActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkSetSelectorBackActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::SetSelector::Back");
        action.setActionDefinition(actionDef);

        LOG.debug("TabularReferenceFieldLinkSetSelectorBackAction: {}", action.getName());
        return action;
    }

    private Action createFilterAction(TabularReferenceField source, ReferenceTypedElement member,
            RelationType ownerDataElement, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkSetSelectorTableFilterAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::Table::Filter");
        action.setOwnerDataElement(ownerDataElement);
        action.setTargetDataElement(ownerDataElement);

        // Create action definition inline
        FilterActionDefinition actionDef = ctx.createTarget(FilterActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkSetSelectorTableFilterActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::SetSelector::Filter");
        action.setActionDefinition(actionDef);

        LOG.debug("TabularReferenceFieldLinkSetSelectorTableFilterAction: {}", action.getName());
        return action;
    }

    private Action createRangeAction(TabularReferenceField source, ReferenceTypedElement member,
            RelationType ownerDataElement, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkSetSelectorTableRangeAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::Table::Range");
        action.setOwnerDataElement(ownerDataElement);
        action.setTargetDataElement(ownerDataElement);

        // Create action definition inline (mapped to refresh as per ETL comment)
        RefreshActionDefinition actionDef = ctx.createTarget(RefreshActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkSetSelectorTableRangeActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::SetSelector::Range");
        action.setActionDefinition(actionDef);

        LOG.debug("TabularReferenceFieldLinkSetSelectorTableRangeAction: {}", action.getName());
        return action;
    }

    private Action createTableCreateOpenAction(TabularReferenceField source, ReferenceTypedElement member,
            RelationFeature relFeature, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkSetSelectorTableCreateOpenAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::Table::Create::Open");

        // Get target page definition - RelationFeatureForm
        PageDefinition formPage = ctx.equivalent(relFeature, PageDefinition.class);
        action.setTargetPageDefinition(formPage);

        // Create action definition - OpenCreateFormActionDefinition
        OpenCreateFormActionDefinition actionDef = ctx.createTarget(OpenCreateFormActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkSetSelectorTableCreateOpenActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::SetSelector::Create::Open");

        // Set target type from the target TransferObjectType's table
        if (member.getTarget() instanceof TransferObjectType) {
            TransferObjectType targetTot = (TransferObjectType) member.getTarget();
            if (targetTot.getTable() != null) {
                OpenCreateFormActionDefinition tableActionDef = ctx.equivalent(targetTot.getTable(), OpenCreateFormActionDefinition.class);
                if (tableActionDef != null) {
                    action.setActionDefinition(tableActionDef);
                } else {
                    action.setActionDefinition(actionDef);
                }
            } else {
                action.setActionDefinition(actionDef);
            }
        } else {
            action.setActionDefinition(actionDef);
        }

        LOG.debug("TabularReferenceFieldLinkSetSelectorTableCreateOpenAction: {}", action.getName());
        return action;
    }

    // ==================== Helper Methods ====================

    private PageContainer createPageContainer(TransferObjectType targetType, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        PageContainer container = ctx.createTarget(PageContainer.class);
        IdExtensions.setId(container, actorType.getName() + "/(esm/" + IdExtensions.getId(targetType.getTable()) + ")/TabularReferenceFieldLinkSetSelectorPageContainer");
        container.setName(targetType.getName() + "::SetSelector::Table");
        container.setType(PageContainerType.TABLE);
        return container;
    }

    private RelationType createRelationType(TabularReferenceField source, ReferenceTypedElement member,
            ActorType actorType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        RelationType relationType = ctx.createTarget(RelationType.class);
        IdExtensions.setId(relationType, actorType.getName() + "/(esm/" + IdExtensions.getId(member) + ")/TabularReferenceFieldLinkSetSelectorRelationType");
        relationType.setName(member.getName());
        relationType.setIsCollection(member.getUpper() == -1);
        relationType.setIsAccess(false);

        // Set target class type
        if (member.getTarget() instanceof TransferObjectType) {
            TransferObjectType tot = (TransferObjectType) member.getTarget();
            ClassType classType = ctx.equivalent(tot, ClassType.class);
            relationType.setTarget(classType);
        }

        return relationType;
    }
}
