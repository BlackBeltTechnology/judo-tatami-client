package hu.blackbelt.judo.tatami.ui2web.data.api.models

import hu.blackbelt.judo.tatami.ui2web.FileWriter
import java.util.List

class JudoMetaData extends FileWriter {
	new (String path, String filenamePattern) {
		super(path, filenamePattern)

		setContents()
	}
	
	private def setContents () {
		this.contents = 
			'''
			import { JudoMetaDataSecurity } from './JudoMetaDataSecurity';
			
			export interface JudoMetaData {
				security: Array<JudoMetaDataSecurity>;
			}
			'''
	}
	
	def write(List<String> collector) {
		super.write('JudoMetaData.ts', collector)
	}
}
