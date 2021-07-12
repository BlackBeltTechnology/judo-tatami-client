package hu.blackbelt.judo.tatami.workflow.maven.plugin;

import hu.blackbelt.judo.tatami.workflow.*;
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

import java.io.*;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.*;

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

	@Parameter(property = "psm")
	private String psm;

	@Parameter(property = "asm")
	private String asm;

	@Parameter(property = "psm2AsmTrace")
	private String psm2AsmTrace;

	@Parameter(property = "measure")
	private String measure;

	@Parameter(property = "psm2MeasureTrace")
	private String psm2MeasureTrace;

	@Parameter(property = "expression")
	private String expression;

	@Parameter(property = "script")
	private String script;

	@Parameter(property = "keycloak")
	private String keycloak;

	@Parameter(property = "asm2KeycloakTrace")
	private String asm2KeycloakTrace;

	@Parameter(property = "openapi")
	private String openapi;

	@Parameter(property = "jaxrsapi")
	private String jaxrsapi;

	@Parameter(property = "sdk")
	private String sdk;

	@Parameter(property = "sdkInternal")
	private String sdkInternal;

	@Parameter(property = "operation")
	private String operation;

	@Parameter
	private Map<String, DialectParam> dialects;

	@Parameter(property = "destination")
	private File destination;

	@Parameter(property = "modelName")
	private String modelName;
	
	@Parameter(property = "dialectList")
	private List<String> dialectList;

	@Parameter(property = "runInParallel", defaultValue = "true")
	private Boolean runInParallel = true;

	@Parameter(property = "enableMetrics", defaultValue = "true")
	private Boolean enableMetrics = true;

	@Parameter(property = "ignoreEsm2Psm", defaultValue = "false")
	private Boolean ignoreEsm2Psm = false;

	@Parameter(property = "ignoreEsm2Ui", defaultValue = "false")
	private Boolean ignoreEsm2Ui = false;

	@Parameter(property = "ignorePsm2Asm", defaultValue = "false")
	private Boolean ignorePsm2Asm = false;

	@Parameter(property = "ignorePsm2Measure", defaultValue = "false")
	private Boolean ignorePsm2Measure = false;

	@Parameter(property = "ignoreAsm2Openapi", defaultValue = "false")
	private Boolean ignoreAsm2Openapi = false;

	@Parameter(property = "ignoreAsm2Rdbms", defaultValue = "false")
	private Boolean ignoreAsm2Rdbms = false;

	@Parameter(property = "ignoreAsm2Keycloak", defaultValue = "false")
	private Boolean ignoreAsm2Keycloak = false;

	@Parameter(property = "ignoreRdbms2Liquibase", defaultValue = "false")
	private Boolean ignoreRdbms2Liquibase = false;

	@Parameter(property = "ignoreAsm2sdk", defaultValue = "false")
	private Boolean ignoreAsm2sdk = false;

	@Parameter(property = "ignoreAsm2jaxrsapi", defaultValue = "false")
	private Boolean ignoreAsm2jaxrsapi = false;

	@Parameter(property = "ignoreAsm2Expression", defaultValue = "false")
	private Boolean ignoreAsm2Expression = false;

	@Parameter(property = "ignoreAsm2Script", defaultValue = "false")
	private Boolean ignoreAsm2Script = false;

	@Parameter(property = "ignoreScript2Operation", defaultValue = "false")
	private Boolean ignoreScript2Operation = false;

	@Parameter(property = "validateModels", defaultValue = "false")
	private Boolean validateModels = false;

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

		DefaultWorkflow defaultWorkflow;

		DefaultWorkflowSetupParameters.DefaultWorkflowSetupParametersBuilder parameters =
				DefaultWorkflowSetupParameters
				.defaultWorkflowSetupParameters()
				.runInParallel(runInParallel)
				.enableMetrics(enableMetrics)
				.ignoreEsm2Psm(ignoreEsm2Psm)
				.ignoreEsm2Ui(ignoreEsm2Ui)
				.ignorePsm2Asm(ignorePsm2Asm)
				.ignoreAsm2jaxrsapi(ignoreAsm2jaxrsapi)
				.ignoreAsm2Openapi(ignoreAsm2Openapi)
				.ignoreAsm2Rdbms(ignoreAsm2Rdbms)
				.ignoreAsm2Keycloak(ignoreAsm2Keycloak)
				.ignoreAsm2sdk(ignoreAsm2sdk)
				.ignoreAsm2Expression(ignoreAsm2Expression)
				.ignoreAsm2Script(ignoreAsm2Script)
				.ignorePsm2Measure(ignorePsm2Measure)
				.ignoreScript2Operation(ignoreScript2Operation)
				.ignoreRdbms2Liquibase(ignoreRdbms2Liquibase)
				.validateModels(validateModels)
				.modelName(modelName)
				.dialectList(dialectList);

		defaultWorkflow = new DefaultWorkflow(parameters);

		WorkflowHelper workflowHelper = new WorkflowHelper(defaultWorkflow);

		if (esm != null) {
			workflowHelper.loadEsmModel(modelName, null, getArtifact(esm).toURI());
		}

		if (psm != null) {
			workflowHelper.loadPsmModel(modelName, null, getArtifact(psm).toURI());
		}

		if (asm != null && psm2AsmTrace != null) {
			workflowHelper.loadAsmModel(modelName, null, getArtifact(asm).toURI(),
					null, getArtifact(psm2AsmTrace).toURI());
		}

		if (measure != null && psm2MeasureTrace != null) {
			workflowHelper.loadMeasureModel(modelName, null, getArtifact(measure).toURI(),
					null, getArtifact(psm2MeasureTrace).toURI());
		}

		if (script != null) {
			workflowHelper.loadScriptModel(modelName, null, getArtifact(script).toURI());
		}

		if (openapi != null) {
			workflowHelper.loadOpenAPIModel(modelName, null, getArtifact(openapi).toURI());
		}

		if (expression != null) {
			workflowHelper.loadExpressionModel(modelName, null, getArtifact(expression).toURI());
		}

		if (keycloak != null && asm2KeycloakTrace != null) {
			workflowHelper.loadKeycloakModel(modelName, null, getArtifact(keycloak).toURI(),
					null, getArtifact(asm2KeycloakTrace).toURI());
		}

		if (sdk != null && sdkInternal != null) {
			workflowHelper.loadSdk(null, getArtifact(sdk).toURI(), null, getArtifact(sdkInternal).toURI());
		}

		if (jaxrsapi != null) {
			workflowHelper.loadJaxrsAPI(null, getArtifact(jaxrsapi).toURI());
		}

		if (operation != null) {
			workflowHelper.loadScriptOperation(null, getArtifact(operation).toURI());
		}

		if (dialects != null) {
			for (Map.Entry<String, DialectParam> entry : dialects.entrySet()) {

				if (entry.getValue().getRdbms() != null && entry.getValue().getAsm2rdbmsTrace() != null) {
					workflowHelper.loadRdbmsModel(modelName, entry.getKey(), null, getArtifact(entry.getValue().getRdbms()).toURI(),
							null, getArtifact(entry.getValue().getAsm2rdbmsTrace()).toURI());
				}
				if (entry.getValue().getLiquibase() != null) {
					workflowHelper.loadLiquibaseModel(modelName, entry.getKey(), null, getArtifact(entry.getValue().getLiquibase()).toURI());
				}
			}
		}



		try {
			defaultWorkflow.startDefaultWorkflow();
		} catch (IllegalStateException e) {
			try {
				DefaultWorkflowSave.saveModels(defaultWorkflow.getTransformationContext(), destination, dialectList);
			} catch (Exception e2) {
			}
			throw new MojoFailureException("An error occurred during the execution phase of the workflow.", e);
		}

		destination.mkdirs();
		try {
			DefaultWorkflowSave.saveModels(defaultWorkflow.getTransformationContext(), destination, dialectList);
		} catch (Exception e) {
			throw new MojoFailureException("An error occurred during the saving phase of the workflow.", e);
		}
	}

}
