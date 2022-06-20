package hu.blackbelt.judo.tatami.ui2web.data.api

import hu.blackbelt.judo.tatami.ui2web.FileWriter
import java.util.List

class IndexGenerator extends FileWriter {
	new (String path, String filenamePattern) {
		super(path, filenamePattern)
	}
	
	def write(List<String> collector) {
		val files = collector.filter[f| !f.endsWith("index.ts")].map[f| f.replaceAll(".ts", "")].toList

		this.contents = 
			'''
			«FOR fileName: files»
			export * from './«fileName»';
			«ENDFOR»
			'''
		
		super.write('index.ts', null);
	}
}
