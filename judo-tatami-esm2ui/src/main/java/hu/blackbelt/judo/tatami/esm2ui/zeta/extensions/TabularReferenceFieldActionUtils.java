package hu.blackbelt.judo.tatami.esm2ui.zeta.extensions;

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
import hu.blackbelt.judo.meta.esm.structure.ReferenceTypedElement;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField;
import hu.blackbelt.judo.meta.ui.Action;
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.meta.ui.UiFactory;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.DataElement;
import hu.blackbelt.judo.meta.ui.data.RelationType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmClassExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmOperationFormExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmReferenceTypedElementExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmRelationFeatureExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmTabularReferenceFieldExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmVisualElementExtensions;
import hu.blackbelt.judo.zeta.transformation.core.TransformationContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.*;

/**
 * Cache key for action caching to replicate ETL's equivalentDiscriminated behavior.
 * When multiple TabularReferenceFields share the same OperationForm and discriminator,
 * ETL returns the same cached action and appends the relation name each time,
 * resulting in doubled names like "::relationName::relationName".
 */
class ActionCacheKey {
    private final String operationFormId;
    private final String discriminator;
    private final String actionType;

    ActionCacheKey(String operationFormId, String discriminator, String actionType) {
        this.operationFormId = operationFormId;
        this.discriminator = discriminator;
        this.actionType = actionType;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ActionCacheKey that = (ActionCacheKey) o;
        return java.util.Objects.equals(operationFormId, that.operationFormId) &&
               java.util.Objects.equals(discriminator, that.discriminator) &&
               java.util.Objects.equals(actionType, that.actionType);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(operationFormId, discriminator, actionType);
    }
}

/**
 * Utility class for calculating TabularReferenceField actions.
 * This mirrors the calculateActions operation from tabularReferenceField.eol.
 */
public final class TabularReferenceFieldActionUtils {

    private static final Logger LOG = LoggerFactory.getLogger(TabularReferenceFieldActionUtils.class);

    /**
     * Cache name for storing actions in TransformationContext.
     * This replicates ETL's equivalentDiscriminated caching behavior.
     */
    private static final String ACTION_CACHE_ATTR = "TabularReferenceFieldActionCache";

    private TabularReferenceFieldActionUtils() {
        // Utility class
    }

    /**
     * Get or create the action cache from the transformation context.
     */
    @SuppressWarnings("unchecked")
    private static Map<ActionCacheKey, Action> getActionCache(TransformationContext ctx) {
        Map<ActionCacheKey, Action> cache = ctx.getAttribute(ACTION_CACHE_ATTR);
        if (cache == null) {
            cache = new HashMap<>();
            ctx.setAttribute(ACTION_CACHE_ATTR, cache);
        }
        return cache;
    }

    /**
     * Get a cached action or null if not cached.
     */
    private static Action getCachedAction(String operationFormId, String discriminator, String actionType, TransformationContext ctx) {
        ActionCacheKey key = new ActionCacheKey(operationFormId, discriminator, actionType);
        return getActionCache(ctx).get(key);
    }

    /**
     * Cache an action for later retrieval.
     */
    private static void cacheAction(String operationFormId, String discriminator, String actionType, Action action, TransformationContext ctx) {
        ActionCacheKey key = new ActionCacheKey(operationFormId, discriminator, actionType);
        getActionCache(ctx).put(key, action);
    }

