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

---

## Code instructions

1. First think through the problem, read the codebase for relevant files.
2. Before you make any major changes, check in with me and I will verify the plan.
3. Please every step of the way just give me a high level explanation of what changes you made
4. Make every task and code change you do as simple as possible. We want to avoid making any massive or complex changes. Every change should impact as little code as possible. Everything is about simplicity.
5. Maintain a documentation file that describes how the architecture of the app works inside and out.
6. Never speculate about code you have not opened. If the user references a specific file, you MUST read the file before answering. Make sure to investigate and read relevant files BEFORE answering questions about the codebase. Never make any claims about code before investigating unless you are certain of the correct answer - give grounded and hallucination-free answers.


## ⚠️ IMPORTANT: ZETA Transformation ETL Semantics Compliance

**When creating or modifying ZETA transformations, you MUST respect the original ETL semantics.**

### Key Rules

1. **CRITICAL: Always use rule name with `equivalent()` and `equivalentDiscriminated()` calls**
   - ✅ CORRECT: `ctx.equivalent(source, RULE_NAME)` - uses specific rule name constant
   - ✅ CORRECT: `ctx.equivalentDiscriminated(source, RULE_NAME, discriminator)`
   - ❌ WRONG: `ctx.equivalent(source, TargetType.class)` - picks any matching rule, creates duplicates!
   - When ETL uses `equivalent("RuleName")` → ZETA must use `ctx.equivalent(source, "RuleName")`
   - When ETL uses `equivalentDiscriminated("RuleName", discriminator)` → ZETA must use `ctx.equivalentDiscriminated(source, "RuleName", discriminator)`
   - **Never create target objects inline as fallback** when equivalent() returns null - this creates duplicate elements and breaks the ZETA framework's caching mechanism

2. **CRITICAL: Do NOT call extension class methods directly - use ctx.call() for caching**
   - ❌ WRONG: `EsmClassExtensions.isGenerated(container, actorType)` - bypasses cache, no caching!
   - ✅ CORRECT: `ctx.call(source, "isGenerated", Boolean.class)` - uses ExtensionMethodRegistry, results cached!
   - The `@Cached` annotation only works when methods are invoked through `ExtensionMethodRegistry.invoke()` or `ctx.call()`
   - Direct static method calls completely bypass the caching mechanism
   - This is especially important for frequently-called methods like `fqName()`, `isGenerated()`, etc.
   - See "Extension Methods and @Cached Annotation" section for details and examples

3. **Do NOT use fallback codes or inline createTarget()**
   - ❌ WRONG: `if (result == null) { result = ctx.createTarget(...); }` - creates duplicate elements!
   - The ZETA framework's equivalent() handles lazy rule activation automatically
   - Inline fallback creation bypasses transformation rules, creating duplicate elements
   - If equivalent() returns null unexpectedly, the issue is in the transformation rules, not in the calling code
   - Trust the transformation rules and let the framework handle lazy activation

4. **Use `ctx.createTarget()` instead of factory methods**
   - ✅ CORRECT: `Action action = ctx.createTarget(Action.class);`
   - ❌ WRONG: `Action action = UiFactory.eINSTANCE.createAction();`
   - Factory methods create elements outside the resource, breaking XMI ID assignment

3. **Do NOT workaround framework limitations**
   - If ZETA doesn't support something that ETL does, **document the missing feature and stop**
   - Do NOT invent custom solutions that diverge from ETL behavior
   - Report missing features to the ZETA framework team

4. **Match ETL rule patterns exactly**
   - Use the same annotations: `@Lazy`, `@Greedy`, `@Detached`, `@Abstract`, `@Primary`, `@Extends`
   - If ETL has a lazy rule → ZETA must use `@Lazy`
   - If ETL uses discriminators in IDs → ZETA must use `equivalentDiscriminated()`

