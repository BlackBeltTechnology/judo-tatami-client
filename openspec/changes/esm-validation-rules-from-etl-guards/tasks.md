## 1. ETL/EOL Audit and Report

- [ ] 1.1 Generate comprehensive ETL guard analysis report covering all ~40 ETL rule files — for each rule: name, type (@greedy/@lazy/@abstract), source→target types, guard condition, and identified precondition gaps
- [ ] 1.2 Generate comprehensive EOL operation analysis report covering all ~30 EOL files — for each operation: signature, null assumptions, chained navigation risks, and missing validations
- [ ] 1.3 Cross-reference ETL and EOL findings to identify shared vulnerability patterns (e.g., `getMember()` chain used across multiple files without null guard)
- [ ] 1.4 Compile vulnerability matrix table: ETL/EOL file, rule/operation name, guard status, gap description, severity (CRITICAL/HIGH/MEDIUM/LOW)

## 2. Validation Rules Catalog

- [ ] 2.1 Catalog CRITICAL-severity validation rules: Access.target, RelationFeature.target, RelationFeature.binding (mapped), TransferObjectType table/form/view consistency, container hierarchy acyclicity
- [ ] 2.2 Catalog HIGH-severity validation rules: DataField.dataFeature chain, Operation parameter targets, TabularReferenceField.relationFeature chain, MenuItemOperation properties, OperationForm reference chain, AccessMenuItem.access, OperationForm parameter page consistency
- [ ] 2.3 Catalog MEDIUM-severity validation rules: DataColumn/RelationColumn member resolution, enabledBy/hiddenBy/requiredBy container chains, RelationFeature target UI spec existence
- [ ] 2.4 Catalog LOW-severity validation rules: enum property validity, Authentication realm, defensive warnings

## 3. Report Document

- [ ] 3.1 Write final report document organized by ESM metamodel domain (Access, RelationFeature, TransferObjectType, Operation, UI specs, Container hierarchy)
- [ ] 3.2 Include recommended EVL constraint pseudocode for each validation rule showing the constraint name, context type, check expression, and error message
- [ ] 3.3 Include implementation priority matrix: quick-win rules (simple null checks) vs. complex rules (chain validation, cycle detection)
- [ ] 3.4 Add section on recommended ETL guard improvements as secondary defense-in-depth layer

## 4. Validation Infrastructure Recommendations

- [ ] 4.1 Document recommendation to re-enable ESM validation in `Esm2UiWork.java` (uncomment lines 82-87)
- [ ] 4.2 Document recommendation to add ESM validation step to `WorkflowHelper` pipeline before `Esm2UiWork`
- [ ] 4.3 Document recommendation for `judo-meta-esm` team: which EVL files to create and where to place them
