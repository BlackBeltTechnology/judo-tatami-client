package hu.blackbelt.judo.tatami.ui2web.data.service

import static extension hu.blackbelt.judo.tatami.ui2web.extensions.RelationTypeExtension.*
import static extension hu.blackbelt.judo.tatami.ui2web.extensions.ClassTypeExtension.*

import hu.blackbelt.judo.tatami.ui2web.FileWriter
import hu.blackbelt.judo.meta.ui.Application
import java.util.List
import hu.blackbelt.judo.meta.ui.data.RelationType
import hu.blackbelt.judo.meta.ui.data.ClassType
import java.util.ArrayList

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
						list(owner: JudoIdentifiable<«owner.className»>, queryCustomizer: «relation.target.restParamName("QueryCustomizer")»<«target.className»>): Promise<Array<JudoStored<«target.className»>>>;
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
			}
			'''
	}
	
	def write(List<String> collector) {
		super.write(relation.serviceRelationName, collector)
	}
	
	def tokensForApiImport() {
		val tokens = new ArrayList<String>()
		
		tokens.add((relation.owner as ClassType).className)
		tokens.add(relation.target.restParamName("QueryCustomizer"))
		tokens.add(relation.target.className)
		tokens.add("JudoIdentifiable")
		tokens.add("JudoStored")
		
		return tokens
	}
}
