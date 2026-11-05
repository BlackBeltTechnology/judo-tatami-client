package hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.ui;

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

import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.meta.ui.PageContainerType;
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.meta.ui.data.RelationType;
import hu.blackbelt.judo.zeta.annotation.Cached;
import hu.blackbelt.judo.zeta.annotation.ExtensionMethod;

/**
 * Extension methods for UI PageDefinition elements.
 * Equivalent to operations/ui/pageDefinition.eol
 */
@ExtensionMethod(PageDefinition.class)
public class UiPageDefinitionExtensions {

    public UiPageDefinitionExtensions() {
        // Required by Zeta framework
    }

    /**
     * Check if page has instance actions.
     *
     * @param self the page definition
     * @return true if has instance actions
     */
    @Cached
    public static boolean hasInstanceActions(PageDefinition self) {
        RelationType relationType = getRelationType(self);
        if (relationType == null) {
            return false;
        }
        return !relationType.isIsAccess()
                || relationType.getIsCreatable()
                || relationType.getIsSetable()
                || relationType.getIsUnsetable()
                || relationType.getIsAddable();
    }

    /**
     * Check if page is a table page.
     * Determines this based on the container's type.
     *
     * @param self the page definition
     * @return true if table page
     */
    @Cached
    public static boolean isTablePage(PageDefinition self) {
        PageContainer container = self.getContainer();
        if (container == null) {
            return false;
        }
        
        PageContainerType containerType = container.getType();
        if (containerType == PageContainerType.TABLE) {
            return true;
        }
        
        // Check if dashboard with collection relation
        if (containerType == PageContainerType.VIEW) {
            var dataElement = self.getDataElement();
            if (dataElement instanceof RelationType) {
                RelationType relationType = (RelationType) dataElement;
                return relationType.isIsCollection();
            }
        }
        
        return false;
    }

    /**
     * Get the relation type for a page definition.
     *
     * @param self the page definition
     * @return the relation type or null
     */
    private static RelationType getRelationType(PageDefinition self) {
        var dataElement = self.getDataElement();
        if (dataElement instanceof RelationType) {
            return (RelationType) dataElement;
        }
        return null;
    }
}
