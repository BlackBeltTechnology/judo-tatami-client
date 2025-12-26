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
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.type.*;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectForm;
import hu.blackbelt.judo.zeta.annotation.Cached;
import hu.blackbelt.judo.zeta.annotation.ExtensionMethod;
import org.eclipse.emf.ecore.EObject;

/**
 * Extension methods for ESM ReferenceTypedElement elements.
 * Equivalent to operations/esm/structure/referenceTypedElement.eol
 */
@ExtensionMethod(ReferenceTypedElement.class)
public class EsmReferenceTypedElementExtensions {

    public EsmReferenceTypedElementExtensions() {
        // Required by Zeta framework
    }

    /**
     * Get the fully qualified name.
     *
     * @param self the reference typed element
     * @return the fully qualified name
     */
    @Cached
    public static String fqName(ReferenceTypedElement self) {
        return EsmNamespaceExtensions.namespaceElementFqName(
                (hu.blackbelt.judo.meta.esm.namespace.NamespaceElement) self.eContainer())
                + "::" + self.getName();
    }

    /**
     * Check if refresh is supported.
     *
     * @param self the reference typed element
     * @return true if target has mapping
     */
    @Cached
    public static boolean isRefreshSupported(ReferenceTypedElement self) {
        return self.getTarget() != null 
                && self.getTarget() instanceof TransferObjectType
                && ((TransferObjectType) self.getTarget()).getMapping() != null;
    }

    /**
     * Check if validate update is supported.
     *
     * @param self the reference typed element
     * @return true if update is supported
     */
    @Cached
    public static boolean isValidateUpdateSupported(ReferenceTypedElement self) {
        return isUpdateSupported(self);
    }

    /**
     * Check if update is supported.
     *
     * @param self the reference typed element
     * @return true if update is supported
     */
    @Cached
    public static boolean isUpdateSupported(ReferenceTypedElement self) {
        return self.getTarget() != null
                && self.getTarget() instanceof TransferObjectType
                && ((TransferObjectType) self.getTarget()).getMapping() != null
                && self.isUpdateAllowed();
    }

    /**
     * Check if create is supported.
     *
     * @param self the reference typed element
     * @param esmUtils ESM utilities
     * @return true if create is supported
     */
    @Cached
    public static boolean isCreateSupported(ReferenceTypedElement self, EsmUtils esmUtils) {
        return esmUtils.isCreateSupported(self)
                || isInlineTransientRelation(self)
                || self.getStaticCreateAccess() != null;
    }

    /**
     * Check if export is supported.
     *
     * @param self the reference typed element
     * @param esmUtils ESM utilities
     * @return true if export is supported
     */
    @Cached
    public static boolean isExportSupported(ReferenceTypedElement self, EsmUtils esmUtils) {
        return esmUtils.isExportSupported(self);
    }

    /**
     * Check if this is an inline transient relation.
     *
     * @param self the reference typed element
     * @return true if inline transient relation
     */
    @Cached
    public static boolean isInlineTransientRelation(ReferenceTypedElement self) {
        return self.getTarget() != null
                && self.getTarget() instanceof TransferObjectType
                && !((TransferObjectType) self.getTarget()).isMapped()
                && self instanceof RelationFeature
                && ((RelationFeature) self).getMemberType() == MemberType.TRANSIENT;
    }

    /**
     * Check if validate create is supported.
     *
     * @param self the reference typed element
     * @param esmUtils ESM utilities
     * @return true if validate create is supported
     */
    @Cached
    public static boolean isValidateCreateSupported(ReferenceTypedElement self, EsmUtils esmUtils) {
        return esmUtils.isValidateCreateSupported(self);
    }

    /**
     * Check if list is supported.
     *
     * @param self the reference typed element
     * @param esmUtils ESM utilities
     * @return true if list is supported
     */
    @Cached
    public static boolean isListSupported(ReferenceTypedElement self, EsmUtils esmUtils) {
        return esmUtils.isListSupported(self);
    }

