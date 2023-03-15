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

import java.util.*;

public class RestMethod {
    private final String path;
    private final String methodType;
    private final String returnType;
    private final String wrappedReturnType;
    private final String name;
    private final ClassType forClass;
    private final String behaviour;
    private final List<RestParam> params = new ArrayList<>();
    private final List<RestParam> namedParams = new ArrayList<>();

    RestMethod(String returnType, String name, ClassType forClass, String behaviour, String path, String methodType, String wrappedReturnType) {
        this.returnType = returnType;
        this.name = name;
        this.forClass = forClass;
        this.behaviour = behaviour;
        this.path = path;
        this.methodType = methodType;
        this.wrappedReturnType = wrappedReturnType;
    }

    public String getReturnType() {
        return returnType;
    }

    public String getWrappedReturnType() {
        return wrappedReturnType;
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

    public String getBehaviour() {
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
        return getPath().equals(that.getPath()) && getMethodType().equals(that.getMethodType()) && getReturnType().equals(that.getReturnType()) && getWrappedReturnType().equals(that.getWrappedReturnType()) && getName().equals(that.getName()) && getForClass().equals(that.getForClass()) && getBehaviour().equals(that.getBehaviour()) && getParams().equals(that.getParams()) && getNamedParams().equals(that.getNamedParams());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getPath(), getMethodType(), getReturnType(), getWrappedReturnType(), getName(), getForClass(), getBehaviour(), getParams(), getNamedParams());
    }
}
