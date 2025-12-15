# Design: Add Zeta-Based Java Transformation

**Change ID**: `add-zeta-transformation`

## Overview

This document describes the architectural approach for implementing Java-based ESM to UI transformations using the Judo Zeta framework alongside the existing ETL implementation.

## Design Principles

1. **Functional Equivalence**: Zeta transformations MUST produce identical output to ETL
2. **Dual Execution**: Both ETL and Zeta run in parallel during transition
3. **Backward Compatibility**: Existing API contracts remain unchanged
4. **Gradual Migration**: Default to Zeta, with ETL fallback available
5. **Testability**: Every transformation rule independently testable
6. **Performance**: Leverage Zeta's parallelization for large models

## Architecture Overview

```mermaid
graph TB
    subgraph Input
        ESM[ESM Model]
    end
    
    subgraph "Transformation Layer"
        TM{Transformation Mode}
        ETL[ETL Engine<br/>Epsilon Runtime]
        ZETA[Zeta Engine<br/>Java Native]
    end
    
    subgraph Output
        UI[UI Model]
    end
    
    ESM --> TM
    TM -->|mode=ETL| ETL
    TM -->|mode=ZETA| ZETA
    TM -->|mode=BOTH| ETL
    TM -->|mode=BOTH| ZETA
    ETL --> UI
    ZETA --> UI
```

## Module Structure

### Current Structure

```
judo-tatami-client/
  judo-tatami-esm2ui/
    src/main/
      epsilon/
        transformations/     # ETL files (64)
        operations/          # EOL extensions (38)
      java/
        hu/blackbelt/judo/tatami/esm2ui/
          Esm2Ui.java
          Esm2UiWork.java
          Esm2UiTransformationTrace.java
```

### Proposed Structure

```
judo-tatami-client/
  judo-tatami-client-common/              # NEW MODULE
    src/main/java/
      hu/blackbelt/judo/tatami/client/common/
        TransformationMode.java
        ModelComparator.java
        ComparisonResult.java
        
  judo-tatami-esm2ui/
    src/main/
      epsilon/                             # UNCHANGED
        transformations/
        operations/
      java/
        hu/blackbelt/judo/tatami/esm2ui/
          Esm2Ui.java                      # MODIFIED - adds mode support
          Esm2UiWork.java                  # MODIFIED - adds mode parameter
          Esm2UiTransformationTrace.java   # UNCHANGED
          
          zeta/                            # NEW PACKAGE
            Esm2UiZetaTransformation.java
            Esm2UiConstraintNames.java
            
            transformations/
              namespace/
                AnnotationTransformation.java
                MimeTypeTransformation.java
              structure/
                ClassTransformation.java
                DataFeatureTransformation.java
                RelationFeatureTransformation.java
                ...
              type/
                DataTypeTransformation.java
                ...
              operation/
                OperationTransformation.java
                ParameterTransformation.java
              accesspoint/
                ActorTypeTransformation.java
                ...
              ui/
                ActionButtonTransformation.java
                ...
              visualelement/
                TransferObjectFormTransformation.java
                ...
                
            extensions/
              TransformationUtilsExtensions.java
              IdExtensions.java
              esm/
                EsmClassExtensions.java
                EsmDataFeatureExtensions.java
                ...
              ui/
                UiApplicationExtensions.java
                ...
```

## Component Design

### TransformationMode Enum

**Note**: `TransformationMode` is already available in `judo-tatami-core`. The implementation will reuse the existing enum.

```java
// Already exists in judo-tatami-core
package hu.blackbelt.judo.tatami.core;

public enum TransformationMode {
    ZETA,    // Use Zeta Java transformation (default)
    ETL,     // Use Epsilon ETL transformation
    BOTH     // Run both and compare results (for testing/validation)
}
```

### Main Transformation Class