5. **XMI ID format must match ETL**
   - ETL format: `ActorType/(esm/_sourceId)/RuleName/(discriminator/...)`
   - Resource alias must be "esm" (not "source")
   - Discriminators appear when `equivalentDiscriminated()` is used

### Why This Matters

The ZETA transformations MUST produce output identical to ETL transformations. Any deviation causes:
- Missing elements (actions, pages, etc.)
- Different XMI IDs breaking cross-references
- Model comparison failures

### Legacy Workarounds to Remove

Previous implementations contain workarounds that should be replaced with proper ZETA patterns:
- Custom cache mechanisms → Use `ctx.equivalent()` / `ctx.equivalentDiscriminated()`
- `UiFactory.eINSTANCE.create*()` calls → Use `ctx.createTarget()`
- `IdExtensions.setId()` calls → Let ZETA handle XMI IDs automatically
- `ctx.equivalent(source, TargetType.class)` → Use `ctx.equivalent(source, RULE_NAME)` with rule name constant
- Inline fallback creation (e.g., `if (result == null) { result = ctx.createTarget(...); }`) → Remove fallback, trust the transformation rules

**Example - Using Named equivalent() Calls:**
```java
// Rule name constants in Esm2UiConstraintNames.java
public static final String RELATION_TYPE = "RelationType";
public static final String ACCESS = "Access";

// ✅ CORRECT: Use rule name constant
RelationType relationType = (RelationType) ctx.equivalent(source, RELATION_TYPE);

// ✅ CORRECT: Check type and use appropriate rule
if (source instanceof Access) {
    return (RelationType) ctx.equivalent(source, ACCESS);
} else {
    return (RelationType) ctx.equivalent(source, RELATION_TYPE);
}

// ❌ WRONG: Using target class picks any matching rule, creates duplicates
RelationType relationType = ctx.equivalent(source, RelationType.class);

// ❌ WRONG: Inline fallback creation duplicates transformation rule output
RelationType relationType = ctx.equivalent(source, RelationType.class);
if (relationType == null) {
    relationType = ctx.createTarget(RelationType.class);  // NEVER DO THIS!
    // ...set properties...
}
```

### Implementation Levels (Dependency Order)

When implementing or modifying ZETA transformations, follow this dependency order:

```
Level 4: Consumer Rules (PageDefinition, VisualElement)
    ↑ depends on
Level 3: Action Rules (AccessView, RelationFeature actions)
    ↑ depends on
Level 2: ClassType-Dependent ActionDefinitions (InlineCreateRowActionDefinition)
    ↑ depends on
Level 1: Leaf ActionDefinitions (TransferObject*ActionDefinition)
    ↑ depends on
Level 0: Foundation Types (ClassType, RelationType)
```

Each level MUST be complete before working on the next. A level is complete when:
1. All element counts match ETL baseline
2. `ctx.equivalent()` never returns `null` unexpectedly
3. `RackInspectBenchmarkTest` verification passes

**See**: `openspec/changes/fix-zeta-etl-equivalence/` for the full implementation plan.

---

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

---

# JUDO Zeta Transformation Core

Annotation-based model transformation framework for EMF metamodels. This module provides a Java replacement for Epsilon Transformation Language (ETL) with compile-time type safety and parallel execution support.

**Version**: `1.0.0.20251230_234011_430dc5dc_feature_JNG_6349_AddZetaValidatiob` (includes `@Detached` annotation)

## Features

