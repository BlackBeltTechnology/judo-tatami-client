package hu.blackbelt.judo.tatami.ui2web.data.api.models

import hu.blackbelt.judo.tatami.ui2web.FileWriter
import hu.blackbelt.judo.meta.ui.data.ClassType
import static extension hu.blackbelt.judo.tatami.ui2web.extensions.ClassTypeExtension.*
import java.util.List

class Seek extends FileWriter {
	ClassType classType
	
	new (String path, String filenamePattern, ClassType classType) {
		super(path, filenamePattern)
		
		this.classType = classType

		setContents()
	}
	
	private def setContents () {
		this.contents = 
			'''
			export interface «classType.restParamName("Seek")»<T> {
				lastItem?: T;
				limit: number;
				reverse: boolean;
			}
			'''
	}
	
	def write(List<String> collector) {
		super.write(classType.restParamName("Seek"), collector)
	}
}