```java
package hu.blackbelt.judo.tatami.esm2ui.zeta;

@TransformationContext(
    source = EsmModel.class,
    target = UiModel.class
)
public class Esm2UiZetaTransformation {

    private final TransformationRegistry registry;
    private final ExtensionMethodRegistry extensionRegistry;
    
    public Esm2UiZetaTransformation() {
        this.registry = new TransformationRegistry();
        this.extensionRegistry = new ExtensionMethodRegistry();
        registerTransformations();
        registerExtensions();
    }
    
    private void registerTransformations() {
        // Namespace
        registry.register(AnnotationTransformation.class);
        registry.register(MimeTypeTransformation.class);
        
        // Structure
        registry.register(ClassTransformation.class);
        registry.register(DataFeatureTransformation.class);
        // ... all transformation classes
    }
    
    private void registerExtensions() {
        extensionRegistry.register(EsmClassExtensions.class);
        extensionRegistry.register(EsmDataFeatureExtensions.class);
        // ... all extension classes
    }
    
    @PreExecution
    public void preExecution(TransformationContext ctx) {
        // Initialize maps, caches (equivalent to ETL pre block)
        ctx.put("__cacheMap", new ConcurrentHashMap<>());
        ctx.put("__originalMap", new ConcurrentHashMap<>());
        ctx.put("__pos", new ConcurrentHashMap<>());
        
        // Build position map for containers
        for (Container container : ctx.allInstances(Container.class)) {
            for (int i = 0; i < container.getComponents().size(); i++) {
                ctx.get("__pos").put(container.getComponents().get(i), i + 1);
            }
        }
    }
    
    @PostExecution
    public void postExecution(TransformationContext ctx) {
        // Post-processing (equivalent to ETL post block)
        Application application = ctx.get("application", Application.class);
        
        // Add missed inherited elements
        for (TransferObjectType tr : ctx.get("actorType").getTransferObjects()) {
            addMissedInheritedElements(tr, ctx);
        }
        
        // Sort navigation items
        for (NavigationController nav : ctx.allInstances(NavigationController.class)) {
            if (nav.getRootApplication() == application) {
                nav.getItems().sort(Comparator.comparingInt(
                    e -> ctx.get("__pos").get(e)
                ));
            }
        }
        
        // Sort container children
        for (hu.blackbelt.judo.meta.ui.Container container : 
             ctx.allInstances(hu.blackbelt.judo.meta.ui.Container.class)) {
            if (container.getRootApplication() == application) {
                container.getChildren().sort(Comparator.comparingInt(
                    e -> ctx.get("__pos").get(e)
                ));
            }
        }
    }
    
    public Esm2UiTransformationTrace execute(EsmModel esmModel, UiModel uiModel) {
        TransformationExecutor executor = new TransformationExecutor(
            registry, extensionRegistry
        );
        return executor.execute(esmModel, uiModel);
    }
}
```

### Transformation Rule Pattern

Each ETL rule converts to a Zeta `@TransformRule` class:

```java
// ETL (class.etl)
// rule Class2ClassType
//     transform s : ESM!esm::structure::Class
//     to t : UI!ui::data::ClassType {
//         guard : s.isGenerated()
//         t.name = s.transferObjectTypeName();
//         t.fullyQualifiedName = s.fqName();
//         ...
//     }

// Zeta Java
package hu.blackbelt.judo.tatami.esm2ui.zeta.transformations.structure;

@TransformationContext(
    source = hu.blackbelt.judo.meta.esm.structure.Class.class,
    target = hu.blackbelt.judo.meta.ui.data.ClassType.class
)
public class ClassTransformation {

    @TransformRule(name = "Class2ClassType")
    @Guard(method = "isGenerated")
    public TransformFunction<Class, ClassType> class2ClassType() {
        return (source, ctx) -> {
            ClassType target = ctx.createTarget(ClassType.class);
            
            target.setName(EsmClassExtensions.transferObjectTypeName(source));
            target.setFullyQualifiedName(EsmClassExtensions.fqName(source));
            
            // Map attributes
            for (DataFeature attr : source.getAttributes()) {
                if (!attr.isQuery()) {
                    target.getAttributes().add(
                        ctx.transform(attr, AttributeType.class)
                    );
                }
            }
            
            // Map relations
            for (RelationFeature rel : source.getRelations()) {
                if (!rel.isQuery()) {
                    target.getRelations().add(
                        ctx.transform(rel, RelationType.class)
                    );
                }
            }
            
            // Set package name tokens
            setPackageNameTokens(target, source);
            
            return target;
        };
    }
    
    public boolean isGenerated(EObject element, TransformationContext ctx) {
        Class clazz = (Class) element;
        ActorType actorType = ctx.get("actorType", ActorType.class);
        return actorType.getTransferObjects().contains(clazz);
    }
    
    private void setPackageNameTokens(ClassType target, Class source) {
        EObject container = source.eContainer();
        while (container instanceof Package) {
            target.getPackageNameTokens().add(0, ((Package) container).getName());
            container = container.eContainer();
        }
    }
}
```

