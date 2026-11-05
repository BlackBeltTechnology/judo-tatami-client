# zeta-class-type-filtering Specification

## Purpose
TBD - created by archiving change fix-remaining-zeta-parity. Update Purpose after archive.
## Requirements
### Requirement: Zeta ClassType rule filters out unreachable TransferObjectTypes
The Zeta `ClassType` transformation rule SHALL only add a `ClassType` to `Application.dataElements` for `TransferObjectType` instances that are reachable from the actor (i.e., `isGenerated()` returns true), matching ETL's actor-scoped equivalence behaviour.

#### Scenario: Unreachable TransferObjectType is excluded from Application dataElements
- **WHEN** a model contains a `TransferObjectType` T2 that is not directly accessible from the actor (used only as a supertype or intermediate type)
- **THEN** the Zeta transformation does NOT add a `ClassType` for T2 to `Application.dataElements`

#### Scenario: Reachable TransferObjectTypes are included
- **WHEN** a model contains `TransferObjectType` T1 and T3 both accessible from the actor
- **THEN** `ClassType` entries for T1 and T3 ARE present in `Application.dataElements`

#### Scenario: Dual test ClassType filtering model passes assertDualEquivalent
- **WHEN** `testBugC_unreachableClassTypeEmitted()` runs in `Esm2UiExternalDiffTest`
- **THEN** ETL and Zeta outputs are EQUIVALENT in STRICT comparison mode

