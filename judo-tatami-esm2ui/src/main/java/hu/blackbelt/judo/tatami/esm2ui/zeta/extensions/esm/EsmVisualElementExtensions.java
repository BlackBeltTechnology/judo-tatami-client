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

import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.*;
import hu.blackbelt.judo.meta.ui.CheckboxSelection;
import hu.blackbelt.judo.meta.ui.TableRepresentation;
import hu.blackbelt.judo.zeta.annotation.Cached;
import hu.blackbelt.judo.zeta.annotation.ExtensionMethod;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.xmi.XMIResource;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Extension methods for ESM VisualElement elements.
 * Equivalent to operations/esm/ui/visualElement.eol
 */
@ExtensionMethod(VisualElement.class)
public class EsmVisualElementExtensions {

    /**
     * Local cache for fqName results to avoid repeated computation.
     * Uses identity-based key (System.identityHashCode) to ensure proper caching
     * even if equals/hashCode are overridden on EMF objects.
     *
     * <p>This cache is necessary because direct static calls to fqName() bypass
     * the @Cached annotation which only works through ExtensionMethodRegistry.invoke().</p>
     */
    private static final Map<Integer, String> FQNAME_CACHE = new ConcurrentHashMap<>();

    /**
     * Clear the fqName cache. Call this at the start of each transformation.
     */
    public static void clearCache() {
        FQNAME_CACHE.clear();
    }

    public EsmVisualElementExtensions() {
        // Required by Zeta framework
    }

    /**
     * Get the UI label for a visual element.
     * If no label is defined, generates one from the name using camelCase splitting.
     *
     * @param self the visual element
     * @return the label string
     */
    @Cached
    public static String getUiLabel(VisualElement self) {
        String lab = self.getLabel();
        if (lab == null && self.getName() != null) {
            // Convert camelCase to space-separated words
            String name = self.getName();
            if (!name.isEmpty()) {
                name = Character.toUpperCase(name.charAt(0)) + name.substring(1);
            }
            return name.replaceAll(
                    "(?<=[A-Z])(?=[A-Z][a-z])|" +
                    "(?<=[^A-Z])(?=[A-Z])|" +
                    "(_)|" +
                    "(?<=[A-Za-z \\u0080-\\u9fff])(?=[^A-Za-z \\u0080-\\u9fff])",
                    " ");
        }
        return lab != null ? lab : "";
    }

    /**
     * Get the transfer object type containing this visual element.
     *
     * @param self the visual element
     * @return the containing transfer object type or null
     */
    @Cached
    public static TransferObjectType getTransferObjectType(VisualElement self) {
        EObject container = self.eContainer();
        while (container != null && !(container instanceof TransferObjectType)) {
            container = container.eContainer();
        }
        return (TransferObjectType) container;
    }

    /**
     * Get the ID of a visual element from its resource.
     *
     * @param self the visual element
     * @return the ID or null
     */
    @Cached
    public static String getID(VisualElement self) {
        Resource resource = self.eResource();
        if (resource instanceof XMIResource) {
            return ((XMIResource) resource).getID(self);
        }
        return null;
    }

    /**
     * Get the fully qualified name of a visual element.
     * This recursively includes parent names, whether the parent is a VisualElement
     * or a TransferObjectType (e.g., EntityType). When the container is a TransferObjectType,
     * we use namespaceElementFqName() to include the full package hierarchy.
     *
     * Special case: TableOperation returns just the container's fqName (skipping itself)
     * to match ETL behavior where TableOperation.fqName() returns eContainer.fqName().
     *
     * @param self the visual element
     * @return the fully qualified name (e.g., "services::package::Class::Form::field")
     */
    @Cached
    public static String fqName(VisualElement self) {
        // Use identity hash for cache key to avoid issues with overridden equals/hashCode
        int key = System.identityHashCode(self);
        String cached = FQNAME_CACHE.get(key);
        if (cached != null) {
            return cached;
        }

        String result = computeFqName(self);
        FQNAME_CACHE.put(key, result);
        return result;
    }

    /**
     * Compute the fully qualified name (internal method without caching).
     */
    private static String computeFqName(VisualElement self) {
        // Special case: TableOperation returns just the container's fqName (skipping itself)
        // This matches ETL: operation ESM!esm::ui::TableOperation fqName() { return self.eContainer.fqName(); }
        if (self instanceof TableOperation) {
            EObject container = self.eContainer();
            if (container instanceof VisualElement) {
                return fqName((VisualElement) container);
            }
            return "";
        }

        String fqName = self.getName();
        EObject container = self.eContainer();
        if (container instanceof VisualElement) {
            fqName = fqName((VisualElement) container) + "::" + self.getName();
        } else if (container instanceof hu.blackbelt.judo.meta.esm.accesspoint.ActorType) {
            // For MenuItems contained by ActorType
            // ETL: ActorType.fqName() returns self.name
            hu.blackbelt.judo.meta.esm.accesspoint.ActorType actor =
                (hu.blackbelt.judo.meta.esm.accesspoint.ActorType) container;
            fqName = actor.getName() + "::" + self.getName();
        } else if (container instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType) {
            // For views/forms/tables contained by TransferObjectType (EntityType, etc.)
            // Use namespaceElementFqName to get full package path like ETL does
            hu.blackbelt.judo.meta.esm.structure.TransferObjectType tot =
                (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) container;
            fqName = EsmNamespaceExtensions.namespaceElementFqName(tot) + "::" + self.getName();
        }
        return fqName;
    }