### Extension Method Pattern

Each EOL operation converts to a Zeta `@ExtensionMethod`:

```java
// EOL (class.eol)
// @cached
// operation ESM!esm::structure::Class fqName() : String {
//     return self.namespaceElementFqName();
// }

// Zeta Java
package hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm;

@ExtensionMethod(hu.blackbelt.judo.meta.esm.structure.Class.class)
public class EsmClassExtensions {

    @Cached
    public static String fqName(Class self) {
        return EsmNamespaceExtensions.namespaceElementFqName(self);
    }
    
    @Cached
    public static boolean isRefreshSupported(Class self) {
        return EsmUtils.isRefreshSupported(self);
    }
    
    @Cached
    public static boolean isUpdateSupported(Class self) {
        return EsmUtils.isUpdateSupported(self);
    }
    
    @Cached
    public static boolean isDeleteSupported(Class self) {
        return EsmUtils.isDeleteSupported(self);
    }
    
    @Cached
    public static Set<TransferObjectType> getExposedTransferObjects(Class self) {
        return getExposedRelations(self).stream()
            .map(r -> (TransferObjectType) r.eContainer())
            .collect(Collectors.toSet());
    }
    
    @Cached
    public static Set<RelationFeature> getExposedRelations(Class self) {
        return collectExposedRelations(self, new HashSet<>());
    }
    
    // Non-cached recursive helper
    public static Set<RelationFeature> collectExposedRelations(
            Class self, 
            Set<RelationFeature> collected) {
        
        Set<RelationFeature> relations = self.getAllRelations().stream()
            .filter(r -> !r.isQuery())
            .collect(Collectors.toSet());
            
        Set<Operation> operations = self.getAllOperations().stream()
            .filter(op -> !op.hasQueryParameters())
            .collect(Collectors.toSet());
            
        // Add relations from operation inputs/outputs
        operations.stream()
            .filter(o -> o.getInput() != null)
            .map(o -> o.getInput().getTarget())
            .flatMap(t -> t.getAllRelations().stream())
            .filter(r -> !r.isQuery())
            .forEach(relations::add);
            
        operations.stream()
            .filter(o -> o.getOutput() != null)
            .map(o -> o.getOutput().getTarget())
            .flatMap(t -> t.getAllRelations().stream())
            .filter(r -> !r.isQuery())
            .forEach(relations::add);
        
        for (RelationFeature relation : relations) {
            if (!collected.contains(relation)) {
                collected.add(relation);
                collectExposedRelations(relation.getTarget(), collected);
            }
        }
        
        return collected;
    }
}
```

### Constraint Name Constants

```java
package hu.blackbelt.judo.tatami.esm2ui.zeta;

/**
 * Constants for transformation constraint/rule names.
 * Using constants ensures consistency and enables refactoring.
 */
public final class Esm2UiConstraintNames {

    private Esm2UiConstraintNames() {}
    
    // Structure transformations
    public static final String CLASS_TO_CLASS_TYPE = "Class2ClassType";
    public static final String DATA_FEATURE_TO_ATTRIBUTE_TYPE = "DataFeature2AttributeType";
    public static final String RELATION_FEATURE_TO_RELATION_TYPE = "RelationFeature2RelationType";
    
    // Type transformations
    public static final String STRING_TYPE_TO_STRING_DATA_TYPE = "StringType2StringDataType";
    public static final String NUMERIC_TYPE_TO_NUMERIC_DATA_TYPE = "NumericType2NumericDataType";
    public static final String BOOLEAN_TYPE_TO_BOOLEAN_DATA_TYPE = "BooleanType2BooleanDataType";
    
    // AccessPoint transformations
    public static final String ACTOR_TYPE_TO_APPLICATION = "ActorType2Application";
    public static final String ACCESS_TO_ACCESS_TYPE = "Access2AccessType";
    
    // UI transformations
    public static final String CONTAINER_TO_CONTAINER = "Container2Container";
    public static final String DATA_FIELD_TO_DATA_FIELD = "DataField2DataField";
    
    // ... more constants
}
```

