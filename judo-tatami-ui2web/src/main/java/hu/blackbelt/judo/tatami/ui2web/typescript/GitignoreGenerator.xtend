package hu.blackbelt.judo.tatami.ui2web.typescript

import hu.blackbelt.judo.tatami.ui2web.FileWriter

class GitignoreGenerator extends FileWriter {
	new (String path, String filenamePattern) {
		super(path, filenamePattern)

		setContents()
	}
	
	private def setContents () {
		this.contents = 
			'''
			node_modules
			.idea
			target
			dist
			lib
			types
			**/*.iml
			**/*.log
			'''
	}
	
	def write() {
		super.write('.gitignore', null);
	}
}