package hu.blackbelt.judo.tatami.ui2web.data.api.rest

import static extension hu.blackbelt.judo.tatami.ui2web.extensions.StringExtension.*
import static extension hu.blackbelt.judo.tatami.ui2web.extensions.ClassTypeExtension.*

import hu.blackbelt.judo.tatami.ui2web.FileWriter
import hu.blackbelt.judo.meta.ui.data.ClassType
import java.util.List

class OrderingType extends FileWriter {
	ClassType classType
	
	new (String path, String filenamePattern, ClassType classType) {
		super(path, filenamePattern)
		
		this.classType = classType

		setContents()
	}
	
	private def setContents () {
		this.contents = 
			'''
			export interface «classType.restParamName("OrderingType")» {
				attribute: '«classType.attributes.map[a|unsafeVariable(a.name)].join("' | '")»';
				descending?: boolean;
			}
			'''
	}
	
	def write(List<String> collector) {
		super.write(classType.restParamName("OrderingType"), collector)
	}
}
