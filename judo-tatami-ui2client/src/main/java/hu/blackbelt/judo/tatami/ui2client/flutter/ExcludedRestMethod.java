package hu.blackbelt.judo.tatami.ui2client.flutter;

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
