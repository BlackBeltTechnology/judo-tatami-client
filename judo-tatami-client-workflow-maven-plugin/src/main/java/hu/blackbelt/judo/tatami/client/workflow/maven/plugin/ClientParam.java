package hu.blackbelt.judo.tatami.client.workflow.maven.plugin;

public class ClientParam {

    private String flutterClient;

    private String uri;

    private boolean load = true;

    private boolean save = true;

    public String getFlutterClient() {
        return flutterClient;
    }

    public void setFlutterClient(String flutterClient) {
        this.flutterClient = flutterClient;
    }

    public String getUri() {
        return uri;
    }

    public void setUri(String uri) {
        this.uri = uri;
    }
}
