package hu.blackbelt.judo.tatami.ui2web.data.service

import hu.blackbelt.judo.meta.ui.Application
import hu.blackbelt.judo.tatami.ui2web.Utils
import hu.blackbelt.judo.tatami.ui2web.typescript.TSConfigGenerator
import hu.blackbelt.judo.tatami.ui2web.typescript.GitignoreGenerator
import java.util.HashMap
import hu.blackbelt.judo.tatami.ui2web.IndexGenerator
import java.util.ArrayList
import java.util.List
import hu.blackbelt.judo.meta.ui.data.RelationType
import hu.blackbelt.judo.meta.ui.data.ClassType

class DataServiceGenerator {
	String base
	Application app
	String scope
	String version
	List<String> writtenFiles = new ArrayList<String>
	
	new (String base, Application app, String scope, String version) {
		this.base = base
		this.app = app
		this.scope = scope
		this.version = version
	}
	
	def generate() {
		val name = Utils.npmSafeName(app.actor.name)
		var name_ = name + "-data-service"
		var path_ = base + Utils.SEPARATOR + name_ + Utils.SEPARATOR
		
		val apiDep = (scope !== null ? scope + "/" : "") + name + "-data-api"
		val additionalDevDependencies = new HashMap<String, String>();
		additionalDevDependencies.put(apiDep, "../" + name + "-data-api")
		
		new NpmPackageGenerator(path_, 'package.json', name_, scope, version, additionalDevDependencies).write()
		new TSConfigGenerator(path_, 'tsconfig.json').write()
		new GitignoreGenerator(path_, '.gitignore').write()
		
		new AccessService(path_ + "src" + Utils.SEPARATOR, 'AccessService.ts', app, apiDep).write(writtenFiles)
		
		for (RelationType relation: app.relationTypes as List<RelationType>) {
			if (!relation.isIsAccess) {
				new RelationService(path_ + "src" + Utils.SEPARATOR, "%s.ts", app, apiDep, relation).write(writtenFiles)
			} else {
				new AccessRelationService(path_ + "src" + Utils.SEPARATOR, "%s.ts", app, apiDep, relation).write(writtenFiles)
			}
		}
		
		for (ClassType clazz: app.dataElements.filter[d|d instanceof ClassType].map[c|c as ClassType].filter[c|!c.isIsActor]) {
			new ClassService(path_ + "src" + Utils.SEPARATOR, "%s.ts", app, apiDep, clazz).write(writtenFiles)
		}
		
		new IndexGenerator(path_ + "src" + Utils.SEPARATOR, 'index.ts').write(writtenFiles)
		
//		new ModelGenerator(path_ + "src" + Utils.SEPARATOR, app).write()
//		new RestGenerator(path_ + "src" + Utils.SEPARATOR, app).write()
//		
//		new IndexGenerator(path_ + "src" + Utils.SEPARATOR, 'index.ts').write(#["rest/index", "model/index"])
//		
//		new MasksTest(path_ + "test" + Utils.SEPARATOR, 'masks.test.ts').write()
	}
}