    /**
     * Check if visual element has a label.
     *
     * @param self the visual element
     * @return true if has non-empty label
     */
    @Cached
    public static boolean hasLabel(VisualElement self) {
        return self.getLabel() != null && !self.getLabel().trim().isEmpty();
    }

    /**
     * Check if visual element has an icon.
     *
     * @param self the visual element
     * @return true if has non-empty icon name
     */
    @Cached
    public static boolean hasIcon(VisualElement self) {
        return self.getIconName() != null && !self.getIconName().trim().isEmpty();
    }

    /**
     * Get the container type name.
     *
     * @param self the visual element
     * @return the container type name
     */
    @Cached
    public static String getContainerType(VisualElement self) {
        EObject root = getRoot(self);
        if (root instanceof TransferObjectForm) {
            return "TransferObjectForm";
        } else if (root instanceof TransferObjectView) {
            return "TransferObjectView";
        } else if (root instanceof TransferObjectTable) {
            return "TransferObjectTable";
        }
        return "----";
    }

    /**
     * Check if visual element is in a card (has frame ancestor).
     *
     * @param self the visual element
     * @return true if in card
     */
    @Cached
    public static boolean isInCard(VisualElement self) {
        if (self instanceof TabBar) {
            EObject container = self.eContainer();
            if (container instanceof Container) {
                return isInCard((Container) container) || ((Container) container).isFrame();
            }
        } else if (self.eContainer() instanceof ActionGroup) {
            EObject grandparent = self.eContainer().eContainer();
            if (grandparent instanceof Container) {
                return isInCard((Container) grandparent) || ((Container) grandparent).isFrame();
            }
        } else if (self.eContainer() instanceof Container) {
            Container container = (Container) self.eContainer();
            return isInCard(container) || container.isFrame();
        }
        return false;
    }

    /**
     * Get the checkbox selection UI enum value.
     *
     * @param self the tabular element
     * @return the checkbox selection enum
     */
    @Cached
    public static CheckboxSelection getCheckboxSelection(Tabular self) {
        if (self.getCheckboxSelection() == hu.blackbelt.judo.meta.esm.ui.CheckboxSelection.ENABLED) {
            return CheckboxSelection.ENABLED;
        } else if (self.getCheckboxSelection() == hu.blackbelt.judo.meta.esm.ui.CheckboxSelection.DISABLED) {
            return CheckboxSelection.DISABLED;
        } else if (self.getCheckboxSelection() == hu.blackbelt.judo.meta.esm.ui.CheckboxSelection.AUTO) {
            return CheckboxSelection.AUTO;
        }
        return CheckboxSelection.AUTO;
    }

    /**
     * Get the create button icon name for a tabular.
     *
     * @param self the tabular element
     * @return the icon name
     */
    @Cached
    public static String getCreateButtonIconName(Tabular self) {
        if (self.isIsInlineEditable()) {
            return "table-plus";
        }
        return "note-add";
    }

    /**
     * Get the table representation for a tabular reference field.
     *
     * @param self the tabular reference field
     * @return the table representation enum
     */
    @Cached
    public static TableRepresentation getTableRepresentation(TabularReferenceField self) {
        if ("tag".equals(self.getRepresentationComponent())) {
            return TableRepresentation.TAG;
        } else if ("card".equals(self.getRepresentationComponent())) {
            return TableRepresentation.CARD;
        }
        return TableRepresentation.TABLE;
    }

    /**
     * Get the table representation for a transfer object table.
     *
     * @param self the transfer object table
     * @return the table representation enum
     */
    @Cached
    public static TableRepresentation getTableRepresentation(TransferObjectTable self) {
        if ("card".equals(self.getRepresentationComponent())) {
            return TableRepresentation.CARD;
        }
        return TableRepresentation.TABLE;
    }

    /**
     * Get the root visual element.
     *
     * @param self the visual element
     * @return the root element
     */
    private static EObject getRoot(VisualElement self) {
        EObject current = self;
        while (current.eContainer() instanceof VisualElement) {
            current = current.eContainer();
        }
        return current;
    }
}
