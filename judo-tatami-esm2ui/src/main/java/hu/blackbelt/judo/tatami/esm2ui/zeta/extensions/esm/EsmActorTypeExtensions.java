package hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm;

/*-
 * #%L
 * Judo :: Tatami :: Esm2Ui
 * %%
 * Copyright (C) 2018 - 2025 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.zeta.annotation.Cached;
import hu.blackbelt.judo.zeta.annotation.ExtensionMethod;
import org.eclipse.emf.ecore.EObject;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Extension methods for ESM ActorType elements.
 * Equivalent to operations/esm/accesspoint/actorType.eol
 */
@ExtensionMethod(ActorType.class)
public class EsmActorTypeExtensions {

    public EsmActorTypeExtensions() {
        // Required by Zeta framework
    }

    /**
     * Get the fully qualified name of an actor type.
     *
     * @param self the actor type
     * @return the name (actor types don't have package hierarchy)
     */
    @Cached
    public static String fqName(ActorType self) {
        return self.getName();
    }

    /**
     * Get exposed relations for the actor type.
     *
     * Note: Called once per actor in Esm2UiZetaTransformation and cached as
     * ctx.setAttribute("exposedRelations", ...). Guard methods should use
     * ctx.getAttribute("exposedRelations") to avoid repeated model traversal.
     *
     * @param self the actor type
     * @return set of exposed relations including accesses
     */
    public static Set<Object> getExposedRelations(ActorType self) {
        Set<Object> result = collectExposedRelations(self, new LinkedHashSet<>());
        // Add non-query accesses
        self.getAccesses().stream()
                .filter(a -> !a.isIsQuery())
                .forEach(result::add);
        return result;
    }

    /**
     * Recursively collect exposed relations.
     *
     * @param self the actor type
     * @param collected already collected relations
     * @return set of collected relations
     */
    public static Set<Object> collectExposedRelations(ActorType self, Set<Object> collected) {
        // Create a mutable set to collect RelationFeatures
        Set<RelationFeature> relationCollector = new LinkedHashSet<>();

        if (self.getPrincipal() != null) {
            EsmClassExtensions.collectExposedRelations(self.getPrincipal(), relationCollector);
        }

        for (Access access : self.getAccesses()) {
            if (!access.isIsQuery()) {
                EsmClassExtensions.collectExposedRelations(access.getTarget(), relationCollector);
            }
        }

        // Add all collected relations to the result set
        collected.addAll(relationCollector);

        return collected;
    }