### Guard Method Constants

```java
package hu.blackbelt.judo.tatami.esm2ui.zeta;

/**
 * Constants for guard method names.
 */
public final class Esm2UiGuardNames {

    private Esm2UiGuardNames() {}
    
    public static final String IS_GENERATED = "isGenerated";
    public static final String IS_TABLE_DEFINED = "isTableDefined";
    public static final String IS_FORM_DEFINED = "isFormDefined";
    public static final String IS_VIEW_DEFINED = "isViewDefined";
    public static final String IS_NOT_QUERY = "isNotQuery";
    
    // ... more constants
}
```

## Workflow Integration

### Modified Esm2UiWork

```java
package hu.blackbelt.judo.tatami.esm2ui;

public class Esm2UiWork extends AbstractTransformationWork {

    @Builder.Default
    @Getter
    private TransformationMode transformationMode = TransformationMode.ZETA;
    
    @Override
    public void execute() throws Exception {
        switch (transformationMode) {
            case ZETA:
                executeZetaTransformation();
                break;
            case ETL:
                executeEtlTransformation();
                break;
            case BOTH:
                executeBothAndCompare();
                break;
        }
    }
    
    private void executeZetaTransformation() {
        Esm2UiZetaTransformation transformation = new Esm2UiZetaTransformation();
        trace = transformation.execute(esmModel, uiModel);
    }
    
    private void executeEtlTransformation() {
        // Existing ETL execution code
        trace = executePsm2AsmTransformation(
            esm2UiParameter()
                .esmModel(esmModel)
                .uiModel(uiModel)
        );
    }
    
    private void executeBothAndCompare() {
        // Execute ETL
        UiModel etlResult = createEmptyUiModel();
        Esm2UiTransformationTrace etlTrace = executeEtlTransformation(etlResult);
        
        // Execute Zeta
        UiModel zetaResult = createEmptyUiModel();
        Esm2UiTransformationTrace zetaTrace = executeZetaTransformation(zetaResult);
        
        // Compare results
        ModelComparator comparator = new ModelComparator();
        ComparisonResult comparison = comparator.compare(etlResult, zetaResult);
        
        if (!comparison.isEquivalent()) {
            log.warn("ETL and Zeta produced different results: {}", 
                comparison.getDifferences());
        }
        
        // Use Zeta result as primary
        this.uiModel = zetaResult;
        this.trace = zetaTrace;
    }
    
    @Builder
    public static class Esm2UiWorkParameter {
        @Builder.Default
        private TransformationMode transformationMode = TransformationMode.ZETA;
        
        // ... other parameters
    }
}
```

### Modified Workflow Parameter

```java
// Usage in workflow
Esm2UiWork.Esm2UiWorkParameter.esm2UiWorkParameter()
    .transformationMode(TransformationMode.ZETA)  // Default
    .build();

// Override to use ETL
Esm2UiWork.Esm2UiWorkParameter.esm2UiWorkParameter()
    .transformationMode(TransformationMode.ETL)
    .build();

// Run both for testing
Esm2UiWork.Esm2UiWorkParameter.esm2UiWorkParameter()
    .transformationMode(TransformationMode.BOTH)
    .build();
```

## Testing Strategy

### Parametrized Test Base

```java
package hu.blackbelt.judo.tatami.esm2ui;

public abstract class AbstractEsm2UiTest {

    @ParameterizedTest
    @EnumSource(TransformationMode.class)
    void testTransformation(TransformationMode mode) {
        // Test runs for both ETL and ZETA modes
        Esm2UiWork work = createWork(mode);
        work.execute();
        
        verifyResult(work.getUiModel());
    }
    
    protected Esm2UiWork createWork(TransformationMode mode) {
        return new Esm2UiWork(
            transformationContext,
            Esm2UiWork.Esm2UiWorkParameter.esm2UiWorkParameter()
                .transformationMode(mode)
                .build()
        );
    }
    
    protected abstract void verifyResult(UiModel uiModel);
}
```

