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

import com.github.jknack.handlebars.Context;
import com.google.common.base.Charsets;
import com.google.common.io.ByteStreams;
import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.impl.BufferedSlf4jLogger;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.NamedElement;
import hu.blackbelt.judo.tatami.ui2client.GeneratorTemplate.TemplateEvaulator;
import lombok.Builder;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.ECollections;
import org.springframework.expression.spel.support.StandardEvaluationContext;

import java.io.*;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Slf4j
public class Ui2Client {

    public static final String TEMPLATE_ROOT_TATAMI_UI_2_CLIENT = "templates/";
    public static final String NAME = "name";
    public static final Boolean CLIENT_TEMPLATE_DEBUG = System.getProperty("clientTemplateDebug") != null;

    public static Comparator<NamedElement> compareFqName = (NamedElement e1, NamedElement e2) -> e1.getFQName().compareTo(e2.getFQName());

    public static void sortRelations(ClientGenerator clientGenerator) {

        clientGenerator.getModelResourceSupport().getStreamOfUiApplication().forEach(app -> {
            ECollections.sort(app.getDataElements(), compareFqName);
            ECollections.sort(app.getDataTypes(), compareFqName);
            ECollections.sort(app.getPages(), compareFqName);

        });

        clientGenerator.getModelResourceSupport().getStreamOfUiDataClassType()
                .forEach(classType -> {
                    ECollections.sort(classType.getAttributes(), compareFqName);
                    ECollections.sort(classType.getRelations(), compareFqName);
                    ECollections.sort(classType.getOperations(), compareFqName);
                });

    }

    @Builder(builderMethodName = "ui2ClientParameter")
    public static final class Ui2ClientParameter {
        ClientGenerator clientGenerator;

        @Builder.Default
        Predicate<Application> applicationPredicate = a -> true;

        Function<Application, File> applicationTargetDirectoryResolver;

        Log log;
    }

    public static Map<Application, Collection<GeneratedFile>> executeUi2ClientGenerationByApplication(Ui2ClientParameter.Ui2ClientParameterBuilder builder) throws Exception {
        return executeUi2ClientGenerationByApplication(builder.build());
    }

    public static Map<Application, Collection<GeneratedFile>> executeUi2ClientGenerationByApplication(Ui2ClientParameter parameter) throws Exception {

        sortRelations(parameter.clientGenerator);
        Map<Application, Collection<GeneratedFile>> sourcesByApplication = new ConcurrentHashMap<>();
        parameter.clientGenerator.getModelResourceSupport().getStreamOfUiApplication().forEach(
                app -> { sourcesByApplication.put(app, ConcurrentHashMap.newKeySet()); });

        Set<Application> applications = parameter.clientGenerator.getModelResourceSupport().getStreamOfUiApplication()
                .filter(parameter.applicationPredicate).collect(Collectors.toSet());

        List<CompletableFuture<GeneratedFile>> tasks = new ArrayList<>();
        parameter.clientGenerator.getGeneratorTemplates().stream().forEach(generatorTemplate -> {

            StandardEvaluationContext evaulationContext = parameter.clientGenerator.createSpringEvaulationContext();
            if (generatorTemplate.getFactoryExpression() != null) {
                final TemplateEvaulator templateEvaulator;
                try {
                    templateEvaulator = generatorTemplate.getTemplateEvalulator(
                            parameter.clientGenerator, evaulationContext);
                } catch (IOException e) {
                    throw new RuntimeException("Could not evaulate template", e);
                }

                if (templateEvaulator.getTemplate() != null || generatorTemplate.isCopy()) {
                    applications.forEach(application -> {
                        evaulationContext.setVariable("addDebugToTemplate", CLIENT_TEMPLATE_DEBUG);
                        evaulationContext.setVariable("applications", applications);
                        evaulationContext.setVariable("application", application);
                        templateEvaulator.getFactoryExpressionResult(application, Collection.class).stream().forEach(element -> {
                            tasks.add(CompletableFuture.supplyAsync(() -> {
                                StandardEvaluationContext templateContext = parameter.clientGenerator.createSpringEvaulationContext();
                                templateContext.setVariable("addDebugToTemplate", CLIENT_TEMPLATE_DEBUG);
                                templateContext.setVariable("applications", applications);
                                templateContext.setVariable("application", application);
                                templateContext.setVariable("template", generatorTemplate);
                                templateContext.setVariable("self", element);

                                Context.Builder contextBuilder = Context
                                        .newBuilder(element)
                                        .combine("addDebugToTemplate", CLIENT_TEMPLATE_DEBUG)
                                        .combine("applications", applications)
                                        .combine("application", application)
                                        .combine("template", generatorTemplate)
                                        .combine("self", element);

                                generatorTemplate.evalToContextBuilder(templateEvaulator, contextBuilder, templateContext);
                                AtomicBoolean loggerToBeClosed = new AtomicBoolean(false);
                                Log log = Objects.requireNonNullElseGet(parameter.log,
                                                                        () -> {
                                                                            loggerToBeClosed.set(true);
                                                                            return new BufferedSlf4jLogger(Ui2Client.log);
                                                                        });
                                GeneratedFile generatedFile;
                                try {
                                    generatedFile = generateFile(parameter.clientGenerator, templateContext, templateEvaulator, generatorTemplate, contextBuilder, log);
                                } finally {
                                    if (loggerToBeClosed.get()) {
                                        try {
                                            log.close();
                                        } catch (Exception e) {
                                            throw new RuntimeException(e);
                                        }
                                    }
                                }
                                sourcesByApplication.get(application).add(generatedFile);
                                return generatedFile;
                            }));

                        });
                    });
                }
            }
        });

        allFuture(tasks).get();

        return sourcesByApplication;
    }


