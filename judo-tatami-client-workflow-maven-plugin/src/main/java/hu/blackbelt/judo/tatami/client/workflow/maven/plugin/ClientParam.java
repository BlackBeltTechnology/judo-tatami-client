package hu.blackbelt.judo.tatami.client.workflow.maven.plugin;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
public class ClientParam {

    private String flutterClient;

    private String uri;

    private Boolean load = true;

    private Boolean save = true;

}
