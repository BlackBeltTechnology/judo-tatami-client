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
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmVisualElementExtensions;
import hu.blackbelt.judo.zeta.annotation.Greedy;
import hu.blackbelt.judo.zeta.annotation.Lazy;
import hu.blackbelt.judo.zeta.annotation.TransformRule;
import hu.blackbelt.judo.zeta.annotation.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.*;

/**
 * Transformation rules for ESM TabularReferenceField (LINK type) set selector.
 *
 * <p>ETL Source: transformations/ui/modules/ui/tabularReferenceFieldLinkSetSelector.etl</p>
 */
@TransformationContext(
    source = TabularReferenceField.class,
    target = PageDefinition.class
)
public class TabularReferenceFieldLinkSetSelectorTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(TabularReferenceFieldLinkSetSelectorTransformations.class);

    public TabularReferenceFieldLinkSetSelectorTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Link Set Selector Page Definition ====================

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_LINK_SET_SELECTOR,
        description = "Transform ESM TabularReferenceField (LINK) to UI PageDefinition for set selector"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, PageDefinition> linkSetSelectorPageDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            PageDefinition target = ctx.createTarget(PageDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabularReferenceFieldLinkSetSelectorPageDefinition");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::LinkSetSelectorPage");

            LOG.debug("LinkSetSelectorPageDefinition: {}", target.getName());
            return target;
        };
    }
}
