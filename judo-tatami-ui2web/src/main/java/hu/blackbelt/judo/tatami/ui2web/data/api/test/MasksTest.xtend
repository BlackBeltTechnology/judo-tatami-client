package hu.blackbelt.judo.tatami.ui2web.data.api.test

import hu.blackbelt.judo.tatami.ui2web.FileWriter

class MasksTest extends FileWriter {
	new (String path, String filenamePattern) {
		super(path, filenamePattern)

		setContents()
	}
	
	private def setContents () {
		this.contents = 
			'''
			import { ViewGalaxyMaskBuilder, ViewGalaxyStarsMaskBuilder, ViewPlanetCreaturesMaskBuilder, ViewStarPlanetsMaskBuilder } from "../src/rest";
			
			describe('Masks', () => {
			    test("Nested Mask", () => {
			        const nestedMask = new ViewGalaxyMaskBuilder([
			            'name', 'magnitude', new ViewGalaxyStarsMaskBuilder([
			                'name', new ViewStarPlanetsMaskBuilder([
			                    'habitable', 'name', 'peaceful', new ViewPlanetCreaturesMaskBuilder([
			                        'punished', 'signs'
			                    ]),
			                ]),
			            ])
			        ]).build();
			
			        expect(nestedMask).toEqual('{name,magnitude,stars{name,planets{habitable,name,peaceful,creatures{punished,signs}}}}');
			    });
			});
			'''
	}
	
	def write() {
		super.write("masks.test", null);
	}
}