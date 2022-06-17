package hu.blackbelt.judo.tatami.ui2web

import java.io.File
import org.eclipse.emf.ecore.xmi.impl.XMIResourceFactoryImpl
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl
import org.eclipse.emf.common.util.URI
import org.eclipse.emf.ecore.resource.Resource
import org.eclipse.emf.ecore.EObject
import org.eclipse.emf.ecore.resource.ResourceSet
import org.eclipse.emf.ecore.impl.EcorePackageImpl
import org.eclipse.emf.ecore.EPackage
import org.eclipse.emf.common.util.EList

class EcoreLoader {
	ResourceSet resourceSet = new ResourceSetImpl();

	new(){
		EcorePackageImpl.init();

	    var reg = Resource.Factory.Registry.INSTANCE;
	    var m = reg.getExtensionToFactoryMap();
	    m.put("ecore", new XMIResourceFactoryImpl());
	    m.put("xmi", new XMIResourceFactoryImpl());
	}

	def EList<EObject> load(File ecoreFile){
		var resource = resourceSet.getResource(URI.createFileURI(ecoreFile.absolutePath), true);
		
		resourceSet.getResource(URI.createFileURI(ecoreFile.absolutePath), true);
		
		return resource.getContents();
	}
	
	def void registerURI(String nsURI, EPackage instance){
		resourceSet.getPackageRegistry().put(nsURI, instance);
	}
}
