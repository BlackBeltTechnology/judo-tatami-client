package hu.blackbelt.judo.tatami.esm2ui;

import com.fasterxml.jackson.databind.type.ReferenceType;

/*-
 * #%L
 * Judo :: Tatami :: Esm2Ui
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

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import hu.blackbelt.epsilon.runtime.execution.ExecutionContext;
import org.slf4j.Logger;
import hu.blackbelt.epsilon.runtime.execution.contexts.EtlExecutionContext;
import hu.blackbelt.epsilon.runtime.execution.impl.BufferedSlf4jLogger;
import hu.blackbelt.epsilon.runtime.execution.model.emf.WrappedEmfModelContext;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.meta.ui.data.ApplicationType;
import hu.blackbelt.judo.meta.ui.data.AttributeType;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.DataElement;
import hu.blackbelt.judo.meta.ui.data.OperationType;
import hu.blackbelt.judo.meta.ui.data.RelationType;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import hu.blackbelt.judo.meta.ui.runtime.UiUtils;
import hu.blackbelt.judo.meta.ui.support.UiModelResourceSupport;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.notify.Notifier;
import org.eclipse.emf.common.util.ECollections;
import org.eclipse.emf.common.util.EList;
import org.eclipse.epsilon.common.util.UriUtil;
import org.eclipse.epsilon.emc.emf.EmfModel;

import java.io.Closeable;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

import static hu.blackbelt.epsilon.runtime.execution.ExecutionContext.executionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.contexts.EtlExecutionContext.etlExecutionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.model.emf.WrappedEmfModelContext.wrappedEmfModelContextBuilder;

@Slf4j
public class Esm2Ui {

    public static final String SCRIPT_ROOT_TATAMI_ESM_2_UI = "tatami/esm2ui/transformations/ui/";

    @Builder(builderMethodName = "esm2UiParameter")
    public static final class Esm2UiParameter {

        @NonNull
        EsmModel esmModel;

        @NonNull
        UiModel uiModel;

        @Builder.Default
        Boolean createTrace = false;

        @Builder.Default
        Boolean parallel = true;

        @Builder.Default
        String applicationType = "default";

        @Builder.Default
        Integer applicationColumns = 12;

        @Builder.Default
        Boolean organizeLayout = true;


        Logger log;

        @Builder.Default
        URI scriptDir = calculateEsm2UiTransformationScriptURI();

        @Builder.Default
        boolean useCache = false;
    }


    public static void executeEsm2UiTransformation(Esm2UiParameter parameter) throws Exception {

        EsmUtils esmUtils = new EsmUtils();

        final AtomicBoolean loggerToBeClosed = new AtomicBoolean(false);
        Logger log = Objects.requireNonNullElseGet(parameter.log,
                                                () -> {
                                                    loggerToBeClosed.set(true);
                                                    return new BufferedSlf4jLogger(Esm2Ui.log);
                                                });

        EtlExecutionContext etlExecutionContext;
        try {
            WrappedEmfModelContext esmModelContext = wrappedEmfModelContextBuilder()
                    .log(log)
                    .name("ESM")
                    .resource(parameter.esmModel.getResource())
                    .build();


            EsmModelResourceSupport esmResource = EsmModelResourceSupport.esmModelResourceSupportBuilder()
            		.resourceSet(parameter.esmModel.getResourceSet())
            		.uri(parameter.esmModel.getUri()).build();
            
            for (ActorType actorType : esmResource.getStreamOfEsmAccesspointActorType().collect(Collectors.toList())) {

                // Execution context
                ExecutionContext executionContext = executionContextBuilder()
                        .log(log)
                        .modelContexts(ImmutableList.of(
                                wrappedEmfModelContextBuilder()
                                        .log(log)
                                        .name("ESM")
                                        .resource(parameter.esmModel.getResource())
                                        .build(),
                                wrappedEmfModelContextBuilder()
                                        .log(log)
                                        .name("UI")
                                        .resource(parameter.uiModel.getResource())
                                        .build()))
                        .injectContexts(ImmutableMap.<String, Object>builder()
                        		                    .put("actorType", actorType)
                                                    .put("esmUtils", new EsmUtils())
                                                    .put("uiUtils", new UiUtils())
                                                    .put("applicationType", parameter.applicationType)
                                                    .put("applicationColumns", parameter.applicationColumns)
                                                    .build())
                        .build();

                // run the model / metadata loading
                executionContext.load();

                // Use cache
                if (parameter.useCache) {
                    ((EmfModel) executionContext.getProjectModelRepository()
                            .getModelByName(esmModelContext.getName())).setCachingEnabled(true);
                }

                etlExecutionContext = etlExecutionContextBuilder()
                        .source(UriUtil.resolve("esmToUi.etl", parameter.scriptDir))
                        .parallel(parameter.parallel)
                        .build();

                // Transformation script
                executionContext.executeProgram(etlExecutionContext);
                executionContext.commit();
                executionContext.close();
            }            
            
            WrappedEmfModelContext uiModelContext = wrappedEmfModelContextBuilder()
                    .log(log)
                    .name("UIM")
                    .resource(parameter.uiModel.getResource())
                    .build();


            UiModelResourceSupport uiResource = UiModelResourceSupport.uiModelResourceSupportBuilder()
            		.resourceSet(parameter.uiModel.getResourceSet())
            		.uri(parameter.uiModel.getUri()).build();

            
            for (Application application : uiResource.getStreamOfUiApplication().collect(Collectors.toList())) {            	
            	ECollections.sort(application.getDataElements(), (p1, p2) -> p1.getName().compareTo(p2.getName()));
            	ECollections.sort(application.getPages(), (p1, p2) -> p1.getName().compareTo(p2.getName()));
            	ECollections.sort(application.getPageContainers(), (p1, p2) -> p1.getName().compareTo(p2.getName()));                           	
            	ECollections.sort(application.getDataElements(), (o1, o2) -> o1.getName().compareTo(o2.getName()));  	
            	application.getDataElements()
            		.stream()
            		.filter(e -> e instanceof DataElement)
            		.map(e -> (DataElement) e)
            		.forEach(e -> {
            	    	if (e instanceof ClassType) {
            	    		ClassType classType = (ClassType) e;
            	    		ECollections.sort(classType.getRelations(), (r1, r2) -> r1.getName().compareTo(r2.getName()));
            	    		ECollections.sort(classType.getAttributes(), (a1, a2) -> a1.getName().compareTo(a2.getName()));
            	    		ECollections.sort(classType.getOperations(), (o1, o2) -> o1.getName().compareTo(o2.getName()));
            	    	}    	
            		});

            	application.getPages()
        			.stream()
        			.forEach(p -> ECollections.sort(p.getActions(), (a1, a2) -> a1.getName().compareTo(a2.getName())));            		
            }
            		
        } finally {
            if (loggerToBeClosed.get()) {
                try {
                    if (log instanceof Closeable) {
                        ((Closeable) log).close();
                    }
                } catch (Exception e) {
                    //noinspection ThrowFromFinallyBlock
                    throw new RuntimeException(e);
                }
            }
        }

        // final Iterable<Notifier> contents = parameter.uiModel.getResource().getResourceSet()::getAllContents;
        
        
        /*
        StreamSupport.stream(contents.spliterator(), false)
                .filter(e -> NamedElement.class.isAssignableFrom(e.getClass())).map(e -> (NamedElement) e)
                .forEach(e -> ( (XMLResource) e.eResource()).setID(e,  e.eClass().getName() + "@" + e.getFQName().replaceAll("#", "/").replaceAll("::", "/")));


        for (Class clazz : new Class[] {Icon.class, Frame.class, Size.class, SizeConstraint.class, Align.class}) {
            StreamSupport.stream(contents.spliterator(), false)
                    .filter(e -> clazz.isAssignableFrom(e.getClass()))
                    .map(e -> (EObject) e)
                    .forEach(e -> ((XMLResource) e.eResource()).setID(e, ((XMLResource) e.eResource()).getID(e.eContainer()) + "/" + e.eClass().getName()));
        } */

        /*
        Map<EObject, List<EObject>> traceMap = new ConcurrentHashMap<>();
        if (parameter.createTrace) {
            List<EObject> traceModel = getTransformationTraceFromEtlExecutionContext(ESM_2_UI_URI_POSTFIX, etlExecutionContext);
            traceMap = resolveEsm2UiTrace(traceModel, parameter.esmModel, parameter.uiModel);
        }

        return Esm2UiTransformationTrace.esm2UiTransformationTraceBuilder()
                .esmModel(parameter.esmModel)
                .uiModel(parameter.uiModel)
                .trace(traceMap).build();
                */
    }

    @SneakyThrows(URISyntaxException.class)
    public static URI calculateEsm2UiTransformationScriptURI() {
        URI uiRoot = Esm2Ui.class.getProtectionDomain().getCodeSource().getLocation().toURI();
        if (uiRoot.toString().endsWith(".jar")) {
            uiRoot = new URI("jar:" + uiRoot.toString() + "!/" + SCRIPT_ROOT_TATAMI_ESM_2_UI);
        } else if (uiRoot.toString().startsWith("jar:bundle:")) {
            uiRoot = new URI(uiRoot.toString().substring(4, uiRoot.toString().indexOf("!")) + SCRIPT_ROOT_TATAMI_ESM_2_UI);
        } else {
            uiRoot = new URI(uiRoot.toString() + "/" + SCRIPT_ROOT_TATAMI_ESM_2_UI);
        }
        return uiRoot;
    }

    public static void sortDataElements(DataElement dataElement) {
    	if (dataElement instanceof ClassType) {
    		ClassType classType = (ClassType) dataElement;
    		ECollections.sort(classType.getRelations(), (r1, r2) -> r1.getName().compareTo(r2.getName()));
    		ECollections.sort(classType.getAttributes(), (a1, a2) -> a1.getName().compareTo(a2.getName()));
    		ECollections.sort(classType.getOperations(), (o1, o2) -> o1.getName().compareTo(o2.getName()));
    	}    	
    }


}
