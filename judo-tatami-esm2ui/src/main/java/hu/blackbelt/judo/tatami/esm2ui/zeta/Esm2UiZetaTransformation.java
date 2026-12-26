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
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.DataFeature;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.support.EsmModelResourceSupport;
import hu.blackbelt.judo.meta.ui.Action;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.OpenPageActionDefinition;
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.meta.ui.data.AttributeType;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.DataElement;
import hu.blackbelt.judo.meta.ui.data.OperationType;
import hu.blackbelt.judo.meta.ui.data.RelationType;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import hu.blackbelt.judo.meta.ui.runtime.UiUtils;
import hu.blackbelt.judo.meta.ui.support.UiModelResourceSupport;
import hu.blackbelt.judo.meta.ui.UiPackage;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.TabularReferenceFieldActionUtils;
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
import hu.blackbelt.judo.zeta.transformation.core.EquivalentDiscriminatedStrategy;
import hu.blackbelt.judo.zeta.transformation.core.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.ExecutionStrategy;
import hu.blackbelt.judo.zeta.transformation.core.TransformationExecutor;
import hu.blackbelt.judo.zeta.transformation.core.TransformationMetrics;
import hu.blackbelt.judo.zeta.transformation.core.TransformationRegistry;
import org.eclipse.emf.common.util.ECollections;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.*;

/**
 * Main entry point for Zeta-based ESM to UI transformation.
 * This class orchestrates the transformation of ESM models to UI models
 * using the Judo Zeta framework.
 */
public class Esm2UiZetaTransformation {

    private static final Logger log = LoggerFactory.getLogger(Esm2UiZetaTransformation.class);

    private static final java.util.concurrent.atomic.AtomicBoolean PARALLEL_WARNED = new java.util.concurrent.atomic.AtomicBoolean();

    /**
     * esm2ui always runs its rules sequentially. The parallel rule-by-rule path is not thread-safe on real models:
     * on rackinspect it fails with random EMF list exceptions (index out of bounds, class cast) or yields thousands
     * of stray roots and XMI ID collisions, while sequential runs are deterministic. A requested parallel run is
     * logged once and executed sequentially until the deferred-containment layer is fixed.
     * See change: split-etl-artifacts.
     */
    static boolean effectiveParallel(boolean requested) {
        if (requested && PARALLEL_WARNED.compareAndSet(false, true)) {
            log.warn("Parallel esm2ui execution is not thread-safe yet; running sequentially.");
        }
        return false;
    }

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
        registry.register(MenuItemGroupTransformations.class);
        registry.register(MenuItemAccessTransformations.class);
        registry.register(MenuItemOperationTransformations.class);
        registry.register(DataTypeOperationTransformations.class);

        // UI transformations
        registry.register(ContainerTransformations.class);
        registry.register(DataFieldTransformations.class);
        registry.register(VisualElementTransformations.class);
        registry.register(ActionButtonTransformations.class);
        registry.register(ButtonGroupTransformations.class);
        registry.register(ColumnTransformations.class);
        registry.register(RelationColumnTransformations.class);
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
     * @param parallel   whether to execute transformation rules in parallel
     */
    public void executeForActorType(
            EsmModel esmModel,
            UiModel uiModel,
            ActorType actorType,
            EsmUtils esmUtils,
            UiUtils uiUtils,
            String applicationType,
            Integer applicationColumns,
            boolean parallel) {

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

        // Register "esm" alias for the source ResourceSet to match ETL semantics
        // ETL uses "esm" in XMI IDs: GenericUser/(esm/_sourceId)/RuleName
        ctx.registerResource("esm", esmModel.getResourceSet());
        ctx.setPreferredSourceAlias("esm");

        // Register target packages so ZETA knows where to create target elements
        // Second parameter (false) - don't add elements to resource automatically
        // Only the Application root element should be explicitly added via ctx.addToResource()
        ctx.registerTargetPackage(UiPackage.eINSTANCE, false);
        ctx.registerTargetPackage(hu.blackbelt.judo.meta.ui.data.DataPackage.eINSTANCE, false);

        // Disable automatic addition of root elements to target resource
        // ETL semantics: elements are only in Resource.getContents() if they're true root elements.
        // With autoAddRootElements=false, createTarget() doesn't add elements to the resource.
        // Only the Application (the true root) should be added explicitly via ctx.addToResource().
        ctx.setAutoAddRootElements(false);

        // Enable ETL compatibility mode for activity-based processing
        // This enables @ActivityBased rules to only process activated elements
        ctx.setEtlCompatibilityMode(true);

        // Enable ETL-compatible equivalentDiscriminated cloning semantics
        // ETL's id.eol gives the first caller the original object (no clone) and clones
        // from its current (mutated) state for subsequent callers. This means mutations
        // (e.g., action.name += "::relation") propagate to future clones.
        ctx.setEquivalentDiscriminatedStrategy(EquivalentDiscriminatedStrategy.CLONE_CURRENT_STATE);

        // Set global ID prefix to match ETL semantics
        // ETL prefixes all XMI IDs with actorType.name: actor/(esm/_sourceId)/RuleName
        ctx.setGlobalIdPrefix(actorType.getName());

        // Set the transformation registry
        ctx.setTransformationRegistry(registry);

        // Inject context variables (equivalent to ETL inject context)
        // ActorType is passed via context attributes and retrieved in transformation rules
        ctx.setAttribute("actorType", actorType);
        ctx.setAttribute("esmUtils", esmUtils);
        ctx.setAttribute("uiUtils", uiUtils);
        ctx.setAttribute("applicationType", applicationType);
        ctx.setAttribute("applicationColumns", applicationColumns);

        // Pre-compute exposed relations set ONCE per actor and cache in context.
        // getExposedRelations() does a full recursive model walk; calling it on every guard evaluation
        // causes 9000+ms overhead. This single pre-computation eliminates that repeated work.
        ctx.setAttribute("exposedRelations", EsmActorTypeExtensions.getExposedRelations(actorType));

        // Reset the isGenerated() transfer-objects in-place cache for this actor.
        EsmClassExtensions.clearCache();

        // Execute transformations using the builder pattern
        TransformationExecutor executor = TransformationExecutor.builder()
                .registry(registry)
                .context(ctx)
                .parallel(effectiveParallel(parallel))
                .executionStrategy(ExecutionStrategy.RULE_BY_RULE)
                .etlCompatibilityMode(true)  // Enable activity-based processing for @ActivityBased rules
                .build();

        // Enable metrics only when explicitly requested via system property
        boolean metricsEnabled = Boolean.getBoolean("judo.zeta.metrics");
        TransformationMetrics.reset();
        if (metricsEnabled) {
            TransformationMetrics.enable();
        }
        TransformationMetrics.startTransformation();

        // Use no-arg transform() which collects elements based on rule registration order.
        // This matches ETL's rule-first execution semantics where rules are processed in import order
        // (e.g., relationFeatureView.etl before accessView.etl), ensuring that equivalentDiscriminated
        // calls for the same source element happen in the correct order.
        executor.transform();

        // Fix orphaned OperationTypes and OperationParameterTypes
        // This must run FIRST because other post-processing steps depend on OperationTypes being properly contained
        long postProcStart = TransformationMetrics.isEnabled() ? System.nanoTime() : 0;
        fixOrphanedOperationTypes(actorType, ctx);
        if (TransformationMetrics.isEnabled()) {
            TransformationMetrics.addPostProcessingNanos(System.nanoTime() - postProcStart);
        }

        // Fix missing ClassTypes in dataElements - some ClassTypes may be created before their Application exists
        postProcStart = TransformationMetrics.isEnabled() ? System.nanoTime() : 0;
        fixMissingClassTypesInDataElements(actorType, ctx);
        if (TransformationMetrics.isEnabled()) {
            TransformationMetrics.addPostProcessingNanos(System.nanoTime() - postProcStart);
        }

        // Add inherited elements (equivalent to ETL post block calling addMissedInheritedElements)
        postProcStart = TransformationMetrics.isEnabled() ? System.nanoTime() : 0;
        addMissedInheritedElements(actorType, ctx);
        if (TransformationMetrics.isEnabled()) {
            TransformationMetrics.addPostProcessingNanos(System.nanoTime() - postProcStart);
        }

        // Fix CallOperationActionDefinition.operation references to point to cloned OperationTypes
        // This must run AFTER addMissedInheritedElements because that's when cloned OperationTypes are created
        postProcStart = TransformationMetrics.isEnabled() ? System.nanoTime() : 0;
        fixCallOperationActionDefinitions(actorType, ctx, uiModel);
        if (TransformationMetrics.isEnabled()) {
            TransformationMetrics.addPostProcessingNanos(System.nanoTime() - postProcStart);
        }

        // Fix OperationFormCallAction.targetDataElement for inherited operations
        // Must run AFTER addMissedInheritedElements (clones exist) and fixCallOperationActionDefinitions
        postProcStart = TransformationMetrics.isEnabled() ? System.nanoTime() : 0;
        fixInheritedOperationTargetDataElements(actorType, ctx);
        if (TransformationMetrics.isEnabled()) {
            TransformationMetrics.addPostProcessingNanos(System.nanoTime() - postProcStart);
        }


        // Canonical order of Container.children, NavigationController.items and NavigationItem.items of this
        // actor's application (ETL post block sortBy). Must run after every step that adds children or items.
        postProcStart = TransformationMetrics.isEnabled() ? System.nanoTime() : 0;
        Esm2UiCanonicalOrder.apply(ctx);
        if (TransformationMetrics.isEnabled()) {
            TransformationMetrics.addPostProcessingNanos(System.nanoTime() - postProcStart);
        }

        // Post-processing
        postProcStart = TransformationMetrics.isEnabled() ? System.nanoTime() : 0;
        postExecution(uiModel);
        if (TransformationMetrics.isEnabled()) {
            TransformationMetrics.addPostProcessingNanos(System.nanoTime() - postProcStart);
        }

        // Fix targetPageDefinition references after postExecution to ensure all pages are available
        // This must run AFTER postExecution because that's when all pages are finalized
        postProcStart = TransformationMetrics.isEnabled() ? System.nanoTime() : 0;
        // fixTargetPageDefinitions: REMOVED - with proper equivalentDiscriminated CLONE_CURRENT_STATE
        // semantics, lazy rules now correctly set targetPageDefinition on the original, and clones
        // inherit the value at clone time. Actions with null targetPageDefinition are intentionally
        // null (matching ETL recursive cloning semantics). The fixTargetPageDefinitions workaround
        // was incorrectly overwriting these null values.
        // fixTargetPageDefinitions(actorType, ctx, uiModel);
        if (TransformationMetrics.isEnabled()) {
            TransformationMetrics.addPostProcessingNanos(System.nanoTime() - postProcStart);
        }

        // Propagate targetPageDefinition from Output::View pages to other pages' OperationFormCallActions.
        // In ETL, clone-from-base semantics cause all discriminated clones to inherit targetPageDefinition
        // set on the base by OperationOutputPageDefinition. In ZETA, each discriminated instance is
        // independent, so we propagate the value here in post-processing.
        postProcStart = TransformationMetrics.isEnabled() ? System.nanoTime() : 0;
        propagateOutputPageTargetPageDefinitions(actorType, ctx, uiModel);
        if (TransformationMetrics.isEnabled()) {
            TransformationMetrics.addPostProcessingNanos(System.nanoTime() - postProcStart);
        }

        // Collect ActionDefinitions from Actions and add them to the resource BEFORE XMI ID assignment.
        // ActionDefinitions created by @Lazy rules may not be in the resource yet.
        // If we assign XMI IDs first, these elements appear as [ORPHAN] false positives.
        postProcStart = TransformationMetrics.isEnabled() ? System.nanoTime() : 0;
        collectActionDefinitionsFromActions(uiModel);
        if (TransformationMetrics.isEnabled()) {
            TransformationMetrics.addPostProcessingNanos(System.nanoTime() - postProcStart);
        }

        // Collect ClassTypes from references and add them to the resource BEFORE XMI ID assignment.
        // Same reasoning as ActionDefinitions above.
        postProcStart = TransformationMetrics.isEnabled() ? System.nanoTime() : 0;
        collectOrphanClassTypes(uiModel);
        if (TransformationMetrics.isEnabled()) {
            TransformationMetrics.addPostProcessingNanos(System.nanoTime() - postProcStart);
        }

        // Apply all pending XMI IDs to ensure elements added through containment have proper IDs.
        // This must run AFTER collect steps so all elements are in the resource,
        // preventing false [ORPHAN] warnings in stderr.
        long stagingStart = TransformationMetrics.isEnabled() ? System.nanoTime() : 0;
        ctx.applyAllPendingXmiIds();
        if (TransformationMetrics.isEnabled()) {
            TransformationMetrics.addStagingCommitNanos(System.nanoTime() - stagingStart);
        }

        // Clean up orphaned root elements from Resource.getContents()
        // With autoAddRootElements=true, all elements created via createTarget() are added to
        // the resource. When they're added to containment references, EMF should automatically
        // remove them from Resource.getContents(), but this doesn't always happen correctly.
        // This step explicitly removes elements that have a container (i.e., are properly contained).
        postProcStart = TransformationMetrics.isEnabled() ? System.nanoTime() : 0;
        cleanupOrphanedRootElements(uiModel);
        if (TransformationMetrics.isEnabled()) {
            TransformationMetrics.addPostProcessingNanos(System.nanoTime() - postProcStart);
        }

        // End timing the transformation
        TransformationMetrics.endTransformation();

        if (TransformationMetrics.isEnabled()) {
            log.info("=== TRANSFORMATION METRICS ===\n{}", TransformationMetrics.getReport());
            TransformationMetrics.disable();
        }

        log.debug("Completed Zeta transformation for actor type: {}", actorType.getName());
    }

