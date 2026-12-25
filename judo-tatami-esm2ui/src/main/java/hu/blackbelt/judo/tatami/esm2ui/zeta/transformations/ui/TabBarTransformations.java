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
import hu.blackbelt.judo.meta.esm.ui.TabBar;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;
import hu.blackbelt.judo.meta.ui.Flex;
import hu.blackbelt.judo.meta.ui.Icon;
import hu.blackbelt.judo.meta.ui.TabController;
import hu.blackbelt.judo.meta.ui.TabOrientation;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmVisualElementExtensions;
import hu.blackbelt.judo.zeta.annotation.Greedy;
import hu.blackbelt.judo.zeta.annotation.Guard;
import hu.blackbelt.judo.zeta.annotation.TransformRule;
import hu.blackbelt.judo.zeta.annotation.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.*;

/**
 * Transformation rules for ESM TabBar to UI TabController.
 *
 * <p>ETL Source: transformations/ui/modules/ui/tabBar.etl</p>
 */
@TransformationContext(
    source = TabBar.class,
    target = TabController.class
)
public class TabBarTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(TabBarTransformations.class);

    public TabBarTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== TabBar Visual Element ====================

    @TransformRule(
        name = TAB_BAR,
        description = "Transform ESM TabBar to UI TabController"
    )
    @Greedy
    @Guard(method = "isGenerated")
    public TransformFunction<TabBar, TabController> tabBarVisualElement() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            TabController target = ctx.createTarget(TabController.class, source, TAB_BAR);

            // Set visual properties
            target.setName(source.getName());
            if (source.getLabel() != null) {
                target.setLabel(source.getLabel());
            }
            target.setCol(source.getCol());
            target.setRow(source.getRow());

            // Set icon
            Icon icon = ctx.equivalent(source, VISUAL_ELEMENT_ICON);
            target.setIcon(icon);

            // Set fit - ETL: setVisualProperties sets fit if LOOSE or TIGHT
            if (source.getFit() != null) {
                if (source.getFit() == hu.blackbelt.judo.meta.esm.ui.Fit.LOOSE) {
                    target.setFit(hu.blackbelt.judo.meta.ui.Fit.LOOSE);
                } else if (source.getFit() == hu.blackbelt.judo.meta.esm.ui.Fit.TIGHT) {
                    target.setFit(hu.blackbelt.judo.meta.ui.Fit.TIGHT);
                }
            }

            // Set isInCard - ETL: t.isInCard = s.isInCard() (from setVisualProperties)
            target.setIsInCard(EsmVisualElementExtensions.isInCard(source));

            // Set conditional properties (enabledBy, hiddenBy) - ETL: t.setVisualProperties(s)
            hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.ui.UiVisualElementExtensions.setConditionalProperties(
                    target, source, ctx);

            // Set orientation
            if (source.getOrientation() != null) {
                if (source.getOrientation() == hu.blackbelt.judo.meta.esm.ui.TabOrientation.VERTICAL) {
                    target.setOrientation(TabOrientation.VERTICAL);
                } else {
                    target.setOrientation(TabOrientation.HORIZONTAL);
                }
            }

            // Add to parent container
            addToContainer(source, target, ctx);

            LOG.debug("TabBarVisualElement: {}", target.getName());
            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean isGenerated(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof TabBar)) {
            return false;
        }
        TabBar source = (TabBar) eObject;
        return EsmVisualElementExtensions.getTransferObjectType(source) != null;
    }

    // ==================== Helper Methods ====================

    /**
     * Add TabBar to its parent UI container.
     * ETL: s.eContainer.uiContainer().children.add(t)
     */
    private void addToContainer(TabBar source, TabController target,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        org.eclipse.emf.ecore.EObject parent = source.eContainer();
        if (parent instanceof hu.blackbelt.judo.meta.esm.ui.VisualElement) {
            hu.blackbelt.judo.meta.ui.VisualElement uiContainer =
                hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.ui.UiVisualElementExtensions.getUiContainer(
                    (hu.blackbelt.judo.meta.esm.ui.VisualElement) parent, ctx);
            if (uiContainer instanceof hu.blackbelt.judo.meta.ui.Container) {
                ((hu.blackbelt.judo.meta.ui.Container) uiContainer).getChildren().add(target);
            }
        }
    }
}
