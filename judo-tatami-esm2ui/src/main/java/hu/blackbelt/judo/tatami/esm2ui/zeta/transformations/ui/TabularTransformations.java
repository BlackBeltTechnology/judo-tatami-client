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
import hu.blackbelt.judo.meta.esm.structure.DataFeature;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.DataColumn;
import hu.blackbelt.judo.meta.esm.ui.DataFilter;
import hu.blackbelt.judo.meta.esm.ui.Tabular;
import hu.blackbelt.judo.meta.esm.ui.VisualElement;
import hu.blackbelt.judo.meta.ui.Filter;
import hu.blackbelt.judo.meta.ui.Icon;
import hu.blackbelt.judo.meta.ui.Link;
import hu.blackbelt.judo.meta.ui.Table;
import hu.blackbelt.judo.meta.ui.data.AttributeType;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmDataColumnExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmTabularExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmVisualElementExtensions;
import hu.blackbelt.judo.zeta.annotation.Abstract;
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
 * Transformation rules for ESM Tabular to UI Table/Link.
 *
 * <p>ETL Source: transformations/ui/modules/ui/tabular.etl</p>
 */
@TransformationContext(
    source = Tabular.class,
    target = Table.class
)
public class TabularTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(TabularTransformations.class);

    private static final double APPLICATION_COLUMNS = 12.0;

    public TabularTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Abstract Tabular Table ====================

    @TransformRule(
        name = TABULAR,
        description = "Abstract transformation for ESM Tabular to UI Table"
    )
    @Abstract
    public TransformFunction<Tabular, Table> tabularTable() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Table target = ctx.createTarget(Table.class);

            target.setCol(APPLICATION_COLUMNS);
            target.setLabel(source.getLabel());
            target.setSourceId(IdExtensions.getId(source));
            target.setRow(12.0);

            // Create icon for labeled element
            if (source.getIconName() != null && !source.getIconName().isEmpty()) {
                Icon icon = createIcon(source.getIconName(),
                    actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/Icon", ctx);
                target.setIcon(icon);
            }

            // Add annotations
            source.getAppliedAnnotations().forEach(annotation -> {
                try {
                    hu.blackbelt.judo.meta.ui.data.Annotation uiAnnotation =
                        ctx.equivalent(annotation, hu.blackbelt.judo.meta.ui.data.Annotation.class);
                    if (uiAnnotation != null) {
                        target.getAnnotations().add(uiAnnotation);
                    }
                } catch (Exception e) {
                    LOG.debug("Could not find annotation equivalent for: {}", annotation.getName());
                }
            });

            // Note: rowsPerPage is set in concrete subtype transformations (e.g., TabularReferenceFieldTable)
            // since it's not available on the base Tabular interface

            // Add additional mask attributes
            if (source.getAdditionalMaskFeatures() != null) {
                for (var dataFeatureRef : source.getAdditionalMaskFeatures()) {
                    DataFeature dataFeature = dataFeatureRef.getMember();
                    if (dataFeature != null) {
                        VisualElement root = getRoot(source);
                        TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(root);
                        if (tot != null) {
                            try {
                                ClassType classType = ctx.equivalent(tot, ClassType.class);
                                AttributeType attrType = mapAttributeType(dataFeature, classType, ctx);
                                if (attrType != null) {
                                    target.getAdditionalMaskAttributes().add(attrType);
                                }
                            } catch (Exception e) {
                                LOG.debug("Could not map additional mask attribute: {}", dataFeature.getName());
                            }
                        }
                    }
                }
            }

            // Note: showTotalCount (countRows) is set in concrete subtype transformations
            // since it's not available on the base Tabular interface

            // Set checkbox selection using the extension method
            target.setCheckboxSelection(EsmTabularExtensions.getCheckboxSelection(source));

            LOG.debug("TabularTable: {}", target.getName());
            return target;
        };
    }

    // ==================== Abstract Tabular Link ====================

    @TransformRule(
        name = "TabularLink",
        description = "Abstract transformation for ESM Tabular to UI Link"
    )
    @Abstract
    public TransformFunction<Tabular, Link> tabularLink() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Link target = ctx.createTarget(Link.class);

            target.setCol(APPLICATION_COLUMNS);
            target.setLabel(source.getLabel());
            target.setSourceId(IdExtensions.getId(source));
            target.setRow(12.0);

            // Create icon for labeled element
            if (source.getIconName() != null && !source.getIconName().isEmpty()) {
                Icon icon = createIcon(source.getIconName(),
                    actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularLink/Icon", ctx);
                target.setIcon(icon);
            }

            // Add annotations
            source.getAppliedAnnotations().forEach(annotation -> {
                try {
                    hu.blackbelt.judo.meta.ui.data.Annotation uiAnnotation =
                        ctx.equivalent(annotation, hu.blackbelt.judo.meta.ui.data.Annotation.class);
                    if (uiAnnotation != null) {
                        target.getAnnotations().add(uiAnnotation);
                    }
                } catch (Exception e) {
                    LOG.debug("Could not find annotation equivalent for: {}", annotation.getName());
                }
            });

            // Add additional mask attributes
            if (source.getAdditionalMaskFeatures() != null) {
                for (var dataFeatureRef : source.getAdditionalMaskFeatures()) {
                    DataFeature dataFeature = dataFeatureRef.getMember();
                    if (dataFeature != null) {
                        VisualElement root = getRoot(source);
                        TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(root);
                        if (tot != null) {
                            try {
                                ClassType classType = ctx.equivalent(tot, ClassType.class);
                                AttributeType attrType = mapAttributeType(dataFeature, classType, ctx);
                                if (attrType != null) {
                                    target.getAdditionalMaskAttributes().add(attrType);
                                }
                            } catch (Exception e) {
                                LOG.debug("Could not map additional mask attribute: {}", dataFeature.getName());
                            }
                        }
                    }
                }
            }

            LOG.debug("TabularLink: {}", target.getName());
            return target;
        };
    }

    // ==================== Tabular Filter ====================

    @TransformRule(
        name = "TabularFilter",
        description = "Transform ESM DataFilter to UI Filter"
    )
    @Lazy
    @Greedy
    public TransformFunction<DataFilter, Filter> tabularFilter() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Filter target = ctx.createTarget(Filter.class);

            target.setName(source.getName() + "::Filter");
            target.setLabel(EsmTabularExtensions.getUiLabel(source));
            target.setAlwaysShown(source.isAlwaysShown());
            target.setRange(source.isRange());
            target.setMultiValue(source.isMultiValue());

            target.setCol((double) source.getCol());
            target.setSourceId(IdExtensions.getId(source));
            target.setRow((double) source.getRow());

            // Set attributeType from dataFeature
            if (source.getDataFeature() != null && source.getDataFeature().getMember() != null) {
                DataFeature dataFeature = source.getDataFeature().getMember();
                // Get the parent container's parent (should be the Tabular's ClassType equivalent)
                EObject container = source.eContainer();
                if (container != null) {
                    EObject grandparent = container.eContainer();
                    if (grandparent instanceof VisualElement) {
                        TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType((VisualElement) grandparent);
                        if (tot != null) {
                            try {
                                ClassType classType = ctx.equivalent(tot, ClassType.class);
                                AttributeType attrType = mapAttributeType(dataFeature, classType, ctx);
                                target.setAttributeType(attrType);
                            } catch (Exception e) {
                                LOG.debug("Could not map attributeType for filter: {}", source.getName());
                            }
                        }
                    }
                }
            }

            // Create icon for labeled element
            if (source.getIconName() != null && !source.getIconName().isEmpty()) {
                Icon icon = createIcon(source.getIconName(),
                    actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularFilter/Icon", ctx);
                target.setIcon(icon);
            }

            if (source.getDefaultOperation() != null) {
                target.setDefaultOperation(EsmTabularExtensions.asUiFilterOperationType(source.getDefaultOperation()));
            }

            // Add annotations
            source.getAppliedAnnotations().forEach(annotation -> {
                try {
                    hu.blackbelt.judo.meta.ui.data.Annotation uiAnnotation =
                        ctx.equivalent(annotation, hu.blackbelt.judo.meta.ui.data.Annotation.class);
                    if (uiAnnotation != null) {
                        target.getAnnotations().add(uiAnnotation);
                    }
                } catch (Exception e) {
                    LOG.debug("Could not find annotation equivalent for: {}", annotation.getName());
                }
            });

            LOG.debug("TabularFilter: {}", target.getName());
            return target;
        };
    }

    // ==================== Table Column Filter ====================

    @TransformRule(
        name = "TableColumnFilter",
        description = "Transform ESM DataColumn to UI Filter for column-based filtering"
    )
    @Lazy
    @Greedy
    @Guard(method = "columnFilterGuard")
    public TransformFunction<DataColumn, Filter> tableColumnFilter() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Filter target = ctx.createTarget(Filter.class);

            // ETL: t.name = s.name.anchor("Filter")
            target.setName(source.getName() + "::Filter");
            target.setLabel(EsmDataColumnExtensions.getUiLabel(source));

            // Set attributeType - ETL: t.attributeType = s.dataFeature.getMember().mapAttributeType(s.eContainer.eContainer.equivalent("ClassType"))
            if (source.getDataFeature() != null && source.getDataFeature().getMember() != null) {
                EObject container = source.eContainer();
                if (container != null) {
                    EObject grandparent = container.eContainer();
                    if (grandparent instanceof TransferObjectType) {
                        TransferObjectType tot = (TransferObjectType) grandparent;
                        try {
                            ClassType classType = ctx.equivalent(tot, ClassType.class);
                            AttributeType attrType = mapAttributeType(source.getDataFeature().getMember(), classType, ctx);
                            target.setAttributeType(attrType);
                        } catch (Exception e) {
                            LOG.debug("Could not map attributeType for column filter: {}", source.getName());
                        }
                    }
                }
            }

            LOG.debug("TableColumnFilter: {}", target.getName());
            return target;
        };
    }

    /**
     * Guard for TableColumnFilter rule.
     * ETL guard: not s.eContainer.userDefinedFilters()
     */
    public boolean columnFilterGuard(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof DataColumn)) {
            return false;
        }
        DataColumn source = (DataColumn) eObject;
        EObject container = source.eContainer();
        if (container instanceof Tabular) {
            return !EsmTabularExtensions.userDefinedFilters((Tabular) container);
        }
        return true;
    }

    // ==================== Helper Methods ====================

    /**
     * Create an Icon element.
     */
    private Icon createIcon(String iconName, String id,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Icon icon = ctx.create(Icon.class);
        icon.setIconName(iconName);
        IdExtensions.setId(icon, id);
        return icon;
    }

    /**
     * Get the root visual element.
     */
    private VisualElement getRoot(VisualElement self) {
        EObject current = self;
        while (current.eContainer() instanceof VisualElement) {
            current = current.eContainer();
        }
        if (current instanceof VisualElement) {
            return (VisualElement) current;
        }
        return self;
    }

    /**
     * Map ESM DataFeature to UI AttributeType.
     * Mirrors the mapAttributeType operation from dataFeature.eol.
     */
    private AttributeType mapAttributeType(DataFeature dataFeature, ClassType ownerClass,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (dataFeature == null || ownerClass == null) {
            return null;
        }

        // Try to get existing AttributeType via equivalence
        try {
            AttributeType attrType = ctx.equivalent(dataFeature, AttributeType.class);
            if (attrType != null) {
                return attrType;
            }
        } catch (Exception e) {
            LOG.debug("Could not find AttributeType equivalent for: {}", dataFeature.getName());
        }

        // Find by name in owner class attributes
        String featureName = dataFeature.getName();
        for (AttributeType attr : ownerClass.getAttributes()) {
            if (featureName.equals(attr.getName())) {
                return attr;
            }
        }

        return null;
    }
}