    public static Collection<GeneratedFile> executeUi2ClientGeneration(ClientGenerator clientGenerator, Predicate<Application> applicationPredicate, Log log) throws Exception {

        Collection<GeneratedFile> sources = ConcurrentHashMap.newKeySet();

        Set<Application> applications = clientGenerator.getModelResourceSupport().getStreamOfUiApplication().filter(applicationPredicate).collect(Collectors.toSet());

        List<CompletableFuture<GeneratedFile>> tasks = new ArrayList<>();

        clientGenerator.getGeneratorTemplates().stream().forEach(generatorTemplate -> {
            StandardEvaluationContext evaulationContext = clientGenerator.createSpringEvaulationContext();
            if (generatorTemplate.getFactoryExpression() != null) {
                final TemplateEvaulator templateEvaulator;
                try {
                    templateEvaulator = generatorTemplate.getTemplateEvalulator(clientGenerator, evaulationContext);
                } catch (IOException e) {
                    throw new RuntimeException("Could not evaulate template", e);
                }

                if (templateEvaulator.getTemplate() != null || generatorTemplate.isCopy()) {

                    evaulationContext.setVariable("addDebugToTemplate", CLIENT_TEMPLATE_DEBUG);
                    evaulationContext.setVariable("applications", applications);
                    evaulationContext.setVariable("template", generatorTemplate);

                    templateEvaulator.getFactoryExpressionResult(applications, Collection.class).stream().forEach(element -> {
                        tasks.add(CompletableFuture.supplyAsync(() -> {

                            StandardEvaluationContext templateContext = clientGenerator.createSpringEvaulationContext();
                            templateContext.setVariable("addDebugToTemplate", CLIENT_TEMPLATE_DEBUG);
                            templateContext.setVariable("applications", applications);
                            templateContext.setVariable("template", generatorTemplate);
                            templateContext.setVariable("self", element);

                            Context.Builder contextBuilder = Context
                                    .newBuilder(element)
                                    .combine("addDebugToTemplate", CLIENT_TEMPLATE_DEBUG)
                                    .combine("applications", applications)
                                    .combine("template", generatorTemplate)
                                    .combine("self", element);

                            generatorTemplate.evalToContextBuilder(templateEvaulator, contextBuilder, evaulationContext);
                            GeneratedFile generatedFile = generateFile(clientGenerator, templateContext, templateEvaulator, generatorTemplate, contextBuilder, log);
                            sources.add(generatedFile);
                            return generatedFile;
                        }));
                    });
                }
            }
        });

        allFuture(tasks).get();

        return sources;
    }


    private static GeneratedFile generateFile(final ClientGenerator clientGenerator,
                                              final StandardEvaluationContext evaluationContext,
                                              final TemplateEvaulator templateEvaulator,
                                              final GeneratorTemplate generatorTemplate,
                                              final Context.Builder contextBuilder,
                                              final Log log) {

        GeneratedFile generatedFile = new GeneratedFile();
        generatedFile.setOverwrite(templateEvaulator.getOverWriteExpression().getValue(evaluationContext, Boolean.class));
        generatedFile.setPath(templateEvaulator.getPathExpression().getValue(evaluationContext, String.class));

        if (generatorTemplate.isCopy()) {
            String location = generatorTemplate.getTemplateName();
            if (location.startsWith("/")) {
                location =  location.substring(1);
            }
            location = clientGenerator.getScriptDirectoryTemplateLoader().resolve(location);
            try {
                URL resource = clientGenerator.getScriptDirectoryTemplateLoader().getResource(location);
                if (resource != null) {
                    generatedFile.setContent(ByteStreams.toByteArray(resource.openStream()));
                }  else {
                    log.error("Could not locate: " + location);
                }
            } catch (Exception e) {
                log.error("Could not resolve: " + location);
            }
        } else {
            StringWriter sourceFile = new StringWriter();
            try {
                templateEvaulator.getTemplate().apply(contextBuilder.build(), sourceFile);
            } catch (IOException e) {
                log.error("Could not generate template: " + generatedFile.getPath());
            }
            generatedFile.setContent(sourceFile.toString().getBytes(Charsets.UTF_8));
        }
        return generatedFile;
    }


