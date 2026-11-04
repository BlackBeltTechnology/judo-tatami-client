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

import hu.blackbelt.judo.meta.esm.structure.RelationKind;
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField;
import hu.blackbelt.judo.zeta.annotation.Cached;
import hu.blackbelt.judo.zeta.annotation.ExtensionMethod;

/**
 * Extension methods for ESM TabularReferenceField elements.
 * Equivalent to operations/esm/ui/tabularReferenceField.eol
 */
@ExtensionMethod(TabularReferenceField.class)
public class EsmTabularReferenceFieldExtensions {

    public EsmTabularReferenceFieldExtensions() {
        // Required by Zeta framework
    }

    /**
     * Check if tabular reference field is displayed as a button.
     *
     * Uses the metamodel's isButton() method which checks:
     * - If representationComponent is null: return isNavigation() (true for ASSOCIATION relations)
     * - If representationComponent is set: return true only if it equals "button"
     *
     * @param self the tabular reference field
     * @return true if the field should be rendered as a button
     */
    @Cached
    public static boolean isButton(TabularReferenceField self) {
        // Delegate to the metamodel's isButton() method to ensure consistency with ETL
        return self.isButton();
    }

    /**
     * Check if tabular reference field is a TABLE type (multi-valued relation).
     *
     * @param self the tabular reference field
     * @return true if the relation is multi-valued (upper bound == -1)
     */
    @Cached
    public static boolean isTableType(TabularReferenceField self) {
        return !isButton(self)
                && self.getRelationFeature() != null
                && self.getRelationFeature().getMember() != null
                && self.getRelationFeature().getMember().getUpper() == -1;
    }

    /**
     * Check if tabular reference field is a LINK type (single-valued relation).
     *
     * @param self the tabular reference field
     * @return true if the relation is single-valued (upper bound == 1)
     */
    @Cached
    public static boolean isLinkType(TabularReferenceField self) {
        return !isButton(self)
                && self.getRelationFeature() != null
                && self.getRelationFeature().getMember() != null
                && self.getRelationFeature().getMember().getUpper() == 1;
    }

    /**
     * Check if tabular reference field is a query component.
     *
     * @param self the tabular reference field
     * @return true if the relation feature member is a query
     */
    @Cached
    public static boolean isQueryComponent(TabularReferenceField self) {
        return self.getRelationFeature() != null
                && self.getRelationFeature().getMember() != null
                && self.getRelationFeature().getMember().isIsQuery();
    }

    /**
     * Check if tabular reference field is available (has non-query columns).
     *
     * @param self the tabular reference field
     * @return true if available
     */
    @Cached
    public static boolean isAvailable(TabularReferenceField self) {
        if (isQueryComponent(self)) {
            return false;
        }
        return self.getColumns().stream()
                .filter(c -> c instanceof hu.blackbelt.judo.meta.esm.ui.DataColumn)
                .map(c -> (hu.blackbelt.judo.meta.esm.ui.DataColumn) c)
                .anyMatch(c -> !EsmDataColumnExtensions.isQueryComponent(c));
    }

    /**
     * Get the relation discriminator string.
     *
     * @param self the tabular reference field
     * @param actorTypeName the actor type name
     * @return the discriminator string
     */
    @Cached
    public static String getRelationDiscriminator(TabularReferenceField self, String actorTypeName) {
        // Get ID from the member (RelationFeature) which is an EObject with XMI ID
        String memberId = getXMIID(self.getRelationFeature().getMember());
        return actorTypeName + "/(esm/" + memberId + ")/RelationFeature";
    }
    
    private static String getXMIID(org.eclipse.emf.ecore.EObject obj) {
        org.eclipse.emf.ecore.resource.Resource resource = obj.eResource();
        if (resource instanceof org.eclipse.emf.ecore.xmi.XMIResource) {
            return ((org.eclipse.emf.ecore.xmi.XMIResource) resource).getID(obj);
        }
        return "";
    }

    /**
     * Get the container discriminator string.
     *
     * @param self the tabular reference field
     * @param actorTypeName the actor type name
     * @return the discriminator string
     */
    @Cached
    public static String getContainerDiscriminator(TabularReferenceField self, String actorTypeName) {
        String rootId = getRootId(self);
        String containerType = EsmVisualElementExtensions.getContainerType(self);
        return actorTypeName + "/(esm/" + rootId + ")/" + containerType;
    }

    /**
     * Get the discriminator string.
     *
     * @param self the tabular reference field
     * @param actorTypeName the actor type name
     * @return the discriminator string
     */
    @Cached
    public static String getDiscriminator(TabularReferenceField self, String actorTypeName) {
        String id = EsmVisualElementExtensions.getID(self);
        return actorTypeName + "/(esm/" + id + ")/TabularReferenceField";
    }

    /**
     * Get the root element ID.
     *
     * @param self the tabular reference field
     * @return the root ID
     */
    private static String getRootId(TabularReferenceField self) {
        var root = self;
        while (root.eContainer() instanceof hu.blackbelt.judo.meta.esm.ui.VisualElement) {
            root = (TabularReferenceField) root.eContainer();
        }
        return EsmVisualElementExtensions.getID(root);
    }
}
