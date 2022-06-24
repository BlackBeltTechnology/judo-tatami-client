package hu.blackbelt.judo.tatami.ui2web.data.api.rest

import hu.blackbelt.judo.tatami.ui2web.FileWriter
import java.util.List

class JudoStored extends FileWriter {
	new (String path, String filenamePattern) {
		super(path, filenamePattern)

		setContents()
	}
	
	private def setContents () {
		this.contents = 
			'''
			import { JudoIdentifiable } from './JudoIdentifiable';
			
			/**
			 * Full-blown utility Interface with the meta-data coming from backend responses.
			 */
			export interface JudoStored<T> extends JudoIdentifiable<T> {
				__identifier?: string;
				__referenceId?: string;
				__entityType?: string;
				__updateable?: boolean;
				__deleteable?: boolean;
			}
			'''
	}
	
	def write(List<String> collector) {
		super.write('JudoStored', collector)
	}
}
