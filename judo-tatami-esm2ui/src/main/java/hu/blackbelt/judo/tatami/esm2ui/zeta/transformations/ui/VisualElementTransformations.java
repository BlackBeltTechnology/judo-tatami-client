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
import hu.blackbelt.judo.meta.esm.ui.VisualElement;
import hu.blackbelt.judo.meta.ui.ActionDefinition;
import hu.blackbelt.judo.meta.ui.Icon;
import hu.blackbelt.judo.meta.ui.UiFactory;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmVisualElementExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.ui.UiActionDefinitionExtensions;
import hu.blackbelt.judo.zeta.annotation.Abstract;
import hu.blackbelt.judo.zeta.annotation.Greedy;
import hu.blackbelt.judo.zeta.annotation.Guard;
import hu.blackbelt.judo.zeta.annotation.Lazy;
import hu.blackbelt.judo.zeta.annotation.TransformRule;
import hu.blackbelt.judo.zeta.annotation.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.*;

/**
 * Transformation rules for ESM VisualElement to UI VisualElement.
 *
 * <p>ETL Source: transformations/ui/modules/ui/visualElement.etl</p>
 */
@TransformationContext(
    source = VisualElement.class,
    target = hu.blackbelt.judo.meta.ui.VisualElement.class
)
public class VisualElementTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(VisualElementTransformations.class);

    public VisualElementTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Abstract Visual Element Action Definition ====================

    @TransformRule(
        name = ABSTRACT_VISUAL_ELEMENT_ACTION_DEFINITION,
        description = "Abstract transformation for VisualElement to ActionDefinition"
    )
    @Abstract
    public TransformFunction<VisualElement, ActionDefinition> abstractVisualElementActionDefinition() {
        return (source, ctx) -> {
            ActionDefinition target = ctx.createTarget(ActionDefinition.class);

            // Use extension methods for proper fqName and action name anchor
            target.setName(EsmVisualElementExtensions.fqName(source) + "::" + UiActionDefinitionExtensions.resolveActionNameAnchor(target, null));
            target.setSourceId(IdExtensions.getId(source));

            LOG.debug("AbstractVisualElementActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Visual Element Wrapper Icon ====================

    @TransformRule(
        name = VISUAL_ELEMENT_WRAPPER_ICON,
        description = "Transform ESM VisualElement to UI Icon (wrapper)"
    )
    @Greedy
    @Lazy
    @Guard(method = "hasIcon")
    public TransformFunction<VisualElement, Icon> visualElementWrapperIcon() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Icon target = ctx.createTarget(Icon.class);

            target.setIconName(source.getIconName());
            target.setName(source.getName() + "::Icon");
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/VisualElementIcon");

            LOG.debug("VisualElementWrapperIcon: {}", target.getName());
            return target;
        };
    }

    // ==================== Visual Element Icon ====================

    @TransformRule(
        name = VISUAL_ELEMENT_ICON,
        description = "Transform ESM VisualElement to UI Icon"
    )
    @Greedy
    @Lazy
    @Guard(method = "hasIcon")
    public TransformFunction<VisualElement, Icon> visualElementIcon() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Icon target = ctx.createTarget(Icon.class);

            target.setIconName(source.getIconName());
            target.setName(source.getName() + "::Icon");
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/VisualElementIcon");

            LOG.debug("VisualElementIcon: {}", target.getName());
            return target;
        };
    }

    // ==================== Visual Element Label ====================

    @TransformRule(
        name = VISUAL_ELEMENT_LABEL,
        description = "Transform ESM VisualElement to UI Icon for label"
    )
    @Greedy
    @Lazy
    @Guard(method = "hasIcon")
    public TransformFunction<VisualElement, Icon> visualElementLabel() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Icon target = ctx.createTarget(Icon.class);

            target.setIconName(source.getIconName());
            target.setName(source.getName() + "::Icon");
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/VisualElementIcon");

            LOG.debug("VisualElementLabel: {}", target.getName());
            return target;
        };
    }

    // ==================== Abstract Visual Element ====================

    @TransformRule(
        name = ABSTRACT_VISUAL_ELEMENT,
        description = "Abstract base transformation for VisualElement"
    )
    @Abstract
    public TransformFunction<VisualElement, hu.blackbelt.judo.meta.ui.VisualElement> abstractVisualElement() {
        return (source, ctx) -> {
            hu.blackbelt.judo.meta.ui.VisualElement target =
                ctx.createTarget(hu.blackbelt.judo.meta.ui.VisualElement.class);

            // Create icon inline if source has iconName
            if (source.getIconName() != null && !source.getIconName().isEmpty()) {
                ActorType actorType = ctx.getAttribute("actorType");
                Icon icon = UiFactory.eINSTANCE.createIcon();
                IdExtensions.setId(icon, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/VisualElementIcon");
                icon.setIconName(source.getIconName());
                icon.setName(source.getName() + "::Icon");
                target.setIcon(icon);
            }

            // Set label if present (hasLabel check)
            if (EsmVisualElementExtensions.hasLabel(source)) {
                target.setLabel(source.getLabel());
            }

            // Set name
            target.setName(source.getName());

            // Add annotations (appliedAnnotations from ESM VisualElement)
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

            LOG.debug("AbstractVisualElement: {}", target.getName());
            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean hasIcon(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof VisualElement)) {
            return false;
        }
        // Exclude MenuItem and its subtypes (MenuItemAccess, MenuItemGroup, MenuItemOperation)
        // as they have their own specialized transformations that handle icons differently
        if (eObject instanceof hu.blackbelt.judo.meta.esm.ui.MenuItem) {
            return false;
        }
        VisualElement source = (VisualElement) eObject;
        return EsmVisualElementExtensions.hasIcon(source);
    }
}
