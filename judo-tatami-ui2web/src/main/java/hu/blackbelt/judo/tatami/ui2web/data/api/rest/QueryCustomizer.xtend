package hu.blackbelt.judo.tatami.ui2web.data.api.rest

import static extension hu.blackbelt.judo.tatami.ui2web.extensions.StringExtension.*
import static extension hu.blackbelt.judo.tatami.ui2web.extensions.ClassTypeExtension.*

import hu.blackbelt.judo.tatami.ui2web.FileWriter
import hu.blackbelt.judo.meta.ui.data.ClassType
import hu.blackbelt.judo.meta.ui.Application
import hu.blackbelt.judo.meta.ui.data.AttributeType
import java.util.List
import java.util.HashSet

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
			import { Seek } from './Seek';
			import { JudoIdentifiable } from './JudoIdentifiable';
			import { «classType.className» } from '../model/«classType.className»';
			«IF classType.isClassForOrderableRelation»
			import { «classType.restParamName("OrderingType")» } from './«classType.restParamName("OrderingType")»';
			«ENDIF»
			«FOR token: getImportTokens(app.actor, classType)»
				import { «token» } from './«token»';
			«ENDFOR»
			
			export interface «classType.restParamName("QueryCustomizer")» {
				_mask?: string;
				_seek?: Seek<JudoIdentifiable<Partial<«classType.className»>>>;
				«IF classType.isClassForOrderableRelation»
					_orderBy?: Array<«classType.restParamName("OrderingType")»>;
				«ENDIF»
				«FOR attribute: classType.attributes»
					«IF attribute.isIsFilterable»
						«unsafeVariable(attribute.name)»?: Array<«app.actor.restFilterName(attribute.dataType)»>;
					«ENDIF»
				«ENDFOR»
			}
			'''
	}
	
	def write(List<String> collector) {
		super.write(classType.restParamName("QueryCustomizer"), collector)
	}
	
	private static def getImportTokens(ClassType actor, ClassType classType) {
		val tokens = new HashSet<String>()
		
		for(AttributeType attr: classType.attributes) {
			val token = actor.restFilterName(attr.dataType)
			
			if (attr.isIsFilterable && !tokens.contains(token)) {
				tokens.add(token)
			}
		}
		
		return tokens
	}
}
