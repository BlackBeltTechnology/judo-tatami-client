package hu.blackbelt.judo.tatami.ui2client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.ImmutableMap;
import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import hu.blackbelt.judo.meta.ui.support.UiModelResourceSupport;
import hu.blackbelt.judo.tatami.ui2client.flutter.FlutterHelper;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.net.MalformedURLException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static hu.blackbelt.judo.meta.ui.support.UiModelResourceSupport.LoadArguments.uiLoadArgumentsBuilder;
import static hu.blackbelt.judo.meta.ui.support.UiModelResourceSupport.loadUi;
import static hu.blackbelt.judo.tatami.ui2client.Ui2Client.*;

public class Ui2FlutterClient {

    public static final String CLIENT_NAME = "clientName";
    public static final String NAME = "name";
    public static final String ACTOR_FQ_NAME = "actorFqName";

    public static final Log log = new Slf4jLog(LoggerFactory.getLogger(Ui2FlutterClient.class));
    public static final String FLUTTER_YAML = "flutter.yaml";
    public static final String SLASH = "/";

    public static Function<Application, String> OUTPUT_NAME_GENERATOR_FUNCTION = (Application a) -> FlutterHelper.dart(a.getName());

    public static ClientGenerator getFlutterClientGenerator(UiModel uiModel, List<URI> overridedScriptUris) throws IOException, UiModelResourceSupport.UiValidationException {
        List<URI> scriptUris = new ArrayList<>();
        scriptUris.add(calculateUi2ClientTemplateScriptURI());

        String uriPath = "templates" + SLASH;
        for (URI uri : overridedScriptUris) {
            if (uriPath != null && !uriPath.trim().equals("")) {
                URI uriRoot = UriHelper.calculateRelativeURI(uri, uriPath);
                scriptUris.add(uriRoot);
            }
        }
        List<GeneratorTemplate> generatorTemplates = new ArrayList<>();
        generatorTemplates.addAll(GeneratorTemplate.loadYamlURL(Ui2Client.calculateUi2ClientTemplateScriptURI("flutter" + SLASH + FLUTTER_YAML).normalize().toURL()));
        // Search for overrided flutter yaml files
        for (URI uri : overridedScriptUris) {
            Collection<GeneratorTemplate> overridedTemplates = GeneratorTemplate.loadYamlURL(UriHelper.calculateRelativeURI(uri, "templates" + SLASH + FLUTTER_YAML).normalize().toURL());
            Collection<GeneratorTemplate> replaceableTemplates = new HashSet<>();
            generatorTemplates.forEach(t -> {
                overridedTemplates.stream().filter(o -> o.getTemplateName().equals(t.getTemplateName())).forEach(f -> replaceableTemplates.add(f));
            });
            generatorTemplates.removeAll(replaceableTemplates);
            generatorTemplates.addAll(overridedTemplates);
        }
        ClientGenerator clientGenerator = new ClientGenerator(uiModel, scriptUris, generatorTemplates);
        return clientGenerator;
    }

    public static ClientGenerator getFlutterClientGenerator(UiModel uiModel) throws IOException, UiModelResourceSupport.UiValidationException {
        return getFlutterClientGenerator(uiModel, Collections.EMPTY_LIST);
    }

    public static void generateFlutterClient(UiModel uiModel,
                                             Function<Application, File> applicationTargetDirectoryResolver,
                                             Predicate<Application> applicationPredicate,
                                             Function<Application, Map<String, InputStream>> additionalFileResolver,
                                             List<URI> overridedUris
    ) throws Exception {

        Map<Application, Collection<GeneratedFile>> generatedApps =
                executeUi2ClientGenerationByApplication(
                        getFlutterClientGenerator(uiModel, overridedUris),
                        applicationPredicate,
                        log);

        Map<String, Map<String, String>> clientProperties = generatedApps.entrySet().stream().collect(Collectors.toMap(
                e -> e.getKey().getFQName(),
                e -> ImmutableMap.of(
                        ACTOR_FQ_NAME, e.getKey().getActor().getFQName(),
                        NAME, e.getKey().getActor().getName(),
                        CLIENT_NAME, OUTPUT_NAME_GENERATOR_FUNCTION.apply(e.getKey()))));

        //new ObjectMapper().writeValue(new File(targetDirectory,  "application.json"), clientProperties);
        generatedApps.entrySet().stream()
                .forEach(getDirectoryWriter(applicationTargetDirectoryResolver, log).andThen(e -> {

                    Application application = e.getKey();
                    //String clientName = clientProperties.get(e.getKey().getFQName()).get(CLIENT_NAME);
                    Map<String, InputStream> applicationAdditionalFiles = additionalFileResolver.apply(application);

                    if (applicationAdditionalFiles != null) {
                        applicationAdditionalFiles.forEach((fn, is) -> {
                            Path destinationFile = new File(applicationTargetDirectoryResolver.apply(application), File.separator + fn).toPath();
                            try {
                                destinationFile.getParent().toFile().mkdirs();
                                Files.copy(is, destinationFile, StandardCopyOption.REPLACE_EXISTING);
                            } catch (IOException e2) {
                                throw new RuntimeException(e2);
                            }
                        });
                    }
                }));
    }