### Model Comparison Test

```java
package hu.blackbelt.judo.tatami.esm2ui;

class Esm2UiComparisonTest extends AbstractEsm2UiTest {

    @Test
    void etlAndZetaProduceSameResult() {
        // Execute ETL
        UiModel etlResult = executeTransformation(TransformationMode.ETL);
        
        // Execute Zeta
        UiModel zetaResult = executeTransformation(TransformationMode.ZETA);
        
        // Compare
        ModelComparator comparator = new ModelComparator();
        ComparisonResult result = comparator.compare(etlResult, zetaResult);
        
        assertTrue(result.isEquivalent(), 
            () -> "Differences found: " + result.getDifferences());
    }
}
```

### Performance Test

```java
package hu.blackbelt.judo.tatami.esm2ui;

class Esm2UiPerformanceTest {

    private static final int ELEMENT_COUNT = 10_000;
    
    @Test
    void comparePerformance() {
        // Generate large model
        EsmModel largeModel = generateLargeModel(ELEMENT_COUNT);
        
        // Measure ETL
        long etlStart = System.nanoTime();
        executeTransformation(largeModel, TransformationMode.ETL);
        long etlDuration = System.nanoTime() - etlStart;
        
        // Measure Zeta
        long zetaStart = System.nanoTime();
        executeTransformation(largeModel, TransformationMode.ZETA);
        long zetaDuration = System.nanoTime() - zetaStart;
        
        // Report
        System.out.printf("ETL: %d ms, Zeta: %d ms, Ratio: %.2fx%n",
            etlDuration / 1_000_000,
            zetaDuration / 1_000_000,
            (double) etlDuration / zetaDuration
        );
    }
    
    private EsmModel generateLargeModel(int elementCount) {
        // Generate model with specified number of elements
        // Include: classes, attributes, relations, operations
    }
}
```

## Model Comparison Design

```java
package hu.blackbelt.judo.tatami.client.utils;

public class ModelComparator {

    public ComparisonResult compare(UiModel expected, UiModel actual) {
        ComparisonResult result = new ComparisonResult();
        
        // Compare root elements
        compareElements(
            expected.getResource().getContents(),
            actual.getResource().getContents(),
            result,
            ""
        );
        
        return result;
    }
    
    private void compareElements(
            List<EObject> expected, 
            List<EObject> actual,
            ComparisonResult result,
            String path) {
        
        if (expected.size() != actual.size()) {
            result.addDifference(path, 
                "Size mismatch: expected " + expected.size() + 
                ", actual " + actual.size());
            return;
        }
        
        for (int i = 0; i < expected.size(); i++) {
            compareElement(expected.get(i), actual.get(i), result, 
                path + "[" + i + "]");
        }
    }
    
    private void compareElement(
            EObject expected, 
            EObject actual,
            ComparisonResult result,
            String path) {
        
        // Compare type
        if (!expected.eClass().equals(actual.eClass())) {
            result.addDifference(path, 
                "Type mismatch: expected " + expected.eClass().getName() + 
                ", actual " + actual.eClass().getName());
            return;
        }
        
        // Compare attributes
        for (EAttribute attr : expected.eClass().getEAllAttributes()) {
            Object expectedValue = expected.eGet(attr);
            Object actualValue = actual.eGet(attr);
            
            if (!Objects.equals(expectedValue, actualValue)) {
                result.addDifference(path + "." + attr.getName(),
                    "Value mismatch: expected " + expectedValue + 
                    ", actual " + actualValue);
            }
        }
        
        // Compare containments
        for (EReference ref : expected.eClass().getEAllContainments()) {
            Object expectedValue = expected.eGet(ref);
            Object actualValue = actual.eGet(ref);
            
            if (ref.isMany()) {
                compareElements(
                    (List<EObject>) expectedValue,
                    (List<EObject>) actualValue,
                    result,
                    path + "." + ref.getName()
                );
            } else {
                if (expectedValue != null && actualValue != null) {
                    compareElement(
                        (EObject) expectedValue,
                        (EObject) actualValue,
                        result,
                        path + "." + ref.getName()
                    );
                } else if (expectedValue != actualValue) {
                    result.addDifference(path + "." + ref.getName(),
                        "Reference mismatch: one is null");
                }
            }
        }
    }
}

public class ComparisonResult {
    private final List<String> differences = new ArrayList<>();
    
    public void addDifference(String path, String message) {
        differences.add(path + ": " + message);
    }
    
    public boolean isEquivalent() {
        return differences.isEmpty();
    }
    
    public List<String> getDifferences() {
        return Collections.unmodifiableList(differences);
    }
}
```

