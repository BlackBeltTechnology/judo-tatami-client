package hu.blackbelt.judo.tatami.esm2ui.zeta;

/*-
 * #%L
 * Judo :: Tatami :: Esm2Ui
 * %%
 * Copyright (C) 2018 - 2025 BlackBelt Technology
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

import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.DataElement;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import hu.blackbelt.judo.meta.ui.runtime.UiUtils;
import hu.blackbelt.judo.meta.ui.support.UiModelResourceSupport;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.*;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.ui.*;
import hu.blackbelt.judo.tatami.esm2ui.zeta.transformations.accesspoint.*;
import hu.blackbelt.judo.tatami.esm2ui.zeta.transformations.namespace.*;
import hu.blackbelt.judo.tatami.esm2ui.zeta.transformations.operation.*;
import hu.blackbelt.judo.tatami.esm2ui.zeta.transformations.structure.*;
import hu.blackbelt.judo.tatami.esm2ui.zeta.transformations.type.*;
import hu.blackbelt.judo.tatami.esm2ui.zeta.transformations.ui.*;
import hu.blackbelt.judo.tatami.esm2ui.zeta.transformations.visualelement.*;
import hu.blackbelt.judo.zeta.common.ExtensionMethodRegistry;
import hu.blackbelt.judo.zeta.common.ModelProvider;
import hu.blackbelt.judo.zeta.transformation.core.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.TransformationExecutor;
import hu.blackbelt.judo.zeta.transformation.core.TransformationRegistry;
import org.eclipse.emf.common.util.ECollections;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Comparator;
import java.util.stream.Collectors;

/**
 * Main entry point for Zeta-based ESM to UI transformation.
 * This class orchestrates the transformation of ESM models to UI models
 * using the Judo Zeta framework.
 */
public class Esm2UiZetaTransformation {

    private static final Logger log = LoggerFactory.getLogger(Esm2UiZetaTransformation.class);

    private final TransformationRegistry registry;
    private final ExtensionMethodRegistry extensionRegistry;

    public Esm2UiZetaTransformation() {
        this.registry = new TransformationRegistry();
        this.extensionRegistry = new ExtensionMethodRegistry();
        registerTransformations();
        registerExtensions();
    }

    /**
     * Register all transformation classes into the registry.
     * Transformations use no-arg constructors and retrieve actorType from context attributes.
     */
    private void registerTransformations() {
        // Namespace transformations
        registry.register(AnnotationTransformations.class);
        registry.register(MimeTypeTransformations.class);

        // Type transformations
        registry.register(TypeTransformations.class);

        // Structure transformations
        registry.register(ClassTransformations.class);
        registry.register(DataFeatureTransformations.class);
        registry.register(RelationFeatureTransformations.class);
        registry.register(RelationFeatureViewTransformations.class);
        registry.register(RelationFeatureFormTransformations.class);
        registry.register(RelationFeatureTableTransformations.class);
        registry.register(RelationFeatureTableAddSelectorTransformations.class);
        registry.register(RelationFeatureTableSetSelectorTransformations.class);

        // Operation transformations
        registry.register(OperationTransformations.class);

        // AccessPoint transformations
        registry.register(ActorTypeTransformations.class);
        registry.register(AccessTransformations.class);
        registry.register(AccessTableTransformations.class);
        registry.register(AccessViewTransformations.class);
        registry.register(AccessFormTransformations.class);
        registry.register(ClaimTransformations.class);
        registry.register(NavigationTransformations.class);
        registry.register(DataTypeOperationTransformations.class);

        // UI transformations
        registry.register(ContainerTransformations.class);
        registry.register(DataFieldTransformations.class);
        registry.register(VisualElementTransformations.class);
        registry.register(ActionButtonTransformations.class);
        registry.register(ButtonGroupTransformations.class);
        registry.register(ColumnTransformations.class);
        registry.register(DataColumnTransformations.class);
        registry.register(DividerTransformations.class);
        registry.register(GroupTransformations.class);
        registry.register(IconTransformations.class);
        registry.register(OperationFormConfirmationTransformations.class);
        registry.register(OperationFormInputTransformations.class);
        registry.register(OperationFormOutputTransformations.class);
        registry.register(OperationFormTableBulkOperationCallTransformations.class);
        registry.register(OperationFormTableRowTransformations.class);
        registry.register(OperationFormTableTableOperationCallTransformations.class);
        registry.register(OperationFormTransformations.class);
        registry.register(OperationFormCallOperationSelectorTransformations.class);
        registry.register(PlaceholderTransformations.class);
        registry.register(TabBarTransformations.class);
        registry.register(TabularTransformations.class);
        registry.register(TabularReferenceFieldButtonTransformations.class);
        registry.register(TabularReferenceFieldLinkTransformations.class);
        registry.register(TabularReferenceFieldLinkSetSelectorTransformations.class);
        registry.register(TabularReferenceFieldTableTransformations.class);
        registry.register(TabularReferenceFieldTableAddSelectorTransformations.class);
        registry.register(TextFieldTransformations.class);

        // VisualElement transformations
        registry.register(TransferObjectFormTransformations.class);
        registry.register(TransferObjectTableTransformations.class);
        registry.register(TransferObjectViewTransformations.class);

        log.debug("Registered {} transformation classes", 40);
    }

