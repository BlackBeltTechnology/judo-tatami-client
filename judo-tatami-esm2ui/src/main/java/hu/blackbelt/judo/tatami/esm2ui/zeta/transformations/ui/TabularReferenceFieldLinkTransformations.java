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
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField;
import hu.blackbelt.judo.meta.ui.Icon;
import hu.blackbelt.judo.meta.ui.Link;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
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
 * Transformation rules for ESM TabularReferenceField (LINK type) to UI Link.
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

    // ==================== Tabular Reference Field Link Visual Element ====================

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_LINK,
        description = "Transform ESM TabularReferenceField (LINK type) to UI Link"
    )
    @Greedy
    @Extends("TabularLink")
    @Guard(method = "isLinkType")
    public TransformFunction<TabularReferenceField, Link> tabularReferenceFieldLinkVisualElement() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Link target = ctx.createTarget(Link.class);

            // Set visual properties
            target.setName(source.getName());
            target.setLabel(source.getLabel());
            target.setCol(APPLICATION_COLUMNS);

            // Set icon
            Icon icon = ctx.equivalent(source, Icon.class);
            target.setIcon(icon);

            // Add to parent container
            addToContainer(source, target, ctx);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkVisualElement");
            target.setSourceId(IdExtensions.getId(source));

            // Add annotations
            source.getAppliedAnnotations().forEach(annotation -> {
                hu.blackbelt.judo.meta.ui.data.Annotation uiAnnotation =
                    ctx.equivalent(annotation, hu.blackbelt.judo.meta.ui.data.Annotation.class);
                if (uiAnnotation != null) {
                    target.getAnnotations().add(uiAnnotation);
                }
            });

            LOG.debug("TabularReferenceFieldLinkVisualElement: {}", target.getName());
            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean isLinkType(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof TabularReferenceField)) {
            return false;
        }
        TabularReferenceField source = (TabularReferenceField) eObject;
        return EsmTabularReferenceFieldExtensions.isLinkType(source) &&
               EsmTabularReferenceFieldExtensions.isAvailable(source) &&
               EsmVisualElementExtensions.getTransferObjectType(source) != null;
    }

    // ==================== Helper Methods ====================

    private void addToContainer(TabularReferenceField source, Link target,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (source.eContainer() instanceof hu.blackbelt.judo.meta.esm.ui.Container) {
            hu.blackbelt.judo.meta.esm.ui.Container esmContainer =
                (hu.blackbelt.judo.meta.esm.ui.Container) source.eContainer();
            hu.blackbelt.judo.meta.ui.Container uiContainer = ctx.equivalent(esmContainer,
                hu.blackbelt.judo.meta.ui.Container.class);
            if (uiContainer != null) {
                uiContainer.getChildren().add(target);
            }
        }
    }
}
