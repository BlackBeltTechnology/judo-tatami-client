package hu.blackbelt.judo.tatami.ui2web.data.service

import static extension hu.blackbelt.judo.tatami.ui2web.extensions.ClassTypeExtension.*

import hu.blackbelt.judo.tatami.ui2web.FileWriter
import hu.blackbelt.judo.meta.ui.Application
import java.util.List

class AccessService extends FileWriter {
	new (String path, String filenamePattern, Application app, String apiDep) {
		super(path, filenamePattern)

		setContents(app, apiDep)
	}
	
	private def setContents (Application app, String apiDep) {
		this.contents = 
			'''
			import { JudoDownloadFile } from '«apiDep»';
			
			export interface AccessService {
				«IF app.principal !== null»
					getPrincipal(): Promise<«app.principal.className»>;
				«ENDIF»
				
				uploadFile(attributePath: string, file: File): Promise<string>;
			
			    downloadFile(downloadToken: string): Promise<JudoDownloadFile>;
			}
			'''
	}
	
	def write(List<String> collector) {
		super.write("Files", collector)
	}
}