    /**
     * Check if ordering is supported (has orderable attributes).
     *
     * @param self the reference typed element
     * @return true if order is supported
     */
    @Cached
    public static boolean isOrderSupported(ReferenceTypedElement self) {
        if (self.getTarget() == null 
                || !(self.getTarget() instanceof TransferObjectType)
                || ((TransferObjectType) self.getTarget()).getMapping() == null) {
            return false;
        }

        return ((TransferObjectType) self.getTarget()).getAllAttributes().stream()
                .anyMatch(a -> isOrderableAttribute(a));
    }

    /**
     * Check if filtering is supported (has filterable attributes).
     *
     * @param self the reference typed element
     * @return true if filter is supported
     */
    @Cached
    public static boolean isFilterSupported(ReferenceTypedElement self) {
        if (self.getTarget() == null 
                || !(self.getTarget() instanceof TransferObjectType)
                || ((TransferObjectType) self.getTarget()).getMapping() == null) {
            return false;
        }

        return ((TransferObjectType) self.getTarget()).getAllAttributes().stream()
                .anyMatch(a -> isFilterableAttribute(a));
    }

    /**
     * Check if eager loading should be used.
     *
     * @param self the reference typed element
     * @param root the root element (may be null)
     * @return true if eager loading
     */
    @Cached
    public static boolean isEager(ReferenceTypedElement self, EObject root) {
        if (self instanceof RelationFeature) {
            RelationFeature rf = (RelationFeature) self;
            return rf.getRelationKind() == RelationKind.AGGREGATION
                    || rf.getRelationKind() == RelationKind.COMPOSITION
                    || (root != null && root instanceof TransferObjectForm);
        }
        return root != null && root instanceof TransferObjectForm;
    }

    // Helper methods

    private static boolean isOrderableAttribute(DataFeature attr) {
        // Check if DataFeature is actually a DataMember (which has getMemberType)
        if (!(attr instanceof DataMember)) {
            return false;
        }
        
        DataMember member = (DataMember) attr;
        
        if (member.getMemberType() == MemberType.TRANSIENT) {
            return false;
        }

        if (member.getMemberType() == MemberType.MAPPED) {
            if (member.getBinding() == null 
                    || !(member.getBinding() instanceof DataMember)
                    || ((DataMember) member.getBinding()).getMemberType() == MemberType.TRANSIENT) {
                return false;
            }
        }

        if (member.getMemberType() == MemberType.DERIVED) {
            if (attr.eContainer() instanceof TransferObjectType) {
                TransferObjectType tot = (TransferObjectType) attr.eContainer();
                if (tot.getMapping() == null) {
                    return false;
                }
            }
        }

        Primitive dataType = attr.getDataType();
        return dataType instanceof StringType
                || dataType instanceof NumericType
                || dataType instanceof DateType
                || dataType instanceof TimestampType
                || dataType instanceof TimeType
                || dataType instanceof BooleanType;
    }

    private static boolean isFilterableAttribute(DataFeature attr) {
        // Check if DataFeature is actually a DataMember (which has getMemberType)
        if (!(attr instanceof DataMember)) {
            return false;
        }
        
        DataMember member = (DataMember) attr;
        
        if (member.getMemberType() == MemberType.TRANSIENT) {
            return false;
        }

        if (member.getMemberType() == MemberType.MAPPED) {
            if (member.getBinding() == null 
                    || !(member.getBinding() instanceof DataMember)
                    || ((DataMember) member.getBinding()).getMemberType() == MemberType.TRANSIENT) {
                return false;
            }
        }

        if (member.getMemberType() == MemberType.DERIVED) {
            if (attr.eContainer() instanceof TransferObjectType) {
                TransferObjectType tot = (TransferObjectType) attr.eContainer();
                if (tot.getMapping() == null) {
                    return false;
                }
            }
        }

        Primitive dataType = attr.getDataType();
        return dataType instanceof StringType
                || dataType instanceof NumericType
                || dataType instanceof BooleanType
                || dataType instanceof DateType
                || dataType instanceof EnumerationType
                || dataType instanceof TimestampType
                || dataType instanceof TimeType;
    }
}
