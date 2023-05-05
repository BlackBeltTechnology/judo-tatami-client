package hu.blackbelt.judo.tatami.client.workflow.maven.plugin;

/*-
 * #%L
 * Judo :: Tatami :: Client :: Workflow :: Maven :: Plugin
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

import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import hu.blackbelt.judo.meta.ui.util.builder.UiBuilders;
import hu.blackbelt.judo.tatami.client.workflow.*;
import hu.blackbelt.judo.tatami.esm2ui.Esm2UiWork.Esm2UiWorkParameter.Esm2UiWorkParameterBuilder;
import hu.blackbelt.judo.tatami.esm2ui.LayoutTypeResolver;
import hu.blackbelt.judo.tatami.ui2client.Ui2FlutterClient;
import hu.blackbelt.judo.tatami.ui2client.Ui2FlutterClientWork.Ui2FlutterClientWorkParameter.Ui2FlutterClientWorkParameterBuilder;
import hu.blackbelt.judo.tatami.ui2client.flutter.FlutterHelper;
import lombok.SneakyThrows;
import org.apache.commons.compress.archivers.ArchiveEntry;
import org.apache.commons.compress.archivers.ArchiveInputStream;
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream;
import org.apache.commons.compress.archivers.zip.ZipArchiveInputStream;
import org.apache.commons.compress.compressors.CompressorInputStream;
import org.apache.commons.compress.compressors.bzip2.BZip2CompressorInputStream;
import org.apache.commons.compress.compressors.gzip.GzipCompressorInputStream;
import org.apache.commons.compress.utils.FileNameUtils;
import org.apache.maven.artifact.Artifact;
import org.apache.maven.artifact.DependencyResolutionRequiredException;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugin.descriptor.PluginDescriptor;
import org.apache.maven.plugins.annotations.*;
import org.apache.maven.project.MavenProject;
import org.codehaus.plexus.classworlds.realm.ClassRealm;
import org.eclipse.aether.RepositorySystem;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.artifact.DefaultArtifact;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.resolution.ArtifactRequest;
import org.eclipse.aether.resolution.ArtifactResolutionException;
import org.eclipse.aether.resolution.ArtifactResult;
import org.eclipse.emf.common.notify.Notifier;
import org.eclipse.emf.ecore.resource.ResourceSet;

import java.io.*;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.LoadArguments.esmLoadArgumentsBuilder;
import static hu.blackbelt.judo.meta.ui.runtime.UiModel.SaveArguments.uiSaveArgumentsBuilder;
import static hu.blackbelt.judo.tatami.client.workflow.ThrowingCosumerWrapper.executeWrapper;
import static hu.blackbelt.judo.tatami.esm2ui.Esm2UiWork.Esm2UiWorkParameter.esm2UiWorkParameter;
import static hu.blackbelt.judo.tatami.ui2client.Ui2FlutterClientWork.Ui2FlutterClientWorkParameter.ui2FlutterClientWorkParameter;
import static java.util.Optional.of;

@Mojo(name = "default-workflow",
        defaultPhase = LifecyclePhase.COMPILE,
        requiresDependencyResolution = ResolutionScope.COMPILE)
public class DefaultWorkflowMojo extends AbstractMojo {

    final int BUFFER_SIZE = 4096;

    @Parameter(defaultValue = "${project}", readonly = true, required = true)
    private MavenProject project;

    @Component
    public RepositorySystem repoSystem;

    @Parameter(defaultValue = "${repositorySystemSession}", readonly = true, required = true)
    public RepositorySystemSession repoSession;

    @Parameter(defaultValue = "${project.remoteProjectRepositories}", readonly = true, required = true)
    public List<RemoteRepository> repositories;

    @Parameter( defaultValue = "${plugin}", readonly = true )
    private PluginDescriptor pluginDescriptor;

    @Parameter(property = "esm")
    private String esm;

    @Parameter(property = "ui")
    private String ui;

    @Parameter(property = "destination", defaultValue = "${project.basedir}/target/classes/model")
    private File destination;

    @Parameter(property = "modelName")
    private String modelName;

    @Parameter(property = "runInParallel", defaultValue = "true")
    private Boolean runInParallel = true;

    @Parameter(property = "enableMetrics", defaultValue = "true")
    private Boolean enableMetrics = true;

    @Parameter(property = "ignoreEsm2Ui", defaultValue = "false")
    private Boolean ignoreEsm2Ui = false;

    @Parameter(property = "ignoreUi2FlutterClient", defaultValue = "false")
    private Boolean ignoreUi2FlutterClient = false;

    @Parameter(property = "validateModels", defaultValue = "false")
    private Boolean validateModels = false;

    @Parameter(property = "actors")
    private List<ClientParam> actors;

    @Parameter(property = "generateZip", defaultValue = "false")
    private Boolean generateZip;

    @Parameter(property = "overrides")
    private List<String> overrides = new ArrayList<>();

    @Parameter(property = "additionalFiles")
    private List<AdditionalFile> additionalFiles = new ArrayList<>();

    @Parameter(property = "layoutDefinitions")
    private List<LayoutDefinition> layoutDefinitions = new ArrayList<>();

    @Parameter(property = "organizeLayout", defaultValue = "true")
    private Boolean organizeLayout = true;

    @Parameter(property = "saveModels", defaultValue = "false")
    private Boolean saveModels;

    @Parameter(property = "useCache", defaultValue = "false")
    private Boolean useCache;

    @Parameter(property = "parallel", defaultValue = "true")
    private Boolean parallel;

    Set<URL> classPathUrls = new HashSet<>();

    private void setContextClassLoader() throws DependencyResolutionRequiredException, MalformedURLException {
        // Project dependencies
        for (Object mavenCompilePath : project.getCompileClasspathElements()) {
            String currentPathProcessed = (String) mavenCompilePath;
            classPathUrls.add(new File(currentPathProcessed).toURI().toURL());
        }

        // Add plugin defined dependencies
        for (Artifact artifact : pluginDescriptor.getArtifacts()) {
            classPathUrls.add(getArtifactFile(artifact));
        }

        // Plugin dependencies
        final ClassRealm classRealm = pluginDescriptor.getClassRealm();
        for (URL url: classRealm.getURLs()) {
            classPathUrls.add(url);
        }

        URL[] urlsForClassLoader = classPathUrls.toArray(new URL[classPathUrls.size()]);
        getLog().debug("Set urls for URLClassLoader: " + Arrays.asList(urlsForClassLoader));

        // need to define parent classloader which knows all dependencies of the plugin
        ClassLoader classLoader = new URLClassLoader(urlsForClassLoader, DefaultWorkflowMojo.class.getClassLoader());
        Thread.currentThread().setContextClassLoader(classLoader);
    }

    @SneakyThrows({MalformedURLException.class})
    private URL getArtifactFile(Artifact artifact) {
        return artifact.getFile().toURI().toURL();
    }


    public boolean isFile(String url) throws MojoExecutionException {
        return !(url.startsWith("mvn:"));
    }

        /**
         * Get the artifact file from the given url.
         * @param url
         * @return
         * @throws MojoExecutionException
         */
    public File getArtifact(String url) throws MojoExecutionException {
        if (url.startsWith("mvn:")) {
            String mvnUrl = url;
            String subUrl = "";
            if (mvnUrl.contains("!")) {
                subUrl = mvnUrl.substring(mvnUrl.lastIndexOf("!") + 1);
                mvnUrl = mvnUrl.substring(0, mvnUrl.lastIndexOf("!"));
            }
            ArtifactResult resolutionResult = getArtifactResult(mvnUrl);
            // The file should exists, but we never know.
            File file = resolutionResult.getArtifact().getFile();
            if (file == null || !file.exists()) {
                getLog().warn("Artifact " + url.toString() + " has no attached file. Its content will not be copied in the target model directory.");
            }

            if (subUrl.equals("")) {
                return file;
            } else {
                // Extract file from JAR or ZIP
                File fileFromArchive = null;
                try {
                    fileFromArchive = getFileFromArchive(file, subUrl);
                } catch (IOException e) {
                    throw new MojoExecutionException("Could not decompress: " + fileFromArchive.getAbsolutePath() + " file: " + fileFromArchive);
                }
                if (fileFromArchive == null || !fileFromArchive.exists()) {
                    throw new MojoExecutionException("File " + subUrl + " does not exists in " + file.getAbsolutePath());
                }
                return fileFromArchive;
            }
        } else {
            File file = new File(url);
            if (file == null || !file.exists()) {
                getLog().warn("File " + url.toString() + " does not exists.");
            }
            return file;
        }
    }

    public File getFileFromArchive(File archive, String path) throws IOException {
        CompressorInputStream compressorInputStream = null;
        ArchiveInputStream archiveInputStream = null;
        File outFile = null;
        try {
            if (archive.getName().toLowerCase().endsWith(".tgz") || archive.getName().toLowerCase().endsWith(".tar.gz")) {
                compressorInputStream = new GzipCompressorInputStream(new FileInputStream(archive));
                archiveInputStream = new TarArchiveInputStream(compressorInputStream);
            } else if (archive.getName().toLowerCase().endsWith(".zip") || archive.getName().toLowerCase().endsWith(".jar")) {
                archiveInputStream = new ZipArchiveInputStream(new FileInputStream(archive));
            } else if (archive.getName().toLowerCase().endsWith(".bz2") || archive.getName().toLowerCase().endsWith(".tar.bzip2")) {
                compressorInputStream = new BZip2CompressorInputStream(new FileInputStream(archive));
                archiveInputStream = new TarArchiveInputStream(compressorInputStream);
            }

            if (archiveInputStream == null) {
                throw new IOException("Could not open: " + archive.getAbsolutePath());
            }
            if (archiveInputStream != null) {
                ArchiveEntry entry;
                while ((entry = archiveInputStream.getNextEntry()) != null) {
                    if (!entry.isDirectory() && entry.getName().equals(path)) {
                        FileNameUtils.getExtension(path);
                        outFile = File.createTempFile("artifacthandler", entry.getName().replaceAll("/","_"));
                        int count;
                        byte data[] = new byte[BUFFER_SIZE];
                        FileOutputStream fos = new FileOutputStream(outFile, false);
                        try (BufferedOutputStream dest = new BufferedOutputStream(fos, BUFFER_SIZE)) {
                            while ((count = archiveInputStream.read(data, 0, BUFFER_SIZE)) != -1) {
                                dest.write(data, 0, count);
                            }
                        }
                        return outFile;
                    }
                }
            }
        } finally {
            if (compressorInputStream != null) {
                try {
                    compressorInputStream.close();
                } catch (Exception e) {
                }
            }

            if (archiveInputStream != null) {
                try {
                    archiveInputStream.close();
                } catch (Exception e) {
                }
            }
        }
        return null;
    }
    /**
     * Get the artifact result from the given url.
     * @param url
     * @return
     * @throws MojoExecutionException
     */
    public ArtifactResult getArtifactResult(String url) throws MojoExecutionException {
        org.eclipse.aether.artifact.Artifact artifact = new DefaultArtifact(url.toString().substring(4));
        ArtifactRequest req = new ArtifactRequest().setRepositories(this.repositories).setArtifact(artifact);
        ArtifactResult resolutionResult;
        try {
            resolutionResult = repoSystem.resolveArtifact(repoSession, req);

        } catch (ArtifactResolutionException e) {
            throw new MojoExecutionException("Artifact " + url.toString() + " could not be resolved.", e);
        }
        return resolutionResult;
    }

    @Override
    public void execute() throws MojoExecutionException, MojoFailureException {

        // Needed for to access project's dependencies.
        // Info: http://blog.chalda.cz/2018/02/17/Maven-plugin-and-fight-with-classloading.html
        try {
            setContextClassLoader();
        } catch (Exception e) {
            throw new MojoExecutionException("Failed to set classloader", e);
        }

        DefaultWorkflowClient defaultWorkflow;

        URI esmUri = null;

        if (esm != null && !esm.trim().equals("")) {
            esmUri = getArtifact(esm).toURI();

            if (modelName == null || modelName.trim().equals("")) {
                try {
                    EsmModel esmModelForName = EsmModel.loadEsmModel(esmLoadArgumentsBuilder()
                            .inputStream(
                                    of(esmUri).orElseThrow(() ->
                                            new IllegalArgumentException("esmModel or esmModelSourceUri have to be defined"))
                                            .toURL().openStream())
                            .validateModel(false));

                    modelName = getStreamOf(esmModelForName.getResourceSet(), Model.class)
                            .findFirst().orElseThrow(() -> new IllegalStateException("Cannot find Model element")).getName();
                } catch (IOException | EsmModel.EsmValidationException  e) {
                    throw new MojoExecutionException("Could not load model: ", e);
                }
            }
        }
        DefaultClientWorkflowSetupParameters.DefaultClientWorkflowSetupParametersBuilder parameters =
                DefaultClientWorkflowSetupParameters
                        .defaultClientWorkflowSetupParameters()
                        .runInParallel(runInParallel)
                        .enableMetrics(enableMetrics)
                        .ignoreEsm2Ui(ignoreEsm2Ui)
                        .ignoreUi2FlutterClient(ignoreUi2FlutterClient)
                        .validateModels(validateModels)
                        .modelName(modelName);

        defaultWorkflow = new DefaultWorkflowClient(parameters);

        WorkflowHelper workflowHelper = new WorkflowHelper(defaultWorkflow);

        if (esm != null && !esm.trim().equals("")) {
            workflowHelper.loadEsmModel(modelName, null, esmUri);
        }

        if (ui != null && !ui.trim().equals("")) {
            File uiFile = getArtifact(ui);
            if (uiFile != null && uiFile.exists()) {
                workflowHelper.loadUiModel(modelName, null, uiFile.toURI());
            }
        }

        destination.mkdirs();

        for (ClientParam clientParam : actors) {
            if (clientParam.getFlutterClient() != null && clientParam.getUri() != null && !clientParam.getUri().trim().equals(""))  {
                try {
                    workflowHelper.loadFlutterClient(clientParam.getFlutterClient(), null, getArtifact(clientParam.getUri()).toURI());
                } catch (MojoExecutionException e) {
                    getLog().error(e.getMessage());
                    getLog().debug(e);
                }
            }
        }

        List<String> actorNames = new ArrayList<>();
        if (actors != null && actors.size() > 0) {
            actorNames = actors.stream().map(a -> a.getFlutterClient()).collect(Collectors.toList());
        }

        Ui2FlutterClientWorkParameterBuilder ui2clientParameters = ui2FlutterClientWorkParameter();

        List<String> finalActorNames = actorNames;
        Predicate<Application> applicationPredicate = (Application a) -> finalActorNames.size() == 0 ||
                finalActorNames.contains(Ui2FlutterClient.OUTPUT_NAME_GENERATOR_FUNCTION.apply(a));
        ui2clientParameters.applicationPredicate(applicationPredicate);

        if (!generateZip) {
            ui2clientParameters.outputDirectory(destination);

            if (actorNames.size() == 1) {
                ui2clientParameters.targetDirectoryByApplicationResolver(
                        a  -> destination);
            } else {
                ui2clientParameters.targetDirectoryByApplicationResolver(
                        a  -> new File(destination, FlutterHelper.dart(a.getName())));
            }
        }

        List<URI> overridedUris = new ArrayList<>();
        if (overrides != null) {
            for (String overridePath : overrides) {
                overridedUris.add(getArtifact(overridePath).toURI());
            }
        }
        ui2clientParameters.overridedURIS(overridedUris);

        if (additionalFiles != null) {
            Function<Application, Map<String, InputStream>> additionalFileResolver = a ->
                additionalFiles.stream()
                        .filter(af -> af.getFlutterClient().equals(Ui2FlutterClient.OUTPUT_NAME_GENERATOR_FUNCTION.apply(a)))
                        .collect(Collectors.toMap(af -> af.getDest(), af -> {
                            try {
                                return getArtifact(af.getSource()).toURI().toURL().openStream();
                            } catch (MojoExecutionException | IOException e) {
                                getLog().debug("Could not resolve URI: " + af.getSource(), e);
                                throw new RuntimeException("Could not resolve URI not found: " + af.getSource());
                            }
                        }));
            ui2clientParameters.additionalFileResolver(additionalFileResolver);
        }

        Esm2UiWorkParameterBuilder esm2uiParameterBuilder = esm2UiWorkParameter();
        // TODO: Other parameters
        if (layoutDefinitions != null && layoutDefinitions.size() > 0) {
            LayoutTypeResolver layoutTypeResolver = application -> layoutDefinitions.stream().map(lt -> UiBuilders.newLayoutTypeBuilder()
                    .withName(lt.getName())
                    .withRowHeight(lt.getRowHeight())
                    .withDefault_(lt.getDefaultLayout())
                    .withCols(lt.getColumns())
                    .withMenuCollapsed(lt.getMenuCollapsed())
                    .withMinimumResolution(lt.getMinimumResolution())
                    .withMaximumResolution(lt.getMaximumResolution())
                    .build()
            ).collect(Collectors.toList());
            esm2uiParameterBuilder.organizeLayout(organizeLayout);
            esm2uiParameterBuilder.useCache(useCache);
            esm2uiParameterBuilder.parallel(parallel);
            esm2uiParameterBuilder.layoutTypeResolver(layoutTypeResolver);
        }

        defaultWorkflow.getTransformationContext().put(esm2uiParameterBuilder.build());
        defaultWorkflow.getTransformationContext().put(ui2clientParameters.build());

        Exception error = null;
        try {
            defaultWorkflow.startDefaultWorkflow();
        } catch (IllegalStateException e) {
            error = e;
        }

        if (saveModels || error != null) {
            try {
                DefaultClientWorkflowSave.saveModels(defaultWorkflow.getTransformationContext(), destination, actorNames);
            } catch (Exception e2) {
                getLog().error(e2);
            }
            if (ui != null && !ui.trim().equals("") && isFile(ui) && !new File(ui).exists()) {
                defaultWorkflow.getTransformationContext().getByClass(UiModel.class).ifPresent(executeWrapper(true, (m) ->
                        m.saveUiModel(uiSaveArgumentsBuilder().file(new File(ui)))));

            }
        }

        if (error != null) {
            throw new MojoFailureException("An error occurred during the execution phase of the workflow.", error);
        }
    }

    public <T> Stream<T> getStreamOf(ResourceSet resourceSet, final Class<T> clazz) {
        final Iterable<Notifier> contents = resourceSet::getAllContents;
        return StreamSupport.stream(contents.spliterator(), false)
                .filter(e -> clazz.isAssignableFrom(e.getClass())).map(e -> (T) e);
    }

}
