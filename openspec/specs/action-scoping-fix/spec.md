## ADDED Requirements

### Requirement: Page actions must match ETL scoping

ZETA SHALL create exactly the same set of actions per page as ETL. No extra actions, no missing actions.

#### Scenario: No extra TabularReferenceField actions
- **WHEN** ETL does NOT create `TabularReferenceFieldButtonPreFetchAction` on a page
- **THEN** ZETA SHALL NOT create it either

#### Scenario: Missing autocomplete/filter/row actions
- **WHEN** ETL creates `TabularReferenceFieldLinkAutocompleteRangeAction`, `TabularReferenceTableFilterAction`, or `TabularReferenceTableRowViewAction` on a page
- **THEN** ZETA SHALL create them too

### Files
- `TabularReferenceFieldButtonTransformations.java`
- `TabularReferenceFieldLinkTransformations.java`
- `TabularReferenceFieldTableTransformations.java`
- Various action transformation files
