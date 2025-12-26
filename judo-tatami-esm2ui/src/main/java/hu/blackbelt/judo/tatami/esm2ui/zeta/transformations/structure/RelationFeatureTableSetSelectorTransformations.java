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

            // Try to get PageContainer - be careful about type conflicts
            Object containerObj = ctx.equivalent(tot.getTable(), PageContainer.class);
            if (!(containerObj instanceof PageContainer)) {
                LOG.debug("Skipping RelationFeatureTableSetSelector for {} - no valid PageContainer", source.getName());
                return null;
            }
            PageContainer container = (PageContainer) containerObj;

            // Now create the target since we have a valid container
            PageDefinition target = ctx.createTarget(PageDefinition.class);

            String id = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/RelationFeatureTableSetSelectorPageDefinition";
            IdExtensions.setId(target, id);

            // Set name using anchor pattern
            String fqName = EsmRelationFeatureExtensions.fqName(source);
            target.setName(fqName + "#SetSelectorPage");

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
            target.getActions().add(createSetAction(source, actorType, ctx));
            target.getActions().add(createBackAction(source, actorType, ctx));
            target.getActions().add(createTableFilterAction(source, actorType, ctx));
            target.getActions().add(createTableRangeAction(source, actorType, ctx));

            // Create open action if create is supported and form is defined
            if (esmUtils.isCreateSupported(source.getMember()) && EsmClassExtensions.isFormDefined(tot)) {
                target.getActions().add(createCreateOpenAction(source, actorType, ctx));
            }

            LOG.debug("RelationFeatureTableSetSelectorPageDefinition [{}]", target.getName());
            return target;
        };
    }

    // ==================== Action Rules ====================

    @TransformRule(name = RELATION_FEATURE_TABLE_SET_SELECTOR_SET_ACTION, description = "Set action")
    @Lazy
    public TransformFunction<RelationFeature, Action> relationFeatureTableSetSelectorSetAction() {
        return (source, ctx) -> createSetAction(source, ctx.getAttribute("actorType"), ctx);
    }

    @TransformRule(name = RELATION_FEATURE_TABLE_SET_SELECTOR_CREATE_OPEN_ACTION, description = "Create open action")
    @Lazy
    public TransformFunction<RelationFeature, Action> relationFeatureTableSetSelectorCreateOpenAction() {
        return (source, ctx) -> createCreateOpenAction(source, ctx.getAttribute("actorType"), ctx);
    }

    @TransformRule(name = RELATION_FEATURE_TABLE_SET_SELECTOR_BACK_ACTION, description = "Back action")
    @Lazy
    public TransformFunction<RelationFeature, Action> relationFeatureTableSetSelectorBackAction() {
        return (source, ctx) -> createBackAction(source, ctx.getAttribute("actorType"), ctx);
    }

    @TransformRule(name = RELATION_FEATURE_TABLE_SET_SELECTOR_RANGE_ACTION, description = "Range action")
    @Lazy
    public TransformFunction<RelationFeature, Action> relationFeatureTableSetSelectorTableRangeAction() {
        return (source, ctx) -> createTableRangeAction(source, ctx.getAttribute("actorType"), ctx);
    }

    @TransformRule(name = RELATION_FEATURE_TABLE_SET_SELECTOR_FILTER_ACTION, description = "Filter action")
    @Lazy
    public TransformFunction<RelationFeature, Action> relationFeatureTableSetSelectorTableFilterAction() {
        return (source, ctx) -> createTableFilterAction(source, ctx.getAttribute("actorType"), ctx);
    }

    // ==================== Helper Methods ====================

    private Action createSetAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/RelationFeatureTableSetSelectorSetAction");
        action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Set");
        action.setOwnerDataElement(ctx.equivalent(source, RelationType.class));

        // Create SetActionDefinition inline
        SetActionDefinition actionDef = ctx.createTarget(SetActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/RelationFeatureTableSetSelectorSetActionDefinition");
        actionDef.setName(EsmRelationFeatureExtensions.fqName(source) + "::Set");
        action.setActionDefinition(actionDef);

        LOG.debug("RelationFeatureTableSetSelectorSetAction: {}", action.getName());
        return action;
    }

    private Action createCreateOpenAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/RelationFeatureTableSetSelectorCreateOpenAction");
        action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Create::Open");
        action.setOwnerDataElement(ctx.equivalent(source, RelationType.class));

        // Create OpenCreateFormActionDefinition inline
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        OpenCreateFormActionDefinition actionDef = ctx.createTarget(OpenCreateFormActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/RelationFeatureTableSetSelectorCreateOpenActionDefinition");
        actionDef.setName(EsmRelationFeatureExtensions.fqName(source) + "::Create::Open");
        ClassType classType = ctx.equivalent(tot, ClassType.class);
        actionDef.setTargetType(classType);
        action.setActionDefinition(actionDef);

        LOG.debug("RelationFeatureTableSetSelectorCreateOpenAction: {}", action.getName());
        return action;
    }

    private Action createBackAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/RelationFeatureTableSetSelectorBackAction");
        action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Back");
        action.setOwnerDataElement(ctx.equivalent(source, RelationType.class));

        // Set actionDefinition from TransferObjectTable
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        if (tot.getTable() != null) {
            BackActionDefinition actionDef = ctx.equivalent(tot.getTable(), BackActionDefinition.class);
            action.setActionDefinition(actionDef);
        }

        LOG.debug("RelationFeatureTableSetSelectorBackAction: {}", action.getName());
        return action;
    }

    private Action createTableRangeAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/RelationFeatureTableSetSelectorTableRangeAction");
        action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Table::Range");
        RelationType relationType = ctx.equivalent(source, RelationType.class);
        action.setOwnerDataElement(relationType);
        action.setTargetDataElement(relationType);

        // Create SelectorRangeActionDefinition inline
        SelectorRangeActionDefinition actionDef = ctx.createTarget(SelectorRangeActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/RelationFeatureTableSetSelectorTableRangeActionDefinition");
        actionDef.setName(EsmRelationFeatureExtensions.fqName(source) + "::Table::Range");
        action.setActionDefinition(actionDef);

        LOG.debug("RelationFeatureTableSetSelectorTableRangeAction: {}", action.getName());
        return action;
    }

    private Action createTableFilterAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/RelationFeatureTableSetSelectorTableFilterAction");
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

        LOG.debug("RelationFeatureTableSetSelectorTableFilterAction: {}", action.getName());
        return action;
    }
}
