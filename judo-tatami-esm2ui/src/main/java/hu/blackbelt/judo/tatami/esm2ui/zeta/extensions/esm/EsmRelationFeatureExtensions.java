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

import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.Class;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.RelationKind;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.zeta.annotation.Cached;
import hu.blackbelt.judo.zeta.annotation.ExtensionMethod;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Extension methods for ESM RelationFeature elements.
 * Equivalent to operations/esm/structure/relationFeature.eol
 */
@ExtensionMethod(RelationFeature.class)
public class EsmRelationFeatureExtensions {

    /**
     * Local cache for fqName results.
     */
    private static final Map<Integer, String> FQNAME_CACHE = new ConcurrentHashMap<>();

    /**
     * Clear the fqName cache. Call this at the start of each transformation.
     */
    public static void clearCache() {
        FQNAME_CACHE.clear();
    }

    public EsmRelationFeatureExtensions() {
        // Required by Zeta framework
    }

    /**
     * Check if the relation is a composition.
     *
     * @param self the relation feature
     * @return true if composition
     */
    @Cached
    public static boolean isComposition(RelationFeature self) {
        return self.getRelationKind() == RelationKind.COMPOSITION
                || (self.getBinding() != null 
                    && self.getBinding().getRelationKind() == RelationKind.COMPOSITION);
    }

    /**
     * Check if the relation is derived.
     *
     * @param self the relation feature
     * @return true if derived
     */
    @Cached
    public static boolean isDerived(RelationFeature self) {
        return self.getMemberType() == MemberType.DERIVED
                || (self.getBinding() != null 
                    && self.getBinding().getMemberType() == MemberType.DERIVED);
    }

    /**
     * Get the fully qualified name of the relation.
     *
     * @param self the relation feature
     * @return the fully qualified name
     */
    @Cached
    public static String fqName(RelationFeature self) {
        int key = System.identityHashCode(self);
        String cached = FQNAME_CACHE.get(key);
        if (cached != null) {
            return cached;
        }

        String result = EsmNamespaceExtensions.namespaceElementFqName(
                (hu.blackbelt.judo.meta.esm.namespace.NamespaceElement) self.eContainer())
                + "::" + self.getName();
        FQNAME_CACHE.put(key, result);
        return result;
    }

    /**
     * Check if inline create is supported.
     *
     * @param self the relation feature
     * @param esmUtils the ESM utility instance
     * @return true if inline create is supported
     */
    @Cached
    public static boolean isInlineCreateSupported(RelationFeature self, EsmUtils esmUtils) {
        if (self.getRelationKind() == RelationKind.COMPOSITION && esmUtils.isCreateSupported(self)) {
            return true;
        } else if (self.getRelationKind() == RelationKind.AGGREGATION) {
            if (self.getMemberType() == MemberType.MAPPED
                    && self.getBinding() != null
                    && self.getBinding().getRelationKind() == RelationKind.COMPOSITION
                    && esmUtils.isCreateSupported(self)) {
                return true;
            } else if (isInlineTransientRelation(self)) {
                return true;
            } else if (self.getStaticCreateAccess() != null
                    && isCreateAllowed(self.getStaticCreateAccess())) {
                // Check if target is TransferObjectType with form defined
                Class target = self.getStaticCreateAccess().getTarget();
                if (target instanceof TransferObjectType) {
                    return EsmClassExtensions.isFormDefined((TransferObjectType) target);
                }
            }
        }
        return false;
    }

    /**
     * Check if add operation is supported.
     *
     * @param self the relation feature
     * @param esmUtils the ESM utility instance
     * @return true if add is supported
     */
    @Cached
    public static boolean isAddSupported(RelationFeature self, EsmUtils esmUtils) {
        return esmUtils.isAddReferenceSupported(self) || (
                self.getUpper() != 1
                        && (self.getLower() < self.getUpper() || self.getUpper() == -1)
                        && !isDerived(self)
                        && !isComposition(self)
                        && isMapped(self.getTarget())
        );
    }

