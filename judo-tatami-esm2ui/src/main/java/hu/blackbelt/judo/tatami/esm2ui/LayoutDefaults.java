package hu.blackbelt.judo.tatami.esm2ui;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import hu.blackbelt.judo.meta.ui.LayoutType;
import hu.blackbelt.judo.meta.ui.util.builder.UiBuilders;
import lombok.Builder;
import lombok.Getter;


@Getter
@Builder
public class LayoutDefaults {
    public static LayoutType mobile() {
        return UiBuilders.newLayoutTypeBuilder()
                                .withName("mobile")
                                .withCols(4)
                                .withDefault_(false)
                                .withMinimumResolution(0)
                                .withMaximumResolution(599)
                                .withMenuCollapsed(true)
                                .withRowHeight(56)
                                .build();
    }

    public static LayoutType tablet() {
        return UiBuilders.newLayoutTypeBuilder()
                                .withName("tablet")
                                .withCols(8)
                                .withDefault_(false)
                                .withMinimumResolution(600)
                                .withMaximumResolution(839)
                                .withMenuCollapsed(true)
                                .withRowHeight(56)
                                .build();
    }

    public static LayoutType desktop() {
        return UiBuilders.newLayoutTypeBuilder()
                                .withName("desktop")
                                .withCols(12)
                                .withDefault_(true)
                                .withMinimumResolution(840)
                                .withMaximumResolution(32767)
                                .withMenuCollapsed(false)
                                .withRowHeight(56)
                                .build();
    }

    public static LayoutTypeResolver defaultLayouts() {
        return application -> ImmutableList.<LayoutType>builder()
                .add(mobile(), tablet(), desktop())
                .build();
    }
}
