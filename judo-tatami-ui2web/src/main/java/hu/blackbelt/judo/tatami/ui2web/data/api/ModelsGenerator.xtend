package hu.blackbelt.judo.tatami.ui2web.data.api

import static extension hu.blackbelt.judo.tatami.ui2web.extensions.ClassTypeExtension.*

import hu.blackbelt.judo.meta.ui.Application
import hu.blackbelt.judo.tatami.ui2web.data.api.models.JudoMetaDataSecurity
import hu.blackbelt.judo.tatami.ui2web.data.api.models.JudoMetaData
import hu.blackbelt.judo.meta.ui.data.ClassType
import hu.blackbelt.judo.tatami.ui2web.data.api.models.QueryCustomizer
import hu.blackbelt.judo.tatami.ui2web.data.api.models.Seek
import hu.blackbelt.judo.tatami.ui2web.data.api.models.OrderingType
import java.util.ArrayList
import java.util.List
import java.util.function.Function
import java.util.concurrent.ConcurrentHashMap
import java.util.function.Predicate
import org.eclipse.emf.ecore.EObject
import org.eclipse.emf.ecore.xmi.XMIResource
import java.util.stream.Collectors
import hu.blackbelt.judo.meta.ui.data.DataType
import hu.blackbelt.judo.tatami.ui2web.data.api.models.Filter
import hu.blackbelt.judo.tatami.ui2web.data.api.models.JudoToken
import hu.blackbelt.judo.tatami.ui2web.Utils

class ModelsGenerator {
	String base
	Application app
	String path
	List<String> writtenFiles = new ArrayList<String>

	new (String base, Application app) {
		this.base = base
		this.app = app
		this.path = base + "models" + Utils.SEPARATOR
	}
	
	def write() {
		new JudoMetaDataSecurity(path, "JudoMetaDataSecurity.ts").write(writtenFiles)
		new JudoMetaData(path, "JudoMetaData.ts").write(writtenFiles)
		
		val classes = app.dataElements
			.filter[d|d instanceof ClassType]
			.map[d| d as ClassType]
			.filter[d| !d.isIsActor]
			.toList
		
		for (ClassType cls: classes) {
			new QueryCustomizer(path, '''%s.ts''', cls, app).write(writtenFiles)
			new Seek(path, '''%s.ts''', cls).write(writtenFiles)
		}
		
		val orderableClasses = classes
			.filter[d|d.isClassForOrderableRelation]
			.toList
		
		for (ClassType cls: orderableClasses) {
			new OrderingType(path, '''%s.ts''', cls).write(writtenFiles)
		}
		
		val filterableDataTypes = getFilterableDataTypes(app)
		
		for (DataType dataType: filterableDataTypes) {
			new Filter(path, '''%s.ts''', app.actor, dataType).write(writtenFiles)
		}
		
		new JudoToken(path, '''%s.ts''').write(writtenFiles)
		
		new IndexGenerator(path, 'index.ts').write(writtenFiles)
	}
	
	private static def getFilterableDataTypes(Application app) {
		val classes = app.getClassTypes() as List<ClassType>
        val attributeTypeList = new ArrayList()

        for (ClassType clazz : classes) {
            attributeTypeList.addAll(
                clazz.attributes
                    .filter(a| a.isIsFilterable)
                    .toList
            );
        }

        return attributeTypeList.stream
                .map(a| a.dataType)
                .filter(distinctByKey([dataType| getXMIID(dataType)]))
				.collect(Collectors.toList)
	}
	
	private static def <T> Predicate<T> distinctByKey(Function<? super T, ?> keyExtractor) {
        val seen = new ConcurrentHashMap()
        return [t| seen.putIfAbsent(keyExtractor.apply(t), Boolean.TRUE) === null]
    }
    
    private static def getXMIID(EObject element) {
    	return (element.eResource as XMIResource).getID(element)
    }
}
