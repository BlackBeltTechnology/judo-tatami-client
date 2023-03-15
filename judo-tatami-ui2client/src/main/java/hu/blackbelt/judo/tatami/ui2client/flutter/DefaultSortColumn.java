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

import java.util.Objects;

public class DefaultSortColumn {
    private final Integer index;
    private final String name;
    private final Boolean asc;

    public DefaultSortColumn(Integer index, String name, Boolean asc) {
        this.index = index;
        this.name = name;
        this.asc = asc;
    }

    public Integer getIndex() {
        return index;
    }

    public String getName() {
        return name;
    }

    public Boolean getAsc() {
        return asc;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DefaultSortColumn)) return false;
        DefaultSortColumn that = (DefaultSortColumn) o;
        return getIndex().equals(that.getIndex()) && getName().equals(that.getName()) && getAsc().equals(that.getAsc());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getIndex(), getName(), getAsc());
    }
}