- **Annotation-based Rules**: Define transformation rules using Java annotations
- **Type-safe Transformations**: Compile-time type checking for source and target types
- **Resource Aliases**: Work with multiple EMF ResourceSets via `@Transform` and `@To` annotations
- **Multi-Source Rules**: Cartesian product execution for rules with multiple source types
- **Lazy Evaluation**: Rules can be marked for on-demand execution via `@Lazy`
- **Rule Inheritance**: Support for abstract rules and inheritance via `@Extends`
- **Greedy Type Matching**: Match source types and all subtypes with `@Greedy`
- **Primary Rules**: Mark preferred transformations with `@Primary`
- **Discriminated Equivalence**: Multiple transformations of the same source element
- **Parallel Execution**: Thread-safe parallel processing for large models with staging infrastructure
- **Transformation Trace**: Automatic source-to-target mapping with JSON export
- **Extension Methods**: Reusable helper methods with caching support
- **Fail-Fast Error Handling**: Immediate abort on first error with detailed context
- **Deterministic Ordering**: Maintains element creation order even in parallel mode

## Quick Start

### 1. Define a Transformation Context

```java
import hu.blackbelt.judo.zeta.annotation.*;
import hu.blackbelt.judo.zeta.transformation.core.*;

@TransformationContext(source = EntityType.class, target = Table.class)
public class Entity2TableTransformations {

    @TransformRule(name = "EntityType2Table")
    public TransformFunction<EntityType, Table> entityType2Table() {
        return (entity, ctx) -> {
            Table table = ctx.createTarget(Table.class);
            table.setName(entity.getName());

            // Add as root element (tables are top-level in target model)
            ctx.addToResource(table);

            // Transform related elements (columns are contained by table)
            for (Attribute attr : entity.getAttributes()) {
                Column column = ctx.equivalent(attr, Column.class);
                table.getColumns().add(column);  // Contained, no addToResource needed
            }

            return table;
        };
    }

    @TransformRule(name = "Attribute2Column")
    public TransformFunction<Attribute, Column> attribute2Column() {
        return (attr, ctx) -> {
            // Columns are contained by tables, no addToResource needed
            Column column = ctx.createTarget(Column.class);
            column.setName(attr.getName());
            column.setType(mapType(attr.getType()));
            return column;
        };
    }
}
```

### 2. Execute the Transformation

```java
// Setup
TransformationRegistry registry = new TransformationRegistry();
registry.register(Entity2TableTransformations.class);

ExtensionMethodRegistry extensionRegistry = new ExtensionMethodRegistry();
ModelProvider modelProvider = new MyModelProvider();

TransformationContext context = new TransformationContext(
    modelProvider,
    sourceResourceSet,
    targetResourceSet,
    extensionRegistry
);
context.setTransformationRegistry(registry);
context.setTargetPackage(TargetPackage.eINSTANCE);

// Execute with builder pattern
TransformationExecutor executor = TransformationExecutor.builder()
    .registry(registry)
    .context(context)
    .parallel(true)                    // Enable parallel execution (default: true)
    .parallelThreshold(1000)           // Min elements for parallel (default: 1000)
    .build();

Collection<EObject> sourceElements = modelProvider.getAllContents(sourceResourceSet, EntityType.class);
TransformationResult result = executor.transform(sourceElements);

// Access results
ResourceSet targetModel = result.getTargetResourceSet();
TransformationTrace trace = result.getTrace();
trace.saveToJson(new File("trace.json"));
```

## Annotations Reference

### Context Annotations

| Annotation | Target | Description |
|------------|--------|-------------|
| `@TransformationContext` | Class | Marks a class as containing transformation rules |
| `@TransformRule` | Method | Defines a transformation rule |

### Rule Modifiers

| Annotation | Description |
|------------|-------------|
| `@Lazy` | Rule executes on-demand via `equivalent()` calls (kind-of semantics) |
| `@Abstract` | Rule only executes via `executeParentRule()` |
| `@Primary` | Rule's result takes precedence in `equivalent()` |
| `@Greedy` | Matches source type AND all subtypes |
| `@Extends` | Inherits from parent rules (automatic execution) |
| `@Guard` | Conditional execution based on guard method |
| `@Detached` | Output NOT added to Resource.contents (caller adds to container) |

### Lifecycle Hooks

