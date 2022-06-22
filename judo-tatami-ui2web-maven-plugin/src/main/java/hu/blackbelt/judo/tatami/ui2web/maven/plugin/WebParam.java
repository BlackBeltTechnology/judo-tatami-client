package hu.blackbelt.judo.tatami.ui2web.maven.plugin;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class WebParam {
    private String uri;

    private Boolean load = true;

    private Boolean save = true;
}
