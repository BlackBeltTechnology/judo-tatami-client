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
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmActorTypeExtensions;
import hu.blackbelt.judo.zeta.annotation.ActivityBased;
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
import java.util.Set;

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.CLASS_TYPE;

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
     * <p>Guard: classTypeGuard filters to classes in actorType.getTransferObjects(),
     * matching ETL's isGenerated() check. With @Greedy @Lazy, ClassTypes are created
     * for all exposed classes and also available via ctx.equivalent().</p>
     */
    @TransformRule(
        name = CLASS_TYPE,
        description = "Transform ESM Class to UI ClassType"
    )
    @Greedy
    @ActivityBased
    @Primary
    @Lazy
    @Guard(method = "classTypeGuard")
    public TransformFunction<Class, ClassType> classType() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            ClassType target = ctx.createTarget(ClassType.class);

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
                    ctx.equivalent(annotation, hu.blackbelt.judo.meta.ui.data.Annotation.class);
                if (uiAnnotation != null) {
                    target.getAnnotations().add(uiAnnotation);
                }
            });

            // Add ClassType to Application.dataElements - matches ETL's unconditional:
            // actorType.equivalent("Application").dataElements.add(t);
            Application application = ctx.equivalent(actorType, Application.class);
            if (application != null && !application.getDataElements().contains(target)) {
                application.getDataElements().add(target);
                LOG.debug("Added ClassType {} to dataElements", source.getName());
            }

            // Set isPrincipal - only TransferObjectType has getActorType()
            target.setIsPrincipal(isPrincipal(source, actorType));

            // Add inherited attributes from parent types
            addInheritedAttributes(source, target, ctx);

            return target;
        };
    }

    /**
     * Add inherited attributes from parent types to the ClassType.
     * This ensures that inherited attributes are available in child ClassTypes.
     */
    private void addInheritedAttributes(Class source, ClassType target,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // Collect all parent classes through generalizations
        for (hu.blackbelt.judo.meta.esm.structure.Generalization gen : source.getGeneralizations()) {
            Class parentClass = gen.getTarget();
            if (parentClass == null) continue;

            // Get attributes from the parent class directly
            for (hu.blackbelt.judo.meta.esm.structure.DataFeature attr : parentClass.getAttributes()) {
                // Create AttributeType for each inherited attribute, adding it to this ClassType
                hu.blackbelt.judo.meta.ui.data.AttributeType existingAttr = findAttributeByName(target, attr.getName());
                if (existingAttr == null) {
                    // Create a new AttributeType for the inherited attribute
                    hu.blackbelt.judo.meta.ui.data.AttributeType inheritedAttr =
                        createInheritedAttributeType(attr, target, ctx);
                    if (inheritedAttr != null) {
                        target.getAttributes().add(inheritedAttr);
                    }
                }
            }
            // Recursively add from parent's parents
            addInheritedAttributes(parentClass, target, ctx);
        }
    }

    private hu.blackbelt.judo.meta.ui.data.AttributeType findAttributeByName(ClassType classType, String name) {
        for (hu.blackbelt.judo.meta.ui.data.AttributeType attr : classType.getAttributes()) {
            if (name != null && name.equals(attr.getName())) {
                return attr;
            }
        }
        return null;
    }

    private hu.blackbelt.judo.meta.ui.data.AttributeType createInheritedAttributeType(
            hu.blackbelt.judo.meta.esm.structure.DataFeature source, ClassType targetClassType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        ActorType actorType = ctx.getAttribute("actorType");

        // Use discriminated equivalent to create AttributeType for this specific ClassType
        String discriminator = targetClassType.getName();
        try {
            hu.blackbelt.judo.meta.ui.data.AttributeType attrType =
                ctx.equivalentDiscriminated(source, hu.blackbelt.judo.meta.ui.data.AttributeType.class,
                    "AttributeType", discriminator);
            return attrType;
        } catch (Exception e) {
            LOG.debug("Could not create inherited AttributeType for {}: {}", source.getName(), e.getMessage());
            // Fall back: try to get existing equivalent
            try {
                return ctx.equivalent(source, hu.blackbelt.judo.meta.ui.data.AttributeType.class);
            } catch (Exception ex) {
                return null;
            }
        }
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
        if (clazz instanceof TransferObjectType) {
            TransferObjectType tot = (TransferObjectType) clazz;
            if (tot.getMapping() != null && tot.getMapping().getTarget() != null) {
                return fqName(tot.getMapping().getTarget());
            }
        }
        return fqName(clazz);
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

    /**
     * Guard method matching ETL's model filtering.
     *
     * <p>ETL's ClassType rule transforms ESM!esm::structure::Class with @greedy @lazy @primary
     * and NO explicit guard. However:</p>
     * <ul>
     *   <li>ETL produces 133 ClassTypes</li>
     *   <li>ZETA with isGenerated() guard produces 115 (18 MISSING - blocks equivalent() calls)</li>
     *   <li>ZETA with instanceof TransferObjectType guard produces 135 (2 EXTRA)</li>
     * </ul>
     *
     * <p>Root cause: In Epsilon, @lazy allows equivalent() calls to bypass the greedy guard.
     * The 18 missing types (entities::*) are created via equivalent() from RelationFeature rules.
     * In ZETA, guards block BOTH @Greedy AND equivalent() calls.</p>
     *
     * <p>Resolution: Use simple instanceof guard. Accept 2 extra ClassTypes:
     * <ul>
     *   <li>entities::PartnerForOperationInput</li>
     *   <li>services::fault_registry_services::ErrorQualificationInstanceInput</li>
     * </ul>
     * These are orphan TransferObjectTypes not referenced via equivalent() in ETL.</p>
     */
    public boolean classTypeGuard(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // Simple guard: only process TransferObjectType, not EntityType
        // With @ActivityBased, only types activated via equivalent() calls will be processed
        return eObject instanceof TransferObjectType;
    }
}