| Annotation | Description |
|------------|-------------|
| `@PreExecution` | Method runs before transformation starts |
| `@PostExecution` | Method runs after transformation completes |

## Advanced Features

### Rule Inheritance

```java
@TransformRule(name = "BaseNamedElement")
@Abstract
public TransformFunction<NamedElement, NamedType> baseNamedElement() {
    return (source, ctx) -> {
        NamedType target = ctx.createTarget(NamedType.class);
        target.setName(source.getName());
        return target;
    };
}

@TransformRule(name = "EntityType2Table")
@Extends("BaseNamedElement")
public TransformFunction<EntityType, Table> entityType2Table() {
    return (entity, ctx) -> {
        // Execute parent rule first
        Table table = ctx.executeParentRule("BaseNamedElement", entity);
        // Add entity-specific logic
        table.setSchema(ctx.equivalent(entity.getNamespace(), Schema.class));
        // Add as root element
        ctx.addToResource(table);
        return table;
    };
}
```

### Greedy Type Matching

```java
@TransformRule(name = "NamedElement2NamedType")
@Greedy  // Matches NamedElement AND all subtypes (EntityType, ActorType, etc.)
public TransformFunction<NamedElement, NamedType> namedElement2NamedType() {
    return (source, ctx) -> {
        NamedType type = ctx.createTarget(NamedType.class);
        type.setName(source.getName());
        ctx.addToResource(type);  // Add as root element
        return type;
    };
}
```

### Discriminated Equivalence

```java
@TransformRule(name = "Relation2Operations")
public TransformFunction<Relation, Void> relation2Operations() {
    return (relation, ctx) -> {
        // Create multiple operations from same source
        Operation create = ctx.equivalentDiscriminated(
            relation, Operation.class, "RelationOperation", "create");
        create.setName("create" + relation.getTarget().getName());

        Operation update = ctx.equivalentDiscriminated(
            relation, Operation.class, "RelationOperation", "update");
        update.setName("update" + relation.getTarget().getName());

        return null;
    };
}
```

### Guards

```java
@TransformRule(name = "AbstractEntity2Table")
@Guard(method = "isAbstract")
public TransformFunction<EntityType, Table> abstractEntity2Table() {
    return (entity, ctx) -> {
        // Only executes for abstract entities
        Table table = ctx.createTarget(Table.class);
        table.setAbstract(true);
        ctx.addToResource(table);
        return table;
    };
}

private boolean isAbstract(EObject element, TransformationContext ctx) {
    return ((EntityType) element).isAbstract();
}
```

**Guard evaluation timing (ETL semantics):**
- For **non-lazy rules**: Guards are evaluated during initial scheduling
- For **@Lazy rules**: Guards are evaluated at invocation time (when `equivalent()` is called)

### Lazy Rules and equivalent()

`@Lazy` rules are not executed during the initial transformation pass. Instead, they are triggered on-demand via `equivalent()` calls:

```java
@TransformRule(name = "Entity2AuditLog")
@Lazy
@Guard(method = "needsAudit")
public TransformFunction<EntityType, AuditLog> entity2AuditLog() {
    return (entity, ctx) -> {
        AuditLog log = ctx.createTarget(AuditLog.class);
        log.setEntityName(entity.getName());
        ctx.addToResource(log);  // Add as root element
        return log;
    };
}

// Trigger lazy rule by name
AuditLog log = ctx.equivalent(entity, "Entity2AuditLog");

// Or by target type (finds matching lazy rule)
AuditLog log = ctx.equivalent(entity, AuditLog.class);
```

### Detached Rules (@Detached)

`@Detached` marks lazy rules whose output should NOT be added to `Resource.contents`. The caller is responsible for adding the object to its proper container:

