
---

## Code Instructions

1. First think through the problem, read the codebase for relevant files.
2. Before you make any major changes, check in with me and I will verify the plan.
3. Please every step of the way just give me a high level explanation of what changes you made.
4. Make every task and code change you do as simple as possible. We want to avoid making any massive or complex changes. Every change should impact as little code as possible. Everything is about simplicity.
5. Maintain a documentation file that describes how the architecture of the app works inside and out.
6. Never speculate about code you have not opened. If the user references a specific file, you MUST read the file before answering. Make sure to investigate and read relevant files BEFORE answering questions about the codebase. Never make any claims about code before investigating unless you are certain of the correct answer - give grounded and hallucination-free answers.
7. For implementation use TDD (Test-Driven Development): write or update tests first to define the expected behaviour, verify they fail, then write the minimal implementation to make them pass.
8. Use DRY (Don't Repeat Yourself): extract reusable logic into separate classes, utilities, or components. If the same pattern appears in multiple places, refactor it into a shared helper.

## ⚠️ IMPORTANT: ZETA Transformation ETL Semantics Compliance

**When creating or modifying ZETA transformations, you MUST respect the original ETL semantics.**

### Key Rules

1. **CRITICAL: Always use rule name with `equivalent()` and `equivalentDiscriminated()` calls**
   - ✅ CORRECT: `ctx.equivalent(source, RULE_NAME)` - uses specific rule name constant
   - ✅ CORRECT: `ctx.equivalentDiscriminated(source, RULE_NAME, discriminator)`
   - ❌ WRONG: `ctx.equivalent(source, TargetType.class)` - picks any matching rule, creates duplicates!
   - **Never create target objects inline as fallback** when equivalent() returns null - this creates duplicate elements and breaks the ZETA framework's caching mechanism

2. **CRITICAL: Do NOT call extension class methods directly - use ctx.call() for caching**
   - ❌ WRONG: `EsmClassExtensions.isGenerated(container, actorType)` - bypasses cache!
   - ✅ CORRECT: `ctx.call(source, "isGenerated", Boolean.class)` - uses ExtensionMethodRegistry, results cached!
   - The `@Cached` annotation only works when methods are invoked through `ExtensionMethodRegistry.invoke()` or `ctx.call()`. Direct static method calls completely bypass the caching mechanism.

3. **Do NOT use fallback codes or inline createTarget()**
   - ❌ WRONG: `if (result == null) { result = ctx.createTarget(...); }` - creates duplicate elements!
   - Trust the transformation rules and let the framework handle lazy activation

4. **Use `ctx.createTarget()` instead of factory methods**
   - ✅ CORRECT: `Action action = ctx.createTarget(Action.class);`
   - ❌ WRONG: `Action action = UiFactory.eINSTANCE.createAction();`
   - Factory methods create elements outside the resource, breaking XMI ID assignment

5. **Do NOT workaround framework limitations**
   - If ZETA doesn't support something that ETL does, **document the missing feature and stop**

6. **Match ETL rule patterns exactly**
   - Use the same annotations: `@Lazy`, `@Greedy`, `@Detached`, `@Abstract`, `@Primary`, `@Extends`
   - If ETL has a lazy rule → ZETA must use `@Lazy`
   - If ETL uses discriminators in IDs → ZETA must use `equivalentDiscriminated()`

7. **XMI ID format must match ETL**
   - ETL format: `ActorType/(esm/_sourceId)/RuleName/(discriminator/...)`
   - Resource alias must be "esm" (not "source")

### Fixed ETL Bugs (historical reference)

1. **TransferObjectTableRowDeleteButtonIcon had wrong XMI ID** (FIXED)
   - **ETL file:** `transferObjectTable.etl`, rule `TransferObjectTableRowDeleteButtonIcon` (line ~733)
   - **Was:** `t.setId(..."/TransferObjectTableRowViewButtonIcon")` — copy-paste error using View icon's ID
   - **Fixed to:** `t.setId(..."/TransferObjectTableRowDeleteButtonIcon")` — correct Delete icon ID
   - **ZETA:** Workaround removed from `TransferObjectTableTransformations.java`, now uses standard `ctx.createTarget(Icon.class)`

### Known XMI ID Collision Pitfalls

When implementing ZETA rules, avoid creating multiple target objects within the same rule body using `ctx.createTarget()`. Each call to `ctx.createTarget()` within a rule gets an XMI ID derived from the rule name, causing collisions if the rule creates more than one target type.

- ❌ WRONG: Creating a `Tab` inline inside the `GroupVisualElement` rule (which produces `Flex`) — both get ID `.../(esm/_xxx)/GroupVisualElement`
- ✅ CORRECT: Use a **separate rule** (`GroupTab`) with its own name, so each object gets a unique ID (`GroupVisualElement` for Flex, `GroupTab` for Tab)

If ETL uses separate rules for different objects from the same source, ZETA must also use separate rules — never merge them into one.

### Legacy Workarounds to Remove

Previous implementations contain workarounds that should be replaced with proper ZETA patterns:
- Custom cache mechanisms → Use `ctx.equivalent()` / `ctx.equivalentDiscriminated()`
- `UiFactory.eINSTANCE.create*()` calls → Use `ctx.createTarget()`
- `IdExtensions.setId()` calls → Let ZETA handle XMI IDs automatically
- `ctx.equivalent(source, TargetType.class)` → Use `ctx.equivalent(source, RULE_NAME)` with rule name constant
- Inline fallback creation → Remove fallback, trust the transformation rules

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

---

# Judo Tatami Client - Project Documentation

## Project Overview

**Repository:** BlackBeltTechnology/judo-tatami-client
**License:** Eclipse Public License 2.0 (EPL-2.0)
**Java Version:** 21
**Build System:** Maven 3.9.4+ with OSGi bundles

This project contains the client-side transformation and workflow components for the JUDO platform. It transforms ESM (Extended Semantic Model) models to UI models and provides Maven workflow plugins for client generation using both Epsilon ETL and Zeta (Java-based transformation framework).

## Directory Structure

```
judo-tatami-client/
├── judo-tatami-esm2ui/                       # ESM to UI transformation (ETL + Zeta dual)
├── judo-tatami-ui-validation/                # UI model validation
├── judo-tatami-client-utils/                 # Shared utilities
├── judo-tatami-client-workflow/              # Transformation workflow
├── judo-tatami-client-workflow-maven-plugin/ # Maven plugin for workflows
├── judo-tatami-ui2client/                    # UI to client code generation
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

## Module Structure

| Module | Source | Target | Implementation | Description |
|--------|--------|--------|----------------|-------------|
| judo-tatami-esm2ui | ESM | UI | ETL + Zeta (dual) | Transform ESM to UI model |
| judo-tatami-ui-validation | UI | - | Java (WorkClass) | Validate UI models for correctness |
| judo-tatami-ui2client | UI | Client Code | Templates | Generate client code |

## ETL File Locations

```
judo-tatami-<source>2<target>/
├── src/main/epsilon/
│   └── transformations/
│       ├── <source>To<Target>.etl   # Main transformation file
│       ├── modules/                  # Domain-specific transformations
│       └── utils/                    # Utility functions (.eol)
└── src/main/java/.../zeta/           # Zeta Java transformation rules
```

## Build Commands

```bash
./mvnw clean install              # Full build
./mvnw clean test                 # Tests only
./mvnw clean install -DskipTests  # Skip tests

# Performance tests (uses -Pperformance profile)
./execute-performance-tests.sh --test external
./execute-performance-tests.sh --test all
```

## Related Projects

- **judo-zeta** (`/Users/robson/Project/judo-ng/runtime/judo-zeta`) - Zeta transformation framework
- **judo-ng/models** (`/Users/robson/Project/judo-ng/models`) - All metamodel definitions (PSM, ASM, RDBMS, etc.)
- **judo-tatami-jsl** - JSL to PSM workflow using these transformations
- **judo-community** - Parent aggregator project

## ETL ↔ Zeta Annotation Mapping

| ETL Annotation | Zeta Annotation | Description |
|----------------|-----------------|-------------|
| `@abstract` | `@Abstract` | Abstract rule (not directly executed) |
| `@lazy` | `@Lazy` | Lazy rule (executed on-demand via equivalent) |
| `@primary` | `@Primary` | Primary transformation rule |
| `@greedy` | `@Greedy` | Greedy rule (matches source type AND all subtypes) |
| `extends RuleName` | `@Extends("RuleName")` | Inherit from parent rule |
| `guard: condition` | `@Guard(method = "guardMethod")` | Guard condition |
| N/A | `@Detached` | Output NOT added to Resource.contents (caller adds to container) |
| N/A | `@Transform(type = X.class)` | Source type specification |
| N/A | `@To(type = Y.class)` | Target type specification (optional) |

## Adding New Zeta Rules

1. Add rule name constant to `*ConstraintNames.java`
2. Implement rule in appropriate `*Transformations.java` class
3. Register the rules class in transformation initialization
4. Run comparison tests to verify equivalence

## Important Notes

1. **ETL files are the source of truth** for transformation logic
2. **ZETA must produce identical output to ETL** — verified via ModelComparator in STRICT mode
3. **`@Cached` only works through `ctx.call()` or `ExtensionMethodRegistry`** — direct static calls bypass caching
4. **`@Lazy` without `@Detached`** adds elements to Resource.contents; use `@Detached` for contained elements
5. **Thread safety**: EMF ELists are not thread-safe in parallel mode — use synchronized helpers
6. **OpenSpec** is used for change management — see `openspec/AGENTS.md`
