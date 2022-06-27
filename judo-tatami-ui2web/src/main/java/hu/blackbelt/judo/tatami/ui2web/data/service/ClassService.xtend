package hu.blackbelt.judo.tatami.ui2web.data.service

import static extension hu.blackbelt.judo.tatami.ui2web.extensions.ClassTypeExtension.*

import hu.blackbelt.judo.tatami.ui2web.FileWriter
import hu.blackbelt.judo.meta.ui.data.ClassType
import hu.blackbelt.judo.meta.ui.Application
import java.util.List
import java.util.HashSet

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
					refresh(target: JudoIdentifiable<«classType.className»>, queryCustomizer?: «classType.restParamName("QueryCustomizer")»): Promise<JudoStored<«classType.className»>>;
				«ENDIF»
				«IF classType.isDeletable»
					delete(target: JudoIdentifiable<«classType.className»>): Promise<void>;
				«ENDIF»
				«IF classType.isUpdatable»
					update(target: JudoIdentifiable<Partial<«classType.className»>>): Promise<JudoStored<«classType.className»>>;
				«ENDIF»
				«FOR relation: classType.relations»
					«IF relation.isRangeable»
						getRangeFor«relation.target.className»Create(target: JudoIdentifiable<«classType.className»>, queryCustomizer: «relation.target.restParamName("QueryCustomizer")»): Promise<Array<JudoStored<«relation.target.className»>>>;
						getRangeFor«relation.target.className»Update(target: JudoIdentifiable<«classType.className»>, queryCustomizer: «relation.target.restParamName("QueryCustomizer")»): Promise<Array<JudoStored<«relation.target.className»>>>;
					«ENDIF»
					«IF relation.isSetable»
						set«relation.name.toFirstUpper»(target: JudoIdentifiable<«classType.className»>, selected: «IF relation.isIsCollection»Array<«ENDIF»JudoIdentifiable<Partial<«relation.target.className»>>«IF relation.isIsCollection»>«ENDIF»): Promise<void>;
					«ENDIF»
					«IF relation.isUnsetable»
						unset«relation.target.className»(target: JudoIdentifiable<«classType.className»>): Promise<void>;
					«ENDIF»
					«IF relation.isAddable»
						add«relation.target.className»(target: JudoIdentifiable<«classType.className»>, selected: Array<JudoIdentifiable<Partial<«relation.target.className»>>>): Promise<void>;
					«ENDIF»
					«IF relation.isRemovable»
						remove«relation.target.className»(target: JudoIdentifiable<«classType.className»>, selected: Array<JudoIdentifiable<Partial<«relation.target.className»>>>): Promise<void>;
					«ENDIF»
				«ENDFOR»
				«FOR operation: classType.operations»
					«operation.name»(«IF operation.isMapped»owner: «classType.className»«ENDIF»«IF operation.input !== null»«IF operation.isMapped», «ENDIF»target: «operation.input.target.className»«ENDIF»): Promise<«IF operation.output !== null»JudoStored<«operation.output.target.className»>«ELSE»void«ENDIF»>;
					«IF operation.isInputRangeable»
						getRangeFor«operation.name.toFirstUpper»(target: «classType.className», queryCustomizer: «operation.input.target.restParamName("QueryCustomizer")»): Promise<Array<JudoStored<«operation.input.target.className»>>>
					«ENDIF»
				«ENDFOR»
			}
			'''
	}
	
	def write(List<String> collector) {
		super.write(classType.serviceClassName, collector)
	}
	
	def tokensForApiImport() {
		val tokens = new HashSet<String>()
		
		tokens.add("JudoIdentifiable")
		tokens.add("JudoStored")
		
		if (classType.isTemplateable) {
			tokens.add(classType.className)
		}
		
		if (classType.isIsMapped) {
			tokens.add(classType.restParamName("QueryCustomizer"))
		}
		
		for (rel: classType.relations) {
			tokens.add(rel.target.className)
			tokens.add(rel.target.restParamName("QueryCustomizer"))
		}
		
		for (operation: classType.operations) {
			if (operation.input !== null) {
				tokens.add(operation.input.target.className)
			}
			
			if (operation.output !== null) {
				tokens.add(operation.output.target.className)
			}
			
			if (operation.isInputRangeable) {
				tokens.add(operation.input.target.restParamName("QueryCustomizer"))
			}
		}
		
		return tokens
	}
}
