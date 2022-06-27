package hu.blackbelt.judo.tatami.ui2web.data.api.rest

import hu.blackbelt.judo.tatami.ui2web.FileWriter
import java.util.List

class JudoDownloadFile extends FileWriter {
	new (String path, String filenamePattern) {
		super(path, filenamePattern)

		setContents()
	}
	
	private def setContents () {
		this.contents = 
			'''
			export interface JudoDownloadFile {
				file: Blob;
				finename: string;
			}
			'''
	}
	
	def write(List<String> collector) {
		super.write('JudoDownloadFile.ts', collector)
	}
}
