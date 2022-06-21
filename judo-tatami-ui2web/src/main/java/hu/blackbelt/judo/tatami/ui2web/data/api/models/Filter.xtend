package hu.blackbelt.judo.tatami.ui2web.data.api.models

import static extension hu.blackbelt.judo.tatami.ui2web.extensions.ClassTypeExtension.*
import static extension hu.blackbelt.judo.tatami.ui2web.extensions.DataTypeExtension.*

import hu.blackbelt.judo.tatami.ui2web.FileWriter
import hu.blackbelt.judo.meta.ui.data.DataType
import hu.blackbelt.judo.meta.ui.data.ClassType
import hu.blackbelt.judo.meta.ui.data.EnumerationType
import java.util.List

class Filter extends FileWriter {
	DataType dataType
	ClassType actor
	
	new (String path, String filenamePattern, ClassType actor, DataType dataType) {
		super(path, filenamePattern)
		
		this.dataType = dataType
		this.actor = actor

		setContents()
	}
	
	private def setContents () {
		this.contents = 
			'''
			export interface «actor.restFilterName(dataType)» {
				value: «IF dataType.isEnumType»«actor.restFilterName(dataType)»Value«ELSE»«dataType.typescriptType»«ENDIF»;
				operator: «actor.restFilterName(dataType)»Operator
			}
			
			«IF dataType.isEnumType»
				export enum «actor.restFilterName(dataType)»Value {
					«FOR member: (dataType as EnumerationType).members»
						«member.name» = '«member.name»',
					«ENDFOR»
				}
			«ENDIF»
			
			export enum «actor.restFilterName(dataType)»Operator {
				«FOR member: dataType.operator.members»
					«member.name» = '«member.name»',
				«ENDFOR»
			}
			'''
	}
	
	def write(List<String> collector) {
		super.write(actor.restFilterName(dataType), collector);
	}
	
	private static def isEnumType(DataType type) {
		return type instanceof EnumerationType;
	}
}