package hu.blackbelt.judo.tatami.ui2client.flutter;

import java.util.*;

public class RestMethod {
    private final String returnType;
    private final String name;
    private final List<RestParam> params = new ArrayList<>();
    private final List<RestParam> namedParams = new ArrayList<>();

    RestMethod(String returnType, String name) {
        this.returnType = returnType;
        this.name = name;
    }

    public String getReturnType() {
        return returnType;
    }

    public String getName() {
        return name;
    }

    public List<RestParam> getParams() {
        return params;
    }

    public List<RestParam> getNamedParams() {
        return namedParams;
    }

    public void addParam(String type, String name) {
        this.params.add(new RestParam(type, name));
    }

    public void addNamedParam(String type, String name) {
        this.namedParams.add(new RestParam(type, name));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RestMethod)) return false;
        RestMethod that = (RestMethod) o;
        return getReturnType().equals(that.getReturnType())
                && getName().equals(that.getName())
                && getParams().equals(that.getParams())
                && getNamedParams().equals(that.getNamedParams());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getReturnType(), getName(), getParams(), getNamedParams());
    }
}