## Dependency Management

### Parent POM Updates

```xml
<properties>
    <!-- Add new property -->
    <judo-zeta-version>1.0.0.20251207_081454_0779b890_develop</judo-zeta-version>
    
    <!-- Update existing versions -->
    <judo-tatami-base-version>1.1.6.20251208_092504_0652136e_feature_JNG_6349_AddZetaValidatiob</judo-tatami-base-version>
    <judo-tatami-core-version>1.1.4.20251207_225415_d638a064_feature_JNG_6349_AddZetaValidatiob</judo-tatami-core-version>
</properties>

<dependencyManagement>
    <dependencies>
        <!-- Zeta dependencies -->
        <dependency>
            <groupId>hu.blackbelt.judo.zeta</groupId>
            <artifactId>zeta-annotations</artifactId>
            <version>${judo-zeta-version}</version>
        </dependency>
        <dependency>
            <groupId>hu.blackbelt.judo.zeta</groupId>
            <artifactId>transformation-core</artifactId>
            <version>${judo-zeta-version}</version>
        </dependency>
        <dependency>
            <groupId>hu.blackbelt.judo.zeta</groupId>
            <artifactId>zeta-common</artifactId>
            <version>${judo-zeta-version}</version>
        </dependency>
        
        <!-- Common module -->
        <dependency>
            <groupId>hu.blackbelt.judo.tatami</groupId>
            <artifactId>judo-tatami-client-common</artifactId>
            <version>${project.version}</version>
        </dependency>
    </dependencies>
</dependencyManagement>
```

## Migration Patterns

### ETL Rule to Zeta Mapping

| ETL Construct | Zeta Equivalent |
|---------------|-----------------|
| `rule Name transform s : Source to t : Target` | `@TransformRule(name = "Name")` method returning `TransformFunction<Source, Target>` |
| `guard : condition` | `@Guard(method = "guardMethod")` |
| `s.equivalent("RuleName")` | `ctx.transform(s, TargetType.class)` |
| `t.attribute = s.value` | `target.setAttribute(source.getValue())` |
| Pre block | `@PreExecution` method |
| Post block | `@PostExecution` method |

### EOL Operation to Extension Mapping

| EOL Construct | Zeta Equivalent |
|---------------|-----------------|
| `@cached operation Type!method() : ReturnType` | `@Cached public static ReturnType method(Type self)` |
| `operation Type!method() : ReturnType` | `public static ReturnType method(Type self)` |
| `self.property` | `self.getProperty()` |
| `collection.select(e \| condition)` | `collection.stream().filter(e -> condition).collect(...)` |
| `collection.collect(e \| transform)` | `collection.stream().map(e -> transform).collect(...)` |
| `new Set()` | `new HashSet<>()` |
| `collection.includingAll(other)` | `collection.addAll(other)` |

## Performance Considerations

1. **Caching**: Use `@Cached` for expensive extension methods
2. **Lazy Evaluation**: Transform rules are evaluated lazily
3. **Parallel Execution**: Zeta supports parallel transformation
4. **Memory**: Share extension registry across transformations

## Error Handling

1. **Transformation Errors**: Wrap in `TransformationException`
2. **Missing Rules**: Log warning, skip element
3. **Guard Failures**: Skip transformation (not an error)
4. **Validation**: Use BOTH mode for validation during development

## References

- Judo Zeta Framework: `/Users/robson/Project/judo-ng/runtime/judo-zeta`
- Zeta Transformation Docs: `/Users/robson/Project/judo-ng/runtime/judo-zeta/docs/transformation/`
- Existing ETL Implementation: `/Users/robson/Project/judo-ng/runtime/judo-tatami-client/judo-tatami-esm2ui/src/main/epsilon/`