    /**
     * Calculate all actions for a tabular reference field.
     * Mirrors calculateActions from tabularReferenceField.eol.
     *
     * @param source The TabularReferenceField
     * @param ownerDataElement The owner data element (RelationType or OperationType)
     * @param actorType The actor type
     * @param discriminator The discriminator string for IDs
     * @param esmUtils ESM utilities
     * @param isForm Whether this is a form context
     * @param ctx The transformation context
     * @return List of Actions to add
     */
    public static List<Action> calculateActions(TabularReferenceField source, DataElement ownerDataElement,
            ActorType actorType, String discriminator, EsmUtils esmUtils, boolean isForm,
            TransformationContext ctx) {
        List<Action> actionsToAdd = new ArrayList<>();

        if (!EsmTabularReferenceFieldExtensions.isAvailable(source)) {
            return actionsToAdd;
        }

        var relationFeature = source.getRelationFeature();
        ReferenceTypedElement relation = relationFeature != null ? relationFeature.getMember() : null;
        if (relation == null) {
            return actionsToAdd;
        }

        // Get target data element
        TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
        if (tot == null) {
            return actionsToAdd;
        }
        ClassType classType = ctx.equivalent(tot, ClassType.class);
        RelationType targetDataElement = mapRelationType(relation, classType, ctx);

        RelationFeature relFeature = relation instanceof RelationFeature ? (RelationFeature) relation : null;

        boolean relationTargetActionsEnabled = !(isForm && !(targetDataElement != null
            && targetDataElement.getMemberType() == hu.blackbelt.judo.meta.ui.data.MemberType.STORED
            && targetDataElement.getRelationKind() == hu.blackbelt.judo.meta.ui.data.RelationKind.AGGREGATION));


        if (EsmTabularReferenceFieldExtensions.isButton(source) && !isForm) {
            // Button type actions
            actionsToAdd.add(createTabularReferenceFieldButtonOpenPageAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
            if (relation.getUpper() == 1) {
                actionsToAdd.add(createTabularReferenceFieldButtonPreFetchAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
            }
        } else if (!EsmTabularReferenceFieldExtensions.isButton(source) && relation.getUpper() == 1) {
            // Single-valued link actions
            TransferObjectType linkTargetTot = relation.getTarget() instanceof TransferObjectType ? (TransferObjectType) relation.getTarget() : null;

            // ETL: (relationTargetActionsEnabled and relation.target.isViewDefined() and relation.memberType <> TRANSIENT and not isForm) or relation.isInlineCreateSupported()
            // memberType is only on RelationFeature, not on ReferenceTypedElement
            boolean relationMemberTypeNotTransient = relFeature == null || relFeature.getMemberType() != hu.blackbelt.judo.meta.esm.structure.MemberType.TRANSIENT;
            if ((relationTargetActionsEnabled && EsmClassExtensions.isViewDefined(linkTargetTot)
                    && relationMemberTypeNotTransient
                    && !isForm) || (relFeature != null && EsmRelationFeatureExtensions.isInlineCreateSupported(relFeature, esmUtils))) {
                actionsToAdd.add(createTabularReferenceFieldLinkViewAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
            }

            // Refresh action for association links
            if (!isForm && EsmReferenceTypedElementExtensions.isRefreshSupported(relation)
                    && relFeature != null && relFeature.getRelationKind() == hu.blackbelt.judo.meta.esm.structure.RelationKind.ASSOCIATION) {
                actionsToAdd.add(createTabularReferenceFieldLinkRefreshAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
            }

            // Create action for single-valued links
            if ((relationTargetActionsEnabled && esmUtils != null && EsmReferenceTypedElementExtensions.isCreateSupported(relation, esmUtils)
                    && linkTargetTot != null && EsmClassExtensions.isViewDefined(linkTargetTot))
                    || (relFeature != null && EsmRelationFeatureExtensions.isInlineCreateSupported(relFeature, esmUtils))) {
                actionsToAdd.add(createTabularReferenceFieldLinkCreateAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
            }

            if (relationTargetActionsEnabled && relFeature != null && EsmRelationFeatureExtensions.isDeleteSupported(relFeature)) {
                actionsToAdd.add(createTabularReferenceFieldLinkDeleteAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
            }

            // Set-related actions (autocomplete and selector)
            // ETL: if (relation.isSetSupported()) - no inline create condition for AutocompleteSet
            boolean isSetSupported = relFeature != null && esmUtils != null
                    && EsmRelationFeatureExtensions.isSetSupported(relFeature, esmUtils);
            if (isSetSupported) {
                actionsToAdd.add(createTabularReferenceFieldLinkAutocompleteSetAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
                actionsToAdd.add(createTabularReferenceFieldLinkSetSelectorOpenPageAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
            }

            // Autocomplete range action for selection-supported relations
            // ETL: isSelectionSupported = relation.target.isTableDefined() and relation.isSetSupported()
            boolean isSelectionSupported = linkTargetTot != null && EsmClassExtensions.isTableDefined(linkTargetTot)
                    && isSetSupported;
            if (isSelectionSupported) {
                actionsToAdd.add(createTabularReferenceFieldLinkAutocompleteRangeAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
            }

            if ((relFeature != null && esmUtils != null && EsmRelationFeatureExtensions.isUnsetSupported(relFeature, esmUtils))
                    || (relFeature != null && EsmRelationFeatureExtensions.isInlineCreateSupported(relFeature, esmUtils) && isForm)) {
                actionsToAdd.add(createTabularReferenceFieldLinkUnsetAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
            }
        } else if (!EsmTabularReferenceFieldExtensions.isButton(source) && relation.getUpper() == -1) {
            // Multi-valued table actions
            boolean isInlineCreateSupported = relFeature != null && esmUtils != null
                    && EsmRelationFeatureExtensions.isInlineCreateSupported(relFeature, esmUtils);

            if ((relationTargetActionsEnabled && EsmClassExtensions.isViewDefined((TransferObjectType) relation.getTarget()) && !isForm)
                    || (relFeature != null && EsmRelationFeatureExtensions.isInlineCreateSupported(relFeature, esmUtils))) {
                actionsToAdd.add(createTabularReferenceTableRowViewAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
            }

            if (!(isForm && (relFeature != null && relFeature.getRelationKind() == hu.blackbelt.judo.meta.esm.structure.RelationKind.ASSOCIATION))) {
                actionsToAdd.add(createTabularReferenceTableFilterAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
            }

            if (!isForm && EsmReferenceTypedElementExtensions.isRefreshSupported(relation)
                    && (relFeature != null && relFeature.getRelationKind() == hu.blackbelt.judo.meta.esm.structure.RelationKind.ASSOCIATION)) {
                actionsToAdd.add(createTabularReferenceTableRefreshAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
            }

            // Export action
            if (!isForm && esmUtils != null && EsmReferenceTypedElementExtensions.isExportSupported(relation, esmUtils)) {
                actionsToAdd.add(createTabularReferenceTableExportAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
            }

            // Create action (OpenCreateForm or InlineCreate)
            TransferObjectType targetTot = relation.getTarget() instanceof TransferObjectType ? (TransferObjectType) relation.getTarget() : null;
            if (targetTot != null && EsmClassExtensions.isFormDefined(targetTot)
                    && ((relationTargetActionsEnabled && esmUtils != null && EsmReferenceTypedElementExtensions.isCreateSupported(relation, esmUtils))
                        || (relFeature != null && EsmRelationFeatureExtensions.isInlineCreateSupported(relFeature, esmUtils)))) {
                if (source.isIsInlineEditable()) {
                    actionsToAdd.add(createTabularReferenceTableInlineCreateRowAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
                } else {
                    actionsToAdd.add(createTabularReferenceTableCreateAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
                }
            }

            if (relFeature != null && esmUtils != null && EsmRelationFeatureExtensions.isAddSupported(relFeature, esmUtils)) {
                actionsToAdd.add(createTabularReferenceTableAddSelectorOpenPageAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));

                // ETL: if (self.representationComponent == "tag")
                if ("tag".equals(source.getRepresentationComponent())) {
                    actionsToAdd.add(createTabularReferenceTableAutocompleteAddAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
                    actionsToAdd.add(createTabularReferenceTableAutocompleteRangeAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
                }

                // Add Table::Create::Open or InlineCreateRow to the Add Selector page
                // ETL: if (relation.target.isFormDefined() and relation.isCreateSupported())
                if (targetTot != null && EsmClassExtensions.isFormDefined(targetTot)
                        && EsmReferenceTypedElementExtensions.isCreateSupported(relation, esmUtils)) {
                    // Get the Add Selector page to add actions to it
                    try {
                        PageDefinition addSelectorPage = ctx.equivalent(source, PageDefinition.class);
                        if (addSelectorPage != null) {
                            if (source.isIsInlineEditable()) {
                                // ETL: addSelectorPage.actions.add(inlineCreateRowAction)
                                Action inlineCreateRowAction = createTabularReferenceTableAddSelectorInlineCreateRowAction(
                                        source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx);
                                addSelectorPage.getActions().add(inlineCreateRowAction);
                            } else if (!isForm) {
                                // ETL: else if (not isForm) addSelectorPage.actions.add(createOpenAction)
                                Action createOpenAction = createTabularReferenceTableAddSelectorCreateOpenAction(
                                        source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx);
                                addSelectorPage.getActions().add(createOpenAction);
                            }
                        }
                    } catch (Exception e) {
                        LOG.debug("Could not get Add Selector page for {}: {}", source.getName(), e.getMessage());
                    }
                }
            }

            if (relationTargetActionsEnabled && relFeature != null && esmUtils != null
                    && (EsmRelationFeatureExtensions.isSetSupported(relFeature, esmUtils) || EsmRelationFeatureExtensions.isInlineCreateSupported(relFeature, esmUtils))) {
                actionsToAdd.add(createTabularReferenceTableClearAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
            }

            if (relationTargetActionsEnabled && relFeature != null && EsmRelationFeatureExtensions.isDeleteSupported(relFeature)) {
                actionsToAdd.add(createTabularReferenceTableRowDeleteAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
                actionsToAdd.add(createTabularReferenceTableBulkDeleteAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
            }

            // ETL: if (relation.isRemoveSupported() or (relation.isInlineCreateSupported() and isForm))
            boolean isRemoveSupported = relFeature != null && esmUtils != null && EsmRelationFeatureExtensions.isRemoveSupported(relFeature, esmUtils);
            boolean isInlineCreateSupportedForForm = isInlineCreateSupported && isForm;
            if (isRemoveSupported || isInlineCreateSupportedForForm) {
                actionsToAdd.add(createTabularReferenceTableRowRemoveAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
                actionsToAdd.add(createTabularReferenceTableBulkRemoveAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx));
            }
        }

        return actionsToAdd;
    }

    /**
     * Calculate row and table operation call actions for a tabular reference field.
     * Mirrors calculateReferencedRelationTableAndRowActions from tabularReferenceField.eol.
     *
     * @param source The TabularReferenceField
     * @param ownerDataElement The owner data element
     * @param actorType The actor type
     * @param discriminator The discriminator string for IDs
     * @param ctx The transformation context
     * @return List of Actions to add
     */
    public static List<Action> calculateReferencedRelationTableAndRowActions(TabularReferenceField source,
            DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        List<Action> actionsToAdd = new ArrayList<>();

        var relationFeature = source.getRelationFeature();
        ReferenceTypedElement relation = relationFeature != null ? relationFeature.getMember() : null;
        if (relation == null) {
            return actionsToAdd;
        }

        RelationFeature relFeature = relation instanceof RelationFeature ? (RelationFeature) relation : null;

        // Only process if: not button, multi-valued (upper == -1), and target has view defined
        if (EsmTabularReferenceFieldExtensions.isButton(source)) {
            return actionsToAdd;
        }
        if (relation.getUpper() != -1) {
            return actionsToAdd;
        }
        TransferObjectType targetTot = relation.getTarget() instanceof TransferObjectType ? (TransferObjectType) relation.getTarget() : null;
        if (targetTot == null || !EsmClassExtensions.isViewDefined(targetTot)) {
            return actionsToAdd;
        }

        String tabularDiscriminatorId = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceField";
        ClassType targetClassType = ctx.equivalent(targetTot, ClassType.class);

        // Get RelationType for ownerDataElement
        RelationType relationDataElement = null;
        try {
            relationDataElement = ctx.equivalent(relation, RelationType.class);
        } catch (Exception e) {
            LOG.debug("Could not get RelationType for {}", relation.getName());
        }

        // Process row operations (stored in rowOperations containment of TabularReferenceField)
        for (hu.blackbelt.judo.meta.esm.ui.TableOperation rowOp : source.getRowOperations()) {
            hu.blackbelt.judo.meta.esm.ui.OperationForm operationForm = rowOp.getOperationForm();
            if (operationForm == null) continue;

            try {
                // Create the action
                Action operationCallAction = createOperationFormTableRowCallAction(
                    operationForm, relation, targetClassType, relationDataElement, actorType, discriminator, tabularDiscriminatorId, ctx);
                if (operationCallAction != null) {
                    actionsToAdd.add(operationCallAction);
                }
            } catch (Exception e) {
                LOG.debug("Could not create row operation action for {}: {}", operationForm.getName(), e.getMessage());
            }
        }

        // Process table operations
        for (hu.blackbelt.judo.meta.esm.ui.TableOperation tableOp : source.getTableOperations()) {
            hu.blackbelt.judo.meta.esm.ui.OperationForm operationForm = tableOp.getOperationForm();
            if (operationForm == null) continue;

            try {
                Action operationCallAction;
                if (tableOp.isIsBulk()) {
                    operationCallAction = createOperationFormTableBulkCallAction(
                        operationForm, relation, targetClassType, relationDataElement, actorType, discriminator, tabularDiscriminatorId, ctx);
                } else {
                    // Get the TransferObjectType for non-bulk operations
                    TransferObjectType sourceTot = EsmVisualElementExtensions.getTransferObjectType(source);
                    ClassType sourceClassType = sourceTot != null ? ctx.equivalent(sourceTot, ClassType.class) : null;
                    operationCallAction = createOperationFormTableTableCallAction(
                        operationForm, relation, sourceClassType, relationDataElement, actorType, discriminator, tabularDiscriminatorId, ctx);
                }
                if (operationCallAction != null) {
                    actionsToAdd.add(operationCallAction);
                }
            } catch (Exception e) {
                LOG.debug("Could not create table operation action for {}: {}", operationForm.getName(), e.getMessage());
            }
        }

        return actionsToAdd;
    }

    private static Action createOperationFormTableRowCallAction(hu.blackbelt.judo.meta.esm.ui.OperationForm operationForm,
            ReferenceTypedElement relation, ClassType targetClassType, RelationType ownerDataElement,
            ActorType actorType, String discriminator, String tabularDiscriminatorId, TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        String baseId = discriminator + "/(esm/" + IdExtensions.getId(operationForm) + ")/OperationFormTableRowCallAction";
        IdExtensions.setId(action, baseId);
        // ETL: t.name = s.fqName() + "::OperationFormTableRowCallAction" then appends "::" + relation.name
        action.setName(EsmVisualElementExtensions.fqName(operationForm) + "::OperationFormTableRowCallAction::" + relation.getName());
        action.setOwnerDataElement(ownerDataElement);

        // Create action definition - use ParameterlessCallOperationActionDefinition for row operations
        hu.blackbelt.judo.meta.ui.ParameterlessCallOperationActionDefinition actionDef =
            ctx.createTarget(hu.blackbelt.judo.meta.ui.ParameterlessCallOperationActionDefinition.class);
        IdExtensions.setId(actionDef, tabularDiscriminatorId + "/(esm/" + IdExtensions.getId(operationForm) + ")/RowCallOperationActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(operationForm) + "::RowCall");
        actionDef.setTargetType(targetClassType);
        actionDef.setIsContainedRelationAction(true);

        // Set operation from OperationForm
        hu.blackbelt.judo.meta.esm.operation.Operation op = getOperationMember(operationForm);
        if (op != null && targetClassType != null) {
            hu.blackbelt.judo.meta.ui.data.OperationType opType = mapOperationType(op, targetClassType, actorType, ctx);
            if (opType != null) {
                actionDef.setOperation(opType);
            }
        }
        action.setActionDefinition(actionDef);

        LOG.debug("Created OperationFormTableRowCallAction: {}", action.getName());
        return action;
    }

    private static Action createOperationFormTableBulkCallAction(hu.blackbelt.judo.meta.esm.ui.OperationForm operationForm,
            ReferenceTypedElement relation, ClassType targetClassType, RelationType ownerDataElement,
            ActorType actorType, String discriminator, String tabularDiscriminatorId, TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        String baseId = discriminator + "/(esm/" + IdExtensions.getId(operationForm) + ")/OperationFormTableBulkCallAction";
        IdExtensions.setId(action, baseId);
        // ETL: operationCallAction.name += "::" + relation.name
        action.setName(EsmVisualElementExtensions.fqName(operationForm) + "::OperationFormTableBulkCallAction::" + relation.getName());
        action.setOwnerDataElement(ownerDataElement);

        // Create action definition
        hu.blackbelt.judo.meta.ui.BulkCallOperationActionDefinition actionDef =
            ctx.createTarget(hu.blackbelt.judo.meta.ui.BulkCallOperationActionDefinition.class);
        IdExtensions.setId(actionDef, tabularDiscriminatorId + "/(esm/" + IdExtensions.getId(operationForm) + ")/BulkCallOperationActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(operationForm) + "::BulkCall");
        actionDef.setTargetType(targetClassType);
        actionDef.setIsContainedRelationAction(true);
        actionDef.setIsBulk(true);

        // Set operation from OperationForm
        hu.blackbelt.judo.meta.esm.operation.Operation op = getOperationMember(operationForm);
        if (op != null && targetClassType != null) {
            hu.blackbelt.judo.meta.ui.data.OperationType opType = mapOperationType(op, targetClassType, actorType, ctx);
            if (opType != null) {
                actionDef.setOperation(opType);
            }
        }
        action.setActionDefinition(actionDef);

        LOG.debug("Created OperationFormTableBulkCallAction: {}", action.getName());
        return action;
    }

    private static Action createOperationFormTableTableCallAction(hu.blackbelt.judo.meta.esm.ui.OperationForm operationForm,
            ReferenceTypedElement relation, ClassType sourceClassType, RelationType ownerDataElement,
            ActorType actorType, String discriminator, String tabularDiscriminatorId, TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        String baseId = discriminator + "/(esm/" + IdExtensions.getId(operationForm) + ")/OperationFormTableTableCallAction";
        IdExtensions.setId(action, baseId);
        // ETL: operationCallAction.name += "::" + relation.name
        action.setName(EsmVisualElementExtensions.fqName(operationForm) + "::OperationFormTableTableCallAction::" + relation.getName());
        action.setOwnerDataElement(ownerDataElement);

        // Create action definition - use CallOperationActionDefinition for non-bulk table operations
        hu.blackbelt.judo.meta.ui.CallOperationActionDefinition actionDef =
            ctx.createTarget(hu.blackbelt.judo.meta.ui.CallOperationActionDefinition.class);
        IdExtensions.setId(actionDef, tabularDiscriminatorId + "/(esm/" + IdExtensions.getId(operationForm) + ")/CallOperationActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(operationForm) + "::TableCall");
        actionDef.setIsContainedRelationAction(false);

        // Set operation from OperationForm
        hu.blackbelt.judo.meta.esm.operation.Operation op = getOperationMember(operationForm);
        if (op != null && sourceClassType != null) {
            hu.blackbelt.judo.meta.ui.data.OperationType opType = mapOperationType(op, sourceClassType, actorType, ctx);
            if (opType != null) {
                actionDef.setOperation(opType);
            }
        }
        action.setActionDefinition(actionDef);

        LOG.debug("Created OperationFormTableTableCallAction: {}", action.getName());
        return action;
    }

    // ==================== Helper Methods ====================

    private static RelationType mapRelationType(ReferenceTypedElement relation, ClassType classType, TransformationContext ctx) {
        if (classType == null || classType.getRelations() == null) {
            try {
                return ctx.equivalent(relation, RelationType.class);
            } catch (Exception e) {
                return null;
            }
        }
        RelationType found = classType.getRelations().stream()
            .filter(rt -> rt.getName().equals(relation.getName()))
            .findFirst()
            .orElse(null);

        if (found == null) {
            try {
                found = ctx.equivalent(relation, RelationType.class);
            } catch (Exception e) {
                // Ignore
            }
        }
        return found;
    }

    // ==================== Button Type Actions ====================

    private static Action createTabularReferenceFieldButtonOpenPageAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldButtonOpenPageAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldButtonOpenPageAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.OpenPageActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.OpenPageActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldButtonOpenPageActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::View");
        action.setActionDefinition(actionDef);

        return action;
    }

    private static Action createTabularReferenceFieldButtonPreFetchAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldButtonPreFetchAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldButtonPreFetchAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.RefreshActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.RefreshActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldButtonPreFetchActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::PreFetch");
        action.setActionDefinition(actionDef);

        return action;
    }

    // ==================== Link Type Actions ====================

    private static Action createTabularReferenceFieldLinkViewAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkViewAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkViewAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.OpenPageActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.OpenPageActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkViewActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::View");
        action.setActionDefinition(actionDef);

        return action;
    }

    private static Action createTabularReferenceFieldLinkCreateAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkCreateAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkCreateAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkCreateActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Create::Open");
        actionDef.setIsContainedRelationAction(true);
        action.setActionDefinition(actionDef);

        // Set target page definition
        try {
            PageDefinition formPage = ctx.equivalentDiscriminated(relation, PageDefinition.class, RELATION_FEATURE_FORM, null);
            if (formPage != null) {
                action.setTargetPageDefinition(formPage);
            }
        } catch (Exception e) {
            LOG.debug("Could not find RelationFeatureForm for: {}", relation.getName());
        }

        return action;
    }

    private static Action createTabularReferenceFieldLinkDeleteAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkDeleteAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkDeleteAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.DeleteActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.DeleteActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkDeleteActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Delete");
        action.setActionDefinition(actionDef);

        return action;
    }

    private static Action createTabularReferenceFieldLinkSetSelectorOpenPageAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkSetSelectorOpenPageAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkSetSelectorOpenPageAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // Use OpenSetSelectorActionDefinition for Set selectors
        hu.blackbelt.judo.meta.ui.OpenSetSelectorActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.OpenSetSelectorActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkSetSelectorOpenPageActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Set::Open::Selector");
        actionDef.setIsContainedRelationAction(true);
        action.setActionDefinition(actionDef);

        return action;
    }

    private static Action createTabularReferenceFieldLinkUnsetAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkUnsetAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkUnsetAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.UnsetActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.UnsetActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkUnsetActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Unset");
        action.setActionDefinition(actionDef);

        return action;
    }

    private static Action createTabularReferenceFieldLinkRefreshAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkRefreshAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkRefreshAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.RefreshActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.RefreshActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkRefreshActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Refresh");
        actionDef.setIsContainedRelationAction(true);
        action.setActionDefinition(actionDef);

        return action;
    }

    private static Action createTabularReferenceFieldLinkAutocompleteSetAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkAutocompleteSetAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkAutocompleteSetAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.AutocompleteSetActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.AutocompleteSetActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkAutocompleteSetActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::AutocompleteSet");
        actionDef.setIsContainedRelationAction(true);
        if (relation.getTarget() instanceof TransferObjectType) {
            ClassType targetType = ctx.equivalent(relation.getTarget(), ClassType.class);
            if (targetType != null) {
                actionDef.setTargetType(targetType);
            }
        }
        action.setActionDefinition(actionDef);

        return action;
    }

    private static Action createTabularReferenceFieldLinkAutocompleteRangeAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkAutocompleteRangeAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkAutocompleteRangeAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.AutocompleteRangeActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.AutocompleteRangeActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkAutocompleteRangeActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Autocomplete");
        actionDef.setIsContainedRelationAction(true);
        if (relation.getTarget() instanceof TransferObjectType) {
            ClassType targetType = ctx.equivalent(relation.getTarget(), ClassType.class);
            if (targetType != null) {
                actionDef.setTargetType(targetType);
            }
        }
        action.setActionDefinition(actionDef);

        return action;
    }

    // ==================== Table Type Actions ====================

    private static Action createTabularReferenceTableRowViewAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRowViewAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableRowViewAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.OpenPageActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.OpenPageActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRowViewActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::View");
        action.setActionDefinition(actionDef);

        // Set targetPageDefinition to the RelationFeatureView page
        if (relation instanceof RelationFeature) {
            RelationFeature relFeature = (RelationFeature) relation;
            try {
                PageDefinition viewPage = ctx.equivalentDiscriminated(relFeature, PageDefinition.class, RELATION_FEATURE_VIEW, null);
                if (viewPage != null) {
                    action.setTargetPageDefinition(viewPage);
                }
            } catch (Exception e) {
                LOG.debug("Could not find RelationFeatureView for {}: {}", relation.getName(), e.getMessage());
            }
        }

        return action;
    }

    private static Action createTabularReferenceTableFilterAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableFilterAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableFilterAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.FilterActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.FilterActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableFilterActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Filter");
        action.setActionDefinition(actionDef);

        return action;
    }

    private static Action createTabularReferenceTableRefreshAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRefreshAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableRefreshAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.RefreshActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.RefreshActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRefreshActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Refresh");
        action.setActionDefinition(actionDef);

        return action;
    }

    private static Action createTabularReferenceTableExportAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableExportAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableExportAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.ExportActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.ExportActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableExportActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Export");
        action.setActionDefinition(actionDef);

        return action;
    }

    private static Action createTabularReferenceTableCreateAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableCreateAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableCreateAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableCreateOpenActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Create::Open");
        actionDef.setIsContainedRelationAction(true);
        action.setActionDefinition(actionDef);

        // Set targetPageDefinition to RelationFeatureForm
        try {
            PageDefinition formPage = ctx.equivalentDiscriminated(relation, PageDefinition.class, RELATION_FEATURE_FORM, null);
            if (formPage != null) {
                action.setTargetPageDefinition(formPage);
            }
        } catch (Exception e) {
            LOG.debug("Could not find RelationFeatureForm for: {}", relation.getName());
        }

        return action;
    }

    private static Action createTabularReferenceTableInlineCreateRowAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableInlineCreateRowAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableInlineCreateRowAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.InlineCreateRowActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.InlineCreateRowActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableInlineCreateRowActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Inline::Create::Row");
        actionDef.setIsContainedRelationAction(true);
        action.setActionDefinition(actionDef);

        // Set targetPageDefinition
        try {
            PageDefinition formPage = ctx.equivalentDiscriminated(relation, PageDefinition.class, RELATION_FEATURE_FORM, null);
            if (formPage != null) {
                action.setTargetPageDefinition(formPage);
            }
        } catch (Exception e) {
            LOG.debug("Could not find RelationFeatureForm for: {}", relation.getName());
        }

        return action;
    }

    private static Action createTabularReferenceTableAddSelectorOpenPageAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableAddSelectorOpenPageAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableAddSelectorOpenPageAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // Use OpenAddSelectorActionDefinition for Add selectors
        hu.blackbelt.judo.meta.ui.OpenAddSelectorActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.OpenAddSelectorActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableAddSelectorOpenPageActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Add::Open::Selector");
        actionDef.setIsContainedRelationAction(true);
        action.setActionDefinition(actionDef);

        return action;
    }

    private static Action createTabularReferenceTableAddSelectorCreateOpenAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldTableAddSelectorTableCreateOpenAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::Table::Create::Open");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // Set targetPageDefinition to RelationFeatureForm
        RelationFeature relFeature = relation instanceof RelationFeature ? (RelationFeature) relation : null;
        if (relFeature != null) {
            try {
                PageDefinition formPage = ctx.equivalent(relFeature, PageDefinition.class);
                action.setTargetPageDefinition(formPage);
            } catch (Exception e) {
                LOG.debug("Could not get RelationFeatureForm for {}: {}", source.getName(), e.getMessage());
            }
        }

        // Use OpenCreateFormActionDefinition
        hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldTableAddSelectorTableCreateOpenActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::AddSelector::Create::Open");
        action.setActionDefinition(actionDef);

        LOG.debug("TabularReferenceTableAddSelectorCreateOpenAction: {}", action.getName());
        return action;
    }

    private static Action createTabularReferenceTableAddSelectorInlineCreateRowAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldTableAddSelectorTableInlineCreateRowAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::Inline::Create::Row");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // Set targetPageDefinition to RelationFeatureForm
        RelationFeature relFeature = relation instanceof RelationFeature ? (RelationFeature) relation : null;
        if (relFeature != null) {
            try {
                PageDefinition formPage = ctx.equivalent(relFeature, PageDefinition.class);
                action.setTargetPageDefinition(formPage);
            } catch (Exception e) {
                LOG.debug("Could not get RelationFeatureForm for {}: {}", source.getName(), e.getMessage());
            }
        }

        // Use InlineCreateRowActionDefinition
        hu.blackbelt.judo.meta.ui.InlineCreateRowActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.InlineCreateRowActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldTableAddSelectorTableInlineCreateRowActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::AddSelector::Inline::Create::Row");
        action.setActionDefinition(actionDef);

        LOG.debug("TabularReferenceTableAddSelectorInlineCreateRowAction: {}", action.getName());
        return action;
    }

    private static Action createTabularReferenceTableClearAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableClearAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableClearAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.ClearActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.ClearActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableClearActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Clear");
        action.setActionDefinition(actionDef);

        return action;
    }

    private static Action createTabularReferenceTableRowDeleteAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRowDeleteAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableRowDeleteAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.RowDeleteActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.RowDeleteActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRowDeleteActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Delete");
        action.setActionDefinition(actionDef);

        return action;
    }

    private static Action createTabularReferenceTableBulkDeleteAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableBulkDeleteAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableBulkDeleteAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.BulkDeleteActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.BulkDeleteActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableBulkDeleteActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::BulkDelete");
        actionDef.setIsBulk(true);
        action.setActionDefinition(actionDef);

        return action;
    }

    private static Action createTabularReferenceTableRowRemoveAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRowRemoveAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableRowRemoveAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.RemoveActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.RemoveActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRowRemoveActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Remove");
        action.setActionDefinition(actionDef);

        return action;
    }

