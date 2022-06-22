package hu.blackbelt.judo.tatami.ui2web.data.api.rest

import static extension hu.blackbelt.judo.tatami.ui2web.extensions.ClassTypeExtension.*
import static extension hu.blackbelt.judo.tatami.ui2web.extensions.DataTypeExtension.*
import static extension hu.blackbelt.judo.tatami.ui2web.extensions.EnumerationTypeExtension.*

import hu.blackbelt.judo.tatami.ui2web.FileWriter
import hu.blackbelt.judo.meta.ui.data.DataType
import hu.blackbelt.judo.meta.ui.data.ClassType
import java.util.List
import java.util.ArrayList
import hu.blackbelt.judo.meta.ui.data.EnumerationType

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
			import { «dataType.modelImports.join(", ")» } from '../model';
			
			export interface «actor.restFilterName(dataType)» {
				value: «IF dataType.isEnumType»«(dataType as EnumerationType).restParamName»«ELSE»«dataType.typescriptType»«ENDIF»;
				operator: «dataType.operator.typescriptType»;
			}
			'''
	}
	
	def write(List<String> collector) {
		super.write(actor.restFilterName(dataType), collector);
	}
	
	private static def modelImports(DataType dataType) {
		val tokens = new ArrayList<String>
		
		tokens.add(dataType.operator.typescriptType)
		
		if (dataType.isEnumType) {
			tokens.add((dataType as EnumerationType).restParamName)
		}
		
		return tokens
	}
}