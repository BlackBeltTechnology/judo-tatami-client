package hu.blackbelt.judo.tatami.esm2ui.zeta;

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

import hu.blackbelt.judo.meta.esm.ui.MenuItem;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.Container;
import hu.blackbelt.judo.meta.ui.NavigationController;
import hu.blackbelt.judo.meta.ui.NavigationItem;
import hu.blackbelt.judo.meta.ui.UiPackage;
import hu.blackbelt.judo.meta.ui.data.DataType;
import hu.blackbelt.judo.zeta.transformation.core.ElementResolutionCache;
import hu.blackbelt.judo.zeta.transformation.core.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.deferred.DeferredEObject;
import org.eclipse.emf.common.util.ECollections;
import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Puts {@code Container.children}, {@code NavigationController.items} and {@code NavigationItem.items} of the
 * application transformed by one {@link TransformationContext} into the order ETL produces.
 *
 * <p>ETL ({@code esmToUi.etl} post block) sorts exactly these three lists with a stable {@code sortBy} on a position
 * recorded per source element: the 1-based index of an ESM component in its own {@code Container.components}, the
 * 0-based index of an ESM menu item in its (group's or actor's) {@code menuItems}, and 0 for everything without
 * such a source (synthesized elements). This class derives the same position from the Zeta trace after the rules
 * ran, so the 31 add sites stay untouched. Ties keep creation order (stable sort), which matches ETL for the pos-0
 * siblings; a creation-order gap is fixed at the creating rule, never here.</p>
 *
 * <p>Only lists owned by the {@code eContainer()} of a target traced in the given context are sorted, i.e. the
 * current actor's application; other actors' applications are not touched. Each list is sorted once.</p>
 *
 * <p>{@code Application.dataTypes} is put into a run-independent order as well (name, class, rule-based XMI id):
 * its creation order follows the rule order, and the registry discovers the rule methods of a transformation class
 * in the (JVM run dependent) order of {@code Class.getDeclaredMethods()}. ETL does not sort it; the list is not
 * order-significant and the order only has to be the same in every run.</p>
 */
public final class Esm2UiCanonicalOrder {

    private static final Logger log = LoggerFactory.getLogger(Esm2UiCanonicalOrder.class);

    private Esm2UiCanonicalOrder() {
    }

    /**
     * Sorts the three ordered UI lists owned by the parents of the targets traced in {@code ctx}.
     *
     * @param ctx context of the finished rule pass of one actor (trace mappings)
     * @return number of lists whose order changed
     */
    public static int apply(TransformationContext ctx) {
        Map<EObject, Integer> positionByTarget = new IdentityHashMap<>();
        Map<EObject, Boolean> ambiguousLogged = new IdentityHashMap<>();
        // Owners are sorted independently of each other, so the encounter order does not matter.
        Map<EObject, Boolean> owners = new IdentityHashMap<>();
        List<EObject> ownerList = new ArrayList<>();
        Map<EObject, Boolean> dataTypeOwners = new IdentityHashMap<>();
        List<Application> dataTypeOwnerList = new ArrayList<>();

        for (ElementResolutionCache.TraceEntry entry : ctx.getElementResolutionCache().getAllMappings()) {
            if (entry.getSource() == null || entry.getTarget() == null) {
                continue;
            }
            EObject source = DeferredEObject.unwrap(entry.getSource());
            EObject target = DeferredEObject.unwrap(entry.getTarget());
            if (target == null || source == null) {
                continue;
            }
            EObject parent = target.eContainer();
            if (parent instanceof Application && target.eContainmentFeature() == UiPackage.Literals.APPLICATION__DATA_TYPES
                    && dataTypeOwners.put(parent, Boolean.TRUE) == null) {
                dataTypeOwnerList.add((Application) parent);
            }
            if (parent == null || !isOrderedList(target)) {
                continue;
            }
            if (owners.put(parent, Boolean.TRUE) == null) {
                ownerList.add(parent);
            }
            Integer position = qualifyingPosition(source, target);
            if (position == null) {
                continue;
            }
            Integer previous = positionByTarget.get(target);
            if (previous == null) {
                positionByTarget.put(target, position);
            } else if (!previous.equals(position)) {
                // Order-independent: the smallest position wins. A target with several qualifying sources of
                // different positions has no ETL counterpart (ETL: one creating source per target).
                if (ambiguousLogged.put(target, Boolean.TRUE) == null) {
                    log.warn("Ambiguous canonical position {} (positions {} and {})",
                            describe(ctx, target), previous, position);
                }
                positionByTarget.put(target, Math.min(previous, position));
            }
        }

        Comparator<EObject> byPosition = Comparator.comparingInt(e -> positionByTarget.getOrDefault(e, 0));

        int changed = 0;
        for (EObject owner : ownerList) {
            EList<? extends EObject> list = orderedListOf(owner);
            if (list == null || list.size() < 2) {
                continue;
            }
            @SuppressWarnings("unchecked")
            EList<EObject> sortable = (EList<EObject>) list;
            List<EObject> before = new ArrayList<>(sortable);
            ECollections.sort(sortable, byPosition);
            if (!before.equals(sortable)) {
                changed++;
            }
        }
        Comparator<DataType> dataTypeOrder = Comparator
                .comparing((DataType t) -> t.getName() == null ? "" : t.getName())
                .thenComparing(t -> t.eClass().getName())
                .thenComparing(t -> {
                    String id = ctx.getPendingXmiId(t);
                    return id == null ? "" : id;
                });
        for (Application application : dataTypeOwnerList) {
            List<DataType> before = new ArrayList<>(application.getDataTypes());
            ECollections.sort(application.getDataTypes(), dataTypeOrder);
            if (!before.equals(application.getDataTypes())) {
                changed++;
            }
        }
        log.debug("Canonical UI order: {} lists checked, {} reordered", ownerList.size() + dataTypeOwnerList.size(), changed);
        return changed;
    }

