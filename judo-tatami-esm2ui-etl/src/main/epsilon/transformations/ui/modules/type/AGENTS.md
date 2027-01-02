# AGENTS.md — `judo-tatami-esm2ui-etl/src/main/epsilon/transformations/ui/modules/type`

Epsilon (ETL) rules that map ESM data types to `UI!ui::data::*` types. `dataType.etl` holds the abstract base rule; the other files import it. Rules use `actorType` and `equivalent(...)`, which these files do not declare.

| File | Purpose |
| --- | --- |
| `binaryType.etl` | Rule `BinaryType` (`ESM!esm::type::BinaryType`). Sets `maxFileSize`, copies `mimeTypes` through `equivalent("MimeType")`. Extends `DataType`. |
| `booleanType.etl` | Rule `BooleanType`. Sets `operator` from `equivalent("BooleanOperation")` and the id. Extends `DataType`. |
| `dataType.etl` | `@abstract` rule `DataType`. Sets `name` to `s.fqName()` and adds to `dataTypes` of `equivalent("Application")`. Sets no id; subrules set their own. |
| `dateType.etl` | Rule `DateType`. Sets `operator` to `equivalent("NumericOperation")`, the same operator as `timeType.etl` and `timestampType.etl`. Extends `DataType`. |
| `enumerationType.etl` | Rules `EnumerationType`, `EnumerationTypeMember` (adds to `members` of `s.eContainer`) and `EnumerationMemberOption` (`@lazy @greedy`, target `ui::Option`, sets `selected = false`). |
| `measuredType.etl` | Rule `MeasuredType` maps `ESM!esm::measure::MeasuredType` (not `esm::type`) to `UI!ui::data::NumericType`. Copies `precision` and `scale`. Extends `NumericType`. |
| `numericType.etl` | Rule `NumericType`. Copies `precision` and `scale`, sets `operator` to `NumericOperation`. Extends `DataType`. |
| `passwordType.etl` | Rule `PasswordType`. Sets `operator` to `StringOperation`. Extends `DataType`. |
| `stringType.etl` | Rule `StringType`. Copies `regExp` and `maxLength`, sets `operator` to `StringOperation`. Extends `DataType`. |
| `timeType.etl` | Rule `TimeType`. Sets `operator` to `NumericOperation`. Extends `DataType`. |
| `timestampType.etl` | Rule `TimestampType`. Sets `operator` to `NumericOperation`. Extends `DataType`. |