    /**
     * Collect ActionDefinitions from Actions and add them to the resource.
     * ActionDefinitions created by @Lazy rules may not be added to the resource automatically.
     * This method iterates over all Actions and adds their ActionDefinitions to the resource.
     */
    private void collectActionDefinitionsFromActions(UiModel uiModel) {
        org.eclipse.emf.ecore.resource.Resource resource = uiModel.getResource();
        if (resource == null) {
            log.warn("collectActionDefinitionsFromActions: No resource found in UiModel");
            return;
        }

        // Use TreeIterator to find all Actions in the model
        java.util.Set<hu.blackbelt.judo.meta.ui.ActionDefinition> actionDefs = new java.util.LinkedHashSet<>();
        for (org.eclipse.emf.ecore.EObject root : new java.util.ArrayList<>(resource.getContents())) {
            org.eclipse.emf.common.util.TreeIterator<org.eclipse.emf.ecore.EObject> iter = root.eAllContents();
            while (iter.hasNext()) {
                org.eclipse.emf.ecore.EObject obj = iter.next();
                if (obj instanceof hu.blackbelt.judo.meta.ui.Action) {
                    hu.blackbelt.judo.meta.ui.Action action = (hu.blackbelt.judo.meta.ui.Action) obj;
                    hu.blackbelt.judo.meta.ui.ActionDefinition actionDef = action.getActionDefinition();
                    if (actionDef != null && actionDef.eResource() == null) {
                        actionDefs.add(actionDef);
                    }
                }
            }
        }

        // Add orphan ActionDefinitions to the resource
        if (!actionDefs.isEmpty()) {
            resource.getContents().addAll(actionDefs);
            log.debug("collectActionDefinitionsFromActions: added {} ActionDefinitions to resource",
                    actionDefs.size());
        }
    }

