package hu.blackbelt.judo.tatami.ui2client;

/*-
 * #%L
 * Judo :: Tatami :: Ui2Client
 * %%
 * Copyright (C) 2018 - 2023 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 * 
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 * 
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.impl.BufferedSlf4jLogger;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import hu.blackbelt.judo.meta.ui.support.UiModelResourceSupport;
import hu.blackbelt.judo.tatami.ui2client.flutter.FlutterHelper;
import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.net.URI;
import java.nio.file.*;
import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static hu.blackbelt.judo.meta.ui.support.UiModelResourceSupport.LoadArguments.uiLoadArgumentsBuilder;
import static hu.blackbelt.judo.meta.ui.support.UiModelResourceSupport.loadUi;
import static hu.blackbelt.judo.tatami.ui2client.Ui2Client.*;

@Slf4j
public class Ui2FlutterClient {

    public static final String NAME = "name";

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
            Collection<GeneratorTemplate> overridedTemplates =
                    GeneratorTemplate.loadYamlURL(UriHelper.calculateRelativeURI(uri, "templates" + SLASH + FLUTTER_YAML).normalize().toURL());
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
                executeUi2ClientGenerationByApplication(Ui2ClientParameter.ui2ClientParameter()
                                        .clientGenerator(getFlutterClientGenerator(uiModel, overridedUris))
                                .applicationPredicate(applicationPredicate));

        List<Map.Entry<Application, Collection<GeneratedFile>>> generatedAppsFiltered =
                generatedApps.entrySet().stream().filter(e -> applicationPredicate.test(e.getKey())).collect(Collectors.toList());
        try (Log bufferedLog = new BufferedSlf4jLogger(log)) {
            for (Map.Entry<Application, Collection<GeneratedFile>> applicationCollectionEntry : generatedAppsFiltered) {
                getDirectoryWriter(applicationTargetDirectoryResolver, bufferedLog).andThen(e -> {
                    Application application = e.getKey();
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
                }).accept(applicationCollectionEntry);
            }
        }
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

        Function<Application, File> applicationByActorNameDirectoryResolver = (Application a) -> new File(targetDirectory, FlutterHelper.dart(a.getName()));

        Map<Application, Map<String, InputStream>> finalAdditionalFiles = additionalFiles;
        generateFlutterClient(uiModel, applicationByActorNameDirectoryResolver, applicationPredicate, a -> finalAdditionalFiles.get(a), overridedUris);

    }
}
