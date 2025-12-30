<!-- OPENSPEC:START -->
# OpenSpec Instructions

These instructions are for AI assistants working in this project.

Always open `@/openspec/AGENTS.md` when the request:
- Mentions planning or proposals (words like proposal, spec, change, plan)
- Introduces new capabilities, breaking changes, architecture shifts, or big performance/security work
- Sounds ambiguous and you need the authoritative spec before coding

Use `@/openspec/AGENTS.md` to learn:
- How to create and apply change proposals
- Spec format and conventions
- Project structure and guidelines

Keep this managed block so 'openspec update' can refresh the instructions.

<!-- OPENSPEC:END -->

# Judo Tatami Client - Project Documentation

## Project Overview

**Repository:** BlackBeltTechnology/judo-tatami-client
**License:** Eclipse Public License 2.0 (EPL-2.0)
**Java Version:** 21
**Build System:** Maven 3.9.4+ with OSGi bundles

This project contains the client-side transformation and workflow components for the JUDO platform. It transforms ESM (Extended Semantic Model) models to UI models and provides Maven workflow plugins for client generation using both Epsilon ETL (Epsilon Transformation Language) and Zeta (Java-based transformation framework).

## Directory Structure

```
judo-tatami-client/
├── judo-tatami-esm2ui/                       # ESM to UI transformation
├── judo-tatami-ui-validation/                # UI model validation
├── judo-tatami-client-utils/                 # Shared utilities
├── judo-tatami-client-workflow/              # Transformation workflow
├── judo-tatami-client-workflow-maven-plugin/ # Maven plugin for workflows
├── judo-tatami-client-workflow-maven-plugin-docs/ # Plugin documentation
├── judo-tatami-client-workflow-maven-plugin-test/ # Plugin tests
├── judo-tatami-northwind-esm-client/         # Northwind demo client
├── judo-tatami-ui2client/                    # UI to client code generation
├── judo-tatami-ui2client-docs/               # Client generation docs
├── docs/                                     # Project documentation
└── openspec/                                 # OpenSpec change management
```

## Transformation Pipeline

```
ESM (Extended Semantic Model)
  ↓ (judo-tatami-esm2ui)
UI Model (User Interface Model)
  ↓ (judo-tatami-ui2client)
Client Code (TypeScript/React/Flutter)
```

## Transformation & Validation Modules

| Module | Source | Target | Implementation | Description |
|--------|--------|--------|----------------|-------------|
| judo-tatami-esm2ui | ESM | UI | ETL + Zeta (dual) | Transform ESM to UI model with support for both ETL and Java-based Zeta |
| judo-tatami-ui-validation | UI | - | Java (WorkClass) | Validate UI models for correctness |
| judo-tatami-ui2client | UI | Client Code | Templates | Generate TypeScript/React/Flutter client code |

## ETL File Locations

Each transformation module follows this structure:
```
judo-tatami-<source>2<target>/
├── src/main/epsilon/
│   └── transformations/
│       ├── <source>To<Target>.etl   # Main transformation file
│       ├── modules/                  # Domain-specific transformations
│       │   ├── <domain1>.etl
│       │   └── <domain2>.etl
│       └── utils/                    # Utility functions
│           └── <utility>.eol
└── src/test/java/
    └── hu/blackbelt/judo/tatami/<source>2<target>/
        ├── <Source>2<Target>Test.java
        └── <Source>2<Target>WorkTest.java
```

## Technology Stack

### Core Technologies
- **Epsilon Runtime** 2.8.0 - ETL/EOL model transformation engine
- **Eclipse Modeling Framework (EMF)** - Metamodel foundation
- **Apache Felix** 5.1.8 - OSGi bundle plugin

### Testing
- **JUnit 5** - Test framework
- **Hamcrest** - Assertion library
- **Mockito** - Mocking framework

### Build & Quality
- **Maven 3.9.4+** with wrapper
- **JaCoCo** 0.8.12 - Code coverage
- **Lombok** 1.18.34 - Annotation processing

## Key Dependencies