    /**
     * Get exposed transfer objects for the actor type.
     *
     * @param self the actor type
     * @return set of exposed transfer objects
     */
    @Cached
    public static Set<TransferObjectType> getExposedTransferObjects(ActorType self) {
        return getExposedRelations(self).stream()
                .filter(r -> r instanceof RelationFeature)
                .map(r -> ((RelationFeature) r).getTarget())
                .filter(t -> t instanceof TransferObjectType)
                .map(t -> (TransferObjectType) t)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    /**
     * Collect exposed elements (relations, classes, operations).
     *
     * @param self the actor type
     * @param collectedRelations relations collector
     * @param collectedClasses class collector (includes both EntityType and TransferObjectType)
     * @param collectedOperations operations collector
     */
    public static void collectExposed(
            ActorType self,
            Set<RelationFeature> collectedRelations,
            Set<hu.blackbelt.judo.meta.esm.structure.Class> collectedClasses,
            Set<Operation> collectedOperations) {

        if (self.getPrincipal() != null) {
            EsmClassExtensions.collectExposed(self.getPrincipal(),
                    collectedRelations, collectedClasses, collectedOperations);

            // Also collect from generalizations
            for (var generalization : self.getPrincipal().getGeneralizations()) {
                EsmClassExtensions.collectExposed(
                        (hu.blackbelt.judo.meta.esm.structure.Class) generalization.getTarget(),
                        collectedRelations, collectedClasses, collectedOperations);
            }
        }

        for (Access access : self.getAccesses()) {
            if (!access.isIsQuery()) {
                EsmClassExtensions.collectExposed(
                        (hu.blackbelt.judo.meta.esm.structure.Class) access.getTarget(),
                        collectedRelations, collectedClasses, collectedOperations);
            }
        }
    }

    /**
     * Check if actor type has a dashboard.
     *
     * @param self the actor type
     * @return true if has dashboard annotation
     */
    @Cached
    public static boolean hasDashboard(ActorType self) {
        return self.getAccesses().stream()
                .filter(a -> !a.isIsQuery())
                .anyMatch(a -> a.getAppliedAnnotations().stream()
                        .anyMatch(annotation -> "dashboard".equals(annotation.getName())));
    }

    /**
     * Get all exposed classes for the actor type.
     * This includes both TransferObjectTypes and EntityTypes.
     *
     * @param self the actor type
     * @return set of classes
     */
    @Cached
    public static Set<hu.blackbelt.judo.meta.esm.structure.Class> getExposedClasses(ActorType self) {
        Set<hu.blackbelt.judo.meta.esm.structure.Class> classes = new LinkedHashSet<>();
        collectExposed(self, new LinkedHashSet<>(), classes, new LinkedHashSet<>());
        return classes;
    }

    /**
     * Get directly exposed classes for the actor type (without generalizations).
     * A class is "directly exposed" if it's:
     * - A target of a non-query access
     * - A target of a relation of a directly exposed class
     * - An input/output target of an operation of a directly exposed class
     * - The principal type
     *
     * This excludes classes that are only exposed because they are generalizations
     * of other exposed classes.
     *
     * @param self the actor type
     * @return set of directly exposed classes
     */
    @Cached
    public static Set<hu.blackbelt.judo.meta.esm.structure.Class> getDirectlyExposedClasses(ActorType self) {
        Set<hu.blackbelt.judo.meta.esm.structure.Class> classes = new LinkedHashSet<>();
        collectDirectlyExposed(self, classes, new LinkedHashSet<>());
        return classes;
    }

    /**
     * Collect directly exposed classes (excluding generalizations).
     */
    private static void collectDirectlyExposed(
            ActorType self,
            Set<hu.blackbelt.judo.meta.esm.structure.Class> collected,
            Set<hu.blackbelt.judo.meta.esm.structure.Class> visited) {

        // Add principal if defined
        if (self.getPrincipal() != null && !visited.contains(self.getPrincipal())) {
            collectDirectlyExposedFromClass(self.getPrincipal(), collected, visited);
        }

        // Add non-query access targets
        for (Access access : self.getAccesses()) {
            if (!access.isIsQuery() && access.getTarget() != null) {
                if (!visited.contains(access.getTarget())) {
                    collectDirectlyExposedFromClass(access.getTarget(), collected, visited);
                }
            }
        }
    }

    /**
     * Recursively collect directly exposed classes from a class, following relations
     * and operations but NOT generalizations.
     */
    private static void collectDirectlyExposedFromClass(
            hu.blackbelt.judo.meta.esm.structure.Class clazz,
            Set<hu.blackbelt.judo.meta.esm.structure.Class> collected,
            Set<hu.blackbelt.judo.meta.esm.structure.Class> visited) {

        if (visited.contains(clazz)) {
            return;
        }
        visited.add(clazz);
        collected.add(clazz);

        // Collect targets of relations (not generalizations!)
        clazz.getAllRelations().stream()
                .filter(r -> !r.isIsQuery())
                .map(r -> r.getTarget())
                .filter(t -> t != null && !visited.contains(t))
                .forEach(t -> collectDirectlyExposedFromClass(t, collected, visited));

        // Collect operation input/output targets
        if (clazz instanceof TransferObjectType) {
            TransferObjectType tot = (TransferObjectType) clazz;
            for (Operation op : tot.getAllOperations()) {
                if (op.getInput() != null && op.getInput().getTarget() != null) {
                    hu.blackbelt.judo.meta.esm.structure.Class inputTarget = op.getInput().getTarget();
                    if (!visited.contains(inputTarget)) {
                        collectDirectlyExposedFromClass(inputTarget, collected, visited);
                    }
                }
                if (op.getOutput() != null && op.getOutput().getTarget() != null) {
                    hu.blackbelt.judo.meta.esm.structure.Class outputTarget = op.getOutput().getTarget();
                    if (!visited.contains(outputTarget)) {
                        collectDirectlyExposedFromClass(outputTarget, collected, visited);
                    }
                }
                // Also collect fault targets
                op.getFaults().stream()
                        .map(f -> f.getTarget())
                        .filter(t -> t != null && !visited.contains(t))
                        .forEach(t -> collectDirectlyExposedFromClass(t, collected, visited));
            }
        }
    }

    /**
     * Get all transfer objects for the actor type.
     * This filters exposed classes to only TransferObjectTypes.
     *
     * @param self the actor type
     * @return set of transfer objects
     */
    @Cached
    public static Set<TransferObjectType> getTransferObjects(ActorType self) {
        return getExposedClasses(self).stream()
                .filter(c -> c instanceof TransferObjectType)
                .map(c -> (TransferObjectType) c)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    /**
     * Get all operations for the actor type.
     *
     * @param self the actor type
     * @return set of operations
     */
    @Cached
    public static Set<Operation> getOperations(ActorType self) {
        Set<Operation> operations = new LinkedHashSet<>();
        collectExposed(self, new LinkedHashSet<>(), new LinkedHashSet<>(), operations);
        return operations;
    }

    /**
     * Set package name tokens on a ClassType from actor type source.
     *
     * @param target the target ClassType
     * @param source the source ActorType
     */
    public static void setPackageNameTokens(ClassType target, ActorType source) {
        EObject container = source.eContainer();
        while (container instanceof hu.blackbelt.judo.meta.esm.namespace.Package) {
            target.getPackageNameTokens().add(0, 
                    ((hu.blackbelt.judo.meta.esm.namespace.Package) container).getName());
            container = container.eContainer();
        }
    }
}
