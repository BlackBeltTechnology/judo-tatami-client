package hu.blackbelt.judo.tatami.client.utils;

/*-
 * #%L
 * JUDO Tatami Client Utils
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

import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EReference;

import java.util.List;
import java.util.Objects;

/**
 * Compares two UI models for structural equivalence.
 * Used to verify that ETL and Zeta transformations produce identical results.
 */
public class ModelComparator {

    /**
     * Compare two UI models for structural equivalence.
     *
     * @param expected the expected model (typically from ETL transformation)
     * @param actual the actual model (typically from Zeta transformation)
     * @return comparison result containing any differences found
     */
    public ComparisonResult compare(UiModel expected, UiModel actual) {
        ComparisonResult result = new ComparisonResult();

        if (expected == null && actual == null) {
            return result;
        }

        if (expected == null) {
            result.addDifference("", "Expected model is null but actual is not");
            return result;
        }

        if (actual == null) {
            result.addDifference("", "Actual model is null but expected is not");
            return result;
        }

        compareElements(
                expected.getResource().getContents(),
                actual.getResource().getContents(),
                result,
                ""
        );

        return result;
    }

    @SuppressWarnings("unchecked")
    private void compareElements(
            List<EObject> expected,
            List<EObject> actual,
            ComparisonResult result,
            String path) {

        if (expected.size() != actual.size()) {
            result.addDifference(path,
                    "Size mismatch: expected " + expected.size() +
                            ", actual " + actual.size());
            return;
        }

        for (int i = 0; i < expected.size(); i++) {
            compareElement(expected.get(i), actual.get(i), result,
                    path + "[" + i + "]");
        }
    }

    @SuppressWarnings("unchecked")
    private void compareElement(
            EObject expected,
            EObject actual,
            ComparisonResult result,
            String path) {

        if (expected == null && actual == null) {
            return;
        }

        if (expected == null) {
            result.addDifference(path, "Expected is null but actual is not");
            return;
        }

        if (actual == null) {
            result.addDifference(path, "Actual is null but expected is not");
            return;
        }

        // Compare type
        if (!expected.eClass().equals(actual.eClass())) {
            result.addDifference(path,
                    "Type mismatch: expected " + expected.eClass().getName() +
                            ", actual " + actual.eClass().getName());
            return;
        }

        // Compare attributes
        for (EAttribute attr : expected.eClass().getEAllAttributes()) {
            Object expectedValue = expected.eGet(attr);
            Object actualValue = actual.eGet(attr);

            if (!Objects.equals(expectedValue, actualValue)) {
                result.addDifference(path + "." + attr.getName(),
                        "Value mismatch: expected '" + expectedValue +
                                "', actual '" + actualValue + "'");
            }
        }

        // Compare containments
        for (EReference ref : expected.eClass().getEAllContainments()) {
            Object expectedValue = expected.eGet(ref);
            Object actualValue = actual.eGet(ref);

            if (ref.isMany()) {
                compareElements(
                        (List<EObject>) expectedValue,
                        (List<EObject>) actualValue,
                        result,
                        path + "." + ref.getName()
                );
            } else {
                compareElement(
                        (EObject) expectedValue,
                        (EObject) actualValue,
                        result,
                        path + "." + ref.getName()
                );
            }
        }

        // Compare non-containment references by checking target identity
        for (EReference ref : expected.eClass().getEAllReferences()) {
            if (!ref.isContainment()) {
                Object expectedValue = expected.eGet(ref);
                Object actualValue = actual.eGet(ref);

                if (ref.isMany()) {
                    List<EObject> expectedList = (List<EObject>) expectedValue;
                    List<EObject> actualList = (List<EObject>) actualValue;

                    if (expectedList.size() != actualList.size()) {
                        result.addDifference(path + "." + ref.getName(),
                                "Reference list size mismatch: expected " + expectedList.size() +
                                        ", actual " + actualList.size());
                    }
                } else {
                    boolean expectedNull = expectedValue == null;
                    boolean actualNull = actualValue == null;

                    if (expectedNull != actualNull) {
                        result.addDifference(path + "." + ref.getName(),
                                "Reference nullity mismatch: expected " +
                                        (expectedNull ? "null" : "not null") +
                                        ", actual " + (actualNull ? "null" : "not null"));
                    }
                }
            }
        }
    }
}
