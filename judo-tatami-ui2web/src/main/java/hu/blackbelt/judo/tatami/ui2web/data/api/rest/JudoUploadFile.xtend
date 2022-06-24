package hu.blackbelt.judo.tatami.ui2web.data.api.rest

import hu.blackbelt.judo.tatami.ui2web.FileWriter
import java.util.List

class JudoUploadFile extends FileWriter {
	new (String path, String filenamePattern) {
		super(path, filenamePattern)

		setContents()
	}
	
	private def setContents () {
		this.contents = 
			'''
			export interface JudoUploadFile {
				cType: string;
				field: string;
				id: string;
				name: string;
				size: number;
				token: string;
				url: string;
			}
			'''
	}
	
	def write(List<String> collector) {
		super.write('JudoUploadFile.ts', collector)
	}
}