    private static Action createTabularReferenceTableBulkRemoveAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, discriminator + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableBulkRemoveAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableBulkRemoveAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        hu.blackbelt.judo.meta.ui.BulkRemoveActionDefinition actionDef = ctx.createTarget(hu.blackbelt.judo.meta.ui.BulkRemoveActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableBulkRemoveActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::BulkRemove");
        actionDef.setIsBulk(true);
        action.setActionDefinition(actionDef);

        return action;
    }

    // ==================== Autocomplete Actions (for tag representationComponent) ====================

    private static Action createTabularReferenceTableAutocompleteAddAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableAutocompleteAddAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableAutocompleteAddAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // Get the ActionDefinition - it's created by TabularReferenceFieldTableTransformations
        // Use ctx.equivalent to get the existing ActionDefinition
        try {
            hu.blackbelt.judo.meta.ui.AutocompleteAddActionDefinition actionDef = ctx.equivalent(source, hu.blackbelt.judo.meta.ui.AutocompleteAddActionDefinition.class);
            action.setActionDefinition(actionDef);
        } catch (Exception e) {
            LOG.debug("Could not find AutocompleteAddActionDefinition for {}: {}", source.getName(), e.getMessage());
        }

        LOG.debug("TabularReferenceTableAutocompleteAddAction: {}", action.getName());
        return action;
    }

    private static Action createTabularReferenceTableAutocompleteRangeAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = UiFactory.eINSTANCE.createAction();
        IdExtensions.setId(action, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableAutocompleteRangeAction");
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableAutocompleteRangeAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // Get the ActionDefinition - it's created by TabularReferenceFieldTableTransformations
        // Use ctx.equivalent to get the existing ActionDefinition
        try {
            hu.blackbelt.judo.meta.ui.AutocompleteRangeActionDefinition actionDef = ctx.equivalent(source, hu.blackbelt.judo.meta.ui.AutocompleteRangeActionDefinition.class);
            action.setActionDefinition(actionDef);
        } catch (Exception e) {
            LOG.debug("Could not find AutocompleteRangeActionDefinition for {}: {}", source.getName(), e.getMessage());
        }

        LOG.debug("TabularReferenceTableAutocompleteRangeAction: {}", action.getName());
        return action;
    }

    // ==================== Operation Helper Methods ====================

    /**
     * Get the operation member from an OperationForm.
     */
    private static hu.blackbelt.judo.meta.esm.operation.Operation getOperationMember(hu.blackbelt.judo.meta.esm.ui.OperationForm operationForm) {
        if (operationForm.getOperationReference() != null) {
            return operationForm.getOperationReference().getMember();
        }
        return null;
    }

    /**
     * Map ESM Operation to UI OperationType.
     * Mirrors the mapOperationType operation from operation.eol.
     */
    private static hu.blackbelt.judo.meta.ui.data.OperationType mapOperationType(hu.blackbelt.judo.meta.esm.operation.Operation op,
            ClassType ownerClass, ActorType actorType, TransformationContext ctx) {
        if (op == null) {
            return null;
        }

        // Try to find existing OperationType in the owner class
        if (ownerClass != null && ownerClass.getOperations() != null) {
            for (hu.blackbelt.judo.meta.ui.data.OperationType opType : ownerClass.getOperations()) {
                if (opType.getName() != null && opType.getName().equals(op.getName())) {
                    return opType;
                }
            }
        }

        // Try to get existing OperationType via equivalence
        try {
            hu.blackbelt.judo.meta.ui.data.OperationType opType = ctx.equivalent(op, hu.blackbelt.judo.meta.ui.data.OperationType.class);
            if (opType != null) {
                return opType;
            }
        } catch (Exception e) {
            LOG.debug("Could not find OperationType equivalent for: {}", op.getName());
        }

        // Create new OperationType inline if needed
        hu.blackbelt.judo.meta.ui.data.OperationType opType = ctx.createTarget(hu.blackbelt.judo.meta.ui.data.OperationType.class);
        IdExtensions.setId(opType, actorType.getName() + "/(esm/" + IdExtensions.getId(op) + ")/OperationType");
        opType.setName(op.getName());

        // Add to owner class operations if owner class is provided
        if (ownerClass != null && !ownerClass.getOperations().contains(opType)) {
            ownerClass.getOperations().add(opType);
        }

        return opType;
    }

    // ==================== Action Definition Helper Methods ====================

    /**
     * Get action definition for table row operations.
     * Mirrors ETL operationForm.getActionDefinitionForTableRow(discriminatorId) from operationForm.eol.
     */
    private static hu.blackbelt.judo.meta.ui.ActionDefinition getActionDefinitionForTableRow(
            hu.blackbelt.judo.meta.esm.ui.OperationForm operationForm, String discriminatorId, TransformationContext ctx) {
        try {
            if (EsmOperationFormExtensions.hasInputParameter(operationForm)) {
                if (EsmOperationFormExtensions.hasSelectorInput(operationForm)) {
                    // ETL: ret = self.equivalentDiscriminated("OperationFormTableRowMappedInputCallSelectorOpenPageActionDefinition", discriminatorId);
                    return ctx.equivalentDiscriminated(operationForm,
                        hu.blackbelt.judo.meta.ui.OpenOperationInputSelectorActionDefinition.class,
                        "OperationFormTableRowMappedInputCallSelectorOpenPageActionDefinition", discriminatorId);
                } else {
                    // ETL: ret = self.equivalentDiscriminated("OperationFormTableRowOpenPageUnmappedInputActionDefinition", discriminatorId);
                    return ctx.equivalentDiscriminated(operationForm,
                        hu.blackbelt.judo.meta.ui.OpenOperationInputFormActionDefinition.class,
                        "OperationFormTableRowOpenPageUnmappedInputActionDefinition", discriminatorId);
                }
            } else {
                // ETL: ret = self.equivalentDiscriminated("OperationFormTableRowCallActionDefinition", discriminatorId);
                return ctx.equivalentDiscriminated(operationForm,
                    hu.blackbelt.judo.meta.ui.ParameterlessCallOperationActionDefinition.class,
                    "OperationFormTableRowCallActionDefinition", discriminatorId);
            }
        } catch (Exception e) {
            LOG.debug("Could not get action definition for table row {}: {}", operationForm.getName(), e.getMessage());
            return null;
        }
    }

    /**
     * Get action definition for table non-bulk operations.
     * Mirrors ETL operationForm.getActionDefinitionForTableNonBulk(discriminatorId) from operationForm.eol.
     */
    private static hu.blackbelt.judo.meta.ui.ActionDefinition getActionDefinitionForTableNonBulk(
            hu.blackbelt.judo.meta.esm.ui.OperationForm operationForm, String discriminatorId, TransformationContext ctx) {
        try {
            if (EsmOperationFormExtensions.hasInputParameter(operationForm)) {
                if (EsmOperationFormExtensions.hasSelectorInput(operationForm)) {
                    // ETL: ret = self.equivalentDiscriminated("OperationFormTableNonBulkMappedInputCallSelectorOpenPageActionDefinition", discriminatorId);
                    return ctx.equivalentDiscriminated(operationForm,
                        hu.blackbelt.judo.meta.ui.OpenOperationInputSelectorActionDefinition.class,
                        "OperationFormTableNonBulkMappedInputCallSelectorOpenPageActionDefinition", discriminatorId);
                } else {
                    // ETL: ret = self.equivalentDiscriminated("OperationFormTableNonBulkOpenPageUnmappedInputActionDefinition", discriminatorId);
                    return ctx.equivalentDiscriminated(operationForm,
                        hu.blackbelt.judo.meta.ui.OpenOperationInputFormActionDefinition.class,
                        "OperationFormTableNonBulkOpenPageUnmappedInputActionDefinition", discriminatorId);
                }
            } else {
                // ETL: ret = self.equivalentDiscriminated("OperationFormTableNonBulkCallActionDefinition", discriminatorId);
                return ctx.equivalentDiscriminated(operationForm,
                    hu.blackbelt.judo.meta.ui.ParameterlessCallOperationActionDefinition.class,
                    "OperationFormTableNonBulkCallActionDefinition", discriminatorId);
            }
        } catch (Exception e) {
            LOG.debug("Could not get action definition for table non-bulk {}: {}", operationForm.getName(), e.getMessage());
            return null;
        }
    }

    /**
     * Set targetDataElement on action based on operation parameters.
     * Mirrors ETL operationForm.getOperationReference().getMember().mapOperationType(targetClassType, operationForm).
     */
    private static void setTargetDataElement(Action action, hu.blackbelt.judo.meta.esm.ui.OperationForm operationForm,
            ClassType targetClassType, TransformationContext ctx) {
        try {
            hu.blackbelt.judo.meta.esm.operation.Operation op = getOperationMember(operationForm);
            if (op != null && targetClassType != null) {
                // Find or create the OperationType
                hu.blackbelt.judo.meta.ui.data.OperationType opType = null;
                if (targetClassType.getOperations() != null) {
                    opType = targetClassType.getOperations().stream()
                        .filter(ot -> ot.getName() != null && ot.getName().equals(op.getName()))
                        .findFirst()
                        .orElse(null);
                }
                if (opType != null) {
                    action.setTargetDataElement(opType);
                }
            }
        } catch (Exception e) {
            LOG.debug("Could not set targetDataElement for {}: {}", operationForm.getName(), e.getMessage());
        }
    }
}
