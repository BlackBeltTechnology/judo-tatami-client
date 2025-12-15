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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents the result of comparing two EMF models.
 * Contains a list of differences found during comparison.
 */
public class ComparisonResult {
    
    private final List<String> differences = new ArrayList<>();

    /**
     * Add a difference found during comparison.
     *
     * @param path the path to the element where the difference was found
     * @param message description of the difference
     */
    public void addDifference(String path, String message) {
        differences.add(path + ": " + message);
    }

    /**
     * Check if the compared models are equivalent.
     *
     * @return true if no differences were found, false otherwise
     */
    public boolean isEquivalent() {
        return differences.isEmpty();
    }

    /**
     * Get all differences found during comparison.
     *
     * @return unmodifiable list of difference descriptions
     */
    public List<String> getDifferences() {
        return Collections.unmodifiableList(differences);
    }

    /**
     * Get the number of differences found.
     *
     * @return count of differences
     */
    public int getDifferenceCount() {
        return differences.size();
    }

    @Override
    public String toString() {
        if (isEquivalent()) {
            return "ComparisonResult: Models are equivalent";
        }
        return "ComparisonResult: " + differences.size() + " differences found:\n" +
               String.join("\n", differences);
    }
}
