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

import hu.blackbelt.judo.meta.esm.ui.MenuOrientation;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.MenuLayout;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.zeta.annotation.Cached;
import hu.blackbelt.judo.zeta.annotation.ExtensionMethod;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Extension methods for UI Application elements.
 * Equivalent to operations/ui/application.eol
 */
@ExtensionMethod(Application.class)
public class UiApplicationExtensions {

    public UiApplicationExtensions() {
        // Required by Zeta framework
    }

    /**
     * Get exposed transfer objects for an application.
     * Includes actor and principal class types and their exposed objects.
     *
     * @param self the application
     * @return set of exposed transfer objects (ClassType)
     */
    @Cached
    public static Set<ClassType> getExposedTransferObjects(Application self) {
        Set<ClassType> collected = new LinkedHashSet<>();

        // Find actor class type
        ClassType actor = self.getDataElements().stream()
                .filter(d -> d instanceof ClassType)
                .map(d -> (ClassType) d)
                .filter(ClassType::isIsActor)
                .findFirst()
                .orElse(null);

        // Find principal class type
        ClassType principal = self.getDataElements().stream()
                .filter(d -> d instanceof ClassType)
                .map(d -> (ClassType) d)
                .filter(ClassType::isIsPrincipal)
                .findFirst()
                .orElse(null);

        if (actor != null) {
            collected.add(actor);
            collectExposedTransferObjects(actor, collected);
        }

        if (principal != null) {
            collected.add(principal);
            collectExposedTransferObjects(principal, collected);
        }

        return collected;
    }

    /**
     * Recursively collect exposed transfer objects from a class type.
     *
     * @param classType the class type to start from
     * @param collected the collection to add to
     */
    private static void collectExposedTransferObjects(ClassType classType, Set<ClassType> collected) {
        // Collect from relations
        classType.getRelations().stream()
                .filter(r -> r.getTarget() != null)
                .forEach(r -> {
                    ClassType target = r.getTarget();
                    if (!collected.contains(target)) {
                        collected.add(target);
                        collectExposedTransferObjects(target, collected);
                    }
                });
    }

    /**
     * Convert ESM MenuOrientation to UI MenuLayout.
     *
     * @param orientation the ESM menu orientation
     * @return the UI menu layout
     */
    public static MenuLayout asMenuLayout(MenuOrientation orientation) {
        if (orientation == MenuOrientation.HORIZONTAL) {
            return MenuLayout.HORIZONTAL;
        }
        return MenuLayout.VERTICAL;
    }
}
