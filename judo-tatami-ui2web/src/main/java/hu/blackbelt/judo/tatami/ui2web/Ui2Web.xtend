package hu.blackbelt.judo.tatami.ui2web

import java.io.File
import hu.blackbelt.judo.meta.ui.runtime.UiModel
import hu.blackbelt.judo.meta.ui.impl.ApplicationImpl
import hu.blackbelt.judo.tatami.ui2web.data.api.DataApiGenerator
import org.apache.commons.cli.Options
import org.apache.commons.cli.DefaultParser
import java.util.Arrays
import java.util.stream.Collectors
import org.apache.commons.cli.Option
import hu.blackbelt.judo.tatami.ui2web.data.service.DataServiceGenerator

class Ui2Web {
	def static void main(String[] args) {
		val options = new Options()
		
		val ecoreFileOption = Option.builder()
        	.longOpt("ecoreFile")
         	.argName("e" )
         	.hasArg()
     		.desc("ECore File")
         	.build();
        
        val modelNameOption = Option.builder()
        	.longOpt("modelName")
         	.argName("m" )
         	.hasArg()
     		.desc("Name of the model you want to process")
         	.build();
        
        val versionOption = Option.builder()
        	.longOpt("version")
         	.argName("v" )
         	.hasArg()
     		.desc("Version of generated NPM package(s)")
         	.build();
         	
		val scopeOption = Option.builder()
        	.longOpt("scope")
         	.argName("s" )
         	.hasArg()
     		.desc("Scope of generated NPM package(s)")
         	.build(); 
		
		options.addOption(ecoreFileOption)
		options.addOption(modelNameOption)
		options.addOption(versionOption)
		options.addOption(scopeOption)
		
		val parser = new DefaultParser()
		val cmd = parser.parse(options, Arrays.stream(args).skip(1).collect(Collectors.toList))
		
		val ecoreFile = cmd.hasOption("e") ? cmd.getOptionValue("e") : "ActionGroupTest-ui.xml"
		val modelName = cmd.hasOption("m") ? cmd.getOptionValue("m") : "ActionGroupTest"
		val scope = cmd.hasOption("s") ? cmd.getOptionValue("s") : "@test"
		val version = cmd.hasOption("v") ? cmd.getOptionValue("v") : "0.1.0"
		
		val base = Ui2Web.getProtectionDomain().getCodeSource().getLocation().getPath()
        val fileResource = Ui2Web.classLoader.getResource(ecoreFile)
        val ecoreModel = new File(fileResource.file)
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
		new DataServiceGenerator(base, app, scope, version).generate()
	}
}
