package hu.blackbelt.judo.tatami.ui2web.data.api.rest

import hu.blackbelt.judo.tatami.ui2web.FileWriter
import java.util.List

class JudoUploadData extends FileWriter {
	new (String path, String filenamePattern) {
		super(path, filenamePattern)

		setContents()
	}
	
	private def setContents () {
		this.contents = 
			'''
			import { JudoUploadFile } from './JudoUploadFile';
			
			export interface JudoUploadData {
				files: Array<JudoUploadFile>;
				finished: string;
			}
			'''
	}
	
	def write(List<String> collector) {
		super.write('JudoUploadData.ts', collector)
	}
}
