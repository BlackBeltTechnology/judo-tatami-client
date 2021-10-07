package hu.blackbelt.judo.tatami.esm2ui;

import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.LayoutType;

import java.util.Set;

public interface LayoutTypeResolver {

    Set<LayoutType> getLayoutsForApplication(Application application);

}