    /**
     * Register all extension method classes.
     */
    private void registerExtensions() {
        // ESM Namespace extensions
        extensionRegistry.register(EsmNamespaceExtensions.class);

        // ESM Structure extensions
        extensionRegistry.register(EsmClassExtensions.class);
        extensionRegistry.register(EsmRelationFeatureExtensions.class);
        extensionRegistry.register(EsmReferenceTypedElementExtensions.class);

        // ESM Operation extensions
        extensionRegistry.register(EsmOperationExtensions.class);

        // ESM Type extensions
        extensionRegistry.register(EsmPrimitiveExtensions.class);

        // ESM AccessPoint extensions
        extensionRegistry.register(EsmAccessExtensions.class);
        extensionRegistry.register(EsmActorTypeExtensions.class);

        // ESM UI extensions
        extensionRegistry.register(EsmVisualElementExtensions.class);
        extensionRegistry.register(EsmContainerExtensions.class);
        extensionRegistry.register(EsmDataFieldExtensions.class);
        extensionRegistry.register(EsmDataColumnExtensions.class);
        extensionRegistry.register(EsmTabularExtensions.class);
        extensionRegistry.register(EsmTabularReferenceFieldExtensions.class);
        extensionRegistry.register(EsmOperationFormExtensions.class);
        // Note: EsmDialogSizeExtensions, EsmPlacementExtensions, and EsmFilterOperationTypeExtensions
        // are not registered because they work with enum types, not EObject subtypes.
        // They are called statically from transformation rules.

        // UI extensions
        extensionRegistry.register(UiApplicationExtensions.class);
        extensionRegistry.register(UiLabeledElementExtensions.class);
        extensionRegistry.register(UiNavigationControllerExtensions.class);
        extensionRegistry.register(UiPageDefinitionExtensions.class);
        extensionRegistry.register(UiActionDefinitionExtensions.class);
        extensionRegistry.register(UiNamedElementExtensions.class);
        extensionRegistry.register(UiPageContainerExtensions.class);
        extensionRegistry.register(UiVisualElementExtensions.class);

        log.debug("Registered {} extension method classes", 25);
    }

