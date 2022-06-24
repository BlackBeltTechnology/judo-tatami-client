package hu.blackbelt.judo.tatami.ui2web.data.service

import static extension hu.blackbelt.judo.tatami.ui2web.extensions.RelationTypeExtension.*
import static extension hu.blackbelt.judo.tatami.ui2web.extensions.ClassTypeExtension.*

import hu.blackbelt.judo.tatami.ui2web.FileWriter
import hu.blackbelt.judo.meta.ui.Application
import java.util.List
import hu.blackbelt.judo.meta.ui.data.RelationType
import hu.blackbelt.judo.meta.ui.data.ClassType

class RelationService extends FileWriter {
	RelationType relation
	
	new (String path, String filenamePattern, Application app, String apiDep, RelationType relation) {
		super(path, filenamePattern)
		
		this.relation = relation

		setContents(app, apiDep, relation)
	}
	
	private def setContents (Application app, String apiDep, RelationType relation) {
		this.contents = 
			'''
			/**
			 * «IF relation.isIsAccess»Access «ENDIF»Service for «(relation.owner as ClassType).className».«relation.name»
			 */
			export interface «relation.serviceRelationName» {
				
			}
			'''
	}
	
	def write(List<String> collector) {
		super.write(relation.serviceRelationName, collector)
	}
}
