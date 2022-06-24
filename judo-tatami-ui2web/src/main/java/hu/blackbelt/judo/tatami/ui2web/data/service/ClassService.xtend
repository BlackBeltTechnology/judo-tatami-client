package hu.blackbelt.judo.tatami.ui2web.data.service

import static extension hu.blackbelt.judo.tatami.ui2web.extensions.ClassTypeExtension.*

import hu.blackbelt.judo.tatami.ui2web.FileWriter
import hu.blackbelt.judo.meta.ui.data.ClassType
import hu.blackbelt.judo.meta.ui.Application
import java.util.List

class ClassService extends FileWriter {
	ClassType classType
	
	new (String path, String filenamePattern, Application app, String apiDep, ClassType classType) {
		super(path, filenamePattern)
		
		this.classType = classType

		setContents(app, apiDep, classType)
	}
	
	private def setContents (Application app, String apiDep, ClassType classType) {
		this.contents = 
			'''
			export interface «classType.serviceClassName» {
				
			}
			'''
	}
	
	def write(List<String> collector) {
		super.write(classType.serviceClassName, collector)
	}
}