    /**
     * Execute the transformation for a single actor type.
     *
     * @param esmModel   the source ESM model
     * @param uiModel    the target UI model
     * @param actorType  the actor type to transform
     * @param esmUtils   utility class for ESM operations
     * @param uiUtils    utility class for UI operations
     * @param applicationType the application type
     * @param applicationColumns number of columns in the application layout
     */
    public void executeForActorType(
            EsmModel esmModel,
            UiModel uiModel,
            ActorType actorType,
            EsmUtils esmUtils,
            UiUtils uiUtils,
            String applicationType,
            Integer applicationColumns) {

        log.debug("Executing Zeta transformation for actor type: {}", actorType.getName());

        // Create model provider for the transformation context
        ModelProvider modelProvider = new ModelProvider() {
            @Override
            public <T extends org.eclipse.emf.ecore.EObject> java.util.Collection<T> getAllContents(
                    org.eclipse.emf.ecore.resource.ResourceSet resourceSet,
                    Class<T> type) {
                java.util.List<T> results = new java.util.ArrayList<>();
                resourceSet.getAllContents().forEachRemaining(obj -> {
                    if (type.isInstance(obj)) {
                        results.add(type.cast(obj));
                    }
                });
                return results;
            }
        };

        TransformationContext ctx = new TransformationContext(
                modelProvider,
                esmModel.getResourceSet(),
                uiModel.getResourceSet(),
                extensionRegistry
        );

        // Set the transformation registry
        ctx.setTransformationRegistry(registry);

        // Inject context variables (equivalent to ETL inject context)
        // ActorType is passed via context attributes and retrieved in transformation rules
        ctx.setAttribute("actorType", actorType);
        ctx.setAttribute("esmUtils", esmUtils);
        ctx.setAttribute("uiUtils", uiUtils);
        ctx.setAttribute("applicationType", applicationType);
        ctx.setAttribute("applicationColumns", applicationColumns);

        // Execute transformations using the builder pattern
        TransformationExecutor executor = TransformationExecutor.builder()
                .registry(registry)
                .context(ctx)
                .parallel(false)  // Sequential for now to ensure correctness
                .build();

        // Get all source elements from the ESM model
        java.util.Collection<org.eclipse.emf.ecore.EObject> sourceElements =
            modelProvider.getAllContents(esmModel.getResourceSet(), org.eclipse.emf.ecore.EObject.class);

        executor.transform(sourceElements);

        // Post-processing
        postExecution(uiModel);

        log.debug("Completed Zeta transformation for actor type: {}", actorType.getName());
    }

    /**
     * Post-execution processing (equivalent to ETL post block).
     */
    private void postExecution(UiModel uiModel) {
        UiModelResourceSupport uiResource = UiModelResourceSupport.uiModelResourceSupportBuilder()
                .resourceSet(uiModel.getResourceSet())
                .uri(uiModel.getUri())
                .build();

        for (Application application : uiResource.getStreamOfUiApplication().collect(Collectors.toList())) {
            // Sort data elements
            ECollections.sort(application.getDataElements(),
                    Comparator.comparing(DataElement::getName));
            ECollections.sort(application.getPages(),
                    (p1, p2) -> p1.getName().compareTo(p2.getName()));
            ECollections.sort(application.getPageContainers(),
                    (p1, p2) -> p1.getName().compareTo(p2.getName()));

            // Sort class type members
            application.getDataElements().stream()
                    .filter(e -> e instanceof ClassType)
                    .map(e -> (ClassType) e)
                    .forEach(classType -> {
                        ECollections.sort(classType.getRelations(),
                                (r1, r2) -> r1.getName().compareTo(r2.getName()));
                        ECollections.sort(classType.getAttributes(),
                                (a1, a2) -> a1.getName().compareTo(a2.getName()));
                        ECollections.sort(classType.getOperations(),
                                (o1, o2) -> o1.getName().compareTo(o2.getName()));
                    });

            // Sort page actions
            application.getPages().forEach(p ->
                    ECollections.sort(p.getActions(),
                            (a1, a2) -> a1.getName().compareTo(a2.getName())));
        }

        log.debug("Post-execution processing completed");
    }

    /**
     * Execute the full transformation for all actor types.
     *
     * @param esmModel the source ESM model
     * @param uiModel  the target UI model
     * @param applicationType the application type
     * @param applicationColumns number of columns in the application layout
     */
    public void execute(
            EsmModel esmModel,
            UiModel uiModel,
            String applicationType,
            Integer applicationColumns) {

        EsmUtils esmUtils = new EsmUtils();
        UiUtils uiUtils = new UiUtils();

        EsmModelResourceSupport esmResource = EsmModelResourceSupport.esmModelResourceSupportBuilder()
                .resourceSet(esmModel.getResourceSet())
                .uri(esmModel.getUri())
                .build();

        for (ActorType actorType : esmResource.getStreamOfEsmAccesspointActorType().collect(Collectors.toList())) {
            executeForActorType(
                    esmModel,
                    uiModel,
                    actorType,
                    esmUtils,
                    uiUtils,
                    applicationType,
                    applicationColumns
            );
        }
    }
}
