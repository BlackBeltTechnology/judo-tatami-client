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
import hu.blackbelt.judo.meta.ui.AddActionDefinition;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.BackActionDefinition;
import hu.blackbelt.judo.meta.ui.DialogSize;
import hu.blackbelt.judo.meta.ui.FilterActionDefinition;
import hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.meta.ui.PageContainerType;
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.meta.ui.RefreshActionDefinition;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.RelationType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmClassExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmDialogSizeExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmReferenceTypedElementExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmRelationFeatureExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmTabularReferenceFieldExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmVisualElementExtensions;
import hu.blackbelt.judo.zeta.annotation.Greedy;
import hu.blackbelt.judo.zeta.annotation.Guard;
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
        name = TABULAR_REFERENCE_FIELD_TABLE_ADD_SELECTOR,
        description = "Transform ESM TabularReferenceField (TABLE) to UI PageDefinition for add selector"
    )
    @Greedy
    @Guard(method = "tableAddSelectorGuard")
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

            PageDefinition target = ctx.createTarget(PageDefinition.class);
            IdExtensions.setId(target, baseId + "/TabularReferenceFieldTableAddSelectorPageDefinition");

            String pageName = EsmVisualElementExtensions.fqName(source) + "::TableAddSelectorPage";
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

            // Table::Create::Open action - added to selector page when:
            // - target form is defined
            // - create is supported
            // - NOT inline editable
            // ETL: if (relation.target.isFormDefined() and relation.isCreateSupported() and not self.isInlineEditable)
            if (targetTot != null && EsmClassExtensions.isFormDefined(targetTot)
                    && (relFeature != null && EsmReferenceTypedElementExtensions.isCreateSupported(relFeature, esmUtils))
                    && !source.isIsInlineEditable()) {
                Action createOpenAction = createTableCreateOpenAction(source, member, relFeature, ownerDataElement, actorType, ctx);
                target.getActions().add(createOpenAction);
            }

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
        Action action = ctx.createTarget(Action.class);
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldTableAddSelectorAddAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::Add");
        action.setOwnerDataElement(ownerDataElement);
        action.setTargetDataElement(ownerDataElement);

        // Create action definition inline
        AddActionDefinition actionDef = ctx.createTarget(AddActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldTableAddSelectorAddActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::AddSelector::Add");
        if (member != null && member.getTarget() instanceof TransferObjectType) {
            TransferObjectType targetTot = (TransferObjectType) member.getTarget();
            ClassType classType = ctx.equivalent(targetTot, ClassType.class);
            actionDef.setTargetType(classType);
        }
        action.setActionDefinition(actionDef);

        LOG.debug("TabularReferenceFieldTableAddSelectorAddAction: {}", action.getName());
        return action;
    }

    private Action createBackAction(TabularReferenceField source, ReferenceTypedElement member,
            RelationType ownerDataElement, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldTableAddSelectorBackAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::Back");
        action.setOwnerDataElement(ownerDataElement);

        // Create action definition inline
        BackActionDefinition actionDef = ctx.createTarget(BackActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldTableAddSelectorBackActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::AddSelector::Back");
        action.setActionDefinition(actionDef);

        LOG.debug("TabularReferenceFieldTableAddSelectorBackAction: {}", action.getName());
        return action;
    }

    private Action createFilterAction(TabularReferenceField source, ReferenceTypedElement member,
            RelationType ownerDataElement, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldTableAddSelectorTableFilterAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::Table::Filter");
        action.setOwnerDataElement(ownerDataElement);
        action.setTargetDataElement(ownerDataElement);

        // Create action definition inline
        FilterActionDefinition actionDef = ctx.createTarget(FilterActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldTableAddSelectorTableFilterActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::AddSelector::Filter");
        action.setActionDefinition(actionDef);

        LOG.debug("TabularReferenceFieldTableAddSelectorTableFilterAction: {}", action.getName());
        return action;
    }

    private Action createRangeAction(TabularReferenceField source, ReferenceTypedElement member,
            RelationType ownerDataElement, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldTableAddSelectorTableRangeAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::Table::Range");
        action.setOwnerDataElement(ownerDataElement);
        action.setTargetDataElement(ownerDataElement);

        // Create action definition inline (mapped to refresh as per ETL comment)
        RefreshActionDefinition actionDef = ctx.createTarget(RefreshActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldTableAddSelectorTableRangeActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::AddSelector::Range");
        action.setActionDefinition(actionDef);

        LOG.debug("TabularReferenceFieldTableAddSelectorTableRangeAction: {}", action.getName());
        return action;
    }

    // ==================== Helper Methods ====================

    private PageContainer createPageContainer(TransferObjectType targetType, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        PageContainer container = ctx.createTarget(PageContainer.class);
        IdExtensions.setId(container, actorType.getName() + "/(esm/" + IdExtensions.getId(targetType.getTable()) + ")/TabularReferenceFieldTableAddSelectorPageContainer");
        container.setName(targetType.getName() + "::AddSelector::Table");
        container.setType(PageContainerType.TABLE);
        return container;
    }

    private RelationType createRelationType(TabularReferenceField source, ReferenceTypedElement member,
            ActorType actorType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        RelationType relationType = ctx.createTarget(RelationType.class);
        IdExtensions.setId(relationType, actorType.getName() + "/(esm/" + IdExtensions.getId(member) + ")/TabularReferenceFieldTableAddSelectorRelationType");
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

    private Action createTableCreateOpenAction(TabularReferenceField source, ReferenceTypedElement member,
            RelationFeature relFeature, RelationType ownerDataElement, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldTableAddSelectorTableCreateOpenAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::Table::Create::Open");
        action.setOwnerDataElement(ownerDataElement);
        action.setTargetDataElement(ownerDataElement);

        // Create action definition
        OpenCreateFormActionDefinition actionDef = ctx.createTarget(OpenCreateFormActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldTableAddSelectorTableCreateOpenActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::AddSelector::CreateOpen");
        if (member != null && member.getTarget() instanceof TransferObjectType) {
            TransferObjectType targetTot = (TransferObjectType) member.getTarget();
            ClassType classType = ctx.equivalent(targetTot, ClassType.class);
            actionDef.setTargetType(classType);
        }
        action.setActionDefinition(actionDef);

        // Set target page definition to RelationFeatureForm
        // ETL: t.targetPageDefinition = s.relationFeature.getMember().equivalent("RelationFeatureForm")
        if (relFeature != null) {
            try {
                PageDefinition formPage = ctx.equivalent(relFeature, PageDefinition.class);
                action.setTargetPageDefinition(formPage);
            } catch (Exception e) {
                LOG.debug("Could not get RelationFeatureForm for {}: {}", relFeature.getName(), e.getMessage());
            }
        }

        LOG.debug("TabularReferenceFieldTableAddSelectorTableCreateOpenAction: {}", action.getName());
        return action;
    }
}
