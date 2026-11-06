# zeta-annotation-propagation Specification

## Purpose
TBD - created by archiving change fix-remaining-zeta-parity. Update Purpose after archive.
## Requirements
### Requirement: Zeta propagates ESM appliedAnnotations to UI PageContainer elements
The Zeta transformation for ESM `TransferObjectTable`, `TransferObjectView`, and `TransferObjectForm` SHALL copy `appliedAnnotations` to the corresponding UI `PageContainer` (and nested `Table` element), matching ETL behaviour in `transferObjectTable.etl`.

#### Scenario: Table with appliedAnnotations produces PageContainer with annotations
- **WHEN** an ESM entity's table has `appliedAnnotations` containing annotation "hello"
- **THEN** the UI `PageContainer` produced by Zeta has "hello" in its `annotations` collection
- **AND** the nested UI `Table` child also has "hello" in its `annotations` collection

#### Scenario: Form with appliedAnnotations produces PageContainer with annotations
- **WHEN** an ESM entity's form has `appliedAnnotations` containing annotation "hello"
- **THEN** the corresponding UI form `PageContainer` has "hello" in its `annotations`

#### Scenario: View with appliedAnnotations produces PageContainer with annotations
- **WHEN** an ESM entity's view has `appliedAnnotations` containing annotation "hello"
- **THEN** the corresponding UI view `PageContainer` has "hello" in its `annotations`

#### Scenario: Dual test annotation propagation model passes assertDualEquivalent
- **WHEN** `testBugD_annotationNotPropagatedToContainer()` runs in `Esm2UiExternalDiffTest`
- **THEN** ETL and Zeta outputs are EQUIVALENT in STRICT comparison mode

