package hu.blackbelt.judo.tatami.ui2web.data.api.models

import hu.blackbelt.judo.tatami.ui2web.FileWriter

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
	
	def write() {
		super.write('JudoMetaData.ts');
	}
}