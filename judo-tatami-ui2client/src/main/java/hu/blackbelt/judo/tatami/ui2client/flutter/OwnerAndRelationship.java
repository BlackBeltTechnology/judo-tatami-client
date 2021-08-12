package hu.blackbelt.judo.tatami.ui2client.flutter;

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
