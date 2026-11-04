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

import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.structure.Class;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.ui.data.RelationBehaviourType;
import hu.blackbelt.judo.zeta.annotation.Cached;
import hu.blackbelt.judo.zeta.annotation.ExtensionMethod;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Extension methods for ESM Class/TransferObjectType elements.
 * Equivalent to operations/esm/structure/class.eol
 */
@ExtensionMethod(Class.class)
public class EsmClassExtensions {

    /**
     * Per-transformation cache: actorType identity → set of its transfer objects.
     * Cleared by {@link #clearCache()} at the start of each actor's transformation.
     * Avoids the O(n) model walk on every isGenerated() guard evaluation.
     */
    private static final ConcurrentHashMap<ActorType, Set<TransferObjectType>> TRANSFER_OBJECTS_CACHE
            = new ConcurrentHashMap<>();

    /** Call once per actor (before transformation starts) to reset the cache. */
    public static void clearCache() {
        TRANSFER_OBJECTS_CACHE.clear();
    }

    public EsmClassExtensions() {
        // Required by Zeta framework
    }

    /**
     * Get the fully qualified name of a class.
     *
     * @param self the class
     * @return the fully qualified name
     */
    @Cached
    public static String fqName(Class self) {
        return EsmNamespaceExtensions.namespaceElementFqName(self);
    }

    /**
     * Check if refresh operation is supported.
     * EsmUtils methods require TransferObjectType, so we cast if applicable.
     *
     * Note: @Cached removed because this method requires esmUtils parameter
     * which cannot be passed through ctx.call(). Direct calls bypass caching
     * but these are fast utility methods so impact is minimal.
     *
     * @param self the class
     * @param esmUtils the ESM utility instance
     * @return true if refresh is supported
     */
    public static boolean isRefreshSupported(Class self, EsmUtils esmUtils) {
        if (self instanceof TransferObjectType) {
            return esmUtils.isRefreshSupported((TransferObjectType) self);
        }
        return false;
    }

    /**
     * Check if update operation is supported.
     *
     * Note: @Cached removed because this method requires esmUtils parameter.
     *
     * @param self the class
     * @param esmUtils the ESM utility instance
     * @return true if update is supported
     */
    public static boolean isUpdateSupported(Class self, EsmUtils esmUtils) {
        if (self instanceof TransferObjectType) {
            return esmUtils.isUpdateSupported((TransferObjectType) self);
        }
        return false;
    }

    /**
     * Check if delete operation is supported.
     *
     * Note: @Cached removed because this method requires esmUtils parameter.
     *
     * @param self the class
     * @param esmUtils the ESM utility instance
     * @return true if delete is supported
     */
    public static boolean isDeleteSupported(Class self, EsmUtils esmUtils) {
        if (self instanceof TransferObjectType) {
            return esmUtils.isDeleteSupported((TransferObjectType) self);
        }
        return false;
    }

    /**
     * Check if validate update operation is supported.
     *
     * Note: @Cached removed because this method requires esmUtils parameter.
     *
     * @param self the class
     * @param esmUtils the ESM utility instance
     * @return true if validate update is supported
     */
    public static boolean isValidateUpdateSupported(Class self, EsmUtils esmUtils) {
        if (self instanceof TransferObjectType) {
            return esmUtils.isValidateUpdateSupported((TransferObjectType) self);
        }
        return false;
    }

    /**
     * Check if get template operation is supported.
     *
     * Note: @Cached removed because this method requires esmUtils parameter.
     *
     * @param self the class
     * @param esmUtils the ESM utility instance
     * @return true if get template is supported
     */
    public static boolean isGetTemplateSupported(Class self, EsmUtils esmUtils) {
        if (self instanceof TransferObjectType) {
            return esmUtils.isGetTemplateSupported((TransferObjectType) self);
        }
        return false;
    }

    /**
     * Get exposed transfer objects for this class.
     *
     * @param self the class
     * @return set of exposed transfer objects
     */
    @Cached
    public static Set<TransferObjectType> getExposedTransferObjects(Class self) {
        Set<RelationFeature> relations = getExposedRelations(self);
        Set<TransferObjectType> result = new HashSet<>();
        for (RelationFeature r : relations) {
            if (r.eContainer() instanceof TransferObjectType) {
                result.add((TransferObjectType) r.eContainer());
            }
        }
        return result;
    }

