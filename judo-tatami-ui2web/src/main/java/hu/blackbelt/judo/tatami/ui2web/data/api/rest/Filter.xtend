package hu.blackbelt.judo.tatami.ui2web.data.api.rest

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
			import { «dataType.operator.typescriptType» } from '../model';
			
			export interface «actor.restFilterName(dataType)» {
				value: «IF dataType.isEnumType»«actor.restFilterName(dataType)»Value«ELSE»«dataType.typescriptType»«ENDIF»;
				operator: «dataType.operator.typescriptType»;
			}
			
			«IF dataType.isEnumType»
				export enum «actor.restFilterName(dataType)»Value {
					«FOR member: (dataType as EnumerationType).members»
						«member.name» = '«member.name»',
					«ENDFOR»
				}
			«ENDIF»
			'''
	}
	
	def write(List<String> collector) {
		super.write(actor.restFilterName(dataType), collector);
	}
}