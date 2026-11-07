package hu.blackbelt.judo.tatami.esm2ui.zeta.transformations.structure;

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
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.Class;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.data.ClassBehaviourType;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmClassExtensions;
import hu.blackbelt.judo.zeta.annotation.Greedy;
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
 * Transformation rules for ESM Class to UI ClassType.
 *
 * <p>Converts ESM structure classes (TransferObjectTypes) to UI data ClassTypes.</p>
 *
 * <p>ETL Source: transformations/ui/modules/structure/class.etl</p>
 */
@TransformationContext(
    source = Class.class,
    target = ClassType.class
)
public class ClassTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(ClassTransformations.class);
    private volatile boolean debugLogged = false;

    public ClassTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    /**
     * Transform ESM Class to UI ClassType.
     *
     * <p>ETL equivalent:</p>
     * <pre>
     * @greedy @primary @lazy
     * rule ClassType
     *     transform s: ESM!esm::structure::Class
     *     to t: UI!ui::data::ClassType {
     *         t.setId(actorType.name + "/(esm/" + s.getId() + ")/ClassType");
     *         t.name = s.fqName();
     *         t.transferObjectTypeName = s.transferObjectTypeName();
     *         t.simpleName = s.name;
     *         t.setPackageNameTokens(s);
     *         ...
     * }
     * </pre>
     *
     * <p>Guard: classTypeGuard filters to TransferObjectTypes only.
     * ETL's ClassType rule has no guard - creates ClassTypes for all TransferObjectTypes.
     * We use a simple instanceof TransferObjectType guard (no actorType check)
     * which may create 2 extra ClassTypes for orphan types not in ETL.</p>
     */
    @TransformRule(
        name = CLASS_TYPE,
        description = "Transform ESM Class to UI ClassType"
    )
    @Greedy
    @Primary
    @Lazy
    public TransformFunction<Class, ClassType> classType() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            ClassType target = ctx.createTarget(ClassType.class, source, CLASS_TYPE);

            // Set ID

            // Set name properties
            target.setName(fqName(source));
            target.setTransferObjectTypeName(transferObjectTypeName(source));
            target.setSimpleName(source.getName());
            setPackageNameTokens(target, source);

            // Set mapping properties - only TransferObjectType has getMapping()
            boolean isMapped = isMapped(source);
            target.setIsMapped(isMapped);
            target.setIsOptional(isMapped);

            // Set behaviours using extension methods
            EsmUtils esmUtils = ctx.getAttribute("esmUtils");
            if (esmUtils != null) {
                if (EsmClassExtensions.isRefreshSupported(source, esmUtils)) {
                    target.getBehaviours().add(ClassBehaviourType.REFRESH);
                }
                if (EsmClassExtensions.isUpdateSupported(source, esmUtils)) {
                    target.getBehaviours().add(ClassBehaviourType.UPDATE);
                    target.setIsForCreateOrUpdateType(true);
                }
                if (EsmClassExtensions.isValidateUpdateSupported(source, esmUtils)) {
                    target.getBehaviours().add(ClassBehaviourType.VALIDATE_UPDATE);
                    target.setIsForCreateOrUpdateType(true);
                }
                if (EsmClassExtensions.isDeleteSupported(source, esmUtils)) {
                    target.getBehaviours().add(ClassBehaviourType.DELETE);
                }
                if (EsmClassExtensions.isGetTemplateSupported(source, esmUtils)) {
                    target.getBehaviours().add(ClassBehaviourType.TEMPLATE);
                    target.setIsOptional(true);
                }
            }

            // Add annotations
            source.getAppliedAnnotations().forEach(annotation -> {
                hu.blackbelt.judo.meta.ui.data.Annotation uiAnnotation =
                    ctx.equivalent(annotation, ANNOTATION);
                if (uiAnnotation != null) {
                    target.getAnnotations().add(uiAnnotation);
                }
            });

            // Add ClassType to Application.dataElements.
            // ETL: actorType.equivalent("Application").dataElements.add(t)
            // ETL's @lazy means ClassType only fires when called via equivalent().
            // Zeta callers are responsible for only calling equivalent(CLASS_TYPE) on reachable types.
            Application application = ctx.equivalent(actorType, APPLICATION);
            if (application != null && !application.getDataElements().contains(target)) {
                application.getDataElements().add(target);
                LOG.debug("Added ClassType {} to dataElements", source.getName());
            }

            // Set isPrincipal - only TransferObjectType has getActorType()
            target.setIsPrincipal(isPrincipal(source, actorType));

            // NOTE: Inherited attributes are NOT added here.
            // ETL adds them in a POST block via addMissedInheritedElements() which
            // only processes TransferObjectTypes (not EntityTypes).
            // ZETA's equivalent is in Esm2UiZetaTransformation.addMissedInheritedElements().

            return target;
        };
    }

    // Helper methods

    private String fqName(NamespaceElement element) {
        StringBuilder fqName = new StringBuilder(element.getName());
        EObject container = element.eContainer();
        while (container instanceof Package) {
            fqName.insert(0, ((Package) container).getName() + "::");
            container = container.eContainer();
        }
        return fqName.toString();
    }

    private String transferObjectTypeName(Class clazz) {
        // ETL: s.transferObjectTypeName() — from class.eol
        // EntityType → "_default_transferobjecttypes::" + fqName
        // Other → namespaceElementFqName
        return hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmClassExtensions.transferObjectTypeName(clazz);
    }

    private void setPackageNameTokens(ClassType target, Class source) {
        List<String> tokens = new ArrayList<>();
        EObject container = source.eContainer();
        while (container instanceof Package) {
            tokens.add(0, ((Package) container).getName());
            container = container.eContainer();
        }
        target.getPackageNameTokens().addAll(tokens);
    }

    private boolean isMapped(Class clazz) {
        if (clazz instanceof TransferObjectType) {
            return ((TransferObjectType) clazz).getMapping() != null;
        }
        return false;
    }

    private boolean isPrincipal(Class clazz, ActorType actorType) {
        if (clazz instanceof TransferObjectType) {
            TransferObjectType tot = (TransferObjectType) clazz;
            ActorType classActorType = tot.getActorType();
            return classActorType != null && classActorType.equals(actorType);
        }
        return false;
    }
}
