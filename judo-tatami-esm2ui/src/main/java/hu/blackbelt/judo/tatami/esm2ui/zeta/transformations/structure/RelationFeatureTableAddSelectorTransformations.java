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
import hu.blackbelt.judo.meta.ui.AddActionDefinition;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.BackActionDefinition;
import hu.blackbelt.judo.meta.ui.DialogSize;
import hu.blackbelt.judo.meta.ui.FilterActionDefinition;
import hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.meta.ui.PageDefinition;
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
 * Transformation rules for ESM RelationFeature to UI PageDefinition (Add Selector pages).
 *
 * <p>ETL Source: transformations/ui/modules/structure/relationFeatureTableAddSelector.etl</p>
 */
@TransformationContext(
    source = RelationFeature.class,
    target = PageDefinition.class
)
public class RelationFeatureTableAddSelectorTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(RelationFeatureTableAddSelectorTransformations.class);

    public RelationFeatureTableAddSelectorTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Main Rule ====================

    @TransformRule(
        name = RELATION_FEATURE_TABLE_ADD_SELECTOR_PAGE_DEFINITION,
        description = "Transform ESM RelationFeature to UI PageDefinition (Add Selector)"
    )
    @Lazy
    @Greedy
    public TransformFunction<RelationFeature, PageDefinition> relationFeatureTableAddSelectorPageDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            EsmUtils esmUtils = ctx.getAttribute("esmUtils");

            // Check for valid container BEFORE creating target
            TransferObjectType tot = (TransferObjectType) source.getTarget();
            if (tot.getTable() == null) {
                LOG.debug("Skipping RelationFeatureTableAddSelector for {} - no table defined", source.getName());
                return null;
            }

            // Try to get PageContainer - use named lookup, not class-based
            PageContainer container = ctx.equivalent(tot.getTable(), TRANSFER_OBJECT_TABLE_PAGE_CONTAINER);
            if (container == null) {
                LOG.debug("Skipping RelationFeatureTableAddSelector for {} - no valid PageContainer", source.getName());
                return null;
            }

            // Now create the target since we have a valid container
            PageDefinition target = ctx.createTarget(PageDefinition.class, source, RELATION_FEATURE_TABLE_ADD_SELECTOR_PAGE_DEFINITION);

            String id = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/RelationFeatureTableAddSelectorPageDefinition";

            // Set name using anchor pattern
            String fqName = EsmRelationFeatureExtensions.fqName(source);
            target.setName(fqName + "::AddSelectorPage");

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
            // ETL: t.actions.add(s.equivalent("RelationFeatureTableAddSelectorAddAction"))
            Action addAction = ctx.equivalent(source, RELATION_FEATURE_TABLE_ADD_SELECTOR_ADD_ACTION);
            if (addAction != null) { target.getActions().add(addAction); }

            // ETL: t.actions.add(s.equivalent("RelationFeatureTableAddSelectorBackAction"))
            Action backAction = ctx.equivalent(source, RELATION_FEATURE_TABLE_ADD_SELECTOR_BACK_ACTION);
            if (backAction != null) { target.getActions().add(backAction); }

            // ETL: t.actions.add(s.equivalent("RelationFeatureTableAddSelectorTableFilterAction"))
            Action filterAction = ctx.equivalent(source, RELATION_FEATURE_TABLE_ADD_SELECTOR_FILTER_ACTION);
            if (filterAction != null) { target.getActions().add(filterAction); }

            // ETL: t.actions.add(s.equivalent("RelationFeatureTableAddSelectorTableRangeAction"))
            Action rangeAction = ctx.equivalent(source, RELATION_FEATURE_TABLE_ADD_SELECTOR_RANGE_ACTION);
            if (rangeAction != null) { target.getActions().add(rangeAction); }

            // Create open action if create is supported and form is defined
            // ETL: if (s.getMember().isCreateSupported() and s.target.isFormDefined()) t.actions.add(s.equivalent("RelationFeatureTableAddSelectorCreateOpenAction"))
            if (esmUtils.isCreateSupported(source.getMember()) && EsmClassExtensions.isFormDefined(tot)) {
                Action createOpenAction = ctx.equivalent(source, RELATION_FEATURE_TABLE_ADD_SELECTOR_CREATE_OPEN_ACTION);
                if (createOpenAction != null) { target.getActions().add(createOpenAction); }
            }

            LOG.debug("RelationFeatureTableAddSelectorPageDefinition [{}]", target.getName());
            return target;
        };
    }

    // ==================== Action Rules ====================

    @TransformRule(name = RELATION_FEATURE_TABLE_ADD_SELECTOR_ADD_ACTION, description = "Add action")
    @Lazy
    @Greedy
    public TransformFunction<RelationFeature, Action> relationFeatureTableAddSelectorAddAction() {
        return (source, ctx) -> createAddAction(source, ctx.getAttribute("actorType"), ctx);
    }

    @TransformRule(name = RELATION_FEATURE_TABLE_ADD_SELECTOR_CREATE_OPEN_ACTION, description = "Create open action")
    @Lazy
    @Greedy
    public TransformFunction<RelationFeature, Action> relationFeatureTableAddSelectorCreateOpenAction() {
        return (source, ctx) -> createCreateOpenAction(source, ctx.getAttribute("actorType"), ctx);
    }

    @TransformRule(name = RELATION_FEATURE_TABLE_ADD_SELECTOR_BACK_ACTION, description = "Back action")
    @Lazy
    @Greedy
    public TransformFunction<RelationFeature, Action> relationFeatureTableAddSelectorBackAction() {
        return (source, ctx) -> createBackAction(source, ctx.getAttribute("actorType"), ctx);
    }

    @TransformRule(name = RELATION_FEATURE_TABLE_ADD_SELECTOR_RANGE_ACTION, description = "Range action")
    @Lazy
    @Greedy
    public TransformFunction<RelationFeature, Action> relationFeatureTableAddSelectorTableRangeAction() {
        return (source, ctx) -> createTableRangeAction(source, ctx.getAttribute("actorType"), ctx);
    }

    @TransformRule(name = RELATION_FEATURE_TABLE_ADD_SELECTOR_FILTER_ACTION, description = "Filter action")
    @Lazy
    @Greedy
    public TransformFunction<RelationFeature, Action> relationFeatureTableAddSelectorTableFilterAction() {
        return (source, ctx) -> createTableFilterAction(source, ctx.getAttribute("actorType"), ctx);
    }

    // ==================== Helper Methods ====================

    private Action createAddAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, RELATION_FEATURE_TABLE_ADD_SELECTOR_ADD_ACTION);
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Add");
        action.setOwnerDataElement((RelationType) ctx.equivalent(source, RELATION_TYPE));

        // ETL: t.actionDefinition = s.target.table.equivalent("TransferObjectTableAddSelectorAddActionDefinition")
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        if (tot.getTable() != null) {
            AddActionDefinition actionDef = ctx.equivalent(tot.getTable(), TRANSFER_OBJECT_TABLE_ADD_SELECTOR_ADD_ACTION_DEFINITION);
            if (actionDef != null) {
                action.setActionDefinition(actionDef);
            }
        }

        LOG.debug("RelationFeatureTableAddSelectorAddAction: {}", action.getName());
        return action;
    }

    private Action createCreateOpenAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, RELATION_FEATURE_TABLE_ADD_SELECTOR_CREATE_OPEN_ACTION);
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Create::Open");
        action.setOwnerDataElement((RelationType) ctx.equivalent(source, RELATION_TYPE));

        // ETL: t.actionDefinition = s.target.table.equivalent("TransferObjectTableCreateOpenActionDefinition")
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        if (tot.getTable() != null) {
            OpenCreateFormActionDefinition actionDef = ctx.equivalent(tot.getTable(), TRANSFER_OBJECT_TABLE_CREATE_OPEN_ACTION_DEFINITION);
            if (actionDef != null) {
                action.setActionDefinition(actionDef);
            }
        }

        // ETL: t.targetPageDefinition = s.equivalent("RelationFeatureForm")
        // with override: if s.staticCreateAccess.isDefined() then s.staticCreateAccess.equivalent("AccessFormPageDefinition")
        if (source.getStaticCreateAccess() != null) {
            PageDefinition formPage = ctx.equivalent(source.getStaticCreateAccess(), ACCESS_FORM_PAGE_DEFINITION);
            if (formPage != null) {
                action.setTargetPageDefinition(formPage);
            }
        } else {
            PageDefinition formPage = ctx.equivalent(source, RELATION_FEATURE_FORM);
            if (formPage != null) {
                action.setTargetPageDefinition(formPage);
            }
        }

        LOG.debug("RelationFeatureTableAddSelectorCreateOpenAction: {}", action.getName());
        return action;
    }

    private Action createBackAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, RELATION_FEATURE_TABLE_ADD_SELECTOR_BACK_ACTION);
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Back");
        action.setOwnerDataElement((RelationType) ctx.equivalent(source, RELATION_TYPE));

        // Set actionDefinition from TransferObjectTable
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        if (tot.getTable() != null) {
            BackActionDefinition actionDef = ctx.equivalent(tot.getTable(), TRANSFER_OBJECT_TABLE_BACK_ACTION_DEFINITION);
            action.setActionDefinition(actionDef);
        }

        LOG.debug("RelationFeatureTableAddSelectorBackAction: {}", action.getName());
        return action;
    }

    private Action createTableRangeAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, RELATION_FEATURE_TABLE_ADD_SELECTOR_RANGE_ACTION);
        Action action = ctx.createTarget(Action.class, id);
        action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Table::Range");
        RelationType relationType = (RelationType) ctx.equivalent(source, RELATION_TYPE);
        action.setOwnerDataElement(relationType);
        action.setTargetDataElement(relationType);

        // ETL: t.actionDefinition = s.target.table.equivalent("TransferObjectTableTableRefreshActionDefinition")
        // "we are mapping range to refresh since on the UI it is represented as such"
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        if (tot.getTable() != null) {
            hu.blackbelt.judo.meta.ui.RefreshActionDefinition actionDef = ctx.equivalent(tot.getTable(), TRANSFER_OBJECT_TABLE_TABLE_REFRESH_ACTION_DEFINITION);
            if (actionDef != null) {
                action.setActionDefinition(actionDef);
            }
        }

        LOG.debug("RelationFeatureTableAddSelectorTableRangeAction: {}", action.getName());
        return action;
    }

    private Action createTableFilterAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, RELATION_FEATURE_TABLE_ADD_SELECTOR_FILTER_ACTION);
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

        LOG.debug("RelationFeatureTableAddSelectorTableFilterAction: {}", action.getName());
        return action;
    }
}
