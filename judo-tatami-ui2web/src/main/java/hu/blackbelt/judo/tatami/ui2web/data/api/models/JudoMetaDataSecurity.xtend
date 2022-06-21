package hu.blackbelt.judo.tatami.ui2web.data.api.models

import hu.blackbelt.judo.tatami.ui2web.FileWriter
import java.util.List

class JudoMetaDataSecurity extends FileWriter {
	new (String path, String filenamePattern) {
		super(path, filenamePattern)

		setContents()
	}
	
	private def setContents () {
		this.contents = 
			'''
			export interface JudoMetaDataSecurity {
				tokenEndpoint: string;
				clientId: string;
				openIdConfigurationUrl: string;
				authEndpoint: string;
				logoutEndpoint: string;
				name: string;
				defaultScopes: string;
				clientBaseUrl: string;
				issuer: string;
			}
			'''
	}
	
	def write(List<String> collector) {
		super.write('JudoMetaDataSecurity.ts', collector);
	}
}