```xml
<epsilon-runtime-version>2.8.0.20250820_074004_d018a661_develop</epsilon-runtime-version>
<judo-tatami-core-version>1.1.4.20250819_223206_e27883c8_develop</judo-tatami-core-version>
<judo-meta-psm-version>1.3.0.20250919_125549_76114348_develop</judo-meta-psm-version>
<judo-meta-asm-version>1.1.4.20250820_074844_0c801b69_develop</judo-meta-asm-version>
<judo-meta-rdbms-version>1.0.2.20250820_074908_e92e146c_develop</judo-meta-rdbms-version>
<judo-meta-liquibase-version>1.0.2.20250820_074950_9d7b02ff_develop</judo-meta-liquibase-version>
```

## Build Commands

```bash
# Standard build
mvn clean install
# or with wrapper
./mvnw clean install

# Run tests only
mvn clean test

# Skip tests
mvn clean install -DskipTests

# Build with specific profile
mvn clean install -Pmodules
```

## Test Files

### PSM2ASM Tests (11 files)
- `Psm2AsmTest.java` - Main transformation test
- `Psm2AsmWorkTest.java` - Work class test
- `Psm2AsmDataTest.java` - Data transformation test
- `Psm2AsmTypeTest.java` - Type transformation test
- `Psm2AsmDerivedTest.java` - Derived attribute test
- `Psm2AsmNamespaceTest.java` - Namespace test
- `Psm2AsmInheritanceTest.java` - Inheritance test
- `Psm2AsmAccessPointTest.java` - Access point test
- `Psm2AsmServiceTest.java` - Service test
- `OperationTest.java` - Operation test
- `AccessPointTest.java` - Actor/access point test

### Other Module Tests
- `Psm2MeasureTest.java`, `Psm2MeasureWorkTest.java`
- `Asm2RdbmsRelationMappingTest.java` and related tests
- `Rdbms2LiquibaseTest.java`, `Rdbms2LiquibaseContentTest.java`
- `Asm2KeycloakTest.java`, `Asm2KeycloakWorkTest.java`
- `Asm2ExpressionTest.java`, `Asm2ExpressionWorkTest.java`

## Code Patterns

### Transformation Execution

```java
// Execute PSM to ASM transformation
Psm2AsmTransformationTrace trace = executePsm2AsmTransformation(
    psm2AsmParameter()
        .psmModel(psmModel)
        .asmModel(asmModel)
);

// Access transformation trace
Map<EObject, List<EObject>> resolvedTrace = trace.getTransformationTrace();
```

### Work Class Pattern

```java
public class Psm2AsmWork {
    private final PsmModel psmModel;
    private final AsmModel asmModel;
    
    public void execute() {
        // Execute transformation
    }
}
```

## Related Projects

- **judo-zeta** (`/Users/robson/Project/judo-ng/runtime/judo-zeta`) - Zeta validation and transformation framework
- **judo-ng/models** (`/Users/robson/Project/judo-ng/models`) - All metamodel definitions (PSM, ASM, RDBMS, etc.)
- **judo-tatami-jsl** - JSL to PSM workflow using these transformations
- **judo-community** - Parent aggregator project

## OpenSpec Usage

This project uses OpenSpec for change management. See `openspec/AGENTS.md` for:
- Creating proposals
- Change workflow
- Spec format conventions


## Rule Implementation Pattern

Zeta rules use annotations to define transformations:

```java
@TransformRule(name = "CreateMappedTransferObject", description = "Transform MappedTransferObjectType to EClass")
@Transform(type = MappedTransferObjectType.class)
@To(type = EClass.class)
@Greedy
public TransformFunction<MappedTransferObjectType, EClass> createMappedTransferObject() {
    return (s, ctx) -> {
        // Guard condition - return null to skip
        if (!guardCondition(s)) {
            return null;
        }
        
        // Create target element
        EClass t = ctx.createTarget(EClass.class);
        setId(t, "(psm/" + getId(s) + ")/MappedTransferObject");
        t.setName(s.getName());
        
        // Add to container
        EPackage pkg = ctx.equivalent(s.eContainer(), EPackage.class);
        pkg.getEClassifiers().add(t);
        
        // Add annotations inline (consolidate related rules)
        EAnnotation annotation = createAnnotation(
                "(psm/" + getId(s) + ")/TypeAnnotation",
                getAnnotationUri("transferObjectType"));
        addAnnotationDetail(annotation, "value", "true");
        t.getEAnnotations().add(annotation);
        
        return t;
    };
}
```

### Key Patterns

