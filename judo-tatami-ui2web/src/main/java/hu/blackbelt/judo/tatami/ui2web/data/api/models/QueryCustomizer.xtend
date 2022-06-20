package hu.blackbelt.judo.tatami.ui2web.data.api.models

import static extension hu.blackbelt.judo.tatami.ui2web.extensions.StringExtension.*
import static extension hu.blackbelt.judo.tatami.ui2web.extensions.ClassTypeExtension.*

import hu.blackbelt.judo.tatami.ui2web.FileWriter
import hu.blackbelt.judo.meta.ui.data.ClassType
import hu.blackbelt.judo.meta.ui.Application
import hu.blackbelt.judo.meta.ui.data.AttributeType
import java.util.ArrayList
import java.util.List

class QueryCustomizer extends FileWriter {
	ClassType classType
	Application app
	
	new (String path, String filenamePattern, ClassType classType, Application app) {
		super(path, filenamePattern)
		
		this.classType = classType
		this.app = app

		setContents()
	}
	
	private def setContents () {
		this.contents = 
			'''
			import { «classType.restParamName("Seek")» } from './«classType.restParamName("Seek")»';
			«IF classType.isClassForOrderableRelation»
			import { «classType.restParamName("OrderingType")» } from './«classType.restParamName("OrderingType")»';
			«ENDIF»
			«FOR token: getImportTokens(app.actor, classType)»
				import { «token» } from './«token»';
			«ENDFOR»
			
			export interface «classType.restParamName("QueryCustomizer")»<T> {
				mask: string;
				seek: «classType.restParamName("Seek")»<T>;
				«IF classType.isClassForOrderableRelation»
					orderBy: Array<«classType.restParamName("OrderingType")»>;
				«ENDIF»
				«FOR attribute: classType.attributes»
					«IF attribute.isIsFilterable»
						«variable(attribute.name)»: Array<«app.actor.restFilterName(attribute.dataType)»>;
					«ENDIF»
				«ENDFOR»
			}
			'''
	}
	
	def write(List<String> collector) {
		super.write(classType.restParamName("QueryCustomizer"), collector)
	}
	
	private static def getImportTokens(ClassType actor, ClassType classType) {
		val tokens = new ArrayList<String>()
		
		for(AttributeType attr: classType.attributes) {
			val token = actor.restFilterName(attr.dataType)
			
			if (attr.isIsFilterable && !tokens.contains(token)) {
				tokens.add(token)
			}
		}
		
		return tokens
	}
}
