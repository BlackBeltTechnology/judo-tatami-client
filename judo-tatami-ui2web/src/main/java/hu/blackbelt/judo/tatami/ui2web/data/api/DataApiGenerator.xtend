package hu.blackbelt.judo.tatami.ui2web.data.api

import hu.blackbelt.judo.tatami.ui2web.typescript.TSConfigGenerator
import hu.blackbelt.judo.tatami.ui2web.typescript.GitignoreGenerator
import hu.blackbelt.judo.meta.ui.Application
import hu.blackbelt.judo.tatami.ui2web.Utils
import hu.blackbelt.judo.tatami.ui2web.data.api.test.MasksTest
import hu.blackbelt.judo.tatami.ui2web.IndexGenerator

class DataApiGenerator {
	String base
	Application app
	String scope
	String version
	
	new (String base, Application app, String scope, String version) {
		this.base = base
		this.app = app
		this.scope = scope
		this.version = version
	}
	
	def generate() {
		val name = Utils.npmSafeName(app.actor.name)
		var name_ = name + "-data-api"
		var path_ = base + Utils.SEPARATOR + name_ + Utils.SEPARATOR
		
		new NpmPackageGenerator(path_, 'package.json', name_, scope, version).write()
		new TSConfigGenerator(path_, 'tsconfig.json').write()
		new GitignoreGenerator(path_, '.gitignore').write()
		
		new ModelGenerator(path_ + "src" + Utils.SEPARATOR, app).write()
		new RestGenerator(path_ + "src" + Utils.SEPARATOR, app).write()
		
		new IndexGenerator(path_ + "src" + Utils.SEPARATOR, 'index.ts').write(#["rest/index", "model/index"])
		
		new MasksTest(path_ + "test" + Utils.SEPARATOR, 'masks.test.ts').write()
	}
}