1. **Guards**: Return `null` from the transform function to skip elements that don't match the guard condition
2. **Inline consolidation**: Combine multiple related ETL rules into a single Zeta rule for efficiency
3. **ID convention**: Use `(psm/{sourceId})/{RuleName}` pattern for traceability
4. **Helper methods**: Use static imports from `*Helper.java` for common operations

### Common Issues and Solutions

#### Missing Classifiers (e.g., "46 classifiers missing")

**Symptom**: Zeta output has fewer classifiers than ETL output.

**Diagnosis**: 
1. Run comparison test to identify which classifiers are missing
2. Check package names - often missing in generated packages like `_generated_navigations`
3. Compare ETL rules in `static.etl`, `transferObject.etl`, etc.

**Solution**: Ensure all source types from ETL are covered in Zeta:
- `StaticData` → covered by `StaticRules.java`
- `StaticNavigation` → must also be covered (often overlooked!)
- Check for `@Greedy` rules that transform base types

**Example**: The `_generated_navigations` package contains `StaticNavigation` elements that need the following rules:
- `CreateUnmappedTransferObjectForStaticNavigation`
- `CreateStaticNavigationQueryAnnotation`
- `CreateStaticQueryNavigation`
- `CreateNavigationReferenceBindingForStaticNavigation`
- `CreateTransferObjectRelationParameterizedAnnotationForStaticNavigation`

#### Missing Annotations

**Symptom**: Model comparison shows missing annotations like `unmappedDefaultOnly`, `eExceptions`.

**Common causes**:
1. Guard condition too restrictive
2. Missing rule for specific annotation type
3. Expression/parameter type lookup returning null

**Diagnosis**: Check the ETL rule guards and ensure Zeta implementation matches exactly.

#### Missing eExceptions on Operations

**Symptom**: Bound operations have empty `eExceptions` list in Zeta output.

**Cause**: The faults-to-exceptions loop from ETL's `CreateOperation` abstract rule was not ported.

**Solution**: Add fault handling in operation creation rules:
```java
// Add faults as exceptions (from CreateOperation abstract rule in ETL)
for (var fault : s.getFaults()) {
    if (fault.getType() != null) {
        EClass faultType = ctx.equivalent(fault.getType(), EClass.class);
        if (faultType != null) {
            t.getEExceptions().add(faultType);
        }
    }
}
```

#### Annotations with Complex Guard Conditions

**Symptom**: Annotations like `unmappedDefaultOnly` missing for attributes/references.

**Cause**: ETL guard conditions navigate through entity's `defaultRepresentation` to check for bindings with `defaultValue`.

**Solution**: For annotations that depend on related transfer objects:
```java
@TransformRule(name = "AddUnmappedDefaultOnlyAttributeAnnotation")
@Transform(type = Attribute.class)
@To(type = EAnnotation.class)
@Greedy
public TransformFunction<Attribute, EAnnotation> addUnmappedDefaultOnlyAttributeAnnotation() {
    return (s, ctx) -> {
        // Guard: container must be EntityType with defaultRepresentation
        if (!(s.eContainer() instanceof EntityType entity) ||
            entity.getDefaultRepresentation() == null) {
            return null;
        }

        // Guard: must have binding with defaultValue in defaultRepresentation
        boolean hasBindingWithDefault = entity.getDefaultRepresentation().getAttributes().stream()
                .anyMatch(a -> a.getBinding() == s && a.getDefaultValue() != null);
        if (!hasBindingWithDefault) {
            return null;
        }

        // Create annotation...
    };
}
```

**Key insight**: When porting ETL guards that use `exists()` or similar collection operations, translate to Java streams with `anyMatch()`, `filter()`, or `findFirst()`.

### Performance Testing

Performance tests use the RackInspect real-world model:

```bash
# Run performance tests
mvn test -pl judo-tatami-psm2asm -Dtest=RackInspectPerformanceTest -Pperformance

# Run all performance tests
mvn test -Pperformance -Dgroups=performance
```

Expected results:
- **Psm2Asm**: ~30-45x faster than ETL
- **Rdbms2Liquibase**: ~40-50x faster than ETL

### Adding New Zeta Rules

1. Add rule name constant to `*RuleNames.java`
2. Implement rule in appropriate `*Rules.java` class
3. Register the rules class in transformation initialization
4. Run comparison tests to verify equivalence

## ETL to Zeta Conversion Patterns

This section documents the patterns for converting Epsilon ETL transformation rules to Zeta Java transformation rules.

