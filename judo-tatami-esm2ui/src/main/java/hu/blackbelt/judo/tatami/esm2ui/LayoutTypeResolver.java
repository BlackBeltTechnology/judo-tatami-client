package hu.blackbelt.judo.tatami.esm2ui;

import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.LayoutType;

import java.util.List;

public interface LayoutTypeResolver {

    List<LayoutType> getLayoutsForApplication(Application application);

}
