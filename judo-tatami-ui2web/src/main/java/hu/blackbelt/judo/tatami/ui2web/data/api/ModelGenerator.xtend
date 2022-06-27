package hu.blackbelt.judo.tatami.ui2web.data.api

import hu.blackbelt.judo.meta.ui.Application
import java.util.List
import java.util.ArrayList
import hu.blackbelt.judo.tatami.ui2web.Utils
import hu.blackbelt.judo.meta.ui.data.ClassType
import hu.blackbelt.judo.tatami.ui2web.data.api.model.DataModelGenerator
import hu.blackbelt.judo.meta.ui.data.EnumerationType
import hu.blackbelt.judo.tatami.ui2web.data.api.model.EnumGenerator
import hu.blackbelt.judo.tatami.ui2web.IndexGenerator

class ModelGenerator {
	Application app
	String path
	List<String> writtenFiles = new ArrayList<String>

	new (String base, Application app) {
		this.app = app
		this.path = base + "model" + Utils.SEPARATOR
	}
	
	def write() {
		val enums = app.dataTypes.filter[d|d instanceof EnumerationType].map[d|d as EnumerationType].toList
		
		for (EnumerationType enum: enums) {
			new EnumGenerator(path, '''%s.ts''', enum).write(writtenFiles)
		}
		
		val classes = app.dataElements
			.filter[d|d instanceof ClassType]
			.map[d| d as ClassType]
			.filter[d| !d.isIsActor]
			.toList
		
		for (ClassType cls: classes) {
			new DataModelGenerator(path, '''%s.ts''', cls, app).write(writtenFiles)
		}
		
		new IndexGenerator(path, 'index.ts').write(writtenFiles)
	}
}
