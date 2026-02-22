## MODIFIED Requirements

### Requirement: Validation workflow integration
The validation workflow SHALL support both UI model validation (post-transformation) and ESM model validation (pre-transformation). ESM validation SHALL run before the `Esm2UiWork` step. The `validateModels` parameter SHALL control both ESM and UI validation.

#### Scenario: ESM validation enabled in workflow
- **WHEN** `validateModels == true` and an ESM model is present in the transformation context
- **THEN** the workflow SHALL execute ESM validation before running `Esm2UiWork`

#### Scenario: ESM validation failure stops transformation
- **WHEN** ESM validation detects CRITICAL or HIGH severity errors
- **THEN** the workflow SHALL stop and not proceed to `Esm2UiWork`, reporting all validation errors

#### Scenario: ESM validation disabled
- **WHEN** `validateModels == false`
- **THEN** the workflow SHALL skip ESM validation (existing behavior preserved)

#### Scenario: UI validation continues to work
- **WHEN** `validateModels == true` and `Esm2UiWork` completes successfully
- **THEN** the workflow SHALL continue to execute UI validation as before
