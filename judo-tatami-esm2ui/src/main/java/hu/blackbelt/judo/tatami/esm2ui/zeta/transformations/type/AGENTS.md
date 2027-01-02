# AGENTS.md — `judo-tatami-esm2ui/src/main/java/hu/blackbelt/judo/tatami/esm2ui/zeta/transformations/type`

Zeta transformation rules for ESM data types (string, numeric, date, enumeration, measured and others) to UI data types and options.

| File | Purpose |
| --- | --- |
| `TypeTransformations.java` | Abstract rule `abstractDataType` plus one typed rule per ESM data type (`stringType`, `numericType`, `dateType`, `enumerationType`, `measuredType` and others), each with a `*Guard` method. `dateType`, `timeType` and `timestampType` set the numeric operator, as their ETL comment says. `enumerationTypeMember` and `enumerationMemberOption` read `actorType` without using it. |