    /**
     * Collect orphan ClassTypes from references and add them to the resource.
     * ClassTypes created by @Lazy rules may not be added to the resource automatically.
     * This method iterates over all elements and finds ClassTypes that are referenced
     * but not in any resource.
     */
    private void collectOrphanClassTypes(UiModel uiModel) {
        org.eclipse.emf.ecore.resource.Resource resource = uiModel.getResource();
        if (resource == null) {
            log.warn("collectOrphanClassTypes: No resource found in UiModel");
            return;
        }

        // Find all orphan ClassTypes referenced by any element in the model
        java.util.Set<ClassType> orphanClassTypes = new java.util.LinkedHashSet<>();
        for (org.eclipse.emf.ecore.EObject root : new java.util.ArrayList<>(resource.getContents())) {
            org.eclipse.emf.common.util.TreeIterator<org.eclipse.emf.ecore.EObject> iter = root.eAllContents();
            while (iter.hasNext()) {
                org.eclipse.emf.ecore.EObject obj = iter.next();
                // Check all references of this object for orphan ClassTypes
                for (org.eclipse.emf.ecore.EReference ref : obj.eClass().getEAllReferences()) {
                    if (!ref.isContainment()) {
                        Object value = obj.eGet(ref);
                        if (value instanceof ClassType) {
                            ClassType classType = (ClassType) value;
                            if (classType.eResource() == null) {
                                orphanClassTypes.add(classType);
                            }
                        } else if (value instanceof java.util.Collection) {
                            for (Object item : (java.util.Collection<?>) value) {
                                if (item instanceof ClassType) {
                                    ClassType classType = (ClassType) item;
                                    if (classType.eResource() == null) {
                                        orphanClassTypes.add(classType);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Add orphan ClassTypes to the resource
        if (!orphanClassTypes.isEmpty()) {
            resource.getContents().addAll(orphanClassTypes);
            log.debug("collectOrphanClassTypes: added {} ClassTypes to resource",
                    orphanClassTypes.size());
        }
    }

    /**
     * Clean up orphaned root elements from the target model's resource.
     * With autoAddRootElements=true, createTarget() adds all elements to Resource.getContents().
     * EMF should remove them when they're added to containment references, but this doesn't
     * always work correctly. This method explicitly removes elements that have a container.
     */
    private void cleanupOrphanedRootElements(UiModel uiModel) {
        org.eclipse.emf.ecore.resource.Resource resource = uiModel.getResource();
        if (resource == null) {
            log.warn("cleanupOrphanedRootElements: No resource found in UiModel");
            return;
        }

        int beforeCount = resource.getContents().size();

        // Collect elements that have a container (i.e., are properly contained)
        java.util.List<org.eclipse.emf.ecore.EObject> toRemove = new java.util.ArrayList<>();
        for (org.eclipse.emf.ecore.EObject element : resource.getContents()) {
            if (element.eContainer() != null) {
                toRemove.add(element);
            }
        }

        // Remove elements that have a container
        resource.getContents().removeAll(toRemove);

        // Also remove non-Application elements that shouldn't be root elements
        // Application, ActionDefinitions, and ClassTypes should be root elements in the UI model
        // ActionDefinitions are referenced by Actions but not contained - they must be root elements
        // ClassTypes may be orphaned if created via @Lazy and not added to Application.dataElements
        java.util.List<org.eclipse.emf.ecore.EObject> nonAppRoots = new java.util.ArrayList<>();
        for (org.eclipse.emf.ecore.EObject element : resource.getContents()) {
            if (!(element instanceof Application)
                    && !(element instanceof hu.blackbelt.judo.meta.ui.ActionDefinition)
                    && !(element instanceof ClassType)) {
                nonAppRoots.add(element);
            }
        }
        resource.getContents().removeAll(nonAppRoots);

        int afterCount = resource.getContents().size();
        if (toRemove.size() > 0 || nonAppRoots.size() > 0) {
            log.debug("cleanupOrphanedRootElements: removed {} contained elements, {} non-Application roots (before={}, after={})",
                    toRemove.size(), nonAppRoots.size(), beforeCount, afterCount);
        }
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

        // Debug logging to verify ClassTypes and their attributes
        for (Application app : uiResource.getStreamOfUiApplication().collect(Collectors.toList())) {
            log.debug("postExecution: Application {} has {} dataElements", app.getName(), app.getDataElements().size());
            app.getDataElements().stream()
                .filter(e -> e instanceof ClassType)
                .map(e -> (ClassType) e)
                .forEach(ct -> {
                    log.debug("  ClassType {} has {} attributes", ct.getName(), ct.getAttributes().size());
                    ct.getAttributes().forEach(a -> {
                        log.debug("    - {} (isProfilePicture={})", a.getName(), a.isIsProfilePicture());
                    });
                });
        }
        log.debug("Post-execution processing completed");
    }

    /**
     * Fix orphaned OperationTypes and OperationParameterTypes that weren't properly contained during transformation.
     *
     * This happens when:
     * 1. OperationType is created but its containing ClassType wasn't available yet (ClassType lookup returned null)
     * 2. OperationParameterType is created but OperationType wasn't attached to any resource
     *
     * This fix must run BEFORE other post-processing steps that depend on OperationTypes/OperationParameterTypes
     * being properly contained (e.g., OperationFormInputTransformations checks inputParam.eResource()).
     */
    private void fixOrphanedOperationTypes(ActorType actorType, TransformationContext ctx) {
        Application application = ctx.equivalent(actorType, APPLICATION);
        if (application == null) {
            log.warn("fixOrphanedOperationTypes: No Application found for actorType {}", actorType.getName());
            return;
        }

        int fixedOperationTypes = 0;
        int fixedInputParams = 0;
        int fixedOutputParams = 0;
        int fixedFaultParams = 0;
        int fixedClassTypeTargets = 0;

        // Get all Operations for this actorType's exposed classes
        for (hu.blackbelt.judo.meta.esm.structure.Class exposedClass : EsmActorTypeExtensions.getExposedClasses(actorType)) {
            if (!(exposedClass instanceof TransferObjectType)) {
                continue;
            }
            TransferObjectType tot = (TransferObjectType) exposedClass;
            ClassType classType = ctx.equivalent(tot, CLASS_TYPE);

            if (classType == null) {
                log.debug("fixOrphanedOperationTypes: No ClassType for {}", tot.getName());
                continue;
            }

            // Ensure ClassType is in dataElements (needed for eResource to work)
            if (!application.getDataElements().contains(classType)) {
                application.getDataElements().add(classType);
                log.debug("fixOrphanedOperationTypes: Added ClassType {} to dataElements", classType.getName());
            }

            // Process all operations on this TransferObjectType
            for (Operation op : tot.getOperations()) {
                OperationType opType = ctx.equivalent(op, OPERATION_TYPE);
                if (opType == null) {
                    log.debug("fixOrphanedOperationTypes: No OperationType for {}.{}", tot.getName(), op.getName());
                    continue;
                }

                // Fix OperationType containment if not contained
                if (opType.eContainer() == null) {
                    if (!classType.getOperations().contains(opType)) {
                        classType.getOperations().add(opType);
                        fixedOperationTypes++;
                        log.debug("fixOrphanedOperationTypes: Added OperationType {} to ClassType {}",
                            opType.getName(), classType.getName());
                    }
                }

                // Fix input parameter
                if (op.getInput() != null && opType.getInput() == null) {
                    hu.blackbelt.judo.meta.ui.data.OperationParameterType inputParam =
                        ctx.equivalent(op.getInput(), OPERATION_INPUT_PARAMETER_TYPE);
                    if (inputParam != null) {
                        opType.setInput(inputParam);
                        fixedInputParams++;
                        log.debug("fixOrphanedOperationTypes: Fixed input param for OperationType {}", opType.getName());
                    }
                }

                // Fix input parameter target ClassType if null
                if (opType.getInput() != null && opType.getInput().getTarget() == null && op.getInput() != null) {
                    hu.blackbelt.judo.meta.esm.structure.Class inputTarget = op.getInput().getTarget();
                    if (inputTarget != null) {
                        ClassType inputTargetClassType = ctx.equivalent(inputTarget, CLASS_TYPE);
                        if (inputTargetClassType != null) {
                            opType.getInput().setTarget(inputTargetClassType);
                            fixedClassTypeTargets++;
                            log.debug("fixOrphanedOperationTypes: Fixed input param target for OperationType {}", opType.getName());
                        }
                    }
                }

                // Fix output parameter
                if (op.getOutput() != null && opType.getOutput() == null) {
                    hu.blackbelt.judo.meta.ui.data.OperationParameterType outputParam =
                        ctx.equivalent(op.getOutput(), OPERATION_OUTPUT_PARAMETER_TYPE);
                    if (outputParam != null) {
                        opType.setOutput(outputParam);
                        fixedOutputParams++;
                        log.debug("fixOrphanedOperationTypes: Fixed output param for OperationType {}", opType.getName());
                    }
                }

                // Fix output parameter target ClassType if null
                if (opType.getOutput() != null && opType.getOutput().getTarget() == null && op.getOutput() != null) {
                    hu.blackbelt.judo.meta.esm.structure.Class outputTarget = op.getOutput().getTarget();
                    if (outputTarget != null) {
                        ClassType outputTargetClassType = ctx.equivalent(outputTarget, CLASS_TYPE);
                        if (outputTargetClassType != null) {
                            opType.getOutput().setTarget(outputTargetClassType);
                            fixedClassTypeTargets++;
                            log.debug("fixOrphanedOperationTypes: Fixed output param target for OperationType {}", opType.getName());
                        }
                    }
                }

                // Fix fault parameters
                for (hu.blackbelt.judo.meta.esm.operation.Parameter fault : op.getFaults()) {
                    boolean hasFault = opType.getFaults().stream()
                        .anyMatch(f -> f.getName().equals(fault.getName()));
                    if (!hasFault) {
                        hu.blackbelt.judo.meta.ui.data.OperationParameterType faultParam =
                            ctx.equivalent(fault, OPERATION_FAULT_PARAMETER_TYPE);
                        if (faultParam != null) {
                            opType.getFaults().add(faultParam);
                            fixedFaultParams++;
                            log.debug("fixOrphanedOperationTypes: Fixed fault param {} for OperationType {}",
                                fault.getName(), opType.getName());
                        }
                    }
                }
            }
        }

        if (fixedOperationTypes > 0 || fixedInputParams > 0 || fixedOutputParams > 0 || fixedFaultParams > 0 || fixedClassTypeTargets > 0) {
            log.debug("fixOrphanedOperationTypes: Fixed {} OperationTypes, {} input params, {} output params, {} fault params, {} ClassType targets",
                fixedOperationTypes, fixedInputParams, fixedOutputParams, fixedFaultParams, fixedClassTypeTargets);
        }
    }

    private void fixMissingClassTypesInDataElements(ActorType actorType, TransformationContext ctx) {
        // Get the Application for this actorType
        Application application = ctx.equivalent(actorType, APPLICATION);
        if (application == null) {
            log.warn("fixMissingClassTypesInDataElements: No Application found for actorType {}", actorType.getName());
            return;
        }

        // Get all directly exposed classes for this actorType
        java.util.Set<hu.blackbelt.judo.meta.esm.structure.Class> directlyExposed =
                EsmActorTypeExtensions.getDirectlyExposedClasses(actorType);

        // For each directly exposed class, ensure its ClassType is in dataElements
        for (hu.blackbelt.judo.meta.esm.structure.Class exposedClass : directlyExposed) {
            ClassType classType = ctx.equivalent(exposedClass, CLASS_TYPE);
            if (classType != null && !application.getDataElements().contains(classType)) {
                application.getDataElements().add(classType);
                log.debug("fixMissingClassTypesInDataElements: Added ClassType {} to Application {} dataElements",
                        classType.getName(), application.getName());
            }
        }

        // Also check for classes with UI elements (view/form/table)
        for (hu.blackbelt.judo.meta.esm.structure.Class clazz : EsmActorTypeExtensions.getExposedClasses(actorType)) {
            if (clazz instanceof TransferObjectType) {
                TransferObjectType tot = (TransferObjectType) clazz;
                boolean hasUI = tot.getView() != null || tot.getForm() != null || tot.getTable() != null;
                if (hasUI) {
                    ClassType classType = ctx.equivalent(clazz, CLASS_TYPE);
                    if (classType != null && !application.getDataElements().contains(classType)) {
                        application.getDataElements().add(classType);
                        log.debug("fixMissingClassTypesInDataElements: Added ClassType {} (has UI) to Application {} dataElements",
                                classType.getName(), application.getName());
                    }
                }
            }
        }
    }

    /**
     * Fix CallOperationActionDefinition.operation references to point to cloned OperationTypes.
     * During transformation, CallOperationActionDefinition.operation is set to the original OperationType
     * (from the class that defines the operation). However, for inherited operations, the test expects
     * it to reference the cloned OperationType from the inheriting class.
     *
     * This method iterates through all CallOperationActionDefinitions and updates the operation
     * reference to point to the cloned OperationType from the correct ClassType.
     */
    private void fixCallOperationActionDefinitions(ActorType actorType, TransformationContext ctx, UiModel uiModel) {
        UiModelResourceSupport uiResource = UiModelResourceSupport.uiModelResourceSupportBuilder()
                .resourceSet(uiModel.getResourceSet())
                .uri(uiModel.getUri())
                .build();

        // Get all CallOperationActionDefinitions and InputSelectorCallOperationActionDefinitions
        // Use manual iteration with null safety — the generated getStreamOf* methods call getClass()
        // on each element internally, causing NPE if the resource has null entries from parallel writes
        java.util.List<hu.blackbelt.judo.meta.ui.CallOperationActionDefinition> callOpDefs = new java.util.ArrayList<>();
        java.util.List<hu.blackbelt.judo.meta.ui.InputSelectorCallOperationActionDefinition> inputSelectorDefs = new java.util.ArrayList<>();
        java.util.List<Action> allActions = new java.util.ArrayList<>();
        for (org.eclipse.emf.ecore.resource.Resource res : uiModel.getResourceSet().getResources()) {
            for (org.eclipse.emf.ecore.EObject root : new java.util.ArrayList<>(res.getContents())) {
                if (root == null) continue;
                java.util.Iterator<org.eclipse.emf.ecore.EObject> it = root.eAllContents();
                while (it.hasNext()) {
                    org.eclipse.emf.ecore.EObject obj = it.next();
                    if (obj == null) continue;
                    if (obj instanceof hu.blackbelt.judo.meta.ui.CallOperationActionDefinition) {
                        callOpDefs.add((hu.blackbelt.judo.meta.ui.CallOperationActionDefinition) obj);
                    }
                    if (obj instanceof hu.blackbelt.judo.meta.ui.InputSelectorCallOperationActionDefinition) {
                        inputSelectorDefs.add((hu.blackbelt.judo.meta.ui.InputSelectorCallOperationActionDefinition) obj);
                    }
                    if (obj instanceof Action) {
                        allActions.add((Action) obj);
                    }
                }
            }
        }
        log.debug("fixCallOperationActionDefinitions: found {} InputSelectorCallOperationActionDefinitions", inputSelectorDefs.size());

        // Get all ClassTypes for lookup
        java.util.Map<String, ClassType> classTypesByName = new java.util.HashMap<>();
        Application application = ctx.equivalent(actorType, APPLICATION);
        if (application != null) {
            for (DataElement de : application.getDataElements()) {
                if (de instanceof ClassType) {
                    classTypesByName.put(de.getName(), (ClassType) de);
                }
            }
        }

        for (hu.blackbelt.judo.meta.ui.CallOperationActionDefinition callOpDef : callOpDefs) {
            OperationType currentOp = callOpDef.getOperation();
            if (currentOp == null) {
                log.debug("fixCallOperationActionDefinitions: skipping {} - no operation", callOpDef.getName());
                continue;
            }

            // Find the Button that contains this CallOperationActionDefinition
            // and trace up to find the ClassType
            ClassType targetClassType = findContainerClassType(callOpDef, application);
            if (targetClassType == null) {
                log.debug("fixCallOperationActionDefinitions: skipping {} op={} - no target ClassType found",
                    callOpDef.getName(), currentOp.getName());
                continue;
            }

            // Check if targetClassType has a cloned operation with the same name
            String opName = currentOp.getName();
            OperationType clonedOp = null;
            for (OperationType op : targetClassType.getOperations()) {
                if (op.getName().equals(opName)) {
                    clonedOp = op;
                    break;
                }
            }

            // Update reference if we found a different (cloned) operation
            if (clonedOp != null && clonedOp != currentOp) {
                callOpDef.setOperation(clonedOp);
                log.debug("fixCallOperationActionDefinitions: Fixed {} from {} to {} for ClassType {}",
                    callOpDef.getName(), currentOp.getName(), clonedOp.getName(), targetClassType.getName());

                // Also fix the Button's dataElement if it references the original operation
                org.eclipse.emf.ecore.EObject container = callOpDef.eContainer();
                if (container instanceof hu.blackbelt.judo.meta.ui.Button) {
                    hu.blackbelt.judo.meta.ui.Button button = (hu.blackbelt.judo.meta.ui.Button) container;
                    if (button.getDataElement() == currentOp) {
                        button.setDataElement(clonedOp);
                        log.debug("fixCallOperationActionDefinitions: Also fixed Button.dataElement for {}",
                            button.getName());
                    }
                }
            } else {
                log.debug("fixCallOperationActionDefinitions: {} op={} targetClass={} - no change needed (clonedOp={})",
                    callOpDef.getName(), opName, targetClassType.getName(), clonedOp != null ? clonedOp.getName() : "null");
            }
        }

        // Also process InputSelectorCallOperationActionDefinitions
        for (hu.blackbelt.judo.meta.ui.InputSelectorCallOperationActionDefinition inputSelectorDef : inputSelectorDefs) {
            OperationType currentOp = inputSelectorDef.getOperation();
            if (currentOp == null) {
                log.debug("fixCallOperationActionDefinitions: skipping InputSelector {} - no operation", inputSelectorDef.getName());
                continue;
            }

            // Find the ClassType from the name pattern
            ClassType targetClassType = findContainerClassTypeFromName(inputSelectorDef.getName(), application);
            if (targetClassType == null) {
                log.debug("fixCallOperationActionDefinitions: skipping InputSelector {} op={} - no target ClassType found",
                    inputSelectorDef.getName(), currentOp.getName());
                continue;
            }

            // Check if targetClassType has a cloned operation with the same name
            String opName = currentOp.getName();
            OperationType clonedOp = null;
            for (OperationType op : targetClassType.getOperations()) {
                if (op.getName().equals(opName)) {
                    clonedOp = op;
                    break;
                }
            }

            // Update reference if we found a different (cloned) operation
            if (clonedOp != null && clonedOp != currentOp) {
                inputSelectorDef.setOperation(clonedOp);
                log.debug("fixCallOperationActionDefinitions: Fixed InputSelector {} from {} to {} for ClassType {}",
                    inputSelectorDef.getName(), currentOp.getName(), clonedOp.getName(), targetClassType.getName());

                // Also fix the Button's dataElement if it references the original operation
                org.eclipse.emf.ecore.EObject container = inputSelectorDef.eContainer();
                if (container instanceof hu.blackbelt.judo.meta.ui.Button) {
                    hu.blackbelt.judo.meta.ui.Button button = (hu.blackbelt.judo.meta.ui.Button) container;
                    if (button.getDataElement() == currentOp) {
                        button.setDataElement(clonedOp);
                        log.debug("fixCallOperationActionDefinitions: Also fixed InputSelector Button.dataElement for {}",
                            button.getName());
                    }
                }
            } else {
                log.debug("fixCallOperationActionDefinitions: InputSelector {} op={} targetClass={} - no change needed (clonedOp={})",
                    inputSelectorDef.getName(), opName, targetClassType.getName(), clonedOp != null ? clonedOp.getName() : "null");
            }
        }

        // Link InputSelectorCallOperationActionDefinitions to Actions and PageDefinitions
        // This is needed because the rules run in arbitrary order and may not find each other
        linkInputSelectorActionDefinitions(application, inputSelectorDefs);
    }

    /**
     * Link InputSelectorCallOperationActionDefinitions to their corresponding Actions and PageDefinitions.
     * This handles the case where these objects are created in separate rules that run in arbitrary order.
     */
    private void linkInputSelectorActionDefinitions(Application application,
            java.util.List<hu.blackbelt.judo.meta.ui.InputSelectorCallOperationActionDefinition> inputSelectorDefs) {

        // Get all Actions that should have InputSelectorCallOperationActionDefinition
        java.util.List<Action> allActions = application.getPages().stream()
            .flatMap(p -> p.getActions().stream())
            .collect(Collectors.toList());

        // Also get Actions from buttons
        UiModelResourceSupport uiResourceTemp = null;
        try {
            uiResourceTemp = UiModelResourceSupport.uiModelResourceSupportBuilder()
                .resourceSet(application.eResource().getResourceSet())
                .uri(org.eclipse.emf.common.util.URI.createURI(application.eResource().getURI().toString()))
                .build();
        } catch (Exception e) {
            log.debug("Could not create UiModelResourceSupport for linking: {}", e.getMessage());
        }

        if (uiResourceTemp == null) {
            return;
        }

        UiModelResourceSupport uiResource = uiResourceTemp;

        // Find Actions that don't have actionDefinition set and match by name pattern
        java.util.List<Action> actionsWithoutDef = allActions.stream()
            .filter(a -> a.getActionDefinition() == null && a.getName() != null && a.getName().contains("::OperationFormMappedInputSelectorCallOperationAction"))
            .collect(Collectors.toList());

        log.debug("linkInputSelectorActionDefinitions: found {} Actions without actionDefinition, {} InputSelectorDefs",
            actionsWithoutDef.size(), inputSelectorDefs.size());

        for (Action action : actionsWithoutDef) {
            // Find matching InputSelectorCallOperationActionDefinition by name prefix
            String actionNamePrefix = action.getName().replace("::OperationFormMappedInputSelectorCallOperationAction", "");

            for (hu.blackbelt.judo.meta.ui.InputSelectorCallOperationActionDefinition inputSelectorDef : inputSelectorDefs) {
                String defNamePrefix = inputSelectorDef.getName().replace("::CallOperation", "");
                if (actionNamePrefix.equals(defNamePrefix)) {
                    action.setActionDefinition(inputSelectorDef);
                    log.debug("linkInputSelectorActionDefinitions: linked Action {} to InputSelectorDef {}",
                        action.getName(), inputSelectorDef.getName());
                    break;
                }
            }
        }

        // Find PageDefinitions that don't have selector call action and add it
        for (PageDefinition page : application.getPages()) {
            if (page.getName() != null && page.getName().contains("::Relation::Table::CallSelector")) {
                // Check if page has an action with InputSelectorCallOperationActionDefinition
                boolean hasInputSelectorAction = page.getActions().stream()
                    .anyMatch(a -> a.getActionDefinition() instanceof hu.blackbelt.judo.meta.ui.InputSelectorCallOperationActionDefinition);

                if (!hasInputSelectorAction) {
                    // Find the corresponding action
                    String pageNamePrefix = page.getName().replace("::Relation::Table::CallSelector", "");
                    for (Action action : allActions) {
                        if (action.getName() != null && action.getName().startsWith(pageNamePrefix)
                            && action.getName().contains("::OperationFormMappedInputSelectorCallOperationAction")
                            && action.getActionDefinition() instanceof hu.blackbelt.judo.meta.ui.InputSelectorCallOperationActionDefinition) {
                            page.getActions().add(action);
                            log.debug("linkInputSelectorActionDefinitions: added Action {} to PageDefinition {}",
                                action.getName(), page.getName());
                            break;
                        }
                    }
                }
            }
        }

        // Set targetPageDefinition for Actions with InputSelectorCallOperationActionDefinition
        // The targetPageDefinition should be the output PageDefinition for the operation
        for (Action action : allActions) {
            if (action.getActionDefinition() instanceof hu.blackbelt.judo.meta.ui.InputSelectorCallOperationActionDefinition
                && action.getTargetPageDefinition() == null) {
                // Find the output page by name pattern
                // Action name: E3::e3View::g::op3::OperationFormMappedInputSelectorCallOperationAction
                // Output page name: E3::e3View::op3::Output::View
                String actionName = action.getName();
                log.debug("linkInputSelectorActionDefinitions: looking for targetPage for Action: {}", actionName);
                if (actionName != null && actionName.contains("::OperationFormMappedInputSelectorCallOperationAction")) {
                    String prefix = actionName.replace("::OperationFormMappedInputSelectorCallOperationAction", "");
                    // prefix is like E3::e3View::g::op3
                    // We need E3::e3View::op3::Output::View
                    // Split by :: and reconstruct without the group segment
                    String[] parts = prefix.split("::");
                    if (parts.length >= 3) {
                        // parts[0] = E3, parts[1] = e3View, parts[2] = g (group), parts[3] = op3
                        // For tables like E3::e3Table::tableop3::op3, parts would be [E3, e3Table, tableop3, op3]
                        String opName = parts[parts.length - 1];  // last part is operation name
                        // Build base path without the group name (second to last segment)
                        StringBuilder basePath = new StringBuilder();
                        for (int i = 0; i < parts.length - 2; i++) {
                            if (i > 0) basePath.append("::");
                            basePath.append(parts[i]);
                        }

                        // Look for output page: basePath::opName::Output::View
                        String outputPagePattern = basePath + "::" + opName + "::Output::View";
                        log.debug("linkInputSelectorActionDefinitions: looking for page with pattern: {}", outputPagePattern);

                        boolean found = false;
                        for (PageDefinition page : application.getPages()) {
                            if (page.getName() != null && page.getName().equals(outputPagePattern)) {
                                action.setTargetPageDefinition(page);
                                log.debug("linkInputSelectorActionDefinitions: set targetPageDefinition {} for Action {}",
                                    page.getName(), action.getName());
                                found = true;
                                break;
                            }
                        }
                        if (!found) {
                            // Log available pages for debugging
                            java.util.List<String> outputPages = application.getPages().stream()
                                .filter(p -> p.getName() != null && p.getName().contains("::Output::View"))
                                .map(PageDefinition::getName)
                                .collect(Collectors.toList());
                            log.debug("linkInputSelectorActionDefinitions: no match found. Available output pages: {}", outputPages);
                        }
                    }
                }
            }
        }
    }

    /**
    /**
     * Fix targetDataElement on OperationFormCallActions for inherited operations.
     * During main transformation, the cloned OperationType doesn't exist yet, so
     * targetDataElement is null. After addMissedInheritedElements creates the clones,
     * we scan pages for actions with null targetDataElement and fix them.
     */
    private void fixInheritedOperationTargetDataElements(ActorType actorType, TransformationContext ctx) {
        Application application = ctx.equivalent(actorType, APPLICATION);
        if (application == null) return;

        for (PageDefinition page : application.getPages()) {
            for (Action action : page.getActions()) {
                if (action == null) continue;
                if (action.getTargetDataElement() != null) continue;
                String actionName = action.getName();
                if (actionName == null || !actionName.contains("::OperationFormCallAction")) continue;

                // Extract ClassType name and operation name from action name
                // Pattern: ClassType::View::opName::OperationFormCallAction
                String[] parts = actionName.split("::");
                if (parts.length < 3) continue;
                String classTypeName = parts[0];
                String opName = parts[parts.length - 2];

                // Find the ClassType and OperationType
                for (DataElement de : application.getDataElements()) {
                    if (de instanceof ClassType && de.getName().equals(classTypeName)) {
                        ClassType ct = (ClassType) de;
                        for (OperationType opType : ct.getOperations()) {
                            if (opType.getName().equals(opName)) {
                                action.setTargetDataElement(opType);
                                log.debug("fixInheritedOperationTargetDataElements: set targetDataElement={} on {}",
                                    opType.getName(), actionName);
                                break;
                            }
                        }
                        break;
                    }
                }
            }
        }
    }

    /**
     * Find the ClassType from a name string.
     * The naming pattern is "E2::e2View::g::op1::..." where E2 is the ClassType name.
     */
    private ClassType findContainerClassTypeFromName(String name, Application application) {
        if (name == null || name.isEmpty()) {
            return null;
        }

        // Extract the first segment before "::" which should be the ClassType name
        String classTypeName = name.contains("::") ? name.substring(0, name.indexOf("::")) : name;

        // Look up the ClassType by name
        for (DataElement de : application.getDataElements()) {
            if (de instanceof ClassType && de.getName().equals(classTypeName)) {
                return (ClassType) de;
            }
        }

        return null;
    }

    /**
     * Find the ClassType that contains a CallOperationActionDefinition.
     * The naming pattern is "E2::e2View::g::op1::FormCall" where E2 is the ClassType name.
     * We extract the ClassType name from the first segment of the name.
     */
    private ClassType findContainerClassType(hu.blackbelt.judo.meta.ui.CallOperationActionDefinition callOpDef, Application application) {
        String name = callOpDef.getName();
        if (name == null || name.isEmpty()) {
            return null;
        }

        // Extract the first segment before "::" which should be the ClassType name
        String classTypeName = name.contains("::") ? name.substring(0, name.indexOf("::")) : name;

        // Look up the ClassType by name
        for (DataElement de : application.getDataElements()) {
            if (de instanceof ClassType && de.getName().equals(classTypeName)) {
                return (ClassType) de;
            }
        }

        return null;
    }

    /**
     * Find the ClassType that owns an OperationType.
     */
    private ClassType findOwningClassType(OperationType opType, Application application) {
        for (DataElement de : application.getDataElements()) {
            if (de instanceof ClassType) {
                ClassType ct = (ClassType) de;
                if (ct.getOperations().contains(opType)) {
                    return ct;
                }
            }
        }
        return null;
    }

    /**
     * Find the ClassType that owns a RelationType.
     */
    private ClassType findOwningClassType(RelationType relType, Application application) {
        for (DataElement de : application.getDataElements()) {
            if (de instanceof ClassType) {
                ClassType ct = (ClassType) de;
                if (ct.getRelations().contains(relType)) {
                    return ct;
                }
            }
        }
        return null;
    }

    /**
     * Fix targetPageDefinition references that couldn't be set during transformation.
     * This is needed because RelationFeature pages are created after AccessView pages.
     */
    private void fixTargetPageDefinitions(ActorType actorType, TransformationContext ctx, UiModel uiModel) {
        // Get Application from ctx.equivalent (this is where pages are added during transformation)
        Application application = ctx.equivalent(actorType, APPLICATION);

        if (application == null) {
            log.debug("fixTargetPageDefinitions: application is null for {}", EsmActorTypeExtensions.fqName(actorType));
            return;
        }

        // Collect pages into a list to avoid EMF iteration issues
        java.util.List<PageDefinition> allPages = new java.util.ArrayList<>(application.getPages());

        // Iterate through pages and their actions
        for (PageDefinition page : allPages) {
            // Collect actions to avoid EMF iteration issues
            java.util.List<Action> actions = new java.util.ArrayList<>(page.getActions());
            for (Action action : actions) {
                if (action.getActionDefinition() instanceof OpenPageActionDefinition
                        && action.getTargetPageDefinition() == null
                        && action.getTargetDataElement() instanceof RelationType) {
                    RelationType targetRelation = (RelationType) action.getTargetDataElement();
                    String relationName = targetRelation.getName();
                    boolean isCollection = targetRelation.isIsCollection();

                    // Find a page whose dataElement name matches the relation name
                    // For collections, look for Table page; for single-valued, look for View/Form page
                    for (PageDefinition targetPage : allPages) {
                        if (targetPage.getDataElement() instanceof RelationType) {
                            RelationType pageDataElement = (RelationType) targetPage.getDataElement();
                            boolean pageIsTable = targetPage.getContainer() != null && targetPage.getContainer().isTable();
                            if (pageDataElement.getName().equals(relationName)
                                    && !targetPage.equals(page)) {  // Don't reference self
                                // Check if page type matches relation cardinality
                                if ((isCollection && pageIsTable) || (!isCollection && !pageIsTable)) {
                                    action.setTargetPageDefinition(targetPage);
                                    break;
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * Propagate targetPageDefinition from Output::View pages to other pages' OperationFormCallActions.
     *
     * In ETL, clone-from-base semantics mean that when OperationOutputPageDefinition creates a
     * discriminated OperationFormCallAction and sets targetPageDefinition on it, this modification
     * to the "base" is inherited by all subsequent discriminated clones. In ZETA, each discriminated
     * instance is independent, so we need to propagate the value explicitly.
     *
     * Algorithm:
     * 1. Scan all Output::View pages for OperationFormCallActions with targetPageDefinition set
     * 2. Build a map from action name base → targetPageDefinition
     * 3. Scan all other pages for matching OperationFormCallActions with null targetPageDefinition
     * 4. Set their targetPageDefinition from the map
     */
    private void propagateOutputPageTargetPageDefinitions(ActorType actorType, TransformationContext ctx, UiModel uiModel) {
        // No-op: The previous implementation incorrectly propagated targetPageDefinition from
        // Output::View pages to other pages. In ETL, each discriminated clone of OperationFormCallAction
        // has its own targetPageDefinition set only when the condition matches (the called operation has no input
        // parameter and op.input.target == formOp.input.target; JNG-6460).
        // Other pages correctly have null targetPageDefinition. ZETA's CLONE_CURRENT_STATE semantics
        // already produce the correct behavior per-clone.
    }

    /**
     * Add inherited elements to ClassTypes (equivalent to ETL addMissedInheritedElements).
     * This handles inheritance for relations, attributes, and operations.
     *
     * @param actorType the actor type
     * @param ctx the transformation context
     */
    private void addMissedInheritedElements(ActorType actorType, TransformationContext ctx) {
        // ETL: for (tr in actorType.getTransferObjects()) → collectExposed does NOT follow generalizations
        // of `self`, only generalizations of relation targets. So we use getDirectlyExposedClasses
        // to match ETL behavior: only process types that are directly reachable (not transitive superclasses).
        EsmActorTypeExtensions.getDirectlyExposedClasses(actorType).stream()
                .filter(c -> c instanceof TransferObjectType)
                .map(c -> (TransferObjectType) c)
                .forEach(transferObject -> addMissedInheritedElementsForType(transferObject, actorType, ctx));
    }

    /**
     * Add inherited elements for a single TransferObjectType.
     */
    private void addMissedInheritedElementsForType(TransferObjectType source, ActorType actorType, TransformationContext ctx) {
        log.debug("addMissedInheritedElementsForType: START processing {}", source.getName());
        ClassType target = ctx.equivalent(source, CLASS_TYPE);
        if (target == null) {
            log.debug("addMissedInheritedElementsForType: No ClassType equivalent found for {}", source.getName());
            return;
        }

        // Get inherited attributes (getAllAttributes - own attributes)
        Set<String> ownAttributeNames = source.getAttributes().stream()
                .map(a -> a.getName())
                .collect(Collectors.toSet());

        for (DataFeature attribute : source.getAllAttributes()) {
            if (attribute.isIsQuery()) {
                continue; // Skip query attributes
            }
            if (ownAttributeNames.contains(attribute.getName())) {
                continue; // Skip own attributes
            }
            // Check if already exists in target
            boolean exists = target.getAttributes().stream()
                    .anyMatch(a -> a.getName().equals(attribute.getName()));
            if (!exists) {
                try {
                    AttributeType clonedAttribute = mapAttributeType(attribute, target, actorType, ctx);
                    if (clonedAttribute != null && !target.getAttributes().contains(clonedAttribute)) {
                        target.getAttributes().add(clonedAttribute);
                        log.debug("Added inherited attribute {} to {}", attribute.getName(), target.getName());
                    }
                } catch (Exception e) {
                    log.debug("Could not add inherited attribute {}: {}", attribute.getName(), e.getMessage());
                }
            }
        }

        // Get inherited relations (getAllRelations - own relations)
        Set<String> ownRelationNames = source.getRelations().stream()
                .map(r -> r.getName())
                .collect(Collectors.toSet());

        for (RelationFeature relation : source.getAllRelations()) {
            if (relation.isIsQuery()) {
                continue; // Skip query relations
            }
            if (ownRelationNames.contains(relation.getName())) {
                continue; // Skip own relations
            }
            // Check if already exists in target
            boolean exists = target.getRelations().stream()
                    .anyMatch(r -> r.getName().equals(relation.getName()));
            if (!exists) {
                try {
                    RelationType clonedRelation = mapRelationType(relation, target, actorType, ctx);
                    if (clonedRelation != null && !target.getRelations().contains(clonedRelation)) {
                        target.getRelations().add(clonedRelation);
                        log.debug("Added inherited relation {} to {}", relation.getName(), target.getName());
                    }
                } catch (Exception e) {
                    log.debug("Could not add inherited relation {}: {}", relation.getName(), e.getMessage());
                }
            }
        }

        // Get inherited operations (getAllOperations - own operations)
        Set<String> ownOperationNames = source.getOperations().stream()
                .map(o -> o.getName())
                .collect(Collectors.toSet());

        for (Operation operation : source.getAllOperations()) {
            if (hasQueryParameters(operation)) {
                continue; // Skip operations with query parameters
            }
            if (ownOperationNames.contains(operation.getName())) {
                continue; // Skip own operations
            }
            // Check if already exists in target
            boolean exists = target.getOperations().stream()
                    .anyMatch(o -> o.getName().equals(operation.getName()));
            if (!exists) {
                try {
                    OperationType clonedOperation = mapOperationType(operation, target, source, actorType, ctx);
                    if (clonedOperation != null && !target.getOperations().contains(clonedOperation)) {
                        target.getOperations().add(clonedOperation);
                        log.debug("Added inherited operation {} to {}", operation.getName(), target.getName());
                    }
                } catch (Exception e) {
                    log.debug("Could not add inherited operation {}: {}", operation.getName(), e.getMessage());
                }
            }
        }
        log.debug("addMissedInheritedElementsForType: END processing {}", source.getName());
    }

    /**
     * Map an attribute to a cloned AttributeType for inheritance.
     */
    private AttributeType mapAttributeType(DataFeature attribute, ClassType targetClassType, ActorType actorType, TransformationContext ctx) {
        hu.blackbelt.judo.meta.esm.structure.Class originalContainer = (hu.blackbelt.judo.meta.esm.structure.Class) attribute.eContainer();
        ClassType originalClassType = ctx.equivalent(originalContainer, CLASS_TYPE);

        if (targetClassType == null || originalClassType == targetClassType) {
            // Same class type, just get the existing attribute
            AttributeType existing = originalClassType.getAttributes().stream()
                    .filter(a -> a.getName().equals(attribute.getName()))
                    .findFirst().orElse(null);
            if (existing == null) {
                existing = ctx.equivalent(attribute, ATTRIBUTE_TYPE);
            }
            return existing;
        }

        // Different class type - need to clone
        // Check if target already has this attribute
        AttributeType existing = targetClassType.getAttributes().stream()
                .filter(a -> a.getName().equals(attribute.getName()))
                .findFirst().orElse(null);
        if (existing != null) {
            return existing;
        }

        // Try to use equivalentDiscriminated to invoke CloneAttributeType rule
        String id = actorType.getName() + "/(esm/" + IdExtensions.getId(attribute) + ")/AttributeType";
        String discriminator = IdExtensions.getTargetId(ctx, targetClassType);

        try {
            AttributeType cloned = ctx.equivalentDiscriminated(attribute, AttributeType.class, CLONE_ATTRIBUTE_TYPE, discriminator);
            if (cloned != null) {
                // Set the original reference
                AttributeType original = originalClassType.getAttributes().stream()
                        .filter(a -> a.getName().equals(attribute.getName()))
                        .findFirst().orElse(null);
                if (original != null) {
                    cloned.setOriginalAttributeType(original);
                }
                return cloned;
            }
        } catch (Exception e) {
            log.debug("Could not clone attribute {} using equivalentDiscriminated: {}", attribute.getName(), e.getMessage());
        }

        return null;
    }

    /**
     * Map a relation to a cloned RelationType for inheritance.
     */
    private RelationType mapRelationType(RelationFeature relation, ClassType targetClassType, ActorType actorType, TransformationContext ctx) {
        hu.blackbelt.judo.meta.esm.structure.Class originalContainer = (hu.blackbelt.judo.meta.esm.structure.Class) relation.eContainer();
        ClassType originalClassType = ctx.equivalent(originalContainer, CLASS_TYPE);

        if (targetClassType == null || originalClassType == targetClassType) {
            // Same class type, just get the existing relation
            RelationType existing = originalClassType.getRelations().stream()
                    .filter(r -> r.getName().equals(relation.getName()))
                    .findFirst().orElse(null);
            if (existing == null) {
                existing = (RelationType) ctx.equivalent(relation, RELATION_TYPE);
            }
            return existing;
        }

        // Different class type - need to clone
        // Check if target already has this relation
        RelationType existing = targetClassType.getRelations().stream()
                .filter(r -> r.getName().equals(relation.getName()))
                .findFirst().orElse(null);
        if (existing != null) {
            return existing;
        }

        // Try to use equivalentDiscriminated to invoke CloneRelationType rule
        String id = actorType.getName() + "/(esm/" + IdExtensions.getId(relation) + ")/RelationType";
        String discriminator = IdExtensions.getTargetId(ctx, targetClassType);

        try {
            RelationType cloned = ctx.equivalentDiscriminated(relation, RelationType.class, CLONE_RELATION_TYPE, discriminator);
            if (cloned != null) {
                // Set the original reference
                RelationType original = originalClassType.getRelations().stream()
                        .filter(r -> r.getName().equals(relation.getName()))
                        .findFirst().orElse(null);
                if (original != null) {
                    cloned.setOriginalRelationType(original);
                }
                return cloned;
            }
        } catch (Exception e) {
            log.debug("Could not clone relation {} using equivalentDiscriminated: {}", relation.getName(), e.getMessage());
        }

        return null;
    }

    /**
     * Map an operation to an OperationType for inheritance.
     *
     * IMPORTANT: Due to EMF containment semantics on ClassType.operations, we MUST create
     * separate cloned OperationTypes for each inheriting ClassType. Sharing the same OperationType
     * instance would cause it to be MOVED when added to different ClassTypes.
     *
     * For the same class (targetClassType == originalClassType), we return the existing OperationType.
     * For different classes, we create a clone with a reference to the original via originalOperationType.
     *
     * The output/input OperationParameterTypes are NOT set on cloned OperationTypes to avoid
     * containment issues. Instead, the originalOperationType reference allows access to the
     * shared OperationParameterType instances.
     */
    private OperationType mapOperationType(Operation operation, ClassType targetClassType, TransferObjectType targetSource, ActorType actorType, TransformationContext ctx) {
        hu.blackbelt.judo.meta.esm.structure.Class originalContainer = (hu.blackbelt.judo.meta.esm.structure.Class) operation.eContainer();
        ClassType originalClassType = ctx.equivalent(originalContainer, CLASS_TYPE);

        log.debug("mapOperationType ENTRY: {} -> {} (original container: {}, originalClassType: {})",
            operation.getName(), targetClassType != null ? targetClassType.getName() : "null",
            originalContainer != null ? originalContainer.getName() : "null",
            originalClassType != null ? originalClassType.getName() : "null");

        // Same class type - return the existing operation without cloning
        if (targetClassType == null || originalClassType == targetClassType) {
            OperationType existing = originalClassType != null
                ? originalClassType.getOperations().stream()
                    .filter(o -> o.getName().equals(operation.getName()))
                    .findFirst().orElse(null)
                : null;
            if (existing == null) {
                try {
                    existing = ctx.equivalent(operation, OPERATION_TYPE);
                } catch (Exception e) {
                    log.debug("Could not get OperationType via ctx.equivalent: {}", e.getMessage());
                }
            }
            log.debug("mapOperationType SAME CLASS: returning {} with output={} for {}",
                existing != null ? existing.getName() : "null",
                existing != null && existing.getOutput() != null ? System.identityHashCode(existing.getOutput()) : "null",
                operation.getName());
            return existing;
        }

        // Check if target already has this operation
        OperationType existing = targetClassType.getOperations().stream()
                .filter(o -> o.getName().equals(operation.getName()))
                .findFirst().orElse(null);
        if (existing != null) {
            log.debug("mapOperationType FOUND EXISTING: {} in {} with output={}",
                existing.getName(), targetClassType.getName(),
                existing.getOutput() != null ? System.identityHashCode(existing.getOutput()) : "null");
            return existing;
        }

        // Get the original OperationType
        OperationType original = null;
        if (originalClassType != null) {
            original = originalClassType.getOperations().stream()
                    .filter(o -> o.getName().equals(operation.getName()))
                    .findFirst().orElse(null);
        }
        if (original == null) {
            try {
                original = ctx.equivalent(operation, OPERATION_TYPE);
            } catch (Exception e) {
                log.debug("Could not get original OperationType via ctx.equivalent: {}", e.getMessage());
            }
        }

        // Create a cloned OperationType for this ClassType
        OperationType cloned = ctx.createTarget(OperationType.class);
        String id = actorType.getName() + "/(esm/" + IdExtensions.getId(operation) + ")/CloneOperationType/" + IdExtensions.getId(targetClassType);
        cloned.setName(operation.getName());
        cloned.setIsStateful(EsmOperationExtensions.isExecutedStateful(operation));
        if (operation.getOperationType() == hu.blackbelt.judo.meta.esm.operation.OperationType.MAPPED) {
            cloned.setOperationType(hu.blackbelt.judo.meta.ui.data.OperationTypeEnum.MAPPED);
        } else if (operation.getOperationType() == hu.blackbelt.judo.meta.esm.operation.OperationType.STATIC) {
            cloned.setOperationType(hu.blackbelt.judo.meta.ui.data.OperationTypeEnum.STATIC);
        }

        // Set original reference
        if (original != null) {
            cloned.setOriginalOperationType(original);
        }

        // Discriminator for parameter types — keep using the raw ClassType ID to avoid
        // CLONE_CURRENT_STATE side effects. The OriginalTracker uses (sourceIdentity, ruleName)
        // as key (NOT discriminator), so changing the discriminator format would cause the
        // first-call to return and modify the ORIGINAL OperationParameterType, breaking
        // references held by non-inherited operations.
        String discriminator = IdExtensions.getTargetId(ctx, targetClassType);

        // Set output using discriminated equivalent
        if (operation.getOutput() != null) {
            try {
                log.debug("mapOperationType: getting output for {} -> {} with discriminator={}",
                    operation.getName(), targetClassType.getName(), discriminator);
                hu.blackbelt.judo.meta.ui.data.OperationParameterType outputType =
                    ctx.equivalentDiscriminated(operation.getOutput(),
                        hu.blackbelt.judo.meta.ui.data.OperationParameterType.class,
                        OPERATION_OUTPUT_PARAMETER_TYPE, discriminator);
                if (outputType != null) {
                    cloned.setOutput(outputType);
                    log.debug("mapOperationType: set output={} (id={}) for {} -> {}",
                        outputType.getName(), System.identityHashCode(outputType),
                        operation.getName(), targetClassType.getName());
                }
            } catch (Exception e) {
                log.debug("Could not set output for {}: {}", operation.getName(), e.getMessage());
            }
        }

        // Set input using discriminated equivalent
        if (operation.getInput() != null) {
            try {
                hu.blackbelt.judo.meta.ui.data.OperationParameterType inputType =
                    ctx.equivalentDiscriminated(operation.getInput(),
                        hu.blackbelt.judo.meta.ui.data.OperationParameterType.class,
                        OPERATION_INPUT_PARAMETER_TYPE, discriminator);
                if (inputType != null) {
                    cloned.setInput(inputType);
                }
            } catch (Exception e) {
                log.debug("Could not set input for {}: {}", operation.getName(), e.getMessage());
            }
        }

        // Set faults using discriminated equivalent — ETL: f.equivalentDiscriminated("OperationFaultParameterType", targetClassType.getId())
        for (hu.blackbelt.judo.meta.esm.operation.Parameter fault : operation.getFaults()) {
            try {
                hu.blackbelt.judo.meta.ui.data.OperationParameterType faultType =
                    ctx.equivalentDiscriminated(fault,
                        hu.blackbelt.judo.meta.ui.data.OperationParameterType.class,
                        OPERATION_FAULT_PARAMETER_TYPE, discriminator);
                if (faultType != null && !cloned.getFaults().stream().anyMatch(f -> f.getName().equals(faultType.getName()))) {
                    cloned.getFaults().add(faultType);
                }
            } catch (Exception e) {
                log.debug("Could not set fault {} for {}: {}", fault.getName(), operation.getName(), e.getMessage());
            }
        }

        log.debug("mapOperationType CREATED CLONE: {} for {} -> {} (output={})",
            cloned.getName(), operation.getName(), targetClassType.getName(),
            cloned.getOutput() != null ? System.identityHashCode(cloned.getOutput()) : "null");

        return cloned;
    }

    /**
     * Check if operation has query parameters.
     */
    private boolean hasQueryParameters(Operation operation) {
        return operation.getInput() != null && operation.getInput().isIsQuery();
    }

    /**
     * Execute the transformation with sequential (non-parallel) execution.
     * This is the default for backward compatibility.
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
        execute(esmModel, uiModel, applicationType, applicationColumns, false);
    }

    /**
     * Execute the transformation with configurable parallel execution.
     *
     * @param esmModel   the source ESM model
     * @param uiModel    the target UI model
     * @param applicationType the application type
     * @param applicationColumns number of columns in the application layout
     * @param parallel   whether to execute transformation rules in parallel
     */
    public void execute(
            EsmModel esmModel,
            UiModel uiModel,
            String applicationType,
            Integer applicationColumns,
            boolean parallel) {

        // Clear extension method caches at the start of each transformation
        // to ensure fresh state and avoid stale cached values
        clearExtensionCaches();

        EsmUtils esmUtils = new EsmUtils();
        UiUtils uiUtils = new UiUtils();

        EsmModelResourceSupport esmResource = EsmModelResourceSupport.esmModelResourceSupportBuilder()
                .resourceSet(esmModel.getResourceSet())
                .uri(esmModel.getUri())
                .build();

        log.debug("Executing Zeta transformation (parallel={})", parallel);

        for (ActorType actorType : esmResource.getStreamOfEsmAccesspointActorType().collect(Collectors.toList())) {
            executeForActorType(
                    esmModel,
                    uiModel,
                    actorType,
                    esmUtils,
                    uiUtils,
                    applicationType,
                    applicationColumns,
                    parallel
            );
        }
    }

    /**
     * Clear all extension method caches.
     * This should be called at the start of each transformation to ensure
     * fresh state and avoid stale cached values between runs.
     */
    private void clearExtensionCaches() {
        EsmVisualElementExtensions.clearCache();
        EsmNamespaceExtensions.clearCache();
        EsmAccessExtensions.clearCache();
        EsmRelationFeatureExtensions.clearCache();
        TabularReferenceFieldActionUtils.clearCallCountCache();
    }
}
