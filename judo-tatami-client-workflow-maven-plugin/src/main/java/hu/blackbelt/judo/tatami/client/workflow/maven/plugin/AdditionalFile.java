package hu.blackbelt.judo.tatami.client.workflow.maven.plugin;

public class AdditionalFile {

    private String flutterClient;

    private String path;

    private String uri;

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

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
