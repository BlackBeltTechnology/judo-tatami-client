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
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.*;

/**
 * Utility class for calculating TabularReferenceField actions.
 * This mirrors the calculateActions operation from tabularReferenceField.eol.
 */
public final class TabularReferenceFieldActionUtils {

    private static final Logger LOG = LoggerFactory.getLogger(TabularReferenceFieldActionUtils.class);

    /**
     * Tracks suffix call counts per (operationForm, ruleName) pair.
     * In ETL, when the same OperationForm's action is obtained via equivalentDiscriminated() from
     * multiple pages, the first caller gets the original (with 1 suffix appended by the caller),
     * and subsequent callers get clones that inherit the first suffix mutation and then append their own.
     *
     * <p>We use a simple counter: first call → 1 suffix, subsequent calls → 2 suffixes.
     * ZETA's arrival order (determined by model iteration) matches ETL's order in most cases.
     */
    private static final java.util.concurrent.ConcurrentHashMap<String, java.util.concurrent.atomic.AtomicInteger>
            callCountMap = new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * Get the extra suffix count for a given operationForm + ruleName combination.
     * Returns 0 for the first caller (1 suffix total), 1 for subsequent callers (2 suffixes total).
     */
    private static int getExtraSuffixCount(hu.blackbelt.judo.meta.esm.ui.OperationForm operationForm, String ruleName) {
        String key = System.identityHashCode(operationForm) + "::" + ruleName;
        int callIndex = callCountMap.computeIfAbsent(key, k -> new java.util.concurrent.atomic.AtomicInteger(0)).getAndIncrement();
        return Math.min(callIndex, 1);
    }

    /**
     * Clear the call count cache. Should be called before each transformation run.
     */
    public static void clearCallCountCache() {
        callCountMap.clear();
    }

