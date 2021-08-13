package hu.blackbelt.judo.tatami.ui2client.flutter;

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
