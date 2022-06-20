package hu.blackbelt.judo.tatami.ui2web

import java.util.Formatter
import java.util.Locale
import java.io.OutputStreamWriter
import java.io.FileOutputStream
import java.nio.charset.Charset
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.util.List

class FileWriter {
	protected String filenamePattern = "%s.ts";
	protected String path = "";
	protected String contents = "";
	
	new (String path, String filenamePattern) {
		this.path = path;
		this.filenamePattern = filenamePattern;
	}
	
	def write(String fileName, Boolean override_, List<String> collector) {
		var sb = new StringBuilder();
		
		var formatter = new Formatter(sb, Locale.US);
		
		formatter.format(filenamePattern, fileName);
		
		var targetFile = sb.toString;
		var x = new File(path + targetFile);
		
		if (!x.exists) {
			x.parentFile.mkdirs()
		}
		
		if (!override_ && x.exists) {
			return;
		}
		
		try {
			val char_output = new OutputStreamWriter(
				new FileOutputStream(path + targetFile),
				Charset.forName("UTF-8").newEncoder() 
			);
			
			char_output.write(contents)
			char_output.close()
			
			if (collector !== null) {
				collector.add(targetFile)
			}
		} catch (FileNotFoundException e) {
			e.printStackTrace()
		} catch (IOException e) {
			e.printStackTrace()
		}
	}
	
	def write(String fileName, List<String> collector) {
		write(fileName, true, collector)
	}
}
