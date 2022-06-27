package hu.blackbelt.judo.tatami.ui2web.data.service

import static extension hu.blackbelt.judo.tatami.ui2web.extensions.RelationTypeExtension.*
import static extension hu.blackbelt.judo.tatami.ui2web.extensions.ClassTypeExtension.*

import hu.blackbelt.judo.tatami.ui2web.FileWriter
import hu.blackbelt.judo.meta.ui.Application
import java.util.List
import hu.blackbelt.judo.meta.ui.data.RelationType
import hu.blackbelt.judo.meta.ui.data.ClassType
import java.util.HashSet

class RelationService extends FileWriter {
	RelationType relation
	
	new (String path, String filenamePattern, Application app, String apiDep, RelationType relation) {
		super(path, filenamePattern)
		
		this.relation = relation

		setContents(app, apiDep, relation)
	}
	
	private def setContents (Application app, String apiDep, RelationType relation) {
		val owner = relation.owner as ClassType
		val target = relation.target as ClassType

		this.contents = 
			'''
			import { «tokensForApiImport.join(", ")» } from '«apiDep»';
			
			/**
			 * Service for «(relation.owner as ClassType).className».«relation.name»
			 */
			export interface «relation.serviceRelationName» {
				«IF relation.isListable»
					«IF relation.isIsCollection»
						list(owner: JudoIdentifiable<«owner.className»>, queryCustomizer: «relation.target.restParamName("QueryCustomizer")»): Promise<Array<JudoStored<«target.className»>>>;
					«ELSE»
						get(owner: JudoIdentifiable<«owner.className»>, mask?: string): Promise<JudoStored<«target.className»>>;
					«ENDIF»
				«ENDIF»
				«IF relation.isCreatable»
					create(owner: JudoIdentifiable<«owner.className»>, target: «target.className»): Promise<JudoStored<«target.className»>>;
				«ENDIF»
				«IF relation.isDeletable»
					delete(owner: JudoIdentifiable<«owner.className»>, target: JudoIdentifiable<«target.className»>): Promise<void>;
				«ENDIF»
				«IF relation.isUpdatable»
					update(owner: JudoIdentifiable<«owner.className»>, target: JudoIdentifiable<Partial<«target.className»>>): Promise<JudoStored<«target.className»>>;
				«ENDIF»
				«FOR targetRelation: relation.target.relations»
					«IF targetRelation.isRangeable»
						getRangeFor«targetRelation.name.toFirstUpper»Create(target: JudoIdentifiable<«relation.target.className»>, queryCustomizer: «targetRelation.target.restParamName("QueryCustomizer")»): Promise<Array<JudoStored<«targetRelation.target.className»>>>;
						getRangeFor«targetRelation.name.toFirstUpper»Update(target: JudoIdentifiable<«relation.target.className»>, queryCustomizer: «targetRelation.target.restParamName("QueryCustomizer")»): Promise<Array<JudoStored<«targetRelation.target.className»>>>;
					«ENDIF»
					«IF targetRelation.isSetable»
						set«targetRelation.name.toFirstUpper»(owner: JudoIdentifiable<«(relation.owner as ClassType).className»>, target: JudoIdentifiable<«relation.target.className»>, selected: «IF targetRelation.isIsCollection»Array<«ENDIF»JudoIdentifiable<«targetRelation.target.className»>«IF targetRelation.isIsCollection»>«ENDIF»): Promise<void>;
					«ENDIF»
					«IF targetRelation.isUnsetable»
						unset«targetRelation.name.toFirstUpper»(owner: JudoIdentifiable<«(relation.owner as ClassType).className»>, target: JudoIdentifiable<«relation.target.className»>): Promise<void>;
					«ENDIF»
					«IF targetRelation.isAddable»
						add«relation.name.toFirstUpper»«targetRelation.name.toFirstUpper»(owner: JudoIdentifiable<«(relation.owner as ClassType).className»>, target: JudoIdentifiable<«relation.target.className»>, selected: Array<JudoIdentifiable<«targetRelation.target.className»>>): Promise<void>;
					«ENDIF»
					«IF targetRelation.isRemovable»
						remove«relation.name.toFirstUpper»«targetRelation.name.toFirstUpper»(owner: JudoIdentifiable<«(relation.owner as ClassType).className»>, target: JudoIdentifiable<«relation.target.className»>, selected: Array<JudoIdentifiable<«targetRelation.target.className»>>): Promise<void>;
					«ENDIF»
					«FOR operation: relation.target.operations»
						«IF operation.isInputRangeable»
							getRangeFor«operation.name.toFirstUpper»(target: JudoIdentifiable<«relation.target.className»>, queryCustomizer: «operation.input.target.restParamName("QueryCustomizer")»): Promise<Array<JudoStored<«operation.input.target.className»>>>
						«ENDIF»
					«ENDFOR»
				«ENDFOR»
			}
			'''
	}
	
	def write(List<String> collector) {
		super.write(relation.serviceRelationName, collector)
	}
	
	def tokensForApiImport() {
		val tokens = new HashSet<String>()
		
		tokens.add((relation.owner as ClassType).className)
		tokens.add(relation.target.restParamName("QueryCustomizer"))
		tokens.add(relation.target.className)
		tokens.add("JudoIdentifiable")
		tokens.add("JudoStored")
		
		for (targetRelation: relation.target.relations) {
			tokens.add(targetRelation.target.restParamName("QueryCustomizer"))
			tokens.add(targetRelation.target.className)
		}
		
		for (operation: relation.target.operations) {
			if (operation.isInputRangeable) {
				tokens.add(operation.input.target.restParamName("QueryCustomizer"))
				tokens.add(operation.input.target.className)				
			}
		}
		
		return tokens
	}
}
