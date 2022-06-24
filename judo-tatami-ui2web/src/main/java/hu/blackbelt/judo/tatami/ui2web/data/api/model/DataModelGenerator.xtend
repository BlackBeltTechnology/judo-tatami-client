package hu.blackbelt.judo.tatami.ui2web.data.api.model

import static extension hu.blackbelt.judo.tatami.ui2web.extensions.StringExtension.*
import static extension hu.blackbelt.judo.tatami.ui2web.extensions.DataTypeExtension.*
import static extension hu.blackbelt.judo.tatami.ui2web.extensions.ClassTypeExtension.*
import static extension hu.blackbelt.judo.tatami.ui2web.extensions.EnumerationTypeExtension.*

import hu.blackbelt.judo.tatami.ui2web.FileWriter
import hu.blackbelt.judo.meta.ui.data.ClassType
import hu.blackbelt.judo.meta.ui.Application
import java.util.List
import java.util.ArrayList
import hu.blackbelt.judo.meta.ui.data.RelationType
import hu.blackbelt.judo.meta.ui.data.AttributeType
import hu.blackbelt.judo.meta.ui.data.EnumerationType

class DataModelGenerator extends FileWriter {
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
			«FOR token: getImportTokens(app.actor, classType)»
				import { «token» } from './«token»';
			«ENDFOR»
			
			export interface «classType.restParamName(null)» {
				«FOR attribute: classType.attributes»
					«unsafeVariable(attribute.name)»«attribute.isRequired ? "" : "?"»: «attribute.dataType.typescriptType»;
				«ENDFOR»
				«FOR relation: classType.relations»
					«unsafeVariable(relation.name)»«relation.isOptional ? "?" : ""»: «getRelationType(relation)»;
				«ENDFOR»
			}
			
			«IF !classType.attributes.isEmpty»
				export type «classType.restParamName(null)»Attributes = '«classType.attributes.map[a|unsafeVariable(a.name)].join("' | '")»';
			«ENDIF»
			
			«IF !classType.relations.isEmpty»
				export type «classType.restParamName(null)»Relations = '«classType.relations.map[r|unsafeVariable(r.name)].join("' | '")»';
			«ENDIF»
			'''
	}
	
	def write(List<String> collector) {
		super.write(classType.restParamName(null), collector)
	}
	
	private static def getImportTokens(ClassType actor, ClassType classType) {
		val tokens = new ArrayList<String>()
		
		for (AttributeType attr: classType.attributes) {
			if (attr.dataType instanceof EnumerationType) {
				val token = (attr.dataType as EnumerationType).restParamName

				if (!tokens.contains(token)) {
					tokens.add(token)
				}
			}
		}
		
		for (RelationType rel: classType.relations) {
			val token = rel.target.restParamName(null)
			
			if (!tokens.contains(token)) {
				tokens.add(token)
			}
		}
		
		return tokens
	}
	
	private static def getRelationType(RelationType relation) {
		val typeName = relation.target.restParamName(null)

		return relation.isCollection ? "Array<" + typeName + ">" : typeName
	}
}
