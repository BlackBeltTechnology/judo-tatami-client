package hu.blackbelt.judo.tatami.ui2client.flutter;

import hu.blackbelt.judo.meta.ui.data.ClassBehaviourType;
import hu.blackbelt.judo.meta.ui.data.ClassType;

import java.util.*;

public class RestMethod {
    private final String path;
    private final String methodType;
    private final String returnType;
    private final String name;
    private final ClassType forClass;
    private final ClassBehaviourType behaviour;
    private final List<RestParam> params = new ArrayList<>();
    private final List<RestParam> namedParams = new ArrayList<>();

    RestMethod(String returnType, String name, ClassType forClass, ClassBehaviourType behaviour, String path, String methodType) {
        this.returnType = returnType;
        this.name = name;
        this.forClass = forClass;
        this.behaviour = behaviour;
        this.path = path;
        this.methodType = methodType;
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

    public ClassType getForClass() {
        return forClass;
    }

    public ClassBehaviourType getBehaviour() {
        return behaviour;
    }

    public String getPath() {
        return path;
    }

    public String getMethodType() {
        return methodType;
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
        return getPath().equals(that.getPath()) && getMethodType().equals(that.getMethodType()) && getReturnType().equals(that.getReturnType()) && getName().equals(that.getName()) && getForClass().equals(that.getForClass()) && getBehaviour() == that.getBehaviour() && getParams().equals(that.getParams()) && getNamedParams().equals(that.getNamedParams());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getPath(), getMethodType(), getReturnType(), getName(), getForClass(), getBehaviour(), getParams(), getNamedParams());
    }
}
