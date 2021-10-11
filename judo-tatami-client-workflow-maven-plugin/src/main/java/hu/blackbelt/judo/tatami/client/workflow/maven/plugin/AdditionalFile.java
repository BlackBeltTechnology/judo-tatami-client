package hu.blackbelt.judo.tatami.client.workflow.maven.plugin;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdditionalFile {

    private String flutterClient;

    private String dest;

    private String source;

}
