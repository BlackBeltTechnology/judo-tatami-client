package hu.blackbelt.judo.tatami.ui2web.data.service

import static extension hu.blackbelt.judo.tatami.ui2web.extensions.ClassTypeExtension.*

import hu.blackbelt.judo.tatami.ui2web.FileWriter
import hu.blackbelt.judo.meta.ui.data.ClassType
import hu.blackbelt.judo.meta.ui.Application
import java.util.List
import java.util.ArrayList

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
			import { «tokensForApiImport.join(", ")» } from '«apiDep»';
			
			/**
			 * Service for «classType.className»
			 */
			export interface «classType.serviceClassName» {
				«IF classType.isTemplateable»
					getTemplate(): Promise<JudoStored<«classType.className»>>;
				«ENDIF»
				«IF classType.isIsMapped»
					refresh(target: JudoIdentifiable<«classType.className»>, queryCustomizer?: «classType.restParamName("QueryCustomizer")»<«classType.className»>): Promise<JudoStored<«classType.className»>>;
				«ENDIF»
				«IF classType.isDeletable»
					delete(target: JudoIdentifiable<«classType.className»>): Promise<void>;
				«ENDIF»
				«IF classType.isUpdatable»
					update(target: JudoIdentifiable<Partial<«classType.className»>>): Promise<JudoStored<«classType.className»>>;
				«ENDIF»
			}
			'''
	}
	
	def write(List<String> collector) {
		super.write(classType.serviceClassName, collector)
	}
	
	def tokensForApiImport() {
		val tokens = new ArrayList<String>()
		
		tokens.add("JudoIdentifiable")
		tokens.add("JudoStored")
		
		if (classType.isTemplateable) {
			tokens.add(classType.className)
		}
		if (classType.isIsMapped) {
			tokens.add(classType.restParamName("QueryCustomizer"))
		}
		
		return tokens
	}
}
