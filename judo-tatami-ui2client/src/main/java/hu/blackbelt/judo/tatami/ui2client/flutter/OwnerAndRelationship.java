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

import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.RelationType;

import java.util.Objects;

public class OwnerAndRelationship {
    private final ClassType owner;
    private final RelationType relationship;

    public OwnerAndRelationship(ClassType owner, RelationType relationship) {
        this.owner = owner;
        this.relationship = relationship;
    }

    public ClassType getOwner() {
        return owner;
    }

    public RelationType getRelationship() {
        return relationship;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof OwnerAndRelationship)) return false;
        OwnerAndRelationship that = (OwnerAndRelationship) o;
        return getOwner().equals(that.getOwner()) && getRelationship().equals(that.getRelationship());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getOwner(), getRelationship());
    }
}