    public static Map<String, InputStream> executeUi2ClientGenerationAsZip(ClientGenerator clientGenerator) throws Exception {
        try (Log bufferedLog = new BufferedSlf4jLogger(log)) {
            return executeUi2ClientGenerationAsZip(clientGenerator, p -> true, bufferedLog);
        }
    }

    public static Map<String, InputStream> executeUi2ClientGenerationAsZip(ClientGenerator clientGenerator, Predicate<Application> applicationPredicate, Log log) throws Exception {
        return executeUi2ClientGenerationByApplication(Ui2ClientParameter.ui2ClientParameter().log(log).clientGenerator(clientGenerator))
                .entrySet()
                .stream().filter(e -> applicationPredicate.test(e.getKey()))
                .collect(Collectors.toMap(e -> e.getKey().getActor().getName(), e -> getGeneratedFilesAsZip(e.getValue())));
    }

    public static Consumer<Map.Entry<Application, Collection<GeneratedFile>>> getDirectoryWriter(Function<Application, File> applicationTargetDirectoryResolver, Log log) {
        return e -> {
            File targetDirectory = applicationTargetDirectoryResolver.apply(e.getKey());
            GeneratorIgnore generatorIgnore = new GeneratorIgnore(targetDirectory.toPath());
            e.getValue().stream().forEach(f -> {
                File outFile = new File(targetDirectory, f.getPath());
                outFile.getParentFile().mkdirs();
                if ((!outFile.exists() || (f.getOverwrite())) && !generatorIgnore.shouldExcludeFile(outFile.toPath())) {
                    try {
                        ByteStreams.copy(new ByteArrayInputStream(f.getContent()), new FileOutputStream(outFile));
                    } catch (Exception exception) {
                        log.error("Could not write file: " + outFile.getAbsolutePath(), exception);
                    }
                }
            });
        };
    }

    public static void executeUi2ClientGenerationToDirectory(Ui2ClientParameter.Ui2ClientParameterBuilder builder) throws Exception {
        executeUi2ClientGenerationToDirectory(builder.build());
    }

    public static void executeUi2ClientGenerationToDirectory(Ui2ClientParameter parameter) throws Exception {
        try (Log bufferedLog = new BufferedSlf4jLogger(log)) {
            executeUi2ClientGenerationByApplication(parameter)
                    .entrySet()
                    .stream()
                    .filter(e -> parameter.applicationPredicate.test(e.getKey()))
                    .forEach(getDirectoryWriter(parameter.applicationTargetDirectoryResolver, bufferedLog));
        }
    }


    @SneakyThrows(URISyntaxException.class)
    public static URI calculateUi2ClientTemplateScriptURI() {
        return UriHelper.calculateRelativeURI(Ui2Client.class.getProtectionDomain().getCodeSource().getLocation().toURI(), TEMPLATE_ROOT_TATAMI_UI_2_CLIENT);
    }

    @SneakyThrows(URISyntaxException.class)
    public static URI calculateUi2ClientTemplateScriptURI(String template) {
        return UriHelper.calculateRelativeURI(Ui2Client.class.getProtectionDomain().getCodeSource().getLocation().toURI(), TEMPLATE_ROOT_TATAMI_UI_2_CLIENT + template);
    }

    @SneakyThrows(IOException.class)
    public static InputStream getGeneratedFilesAsZip(Collection<GeneratedFile> generatedFiles) {
        ByteArrayOutputStream generatedZip = new ByteArrayOutputStream();
        ZipOutputStream zipOutputStream = new ZipOutputStream(generatedZip);
        for (GeneratedFile generatedFile : generatedFiles) {
            zipOutputStream.putNextEntry(new ZipEntry(generatedFile.getPath()));
            zipOutputStream.write(generatedFile.getContent(), 0, generatedFile.getContent().length);
            zipOutputStream.flush();
            zipOutputStream.closeEntry();
        }
        zipOutputStream.flush();
        zipOutputStream.close();
        return new ByteArrayInputStream(generatedZip.toByteArray());
    }


    public static <T> CompletableFuture<List<T>> allFuture(List<CompletableFuture<T>> futures) {
        CompletableFuture[] cfs = futures.toArray(new CompletableFuture[futures.size()]);

        return CompletableFuture.allOf(cfs)
                .thenApply(ignored -> futures.stream()
                        .map(CompletableFuture::join)
                        .collect(Collectors.toList())
                );
    }
    @Deprecated
    // TODO: Compatibiliyu reasons
    public static void main(String[] args) throws Exception {
        Ui2FlutterClient.main(args);
    }
}