### Rule Declaration

**ETL:**
```etl
rule CreateStringType
    transform s: ESM!StringType
    to t: JUDOPSM!StringType
    extends CreateNamespaceElement {
      t.setId("(esm/" + s.getId() + ")/StringType");
      t.maxLength = s.maxLength;
      t.regExp = s.regExp;
      log.debug("Created StringType: " + t.name);
}
```

**Zeta:**
```java
@TransformRule(
    name = CREATE_STRING_TYPE,
    description = "Transform ESM StringType to PSM StringType"
)
@Primary
@Extends(CREATE_NAMESPACE_ELEMENT)
@Transform(type = StringType.class)
@Guard(method = "isStringType")
public TransformFunction<StringType, hu.blackbelt.judo.meta.psm.type.StringType> createStringType() {
    return (source, ctx) -> {
        hu.blackbelt.judo.meta.psm.type.StringType target =
                createForNamespaceElement(source, ctx, hu.blackbelt.judo.meta.psm.type.StringType.class);

        target.setMaxLength(source.getMaxLength());
        target.setRegExp(source.getRegExp());

        setElementId(target, source, SUFFIX_STRING_TYPE);

        LOG.debug("Created StringType: {}", target.getName());

        return target;
    };
}
```

### Annotation Mappings

| ETL Annotation | Zeta Annotation | Description |
|----------------|-----------------|-------------|
| `@abstract` | `@Abstract` | Abstract rule (not directly executed) |
| `@lazy` | `@Lazy` | Lazy rule (executed on-demand via equivalent) |
| `@primary` | `@Primary` | Primary transformation rule |
| `@greedy` | `@Greedy` | Greedy rule (transforms all matching elements) |
| `extends RuleName` | `@Extends("RuleName")` | Inherit from parent rule |
| `guard: condition` | `@Guard(method = "guardMethod")` | Guard condition |
| N/A | `@Transform(type = X.class)` | Source type specification |
| N/A | `@To(type = Y.class)` | Target type specification (optional) |

### Guard Conditions

**ETL (inline guard):**
```etl
rule CreateMeasure
    transform s: ESM!Measure
    to t: JUDOPSM!Measure
    extends CreateNamespaceElement {
        guard: s.terms.isEmpty()
        // ...
}
```

**Zeta (method reference):**
```java
@TransformRule(name = "CreateMeasure", description = "Transform ESM Measure to PSM Measure")
@Guard(method = "isNonDerivedMeasure")
public TransformFunction<Measure, hu.blackbelt.judo.meta.psm.measure.Measure> createMeasure() {
    return (source, ctx) -> { /* ... */ };
}

// Guard method
public boolean isNonDerivedMeasure(EObject eObject, TransformationContext ctx) {
    if (!(eObject instanceof Measure)) {
        return false;
    }
    Measure measure = (Measure) eObject;
    return measure.getTerms().isEmpty();
}
```

### Context Attributes

**ETL:**
```etl
guard: generateActors and s.principal.isDefined()
```

**Zeta:**
```java
public boolean isUnmappedActorType(EObject eObject, TransformationContext ctx) {
    Boolean generateActors = ctx.getAttribute("generateActors");
    if (generateActors != null && !generateActors) {
        return false;
    }
    ActorType actor = (ActorType) eObject;
    return actor.getPrincipal() != null && !isMapped(actor.getPrincipal());
}
```

### Element ID Setting

**ETL:**
```etl
t.setId("(esm/" + s.getId() + ")/StringType");
```

**Zeta:**
```java
// Using helper method
setElementId(target, source, SUFFIX_STRING_TYPE);

// Helper method in TransformationHelper.java:
public static void setElementId(EObject target, EObject source, String suffix) {
    String id = "(esm/" + getEsmId(source) + ")/" + suffix;
    setXmiId(target, id);
}
```

### Equivalent/Resolution Lookup

**ETL:**
```etl
// Named rule equivalent
s.equivalent("CreateModel")

// Default equivalent
s.getPSMEquivalent()

// Type-specific equivalent
s.eContainer.getPSMEquivalent().packages.add(t);
```

**Zeta:**
```java
// Named rule lookup
ctx.executeParentRule("CreateModel", source);

// Type-specific equivalent via context
ctx.equivalent(source, TargetType.class);

// Extension method pattern
EsmModelExtensions.getPSMEquivalent(source, ctx);
EsmPackageExtensions.getPSMEquivalent((Package) container, ctx);
```

