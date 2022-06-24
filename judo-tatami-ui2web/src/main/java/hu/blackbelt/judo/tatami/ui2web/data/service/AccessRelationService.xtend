package hu.blackbelt.judo.tatami.ui2web.data.service

import static extension hu.blackbelt.judo.tatami.ui2web.extensions.RelationTypeExtension.*
import static extension hu.blackbelt.judo.tatami.ui2web.extensions.ClassTypeExtension.*

import hu.blackbelt.judo.tatami.ui2web.FileWriter
import hu.blackbelt.judo.meta.ui.data.RelationType
import hu.blackbelt.judo.meta.ui.Application
import java.util.List
import hu.blackbelt.judo.meta.ui.data.ClassType
import java.util.ArrayList

class AccessRelationService extends FileWriter {
	RelationType relation
	
	new (String path, String filenamePattern, Application app, String apiDep, RelationType relation) {
		super(path, filenamePattern)
		
		this.relation = relation

		setContents(app, apiDep, relation)
	}
	
	private def setContents (Application app, String apiDep, RelationType relation) {
		val target = relation.target

		this.contents = 
			'''
			import { «tokensForApiImport.join(", ")» } from '«apiDep»';
			
			/**
			 * Access Service for «(relation.owner as ClassType).className».«relation.name»
			 */
			export interface «relation.serviceRelationName» {
				«IF relation.isListable»
					«IF relation.isIsCollection»
						list(queryCustomizer: «target.restParamName("QueryCustomizer")»<«target.className»>): Promise<Array<JudoStored<«target.className»>>>;
					«ELSE»
						get(mask?: string): Promise<JudoStored«target.className»>>;
					«ENDIF»
				«ENDIF»
				«IF relation.isCreatable»
					create(target: «target.className»): Promise<JudoStored<«target.className»>>;
				«ENDIF»
				«IF relation.isDeletable»
					delete(target: JudoIdentifiable<«target.className»>): Promise<void>;
				«ENDIF»
				«IF relation.isUpdatable»
					update(target: JudoIdentifiable<Partial<«target.className»>>): Promise<JudoStored<«target.className»>>;
				«ENDIF»
			}
			'''
	}
	
	def write(List<String> collector) {
		super.write(relation.serviceRelationName, collector)
	}
	
	def tokensForApiImport() {
		val tokens = new ArrayList<String>()
		
		tokens.add(relation.target.restParamName("QueryCustomizer"))
		tokens.add(relation.target.className)
		tokens.add("JudoIdentifiable")
		tokens.add("JudoStored")
		
		return tokens
	}
}
