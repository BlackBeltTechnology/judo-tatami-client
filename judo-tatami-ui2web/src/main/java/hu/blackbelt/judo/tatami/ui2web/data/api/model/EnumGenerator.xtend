package hu.blackbelt.judo.tatami.ui2web.data.api.model

import static extension hu.blackbelt.judo.tatami.ui2web.extensions.EnumerationTypeExtension.*

import hu.blackbelt.judo.tatami.ui2web.FileWriter
import hu.blackbelt.judo.meta.ui.data.EnumerationType
import java.util.List

class EnumGenerator extends FileWriter {
	EnumerationType enumerationType
	
	new (String path, String filenamePattern, EnumerationType enumerationType) {
		super(path, filenamePattern)
		
		this.enumerationType = enumerationType

		setContents()
	}
	
	private def setContents () {
		this.contents = 
			'''
			export enum «enumerationType.restParamName» {
				«FOR member: enumerationType.members»
					«member.name» = '«member.name»',
				«ENDFOR»
			}
			'''
	}
	
	def write(List<String> collector) {
		super.write(enumerationType.restParamName, collector)
	}	
}
