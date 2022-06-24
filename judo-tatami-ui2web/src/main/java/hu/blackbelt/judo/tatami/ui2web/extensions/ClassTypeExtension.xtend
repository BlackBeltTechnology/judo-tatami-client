package hu.blackbelt.judo.tatami.ui2web.extensions

import static extension hu.blackbelt.judo.tatami.ui2web.extensions.StringExtension.*

import hu.blackbelt.judo.meta.ui.data.ClassType
import hu.blackbelt.judo.meta.ui.data.StringType
import hu.blackbelt.judo.meta.ui.data.NumericType
import hu.blackbelt.judo.meta.ui.data.TimestampType
import hu.blackbelt.judo.meta.ui.data.TimeType
import hu.blackbelt.judo.meta.ui.data.DataType
import java.util.stream.Collectors

class ClassTypeExtension {
	static def isClassForOrderableRelation(ClassType classType) {
		return classType.isIsMapped() && classType
                    .getAttributes().stream()
                    .anyMatch[a| !a.getIsMemberTypeTransient() && (
                    	a.getDataType() instanceof StringType ||
                        a.getDataType() instanceof NumericType ||
                        a.getDataType() instanceof DataType ||
                        a.getDataType() instanceof TimestampType ||
                        a.getDataType() instanceof TimeType
                    )]
	}
	
	static def restParamName(ClassType classType, String filler) {
        val safeFiller = filler === null ? "" : filler;
        val packName = packageName(classType.getName());
        return (packName === null ? "" : packName) + className(classType.getName()) + safeFiller;
    }
    
    static def String restFilterName(ClassType actor, DataType dataType) {
        return "FilterBy" + openApiDataType(dataType.getName());
    }
    
    static def getClassName(ClassType type) {
    	return type.getPackageNameTokens().stream()
					.map[t| t.camelCaseVersion]
					.collect(Collectors.joining())
                	.concat(type.simpleName.camelCaseVersion);
    }
    
    static def serviceClassName(ClassType type) {
        return getClassName(type).concat("Service");
    }
}
