package hu.blackbelt.judo.tatami.ui2web.data.api.rest

import hu.blackbelt.judo.tatami.ui2web.FileWriter
import java.util.List

class OrderingType extends FileWriter {
	
	new (String path, String filenamePattern) {
		super(path, filenamePattern)
		
		setContents()
	}
	
	private def setContents () {
		this.contents = 
			'''
			export interface OrderingType {
				attribute: string;
				descending?: boolean;
			}
			'''
	}
	
	def write(List<String> collector) {
		super.write("OrderingType", collector)
	}
}
