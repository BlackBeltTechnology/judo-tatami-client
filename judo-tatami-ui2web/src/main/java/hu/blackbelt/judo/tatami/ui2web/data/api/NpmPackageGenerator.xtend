package hu.blackbelt.judo.tatami.ui2web.data.api

import hu.blackbelt.judo.tatami.ui2web.FileWriter

class NpmPackageGenerator extends FileWriter {
	new (String path, String filenamePattern, String name, String scope, String version) {
		super(path, filenamePattern)

		setContents(name, scope, version)
	}
	
	private def setContents (String name, String scope, String version) {
		var name_ = scope !== null ? scope + "/" + name : name
		var version_ = version !== null ? version : "0.1.0"
		
		this.contents = 
			'''
			{
			  "name": "«name_»",
			  "version": "«version_»",
			  "scripts": {
			    "build": "tsc -p ."
			  },
			  "main": "lib/index.js",
			  "private": true,
			  "devDependencies": {
			    "typescript": "^4.7.3"
			  }
			}
			'''
	}
	
	def write() {
		super.write('package.json')
	}
}
