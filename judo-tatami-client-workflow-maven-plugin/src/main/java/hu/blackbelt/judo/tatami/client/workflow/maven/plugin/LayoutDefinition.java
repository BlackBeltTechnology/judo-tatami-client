package hu.blackbelt.judo.tatami.client.workflow.maven.plugin;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LayoutDefinition {

    String name = "desktop";
    Integer columns = 12;
    Boolean defaultLayout = true;
    Integer minimumResolution = 0;
    Integer maximumResolution = 32767;
    Boolean menuCollapsed = false;
    Integer rowHeight = 56;
}
