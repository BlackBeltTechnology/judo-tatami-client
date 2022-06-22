package hu.blackbelt.judo.tatami.ui2web.extensions

import static extension hu.blackbelt.judo.tatami.ui2web.extensions.EnumerationTypeExtension.*

import hu.blackbelt.judo.meta.ui.data.DataType
import hu.blackbelt.judo.meta.ui.data.NumericType
import hu.blackbelt.judo.meta.ui.data.BooleanType
import hu.blackbelt.judo.meta.ui.data.TimeType
import hu.blackbelt.judo.meta.ui.data.DateType
import hu.blackbelt.judo.meta.ui.data.TimestampType
import hu.blackbelt.judo.meta.ui.data.StringType
import hu.blackbelt.judo.meta.ui.data.EnumerationType

class DataTypeExtension {
	static def typescriptType(DataType dataType) {
		if (dataType instanceof EnumerationType) {
            return (dataType as EnumerationType).restParamName;
        } else if (dataType instanceof NumericType) {
            return "number";
        } else if (dataType instanceof BooleanType) {
            return "boolean";
        } else if (dataType instanceof TimeType) {
            return "string";
        } else if (dataType instanceof DateType) {
            return "Date";
        } else if (dataType instanceof TimestampType) {
            return "Date";
        } else if (dataType instanceof StringType) {
            return "string";
        } else {
            return "any";
        }
	}
	
	static def isEnumType(DataType type) {
		return type instanceof EnumerationType;
	}
}
