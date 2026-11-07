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

import hu.blackbelt.judo.meta.esm.ui.*;
import hu.blackbelt.judo.zeta.annotation.Cached;
import hu.blackbelt.judo.zeta.annotation.ExtensionMethod;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.xmi.XMIResource;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Extension methods for ESM Container elements.
 * Equivalent to operations/esm/ui/container.eol
 */
@ExtensionMethod(Container.class)
public class EsmContainerExtensions {

    public EsmContainerExtensions() {
        // Required by Zeta framework
    }

    /**
     * Check if component is a query component.
     *
     * @param self the component
     * @return always false for base component
     */
    @Cached
    public static boolean isQueryComponent(Component self) {
        return false;
    }

    /**
     * Get all operation forms from a container recursively.
     *
     * @param self the container
     * @return list of operation forms sorted by name and ID
     */
    @Cached
    public static List<OperationForm> getAllOperationForms(Container self) {
        List<OperationForm> operationForms = new ArrayList<>();

        // From switch views
        for (Component comp : self.getComponents()) {
            if (comp instanceof SwitchView) {
                SwitchView switchView = (SwitchView) comp;
                for (Group tab : switchView.getTabs()) {
                    operationForms.addAll(getAllOperationForms(tab));
                }
            }
        }

        // Direct operation forms with valid parameter pages
        self.getComponents().stream()
                .filter(c -> c instanceof OperationForm)
                .map(c -> (OperationForm) c)
                .filter(EsmContainerExtensions::hasValidParameterPages)
                .forEach(operationForms::add);

        // From nested containers and action groups
        for (Component comp : self.getComponents()) {
            if (comp instanceof ActionGroup) {
                ActionGroup actionGroup = (ActionGroup) comp;
                operationForms.addAll(actionGroup.getActions().stream()
                        .filter(a -> a instanceof OperationForm)
                        .map(a -> (OperationForm) a)
                        .collect(Collectors.toList()));
            } else if (comp instanceof Container) {
                operationForms.addAll(getAllOperationForms((Container) comp));
            }
        }

        // Sort by name + ID
        operationForms.sort(Comparator.comparing(o -> o.getName() + getID(o)));
        return operationForms;
    }

    /**
     * Get all tabular reference fields from a container recursively.
     *
     * @param self the container
     * @return list of tabular reference fields sorted by name and ID
     */
    @Cached
    public static List<TabularReferenceField> getAllTabularReferenceFields(Container self) {
        List<TabularReferenceField> tabularReferenceFields = new ArrayList<>();

        // From switch views
        for (Component comp : self.getComponents()) {
            if (comp instanceof SwitchView) {
                SwitchView switchView = (SwitchView) comp;
                for (Group tab : switchView.getTabs()) {
                    tabularReferenceFields.addAll(getAllTabularReferenceFields(tab));
                }
            }
        }

        // Direct tabular reference fields
        self.getComponents().stream()
                .filter(c -> c instanceof TabularReferenceField)
                .map(c -> (TabularReferenceField) c)
                .forEach(tabularReferenceFields::add);

        // From nested containers
        for (Component comp : self.getComponents()) {
            if (comp instanceof Container) {
                tabularReferenceFields.addAll(getAllTabularReferenceFields((Container) comp));
            }
        }

        // Sort by name + ID
        tabularReferenceFields.sort(Comparator.comparing(t -> t.getName() + getID(t)));
        return tabularReferenceFields;
    }

    /**
     * Check if container is in a card (has frame ancestor).
     *
     * @param self the container
     * @return true if in card
     */
    @Cached
    public static boolean isInCard(Container self) {
        EObject container = self.eContainer();
        if (container instanceof Container) {
            Container parent = (Container) container;
            if (parent.isFrame()) {
                return true;
            }
            return isInCard(parent);
        }
        return false;
    }

    /**
     * Get ID of a performable action.
     *
     * @param self the performable action
     * @return the ID
     */
    @Cached
    public static String getId(PerformableAction self) {
        return getID((EObject) self);
    }

    // Helper methods

    private static boolean hasValidParameterPages(OperationForm form) {
        // Check if operation form has valid parameter pages
        // Implementation depends on OperationForm structure
        return true; // Placeholder
    }

    private static String getID(EObject obj) {
        Resource resource = obj.eResource();
        if (resource instanceof XMIResource) {
            return ((XMIResource) resource).getID(obj);
        }
        return "";
    }
}
