## ADDED Requirements

### Requirement: DataType.operator must reference the correct operation EnumerationType

Each DataType rule in `TypeTransformations.java` SHALL set the `operator` reference to the corresponding operation EnumerationType created by `DataTypeOperationTransformations.java`.

#### Scenario: NumericType operator
- **WHEN** ZETA transforms a NumericType
- **THEN** `target.operator` SHALL reference `actorType.equivalent("NumericOperation")`

#### Scenario: StringType operator
- **WHEN** ZETA transforms a StringType
- **THEN** `target.operator` SHALL reference `actorType.equivalent("StringOperation")`

#### Scenario: BooleanType operator
- **WHEN** ZETA transforms a BooleanType
- **THEN** `target.operator` SHALL reference `actorType.equivalent("BooleanOperation")`

#### Scenario: PasswordType operator
- **WHEN** ZETA transforms a PasswordType
- **THEN** `target.operator` SHALL reference `actorType.equivalent("StringOperation")`

#### Scenario: DateType, TimeType, TimestampType, MeasuredType operator
- **WHEN** ZETA transforms a DateType, TimeType, TimestampType, or MeasuredType
- **THEN** `target.operator` SHALL reference `actorType.equivalent("NumericOperation")`

#### Scenario: EnumerationType operator
- **WHEN** ZETA transforms an EnumerationType
- **THEN** `target.operator` SHALL reference `actorType.equivalent("EnumerationOperation")`

### Files
- `TypeTransformations.java` — 9 rules need one-liner additions
