package hu.blackbelt.judo.tatami.esm2ui.zeta.transformations.structure;

/*-
 * #%L
 * Judo :: Tatami :: Esm2Ui
 * %%
 * Copyright (C) 2018 - 2025 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.ui.Action;
import hu.blackbelt.judo.meta.ui.UiFactory;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.BackActionDefinition;
import hu.blackbelt.judo.meta.ui.DialogSize;
import hu.blackbelt.judo.meta.ui.FilterActionDefinition;
import hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.meta.ui.SelectorRangeActionDefinition;
import hu.blackbelt.judo.meta.ui.SetActionDefinition;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.RelationType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmClassExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmDialogSizeExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmRelationFeatureExtensions;
import hu.blackbelt.judo.zeta.annotation.Greedy;
import hu.blackbelt.judo.zeta.annotation.Lazy;
import hu.blackbelt.judo.zeta.annotation.TransformRule;
import hu.blackbelt.judo.zeta.annotation.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.*;

/**
 * Transformation rules for ESM RelationFeature to UI PageDefinition (Set Selector pages).
 *
 * <p>ETL Source: transformations/ui/modules/structure/relationFeatureTableSetSelector.etl</p>
 */
@TransformationContext(
    source = RelationFeature.class,
    target = PageDefinition.class
)
public class RelationFeatureTableSetSelectorTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(RelationFeatureTableSetSelectorTransformations.class);

    public RelationFeatureTableSetSelectorTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Main Rule ====================

    @TransformRule(
        name = RELATION_FEATURE_TABLE_SET_SELECTOR_PAGE_DEFINITION,
        description = "Transform ESM RelationFeature to UI PageDefinition (Set Selector)"
    )
    @Lazy
    @Greedy
    public TransformFunction<RelationFeature, PageDefinition> relationFeatureTableSetSelectorPageDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            EsmUtils esmUtils = ctx.getAttribute("esmUtils");

            // Check for valid container BEFORE creating target
            TransferObjectType tot = (TransferObjectType) source.getTarget();
            if (tot.getTable() == null) {
                LOG.debug("Skipping RelationFeatureTableSetSelector for {} - no table defined", source.getName());
                return null;
            }

            // Try to get PageContainer - use named lookup, not class-based
            PageContainer container = ctx.equivalent(tot.getTable(), TRANSFER_OBJECT_TABLE_PAGE_CONTAINER);
            if (container == null) {
                LOG.debug("Skipping RelationFeatureTableSetSelector for {} - no valid PageContainer", source.getName());
                return null;
            }

            // Now create the target since we have a valid container
            PageDefinition target = ctx.createTarget(PageDefinition.class, source, RELATION_FEATURE_TABLE_SET_SELECTOR_PAGE_DEFINITION);

            String id = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/RelationFeatureTableSetSelectorPageDefinition";

            // Set name using anchor pattern
            String fqName = EsmRelationFeatureExtensions.fqName(source);
            target.setName(fqName + "::SetSelectorPage");

            // Set selector flags
            target.setIsSelector(true);
            target.setIsRelationSelector(true);

            // Set dialog properties
            target.setOpenInDialog(true);
            DialogSize dialogSize = tot.getTable().getSelectorDialogSize() != null
                    ? EsmDialogSizeExtensions.asUiDialogSize(tot.getTable().getSelectorDialogSize()) : null;
            target.setDialogSize(dialogSize != null ? dialogSize : DialogSize.MD);

            // Set container
            target.setContainer(container);

            // Set generateActionsHook if defined
            if (tot.getTable().isGenerateActionsHook()) {
                target.setGenerateActionsHook(true);
            }

            // Set dataElement - use named equivalent for RelationFeature
            RelationType relationType = (RelationType) ctx.equivalent(source, RELATION_TYPE);
            target.setDataElement(relationType);

            // Add to application pages
            Application application = ctx.equivalent(actorType, APPLICATION);
            if (application != null) {
                application.getPages().add(target);
            }

            // Add actions using @Lazy rules via ctx.equivalent() - matches ETL pattern
            // ETL: t.actions.add(s.equivalent("RelationFeatureTableSetSelectorSetAction"))
            Action setAction = ctx.equivalent(source, RELATION_FEATURE_TABLE_SET_SELECTOR_SET_ACTION);
            if (setAction != null) { target.getActions().add(setAction); }

            // ETL: t.actions.add(s.equivalent("RelationFeatureTableSetSelectorBackAction"))
            Action backAction = ctx.equivalent(source, RELATION_FEATURE_TABLE_SET_SELECTOR_BACK_ACTION);
            if (backAction != null) { target.getActions().add(backAction); }

            // ETL: t.actions.add(s.equivalent("RelationFeatureTableSetSelectorTableFilterAction"))
            Action filterAction = ctx.equivalent(source, RELATION_FEATURE_TABLE_SET_SELECTOR_FILTER_ACTION);
            if (filterAction != null) { target.getActions().add(filterAction); }

            // ETL: t.actions.add(s.equivalent("RelationFeatureTableSetSelectorTableRangeAction"))
            Action rangeAction = ctx.equivalent(source, RELATION_FEATURE_TABLE_SET_SELECTOR_RANGE_ACTION);
            if (rangeAction != null) { target.getActions().add(rangeAction); }

            // Create open action if create is supported and form is defined
            // ETL: if (s.getMember().isCreateSupported() and s.target.isFormDefined()) t.actions.add(s.equivalent("RelationFeatureTableSetSelectorCreateOpenAction"))
            if (esmUtils.isCreateSupported(source.getMember()) && EsmClassExtensions.isFormDefined(tot)) {
                Action createOpenAction = ctx.equivalent(source, RELATION_FEATURE_TABLE_SET_SELECTOR_CREATE_OPEN_ACTION);
                if (createOpenAction != null) { target.getActions().add(createOpenAction); }
            }

            LOG.debug("RelationFeatureTableSetSelectorPageDefinition [{}]", target.getName());
            return target;
        };
    }

    // ==================== Action Rules ====================

    @TransformRule(name = RELATION_FEATURE_TABLE_SET_SELECTOR_SET_ACTION, description = "Set action")
    @Lazy
    @Greedy
    public TransformFunction<RelationFeature, Action> relationFeatureTableSetSelectorSetAction() {
        return (source, ctx) -> createSetAction(source, ctx.getAttribute("actorType"), ctx);
    }

    @TransformRule(name = RELATION_FEATURE_TABLE_SET_SELECTOR_CREATE_OPEN_ACTION, description = "Create open action")
    @Lazy
    @Greedy
    public TransformFunction<RelationFeature, Action> relationFeatureTableSetSelectorCreateOpenAction() {
        return (source, ctx) -> createCreateOpenAction(source, ctx.getAttribute("actorType"), ctx);
    }

    @TransformRule(name = RELATION_FEATURE_TABLE_SET_SELECTOR_BACK_ACTION, description = "Back action")
    @Lazy
    @Greedy
    public TransformFunction<RelationFeature, Action> relationFeatureTableSetSelectorBackAction() {
        return (source, ctx) -> createBackAction(source, ctx.getAttribute("actorType"), ctx);
    }

    @TransformRule(name = RELATION_FEATURE_TABLE_SET_SELECTOR_RANGE_ACTION, description = "Range action")
    @Lazy
    @Greedy
    public TransformFunction<RelationFeature, Action> relationFeatureTableSetSelectorTableRangeAction() {
        return (source, ctx) -> createTableRangeAction(source, ctx.getAttribute("actorType"), ctx);
    }

    @TransformRule(name = RELATION_FEATURE_TABLE_SET_SELECTOR_FILTER_ACTION, description = "Filter action")
    @Lazy
    @Greedy
    public TransformFunction<RelationFeature, Action> relationFeatureTableSetSelectorTableFilterAction() {
        return (source, ctx) -> createTableFilterAction(source, ctx.getAttribute("actorType"), ctx);
    }

    // ==================== Helper Methods ====================

    private Action createSetAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, RELATION_FEATURE_TABLE_SET_SELECTOR_SET_ACTION);
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Set");
        action.setOwnerDataElement((RelationType) ctx.equivalent(source, RELATION_TYPE));

        // Create SetActionDefinition inline
        String actionDefId = ctx.buildSourceBasedId(source, "SetActionDefinition");
        SetActionDefinition actionDef = ctx.createTarget(SetActionDefinition.class, actionDefId);
        actionDef.setName(EsmRelationFeatureExtensions.fqName(source) + "::Set");
        actionDef.setSourceId(IdExtensions.getId(source));
        action.setActionDefinition(actionDef);

        LOG.debug("RelationFeatureTableSetSelectorSetAction: {}", action.getName());
        return action;
    }

    private Action createCreateOpenAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, RELATION_FEATURE_TABLE_SET_SELECTOR_CREATE_OPEN_ACTION);
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Create::Open");
        action.setOwnerDataElement((RelationType) ctx.equivalent(source, RELATION_TYPE));

        // Create OpenCreateFormActionDefinition inline
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        String actionDefId = ctx.buildSourceBasedId(source, "OpenCreateFormActionDefinition");
        OpenCreateFormActionDefinition actionDef = ctx.createTarget(OpenCreateFormActionDefinition.class, actionDefId);
        actionDef.setName(EsmRelationFeatureExtensions.fqName(source) + "::Create::Open");
        actionDef.setSourceId(IdExtensions.getId(source));
        ClassType classType = ctx.equivalent(tot, CLASS_TYPE);
        actionDef.setTargetType(classType);
        action.setActionDefinition(actionDef);

        LOG.debug("RelationFeatureTableSetSelectorCreateOpenAction: {}", action.getName());
        return action;
    }

    private Action createBackAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, RELATION_FEATURE_TABLE_SET_SELECTOR_BACK_ACTION);
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Back");
        action.setOwnerDataElement((RelationType) ctx.equivalent(source, RELATION_TYPE));

        // Set actionDefinition from TransferObjectTable
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        if (tot.getTable() != null) {
            BackActionDefinition actionDef = ctx.equivalent(tot.getTable(), TRANSFER_OBJECT_TABLE_BACK_ACTION_DEFINITION);
            action.setActionDefinition(actionDef);
        }

        LOG.debug("RelationFeatureTableSetSelectorBackAction: {}", action.getName());
        return action;
    }

    private Action createTableRangeAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, RELATION_FEATURE_TABLE_SET_SELECTOR_RANGE_ACTION);
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Table::Range");
        RelationType relationType = (RelationType) ctx.equivalent(source, RELATION_TYPE);
        action.setOwnerDataElement(relationType);
        action.setTargetDataElement(relationType);

        // Create SelectorRangeActionDefinition inline
        String actionDefId = ctx.buildSourceBasedId(source, "SelectorRangeActionDefinition");
        SelectorRangeActionDefinition actionDef = ctx.createTarget(SelectorRangeActionDefinition.class, actionDefId);
        actionDef.setName(EsmRelationFeatureExtensions.fqName(source) + "::Table::Range");
        actionDef.setSourceId(IdExtensions.getId(source));
        action.setActionDefinition(actionDef);

        LOG.debug("RelationFeatureTableSetSelectorTableRangeAction: {}", action.getName());
        return action;
    }

    private Action createTableFilterAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, RELATION_FEATURE_TABLE_SET_SELECTOR_FILTER_ACTION);
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Table::Filter");
        RelationType relationType = (RelationType) ctx.equivalent(source, RELATION_TYPE);
        action.setOwnerDataElement(relationType);
        action.setTargetDataElement(relationType);

        // Set actionDefinition from TransferObjectTable
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        if (tot.getTable() != null) {
            FilterActionDefinition actionDef = ctx.equivalent(tot.getTable(), TRANSFER_OBJECT_TABLE_TABLE_FILTER_ACTION_DEFINITION);
            action.setActionDefinition(actionDef);
        }

        LOG.debug("RelationFeatureTableSetSelectorTableFilterAction: {}", action.getName());
        return action;
    }
}
