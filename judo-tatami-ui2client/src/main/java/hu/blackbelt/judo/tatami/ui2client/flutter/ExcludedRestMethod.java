package hu.blackbelt.judo.tatami.ui2client.flutter;

/*-
 * #%L
 * Judo :: Tatami :: Ui2Client
 * %%
 * Copyright (C) 2018 - 2023 BlackBelt Technology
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

import java.util.*;

public class ExcludedRestMethod {
    private final String uri;
    private final List<String> fieldNames = new ArrayList<>();

    ExcludedRestMethod(String uri, List<String> fieldNames) {
        this.uri = uri;
        this.fieldNames.addAll(fieldNames);
    }

    public String getUri() {
        return uri;
    }

    public List<String> getFieldNames() {
        return fieldNames;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ExcludedRestMethod)) return false;
        ExcludedRestMethod that = (ExcludedRestMethod) o;
        return getUri().equals(that.getUri()) && getFieldNames().equals(that.getFieldNames());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getUri(), getFieldNames());
    }
}
