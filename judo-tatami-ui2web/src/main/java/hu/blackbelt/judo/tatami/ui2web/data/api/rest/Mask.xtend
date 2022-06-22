package hu.blackbelt.judo.tatami.ui2web.data.api.rest

import hu.blackbelt.judo.tatami.ui2web.FileWriter
import hu.blackbelt.judo.meta.ui.data.ClassType
import java.util.List

class Mask extends FileWriter {
	ClassType actor
	
	new (String path, String filenamePattern, ClassType actor) {
		super(path, filenamePattern)
		
		this.actor = actor

		setContents()
	}
	
	private def setContents () {
		this.contents = 
			'''
			type ViewGalaxyProp = 'name' | 'real' | 'magnitude';
			
			type ViewStarProp = 'name';
			
			export class MaskBuilder {
			    constructor(protected props: Array<string | MaskBuilder>) {}
			
			    build(): string {
			        const distinctStrings = Array.from(new Set(this.props.filter(p => typeof p === 'string')));
			        const distinctBuilders = Array.from(new Set(this.props.filter(p => p instanceof MaskBuilder).map(p => (p as MaskBuilder).build())));
			
			        return `{${[...distinctStrings, ...distinctBuilders].join(',')}}`
			    }
			}
			
			export class RelationMaskBuilder extends MaskBuilder {
			    constructor(protected name: string, protected props: Array<string | RelationMaskBuilder>) {
			        super(props);
			    }
			
			    build(): string {
			        return `${this.name}${super.build()}`
			    }
			}
			
			export class GalaxyStarsMaskBuilder extends RelationMaskBuilder {
			    constructor(protected props: Array<ViewStarProp>) {
			        super('stars', props);
			    }
			}
			
			export class GalaxyMaskBuilder extends MaskBuilder {
			    constructor(protected props: Array<ViewGalaxyProp | GalaxyStarsMaskBuilder>) {
			        super(props);
			    }
			}
			'''
	}
	
	def write(List<String> collector) {
		super.write("Mask", collector);
	}
}