    private TabularReferenceFieldActionUtils() {
        // Utility class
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
        if (EsmVisualElementExtensions.fqName(source).contains("rackDimensionTemplateGroup")) {
            LOG.warn("CALC_ACTIONS: field={}, relation={}@{}, name={}, target={}",
                EsmVisualElementExtensions.fqName(source),
                relation.getClass().getSimpleName(), System.identityHashCode(relation),
                relation instanceof hu.blackbelt.judo.meta.esm.structure.RelationFeature
                    ? ((hu.blackbelt.judo.meta.esm.structure.RelationFeature) relation).getName() : "N/A",
                relation.getTarget() != null ? relation.getTarget().getName() : "null");
        }

        // Get target data element
        TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(source);
        if (tot == null) {
            return actionsToAdd;
        }
        ClassType classType = ctx.equivalent(tot, CLASS_TYPE);
        RelationType targetDataElement = mapRelationType(relation, classType, ctx);

        RelationFeature relFeature = relation instanceof RelationFeature ? (RelationFeature) relation : null;

        LOG.debug("calculateActions: field={}, upper={}, isButton={}, relFeature={}, relType={}, isRefreshSupported={}",
            EsmVisualElementExtensions.fqName(source), relation.getUpper(),
            EsmTabularReferenceFieldExtensions.isButton(source),
            relFeature != null ? relFeature.getName() + "/" + relFeature.getRelationKind() : "null",
            relation.getClass().getSimpleName(),
            EsmReferenceTypedElementExtensions.isRefreshSupported(relation));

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
                Action setSelOpenPageAction = createTabularReferenceFieldLinkSetSelectorOpenPageAction(source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx);
                actionsToAdd.add(setSelOpenPageAction);

                // ETL: Add Create::Open or InlineCreateRow to the setter page
                // if (relationTargetActionsEnabled and relation.isCreateSupported() and not isForm)
                if (relationTargetActionsEnabled && esmUtils != null
                        && EsmReferenceTypedElementExtensions.isCreateSupported(relation, esmUtils) && !isForm) {
                    PageDefinition setterPage = setSelOpenPageAction.getTargetPageDefinition();
                    if (setterPage != null) {
                        // ETL uses equivalent() which returns the same cached object - last caller's ownerDataElement wins.
                        // Mimic by updating ownerDataElement on existing action if already added.
                        String expectedName = EsmVisualElementExtensions.fqName(source) + "::Table::Create::Open";
                        String expectedInlineName = EsmVisualElementExtensions.fqName(source) + "::Inline::Create::Row";
                        Action existingAction = setterPage.getActions().stream()
                                .filter(a -> expectedName.equals(a.getName()) || expectedInlineName.equals(a.getName()))
                                .findFirst().orElse(null);
                        if (existingAction != null) {
                            // Update ownerDataElement to match ETL's last-caller-wins behavior
                            existingAction.setOwnerDataElement(ownerDataElement);
                        } else {
                            if (source.isIsInlineEditable()) {
                                Action inlineCreateRowAction = createTabularReferenceFieldLinkSetSelectorInlineCreateRowAction(
                                        source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx);
                                setterPage.getActions().add(inlineCreateRowAction);
                            } else {
                                Action createOpenAction = createTabularReferenceFieldLinkSetSelectorCreateOpenAction(
                                        source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx);
                                setterPage.getActions().add(createOpenAction);
                            }
                        }
                    }
                }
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
                // ETL: if (relation.target.isFormDefined() and relationTargetActionsEnabled and relation.isCreateSupported() and not isForm)
                if (targetTot != null && EsmClassExtensions.isFormDefined(targetTot)
                        && relationTargetActionsEnabled
                        && EsmReferenceTypedElementExtensions.isCreateSupported(relation, esmUtils) && !isForm) {
                    // Get the Add Selector page to add actions to it - use named lookup
                    try {
                        PageDefinition addSelectorPage = ctx.equivalent(source, TABULAR_REFERENCE_FIELD_TABLE_ADD_SELECTOR_PAGE_DEFINITION);
                        if (addSelectorPage != null) {
                            // ETL uses equivalent() which returns the same cached object - last caller's ownerDataElement wins.
                            // Mimic by updating ownerDataElement on existing action if already added.
                            String expectedName = EsmVisualElementExtensions.fqName(source) + "::Table::Create::Open";
                            String expectedInlineName = EsmVisualElementExtensions.fqName(source) + "::Inline::Create::Row";
                            Action existingAction = addSelectorPage.getActions().stream()
                                    .filter(a -> expectedName.equals(a.getName()) || expectedInlineName.equals(a.getName()))
                                    .findFirst().orElse(null);
                            if (existingAction != null) {
                                // Update ownerDataElement to match ETL's last-caller-wins behavior
                                existingAction.setOwnerDataElement(ownerDataElement);
                            } else {
                                if (source.isIsInlineEditable()) {
                                    // ETL: addSelectorPage.actions.add(inlineCreateRowAction)
                                    Action inlineCreateRowAction = createTabularReferenceTableAddSelectorInlineCreateRowAction(
                                            source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx);
                                    addSelectorPage.getActions().add(inlineCreateRowAction);
                                } else {
                                    // ETL: else if (not isForm) addSelectorPage.actions.add(createOpenAction)
                                    Action createOpenAction = createTabularReferenceTableAddSelectorCreateOpenAction(
                                            source, relation, targetDataElement, ownerDataElement, actorType, discriminator, ctx);
                                    addSelectorPage.getActions().add(createOpenAction);
                                }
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
        ClassType targetClassType = ctx.equivalent(targetTot, CLASS_TYPE);

        // Get RelationType for ownerDataElement - use named equivalent
        RelationType relationDataElement = null;
        try {
            if (relation instanceof hu.blackbelt.judo.meta.esm.accesspoint.Access) {
                relationDataElement = (RelationType) ctx.equivalent(relation, ACCESS);
            } else {
                relationDataElement = (RelationType) ctx.equivalent(relation, RELATION_TYPE);
            }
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
                    ClassType sourceClassType = sourceTot != null ? ctx.equivalent(sourceTot, CLASS_TYPE) : null;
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
        // ETL: operationForm.equivalentDiscriminated("OperationFormTableRowCallAction", discriminator)
        // With CLONE_CURRENT_STATE strategy, first caller gets original, subsequent callers get
        // clones of the current (mutated) state — matching ETL's id.eol semantics.
        Action action = ctx.equivalentDiscriminated(operationForm, Action.class,
                "OperationFormTableRowCallAction", discriminator);

        // ETL: operationCallAction.name += "::" + relation.name
        action.setName(action.getName() + "::" + relation.getName());
        action.setOwnerDataElement(ownerDataElement);

        // ETL: operationCallAction.targetDataElement = operationForm.getOperationReference().getMember().mapOperationType(...)
        hu.blackbelt.judo.meta.esm.operation.Operation op = getOperationMember(operationForm);
        if (op != null && targetClassType != null) {
            hu.blackbelt.judo.meta.ui.data.OperationType opType = mapOperationType(op, targetClassType, actorType, ctx);
            if (opType != null) {
                action.setTargetDataElement(opType);
            }
        }

        // Get action definition using tabular discriminator
        // ETL: operationCallAction.actionDefinition = operationForm.getActionDefinitionForTableRow(tabularDiscriminatorId)
        hu.blackbelt.judo.meta.ui.ActionDefinition actionDef = null;
        if (EsmOperationFormExtensions.hasInputParameter(operationForm)) {
            if (EsmOperationFormExtensions.hasSelectorInput(operationForm)) {
                actionDef = ctx.equivalentDiscriminated(operationForm,
                    hu.blackbelt.judo.meta.ui.OpenOperationInputSelectorActionDefinition.class,
                    "OperationFormTableRowMappedInputCallSelectorOpenPageActionDefinition", tabularDiscriminatorId);
            } else {
                actionDef = ctx.equivalentDiscriminated(operationForm,
                    hu.blackbelt.judo.meta.ui.OpenOperationInputFormActionDefinition.class,
                    "OperationFormTableRowOpenPageUnmappedInputActionDefinition", tabularDiscriminatorId);
            }
        } else {
            actionDef = ctx.equivalentDiscriminated(operationForm,
                hu.blackbelt.judo.meta.ui.ParameterlessCallOperationActionDefinition.class,
                "OperationFormTableRowCallActionDefinition", tabularDiscriminatorId);
        }
        if (actionDef != null) {
            actionDef.setTargetType(targetClassType);
            actionDef.setIsContainedRelationAction(true);
        }
        action.setActionDefinition(actionDef);

        LOG.debug("Created OperationFormTableRowCallAction: {}", action.getName());
        return action;
    }

    private static Action createOperationFormTableBulkCallAction(hu.blackbelt.judo.meta.esm.ui.OperationForm operationForm,
            ReferenceTypedElement relation, ClassType targetClassType, RelationType ownerDataElement,
            ActorType actorType, String discriminator, String tabularDiscriminatorId, TransformationContext ctx) {
        // ETL: operationForm.equivalentDiscriminated("OperationFormTableBulkCallAction", discriminator)
        // With CLONE_CURRENT_STATE strategy, cloning matches ETL's id.eol semantics.
        Action action = ctx.equivalentDiscriminated(operationForm, Action.class,
                "OperationFormTableBulkCallAction", discriminator);

        // ETL: operationCallAction.name += "::" + relation.name
        action.setName(action.getName() + "::" + relation.getName());
        action.setOwnerDataElement(ownerDataElement);

        // ETL: operationCallAction.targetDataElement = operationForm.getOperationReference().getMember().mapOperationType(...)
        hu.blackbelt.judo.meta.esm.operation.Operation op = getOperationMember(operationForm);
        if (op != null && targetClassType != null) {
            hu.blackbelt.judo.meta.ui.data.OperationType opType = mapOperationType(op, targetClassType, actorType, ctx);
            if (opType != null) {
                action.setTargetDataElement(opType);
            }
        }

        // Get action definition using tabular discriminator
        hu.blackbelt.judo.meta.ui.BulkCallOperationActionDefinition actionDef =
            ctx.equivalentDiscriminated(operationForm, hu.blackbelt.judo.meta.ui.BulkCallOperationActionDefinition.class,
                "OperationFormTableBulkCallActionDefinition", tabularDiscriminatorId);
        if (actionDef != null) {
            actionDef.setTargetType(targetClassType);
            actionDef.setIsContainedRelationAction(true);
        }
        action.setActionDefinition(actionDef);

        LOG.debug("Created OperationFormTableBulkCallAction: {}", action.getName());
        return action;
    }

    private static Action createOperationFormTableTableCallAction(hu.blackbelt.judo.meta.esm.ui.OperationForm operationForm,
            ReferenceTypedElement relation, ClassType sourceClassType, RelationType ownerDataElement,
            ActorType actorType, String discriminator, String tabularDiscriminatorId, TransformationContext ctx) {
        // ETL: operationForm.equivalentDiscriminated("OperationFormTableTableCallAction", discriminator)
        // With CLONE_CURRENT_STATE strategy, cloning matches ETL's id.eol semantics.
        Action action = ctx.equivalentDiscriminated(operationForm, Action.class,
                "OperationFormTableTableCallAction", discriminator);

        // ETL: operationCallAction.name += "::" + relation.name
        action.setName(action.getName() + "::" + relation.getName());
        action.setOwnerDataElement(ownerDataElement);

        // ETL: operationCallAction.targetDataElement = operationForm.getOperationReference().getMember().mapOperationType(...)
        hu.blackbelt.judo.meta.esm.operation.Operation op = getOperationMember(operationForm);
        if (op != null && sourceClassType != null) {
            hu.blackbelt.judo.meta.ui.data.OperationType opType = mapOperationType(op, sourceClassType, actorType, ctx);
            if (opType != null) {
                action.setTargetDataElement(opType);
            }
        }

        // Get action definition using tabular discriminator
        // ETL: operationCallAction.actionDefinition = operationForm.getActionDefinitionForTableNonBulk(tabularDiscriminatorId)
        hu.blackbelt.judo.meta.ui.ActionDefinition actionDef = null;
        if (EsmOperationFormExtensions.hasInputParameter(operationForm)) {
            if (EsmOperationFormExtensions.hasSelectorInput(operationForm)) {
                actionDef = ctx.equivalentDiscriminated(operationForm,
                    hu.blackbelt.judo.meta.ui.OpenOperationInputSelectorActionDefinition.class,
                    "OperationFormTableNonBulkMappedInputCallSelectorOpenPageActionDefinition", tabularDiscriminatorId);
            } else {
                actionDef = ctx.equivalentDiscriminated(operationForm,
                    hu.blackbelt.judo.meta.ui.OpenOperationInputFormActionDefinition.class,
                    "OperationFormTableNonBulkOpenPageUnmappedInputActionDefinition", tabularDiscriminatorId);
            }
        } else {
            actionDef = ctx.equivalentDiscriminated(operationForm,
                hu.blackbelt.judo.meta.ui.ParameterlessCallOperationActionDefinition.class,
                "OperationFormTableNonBulkCallActionDefinition", tabularDiscriminatorId);
        }
        if (actionDef != null) {
            actionDef.setIsContainedRelationAction(false);
        }
        action.setActionDefinition(actionDef);

        LOG.debug("Created OperationFormTableTableCallAction: {}", action.getName());
        return action;
    }

    // ==================== Helper Methods ====================

    private static RelationType mapRelationType(ReferenceTypedElement relation, ClassType classType, TransformationContext ctx) {
        if (classType == null || classType.getRelations() == null) {
            try {
                // Use named equivalent based on type
                if (relation instanceof hu.blackbelt.judo.meta.esm.accesspoint.Access) {
                    return (RelationType) ctx.equivalent(relation, ACCESS);
                } else {
                    return (RelationType) ctx.equivalent(relation, RELATION_TYPE);
                }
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
                // Use named equivalent based on type
                if (relation instanceof hu.blackbelt.judo.meta.esm.accesspoint.Access) {
                    found = (RelationType) ctx.equivalent(relation, ACCESS);
                } else {
                    found = (RelationType) ctx.equivalent(relation, RELATION_TYPE);
                }
            } catch (Exception e) {
                // Ignore
            }
        }
        return found;
    }

    // ==================== Button Type Actions ====================

    private static Action createTabularReferenceFieldButtonOpenPageAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldButtonOpenPageAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceFieldButtonOpenPageActionDefinition")
        hu.blackbelt.judo.meta.ui.OpenPageActionDefinition actionDef =
            ctx.equivalent(source, TABULAR_REFERENCE_FIELD_BUTTON_OPEN_PAGE_ACTION_DEFINITION);
        if (actionDef != null) {
            action.setActionDefinition(actionDef);
        }

        // ETL: targetPageDefinition depends on cardinality
        if (relation instanceof RelationFeature) {
            RelationFeature relFeature = (RelationFeature) relation;
            if (relation.getUpper() == -1) {
                // Collection: use RelationFeatureTablePageDefinition
                PageDefinition tablePage = ctx.equivalent(relFeature, RELATION_FEATURE_TABLE_PAGE_DEFINITION);
                if (tablePage != null) {
                    action.setTargetPageDefinition(tablePage);
                }
            } else {
                // Single: use RelationFeatureView
                PageDefinition viewPage = ctx.equivalent(relFeature, RELATION_FEATURE_VIEW);
                if (viewPage != null) {
                    action.setTargetPageDefinition(viewPage);
                }
            }
        }

        return action;
    }

    private static Action createTabularReferenceFieldButtonPreFetchAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldButtonPreFetchAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceFieldButtonPreFetchActionDefinition")
        hu.blackbelt.judo.meta.ui.PreFetchActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_FIELD_BUTTON_PRE_FETCH_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        return action;
    }

    // ==================== Link Type Actions ====================

    private static Action createTabularReferenceFieldLinkViewAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkViewAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceFieldLinkViewActionDefinition")
        hu.blackbelt.judo.meta.ui.OpenPageActionDefinition actionDef =
            ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_VIEW_ACTION_DEFINITION);
        if (actionDef != null) {
            action.setActionDefinition(actionDef);
        }

        // ETL: t.targetPageDefinition = s.relationFeature.getMember().equivalent("RelationFeatureView")
        if (relation instanceof RelationFeature) {
            if (EsmVisualElementExtensions.fqName(source).contains("rackDimensionTemplateGroup")) {
                RelationFeature rf = (RelationFeature) relation;
                boolean inCache = ctx.getElementResolutionCache().getByRule(relation, RELATION_FEATURE_VIEW) != null;
                System.err.println("LINK_VIEW_ACTION: field=" + EsmVisualElementExtensions.fqName(source)
                    + " relation=" + relation.getClass().getSimpleName() + "@" + System.identityHashCode(relation)
                    + " name=" + rf.getName()
                    + " target=" + (rf.getTarget() != null ? rf.getTarget().getName() : "null")
                    + " isViewDefined=" + (rf.getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType
                        ? EsmClassExtensions.isViewDefined((hu.blackbelt.judo.meta.esm.structure.TransferObjectType) rf.getTarget()) : "N/A")
                    + " inCache=" + inCache
                    + " currentPass=" + ctx.getCurrentGreedyPassRuleName());
            }
            PageDefinition viewPage = ctx.equivalent((RelationFeature) relation, RELATION_FEATURE_VIEW);
            if (viewPage != null) {
                action.setTargetPageDefinition(viewPage);
            }
            if (EsmVisualElementExtensions.fqName(source).contains("rackDimensionTemplateGroup")) {
                System.err.println("LINK_VIEW_ACTION RESULT: viewPage=" + (viewPage != null ? viewPage.getName() : "null"));
            }
        }

        return action;
    }

    private static Action createTabularReferenceFieldLinkCreateAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkCreateAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceFieldLinkCreateOpenActionDefinition")
        hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition actionDef =
            ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_CREATE_OPEN_ACTION_DEFINITION);
        if (actionDef != null) {
            action.setActionDefinition(actionDef);
        }

