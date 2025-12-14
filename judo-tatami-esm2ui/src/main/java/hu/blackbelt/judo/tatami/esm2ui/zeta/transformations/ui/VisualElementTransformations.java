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
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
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
            
            target.setName(fqName(source) + "::" + resolveActionNameAnchor(target, null));
            target.setSourceId(IdExtensions.getId(source));
            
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
            
            // Set icon
            Icon icon = ctx.equivalent(source, Icon.class);
            target.setIcon(icon);
            
            // Set label if present
            if (hasLabel(source)) {
                target.setLabel(source.getLabel());
            }
            
            // Set name
            target.setName(source.getName());
            
            // Add annotations
            source.getAppliedAnnotations().forEach(annotation -> {
                hu.blackbelt.judo.meta.ui.data.Annotation uiAnnotation = 
                    ctx.equivalent(annotation, hu.blackbelt.judo.meta.ui.data.Annotation.class);
                if (uiAnnotation != null) {
                    target.getAnnotations().add(uiAnnotation);
                }
            });
            
            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean hasIcon(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof VisualElement)) {
            return false;
        }
        VisualElement source = (VisualElement) eObject;
        return source.getIconName() != null && !source.getIconName().isEmpty();
    }

    // ==================== Helper Methods ====================

    private boolean hasLabel(VisualElement element) {
        return element.getLabel() != null && !element.getLabel().isEmpty();
    }

    private String fqName(VisualElement element) {
        // Build fully qualified name
        StringBuilder fqName = new StringBuilder(element.getName());
        // Add parent containers if needed
        return fqName.toString();
    }

    private String resolveActionNameAnchor(ActionDefinition target, String suffix) {
        // Generate action name anchor
        return suffix != null ? suffix : "Action";
    }
}
