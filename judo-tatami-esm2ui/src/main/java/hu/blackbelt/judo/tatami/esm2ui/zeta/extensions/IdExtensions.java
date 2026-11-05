package hu.blackbelt.judo.tatami.esm2ui.zeta.extensions;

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

import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.xmi.XMIResource;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Extension methods for ID management.
 * Equivalent to operations/id.eol
 * 
 * Note: In Zeta, ID management is handled through TransformationContext.
 * These methods are provided for compatibility with existing code patterns.
 */
public class IdExtensions {

    public IdExtensions() {
        // Required by Zeta framework
    }

    /**
     * Set the ID of an element.
     *
     * @param element the element
     * @param id the ID to set
     * @param originalMap map tracking original IDs
     * @param cacheMap map for ID-based element lookup
     */
    public static void setId(
            EObject element, 
            String id, 
            Map<EObject, String> originalMap,
            Map<String, EObject> cacheMap) {
        
        // Update original map
        if (originalMap.containsKey(element)) {
            originalMap.put(element, id);
        }

        // Update cache map
        String currentId = getId(element);
        if (currentId != null && cacheMap.containsKey(currentId)) {
            cacheMap.remove(currentId);
            cacheMap.put(id, element);
        }

        // Set ID in resource
        Resource resource = element.eResource();
        if (resource instanceof XMIResource) {
            ((XMIResource) resource).setID(element, id);
        }
    }

    /**
     * Get the ID of an element.
     *
     * @param element the element
     * @return the ID or null
     */
    public static String getId(EObject element) {
        if (element == null) {
            return null;
        }
        Resource resource = element.eResource();
        if (resource instanceof XMIResource) {
            return ((XMIResource) resource).getID(element);
        }
        return null;
    }

    /**
     * XMI ID of a TARGET (UI) element for building ids/discriminators: the context's pending deterministic
     * id first, else the resource id. While a target is still staged (e.g. a ClassType whose rule is running)
     * the resource holds only a temporary EMF UUID, so {@link #getId(EObject)} would bake a random value into
     * discriminated ids (non-deterministic output across runs).
     *
     * @param ctx the transformation context (may be null)
     * @param element the target element
     * @return the deterministic id, or the resource id when nothing is pending
     */
    public static String getTargetId(hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx, EObject element) {
        if (element == null) {
            return null;
        }
        if (ctx != null) {
            String pending = ctx.getPendingXmiId(element);
            if (pending != null) {
                return pending;
            }
        }
        return getId(element);
    }

    /**
     * Simple setId method that only sets the XMI ID in the resource.
     * Use this when you don't need cache/original map tracking.
     *
     * @param element the element
     * @param id the ID to set
     */
    public static void setId(EObject element, String id) {
        if (element == null) {
            return;
        }
        Resource resource = element.eResource();
        if (resource instanceof XMIResource) {
            ((XMIResource) resource).setID(element, id);
        }
    }

    /**
     * Get or create a discriminated equivalent.
     * This is used for multiple transformations of the same source element.
     *
     * @param <T> the target type
     * @param source the source element
     * @param transformation the transformation name
     * @param id the base ID
     * @param discriminator the discriminator value
     * @param actorTypeName the actor type name
     * @param cacheMap the cache map
     * @param originalMap the original map
     * @param equivalentSupplier supplier for creating equivalent if not found
     * @param copier function to copy an element
     * @param targetResource the target resource
     * @return the discriminated equivalent
     */
    @SuppressWarnings("unchecked")
    public static <T extends EObject> T equivalentDiscriminated(
            EObject source,
            String transformation,
            String id,
            String discriminator,
            String actorTypeName,
            Map<String, EObject> cacheMap,
            Map<EObject, String> originalMap,
            java.util.function.Function<EObject, T> equivalentSupplier,
            java.util.function.Function<T, T> copier,
            Resource targetResource) {

        if (source == null) {
            throw new IllegalArgumentException(
                    "Transformation called on null object: " + id + " / " + discriminator + 
                    " Transformation: " + transformation);
        }

        String targetId = id + "/(discriminator/" + discriminator + ")";

        // Check cache first
        EObject cached = cacheMap.get(targetId);
        if (cached != null) {
            String cachedId = getId(cached);
            if (cachedId != null && !cachedId.equals(targetId)) {
                throw new IllegalStateException(
                        "ID does not match defined in cache: " + cachedId + " Cache ID: " + targetId);
            }
            return (T) cached;
        }

        // Search in resource if not in cache
        if (targetResource != null) {
            for (EObject content : targetResource.getContents()) {
                if (targetId.equals(getId(content))) {
                    cacheMap.put(targetId, content);
                    return (T) content;
                }
            }
        }

        // Create new equivalent
        T original = equivalentSupplier.apply(source);
        if (original == null) {
            throw new IllegalStateException(
                    "No instance of transformation call: " + id + " / " + discriminator + 
                    " Transformation: " + transformation);
        }

        // Check if discriminated ID matches
        String originalId = getId(original);
        if (originalMap.containsKey(original) && originalId != null && !originalId.equals(targetId)) {
            // Clone for discriminated version
            // Note: Do NOT add clone to targetResource.getContents() - it will be added to its proper
            // container (e.g., PageDefinition.actions, Application.pages) by the calling code.
            // Adding to resource contents creates orphaned elements at the root level.
            T clone = copier.apply(original);
            cacheMap.put(targetId, clone);
            setId(clone, targetId, originalMap, cacheMap);
            if (!originalMap.containsKey(clone)) {
                originalMap.put(clone, targetId);
            }
            return clone;
        }

        // Set ID and cache
        setId(original, targetId, originalMap, cacheMap);
        if (!originalMap.containsKey(original)) {
            originalMap.put(original, targetId);
        }
        cacheMap.put(targetId, original);
        return original;
    }

    /**
     * Simplified equivalent discriminated using default ID pattern.
     *
     * @param <T> the target type
     * @param source the source element
     * @param transformation the transformation name
     * @param discriminator the discriminator value
     * @param actorTypeName the actor type name
     * @param cacheMap the cache map
     * @param originalMap the original map
     * @param equivalentSupplier supplier for creating equivalent if not found
     * @param copier function to copy an element
     * @param targetResource the target resource
     * @return the discriminated equivalent
     */
    public static <T extends EObject> T equivalentDiscriminated(
            EObject source,
            String transformation,
            String discriminator,
            String actorTypeName,
            Map<String, EObject> cacheMap,
            Map<EObject, String> originalMap,
            java.util.function.Function<EObject, T> equivalentSupplier,
            java.util.function.Function<T, T> copier,
            Resource targetResource) {

        String sourceId = getId(source);
        String id = actorTypeName + "/(esm/" + sourceId + ")/" + transformation;
        
        return equivalentDiscriminated(
                source, transformation, id, discriminator,
                actorTypeName, cacheMap, originalMap,
                equivalentSupplier, copier, targetResource);
    }
}
