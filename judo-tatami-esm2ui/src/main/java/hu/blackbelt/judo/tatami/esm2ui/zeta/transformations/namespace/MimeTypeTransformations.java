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

import hu.blackbelt.judo.meta.esm.namespace.MimeType;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.zeta.annotation.TransformRule;
import hu.blackbelt.judo.zeta.annotation.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.MIME_TYPE;

/**
 * Transformation rules for ESM MimeType to UI MimeType.
 *
 * <p>Converts ESM namespace MIME types to UI data MIME types.</p>
 *
 * <p>ETL Source: transformations/ui/modules/namespace/mimeType.etl</p>
 */
@TransformationContext(
    source = MimeType.class,
    target = hu.blackbelt.judo.meta.ui.data.MimeType.class
)
public class MimeTypeTransformations {

    public MimeTypeTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    /**
     * Transform ESM MimeType to UI MimeType.
     *
     * <p>ETL equivalent:</p>
     * <pre>
     * rule MimeType
     *     transform s: ESM!esm::namespace::MimeType
     *     to t: UI!ui::data::MimeType {
     *         t.setId(actorType.name + "/(esm/" + s.getId() + ")/MimeType");
     *         t.type = s.type;
     *         t.subType = s.subType;
     *         actorType.equivalent("Application").mimeTypes.add(t);
     * }
     * </pre>
     */
    @TransformRule(
        name = MIME_TYPE,
        description = "Transform ESM MimeType to UI MimeType"
    )
    public TransformFunction<MimeType, hu.blackbelt.judo.meta.ui.data.MimeType> mimeType() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            hu.blackbelt.judo.meta.ui.data.MimeType target = ctx.createTarget(hu.blackbelt.judo.meta.ui.data.MimeType.class);

            // Set ID
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/MimeType");

            // Set type and subType
            target.setType(source.getType());
            target.setSubType(source.getSubType());

            // Add to application's mime types
            Application application = ctx.equivalent(actorType, Application.class);
            if (application != null) {
                application.getMimeTypes().add(target);
            }

            return target;
        };
    }
}