    /**
     * Get exposed relations for this class.
     *
     * @param self the class
     * @return set of exposed relations
     */
    @Cached
    public static Set<RelationFeature> getExposedRelations(Class self) {
        return collectExposedRelations(self, new HashSet<>());
    }

    /**
     * Recursively collect exposed relations.
     *
     * @param self the class
     * @param collected already collected relations
     * @return set of exposed relations
     */
    public static Set<RelationFeature> collectExposedRelations(
            Class self,
            Set<RelationFeature> collected) {

        // Get non-query relations from the class
        Set<RelationFeature> relations = self.getAllRelations().stream()
                .filter(r -> !r.isIsQuery())
                .collect(Collectors.toSet());

        // Only TransferObjectType has getAllOperations()
        if (self instanceof TransferObjectType) {
            TransferObjectType tot = (TransferObjectType) self;
            Set<Operation> operations = tot.getAllOperations().stream()
                    .filter(op -> !hasQueryParameters(op))
                    .collect(Collectors.toSet());

            // Add relations from operation inputs
            for (Operation o : operations) {
                if (o.getInput() != null && o.getInput().getTarget() != null) {
                    Class inputTarget = o.getInput().getTarget();
                    if (inputTarget instanceof TransferObjectType) {
                        ((TransferObjectType) inputTarget).getAllRelations().stream()
                                .filter(r -> !r.isIsQuery())
                                .forEach(relations::add);
                    }
                }
            }

            // Add relations from operation outputs
            for (Operation o : operations) {
                if (o.getOutput() != null && o.getOutput().getTarget() != null) {
                    Class outputTarget = o.getOutput().getTarget();
                    if (outputTarget instanceof TransferObjectType) {
                        ((TransferObjectType) outputTarget).getAllRelations().stream()
                                .filter(r -> !r.isIsQuery())
                                .forEach(relations::add);
                    }
                }
            }
        }

        // Recursively collect from relation targets
        for (RelationFeature relation : relations) {
            if (!collected.contains(relation)) {
                collected.add(relation);
                Class target = relation.getTarget();
                if (target != null) {
                    collectExposedRelations(target, collected);
                }
            }
        }

        return collected;
    }

    /**
     * Collect exposed elements (relations, transfer objects, operations).
     * This method collects all Class types (including EntityType and TransferObjectType).
     *
     * @param self the class
     * @param collectedRelations relations collector
     * @param collectedClasses class collector (includes both EntityType and TransferObjectType)
     * @param collectedOperations operations collector
     */
    public static void collectExposed(
            Class self,
            Set<RelationFeature> collectedRelations,
            Set<Class> collectedClasses,
            Set<Operation> collectedOperations) {

        if (collectedClasses.contains(self)) {
            return;
        }
        collectedClasses.add(self);

        // Get non-query relations
        Set<RelationFeature> relations = self.getAllRelations().stream()
                .filter(r -> !r.isIsQuery())
                .collect(Collectors.toSet());

        // Get non-query operations - only TransferObjectType has getAllOperations()
        Set<Operation> operations = new HashSet<>();
        if (self instanceof TransferObjectType) {
            TransferObjectType tot = (TransferObjectType) self;
            operations = tot.getAllOperations().stream()
                    .filter(op -> !hasQueryParameters(op))
                    .collect(Collectors.toSet());
        }

        // Add relations from operation inputs/outputs
        for (Operation o : operations) {
            if (o.getInput() != null && o.getInput().getTarget() != null) {
                Class inputTarget = o.getInput().getTarget();
                if (inputTarget instanceof TransferObjectType) {
                    ((TransferObjectType) inputTarget).getAllRelations().stream()
                            .filter(r -> !r.isIsQuery())
                            .forEach(relations::add);
                }
            }
        }

        for (Operation o : operations) {
            if (o.getOutput() != null && o.getOutput().getTarget() != null) {
                Class outputTarget = o.getOutput().getTarget();
                if (outputTarget instanceof TransferObjectType) {
                    ((TransferObjectType) outputTarget).getAllRelations().stream()
                            .filter(r -> !r.isIsQuery())
                            .forEach(relations::add);
                }
            }
        }

        // Collect all Class types from relations and operations
        Set<Class> referencedClasses = new HashSet<>();
        for (RelationFeature r : relations) {
            if (r.getTarget() != null) {
                referencedClasses.add(r.getTarget());
            }
        }
        for (Operation o : operations) {
            if (o.getInput() != null && o.getInput().getTarget() != null) {
                referencedClasses.add(o.getInput().getTarget());
            }
            if (o.getOutput() != null && o.getOutput().getTarget() != null) {
                referencedClasses.add(o.getOutput().getTarget());
            }
        }

        // Add generalizations of referenced classes
        // NOTE: ETL does NOT add generalizations of `self` here, only of relation/operation targets.
        // Adding self.generalizations would incorrectly include unreachable superclasses.
        for (Class c : new HashSet<>(referencedClasses)) {
            c.getGeneralizations().stream()
                    .map(g -> g.getTarget())
                    .filter(target -> target != null)
                    .forEach(referencedClasses::add);
        }

        // Add fault targets
        for (Operation o : operations) {
            o.getFaults().stream()
                    .map(f -> f.getTarget())
                    .filter(t -> t != null)
                    .forEach(referencedClasses::add);
        }

        // Recursively collect from referenced classes
        for (Class referencedClass : new HashSet<>(referencedClasses)) {
            if (!collectedClasses.contains(referencedClass)) {
                collectExposed(referencedClass, collectedRelations, collectedClasses, collectedOperations);
            }
        }

        collectedRelations.addAll(relations);
        collectedClasses.addAll(referencedClasses);
        collectedOperations.addAll(operations);
    }

