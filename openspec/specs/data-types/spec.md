# Data Type Mapping

## Overview

Transforms ESM primitive types into corresponding UI data types. Each ESM type has a dedicated ETL file producing a specific UI type.

## Type Mappings

| ESM Type | UI Type | ETL File | Properties Preserved |
|----------|---------|----------|---------------------|
| `BinaryType` | `BinaryType` | `binaryType.etl` | maxFileSize, mimeTypes |
| `BooleanType` | `BooleanType` | `booleanType.etl` | -- |
| `DateType` | `DateType` | `dateType.etl` | -- |
| `EnumerationType` | `EnumerationType` | `enumerationType.etl` | enum members |
| `MeasuredType` | `MeasuredType` | `measuredType.etl` | unit, measure |
| `NumericType` | `NumericType` | `numericType.etl` | precision, scale |
| `PasswordType` | `PasswordType` | `passwordType.etl` | -- |
| `StringType` | `StringType` | `stringType.etl` | maxLength, regExp |
| `TimestampType` | `TimestampType` | `timestampType.etl` | -- |
| `TimeType` | `TimeType` | `timeType.etl` | -- |

## Abstract Base

**ETL:** `modules/type/dataType.etl`
**Rule:** `DataType` (@abstract) -- base for all type transformations

## Behavior

- Data types are shared per Application (de-duplicated)
- Each actor gets its own set of DataType instances
- MimeTypes are mapped as separate entities from namespace
- Annotations on ESM types are propagated to UI types

## Helper Operations

**EOL:** `operations/esm/type/primitive.eol`
- `ESM!Primitive.fqName()` -- fully qualified primitive type name (@cached)

## Key Files

| File | Purpose |
|------|---------|
| `modules/type/dataType.etl` | Abstract base rule |
| `modules/type/*.etl` (11 files) | Per-type transformation |
| `modules/namespace/mimeType.etl` | MimeType mapping |
| `operations/esm/type/primitive.eol` | Type helpers |

## Tests

- `Esm2UiDataTest.testCreateTypes()` -- validates all type transformations
- Checks String maxLength/regExp, Numeric precision/scale, Binary maxFileSize/MimeTypes
