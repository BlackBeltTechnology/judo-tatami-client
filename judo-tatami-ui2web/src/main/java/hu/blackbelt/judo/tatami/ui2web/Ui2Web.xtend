package hu.blackbelt.judo.tatami.ui2web

import java.io.File
import hu.blackbelt.judo.meta.ui.runtime.UiModel
import hu.blackbelt.judo.meta.ui.impl.ApplicationImpl
import hu.blackbelt.judo.tatami.ui2web.data.api.DataApiGenerator

class Ui2Web {
	
	def static void main(String[] args) {
//		var ecorefile = args.get(0)
//		var raw_path = args.get(1)
//		
//		if(!raw_path.equals("")){
//			val target_dir = new File(raw_path)
//
//			if(target_dir.directory){
//				targetPath = target_dir
//				base = targetPath.absolutePath+"/"
//			}
//		}

		var base = Ui2Web.getProtectionDomain().getCodeSource().getLocation().getPath();
		var ecoreFile = "ActionGroupTest-ui.xml"
		var scope = "@test"
		var version = "0.1.0"

        val fileResource = Ui2Web.classLoader.getResource(ecoreFile)
        val ecoreModel = new File(fileResource.file)
        val modelName = "ActionGroupTest"

        val uiModel = UiModel.loadUiModel(
            UiModel.LoadArguments.uiLoadArgumentsBuilder().file(ecoreModel).name(modelName)
        )

		exec(uiModel, base, scope, version)
		
		println("DONE.")
	}
	
	static def exec(UiModel uiModel, String base, String scope, String version) {
        var resource = uiModel.resource;
        
        val apps = resource.getContents().filter[o|o instanceof ApplicationImpl].map[o|o as ApplicationImpl].toList
        // val pages = resource.allContents.filter[o|o instanceof PageDefinitionImpl].map[o|o as PageDefinitionImpl].toList
        
        val app = apps.get(0)
        // val page = pages.get(0)

		// println(app.actor.name)
		
		// println(page.name)
		
		new DataApiGenerator(base, app, scope, version).generate()
	}
}
