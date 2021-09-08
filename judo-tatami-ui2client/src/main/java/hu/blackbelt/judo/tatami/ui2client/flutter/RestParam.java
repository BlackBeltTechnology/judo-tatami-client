package hu.blackbelt.judo.tatami.ui2client.flutter;

import java.util.Objects;

public class RestParam {
    private final String type;
    private final String name;

    public RestParam(String type, String name) {
        this.type = type;
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RestParam)) return false;
        RestParam restParam = (RestParam) o;
        return getType().equals(restParam.getType()) && getName().equals(restParam.getName());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getType(), getName());
    }
}
