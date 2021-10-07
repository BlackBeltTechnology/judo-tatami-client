package hu.blackbelt.judo.tatami.client.workflow.maven.plugin;

public class LayoutDefinition {

    Integer height = 56;


    private String flutterClient;

    private String dest;

    private String source;

    public String getDest() {
        return dest;
    }

    public void setDest(String dest) {
        this.dest = dest;
    }

    public String getFlutterClient() {
        return flutterClient;
    }

    public void setFlutterClient(String flutterClient) {
        this.flutterClient = flutterClient;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }
}
