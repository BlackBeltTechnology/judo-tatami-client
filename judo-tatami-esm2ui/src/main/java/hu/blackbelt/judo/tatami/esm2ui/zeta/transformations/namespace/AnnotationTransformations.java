package hu.blackbelt.judo.tatami.esm2ui.zeta.transformations.namespace;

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

import hu.blackbelt.judo.meta.esm.namespace.Annotation;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.zeta.annotation.TransformRule;
import hu.blackbelt.judo.zeta.annotation.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.ANNOTATION;

/**
 * Transformation rules for ESM Annotation to UI Annotation.
 *
 * <p>Converts ESM namespace annotations to UI data annotations.</p>
 *
 * <p>ETL Source: transformations/ui/modules/namespace/annotation.etl</p>
 */
@TransformationContext(
    source = Annotation.class,
    target = hu.blackbelt.judo.meta.ui.data.Annotation.class
)
public class AnnotationTransformations {

    public AnnotationTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    /**
     * Transform ESM Annotation to UI Annotation.
     *
     * <p>ETL equivalent:</p>
     * <pre>
     * rule Annotation
     *     transform s: ESM!esm::namespace::Annotation
     *     to t: UI!ui::data::Annotation {
     *         t.setId(actorType.name + "/(esm/" + s.getId() + ")/Annotation");
     *         t.name = s.name;
     *         actorType.equivalent("Application").availableAnnotations.add(t);
     * }
     * </pre>
     */
    @TransformRule(
        name = ANNOTATION,
        description = "Transform ESM Annotation to UI Annotation"
    )
    public TransformFunction<Annotation, hu.blackbelt.judo.meta.ui.data.Annotation> annotation() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            hu.blackbelt.judo.meta.ui.data.Annotation target = ctx.createTarget(hu.blackbelt.judo.meta.ui.data.Annotation.class);

            // Set ID
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/Annotation");

            // Set name
            target.setName(source.getName());

            // Add to application's available annotations
            Application application = ctx.equivalent(actorType, Application.class);
            if (application != null) {
                application.getAvailableAnnotations().add(target);
            }

            return target;
        };
    }
}
