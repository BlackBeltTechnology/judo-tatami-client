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
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField;
import hu.blackbelt.judo.meta.ui.Action;
import hu.blackbelt.judo.meta.ui.UiFactory;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.BackActionDefinition;
import hu.blackbelt.judo.meta.ui.CreateActionDefinition;
import hu.blackbelt.judo.meta.ui.DialogSize;
import hu.blackbelt.judo.meta.ui.GetTemplateActionDefinition;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.RelationType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.TabularReferenceFieldActionUtils;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmClassExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmContainerExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmDialogSizeExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmReferenceTypedElementExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmRelationFeatureExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmTabularReferenceFieldExtensions;
import hu.blackbelt.judo.zeta.annotation.Greedy;
import hu.blackbelt.judo.zeta.annotation.Guard;
import hu.blackbelt.judo.zeta.annotation.Lazy;
import hu.blackbelt.judo.zeta.annotation.TransformRule;
import hu.blackbelt.judo.zeta.annotation.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
import org.eclipse.emf.ecore.EObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.*;

/**
 * Transformation rules for ESM RelationFeature to UI PageDefinition (Form pages).
 *
 * <p>ETL Source: transformations/ui/modules/structure/relationFeatureForm.etl</p>
 */
@TransformationContext(
    source = RelationFeature.class,
    target = PageDefinition.class
)
public class RelationFeatureFormTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(RelationFeatureFormTransformations.class);

    public RelationFeatureFormTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Guards ====================

    public boolean relationFeatureFormGuard(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof RelationFeature)) {
            return false;
        }
        RelationFeature source = (RelationFeature) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        EsmUtils esmUtils = ctx.getAttribute("esmUtils");

        // guard: s.eContainer != actorType and not s.isQuery and s.target.isFormDefined() and s.isCreateSupported() and s.eContainer.isGenerated()
        if (source.eContainer() == actorType) {
            return false;
        }
        if (source.isIsQuery()) {
            return false;
        }
        if (!(source.getTarget() instanceof TransferObjectType)) {
            return false;
        }
        TransferObjectType target = (TransferObjectType) source.getTarget();
        if (!EsmClassExtensions.isFormDefined(target)) {
            return false;
        }
        // ETL: s.isCreateSupported() which is defined in EsmReferenceTypedElementExtensions.isCreateSupported()
        // as: esmUtils.isCreateSupported(self) or self.isInlineTransientRelation() or self.staticCreateAccess.isDefined()
        if (!EsmReferenceTypedElementExtensions.isCreateSupported(source, esmUtils)) {
            return false;
        }
        if (source.eContainer() instanceof TransferObjectType) {
            TransferObjectType container = (TransferObjectType) source.eContainer();
            if (!EsmClassExtensions.isGenerated(container, actorType)) {
                return false;
            }
        }
        return true;
    }

    // ==================== Main Rule ====================

    @TransformRule(
        name = RELATION_FEATURE_FORM,
        description = "Transform ESM RelationFeature to UI PageDefinition (Form)"
    )
    @Greedy
    @Guard(method = "relationFeatureFormGuard")
    public TransformFunction<RelationFeature, PageDefinition> relationFeatureForm() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            EsmUtils esmUtils = ctx.getAttribute("esmUtils");

            // Check for valid container BEFORE creating target
            TransferObjectType tot = (TransferObjectType) source.getTarget();
            if (tot.getForm() == null) {
                LOG.debug("Skipping RelationFeatureForm for {} - no form defined", source.getName());
                return null;
            }

            // Try to get PageContainer - be careful about type conflicts
            Object containerObj = ctx.equivalent(tot.getForm(), PageContainer.class);
            if (!(containerObj instanceof PageContainer)) {
                LOG.debug("Skipping RelationFeatureForm for {} - no valid PageContainer", source.getName());
                return null;
            }
            PageContainer container = (PageContainer) containerObj;

            // Now create the target since we have a valid container
            PageDefinition target = ctx.createTarget(PageDefinition.class);

            String id = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/RelationFeatureForm";

            // Set name using anchor pattern
            String fqName = EsmRelationFeatureExtensions.fqName(source);
            target.setName(fqName + "::RelationFormPage");

            // Set container
            target.setContainer(container);

            // Form pages open in dialog by default
            target.setOpenInDialog(true);
            if (tot.getForm().getDialogSize() != null) {
                target.setDialogSize(EsmDialogSizeExtensions.asUiDialogSize(tot.getForm().getDialogSize()));
            }

            // Set generateActionsHook if defined
            if (tot.getForm().isGenerateActionsHook()) {
                target.setGenerateActionsHook(true);
            }

            // Set dataElement - map relation type
            ClassType containerClassType = ctx.equivalent(source.eContainer(), ClassType.class);
            RelationType relationType = mapRelationType(source, containerClassType, actorType, ctx);
            target.setDataElement(relationType);

            // Add to application pages
            Application application = ctx.equivalent(actorType, Application.class);
            if (application != null) {
                application.getPages().add(target);
            }

            // Add actions
            // Back action is always added
            Action backAction = createBackAction(source, actorType, ctx);
            target.getActions().add(backAction);

            // Create action is always added
            Action createAction = createCreateAction(source, actorType, ctx);
            target.getActions().add(createAction);

            // GetTemplate action if supported
            if (esmUtils.isGetTemplateSupported(tot)) {
                Action getTemplateAction = createGetTemplateAction(source, actorType, ctx);
                target.getActions().add(getTemplateAction);
            }

            // Add tabular reference field actions
            // Mirrors ETL: t.actions.addAll(tabularReferenceField.calculateActions(...))
            // Note: Form pages only call calculateActions, NOT calculateReferencedRelationTableAndRowActions
            for (TabularReferenceField tabularReferenceField : EsmContainerExtensions.getAllTabularReferenceFields(tot.getForm())) {
                if (EsmTabularReferenceFieldExtensions.isAvailable(tabularReferenceField)) {
                    List<Action> tabularActions = TabularReferenceFieldActionUtils.calculateActions(
                            tabularReferenceField, relationType, actorType, id, esmUtils, true, ctx);
                    target.getActions().addAll(tabularActions);
                }
            }

            LOG.debug("Created RelationFeatureForm [{}]", target.getName());
            return target;
        };
    }

    // ==================== Action Rules ====================

    @TransformRule(
        name = RELATION_FEATURE_FORM_CREATE_ACTION,
        description = "Create Create action for RelationFeatureForm"
    )
    @Lazy
    @Greedy
    public TransformFunction<RelationFeature, Action> relationFeatureFormCreateAction() {
        return (source, ctx) -> {
            return createCreateAction(source, ctx.getAttribute("actorType"), ctx);
        };
    }

    @TransformRule(
        name = RELATION_FEATURE_FORM_GET_TEMPLATE_ACTION,
        description = "Create GetTemplate action for RelationFeatureForm"
    )
    @Lazy
    @Greedy
    public TransformFunction<RelationFeature, Action> relationFeatureFormGetTemplateAction() {
        return (source, ctx) -> {
            return createGetTemplateAction(source, ctx.getAttribute("actorType"), ctx);
        };
    }

    @TransformRule(
        name = RELATION_FEATURE_FORM_BACK_ACTION,
        description = "Create Back action for RelationFeatureForm"
    )
    @Lazy
    @Greedy
    public TransformFunction<RelationFeature, Action> relationFeatureFormBackAction() {
        return (source, ctx) -> {
            return createBackAction(source, ctx.getAttribute("actorType"), ctx);
        };
    }

    // ==================== Helper Methods ====================

    private Action createBackAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Back");

        // Set ownerDataElement
        ClassType containerClassType = ctx.equivalent(source.eContainer(), ClassType.class);
        RelationType relationType = mapRelationType(source, containerClassType, actorType, ctx);
        action.setOwnerDataElement(relationType);

        // Reference shared ActionDefinition from TransferObjectForm
        TransferObjectType targetType = (TransferObjectType) source.getTarget();
        BackActionDefinition actionDef = (BackActionDefinition) ctx.equivalent(
            targetType.getForm(), TRANSFER_OBJECT_FORM_BACK_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        LOG.debug("RelationFeatureFormBackAction: {}", action.getName());
        return action;
    }

    private Action createCreateAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Create");

        // Set ownerDataElement
        ClassType containerClassType = ctx.equivalent(source.eContainer(), ClassType.class);
        RelationType relationType = mapRelationType(source, containerClassType, actorType, ctx);
        action.setOwnerDataElement(relationType);

        // Reference shared ActionDefinition from TransferObjectForm
        TransferObjectType targetType = (TransferObjectType) source.getTarget();
        CreateActionDefinition actionDef = (CreateActionDefinition) ctx.equivalent(
            targetType.getForm(), TRANSFER_OBJECT_FORM_CREATE_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        // Set targetPageDefinition to RelationFeatureView
        // Note: The ETL uses s.getMember().equivalent("RelationFeatureView")
        // We look up via getMember() to get the correct PageDefinition
        // Use type checking since ctx.equivalent may return different types
        if (source.getMember() != null) {
            try {
                Object viewPageObj = ctx.equivalent(source.getMember(), PageDefinition.class);
                if (viewPageObj instanceof PageDefinition) {
                    action.setTargetPageDefinition((PageDefinition) viewPageObj);
                }
            } catch (ClassCastException e) {
                // Type conflict - skip setting the target page definition
                LOG.debug("Could not get PageDefinition for {}: {}", source.getName(), e.getMessage());
            }
        }

        LOG.debug("RelationFeatureFormCreateAction: {}", action.getName());
        return action;
    }

    private Action createGetTemplateAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmRelationFeatureExtensions.fqName(source) + "::GetTemplate");

        // Create GetTemplateActionDefinition inline
        GetTemplateActionDefinition actionDef = ctx.createTarget(GetTemplateActionDefinition.class);
        actionDef.setName(EsmRelationFeatureExtensions.fqName(source) + "::GetTemplate");
        action.setActionDefinition(actionDef);

        LOG.debug("RelationFeatureFormGetTemplateAction: {}", action.getName());
        return action;
    }

    private RelationType mapRelationType(RelationFeature source, ClassType containerClassType,
            ActorType actorType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // First, look for relation in containerClassType's relations list
        if (containerClassType != null && containerClassType.getRelations() != null) {
            RelationType existing = containerClassType.getRelations().stream()
                .filter(r -> r.getName().equals(source.getName()))
                .findFirst()
                .orElse(null);
            if (existing != null) {
                return existing;
            }
        }

        // Fallback: try to get via named equivalent()
        // Note: If the relation is not exposed, equivalent() should return null
        // (because CloneRelationType has a guard checking for exposed relations)
        // DO NOT create RelationType inline - this would bypass guards
        return (RelationType) ctx.equivalent(source, RELATION_TYPE);
    }
}
