package hu.blackbelt.judo.tatami.ui2web.extensions

import static extension hu.blackbelt.judo.tatami.ui2web.extensions.StringExtension.*

import hu.blackbelt.judo.meta.ui.data.RelationType
import java.util.stream.Collectors

class RelationTypeExtension {
	static def serviceRelationName(RelationType relation) {
        return relation.getOwnerPackageNameTokens().stream()
        		.map[t| t.camelCaseVersion]
        		.collect(Collectors.joining())
                .concat(relation.ownerSimpleName.camelCaseVersion)
                .concat("ServiceFor")
                .concat(relation.name.camelCaseVersion)
    }
}