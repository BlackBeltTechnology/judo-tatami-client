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
import hu.blackbelt.judo.meta.esm.structure.ReferenceTypedElement;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.DataColumn;
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField;
import hu.blackbelt.judo.meta.ui.AutocompleteAddActionDefinition;
import hu.blackbelt.judo.meta.ui.AutocompleteRangeActionDefinition;
import hu.blackbelt.judo.meta.ui.Button;
import hu.blackbelt.judo.meta.ui.ButtonGroup;
import hu.blackbelt.judo.meta.ui.Column;
import hu.blackbelt.judo.meta.ui.ExportActionDefinition;
import hu.blackbelt.judo.meta.ui.FilterActionDefinition;
import hu.blackbelt.judo.meta.ui.Icon;
import hu.blackbelt.judo.meta.ui.InlineCreateRowActionDefinition;
import hu.blackbelt.judo.meta.ui.OpenPageActionDefinition;
import hu.blackbelt.judo.meta.ui.RefreshActionDefinition;
import hu.blackbelt.judo.meta.ui.Table;
import hu.blackbelt.judo.meta.ui.TableRepresentation;
import hu.blackbelt.judo.meta.ui.data.AttributeType;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.MemberType;
import hu.blackbelt.judo.meta.ui.data.RelationKind;
import hu.blackbelt.judo.meta.ui.data.RelationType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmDataColumnExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmReferenceTypedElementExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmTabularReferenceFieldExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmVisualElementExtensions;
import hu.blackbelt.judo.zeta.annotation.Extends;
import hu.blackbelt.judo.zeta.annotation.Greedy;
import hu.blackbelt.judo.zeta.annotation.Guard;
import hu.blackbelt.judo.zeta.annotation.TransformRule;
import hu.blackbelt.judo.zeta.annotation.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.*;

/**
 * Transformation rules for ESM TabularReferenceField (TABLE type) to UI Table.
 *
 * <p>ETL Source: transformations/ui/modules/ui/tabularReferenceFieldTable.etl</p>
 */