        // Set target page definition - ETL: relation.equivalent("RelationFeatureForm")
        PageDefinition formPage = ctx.equivalent(relation, RELATION_FEATURE_FORM);
        if (formPage != null) {
            action.setTargetPageDefinition(formPage);
        }

        return action;
    }

    private static Action createTabularReferenceFieldLinkDeleteAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkDeleteAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceFieldLinkDeleteActionDefinition")
        hu.blackbelt.judo.meta.ui.RowDeleteActionDefinition actionDef =
            ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_DELETE_ACTION_DEFINITION);
        if (actionDef != null) {
            action.setActionDefinition(actionDef);
        }

        return action;
    }

    private static Action createTabularReferenceFieldLinkSetSelectorOpenPageAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkSetSelectorOpenPageAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceFieldLinkSetSelectorOpenPageActionDefinition")
        // Use the named rule instead of inline creation
        hu.blackbelt.judo.meta.ui.OpenSetSelectorActionDefinition actionDef =
            ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_OPEN_PAGE_ACTION_DEFINITION);
        if (actionDef != null) {
            action.setActionDefinition(actionDef);
        }

        // ETL: t.targetPageDefinition = s.equivalent("TabularReferenceFieldLinkSetSelectorPageDefinition")
        // This triggers the creation of the LinkSetSelectorPage
        PageDefinition targetPage = ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_PAGE_DEFINITION);
        action.setTargetPageDefinition(targetPage);

        return action;
    }

    private static Action createTabularReferenceFieldLinkUnsetAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkUnsetAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceFieldLinkUnsetActionDefinition")
        hu.blackbelt.judo.meta.ui.UnsetActionDefinition actionDef =
            ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_UNSET_ACTION_DEFINITION);
        if (actionDef != null) {
            action.setActionDefinition(actionDef);
        }

        return action;
    }

    public static Action createTabularReferenceFieldLinkRefreshAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkRefreshAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceFieldLinkRefreshActionDefinition")
        hu.blackbelt.judo.meta.ui.RefreshActionDefinition actionDef =
            ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_REFRESH_ACTION_DEFINITION);
        if (actionDef != null) {
            action.setActionDefinition(actionDef);
        }

        return action;
    }

    private static Action createTabularReferenceFieldLinkAutocompleteSetAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkAutocompleteSetAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceFieldLinkAutocompleteSetActionDefinition")
        hu.blackbelt.judo.meta.ui.AutocompleteSetActionDefinition actionDef =
            ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_AUTOCOMPLETE_SET_ACTION_DEFINITION);
        if (actionDef != null) {
            action.setActionDefinition(actionDef);
        }

        return action;
    }

    private static Action createTabularReferenceFieldLinkAutocompleteRangeAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkAutocompleteRangeAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceFieldLinkAutocompleteRangeActionDefinition")
        hu.blackbelt.judo.meta.ui.AutocompleteRangeActionDefinition actionDef =
            ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_AUTOCOMPLETE_RANGE_ACTION_DEFINITION);
        if (actionDef != null) {
            action.setActionDefinition(actionDef);
        }

        return action;
    }

    // ==================== Table Type Actions ====================

    private static Action createTabularReferenceTableRowViewAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableRowViewAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceTableRowViewActionDefinition")
        hu.blackbelt.judo.meta.ui.OpenPageActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_ROW_VIEW_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        // Set targetPageDefinition to the RelationFeatureView page
        if (relation instanceof RelationFeature) {
            RelationFeature relFeature = (RelationFeature) relation;
            PageDefinition viewPage = ctx.equivalent(relFeature, RELATION_FEATURE_VIEW);
            if (viewPage != null) {
                action.setTargetPageDefinition(viewPage);
            }
        }

        return action;
    }

    private static Action createTabularReferenceTableFilterAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableFilterAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceTableFilterActionDefinition")
        hu.blackbelt.judo.meta.ui.FilterActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_FILTER_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        return action;
    }

    private static Action createTabularReferenceTableRefreshAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableRefreshAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceTableRefreshActionDefinition")
        hu.blackbelt.judo.meta.ui.RefreshActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_REFRESH_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        return action;
    }

    private static Action createTabularReferenceTableExportAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableExportAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceTableExportActionDefinition")
        hu.blackbelt.judo.meta.ui.ExportActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_EXPORT_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        return action;
    }

    private static Action createTabularReferenceTableCreateAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableCreateAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceTableCreateOpenActionDefinition")
        hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_OPEN_CREATE_FORM_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        // Set targetPageDefinition to RelationFeatureForm - ETL: relation.equivalent("RelationFeatureForm")
        PageDefinition formPage = ctx.equivalent(relation, RELATION_FEATURE_FORM);
        if (formPage != null) {
            action.setTargetPageDefinition(formPage);
        }

        return action;
    }

    private static Action createTabularReferenceTableInlineCreateRowAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableInlineCreateRowAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceTableInlineCreateRowActionDefinition")
        hu.blackbelt.judo.meta.ui.InlineCreateRowActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_INLINE_CREATE_ROW_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        // Set targetPageDefinition - ETL: relation.equivalent("RelationFeatureForm")
        PageDefinition formPage = ctx.equivalent(relation, RELATION_FEATURE_FORM);
        if (formPage != null) {
            action.setTargetPageDefinition(formPage);
        }

        return action;
    }

    private static Action createTabularReferenceTableAddSelectorOpenPageAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableAddSelectorOpenPageAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceTableOpenAddSelectorActionDefinition")
        hu.blackbelt.judo.meta.ui.OpenAddSelectorActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_OPEN_ADD_SELECTOR_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        // ETL: t.targetPageDefinition = s.equivalent("TabularReferenceFieldTableAddSelectorPageDefinition")
        // This triggers the creation of the TableAddSelectorPage
        PageDefinition targetPage = ctx.equivalent(source, TABULAR_REFERENCE_FIELD_TABLE_ADD_SELECTOR_PAGE_DEFINITION);
        action.setTargetPageDefinition(targetPage);

        return action;
    }

    public static Action createTabularReferenceTableAddSelectorCreateOpenAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::Table::Create::Open");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // Set targetPageDefinition to RelationFeatureForm - use named lookup
        RelationFeature relFeature = relation instanceof RelationFeature ? (RelationFeature) relation : null;
        if (relFeature != null) {
            try {
                PageDefinition formPage = ctx.equivalent(relFeature, RELATION_FEATURE_FORM);
                action.setTargetPageDefinition(formPage);
            } catch (Exception e) {
                LOG.debug("Could not get RelationFeatureForm for {}: {}", source.getName(), e.getMessage());
            }
        }

        // ETL: t.actionDefinition = s.relationFeature.getMember().target.table.equivalent("TransferObjectTableCreateOpenActionDefinition")
        if (relation.getTarget() instanceof TransferObjectType) {
            TransferObjectType targetTot = (TransferObjectType) relation.getTarget();
            hu.blackbelt.judo.meta.esm.ui.TransferObjectTable table = targetTot.getTable();
            if (table != null) {
                hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition actionDef =
                    ctx.equivalent(table, TRANSFER_OBJECT_TABLE_CREATE_OPEN_ACTION_DEFINITION);
                if (actionDef != null) {
                    action.setActionDefinition(actionDef);
                }
            }
        }

        LOG.debug("TabularReferenceTableAddSelectorCreateOpenAction: {}", action.getName());
        return action;
    }

    public static Action createTabularReferenceTableAddSelectorInlineCreateRowAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::Inline::Create::Row");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // Set targetPageDefinition to RelationFeatureForm - use named lookup
        RelationFeature relFeature = relation instanceof RelationFeature ? (RelationFeature) relation : null;
        if (relFeature != null) {
            try {
                PageDefinition formPage = ctx.equivalent(relFeature, RELATION_FEATURE_FORM);
                action.setTargetPageDefinition(formPage);
            } catch (Exception e) {
                LOG.debug("Could not get RelationFeatureForm for {}: {}", source.getName(), e.getMessage());
            }
        }

        // ETL: t.actionDefinition = s.relationFeature.getMember().target.table.equivalent("TransferObjectTableInlineCreateRowActionDefinition")
        if (relation.getTarget() instanceof TransferObjectType) {
            TransferObjectType targetTot = (TransferObjectType) relation.getTarget();
            hu.blackbelt.judo.meta.esm.ui.TransferObjectTable table = targetTot.getTable();
            if (table != null) {
                hu.blackbelt.judo.meta.ui.InlineCreateRowActionDefinition actionDef = ctx.equivalent(table, TRANSFER_OBJECT_TABLE_INLINE_CREATE_ROW_ACTION_DEFINITION);
                action.setActionDefinition(actionDef);
            }
        }

        LOG.debug("TabularReferenceTableAddSelectorInlineCreateRowAction: {}", action.getName());
        return action;
    }

    // ==================== LinkSetSelector Create Actions (added to setter page) ====================

    public static Action createTabularReferenceFieldLinkSetSelectorCreateOpenAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::Table::Create::Open");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.targetPageDefinition — depends on staticCreateAccess
        RelationFeature relFeature = relation instanceof RelationFeature ? (RelationFeature) relation : null;
        if (relFeature != null) {
            if (relFeature.getStaticCreateAccess() != null) {
                PageDefinition formPage = ctx.equivalent(relFeature.getStaticCreateAccess(), ACCESS_FORM_PAGE_DEFINITION);
                if (formPage != null) {
                    action.setTargetPageDefinition(formPage);
                }
            } else {
                PageDefinition formPage = ctx.equivalent(relFeature, RELATION_FEATURE_FORM);
                if (formPage != null) {
                    action.setTargetPageDefinition(formPage);
                }
            }
        }

        // ETL: t.actionDefinition = s.relationFeature.getMember().target.table.equivalent("TransferObjectTableCreateOpenActionDefinition")
        if (relation.getTarget() instanceof TransferObjectType) {
            TransferObjectType targetTot = (TransferObjectType) relation.getTarget();
            hu.blackbelt.judo.meta.esm.ui.TransferObjectTable table = targetTot.getTable();
            if (table != null) {
                hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition actionDef =
                    ctx.equivalent(table, TRANSFER_OBJECT_TABLE_CREATE_OPEN_ACTION_DEFINITION);
                if (actionDef != null) {
                    action.setActionDefinition(actionDef);
                }
            }
        }

        LOG.debug("TabularReferenceFieldLinkSetSelectorCreateOpenAction: {}", action.getName());
        return action;
    }

    public static Action createTabularReferenceFieldLinkSetSelectorInlineCreateRowAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::Inline::Create::Row");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.targetPageDefinition — depends on staticCreateAccess
        RelationFeature relFeature = relation instanceof RelationFeature ? (RelationFeature) relation : null;
        if (relFeature != null) {
            if (relFeature.getStaticCreateAccess() != null) {
                PageDefinition formPage = ctx.equivalent(relFeature.getStaticCreateAccess(), ACCESS_FORM_PAGE_DEFINITION);
                if (formPage != null) {
                    action.setTargetPageDefinition(formPage);
                }
            } else {
                PageDefinition formPage = ctx.equivalent(relFeature, RELATION_FEATURE_FORM);
                if (formPage != null) {
                    action.setTargetPageDefinition(formPage);
                }
            }
        }

        // ETL: t.actionDefinition = s.relationFeature.getMember().target.table.equivalent("TransferObjectTableInlineCreateRowActionDefinition")
        if (relation.getTarget() instanceof TransferObjectType) {
            TransferObjectType targetTot = (TransferObjectType) relation.getTarget();
            hu.blackbelt.judo.meta.esm.ui.TransferObjectTable table = targetTot.getTable();
            if (table != null) {
                hu.blackbelt.judo.meta.ui.InlineCreateRowActionDefinition actionDef =
                    ctx.equivalent(table, TRANSFER_OBJECT_TABLE_INLINE_CREATE_ROW_ACTION_DEFINITION);
                if (actionDef != null) {
                    action.setActionDefinition(actionDef);
                }
            }
        }

        LOG.debug("TabularReferenceFieldLinkSetSelectorInlineCreateRowAction: {}", action.getName());
        return action;
    }

    private static Action createTabularReferenceTableClearAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableClearAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceTableClearActionDefinition")
        hu.blackbelt.judo.meta.ui.ClearActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_CLEAR_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        return action;
    }

    private static Action createTabularReferenceTableRowDeleteAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableRowDeleteAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceTableRowDeleteActionDefinition")
        hu.blackbelt.judo.meta.ui.RowDeleteActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_ROW_DELETE_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        return action;
    }

    private static Action createTabularReferenceTableBulkDeleteAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableBulkDeleteAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceTableBulkDeleteActionDefinition")
        hu.blackbelt.judo.meta.ui.BulkDeleteActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_BULK_DELETE_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        return action;
    }

    private static Action createTabularReferenceTableRowRemoveAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableRowRemoveAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceTableRowRemoveActionDefinition")
        hu.blackbelt.judo.meta.ui.RemoveActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_ROW_REMOVE_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        return action;
    }

    private static Action createTabularReferenceTableBulkRemoveAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableBulkRemoveAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceTableBulkRemoveActionDefinition")
        hu.blackbelt.judo.meta.ui.BulkRemoveActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_BULK_REMOVE_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        return action;
    }

    // ==================== Autocomplete Actions (for tag representationComponent) ====================

    public static Action createTabularReferenceTableAutocompleteAddAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableAutocompleteAddAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceTableAutocompleteAddActionDefinition")
        hu.blackbelt.judo.meta.ui.AutocompleteAddActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_AUTOCOMPLETE_ADD_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        LOG.debug("TabularReferenceTableAutocompleteAddAction: {}", action.getName());
        return action;
    }

    public static Action createTabularReferenceTableAutocompleteRangeAction(TabularReferenceField source, ReferenceTypedElement relation,
            RelationType targetDataElement, DataElement ownerDataElement, ActorType actorType, String discriminator, TransformationContext ctx) {
        Action action = ctx.createTarget(Action.class);
        action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceTableAutocompleteRangeAction");
        action.setTargetDataElement(targetDataElement);
        action.setOwnerDataElement(ownerDataElement);

        // ETL: t.actionDefinition = s.equivalent("TabularReferenceTableAutocompleteRangeActionDefinition")
        hu.blackbelt.judo.meta.ui.AutocompleteRangeActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_TABLE_AUTOCOMPLETE_RANGE_ACTION_DEFINITION);
        action.setActionDefinition(actionDef);

        LOG.debug("TabularReferenceTableAutocompleteRangeAction: {}", action.getName());
        return action;
    }

    // ==================== Operation Helper Methods ====================

    /**
     * Get the operation member from an OperationForm.
     */
    public static hu.blackbelt.judo.meta.esm.operation.Operation getOperationMember(hu.blackbelt.judo.meta.esm.ui.OperationForm operationForm) {
        if (operationForm.getOperationReference() != null) {
            return operationForm.getOperationReference().getMember();
        }
        return null;
    }

    /**
     * Map ESM Operation to UI OperationType.
     * Mirrors the mapOperationType operation from operation.eol.
     */
    public static hu.blackbelt.judo.meta.ui.data.OperationType mapOperationType(hu.blackbelt.judo.meta.esm.operation.Operation op,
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
            hu.blackbelt.judo.meta.ui.data.OperationType opType = ctx.equivalent(op, OPERATION_TYPE);
            if (opType != null) {
                return opType;
            }
        } catch (Exception e) {
            LOG.debug("Could not find OperationType equivalent for: {}", op.getName());
        }

        // No inline fallback creation - trust the transformation rules
        LOG.debug("mapOperationType: could not find OperationType for {} in {}", op.getName(),
                ownerClass != null ? ownerClass.getName() : "null");
        return null;
    }

    // ==================== Action Definition Helper Methods ====================

    /**
     * Get action definition for table row operations.
     * Mirrors ETL operationForm.getActionDefinitionForTableRow(discriminatorId) from operationForm.eol.
     */
    public static hu.blackbelt.judo.meta.ui.ActionDefinition getActionDefinitionForTableRow(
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
                    hu.blackbelt.judo.meta.ui.OpenOperationInputFormActionDefinition ret = ctx.equivalentDiscriminated(operationForm,
                        hu.blackbelt.judo.meta.ui.OpenOperationInputFormActionDefinition.class,
                        "OperationFormTableRowOpenPageUnmappedInputActionDefinition", discriminatorId);
                    // ETL: ret.formFor = self.equivalentDiscriminated("OperationFormCallActionDefinition", self.getReferrerDiscriminator());
                    if (ret != null) {
                        String referrerDiscriminator = getReferrerDiscriminator(operationForm, ctx);
                        hu.blackbelt.judo.meta.ui.InputFormCallOperationActionDefinition formFor = ctx.equivalentDiscriminated(operationForm,
                            hu.blackbelt.judo.meta.ui.InputFormCallOperationActionDefinition.class, "OperationFormCallActionDefinition", referrerDiscriminator);
                        if (formFor != null) {
                            ret.setFormFor(formFor);
                        }
                    }
                    return ret;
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
    public static hu.blackbelt.judo.meta.ui.ActionDefinition getActionDefinitionForTableNonBulk(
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
                    hu.blackbelt.judo.meta.ui.OpenOperationInputFormActionDefinition ret = ctx.equivalentDiscriminated(operationForm,
                        hu.blackbelt.judo.meta.ui.OpenOperationInputFormActionDefinition.class,
                        "OperationFormTableNonBulkOpenPageUnmappedInputActionDefinition", discriminatorId);
                    // ETL: ret.formFor = self.equivalentDiscriminated("OperationFormCallActionDefinition", self.getReferrerDiscriminator());
                    if (ret != null) {
                        String referrerDiscriminator = getReferrerDiscriminator(operationForm, ctx);
                        hu.blackbelt.judo.meta.ui.InputFormCallOperationActionDefinition formFor = ctx.equivalentDiscriminated(operationForm,
                            hu.blackbelt.judo.meta.ui.InputFormCallOperationActionDefinition.class, "OperationFormCallActionDefinition", referrerDiscriminator);
                        if (formFor != null) {
                            ret.setFormFor(formFor);
                        }
                    }
                    return ret;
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
     * Get the referrer discriminator for an operation form.
     * ETL: actorType.name + "/(esm/" + self.getOperationReference().getMember().input.target.form.getId() + ")/TransferObjectForm"
     */
    private static String getReferrerDiscriminator(hu.blackbelt.judo.meta.esm.ui.OperationForm operationForm, TransformationContext ctx) {
        ActorType actorType = ctx.getAttribute("actorType");
        String actorName = actorType != null ? actorType.getName() : "";
        try {
            hu.blackbelt.judo.meta.esm.operation.Operation op = getOperationMember(operationForm);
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
