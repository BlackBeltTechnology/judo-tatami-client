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
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField;
import hu.blackbelt.judo.meta.ui.Action;
import hu.blackbelt.judo.meta.ui.ActionDefinition;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.InputFormCallOperationActionDefinition;
import hu.blackbelt.judo.meta.ui.OpenOperationInputFormActionDefinition;
import hu.blackbelt.judo.meta.ui.BackActionDefinition;
import hu.blackbelt.judo.meta.ui.CancelActionDefinition;
import hu.blackbelt.judo.meta.ui.DeleteActionDefinition;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.meta.ui.RefreshActionDefinition;
import hu.blackbelt.judo.meta.ui.UpdateActionDefinition;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.OperationType;
import hu.blackbelt.judo.meta.ui.data.RelationType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.TabularReferenceFieldActionUtils;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmClassExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmContainerExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmDialogSizeExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmOperationFormExtensions;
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

import java.util.List;

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.*;

/**
 * Transformation rules for ESM RelationFeature to UI PageDefinition (View pages).
 *
 * <p>ETL Source: transformations/ui/modules/structure/relationFeatureView.etl</p>
 */
@TransformationContext(
    source = RelationFeature.class,
    target = PageDefinition.class
)
public class RelationFeatureViewTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(RelationFeatureViewTransformations.class);

    public RelationFeatureViewTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Guards ====================

    public boolean relationFeatureViewGuard(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof RelationFeature)) {
            return false;
        }
        RelationFeature source = (RelationFeature) eObject;
        ActorType actorType = ctx.getAttribute("actorType");

        boolean debugThis = source.getName() != null && source.getName().contains("rackDimensionTemplateGroup");
        if (debugThis) {
            String currentPass = ctx.getCurrentGreedyPassRuleName();
            boolean isGreedyPass = RELATION_FEATURE_VIEW.equals(currentPass);
            boolean inCache = ctx.getElementResolutionCache().getByRule(source, RELATION_FEATURE_VIEW) != null;
            System.err.println("GUARD EVAL [" + source.getName() + "@" + System.identityHashCode(source) + "]: type=" + source.getClass().getSimpleName()
                    + " isGreedyPass=" + isGreedyPass + " currentPass=" + currentPass + " inCache=" + inCache);
        }

        // guard: s.eContainer != actorType and not s.isQuery and s.target.isViewDefined() and s.eContainer.isGenerated()
        if (source.eContainer() == actorType) {
            if (debugThis) System.err.println("GUARD FAIL [" + source.getName() + "@" + System.identityHashCode(source) + "]: eContainer == actorType");
            return false;
        }
        if (source.isIsQuery()) {
            if (debugThis) System.err.println("GUARD FAIL [" + source.getName() + "@" + System.identityHashCode(source) + "]: isQuery");
            return false;
        }
        if (!(source.getTarget() instanceof TransferObjectType)) {
            if (debugThis) System.err.println("GUARD FAIL [" + source.getName() + "@" + System.identityHashCode(source) + "]: target not TransferObjectType");
            return false;
        }
        TransferObjectType target = (TransferObjectType) source.getTarget();
        if (!EsmClassExtensions.isViewDefined(target)) {
            if (debugThis) System.err.println("GUARD FAIL [" + source.getName() + "@" + System.identityHashCode(source) + "]: !isViewDefined target=" + target.getName() + " view=" + (target.getView() != null ? "exists" : "null"));
            return false;
        }
        // ETL: s.eContainer.isGenerated() — in ETL, calling isGenerated() on a non-TransferObjectType
        // returns undefined (falsy), so the guard fails. ZETA must match this behavior.
        if (!(source.eContainer() instanceof TransferObjectType)) {
            if (debugThis) System.err.println("GUARD FAIL [" + source.getName() + "@" + System.identityHashCode(source) + "]: eContainer not TransferObjectType");
            return false;
        }
        TransferObjectType container = (TransferObjectType) source.eContainer();
        if (!EsmClassExtensions.isGenerated(container, actorType)) {
            if (debugThis) System.err.println("GUARD FAIL [" + source.getName() + "@" + System.identityHashCode(source) + "]: !isGenerated container=" + container.getName());
            return false;
        }
        if (debugThis) System.err.println("GUARD PASS [" + source.getName() + "@" + System.identityHashCode(source) + "]: container=" + container.getName() + " target=" + target.getName());
        return true;
    }

    // ==================== Main Rule ====================

    @TransformRule(
        name = RELATION_FEATURE_VIEW,
        description = "Transform ESM RelationFeature to UI PageDefinition (View)"
    )
    @Greedy
    @Guard(method = "relationFeatureViewGuard")
    public TransformFunction<RelationFeature, PageDefinition> relationFeatureView() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            EsmUtils esmUtils = ctx.getAttribute("esmUtils");
            if (source.getName() != null && source.getName().contains("rackDimensionTemplateGroup")) {
                LOG.warn("RULE BODY [{}@{}]: executing rule body", source.getName(), System.identityHashCode(source));
            }

            // ETL semantics: the guard is the only filter. Once guard passes, the rule body
            // MUST always produce a target. Do NOT add null-returns here — they diverge from ETL.
            TransferObjectType tot = (TransferObjectType) source.getTarget();

            // ETL: t.container = s.target.view.equivalent("TransferObjectViewPageContainer")
            // ETL sets container even if null — it does NOT abort the rule.
            PageContainer container = (tot.getView() != null)
                    ? ctx.equivalent(tot.getView(), "TransferObjectViewPageContainer")
                    : null;

            PageDefinition target = ctx.createTarget(PageDefinition.class);

            String id = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/RelationFeatureView";

            // Set name using anchor pattern
            String fqName = EsmRelationFeatureExtensions.fqName(source);
            target.setName(fqName + "::RelationViewPage");

            // Set container
            target.setContainer(container);

            // Set dialog properties
            target.setOpenInDialog(tot.getView().isOpenInDialog());
            if (tot.getView().getDialogSize() != null) {
                target.setDialogSize(EsmDialogSizeExtensions.asUiDialogSize(tot.getView().getDialogSize()));
            }

            // Set generateActionsHook if defined
            if (tot.getView().isGenerateActionsHook()) {
                target.setGenerateActionsHook(true);
            }

            // Set dataElement - map relation type
            // ETL: s.eContainer.equivalent("ClassType")
            ClassType containerClassType = ctx.equivalent(source.eContainer(), "ClassType");
            RelationType relationType = mapRelationType(source, containerClassType, actorType, ctx);
            target.setDataElement(relationType);

            // Add to application pages
            Application application = ctx.equivalent(actorType, APPLICATION);
            if (application != null) {
                application.getPages().add(target);
            }

            // Add actions - ETL pattern: t.actions.add(s.equivalent("RuleName"))
            // Back action is always added
            Action backAction = ctx.equivalent(source, RELATION_FEATURE_VIEW_BACK_ACTION);
            if (backAction != null) {
                target.getActions().add(backAction);
            }

            // Refresh action if supported
            if (esmUtils.isRefreshSupported(tot)) {
                Action refreshAction = ctx.equivalent(source, RELATION_FEATURE_VIEW_REFRESH_ACTION);
                if (refreshAction != null) {
                    target.getActions().add(refreshAction);
                }
            }

            // Update and Cancel actions if update is supported
            if (EsmRelationFeatureExtensions.isUpdateSupported(source)) {
                Action cancelAction = ctx.equivalent(source, RELATION_FEATURE_VIEW_CANCEL_ACTION);
                if (cancelAction != null) {
                    target.getActions().add(cancelAction);
                }

                Action updateAction = ctx.equivalent(source, RELATION_FEATURE_VIEW_UPDATE_ACTION);
                if (updateAction != null) {
                    target.getActions().add(updateAction);
                }
            }

            // Delete action if supported
            if (EsmRelationFeatureExtensions.isDeleteSupported(source)) {
                Action deleteAction = ctx.equivalent(source, RELATION_FEATURE_VIEW_DELETE_ACTION);
                if (deleteAction != null) {
                    target.getActions().add(deleteAction);
                }
            }

            // Add operation form call actions
            // Mirrors ETL: for (operationForm in targetView.getAllOperationForms()) { t.actions.add(operationCallAction); }
            for (OperationForm operationForm : EsmContainerExtensions.getAllOperationForms(tot.getView())) {
                Action operationCallAction = createOperationFormCallAction(operationForm, source, actorType, id, ctx);
                if (operationCallAction != null) {
                    target.getActions().add(operationCallAction);
                }
            }

            // Add tabular reference field actions
            // ETL: for (tabularReferenceField in targetView.getAllTabularReferenceFields().select(f | f.isAvailable()))
            if (tot.getView() != null) {
                for (TabularReferenceField tabularReferenceField : EsmContainerExtensions.getAllTabularReferenceFields(tot.getView())) {
                    if (EsmTabularReferenceFieldExtensions.isAvailable(tabularReferenceField)) {
                        List<Action> tabularActions = TabularReferenceFieldActionUtils.calculateActions(
                                tabularReferenceField, relationType, actorType, id, esmUtils, false, ctx);
                        target.getActions().addAll(tabularActions);
                        // Add row/table operation call actions
                        List<Action> rowTableActions = TabularReferenceFieldActionUtils.calculateReferencedRelationTableAndRowActions(
                                tabularReferenceField, relationType, actorType, id, ctx);
                        target.getActions().addAll(rowTableActions);
                    }
                }
            }

            LOG.debug("Created RelationFeatureView [{}]", target.getName());
            return target;
        };
    }

    // ==================== Action Rules ====================

    @TransformRule(
        name = RELATION_FEATURE_VIEW_BACK_ACTION,
        description = "Create Back action for RelationFeatureView"
    )
    @Lazy
    @Greedy
    public TransformFunction<RelationFeature, Action> relationFeatureViewBackAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class);
            action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Back");

            // ETL: t.ownerDataElement = s.equivalent("RelationFeature")
            RelationType relationType = ctx.equivalent(source, RELATION_FEATURE);
            action.setOwnerDataElement(relationType);

            // ETL: t.actionDefinition = s.target.view.equivalent("TransferObjectViewBackActionDefinition")
            TransferObjectType targetType = (TransferObjectType) source.getTarget();
            BackActionDefinition actionDef = ctx.equivalent(targetType.getView(), TRANSFER_OBJECT_VIEW_BACK_ACTION_DEFINITION);
            action.setActionDefinition(actionDef);

            LOG.debug("RelationFeatureViewBackAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = RELATION_FEATURE_VIEW_REFRESH_ACTION,
        description = "Create Refresh action for RelationFeatureView"
    )
    @Lazy
    @Greedy
    public TransformFunction<RelationFeature, Action> relationFeatureViewRefreshAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class);
            action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Refresh");

            // ETL: t.ownerDataElement = s.equivalent("RelationFeature")
            RelationType relationType = ctx.equivalent(source, RELATION_FEATURE);
            action.setOwnerDataElement(relationType);

            // ETL: t.actionDefinition = s.target.view.equivalent("TransferObjectViewRefreshActionDefinition")
            TransferObjectType targetType = (TransferObjectType) source.getTarget();
            RefreshActionDefinition actionDef = ctx.equivalent(targetType.getView(), TRANSFER_OBJECT_VIEW_REFRESH_ACTION_DEFINITION);
            action.setActionDefinition(actionDef);

            LOG.debug("RelationFeatureViewRefreshAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = RELATION_FEATURE_VIEW_UPDATE_ACTION,
        description = "Create Update action for RelationFeatureView"
    )
    @Lazy
    @Greedy
    public TransformFunction<RelationFeature, Action> relationFeatureViewUpdateAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class);
            action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Update");

            // ETL: t.ownerDataElement = s.equivalent("RelationFeature")
            RelationType relationType = ctx.equivalent(source, RELATION_FEATURE);
            action.setOwnerDataElement(relationType);

            // ETL: t.actionDefinition = s.target.view.equivalent("TransferObjectViewUpdateActionDefinition")
            TransferObjectType targetType = (TransferObjectType) source.getTarget();
            UpdateActionDefinition actionDef = ctx.equivalent(targetType.getView(), TRANSFER_OBJECT_VIEW_UPDATE_ACTION_DEFINITION);
            action.setActionDefinition(actionDef);

            LOG.debug("RelationFeatureViewUpdateAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = RELATION_FEATURE_VIEW_CANCEL_ACTION,
        description = "Create Cancel action for RelationFeatureView"
    )
    @Lazy
    @Greedy
    public TransformFunction<RelationFeature, Action> relationFeatureViewCancelAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class);
            action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Cancel");

            // ETL: t.ownerDataElement = s.equivalent("RelationFeature")
            RelationType relationType = ctx.equivalent(source, RELATION_FEATURE);
            action.setOwnerDataElement(relationType);

            // ETL: t.actionDefinition = s.target.view.equivalent("TransferObjectViewCancelActionDefinition")
            TransferObjectType targetType = (TransferObjectType) source.getTarget();
            CancelActionDefinition actionDef = ctx.equivalent(targetType.getView(), TRANSFER_OBJECT_VIEW_CANCEL_ACTION_DEFINITION);
            action.setActionDefinition(actionDef);

            LOG.debug("RelationFeatureViewCancelAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = RELATION_FEATURE_VIEW_DELETE_ACTION,
        description = "Create Delete action for RelationFeatureView"
    )
    @Lazy
    @Greedy
    public TransformFunction<RelationFeature, Action> relationFeatureViewDeleteAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class);
            action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Delete");

            // ETL: t.ownerDataElement = s.equivalent("RelationFeature")
            RelationType relationType = ctx.equivalent(source, RELATION_FEATURE);
            action.setOwnerDataElement(relationType);

            // ETL: t.actionDefinition = s.target.view.equivalent("TransferObjectViewDeleteActionDefinition")
            TransferObjectType targetType = (TransferObjectType) source.getTarget();
            DeleteActionDefinition actionDef = ctx.equivalent(targetType.getView(), TRANSFER_OBJECT_VIEW_DELETE_ACTION_DEFINITION);
            action.setActionDefinition(actionDef);

            LOG.debug("RelationFeatureViewDeleteAction: {}", action.getName());
            return action;
        };
    }

    // ==================== Helper Methods ====================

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

    // ==================== Operation Form Call Action ====================

    /**
     * Create an operation form call action for a view.
     * Mirrors the ETL logic for operation forms in relationFeatureView.etl.
     * ETL: var operationCallAction = operationForm.equivalentDiscriminated("OperationFormCallAction", id);
     */
    private Action createOperationFormCallAction(OperationForm operationForm, RelationFeature source,
            ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // ETL: operationForm.equivalentDiscriminated("OperationFormCallAction", id)
        Action action = ctx.equivalentDiscriminated(operationForm, Action.class, "OperationFormCallAction", discriminator);
        if (action == null) {
            LOG.debug("Skipping OperationFormCallAction - equivalentDiscriminated returned null for: {}",
                    EsmVisualElementExtensions.fqName(operationForm));
            return null;
        }

        // ETL: operationCallAction.actionDefinition = operationForm.getActionDefinitionForView(operationForm.getDiscriminator())
        // operationForm.getDiscriminator() = actorType.name + "/(esm/" + operationForm.getId() + ")/OperationForm"
        String operationFormDiscriminator = getOperationFormDiscriminator(operationForm, actorType);
        ActionDefinition actionDef = getActionDefinitionForView(operationForm, operationFormDiscriminator, ctx);
        // Validate actionDef is not orphan (has valid URI)
        if (actionDef != null) {
            String uri = actionDef.eResource() != null ?
                actionDef.eResource().getURIFragment(actionDef) : "#//";
            if (!"#//".equals(uri)) {
                action.setActionDefinition(actionDef);
            } else {
                LOG.warn("Skipping orphan actionDefinition for OperationFormCallAction: {}", action.getName());
            }
        }

        // ETL: operationCallAction.ownerDataElement = s.mapRelationType(s.eContainer.equivalent("ClassType"))
        ClassType containerClassType = ctx.equivalent(source.eContainer(), "ClassType");
        RelationType ownerDataElement = mapRelationType(source, containerClassType, actorType, ctx);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: operationCallAction.targetDataElement = operationForm.getOperationReference().getMember().mapOperationType(s.target.equivalent("ClassType"), operationForm)
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        ClassType classType = ctx.equivalent(tot, "ClassType");
        Operation op = operationForm.getOperationReference() != null ? operationForm.getOperationReference().getMember() : null;
        if (op != null && classType != null) {
            OperationType opType = mapOperationType(op, classType, ctx);
            action.setTargetDataElement(opType);
        }

        // Set targetPageDefinition based on input/output parameters
        setTargetPageDefinition(action, operationForm, ctx);

        LOG.debug("Created OperationFormCallAction for view: {}", action.getName());
        return action;
    }

    /**
     * Get action definition for view - creates appropriate action definition based on input type.
     * Mirrors getActionDefinitionForView from operationForm.eol.
     *
     * ETL pattern:
     * - hasInputParameter() && hasSelectorInput(): equivalentDiscriminated("OperationFormMappedInputCallSelectorOpenPageActionDefinition", discriminatorId)
     * - hasInputParameter() && !hasSelectorInput(): equivalentDiscriminated("OperationFormOpenPageUnmappedInputActionDefinition", discriminatorId)
     * - !hasInputParameter(): equivalentDiscriminated("OperationFormTableNonBulkCallActionDefinition", discriminatorId)
     */
    private ActionDefinition getActionDefinitionForView(OperationForm source, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (EsmOperationFormExtensions.hasInputParameter(source)) {
            if (EsmOperationFormExtensions.hasSelectorInput(source)) {
                // Selector input - get OpenOperationInputSelectorActionDefinition via equivalentDiscriminated
                // ETL: ret = self.equivalentDiscriminated("OperationFormMappedInputCallSelectorOpenPageActionDefinition", discriminatorId)
                hu.blackbelt.judo.meta.ui.OpenOperationInputSelectorActionDefinition actionDef =
                    ctx.equivalentDiscriminated(source, hu.blackbelt.judo.meta.ui.OpenOperationInputSelectorActionDefinition.class,
                        "OperationFormMappedInputCallSelectorOpenPageActionDefinition", discriminator);
                return actionDef;
            } else {
                // Form input - get OpenOperationInputFormActionDefinition via equivalentDiscriminated
                // ETL: ret = self.equivalentDiscriminated("OperationFormOpenPageUnmappedInputActionDefinition", discriminatorId)
                OpenOperationInputFormActionDefinition actionDef =
                    ctx.equivalentDiscriminated(source, OpenOperationInputFormActionDefinition.class,
                        "OperationFormOpenPageUnmappedInputActionDefinition", discriminator);
                // ETL: ret.formFor = self.equivalentDiscriminated("OperationFormCallActionDefinition", self.getReferrerDiscriminator())
                if (actionDef != null) {
                    String referrerDiscriminator = getReferrerDiscriminator(source, ctx);
                    if (referrerDiscriminator != null) {
                        try {
                            InputFormCallOperationActionDefinition formFor = ctx.equivalentDiscriminated(source,
                                InputFormCallOperationActionDefinition.class, "OperationFormCallActionDefinition", referrerDiscriminator);
                            if (formFor != null) {
                                actionDef.setFormFor(formFor);
                            }
                        } catch (Exception e) {
                            LOG.debug("Could not resolve formFor for OperationFormOpenPageUnmappedInputActionDefinition: {}", e.getMessage());
                        }
                    }
                }
                return actionDef;
            }
        } else {
            // No input - get ParameterlessCallOperationActionDefinition via equivalentDiscriminated
            // ETL: ret = self.equivalentDiscriminated("OperationFormTableNonBulkCallActionDefinition", discriminatorId)
            hu.blackbelt.judo.meta.ui.ParameterlessCallOperationActionDefinition actionDef =
                ctx.equivalentDiscriminated(source, hu.blackbelt.judo.meta.ui.ParameterlessCallOperationActionDefinition.class,
                    "OperationFormTableNonBulkCallActionDefinition", discriminator);
            if (actionDef == null) {
                LOG.debug("Skipping OperationFormCallAction - no OperationFormTableNonBulkCallActionDefinition for: {}",
                    EsmVisualElementExtensions.fqName(source));
            }
            return actionDef;
        }
    }

    /**
     * Get the operationForm discriminator.
     * Mirrors getDiscriminator() / getOperationFormDiscriminator() from operationForm.eol.
     * Returns: actorType.name + "/(esm/" + operationForm.getId() + ")/OperationForm"
     */
    private String getOperationFormDiscriminator(OperationForm source, ActorType actorType) {
        return actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationForm";
    }

    /**
     * Get the referrer discriminator for an operation form.
     * ETL: actorType.name + "/(esm/" + self.getOperationReference().getMember().input.target.form.getId() + ")/TransferObjectForm"
     */
    private String getReferrerDiscriminator(OperationForm source,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        ActorType actorType = ctx.getAttribute("actorType");
        String actorName = actorType != null ? actorType.getName() : "";
        try {
            Operation op = source.getOperationReference().getMember();
            if (op != null && op.getInput() != null && op.getInput().getTarget() != null) {
                TransferObjectType inputTarget = (TransferObjectType) op.getInput().getTarget();
                if (inputTarget.getForm() != null) {
                    return actorName + "/(esm/" + IdExtensions.getId(inputTarget.getForm()) + ")/TransferObjectForm";
                }
            }
        } catch (Exception e) {
            LOG.debug("getReferrerDiscriminator failed: {}", e.getMessage());
        }
        return null;
    }

    /**
     * Set targetPageDefinition based on input/output parameters.
     */
    private void setTargetPageDefinition(Action action, OperationForm source,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (EsmOperationFormExtensions.hasInputParameter(source)) {
            if (EsmOperationFormExtensions.hasSelectorInput(source)) {
                // Selector page
                PageDefinition selectorPage = ctx.equivalent(source, "OperationFormMappedInputSelectorCallOperationPageDefinition");
                action.setTargetPageDefinition(selectorPage);
            } else {
                // Form page
                PageDefinition formPage = ctx.equivalent(source, "OperationUnmappedInputPageDefinition");
                action.setTargetPageDefinition(formPage);
            }
        } else if (EsmOperationFormExtensions.hasOutputParameter(source)) {
            // Output page
            PageDefinition outputPage = ctx.equivalent(source, "OperationOutputPageDefinition");
            action.setTargetPageDefinition(outputPage);
        }
        // Note: for void operations (no input, no output), targetPageDefinition is left null.
        // ETL clone-from-base semantics propagate the output page's targetPageDefinition to all clones,
        // but this is handled in post-processing (propagateOutputPageTargetPageDefinitions).
    }

    /**
     * Map operation to OperationType.
     */
    private OperationType mapOperationType(Operation op, ClassType classType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (classType == null || classType.getOperations() == null) {
            return null;
        }
        // Find the OperationType with matching name in the classType
        return classType.getOperations().stream()
            .filter(ot -> ot.getName().equals(op.getName()))
            .findFirst()
            .orElse(null);
    }
}
