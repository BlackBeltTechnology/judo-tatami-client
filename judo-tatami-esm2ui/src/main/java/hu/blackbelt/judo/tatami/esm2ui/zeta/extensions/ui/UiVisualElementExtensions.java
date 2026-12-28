package hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.ui;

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

import hu.blackbelt.judo.meta.ui.Fit;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.meta.ui.Stretch;
import hu.blackbelt.judo.meta.ui.VisualElement;
import hu.blackbelt.judo.zeta.annotation.ExtensionMethod;
import org.eclipse.emf.ecore.EObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

/**
 * Extension methods for UI VisualElement elements.
 * Equivalent to operations/ui/visualElement.eol
 */
@ExtensionMethod(VisualElement.class)
public class UiVisualElementExtensions {

    private static final Logger LOG = LoggerFactory.getLogger(UiVisualElementExtensions.class);

    public UiVisualElementExtensions() {
        // Required by Zeta framework
    }

    /**
     * Set visual properties from an ESM component.
     *
     * @param self the visual element
     * @param component the source ESM component
     * @param positionMap map for tracking element positions
     */
    public static void setVisualProperties(
            VisualElement self,
            hu.blackbelt.judo.meta.esm.ui.Component component,
            Map<Object, Integer> positionMap) {

        self.setName(component.getName());
        self.setLabel(component.getLabel());

        // Track position
        Integer pos = positionMap.get(component);
        if (pos != null) {
            positionMap.put(self, pos);
        } else {
            positionMap.put(self, 0);
        }

        self.setCol(component.getCol());
        self.setRow(component.getRow());

        // Map fit enum
        if (component.getFit() == hu.blackbelt.judo.meta.esm.ui.Fit.LOOSE) {
            self.setFit(Fit.LOOSE);
        } else if (component.getFit() == hu.blackbelt.judo.meta.esm.ui.Fit.TIGHT) {
            self.setFit(Fit.TIGHT);
        }

        setAppearanceProperties(self, component);

        // enabledBy, hiddenBy, requiredBy, minValueBy, maxValueBy
        // require transformation context - call setConditionalProperties separately
    }

    /**
     * Set subTheme, customImplementation, onBlur, stretch and isInCard from an ESM component. Rules that set name, label
     * and layout themselves have to call this together with {@link #setConditionalProperties}: the two cover the rest of
     * the ETL {@code setVisualProperties}.
     *
     * @param self the UI visual element
     * @param component the source ESM component
     */
    public static void setAppearanceProperties(
            VisualElement self,
            hu.blackbelt.judo.meta.esm.ui.Component component) {

        if (component.getSubTheme() != null) {
            self.setSubTheme(component.getSubTheme());
        }

        // ETL: if (component.customImplementation.isDefined()) self.customImplementation = component.customImplementation
        // isDefined() on EBoolean is always true (primitives are never null), so always set value
        self.setCustomImplementation(component.isCustomImplementation());

        // onBlur is on Widget (subclass of Component)
        if (component instanceof hu.blackbelt.judo.meta.esm.ui.Widget) {
            hu.blackbelt.judo.meta.esm.ui.Widget widget = (hu.blackbelt.judo.meta.esm.ui.Widget) component;
            if (widget.isOnBlur()) {
                self.setOnBlur(true);
            }
        }

        // Map stretch enum — match ETL's visualElement.eol lines 28-36
        // ETL: unset stretch returns default NONE (first enum literal, value=0), matching the NONE case
        if (component.getStretch() == hu.blackbelt.judo.meta.esm.ui.Stretch.NONE) {
            self.setStretch(Stretch.NONE);
        } else if (component.getStretch() == hu.blackbelt.judo.meta.esm.ui.Stretch.HORIZONTAL) {
            self.setStretch(Stretch.HORIZONTAL);
        } else if (component.getStretch() == hu.blackbelt.judo.meta.esm.ui.Stretch.VERTICAL) {
            self.setStretch(Stretch.VERTICAL);
        } else {
            self.setStretch(Stretch.BOTH);
        }

        self.setIsInCard(isInCard(component));
    }

