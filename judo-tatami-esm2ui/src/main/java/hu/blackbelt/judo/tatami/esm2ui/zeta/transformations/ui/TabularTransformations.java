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
                    actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/Icon", target.getName(), ctx);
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
            // ETL: dataFeature.getMember().mapAttributeType(s.getRoot().getTransferObjectType().equivalent("ClassType"))
            // Must use full mapAttributeType with clone logic for cross-ClassType members
            if (source.getAdditionalMaskFeatures() != null) {
                for (var dataFeatureRef : source.getAdditionalMaskFeatures()) {
                    hu.blackbelt.judo.meta.esm.structure.DataMember dataMember = dataFeatureRef.getMember();
                    if (dataMember != null) {
                        VisualElement root = getRoot(source);
                        TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(root);
                        if (tot != null) {
                            try {
                                ClassType classType = ctx.equivalent(tot, CLASS_TYPE);
                                AttributeType attrType = hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.ui.UiVisualElementExtensions
                                        .mapAttributeType(dataMember, classType, ctx);
                                if (attrType != null) {
                                    target.getAdditionalMaskAttributes().add(attrType);
                                }
                            } catch (Exception e) {
                                LOG.debug("Could not map additional mask attribute: {}", dataMember.getName());
                            }
                        }
                    }
                }
            }

            // ETL: t.showTotalCount = s.countRows
            target.setShowTotalCount(source.isCountRows());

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
                    actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularLink/Icon", target.getName(), ctx);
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
            // ETL: dataFeature.getMember().mapAttributeType(s.getRoot().getTransferObjectType().equivalent("ClassType"))
            // Must use full mapAttributeType with clone logic for cross-ClassType members
            if (source.getAdditionalMaskFeatures() != null) {
                for (var dataFeatureRef : source.getAdditionalMaskFeatures()) {
                    hu.blackbelt.judo.meta.esm.structure.DataMember dataMember = dataFeatureRef.getMember();
                    if (dataMember != null) {
                        VisualElement root = getRoot(source);
                        TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType(root);
                        if (tot != null) {
                            try {
                                ClassType classType = ctx.equivalent(tot, CLASS_TYPE);
                                AttributeType attrType = hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.ui.UiVisualElementExtensions
                                        .mapAttributeType(dataMember, classType, ctx);
                                if (attrType != null) {
                                    target.getAdditionalMaskAttributes().add(attrType);
                                }
                            } catch (Exception e) {
                                LOG.debug("Could not map additional mask attribute: {}", dataMember.getName());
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
            // ETL: t.attributeType = s.dataFeature.getMember().mapAttributeType(s.eContainer.eContainer.equivalent("ClassType"))
            if (source.getDataFeature() != null && source.getDataFeature().getMember() != null) {
                DataFeature dataFeature = source.getDataFeature().getMember();
                // Get the parent container's parent: DataFilter → Tabular → TransferObjectType
                EObject container = source.eContainer();
                if (container != null) {
                    EObject grandparent = container.eContainer();
                    ClassType classType = null;
                    if (grandparent instanceof TransferObjectType) {
                        // Direct TransferObjectType grandparent (e.g., TransferObjectTable in TransferObjectType)
                        try {
                            classType = ctx.equivalent((TransferObjectType) grandparent, CLASS_TYPE);
                        } catch (Exception e) {
                            LOG.debug("Could not get ClassType for TransferObjectType grandparent: {}", e.getMessage());
                        }
                    } else if (grandparent instanceof VisualElement) {
                        // VisualElement grandparent (e.g., TabularReferenceField in a view)
                        TransferObjectType tot = EsmVisualElementExtensions.getTransferObjectType((VisualElement) grandparent);
                        if (tot != null) {
                            try {
                                classType = ctx.equivalent(tot, CLASS_TYPE);
                            } catch (Exception e) {
                                LOG.debug("Could not get ClassType for VisualElement grandparent: {}", e.getMessage());
                            }
                        }
                    }
                    if (classType != null) {
                        AttributeType attrType = mapAttributeType(dataFeature, classType, ctx);
                        target.setAttributeType(attrType);
                    }
                }
            }

            // Create icon for labeled element
            // ETL: t.createIconForLabeledElement(s.iconName, ...) which sets icon.iconName and icon.name = self.name.anchor("Icon")
            if (source.getIconName() != null && !source.getIconName().trim().isEmpty()) {
                Icon icon = createIcon(source.getIconName(),
                    actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularFilter/Icon", target.getName(), ctx);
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

    // TableColumnFilter rule moved to ColumnTransformations.java to avoid duplicate rule names

    // ==================== Helper Methods ====================

    /**
     * Create an Icon element.
     */
    private Icon createIcon(String iconName, String id, String ownerName,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Icon icon = ctx.createTarget(Icon.class);
        icon.setIconName(iconName);
        // ETL: icon.name = self.name.anchor("Icon")
        if (ownerName != null) {
            icon.setName(ownerName + "::Icon");
        }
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
     * Used for TabularFilter attributeType and column attributeType.
     * ETL equivalent: dataFeature.eol mapAttributeType() — simple name lookup (no clone).
     */
    private AttributeType mapAttributeType(DataFeature dataFeature, ClassType targetClass,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (dataFeature == null || targetClass == null) {
            return null;
        }

        // ETL: self = dataFeature.getMember()
        hu.blackbelt.judo.meta.esm.structure.DataMember member = dataFeature.getMember();
        if (member == null) {
            return null;
        }

        // ETL: var originalClassType = self.eContainer.equivalent("ClassType")
        ClassType originalClassType = null;
        if (member.eContainer() instanceof TransferObjectType) {
            originalClassType = ctx.equivalent((TransferObjectType) member.eContainer(), CLASS_TYPE);
        }

        String memberName = member.getName();

        // Try targetClass first (covers both same-class and cross-class cases)
        for (AttributeType attr : targetClass.getAttributes()) {
            if (memberName.equals(attr.getName())) {
                return attr;
            }
        }

        // Try originalClassType if different
        if (originalClassType != null && originalClassType != targetClass) {
            for (AttributeType attr : originalClassType.getAttributes()) {
                if (memberName.equals(attr.getName())) {
                    return attr;
                }
            }
        }

        // Fallback: direct equivalent
        try {
            return ctx.equivalent(member, ATTRIBUTE_TYPE);
        } catch (Exception e) {
            LOG.debug("Could not find AttributeType equivalent for: {}", memberName);
        }

        return null;
    }
}
