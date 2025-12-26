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
import hu.blackbelt.judo.zeta.annotation.Greedy;
import hu.blackbelt.judo.zeta.annotation.Guard;
import hu.blackbelt.judo.zeta.annotation.Lazy;
import hu.blackbelt.judo.zeta.annotation.Primary;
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
    @Primary
    @Lazy
    @Greedy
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
            target.setModelName(getModelName(source));

            // Set navigation controller
            NavigationController navController = ctx.equivalent(source, NavigationController.class);
            target.setNavigationController(navController);

            // Set actor - use getOrCreate pattern for lazy creation
            ClassType actor = ctx.equivalent(source, ClassType.class);
            if (actor == null) {
                // Actor transformation hasn't run yet, create it now
                actor = createActor(source, actorType, ctx);
            }
            target.setActor(actor);
            if (actor != null) {
                target.getDataElements().add(actor);
                // Note: annotations are added to availableAnnotations by AnnotationTransformations.annotation()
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

            // Set principal - use equivalent() which will trigger lazy ClassType rule
            if (source.getPrincipal() != null) {
                LOG.debug("Principal found: {}", source.getPrincipal().getName());
                ClassType principalType = ctx.equivalent(source.getPrincipal(), ClassType.class);
                // Always ensure principal is in dataElements
                if (principalType != null && !target.getDataElements().contains(principalType)) {
                    target.getDataElements().add(principalType);
                }
                target.setPrincipal(principalType);
            }

            // Set guest access
            target.setSupportGuestAccess(source.isSupportGuestAccess());

            // Set menu layout
            if (source.getMenuOrientation() != null) {
                target.setDefaultMenuLayout(convertMenuLayout(source.getMenuOrientation()));
            }

            // Set theme - always create a new Theme for this Application
            // Theme is a containment reference, so each Application must have its own Theme instance
            Theme theme = ctx.createTarget(Theme.class);
            IdExtensions.setId(theme, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/Theme");
            if (source.getTextPrimaryColor() != null) theme.setTextPrimaryColor(source.getTextPrimaryColor());
            if (source.getTextSecondaryColor() != null) theme.setTextSecondaryColor(source.getTextSecondaryColor());
            if (source.getPrimaryColor() != null) theme.setPrimaryColor(source.getPrimaryColor());
            if (source.getSubtitleColor() != null) theme.setSubtitleColor(source.getSubtitleColor());
            if (source.getSecondaryColor() != null) theme.setSecondaryColor(source.getSecondaryColor());
            if (source.getBackgroundColor() != null) theme.setBackgroundColor(source.getBackgroundColor());
            if (source.getPaperBackgroundColor() != null) theme.setPaperBackgroundColor(source.getPaperBackgroundColor());
            target.setTheme(theme);

            // Set navigation controller
            NavigationController navigationController = ctx.equivalent(source, NavigationController.class);
            if (navigationController == null) {
                // NavigationController transformation hasn't run yet, create it now
                navigationController = createNavigationController(source, actorType, ctx);
            }
            target.setNavigationController(navigationController);

            // Note: ClassTypes add themselves to Application.dataElements when transformed
            // This is done by ClassTransformations.classType() rule, similar to ETL behavior

            // Note: Annotations are added to availableAnnotations by AnnotationTransformations.annotation()
            // which runs as a greedy rule for all ESM annotations. We don't add them here to avoid duplicates.

            return target;
        };
    }

    // ==================== Theme ====================

    @TransformRule(
        name = THEME,
        description = "Transform ESM ActorType to UI Theme",
        targetTypes = Theme.class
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
        description = "Transform ESM ActorType to UI Actor ClassType",
        targetTypes = ClassType.class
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

            // Add annotations - create inline if not available
            source.getAppliedAnnotations().forEach(annotation -> {
                hu.blackbelt.judo.meta.ui.data.Annotation uiAnnotation =
                    ctx.equivalent(annotation, hu.blackbelt.judo.meta.ui.data.Annotation.class);
                if (uiAnnotation == null) {
                    uiAnnotation = createAnnotation(annotation, actorType, ctx);
                }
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
        description = "Transform ESM ActorType to UI Authentication",
        targetTypes = Authentication.class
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
        description = "Transform ESM ActorType to empty dashboard page",
        targetTypes = PageDefinition.class
    )
    @Guard(method = "needsEmptyDashboard")
    public TransformFunction<ActorType, PageDefinition> emptyDashboardPageDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            // Get or create actor ClassType - required for dataElement
            ClassType actorClassType = ctx.equivalent(source, ClassType.class);
            if (actorClassType == null) {
                actorClassType = createActor(source, actorType, ctx);
            }
            if (actorClassType == null) {
                LOG.debug("Skipping EmptyDashboardPageDefinition for {} - could not create actor ClassType",
                    source.getName());
                return null;
            }

            PageDefinition target = ctx.createTarget(PageDefinition.class);

            // Set dataElement (required, verified above)
            target.setDataElement(actorClassType);

            Application application = ctx.equivalent(actorType, Application.class);
            if (application != null) {
                application.getPages().add(target);
            }

            target.setName(fqName(source) + "::DashboardPage");

            // Get or create container
            PageContainer container = ctx.equivalent(source, PageContainer.class);
            if (container == null) {
                // Container transformation hasn't run yet, create it now
                container = createEmptyDashboardPageContainer(source, actorType, ctx);
            }
            target.setContainer(container);
            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/EmptyDashboardPageDefinition");
            target.setDashboard(true);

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
        description = "Transform ESM ActorType to empty dashboard page container",
        targetTypes = PageContainer.class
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
            return MenuLayout.VERTICAL;  // Default is VERTICAL when not specified
        }
        switch (orientation) {
            case HORIZONTAL:
                return MenuLayout.HORIZONTAL;
            case VERTICAL:
            default:
                return MenuLayout.VERTICAL;
        }
    }

    private String getModelName(ActorType source) {
        hu.blackbelt.judo.meta.esm.namespace.Model model = getModel(source);
        return model != null ? model.getName() : "Model";
    }

    /**
     * Get the Model containing the given ActorType by navigating up the containment hierarchy.
     */
    private hu.blackbelt.judo.meta.esm.namespace.Model getModel(ActorType source) {
        EObject container = source.eContainer();
        while (container != null) {
            if (container instanceof hu.blackbelt.judo.meta.esm.namespace.Model) {
                return (hu.blackbelt.judo.meta.esm.namespace.Model) container;
            }
            container = container.eContainer();
        }
        return null;
    }

    /**
     * Create ClassType (Actor) inline when equivalent is not available.
     * This is used when Application rule runs before Actor rule.
     */
    private ClassType createActor(ActorType source, ActorType actorType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        ClassType target = ctx.createTarget(ClassType.class);

        IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/Actor");
        target.setName(fqName(source));
        target.setSimpleName(source.getName());
        setPackageNameTokens(target, source);
        target.setIsActor(true);

        // Add annotations - create inline if not available
        source.getAppliedAnnotations().forEach(annotation -> {
            hu.blackbelt.judo.meta.ui.data.Annotation uiAnnotation =
                ctx.equivalent(annotation, hu.blackbelt.judo.meta.ui.data.Annotation.class);
            if (uiAnnotation == null) {
                uiAnnotation = createAnnotation(annotation, actorType, ctx);
            }
            if (uiAnnotation != null) {
                target.getAnnotations().add(uiAnnotation);
            }
        });

        LOG.debug("Create class type (Actor): {}", target.getName());
        return target;
    }

    /**
     * Create Theme inline when equivalent is not available.
     * This is used when Application rule runs before Theme rule.
     */
    private Theme createTheme(ActorType source, ActorType actorType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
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
    }

    /**
     * Create PageContainer (EmptyDashboardPageContainer) inline when equivalent is not available.
     * This is used when EmptyDashboardPageDefinition rule runs before EmptyDashboardPageContainer rule.
     */
    private PageContainer createEmptyDashboardPageContainer(ActorType source, ActorType actorType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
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

        LOG.debug("Created EmptyDashboardPageContainer inline: {}", target.getName());
        return target;
    }

    /**
     * Create Annotation inline when equivalent is not available.
     * This is used when Actor/Application rules run before Annotation rules.
     */
    private hu.blackbelt.judo.meta.ui.data.Annotation createAnnotation(
            hu.blackbelt.judo.meta.esm.namespace.Annotation source,
            ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {

        hu.blackbelt.judo.meta.ui.data.Annotation target = ctx.createTarget(hu.blackbelt.judo.meta.ui.data.Annotation.class);

        IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/Annotation");
        target.setName(source.getName());

        // Note: Do NOT add to availableAnnotations here - the caller (application() rule)
        // handles adding with duplicate check. AnnotationTransformations.annotation() also
        // adds annotations, so adding here would cause duplicates.

        LOG.debug("Created Annotation inline: {}", target.getName());
        return target;
    }

    /**
     * Create ClassType inline when equivalent is not available.
     * This is used when Application rule runs before ClassType rules.
     */
    private ClassType createClassType(
            hu.blackbelt.judo.meta.esm.structure.Class source,
            ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {

        ClassType target = ctx.createTarget(ClassType.class);

        IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/ClassType");
        target.setName(fqName(source));
        target.setSimpleName(source.getName());
        setPackageNameTokens(target, source);

        // Set isPrincipal for TransferObjectType
        if (source instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType) {
            hu.blackbelt.judo.meta.esm.structure.TransferObjectType tot =
                (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) source;
            target.setIsPrincipal(tot.getActorType() != null && tot.getActorType().equals(actorType));

            // Set mapping properties
            target.setIsMapped(tot.getMapping() != null);
            target.setIsOptional(tot.getMapping() != null);

            // Set transferObjectTypeName
            if (tot.getMapping() != null && tot.getMapping().getTarget() != null) {
                target.setTransferObjectTypeName(fqName(tot.getMapping().getTarget()));
            } else {
                target.setTransferObjectTypeName(fqName(source));
            }
        } else {
            target.setTransferObjectTypeName(fqName(source));
        }

        LOG.debug("Created ClassType inline: {}", target.getName());
        return target;
    }

    /**
     * Create NavigationController inline when equivalent is not available.
     * This is used when Application rule runs before NavigationController rule.
     */
    private NavigationController createNavigationController(ActorType source, ActorType actorType, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        NavigationController target = ctx.createTarget(NavigationController.class);

        IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/NavigationController");
        target.setName(fqName(source) + "::NavigationController");

        LOG.debug("Created NavigationController inline: {}", target.getName());
        return target;
    }

    private void setPackageNameTokens(ClassType target, hu.blackbelt.judo.meta.esm.structure.Class source) {
        java.util.List<String> tokens = new java.util.ArrayList<>();
        EObject container = source.eContainer();
        while (container instanceof Package) {
            tokens.add(0, ((Package) container).getName());
            container = container.eContainer();
        }
        target.getPackageNameTokens().addAll(tokens);
    }
}
