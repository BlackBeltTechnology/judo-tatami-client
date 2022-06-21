package hu.blackbelt.judo.tatami.ui2web.data.api.models

import hu.blackbelt.judo.tatami.ui2web.FileWriter
import java.util.List

class JudoToken extends FileWriter {
	new (String path, String filenamePattern) {
		super(path, filenamePattern)

		setContents()
	}
	
	private def setContents () {
		this.contents = 
			'''
			export interface JudoToken {
				token: string;
			}
			'''
	}
	
	def write(List<String> collector) {
		super.write('JudoToken', collector)
	}
}
