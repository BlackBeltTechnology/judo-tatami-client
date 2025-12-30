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
import hu.blackbelt.judo.meta.ui.UiFactory;
import hu.blackbelt.judo.meta.ui.Application;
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

        // guard: s.eContainer != actorType and not s.isQuery and s.target.isViewDefined() and s.eContainer.isGenerated()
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
        if (!EsmClassExtensions.isViewDefined(target)) {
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
        name = RELATION_FEATURE_VIEW,
        description = "Transform ESM RelationFeature to UI PageDefinition (View)"
    )
    @Greedy
    @Guard(method = "relationFeatureViewGuard")
    public TransformFunction<RelationFeature, PageDefinition> relationFeatureView() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            EsmUtils esmUtils = ctx.getAttribute("esmUtils");

            // Check for valid container BEFORE creating target
            TransferObjectType tot = (TransferObjectType) source.getTarget();
            if (tot.getView() == null) {
                LOG.debug("Skipping RelationFeatureView for {} - no view defined", source.getName());
                return null;
            }

            // Try to get PageContainer - be careful about type conflicts
            Object containerObj = ctx.equivalent(tot.getView(), PageContainer.class);
            if (!(containerObj instanceof PageContainer)) {
                LOG.debug("Skipping RelationFeatureView for {} - no valid PageContainer", source.getName());
                return null;
            }
            PageContainer container = (PageContainer) containerObj;

            // Now create the target since we have a valid container
            PageDefinition target = ctx.createTarget(PageDefinition.class);

            String id = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/RelationFeatureView";
            IdExtensions.setId(target, id);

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

            // Refresh action if supported
            if (esmUtils.isRefreshSupported(tot)) {
                Action refreshAction = createRefreshAction(source, actorType, ctx);
                target.getActions().add(refreshAction);
            }

            // Update and Cancel actions if update is supported
            if (EsmRelationFeatureExtensions.isUpdateSupported(source)) {
                Action cancelAction = createCancelAction(source, actorType, ctx);
                target.getActions().add(cancelAction);

                Action updateAction = createUpdateAction(source, actorType, ctx);
                target.getActions().add(updateAction);
            }

            // Delete action if supported
            if (EsmRelationFeatureExtensions.isDeleteSupported(source)) {
                Action deleteAction = createDeleteAction(source, actorType, ctx);
                target.getActions().add(deleteAction);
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
            // Mirrors ETL: t.actions.addAll(tabularReferenceField.calculateActions(...))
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
            return createBackAction(source, ctx.getAttribute("actorType"), ctx);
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
            return createRefreshAction(source, ctx.getAttribute("actorType"), ctx);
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
            return createUpdateAction(source, ctx.getAttribute("actorType"), ctx);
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
            return createCancelAction(source, ctx.getAttribute("actorType"), ctx);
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
            return createDeleteAction(source, ctx.getAttribute("actorType"), ctx);
        };
    }

    // ==================== Helper Methods ====================

    private Action createBackAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/RelationFeatureViewBackAction");
        action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Back");

        // Set ownerDataElement to RelationFeature equivalent
        RelationType relationType = ctx.equivalent(source, RelationType.class);
        action.setOwnerDataElement(relationType);

        // Create BackActionDefinition inline
        BackActionDefinition actionDef = ctx.createTarget(BackActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/RelationFeatureViewBackActionDefinition");
        actionDef.setName(EsmRelationFeatureExtensions.fqName(source) + "::Back");
        action.setActionDefinition(actionDef);

        LOG.debug("RelationFeatureViewBackAction: {}", action.getName());
        return action;
    }

    private Action createRefreshAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/RelationFeatureViewRefreshAction");
        action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Refresh");

        RelationType relationType = ctx.equivalent(source, RelationType.class);
        action.setOwnerDataElement(relationType);

        // Create RefreshActionDefinition inline
        RefreshActionDefinition actionDef = ctx.createTarget(RefreshActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/RelationFeatureViewRefreshActionDefinition");
        actionDef.setName(EsmRelationFeatureExtensions.fqName(source) + "::Refresh");
        action.setActionDefinition(actionDef);

        LOG.debug("RelationFeatureViewRefreshAction: {}", action.getName());
        return action;
    }

    private Action createUpdateAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/RelationFeatureViewUpdateAction");
        action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Update");

        RelationType relationType = ctx.equivalent(source, RelationType.class);
        action.setOwnerDataElement(relationType);

        // Create UpdateActionDefinition inline
        UpdateActionDefinition actionDef = ctx.createTarget(UpdateActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/RelationFeatureViewUpdateActionDefinition");
        actionDef.setName(EsmRelationFeatureExtensions.fqName(source) + "::Update");
        action.setActionDefinition(actionDef);

        LOG.debug("RelationFeatureViewUpdateAction: {}", action.getName());
        return action;
    }

    private Action createCancelAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/RelationFeatureViewCancelAction");
        action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Cancel");

        RelationType relationType = ctx.equivalent(source, RelationType.class);
        action.setOwnerDataElement(relationType);

        // Create CancelActionDefinition inline
        CancelActionDefinition actionDef = ctx.createTarget(CancelActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/RelationFeatureViewCancelActionDefinition");
        actionDef.setName(EsmRelationFeatureExtensions.fqName(source) + "::Cancel");
        action.setActionDefinition(actionDef);

        LOG.debug("RelationFeatureViewCancelAction: {}", action.getName());
        return action;
    }

    private Action createDeleteAction(RelationFeature source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/RelationFeatureViewDeleteAction");
        action.setName(EsmRelationFeatureExtensions.fqName(source) + "::Delete");

        RelationType relationType = ctx.equivalent(source, RelationType.class);
        action.setOwnerDataElement(relationType);

        // Create DeleteActionDefinition inline
        DeleteActionDefinition actionDef = ctx.createTarget(DeleteActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/RelationFeatureViewDeleteActionDefinition");
        actionDef.setName(EsmRelationFeatureExtensions.fqName(source) + "::Delete");
        action.setActionDefinition(actionDef);

        LOG.debug("RelationFeatureViewDeleteAction: {}", action.getName());
        return action;
    }

    private RelationType mapRelationType(RelationFeature source, ClassType containerClassType,
            ActorType actorType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // Try to get existing RelationType
        RelationType relationType = ctx.equivalent(source, RelationType.class);
        if (relationType != null) {
            return relationType;
        }

        // Create new RelationType inline if needed
        relationType = ctx.createTarget(RelationType.class);
        IdExtensions.setId(relationType, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/RelationType");
        relationType.setName(source.getName());
        relationType.setIsCollection(source.getUpper() == -1);
        relationType.setIsOptional(source.getLower() == 0);

        // Set target class type
        ClassType targetType = ctx.equivalent(source.getTarget(), ClassType.class);
        relationType.setTarget(targetType);

        // Add to container class type
        if (containerClassType != null) {
            containerClassType.getRelations().add(relationType);
        }

        return relationType;
    }

    // ==================== Operation Form Call Action ====================

    /**
     * Create an operation form call action for a view.
     * Mirrors the ETL logic for operation forms in relationFeatureView.etl.
     */
    private Action createOperationFormCallAction(OperationForm operationForm, RelationFeature source,
            ActorType actorType, String discriminator,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // Check action definition first BEFORE creating the Action to avoid orphaned objects
        ActionDefinition actionDef = getActionDefinitionForView(operationForm, actorType, ctx);
        if (actionDef == null) {
            // Could not create valid action definition - skip this action
            LOG.debug("Skipping OperationFormCallAction - no valid action definition for: {}",
                    EsmVisualElementExtensions.fqName(operationForm));
            return null;
        }

        Action action = UiFactory.eINSTANCE.createAction();

        String actionId = discriminator + "/(esm/" + IdExtensions.getId(operationForm) + ")/OperationFormCallAction";
        IdExtensions.setId(action, actionId);
        action.setName(EsmVisualElementExtensions.fqName(operationForm) + "::OperationFormCallAction");

        // Set owner data element (the relation feature mapped to RelationType)
        ClassType containerClassType = ctx.equivalent(source.eContainer(), ClassType.class);
        RelationType ownerDataElement = mapRelationType(source, containerClassType, actorType, ctx);
        action.setOwnerDataElement(ownerDataElement);

        // Set action definition
        action.setActionDefinition(actionDef);

        // Set target data element (the mapped OperationType)
        TransferObjectType tot = (TransferObjectType) source.getTarget();
        ClassType classType = ctx.equivalent(tot, ClassType.class);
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
     */
    private ActionDefinition getActionDefinitionForView(OperationForm source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (EsmOperationFormExtensions.hasInputParameter(source)) {
            if (EsmOperationFormExtensions.hasSelectorInput(source)) {
                // Selector input - create OpenOperationInputSelectorActionDefinition
                hu.blackbelt.judo.meta.ui.OpenOperationInputSelectorActionDefinition actionDef =
                    ctx.createTarget(hu.blackbelt.judo.meta.ui.OpenOperationInputSelectorActionDefinition.class);
                IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormMappedInputCallSelectorOpenPageActionDefinition");
                actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Open::Selector");
                return actionDef;
            } else {
                // Form input - create OpenOperationInputFormActionDefinition
                hu.blackbelt.judo.meta.ui.OpenOperationInputFormActionDefinition actionDef =
                    ctx.createTarget(hu.blackbelt.judo.meta.ui.OpenOperationInputFormActionDefinition.class);
                IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormOpenPageUnmappedInputActionDefinition");
                actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Open::Operation::Form");
                return actionDef;
            }
        } else {
            // No input - get ParameterlessCallOperationActionDefinition via equivalentDiscriminated
            // This mirrors ETL: ret = self.equivalentDiscriminated("OperationFormTableNonBulkCallActionDefinition", discriminatorId);
            hu.blackbelt.judo.meta.ui.ParameterlessCallOperationActionDefinition actionDef =
                ctx.equivalentDiscriminated(source, hu.blackbelt.judo.meta.ui.ParameterlessCallOperationActionDefinition.class,
                    "OperationFormTableNonBulkCallActionDefinition", null);
            if (actionDef == null) {
                LOG.debug("Skipping OperationFormCallAction - no OperationFormTableNonBulkCallActionDefinition for: {}",
                    EsmVisualElementExtensions.fqName(source));
            }
            return actionDef;
        }
    }

    /**
     * Set targetPageDefinition based on input/output parameters.
     */
    private void setTargetPageDefinition(Action action, OperationForm source,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        try {
            if (EsmOperationFormExtensions.hasInputParameter(source)) {
                if (EsmOperationFormExtensions.hasSelectorInput(source)) {
                    // Selector page
                    PageDefinition selectorPage = ctx.equivalentDiscriminated(source, PageDefinition.class,
                        "OperationFormMappedInputSelectorCallOperationPageDefinition", null);
                    action.setTargetPageDefinition(selectorPage);
                } else {
                    // Form page
                    PageDefinition formPage = ctx.equivalentDiscriminated(source, PageDefinition.class,
                        "OperationUnmappedInputPageDefinition", null);
                    action.setTargetPageDefinition(formPage);
                }
            } else if (EsmOperationFormExtensions.hasOutputParameter(source)) {
                // Output page
                PageDefinition outputPage = ctx.equivalentDiscriminated(source, PageDefinition.class,
                    "OperationOutputPageDefinition", null);
                action.setTargetPageDefinition(outputPage);
            }
        } catch (Exception e) {
            LOG.debug("Could not find target page for operation form: {}", EsmVisualElementExtensions.fqName(source));
        }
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