```java
@TransformRule(name = "TableRowCallAction")
@Lazy
@Detached  // Output NOT added to Resource.contents
public TransformFunction<OperationForm, Action> tableRowCallAction() {
    return (source, ctx) -> {
        Action target = ctx.createTarget(Action.class);
        target.setName(source.getName() + "::TableRowCallAction");
        // Will NOT be added to Resource because @Detached
        return target;
    };
}

// Usage: caller retrieves and adds to container
@TransformRule(name = "Form2Page")
public TransformFunction<Form, Page> form2Page() {
    return (form, ctx) -> {
        Page page = ctx.createTarget(Page.class);
        page.setName(form.getName());

        // Get detached action via equivalentDiscriminated
        Action action = ctx.equivalentDiscriminated(
            form, Action.class, "TableRowCallAction", "relation1");
        action.setName(action.getName() + "::MyRelation");

        // Caller adds to container (NOT Resource.contents)
        page.getActions().add(action);

        ctx.addToResource(page);
        return page;
    };
}
```

Use `@Detached` for objects that should only exist within a parent container (e.g., Actions within PageDefinition.actions), not at the resource root.

### Resource Aliases and Multi-Model Transformations

The framework supports working with multiple EMF ResourceSets through resource aliases, similar to ETL's model binding. This enables complex transformation scenarios involving multiple input models.

#### Registering Resources

```java
TransformationContext ctx = new TransformationContext(
    modelProvider, sourceResourceSet, targetResourceSet, extensionRegistry);

// Register additional resources with aliases
ctx.registerResource("asm", asmResourceSet);
ctx.registerResource("mapping", mappingResourceSet);
ctx.registerResource("rdbms", rdbmsResourceSet);

// Access registered resources
ResourceSet mapping = ctx.getResource("mapping");
```

#### Using @Transform and @To Annotations

```java
@TransformRule(name = "Entity2Table")
@Transform(alias = "asm", type = EntityType.class)
@To(alias = "rdbms", type = Table.class)
public TransformFunction<EntityType, Table> entity2Table() {
    return (entity, ctx) -> {
        Table table = ctx.create(Table.class);
        table.setName(entity.getName());
        ctx.addToResource(table);  // Add as root element
        return table;
    };
}
```

#### Multi-Source Rules (Cartesian Product)

When specifying multiple `@Transform` annotations with different aliases, the executor generates a Cartesian product of all source elements:

```java
@TransformRule(name = "EntityMappingToTable")
@Transform(alias = "asm", type = EntityType.class)
@Transform(alias = "mapping", type = TypeMapping.class)
@To(alias = "rdbms", type = Table.class)
public MultiSourceTransformFunction<Table> entityMappingToTable() {
    return (sources, ctx) -> {
        EntityType entity = (EntityType) sources[0];
        TypeMapping mapping = (TypeMapping) sources[1];

        // Skip non-matching combinations
        if (!mapping.getSourceTypeName().equals(entity.getName())) {
            return null;
        }

        Table table = ctx.create(Table.class);
        table.setName(mapping.getTargetTableName());
        ctx.addToResource(table);  // Add as root element
        return table;
    };
}
```

For detailed documentation on resource aliases and multi-source transformations, see [Resource Aliases User Guide](../docs/transformation/user-guide/resource-aliases.md).

### Transformation Trace

The framework automatically tracks all source-to-target mappings:

```java
TransformationResult result = executor.transform(sourceElements);
TransformationTrace trace = result.getTrace();

// Export to JSON
trace.saveToJson(new File("trace.json"));

// Or get as string
String json = trace.toJson();
```

JSON output format:
```json
{
  "traceEntries": [
    {
      "ruleName": "EntityType2Table",
      "source": {
        "type": "EntityType",
        "id": "entity-123",
        "name": "Customer"
      },
      "target": {
        "type": "Table",
        "id": "table-456",
        "name": "Customer"
      },
      "primary": true
    }
  ],
  "entryCount": 1,
  "timestamp": 1699123456789
}
```

## Parallel Execution

The transformation framework supports thread-safe parallel execution for large models using a two-phase staging approach.

