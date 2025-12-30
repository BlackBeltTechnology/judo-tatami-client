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
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.ReferenceTypedElement;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.RelationKind;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectForm;
import hu.blackbelt.judo.meta.esm.ui.VisualElement;
import hu.blackbelt.judo.meta.ui.AutocompleteRangeActionDefinition;
import hu.blackbelt.judo.meta.ui.AutocompleteSetActionDefinition;
import hu.blackbelt.judo.meta.ui.Button;
import hu.blackbelt.judo.meta.ui.ButtonGroup;
import hu.blackbelt.judo.meta.ui.Icon;
import hu.blackbelt.judo.meta.ui.Link;
import hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition;
import hu.blackbelt.judo.meta.ui.OpenPageActionDefinition;
import hu.blackbelt.judo.meta.ui.OpenSetSelectorActionDefinition;
import hu.blackbelt.judo.meta.ui.RefreshActionDefinition;
import hu.blackbelt.judo.meta.ui.RowDeleteActionDefinition;
import hu.blackbelt.judo.meta.ui.UnsetActionDefinition;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.RelationType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmClassExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmDataColumnExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmReferenceTypedElementExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmRelationFeatureExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmTabularReferenceFieldExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmVisualElementExtensions;
import hu.blackbelt.judo.zeta.annotation.Extends;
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
 * Transformation rules for ESM TabularReferenceField (LINK type) to UI Link.
 * Includes all action definitions, buttons, icons, and button groups.
 *
 * <p>ETL Source: transformations/ui/modules/ui/tabularReferenceFieldLink.etl</p>
 */
