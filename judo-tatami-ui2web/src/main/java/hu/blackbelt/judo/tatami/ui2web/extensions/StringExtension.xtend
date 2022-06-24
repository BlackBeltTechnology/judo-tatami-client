package hu.blackbelt.judo.tatami.ui2web.extensions

import hu.blackbelt.judo.tatami.ui2web.Utils
import java.util.ArrayList

class StringExtension {
	static def modelName(String fqName) {
        val splitted = fqName.split("::");

        return fqClass(splitted
                .map(s| s.toFirstUpper)
                .get(0))
    }
    
    static def fqClass(String fqName) {
        return fqName.replaceAll("#", "::")
                .replaceAll("\\.", "::")
                .replaceAll("/", "::")
                .replaceAll("_", "::")
                .split("::")
                .map(s| s.toFirstUpper)
                .join
    }
    
    static def className(String fqName) {
        if (fqName === null) {
            return null;
        }
        
        if (!fqName.contains("::")) {
        	return fqName;
        }
        
        return fqName.split("::").last
    }
    
    static def unsafeVariable(String fqName) {
		return fqName.className.toFirstLower;
	}
    
    static def variable(String fqName) {
		return reserved(fqName.className.toFirstLower);
	}
	
	static def reserved(String input) {
		if (Utils.RESERVED_WORDS.contains(input)) {
            return input + "_";
        } else {
            return input;
        }
	}
    
    static def packageName(String packageName) {
        val nameTokens = new ArrayList(packageName.split("::"));

        if (nameTokens.size > 2) {
            nameTokens.remove(0);
            nameTokens.remove(nameTokens.size - 1);

            return nameTokens
                .map(s| fqClass(s))
                .join;
        }

        return null;
    }
    
    static def openApiDataType(String fqDataTypeName){
        if (fqDataTypeName === null) {
            return null;
        }

        return fqDataTypeName.split("\\.").last;
    }
    
    static def String getCamelCaseVersion(String token) {
        return token.split("_").map[t| t.toFirstUpper].join.toFirstUpper.reserved
    }
}
