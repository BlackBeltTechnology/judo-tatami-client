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
import hu.blackbelt.judo.meta.esm.ui.DataFilter;
import hu.blackbelt.judo.meta.esm.ui.Tabular;
import hu.blackbelt.judo.meta.ui.Filter;
import hu.blackbelt.judo.meta.ui.Link;
import hu.blackbelt.judo.meta.ui.Table;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmTabularExtensions;
import hu.blackbelt.judo.zeta.annotation.Abstract;
import hu.blackbelt.judo.zeta.annotation.Greedy;
import hu.blackbelt.judo.zeta.annotation.Lazy;
import hu.blackbelt.judo.zeta.annotation.TransformRule;
import hu.blackbelt.judo.zeta.annotation.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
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

            // Add annotations
            source.getAppliedAnnotations().forEach(annotation -> {
                hu.blackbelt.judo.meta.ui.data.Annotation uiAnnotation =
                    ctx.equivalent(annotation, hu.blackbelt.judo.meta.ui.data.Annotation.class);
                if (uiAnnotation != null) {
                    target.getAnnotations().add(uiAnnotation);
                }
            });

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

            // Add annotations
            source.getAppliedAnnotations().forEach(annotation -> {
                hu.blackbelt.judo.meta.ui.data.Annotation uiAnnotation =
                    ctx.equivalent(annotation, hu.blackbelt.judo.meta.ui.data.Annotation.class);
                if (uiAnnotation != null) {
                    target.getAnnotations().add(uiAnnotation);
                }
            });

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

            if (source.getDefaultOperation() != null) {
                target.setDefaultOperation(EsmTabularExtensions.asUiFilterOperationType(source.getDefaultOperation()));
            }

            // Add annotations
            source.getAppliedAnnotations().forEach(annotation -> {
                hu.blackbelt.judo.meta.ui.data.Annotation uiAnnotation =
                    ctx.equivalent(annotation, hu.blackbelt.judo.meta.ui.data.Annotation.class);
                if (uiAnnotation != null) {
                    target.getAnnotations().add(uiAnnotation);
                }
            });

            LOG.debug("TabularFilter: {}", target.getName());
            return target;
        };
    }
}
