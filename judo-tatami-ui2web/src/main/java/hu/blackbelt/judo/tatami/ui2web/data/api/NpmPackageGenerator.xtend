package hu.blackbelt.judo.tatami.ui2web.data.api

import hu.blackbelt.judo.tatami.ui2web.FileWriter
import hu.blackbelt.judo.tatami.ui2web.Utils

class NpmPackageGenerator extends FileWriter {
	new (String path, String filenamePattern, String name, String scope, String version) {
		super(path, filenamePattern)

		setContents(name, scope, version)
	}
	
	private def setContents (String name, String scope, String version) {
		var name_ = scope !== null ? scope + Utils.SEPARATOR + name : name
		var version_ = version !== null ? version : "0.1.0"
		
		this.contents = 
			'''
			{
			  "name": "«name_»",
			  "version": "«version_»",
			  "type": "module",
			  "main": "lib/index.js",
			  "types": "./types/src/index.d.ts",
			  "private": true,
			  "scripts": {
			    "build": "tsc -p .",
			    "test": "jest"
			  },
			  "files": [
			  	"lib",
			  	"types"
			  ],
			  "devDependencies": {
			    "@types/jest": "^28.1.3",
			    "jest": "^28.1.1",
			    "ts-jest": "^28.0.5",
			    "typescript": "^4.7.3"
			  },
			  "jest": {
			      "preset": "ts-jest",
			      "rootDir": "test"
			    }
			}
			'''
	}
	
	def write() {
		super.write('package.json', null)
	}
}