### Creating New Elements

**ETL:**
```etl
var security = new JUDOPSM!TransferObjectRelation();
security.setId("(esm/" + s.getId() + ")/MetadataType/Security");
security.name = "security";
```

**Zeta:**
```java
// For elements that need to be added to resource root
TransferObjectRelation security = ctx.createTarget(TransferObjectRelation.class);
ctx.addToResource(security);  // If root element

// For contained elements (added to parent containment)
TransferObjectRelation security = ctx.create(TransferObjectRelation.class);
setElementId(security, source, "MetadataType/Security");
security.setName("security");
```

### Container Navigation

**ETL:**
```etl
s.eContainer.getPSMEquivalent().packages.add(t);
```

**Zeta:**
```java
EObject container = source.eContainer();
if (container instanceof Model) {
    hu.blackbelt.judo.meta.psm.namespace.Model parentModel =
            EsmModelExtensions.getPSMEquivalent((Model) container, ctx);
    TransformationHelper.addPackageToModel(parentModel, target);
} else if (container instanceof Package) {
    hu.blackbelt.judo.meta.psm.namespace.Package parentPackage =
            EsmPackageExtensions.getPSMEquivalent((Package) container, ctx);
    TransformationHelper.addPackageToPackage(parentPackage, target);
}
```

### Collection Operations

**ETL (collect):**
```etl
t.mimeTypes = s.mimeTypes.collect(m | m.type + "/" + m.subType);
```

**Zeta:**
```java
for (MimeType mimeType : source.getMimeTypes()) {
    target.getMimeTypes().add(mimeType.getType() + "/" + mimeType.getSubType());
}
```

**ETL (exists/select):**
```etl
s.attributes.exists(a | a.binding == attribute and a.defaultValue.isDefined())
```

**Zeta:**
```java
source.getAttributes().stream()
    .anyMatch(a -> a.getBinding() == attribute && a.getDefaultValue() != null);
```

### Enum/Switch Conversion

**ETL:**
```etl
switch (s.baseUnit) {
    case ESM!DurationType#millisecond: t.baseUnit = JUDOPSM!DurationType#millisecond;
    case ESM!DurationType#second: t.baseUnit = JUDOPSM!DurationType#second;
    // ...
}
```

**Zeta (inline):**
```java
switch (source.getBaseUnit()) {
    case MILLISECOND:
        target.setBaseUnit(hu.blackbelt.judo.meta.psm.type.DurationType.MILLISECOND);
        break;
    case SECOND:
        target.setBaseUnit(hu.blackbelt.judo.meta.psm.type.DurationType.SECOND);
        break;
    // ...
}
```

**Zeta (helper method - preferred):**
```java
target.setBaseUnit(EsmTypeExtensions.convertDurationType(source.getBaseUnit()));

// In EsmTypeExtensions.java:
public static hu.blackbelt.judo.meta.psm.type.DurationType convertDurationType(
        hu.blackbelt.judo.meta.esm.type.DurationType esmType) {
    if (esmType == null) return null;
    return hu.blackbelt.judo.meta.psm.type.DurationType.valueOf(esmType.name());
}
```

### Type Checks

**ETL:**
```etl
s.isKindOf(ESM!EntityType)    // instanceof (includes subtypes)
s.isTypeOf(ESM!EntityType)    // exact type match
```

**Zeta:**
```java
source instanceof EntityType                    // isKindOf equivalent
source.getClass().equals(EntityType.class)      // isTypeOf equivalent
```

### Null Checks

**ETL:**
```etl
s.isDefined()      // not null
s.isUndefined()    // null
```

**Zeta:**
```java
source != null     // isDefined
source == null     // isUndefined
```

### Lazy Rule Invocation

**ETL:**
```etl
s.equivalent("CreateGeneratedNavigationRootPackage")
```

**Zeta:**
```java
// Option 1: Execute parent rule
ctx.executeParentRule("CreateGeneratedNavigationRootPackage", source);

// Option 2: Extension method that handles lazy lookup
EsmModelExtensions.getPSMGeneratedNavigationNamespaceEquivalent(esmModel, ctx);

// Extension method implementation:
public static Package getPSMGeneratedNavigationNamespaceEquivalent(Model source, TransformationContext ctx) {
    return ctx.equivalentByRule(source, CREATE_GENERATED_NAVIGATION_ROOT_PACKAGE, Package.class);
}
```