    /**
     * Get the transfer object type name.
     *
     * @param self the class
     * @return the transfer object type name
     */
    @Cached
    public static String transferObjectTypeName(Class self) {
        if (self instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
            String fqName = EsmNamespaceExtensions.namespaceElementFqName(self);
            return "_default_transferobjecttypes::" + fqName;
        }
        return EsmNamespaceExtensions.namespaceElementFqName(self);
    }

    /**
     * Get all possible relation behaviours for this class.
     *
     * @param self the class
     * @param esmUtils the ESM utility instance
     * @return set of relation behaviour types
     */
    @Cached
    public static Set<RelationBehaviourType> getAllPossibleRelationBehaviours(
            Class self,
            EsmUtils esmUtils) {

        Set<RelationBehaviourType> behaviours = new HashSet<>();
        // This would need access to all RelationFeatures and Accesses that target this class
        // Implementation depends on model traversal capabilities
        return behaviours;
    }

    /**
     * Check if table is defined for transfer object type.
     *
     * @param self the transfer object type
     * @return true if table is defined with non-query columns
     */
    @Cached
    public static boolean isTableDefined(TransferObjectType self) {
        return self.getTable() != null
                && self.getTable().getColumns().stream()
                .anyMatch(c -> !isQueryComponent(c));
    }

    /**
     * Check if form is defined for transfer object type.
     *
     * @param self the transfer object type
     * @return true if form is defined with components
     */
    @Cached
    public static boolean isFormDefined(TransferObjectType self) {
        return self.getForm() != null
                && !self.getForm().getComponents().isEmpty();
    }

    /**
     * Check if view is defined for transfer object type.
     *
     * @param self the transfer object type
     * @return true if view is defined with components
     */
    @Cached
    public static boolean isViewDefined(TransferObjectType self) {
        return self.getView() != null
                && !self.getView().getComponents().isEmpty();
    }

    /**
     * Check if transfer object type is generated for actor type.
     * Uses an in-place cache keyed on actorType to avoid re-traversing the full model
     * on every guard evaluation. The cache is cleared once per actor via {@link #clearCache()}.
     *
     * @param self the transfer object type
     * @param actorType the actor type
     * @return true if generated
     */
    public static boolean isGenerated(TransferObjectType self, ActorType actorType) {
        Set<TransferObjectType> transferObjects = TRANSFER_OBJECTS_CACHE.computeIfAbsent(
                actorType, EsmActorTypeExtensions::getTransferObjects);
        return transferObjects.contains(self);
    }

    // Helper methods

    private static boolean hasQueryParameters(Operation op) {
        // Check if operation has query parameters
        return op.getInput() != null && op.getInput().isIsQuery();
    }

    private static boolean isQueryComponent(Object component) {
        // Check if component is a query component
        // Implementation depends on the actual component type
        return false;
    }
}
