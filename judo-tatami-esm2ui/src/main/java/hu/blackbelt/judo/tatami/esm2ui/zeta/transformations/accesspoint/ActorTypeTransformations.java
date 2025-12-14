package hu.blackbelt.judo.tatami.esm2ui.zeta.transformations.accesspoint;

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
import hu.blackbelt.judo.meta.esm.ui.MenuOrientation;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmActorTypeExtensions;
import hu.blackbelt.judo.meta.ui.Authentication;
import hu.blackbelt.judo.meta.ui.MenuLayout;
import hu.blackbelt.judo.meta.ui.NavigationController;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.meta.ui.PageContainerType;
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.meta.ui.Theme;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.zeta.annotation.Guard;
import hu.blackbelt.judo.zeta.annotation.TransformRule;
import hu.blackbelt.judo.zeta.annotation.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
import org.eclipse.emf.ecore.EObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.*;

/**
 * Transformation rules for ESM ActorType to UI Application, Theme, Actor, etc.
 *
 * <p>ETL Source: transformations/ui/modules/accesspoint/actorType.etl</p>
 */
@TransformationContext(
    source = ActorType.class,
    target = Application.class
)
public class ActorTypeTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(ActorTypeTransformations.class);

    public ActorTypeTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Application ====================

    @TransformRule(
        name = APPLICATION,
        description = "Transform ESM ActorType to UI Application"
    )
    @Guard(method = "isCurrentActor")
    public TransformFunction<ActorType, Application> application() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            Application target = ctx.createTarget(Application.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/Application");
            
            LOG.debug("Application: {}", source.getName());

            // Set version from model
            // target.setVersion(getModelVersion(source));

            target.setName(fqName(source));
            // target.setModelName(getModelName(source));
            
            // Set navigation controller
            NavigationController navController = ctx.equivalent(source, NavigationController.class);
            target.setNavigationController(navController);

            // Set actor
            ClassType actor = ctx.equivalent(source, ClassType.class);
            target.setActor(actor);
            if (actor != null) {
                target.getDataElements().add(actor);
            }

            // Set optional properties
            if (source.getDefaultLanguage() != null) {
                target.setDefaultLanguage(source.getDefaultLanguage());
            }
            if (source.getApplicationLogo() != null) {
                target.setLogo(source.getApplicationLogo());
            }
            if (source.getApplicationIcon() != null) {
                target.setIcon(source.getApplicationIcon());
            }
            if (source.getApplicationTitle() != null) {
                target.setTitle(source.getApplicationTitle());
            }
            if (source.getApplicationBackgroundImage() != null) {
                target.setBackgroundImage(source.getApplicationBackgroundImage());
            }

            // Set principal
            if (source.getPrincipal() != null) {
                ClassType principalType = ctx.equivalent(source.getPrincipal(), ClassType.class);
                target.setPrincipal(principalType);
            }

            // Set guest access
            target.setSupportGuestAccess(source.isSupportGuestAccess());

            // Set menu layout
            if (source.getMenuOrientation() != null) {
                target.setDefaultMenuLayout(convertMenuLayout(source.getMenuOrientation()));
            }

            // Set theme
            Theme theme = ctx.equivalent(source, Theme.class);
            target.setTheme(theme);

            return target;
        };
    }

    // ==================== Theme ====================

    @TransformRule(
        name = THEME,
        description = "Transform ESM ActorType to UI Theme"
    )
    @Guard(method = "isCurrentActor")
    public TransformFunction<ActorType, Theme> theme() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            Theme target = ctx.createTarget(Theme.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/Theme");

            if (source.getTextPrimaryColor() != null) {
                target.setTextPrimaryColor(source.getTextPrimaryColor());
            }
            if (source.getTextSecondaryColor() != null) {
                target.setTextSecondaryColor(source.getTextSecondaryColor());
            }
            if (source.getPrimaryColor() != null) {
                target.setPrimaryColor(source.getPrimaryColor());
            }
            if (source.getSubtitleColor() != null) {
                target.setSubtitleColor(source.getSubtitleColor());
            }
            if (source.getSecondaryColor() != null) {
                target.setSecondaryColor(source.getSecondaryColor());
            }
            if (source.getBackgroundColor() != null) {
                target.setBackgroundColor(source.getBackgroundColor());
            }
            if (source.getPaperBackgroundColor() != null) {
                target.setPaperBackgroundColor(source.getPaperBackgroundColor());
            }

            return target;
        };
    }

    // ==================== Actor (ClassType) ====================

    @TransformRule(
        name = ACTOR,
        description = "Transform ESM ActorType to UI Actor ClassType"
    )
    @Guard(method = "isCurrentActor")
    public TransformFunction<ActorType, ClassType> actor() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            ClassType target = ctx.createTarget(ClassType.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/Actor");
            target.setName(fqName(source));
            target.setSimpleName(source.getName());
            setPackageNameTokens(target, source);
            target.setIsActor(true);

            // Add annotations
            source.getAppliedAnnotations().forEach(annotation -> {
                hu.blackbelt.judo.meta.ui.data.Annotation uiAnnotation = 
                    ctx.equivalent(annotation, hu.blackbelt.judo.meta.ui.data.Annotation.class);
                if (uiAnnotation != null) {
                    target.getAnnotations().add(uiAnnotation);
                }
            });

            LOG.debug("Create class type (Actor): {}", target.getName());
            return target;
        };
    }

    // ==================== Authentication ====================

    @TransformRule(
        name = AUTHENTICATION,
        description = "Transform ESM ActorType to UI Authentication"
    )
    @Guard(method = "hasAuthentication")
    public TransformFunction<ActorType, Authentication> authentication() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            Authentication target = ctx.createTarget(Authentication.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/Authentication");
            target.setRealm(source.getRealm());

            // Add to application
            Application application = ctx.equivalent(actorType, Application.class);
            if (application != null) {
                application.setAuthentication(target);
            }

            LOG.debug("Create authentication: {}", target.getRealm());
            return target;
        };
    }

    // ==================== Empty Dashboard Page ====================

    @TransformRule(
        name = EMPTY_DASHBOARD_PAGE_DEFINITION,
        description = "Transform ESM ActorType to empty dashboard page"
    )
    @Guard(method = "needsEmptyDashboard")
    public TransformFunction<ActorType, PageDefinition> emptyDashboardPageDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            PageDefinition target = ctx.createTarget(PageDefinition.class);

            Application application = ctx.equivalent(actorType, Application.class);
            if (application != null) {
                application.getPages().add(target);
            }

            target.setName(fqName(source) + "::DashboardPage");
            
            PageContainer container = ctx.equivalent(source, PageContainer.class);
            target.setContainer(container);
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/EmptyDashboardPageDefinition");
            target.setDashboard(true);
            
            ClassType actorClassType = ctx.equivalent(source, ClassType.class);
            target.setDataElement(actorClassType);

            // Add annotations
            source.getAppliedAnnotations().forEach(annotation -> {
                hu.blackbelt.judo.meta.ui.data.Annotation uiAnnotation = 
                    ctx.equivalent(annotation, hu.blackbelt.judo.meta.ui.data.Annotation.class);
                if (uiAnnotation != null) {
                    target.getAnnotations().add(uiAnnotation);
                }
            });

            LOG.debug("EmptyDashboardPageDefinition [{}]", target.getName());
            return target;
        };
    }

    // ==================== Empty Dashboard Page Container ====================

    @TransformRule(
        name = EMPTY_DASHBOARD_PAGE_CONTAINER,
        description = "Transform ESM ActorType to empty dashboard page container"
    )
    @Guard(method = "needsEmptyDashboard")
    public TransformFunction<ActorType, PageContainer> emptyDashboardPageContainer() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            PageContainer target = ctx.createTarget(PageContainer.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/EmptyDashboardPageContainer");
            target.setName(fqName(source) + "::Dashboard");
            target.setLabel("Dashboard");
            target.setType(PageContainerType.TABLE);

            Application application = ctx.equivalent(actorType, Application.class);
            if (application != null) {
                application.getPageContainers().add(target);
            }

            ClassType actorClassType = ctx.equivalent(source, ClassType.class);
            target.setDataElement(actorClassType);

            LOG.debug("EmptyDashboardPageContainer: {}", target.getName());
            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean isCurrentActor(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof ActorType)) {
            return false;
        }
        ActorType source = (ActorType) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        return source.equals(actorType);
    }

    public boolean hasAuthentication(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof ActorType)) {
            return false;
        }
        ActorType source = (ActorType) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        return source.equals(actorType) && source.getPrincipal() != null;
    }

    public boolean needsEmptyDashboard(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof ActorType)) {
            return false;
        }
        ActorType source = (ActorType) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        return source.equals(actorType) && !hasDashboard(source);
    }

    // ==================== Helper Methods ====================

    private boolean hasDashboard(ActorType actor) {
        // Check if actor has a dashboard defined (via annotation on accesses)
        return EsmActorTypeExtensions.hasDashboard(actor);
    }

    private String fqName(NamespaceElement element) {
        StringBuilder fqName = new StringBuilder(element.getName());
        EObject container = element.eContainer();
        while (container instanceof Package) {
            fqName.insert(0, ((Package) container).getName() + "::");
            container = container.eContainer();
        }
        return fqName.toString();
    }

    private void setPackageNameTokens(ClassType target, ActorType source) {
        List<String> tokens = new ArrayList<>();
        EObject container = source.eContainer();
        while (container instanceof Package) {
            tokens.add(0, ((Package) container).getName());
            container = container.eContainer();
        }
        target.getPackageNameTokens().addAll(tokens);
    }

    private MenuLayout convertMenuLayout(MenuOrientation orientation) {
        if (orientation == null) {
            return MenuLayout.HORIZONTAL;
        }
        switch (orientation) {
            case VERTICAL:
                return MenuLayout.VERTICAL;
            case HORIZONTAL:
            default:
                return MenuLayout.HORIZONTAL;
        }
    }
}
