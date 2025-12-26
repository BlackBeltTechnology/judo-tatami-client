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
import hu.blackbelt.judo.meta.ui.PageContainer;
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

            TabController target = ctx.createTarget(TabController.class);

            // Set visual properties
            target.setName(source.getName());
            if (source.getLabel() != null) {
                target.setLabel(source.getLabel());
            }
            target.setCol(source.getCol());
            target.setRow(source.getRow());

            // Set icon
            Icon icon = ctx.equivalent(source, Icon.class);
            target.setIcon(icon);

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

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TabBarVisualElement");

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

    private void addToContainer(TabBar source, TabController target,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // Handle TransferObjectView parent specially - the Flex is created inline as a child of PageContainer
        if (source.eContainer() instanceof TransferObjectView) {
            TransferObjectView view = (TransferObjectView) source.eContainer();
            // Look up the PageContainer from the viewContainerMap in context
            @SuppressWarnings("unchecked")
            java.util.Map<Object, PageContainer> viewContainerMap = ctx.getAttribute("viewContainerMap");
            PageContainer pageContainer = viewContainerMap != null ? viewContainerMap.get(view) : null;
            if (pageContainer != null && !pageContainer.getChildren().isEmpty()) {
                // The first child of the PageContainer is the Flex for the view
                hu.blackbelt.judo.meta.ui.VisualElement firstChild = pageContainer.getChildren().get(0);
                if (firstChild instanceof Flex) {
                    ((Flex) firstChild).getChildren().add(target);
                }
            }
            return;
        }

        if (source.eContainer() instanceof hu.blackbelt.judo.meta.esm.ui.Container) {
            hu.blackbelt.judo.meta.esm.ui.Container esmContainer =
                (hu.blackbelt.judo.meta.esm.ui.Container) source.eContainer();
            // Get the Flex equivalent (most containers are transformed to Flex)
            hu.blackbelt.judo.meta.ui.VisualElement uiElement = ctx.equivalent(esmContainer,
                hu.blackbelt.judo.meta.ui.VisualElement.class);
            if (uiElement instanceof hu.blackbelt.judo.meta.ui.Container) {
                ((hu.blackbelt.judo.meta.ui.Container) uiElement).getChildren().add(target);
            }
        }
    }
}
