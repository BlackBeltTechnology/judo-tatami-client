package hu.blackbelt.judo.tatami.ui2web

import java.io.File
import java.io.FileNotFoundException
import java.io.FileOutputStream
import java.io.IOException
import java.io.OutputStreamWriter
import java.nio.charset.Charset
import java.util.Formatter
import java.util.Locale
import org.eclipse.emf.ecore.ENamedElement
import org.eclipse.emf.ecore.util.EcoreSwitch
import org.eclipse.emf.ecore.EPackage

abstract class EcoreVisitor extends EcoreSwitch<CharSequence>{
	protected String filenamePattern = "%s.ts";
	protected String path = "";
	protected EPackage epackage = null;
	
	new(EPackage epackage){
		this.epackage = epackage
	}
	
	new(String path, String filenamePattern, EPackage epackage){
		super();
		this.path = path;
		this.filenamePattern = filenamePattern;
		this.epackage = epackage;
	}
	
	
	def write(){
		write(epackage, this.doSwitch(epackage).toString);
	}
	
	def write(ENamedElement element, String contents, Boolean override_){
		
		
		var sb = new StringBuilder();
		
		var formatter = new Formatter(sb, Locale.US);
		
		formatter.format(this.filenamePattern, element.name.toFirstUpper);
		
		var targetFile = sb.toString;
		var x = new File(this.path+targetFile);
		
		if(!x.exists){
			
			x.parentFile.mkdirs()
		}
		
		if(!override_ && x.exists){
			return;
		}
		
		try {
			val char_output = new OutputStreamWriter(
				     new FileOutputStream(this.path+targetFile),
				     Charset.forName("UTF-8").newEncoder() 
				 );
			
			char_output.write(contents);
			char_output.close();
		} catch (FileNotFoundException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}
	
	def write(ENamedElement element, String contents){
		write(element, contents, true);
	}
}
