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
import hu.blackbelt.judo.meta.ui.Action;
import hu.blackbelt.judo.meta.ui.AutocompleteRangeActionDefinition;
import hu.blackbelt.judo.meta.ui.AutocompleteSetActionDefinition;
import hu.blackbelt.judo.meta.ui.Button;
import hu.blackbelt.judo.meta.ui.ButtonGroup;
import hu.blackbelt.judo.meta.ui.Icon;
import hu.blackbelt.judo.meta.ui.Link;
import hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition;
import hu.blackbelt.judo.meta.ui.OpenPageActionDefinition;
import hu.blackbelt.judo.meta.ui.OpenSetSelectorActionDefinition;
import hu.blackbelt.judo.meta.ui.PageDefinition;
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
import hu.blackbelt.judo.zeta.annotation.Lazy;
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

            Link target = ctx.createTarget(Link.class, source, TABULAR_REFERENCE_FIELD_LINK);

            // Set basic properties - ETL: t.setVisualProperties(s)
            target.setName(source.getName());
            target.setLabel(source.getLabel());
            target.setCol((double) source.getCol());
            target.setRow((double) source.getRow());
            // Set fit from source
            if (source.getFit() == hu.blackbelt.judo.meta.esm.ui.Fit.LOOSE) {
                target.setFit(hu.blackbelt.judo.meta.ui.Fit.LOOSE);
            } else if (source.getFit() == hu.blackbelt.judo.meta.esm.ui.Fit.TIGHT) {
                target.setFit(hu.blackbelt.judo.meta.ui.Fit.TIGHT);
            }
            // Set stretch from source
            if (source.getStretch() == hu.blackbelt.judo.meta.esm.ui.Stretch.HORIZONTAL) {
                target.setStretch(hu.blackbelt.judo.meta.ui.Stretch.HORIZONTAL);
            } else if (source.getStretch() == hu.blackbelt.judo.meta.esm.ui.Stretch.VERTICAL) {
                target.setStretch(hu.blackbelt.judo.meta.ui.Stretch.VERTICAL);
            } else if (source.getStretch() == hu.blackbelt.judo.meta.esm.ui.Stretch.BOTH) {
                target.setStretch(hu.blackbelt.judo.meta.ui.Stretch.BOTH);
            }
            // Set isInCard
            target.setIsInCard(EsmVisualElementExtensions.isInCard(source));
            // Set customImplementation
            if (source.isCustomImplementation()) {
                target.setCustomImplementation(true);
            }
            target.setSourceId(IdExtensions.getId(source));

            // Set onBlur - ETL only sets when true (leaves unset/null otherwise)
            if (source.isOnBlur()) {
                target.setOnBlur(true);
            }

            // Set conditional properties (enabledBy, hiddenBy, requiredBy, minValueBy, maxValueBy)
            // ETL: t.setVisualProperties(s) also calls these via visualElement.eol lines 40-58
            hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.ui.UiVisualElementExtensions.setConditionalProperties(
                    target, source, ctx);

            // Set autocomplete rows
            if (source.getAutocompleteRows() != null) {
                target.setAutoCompleteRows(source.getAutocompleteRows());
            }

            // Get the relation member
            ReferenceTypedElement relation = getRelationMember(source);
            if (relation != null) {
                target.setRelationName(relation.getName());

                // Set dataElement - the RelationType
                // ETL: t.dataElement = relation.mapRelationType(s.getTransferObjectType().equivalent("ClassType"))
                RelationType relationType = mapRelationType(relation, actorType, ctx);
                target.setDataElement(relationType);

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

            // ETL: t.icon = s.equivalent("TabularReferenceFieldLinkIcon")
            Icon icon = ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_ICON);
            if (icon != null) {
                target.setIcon(icon);
            }

            // Add columns/parts - only add actual columns, not filters
            // ETL: for (column in s.columns.select(c | not c.isQueryComponent())) {
            //          var col = column.equivalentDiscriminated("TableColumn", id);
            //          t.parts.add(col);
            //      }
            for (hu.blackbelt.judo.meta.esm.ui.Column esmColumn : source.getColumns()) {
                if (esmColumn instanceof hu.blackbelt.judo.meta.esm.ui.DataColumn) {
                    hu.blackbelt.judo.meta.esm.ui.DataColumn dataColumn = (hu.blackbelt.judo.meta.esm.ui.DataColumn) esmColumn;
                    if (!EsmDataColumnExtensions.isQueryComponent(dataColumn)) {
                        // ETL uses equivalentDiscriminated with the baseId
                        hu.blackbelt.judo.meta.ui.Column uiColumn = ctx.equivalentDiscriminated(
                            dataColumn, hu.blackbelt.judo.meta.ui.Column.class, COLUMN, baseId);
                        if (uiColumn != null) {
                            target.getParts().add(uiColumn);
                        }
                    }
                }
            }

            // Add to parent container
            // ETL: s.eContainer.uiContainer().children.add(t)
            addToContainer(source, target, ctx);

            // ETL: t.actionButtonGroup = s.equivalent("TabularReferenceFieldLinkButtonGroup")
            ButtonGroup buttonGroup = ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_BUTTON_GROUP);
            target.setActionButtonGroup(buttonGroup);

            // ETL: t.autocompleteRangeActionDefinition = s.equivalent("TabularReferenceFieldLinkAutocompleteRangeActionDefinition")
            AutocompleteRangeActionDefinition autocompleteRange = ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_AUTOCOMPLETE_RANGE_ACTION_DEFINITION);
            target.setAutocompleteRangeActionDefinition(autocompleteRange);

            // ETL: t.autocompleteSetActionDefinition = s.equivalent("TabularReferenceFieldLinkAutocompleteSetActionDefinition")
            AutocompleteSetActionDefinition autocompleteSet = ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_AUTOCOMPLETE_SET_ACTION_DEFINITION);
            target.setAutocompleteSetActionDefinition(autocompleteSet);

            // ETL: if (relation.isRefreshSupported() and relation.relationKind == ESM!esm::structure::RelationKind#ASSOCIATION) {
            //          t.refreshActionDefinition = s.equivalent("TabularReferenceFieldLinkRefreshActionDefinition")
            //      }
            if (relation != null && EsmReferenceTypedElementExtensions.isRefreshSupported(relation)
                    && relation instanceof RelationFeature
                    && ((RelationFeature) relation).getRelationKind() == RelationKind.ASSOCIATION) {
                RefreshActionDefinition refreshAction = ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_REFRESH_ACTION_DEFINITION);
                target.setRefreshActionDefinition(refreshAction);
            }

            // Add annotations
            source.getAppliedAnnotations().forEach(annotation -> {
                hu.blackbelt.judo.meta.ui.data.Annotation uiAnnotation = ctx.equivalent(annotation, ANNOTATION);
                if (uiAnnotation != null) {
                    target.getAnnotations().add(uiAnnotation);
                }
            });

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

    // ==================== Icon Rules ====================

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_LINK_ICON,
        description = "Create TabularReferenceFieldLink icon"
    )
    @Lazy
    @Guard(method = "hasIcon")
    public TransformFunction<TabularReferenceField, Icon> tabularReferenceFieldLinkIcon() {
        return (source, ctx) -> {
            Icon icon = ctx.createTarget(Icon.class, source, TABULAR_REFERENCE_FIELD_LINK_ICON);
            icon.setIconName(source.getIconName());
            icon.setName(source.getName() + "::Icon");
            LOG.debug("TabularReferenceFieldLinkIcon: {}", icon.getName());
            return icon;
        };
    }

    public boolean hasIcon(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof TabularReferenceField)) {
            return false;
        }
        TabularReferenceField source = (TabularReferenceField) eObject;
        return source.getIconName() != null && !source.getIconName().isEmpty();
    }

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_LINK_VIEW_BUTTON_ICON,
        description = "Create View button icon"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, Icon> tabularReferenceFieldLinkViewButtonIcon() {
        return (source, ctx) -> {
            Icon icon = ctx.createTarget(Icon.class, source, TABULAR_REFERENCE_FIELD_LINK_VIEW_BUTTON_ICON);
            icon.setIconName("eye");
            icon.setName(source.getName() + "::Icon");
            return icon;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_LINK_CREATE_BUTTON_ICON,
        description = "Create Create button icon"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, Icon> tabularReferenceFieldLinkCreateButtonIcon() {
        return (source, ctx) -> {
            Icon icon = ctx.createTarget(Icon.class, source, TABULAR_REFERENCE_FIELD_LINK_CREATE_BUTTON_ICON);
            icon.setIconName(EsmVisualElementExtensions.getCreateButtonIconName(source));
            icon.setName(source.getName() + "::Icon");
            return icon;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_LINK_DELETE_BUTTON_ICON,
        description = "Create Delete button icon"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, Icon> tabularReferenceFieldLinkDeleteButtonIcon() {
        return (source, ctx) -> {
            Icon icon = ctx.createTarget(Icon.class, source, TABULAR_REFERENCE_FIELD_LINK_DELETE_BUTTON_ICON);
            icon.setIconName("delete_forever");
            icon.setName(source.getName() + "::Icon");
            return icon;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_BUTTON_ICON,
        description = "Create Set Selector button icon"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, Icon> tabularReferenceFieldLinkSetSelectorButtonIcon() {
        return (source, ctx) -> {
            Icon icon = ctx.createTarget(Icon.class, source, TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_BUTTON_ICON);
            icon.setIconName("link");
            icon.setName(source.getName() + "::Icon");
            return icon;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_LINK_UNSET_BUTTON_ICON,
        description = "Create Unset button icon"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, Icon> tabularReferenceFieldLinkUnsetButtonIcon() {
        return (source, ctx) -> {
            Icon icon = ctx.createTarget(Icon.class, source, TABULAR_REFERENCE_FIELD_LINK_UNSET_BUTTON_ICON);
            icon.setIconName("link_off");
            icon.setName(source.getName() + "::Icon");
            return icon;
        };
    }

    // ==================== ButtonGroup Rule ====================

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_LINK_BUTTON_GROUP,
        description = "Create TabularReferenceFieldLink ButtonGroup"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, ButtonGroup> tabularReferenceFieldLinkButtonGroup() {
        return (source, ctx) -> {
            EsmUtils esmUtils = ctx.getAttribute("esmUtils");
            ButtonGroup buttonGroup = ctx.createTarget(ButtonGroup.class, source, TABULAR_REFERENCE_FIELD_LINK_BUTTON_GROUP);
            buttonGroup.setName(EsmVisualElementExtensions.fqName(source) + "::Actions");
            buttonGroup.setLabel("Actions");

            ReferenceTypedElement relation = getRelationMember(source);

            if (relation != null && relation instanceof RelationFeature) {
                RelationFeature relationFeature = (RelationFeature) relation;
                TransferObjectType targetTot = relation.getTarget() instanceof TransferObjectType
                    ? (TransferObjectType) relation.getTarget() : null;

                // ETL: if ((relation.target.isViewDefined() and relation.memberType <> ESM!esm::structure::MemberType#TRANSIENT) or relation.isInlineCreateSupported()) {
                //          t.buttons.add(s.equivalent("TabularReferenceFieldLinkViewButton"))
                //      }
                if ((targetTot != null && targetTot.getView() != null
                        && relationFeature.getMemberType() != MemberType.TRANSIENT)
                        || EsmRelationFeatureExtensions.isInlineCreateSupported(relationFeature, esmUtils)) {
                    Button viewButton = ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_VIEW_BUTTON);
                    if (viewButton != null) {
                        buttonGroup.getButtons().add(viewButton);
                    }
                }

                // ETL: if ((relation.isCreateSupported() and relation.target.isViewDefined()) or relation.isInlineCreateSupported()) {
                //          t.buttons.add(s.equivalent("TabularReferenceFieldLinkCreateButton"))
                //      }
                if ((EsmReferenceTypedElementExtensions.isCreateSupported(relation, esmUtils)
                        && targetTot != null && targetTot.getView() != null)
                        || EsmRelationFeatureExtensions.isInlineCreateSupported(relationFeature, esmUtils)) {
                    Button createButton = ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_CREATE_BUTTON);
                    if (createButton != null) {
                        buttonGroup.getButtons().add(createButton);
                    }
                }

                // ETL: if (relation.isDeleteSupported()) {
                //          t.buttons.add(s.equivalent("TabularReferenceFieldLinkDeleteButton"))
                //      }
                if (EsmRelationFeatureExtensions.isDeleteSupported(relationFeature)) {
                    Button deleteButton = ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_DELETE_BUTTON);
                    if (deleteButton != null) {
                        buttonGroup.getButtons().add(deleteButton);
                    }
                }

                // ETL: if (relation.target.isTableDefined() and relation.isSetSupported()) {
                //          t.buttons.add(s.equivalent("TabularReferenceFieldLinkSetSelectorButton"))
                //      }
                if (targetTot != null && targetTot.getTable() != null
                        && EsmRelationFeatureExtensions.isSetSupported(relationFeature, esmUtils)) {
                    Button setSelectorButton = ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_BUTTON);
                    if (setSelectorButton != null) {
                        buttonGroup.getButtons().add(setSelectorButton);
                    }
                }

                // ETL: if ((relation.target.isTableDefined() and relation.isUnsetSupported()) or relation.isInlineCreateSupported()) {
                //          t.buttons.add(s.equivalent("TabularReferenceFieldLinkUnsetButton"))
                //      }
                if ((targetTot != null && targetTot.getTable() != null
                        && EsmRelationFeatureExtensions.isUnsetSupported(relationFeature, esmUtils))
                        || EsmRelationFeatureExtensions.isInlineCreateSupported(relationFeature, esmUtils)) {
                    Button unsetButton = ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_UNSET_BUTTON);
                    if (unsetButton != null) {
                        buttonGroup.getButtons().add(unsetButton);
                    }
                }
            }

            LOG.debug("TabularReferenceFieldLinkButtonGroup: {}", buttonGroup.getName());
            return buttonGroup;
        };
    }

    // ==================== Button Rules ====================

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_LINK_VIEW_BUTTON,
        description = "Create View button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, Button> tabularReferenceFieldLinkViewButton() {
        return (source, ctx) -> {
            Button button = ctx.createTarget(Button.class, source, TABULAR_REFERENCE_FIELD_LINK_VIEW_BUTTON);
            button.setName(EsmVisualElementExtensions.fqName(source) + "::View");
            button.setLabel("View");
            button.setButtonStyle("contained");
            // ETL: t.icon = s.equivalent("TabularReferenceFieldLinkViewButtonIcon")
            button.setIcon(ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_VIEW_BUTTON_ICON));
            // ETL: t.actionDefinition = s.equivalent("TabularReferenceFieldLinkViewActionDefinition")
            button.setActionDefinition(ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_VIEW_ACTION_DEFINITION));
            LOG.debug("TabularReferenceFieldLinkViewButton: {}", button.getName());
            return button;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_LINK_CREATE_BUTTON,
        description = "Create Create button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, Button> tabularReferenceFieldLinkCreateButton() {
        return (source, ctx) -> {
            Button button = ctx.createTarget(Button.class, source, TABULAR_REFERENCE_FIELD_LINK_CREATE_BUTTON);
            button.setName(EsmVisualElementExtensions.fqName(source) + "::Create::Open");
            button.setLabel("Create");
            button.setButtonStyle("contained");
            // ETL: t.icon = s.equivalent("TabularReferenceFieldLinkCreateButtonIcon")
            button.setIcon(ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_CREATE_BUTTON_ICON));
            // ETL: t.actionDefinition = s.equivalent("TabularReferenceFieldLinkCreateOpenActionDefinition")
            button.setActionDefinition(ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_CREATE_OPEN_ACTION_DEFINITION));
            LOG.debug("TabularReferenceFieldLinkCreateButton: {}", button.getName());
            return button;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_LINK_DELETE_BUTTON,
        description = "Create Delete button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, Button> tabularReferenceFieldLinkDeleteButton() {
        return (source, ctx) -> {
            Button button = ctx.createTarget(Button.class, source, TABULAR_REFERENCE_FIELD_LINK_DELETE_BUTTON);
            button.setName(EsmVisualElementExtensions.fqName(source) + "::Delete");
            button.setLabel("Delete");
            button.setButtonStyle("contained");
            // ETL: t.icon = s.equivalent("TabularReferenceFieldLinkDeleteButtonIcon")
            button.setIcon(ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_DELETE_BUTTON_ICON));
            // ETL: t.actionDefinition = s.equivalent("TabularReferenceFieldLinkDeleteActionDefinition")
            button.setActionDefinition(ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_DELETE_ACTION_DEFINITION));
            LOG.debug("TabularReferenceFieldLinkDeleteButton: {}", button.getName());
            return button;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_BUTTON,
        description = "Create Set Selector button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, Button> tabularReferenceFieldLinkSetSelectorButton() {
        return (source, ctx) -> {
            Button button = ctx.createTarget(Button.class, source, TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_BUTTON);
            button.setName(EsmVisualElementExtensions.fqName(source) + "::Set");
            button.setLabel("Set");
            button.setButtonStyle("contained");
            // ETL: t.icon = s.equivalent("TabularReferenceFieldLinkSetSelectorButtonIcon")
            button.setIcon(ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_BUTTON_ICON));
            // ETL: t.actionDefinition = s.equivalent("TabularReferenceFieldLinkSetSelectorOpenPageActionDefinition")
            button.setActionDefinition(ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_OPEN_PAGE_ACTION_DEFINITION));
            LOG.debug("TabularReferenceTableSetSelectorOpenButton: {}", button.getName());
            return button;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_LINK_UNSET_BUTTON,
        description = "Create Unset button"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, Button> tabularReferenceFieldLinkUnsetButton() {
        return (source, ctx) -> {
            Button button = ctx.createTarget(Button.class, source, TABULAR_REFERENCE_FIELD_LINK_UNSET_BUTTON);
            button.setName(EsmVisualElementExtensions.fqName(source) + "::Unset");
            button.setLabel("Unset");
            button.setButtonStyle("text");
            // ETL: t.icon = s.equivalent("TabularReferenceFieldLinkUnsetButtonIcon")
            button.setIcon(ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_UNSET_BUTTON_ICON));
            // ETL: t.actionDefinition = s.equivalent("TabularReferenceFieldLinkUnsetActionDefinition")
            button.setActionDefinition(ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_UNSET_ACTION_DEFINITION));
            LOG.debug("TabularReferenceFieldLinkUnsetButton: {}", button.getName());
            return button;
        };
    }

    // ==================== ActionDefinition Rules ====================

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_LINK_VIEW_ACTION_DEFINITION,
        description = "Create View OpenPageActionDefinition"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, OpenPageActionDefinition> tabularReferenceFieldLinkViewActionDefinition() {
        return (source, ctx) -> {
            OpenPageActionDefinition actionDef = ctx.createTarget(OpenPageActionDefinition.class, source, TABULAR_REFERENCE_FIELD_LINK_VIEW_ACTION_DEFINITION);
            actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::View");
            actionDef.setSourceId(IdExtensions.getId(source));
            actionDef.setIsContainedRelationAction(true);

            // ETL: t.targetType = s.relationFeature.getMember().target.equivalent("ClassType")
            ReferenceTypedElement relation = getRelationMember(source);
            if (relation != null && relation.getTarget() != null) {
                ClassType targetType = ctx.equivalent(relation.getTarget(), CLASS_TYPE);
                actionDef.setTargetType(targetType);
            }

            LOG.debug("TabularReferenceFieldLinkViewActionDefinition: {}", actionDef.getName());
            return actionDef;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_LINK_CREATE_OPEN_ACTION_DEFINITION,
        description = "Create OpenCreateFormActionDefinition"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, OpenCreateFormActionDefinition> tabularReferenceFieldLinkCreateOpenActionDefinition() {
        return (source, ctx) -> {
            OpenCreateFormActionDefinition actionDef = ctx.createTarget(OpenCreateFormActionDefinition.class, source, TABULAR_REFERENCE_FIELD_LINK_CREATE_OPEN_ACTION_DEFINITION);
            actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Create");
            actionDef.setSourceId(IdExtensions.getId(source));
            actionDef.setIsContainedRelationAction(true);

            // ETL: t.formFor = s.relationFeature.getMember().target.form.equivalent("TransferObjectFormCreateActionDefinition")
            ReferenceTypedElement relation = getRelationMember(source);
            if (relation != null && relation.getTarget() instanceof TransferObjectType) {
                TransferObjectType tot = (TransferObjectType) relation.getTarget();
                if (tot.getForm() != null) {
                    hu.blackbelt.judo.meta.ui.CreateActionDefinition formFor = ctx.equivalent(
                        tot.getForm(), TRANSFER_OBJECT_FORM_CREATE_ACTION_DEFINITION);
                    actionDef.setFormFor(formFor);
                }
            }

            LOG.debug("TabularReferenceFieldLinkCreateOpenActionDefinition: {}", actionDef.getName());
            return actionDef;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_LINK_DELETE_ACTION_DEFINITION,
        description = "Create RowDeleteActionDefinition"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, RowDeleteActionDefinition> tabularReferenceFieldLinkDeleteActionDefinition() {
        return (source, ctx) -> {
            RowDeleteActionDefinition actionDef = ctx.createTarget(RowDeleteActionDefinition.class, source, TABULAR_REFERENCE_FIELD_LINK_DELETE_ACTION_DEFINITION);
            actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::RowDelete");
            actionDef.setSourceId(IdExtensions.getId(source));
            actionDef.setIsContainedRelationAction(true);

            // ETL: t.targetType = s.relationFeature.getMember().target.equivalent("ClassType")
            ReferenceTypedElement relation = getRelationMember(source);
            if (relation != null && relation.getTarget() != null) {
                ClassType targetType = ctx.equivalent(relation.getTarget(), CLASS_TYPE);
                actionDef.setTargetType(targetType);
            }

            LOG.debug("TabularReferenceFieldLinkDeleteActionDefinition: {}", actionDef.getName());
            return actionDef;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_OPEN_PAGE_ACTION_DEFINITION,
        description = "Create OpenSetSelectorActionDefinition"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, OpenSetSelectorActionDefinition> tabularReferenceFieldLinkSetSelectorOpenPageActionDefinition() {
        return (source, ctx) -> {
            OpenSetSelectorActionDefinition actionDef = ctx.createTarget(OpenSetSelectorActionDefinition.class, source, TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_OPEN_PAGE_ACTION_DEFINITION);
            actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Set::Open::Selector");
            actionDef.setSourceId(IdExtensions.getId(source));
            actionDef.setIsContainedRelationAction(true);

            // ETL: t.selectorFor = s.relationFeature.getMember().target.form.equivalent("TransferObjectTableSetSelectorSetActionDefinition")
            // ETL navigates to .target.form (TransferObjectForm), but the rule transforms TransferObjectTable.
            // Since TransferObjectForm is not a TransferObjectTable, ETL's equivalent() returns null.
            // So selectorFor is intentionally left null to match ETL behavior.

            LOG.debug("TabularReferenceFieldLinkSetSelectorOpenPageActionDefinition: {}", actionDef.getName());
            return actionDef;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_LINK_UNSET_ACTION_DEFINITION,
        description = "Create UnsetActionDefinition"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, UnsetActionDefinition> tabularReferenceFieldLinkUnsetActionDefinition() {
        return (source, ctx) -> {
            UnsetActionDefinition actionDef = ctx.createTarget(UnsetActionDefinition.class, source, TABULAR_REFERENCE_FIELD_LINK_UNSET_ACTION_DEFINITION);
            actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Unset");
            actionDef.setSourceId(IdExtensions.getId(source));
            actionDef.setIsContainedRelationAction(true);

            // ETL: t.targetType = s.relationFeature.getMember().target.equivalent("ClassType")
            ReferenceTypedElement relation = getRelationMember(source);
            if (relation != null && relation.getTarget() != null) {
                ClassType targetType = ctx.equivalent(relation.getTarget(), CLASS_TYPE);
                actionDef.setTargetType(targetType);
            }

            LOG.debug("TabularReferenceFieldLinkUnsetActionDefinition: {}", actionDef.getName());
            return actionDef;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_LINK_AUTOCOMPLETE_RANGE_ACTION_DEFINITION,
        description = "Create AutocompleteRangeActionDefinition"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, AutocompleteRangeActionDefinition> tabularReferenceFieldLinkAutocompleteRangeActionDefinition() {
        return (source, ctx) -> {
            AutocompleteRangeActionDefinition actionDef = ctx.createTarget(AutocompleteRangeActionDefinition.class, source, TABULAR_REFERENCE_FIELD_LINK_AUTOCOMPLETE_RANGE_ACTION_DEFINITION);
            actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Autocomplete");
            actionDef.setSourceId(IdExtensions.getId(source));
            actionDef.setIsContainedRelationAction(true);

            // ETL: t.targetType = s.relationFeature.getMember().target.equivalent("ClassType")
            ReferenceTypedElement relation = getRelationMember(source);
            if (relation != null && relation.getTarget() != null) {
                ClassType targetType = ctx.equivalent(relation.getTarget(), CLASS_TYPE);
                actionDef.setTargetType(targetType);
            }

            LOG.debug("TabularReferenceFieldLinkAutocompleteRangeActionDefinition: {}", actionDef.getName());
            return actionDef;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_LINK_AUTOCOMPLETE_SET_ACTION_DEFINITION,
        description = "Create AutocompleteSetActionDefinition"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, AutocompleteSetActionDefinition> tabularReferenceFieldLinkAutocompleteSetActionDefinition() {
        return (source, ctx) -> {
            AutocompleteSetActionDefinition actionDef = ctx.createTarget(AutocompleteSetActionDefinition.class, source, TABULAR_REFERENCE_FIELD_LINK_AUTOCOMPLETE_SET_ACTION_DEFINITION);
            actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::AutocompleteSet");
            actionDef.setSourceId(IdExtensions.getId(source));
            actionDef.setIsContainedRelationAction(true);

            // ETL: t.targetType = s.relationFeature.getMember().target.equivalent("ClassType")
            ReferenceTypedElement relation = getRelationMember(source);
            if (relation != null && relation.getTarget() != null) {
                ClassType targetType = ctx.equivalent(relation.getTarget(), CLASS_TYPE);
                actionDef.setTargetType(targetType);
            }

            LOG.debug("TabularReferenceFieldLinkAutocompleteSetActionDefinition: {}", actionDef.getName());
            return actionDef;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_LINK_REFRESH_ACTION_DEFINITION,
        description = "Create RefreshActionDefinition"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, RefreshActionDefinition> tabularReferenceFieldLinkRefreshActionDefinition() {
        return (source, ctx) -> {
            RefreshActionDefinition actionDef = ctx.createTarget(RefreshActionDefinition.class, source, TABULAR_REFERENCE_FIELD_LINK_REFRESH_ACTION_DEFINITION);
            actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Refresh");
            actionDef.setSourceId(IdExtensions.getId(source));
            actionDef.setIsContainedRelationAction(true);
            LOG.debug("TabularReferenceFieldLinkRefreshActionDefinition: {}", actionDef.getName());
            return actionDef;
        };
    }

    // ==================== Action Rules ====================

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_LINK_VIEW_ACTION,
        description = "Create View action"
    )
    @Greedy
    @Lazy

    public TransformFunction<TabularReferenceField, Action> tabularReferenceFieldLinkViewAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, TABULAR_REFERENCE_FIELD_LINK_VIEW_ACTION);
            action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkViewAction");
            // ETL: t.actionDefinition = s.equivalent("TabularReferenceFieldLinkViewActionDefinition")
            action.setActionDefinition(ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_VIEW_ACTION_DEFINITION));
            // ETL: t.targetPageDefinition = s.relationFeature.getMember().equivalent("RelationFeatureView")
            ReferenceTypedElement relation = getRelationMember(source);
            if (relation != null) {
                PageDefinition viewPage = ctx.equivalent(relation, RELATION_FEATURE_VIEW);
                action.setTargetPageDefinition(viewPage);
            }
            LOG.debug("TabularReferenceFieldLinkViewAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_LINK_CREATE_ACTION,
        description = "Create Create action"
    )
    @Greedy
    @Lazy

    public TransformFunction<TabularReferenceField, Action> tabularReferenceFieldLinkCreateAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, TABULAR_REFERENCE_FIELD_LINK_CREATE_ACTION);
            action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkCreateAction");
            // ETL: t.actionDefinition = s.equivalent("TabularReferenceFieldLinkCreateOpenActionDefinition")
            action.setActionDefinition(ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_CREATE_OPEN_ACTION_DEFINITION));
            // ETL: t.targetPageDefinition = s.relationFeature.getMember().equivalent("RelationFeatureForm")
            ReferenceTypedElement relation = getRelationMember(source);
            if (relation != null) {
                PageDefinition formPage = ctx.equivalent(relation, RELATION_FEATURE_FORM);
                action.setTargetPageDefinition(formPage);
            }
            LOG.debug("TabularReferenceFieldLinkCreateAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_LINK_DELETE_ACTION,
        description = "Create Delete action"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, Action> tabularReferenceFieldLinkDeleteAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, TABULAR_REFERENCE_FIELD_LINK_DELETE_ACTION);
            action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkDeleteAction");
            // ETL: t.actionDefinition = s.equivalent("TabularReferenceFieldLinkDeleteActionDefinition")
            action.setActionDefinition(ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_DELETE_ACTION_DEFINITION));
            LOG.debug("TabularReferenceFieldLinkDeleteAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_OPEN_PAGE_ACTION,
        description = "Create Set Selector Open Page action"
    )
    @Greedy
    @Lazy

    public TransformFunction<TabularReferenceField, Action> tabularReferenceFieldLinkSetSelectorOpenPageAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_OPEN_PAGE_ACTION);
            action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkSetSelectorOpenPageAction");
            // ETL: t.actionDefinition = s.equivalent("TabularReferenceFieldLinkSetSelectorOpenPageActionDefinition")
            action.setActionDefinition(ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_OPEN_PAGE_ACTION_DEFINITION));
            // ETL: t.targetPageDefinition = s.equivalent("TabularReferenceFieldLinkSetSelectorPageDefinition")
            PageDefinition setSelectorPage = ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR_PAGE_DEFINITION);
            action.setTargetPageDefinition(setSelectorPage);
            LOG.debug("TabularReferenceFieldLinkSetSelectorOpenPageAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_LINK_UNSET_ACTION,
        description = "Create Unset action"
    )
    @Greedy
    @Lazy

    public TransformFunction<TabularReferenceField, Action> tabularReferenceFieldLinkUnsetAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, TABULAR_REFERENCE_FIELD_LINK_UNSET_ACTION);
            action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkUnsetAction");
            // ETL: t.actionDefinition = s.equivalent("TabularReferenceFieldLinkUnsetActionDefinition")
            action.setActionDefinition(ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_UNSET_ACTION_DEFINITION));
            LOG.debug("TabularReferenceFieldLinkUnsetAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_LINK_AUTOCOMPLETE_RANGE_ACTION,
        description = "Create Autocomplete Range action"
    )
    @Greedy
    @Lazy

    public TransformFunction<TabularReferenceField, Action> tabularReferenceFieldLinkAutocompleteRangeAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, TABULAR_REFERENCE_FIELD_LINK_AUTOCOMPLETE_RANGE_ACTION);
            action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkAutocompleteRangeAction");
            // ETL: t.actionDefinition = s.equivalent("TabularReferenceFieldLinkAutocompleteRangeActionDefinition")
            action.setActionDefinition(ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_AUTOCOMPLETE_RANGE_ACTION_DEFINITION));
            LOG.debug("TabularReferenceFieldLinkAutocompleteRangeAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_LINK_AUTOCOMPLETE_SET_ACTION,
        description = "Create Autocomplete Set action"
    )
    @Greedy
    @Lazy

    public TransformFunction<TabularReferenceField, Action> tabularReferenceFieldLinkAutocompleteSetAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, TABULAR_REFERENCE_FIELD_LINK_AUTOCOMPLETE_SET_ACTION);
            action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkAutocompleteSetAction");
            // ETL: t.actionDefinition = s.equivalent("TabularReferenceFieldLinkAutocompleteSetActionDefinition")
            action.setActionDefinition(ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_AUTOCOMPLETE_SET_ACTION_DEFINITION));
            LOG.debug("TabularReferenceFieldLinkAutocompleteSetAction: {}", action.getName());
            return action;
        };
    }

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_LINK_REFRESH_ACTION,
        description = "Create Refresh action"
    )
    @Greedy
    @Lazy

    public TransformFunction<TabularReferenceField, Action> tabularReferenceFieldLinkRefreshAction() {
        return (source, ctx) -> {
            Action action = ctx.createTarget(Action.class, source, TABULAR_REFERENCE_FIELD_LINK_REFRESH_ACTION);
            action.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldLinkRefreshAction");
            // ETL: t.actionDefinition = s.equivalent("TabularReferenceFieldLinkRefreshActionDefinition")
            action.setActionDefinition(ctx.equivalent(source, TABULAR_REFERENCE_FIELD_LINK_REFRESH_ACTION_DEFINITION));
            LOG.debug("TabularReferenceFieldLinkRefreshAction: {}", action.getName());
            return action;
        };
    }

    // ==================== Helper Methods ====================

    private void addToContainer(TabularReferenceField source, Link target,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        EObject parent = source.eContainer();

        // ETL: s.eContainer.uiContainer().children.add(t)
        // uiContainer() returns the VisualElement (Flex) equivalent based on container type
        hu.blackbelt.judo.meta.ui.Flex uiContainer = getUiContainer(parent, ctx);
        if (uiContainer != null) {
            uiContainer.getChildren().add(target);
            LOG.debug("Added Link {} to UI container {}", target.getName(), uiContainer.getName());
            return;
        }

        // Fallback: log warning
        LOG.debug("Could not find UI container for Link {} (parent: {})",
            target.getName(), parent != null ? parent.getClass().getSimpleName() : "null");
    }

    /**
     * Get the UI container (Flex) for a source element.
     * Implements ETL's uiContainer() operation which returns the VisualElement equivalent
     * based on the container type.
     */
    private hu.blackbelt.judo.meta.ui.Flex getUiContainer(EObject parent,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (parent instanceof hu.blackbelt.judo.meta.esm.ui.TransferObjectForm) {
            return ctx.equivalent(parent, TRANSFER_OBJECT_FORM_VISUAL_ELEMENT);
        } else if (parent instanceof hu.blackbelt.judo.meta.esm.ui.TransferObjectTable) {
            return ctx.equivalent(parent, TRANSFER_OBJECT_TABLE_VISUAL_ELEMENT);
        } else if (parent instanceof hu.blackbelt.judo.meta.esm.ui.TransferObjectView) {
            return ctx.equivalent(parent, TRANSFER_OBJECT_VIEW_VISUAL_ELEMENT);
        } else if (parent instanceof hu.blackbelt.judo.meta.esm.ui.Group) {
            // GROUP rule transforms Group to Flex
            return ctx.equivalent(parent, GROUP);
        } else if (parent instanceof hu.blackbelt.judo.meta.esm.ui.TabBar) {
            // TAB_BAR transforms to TabController which extends Flex
            hu.blackbelt.judo.meta.ui.VisualElement tabBar = ctx.equivalent(parent, TAB_BAR);
            if (tabBar instanceof hu.blackbelt.judo.meta.ui.Flex) {
                return (hu.blackbelt.judo.meta.ui.Flex) tabBar;
            }
            return null;
        }
        LOG.debug("Unknown container type for uiContainer: {}", parent != null ? parent.getClass().getSimpleName() : "null");
        return null;
    }

    private RelationType mapRelationType(ReferenceTypedElement source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // Use named equivalent based on type - no inline creation
        if (source instanceof hu.blackbelt.judo.meta.esm.accesspoint.Access) {
            return ctx.equivalent(source, ACCESS);
        } else {
            return ctx.equivalent(source, RELATION_TYPE);
        }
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
}
