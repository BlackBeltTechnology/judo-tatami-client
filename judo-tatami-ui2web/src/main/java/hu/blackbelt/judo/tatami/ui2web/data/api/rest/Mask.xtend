package hu.blackbelt.judo.tatami.ui2web.data.api.rest

import static extension hu.blackbelt.judo.tatami.ui2web.extensions.ClassTypeExtension.*
import static extension hu.blackbelt.judo.tatami.ui2web.extensions.StringExtension.*

import hu.blackbelt.judo.tatami.ui2web.FileWriter
import hu.blackbelt.judo.meta.ui.data.ClassType
import java.util.List
import hu.blackbelt.judo.meta.ui.data.RelationType
import java.util.ArrayList

class Mask extends FileWriter {
	ClassType classType
	
	new (String path, String filenamePattern, ClassType classType) {
		super(path, filenamePattern)

		this.classType = classType

		setContents()
	}
	
	private def setContents () {
		val relations = classType.relations
		
		this.contents = 
			'''
			import { MaskBuilder«IF relations.size > 0», RelationMaskBuilder«ENDIF» } from './MaskBuilder';
			import { «modelImportTokens.join(', ')» } from '../model';
			«FOR relation: relations»
				«IF relation.target.relations.size > 0»
					import { «relation.target.relations.map[r2|r2.relationBuilderName(relation.target, "MaskBuilder")].join(', ')» } from './«relation.target.restParamName("MaskBuilder")»';
				«ENDIF»
			«ENDFOR»
			
			«FOR relation: relations»
				export class «relation.relationBuilderName(classType, "MaskBuilder")» extends RelationMaskBuilder {
				    constructor(protected props: Array<«relation.target.restParamName("Attributes")»«relation.target.relations.map[r2| " | " + r2.relationBuilderName(relation.target, "MaskBuilder")].join»>) {
				        super('«relation.name.unsafeVariable»', props);
				    }
				}
			«ENDFOR»
			
			export class «classType.restParamName("MaskBuilder")» extends MaskBuilder {
			    constructor(protected props: Array<«classType.restParamName("Attributes")»«relations.map[r| " | " + r.relationBuilderName(classType, "MaskBuilder")].join»>) {
			        super(props);
			    }
			}
			'''
	}
	
	def write(List<String> collector) {
		super.write(classType.restParamName("MaskBuilder"), collector);
	}
	
	private static def relationBuilderName(RelationType rel, ClassType clazz, String postfix) {
		return clazz.restParamName(rel.name.unsafeVariable.toFirstUpper + postfix)
	}
	
	private def modelImportTokens() {
		var tokens = new ArrayList<String>()
		tokens.add(classType.restParamName("Attributes"))
		tokens.addAll(classType.relations.map[r|r.target.restParamName("Attributes")])
		
		return tokens
	}
}