### Thread-Safe Collection Operations

When running in parallel mode, EMF ELists are not thread-safe. Use synchronized helpers:

```java
// In TransformationHelper.java:
public static void addToPackage(Package pkg, NamespaceElement element) {
    if (pkg != null && element != null) {
        synchronized (pkg.getElements()) {
            pkg.getElements().add(element);
        }
    }
}

public static void addPackageToModel(Model model, Package pkg) {
    if (model != null && pkg != null) {
        synchronized (model.getPackages()) {
            model.getPackages().add(pkg);
        }
    }
}
```

### Helper Classes Structure

Each transformation module typically has these extension/helper classes:

```
zeta/extensions/
├── TransformationHelper.java          # ID handling, thread-safe adds, createAndRegister
├── Esm<Type>Extensions.java           # Type-specific equivalent lookups
│   ├── EsmModelExtensions.java
│   ├── EsmPackageExtensions.java
│   ├── EsmEntityTypeExtensions.java
│   ├── EsmTransferObjectTypeExtensions.java
│   └── EsmTypeExtensions.java
└── EsmNamespaceElementExtensions.java # Parent namespace resolution
```

### Rule Name Constants

Define rule names as constants for type safety:

```java
public final class Esm2PsmTransformationRuleNames {
    // Namespace rules
    public static final String CREATE_NAMED_ELEMENT = "CreateNamedElement";
    public static final String CREATE_NAMESPACE_ELEMENT = "CreateNamespaceElement";
    public static final String CREATE_MODEL = "CreateModel";
    public static final String CREATE_PACKAGE = "CreatePackage";

    // Suffixes for ID generation
    public static final String SUFFIX_MODEL = "Model";
    public static final String SUFFIX_PACKAGE = "Package";
    public static final String SUFFIX_STRING_TYPE = "StringType";
    // ...
}
```

### Complete Conversion Example

**ETL (actorType.etl):**
```etl
rule CreateActorType
    transform s: ESM!ActorType
    to t: JUDOPSM!ActorType
    extends CreateAbstractActorType {
        guard: generateActors and s.principal.isDefined() and not s.principal.isMapped()

        t.setId("(esm/" + s.getId() + ")/ActorType");

        log.debug("Created ActorType: " + t.name);
}
```

**Zeta (ActorRules.java):**
```java
@TransformRule(
    name = "CreateActorType",
    description = "Transform ESM ActorType to PSM ActorType"
)
@Primary
@Extends(CREATE_NAMESPACE_ELEMENT)
@Transform(type = ActorType.class)
@Guard(method = "isUnmappedActorType")
public TransformFunction<ActorType, hu.blackbelt.judo.meta.psm.accesspoint.ActorType> createActorType() {
    return (source, ctx) -> {
        hu.blackbelt.judo.meta.psm.accesspoint.ActorType target =
                createForNamespaceElement(source, ctx, hu.blackbelt.judo.meta.psm.accesspoint.ActorType.class);

        // Set transfer object type reference
        if (source.getPrincipal() != null) {
            target.setTransferObjectType(
                    EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(source.getPrincipal(), ctx));
            // Set back-reference
            EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(source.getPrincipal(), ctx)
                    .setActorType(target);
        }

        // Set realm if not anonymous
        if (!isEffectiveAnonymous(source)) {
            target.setRealm(source.getRealm());
        }

        LOG.debug("Created ActorType: {}", target.getName());

        return target;
    };
}

public boolean isUnmappedActorType(EObject eObject, TransformationContext ctx) {
    if (!(eObject instanceof ActorType)) {
        return false;
    }
    Boolean generateActors = ctx.getAttribute("generateActors");
    if (generateActors != null && !generateActors) {
        return false;
    }
    ActorType actor = (ActorType) eObject;
    return actor.getPrincipal() != null && !isMapped(actor.getPrincipal());
}
```

## Important Notes

1. **ETL files are the source of truth** for transformation logic
2. **Tests use the Northwind demo model** from judo-meta-psm
3. **OSGi compatibility** is maintained through Felix bundle plugin
4. **Transformation traces** allow mapping between source and target elements
5. **Validation modules** use Java WorkClass pattern (not EVL)
