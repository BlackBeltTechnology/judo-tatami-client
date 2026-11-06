# Non-Bulk TableOperation Button Icon Parity

## Overview

Ensures ETL/Zeta parity for non-bulk TableOperation button icons: when an OperationForm has no `iconName`, the produced Button's `icon` SHALL be `null` in both ETL and Zeta outputs.

## Requirements

### Requirement: Non-bulk TableOperation button has null icon when OperationForm has no iconName

When a non-bulk `TableOperation`'s `OperationForm` has no `iconName` defined, the Zeta transformation SHALL produce a `Button` with `icon = null`, matching ETL output exactly.

#### Scenario: Button icon is null when no iconName in TransferObjectTable
- **WHEN** a non-bulk `TableOperation` in a `TransferObjectTable` has an `OperationForm` with no `iconName` set
- **THEN** the produced `Button.icon` SHALL be `null` in Zeta output
- **THEN** the produced `Button.icon` SHALL match ETL output (null)

#### Scenario: Button icon is null when no iconName in TabularReferenceField
- **WHEN** a non-bulk `TableOperation` in a `TabularReferenceField` table has an `OperationForm` with no `iconName` set
- **THEN** the produced `Button.icon` SHALL be `null` in Zeta output
- **THEN** the produced `Button.icon` SHALL match ETL output (null)

#### Scenario: Button icon is set when iconName is present
- **WHEN** a non-bulk `TableOperation`'s `OperationForm` has a non-empty `iconName` set
- **THEN** the produced `Button.icon` SHALL be a non-null `Icon` element with the matching `iconName`

#### Scenario: Dual test passes after fix
- **WHEN** `testProb04_orphanNonBulkCallActionDefinition` dual test runs without `@Disabled`
- **THEN** `assertDualEquivalent` SHALL pass with zero structural and XMI ID differences

## Implementation Notes

Root cause: `equivalentDiscriminated()` has a fallback to `equivalent(source, targetType)` when the named rule's guard fails, picking up other `OperationForm → Icon` rules. Fixed by adding an explicit `hasIcon` guard at the call sites in `TransferObjectTableTransformations` and `TabularReferenceFieldTableTransformations`.