    /** True when {@code child} sits in one of the three lists ETL sorts. */
    private static boolean isOrderedList(EObject child) {
        EReference feature = child.eContainmentFeature();
        return feature == UiPackage.Literals.CONTAINER__CHILDREN
                || feature == UiPackage.Literals.NAVIGATION_CONTROLLER__ITEMS
                || feature == UiPackage.Literals.NAVIGATION_ITEM__ITEMS;
    }

    private static EList<? extends EObject> orderedListOf(EObject owner) {
        if (owner instanceof Container) {
            return ((Container) owner).getChildren();
        }
        if (owner instanceof NavigationController) {
            return ((NavigationController) owner).getItems();
        }
        if (owner instanceof NavigationItem) {
            return ((NavigationItem) owner).getItems();
        }
        return null;
    }

    /**
     * Position of {@code target} derived from {@code source}, or {@code null} when the source does not qualify:
     * a component of an ESM container (index + 1) for a container child, a menu item (0-based index in its group's
     * or actor's {@code menuItems}) for a navigation item.
     */
    private static Integer qualifyingPosition(EObject source, EObject target) {
        EObject parent = target.eContainer();
        if (parent instanceof Container) {
            EObject sourceParent = source.eContainer();
            if (sourceParent instanceof hu.blackbelt.judo.meta.esm.ui.Container
                    && source.eContainmentFeature() == sourceParent.eClass().getEStructuralFeature("components")) {
                return ((hu.blackbelt.judo.meta.esm.ui.Container) sourceParent).getComponents().indexOf(source) + 1;
            }
            return null;
        }
        if (source instanceof MenuItem) {
            MenuItem item = (MenuItem) source;
            if (item.getMenuGroup() != null) {
                return item.getMenuGroup().getMenuItems().indexOf(item);
            }
            EObject sourceParent = item.eContainer();
            if (sourceParent instanceof hu.blackbelt.judo.meta.esm.accesspoint.ActorType) {
                return ((hu.blackbelt.judo.meta.esm.accesspoint.ActorType) sourceParent).getMenuItems().indexOf(item);
            }
        }
        return null;
    }

    private static String describe(TransformationContext ctx, EObject target) {
        String id = ctx.getPendingXmiId(target);
        if (id != null) {
            return id;
        }
        org.eclipse.emf.ecore.EStructuralFeature name = target.eClass().getEStructuralFeature("name");
        Object value = name == null ? null : target.eGet(name);
        return target.eClass().getName() + (value != null ? " '" + value + "'" : "");
    }
}