@TransformationContext(
    source = TabularReferenceField.class,
    target = Link.class
)
public class TabularReferenceFieldLinkTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(TabularReferenceFieldLinkTransformations.class);

    private static final double APPLICATION_COLUMNS = 12.0;

    public TabularReferenceFieldLinkTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Main Link Visual Element ====================

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_LINK,
        description = "Transform ESM TabularReferenceField (LINK type) to UI Link"
    )
    @Greedy
    @Extends("TabularLink")
    @Guard(method = "isLinkType")
    public TransformFunction<TabularReferenceField, Link> tabularReferenceFieldRelationDefinedLink() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            String baseId = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")";

            Link target = ctx.createTarget(Link.class);
            IdExtensions.setId(target, baseId + "/TabularReferenceFieldRelationDefinedLink");

            // Set basic properties
            target.setName(source.getName());
            target.setLabel(source.getLabel());
            target.setCol(APPLICATION_COLUMNS);
            target.setSourceId(IdExtensions.getId(source));

            // Set onBlur
            target.setOnBlur(source.isOnBlur());

            // Set autocomplete rows
            if (source.getAutocompleteRows() != null) {
                target.setAutoCompleteRows(source.getAutocompleteRows());
            }

            // Get the relation member
            ReferenceTypedElement relation = getRelationMember(source);
            if (relation != null) {
                target.setRelationName(relation.getName());

                // Set dataElement - the RelationType
                ClassType ownerClassType = ctx.equivalent(
                    EsmVisualElementExtensions.getTransferObjectType(source), ClassType.class);
                if (ownerClassType != null) {
                    RelationType relationType = mapRelationType(relation, ownerClassType, actorType, ctx);
                    target.setDataElement(relationType);
                }

                // Set selectorRowsPerPage - prefer source's value, then target's table
                if (source.getSelectorRowsPerPage() != null) {
                    target.setSelectorRowsPerPage(source.getSelectorRowsPerPage());
                } else if (relation.getTarget() instanceof TransferObjectType) {
                    TransferObjectType tot = (TransferObjectType) relation.getTarget();
                    if (tot.getTable() != null) {
                        if (tot.getTable().getSelectorRowsPerPage() != null) {
                            target.setSelectorRowsPerPage(tot.getTable().getSelectorRowsPerPage());
                        } else if (tot.getTable().getRowsPerPage() != null) {
                            target.setSelectorRowsPerPage(tot.getTable().getRowsPerPage());
                        }
                    }
                }

                // Set isEager
                if (EsmReferenceTypedElementExtensions.isEager(relation, getRoot(source))) {
                    target.setIsEager(true);
                }

                // Set disabled for forms
                if (getRoot(source) instanceof TransferObjectForm) {
                    target.setDisabled(true);
                }
            }

            // Create and set icon
            Icon icon = createLinkIcon(source, actorType, ctx);
            if (icon != null) {
                target.setIcon(icon);
            }

            // Create and set button group with all action buttons
            ButtonGroup buttonGroup = createButtonGroup(source, relation, actorType, ctx);
            target.setActionButtonGroup(buttonGroup);

            // Create autocomplete action definitions
            AutocompleteRangeActionDefinition autocompleteRange = createAutocompleteRangeActionDefinition(source, relation, actorType, ctx);
            target.setAutocompleteRangeActionDefinition(autocompleteRange);

            AutocompleteSetActionDefinition autocompleteSet = createAutocompleteSetActionDefinition(source, relation, actorType, ctx);
            target.setAutocompleteSetActionDefinition(autocompleteSet);

            // Create refresh action definition if supported
            if (relation != null && EsmReferenceTypedElementExtensions.isRefreshSupported(relation)
                    && relation instanceof RelationFeature
                    && ((RelationFeature) relation).getRelationKind() == RelationKind.ASSOCIATION) {
                RefreshActionDefinition refreshAction = createRefreshActionDefinition(source, actorType, ctx);
                target.setRefreshActionDefinition(refreshAction);
            }

            // Add columns/parts - only add actual columns, not filters
            for (hu.blackbelt.judo.meta.esm.ui.Column esmColumn : source.getColumns()) {
                if (esmColumn instanceof hu.blackbelt.judo.meta.esm.ui.DataColumn) {
                    hu.blackbelt.judo.meta.esm.ui.DataColumn dataColumn = (hu.blackbelt.judo.meta.esm.ui.DataColumn) esmColumn;
                    if (!EsmDataColumnExtensions.isQueryComponent(dataColumn)) {
                        // Get the equivalent UI element - could be Column or Filter
                        hu.blackbelt.judo.meta.ui.Column uiColumn = null;
                        try {
                            Object uiElement = ctx.equivalent(dataColumn, hu.blackbelt.judo.meta.ui.VisualElement.class);
                            // Only add if it's actually a Column (not a Filter)
                            if (uiElement instanceof hu.blackbelt.judo.meta.ui.Column) {
                                uiColumn = (hu.blackbelt.judo.meta.ui.Column) uiElement;
                            }
                        } catch (Exception e) {
                            LOG.debug("Could not find column equivalent: {}", e.getMessage());
                        }
                        // Create column inline if equivalent lookup failed
                        if (uiColumn == null) {
                            uiColumn = createColumnInline(dataColumn, actorType, ctx);
                        }
                        if (uiColumn != null) {
                            target.getParts().add(uiColumn);
                        }
                    }
                }
            }

            // Ensure at least one part exists (required by Link)
            if (target.getParts().isEmpty()) {
                hu.blackbelt.judo.meta.ui.Column defaultColumn = createDefaultColumn(source, actorType, ctx);
                target.getParts().add(defaultColumn);
            }

            // Add annotations
            source.getAppliedAnnotations().forEach(annotation -> {
                hu.blackbelt.judo.meta.ui.data.Annotation uiAnnotation =
                    ctx.equivalent(annotation, hu.blackbelt.judo.meta.ui.data.Annotation.class);
                if (uiAnnotation != null) {
                    target.getAnnotations().add(uiAnnotation);
                }
            });

            // Add to parent container
            addToContainer(source, target, ctx);

            LOG.debug("TabularReferenceFieldRelationDefinedLink: {}", target.getName());
            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean isLinkType(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof TabularReferenceField)) {
            return false;
        }
        TabularReferenceField source = (TabularReferenceField) eObject;
        ActorType actorType = ctx.getAttribute("actorType");

        // Must be link type (not table, not button)
        if (!EsmTabularReferenceFieldExtensions.isLinkType(source)) {
            return false;
        }
        // Must be available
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
        // Relation must have upper == 1 (single-valued)
        ReferenceTypedElement relation = getRelationMember(source);
        if (relation == null || relation.getUpper() != 1) {
            return false;
        }
        return true;
    }

    // ==================== Icon Creation ====================

    private Icon createLinkIcon(TabularReferenceField source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (source.getIconName() == null || source.getIconName().isEmpty()) {
            return null;
        }
        Icon icon = ctx.create(Icon.class);
        IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkIcon");
        icon.setIconName(source.getIconName());
        icon.setName(source.getName() + "::Icon");
        return icon;
    }

    // ==================== Button Group ====================

    private ButtonGroup createButtonGroup(TabularReferenceField source, ReferenceTypedElement relation,
            ActorType actorType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        ButtonGroup buttonGroup = ctx.create(ButtonGroup.class);
        IdExtensions.setId(buttonGroup, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkButtonGroup");
        buttonGroup.setName(EsmVisualElementExtensions.fqName(source) + "::Actions");
        buttonGroup.setLabel("Actions");

        if (relation != null && relation instanceof RelationFeature) {
            RelationFeature relationFeature = (RelationFeature) relation;
            EsmUtils esmUtils = ctx.getAttribute("esmUtils");
            TransferObjectType targetTot = relation.getTarget() instanceof TransferObjectType
                ? (TransferObjectType) relation.getTarget() : null;

            // View button - if view is defined and not transient, or inline create is supported
            if ((targetTot != null && targetTot.getView() != null
                    && relationFeature.getMemberType() != MemberType.TRANSIENT)
                    || EsmRelationFeatureExtensions.isInlineCreateSupported(relationFeature, esmUtils)) {
                Button viewButton = createViewButton(source, relation, actorType, ctx);
                buttonGroup.getButtons().add(viewButton);
            }

            // Create button - if create is supported and view is defined, or inline create is supported
            if ((EsmReferenceTypedElementExtensions.isCreateSupported(relation, esmUtils)
                    && targetTot != null && targetTot.getView() != null)
                    || EsmRelationFeatureExtensions.isInlineCreateSupported(relationFeature, esmUtils)) {
                Button createButton = createCreateButton(source, relation, actorType, ctx);
                buttonGroup.getButtons().add(createButton);
            }

            // Delete button - if delete is supported
            if (EsmRelationFeatureExtensions.isDeleteSupported(relationFeature)) {
                Button deleteButton = createDeleteButton(source, relation, actorType, ctx);
                buttonGroup.getButtons().add(deleteButton);
            }

            // Set selector button - if table is defined and set is supported
            if (targetTot != null && targetTot.getTable() != null
                    && EsmRelationFeatureExtensions.isSetSupported(relationFeature, esmUtils)) {
                Button setSelectorButton = createSetSelectorButton(source, relation, actorType, ctx);
                buttonGroup.getButtons().add(setSelectorButton);
            }

            // Unset button - if table is defined and unset is supported, or inline create is supported
            if ((targetTot != null && targetTot.getTable() != null
                    && EsmRelationFeatureExtensions.isUnsetSupported(relationFeature, esmUtils))
                    || EsmRelationFeatureExtensions.isInlineCreateSupported(relationFeature, esmUtils)) {
                Button unsetButton = createUnsetButton(source, relation, actorType, ctx);
                buttonGroup.getButtons().add(unsetButton);
            }
        }

        LOG.debug("TabularReferenceFieldLinkButtonGroup: {}", buttonGroup.getName());
        return buttonGroup;
    }

    // ==================== View Action ====================

    private Button createViewButton(TabularReferenceField source, ReferenceTypedElement relation,
            ActorType actorType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // Create action definition
        OpenPageActionDefinition actionDef = ctx.create(OpenPageActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkViewActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::View");
        actionDef.setSourceId(IdExtensions.getId(source));
        actionDef.setIsContainedRelationAction(true);
        if (relation.getTarget() != null) {
            ClassType targetType = ctx.equivalent(relation.getTarget(), ClassType.class);
            actionDef.setTargetType(targetType);
        }

        // Create icon
        Icon icon = ctx.create(Icon.class);
        IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkViewButtonIcon");
        icon.setIconName("eye");
        icon.setName(source.getName() + "::Icon");

        // Create button
        Button button = ctx.createTarget(Button.class);
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkViewButton");
        button.setName(EsmVisualElementExtensions.fqName(source) + "::View");
        button.setLabel("View");
        button.setButtonStyle("contained");
        button.setIcon(icon);
        button.setActionDefinition(actionDef);

        LOG.debug("TabularReferenceFieldLinkViewButton: {}", button.getName());
        return button;
    }

    // ==================== Create Action ====================

    private Button createCreateButton(TabularReferenceField source, ReferenceTypedElement relation,
            ActorType actorType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // Create action definition
        OpenCreateFormActionDefinition actionDef = ctx.create(OpenCreateFormActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkCreateOpenActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Create");
        actionDef.setSourceId(IdExtensions.getId(source));
        actionDef.setIsContainedRelationAction(true);

        // Create icon
        Icon icon = ctx.create(Icon.class);
        IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkCreateButtonIcon");
        icon.setIconName(EsmVisualElementExtensions.getCreateButtonIconName(source));
        icon.setName(source.getName() + "::Icon");

        // Create button
        Button button = ctx.createTarget(Button.class);
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkCreateButton");
        button.setName(EsmVisualElementExtensions.fqName(source) + "::Create::Open");
        button.setLabel("Create");
        button.setButtonStyle("contained");
        button.setIcon(icon);
        button.setActionDefinition(actionDef);

        LOG.debug("TabularReferenceFieldLinkCreateButton: {}", button.getName());
        return button;
    }

    // ==================== Delete Action ====================

    private Button createDeleteButton(TabularReferenceField source, ReferenceTypedElement relation,
            ActorType actorType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // Create action definition
        RowDeleteActionDefinition actionDef = ctx.create(RowDeleteActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkDeleteActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::RowDelete");
        actionDef.setSourceId(IdExtensions.getId(source));
        actionDef.setIsContainedRelationAction(true);
        if (relation.getTarget() != null) {
            ClassType targetType = ctx.equivalent(relation.getTarget(), ClassType.class);
            actionDef.setTargetType(targetType);
        }

        // Create icon
        Icon icon = ctx.create(Icon.class);
        IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkDeleteButtonIcon");
        icon.setIconName("delete_forever");
        icon.setName(source.getName() + "::Icon");

        // Create button
        Button button = ctx.createTarget(Button.class);
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkDeleteButton");
        button.setName(EsmVisualElementExtensions.fqName(source) + "::Delete");
        button.setLabel("Delete");
        button.setButtonStyle("contained");
        button.setIcon(icon);
        button.setActionDefinition(actionDef);

        LOG.debug("TabularReferenceFieldLinkDeleteButton: {}", button.getName());
        return button;
    }

    // ==================== Set Selector Action ====================

    private Button createSetSelectorButton(TabularReferenceField source, ReferenceTypedElement relation,
            ActorType actorType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // Create action definition
        OpenSetSelectorActionDefinition actionDef = ctx.create(OpenSetSelectorActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkSetSelectorOpenPageActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Set::Open::Selector");
        actionDef.setSourceId(IdExtensions.getId(source));
        actionDef.setIsContainedRelationAction(true);

        // Create icon
        Icon icon = ctx.create(Icon.class);
        IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkSetSelectorButtonIcon");
        icon.setIconName("link");
        icon.setName(source.getName() + "::Icon");

        // Create button
        Button button = ctx.createTarget(Button.class);
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableSetSelectorOpenButton");
        button.setName(EsmVisualElementExtensions.fqName(source) + "::Set");
        button.setLabel("Set");
        button.setButtonStyle("contained");
        button.setIcon(icon);
        button.setActionDefinition(actionDef);

        LOG.debug("TabularReferenceTableSetSelectorOpenButton: {}", button.getName());
        return button;
    }

    // ==================== Unset Action ====================

    private Button createUnsetButton(TabularReferenceField source, ReferenceTypedElement relation,
            ActorType actorType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // Create action definition
        UnsetActionDefinition actionDef = ctx.create(UnsetActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkUnsetActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Unset");
        actionDef.setSourceId(IdExtensions.getId(source));
        actionDef.setIsContainedRelationAction(true);
        if (relation.getTarget() != null) {
            ClassType targetType = ctx.equivalent(relation.getTarget(), ClassType.class);
            actionDef.setTargetType(targetType);
        }

        // Create icon
        Icon icon = ctx.create(Icon.class);
        IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkUnsetButtonIcon");
        icon.setIconName("link_off");
        icon.setName(source.getName() + "::Icon");

        // Create button
        Button button = ctx.createTarget(Button.class);
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkUnsetButton");
        button.setName(EsmVisualElementExtensions.fqName(source) + "::Unset");
        button.setLabel("Unset");
        button.setButtonStyle("text");
        button.setIcon(icon);
        button.setActionDefinition(actionDef);

        LOG.debug("TabularReferenceFieldLinkUnsetButton: {}", button.getName());
        return button;
    }

    // ==================== Autocomplete Actions ====================

    private AutocompleteRangeActionDefinition createAutocompleteRangeActionDefinition(TabularReferenceField source,
            ReferenceTypedElement relation, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        AutocompleteRangeActionDefinition actionDef = ctx.create(AutocompleteRangeActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkAutocompleteRangeActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Autocomplete");
        actionDef.setSourceId(IdExtensions.getId(source));
        actionDef.setIsContainedRelationAction(true);
        if (relation != null && relation.getTarget() != null) {
            ClassType targetType = ctx.equivalent(relation.getTarget(), ClassType.class);
            actionDef.setTargetType(targetType);
        }
        LOG.debug("TabularReferenceFieldLinkAutocompleteRangeActionDefinition: {}", actionDef.getName());
        return actionDef;
    }

    private AutocompleteSetActionDefinition createAutocompleteSetActionDefinition(TabularReferenceField source,
            ReferenceTypedElement relation, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        AutocompleteSetActionDefinition actionDef = ctx.create(AutocompleteSetActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkAutocompleteSetActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::AutocompleteSet");
        actionDef.setSourceId(IdExtensions.getId(source));
        actionDef.setIsContainedRelationAction(true);
        if (relation != null && relation.getTarget() != null) {
            ClassType targetType = ctx.equivalent(relation.getTarget(), ClassType.class);
            actionDef.setTargetType(targetType);
        }
        LOG.debug("TabularReferenceFieldLinkAutocompleteSetActionDefinition: {}", actionDef.getName());
        return actionDef;
    }

    // ==================== Refresh Action ====================

    private RefreshActionDefinition createRefreshActionDefinition(TabularReferenceField source,
            ActorType actorType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        RefreshActionDefinition actionDef = ctx.create(RefreshActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkRefreshActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Refresh");
        actionDef.setSourceId(IdExtensions.getId(source));
        actionDef.setIsContainedRelationAction(true);
        LOG.debug("TabularReferenceFieldLinkRefreshActionDefinition: {}", actionDef.getName());
        return actionDef;
    }

    // ==================== Helper Methods ====================

    private void addToContainer(TabularReferenceField source, Link target,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        EObject parent = source.eContainer();

        // For TransferObjectView/TransferObjectForm, add to the Flex child of PageContainer
        if (parent instanceof hu.blackbelt.judo.meta.esm.ui.TransferObjectView ||
            parent instanceof hu.blackbelt.judo.meta.esm.ui.TransferObjectForm) {
            @SuppressWarnings("unchecked")
            java.util.Map<Object, hu.blackbelt.judo.meta.ui.PageContainer> viewContainerMap =
                ctx.getAttribute("viewContainerMap");
            hu.blackbelt.judo.meta.ui.PageContainer pageContainer = null;
            if (viewContainerMap != null) {
                pageContainer = viewContainerMap.get(parent);
            }
            if (pageContainer == null) {
                try {
                    pageContainer = ctx.equivalent(parent, hu.blackbelt.judo.meta.ui.PageContainer.class);
                } catch (ClassCastException e) {
                    // ctx.equivalent may return wrong type, ignore
                }
            }
            if (pageContainer != null && !pageContainer.getChildren().isEmpty()) {
                hu.blackbelt.judo.meta.ui.VisualElement firstChild = pageContainer.getChildren().get(0);
                if (firstChild instanceof hu.blackbelt.judo.meta.ui.Flex) {
                    hu.blackbelt.judo.meta.ui.Flex flex = (hu.blackbelt.judo.meta.ui.Flex) firstChild;
                    flex.getChildren().add(target);
                    return;
                }
            }
        }

        // For other containers, add directly
        if (parent instanceof hu.blackbelt.judo.meta.esm.ui.Container) {
            hu.blackbelt.judo.meta.esm.ui.Container esmContainer =
                (hu.blackbelt.judo.meta.esm.ui.Container) parent;
            hu.blackbelt.judo.meta.ui.Container uiContainer = ctx.equivalent(esmContainer,
                hu.blackbelt.judo.meta.ui.Container.class);
            if (uiContainer != null) {
                uiContainer.getChildren().add(target);
            }
        }
    }

    private RelationType mapRelationType(ReferenceTypedElement source, ClassType containerClassType,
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

    /**
     * Get the relation member from a TabularReferenceField.
     */
    private static ReferenceTypedElement getRelationMember(TabularReferenceField source) {
        if (source.getRelationFeature() != null && source.getRelationFeature().getMember() != null) {
            return source.getRelationFeature().getMember();
        }
        return null;
    }

    /**
     * Get the root visual element.
     */
    private static EObject getRoot(VisualElement self) {
        EObject current = self;
        while (current.eContainer() instanceof VisualElement) {
            current = current.eContainer();
        }
        return current;
    }

    /**
     * Create a Column inline when equivalent lookup fails.
     */
    private hu.blackbelt.judo.meta.ui.Column createColumnInline(hu.blackbelt.judo.meta.esm.ui.DataColumn dataColumn,
            ActorType actorType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        hu.blackbelt.judo.meta.ui.Column column = ctx.create(hu.blackbelt.judo.meta.ui.Column.class);
        IdExtensions.setId(column, actorType.getName() + "/(esm/" + IdExtensions.getId(dataColumn) + ")/InlineColumn");
        column.setName(dataColumn.getName());
        column.setCol(2.0);
        column.setRow(1.0);
        column.setFormat("%s");
        column.setLabel(EsmDataColumnExtensions.getUiLabel(dataColumn));

        if (dataColumn.getSort() != null) {
            column.setSort(EsmDataColumnExtensions.getUiSort(dataColumn));
        }
        if (dataColumn.getSortPrecedence() != null) {
            column.setSortPrecedence(dataColumn.getSortPrecedence());
        }
        if (dataColumn.getWidth() != null) {
            column.setWidth(dataColumn.getWidth());
        }

        LOG.debug("Created inline column: {}", column.getName());
        return column;
    }

    /**
     * Create a default Column when no columns are available.
     */
    private hu.blackbelt.judo.meta.ui.Column createDefaultColumn(TabularReferenceField source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        hu.blackbelt.judo.meta.ui.Column column = ctx.create(hu.blackbelt.judo.meta.ui.Column.class);
        IdExtensions.setId(column, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/DefaultColumn");
        column.setName(source.getName() + "::DefaultColumn");
        column.setCol(2.0);
        column.setRow(1.0);
        column.setFormat("%s");
        column.setLabel(source.getLabel() != null ? source.getLabel() : source.getName());

        LOG.debug("Created default column for Link: {}", column.getName());
        return column;
    }
}