@TransformationContext(
    source = TabularReferenceField.class,
    target = Table.class
)
public class TabularReferenceFieldTableTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(TabularReferenceFieldTableTransformations.class);

    private static final double APPLICATION_COLUMNS = 12.0;

    public TabularReferenceFieldTableTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Tabular Reference Field Table Visual Element ====================

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_TABLE,
        description = "Transform ESM TabularReferenceField (TABLE type) to UI Table"
    )
    @Greedy
    @Extends(TABULAR)
    @Guard(method = "isTableType")
    public TransformFunction<TabularReferenceField, Table> tabularReferenceFieldTableVisualElement() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Table target = ctx.createTarget(Table.class);

            // Set visual properties
            target.setName(source.getName());
            target.setLabel(source.getLabel());
            target.setCol(APPLICATION_COLUMNS);
            target.setRow(12.0);

            // Set icon
            Icon icon = ctx.equivalent(source, Icon.class);
            target.setIcon(icon);

            // Add to parent container
            addToContainer(source, target, ctx);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldTableVisualElement");
            target.setSourceId(IdExtensions.getId(source));

            // Set rows per page if defined
            if (source.getRowsPerPage() != null) {
                target.setRowsPerPage(source.getRowsPerPage());
            }

            // Set small table flag
            if (source.isSmallTable()) {
                target.setIsSmallTable(true);
            }

            // Set inline editable and representation component
            target.setIsInlineEditable(source.isIsInlineEditable());
            target.setRepresentationComponent(EsmVisualElementExtensions.getTableRepresentation(source));

            // Set selector rows per page
            if (source.getSelectorRowsPerPage() != null) {
                target.setSelectorRowsPerPage(source.getSelectorRowsPerPage());
            }

            // Set action column width
            if (source.getActionColumnWidth() != null) {
                target.setActionColumnWidth(source.getActionColumnWidth());
            }

            // Set crud operations displayed
            if (source.getCrudOperationsDisplayed() != null) {
                target.setCrudOperationsDisplayed(source.getCrudOperationsDisplayed());
            }

            // Set transfer operations displayed
            if (source.getTransferOperationsDisplayed() != null) {
                target.setTransferOperationsDisplayed(source.getTransferOperationsDisplayed());
            }

            // Set checkbox selection
            target.setCheckboxSelection(EsmVisualElementExtensions.getCheckboxSelection(source));

            // Add columns from source - create inline to avoid ctx.equivalent returning wrong type
            for (hu.blackbelt.judo.meta.esm.ui.Column esmColumn : source.getColumns()) {
                // Only process DataColumns and skip query components
                if (esmColumn instanceof DataColumn) {
                    DataColumn dataColumn = (DataColumn) esmColumn;
                    if (EsmDataColumnExtensions.isQueryComponent(dataColumn)) {
                        continue;
                    }
                    Column uiColumn = createColumn(dataColumn, actorType, ctx);
                    if (uiColumn != null) {
                        target.getColumns().add(uiColumn);
                    }
                }
            }

            // Add annotations
            source.getAppliedAnnotations().forEach(annotation -> {
                hu.blackbelt.judo.meta.ui.data.Annotation uiAnnotation =
                    ctx.equivalent(annotation, hu.blackbelt.judo.meta.ui.data.Annotation.class);
                if (uiAnnotation != null) {
                    target.getAnnotations().add(uiAnnotation);
                }
            });

            // Get relation feature and member
            var relationFeature = source.getRelationFeature();
            ReferenceTypedElement relation = relationFeature != null ? relationFeature.getMember() : null;
            EsmUtils esmUtils = ctx.getAttribute("esmUtils");

            // Create and set dataElement (RelationType)
            if (relation != null) {
                RelationType dataElement = createRelationType(source, relation, actorType, esmUtils, ctx);
                target.setDataElement(dataElement);
                target.setRelationName(relation.getName());
            }

            // Set showTotalCount if countRows is defined
            if (source.isCountRows()) {
                target.setShowTotalCount(true);
            }

            // Set autocomplete action definitions if representation is TAG
            if (TableRepresentation.TAG.equals(target.getRepresentationComponent())) {
                target.setAutocompleteRangeActionDefinition(createAutocompleteRangeActionDefinition(source, relation, actorType, ctx));
                target.setAutocompleteAddActionDefinition(createAutocompleteAddActionDefinition(source, relation, actorType, ctx));
            }

            // Create button groups
            target.setTableActionButtonGroup(createTableActionButtonGroup(source, relation, actorType, esmUtils, ctx));
            target.setRowActionButtonGroup(createRowActionButtonGroup(source, relation, actorType, ctx));

            // Add additional mask attributes from mask features
            if (source.getAdditionalMaskFeatures() != null) {
                for (var maskFeature : source.getAdditionalMaskFeatures()) {
                    if (maskFeature.getMember() != null) {
                        AttributeType attrType = ctx.equivalent(maskFeature.getMember(), AttributeType.class);
                        if (attrType != null) {
                            target.getAdditionalMaskAttributes().add(attrType);
                        }
                    }
                }
            }

            // Set disabled flag based on dataElement properties
            if (target.getDataElement() != null) {
                RelationType relType = (RelationType) target.getDataElement();
                boolean disabled = !(relType.getMemberType() == MemberType.STORED
                        && relType.getRelationKind() == RelationKind.AGGREGATION);
                target.setDisabled(disabled);
            }

            LOG.debug("TabularReferenceFieldTableVisualElement: {}", target.getName());
            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean isTableType(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof TabularReferenceField)) {
            return false;
        }
        TabularReferenceField source = (TabularReferenceField) eObject;
        return EsmTabularReferenceFieldExtensions.isTableType(source) &&
               EsmTabularReferenceFieldExtensions.isAvailable(source) &&
               EsmVisualElementExtensions.getTransferObjectType(source) != null;
    }

    // ==================== Helper Methods ====================

    private void addToContainer(TabularReferenceField source, Table target,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        org.eclipse.emf.ecore.EObject parent = source.eContainer();

        // For TransferObjectView/TransferObjectForm, we need to add to the Flex child of PageContainer
        // not to the PageContainer itself (matching ETL uiContainer() behavior)
        if (parent instanceof hu.blackbelt.judo.meta.esm.ui.TransferObjectView ||
            parent instanceof hu.blackbelt.judo.meta.esm.ui.TransferObjectForm) {
            // First try to get from viewContainerMap (set by AccessViewTransformations)
            @SuppressWarnings("unchecked")
            java.util.Map<Object, hu.blackbelt.judo.meta.ui.PageContainer> viewContainerMap =
                ctx.getAttribute("viewContainerMap");
            hu.blackbelt.judo.meta.ui.PageContainer pageContainer = null;
            if (viewContainerMap != null) {
                pageContainer = viewContainerMap.get(parent);
            }
            // Fallback to ctx.equivalent if not in map
            if (pageContainer == null) {
                try {
                    pageContainer = ctx.equivalent(parent, hu.blackbelt.judo.meta.ui.PageContainer.class);
                } catch (ClassCastException e) {
                    // ctx.equivalent may return wrong type, ignore
                }
            }
            if (pageContainer != null && !pageContainer.getChildren().isEmpty()) {
                // First child should be the Flex visual element
                hu.blackbelt.judo.meta.ui.VisualElement firstChild = pageContainer.getChildren().get(0);
                if (firstChild instanceof hu.blackbelt.judo.meta.ui.Flex) {
                    hu.blackbelt.judo.meta.ui.Flex flex = (hu.blackbelt.judo.meta.ui.Flex) firstChild;
                    flex.getChildren().add(target);
                    return;
                }
            }
        }

        // For other containers (Group, etc.), add directly to the equivalent container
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

    private Column createColumn(DataColumn source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Column target = ctx.createTarget(Column.class);

        IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TableColumn");
        target.setName(source.getName());
        target.setCol(2.0);
        target.setRow(1.0);
        target.setFormat("%s");
        target.setLabel(EsmDataColumnExtensions.getUiLabel(source));

        if (source.isCustomImplementation()) {
            target.setCustomImplementation(true);
        }

        if (source.getSort() != null) {
            target.setSort(EsmDataColumnExtensions.getUiSort(source));
        }

        if (source.getSortPrecedence() != null) {
            target.setSortPrecedence(source.getSortPrecedence());
        }

        if (source.getWidth() != null) {
            target.setWidth(source.getWidth());
        }

        // FormatValue defaults to true if not specified
        target.setFormatValue(source.isFormatValue());

        LOG.debug("TableColumn: {}", target.getName());
        return target;
    }

    private RelationType createRelationType(TabularReferenceField source, ReferenceTypedElement relation,
            ActorType actorType, EsmUtils esmUtils,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        RelationType relationType = ctx.createTarget(RelationType.class);
        IdExtensions.setId(relationType, actorType.getName() + "/(esm/" + IdExtensions.getId(relation) + ")/TabularRelationType");
        relationType.setName(relation.getName());
        relationType.setIsCollection(relation.getUpper() == -1);
        relationType.setIsAccess(false);

        // Set target class type
        if (relation.getTarget() instanceof TransferObjectType) {
            TransferObjectType tot = (TransferObjectType) relation.getTarget();
            ClassType classType = ctx.equivalent(tot, ClassType.class);
            relationType.setTarget(classType);
        }

        // Add EXPORT behaviour if export is supported (isExportable is derived from this)
        if (esmUtils != null && EsmReferenceTypedElementExtensions.isExportSupported(relation, esmUtils)) {
            relationType.getBehaviours().add(hu.blackbelt.judo.meta.ui.data.RelationBehaviourType.EXPORT);
        }

        LOG.debug("TabularRelationType: {}", relationType.getName());
        return relationType;
    }

    private AutocompleteRangeActionDefinition createAutocompleteRangeActionDefinition(TabularReferenceField source,
            ReferenceTypedElement relation, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        AutocompleteRangeActionDefinition target = ctx.createTarget(AutocompleteRangeActionDefinition.class);
        IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableAutocompleteRangeActionDefinition");
        target.setName(EsmVisualElementExtensions.fqName(source) + "::Autocomplete");
        target.setIsContainedRelationAction(true);
        if (relation != null && relation.getTarget() instanceof TransferObjectType) {
            TransferObjectType tot = (TransferObjectType) relation.getTarget();
            ClassType classType = ctx.equivalent(tot, ClassType.class);
            target.setTargetType(classType);
        }
        LOG.debug("TabularReferenceTableAutocompleteRangeActionDefinition: {}", target.getName());
        return target;
    }

    private AutocompleteAddActionDefinition createAutocompleteAddActionDefinition(TabularReferenceField source,
            ReferenceTypedElement relation, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        AutocompleteAddActionDefinition target = ctx.createTarget(AutocompleteAddActionDefinition.class);
        IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableAutocompleteAddActionDefinition");
        target.setName(EsmVisualElementExtensions.fqName(source) + "::AutocompleteAdd");
        target.setIsContainedRelationAction(true);
        if (relation != null && relation.getTarget() instanceof TransferObjectType) {
            TransferObjectType tot = (TransferObjectType) relation.getTarget();
            ClassType classType = ctx.equivalent(tot, ClassType.class);
            target.setTargetType(classType);
        }
        LOG.debug("TabularReferenceTableAutocompleteAddActionDefinition: {}", target.getName());
        return target;
    }

    private ButtonGroup createTableActionButtonGroup(TabularReferenceField source, ReferenceTypedElement relation,
            ActorType actorType, EsmUtils esmUtils,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        ButtonGroup buttonGroup = ctx.createTarget(ButtonGroup.class);
        IdExtensions.setId(buttonGroup, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableButtonGroup");
        buttonGroup.setName(EsmVisualElementExtensions.fqName(source) + "::PageActions");
        buttonGroup.setLabel("Actions");

        // Add filter button (always)
        buttonGroup.getButtons().add(createFilterButton(source, actorType, ctx));

        // Add refresh button if supported
        if (relation != null && EsmReferenceTypedElementExtensions.isRefreshSupported(relation)) {
            buttonGroup.getButtons().add(createRefreshButton(source, actorType, ctx));
        }

        // Add export button if supported
        if (relation != null && esmUtils != null && EsmReferenceTypedElementExtensions.isExportSupported(relation, esmUtils)) {
            buttonGroup.getButtons().add(createExportButton(source, actorType, ctx));
        }

        // Add create/inline create button if supported
        if (relation != null && relation.getTarget() instanceof TransferObjectType) {
            TransferObjectType tot = (TransferObjectType) relation.getTarget();
            boolean isCreateSupported = esmUtils != null && EsmReferenceTypedElementExtensions.isCreateSupported(relation, esmUtils);
            boolean isInlineCreateSupported = EsmReferenceTypedElementExtensions.isInlineTransientRelation(relation);
            if (tot.getForm() != null && (isCreateSupported || isInlineCreateSupported)) {
                if (source.isIsInlineEditable()) {
                    buttonGroup.getButtons().add(createInlineCreateButton(source, relation, actorType, ctx));
                } else {
                    buttonGroup.getButtons().add(createCreateButton(source, actorType, ctx));
                }
            }
        }

        LOG.debug("TabularReferenceTableButtonGroup: {}", buttonGroup.getName());
        return buttonGroup;
    }

    private ButtonGroup createRowActionButtonGroup(TabularReferenceField source, ReferenceTypedElement relation,
            ActorType actorType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        ButtonGroup buttonGroup = ctx.createTarget(ButtonGroup.class);
        IdExtensions.setId(buttonGroup, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRowButtonGroup");
        buttonGroup.setName(EsmVisualElementExtensions.fqName(source) + "::RowActions");
        buttonGroup.setLabel("Actions");

        // Add view button (always)
        buttonGroup.getButtons().add(createRowViewButton(source, relation, actorType, ctx));

        LOG.debug("TabularReferenceTableRowButtonGroup: {}", buttonGroup.getName());
        return buttonGroup;
    }

    private Button createFilterButton(TabularReferenceField source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Button button = ctx.createTarget(Button.class);
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableFilterButton");
        button.setName(EsmVisualElementExtensions.fqName(source) + "::Filter");
        button.setLabel("Set Filters");
        button.setButtonStyle("text");

        Icon icon = ctx.createTarget(Icon.class);
        IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableFilterButtonIcon");
        icon.setIconName("filter");
        icon.setName(source.getName() + "_Icon");
        button.setIcon(icon);

        FilterActionDefinition actionDef = ctx.createTarget(FilterActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableFilterActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Filter");
        actionDef.setIsContainedRelationAction(true);
        button.setActionDefinition(actionDef);

        LOG.debug("TabularReferenceTableFilterButton: {}", button.getName());
        return button;
    }

    private Button createRefreshButton(TabularReferenceField source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Button button = ctx.createTarget(Button.class);
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRefreshButton");
        button.setName(EsmVisualElementExtensions.fqName(source) + "::Refresh");
        button.setLabel("Refresh");
        button.setButtonStyle("text");

        Icon icon = ctx.createTarget(Icon.class);
        IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRefreshButtonIcon");
        icon.setIconName("refresh");
        icon.setName(source.getName() + "_Icon");
        button.setIcon(icon);

        RefreshActionDefinition actionDef = ctx.createTarget(RefreshActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRefreshActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Refresh");
        actionDef.setIsContainedRelationAction(true);
        button.setActionDefinition(actionDef);

        LOG.debug("TabularReferenceTableRefreshButton: {}", button.getName());
        return button;
    }

    private Button createExportButton(TabularReferenceField source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Button button = ctx.createTarget(Button.class);
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableExportButton");
        button.setName(EsmVisualElementExtensions.fqName(source) + "::Export");
        button.setLabel("Export");
        button.setButtonStyle("text");

        Icon icon = ctx.createTarget(Icon.class);
        IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableExportButtonIcon");
        icon.setIconName("file-export-outline");
        icon.setName(source.getName() + "_Icon");
        button.setIcon(icon);

        ExportActionDefinition actionDef = ctx.createTarget(ExportActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableExportActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Export");
        actionDef.setIsContainedRelationAction(true);
        button.setActionDefinition(actionDef);

        LOG.debug("TabularReferenceTableExportButton: {}", button.getName());
        return button;
    }

    private Button createCreateButton(TabularReferenceField source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Button button = ctx.createTarget(Button.class);
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableCreateButton");
        button.setName(EsmVisualElementExtensions.fqName(source) + "::Create");
        button.setLabel("Create");
        button.setButtonStyle("text");

        Icon icon = ctx.createTarget(Icon.class);
        IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableCreateButtonIcon");
        icon.setIconName("note-add");
        icon.setName(source.getName() + "_Icon");
        button.setIcon(icon);

        // Create action definition for open create form
        hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition actionDef =
            ctx.createTarget(hu.blackbelt.judo.meta.ui.OpenCreateFormActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableCreateOpenActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Create::Open");
        actionDef.setIsContainedRelationAction(true);
        button.setActionDefinition(actionDef);

        LOG.debug("TabularReferenceTableCreateButton: {}", button.getName());
        return button;
    }

    private Button createInlineCreateButton(TabularReferenceField source, ReferenceTypedElement relation,
            ActorType actorType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Button button = ctx.createTarget(Button.class);
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableInlineCreateButton");
        button.setName(EsmVisualElementExtensions.fqName(source) + "::InlineCreate");
        button.setLabel("Create");
        button.setButtonStyle("text");

        Icon icon = ctx.createTarget(Icon.class);
        IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableInlineCreateButtonIcon");
        icon.setIconName("note-add");
        icon.setName(source.getName() + "_Icon");
        button.setIcon(icon);

        InlineCreateRowActionDefinition actionDef = ctx.createTarget(InlineCreateRowActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableInlineCreateRowActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::Inline::Create::Row");
        actionDef.setIsContainedRelationAction(true);
        if (relation != null && relation.getTarget() instanceof TransferObjectType) {
            TransferObjectType tot = (TransferObjectType) relation.getTarget();
            ClassType classType = ctx.equivalent(tot, ClassType.class);
            actionDef.setTargetType(classType);
        }
        button.setActionDefinition(actionDef);

        LOG.debug("TabularReferenceTableInlineCreateButton: {}", button.getName());
        return button;
    }

    private Button createRowViewButton(TabularReferenceField source, ReferenceTypedElement relation,
            ActorType actorType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Button button = ctx.createTarget(Button.class);
        IdExtensions.setId(button, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRowViewButton");
        button.setName(EsmVisualElementExtensions.fqName(source) + "::View");
        button.setLabel("View");
        button.setButtonStyle("contained");

        Icon icon = ctx.createTarget(Icon.class);
        IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRowViewButtonIcon");
        icon.setIconName("visibility");
        icon.setName(source.getName() + "_Icon");
        button.setIcon(icon);

        OpenPageActionDefinition actionDef = ctx.createTarget(OpenPageActionDefinition.class);
        IdExtensions.setId(actionDef, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceTableRowViewActionDefinition");
        actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::View");
        actionDef.setIsContainedRelationAction(true);
        if (relation != null && relation.getTarget() instanceof TransferObjectType) {
            TransferObjectType tot = (TransferObjectType) relation.getTarget();
            ClassType classType = ctx.equivalent(tot, ClassType.class);
            actionDef.setTargetType(classType);
        }
        button.setActionDefinition(actionDef);

        LOG.debug("TabularReferenceTableRowViewButton: {}", button.getName());
        return button;
    }
}