    /**
     * Set conditional visibility/validation properties (enabledBy, hiddenBy, requiredBy, minValueBy, maxValueBy)
     * from an ESM component. These require transformation context to resolve equivalent ClassType mappings.
     *
     * ETL equivalent: visualElement.eol lines 40-58
     *
     * @param self the UI visual element
     * @param component the source ESM component
     * @param ctx the transformation context
     */
    public static void setConditionalProperties(
            VisualElement self,
            hu.blackbelt.judo.meta.esm.ui.Component component,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {

        // ETL: if (component.enabledBy.isDefined() and not component.enabledBy.isQuery)
        //      self.enabledBy = component.enabledBy.getMember().mapAttributeType(component.enabledBy.eContainer.equivalent("ClassType"))
        if (component.getEnabledBy() != null && !component.getEnabledBy().isIsQuery()) {
            hu.blackbelt.judo.meta.ui.data.AttributeType attr = mapAttributeType(component.getEnabledBy(), ctx);
            if (attr != null) {
                self.setEnabledBy(attr);
            }
        }

        // ETL: if (component.hiddenBy.isDefined() and not component.hiddenBy.isQuery)
        //      self.hiddenBy = component.hiddenBy.getMember().mapAttributeType(component.hiddenBy.eContainer.equivalent("ClassType"))
        if (component.getHiddenBy() != null && !component.getHiddenBy().isIsQuery()) {
            hu.blackbelt.judo.meta.ui.data.AttributeType attr = mapAttributeType(component.getHiddenBy(), ctx);
            if (attr != null) {
                self.setHiddenBy(attr);
            }
        }

        // Properties specific to Widget (subtype of Component)
        if (component instanceof hu.blackbelt.judo.meta.esm.ui.Widget) {
            hu.blackbelt.judo.meta.esm.ui.Widget widget = (hu.blackbelt.judo.meta.esm.ui.Widget) component;

            // ETL: if (component.requiredBy.isDefined() and not component.requiredBy.isQuery)
            //      self.requiredBy = component.requiredBy.getMember().mapAttributeType(component.requiredBy.eContainer.equivalent("ClassType"))
            if (widget.getRequiredBy() != null && !widget.getRequiredBy().isIsQuery()) {
                hu.blackbelt.judo.meta.ui.data.AttributeType attr = mapAttributeType(widget.getRequiredBy(), ctx);
                if (attr != null) {
                    self.setRequiredBy(attr);
                }
            }

            // minValueBy and maxValueBy are on InputValueConstraint (UI side)
            if (self instanceof hu.blackbelt.judo.meta.ui.InputValueConstraint) {
                hu.blackbelt.judo.meta.ui.InputValueConstraint constraint = (hu.blackbelt.judo.meta.ui.InputValueConstraint) self;

                // ETL: if (component.minValueBy.isDefined() and not component.minValueBy.isQuery)
                if (widget.getMinValueBy() != null && !widget.getMinValueBy().isIsQuery()) {
                    hu.blackbelt.judo.meta.ui.data.AttributeType attr = mapAttributeType(widget.getMinValueBy(), ctx);
                    if (attr != null) {
                        constraint.setMinValueBy(attr);
                    }
                }

                // ETL: if (component.maxValueBy.isDefined() and not component.maxValueBy.isQuery)
                if (widget.getMaxValueBy() != null && !widget.getMaxValueBy().isIsQuery()) {
                    hu.blackbelt.judo.meta.ui.data.AttributeType attr = mapAttributeType(widget.getMaxValueBy(), ctx);
                    if (attr != null) {
                        constraint.setMaxValueBy(attr);
                    }
                }
            }
        }
    }

    /**
     * Map an ESM DataMember to a UI AttributeType with an explicit target ClassType.
     * ETL equivalent: dataFeature.getMember().mapAttributeType(targetClassType)
     *
     * @param member the ESM DataMember (from DataFeature.getMember())
     * @param targetClassType the target ClassType to look up/clone into
     * @param ctx the transformation context
     * @return the AttributeType, or null if not found
     */
    public static hu.blackbelt.judo.meta.ui.data.AttributeType mapAttributeType(
            hu.blackbelt.judo.meta.esm.structure.DataMember member,
            hu.blackbelt.judo.meta.ui.data.ClassType targetClassType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {

        if (member == null) {
            return null;
        }

        org.eclipse.emf.ecore.EObject memberContainer = member.eContainer();
        hu.blackbelt.judo.meta.ui.data.ClassType originalClassType = null;
        try {
            if (memberContainer != null) {
                originalClassType = ctx.equivalent(memberContainer, hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.CLASS_TYPE);
            }
        } catch (Exception e) {
            // ClassType rule may not exist for this container
        }

        String memberName = member.getName();
        hu.blackbelt.judo.meta.ui.data.AttributeType attribute = null;

        if (targetClassType == null || originalClassType == targetClassType) {
            hu.blackbelt.judo.meta.ui.data.ClassType lookupClass = originalClassType;
            if (lookupClass != null) {
                attribute = lookupClass.getAttributes().stream()
                        .filter(a -> memberName.equals(a.getName()))
                        .findFirst()
                        .orElse(null);
            }
            if (attribute == null) {
                try {
                    attribute = ctx.equivalent(member, hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.ATTRIBUTE_TYPE);
                } catch (Exception e) {
                    // Ignore
                }
            }
        } else {
            // Different ClassTypes: need to clone
            attribute = targetClassType.getAttributes().stream()
                    .filter(a -> memberName.equals(a.getName()))
                    .findFirst()
                    .orElse(null);
            if (attribute == null && originalClassType != null) {
                String targetClassId = hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions.getTargetId(ctx, targetClassType);
                try {
                    attribute = ctx.equivalentDiscriminated(member,
                            hu.blackbelt.judo.meta.ui.data.AttributeType.class,
                            hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.CLONE_ATTRIBUTE_TYPE,
                            targetClassId);
                    if (attribute != null) {
                        hu.blackbelt.judo.meta.ui.data.AttributeType origAttr = originalClassType.getAttributes().stream()
                                .filter(a -> memberName.equals(a.getName()))
                                .findFirst()
                                .orElse(null);
                        if (origAttr != null) {
                            attribute.setOriginalAttributeType(origAttr);
                        }
                        targetClassType.getAttributes().add(attribute);
                    }
                } catch (Exception e) {
                    // Ignore
                }
            }
            // Final fallback
            if (attribute == null && originalClassType != null) {
                attribute = originalClassType.getAttributes().stream()
                        .filter(a -> memberName.equals(a.getName()))
                        .findFirst()
                        .orElse(null);
                if (attribute == null) {
                    try {
                        attribute = ctx.equivalent(member, hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.ATTRIBUTE_TYPE);
                    } catch (Exception e) {
                        // Ignore
                    }
                }
            }
        }

        return attribute;
    }

    /**
     * Map an ESM DataFeature to a UI AttributeType for conditional properties (enabledBy/hiddenBy/etc).
     * ETL equivalent: dataFeature.eol mapAttributeType operation.
     *
     * ETL call pattern: component.hiddenBy.getMember().mapAttributeType(component.hiddenBy.eContainer.equivalent("ClassType"))
     * - self = component.hiddenBy.getMember() (DataMember)
     * - self.eContainer = TransferObjectType owning the DataMember = originalClassType
     * - targetClassType = ClassType of component.hiddenBy.eContainer (the DataFeature's container)
     *
     * When originalClassType != targetClassType (member inherited from different type),
     * clone via equivalentDiscriminated("CloneAttributeType", ...).
     */
    private static hu.blackbelt.judo.meta.ui.data.AttributeType mapAttributeType(
            hu.blackbelt.judo.meta.esm.structure.DataFeature dataFeature,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {

        hu.blackbelt.judo.meta.esm.structure.DataMember member = dataFeature.getMember();
        if (member == null) {
            return null;
        }

        // Delegate to the full mapAttributeType with the DataFeature's container ClassType as target
        org.eclipse.emf.ecore.EObject featureContainer = dataFeature.eContainer();
        hu.blackbelt.judo.meta.ui.data.ClassType targetClassType = null;
        try {
            if (featureContainer != null) {
                targetClassType = ctx.equivalent(featureContainer, hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.CLASS_TYPE);
            }
        } catch (Exception e) {
            // ClassType rule may not exist for this container
        }

        return mapAttributeType(member, targetClassType, ctx);
    }

    /**
     * Get the page container for a visual element.
     * Traverses up the container hierarchy.
     *
     * @param self the visual element
     * @return the page container or null
     */
    public static PageContainer getPageContainer(VisualElement self) {
        if (self instanceof PageContainer) {
            return (PageContainer) self;
        } else if (self.eContainer() != null && self.eContainer() instanceof VisualElement) {
            return getPageContainer((VisualElement) self.eContainer());
        }
        return null;
    }

    /**
     * Check if component is in a card.
     *
     * @param component the component
     * @return true if in card
     */
    private static boolean isInCard(hu.blackbelt.judo.meta.esm.ui.Component component) {
        // Component extends FormElement extends VisualElement, so use the ESM isInCard logic
        return hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmVisualElementExtensions.isInCard(component);
    }

    /**
     * Get the UI container equivalent for an ESM VisualElement.
     * Mirrors the uiContainer() operation from visualElement.eol.
     *
     * <p>ETL dispatch:
     * <ul>
     *   <li>TransferObjectForm → equivalent("TransferObjectFormVisualElement") → Flex</li>
     *   <li>TransferObjectTable → equivalent("TransferObjectTableVisualElement") → Flex</li>
     *   <li>TransferObjectView → equivalent("TransferObjectViewVisualElement") → Flex</li>
     *   <li>Group → equivalent("GroupVisualElement") → Flex</li>
     *   <li>TabBar → equivalent("TabBarVisualElement") → TabController/Flex</li>
     *   <li>ActionGroup → equivalent("ButtonGroupVisualElement") → ButtonGroup</li>
     * </ul>
     *
     * @param source the ESM VisualElement container
     * @param ctx the transformation context
     * @return the UI VisualElement equivalent, or null if not found
     */
    public static hu.blackbelt.judo.meta.ui.VisualElement getUiContainer(
            hu.blackbelt.judo.meta.esm.ui.VisualElement source,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (source instanceof hu.blackbelt.judo.meta.esm.ui.TransferObjectForm) {
            return ctx.equivalent(source, hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.TRANSFER_OBJECT_FORM_VISUAL_ELEMENT);
        } else if (source instanceof hu.blackbelt.judo.meta.esm.ui.TransferObjectTable) {
            return ctx.equivalent(source, hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.TRANSFER_OBJECT_TABLE_VISUAL_ELEMENT);
        } else if (source instanceof hu.blackbelt.judo.meta.esm.ui.TransferObjectView) {
            return ctx.equivalent(source, hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.TRANSFER_OBJECT_VIEW_VISUAL_ELEMENT);
        } else if (source instanceof hu.blackbelt.judo.meta.esm.ui.Group) {
            return ctx.equivalent(source, hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.GROUP);
        } else if (source instanceof hu.blackbelt.judo.meta.esm.ui.TabBar) {
            return ctx.equivalent(source, hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.TAB_BAR);
        } else if (source instanceof hu.blackbelt.judo.meta.esm.ui.ActionGroup) {
            return ctx.equivalent(source, hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.BUTTON_GROUP);
        }
        return null;
    }
}
