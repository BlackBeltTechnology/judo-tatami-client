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

import java.util.HashSet;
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
     * @param self the actor type
     * @return set of exposed relations including accesses
     */
    @Cached
    public static Set<Object> getExposedRelations(ActorType self) {
        Set<Object> result = collectExposedRelations(self, new HashSet<>());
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
        if (self.getPrincipal() != null) {
            EsmClassExtensions.collectExposedRelations(self.getPrincipal(), 
                    collected.stream()
                            .filter(r -> r instanceof RelationFeature)
                            .map(r -> (RelationFeature) r)
                            .collect(Collectors.toSet()));
        }
        
        for (Access access : self.getAccesses()) {
            if (!access.isIsQuery()) {
                EsmClassExtensions.collectExposedRelations(access.getTarget(),
                        collected.stream()
                                .filter(r -> r instanceof RelationFeature)
                                .map(r -> (RelationFeature) r)
                                .collect(Collectors.toSet()));
            }
        }
        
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
                .collect(Collectors.toSet());
    }

    /**
     * Collect exposed elements (relations, transfer objects, operations).
     *
     * @param self the actor type
     * @param collectedRelations relations collector
     * @param collectedTransferObjects transfer objects collector
     * @param collectedOperations operations collector
     */
    public static void collectExposed(
            ActorType self,
            Set<RelationFeature> collectedRelations,
            Set<TransferObjectType> collectedTransferObjects,
            Set<Operation> collectedOperations) {

        if (self.getPrincipal() != null) {
            EsmClassExtensions.collectExposed(self.getPrincipal(),
                    collectedRelations, collectedTransferObjects, collectedOperations);
            
            // Also collect from generalizations
            for (var generalization : self.getPrincipal().getGeneralizations()) {
                EsmClassExtensions.collectExposed(
                        (hu.blackbelt.judo.meta.esm.structure.Class) generalization.getTarget(),
                        collectedRelations, collectedTransferObjects, collectedOperations);
            }
        }

        for (Access access : self.getAccesses()) {
            if (!access.isIsQuery()) {
                EsmClassExtensions.collectExposed(
                        (hu.blackbelt.judo.meta.esm.structure.Class) access.getTarget(),
                        collectedRelations, collectedTransferObjects, collectedOperations);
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
     * Get all transfer objects for the actor type.
     *
     * @param self the actor type
     * @return set of transfer objects
     */
    @Cached
    public static Set<TransferObjectType> getTransferObjects(ActorType self) {
        Set<TransferObjectType> transfers = new HashSet<>();
        collectExposed(self, new HashSet<>(), transfers, new HashSet<>());
        return transfers;
    }

    /**
     * Get all operations for the actor type.
     *
     * @param self the actor type
     * @return set of operations
     */
    @Cached
    public static Set<Operation> getOperations(ActorType self) {
        Set<Operation> operations = new HashSet<>();
        collectExposed(self, new HashSet<>(), new HashSet<>(), operations);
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