### How It Works

1. **Phase 1 (Parallel)**: Elements are created and transformed in parallel threads
   - Created elements are staged in a thread-safe queue
   - Element ordering is tracked via atomic sequence numbers
   - XMI IDs are deferred until commit phase

2. **Phase 2 (Sequential)**: Staged elements are committed to the target Resource
   - Elements are sorted by creation sequence for deterministic ordering
   - XMI IDs are applied after elements are added to the Resource
   - Single-threaded to ensure EMF thread-safety

### Configuration

```java
TransformationExecutor executor = TransformationExecutor.builder()
    .registry(registry)
    .context(context)
    .parallel(true)                    // Enable parallel (default: true)
    .parallelThreshold(1000)           // Min elements for parallel (default: 1000)
    .chunkSize(100)                    // Elements per work unit (default: 100)
    .build();
```

### Thread-Safety Guidelines

When writing transformation rules that will execute in parallel:

**Safe Operations (DO):**
- Create new target elements via `ctx.createTarget()`
- Add root elements via `ctx.addToResource()` (thread-safe with staging)
- Set properties on elements you created
- Reference elements obtained via `ctx.equivalent()`
- Read from source elements (source model is read-only)
- Use `ctx.call()` for extension methods

**Unsafe Operations (DON'T):**
- Modify source elements
- Modify target elements created by other rules
- Use shared mutable state between rules
- Store results in non-thread-safe collections

### Example: Thread-Safe Rule

```java
@TransformRule(name = "EntityType2Table")
public TransformFunction<EntityType, Table> entityType2Table() {
    return (entity, ctx) -> {
        // Safe: create new target element
        Table table = ctx.createTarget(Table.class);

        // Safe: set properties on our created element
        table.setName(entity.getName());

        // Safe: add root element to resource (thread-safe with staging)
        ctx.addToResource(table);

        // Safe: get equivalent (thread-safe lazy execution)
        Schema schema = ctx.equivalent(entity.getNamespace(), Schema.class);
        table.setSchema(schema);

        // Safe: read from source and transform children
        for (Attribute attr : entity.getAttributes()) {
            Column column = ctx.equivalent(attr, Column.class);
            table.getColumns().add(column);
        }

        return table;
    };
}
```

### Error Handling

The transformation uses fail-fast error handling:

```java
try {
    TransformationResult result = executor.transform(sourceElements);
} catch (TransformationException e) {
    // Get context about the failure
    EObject failedElement = e.getFailedElement();
    String ruleName = e.getRuleName();
    Throwable cause = e.getCause();

    log.error("Transformation failed in rule '{}': {}", ruleName, cause.getMessage());
}
```

### Executor Reuse

The executor can be reused for multiple transformations:

```java
TransformationExecutor executor = TransformationExecutor.builder()
    .registry(registry)
    .context(context)
    .build();

// First transformation - state is automatically reset
TransformationResult result1 = executor.transform(sourceElements1);

// Second transformation
TransformationResult result2 = executor.transform(sourceElements2);
```

### Performance Characteristics

| Metric | Value |
|--------|-------|
| Default parallel threshold | 1000 elements |
| Default chunk size | 100 elements |
| Thread pool | ForkJoinPool (work-stealing) |
| Expected speedup | 2-4x on 8-core CPU |

## ETL Semantics Compatibility

The Zeta framework faithfully implements Epsilon ETL semantics for the following behaviors:

### Element Creation (createTarget vs addToResource)

Following ETL semantics, `createTarget()` creates elements **without** adding them to the resource root. Elements become part of the target model when:

1. They are set as containment references of other elements, OR
2. They are explicitly added as root elements via `addToResource()`

```java
@TransformRule(name = "Package2Schema")
public TransformFunction<EPackage, Schema> package2Schema() {
    return (pkg, ctx) -> {
        // Create schema - NOT added to resource yet
        Schema schema = ctx.createTarget(Schema.class);
        schema.setName(pkg.getName());

        // Explicitly add as root element
        ctx.addToResource(schema);

        // Create tables - will be contained by schema, no addToResource needed
        for (EClass cls : pkg.getEClassifiers()) {
            Table table = ctx.createTarget(Table.class);
            table.setName(cls.getName());
            schema.getTables().add(table);  // Contained by schema
        }

        return schema;
    };
}
```

**Key methods:**
- `createTarget(Class<T>)` - Creates element without adding to resource
- `addToResource(EObject)` - Explicitly adds element as resource root
- `create(Class<T>)` - Alias for createTarget (ETL compatibility)

### Type Matching

**Non-greedy rules (default)**: Match ONLY the exact declared source type.

```java
// This rule matches ONLY EClass elements, not EDataType
// (even though both extend EClassifier)
@TransformRule(name = "EClassOnly")
@Transform(type = EClass.class)
public TransformFunction<EClass, Table> eClassOnly() { ... }
```

**Greedy rules (@Greedy)**: Match the declared type AND all subtypes (kind-of semantics).

```java
// This rule matches EClassifier AND all subtypes (EClass, EDataType, etc.)
@TransformRule(name = "AllClassifiers")
@Transform(type = EClassifier.class)
@Greedy
public TransformFunction<EClassifier, Type> allClassifiers() { ... }
```

**Lazy rules (@Lazy)**: Also use kind-of semantics to allow triggering via `equivalent()` for any matching source.

```java
// This @Lazy rule can be triggered for EClass AND all subtypes
@TransformRule(name = "LazyClassifier")
@Transform(type = EClassifier.class)
@Lazy
public TransformFunction<EClassifier, Type> lazyClassifier() { ... }
```

### Rule Execution Order

Rules execute in **deterministic declaration order**:
- Rules are registered in the order they appear in the transformation class
- Multiple runs with the same input produce identical output ordering
- Use `LinkedHashMap` internally to preserve registration order

### Multiple Rules for Same Source

When multiple rules match the same source element (with different target types), **ALL matching rules execute**:

```java
// Both rules execute for each EClass element
@TransformRule(name = "Entity2Table")
@Transform(type = EClass.class)
public TransformFunction<EClass, Table> entity2Table() { ... }

@TransformRule(name = "Entity2Audit")
@Transform(type = EClass.class)
public TransformFunction<EClass, AuditLog> entity2Audit() { ... }
```

### Parent Rule Idempotency (@Extends)

When multiple child rules extend the same parent, the parent rule executes **only once** per source element:

```java
@TransformRule(name = "BaseEntity")
@Abstract
public TransformFunction<EClass, Table> baseEntity() {
    return (source, ctx) -> {
        // This code executes ONCE, even if multiple children call executeParentRule
        Table table = ctx.createTarget(Table.class);
        table.setName(source.getName());
        return table;
    };
}

@TransformRule(name = "ChildA")
@Extends("BaseEntity")
public TransformFunction<EClass, Table> childA() {
    return (source, ctx) -> {
        Table table = ctx.executeParentRule("BaseEntity", source); // First call executes parent
        table.setSchema("A");
        return table;
    };
}

@TransformRule(name = "ChildB")
@Extends("BaseEntity")
public TransformFunction<EClass, Table> childB() {
    return (source, ctx) -> {
        Table table = ctx.executeParentRule("BaseEntity", source); // Returns SAME cached instance
        // table is the SAME object as in ChildA
        return table;
    };
}
```

## ETL to Java Migration

| ETL Concept | Java Equivalent |
|-------------|-----------------|
| `rule Entity2Table transform e: Entity to t: Table` | `@TransformRule(name = "Entity2Table")` |
| `@lazy` | `@Lazy` |
| `@abstract` | `@Abstract` |
| `@primary` | `@Primary` |
| `@greedy` | `@Greedy` |
| `extends ParentRule` | `@Extends("ParentRule")` |
| `guard: e.isAbstract()` | `@Guard(method = "guardMethod")` |
| Lazy rule (output not in Resource) | `@Lazy @Detached` |
| `e.equivalent()` | `ctx.equivalent(e, TargetType.class)` |
| `e.equivalent("RuleName")` | `ctx.equivalent(e, "RuleName")` |
| `e.equivalents()` | `ctx.equivalents(e, TargetType.class)` |
| `pre { ... }` | `@PreExecution` |
| `post { ... }` | `@PostExecution` |
| `rule R transform a: ASM!Entity...` (model binding) | `@Transform(alias = "asm", type = Entity.class)` |
| `rule R ... to t: RDBMS!Table` (model binding) | `@To(alias = "rdbms", type = Table.class)` |
| Multiple sources (Cartesian product) | Multiple `@Transform` annotations + `MultiSourceTransformFunction` |

## Extension Methods and @Cached Annotation

Extension methods provide reusable helper functionality for transformations. The `@Cached` annotation enables automatic result caching for expensive operations.

### CRITICAL: @Cached Only Works Through ExtensionMethodRegistry

**The `@Cached` annotation is ONLY applied when methods are invoked through `ExtensionMethodRegistry.invoke()`.** Direct static method calls bypass the caching mechanism entirely!

```java
// ❌ WRONG: Direct static call - @Cached NOT applied, no caching!
String fqName = EsmVisualElementExtensions.fqName(source);

// ✅ CORRECT: Through registry - @Cached IS applied, results cached!
String fqName = (String) extensionRegistry.invoke(source, "fqName");

// ✅ CORRECT: Through TransformationContext.call() - @Cached IS applied!
String fqName = ctx.call(source, "fqName", String.class);
```

### Performance Impact

This is a **major performance concern**. For example, `fqName()` traverses the containment hierarchy on every call:

```java
@Cached  // Only works through registry!
public static String fqName(VisualElement self) {
    String fqName = self.getName();
    EObject container = self.eContainer();
    if (container instanceof VisualElement) {
        fqName = fqName((VisualElement) container) + "::" + self.getName();  // Recursive!
    }
    return fqName;
}
```

With 295+ `fqName()` calls as direct static methods:
- Each call traverses O(depth) containment hierarchy
- No caching = repeated expensive computation
- Can add seconds to transformation time

### How to Fix

**Option 1: Route calls through ExtensionMethodRegistry**

```java
// In transformation rule:
@TransformRule(name = "MyRule")
public TransformFunction<VisualElement, UIElement> myRule() {
    return (source, ctx) -> {
        // Use ctx.call() which routes through ExtensionMethodRegistry
        String fqName = ctx.call(source, "fqName", String.class);
        // ...
    };
}
```

**Option 2: Add manual caching in extension methods**

```java
public class EsmVisualElementExtensions {
    // Manual cache when @Cached can't be used
    private static final Map<EObject, String> fqNameCache = new ConcurrentHashMap<>();

    public static String fqName(VisualElement self) {
        return fqNameCache.computeIfAbsent(self, s -> computeFqName((VisualElement) s));
    }

    private static String computeFqName(VisualElement self) {
        // Original expensive computation
    }
}
```

### Best Practices

1. **Prefer `ctx.call()` over direct static calls** for `@Cached` methods
2. **Profile before optimizing** - use `TransformationMetrics` to identify slow methods
3. **Document uncached calls** - if direct calls are needed, document the performance trade-off
4. **Consider manual caching** for frequently-called expensive methods

## Dependencies

- `zeta-common` - Shared utilities (ModelProvider, ExtensionMethodRegistry)
- `zeta-annotations` - All framework annotations
- EMF Ecore - Eclipse Modeling Framework
- Gson - JSON serialization for trace export

## License

Eclipse Public License 2.0