    public static String getOpenAPITargetPath(Application application) {
        String clientName = OUTPUT_NAME_GENERATOR_FUNCTION.apply(application);
        String actorName = application.getName();

        String destinationFile =
                ("lib" + File.separator +
                        FlutterHelper.path(actorName) + File.separator +
                        "rest" + File.separator +
                        FlutterHelper.path(actorName) + ".yaml");
        return destinationFile;
    }


    public static Map<Application, Map<String, InputStream>> getOpenapiSpecificationsFromDirectory(Map<Application,
            Map<String, InputStream>> additionalFiles, String modelName, Set<Application> applications, String sourceDirectory) throws IOException {

        for (Application application : applications) {

            Map<String, InputStream> appFiles = new HashMap<>();

            String actorFqName = modelName + "-" + FlutterHelper.className(application.getActor().getName());
            String sourceFileName = sourceDirectory + File.separator + actorFqName
                    + "-openapi.yaml";

            Path sourceFile = new File(sourceFileName).toPath();

            if (!Files.exists(sourceFile)) {
                throw new RuntimeException("File does not exists: " + sourceFileName);
            }

            appFiles.put(getOpenAPITargetPath(application), sourceFile.toUri().toURL().openStream());
            additionalFiles.put(application, appFiles);
        }
        return additionalFiles;
    }

    public static Set<Application> getEffectiveApplications(UiModel uiModel, Predicate<Application> applicationPredicate)
            throws UiModelResourceSupport.UiValidationException, IOException {
        UiModelResourceSupport uiModelResourceSupport = loadUi(uiLoadArgumentsBuilder()
                .uri(org.eclipse.emf.common.util.URI.createURI("ui:" + uiModel.getName()))
                .resourceSet(uiModel.getResourceSet()).build());

        Set<Application> applications = uiModelResourceSupport.getStreamOfUiApplication()
                .filter(applicationPredicate).collect(Collectors.toSet());
        return applications;

    }

    public static void main(String[] args) throws Exception {

        File uiModelFile = new File(args[0]);
        String modelName = args[1];
        File targetDirectory = new File(args[2]);
        String overridePath = args[3];
        Predicate<Application> applicationPredicate = (a) -> true;

        if (args.length > 4 && !args[4].equals("*")) {
            List<String> actors = Arrays.stream(args[4].split(","))
                    .map(s -> s.trim())
                    .filter(s -> s != null && s.length() > 0)
                    .collect(Collectors.toList());

            applicationPredicate = (Application a) -> actors.contains(a.getActor().getName());
        }

        String openapiSpecDirectory = null;
        if (args.length > 6) {
            openapiSpecDirectory = args[6];
        }

        if (!targetDirectory.exists()) {
            targetDirectory.mkdirs();
        }

        List<URI> overridedUris = new ArrayList<>();
        File overrideDirectory = null;
        if (overridePath != null) {
            overrideDirectory = new File(overridePath);
            if (overrideDirectory.exists()) {
                overridedUris.add(overrideDirectory.toURI());
            }
        }

        UiModel uiModel = UiModel.loadUiModel(
                UiModel.LoadArguments.uiLoadArgumentsBuilder().file(uiModelFile).name(modelName));

        Map<Application, Map<String, InputStream>> additionalFiles = new HashMap<>();
        if (openapiSpecDirectory != null) {

             additionalFiles = getOpenapiSpecificationsFromDirectory(additionalFiles, modelName,
                    getEffectiveApplications(uiModel, applicationPredicate), openapiSpecDirectory);

        }

        Function<Application, File> applicationByActorNameDirectoryResolver = (Application a) -> new File(targetDirectory, FlutterHelper.dart(a.getName()));

        Map<Application, Map<String, InputStream>> finalAdditionalFiles = additionalFiles;
        generateFlutterClient(uiModel, applicationByActorNameDirectoryResolver, applicationPredicate, a -> finalAdditionalFiles.get(a), overridedUris);

    }
}
