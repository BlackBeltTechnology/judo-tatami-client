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

import hu.blackbelt.judo.meta.ui.*;
import hu.blackbelt.judo.zeta.annotation.ExtensionMethod;

/**
 * Extension methods for UI ActionDefinition elements.
 * Equivalent to operations/ui/actionDefinition.eol
 */
@ExtensionMethod(ActionDefinition.class)
public class UiActionDefinitionExtensions {

    public UiActionDefinitionExtensions() {
        // Required by Zeta framework
    }

    /**
     * Resolve the action name anchor based on action type.
     *
     * @param self the action definition
     * @param type optional type prefix
     * @return the resolved action name
     */
    public static String resolveActionNameAnchor(ActionDefinition self, String type) {
        String typeName = type != null ? type : "";
        String actionName = "Action";

        if (self instanceof CreateActionDefinition) {
            actionName = "Create";
        } else if (self instanceof BackActionDefinition) {
            actionName = "Back";
        } else if (self instanceof OpenPageActionDefinition) {
            actionName = "OpenPage";
        } else if (self instanceof OpenCreateFormActionDefinition) {
            actionName = "OpenCreateForm";
        } else if (self instanceof InlineCreateRowActionDefinition) {
            actionName = "InlineCreateRow";
        } else if (self instanceof OpenOperationInputFormActionDefinition) {
            actionName = "OpenOperationInputForm";
        } else if (self instanceof OpenAddSelectorActionDefinition) {
            actionName = "OpenAddSelector";
        } else if (self instanceof OpenSetSelectorActionDefinition) {
            actionName = "OpenSetSelector";
        } else if (self instanceof OpenOperationInputSelectorActionDefinition) {
            actionName = "OpenOperationInputSelector";
        } else if (self instanceof OpenSelectorActionDefinition) {
            actionName = "OpenSelector";
        } else if (self instanceof AddActionDefinition) {
            actionName = "Add";
        } else if (self instanceof RemoveActionDefinition) {
            actionName = "Remove";
        } else if (self instanceof BulkRemoveActionDefinition) {
            actionName = "BulkRemove";
        } else if (self instanceof DeleteActionDefinition) {
            actionName = "Delete";
        } else if (self instanceof BulkDeleteActionDefinition) {
            actionName = "BulkDelete";
        } else if (self instanceof SetActionDefinition) {
            actionName = "Set";
        } else if (self instanceof ClearActionDefinition) {
            actionName = "Clear";
        } else if (self instanceof UnsetActionDefinition) {
            actionName = "Unset";
        } else if (self instanceof RefreshActionDefinition) {
            actionName = "Refresh";
        } else if (self instanceof SelectorRangeActionDefinition) {
            actionName = "Range";
        } else if (self instanceof AutocompleteRangeActionDefinition) {
            actionName = "AutocompleteRange";
        } else if (self instanceof FilterActionDefinition) {
            actionName = "Filter";
        } else if (self instanceof InputSelectorCallOperationActionDefinition) {
            actionName = "InputSelectorCallOperation";
        } else if (self instanceof InputFormCallOperationActionDefinition) {
            actionName = "InputFormCallOperation";
        } else if (self instanceof ParameterlessCallOperationActionDefinition) {
            actionName = "ParameterlessCallOperation";
        } else if (self instanceof PreFetchActionDefinition) {
            actionName = "PreFetch";
        }

        return typeName + actionName;
    }
}
