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
import hu.blackbelt.judo.meta.ui.SelectorRangeActionDefinition;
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

            // Try to get PageContainer - be careful about type conflicts
            Object containerObj = ctx.equivalent(tot.getTable(), PageContainer.class);
            if (!(containerObj instanceof PageContainer)) {
                LOG.debug("Skipping RelationFeatureTableAddSelector for {} - no valid PageContainer", source.getName());
                return null;
            }
            PageContainer container = (PageContainer) containerObj;

            // Now create the target since we have a valid container
            PageDefinition target = ctx.createTarget(PageDefinition.class);

            String id = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/RelationFeatureTableAddSelectorPageDefinition";
            IdExtensions.setId(target, id);

            // Set name using anchor pattern
            String fqName = EsmRelationFeatureExtensions.fqName(source);
            target.setName(fqName + "#AddSelectorPage");

            // Set selector flags
            target.setIsSelector(true);
            target.setIsRelationSelector(true);

            // Set dialog properties
            target.setOpenInDialog(true);
            if (tot.getTable().getSelectorDialogSize() != null) {
                target.setDialogSize(EsmDialogSizeExtensions.asUiDialogSize(tot.getTable().getSelectorDialogSize()));
            } else {
                target.setDialogSize(DialogSize.MD);
            }

            // Set container
            target.setContainer(container);

            // Set generateActionsHook if defined
            if (tot.getTable().isGenerateActionsHook()) {
                target.setGenerateActionsHook(true);
            }

            // Set dataElement
            RelationType relationType = ctx.equivalent(source, RelationType.class);
            target.setDataElement(relationType);

            // Add to application pages
            Application application = ctx.equivalent(actorType, Application.class);
            if (application != null) {
                application.getPages().add(target);
            }

            // Add actions
            target.getActions().add(createAddAction(source, actorType, ctx));
            target.getActions().add(createBackAction(source, actorType, ctx));
            target.getActions().add(createTableFilterAction(source, actorType, ctx));
            target.getActions().add(createTableRangeAction(source, actorType, ctx));

            // Create open action if create is supported and form is defined
            if (esmUtils.isCreateSupported(source.getMember()) && EsmClassExtensions.isFormDefined(tot)) {
                target.getActions().add(createCreateOpenAction(source, actorType, ctx));
            }

            LOG.debug("RelationFeatureTableAddSelectorPageDefinition [{}]", target.getName());
            return target;
        };
    }

    // ==================== Action Rules ====================

    @TransformRule(name = RELATION_FEATURE_TABLE_ADD_SELECTOR_ADD_ACTION, description = "Add action")
    @Lazy
    public TransformFunction<RelationFeature, Action> relationFeatureTableAddSelectorAddAction() {
        return (source, ctx) -> createAddAction(source, ctx.getAttribute("actorType"), ctx);
    }

    @TransformRule(name = RELATION_FEATURE_TABLE_ADD_SELECTOR_CREATE_OPEN_ACTION, description = "Create open action")
    @Lazy
    public TransformFunction<RelationFeature, Action> relationFeatureTableAddSelectorCreateOpenAction() {
        return (source, ctx) -> createCreateOpenAction(source, ctx.getAttribute("actorType"), ctx);
    }

    @TransformRule(name = RELATION_FEATURE_TABLE_ADD_SELECTOR_BACK_ACTION, description = "Back action")
    @Lazy
    public TransformFunction<RelationFeature, Action> relationFeatureTableAddSelectorBackAction() {
        return (source, ctx) -> createBackAction(source, ctx.getAttribute("actorType"), ctx);
    }

    @TransformRule(name = RELATION_FEATURE_TABLE_ADD_SELECTOR_RANGE_ACTION, description = "Range action")
    @Lazy
    public TransformFunction<RelationFeature, Action> relationFeatureTableAddSelectorTableRangeAction() {
        return (source, ctx) -> createTableRangeAction(source, ctx.getAttribute("actorType"), ctx);
    }

    @TransformRule(name = RELATION_FEATURE_TABLE_ADD_SELECTOR_FILTER_ACTION, description = "Filter action")
    @Lazy
    public TransformFunction<RelationFeature, Action> relationFeatureTableAddSelectorTableFilterAction() {
        return (source, ctx) -> createTableFilterAction(source, ctx.getAttribute("actorType"), ctx);
    }

    // ==================== Helper Methods ====================

    private Action createAddAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/RelationFeatureTableAddSelectorAddAction");
        action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Add");
        action.setOwnerDataElement(ctx.equivalent(source, RelationType.class));

        // Create AddActionDefinition inline
        AddActionDefinition actionDef = ctx.createTarget(AddActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/RelationFeatureTableAddSelectorAddActionDefinition");
        actionDef.setName(EsmRelationFeatureExtensions.fqName(source) + "::Add");
        action.setActionDefinition(actionDef);

        LOG.debug("RelationFeatureTableAddSelectorAddAction: {}", action.getName());
        return action;
    }

    private Action createCreateOpenAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/RelationFeatureTableAddSelectorCreateOpenAction");
        action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Create::Open");
        action.setOwnerDataElement(ctx.equivalent(source, RelationType.class));

        // Create OpenCreateFormActionDefinition inline
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        OpenCreateFormActionDefinition actionDef = ctx.createTarget(OpenCreateFormActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/RelationFeatureTableAddSelectorCreateOpenActionDefinition");
        actionDef.setName(EsmRelationFeatureExtensions.fqName(source) + "::Create::Open");
        ClassType classType = ctx.equivalent(tot, ClassType.class);
        actionDef.setTargetType(classType);
        action.setActionDefinition(actionDef);

        LOG.debug("RelationFeatureTableAddSelectorCreateOpenAction: {}", action.getName());
        return action;
    }

    private Action createBackAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/RelationFeatureTableAddSelectorBackAction");
        action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Back");
        action.setOwnerDataElement(ctx.equivalent(source, RelationType.class));

        // Set actionDefinition from TransferObjectTable
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        if (tot.getTable() != null) {
            BackActionDefinition actionDef = ctx.equivalent(tot.getTable(), BackActionDefinition.class);
            action.setActionDefinition(actionDef);
        }

        LOG.debug("RelationFeatureTableAddSelectorBackAction: {}", action.getName());
        return action;
    }

    private Action createTableRangeAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/RelationFeatureTableAddSelectorTableRangeAction");
        action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Table::Range");
        RelationType relationType = ctx.equivalent(source, RelationType.class);
        action.setOwnerDataElement(relationType);
        action.setTargetDataElement(relationType);

        // Create SelectorRangeActionDefinition inline
        SelectorRangeActionDefinition actionDef = ctx.createTarget(SelectorRangeActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/RelationFeatureTableAddSelectorTableRangeActionDefinition");
        actionDef.setName(EsmRelationFeatureExtensions.fqName(source) + "::Table::Range");
        action.setActionDefinition(actionDef);

        LOG.debug("RelationFeatureTableAddSelectorTableRangeAction: {}", action.getName());
        return action;
    }

    private Action createTableFilterAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/RelationFeatureTableAddSelectorTableFilterAction");
        action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Table::Filter");
        RelationType relationType = ctx.equivalent(source, RelationType.class);
        action.setOwnerDataElement(relationType);
        action.setTargetDataElement(relationType);

        // Set actionDefinition from TransferObjectTable
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        if (tot.getTable() != null) {
            FilterActionDefinition actionDef = ctx.equivalent(tot.getTable(), FilterActionDefinition.class);
            action.setActionDefinition(actionDef);
        }

        LOG.debug("RelationFeatureTableAddSelectorTableFilterAction: {}", action.getName());
        return action;
    }
}