    /**
     * Check if set operation is supported.
     *
     * @param self the relation feature
     * @param esmUtils the ESM utility instance
     * @return true if set is supported
     */
    @Cached
    public static boolean isSetSupported(RelationFeature self, EsmUtils esmUtils) {
        return !isComposition(self) && (esmUtils.isSetReferenceSupported(self) || (
                self.getUpper() == 1
                        && !isDerived(self)
                        && isMapped(self.getTarget())
        ));
    }

    /**
     * Check if unset operation is supported.
     *
     * @param self the relation feature
     * @param esmUtils the ESM utility instance
     * @return true if unset is supported
     */
    @Cached
    public static boolean isUnsetSupported(RelationFeature self, EsmUtils esmUtils) {
        return !isComposition(self) && (esmUtils.isUnsetReferenceSupported(self) || (
                self.getUpper() == 1
                        && !isDerived(self)
                        && isMapped(self.getTarget())
        ));
    }

    /**
     * Check if remove operation is supported.
     *
     * @param self the relation feature
     * @param esmUtils the ESM utility instance
     * @return true if remove is supported
     */
    @Cached
    public static boolean isRemoveSupported(RelationFeature self, EsmUtils esmUtils) {
        return esmUtils.isRemoveReferenceSupported(self) || (
                self.getUpper() != 1
                        && (self.getLower() < self.getUpper() || self.getUpper() == -1)
                        && !isDerived(self)
                        && !isComposition(self)
                        && isMapped(self.getTarget())
        );
    }

    /**
     * Check if get range operation is supported.
     *
     * @param self the relation feature
     * @param esmUtils the ESM utility instance
     * @return true if get range is supported
     */
    @Cached
    public static boolean isGetRangeSupported(RelationFeature self, EsmUtils esmUtils) {
        return isAddSupported(self, esmUtils) || isSetSupported(self, esmUtils);
    }

    /**
     * Check if template operation is supported.
     *
     * @param self the relation feature
     * @param esmUtils the ESM utility instance
     * @return true if template is supported
     */
    @Cached
    public static boolean isTemplateSupported(RelationFeature self, EsmUtils esmUtils) {
        // getTemplateSupported requires TransferObjectType, check target
        Class target = self.getTarget();
        if (target instanceof TransferObjectType) {
            return esmUtils.isGetTemplateSupported((TransferObjectType) target);
        }
        return false;
    }

    /**
     * Check if update operation is supported.
     *
     * @param self the relation feature
     * @return true if update is supported
     */
    @Cached
    public static boolean isUpdateSupported(RelationFeature self) {
        Class target = self.getTarget();
        if (target instanceof TransferObjectType) {
            TransferObjectType tot = (TransferObjectType) target;
            return tot.getMapping() != null
                    && self.isUpdateAllowed()
                    && self.getMemberType() != MemberType.TRANSIENT;
        }
        return false;
    }

    /**
     * Check if delete operation is supported.
     *
     * @param self the relation feature
     * @return true if delete is supported
     */
    @Cached
    public static boolean isDeleteSupported(RelationFeature self) {
        Class target = self.getTarget();
        if (target instanceof TransferObjectType) {
            TransferObjectType tot = (TransferObjectType) target;
            return tot.getMapping() != null
                    && self.isDeleteAllowed()
                    && (self.getLower() < self.getUpper() || self.getUpper() == -1)
                    && self.getMemberType() != MemberType.TRANSIENT;
        }
        return false;
    }

    // Helper methods

    /**
     * Check if relation is an inline transient relation.
     * ETL: return not self.target.isMapped() and self.memberType == TRANSIENT
     */
    private static boolean isInlineTransientRelation(RelationFeature self) {
        // ETL requires BOTH: target is not mapped AND memberType is TRANSIENT
        return !isMapped(self.getTarget()) && self.getMemberType() == MemberType.TRANSIENT;
    }

    private static boolean isCreateAllowed(Object access) {
        // Check if access allows create
        if (access instanceof hu.blackbelt.judo.meta.esm.accesspoint.Access) {
            return ((hu.blackbelt.judo.meta.esm.accesspoint.Access) access).isCreateAllowed();
        }
        return false;
    }

    /**
     * Check if a class is mapped (has mapping defined).
     * Class.isMapped() is the correct method, not isIsMapped().
     */
    private static boolean isMapped(Class clazz) {
        return clazz.isMapped();
    }
}
