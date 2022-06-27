package hu.blackbelt.judo.tatami.ui2web.typescript

import hu.blackbelt.judo.tatami.ui2web.FileWriter

class TSConfigGenerator extends FileWriter {
	new (String path, String filenamePattern) {
		super(path, filenamePattern)

		setContents()
	}
	
	private def setContents () {
		this.contents = 
			'''
			{
			  "compilerOptions": {
			  	"moduleResolution": "Node",
			  	"esModuleInterop": true,
			  	"declaration": true,
			  	"declarationDir": "./types",
			  	"outDir": "./lib",
			    "sourceMap": false,
			    "module": "ESNext",
			    "target": "ESNext",
			    "strict": true,
			    "lib": [
			      "es2017",
			      "dom"
			    ]
			  },
			  "exclude": [
			    "node_modules"
			  ]
			}
			'''
	}
	
	def write() {
		super.write('tsconfig.json', null);
	}
}
