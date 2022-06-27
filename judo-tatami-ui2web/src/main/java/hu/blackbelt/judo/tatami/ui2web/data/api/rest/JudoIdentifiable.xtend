package hu.blackbelt.judo.tatami.ui2web.data.api.rest

import hu.blackbelt.judo.tatami.ui2web.FileWriter
import java.util.List

class JudoIdentifiable extends FileWriter {
	new (String path, String filenamePattern) {
		super(path, filenamePattern)

		setContents()
	}
	
	private def setContents () {
		this.contents = 
			'''
			/**
			 * Utility Interface to use in places where we are not interested in a Stored object's data, only
			 * it's `__signedIdentifier`.
			 */
			export interface JudoIdentifiable<T> {
				__signedIdentifier: string;
			}
			'''
	}
	
	def write(List<String> collector) {
		super.write('JudoIdentifiable', collector)
	}
}
